package codtumlr.utility;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Command-line interface for generating Avro schemas and MapStruct mappers from Java DTO classes.
 *
 * <p>This is the main entry point for the Avro MapStruct Generator tool. It processes command-line
 * arguments, loads the specified JAR file, and coordinates the generation of Avro schemas and
 * MapStruct mappers.</p>
 *
 * <h2>Example Usage:</h2>
 * <pre>
 * java -jar avro-mapstruct-generator.jar \
 *   --jar=./target/my-dtos.jar \
 *   --packages=com.example.model,com.example.dto \
 *   --classes=com.example.model.User,com.example.dto.Order \
 *   --out=./generated
 * </pre>
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0.0
 * @since 2025-09-14
 */
public class App {

    /**
     * Main method that serves as the entry point for the application.
     *
     * <p>This method processes command-line arguments, loads the specified JAR file, and initiates
     * the generation of Avro schemas and MapStruct mappers.</p>
     *
     * @param args Command-line arguments:
     *             --jar=path/to/your.jar     Path to the JAR file containing DTO classes
     *             --out=output/directory     Output directory for generated files (default: ./generated)
     *             --packages=com.example     Comma-separated list of packages to scan
     *             --classes=com.Example      Comma-separated list of fully qualified class names
     * @throws Exception if an error occurs during processing
     */
    public static void main(String[] args) throws Exception {
        String jarPath = null;
        String packages = null;
        String classes = null;
        String outDir = "./generated";

        // Process command-line arguments
        for (String arg : args) {
            if (arg.startsWith("--jar=")) {
                jarPath = arg.substring("--jar=".length());
            } else if (arg.startsWith("--packages=")) {
                packages = arg.substring("--packages=".length());
            } else if (arg.startsWith("--classes=")) {
                classes = arg.substring("--classes=".length());
            } else if (arg.startsWith("--out=")) {
                outDir = arg.substring("--out=".length());
            }
        }

        // Validate required arguments
        if (jarPath == null) {
            System.err.println("❌ Missing required parameter: --jar=<path-to-jar>");
            System.err.println("Usage: java -jar avro-mapstruct-generator.jar --jar=<path> [--out=<dir>] [--packages=<pkgs>] [--classes=<classes>]");
            System.exit(1);
        }

        // Initialize output directories
        String schemaOutDir = outDir + "/schema";
        String mapperOutDir = outDir + "/mapper";

        System.out.println("🔎 Scanning JAR: " + jarPath);
        System.out.println("📂 Output directory: " + outDir);

        // Create a dedicated ClassLoader for the external JAR
        File jarFile = new File(jarPath);
        if (!jarFile.exists()) {
            System.err.println("❌ JAR file not found: " + jarPath);
            System.exit(1);
        }

        URLClassLoader loader = new URLClassLoader(
                new URL[]{jarFile.toURI().toURL()},
                App.class.getClassLoader()
        );

        // Process packages and classes
        Set<Class<?>> dtoClasses = new HashSet<>();

        // Add classes from specified packages
        if (packages != null && !packages.trim().isEmpty()) {
            for (String pkg : packages.split(",")) {
                if (!pkg.trim().isEmpty()) {
                    dtoClasses.addAll(ClassScanner.scan(jarPath, pkg.trim()));
                }
            }
        }

        // Add specific classes
        if (classes != null && !classes.trim().isEmpty()) {
            for (String className : classes.split(",")) {
                if (!className.trim().isEmpty()) {
                    try {
                        dtoClasses.add(Class.forName(className.trim(), true, loader));
                    } catch (ClassNotFoundException e) {
                        System.err.println("⚠ Class not found: " + className);
                    }
                }
            }
        }

        // If no specific packages or classes, scan all
        if (dtoClasses.isEmpty()) {
            dtoClasses = ClassScanner.scan(jarPath, "");
        }

        System.out.println("👉 Found DTO classes: " + Arrays.toString(dtoClasses.toArray()));

        // Create output directories
        File outputDir = new File(outDir);
        File schemaOutputDir = new File(schemaOutDir);
        File mapperOutputDir = new File(mapperOutDir);

        if (!outputDir.exists()) outputDir.mkdirs();
        if (!schemaOutputDir.exists()) schemaOutputDir.mkdirs();
        if (!mapperOutputDir.exists()) mapperOutputDir.mkdirs();

        // Generate schemas and mappers for each DTO class
        for (Class<?> dtoClass : dtoClasses) {
            try {
                System.out.println("\n🔧 Processing: " + dtoClass.getName());

                // Generate Avro schema
                AvroSchemaGenerator.generate(dtoClass, schemaOutputDir);

                // Generate MapStruct mapper
                MapperGenerator.generate(dtoClass, mapperOutputDir, loader);

                System.out.println("✅ Generated for " + dtoClass.getName());
            } catch (Exception e) {
                System.err.println("❌ Failed for " + dtoClass.getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("\n✨ Generation complete!");
        System.out.println("📁 Schema files: " + schemaOutputDir.getAbsolutePath());
        System.out.println("📁 Mapper files: " + mapperOutputDir.getAbsolutePath());
    }
}
