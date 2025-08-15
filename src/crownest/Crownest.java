package crownest;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;

import crownest.cmdargs.CmdArgs;
import crownest.cmdargs.OptionalPositional;
import crownest.compilers.JavaCompiler;

public class Crownest {
    public static final int HELLO = 69;
    static URLClassLoader classLoader = new URLClassLoader(new URL[]{}, Crownest.class.getClassLoader());

    public static void main(String[] args) throws Exception {
        CmdArgs cArgs = new CmdArgs();

        OptionalPositional taskName = cArgs.addOptionalPositional("taskName");

        cArgs.parse(args);
        runTask(taskName.getOr("Main"));

        classLoader.close();
    }

    public static void runTask(String taskName) {
        try {
            File taskDir = new File(".", "crowbuild");
            if(!taskDir.exists()) {
                taskDir.mkdirs();
            }

            File task = new File(taskDir, taskName + ".java");
            if(!task.exists()) {
                throw new RuntimeException("No such task " + taskName);
            }

            JavaCompiler compiler = new JavaCompiler();
            compiler.classPath.add(new java.io.File(
                Crownest.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()
            ).getPath());
            File classDir = Files.createTempDirectory("crownest_classgen_").toFile();
            classDir.deleteOnExit();

            compiler.outputDir(classDir);
            compiler.sourceFile(task);
            compiler.build();

            classLoader = new URLClassLoader(new URL[] {
                classDir.toURI().toURL()
            }, classLoader);

            Class<?> taskClass = classLoader.loadClass("crowbuild." + taskName);

            Method taskRun = taskClass.getMethod("run");
            try {
                taskRun.invoke(null, new Object[]{});
            } catch(InvocationTargetException e) {
                e.getCause().printStackTrace();
                System.exit(1);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}