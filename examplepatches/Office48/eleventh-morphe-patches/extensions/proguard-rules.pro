# Wajib agar R8 tidak menghapus / meng-inline method yang dipanggil dari Smali patch.
-keep class com.inc.eleventh.extension.LocationHelper {
    public static void setBaseLat(double);
    public static void setBaseLon(double);
    public static double getBaseLat();
    public static double getBaseLon();
    public static double getRadius();
    public static double getLat(android.location.Location);
    public static double getLon(android.location.Location);
    public static float getAccuracy();
}

-keep class com.inc.eleventh.extension.DeviceSyncHelper {
    public static void sync(android.content.Context);
    public static void injectDeviceData(java.util.HashMap);
}

-keep class com.inc.eleventh.extension.PresensiPickerHelper {
    public static *;
    public <init>(...);
}

-keep class com.inc.eleventh.extension.PresensiPickerHelper {
    public static void showPicker(android.app.Activity);
    public static void showPicker(android.app.Activity, java.lang.String, boolean); #tambahan deepseek
    public static byte[] processGalleryResult(android.content.Context, android.content.Intent);
}