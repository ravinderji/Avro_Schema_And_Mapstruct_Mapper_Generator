package codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;

public class AvroSchemaGenerator {

    public static void generate(Class<?> clazz, File outputDir) throws Exception {
        Schema schema = buildSchema(clazz);

        File outFile = new File(outputDir, clazz.getSimpleName() + ".avsc");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(schema.toString(true)); // pretty print
        }
    }

    private static Schema buildSchema(Class<?> clazz) {
        SchemaBuilder.RecordBuilder<Schema> record = SchemaBuilder.record(clazz.getSimpleName());
        SchemaBuilder.FieldAssembler<Schema> fields = record.namespace(clazz.getPackageName()).fields();

        for (Field field : clazz.getDeclaredFields()) {
            Schema fieldSchema = TypeUtils.mapToAvroType(field.getType());
            fields.name(field.getName()).type(fieldSchema).noDefault();
        }

        return fields.endRecord();
    }
}