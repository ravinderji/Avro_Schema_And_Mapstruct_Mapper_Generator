package codtumlr.utility;

import org.apache.avro.generic.GenericRecord;
import org.mapstruct.*;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for generating MapStruct mappers between Java DTOs and Avro GenericRecords.
 * 
 * <p>This class provides functionality to automatically generate MapStruct mapper interfaces
 * that can convert between Java DTOs and Avro GenericRecords, with support for complex
 * type mappings, nested objects, and collections.</p>
 *
 * <h2>Features:</h2>
 * <ul>
 *   <li>Generates bi-directional mappers (toRecord and fromRecord methods)</li>
 *   <li>Handles nested DTOs and collections</li>
 *   <li>Supports custom type conversions for enums and Java 8 date/time types</li>
 *   <li>Automatically manages mapper dependencies</li>
 *   <li>Sanitizes field names for Avro compatibility</li>
 * </ul>
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0.0
 * @since 2025-09-14
 */
public class MapperGenerator {

    private static final Set<Class<?>> GENERATED_MAPPERS = new HashSet<>();

    /**
     * Generates a MapStruct mapper interface for the specified DTO class.
     * 
     * @param clazz     The DTO class to generate a mapper for
     * @param outputDir The directory where generated mapper files will be written
     * @param loader    The ClassLoader that can load classes from the scanned JAR
     * @throws Exception if an error occurs during mapper generation
     */
    public static void generate(Class<?> clazz, File outputDir, ClassLoader loader) throws Exception {
        GENERATED_MAPPERS.clear();
        outputDir.mkdirs();
        generateMapper(clazz, outputDir, loader);
    }

    /**
     * Generates a mapper interface for the specified class and writes it to the output directory.
     * 
     * @param clazz     The class to generate a mapper for
     * @param outputDir The base output directory for generated mappers
     * @param loader    The ClassLoader for resolving types
     * @throws Exception if an error occurs during generation
     */
    private static void generateMapper(Class<?> clazz, File outputDir, ClassLoader loader) throws Exception {
        if (clazz == null) return;
        if (clazz.isEnum()) return; // skip enums
        if (GENERATED_MAPPERS.contains(clazz)) return;

        GENERATED_MAPPERS.add(clazz);
        System.out.println("Generating mapper for class : " + clazz.getName());

        String mapperSimpleName = clazz.getSimpleName() + "Mapper";
        String packageName = clazz.getPackageName();
        String dtoSimpleName = clazz.getSimpleName();
        String dtoCanonical = safeCanonicalName(clazz);

        // collect nested DTOs (for uses clause) and mapper imports
        Set<Class<?>> nestedDtos = findNestedDtos(clazz, loader);
        Set<String> mapperImportCanonicalNames = nestedDtos.stream()
                .map(n -> n.getPackageName() + "." + n.getSimpleName() + "Mapper")
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // Prepare package directory
        File pkgDir = new File(outputDir, packageName.replace('.', File.separatorChar));
        if (!pkgDir.exists() && !pkgDir.mkdirs()) {
            throw new IllegalStateException("Could not create package directory: " + pkgDir.getAbsolutePath());
        }

        File outFile = new File(pkgDir, mapperSimpleName + ".java");

        // Keep track of conversion methods already emitted (avoid duplicates)
        Set<String> emittedConversions = new HashSet<>();

        try (FileWriter writer = new FileWriter(outFile)) {
            StringBuilder sb = new StringBuilder();

            // package + imports
            sb.append("package ").append(packageName).append(";\n\n");
            // import DTO canonical name (dot notation)
            if (dtoCanonical != null) sb.append("import ").append(dtoCanonical).append(";\n");
            sb.append("import org.apache.avro.generic.GenericRecord;\n");
            sb.append("import org.mapstruct.*;\n");
            sb.append("import java.util.*;\n");

            // import nested mapper classes (canonical)
            for (String mImport : mapperImportCanonicalNames) {
                sb.append("import ").append(mImport).append(";\n");
            }
            sb.append("\n");

            // build uses clause string (referencing simple mapper class names)
            String usesClause = nestedDtos.stream()
                    .map(n -> n.getSimpleName() + "Mapper.class")
                    .collect(Collectors.joining(", "));

            if (!usesClause.isEmpty()) {
                sb.append("@Mapper(componentModel = \"spring\", uses = { ").append(usesClause).append(" })\n");
            } else {
                sb.append("@Mapper(componentModel = \"spring\")\n");
            }

            sb.append("public interface ").append(mapperSimpleName).append(" {\n\n");

            // --- toRecord() ---
            sb.append("    @Mappings({\n");
            boolean hasMappings = false;
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    // attempt to resolve the field type; if not resolvable we'll skip the field
                    resolveClass(field.getGenericType(), loader);
                    if (hasMappings) sb.append(",\n");
                    sb.append(generateMappingAnnotation(field, true));
                    hasMappings = true;
                } catch (Exception e) {
                    System.err.println("⚠ Warning: Could not resolve field '" + field.getName() +
                            "' in " + clazz.getName() + ". Skipping mapping for this field. Error: " + e.getMessage());
                }
            }
            sb.append("\n    })\n");
            sb.append("    GenericRecord toRecord(").append(dtoSimpleName).append(" dto);\n\n");

            // --- fromRecord() ---
            sb.append("    @Mappings({\n");
            hasMappings = false;
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    resolveClass(field.getGenericType(), loader);
                    if (hasMappings) sb.append(",\n");
                    sb.append(generateMappingAnnotation(field, false));
                    hasMappings = true;
                } catch (Exception e) {
                    System.err.println("⚠ Warning: Could not resolve field '" + field.getName() +
                            "' in " + clazz.getName() + ". Skipping mapping for this field. Error: " + e.getMessage());
                }
            }
            sb.append("\n    })\n");
            sb.append("    ").append(dtoSimpleName).append(" fromRecord(GenericRecord record);\n\n");

            // --- conversion methods (enums, LocalDate, LocalDateTime)
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    Class<?> resolved = resolveClass(field.getGenericType(), loader);
                    String convKey = conversionKeyForType(resolved);
                    if (convKey != null && !emittedConversions.contains(convKey)) {
                        String conv = getConversionMethodForType(resolved);
                        if (conv != null) {
                            sb.append(conv).append("\n");
                            emittedConversions.add(convKey);
                        }
                    }
                } catch (Exception e) {
                    // ignore; no conversion method if type can't be resolved
                }
            }

            sb.append("}\n");

            writer.write(sb.toString());
        }

        System.out.println("✅ Mapper generated: " + outFile.getAbsolutePath());

        // recursively generate nested mappers after writing this mapper (so uses references exist)
        for (Class<?> nested : nestedDtos) {
            try {
                generateMapper(nested, outputDir, loader);
            } catch (Exception e) {
                System.err.println("⚠ Nested mapper generation failed for " + nested.getName() + " : " + e.getMessage());
            }
        }
    }

    /**
     * Finds all non-Java DTOs referenced by the specified class, including those in collections and maps.
     * 
     * @param clazz  The class to scan for nested DTOs
     * @param loader The ClassLoader for resolving generic type parameters
     * @return A set of DTO classes referenced by the specified class
     */
    private static Set<Class<?>> findNestedDtos(Class<?> clazz, ClassLoader loader) {
        Set<Class<?>> result = new LinkedHashSet<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                Class<?> fieldClass = resolveClass(field.getGenericType(), loader);
                if (isDto(fieldClass)) {
                    result.add(fieldClass);
                }

                // collections
                if (Collection.class.isAssignableFrom(fieldClass) && field.getGenericType() instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) field.getGenericType()).getActualTypeArguments();
                    if (typeArgs.length > 0) {
                        Class<?> elementClass = resolveClass(typeArgs[0], loader);
                        if (isDto(elementClass)) result.add(elementClass);
                    }
                }

                // maps (value type)
                if (Map.class.isAssignableFrom(fieldClass) && field.getGenericType() instanceof ParameterizedType) {
                    Type[] typeArgs = ((ParameterizedType) field.getGenericType()).getActualTypeArguments();
                    if (typeArgs.length > 1) {
                        Class<?> valueClass = resolveClass(typeArgs[1], loader);
                        if (isDto(valueClass)) result.add(valueClass);
                    }
                }
            } catch (Exception e) {
                // best-effort: skip problematic fields but log
                System.err.println("⚠ Could not inspect nested types of field '" + field.getName() +
                        "' in " + clazz.getName() + ": " + e.getMessage());
            }
        }
        return result;
    }

    /**
     * Checks if a class is a DTO that needs mapping.
     * 
     * @param clazz The class to check
     * @return true if the class is a DTO, false otherwise
     */
    private static boolean isDto(Class<?> clazz) {
        return clazz != null
                && !clazz.isPrimitive()
                && !clazz.isEnum()
                && !clazz.getName().startsWith("java.");
    }

    /**
     * Generates a MapStruct @Mapping annotation for a field.
     * 
     * @param field     The field to generate mapping for
     * @param toRecord  If true, generates mapping for DTO to Record conversion;
     *                  if false, generates mapping for Record to DTO conversion
     * @return The generated @Mapping annotation as a string
     */
    private static String generateMappingAnnotation(Field field, boolean toRecord) {
        String fieldName = field.getName();
        String sanitizedField = sanitizeName(fieldName);
        Class<?> rawType = field.getType();

        StringBuilder ann = new StringBuilder();
        ann.append("        @Mapping(target = \"").append(sanitizedField).append("\", source = \"").append(fieldName).append("\"");

        if (rawType.isEnum()) {
            ann.append(", qualifiedByName = \"").append(toRecord ? "from" : "to").append(rawType.getSimpleName()).append("\"");
        } else if (rawType == java.time.LocalDate.class) {
            ann.append(", qualifiedByName = \"").append(toRecord ? "fromLocalDate" : "toLocalDate").append("\"");
        } else if (rawType == java.time.LocalDateTime.class) {
            ann.append(", qualifiedByName = \"").append(toRecord ? "fromLocalDateTime" : "toLocalDateTime").append("\"");
        }
        ann.append(")");
        return ann.toString();
    }

    /**
     * Generates a unique key for conversion methods to avoid duplicates.
     * 
     * @param clazz The class to generate a key for
     * @return A unique string key for the type, or null if no conversion is needed
     */
    private static String conversionKeyForType(Class<?> clazz) {
        if (clazz == null) return null;
        if (clazz.isEnum()) return "enum:" + clazz.getName();
        if (clazz == java.time.LocalDate.class) return "LocalDate";
        if (clazz == java.time.LocalDateTime.class) return "LocalDateTime";
        return null;
    }

    /**
     * Generates conversion methods for enums and date/time types.
     * 
     * @param clazz The class to generate conversion methods for
     * @return The generated conversion methods as a string, or null if not applicable
     */
    private static String getConversionMethodForType(Class<?> clazz) {
        if (clazz == null) return null;

        if (clazz.isEnum()) {
            String enumName = clazz.getSimpleName();
            return String.join("\n",
                    "    @Named(\"to" + enumName + "\")",
                    "    default " + enumName + " to" + enumName + "(String value) {",
                    "        return value != null ? " + enumName + ".valueOf(value) : null;",
                    "    }",
                    "",
                    "    @Named(\"from" + enumName + "\")",
                    "    default String from" + enumName + "(" + enumName + " value) {",
                    "        return value != null ? value.name() : null;",
                    "    }"
            );
        }

        if (clazz == java.time.LocalDate.class) {
            return String.join("\n",
                    "    @Named(\"toLocalDate\")",
                    "    default java.time.LocalDate toLocalDate(CharSequence value) {",
                    "        return value != null ? java.time.LocalDate.parse(value) : null;",
                    "    }",
                    "",
                    "    @Named(\"fromLocalDate\")",
                    "    default String fromLocalDate(java.time.LocalDate value) {",
                    "        return value != null ? value.toString() : null;",
                    "    }"
            );
        }

        if (clazz == java.time.LocalDateTime.class) {
            return String.join("\n",
                    "    @Named(\"toLocalDateTime\")",
                    "    default java.time.LocalDateTime toLocalDateTime(CharSequence value) {",
                    "        return value != null ? java.time.LocalDateTime.parse(value) : null;",
                    "    }",
                    "",
                    "    @Named(\"fromLocalDateTime\")",
                    "    default String fromLocalDateTime(java.time.LocalDateTime value) {",
                    "        return value != null ? value.toString() : null;",
                    "    }"
            );
        }

        return null;
    }

    /**
     * Resolves a Type to a Class using the provided ClassLoader.
     * 
     * @param type   The type to resolve
     * @param loader The ClassLoader to use for resolution
     * @return The resolved Class
     * @throws RuntimeException if the type cannot be resolved
     */
    private static Class<?> resolveClass(Type type, ClassLoader loader) {
        try {
            if (type == null) return Object.class;
            if (type instanceof ParameterizedType) {
                // for generics, prefer the raw type for initial resolution here
                return resolveClass(((ParameterizedType) type).getRawType(), loader);
            }
            if (type instanceof Class<?>) return (Class<?>) type;
            if (type instanceof TypeVariable<?> || type instanceof WildcardType) return Object.class;

            String typeName = type.getTypeName();

            // try with provided loader first
            try {
                return Class.forName(typeName, true, loader);
            } catch (ClassNotFoundException e) {
                // attempt inner-class name replacement (multiple levels)
                int lastDot = typeName.lastIndexOf('.');
                while (lastDot > 0) {
                    String attempt = typeName.substring(0, lastDot) + "$" + typeName.substring(lastDot + 1);
                    try {
                        return Class.forName(attempt, true, loader);
                    } catch (ClassNotFoundException ignored) {
                        // try earlier dot
                        lastDot = typeName.lastIndexOf('.', lastDot - 1);
                    }
                }
                // final fallback: try system loader (rare)
                try {
                    return Class.forName(typeName);
                } catch (ClassNotFoundException ex) {
                    throw e; // rethrow original loader-based failure
                }
            }
        } catch (Throwable t) {
            // swallow, return Object.class (best-effort)
            System.err.println("⚠ Could not resolve type " + (type == null ? "null" : type.getTypeName()) + ". Using Object.");
            return Object.class;
        }
    }

    /**
     * Sanitizes a field name to be Avro-compatible.
     * 
     * @param name The original field name
     * @return The sanitized field name
     */
    private static String sanitizeName(String name) {
        return name == null ? null : name.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    /**
     * Gets the canonical name of a class with proper handling of inner classes.
     * 
     * @param clazz The class to get the canonical name for
     * @return The canonical name in dot notation, or null if not available
     */
    private static String safeCanonicalName(Class<?> clazz) {
        try {
            return clazz.getCanonicalName();
        } catch (Throwable t) {
            return null;
        }
    }
}