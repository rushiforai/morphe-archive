package android.content.res;

/** Stub resources fixture for host regression checks without an Android runtime. */
public class Resources {
    /** Resolves the two names the settings row looks up, with ids from the 5.1.1 resource table. */
    public int getIdentifier(String name, String defType, String defPackage) {
        if ("ic_cloud_upload".equals(name) && "drawable".equals(defType)) return 0x7f080125;
        if ("preference_segmented".equals(name) && "layout".equals(defType)) return 0x7f0d0151;
        return 0;
    }
}
