package dev.jason.gboardpatches.extension.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;
import android.util.Log;

import java.lang.reflect.Method;

/** Cleans copied links before Gboard processes its clipboard-change callback. */
public final class GboardClipboardLinkCleanerRuntime {
    private static final String TAG = "GboardClipboardLinks";
    private static final String SENSITIVE_EXTRA = "android.content.extra.IS_SENSITIVE";
    private static volatile Context applicationContext;

    private GboardClipboardLinkCleanerRuntime() {
    }

    public static void onPrimaryClipChanged() {
        try {
            Context context = applicationContext();
            if (context == null || !GboardClipboardSettings.readClipboardCleanLinks(context)) {
                return;
            }
            Object service = context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (!(service instanceof ClipboardManager)) {
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) service;
            ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() != 1 || isSensitive(clip.getDescription())) {
                return;
            }
            CharSequence rawText = clip.getItemAt(0).getText();
            if (rawText == null || rawText.length() == 0 || rawText.length() > 10_000) {
                return;
            }
            String original = rawText.toString();
            String cleaned = GboardClipboardTrackingUrlCleaner.clean(original);
            if (cleaned.equals(original)) {
                return;
            }
            CharSequence label = clip.getDescription() == null
                    ? null : clip.getDescription().getLabel();
            clipboard.setPrimaryClip(ClipData.newPlainText(label, cleaned));
        } catch (Throwable failure) {
            try {
                Log.w(TAG, "Failed to clean a copied link", failure);
            } catch (Throwable ignored) {
                // Clipboard behavior remains unchanged when logging is unavailable.
            }
        }
    }

    private static Context applicationContext() {
        Context cached = applicationContext;
        if (cached != null) {
            return cached;
        }
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method currentApplication = activityThread.getDeclaredMethod("currentApplication");
            currentApplication.setAccessible(true);
            Object value = currentApplication.invoke(null);
            if (value instanceof Context) {
                Context app = ((Context) value).getApplicationContext();
                applicationContext = app != null ? app : (Context) value;
            }
        } catch (Throwable failure) {
            try {
                Log.w(TAG, "Could not resolve the keyboard application context", failure);
            } catch (Throwable ignored) {
                // The runtime will try again when another clipboard event arrives.
            }
        }
        return applicationContext;
    }

    private static boolean isSensitive(ClipDescription description) {
        if (description == null) {
            return false;
        }
        PersistableBundle extras = description.getExtras();
        return extras != null && extras.getBoolean(SENSITIVE_EXTRA, false);
    }
}
