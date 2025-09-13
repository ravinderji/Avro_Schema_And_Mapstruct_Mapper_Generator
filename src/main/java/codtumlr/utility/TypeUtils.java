package codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;

import java.util.List;

public class TypeUtils {

    public static Schema mapToAvroType(Class<?> type) {
        if (type.equals(String.class)) {
            return Schema.create(Schema.Type.STRING);
        } else if (type.equals(int.class) || type.equals(Integer.class)) {
            return Schema.create(Schema.Type.INT);
        } else if (type.equals(long.class) || type.equals(Long.class)) {
            return Schema.create(Schema.Type.LONG);
        } else if (type.equals(double.class) || type.equals(Double.class)) {
            return Schema.create(Schema.Type.DOUBLE);
        } else if (type.equals(float.class) || type.equals(Float.class)) {
            return Schema.create(Schema.Type.FLOAT);
        } else if (type.equals(boolean.class) || type.equals(Boolean.class)) {
            return Schema.create(Schema.Type.BOOLEAN);
        } else if (type.equals(byte[].class)) {
            return Schema.create(Schema.Type.BYTES);
        } else if (List.class.isAssignableFrom(type)) {
            return Schema.createArray(Schema.create(Schema.Type.STRING));
        } else {
            // Nested DTO stub
            return SchemaBuilder.record(type.getSimpleName())
                    .namespace(type.getPackageName())
                    .fields().endRecord();
        }
    }
}
