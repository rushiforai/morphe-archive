/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAvatarDialog.java
// Java / Android API 26+ / Full-resolution avatar preview modal with MediaStore save & URL copy

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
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
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Displays a dark Locket-themed modal showing a user's profile picture in full resolution with
 * one-tap "Save to Gallery" ({@link MediaStore}) and "Copy URL" actions.
 */
public final class LocketAvatarDialog extends Dialog {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final int MAX_AVATAR_BYTES = 16 * 1024 * 1024;

    private static WeakReference<LocketAvatarDialog> activeDialog = new WeakReference<>(null);

    private final LocketTheme theme;
    private final String avatarUrl;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile byte[] downloadedBytes;
    private volatile String contentType = "image/jpeg";
    private volatile boolean cancelled;

    private ImageView previewImage;
    private ProgressBar loadingSpinner;
    private TextView metaLabel;
    private TextView saveButton;

    public static void showForUrl(Activity activity, String rawUrl) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
            return;
        }
        String sanitized = sanitizeAvatarUrl(rawUrl);
        if (sanitized == null) {
            Toast.makeText(activity, LocketI18n.tr("Liên kết ảnh đại diện không hợp lệ", "Invalid avatar URL"), Toast.LENGTH_SHORT).show();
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
            dialog.mainHandler.removeCallbacksAndMessages(null);
            LocketPatchesEntry.unregisterDialog(dialog);
            if (activeDialog.get() == dialog) {
                activeDialog.clear();
            }
        });
        LocketPatchesEntry.registerDialog(dialog);
        try {
            dialog.show();
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Avatar", "Failed to show LocketAvatarDialog: " + ex.getMessage());
            activeDialog.clear();
        }
    }

    /** Validates strict public HTTPS avatar URLs (blocks cleartext HTTP & private/loopback hosts). */
    public static String sanitizeAvatarUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (!LocketVipStore.isSafeHttpsUrl(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private LocketAvatarDialog(Activity activity, String avatarUrl) {
        super(activity);
        this.theme = new LocketTheme(activity);
        this.avatarUrl = avatarUrl;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
        configureWindow();
        startFetch();
    }

    private void configureWindow() {
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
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
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private View buildContent() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(18), theme.dp(18), theme.dp(18), theme.dp(18));
        card.setBackground(theme.buildCardBackground());

        TextView title = new TextView(getContext());
        title.setText(LocketI18n.tr("Ảnh đại diện", "Profile Picture"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        metaLabel = new TextView(getContext());
        metaLabel.setText(LocketI18n.tr("Đang tải độ phân giải gốc...", "Loading full resolution..."));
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

        saveButton = buildActionButton(LocketI18n.tr("Lưu vào thư viện", "Save to Gallery"), true);
        saveButton.setEnabled(false);
        saveButton.setAlpha(0.45f);
        saveButton.setOnClickListener(v -> saveAvatarToGallery());

        TextView copyButton = buildActionButton(LocketI18n.tr("Sao chép link", "Copy URL"), false);
        copyButton.setOnClickListener(v -> copyUrlToClipboard());

        LinearLayout.LayoutParams leftBtnLp = new LinearLayout.LayoutParams(0, theme.dp(42), 1.3f);
        leftBtnLp.rightMargin = theme.dp(8);
        LinearLayout.LayoutParams rightBtnLp = new LinearLayout.LayoutParams(0, theme.dp(42), 1f);
        actions.addView(saveButton, leftBtnLp);
        actions.addView(copyButton, rightBtnLp);
        card.addView(actions, actLp);

        TextView closeBtn = new TextView(getContext());
        closeBtn.setText(LocketI18n.tr("Đóng", "Close"));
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
            HttpURLConnection conn = null;
            InputStream in = null;
            try {
                conn = LocketVipStore.openSafeHttpsGet(
                        avatarUrl, "LocketAndroid", "image/*", CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS, 3);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    postError("HTTP " + code);
                    return;
                }
                String ct = conn.getContentType();
                String lowerCt = ct != null ? ct.toLowerCase(java.util.Locale.US) : "";
                if (!lowerCt.isEmpty() && !lowerCt.startsWith("image/") && !lowerCt.startsWith("application/octet-stream")) {
                    postError(LocketI18n.tr("Định dạng ảnh không hỗ trợ", "Unsupported image format"));
                    return;
                }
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
                        return;
                    }
                    total += n;
                    if (total > MAX_AVATAR_BYTES) {
                        postError(LocketI18n.tr("Ảnh quá lớn", "Image too large"));
                        return;
                    }
                    bos.write(buf, 0, n);
                }
                final byte[] bytes = bos.toByteArray();
                // Two-pass bounds decode prevents pixel-bomb OOM on crafted images
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
                final int origW = bounds.outWidth;
                final int origH = bounds.outHeight;
                if (origW <= 0 || origH <= 0 || origW > 4096 || origH > 4096) {
                    postError(LocketI18n.tr("Định dạng ảnh không hỗ trợ", "Unsupported image format"));
                    return;
                }
                BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
                int sample = 1;
                while ((origW / sample) > 1080 || (origH / sample) > 1080) {
                    sample *= 2;
                }
                decodeOpts.inSampleSize = sample;
                final Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, decodeOpts);
                if (bitmap == null) {
                    postError(LocketI18n.tr("Định dạng ảnh không hỗ trợ", "Unsupported image format"));
                    return;
                }
                downloadedBytes = bytes;
                final int w = origW;
                final int h = origH;
                final int kb = Math.max(1, bytes.length / 1024);
                mainHandler.post(() -> {
                    if (cancelled || !isShowing()) {
                        bitmap.recycle();
                        return;
                    }
                    loadingSpinner.setVisibility(View.GONE);
                    previewImage.setImageBitmap(bitmap);
                    metaLabel.setText(w + " × " + h + " · " + kb + " KB");
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                });
            } catch (Exception ex) {
                postError(LocketI18n.tr("Không thể tải ảnh đại diện", "Failed to load avatar"));
                LocketPatchesLogger.warn("Avatar", "Avatar fetch failed: " + ex.getMessage());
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
        }, "LocketAvatarFetch");
        worker.setDaemon(true);
        worker.start();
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
                ClipData clip = ClipData.newPlainText("Avatar URL", avatarUrl);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
                Toast.makeText(getContext(), LocketI18n.tr("Đã sao chép liên kết ảnh", "Copied avatar URL"), Toast.LENGTH_SHORT).show();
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
                                ? LocketI18n.tr("Đã lưu ảnh vào Pictures/Locket", "Saved avatar to Pictures/Locket")
                                : LocketI18n.tr("Không thể lưu ảnh đại diện", "Could not save avatar"),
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
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = ctx.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, mime);
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return false;
                }
                try {
                    out = resolver.openOutputStream(uri);
                    if (out == null) {
                        resolver.delete(uri, null, null);
                        return false;
                    }
                    out.write(data);
                    out.flush();
                    out.close();
                    out = null;

                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Images.Media.IS_PENDING, 0);
                    resolver.update(uri, done, null, null);
                    return true;
                } catch (Exception writeEx) {
                    resolver.delete(uri, null, null);
                    throw writeEx;
                }
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                    && ctx.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")
                    != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("Avatar", "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                return false;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
            if (!dir.exists() && !dir.mkdirs()) {
                return false;
            }
            File target = new File(dir, fileName);
            try {
                out = new FileOutputStream(target);
                out.write(data);
                out.flush();
                out.close();
                out = null;
            } catch (Exception writeEx) {
                if (out != null) {
                    try { out.close(); } catch (IOException ignored) {}
                    out = null;
                }
                //noinspection ResultOfMethodCallIgnored
                target.delete();
                throw writeEx;
            }
            MediaScannerConnection.scanFile(
                    ctx.getApplicationContext(),
                    new String[]{target.getAbsolutePath()},
                    new String[]{mime},
                    null
            );
            return true;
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
        }
    }
}
