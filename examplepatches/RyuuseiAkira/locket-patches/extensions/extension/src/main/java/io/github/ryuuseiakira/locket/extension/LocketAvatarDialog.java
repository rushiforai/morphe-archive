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
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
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
    private final LocketSheetComponents ui;
    private final String avatarUrl;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile byte[] downloadedBytes;
    private volatile String contentType = "image/jpeg";
    private volatile boolean cancelled;
    private boolean fetchStarted;
    private Bitmap loadedBitmap;

    private View backdropView;
    private View cardContainer;
    private FrameLayout previewBox;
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
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.avatarUrl = avatarUrl;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyBottomSheetWindowInsets(
                getWindow(), backdropView, cardContainer, theme.dp(24), theme.dp(24), false);
        updatePreviewDimensions();
        LocketSheetComponents.animateSheetEntrance(cardContainer, theme.dp(48), 190L);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            updatePreviewDimensions();
        }
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
            if (!fetchStarted) {
                fetchStarted = true;
                startFetch();
            }
        } catch (RuntimeException ex) {
            cancelled = true;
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

    private void updatePreviewDimensions() {
        if (previewBox == null) {
            return;
        }
        DisplayMetrics dm = hostActivity != null
                ? hostActivity.getResources().getDisplayMetrics()
                : getContext().getResources().getDisplayMetrics();
        float density = dm.density > 0f ? dm.density : 1f;
        int availWidth = Math.min(dm.widthPixels, Math.round(560f * density)) - Math.round(72f * density);
        int availHeight = dm.heightPixels - Math.round(250f * density);
        int maxPreview = Math.min(
                Math.round(268f * density),
                Math.max(Math.round(120f * density), Math.min(availWidth, availHeight))
        );
        ViewGroup.LayoutParams pLp = previewBox.getLayoutParams();
        if (pLp != null && (pLp.width != maxPreview || pLp.height != maxPreview)) {
            pLp.width = maxPreview;
            pLp.height = maxPreview;
            previewBox.setLayoutParams(pLp);
        }
    }

    private View buildContent() {
        FrameLayout backdrop = new FrameLayout(getContext());
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(getContext()) {
            @Override
            protected void onConfigurationChanged(Configuration newConfig) {
                super.onConfigurationChanged(newConfig);
                updatePreviewDimensions();
            }
        };
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(24);
        sheet.setLayoutParams(sheetLp);
        this.cardContainer = sheet;

        sheet.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(10), theme.dp(4));

        TextView title = new TextView(getContext());
        title.setText("Profile Picture");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        header.addView(ui.buildCloseButton("Close avatar preview", this::dismiss));
        sheet.addView(header);

        ScrollView scroll = new ScrollView(getContext());
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), theme.dp(12));

        metaLabel = new TextView(getContext());
        metaLabel.setText("Loading full resolution...");
        metaLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        metaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        metaLabel.setTypeface(theme.fontMedium);
        metaLabel.setGravity(Gravity.CENTER);
        metaLabel.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        metaLp.bottomMargin = theme.dp(14);
        card.addView(metaLabel, metaLp);

        int previewSize = theme.dp(268);
        FrameLayout previewBox = new FrameLayout(getContext());
        this.previewBox = previewBox;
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
        previewImage.setContentDescription("Profile photo preview");
        previewBox.addView(previewImage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        loadingSpinner = new ProgressBar(getContext());
        loadingSpinner.setIndeterminate(true);
        loadingSpinner.setContentDescription("Loading profile photo");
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

        LinearLayout.LayoutParams leftBtnLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
        leftBtnLp.rightMargin = theme.dp(8);
        LinearLayout.LayoutParams rightBtnLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        actions.addView(saveButton, leftBtnLp);
        actions.addView(copyButton, rightBtnLp);
        card.addView(actions, actLp);

        scroll.addView(card);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        return backdrop;
    }

    private TextView buildActionButton(String label, boolean primary) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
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
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
                final int origW = bounds.outWidth;
                final int origH = bounds.outHeight;
                if (origW <= 0 || origH <= 0) {
                    postError("Unsupported image format");
                    return;
                }
                int previewBoxPx = previewBox != null
                        ? Math.max(previewBox.getWidth(), previewBox.getHeight())
                        : 0;
                if (previewBoxPx <= 0) {
                    previewBoxPx = theme.dp(268);
                }
                int targetMaxDim = Math.max(previewBoxPx * 2, 1024);
                int sampleSize = 1;
                int maxOrig = Math.max(origW, origH);
                while (maxOrig / (sampleSize * 2) >= targetMaxDim) {
                    sampleSize *= 2;
                }
                BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
                decodeOpts.inSampleSize = sampleSize;
                final Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, decodeOpts);
                if (bitmap == null) {
                    postError("Unsupported image format");
                    return;
                }
                downloadedBytes = bytes;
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
                    metaLabel.setText(origW + " × " + origH + " · " + kb + " KB");
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                });
            } catch (OutOfMemoryError oom) {
                postError("Image too large to preview");
                LocketPatchesLogger.warn("Avatar", "Avatar preview decode OOM");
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
