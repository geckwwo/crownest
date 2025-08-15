package crownest;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

public class Crowtools {
    public static interface RunnableException {
        public void run() throws Exception;
    }
    public static void rethrow(RunnableException re) {
        try {
            re.run();
        } catch(Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static File tempDir() {
        return tempDir("temp");
    }
    public static File tempDir(String prefix) {
        try {
            return Files.createTempDirectory(prefix).toFile();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static class ManifestBuilder {
        Manifest mf;
        private ManifestBuilder() {
            mf = new Manifest();
            mf.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        }

        public ManifestBuilder mainClass(String name) {
            mf.getMainAttributes().put(Attributes.Name.MAIN_CLASS, name);
            return this;
        }

        public ManifestBuilder put(Object propertyName, Object data) {
            mf.getMainAttributes().put(propertyName, data);
            return this;
        }

        public Manifest build() {
            return mf;
        }
    }

    public static ManifestBuilder manifest() {
        return new ManifestBuilder();
    }

    public static Process run(String... args) {
        try {
            ProcessBuilder pb = new ProcessBuilder(args); // command + args
            pb.redirectErrorStream(true); // merge stdout & stderr
            Process p = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }

            return p;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
