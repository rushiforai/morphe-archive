package app.morphe.extension.torquelite;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Android 15 draws every window behind the system bars, including the settings screens
 * and the full screen dialogs their nested pages open in. Moves their content clear of the bars,
 * and covers the bars with black, as the app's light screens would hide the white bar icons.
 */
@SuppressWarnings("deprecation")
final class SettingsInsets {
    private static final String TAG = "morphe: torque lite";

    private static final int INSETS_APPLIED = 0x7e000001;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Preference, Boolean> wrappedSettingsPages = new WeakHashMap<>();

    private SettingsInsets() {
    }

    static void apply(Activity activity) {
        try {
            if (activity.getWindow() != null) apply(activity.getWindow().getDecorView());
        } catch (Exception ex) {
            Log.e(TAG, "Could not apply system bar insets", ex);
        }
    }

    static void apply(View decorView) {
        if (!(decorView instanceof FrameLayout)) return;
        FrameLayout decor = (FrameLayout) decorView;
        if (decor.getChildCount() == 0 || decor.getTag(INSETS_APPLIED) != null) return;
        decor.setTag(INSETS_APPLIED, Boolean.TRUE);

        // The title bar already reaches under the status bar, so its colour shows there.
        // The bars it does not cover are made black, as the app's light screens would hide the bar icons.
        View top = barScrim(decor, Gravity.TOP);
        View bottom = barScrim(decor, Gravity.BOTTOM);
        View left = barScrim(decor, Gravity.LEFT);
        View right = barScrim(decor, Gravity.RIGHT);

        decor.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) ->
                fitContent(decor, top, bottom, left, right));
        decor.requestLayout();
    }

    /** Pads the content so it starts below the title bar and stays clear of the system bars. */
    private static void fitContent(FrameLayout decor, View top, View bottom, View left, View right) {
        WindowInsets insets = decor.getRootWindowInsets();
        View content = decor.findViewById(android.R.id.content);
        if (insets == null || content == null) return;
        Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());

        // The title bar, when there is one, is drawn over the content.
        int titleBarBottom = 0;
        View titleBar = decor.findViewById(decor.getResources().getIdentifier("action_bar_container", "id", "android"));
        if (titleBar != null && titleBar.getVisibility() == View.VISIBLE && titleBar.getHeight() > 0) {
            titleBarBottom = windowTop(titleBar, decor) + titleBar.getHeight();
        }

        // Some screens' layouts already keep clear of the bars inside the content, others don't.
        // Find where the content's own layout puts it, without this padding: follow the single child
        // down to the list or scroll view that holds it.
        View inner = content;
        while (inner instanceof ViewGroup && !(inner instanceof AbsListView) && !(inner instanceof ScrollView)) {
            View only = null;
            ViewGroup group = (ViewGroup) inner;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.GONE) continue;
                if (only != null) { only = null; break; }
                only = child;
            }
            if (only == null) break;
            inner = only;
        }
        boolean own = inner == content;
        int innerTop = windowTop(inner, decor) - content.getPaddingTop() + (own ? 0 : inner.getPaddingTop());
        int innerBottom = windowTop(inner, decor) + inner.getHeight() + content.getPaddingBottom()
                - (own ? 0 : inner.getPaddingBottom());
        int innerLeft = windowLeft(inner, decor) - content.getPaddingLeft() + (own ? 0 : inner.getPaddingLeft());
        int innerRight = windowLeft(inner, decor) + inner.getWidth() + content.getPaddingRight()
                - (own ? 0 : inner.getPaddingRight());

        int paddingTop = Math.max(0, Math.max(bars.top, titleBarBottom) - innerTop);
        int paddingBottom = Math.max(0, innerBottom - (decor.getHeight() - bars.bottom));
        int paddingLeft = Math.max(0, bars.left - innerLeft);
        int paddingRight = Math.max(0, innerRight - (decor.getWidth() - bars.right));
        if (content.getPaddingTop() != paddingTop || content.getPaddingBottom() != paddingBottom
                || content.getPaddingLeft() != paddingLeft || content.getPaddingRight() != paddingRight) {
            content.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom);
        }

        boolean titleBarCoversStatusBar = titleBarBottom > bars.top && titleBar != null && windowTop(titleBar, decor) <= 0;
        resize(top, titleBarCoversStatusBar ? 0 : bars.top, true);
        resize(bottom, bars.bottom, true);
        resize(left, bars.left, false);
        resize(right, bars.right, false);
    }

    private static void resize(View scrim, int size, boolean height) {
        ViewGroup.LayoutParams params = scrim.getLayoutParams();
        if ((height ? params.height : params.width) == size) return;
        if (height) params.height = size; else params.width = size;
        scrim.setLayoutParams(params);
    }

    private static int windowTop(View view, View decor) {
        int top = 0;
        for (View v = view; v != decor && v != null; v = (View) v.getParent()) {
            top += v.getTop() + (int) v.getTranslationY();
            if (!(v.getParent() instanceof View)) break;
        }
        return top;
    }

    private static int windowLeft(View view, View decor) {
        int left = 0;
        for (View v = view; v != decor && v != null; v = (View) v.getParent()) {
            left += v.getLeft() + (int) v.getTranslationX();
            if (!(v.getParent() instanceof View)) break;
        }
        return left;
    }

    private static View barScrim(FrameLayout decor, int gravity) {
        View scrim = new View(decor.getContext());
        scrim.setBackgroundColor(Color.BLACK);
        boolean horizontal = gravity == Gravity.TOP || gravity == Gravity.BOTTOM;
        scrim.setLayoutParams(new FrameLayout.LayoutParams(
                horizontal ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                horizontal ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                gravity));
        decor.addView(scrim);
        return scrim;
    }

    /**
     * Nested settings pages open as full screen dialogs, which are drawn behind the system bars too.
     * Applies the insets to each when it opens.
     */
    static void applyToSettingsPages(Activity activity) {
        if (!(activity instanceof PreferenceActivity)) return;
        PreferenceScreen root = ((PreferenceActivity) activity).getPreferenceScreen();
        if (root != null) applyToSettingsPages(root);
    }

    private static void applyToSettingsPages(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference instanceof PreferenceScreen && !wrappedSettingsPages.containsKey(preference)) {
                PreferenceScreen page = (PreferenceScreen) preference;
                wrappedSettingsPages.put(page, Boolean.TRUE);
                Preference.OnPreferenceClickListener original = page.getOnPreferenceClickListener();
                page.setOnPreferenceClickListener(clicked -> {
                    boolean handled = original != null && original.onPreferenceClick(clicked);
                    // The page opens its dialog right after this listener returns.
                    if (!handled) MAIN.post(() -> {
                        Dialog dialog = page.getDialog();
                        if (dialog != null && dialog.getWindow() != null) {
                            apply(dialog.getWindow().getDecorView());
                        }
                    });
                    return handled;
                });
            }
            if (preference instanceof PreferenceGroup) applyToSettingsPages((PreferenceGroup) preference);
        }
    }
}
