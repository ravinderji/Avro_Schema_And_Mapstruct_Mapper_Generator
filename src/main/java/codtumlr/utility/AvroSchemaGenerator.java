package codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.*;
import java.util.*;

public class AvroSchemaGenerator {

    private static final Map<Class<?>, Schema> SCHEMA_CACHE = new HashMap<>();
    private static final Set<Class<?>> GENERATED_ENUMS = new HashSet<>();
    private static final Set<Class<?>> GENERATED_RECORDS = new HashSet<>();
    private static SchemaFlavor schemaFlavor = SchemaFlavor.BOTH;

    public static void generate(Class<?> clazz, File outputDir, ClassLoader loader, String flavor) throws Exception {
        if (flavor != null) {
            schemaFlavor = SchemaFlavor.valueOf(flavor.toUpperCase());
        }

        SCHEMA_CACHE.clear();
        GENERATED_ENUMS.clear();
        GENERATED_RECORDS.clear();

        // Only create output directory if we're going to write files
        if (schemaFlavor != SchemaFlavor.INLINE) {
            outputDir.mkdirs();
        }

        // Build the schema (this will handle caching and recursion)
        Schema schema = buildSchema(clazz, outputDir, loader, clazz);

        // Only write schema files for STANDALONE or BOTH modes
        if (schemaFlavor != SchemaFlavor.INLINE) {
            writeSchemaFile(schema, clazz.getSimpleName(), outputDir);
        }
    }

    private static Schema buildSchema(Class<?> clazz, File outputDir, ClassLoader loader, Class<?> selfClazz) {
        if (clazz == null) return Schema.create(Schema.Type.NULL);

        // Return cached schema if available
        if (SCHEMA_CACHE.containsKey(clazz)) {
            Schema cached = SCHEMA_CACHE.get(clazz);
            return Schema.createRecord(cached.getName(), null, cached.getNamespace(), false);
        }

        if (clazz.isEnum()) return handleEnumSchema(clazz, outputDir);

        // Create the schema
        Schema schema = Schema.createRecord(
                sanitizeName(clazz.getSimpleName()),
                null,
                clazz.getPackageName(),
                false
        );

        // Cache the schema before processing fields to handle recursive types
        SCHEMA_CACHE.put(clazz, schema);

        // Build fields
        List<Schema.Field> fieldList = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                Schema fieldSchema = mapFieldToSchema(field, field.getGenericType(), outputDir, loader, selfClazz);
                if (fieldSchema != null) {
                    fieldList.add(new Schema.Field(
                            sanitizeName(field.getName()),
                            fieldSchema,
                            null,
                            (Object) null
                    ));
                }
            } catch (Exception e) {
                System.err.println("⚠ Warning: Field " + field.getName() +
                        " in " + clazz.getName() + " fallback to STRING. Error: " + e.getMessage());
                fieldList.add(new Schema.Field(
                        sanitizeName(field.getName()),
                        Schema.create(Schema.Type.STRING),
                        null,
                        (Object) null
                ));
            }
        }

        // Set the fields on the schema
        schema.setFields(fieldList);

        // For STANDALONE or BOTH modes, write the schema to a file
        if (schemaFlavor != SchemaFlavor.INLINE) {
            createStandaloneRecord(clazz, schema, outputDir);
        }

        return schema;
    }

    private static Schema mapFieldToSchema(Field field, Type type, File outputDir, ClassLoader loader, Class<?> selfClazz) {
        try {
            Class<?> clazz = resolveClass(type, loader);
            if (clazz == null) {
                return Schema.create(Schema.Type.NULL);
            }

            // Handle arrays
            if (clazz.isArray()) {
                return Schema.createArray(
                        mapFieldToSchema(null, clazz.getComponentType(), outputDir, loader, selfClazz)
                );
            }

            // Handle collections
            if (Collection.class.isAssignableFrom(clazz)) {
                Type elementType = Object.class;
                if (type instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) type).getActualTypeArguments();
                    if (typeArgs.length > 0) elementType = typeArgs[0];
                }
                return Schema.createArray(
                        mapFieldToSchema(null, elementType, outputDir, loader, selfClazz)
                );
            }

            // Handle maps
            if (Map.class.isAssignableFrom(clazz)) {
                Type valueType = Object.class;
                if (type instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) type).getActualTypeArguments();
                    if (typeArgs.length > 1) valueType = typeArgs[1];
                }
                return Schema.createMap(
                        mapFieldToSchema(null, valueType, outputDir, loader, selfClazz)
                );
            }

            // Handle enums
            if (clazz.isEnum()) {
                return handleEnumSchema(clazz, outputDir);
            }

            // Handle nested records
            if (!clazz.isPrimitive() && !clazz.getName().startsWith("java.")) {
                // Handle self-references
                if (clazz == selfClazz) {
                    return SCHEMA_CACHE.getOrDefault(
                            clazz,
                            Schema.createRecord(
                                    clazz.getSimpleName(),
                                    null,
                                    clazz.getPackageName(),
                                    false
                            )
                    );
                }

                // For STANDALONE mode, return a reference
                if (schemaFlavor == SchemaFlavor.STANDALONE) {
                    return Schema.createRecord(
                            clazz.getSimpleName(),
                            null,
                            clazz.getPackageName(),
                            false
                    );
                }

                // Build the nested schema
                Schema nestedSchema = buildSchema(clazz, outputDir, loader, clazz);

                // For BOTH mode, return a reference
                if (schemaFlavor == SchemaFlavor.BOTH) {
                    return Schema.createRecord(
                            clazz.getSimpleName(),
                            null,
                            clazz.getPackageName(),
                            false
                    );
                }

                return nestedSchema;
            }

            // Handle primitive and Java built-in types
            return TypeUtils.mapToAvroType(clazz);

        } catch (Exception e) {
            System.err.println("⚠ Could not map type " + type.getTypeName() +
                    ". Using STRING. Error: " + e.getMessage());
            return Schema.create(Schema.Type.STRING);
        }
    }

    private static Schema handleEnumSchema(Class<?> enumClass, File outputDir) {
        // For INLINE mode, just return the inline schema
        if (schemaFlavor == SchemaFlavor.INLINE) {
            return createInlineEnum(enumClass);
        }

        // For STANDALONE or BOTH modes, create the standalone enum
        if (schemaFlavor == SchemaFlavor.STANDALONE || schemaFlavor == SchemaFlavor.BOTH) {
            createStandaloneEnum(enumClass, outputDir);
        }

        // Return appropriate schema based on mode
        return schemaFlavor == SchemaFlavor.BOTH
                ? createInlineEnum(enumClass)
                : Schema.createRecord(enumClass.getSimpleName(), null, enumClass.getPackageName(), false);
    }

    private static Schema createInlineEnum(Class<?> enumClass) {
        String name = enumClass.getSimpleName();
        String namespace = enumClass.getPackageName();
        List<String> symbols = new ArrayList<>();
        for (Object constant : enumClass.getEnumConstants()) {
            symbols.add(constant.toString());
        }
        return Schema.createEnum(name, null, namespace, symbols);
    }

    private static Schema createStandaloneEnum(Class<?> enumClass, File outputDir) {
        if (GENERATED_ENUMS.contains(enumClass)) {
            return SCHEMA_CACHE.get(enumClass);
        }

        Schema enumSchema = createInlineEnum(enumClass);
        GENERATED_ENUMS.add(enumClass);
        SCHEMA_CACHE.put(enumClass, enumSchema);

        try {
            writeSchemaFile(enumSchema, enumClass.getSimpleName(), outputDir);
        } catch (Exception e) {
            System.err.println("⚠ Could not write enum " + enumClass.getName() + ": " + e.getMessage());
        }
        return enumSchema;
    }

    private static void createStandaloneRecord(Class<?> clazz, Schema schema, File outputDir) {
        if (GENERATED_RECORDS.contains(clazz)) return;
        GENERATED_RECORDS.add(clazz);

        try {
            writeSchemaFile(schema, clazz.getSimpleName(), outputDir);
        } catch (Exception e) {
            System.err.println("⚠ Could not write record " + clazz.getName() + ": " + e.getMessage());
        }
    }

    private static void writeSchemaFile(Schema schema, String name, File outputDir) throws Exception {
        File outFile = new File(outputDir, sanitizeName(name) + ".avsc");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(schema.toString(true));
        }
    }

    private static String sanitizeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    private static Class<?> resolveClass(Type type, ClassLoader classLoader) {
        try {
            if (type == null) return null;
            if (type instanceof Class<?>) return (Class<?>) type;
            if (type instanceof ParameterizedType) {
                return resolveClass(((ParameterizedType) type).getRawType(), classLoader);
            }
            if (type instanceof TypeVariable || type instanceof WildcardType) {
                return Object.class;
            }

            String typeName = type.toString();
            if (typeName.contains("<")) {
                typeName = typeName.substring(0, typeName.indexOf('<'));
            }
            return Class.forName(typeName, true, classLoader);
        } catch (Exception e) {
            System.err.println("⚠ Could not resolve type " + type + ": " + e.getMessage());
            return Object.class;
        }
    }
}