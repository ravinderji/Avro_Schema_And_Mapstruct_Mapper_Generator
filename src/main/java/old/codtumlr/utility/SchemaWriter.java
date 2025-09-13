package old.codtumlr.utility;

import org.apache.avro.Schema;
import org.apache.avro.reflect.ReflectData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class SchemaWriter {
    private final Path outRoot;


    public SchemaWriter(Path outRoot) {
        this.outRoot = outRoot;
    }


    public static Schema generateSchemaForClass(Class<?> clazz) {
        return ReflectData.get().getSchema(clazz);
    }


    public void writeSchema(Class<?> clazz, Schema schema) throws IOException {
        Path target = outRoot.resolve("avro")
                .resolve(clazz.getPackageName().replace('.', '/'))
                .resolve(clazz.getSimpleName() + ".avsc");
        Files.createDirectories(target.getParent());
        Files.writeString(target, schema.toString(true));
    }
}