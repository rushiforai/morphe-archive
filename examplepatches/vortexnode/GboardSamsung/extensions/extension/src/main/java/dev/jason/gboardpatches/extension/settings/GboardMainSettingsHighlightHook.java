package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Adds a Morphe-style teal indicator dot ("Патчи •" / "Patches •") to Gboard's top-level
 * Settings entry whenever any child setting or support item remains unread.
 */
public final class GboardMainSettingsHighlightHook {
    private static final String DOT_SUFFIX = " \u25CF";
    private static final int LIGHT_DOT_COLOR = 0xFF00ACC1;
    private static final int DARK_DOT_COLOR = 0xFF26C6DA;
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);

    private GboardMainSettingsHighlightHook() {
    }

    public static void install(Context context) {
        if (context == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application application)) {
            return;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
                scheduleRefresh(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                scheduleRefresh(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void scheduleRefresh(Activity activity) {
        if (!isGboardSettingsActivity(activity)) {
            return;
        }
        try {
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (decor == null) {
                return;
            }
            decor.post(() -> applyHighlightToMainSettings(activity, decor));
            decor.postDelayed(() -> applyHighlightToMainSettings(activity, decor), 250L);
            if (decor.getTag(GboardMainSettingsHighlightHook.class.hashCode()) == null) {
                decor.setTag(GboardMainSettingsHighlightHook.class.hashCode(), Boolean.TRUE);
                ViewTreeObserver observer = decor.getViewTreeObserver();
                if (observer != null && observer.isAlive()) {
                    observer.addOnScrollChangedListener(
                            () -> applyHighlightToMainSettings(activity, decor));
                    observer.addOnGlobalLayoutListener(
                            () -> applyHighlightToMainSettings(activity, decor));
                }
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard's stock settings activity.
        }
    }

    static boolean isGboardSettingsActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.contains("preference.SettingsActivity")
                || name.contains("SettingsActivity") && !name.equals(GboardPatchesSettingsActivity.class.getName());
    }

    private static void applyHighlightToMainSettings(Activity activity, View root) {
        if (activity == null || root == null || !GboardPatchesSettings.isUserUnlocked(activity)) {
            return;
        }
        GboardNewSettingsHighlight.ensureVersionFirstSeenRecorded(activity);
        boolean highlighted = GboardNewSettingsHighlight.hasAnyHighlightedItem(activity);
        int dotColor = isNightMode(activity) ? DARK_DOT_COLOR : LIGHT_DOT_COLOR;
        updateTitleViews(root, highlighted, dotColor);
    }

    private static boolean isPatchesEntryTitle(String baseTitle) {
        return baseTitle.equals("Patches")
                || baseTitle.equals("Патчи")
                || baseTitle.equals("Патчі")
                || baseTitle.equals("Parches")
                || baseTitle.equals("Correções")
                || baseTitle.equals("Correctifs")
                || baseTitle.equals("Patch")
                || baseTitle.equals("Łatki")
                || baseTitle.equals("Yamalar")
                || baseTitle.equals("التعديلات")
                || baseTitle.equals("وصله‌ها")
                || baseTitle.equals("पैच")
                || baseTitle.equals("补丁")
                || baseTitle.equals("パッチ")
                || baseTitle.equals("패치")
                || baseTitle.equals("Bản vá")
                || baseTitle.equals("Viraka");
    }

    private static void updateTitleViews(View view, boolean highlighted, int dotColor) {
        if (view == null) {
            return;
        }
        if (view instanceof TextView textView) {
            CharSequence current = textView.getText();
            if (current != null) {
                String plain = current.toString();
                String baseTitle = plain.endsWith(DOT_SUFFIX)
                        ? plain.substring(0, plain.length() - DOT_SUFFIX.length())
                        : plain;
                if (isPatchesEntryTitle(baseTitle)) {
                    if (highlighted) {
                        SpannableStringBuilder sb = new SpannableStringBuilder(baseTitle + DOT_SUFFIX);
                        sb.setSpan(
                                new ForegroundColorSpan(dotColor),
                                baseTitle.length(),
                                sb.length(),
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        if (!plain.equals(sb.toString())) {
                            textView.setText(sb);
                        }
                    } else if (!plain.equals(baseTitle)) {
                        textView.setText(baseTitle);
                    }
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                updateTitleViews(group.getChildAt(i), highlighted, dotColor);
            }
        }
    }

    private static boolean isNightMode(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }
}
