package e.e.a;

import android.content.Context;

// Build-time declarations. Only SettingsValueStyle246 classes go into DEX.
class ThemeRules { static native String mode(String value, boolean material); }
class ThemeChoice { static native String displayName(Context context, String value); }
class CommentOptions {
    static native int value(Context context, String key, int initial, int minimum, int maximum);
    static native String label(int value, String suffix);
}
class NgCommentSettings { static native String lengthSummary(Context context, int value); }
class Revision196 { static native boolean infoLeft(Context context); }
class PanelUi { static native String tr(Context context, String ja, String en, String zh); }
class ListActions {
    static class Action {
        int id;
        Action(android.view.MenuItem item, Runnable run) {}
    }
}
class MenuOptions119 {
    static native android.content.SharedPreferences prefs(Context context);
    static native String key(int id);
}
class Review181 { static native org.json.JSONObject latest(); static native Object field(Object target, String name) throws Exception; }
class DetailData { static native boolean matchesWatch(org.json.JSONObject data, String id); }
class VideoDetails {
    static native void initializeCookies(Context context);
    static native org.json.JSONObject request(String url, String method, boolean authenticated, NetworkTask task);
    static native org.json.JSONObject watchData(org.json.JSONObject data);
    static native void open(Context context, String url);
}
class ChannelPage { static native void launch(Context context, org.json.JSONObject channel); }
class NetworkTask { native void start(java.util.concurrent.ExecutorService executor, Runnable run); }
