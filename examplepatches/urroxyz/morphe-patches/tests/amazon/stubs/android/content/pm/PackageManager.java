package android.content.pm;
public class PackageManager {
    public static final int PERMISSION_GRANTED = 0, GET_PERMISSIONS = 4096;
    public static class NameNotFoundException extends Exception {}
    public PackageInfo info = new PackageInfo();
    public PackageInfo getPackageInfo(String name, int flags) throws NameNotFoundException { return info; }
}
