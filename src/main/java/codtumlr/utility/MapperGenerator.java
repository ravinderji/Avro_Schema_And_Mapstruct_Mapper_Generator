package codtumlr.utility;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

public class MapperGenerator {

    public static void generate(Class<?> clazz, File outputDir) throws Exception {
        // Skip generation for enum types
        if (clazz.isEnum()) {
            System.out.println("⚠ Skipping enum mapper generation for " + clazz.getName() +
                    ". Use @Named methods in DTO mapper instead.");
            return;
        }

        String mapperName = clazz.getSimpleName() + "Mapper";
        String packageName = clazz.getPackageName();
        String dtoName = clazz.getSimpleName();

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import org.apache.avro.generic.GenericRecord;\n");
        sb.append("import org.mapstruct.*;\n");
        sb.append("import java.util.*;\n\n");
        sb.append("@Mapper(componentModel = \"spring\")\n");
        sb.append("public interface ").append(mapperName).append(" {\n\n");

        // --- toRecord() method ---
        sb.append("    @Mappings({\n");
        for (Field field : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            sb.append(generateMappingAnnotation(field, true)).append(",\n");
        }
        sb.append("    })\n");
        sb.append("    GenericRecord toRecord(").append(dtoName).append(" dto);\n\n");

        // --- fromRecord() method ---
        sb.append("    @Mappings({\n");
        for (Field field : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            sb.append(generateMappingAnnotation(field, false)).append(",\n");
        }
        sb.append("    })\n");
        sb.append("    ").append(dtoName).append(" fromRecord(GenericRecord record);\n\n");

        // --- Conversion methods ---
        for (Field field : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            String conversion = getConversionMethod(field);
            if (conversion != null) {
                sb.append(conversion).append("\n");
            }
        }

        sb.append("}\n");

        // Write to file
        outputDir.mkdirs();
        File outFile = new File(outputDir, mapperName + ".java");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(sb.toString());
        }
    }

    private static String generateMappingAnnotation(Field field, boolean toRecord) {
        String fieldName = field.getName();
        Class<?> type = field.getType();
        String annotation = "        @Mapping(target = \"" + fieldName + "\", source = \"" + fieldName + "\"";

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

    private static String getConversionMethod(Field field) {
        Class<?> type = field.getType();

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

        // For nested DTOs or collections, you can add custom logic here if needed
        return null;
    }
}