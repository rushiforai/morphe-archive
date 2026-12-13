/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.input.InputManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.WindowManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Runtime helpers for Save Any Story, Save Voice Messages (non-root MediaStore),
 * Offer View Once Everywhere, Paste Photo into Composer, Custom Chat Sounds,
 * Hide Your Story on Share, Hide Recent Photo Card, and Bubble Keyboard Fix.
 */
@SuppressWarnings("unused")
public final class MessengerVoiceAndStoryHelpers {
    private static final int VOICE_MAX_BYTES = 25 * 1024 * 1024;
    private static final int PASTE_GALLERY_REQUEST_CODE = 1112;

    private static final String SHA_SOUND_SEND =
            "f4751c0839ad07327aec9c097221e4a3fcbdd461bc6b303a2522051366498c9c";
    private static final String SHA_SOUND_SENT =
            "e765cf8d429db8aa6e24cfea5ecb7a147b940ebf837523ca0161df3365524f7";
    private static final String SHA_SOUND_IN_APP =
            "dfcdabe221fe3b72b3d052d446b5249cf0470af8defc1ac316c5d68a3704f60f";

    private static final ExecutorService VOICE_EXEC = new ThreadPoolExecutor(
            0, 1, 15L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(8),
            r -> {
                Thread t = new Thread(r, "ZaxorMessenger-VoiceSave");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.DiscardOldestPolicy()
    );

    private static final Set<String> SAVED_VOICE_HASHES =
            Collections.synchronizedSet(new LinkedHashSet<>());

    private MessengerVoiceAndStoryHelpers() {}

    // ── Save Any Story ──────────────────────────────────────────────────────

    public static boolean isSaveAnyStoryEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SAVE_ANY_STORY);
    }

    // ── Save Voice Messages on Play (Non-Root MediaStore) ───────────────────

    public static void onVoicePlayed(Uri uri) {
        if (uri == null) return;
        final String scheme = uri.getScheme();
        if (!"file".equalsIgnoreCase(scheme) && !"content".equalsIgnoreCase(scheme)) return;
        MessengerMediaAndMenusHelpers.onVoiceUriResolved(uri);
        if (!MessengerSettings.isActive(MessengerPatchFeature.SAVE_VOICE_MESSAGES)) {
            return;
        }
        if (Build.VERSION.SDK_INT < 29) {
            MessengerLogger.w("Voice auto-save requires Android 10+ (MediaStore RELATIVE_PATH)");
            return;
        }
        final Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        final Uri target = uri;
        try {
            VOICE_EXEC.execute(() -> saveVoiceSync(ctx, target));
        } catch (Throwable t) {
            MessengerLogger.w("Voice save queue skipped: " + t.getClass().getSimpleName());
        }
    }

    private static void saveVoiceSync(Context ctx, Uri uri) {
        try {
            byte[] data = readVoiceBytes(ctx, uri);
            if (data == null || data.length < 32) return;
            String hash = sha256Hex(data);
            if (hash == null || SAVED_VOICE_HASHES.contains(hash)) return;

            String[] fmt = sniffAudioFormat(data);
            String ext = fmt[0];
            String mime = fmt[1];
            String fileName = "voice_" + hash.substring(0, 12) + "." + ext;
            String relPath = (Build.VERSION.SDK_INT >= 31
                    ? Environment.DIRECTORY_RECORDINGS
                    : Environment.DIRECTORY_MUSIC) + "/Messenger";

            ContentResolver cr = ctx.getContentResolver();
            // Avoid duplicates across app restarts by checking MediaStore first
            try (android.database.Cursor c = cr.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.MediaColumns._ID},
                    MediaStore.MediaColumns.DISPLAY_NAME + "=?",
                    new String[]{fileName},
                    null)) {
                if (c != null && c.moveToFirst()) {
                    recordSavedVoiceHash(hash);
                    return;
                }
            } catch (Throwable ignored) {}

            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);

            Uri out = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
            if (out == null) return;
            try (OutputStream os = cr.openOutputStream(out)) {
                if (os == null) {
                    cr.delete(out, null, null);
                    return;
                }
                os.write(data);
                os.flush();
            } catch (Throwable writeErr) {
                cr.delete(out, null, null);
                throw writeErr;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            cr.update(out, done, null, null);
            recordSavedVoiceHash(hash);
            MessengerLogger.i("Saved voice message to " + relPath + "/" + fileName);
        } catch (Throwable t) {
            MessengerLogger.w("saveVoiceSync skipped: " + t.getClass().getSimpleName());
        }
    }

    private static void recordSavedVoiceHash(String hash) {
        synchronized (SAVED_VOICE_HASHES) {
            SAVED_VOICE_HASHES.add(hash);
            if (SAVED_VOICE_HASHES.size() > 256) {
                Iterator<String> it = SAVED_VOICE_HASHES.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
        }
    }

    private static byte[] readVoiceBytes(Context ctx, Uri uri) throws IOException {
        InputStream in = null;
        try {
            int initialCap = 8192;
            if ("file".equalsIgnoreCase(uri.getScheme())) {
                String p = uri.getPath();
                if (p == null) return null;
                File f = new File(p);
                long len = f.length();
                if (!f.isFile() || len <= 0 || len > VOICE_MAX_BYTES) return null;
                initialCap = (int) len;
                in = new FileInputStream(f);
            } else {
                in = ctx.getContentResolver().openInputStream(uri);
            }
            if (in == null) return null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream(initialCap);
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > VOICE_MAX_BYTES) return null;
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
    }

    static String[] sniffAudioFormat(byte[] b) {
        if (b == null || b.length < 12) return new String[]{"m4a", "audio/mp4"};
        if (b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S') {
            return new String[]{"ogg", "audio/ogg"};
        }
        if (b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p') {
            return new String[]{"m4a", "audio/mp4"};
        }
        if (b[0] == '#' && b[1] == '!' && b[2] == 'A' && b[3] == 'M' && b[4] == 'R') {
            return new String[]{"amr", "audio/amr"};
        }
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'A' && b[10] == 'V' && b[11] == 'E') {
            return new String[]{"wav", "audio/wav"};
        }
        if ((b[0] & 0xFF) == 0x1A && (b[1] & 0xFF) == 0x45
                && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3) {
            return new String[]{"webm", "audio/webm"};
        }
        if ((b[0] == 'I' && b[1] == 'D' && b[2] == '3')
                || ((b[0] & 0xFF) == 0xFF && (b[1] & 0xE0) == 0xE0)) {
            return new String[]{"mp3", "audio/mpeg"};
        }
        return new String[]{"m4a", "audio/mp4"};
    }

    static String sha256Hex(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(bytes);
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte x : dig) {
                sb.append(Character.forDigit((x >> 4) & 0xF, 16));
                sb.append(Character.forDigit(x & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── Android Native Bubbles Mode Gate & Bubble Keyboard Fix ──────────────

    public static boolean shouldForceChatHeadsOnly() {
        return MessengerSettings.isActive(MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT)
                && "chat_heads".equals(MessengerSettings.getBubblesMode());
    }

    public static boolean overrideNativeBubbleRollout(boolean stockValue) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT)) {
            return stockValue;
        }
        String mode = MessengerSettings.getBubblesMode();
        if ("bubbles".equals(mode) && Build.VERSION.SDK_INT >= 30) {
            return true;
        }
        if ("chat_heads".equals(mode)) {
            return false;
        }
        return stockValue;
    }

    public static int adjustBubbleScreenHeight(int stockHeight, View view, Rect visibleRect) {
        if (view == null || visibleRect == null || Build.VERSION.SDK_INT < 30) return stockHeight;
        if (!MessengerSettings.isActive(MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT)) {
            return stockHeight;
        }
        try {
            Activity act = findActivity(view.getContext());
            if (act == null) return stockHeight;
            boolean inBubble = isBubbleActivity(act);
            if (!inBubble) return stockHeight;
            WindowInsets insets = view.getRootWindowInsets();
            if (insets == null) return stockHeight;
            return visibleRect.height() + Api30InsetsHelper.imeAboveNav(insets);
        } catch (Throwable ignored) {
            return stockHeight;
        }
    }

    private static final class Api30InsetsHelper {
        static int imeAboveNav(WindowInsets insets) {
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
            return Math.max(0, ime.bottom - nav.bottom);
        }
    }

    private static Activity findActivity(Context ctx) {
        Context c = ctx;
        int depth = 0;
        while (c instanceof ContextWrapper && depth++ < 10) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    private static boolean isBubbleActivity(Activity act) {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                Method m = Activity.class.getMethod("isLaunchedFromBubble");
                Object res = m.invoke(act);
                if (res instanceof Boolean) return (Boolean) res;
            } catch (Throwable ignored) {}
        }
        return act.getClass().getName().contains("BubblesActivity");
    }

    // ── Chat Heads / Mini Chat Overlay Touch-Modality & Android 12-18 Untrusted-Touch Fix ──

    static final float DEFAULT_MAX_OBSCURING_OPACITY = 0.8f;
    static final int CHAT_HEAD_TYPE_OVERLAY = 2038;

    @SuppressWarnings("deprecation")
    static boolean isOverlayWindowType(int type) {
        return type == CHAT_HEAD_TYPE_OVERLAY
                || type == WindowManager.LayoutParams.TYPE_PHONE
                || type == WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
                || type == WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
                || type == WindowManager.LayoutParams.TYPE_PRIORITY_PHONE
                || type == WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
    }
    static final int CHAT_HEAD_FLAG_DIM_BEHIND = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
    static final int CHAT_HEAD_FLAG_NOT_FOCUSABLE = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    static final int CHAT_HEAD_FLAG_NOT_TOUCHABLE = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    static final int CHAT_HEAD_FLAG_NOT_TOUCH_MODAL = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
    private static final int CUTOUT_SHORT_EDGES = 1;
    private static final int CUTOUT_ALWAYS = 3;

    /**
     * Computes the per-overlay opacity ceiling for {@code overlayCount} stacked passthrough
     * Chat Head overlays under Android 12–18 {@code InputDispatcher}'s combined opacity rule
     * ({@code 1 - prod(1 - alpha_i) <= maxObscuringOpacity}).
     */
    static float computeStackedChatHeadOpacityCap(float maxObscuringOpacity, int overlayCount) {
        float cap = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
                ? maxObscuringOpacity
                : DEFAULT_MAX_OBSCURING_OPACITY;
        if (overlayCount <= 1) return cap;
        double perWindow = 1.0d - Math.pow(Math.max(0.0d, 1.0d - cap), 1.0d / overlayCount);
        float computed = (float) Math.max(0.01d, Math.min(cap, perWindow - 0.005d));
        return Float.isNaN(computed) ? cap : computed;
    }

    private static boolean isTransparentDrawable(Drawable bg) {
        if (bg == null) return true;
        try {
            if (bg instanceof ColorDrawable) {
                return (((ColorDrawable) bg).getColor() >>> 24) == 0;
            }
            @SuppressWarnings("deprecation")
            int opacity = bg.getOpacity();
            return opacity == PixelFormat.TRANSPARENT;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Returns {@code true} strictly for leaf plain transparent touch-proxy {@link View}s
     * ({@code view.getClass() == View.class} with a transparent background), preventing empty
     * {@link ViewGroup} containers from collapsing permanently to 0x0 before child inflation.
     */
    static boolean isTransparentEmptyChatHeadProxy(View view) {
        if (view == null) return false;
        if (view.getClass() != View.class) return false;
        return isTransparentDrawable(view.getBackground());
    }

    static float computeSafeChatHeadAlpha(
            int sdkInt,
            float currentAlpha,
            float maxObscuringOpacity,
            boolean isNotTouchable,
            boolean isVisible
    ) {
        if (!isVisible) return 0.0f;
        float cap = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
                ? maxObscuringOpacity
                : DEFAULT_MAX_OBSCURING_OPACITY;
        if (isNotTouchable) {
            float base = (currentAlpha <= 0.0f || Float.isNaN(currentAlpha)) ? 1.0f : currentAlpha;
            return sdkInt >= 31 ? Math.min(base, cap) : base;
        }
        if ((currentAlpha >= 0.0f && currentAlpha <= cap + 0.01f) || Float.isNaN(currentAlpha)) {
            return 1.0f;
        }
        return currentAlpha;
    }

    static int computeSafeChatHeadFlags(int flags, int width, int height, boolean isVisible) {
        if (!isVisible) {
            return (flags | CHAT_HEAD_FLAG_NOT_TOUCHABLE | CHAT_HEAD_FLAG_NOT_FOCUSABLE)
                    & ~(CHAT_HEAD_FLAG_NOT_TOUCH_MODAL | CHAT_HEAD_FLAG_DIM_BEHIND);
        }
        boolean notTouchable = (flags & CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0;
        if (notTouchable) {
            return (flags | CHAT_HEAD_FLAG_NOT_FOCUSABLE) & ~CHAT_HEAD_FLAG_DIM_BEHIND;
        }
        boolean focusable = (flags & CHAT_HEAD_FLAG_NOT_FOCUSABLE) == 0;
        boolean fullScreen = (width == ViewGroup.LayoutParams.MATCH_PARENT
                && height == ViewGroup.LayoutParams.MATCH_PARENT);
        if (focusable && !fullScreen) {
            return flags | CHAT_HEAD_FLAG_NOT_TOUCH_MODAL;
        }
        return flags;
    }

    private static final class SavedChatHeadState {
        final int addedFlagsMask;
        final int clearedFlagsMask;
        final int width;
        final int height;

        SavedChatHeadState(int addedFlagsMask, int clearedFlagsMask, int width, int height) {
            this.addedFlagsMask = addedFlagsMask;
            this.clearedFlagsMask = clearedFlagsMask;
            this.width = width;
            this.height = height;
        }
    }

    private static final WeakHashMap<Object, SavedChatHeadState> SAVED_CHAT_HEAD_STATES = new WeakHashMap<>();
    private static final WeakHashMap<Object, Boolean> ACTIVE_PASSTHROUGH_CHAT_HEADS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> DETACH_CLEANUP_ATTACHED = new WeakHashMap<>();

    static float computeSafeChatHeadAlpha(
            int sdkInt,
            float currentAlpha,
            float maxObscuringOpacity,
            boolean isNotTouchable,
            boolean isVisible,
            boolean isEmptyTouchProxy
    ) {
        if (!isVisible) return 0.0f;
        if (isNotTouchable && isEmptyTouchProxy) return 0.0f;
        return computeSafeChatHeadAlpha(sdkInt, currentAlpha, maxObscuringOpacity, isNotTouchable, isVisible);
    }

    static void applyChatHeadSanitization(
            Object viewToken,
            int sdkInt,
            float maxOpacity,
            boolean isVisible,
            int width,
            int height,
            int[] inoutFlags,
            float[] inoutAlpha
    ) {
        int[] fwh = { inoutFlags[0], width, height };
        applyChatHeadSanitization(viewToken, sdkInt, maxOpacity, isVisible, false, fwh, inoutAlpha);
        inoutFlags[0] = fwh[0];
    }

    /**
     * Full Hide->Show state-preserving sanitizer (Zalo ChatHeadAction parity):
     * {@code inoutFlagsWH} is {@code [flags, width, height]}; {@code inoutAlpha} is {@code [alpha]}.
     * Collapses invisible or empty plain-View passthrough touch proxies to 0x0 / 0.0f alpha and
     * restores saved visible flags & dimensions cleanly on re-show.
     */
    static void applyChatHeadSanitization(
            Object viewToken,
            int sdkInt,
            float maxOpacity,
            boolean isVisible,
            boolean isPlainViewClass,
            int[] inoutFlagsWH,
            float[] inoutAlpha
    ) {
        int origFlags = inoutFlagsWH[0];
        int origWidth = inoutFlagsWH[1];
        int origHeight = inoutFlagsWH[2];

        if (isVisible && viewToken != null) {
            SavedChatHeadState saved;
            synchronized (SAVED_CHAT_HEAD_STATES) {
                saved = SAVED_CHAT_HEAD_STATES.remove(viewToken);
            }
            if (saved != null) {
                // Undo ONLY the bitmask deltas we injected while preserving any unrelated flags Messenger updated
                origFlags = (origFlags & ~saved.addedFlagsMask) | saved.clearedFlagsMask;
                if (origWidth == 0 && origHeight == 0 && (saved.width != 0 || saved.height != 0)) {
                    origWidth = saved.width;
                    origHeight = saved.height;
                }
            }
        }
        int safeFlags = computeSafeChatHeadFlags(origFlags, origWidth, origHeight, isVisible);
        boolean notTouchable = (safeFlags & CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0;
        boolean isEmptyTouchProxy = (isPlainViewClass && notTouchable);
        if (viewToken != null && (!isVisible || (isEmptyTouchProxy && (origWidth != 0 || origHeight != 0)))) {
            int added = safeFlags & ~origFlags;
            int cleared = origFlags & ~safeFlags;
            synchronized (SAVED_CHAT_HEAD_STATES) {
                if (!SAVED_CHAT_HEAD_STATES.containsKey(viewToken)) {
                    SAVED_CHAT_HEAD_STATES.put(
                            viewToken,
                            new SavedChatHeadState(added, cleared, origWidth, origHeight));
                }
            }
        }
        inoutFlagsWH[0] = safeFlags;
        inoutFlagsWH[1] = isEmptyTouchProxy ? 0 : origWidth;
        inoutFlagsWH[2] = isEmptyTouchProxy ? 0 : origHeight;
        inoutAlpha[0] = computeSafeChatHeadAlpha(
                sdkInt, inoutAlpha[0], maxOpacity, notTouchable, isVisible, isEmptyTouchProxy);
    }

    static void clearSavedChatHeadState(Object viewToken) {
        if (viewToken == null) return;
        synchronized (ACTIVE_PASSTHROUGH_CHAT_HEADS) {
            ACTIVE_PASSTHROUGH_CHAT_HEADS.remove(viewToken);
        }
        SavedChatHeadState saved;
        synchronized (SAVED_CHAT_HEAD_STATES) {
            saved = SAVED_CHAT_HEAD_STATES.remove(viewToken);
        }
        if (saved != null && viewToken instanceof View && (saved.width != 0 || saved.height != 0)) {
            try {
                ViewGroup.LayoutParams lp = ((View) viewToken).getLayoutParams();
                if (lp != null && lp.width == 0 && lp.height == 0) {
                    lp.width = saved.width;
                    lp.height = saved.height;
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void sanitizeChatHeadLayoutParams(View view, WindowManager.LayoutParams lp) {
        if (lp == null || !isOverlayWindowType(lp.type)) return;
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        boolean isEmptyProxy = isTransparentEmptyChatHeadProxy(view);
        float maxOpacity = DEFAULT_MAX_OBSCURING_OPACITY;
        if (Build.VERSION.SDK_INT >= 31 && view != null && view.getContext() != null) {
            try {
                float sysMax = Api31InputManager.getMaxObscuringOpacity(view.getContext());
                if (sysMax > 0.0f && sysMax <= 1.0f) {
                    maxOpacity = Math.min(sysMax, DEFAULT_MAX_OBSCURING_OPACITY);
                }
            } catch (Throwable ignored) {}
        }
        int[] fwh = { lp.flags, lp.width, lp.height };
        float[] alphaArr = { lp.alpha };
        // Compute restored safeFlags BEFORE tracking ACTIVE_PASSTHROUGH_CHAT_HEADS so Hide->Show
        // touchable chat heads never pollute the stacked passthrough counter.
        applyChatHeadSanitization(
                view, Build.VERSION.SDK_INT, maxOpacity, isVisible, isEmptyProxy, fwh, alphaArr);
        boolean isPassthrough = isVisible && !isEmptyProxy && (fwh[0] & CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0;
        int passthroughCount = 1;
        if (view != null) {
            synchronized (ACTIVE_PASSTHROUGH_CHAT_HEADS) {
                if (isPassthrough) {
                    ACTIVE_PASSTHROUGH_CHAT_HEADS.put(view, Boolean.TRUE);
                    passthroughCount = Math.max(1, ACTIVE_PASSTHROUGH_CHAT_HEADS.size());
                } else {
                    ACTIVE_PASSTHROUGH_CHAT_HEADS.remove(view);
                }
            }
        }
        if (isPassthrough && passthroughCount > 1) {
            float effectiveCap = computeStackedChatHeadOpacityCap(maxOpacity, passthroughCount);
            alphaArr[0] = computeSafeChatHeadAlpha(
                    Build.VERSION.SDK_INT, alphaArr[0], effectiveCap, true, true, false);
        }
        lp.flags = fwh[0];
        lp.width = fwh[1];
        lp.height = fwh[2];
        lp.alpha = alphaArr[0];
        if (Build.VERSION.SDK_INT >= 30) {
            Api30CutoutHelper.upgradeShortEdgesToAlways(lp);
        }
        if (isVisible && view != null && view.getContext() != null
                && MessengerWaveVHelpers.isMiniChatBoundsGuardActive()) {
            try {
                android.util.DisplayMetrics dm = view.getContext().getResources().getDisplayMetrics();
                if (dm != null && dm.widthPixels > 0 && dm.heightPixels > 0) {
                    int minVisiblePx = Math.max(24, Math.round(48f * dm.density));
                    int[] clamped = MessengerWaveVHelpers.clampChatHeadCoordinates(
                            lp.x, lp.y, lp.width, lp.height, dm.widthPixels, dm.heightPixels, minVisiblePx, lp.gravity);
                    lp.x = clamped[0];
                    lp.y = clamped[1];
                }
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Drop-in replacement for {@link View#setVisibility(int)} inside Chat Head window managers
     * so hiding a floating Chat Head root immediately syncs passthrough flags & zero alpha to
     * {@link WindowManager} without leaving stale transparent input blockers.
     */
    public static void setChatHeadVisibilityAndSync(View view, int visibility) {
        if (view == null) return;
        view.setVisibility(visibility);
        ViewGroup.LayoutParams rawLp = view.getLayoutParams();
        if (!(rawLp instanceof WindowManager.LayoutParams)) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        if (!isOverlayWindowType(lp.type)) return;
        sanitizeChatHeadLayoutParams(view, lp);
        Context ctx = view.getContext();
        if (ctx != null && view.isAttachedToWindow()) {
            try {
                WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) {
                    wm.updateViewLayout(view, lp);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void safeAddChatHeadView(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (vm == null || view == null) return;
        attachDetachCleanupListener(view);
        if (rawLp instanceof WindowManager.LayoutParams) {
            sanitizeChatHeadLayoutParams(view, (WindowManager.LayoutParams) rawLp);
        }
        try {
            vm.addView(view, rawLp);
        } catch (Throwable ignored) {}
    }

    private static void attachDetachCleanupListener(View view) {
        if (view == null) return;
        synchronized (DETACH_CLEANUP_ATTACHED) {
            if (Boolean.TRUE.equals(DETACH_CLEANUP_ATTACHED.get(view))) return;
            DETACH_CLEANUP_ATTACHED.put(view, Boolean.TRUE);
        }
        try {
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {}

                @Override
                public void onViewDetachedFromWindow(View v) {
                    clearSavedChatHeadState(v);
                }
            });
        } catch (Throwable ignored) {}
    }

    static boolean hasSavedChatHeadStateForTest(Object viewToken) {
        if (viewToken == null) return false;
        synchronized (SAVED_CHAT_HEAD_STATES) {
            return SAVED_CHAT_HEAD_STATES.containsKey(viewToken);
        }
    }

    public static void safeUpdateChatHeadLayout(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (vm == null || view == null) return;
        attachDetachCleanupListener(view);
        if (rawLp instanceof WindowManager.LayoutParams) {
            sanitizeChatHeadLayoutParams(view, (WindowManager.LayoutParams) rawLp);
        }
        try {
            vm.updateViewLayout(view, rawLp);
        } catch (Throwable ignored) {}
    }

    public static void safeRemoveChatHeadView(ViewManager vm, View view) {
        if (vm == null || view == null) return;
        clearSavedChatHeadState(view);
        try {
            vm.removeView(view);
        } catch (Throwable ignored) {}
    }

    public static void safeRemoveChatHeadViewImmediate(WindowManager wm, View view) {
        if (wm == null || view == null) return;
        clearSavedChatHeadState(view);
        try {
            wm.removeViewImmediate(view);
        } catch (Throwable ignored) {}
    }

    private static final class Api31InputManager {
        static float getMaxObscuringOpacity(Context context) {
            InputManager im = (InputManager) context.getSystemService(Context.INPUT_SERVICE);
            return im != null ? im.getMaximumObscuringOpacityForTouch() : DEFAULT_MAX_OBSCURING_OPACITY;
        }
    }

    private static final class Api30CutoutHelper {
        static void upgradeShortEdgesToAlways(WindowManager.LayoutParams lp) {
            if (lp.layoutInDisplayCutoutMode == CUTOUT_SHORT_EDGES) {
                lp.layoutInDisplayCutoutMode = CUTOUT_ALWAYS;
            }
        }
    }
}
