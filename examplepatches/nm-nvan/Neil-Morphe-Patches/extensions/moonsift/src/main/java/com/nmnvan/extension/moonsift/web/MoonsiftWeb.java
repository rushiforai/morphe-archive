package com.nmnvan.extension.moonsift.web;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.nmnvan.extension.moonsift.Utils;
import com.nmnvan.extension.moonsift.settings.PatchFlags;
import com.nmnvan.extension.moonsift.settings.Settings;
import com.nmnvan.extension.moonsift.settings.SettingsScreen;

/**
 * Glue between the app's moonsift.com WebView and the patches.
 */
@SuppressWarnings("unused")
public final class MoonsiftWeb {

    private static final String BRIDGE_NAME = "MorpheBridge";
    /** Dark page background; the page script darkens white to about this colour. */
    private static final int DARK_BACKGROUND = Color.rgb(0x1A, 0x1A, 0x1A);

    private MoonsiftWeb() {
    }

    /**
     * Injection point: start of the method that sets up the logged-in WebView, before the page loads.
     */
    public static void attach(WebView view) {
        try {
            Utils.setContext(view.getContext());
            view.addJavascriptInterface(new Bridge(view), BRIDGE_NAME);
            applyNativeBackground(view);
        } catch (Throwable ex) {
            Utils.logException("attach failed", ex);
        }
    }

    /**
     * Injection point: start of WebViewClient.onPageFinished.
     */
    public static void inject(WebView view) {
        try {
            Context context = view.getContext();
            Utils.setContext(context);
            applyNativeBackground(view);
            view.evaluateJavascript(buildScript(context), null);
        } catch (Throwable ex) {
            Utils.logException("inject failed", ex);
        }
    }

    private static void applyNativeBackground(WebView view) {
        // Avoids a white flash behind the page while it loads in dark mode.
        view.setBackgroundColor(Settings.isDarkActive(view.getContext()) ? DARK_BACKGROUND : Color.WHITE);
    }

    private static String buildScript(Context context) {
        StringBuilder cfg = new StringBuilder("{");
        cfg.append("menu:").append(PatchFlags.settingsMenu());
        cfg.append(",hideProfile:").append(on(context, Settings.Feature.HIDE_PROFILE));
        cfg.append(",hideFeedback:").append(on(context, Settings.Feature.HIDE_FEEDBACK));
        cfg.append(",reorder:").append(on(context, Settings.Feature.REORDER));
        cfg.append(",tiles:").append(on(context, Settings.Feature.TILE_ITEMS));
        cfg.append(",dark:").append(Settings.isDarkActive(context));
        cfg.append('}');
        return WebScript.TEMPLATE.replace("__CFG__", cfg);
    }

    private static boolean on(Context context, Settings.Feature feature) {
        return feature.isIncluded() && feature.isEnabled(context);
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Called from the page script (on a background thread). */
    public static final class Bridge {
        private final WebView view;

        Bridge(WebView view) {
            this.view = view;
        }

        @JavascriptInterface
        public void openSettings() {
            view.post(() -> {
                Activity activity = findActivity(view.getContext());
                if (activity == null) return;
                SettingsScreen.show(activity, () -> {
                    applyNativeBackground(view);
                    view.reload();
                });
            });
        }
    }
}
