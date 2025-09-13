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

public class ClassScanner {

    public static Set<Class<?>> scan(String jarPath, String packageOrClass) throws IOException {
        File jarFile = new File(jarPath);
        if (!jarFile.exists() || !jarFile.isFile()) {
            throw new IOException("Invalid JAR file: " + jarPath);
        }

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

                    boolean match =
                            packageOrClass.equals(className) ||
                                    className.startsWith(packageOrClass + ".");

                    if (match) {
                        try {
                            classes.add(loader.loadClass(className));
                        } catch (Throwable ex) {
                            System.err.println("⚠ Skipping " + className + ": " + ex.getMessage());
                        }
                    }
                }
            }
        }
        return classes;
    }
}
