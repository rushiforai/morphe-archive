package android.os.storage;

import java.io.File;

public class StorageVolume {
    public boolean isPrimary() { return true; }
    public boolean isRemovable() { return false; }
    public String getState() { return "mounted"; }
    public String getUuid() { return null; }
    public String getDescription(android.content.Context ctx) { return "Volume"; }
    public File getDirectory() { return null; }
}
