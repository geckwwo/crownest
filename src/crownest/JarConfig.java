package crownest;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import crownest.libs.LibraryManager;

public class JarConfig {
    public List<File> libs = new ArrayList<>();
    public List<JarResource> resources = new ArrayList<>();
    public File jarFile;

    public JarConfig(String outPath) {
        this(new File(outPath));
    }
    public JarConfig(File outFile) {
        this.jarFile = outFile;
    }

    public JarConfig addLibs(LibraryManager manager) {
        this.libs.addAll(manager.getPackJars());
        return this;
    }

    public JarConfig resource(JarResource... resources) {
        this.resources.addAll(Arrays.asList(resources));
        return this;
    }
}
