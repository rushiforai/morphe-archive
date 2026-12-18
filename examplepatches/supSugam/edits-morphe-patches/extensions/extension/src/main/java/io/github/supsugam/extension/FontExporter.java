package io.github.supsugam.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.widget.Toast;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Bridges Compose font item long-press interactions to native save/share export dialogs. */
@SuppressWarnings("unused")
public final class FontExporter {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private FontExporter() {
    }

    public static void configure(String packedConfig) {
        FontResolver.configure(packedConfig);
    }

    public static boolean isCapturingDescriptor(Object fontDescriptor) {
        return FontResolver.isCapturingDescriptor(fontDescriptor);
    }

    public static Object createLongClickAction(final Context context, final Object fontItem) {
        Class<?> actionInterface = FontResolver.actionInterfaceClass;
        if (actionInterface == null) {
            return null;
        }
        return Proxy.newProxyInstance(
            actionInterface.getClassLoader(),
            new Class<?>[]{actionInterface},
            (proxy, method, args) -> {
                if ("invoke".equals(method.getName())) {
                    onFontLongPressed(context, fontItem);
                }
                return null;
            }
        );
    }

    private static void onFontLongPressed(final Context context, final Object fontItem) {
        if (!FontResolver.isConfigured || context == null || fontItem == null) {
            return;
        }
        final Activity activity = unwrapActivity(context);
        if (activity != null && activity.getWindow() != null) {
            activity.getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }

        EXECUTOR.execute(() -> {
            try {
                FontFileUtils.FontData data = FontResolver.extractFontData(context.getApplicationContext(), fontItem);
                MAIN_HANDLER.post(() -> showExportDialog(context, activity, data));
            } catch (Throwable t) {
                MAIN_HANDLER.post(() -> toast(context, "Unable to export font: " + t.getMessage()));
            }
        });
    }

    private static void showExportDialog(Context context, Activity activity, FontFileUtils.FontData data) {
        if (data == null) {
            toast(context, "Built-in Android system font has no standalone TTF/OTF file");
            return;
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            saveAndNotify(context, data);
            return;
        }
        String sizeKb = String.format(Locale.US, "%.1f KB", data.bytes.length / 1024.0);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(data.baseName)
            .setMessage("Format: " + data.formatLabel + " • " + sizeKb)
            .setPositiveButton("Save to Downloads", (dialog, which) -> saveAndNotify(context, data))
            .setNeutralButton("Share", (dialog, which) -> shareFont(activity, data))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private static void saveAndNotify(Context context, FontFileUtils.FontData data) {
        try {
            FontFileUtils.saveToDownloads(context, data);
            toast(context, "Saved " + data.fileName() + " to Downloads/Edits Fonts");
        } catch (Throwable t) {
            toast(context, "Save failed: " + t.getMessage());
        }
    }

    private static void shareFont(Activity activity, FontFileUtils.FontData data) {
        try {
            Uri uri = FontFileUtils.saveToDownloads(activity, data);
            if (!"content".equals(uri.getScheme())) {
                toast(activity, "Saved to " + uri.getPath());
                return;
            }
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType(data.mimeType);
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(share, "Share " + data.fileName()));
        } catch (Throwable t) {
            toast(activity, "Share failed: " + t.getMessage());
        }
    }

    private static Activity unwrapActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static void toast(Context context, String message) {
        Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
