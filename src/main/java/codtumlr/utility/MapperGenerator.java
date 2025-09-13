package codtumlr.utility;

import org.apache.avro.generic.GenericRecord;
import org.mapstruct.*;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.*;
import java.util.*;

public class MapperGenerator {

    private static final Set<Class<?>> GENERATED_MAPPERS = new HashSet<>();

    public static void generate(Class<?> clazz, File outputDir, ClassLoader loader) throws Exception {
        GENERATED_MAPPERS.clear();
        outputDir.mkdirs();
        generateMapper(clazz, outputDir, loader);
    }

    private static void generateMapper(Class<?> clazz, File outputDir, ClassLoader loader) throws Exception {
        if (clazz.isEnum() || GENERATED_MAPPERS.contains(clazz)) return;
        GENERATED_MAPPERS.add(clazz);
        System.out.println("Generating mapper for class : " + clazz.getName());

        String mapperName = clazz.getSimpleName() + "Mapper";
        String packageName = clazz.getPackageName();
        String dtoName = clazz.getSimpleName();

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import ").append(clazz.getName()).append(";\n");
        sb.append("import org.apache.avro.generic.GenericRecord;\n");
        sb.append("import org.mapstruct.*;\n");
        sb.append("import java.util.*;\n\n");

        sb.append("@Mapper(componentModel = \"spring\")\n");
        sb.append("public interface ").append(mapperName).append(" {\n\n");

        // --- toRecord() method ---
        sb.append("    @Mappings({\n");
        boolean hasMappings = false;
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                resolveClass(field.getGenericType(), loader);
                if (hasMappings) sb.append(",\n");
                sb.append(generateMappingAnnotation(field, true));
                hasMappings = true;
            } catch (Exception e) {
                System.err.println("⚠ Warning: Could not resolve field " + field.getName() +
                        " in " + clazz.getName() + ". Skipping. Error: " + e.getMessage());
            }
        }

        if (!hasMappings) {
            System.out.println("⚠ No mappable fields found for " + clazz.getName() + ". Skipping mapper generation.");
            return;
        }

        sb.append("\n    })\n");
        sb.append("    GenericRecord toRecord(").append(dtoName).append(" dto);\n\n");

        // --- fromRecord() method ---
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
                System.err.println("⚠ Warning: Could not resolve field " + field.getName() +
                        " in " + clazz.getName() + ". Skipping. Error: " + e.getMessage());
            }
        }

        sb.append("\n    })\n");
        sb.append("    ").append(dtoName).append(" fromRecord(GenericRecord record);\n\n");

        // Generate conversion methods for enums and date/time fields
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            String conversion = getConversionMethod(field, loader);
            if (conversion != null) sb.append(conversion).append("\n");
        }

        // Recursively generate mappers for nested DTOs
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                Class<?> fieldClass = resolveClass(field.getGenericType(), loader);
                if (!fieldClass.isPrimitive() && !fieldClass.getName().startsWith("java.") && !fieldClass.isEnum()) {
                    generateMapper(fieldClass, outputDir, loader);
                }
            } catch (Exception e) {
                System.err.println("⚠ Warning: Could not generate mapper for field " + field.getName() +
                        " in " + clazz.getName() + ". Skipping nested mapper.");
            }
        }

        sb.append("}\n");

        // Write mapper to file
        File outFile = new File(outputDir, mapperName + ".java");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(sb.toString());
        }
    }

    private static String generateMappingAnnotation(Field field, boolean toRecord) {
        String fieldName = field.getName();
        String sanitizedField = sanitizeName(fieldName);
        Class<?> type = field.getType();

        String annotation = "        @Mapping(target = \"" + sanitizedField + "\", source = \"" + fieldName + "\"";

        if (type.isEnum()) {
            annotation += ", qualifiedByName = \"" + (toRecord ? "to" : "from") + type.getSimpleName() + "\")";
        } else if (type == java.time.LocalDate.class) {
            annotation += ", qualifiedByName = \"" + (toRecord ? "toLocalDate" : "fromLocalDate") + "\")";
        } else if (type == java.time.LocalDateTime.class) {
            annotation += ", qualifiedByName = \"" + (toRecord ? "toLocalDateTime" : "fromLocalDateTime") + "\")";
        } else {
            annotation += ")";
        }

        return annotation;
    }

    private static String getConversionMethod(Field field, ClassLoader loader) {
        Class<?> type = resolveClass(field.getGenericType(), loader);

        if (type.isEnum()) {
            String enumName = type.getSimpleName();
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
        } else if (type == java.time.LocalDate.class) {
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
        } else if (type == java.time.LocalDateTime.class) {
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

    private static Class<?> resolveClass(Type type, ClassLoader loader) {
        try {
            if (type == null) return Object.class;

            if (type instanceof ParameterizedType) {
                return resolveClass(((ParameterizedType) type).getRawType(), loader);
            }
            if (type instanceof Class<?>) return (Class<?>) type;
            if (type instanceof TypeVariable<?> || type instanceof WildcardType) return Object.class;

            String typeName = type.getTypeName();

            // Try classloader first
            try {
                return Class.forName(typeName, true, loader);
            } catch (ClassNotFoundException e) {
                // Try inner class replacement
                int lastDot = typeName.lastIndexOf('.');
                while (lastDot > 0) {
                    String innerName = typeName.substring(0, lastDot) + "$" + typeName.substring(lastDot + 1);
                    try {
                        return Class.forName(innerName, true, loader);
                    } catch (ClassNotFoundException ignored) {}
                    lastDot = typeName.lastIndexOf('.', lastDot - 1);
                }
                throw e;
            }
        } catch (Exception e) {
            System.err.println("⚠ Could not resolve type " + type.getTypeName() + ". Using Object.");
            return Object.class;
        }
    }

    private static String sanitizeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_]", "_");
    }
}