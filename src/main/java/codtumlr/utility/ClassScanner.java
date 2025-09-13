package codtumlr.utility;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassScanner {

    /**
     * Scan a JAR for all classes under a package or a specific fully-qualified class.
     *
     * @param jarPath Path to the JAR
     * @param pkgOrClass Package name (e.g., com.example.dto) or fully-qualified class (e.g., com.example.dto.User)
     * @return Set of loaded Class objects
     * @throws IOException
     * @throws ClassNotFoundException
     */
    public static Set<Class<?>> scan(String jarPath, String pkgOrClass) throws IOException, ClassNotFoundException {
        Set<Class<?>> classes = new HashSet<>();

        File jarFile = new File(jarPath);
        if (!jarFile.exists()) throw new IOException("JAR file not found: " + jarPath);

        try (JarFile jar = new JarFile(jarFile)) {
            URL[] urls = {jarFile.toURI().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, ClassScanner.class.getClassLoader())) {

                boolean isPackage = !pkgOrClass.contains(".");
                String pkgPath = pkgOrClass.replace('.', '/');

                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();

                    if (!name.endsWith(".class")) continue;

                    String className = name.replace('/', '.').replaceAll("\\.class$", "");

                    if (pkgOrClass.equals(className)) {
                        classes.add(loader.loadClass(className));
                    } else if (className.startsWith(pkgOrClass)) {
                        classes.add(loader.loadClass(className));
                    } else if (className.startsWith(pkgPath)) {
                        classes.add(loader.loadClass(className));
                    }
                }
            }
        }

        return classes;
    }
}
