/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;

import java.lang.reflect.Field;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.ChatBubbleGlass;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Live per-side custom text and bubble-background color renderer for Zalo chat message rows.
 * Replaces {@code Layout.draw(Canvas)} inside {@code ChatRowHasCaption} and
 * {@code Drawable.draw(Canvas)} inside {@code ChatRow} while preserving recalled/dimmed text
 * styling, transparent sticker/media bubbles, and explicit Rich Text {@code ForegroundColorSpan}.
 */
public final class ChatTextColor {
    private ChatTextColor() { }

    private static final String TAG = "ChatTextColor";

    /** Curated 12-color palette readable across both Light and Dark/AMOLED themes. */
    public static final int[] PRESET_COLORS = {
        0xFFE53935, // Ruby Red
        0xFFFF6D00, // Blaze Orange
        0xFFFFD600, // Bright Gold
        0xFF00C853, // Emerald Green
        0xFF00BFA5, // Mint Teal
        0xFF00B0FF, // Sky Cyan
        0xFF2962FF, // Royal Blue
        0xFF7C4DFF, // Electric Violet
        0xFFEC407A, // Sakura Pink
        0xFFFFFFFF, // Pure White
        0xFFD6E4FF, // Ice White
        0xFF111827, // Ink Black
    };

    private static volatile boolean fieldsResolved;
    private static Field msgField;
    private static Field senderField;
    private static Field currentUidField;
    private static Field dimmedField;
    private static Class<?> bubbleClass;
    private static Field bubbleFillField;
    private static Field bubbleTopFillField;

    private static volatile boolean prefsRegistered;
    private static volatile boolean cachedEnabled;
    private static volatile boolean cachedBubbleGlassEnabled;
    private static volatile int cachedOutColor;
    private static volatile int cachedInColor;
    private static volatile int cachedLinkColor;
    private static volatile int cachedBubbleOutColor;
    private static volatile int cachedBubbleInColor;

    /** Strong static reference prevents SharedPreferences weak-map eviction of our live cache listener. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_LISTENER =
        (prefs, key) -> {
            if (key == null
                    || ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED.equals(key)
                    || ZaxorPrefs.CHAT_TEXT_COLOR_OUT.equals(key)
                    || ZaxorPrefs.CHAT_TEXT_COLOR_IN.equals(key)
                    || ZaxorPrefs.CHAT_TEXT_COLOR_LINK.equals(key)
                    || ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT.equals(key)
                    || ZaxorPrefs.CHAT_BUBBLE_COLOR_IN.equals(key)
                    || ZaxorPrefs.CHAT_BUBBLE_GLASS.equals(key)
                    || ZaxorPrefs.LIQUID_GLASS_NAV.equals(key)
                    || ZaxorPrefs.MASTER_PAUSE.equals(key)) {
                syncCacheFrom(prefs);
            }
        };

    /** Baked by CustomChatTextColorPatch: ChatRow field holding Lh04 message model. */
    private static String bakedMsgField() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: Lh04 field holding sender UID String. */
    private static String bakedSenderField() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: class holding static current-user UID String. */
    private static String bakedCurrentUidClass() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: static current-user UID String field name. */
    private static String bakedCurrentUidField() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: ChatRowHasCaption boolean field for recalled/dimmed text. */
    private static String bakedDimmedField() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: concrete bubble background Drawable class name (e.g. hl2). */
    private static String bakedBubbleClass() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: main bubble fill int color field on the bubble Drawable. */
    private static String bakedBubbleFillField() {
        return "";
    }

    /** Baked by CustomChatTextColorPatch: top-region bubble fill int color field on the bubble Drawable. */
    private static String bakedBubbleTopFillField() {
        return "";
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, false);
    }

    public static int outgoingColor(Context context) {
        if (context == null) return 0;
        return ensureOpaque(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_TEXT_COLOR_OUT, 0));
    }

    public static int incomingColor(Context context) {
        if (context == null) return 0;
        return ensureOpaque(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_TEXT_COLOR_IN, 0));
    }

    public static int linkColor(Context context) {
        if (context == null) return 0;
        return ensureOpaque(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_TEXT_COLOR_LINK, 0));
    }

    public static int bubbleOutColor(Context context) {
        if (context == null) return 0;
        return ensureOpaque(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT, 0));
    }

    public static int bubbleInColor(Context context) {
        if (context == null) return 0;
        return ensureOpaque(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_BUBBLE_COLOR_IN, 0));
    }

    /** Ensures non-zero RGB colors carry full alpha (0xFF000000); 0 means "use Zalo default". */
    public static int ensureOpaque(int color) {
        return color == 0 ? 0 : (color | 0xFF000000);
    }

    /** Returns true when a bubble fill color is fully transparent (alpha == 0). */
    public static boolean isTransparentFill(int color) {
        return (color >>> 24) == 0;
    }

    /** Parses "#RRGGBB" or "RRGGBB" to opaque ARGB, or 0 when blank/invalid. */
    public static int parseHexColor(String raw) {
        if (raw == null) return 0;
        String trimmed = raw.trim();
        if (trimmed.startsWith("#")) trimmed = trimmed.substring(1);
        if (trimmed.length() != 6) return 0;
        for (int i = 0; i < 6; i++) {
            char ch = trimmed.charAt(i);
            boolean hex = (ch >= '0' && ch <= '9')
                || (ch >= 'a' && ch <= 'f')
                || (ch >= 'A' && ch <= 'F');
            if (!hex) return 0;
        }
        return 0xFF000000 | Integer.parseInt(trimmed, 16);
    }

    /** Formats a stored color as "#RRGGBB", or "" when unset (0). */
    public static String formatHex(int color) {
        return color == 0 ? "" : String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    /** Pure resolver for unit tests and runtime draw path. Returns 0 when Zalo default should be kept. */
    public static int resolveBubbleTextColor(boolean enabled, boolean dimmed, boolean outgoing, int outColor, int inColor) {
        if (!enabled || dimmed) return 0;
        return ensureOpaque(outgoing ? outColor : inColor);
    }

    /** Pure resolver for unit tests and runtime draw path. Returns 0 when Zalo default should be kept. */
    public static int resolveBubbleLinkColor(boolean enabled, boolean dimmed, int linkColor) {
        if (!enabled || dimmed) return 0;
        return ensureOpaque(linkColor);
    }

    /** Pure resolver for unit tests and runtime bubble draw path. Returns 0 when Zalo default should be kept. */
    public static int resolveBubbleBgColor(boolean enabled, boolean outgoing, int outBgColor, int inBgColor) {
        if (!enabled) return 0;
        return ensureOpaque(outgoing ? outBgColor : inBgColor);
    }

    public static String presetName(int index, boolean vietnamese) {
        switch (index) {
            case 0: return vietnamese ? "Đỏ Ruby" : "Ruby Red";
            case 1: return vietnamese ? "Cam Cháy" : "Blaze Orange";
            case 2: return vietnamese ? "Vàng Gold" : "Bright Gold";
            case 3: return vietnamese ? "Xanh Lá Ngọc" : "Emerald";
            case 4: return vietnamese ? "Xanh Bạc Hà" : "Mint Teal";
            case 5: return vietnamese ? "Xanh Thiên Thanh" : "Sky Cyan";
            case 6: return vietnamese ? "Xanh Hoàng Gia" : "Royal Blue";
            case 7: return vietnamese ? "Tím Neon" : "Electric Violet";
            case 8: return vietnamese ? "Hồng Phấn" : "Sakura Pink";
            case 9: return vietnamese ? "Trắng Tinh" : "Pure White";
            case 10: return vietnamese ? "Trắng Xanh Nhẹ" : "Ice White";
            case 11: return vietnamese ? "Đen Mực" : "Ink Black";
            default: return "";
        }
    }

    /**
     * Hook replacing {@code Layout.draw(Canvas)} inside {@code ChatRowHasCaption.U(Canvas)}.
     * Applies user-chosen outgoing/incoming/link text colors live and restores the shared TextPaint
     * inside {@code finally} so other chat rows and themes are never polluted.
     */
    public static void drawLayout(View row, Layout layout, Canvas canvas) {
        if (layout == null || canvas == null) return;
        if (row == null) {
            layout.draw(canvas);
            return;
        }
        Context context = row.getContext();
        if (context == null) {
            layout.draw(canvas);
            return;
        }
        ensurePrefsCached(context);
        if (!cachedEnabled) {
            layout.draw(canvas);
            return;
        }

        int outColor = cachedOutColor;
        int inColor = cachedInColor;
        int linkCol = cachedLinkColor;
        if (outColor == 0 && inColor == 0 && linkCol == 0) {
            layout.draw(canvas);
            return;
        }

        TextPaint paint = layout.getPaint();
        if (paint == null) {
            layout.draw(canvas);
            return;
        }

        ensureFieldsResolved(row);
        boolean dimmed = readDimmed(row);
        int direction = readDirection(row);
        int customText = direction == 0 ? 0 : resolveBubbleTextColor(true, dimmed, direction > 0, outColor, inColor);
        int customLink = resolveBubbleLinkColor(true, dimmed, linkCol);
        if (customText == 0 && customLink == 0) {
            layout.draw(canvas);
            return;
        }

        int savedColor = paint.getColor();
        int savedLink = paint.linkColor;
        if (customText != 0) paint.setColor(customText);
        if (customLink != 0) paint.linkColor = customLink;
        try {
            layout.draw(canvas);
        } finally {
            if (customText != 0) paint.setColor(savedColor);
            if (customLink != 0) paint.linkColor = savedLink;
        }
    }

    /**
     * Hook replacing {@code Drawable.draw(Canvas)} inside {@code ChatRow.R(Canvas, int, int, int, int)}.
     * Applies user-chosen outgoing/incoming bubble background colors live on opaque bubbles and
     * restores the drawable's fill fields inside {@code finally} so pooled drawables stay clean.
     */
    public static void drawBubble(View row, Drawable bubble, Canvas canvas) {
        if (bubble == null || canvas == null) return;
        if (row == null) {
            bubble.draw(canvas);
            return;
        }
        Context context = row.getContext();
        if (context == null) {
            bubble.draw(canvas);
            return;
        }
        ensurePrefsCached(context);
        boolean textColorOn = cachedEnabled;
        boolean bubbleGlassOn = cachedBubbleGlassEnabled;
        if (!textColorOn && !bubbleGlassOn) {
            bubble.draw(canvas);
            return;
        }

        ensureFieldsResolved(row);
        Class<?> bCls = bubbleClass;
        Field fillField = bubbleFillField;
        if (bCls == null || fillField == null || !bCls.isInstance(bubble)) {
            bubble.draw(canvas);
            return;
        }

        if (bubbleGlassOn) {
            int savedFill;
            try {
                savedFill = fillField.getInt(bubble);
            } catch (IllegalAccessException | RuntimeException ignored) {
                bubble.draw(canvas);
                return;
            }
            // Keep transparent bubbles (stickers, emoji-only rows, bare media) untouched.
            if (isTransparentFill(savedFill)) {
                bubble.draw(canvas);
                return;
            }
            Rect bounds = bubble.getBounds();
            int dir = readDirection(row);
            boolean outgoing = dir != 0
                ? (dir > 0)
                : ChatBubbleGlass.isOutgoingBounds(bounds.left, bounds.right, row.getWidth());
            int customBg = textColorOn
                ? resolveBubbleBgColor(true, outgoing, cachedBubbleOutColor, cachedBubbleInColor)
                : 0;
            boolean darkMode = ZaloUi.isDarkMode(context, row);
            float density = row.getResources().getDisplayMetrics().density;
            if (ChatBubbleGlass.drawFrostedBubble(canvas, bounds, outgoing, darkMode, density, customBg)) {
                return;
            }
        }

        if (!textColorOn) {
            bubble.draw(canvas);
            return;
        }

        int outBg = cachedBubbleOutColor;
        int inBg = cachedBubbleInColor;
        if (outBg == 0 && inBg == 0) {
            bubble.draw(canvas);
            return;
        }

        int direction = readDirection(row);
        if (direction == 0) {
            bubble.draw(canvas);
            return;
        }
        int customBg = resolveBubbleBgColor(true, direction > 0, outBg, inBg);
        if (customBg == 0) {
            bubble.draw(canvas);
            return;
        }

        int savedFill;
        try {
            savedFill = fillField.getInt(bubble);
        } catch (IllegalAccessException | RuntimeException ignored) {
            bubble.draw(canvas);
            return;
        }
        // Keep transparent bubbles (stickers, emoji-only rows, bare media) untouched.
        if (isTransparentFill(savedFill)) {
            bubble.draw(canvas);
            return;
        }

        Field topField = bubbleTopFillField;
        int savedTop = 0;
        boolean patchTop = false;
        if (topField != null) {
            try {
                savedTop = topField.getInt(bubble);
                patchTop = !isTransparentFill(savedTop);
            } catch (IllegalAccessException | RuntimeException ignored) {
                patchTop = false;
            }
        }

        boolean fillApplied = false;
        boolean topApplied = false;
        try {
            try {
                fillField.setInt(bubble, customBg);
                fillApplied = true;
                if (patchTop) {
                    topField.setInt(bubble, customBg);
                    topApplied = true;
                }
            } catch (IllegalAccessException | RuntimeException ignored) {
                if (fillApplied) {
                    try {
                        fillField.setInt(bubble, savedFill);
                    } catch (IllegalAccessException | RuntimeException ignoredRestore) {
                    }
                    fillApplied = false;
                }
            }
            bubble.draw(canvas);
        } finally {
            if (fillApplied) {
                try {
                    fillField.setInt(bubble, savedFill);
                } catch (IllegalAccessException | RuntimeException ignored) {
                }
            }
            if (topApplied) {
                try {
                    topField.setInt(bubble, savedTop);
                } catch (IllegalAccessException | RuntimeException ignored) {
                }
            }
        }
    }

    /**
     * Synchronously refreshes cached text/bubble-glass flags from {@link ZaxorPrefs} so live toggles
     * inside Zaxor Settings take effect on the very next frame without waiting for rotation (#78).
     */
    public static void syncFromPrefs(Context context) {
        if (context == null) return;
        synchronized (ChatTextColor.class) {
            Context appCtx = context.getApplicationContext();
            SharedPreferences prefs = ZaxorPrefs.of(appCtx != null ? appCtx : context);
            syncCacheFrom(prefs);
            if (!prefsRegistered) {
                prefs.registerOnSharedPreferenceChangeListener(PREF_LISTENER);
                prefsRegistered = true;
            }
        }
    }

    /** Returns the live cached Bubble Glass flag for diagnostics and Robolectric tests. */
    public static boolean isBubbleGlassCachedEnabled() {
        return cachedBubbleGlassEnabled;
    }

    private static void ensurePrefsCached(Context context) {
        if (prefsRegistered) return;
        syncFromPrefs(context);
    }

    private static void syncCacheFrom(SharedPreferences prefs) {
        boolean paused = readBool(prefs, ZaxorPrefs.MASTER_PAUSE, false);
        cachedEnabled = !paused && readBool(prefs, ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, false);
        cachedBubbleGlassEnabled = !paused
            && readBool(prefs, ZaxorPrefs.CHAT_BUBBLE_GLASS, false)
            && readBool(prefs, ZaxorPrefs.LIQUID_GLASS_NAV, true);
        cachedOutColor = readInt(prefs, ZaxorPrefs.CHAT_TEXT_COLOR_OUT);
        cachedInColor = readInt(prefs, ZaxorPrefs.CHAT_TEXT_COLOR_IN);
        cachedLinkColor = readInt(prefs, ZaxorPrefs.CHAT_TEXT_COLOR_LINK);
        cachedBubbleOutColor = readInt(prefs, ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT);
        cachedBubbleInColor = readInt(prefs, ZaxorPrefs.CHAT_BUBBLE_COLOR_IN);
    }

    private static boolean readBool(SharedPreferences prefs, String key, boolean fallback) {
        try {
            return prefs.getBoolean(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }

    private static int readInt(SharedPreferences prefs, String key) {
        try {
            return prefs.getInt(key, 0);
        } catch (ClassCastException wrongType) {
            return 0;
        }
    }

    private static void ensureFieldsResolved(View row) {
        if (fieldsResolved) return;
        synchronized (ChatTextColor.class) {
            if (fieldsResolved) return;
            try {
                ClassLoader loader = row.getClass().getClassLoader();
                String msgName = bakedMsgField();
                String senderName = bakedSenderField();
                String uidClsName = bakedCurrentUidClass();
                String uidFieldName = bakedCurrentUidField();
                String dimmedName = bakedDimmedField();

                if (!dimmedName.isEmpty()) {
                    Field f = findDeclaredField(loader, "com.zing.zalo.ui.chat.chatrow.ChatRowHasCaption", dimmedName);
                    if (f == null) f = findField(row.getClass(), dimmedName);
                    if (f != null && f.getType() == boolean.class) dimmedField = f;
                }
                if (!msgName.isEmpty() && !senderName.isEmpty() && !uidClsName.isEmpty() && !uidFieldName.isEmpty()) {
                    Field mf = findDeclaredField(loader, "com.zing.zalo.ui.chat.chatrow.ChatRow", msgName);
                    if (mf == null) mf = findField(row.getClass(), msgName);
                    if (mf != null && !mf.getType().isPrimitive()) {
                        Field sf = findField(mf.getType(), senderName);
                        Class<?> uidCls = ZaloReflectCache.findClass(loader, uidClsName);
                        Field uf = uidCls != null ? ZaloReflectCache.findField(uidCls, uidFieldName) : null;
                        if (sf != null && uf != null) {
                            msgField = mf;
                            senderField = sf;
                            currentUidField = uf;
                        }
                    }
                }
                String bClsName = bakedBubbleClass();
                String bFillName = bakedBubbleFillField();
                String bTopName = bakedBubbleTopFillField();
                if (!bClsName.isEmpty() && !bFillName.isEmpty()) {
                    Class<?> bCls = ZaloReflectCache.findClass(loader, bClsName);
                    Field bf = bCls != null ? ZaloReflectCache.findField(bCls, bFillName) : null;
                    if (bf != null && bf.getType() == int.class) {
                        Field btf = null;
                        if (!bTopName.isEmpty() && !bTopName.equals(bFillName)) {
                            Field cand = ZaloReflectCache.findField(bCls, bTopName);
                            if (cand != null && cand.getType() == int.class) btf = cand;
                        }
                        bubbleClass = bCls;
                        bubbleFillField = bf;
                        bubbleTopFillField = btf;
                    }
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CUSTOM_CHAT_TEXT_COLOR, TAG, "field resolution failed", failure);
            } finally {
                fieldsResolved = true;
            }
        }
    }

    private static Field findDeclaredField(ClassLoader loader, String className, String fieldName) {
        Class<?> cls = ZaloReflectCache.findClass(loader, className);
        return ZaloReflectCache.findField(cls, fieldName);
    }

    private static Field findField(Class<?> cls, String name) {
        return ZaloReflectCache.findField(cls, name);
    }

    private static boolean readDimmed(View row) {
        Field f = dimmedField;
        if (f == null) return false;
        try {
            return f.getBoolean(row);
        } catch (IllegalAccessException | RuntimeException ignored) {
            return false;
        }
    }

    /** Returns +1 for outgoing (current user), -1 for incoming, or 0 when message/UID is unavailable. */
    private static int readDirection(View row) {
        Field mf = msgField;
        Field sf = senderField;
        Field uf = currentUidField;
        if (mf == null || sf == null || uf == null) return 0;
        try {
            Object msg = mf.get(row);
            if (msg == null) return 0;
            Object sender = sf.get(msg);
            Object me = uf.get(null);
            if (me == null) return 0;
            return me.equals(sender) ? 1 : -1;
        } catch (IllegalAccessException | RuntimeException ignored) {
            return 0;
        }
    }
}
