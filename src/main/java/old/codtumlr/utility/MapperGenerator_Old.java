package old.codtumlr.utility;

import com.squareup.javapoet.*;
import org.apache.avro.generic.GenericRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import javax.lang.model.element.Modifier;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

public class MapperGenerator_Old {

    /**
     * Generates a MapStruct mapper interface for a given DTO class.
     *
     * @param dtoClass DTO class to generate mapper for
     * @param outputDir directory where mapper file will be generated
     */
    public static void generate(Class<?> dtoClass, File outputDir) throws IOException {
        String dtoName = dtoClass.getSimpleName();
        String mapperName = dtoName + "Mapper";

        // Mapper interface
        TypeSpec.Builder mapperBuilder = TypeSpec.interfaceBuilder(mapperName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(Mapper.class)
                        .addMember("componentModel", "$S", "spring")
                        .build());

        // Static INSTANCE field
        FieldSpec instance = FieldSpec.builder(ClassName.get("", mapperName), "INSTANCE")
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC, Modifier.FINAL)
                .initializer("$T.getMapper($L.class)", Mappers.class, mapperName)
                .build();
        mapperBuilder.addField(instance);

        // fromAvro method
        MethodSpec.Builder fromAvro = MethodSpec.methodBuilder("fromAvro")
                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                .returns(dtoClass)
                .addParameter(GenericRecord.class, "record");

        // toAvro method
        MethodSpec.Builder toAvro = MethodSpec.methodBuilder("toAvro")
                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                .returns(GenericRecord.class)
                .addParameter(dtoClass, "dto");

        // Add @Mapping annotations for each field
        for (Field field : dtoClass.getDeclaredFields()) {
            String fieldName = field.getName();
            String fromExpr = buildFromExpression(field);
            String toExpr = buildToExpression(field);

            fromAvro.addAnnotation(AnnotationSpec.builder(Mapping.class)
                    .addMember("target", "$S", fieldName)
                    .addMember("expression", "$S", fromExpr)
                    .build());

            toAvro.addAnnotation(AnnotationSpec.builder(Mapping.class)
                    .addMember("target", "$S", fieldName)
                    .addMember("expression", "$S", toExpr)
                    .build());
        }

        mapperBuilder.addMethod(fromAvro.build());
        mapperBuilder.addMethod(toAvro.build());

        JavaFile javaFile = JavaFile.builder(dtoClass.getPackageName(), mapperBuilder.build())
                .build();
        javaFile.writeTo(outputDir.toPath());
    }

    private static String buildFromExpression(Field field) {
        String name = field.getName();
        Class<?> type = field.getType();

        if (type.equals(String.class)) {
            return "java(record.get(\"" + name + "\").toString())";
        } else if (type.equals(int.class) || type.equals(Integer.class)) {
            return "java((Integer) record.get(\"" + name + "\"))";
        } else if (type.equals(long.class) || type.equals(Long.class)) {
            return "java((Long) record.get(\"" + name + "\"))";
        } else if (type.equals(boolean.class) || type.equals(Boolean.class)) {
            return "java((Boolean) record.get(\"" + name + "\"))";
        } else {
            // Nested DTO → call its mapper recursively
            return "java(" + type.getSimpleName() + "Mapper.INSTANCE.fromAvro((org.apache.avro.generic.GenericRecord) record.get(\"" + name + "\")))";
        }
    }

    private static String buildToExpression(Field field) {
        String name = field.getName();
        Class<?> type = field.getType();

        if (type.equals(String.class) || type.equals(Integer.class) || type.equals(int.class)
                || type.equals(Long.class) || type.equals(long.class)
                || type.equals(Boolean.class) || type.equals(boolean.class)) {
            return "java(dto." + getterName(field) + "())";
        } else {
            // Nested DTO
            return "java(" + type.getSimpleName() + "Mapper.INSTANCE.toAvro(dto." + getterName(field) + "()))";
        }
    }

    private static String getterName(Field field) {
        String name = field.getName();
        if (field.getType().equals(boolean.class) || field.getType().equals(Boolean.class)) {
            return "is" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        return "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}

