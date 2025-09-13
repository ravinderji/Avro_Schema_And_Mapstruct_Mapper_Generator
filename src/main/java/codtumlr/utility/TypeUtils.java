package codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class TypeUtils {
    private static final Map<Class<?>, Schema> PRIMITIVE_TYPES = new HashMap<>();
    
    static {
        PRIMITIVE_TYPES.put(String.class, Schema.create(Schema.Type.STRING));
        PRIMITIVE_TYPES.put(Integer.class, Schema.create(Schema.Type.INT));
        PRIMITIVE_TYPES.put(int.class, Schema.create(Schema.Type.INT));
        PRIMITIVE_TYPES.put(Long.class, Schema.create(Schema.Type.LONG));
        PRIMITIVE_TYPES.put(long.class, Schema.create(Schema.Type.LONG));
        PRIMITIVE_TYPES.put(Double.class, Schema.create(Schema.Type.DOUBLE));
        PRIMITIVE_TYPES.put(double.class, Schema.create(Schema.Type.DOUBLE));
        PRIMITIVE_TYPES.put(Float.class, Schema.create(Schema.Type.FLOAT));
        PRIMITIVE_TYPES.put(float.class, Schema.create(Schema.Type.FLOAT));
        PRIMITIVE_TYPES.put(Boolean.class, Schema.create(Schema.Type.BOOLEAN));
        PRIMITIVE_TYPES.put(boolean.class, Schema.create(Schema.Type.BOOLEAN));
        PRIMITIVE_TYPES.put(ByteBuffer.class, Schema.create(Schema.Type.BYTES));
        PRIMITIVE_TYPES.put(byte[].class, Schema.create(Schema.Type.BYTES));
        PRIMITIVE_TYPES.put(BigDecimal.class, Schema.create(Schema.Type.STRING));
        PRIMITIVE_TYPES.put(LocalDate.class, Schema.create(Schema.Type.STRING));
        PRIMITIVE_TYPES.put(LocalDateTime.class, Schema.create(Schema.Type.STRING));
    }

    public static Schema mapToAvroType(Class<?> clazz) {
        // Handle primitive types
        if (PRIMITIVE_TYPES.containsKey(clazz)) {
            return PRIMITIVE_TYPES.get(clazz);
        }

        // Handle enums
        if (clazz.isEnum()) {
            return EnumUtils.createEnumSchema(clazz);
        }

        // Handle arrays
        if (clazz.isArray()) {
            return Schema.createArray(mapToAvroType(clazz.getComponentType()));
        }

        // Handle collections (List, Set, etc.)
        if (Collection.class.isAssignableFrom(clazz)) {
            return Schema.createArray(Schema.create(Schema.Type.STRING));
        }

        // Handle maps
        if (Map.class.isAssignableFrom(clazz)) {
            return Schema.createMap(Schema.create(Schema.Type.STRING));
        }

        // For other custom objects, create a record
        return SchemaBuilder.record(clazz.getSimpleName())
                .namespace(clazz.getPackageName())
                .fields()
                .endRecord();
    }

    public static Schema mapToAvroType(Type type) {
        if (type instanceof Class) {
            return mapToAvroType((Class<?>) type);
        } else if (type instanceof ParameterizedType) {
            ParameterizedType pType = (ParameterizedType) type;
            Class<?> rawType = (Class<?>) pType.getRawType();
            
            // Handle parameterized collections
            if (List.class.isAssignableFrom(rawType) || Collection.class.isAssignableFrom(rawType)) {
                Type elementType = pType.getActualTypeArguments()[0];
                return Schema.createArray(mapToAvroType(elementType));
            }
            
            // Handle parameterized maps
            if (Map.class.isAssignableFrom(rawType)) {
                Type valueType = pType.getActualTypeArguments()[1];
                return Schema.createMap(mapToAvroType(valueType));
            }
            
            // For other parameterized types, use the raw type
            return mapToAvroType(rawType);
        }
        
        // Fallback to string for unknown types
        return Schema.create(Schema.Type.STRING);
    }
}
