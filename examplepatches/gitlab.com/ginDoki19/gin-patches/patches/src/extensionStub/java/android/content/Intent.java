package android.content;

public class Intent {
    public static final String ACTION_GET_CONTENT = "android.intent.action.GET_CONTENT";
    public static final int FLAG_GRANT_READ_URI_PERMISSION = 1;

    public Intent() { throw new RuntimeException(); }
    public Intent(String action) { throw new RuntimeException(); }
    public Intent(Context packageContext, Class<?> cls) { throw new RuntimeException(); }
    public Intent setType(String type) { throw new RuntimeException(); }
    public Intent addFlags(int flags) { throw new RuntimeException(); }
    public android.net.Uri getData() { throw new RuntimeException(); }
    public Intent setPackage(String packageName) { throw new RuntimeException(); }
    public Intent putExtra(String name, int value) { throw new RuntimeException(); }
    public Intent putExtra(String name, boolean value) { throw new RuntimeException(); }
    public Intent putExtra(String name, String value) { throw new RuntimeException(); }
}
