package old.codtumlr.utility;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassScanner {

    /**
     * Scan for DTO classes in either a package or a jar file.
     *
     * @param targetDir path to compiled classes or jars (e.g. ./target/classes)
     * @param packageOrJar package name (e.g. com.example.model) OR jar file path (e.g. ./target/example.jar)
     */
    public static Set<Class<?>> scan(String targetDir, String packageOrJar) throws IOException, ClassNotFoundException {
        Set<Class<?>> classes = new HashSet<>();

        File file = new File(packageOrJar);
        if (file.exists() && file.isFile() && file.getName().endsWith(".jar")) {
            classes.addAll(scanJar(file));
        } else {
            classes.addAll(scanPackage(targetDir, packageOrJar));
        }

        // ✅ filter only DTO-like classes
        Set<Class<?>> filtered = new HashSet<>();
        for (Class<?> clazz : classes) {
            if (isDtoClass(clazz)) {
                filtered.add(clazz);
            } else {
                System.out.println("⚠ Skipping non-DTO: " + clazz.getName());
            }
        }
        return filtered;
    }

    /**
     * Scan classes from a JAR file.
     */
    private static Set<Class<?>> scanJar(File jarFile) throws IOException, ClassNotFoundException {
        Set<Class<?>> classes = new HashSet<>();
        try (JarFile jar = new JarFile(jarFile);
             URLClassLoader loader = new URLClassLoader(new URL[]{jarFile.toURI().toURL()},
                     Thread.currentThread().getContextClassLoader())) {

            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();

                if (name.endsWith(".class") && !name.contains("$")) {
                    String className = name.replace("/", ".").substring(0, name.length() - 6);
                    try {
                        classes.add(loader.loadClass(className));
                    } catch (Throwable ex) {
                        System.err.println("⚠ Skipping " + className + " (could not load: " + ex.getMessage() + ")");
                    }
                }
            }
        }
        return classes;
    }

    /**
     * Scan classes from a given package inside target/classes.
     */
    private static Set<Class<?>> scanPackage(String targetDir, String packageName) throws IOException, ClassNotFoundException {
        Set<Class<?>> classes = new HashSet<>();
        String path = packageName.replace('.', '/');
        File packageDir = new File(targetDir, path);

        if (!packageDir.exists() || !packageDir.isDirectory()) {
            throw new IOException("Package directory not found: " + packageDir.getAbsolutePath());
        }

        URL[] urls = {new File(targetDir).toURI().toURL()};
        try (URLClassLoader loader = new URLClassLoader(urls, Thread.currentThread().getContextClassLoader())) {
            findClassesInDir(packageDir, packageName, loader, classes);
        }

        return classes;
    }

    private static void findClassesInDir(File dir, String packageName, ClassLoader loader, Set<Class<?>> classes)
            throws ClassNotFoundException {
        for (File file : dir.listFiles()) {
            if (file.isDirectory()) {
                findClassesInDir(file, packageName + "." + file.getName(), loader, classes);
            } else if (file.getName().endsWith(".class") && !file.getName().contains("$")) {
                String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                try {
                    classes.add(loader.loadClass(className));
                } catch (Throwable ex) {
                    System.err.println("⚠ Skipping " + className + " (could not load: " + ex.getMessage() + ")");
                }
            }
        }
    }

    /**
     * Filter heuristic: DTOs are plain POJOs
     */
    private static boolean isDtoClass(Class<?> clazz) {
        // Exclude interfaces, abstract classes, enums, annotations
        if (clazz.isInterface()
                || Modifier.isAbstract(clazz.getModifiers())
                || clazz.isEnum()
                || clazz.isAnnotation()) {
            return false;
        }

        // Exclude common non-DTOs (spring beans, configs, exceptions, utils)
        String name = clazz.getName().toLowerCase();
        if (name.contains("config")
                || name.contains("controller")
                || name.contains("service")
                || name.contains("repository")
                || name.contains("exception")
                || name.contains("util")
                || name.contains("test")) {
            return false;
        }

        // DTO heuristic: must have at least 1 declared field
        return clazz.getDeclaredFields().length > 0;
    }
}
