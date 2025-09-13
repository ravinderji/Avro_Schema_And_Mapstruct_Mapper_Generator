package old.codtumlr.utility;


import org.apache.avro.Schema;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Utility methods for generating field mapping expressions.
 */


public class TypeUtils {

    /**
     * Maps a Java type into an Avro schema type.
     * Supports primitives, boxed types, Strings, Lists, Maps, and nested DTOs.
     */
    public static Schema toAvroType(Class<?> type, Map<String, Schema> knownSchemas) {
        if (type.equals(String.class)) {
            return Schema.create(Schema.Type.STRING);
        } else if (type.equals(Integer.class) || type.equals(int.class)) {
            return Schema.create(Schema.Type.INT);
        } else if (type.equals(Long.class) || type.equals(long.class)) {
            return Schema.create(Schema.Type.LONG);
        } else if (type.equals(Boolean.class) || type.equals(boolean.class)) {
            return Schema.create(Schema.Type.BOOLEAN);
        } else if (type.equals(Double.class) || type.equals(double.class)) {
            return Schema.create(Schema.Type.DOUBLE);
        } else if (type.equals(Float.class) || type.equals(float.class)) {
            return Schema.create(Schema.Type.FLOAT);
        } else if (List.class.isAssignableFrom(type)) {
            // Generic collections are erased at runtime → treat as array of strings
            // You can extend this later to inspect generic parameter
            return Schema.createArray(Schema.create(Schema.Type.STRING));
        } else if (Map.class.isAssignableFrom(type)) {
            // Keys must be strings in Avro
            return Schema.createMap(Schema.create(Schema.Type.STRING));
        } else {
            // Assume it's a nested DTO
            String fullName = type.getPackageName() + "." + type.getSimpleName();
            if (knownSchemas.containsKey(fullName)) {
                return Schema.create(Schema.Type.RECORD).getField(fullName).schema();
            } else {
                Schema nested = generateRecordSchema(type, knownSchemas);
                knownSchemas.put(fullName, nested);
                return nested;
            }
        }
    }

    /**
     * Generate a schema for a nested DTO (record).
     */
    private static Schema generateRecordSchema(Class<?> dtoClass, Map<String, Schema> knownSchemas) {
        List<Schema.Field> fields = new ArrayList<>();
        for (var field : dtoClass.getDeclaredFields()) {
            Schema fieldSchema = toAvroType(field.getType(), knownSchemas);
            fields.add(new Schema.Field(field.getName(), fieldSchema, null, (Object) null));
        }
        Schema schema = Schema.createRecord(
                dtoClass.getSimpleName(),
                "Auto-generated schema for " + dtoClass.getName(),
                dtoClass.getPackageName(),
                false
        );
        schema.setFields(fields);
        return schema;
    }

    /**
     * Wrap schema in a union with null → Avro best practice for optional fields.
     */
    public static Schema makeNullable(Schema schema) {
        return Schema.createUnion(Arrays.asList(Schema.create(Schema.Type.NULL), schema));
    }
}
