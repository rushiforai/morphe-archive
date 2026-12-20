package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;


/** The signed-out view's stored preference and its row in {@link TweakboxSettings}. */
@SuppressWarnings("unused")
public final class SignedOutSettings {
    private static final String LOG_TAG = "TweakboxSignedOut";
    private static final String PREFS_NAME = "tweakbox_signed_out_prefs";
    private static final String KEY_AUTO_OPEN_MATURE = "auto_open_mature_signed_out";

    private static volatile Boolean cachedAutoOpenMature;

    private SignedOutSettings() {}

    /** True when the user enabled auto-opening mature (18+) posts in signed-out view. */
    public static boolean isAutoOpenMatureEnabled(Context context) {
        Boolean cached = cachedAutoOpenMature;
        if (cached != null) return cached;
        Context ctx = context != null ? context.getApplicationContext() : SignedOutSession.appContext();
        if (ctx == null) return false;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean enabled = prefs.getBoolean(KEY_AUTO_OPEN_MATURE, false);
        cachedAutoOpenMature = enabled;
        return enabled;
    }

    /** Persists the auto-open mature posts toggle. */
    public static void setAutoOpenMatureEnabled(Context context, boolean enabled) {
        cachedAutoOpenMature = enabled;
        if (!enabled) {
            SignedOutProfile.clear();
            SignedOutCommunity.clear();
            SignedOutEntry.hideBadge();
        }
        Context ctx = context != null ? context.getApplicationContext() : SignedOutSession.appContext();
        if (ctx != null) {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_OPEN_MATURE, enabled)
                .apply();
        }
        if (Diagnostics.RECORDING) Diagnostics.event("Set auto_open_mature_signed_out=" + enabled);
    }

    static View label(Context activity) {
        int tone1 = ChatSearchUi.color(activity, "rdt_ds_color_tone1");
        int tone2 = ChatSearchUi.color(activity, "rdt_ds_color_tone2");
        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView rowTitle = ChatSearchUi.text(activity, "Body");
        rowTitle.setText(SignedOutEntry.stringId(activity, "auto_mature_title"));
        rowTitle.setTextColor(tone1);
        rowTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        rowTitle.setTypeface(rowTitle.getTypeface(), Typeface.BOLD);
        textCol.addView(rowTitle);

        TextView rowSummary = ChatSearchUi.text(activity, "Body.Small");
        rowSummary.setText(SignedOutEntry.stringId(activity, "auto_mature_summary"));
        rowSummary.setTextColor(tone2);
        rowSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sumLp.topMargin = ChatSearchUi.dp(activity, 3);
        textCol.addView(rowSummary, sumLp);
        return textCol;
    }
}
