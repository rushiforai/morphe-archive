package app.jofslash.extension.youtubekids;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Used by the Filter keywords patch. The videos in the app's lists (home, search, channels, the
 * suggestions under the player) are list items; an item whose text has one of the words from the
 * patch's options is hidden. The lists are looked at before each frame is drawn, as their items
 * are filled in at different times.
 */
@SuppressWarnings("unused")
public final class KeywordFilter {
    private static final int TAG_TEXT = 0x6a6f6602;
    private static final int TAG_HOOKED = 0x6a6f6603;
    private static String[] words;
    private static boolean started;

    private KeywordFilter() {
    }

    /** The words from the patch's options. The patch replaces this method's string. */
    public static String option() {
        return "";
    }

    private static String[] words() {
        if (words == null) words = Hide.words(option());
        return words;
    }

    /** Called when the app starts (the launcher activity's onCreate). */
    public static void start(Activity activity) {
        try {
            if (started || activity == null || words().length == 0) return;
            started = true;
            activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity resumed) {
                    watch(resumed);
                }

                @Override
                public void onActivityCreated(Activity a, Bundle b) {
                }

                @Override
                public void onActivityStarted(Activity a) {
                }

                @Override
                public void onActivityPaused(Activity a) {
                }

                @Override
                public void onActivityStopped(Activity a) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                }

                @Override
                public void onActivityDestroyed(Activity a) {
                }
            });
            watch(activity);
        } catch (Throwable ignored) {
            // No filter.
        }
    }

    private static void watch(Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null || decor.getTag(TAG_HOOKED) != null) return;
        decor.setTag(TAG_HOOKED, Boolean.TRUE);
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    scan(decor);
                } catch (Throwable ignored) {
                    // Draw as it is.
                }
                return true;
            }
        });
    }

    private static void scan(View view) {
        if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) return;
        ViewGroup group = (ViewGroup) view;
        if (isList(group)) {
            for (int i = 0; i < group.getChildCount(); i++) check(group.getChildAt(i));
        }
        for (int i = 0; i < group.getChildCount(); i++) scan(group.getChildAt(i));
    }

    private static boolean isList(ViewGroup group) {
        for (Class<?> type = group.getClass(); type != null && type != ViewGroup.class; type = type.getSuperclass()) {
            if (type.getName().endsWith("RecyclerView")) return true;
        }
        return false;
    }

    /** Hides or shows a list item by its text; the text is only looked at again when it changed. */
    private static void check(View item) {
        StringBuilder builder = new StringBuilder();
        collect(item, builder);
        String text = builder.toString();
        if (text.equals(item.getTag(TAG_TEXT))) return;
        item.setTag(TAG_TEXT, text);
        if (text.isEmpty()) return;
        String lower = text.toLowerCase(Locale.ROOT);
        boolean hide = false;
        for (String word : words()) {
            if (lower.contains(word)) {
                hide = true;
                break;
            }
        }
        Hide.set(item, hide);
    }

    private static void collect(View view, StringBuilder text) {
        if (view instanceof TextView) {
            CharSequence value = ((TextView) view).getText();
            if (value != null && value.length() > 0) text.append(value).append('\n');
        }
        CharSequence description = view.getContentDescription();
        if (description != null && description.length() > 0) text.append(description).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), text);
        }
    }
}
