// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketAvatarDialog.java
// Java / Android API 26+ / Full-resolution avatar preview modal with MediaStore save & URL copy

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.util.Locale;

/**
 * Displays a dark Locket-themed modal showing a user's profile picture in full resolution with
 * one-tap "Save to Gallery" ({@link MediaStore}) and "Copy URL" actions.
 */
public final class LocketAvatarDialog extends Dialog {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final int MAX_AVATAR_BYTES = 16 * 1024 * 1024;

    private static WeakReference<LocketAvatarDialog> activeDialog = new WeakReference<>(null);

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final String avatarUrl;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile byte[] downloadedBytes;
    private volatile String contentType = "image/jpeg";
    private volatile boolean cancelled;
    private Bitmap loadedBitmap;

    private ImageView previewImage;
    private ProgressBar loadingSpinner;
    private TextView metaLabel;
    private TextView saveButton;

    public static void showForUrl(Activity activity, String rawUrl) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String sanitized = sanitizeAvatarUrl(rawUrl);
        if (sanitized == null) {
            Toast.makeText(
                    activity,
                    "Invalid avatar URL",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        LocketAvatarDialog existing = activeDialog.get();
        if (existing != null && existing.isShowing()) {
            existing.dismiss();
        }
        LocketAvatarDialog dialog = new LocketAvatarDialog(activity, sanitized);
        activeDialog = new WeakReference<>(dialog);
        dialog.setOnDismissListener(ignored -> {
            dialog.cancelled = true;
            dialog.releasePreviewBitmap();
            if (activeDialog.get() == dialog) {
                activeDialog.clear();
            }
        });
        dialog.show();
    }

    /** Validates HTTPS avatar URLs on allowlisted Locket/Google CDN hosts before fetching. */
    public static String sanitizeAvatarUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (!trimmed.startsWith("https://") || !LocketVipStore.isAllowedMediaUrl(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private LocketAvatarDialog(Activity activity, String avatarUrl) {
        super(activity);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.avatarUrl = avatarUrl;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
        configureWindow();
        startFetch();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException ex) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Avatar", "Failed to show LocketAvatarDialog: " + ex.getMessage());
            if (activeDialog.get() == this) {
                activeDialog.clear();
            }
        }
    }

    @Override
    public void dismiss() {
        cancelled = true;
        releasePreviewBitmap();
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
            // Host window already detached.
        }
    }

    private void releasePreviewBitmap() {
        if (previewImage != null) {
            previewImage.setImageDrawable(null);
        }
        Bitmap bmp = loadedBitmap;
        loadedBitmap = null;
        if (bmp != null && !bmp.isRecycled()) {
            bmp.recycle();
        }
    }

    private void configureWindow() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        WindowManager.LayoutParams params = window.getAttributes();
        int screenWidth = getContext().getResources().getDisplayMetrics().widthPixels;
        params.width = Math.min(screenWidth - theme.dp(36), theme.dp(380));
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        params.gravity = Gravity.CENTER;
        params.dimAmount = 0.72f;
        window.setAttributes(params);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    private View buildContent() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(18), theme.dp(18), theme.dp(18), theme.dp(18));
        card.setBackground(theme.buildCardBackground());

        TextView title = new TextView(getContext());
        title.setText("Profile Picture");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        metaLabel = new TextView(getContext());
        metaLabel.setText("Loading full resolution...");
        metaLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        metaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        metaLabel.setTypeface(theme.fontMedium);
        metaLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        metaLp.topMargin = theme.dp(4);
        metaLp.bottomMargin = theme.dp(14);
        card.addView(metaLabel, metaLp);

        int previewSize = theme.dp(268);
        FrameLayout previewBox = new FrameLayout(getContext());
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        final int cornerRadius = theme.dp(20);
        boxBg.setCornerRadius(cornerRadius);
        boxBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        previewBox.setBackground(boxBg);
        previewBox.setClipToOutline(true);
        previewBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        });

        previewImage = new ImageView(getContext());
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewBox.addView(previewImage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        loadingSpinner = new ProgressBar(getContext());
        loadingSpinner.setIndeterminate(true);
        FrameLayout.LayoutParams spinLp = new FrameLayout.LayoutParams(
                theme.dp(36), theme.dp(36), Gravity.CENTER);
        previewBox.addView(loadingSpinner, spinLp);

        card.addView(previewBox, new LinearLayout.LayoutParams(previewSize, previewSize));

        LinearLayout actions = new LinearLayout(getContext());
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = theme.dp(16);

        saveButton = buildActionButton("Save to Gallery", true);
        saveButton.setEnabled(false);
        saveButton.setAlpha(0.45f);
        saveButton.setOnClickListener(v -> saveAvatarToGallery());

        TextView copyButton = buildActionButton("Copy URL", false);
        copyButton.setOnClickListener(v -> copyUrlToClipboard());

        LinearLayout.LayoutParams leftBtnLp = new LinearLayout.LayoutParams(0, theme.dp(42), 1.3f);
        leftBtnLp.rightMargin = theme.dp(8);
        LinearLayout.LayoutParams rightBtnLp = new LinearLayout.LayoutParams(0, theme.dp(42), 1f);
        actions.addView(saveButton, leftBtnLp);
        actions.addView(copyButton, rightBtnLp);
        card.addView(actions, actLp);

        TextView closeBtn = new TextView(getContext());
        closeBtn.setText("Close");
        closeBtn.setTextColor(LocketTheme.COLOR_WHITE_60);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeBtn.setTypeface(theme.fontSemibold);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(theme.dp(16), theme.dp(10), theme.dp(16), theme.dp(4));
        closeBtn.setOnClickListener(v -> dismiss());
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        closeLp.topMargin = theme.dp(6);
        card.addView(closeBtn, closeLp);

        return card;
    }

    private TextView buildActionButton(String label, boolean primary) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(theme.fontBold);
        btn.setTextColor(primary ? 0xFF141414 : LocketTheme.COLOR_WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(13));
        if (primary) {
            bg.setColor(LocketTheme.COLOR_GOLD);
        } else {
            bg.setColor(LocketTheme.COLOR_WHITE_08);
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        }
        btn.setBackground(bg);
        return btn;
    }

    private void startFetch() {
        Thread worker = new Thread(() -> {
            try {
                final byte[] bytes = downloadBytes(avatarUrl);
                if (bytes == null) {
                    return;
                }
                final Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bitmap == null) {
                    postError("Unsupported image format");
                    return;
                }
                downloadedBytes = bytes;
                final int w = bitmap.getWidth();
                final int h = bitmap.getHeight();
                final int kb = Math.max(1, bytes.length / 1024);
                mainHandler.post(() -> {
                    if (cancelled || !isShowing()) {
                        bitmap.recycle();
                        return;
                    }
                    Bitmap previous = loadedBitmap;
                    loadedBitmap = bitmap;
                    loadingSpinner.setVisibility(View.GONE);
                    previewImage.setImageBitmap(bitmap);
                    if (previous != null && previous != bitmap && !previous.isRecycled()) {
                        previous.recycle();
                    }
                    metaLabel.setText(w + " × " + h + " · " + kb + " KB");
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                });
            } catch (Exception ex) {
                postError("Failed to load avatar");
                LocketPatchesLogger.warn("Avatar", "Avatar fetch failed: " + ex.getMessage());
            }
        }, "LocketAvatarFetch");
        worker.setDaemon(true);
        worker.start();
    }

    private byte[] downloadBytes(String urlStr) throws IOException {
        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            conn = LocketBulkSaveManager.openValidatedMediaConnection(
                    urlStr, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
            if (conn == null) {
                if (!cancelled) {
                    postError("Failed to load avatar");
                }
                return null;
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                postError("HTTP " + code);
                return null;
            }
            String ct = conn.getContentType();
            String lowerCt = ct != null ? ct.toLowerCase(Locale.US) : "";
            if (lowerCt.contains("png")) {
                contentType = "image/png";
            } else if (lowerCt.contains("webp")) {
                contentType = "image/webp";
            } else {
                contentType = "image/jpeg";
            }
            in = conn.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream(32768);
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (cancelled) {
                    return null;
                }
                total += n;
                if (total > MAX_AVATAR_BYTES) {
                    postError("Image too large");
                    return null;
                }
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // Best-effort close.
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private void postError(String message) {
        mainHandler.post(() -> {
            if (cancelled || !isShowing()) {
                return;
            }
            loadingSpinner.setVisibility(View.GONE);
            metaLabel.setText(message);
        });
    }

    private void copyUrlToClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Avatar URL", avatarUrl));
                Toast.makeText(
                        getContext(),
                        "Copied avatar URL",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Avatar", "Clipboard copy failed: " + ex.getMessage());
        }
    }

    private void saveAvatarToGallery() {
        final byte[] data = downloadedBytes;
        if (data == null || data.length == 0) {
            return;
        }
        saveButton.setEnabled(false);
        saveButton.setAlpha(0.6f);
        final Context appCtx = getContext().getApplicationContext();
        final String mime = contentType;
        final String ext = "image/png".equals(mime) ? ".png" : ("image/webp".equals(mime) ? ".webp" : ".jpg");
        final String fileName = "Locket_Avatar_" + System.currentTimeMillis() + ext;

        Thread saver = new Thread(() -> {
            boolean saved = writeBytesToGallery(appCtx, data, mime, fileName);
            mainHandler.post(() -> {
                Toast.makeText(
                        appCtx,
                        saved
                                ? "Saved avatar to Pictures/Locket"
                                : "Could not save avatar",
                        Toast.LENGTH_SHORT
                ).show();
                if (isShowing()) {
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                }
            });
        }, "LocketAvatarSave");
        saver.setDaemon(true);
        saver.start();
    }

    private static boolean writeBytesToGallery(Context ctx, byte[] data, String mime, String fileName) {
        OutputStream out = null;
        Uri pendingUri = null;
        boolean committed = false;
        ContentResolver resolver = ctx.getContentResolver();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, mime);
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                pendingUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (pendingUri == null) {
                    return false;
                }
                out = resolver.openOutputStream(pendingUri);
                if (out == null) {
                    return false;
                }
                out.write(data);
                out.flush();
                out.close();
                out = null;

                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                resolver.update(pendingUri, done, null, null);
                committed = true;
                return true;
            }
            String savedPath = LocketBulkSaveManager.saveBytesToPublicGalleryLegacy(
                    ctx, data, fileName, mime, "Locket");
            return savedPath != null && !savedPath.isEmpty();
        } catch (Exception ex) {
            LocketPatchesLogger.warn("Avatar", "Failed saving avatar: " + ex.getMessage());
            return false;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // Best-effort close.
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pendingUri != null && !committed) {
                try {
                    resolver.delete(pendingUri, null, null);
                } catch (RuntimeException ignored) {
                    // Best-effort orphan MediaStore cleanup.
                }
            }
        }
    }
}
