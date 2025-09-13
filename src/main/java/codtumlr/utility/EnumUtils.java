package codtumlr.utility;

import org.apache.avro.Schema;

import java.util.ArrayList;
import java.util.List;

public class EnumUtils {
    public static Schema createEnumSchema(Class<?> enumClass) {
        if (!enumClass.isEnum()) {
            throw new IllegalArgumentException("Class " + enumClass.getName() + " is not an enum");
        }

        Object[] enumConstants = enumClass.getEnumConstants();
        List<String> symbols = new ArrayList<>(enumConstants.length);

        for (Object constant : enumConstants) {
            // Use the enum constant name as the symbol
            symbols.add(((Enum<?>) constant).name());
        }

        return Schema.createEnum(
            enumClass.getSimpleName(),
            null, // No doc
            enumClass.getPackage() != null ? enumClass.getPackage().getName() : null,
            symbols
        );
    }
}
