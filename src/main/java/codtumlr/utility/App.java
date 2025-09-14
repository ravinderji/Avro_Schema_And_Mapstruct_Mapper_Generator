package codtumlr.utility;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * CLI entrypoint for schema + mapper generation.
 *
 * Example usage:
 *
 * java -jar avro-mapstruct-generator.jar \
 *   --jar=./target/my-dtos.jar \
 *   --packages=com.example.model,com.example.dto \
 *   --classes=com.example.model.User,com.example.dto.Order \
 *   --out=./generated \
 *   --schemaFlavor=INLINE|STANDALONE|BOTH
 */
public class App {

    // Default: generate both inline and standalone enums
    //public static String SCHEMA_FLAVOR = "BOTH";

    public static void main(String[] args) throws Exception {
        String jarPath = null;
        String packages = null;
        String classes = null;
        String outDir = "./generated";


        // Parse CLI arguments
        for (String arg : args) {
            if (arg.startsWith("--jar=")) jarPath = arg.substring("--jar=".length());
            else if (arg.startsWith("--packages=")) packages = arg.substring("--packages=".length());
            else if (arg.startsWith("--classes=")) classes = arg.substring("--classes=".length());
            else if (arg.startsWith("--out=")) outDir = arg.substring("--out=".length());
            //else if (arg.startsWith("--schemaFlavor=")) SCHEMA_FLAVOR = arg.substring("--schemaFlavor=".length()).toUpperCase();
        }

        String schemaOutDir = outDir+"/schema";
        String mapperOutDir = outDir+"/mapper";

        if (jarPath == null) {
            System.err.println("❌ Missing required parameter: --jar=<path-to-jar>");
            System.exit(1);
        }

        File jarFile = new File(jarPath);
        if (!jarFile.exists()) {
            System.err.println("❌ JAR file not found: " + jarPath);
            System.exit(1);
        }

        System.out.println("🔎 Scanning JAR: " + jarPath);
        //System.out.println("💠 Schema flavor: " + SCHEMA_FLAVOR);

        // Create a dedicated ClassLoader for the external JAR
        URLClassLoader loader = new URLClassLoader(new URL[]{jarFile.toURI().toURL()}, App.class.getClassLoader());

        Set<Class<?>> dtoClasses = new HashSet<>();

        // Scan packages
        if (packages != null && !packages.isEmpty()) {
            for (String pkg : packages.split(",")) {
                pkg = pkg.trim();
                if (!pkg.isEmpty()) {
                    dtoClasses.addAll(ClassScanner.scan(jarPath, pkg));
                }
            }
        }

        // Scan specific classes
        if (classes != null && !classes.isEmpty()) {
            for (String fqcn : classes.split(",")) {
                fqcn = fqcn.trim();
                if (!fqcn.isEmpty()) {
                    dtoClasses.addAll(ClassScanner.scan(jarPath, fqcn));
                }
            }
        }

        if (dtoClasses.isEmpty()) {
            System.err.println("⚠ No DTO classes found.");
            System.exit(0);
        }

        System.out.println("👉 Found DTO classes: " + Arrays.toString(dtoClasses.toArray()));

        File outputDir = new File(outDir);
        File schemaOutputDir = new File(schemaOutDir);
        File mapperOutputDir = new File(mapperOutDir);
        if (!outputDir.exists()) outputDir.mkdirs();
        if (!schemaOutputDir.exists()) schemaOutputDir.mkdirs();
        if (!mapperOutputDir.exists()) mapperOutputDir.mkdirs();

        // Generate Avro schema and MapStruct mappers
        for (Class<?> dtoClass : dtoClasses) {
            try {
                AvroSchemaGenerator.generate(dtoClass, schemaOutputDir);
                MapperGenerator.generate(dtoClass, mapperOutputDir, loader);
                System.out.println("✅ Generated for " + dtoClass.getName());
            } catch (Exception e) {
                System.err.println("❌ Failed for " + dtoClass.getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("🎉 Code generation complete. Output in: " + outputDir.getAbsolutePath());
    }
}
