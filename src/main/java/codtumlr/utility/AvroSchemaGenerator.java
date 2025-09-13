package codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;
import org.apache.avro.reflect.AvroName;
import codtumlr.utility.EnumUtils; // Added import for EnumUtils
import codtumlr.utility.TypeUtils; // Added import for TypeUtils

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

public class AvroSchemaGenerator {
    private static final Set<Class<?>> PROCESSED_CLASSES = new HashSet<>();
    private static final Map<String, Schema> SCHEMA_CACHE = new HashMap<>();

    public static void generate(Class<?> clazz, File outputDir) throws Exception {
        PROCESSED_CLASSES.clear();
        SCHEMA_CACHE.clear();
        
        Schema schema = buildSchema(clazz);
        
        // Write the schema to a file
        outputDir.mkdirs();
        File outFile = new File(outputDir, clazz.getSimpleName() + ".avsc");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(schema.toString(true)); // pretty print
        }
    }

    private static Schema buildSchema(Class<?> clazz) {
        // Check if we've already processed this class to handle circular references
        String className = clazz.getName();
        if (SCHEMA_CACHE.containsKey(className)) {
            return SCHEMA_CACHE.get(className);
        }

        // For enums, handle specially
        if (clazz.isEnum()) {
            return EnumUtils.createEnumSchema(clazz);
        }

        // Mark this class as being processed to handle circular references
        PROCESSED_CLASSES.add(clazz);
        
        // Create a placeholder schema to break circular references
        SchemaBuilder.RecordBuilder<Schema> recordBuilder = SchemaBuilder.record(clazz.getSimpleName());
        Schema emptySchema = SchemaBuilder.record(clazz.getSimpleName())
                .namespace(clazz.getPackageName())
                .fields()
                .endRecord();
        SCHEMA_CACHE.put(className, emptySchema);
        
        // Now build the actual schema
        SchemaBuilder.FieldAssembler<Schema> fields = recordBuilder.namespace(clazz.getPackageName()).fields();
        
        // Process all non-static fields
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // Skip static fields
            }
            
            // Skip fields that would cause circular references
            if (PROCESSED_CLASSES.contains(field.getType())) {
                continue;
            }
            
            try {
                Schema fieldSchema = TypeUtils.mapToAvroType(field.getType());
                fields.name(field.getName()).type(fieldSchema).noDefault();
            } catch (Exception e) {
                System.err.println("⚠️ Warning: Could not process field " + field.getName() + 
                                 " in class " + clazz.getName() + ": " + e.getMessage());
            }
        }
        
        // Finalize the schema
        Schema schema = fields.endRecord();
        SCHEMA_CACHE.put(className, schema);
        return schema;
    }
}