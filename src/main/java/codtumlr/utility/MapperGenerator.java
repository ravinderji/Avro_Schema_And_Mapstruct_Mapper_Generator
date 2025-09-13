package codtumlr.utility;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;

public class MapperGenerator {

    public static void generate(Class<?> clazz, File outputDir) throws Exception {
        String mapperName = clazz.getSimpleName() + "Mapper";
        String packageName = clazz.getPackageName();

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import org.apache.avro.generic.GenericRecord;\n");
        sb.append("import org.mapstruct.*;\n\n");
        sb.append("@Mapper\n");
        sb.append("public interface ").append(mapperName).append(" {\n\n");

        // DTO → GenericRecord
        sb.append("    @Mapping(target = \"\", ignore = true)\n");
        sb.append("    GenericRecord toRecord(").append(clazz.getSimpleName()).append(" dto);\n\n");

        // GenericRecord → DTO
        sb.append("    @Mapping(target = \"\", ignore = true)\n");
        sb.append("    ").append(clazz.getSimpleName()).append(" fromRecord(GenericRecord record);\n\n");

        // Explicit field-level notes
        for (Field field : clazz.getDeclaredFields()) {
            sb.append("    // Map field: ").append(field.getName())
                    .append(" (").append(field.getType().getSimpleName()).append(")\n");
        }

        sb.append("}\n");

        File outFile = new File(outputDir, mapperName + ".java");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(sb.toString());
        }
    }
}
