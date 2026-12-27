package android.content;
public interface SharedPreferences {
    String getString(String key,String fallback);
    boolean getBoolean(String key,boolean fallback);
}
