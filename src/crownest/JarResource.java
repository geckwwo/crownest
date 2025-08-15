package crownest;

import java.io.File;

public class JarResource {
    public String path;
    public File file;
    public JarResource(String path, File file) {
        this.path = path;
        this.file = file;
    }
}
