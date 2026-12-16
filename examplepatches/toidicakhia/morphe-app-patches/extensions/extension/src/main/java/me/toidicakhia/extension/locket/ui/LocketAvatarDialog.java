/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Full-resolution avatar preview modal with MediaStore save & URL copy.

package me.toidicakhia.extension.locket.ui;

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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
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
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Locale;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Displays a dark Locket-themed modal showing a user's profile picture in full resolution with
 * one-tap "Save to Gallery" ({@link MediaStore}) and "Copy URL" actions.
 */
public final class LocketAvatarDialog extends Dialog {

    private static final String LOG_TAG = "LocketAvatar";

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final int MAX_AVATAR_BYTES = 16 * 1024 * 1024;
    private static final int MAX_REDIRECTS = 5;

    private static final int COLOR_SCRIM = 0x99000000;
    private static final int COLOR_SHEET_BG = 0xFF1C1C1E;
    private static final int COLOR_SUBCARD_BG = 0xFF121214;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_WHITE_60 = 0xB3FFFFFF;
    private static final int COLOR_WHITE_20 = 0x33FFFFFF;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_GOLD = 0xFFE8B84B;
    private static final int COLOR_ON_GOLD = 0xFF141414;

    private static final String[] ALLOWED_HOSTS = {
            "firebasestorage.googleapis.com",
            "storage.googleapis.com",
            "googleusercontent.com",
            "locketcamera.com",
            "locket.cam",
            "locket.app",
            "cloudfront.net"
    };

    private static volatile Typeface cachedRegularFont;
    private static volatile Typeface cachedMediumFont;
    private static volatile boolean fontsLoaded;

    private static WeakReference<LocketAvatarDialog> activeDialog = new WeakReference<>(null);

    private final Activity hostActivity;
    private final float density;
    private final Typeface fontBold;
    private final Typeface fontMedium;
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
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(() -> showForUrl(activity, rawUrl));
            return;
        }
        String sanitized = sanitizeAvatarUrl(rawUrl);
        if (sanitized == null) {
            Toast.makeText(activity, "Invalid avatar URL", Toast.LENGTH_SHORT).show();
            return;
        }
        LocketAvatarDialog existing = activeDialog.get();
        if (existing != null && existing.isShowing()) {
            existing.dismiss();
        }
        LocketAvatarDialog dialog = new LocketAvatarDialog(activity, sanitized);
        activeDialog = new WeakReference<>(dialog);
        dialog.setOnDismissListener(ignored -> {
            dialog.cancelAndRelease();
            if (activeDialog.get() == dialog) {
                activeDialog.clear();
            }
        });
        dialog.show();
    }

    /**
     * Validates HTTPS avatar URLs on allowlisted Locket/Google CDN hosts before fetching.
     * Rejects non-HTTPS schemes, userinfo spoofing, private IPs, and non-allowlisted hosts.
     */
    public static String sanitizeAvatarUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || !trimmed.startsWith("https://")) {
            return null;
        }
        final URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException ex) {
            return null;
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            return null;
        }
        if (uri.getRawUserInfo() != null) {
            return null;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            return null;
        }
        if (!isAllowedHost(host.toLowerCase(Locale.ROOT))) {
            return null;
        }
        return trimmed;
    }

    private static boolean isAllowedHost(String lowerHost) {
        if (lowerHost.startsWith(".") || lowerHost.endsWith(".")) {
            return false;
        }
        for (String allowed : ALLOWED_HOSTS) {
            if (lowerHost.equals(allowed) || lowerHost.endsWith("." + allowed)) {
                return true;
            }
        }
        return false;
    }

    private LocketAvatarDialog(Activity activity, String avatarUrl) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        this.density = dm.density > 0f ? dm.density : 1f;
        this.fontBold = resolveBoldFont(activity);
        this.fontMedium = resolveMediumFont(activity);
        this.avatarUrl = avatarUrl;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private static Typeface resolveBoldFont(Activity activity) {
        Typeface override = LocketFonts.override(Typeface.BOLD);
        if (override != null) {
            return override;
        }
        ensureAssetFontsLoaded(activity);
        if (cachedMediumFont != null) {
            return Typeface.create(cachedMediumFont, Typeface.BOLD);
        }
        return Typeface.create("sans-serif-medium", Typeface.BOLD);
    }

    private static Typeface resolveMediumFont(Activity activity) {
        Typeface override = LocketFonts.override(Typeface.NORMAL);
        if (override != null) {
            return override;
        }
        ensureAssetFontsLoaded(activity);
        if (cachedMediumFont != null) {
            return cachedMediumFont;
        }
        if (cachedRegularFont != null) {
            return cachedRegularFont;
        }
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    private static void ensureAssetFontsLoaded(Activity activity) {
        if (fontsLoaded || activity == null) {
            return;
        }
        synchronized (LocketAvatarDialog.class) {
            if (fontsLoaded) {
                return;
            }
            try {
                cachedRegularFont = Typeface.createFromAsset(
                        activity.getAssets(), "fonts/ProximaSoft.otf");
            } catch (RuntimeException ignored) {
            }
            try {
                cachedMediumFont = Typeface.createFromAsset(
                        activity.getAssets(), "fonts/ProximaSoftMedium.otf");
            } catch (RuntimeException ignored) {
            }
            fontsLoaded = true;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        configureWindow();
        updatePreviewDimensions();
        animateSheetEntrance();
    }

    @Override
    protected void onStop() {
        cancelAndRelease();
        super.onStop();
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
            if (!fetchStarted) {
                fetchStarted = true;
                startFetch();
            }
        } catch (RuntimeException ex) {
            cancelAndRelease();
            LocketLogger.w(LOG_TAG, "Failed to show LocketAvatarDialog: " + ex.getMessage());
            if (activeDialog.get() == this) {
                activeDialog.clear();
            }
        }
    }

    @Override
    public void dismiss() {
        cancelAndRelease();
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
            // Host window already detached.
        }
    }

    private void cancelAndRelease() {
        cancelled = true;
        mainHandler.removeCallbacksAndMessages(null);
        releasePreviewBitmap();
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
        LocketBottomSheetChrome.configureWindow(
                getWindow(), backdropView, cardContainer, dp(24), dp(20), false, false);
    }

    private void animateSheetEntrance() {
        LocketBottomSheetChrome.animateEntrance(cardContainer, density);
    }

    private void updatePreviewDimensions() {
        if (previewBox == null) {
            return;
        }
        DisplayMetrics dm = hostActivity != null
                ? hostActivity.getResources().getDisplayMetrics()
                : getContext().getResources().getDisplayMetrics();
        float d = dm.density > 0f ? dm.density : 1f;
        int availWidth = Math.min(dm.widthPixels, Math.round(560f * d)) - Math.round(72f * d);
        int availHeight = dm.heightPixels - Math.round(250f * d);
        int maxPreview = Math.min(
                Math.round(268f * d),
                Math.max(Math.round(120f * d), Math.min(availWidth, availHeight))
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
        backdrop.setBackgroundColor(COLOR_SCRIM);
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
        sheet.setBackground(buildSheetBackground());
        sheet.setPadding(0, dp(10), 0, dp(20));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        sheetLp.topMargin = dp(24);
        sheet.setLayoutParams(sheetLp);
        this.cardContainer = sheet;

        sheet.addView(buildGrabber());

        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(4), dp(12), dp(4));

        TextView title = new TextView(getContext());
        title.setText("Profile Picture");
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        header.addView(buildCloseButton());
        sheet.addView(header);

        ScrollView scroll = new ScrollView(getContext());
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(18), dp(4), dp(18), dp(12));

        metaLabel = new TextView(getContext());
        metaLabel.setText("Loading full resolution...");
        metaLabel.setTextColor(COLOR_WHITE_60);
        metaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        metaLabel.setTypeface(fontMedium);
        metaLabel.setGravity(Gravity.CENTER);
        metaLabel.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        metaLp.bottomMargin = dp(14);
        card.addView(metaLabel, metaLp);

        int previewSize = dp(268);
        FrameLayout box = new FrameLayout(getContext());
        this.previewBox = box;
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(COLOR_SUBCARD_BG);
        final int cornerRadius = dp(20);
        boxBg.setCornerRadius(cornerRadius);
        boxBg.setStroke(dp(1), COLOR_WHITE_08);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        });

        previewImage = new ImageView(getContext());
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewImage.setContentDescription("Profile photo preview");
        box.addView(previewImage, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        loadingSpinner = new ProgressBar(getContext());
        loadingSpinner.setIndeterminate(true);
        loadingSpinner.setContentDescription("Loading profile photo");
        FrameLayout.LayoutParams spinLp = new FrameLayout.LayoutParams(
                dp(36), dp(36), Gravity.CENTER);
        box.addView(loadingSpinner, spinLp);

        card.addView(box, new LinearLayout.LayoutParams(previewSize, previewSize));

        LinearLayout actions = new LinearLayout(getContext());
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(16);

        saveButton = buildActionButton("Save to Gallery", true);
        saveButton.setEnabled(false);
        saveButton.setAlpha(0.45f);
        saveButton.setOnClickListener(v -> saveAvatarToGallery());

        TextView copyButton = buildActionButton("Copy URL", false);
        copyButton.setOnClickListener(v -> copyUrlToClipboard());

        LinearLayout.LayoutParams leftBtnLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
        leftBtnLp.rightMargin = dp(8);
        LinearLayout.LayoutParams rightBtnLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        actions.addView(saveButton, leftBtnLp);
        actions.addView(copyButton, rightBtnLp);
        card.addView(actions, actLp);

        scroll.addView(card);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        return backdrop;
    }

    private GradientDrawable buildSheetBackground() {
        return LocketBottomSheetChrome.buildSheetBackground(density, COLOR_SHEET_BG, COLOR_WHITE_12);
    }

    private View buildGrabber() {
        return LocketBottomSheetChrome.buildGrabber(getContext(), density, COLOR_WHITE_20);
    }

    private View buildCloseButton() {
        return LocketBottomSheetChrome.buildCloseButton(
                getContext(), density, COLOR_WHITE_60, COLOR_WHITE_08,
                "Close avatar preview", this::dismiss);
    }

    private TextView buildActionButton(String label, boolean primary) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(dp(48));
        btn.setPadding(dp(12), dp(12), dp(12), dp(12));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(fontBold);
        btn.setTextColor(primary ? COLOR_ON_GOLD : COLOR_WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(13));
        if (primary) {
            bg.setColor(COLOR_GOLD);
        } else {
            bg.setColor(COLOR_WHITE_08);
            bg.setStroke(dp(1), COLOR_WHITE_20);
        }
        btn.setBackground(bg);
        return btn;
    }

    private void startFetch() {
        Thread worker = new Thread(() -> {
            try {
                final byte[] bytes = downloadBytes(avatarUrl);
                if (bytes == null || cancelled) {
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
                contentType = resolveSaveMimeType(bounds.outMimeType, contentType);
                int previewBoxPx = previewBox != null
                        ? Math.max(previewBox.getWidth(), previewBox.getHeight())
                        : 0;
                if (previewBoxPx <= 0) {
                    previewBoxPx = dp(268);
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
                    metaLabel.setText(origW + " \u00D7 " + origH + " \u2022 " + kb + " KB");
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                });
            } catch (OutOfMemoryError oom) {
                postError("Image too large to preview");
                LocketLogger.w(LOG_TAG, "Avatar preview decode OOM");
            } catch (Exception ex) {
                postError("Failed to load avatar");
                LocketLogger.w(LOG_TAG, "Avatar fetch failed: " + ex.getMessage());
            }
        }, "LocketAvatarFetch");
        worker.setDaemon(true);
        worker.start();
    }

    private byte[] downloadBytes(String initialUrl) throws IOException {
        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            conn = openValidatedConnection(initialUrl);
            if (conn == null) {
                return null;
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                postError("HTTP " + code);
                return null;
            }
            contentType = resolveSaveMimeType(null, conn.getContentType());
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
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * Opens an HTTPS connection following up to {@link #MAX_REDIRECTS} redirects while enforcing
     * {@link #sanitizeAvatarUrl(String)} on every hop so redirects to non-allowlisted hosts are
     * rejected.
     */
    private HttpURLConnection openValidatedConnection(String startUrl) throws IOException {
        String currentUrl = sanitizeAvatarUrl(startUrl);
        if (currentUrl == null) {
            postError("Invalid avatar URL");
            return null;
        }
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (cancelled) {
                return null;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(currentUrl).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setDoInput(true);
            int status;
            try {
                status = conn.getResponseCode();
            } catch (IOException | RuntimeException ex) {
                conn.disconnect();
                throw ex;
            }
            if (isRedirect(status)) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                if (location == null || location.trim().isEmpty()) {
                    postError("Invalid redirect");
                    return null;
                }
                String resolved;
                try {
                    resolved = new URI(currentUrl).resolve(location.trim()).toString();
                } catch (IllegalArgumentException | URISyntaxException ex) {
                    postError("Blocked untrusted redirect");
                    return null;
                }
                String validatedNext = sanitizeAvatarUrl(resolved);
                if (validatedNext == null) {
                    LocketLogger.w(LOG_TAG, "Blocked redirect to untrusted host");
                    postError("Blocked untrusted redirect");
                    return null;
                }
                currentUrl = validatedNext;
                continue;
            }
            return conn;
        }
        postError("Too many redirects");
        return null;
    }

    private static boolean isRedirect(int status) {
        return status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_SEE_OTHER
                || status == 307
                || status == 308;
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
                Toast.makeText(getContext(), "Copied avatar URL", Toast.LENGTH_SHORT).show();
            }
        } catch (RuntimeException ex) {
            LocketLogger.w(LOG_TAG, "Clipboard copy failed: " + ex.getMessage());
        }
    }

    static String resolveSaveMimeType(String decodedMimeType, String httpContentType) {
        String normalizedDecoded = normalizeImageMimeType(decodedMimeType);
        if (normalizedDecoded != null) {
            return normalizedDecoded;
        }
        String normalizedHttp = normalizeImageMimeType(httpContentType);
        return normalizedHttp != null ? normalizedHttp : "image/jpeg";
    }

    private static String normalizeImageMimeType(String rawMime) {
        if (rawMime == null) {
            return null;
        }
        String lower = rawMime.trim().toLowerCase(Locale.US);
        if (lower.isEmpty()) {
            return null;
        }
        if (lower.contains("png")) {
            return "image/png";
        }
        if (lower.contains("webp")) {
            return "image/webp";
        }
        if (lower.contains("jpeg") || lower.contains("jpg")) {
            return "image/jpeg";
        }
        return null;
    }

    static String extensionForMimeType(String mime) {
        if ("image/png".equals(mime)) {
            return ".png";
        }
        if ("image/webp".equals(mime)) {
            return ".webp";
        }
        return ".jpg";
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
        final String ext = extensionForMimeType(mime);
        final String fileName = "Locket_Avatar_" + System.currentTimeMillis() + ext;

        Thread saver = new Thread(() -> {
            boolean saved = writeBytesToGallery(appCtx, data, mime, fileName);
            mainHandler.post(() -> {
                Toast.makeText(
                        appCtx,
                        saved ? "Saved avatar to Pictures/Locket" : "Could not save avatar",
                        Toast.LENGTH_SHORT
                ).show();
                if (!cancelled && isShowing()) {
                    saveButton.setEnabled(true);
                    saveButton.setAlpha(1f);
                }
            });
        }, "LocketAvatarSave");
        saver.setDaemon(true);
        saver.start();
    }

    @SuppressWarnings("deprecation")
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
            File picturesDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES);
            File targetDir = new File(picturesDir, "Locket");
            if (!targetDir.exists() && !targetDir.mkdirs()) {
                return false;
            }
            File targetFile = new File(targetDir, fileName);
            out = new FileOutputStream(targetFile);
            out.write(data);
            out.flush();
            out.close();
            out = null;
            MediaScannerConnection.scanFile(
                    ctx,
                    new String[]{targetFile.getAbsolutePath()},
                    new String[]{mime},
                    null
            );
            return true;
        } catch (Exception ex) {
            LocketLogger.w(LOG_TAG, "Failed saving avatar: " + ex.getMessage());
            return false;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pendingUri != null && !committed) {
                try {
                    resolver.delete(pendingUri, null, null);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }
}
