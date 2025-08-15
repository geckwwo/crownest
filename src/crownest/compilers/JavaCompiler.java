package crownest.compilers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Collectors;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import crownest.Crowtools;
import crownest.JarConfig;
import crownest.JarResource;
import crownest.libs.LibraryManager;

public class JavaCompiler {
    public List<File> sourceFiles = new ArrayList<>();
    public List<String> classPath = new ArrayList<>();
    public File outputDir;
    public JarConfig jarConfig;
    public Manifest manifest;
    public static final javax.tools.JavaCompiler nativeCompiler = ToolProvider.getSystemJavaCompiler();

    public JavaCompiler manifest(Manifest manifest) {
        this.manifest = manifest;
        return this;
    }

    public JavaCompiler sourceFile(String file) {
        return sourceFile(new File(file));
    }
    public JavaCompiler sourceFile(File file) {
        sourceFiles.add(file);
        return this;
    }

    public JavaCompiler sourceDir(String dir) {
        return sourceDir(new File(dir));
    }
    public JavaCompiler sourceDir(File dir) {
        sourceFiles.addAll(findJavaFiles(dir));
        return this;
    }

    public JavaCompiler outputDir(String dir) {
        return outputDir(new File(dir));
    }
    public JavaCompiler outputDir(File dir) {
        outputDir = dir;
        return this;
    }

    public JavaCompiler jar(JarConfig jarConfig) {
        this.jarConfig = jarConfig;
        return this;
    }

    public JavaCompiler addLibs(LibraryManager libraryManager) {
        classPath.addAll(libraryManager.getBuildJars().stream().map(f -> f.getAbsolutePath()).toList());
        return this;
    }

    public void build() {
        if(nativeCompiler == null) {
            throw new RuntimeException("No compiler found! Are you using JRE instead of JDK?");
        }

        List<String> opts = new ArrayList<>();
        if(outputDir == null) {
            outputDir = Crowtools.tempDir();
        }
        opts.add("-d");
        opts.add(outputDir.getAbsolutePath());
        opts.add("-cp");
        opts.add(classPath.stream().collect(Collectors.joining(System.getProperty("path.separator"))));
    

        StandardJavaFileManager fileManager = nativeCompiler.getStandardFileManager(null, null, null);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        Iterable<? extends JavaFileObject> compilationUnits =
                fileManager.getJavaFileObjectsFromFiles(sourceFiles);

        javax.tools.JavaCompiler.CompilationTask task = nativeCompiler.getTask(
                null, fileManager, diagnostics, opts, null, compilationUnits
        );

        boolean success = task.call();
        for (Diagnostic<?> d : diagnostics.getDiagnostics()) {
            System.out.println(d.getKind() + ": " +
                    ((JavaFileObject)d.getSource()).getName() + ":" + d.getLineNumber() + " - " + d.getMessage(null));
        }

        try { fileManager.close(); } catch(Exception e) { e.printStackTrace(); }

        if (!success) {
            throw new RuntimeException("Compilation failed!");
        }
        
        try {
            if(jarConfig != null) {
                if(manifest == null) {
                    manifest = new Manifest();
                    manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
                }

                jarConfig.jarFile.getAbsoluteFile().getParentFile().mkdirs();

                // create jar
                try (JarOutputStream jarOut = new JarOutputStream(Files.newOutputStream(jarConfig.jarFile.toPath()), manifest)) {
                    Files.walk(outputDir.toPath()).filter(Files::isRegularFile).forEach(file -> {
                        String entryName = outputDir.toPath().relativize(file).toString().replace("\\", "/");
                        try {
                            jarOut.putNextEntry(new JarEntry(entryName));
                            Files.copy(file, jarOut);
                            jarOut.closeEntry();
                        } catch (IOException e) { throw new UncheckedIOException(e); }
                    });

                    for(JarResource resource : jarConfig.resources) {
                        try {
                            jarOut.putNextEntry(new JarEntry(resource.path));
                            Files.copy(resource.file.toPath(), jarOut);
                            jarOut.closeEntry();
                        } catch (IOException e) { throw new UncheckedIOException(e); }
                    }

                    if(jarConfig.libs.size() > 0) {
                        Set<String> seen = new HashSet<>();

                        for (File jarFile : jarConfig.libs) {
                            try (JarFile jar = new JarFile(jarFile)) {
                                Enumeration<JarEntry> entries = jar.entries();
                                while (entries.hasMoreElements()) {
                                    JarEntry entry = entries.nextElement();
                                    String name = entry.getName();

                                    // skip manifest and duplicates
                                    if (name.startsWith("META-INF") || !seen.add(name)) {
                                        continue;
                                    }

                                    // create new entry in output jar
                                    JarEntry newEntry = new JarEntry(name);
                                    jarOut.putNextEntry(newEntry);

                                    try (InputStream in = jar.getInputStream(entry)) {
                                        in.transferTo(jarOut);
                                    }

                                    jarOut.closeEntry();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static void findJavaFiles(File dir, List<File> result) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {
                findJavaFiles(file, result);
            } else if (file.getName().endsWith(".java")) {
                result.add(file);
            }
        }
    }
    static List<File> findJavaFiles(File dir) {
        List<File> list = new ArrayList<>();
        findJavaFiles(dir, list);
        return list;
    }
}
