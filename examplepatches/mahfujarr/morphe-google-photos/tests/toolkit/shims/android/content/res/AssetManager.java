package android.content.res;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

public class AssetManager {
    private final File assetsRoot;

    public AssetManager(File assetsRoot) {
        this.assetsRoot = assetsRoot;
    }

    public InputStream open(String fileName) throws IOException {
        File f = new File(assetsRoot, fileName);
        if (!f.exists()) {
            throw new FileNotFoundException("Mock asset not found: " + f.getAbsolutePath());
        }
        return new FileInputStream(f);
    }
}
