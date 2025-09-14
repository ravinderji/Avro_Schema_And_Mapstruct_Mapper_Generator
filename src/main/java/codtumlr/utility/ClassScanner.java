package codtumlr.utility;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Utility class for scanning JAR files to find and load classes.
 *
 * <p>This class provides functionality to scan JAR files for classes within specific packages
 * or load specific classes by their fully-qualified names. It's particularly useful for
 * discovering and loading DTO classes for schema generation.</p>
 *
 * <h2>Usage Example:</h2>
 * <pre>
 * // Scan for all classes in a package
 * Set<Class<?>> classes = ClassScanner.scan("path/to/your.jar", "com.example.dto");
 *
 * // Load specific classes
 * Set<Class<?>> specificClasses = ClassScanner.scan("path/to/your.jar", "com.example.dto.User");
 * </pre>
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0.0
 * @since 2025-09-14
 */
public class ClassScanner {

    /**
     * Scans a JAR file for classes within a specified package or loads a specific class.
     *
     * <p>This method can be used in two ways:
     * <ol>
     *   <li>To scan for all classes in a package: provide a package name (e.g., "com.example.dto")</li>
     *   <li>To load a specific class: provide a fully-qualified class name (e.g., "com.example.dto.User")</li>
     * </ol>
     * </p>
     *
     * @param jarPath    Path to the JAR file to scan
     * @param pkgOrClass Package name (e.g., "com.example.dto") or fully-qualified class name (e.g., "com.example.dto.User")
     * @return Set of loaded Class objects matching the criteria
     * @throws IOException              if there's an error reading the JAR file
     * @throws ClassNotFoundException   if a specified class cannot be found or loaded
     * @throws IllegalArgumentException if the JAR file doesn't exist
     */
    public static Set<Class<?>> scan(String jarPath, String pkgOrClass)
            throws IOException, ClassNotFoundException {

        Set<Class<?>> classes = new HashSet<>();
        if (pkgOrClass == null || pkgOrClass.trim().isEmpty()) {
            throw new IllegalArgumentException("Package or class name cannot be null or empty");
        }

        File jarFile = new File(jarPath);
        if (!jarFile.exists()) {
            throw new IOException("JAR file not found: " + jarPath);
        }

        try (JarFile jar = new JarFile(jarFile)) {
            URL[] urls = {jarFile.toURI().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, ClassScanner.class.getClassLoader())) {

                // If it's a fully qualified class name (contains no wildcards and has at least one dot)
                if (!pkgOrClass.endsWith(".*") && pkgOrClass.contains(".")) {
                    try {
                        Class<?> clazz = loader.loadClass(pkgOrClass);
                        classes.add(clazz);
                        return classes;
                    } catch (ClassNotFoundException e) {
                        // If class not found, try scanning the package
                        return scanPackage(jar, loader, pkgOrClass.substring(0, pkgOrClass.lastIndexOf('.')));
                    }
                }

                // If it's a package name (possibly with wildcard)
                return scanPackage(jar, loader, pkgOrClass);
            }
        }
    }

    /**
     * Scans a JAR file for classes within a specified package.
     *
     * @param jar    The JAR file to scan
     * @param loader The class loader to use for loading classes
     * @param pkg    The package name to scan (can include wildcards)
     * @return Set of loaded Class objects within the specified package
     * @throws ClassNotFoundException if a class cannot be loaded
     * @throws IOException            if there's an error reading the JAR file
     */
    private static Set<Class<?>> scanPackage(JarFile jar, ClassLoader loader, String pkg)
            throws ClassNotFoundException, IOException {

        Set<Class<?>> classes = new HashSet<>();
        String packagePath = pkg.replace('.', '/');

        Enumeration<JarEntry> entries = jar.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();

            // Skip directories and non-class files
            if (name.endsWith("/") || !name.endsWith(".class")) {
                continue;
            }

            // Check if the class is in the specified package
            if (name.startsWith(packagePath) || pkg.equals("*") || pkg.endsWith(".*")) {
                String className = name
                        .replace("/", ".")
                        .substring(0, name.length() - 6); // Remove ".class"

                try {
                    Class<?> clazz = loader.loadClass(className);
                    classes.add(clazz);
                } catch (NoClassDefFoundError | ClassNotFoundException e) {
                    System.err.println(" Could not load class: " + className + ". Skipping...");
                }
            }
        }

        return classes;
    }
}
