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
