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

    public static void generate(Class<?> clazz, File outputDir, ClassLoader loader) throws Exception {
        SCHEMA_CACHE.clear();
        GENERATED_ENUMS.clear();
        outputDir.mkdirs();

        Schema schema = buildSchema(clazz, outputDir, loader);

        // Write main schema file
        writeSchemaFile(schema, clazz.getSimpleName(), outputDir);
    }

    private static Schema buildSchema(Class<?> clazz, File outputDir, ClassLoader loader) {
        if (clazz == null) return Schema.create(Schema.Type.NULL);
        if (SCHEMA_CACHE.containsKey(clazz)) return SCHEMA_CACHE.get(clazz);

        if (clazz.isEnum()) {
            return buildEnumSchema(clazz, outputDir);
        }

        // Placeholder to prevent circular reference issues
        SCHEMA_CACHE.put(clazz, Schema.create(Schema.Type.NULL));

        SchemaBuilder.RecordBuilder<Schema> recordBuilder =
                SchemaBuilder.record(sanitizeName(clazz.getSimpleName()))
                        .namespace(clazz.getPackageName());
        SchemaBuilder.FieldAssembler<Schema> fields = recordBuilder.fields();

        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;

            try {
                Schema fieldSchema = mapFieldToSchema(field, field.getGenericType(), outputDir, loader);
                if (fieldSchema != null) {
                    fields.name(sanitizeName(field.getName())).type(fieldSchema).noDefault();
                }
            } catch (Exception e) {
                System.err.println("⚠ Warning: Field " + field.getName() + " in " + clazz.getName() +
                        " could not be processed. Using STRING as fallback. Error: " + e.getMessage());
                e.printStackTrace();
                fields.name(sanitizeName(field.getName())).type(Schema.create(Schema.Type.STRING)).noDefault();
            }
        }

        Schema finalSchema = fields.endRecord();
        SCHEMA_CACHE.put(clazz, finalSchema);
        return finalSchema;
    }

    private static Schema mapFieldToSchema(Field field, Type type, File outputDir, ClassLoader loader) {
        try {
            Class<?> clazz = resolveClass(type, loader);

            if (clazz.isArray()) {
                Schema elementSchema = mapFieldToSchema(null, clazz.getComponentType(), outputDir, loader);
                return Schema.createArray(elementSchema);
            }

            if (Collection.class.isAssignableFrom(clazz)) {
                Type elementType = Object.class;
                if (type instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) type).getActualTypeArguments();
                    if (typeArgs.length > 0) elementType = typeArgs[0];
                }
                Schema elementSchema = mapFieldToSchema(null, elementType, outputDir, loader);
                return Schema.createArray(elementSchema);
            }

            if (Map.class.isAssignableFrom(clazz)) {
                Type valueType = Object.class;
                if (type instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) type).getActualTypeArguments();
                    if (typeArgs.length > 1) valueType = typeArgs[1];
                }
                Schema valueSchema = mapFieldToSchema(null, valueType, outputDir, loader);
                return Schema.createMap(valueSchema); // Avro map keys must be strings
            }

            if (clazz.isEnum()) return buildEnumSchema(clazz, outputDir);

            if (!clazz.isPrimitive() && !clazz.getName().startsWith("java.")) {
                return buildSchema(clazz, outputDir, loader); // recursively build nested class schema
            }

            return TypeUtils.mapToAvroType(clazz);

        } catch (Exception e) {
            System.err.println("⚠ Warning: Could not map type " + type.getTypeName() +
                    ". Using STRING as fallback. Error: " + e.getMessage());
            e.printStackTrace();
            return Schema.create(Schema.Type.STRING);
        }
    }

    private static Schema buildEnumSchema(Class<?> enumClass, File outputDir) {
        if (SCHEMA_CACHE.containsKey(enumClass)) return SCHEMA_CACHE.get(enumClass);

        Schema enumSchema = SchemaBuilder.enumeration(sanitizeName(enumClass.getSimpleName()))
                .namespace(enumClass.getPackageName())
                .symbols(Arrays.stream(enumClass.getEnumConstants())
                        .map(Object::toString)
                        .toArray(String[]::new));

        SCHEMA_CACHE.put(enumClass, enumSchema);

        if (!GENERATED_ENUMS.contains(enumClass)) {
            GENERATED_ENUMS.add(enumClass);
            try {
                writeSchemaFile(enumSchema, enumClass.getSimpleName(), outputDir);
            } catch (Exception e) {
                System.err.println("⚠ Warning: Could not write enum schema for " +
                        enumClass.getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        return enumSchema;
    }

    private static Class<?> resolveClass(Type type, ClassLoader classLoader) {
        try {
            String typeName = type.getTypeName();

            // For raw Class<?>
            if (type instanceof Class<?>) return (Class<?>) type;

            // For ParameterizedType (e.g., List<PaymentTransaction>)
            if (type instanceof ParameterizedType) return resolveClass(((ParameterizedType) type).getRawType(), classLoader);

            if (type instanceof TypeVariable<?> || type instanceof WildcardType) return Object.class;

            // First try normally
            try {
                return Class.forName(typeName, true, classLoader);
            } catch (ClassNotFoundException e) {
                // Try replacing last '.' with '$' for inner classes
                int lastDot = typeName.lastIndexOf('.');
                while (lastDot > 0) {
                    String innerName = typeName.substring(0, lastDot) + "$" + typeName.substring(lastDot + 1);
                    try {
                        return Class.forName(innerName, true, classLoader);
                    } catch (ClassNotFoundException ignored) { }
                    lastDot = typeName.lastIndexOf('.', lastDot - 1);
                }
                // fallback
                throw e;
            }
        } catch (Exception e) {
            System.err.println("⚠ Warning: Could not resolve type " + type.getTypeName() + ". Using Object as fallback.");
            return Object.class;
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
}