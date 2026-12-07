package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime helpers for Wave 3 Media, Composer, Menus & Settings Entry:
 * ExternalGallery, GalleryToChat, SystemCamera, InstantGallery, MediaCaption (PutWordsAbovePhoto),
 * LinkPlayer (in-chat YouTube/TikTok/IG/FB WebView), SaveVoiceButton, OwnChatSounds,
 * CustomizeMessageActions, HideChatMenuItems, HideProfileMenuItems, and OpenSettingsFromMenu/LogoLongPress.
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerMediaAndMenusHelpers {
    public static final String EXTRA_ZAXOR_GALLERY = "zaxor_external_gallery";
    public static final String EXTRA_ZAXOR_CAMERA = "zaxor_system_camera";
    public static final String EXTRA_ZAXOR_ONE_ITEM = "zaxor_gallery_one_item";
    public static final int EXTERNAL_MEDIA_REQUEST_CODE = 1112;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<Integer, String> SOUND_NAME_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> HIDDEN_CHAT_MENU_KEYS = new java.util.concurrent.CopyOnWriteArraySet<>();
    private static final Set<String> HIDDEN_PROFILE_MENU_TITLES = new java.util.concurrent.CopyOnWriteArraySet<>();
    private static final Set<String> HIDDEN_MSG_ACTIONS = new java.util.concurrent.CopyOnWriteArraySet<>();
    private static final java.util.Map<Activity, Dialog> ACTIVE_VIDEO_DIALOGS =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile boolean menuPrefsLoaded;
    private static final String TAG_SAVE_VOICE_PILL = "zaxor_save_voice_pill";
    private static final java.util.concurrent.ExecutorService VOICE_SAVE_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "zaxor-voice-btn");
                t.setDaemon(true);
                return t;
            });
    private static volatile Uri lastPlayedVoiceUri;
    private static volatile Uri lastCapturedCameraUri;
    private static volatile java.lang.ref.SoftReference<Bitmap> pendingInstantBitmap =
            new java.lang.ref.SoftReference<>(null);

    public static synchronized void resetCaches() {
        menuPrefsLoaded = false;
        HIDDEN_CHAT_MENU_KEYS.clear();
        HIDDEN_PROFILE_MENU_TITLES.clear();
        HIDDEN_MSG_ACTIONS.clear();
        pendingInstantBitmap = new java.lang.ref.SoftReference<>(null);
    }

    public static void dismissVideoDialogsForActivity(Activity activity) {
        if (activity == null) return;
        Dialog d = ACTIVE_VIDEO_DIALOGS.remove(activity);
        if (d != null && d.isShowing()) {
            try { d.dismiss(); } catch (Throwable ignored) {}
        }
    }

    private static final Pattern YT_ID = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|shorts/|embed/)|youtu\\.be/)([A-Za-z0-9_-]{11})");
    private static final Pattern TIKTOK_ID = Pattern.compile("tiktok\\.com/.*/video/(\\d+)");
    private static final Pattern IG_CODE = Pattern.compile("instagram\\.com/(?:p|reel|tv)/([A-Za-z0-9_-]+)");

    private MessengerMediaAndMenusHelpers() {}

    // ── Open Settings From Menu & Logo Long-Press ───────────────────────────

    public static void onLogoLongPressed(Context ctx) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.OPEN_SETTINGS_FROM_MENU)) return;
        openSettingsFromContext(ctx);
    }

    public static void openSettingsFromContext(Context ctx) {
        try {
            Activity cur = ctx instanceof Activity ? (Activity) ctx : MessengerRuntime.getCurrentActivity();
            if (cur != null && !cur.isFinishing() && !cur.isDestroyed()) {
                MessengerSettingsDialog.show(cur);
                return;
            }
            Context c = ctx != null ? ctx : MessengerSettings.getAppContext();
            if (c != null) {
                Intent i = new Intent(c, MessengerSettingsActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            }
        } catch (Throwable t) {
            MessengerLogger.e("openSettingsFromContext failed", t);
        }
    }

    // ── External Gallery & Gallery To Chat ──────────────────────────────────

    public static Bundle createExternalGalleryBundle() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.OPEN_GALLERY_APP)) return null;
        Bundle b = new Bundle();
        b.putBoolean(EXTRA_ZAXOR_GALLERY, true);
        return b;
    }

    public static boolean isGalleryToChatEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.OPEN_GALLERY_APP)
                && MessengerSettings.isActive(MessengerPatchFeature.PUT_GALLERY_PICKS_IN_CHAT);
    }

    public static boolean forceGalleryTrayEnabled(boolean stock) {
        return stock || isGalleryToChatEnabled();
    }

    private static final String TAG_INSTANT_GALLERY_PILL = "zaxor_instant_gallery_pill";
    private static final ThreadLocal<Boolean> CAPTION_SENT_AHEAD = new ThreadLocal<>();

    public static Intent maybeSwapExternalMediaIntent(Intent stockIntent, Bundle params) {
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return stockIntent;
            boolean explicitGallery = params != null && params.getBoolean(EXTRA_ZAXOR_GALLERY, false);
            boolean explicitCamera = params != null && params.getBoolean(EXTRA_ZAXOR_CAMERA, false);
            String action = stockIntent != null ? stockIntent.getAction() : null;
            String compCls = (stockIntent != null && stockIntent.getComponent() != null)
                    ? stockIntent.getComponent().getClassName() : "";
            boolean looksGallery = explicitGallery
                    || Intent.ACTION_PICK.equals(action)
                    || Intent.ACTION_GET_CONTENT.equals(action)
                    || Intent.ACTION_OPEN_DOCUMENT.equals(action)
                    || compCls.contains("MediaPicker") || compCls.contains("GalleryPicker");
            boolean looksCamera = explicitCamera
                    || android.provider.MediaStore.ACTION_IMAGE_CAPTURE.equals(action)
                    || android.provider.MediaStore.ACTION_VIDEO_CAPTURE.equals(action)
                    || compCls.contains("ExternalCamera");
            if (looksGallery && MessengerSettings.isActive(MessengerPatchFeature.OPEN_GALLERY_APP)) {
                Intent i = new Intent(ctx, MessengerGalleryActivity.class);
                i.putExtra(EXTRA_ZAXOR_GALLERY, true);
                return i;
            }
            if (looksCamera && MessengerSettings.isActive(MessengerPatchFeature.USE_PHONE_CAMERA_APP)) {
                Intent i = new Intent(ctx, MessengerCameraActivity.class);
                i.putExtra(EXTRA_ZAXOR_CAMERA, true);
                return i;
            }
        } catch (Throwable ignored) {}
        return stockIntent;
    }

    public static int maybeSwapMediaRequestCode(Intent intent, int stockCode) {
        if (intent != null && (intent.getBooleanExtra(EXTRA_ZAXOR_GALLERY, false)
                || intent.getBooleanExtra(EXTRA_ZAXOR_CAMERA, false))) {
            return EXTERNAL_MEDIA_REQUEST_CODE;
        }
        return stockCode;
    }

    // ── Use Phone Camera App ────────────────────────────────────────────────

    public static void markCameraBundle(Bundle b) {
        if (b != null && MessengerSettings.isActive(MessengerPatchFeature.USE_PHONE_CAMERA_APP)) {
            b.putBoolean(EXTRA_ZAXOR_CAMERA, true);
        }
    }

    public static void setLastCapturedCameraUri(Uri uri) {
        lastCapturedCameraUri = uri;
    }

    public static boolean isTrustedCapturedUri(Uri uri) {
        if (uri == null || !MessengerSettings.isActive(MessengerPatchFeature.USE_PHONE_CAMERA_APP)) return false;
        Uri last = lastCapturedCameraUri;
        return last != null && last.equals(uri);
    }

    // ── Send Instants From Gallery ──────────────────────────────────────────

    public static boolean isSendInstantsFromGalleryEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SEND_INSTANTS_FROM_GALLERY);
    }

    public static void setPendingInstantBitmap(Bitmap bmp) {
        pendingInstantBitmap = new java.lang.ref.SoftReference<>(bmp);
    }

    public static Bitmap replaceInstantFrameIfReady(Bitmap stock) {
        if (!isSendInstantsFromGalleryEnabled()) return stock;
        Bitmap picked = pendingInstantBitmap.get();
        if (picked == null || picked.isRecycled()) return stock;
        pendingInstantBitmap = new java.lang.ref.SoftReference<>(null);
        if (stock == null) return picked;
        return centerCropBitmap(picked, stock.getWidth(), stock.getHeight());
    }

    static Bitmap centerCropBitmap(Bitmap src, int targetW, int targetH) {
        if (src == null || targetW <= 0 || targetH <= 0) return src;
        int sw = src.getWidth();
        int sh = src.getHeight();
        if (sw <= 0 || sh <= 0) return src;
        float scale = Math.max((float) targetW / sw, (float) targetH / sh);
        int cropW = Math.min(sw, Math.round(targetW / scale));
        int cropH = Math.min(sh, Math.round(targetH / scale));
        int x = Math.max(0, (sw - cropW) / 2);
        int y = Math.max(0, (sh - cropH) / 2);
        try {
            Bitmap cropped = Bitmap.createBitmap(src, x, y, cropW, cropH);
            Bitmap scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true);
            if (cropped != scaled && cropped != src) {
                cropped.recycle();
            }
            return scaled;
        } catch (Throwable ignored) {
            return src;
        }
    }

    public static Bitmap decodeOrientedGalleryBitmap(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / sample > 2048) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                bmp = BitmapFactory.decodeStream(is, null, opts);
            }
            if (bmp == null) return null;
            int rot = 0;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is != null) {
                    ExifInterface exif = new ExifInterface(is);
                    int o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    if (o == ExifInterface.ORIENTATION_ROTATE_90) rot = 90;
                    else if (o == ExifInterface.ORIENTATION_ROTATE_180) rot = 180;
                    else if (o == ExifInterface.ORIENTATION_ROTATE_270) rot = 270;
                }
            } catch (Throwable ignored) {}
            if (rot != 0) {
                Matrix m = new Matrix();
                m.postRotate(rot);
                Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                if (rotated != bmp) bmp.recycle();
                return rotated;
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void attachInstantGalleryPillOnActivity(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isSendInstantsFromGalleryEnabled()) return;
        String clsName = activity.getClass().getName();
        if (!clsName.contains("Quicksnap") && !clsName.contains("Instant") && !clsName.contains("Montage")) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) content;
            if (root.findViewWithTag(TAG_INSTANT_GALLERY_PILL) != null) return;
            TextView pill = new TextView(activity);
            pill.setTag(TAG_INSTANT_GALLERY_PILL);
            pill.setText(MessengerI18n.t("🖼 Chọn ảnh thư viện", "🖼 Pick from gallery"));
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pill.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(activity, 12), dp(activity, 7), dp(activity, 12), dp(activity, 7));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xDD0A66FF);
            bg.setCornerRadius(dp(activity, 18));
            pill.setBackground(bg);
            pill.setOnClickListener(v -> {
                try {
                    Intent i = new Intent(activity, MessengerGalleryActivity.class);
                    i.putExtra("zaxor_instant_frame", true);
                    activity.startActivity(i);
                } catch (Throwable ignored) {}
            });
            android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START);
            lp.leftMargin = dp(activity, 14);
            lp.topMargin = dp(activity, 52);
            root.addView(pill, lp);
        } catch (Throwable ignored) {}
    }

    // ── Put Words Above Photo ───────────────────────────────────────────────

    public static boolean shouldSendCaptionBeforeMedia(String kind) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.PUT_WORDS_ABOVE_PHOTO)) return false;
        return kind == null || !"sticker".equalsIgnoreCase(kind);
    }

    public static void markCaptionSentAhead() {
        CAPTION_SENT_AHEAD.set(Boolean.TRUE);
    }

    public static boolean consumeCaptionSentAhead() {
        Boolean v = CAPTION_SENT_AHEAD.get();
        if (Boolean.TRUE.equals(v)) {
            CAPTION_SENT_AHEAD.remove();
            return true;
        }
        return false;
    }

    // ── Play Video Links In Chat (Floating WebView Embed Dialog) ────────────

    public static boolean tryPlayVideoLinkInChat(final Context ctx, final Uri uri) {
        if (ctx == null || uri == null) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.PLAY_VIDEO_LINKS_IN_CHAT)) return false;
        final Uri effectiveUri = MessengerLinkCleaner.cleanUri(uri);
        final String embedUrl = resolveVideoEmbedUrl((effectiveUri != null ? effectiveUri : uri).toString());
        if (embedUrl == null) return false;
        Activity host = ctx instanceof Activity ? (Activity) ctx : MessengerRuntime.getCurrentActivity();
        if (host == null || host.isFinishing() || host.isDestroyed()) return false;
        final Uri targetUri = effectiveUri != null ? effectiveUri : uri;
        MAIN.post(() -> showInChatVideoDialog(host, embedUrl, targetUri));
        return true;
    }

    private static boolean isAllowedHost(String host, String rootDomain) {
        return host != null && (host.equals(rootDomain) || host.endsWith("." + rootDomain));
    }

    private static boolean isAllowedEmbedHost(String host) {
        return isAllowedHost(host, "youtube-nocookie.com")
                || isAllowedHost(host, "youtube.com")
                || isAllowedHost(host, "tiktok.com")
                || isAllowedHost(host, "instagram.com")
                || isAllowedHost(host, "facebook.com")
                || isAllowedHost(host, "fbcdn.net");
    }

    public static String resolveVideoEmbedUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return null;
        String scheme = null;
        String host = null;
        String path = null;
        try {
            java.net.URI parsed = java.net.URI.create(rawUrl.trim());
            scheme = parsed.getScheme() != null ? parsed.getScheme().toLowerCase(Locale.ROOT) : null;
            host = parsed.getHost() != null ? parsed.getHost().toLowerCase(Locale.ROOT) : null;
            path = parsed.getPath() != null ? parsed.getPath().toLowerCase(Locale.ROOT) : "";
        } catch (Throwable ignored) {
            return null;
        }
        if ((!"http".equals(scheme) && !"https".equals(scheme)) || host == null) return null;

        if (isAllowedHost(host, "youtube.com") || isAllowedHost(host, "youtu.be")) {
            Matcher yt = YT_ID.matcher(rawUrl);
            if (yt.find()) {
                return "https://www.youtube-nocookie.com/embed/" + yt.group(1) + "?autoplay=1&playsinline=1";
            }
        }
        if (isAllowedHost(host, "tiktok.com")) {
            Matcher tt = TIKTOK_ID.matcher(rawUrl);
            if (tt.find()) {
                return "https://www.tiktok.com/embed/v2/" + tt.group(1);
            }
        }
        if (isAllowedHost(host, "instagram.com")) {
            Matcher ig = IG_CODE.matcher(rawUrl);
            if (ig.find()) {
                return "https://www.instagram.com/p/" + ig.group(1) + "/embed/";
            }
        }
        if (isAllowedHost(host, "fb.watch")
                || (isAllowedHost(host, "facebook.com") && (path.contains("/videos/") || path.contains("/reel/")))) {
            return "https://www.facebook.com/plugins/video.php?href=" + Uri.encode(rawUrl.trim()) + "&show_text=false";
        }
        return null;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private static void showInChatVideoDialog(final Activity activity, final String embedUrl, final Uri originalUri) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        dismissVideoDialogsForActivity(activity);
        try {
            final Dialog dlg = new Dialog(activity);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

            final LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF0A0F1E);
            bg.setCornerRadius(dp(activity, 16));
            root.setBackground(bg);

            LinearLayout bar = new LinearLayout(activity);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));

            TextView title = new TextView(activity);
            title.setText(MessengerI18n.t("Trình phát video Messenger X0R", "Messenger X0R Video Player"));
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bar.addView(title);

            TextView ext = new TextView(activity);
            ext.setText(MessengerI18n.t("Mở ngoài", "Open"));
            ext.setTextColor(0xFF38BDF8);
            ext.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            ext.setOnClickListener(v -> {
                dlg.dismiss();
                try {
                    String s = originalUri != null ? originalUri.getScheme() : null;
                    if ("http".equalsIgnoreCase(s) || "https".equalsIgnoreCase(s)) {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, originalUri));
                    }
                } catch (Throwable ignored) {}
            });
            bar.addView(ext);

            TextView close = new TextView(activity);
            close.setText("✕");
            close.setTextColor(Color.WHITE);
            close.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 6), dp(activity, 4));
            close.setOnClickListener(v -> dlg.dismiss());
            bar.addView(close);
            root.addView(bar);

            final WebView wv = new WebView(activity);
            WebSettings ws = wv.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(false);
            ws.setAllowFileAccess(false);
            ws.setAllowContentAccess(false);
            ws.setCacheMode(WebSettings.LOAD_NO_CACHE);
            ws.setMediaPlaybackRequiresUserGesture(false);
            try {
                CookieManager.getInstance().setAcceptThirdPartyCookies(wv, false);
            } catch (Throwable ignored) {}
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                    Uri u = request != null ? request.getUrl() : null;
                    String sc = u != null ? u.getScheme() : null;
                    String h = u != null ? u.getHost() : null;
                    return !("https".equalsIgnoreCase(sc) && isAllowedEmbedHost(h != null ? h.toLowerCase(Locale.ROOT) : null));
                }
            });
            wv.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 320)));
            root.addView(wv);

            dlg.setContentView(root);
            dlg.setOnDismissListener(d -> {
                ACTIVE_VIDEO_DIALOGS.remove(activity);
                try {
                    wv.stopLoading();
                    wv.loadUrl("about:blank");
                    root.removeView(wv);
                    wv.removeAllViews();
                    wv.destroy();
                } catch (Throwable ignored) {}
            });
            ACTIVE_VIDEO_DIALOGS.put(activity, dlg);
            wv.loadUrl(embedUrl);
            dlg.show();
            Window w = dlg.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                w.setBackgroundDrawableResource(android.R.color.transparent);
            }
        } catch (Throwable t) {
            MessengerLogger.w("showInChatVideoDialog failed: " + t.getMessage());
        }
    }

    // ── Save Voice Button (On-Demand + API 26–35 Non-Root MediaStore) ───────

    public static boolean isSaveVoiceButtonEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SAVE_VOICE_BUTTON);
    }

    public static String saveVoiceButtonLabel() {
        return MessengerI18n.t("Lưu tin nhắn thoại", "Save voice message");
    }

    /** Called by SaveVoiceMessages hook whenever Messenger resolves a voice message audio URI. */
    public static void onVoiceUriResolved(final Uri uri) {
        if (uri == null) return;
        lastPlayedVoiceUri = uri;
        if (isSaveVoiceButtonEnabled()) {
            MAIN.post(() -> showSaveVoicePill(uri));
        }
    }

    public static Uri getLastPlayedVoiceUri() {
        return lastPlayedVoiceUri;
    }

    private static void showSaveVoicePill(final Uri uri) {
        if (uri == null || !isSaveVoiceButtonEnabled()) return;
        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (act instanceof MessengerSettingsActivity) return;
        try {
            View content = act.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) content;
            View prev = root.findViewWithTag(TAG_SAVE_VOICE_PILL);
            if (prev != null) root.removeView(prev);

            final TextView pill = new TextView(act);
            pill.setTag(TAG_SAVE_VOICE_PILL);
            pill.setText("⬇ " + saveVoiceButtonLabel());
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            pill.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(act, 14), dp(act, 8), dp(act, 14), dp(act, 8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE0A66FF);
            bg.setCornerRadius(dp(act, 20));
            bg.setStroke(dp(act, 1), 0x667DD3FC);
            pill.setBackground(bg);
            pill.setElevation(dp(act, 8));
            pill.setOnClickListener(v -> {
                root.removeView(pill);
                final Context appCtx = act.getApplicationContext();
                VOICE_SAVE_EXEC.execute(() -> {
                    final boolean ok = saveVoiceUriNonRoot(appCtx, uri);
                    MAIN.post(() -> Toast.makeText(appCtx, ok
                            ? MessengerI18n.t("Đã lưu tin nhắn thoại vào thư mục Recordings/Music Messenger!",
                                    "Saved voice message to Recordings/Music Messenger!")
                            : MessengerI18n.t("Không thể lưu tin nhắn thoại này.",
                                    "Could not save this voice message."), Toast.LENGTH_SHORT).show());
                });
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.bottomMargin = dp(act, 148);
            root.addView(pill, lp);

            MAIN.postDelayed(() -> {
                try {
                    if (pill.getParent() == root) root.removeView(pill);
                } catch (Throwable ignored) {}
            }, 12_000L);
        } catch (Throwable ignored) {}
    }

    @SuppressLint("InlinedApi")
    public static boolean saveVoiceUriNonRoot(Context ctx, Uri sourceUri) {
        if (ctx == null || sourceUri == null) return false;
        try {
            byte[] data;
            if ("file".equalsIgnoreCase(sourceUri.getScheme())) {
                File f = new File(sourceUri.getPath());
                if (!f.isFile()) return false;
                data = readAllBytes(new java.io.FileInputStream(f));
            } else {
                try (InputStream is = ctx.getContentResolver().openInputStream(sourceUri)) {
                    if (is == null) return false;
                    data = readAllBytes(is);
                }
            }
            if (data == null || data.length == 0) return false;
            String ext = sniffAudioExt(data);
            String mime = "ogg".equals(ext) ? "audio/ogg" : "mp3".equals(ext) ? "audio/mpeg" : "audio/mp4";
            String name = "Voice_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + "." + ext;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                String rel = Build.VERSION.SDK_INT >= 31
                        ? Environment.DIRECTORY_RECORDINGS + "/Messenger"
                        : Environment.DIRECTORY_MUSIC + "/Messenger";
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri outUri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (outUri == null) return false;
                try {
                    try (OutputStream os = cr.openOutputStream(outUri)) {
                        if (os == null) {
                            cr.delete(outUri, null, null);
                            return false;
                        }
                        os.write(data);
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    cr.update(outUri, done, null, null);
                    return true;
                } catch (Throwable writeErr) {
                    try { cr.delete(outUri, null, null); } catch (Throwable ignored) {}
                    throw writeErr;
                }
            }
            File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Messenger");
            if (!dir.exists()) dir.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(new File(dir, name))) {
                fos.write(data);
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.e("saveVoiceUriNonRoot failed", t);
            return false;
        }
    }

    static String sniffAudioExt(byte[] b) {
        if (b.length >= 4 && b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S') return "ogg";
        if (b.length >= 3 && b[0] == 'I' && b[1] == 'D' && b[2] == '3') return "mp3";
        return "m4a";
    }

    private static byte[] readAllBytes(InputStream is) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        try {
            while ((n = is.read(buf)) != -1) {
                if (n == 0) continue;
                if (out.size() + n > 25 * 1024 * 1024) return null;
                out.write(buf, 0, n);
            }
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
        }
        return out.toByteArray();
    }

    // ── Runtime Own Chat Sounds (AssetFileDescriptor override) ──────────────

    public static AssetFileDescriptor openCustomChatSoundFd(Resources res, int resId) {
        if (res != null && MessengerSettings.isActive(MessengerPatchFeature.CUSTOM_CHAT_SOUNDS)) {
            try {
                String key = SOUND_NAME_CACHE.get(resId);
                if (key == null) {
                    String entry = res.getResourceEntryName(resId);
                    key = entry != null ? entry : "";
                    SOUND_NAME_CACHE.put(resId, key);
                }
                Context ctx = MessengerSettings.getAppContext();
                if (ctx != null && !key.isEmpty()) {
                    File custom = new File(ctx.getFilesDir(), "zaxor-sound-" + key);
                    if (custom.isFile() && custom.length() > 0 && custom.length() <= 2 * 1024 * 1024) {
                        ParcelFileDescriptor pfd = ParcelFileDescriptor.open(custom, ParcelFileDescriptor.MODE_READ_ONLY);
                        return new AssetFileDescriptor(pfd, 0, custom.length());
                    }
                }
            } catch (Throwable ignored) {}
        }
        return res != null ? res.openRawResourceFd(resId) : null;
    }

    // ── Customize Message Actions, Hide Chat Menu Items, Hide Profile Menu ──

    private static void ensureMenuPrefsLoaded() {
        if (menuPrefsLoaded) return;
        synchronized (HIDDEN_CHAT_MENU_KEYS) {
            if (menuPrefsLoaded) return;
            loadCsvInto(MessengerSettings.KEY_CHAT_MENU_HIDDEN, HIDDEN_CHAT_MENU_KEYS);
            loadCsvInto(MessengerSettings.KEY_PROFILE_MENU_HIDDEN, HIDDEN_PROFILE_MENU_TITLES);
            loadCsvInto(MessengerSettings.KEY_MSG_ACTIONS_HIDDEN, HIDDEN_MSG_ACTIONS);
            menuPrefsLoaded = true;
        }
    }

    private static void loadCsvInto(String prefKey, Set<String> target) {
        String raw = MessengerSettings.getString(prefKey, "");
        if (raw == null || raw.trim().isEmpty()) return;
        for (String part : raw.split(",")) {
            String s = part.trim();
            if (!s.isEmpty()) target.add(s.toLowerCase(Locale.ROOT));
        }
    }

    public static synchronized void setHiddenChatMenuCsv(String csv) {
        MessengerSettings.putString(MessengerSettings.KEY_CHAT_MENU_HIDDEN, csv != null ? csv.trim() : "");
        HIDDEN_CHAT_MENU_KEYS.clear();
        loadCsvInto(MessengerSettings.KEY_CHAT_MENU_HIDDEN, HIDDEN_CHAT_MENU_KEYS);
        menuPrefsLoaded = true;
    }

    public static synchronized void setHiddenProfileMenuCsv(String csv) {
        MessengerSettings.putString(MessengerSettings.KEY_PROFILE_MENU_HIDDEN, csv != null ? csv.trim() : "");
        HIDDEN_PROFILE_MENU_TITLES.clear();
        loadCsvInto(MessengerSettings.KEY_PROFILE_MENU_HIDDEN, HIDDEN_PROFILE_MENU_TITLES);
        menuPrefsLoaded = true;
    }

    public static synchronized void setHiddenMessageActionsCsv(String csv) {
        MessengerSettings.putString(MessengerSettings.KEY_MSG_ACTIONS_HIDDEN, csv != null ? csv.trim() : "");
        HIDDEN_MSG_ACTIONS.clear();
        loadCsvInto(MessengerSettings.KEY_MSG_ACTIONS_HIDDEN, HIDDEN_MSG_ACTIONS);
        menuPrefsLoaded = true;
    }

    public static String getHiddenChatMenuCsv() {
        return MessengerSettings.getString(MessengerSettings.KEY_CHAT_MENU_HIDDEN, "");
    }

    public static String getHiddenProfileMenuCsv() {
        return MessengerSettings.getString(MessengerSettings.KEY_PROFILE_MENU_HIDDEN, "");
    }

    public static String getHiddenMessageActionsCsv() {
        return MessengerSettings.getString(MessengerSettings.KEY_MSG_ACTIONS_HIDDEN, "");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object injectSaveVoiceAction(Object listObj) {
        Object filtered = filterMessageActions(listObj);
        if (filtered == null || !(filtered instanceof List)
                || !MessengerSettings.isActive(MessengerPatchFeature.SAVE_VOICE_BUTTON)) {
            return filtered;
        }
        try {
            List src = (List) filtered;
            boolean hasVoiceHint = false;
            for (Object item : src) {
                if (item == null) continue;
                String s = item.toString().toLowerCase(Locale.ROOT);
                if (s.contains("voice") || s.contains("audio") || s.contains("transcrib")) {
                    hasVoiceHint = true;
                    break;
                }
            }
            if (hasVoiceHint) {
                final Uri recent = lastPlayedVoiceUri;
                MAIN.post(() -> {
                    if (recent != null) {
                        showSaveVoicePill(recent);
                    } else {
                        Context ctx = MessengerSettings.getAppContext();
                        if (ctx != null) {
                            Toast.makeText(ctx, MessengerI18n.t(
                                    "Chạm phát tin nhắn thoại 1 giây để hiện nút Lưu thoại!",
                                    "Play the voice message briefly to surface the Save voice button!"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        } catch (Throwable ignored) {}
        return filtered;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object filterMessageActions(Object listObj) {
        if (listObj == null || !(listObj instanceof List)) return listObj;
        if (!MessengerSettings.isActive(MessengerPatchFeature.CUSTOMIZE_MESSAGE_ACTIONS)) return listObj;
        ensureMenuPrefsLoaded();
        if (HIDDEN_MSG_ACTIONS.isEmpty()) return listObj;
        List src = (List) listObj;
        List out = new ArrayList(src.size());
        boolean changed = false;
        for (Object item : src) {
            String tag = extractEnumName(item);
            if (tag != null && HIDDEN_MSG_ACTIONS.contains(tag.toLowerCase(Locale.ROOT)) && !"MORE".equalsIgnoreCase(tag)) {
                changed = true;
                continue;
            }
            out.add(item);
        }
        if (!changed || out.isEmpty()) return listObj;
        return MessengerPrivacyAndContactsHelpers.toImmutableListIfNeeded(listObj, out);
    }

    public static void filterChatLongPressRows(ArrayList<?> rows) {
        if (rows == null || rows.size() <= 1) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.HIDE_CHAT_MENU_ITEMS)) return;
        ensureMenuPrefsLoaded();
        if (HIDDEN_CHAT_MENU_KEYS.isEmpty()) return;
        try {
            List<Object> kept = new ArrayList<>(rows.size());
            for (Object row : rows) {
                String text = row != null ? row.toString().toLowerCase(Locale.ROOT) : "";
                boolean hide = false;
                for (String k : HIDDEN_CHAT_MENU_KEYS) {
                    if (!k.isEmpty() && text.contains(k)) {
                        hide = true;
                        break;
                    }
                }
                if (!hide) kept.add(row);
            }
            if (!kept.isEmpty() && kept.size() < rows.size()) {
                @SuppressWarnings("unchecked")
                ArrayList<Object> raw = (ArrayList<Object>) rows;
                raw.clear();
                raw.addAll(kept);
            }
        } catch (Throwable ignored) {}
    }

    public static void filterProfilePopupMenu(Object popup) {
        if (popup == null || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_PROFILE_MENU_ITEMS)) return;
        ensureMenuPrefsLoaded();
        if (HIDDEN_PROFILE_MENU_TITLES.isEmpty()) return;
        try {
            Menu menu = findMenuField(popup);
            if (menu == null || menu.size() <= 1) return;
            int visibleCount = 0;
            List<MenuItem> toHide = new ArrayList<>();
            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                if (item == null || !item.isVisible()) continue;
                CharSequence t = item.getTitle();
                String lower = t != null ? t.toString().toLowerCase(Locale.ROOT) : "";
                boolean match = false;
                for (String h : HIDDEN_PROFILE_MENU_TITLES) {
                    if (!h.isEmpty() && lower.contains(h)) {
                        match = true;
                        break;
                    }
                }
                if (match) toHide.add(item);
                else visibleCount++;
            }
            if (visibleCount > 0) {
                for (MenuItem item : toHide) item.setVisible(false);
            }
        } catch (Throwable ignored) {}
    }

    private static Menu findMenuField(Object obj) {
        Class<?> c = obj.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (Menu.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Menu) return (Menu) v;
                    } catch (Throwable ignored) {}
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static String extractEnumName(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Enum<?>) return ((Enum<?>) obj).name();
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (f.getType().isEnum()) {
                try {
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    if (v instanceof Enum<?>) return ((Enum<?>) v).name();
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    static void clearTestState() {
        SOUND_NAME_CACHE.clear();
        HIDDEN_CHAT_MENU_KEYS.clear();
        HIDDEN_PROFILE_MENU_TITLES.clear();
        HIDDEN_MSG_ACTIONS.clear();
        menuPrefsLoaded = false;
        lastCapturedCameraUri = null;
        lastPlayedVoiceUri = null;
        pendingInstantBitmap = new java.lang.ref.SoftReference<>(null);
        CAPTION_SENT_AHEAD.remove();
    }
}
