package com.zing.zalo.patch;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import com.zing.zalo.control.ContactProfile;
import com.zing.zalo.data.chat.model.tabmessage.Conversation;
import com.zing.zalocore.CoreUtility;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONObject;

public final class ZaloOABlocker {
    public static final int MENU_ID_BLOCK_OA = 0x7a4f4101;

    private static final String KEY_HIDE_ALL_OA = "oa_hide_all_mode";
    private static final String KEY_BLOCKED_OAS = "oa_blocked_uids";
    private static final String KEY_ALLOWED_OAS = "oa_allowed_uids";
    private static final String KEY_KNOWN_OAS = "oa_known_json";
    private static final String MY_CLOUD_UID = "68386082";

    private static final Object LOCK = new Object();
    private static volatile boolean loaded;
    private static boolean sHideAll;
    private static final HashSet<String> sBlocked = new HashSet<String>();
    private static final HashSet<String> sAllowed = new HashSet<String>();
    private static final HashMap<String, String> sKnown = new HashMap<String, String>();

    public static final class OAEntry {
        public final String uid;
        public final String displayName;

        OAEntry(String uid, String displayName) {
            this.uid = uid;
            this.displayName = displayName;
        }
    }

    private ZaloOABlocker() {
    }

    // Replaced at patch time by BlockOfficialAccountsPatch.
    public static boolean isPatchActive() {
        return false;
    }

    // Wired at patch time to ContactProfile's (t1 & 1) == 1 method.
    public static boolean isOfficialProfile(ContactProfile profile) {
        return false;
    }

    // Wired at patch time to ProfileManager's cached profile lookup.
    public static ContactProfile lookupCachedProfile(String uid) {
        return null;
    }

    // Wired at patch time to extract ContactProfile from TabMsgContextMenuView item.
    public static ContactProfile extractContextMenuProfile(Object item) {
        return null;
    }

    // Wired at patch time to construct the Zalo popover menu item.
    public static Object createBlockMenuItem(Drawable icon, String title) {
        return null;
    }

    private static void ensureLoaded() {
        ensureLoaded(null);
    }

    private static void ensureLoaded(Context fallbackCtx) {
        if (loaded) {
            return;
        }
        Context ctx = resolveAppContext(fallbackCtx);
        if (ctx == null) {
            return;
        }
        synchronized (LOCK) {
            if (loaded) {
                return;
            }
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE);
                sHideAll = prefs.getBoolean(KEY_HIDE_ALL_OA, false);
                copyPrefSet(prefs.getStringSet(KEY_BLOCKED_OAS, null), sBlocked);
                copyPrefSet(prefs.getStringSet(KEY_ALLOWED_OAS, null), sAllowed);
                String rawJson = prefs.getString(KEY_KNOWN_OAS, null);
                if (!TextUtils.isEmpty(rawJson)) {
                    try {
                        JSONObject json = new JSONObject(rawJson);
                        Iterator<String> keys = json.keys();
                        while (keys.hasNext()) {
                            String uid = keys.next();
                            if (!isExcludedUid(uid)) {
                                String name = json.optString(uid, "");
                                sKnown.put(uid, normalizeDisplayName(uid, name));
                            }
                        }
                    } catch (Throwable t) {
                        ZaloBugLog.e("ZaloOABlocker", "parse known OAs failed", t);
                    }
                }
                loaded = true;
            } catch (Throwable t) {
                ZaloBugLog.e("ZaloOABlocker", "ensureLoaded failed", t);
            }
        }
    }

    private static void copyPrefSet(Set<String> src, HashSet<String> dst) {
        dst.clear();
        if (src == null) {
            return;
        }
        for (String uid : src) {
            if (!isExcludedUid(uid)) {
                dst.add(uid);
            }
        }
    }

    private static boolean isExcludedUid(String uid) {
        return uid == null || uid.length() == 0 || uid.startsWith("group_") || MY_CLOUD_UID.equals(uid);
    }

    private static boolean safeIsOfficialProfile(ContactProfile profile) {
        if (profile == null) {
            return false;
        }
        try {
            return isOfficialProfile(profile);
        } catch (Throwable t) {
            return false;
        }
    }

    private static ContactProfile safeLookupCachedProfile(String uid) {
        if (isExcludedUid(uid)) {
            return null;
        }
        try {
            return lookupCachedProfile(uid);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean isKnownOrTrackedLocked(String uid) {
        return sKnown.containsKey(uid) || sBlocked.contains(uid) || sAllowed.contains(uid);
    }

    private static boolean hasRealKnownNameLocked(String uid) {
        String prev = sKnown.get(uid);
        return prev != null && !isPlaceholderName(uid, prev);
    }

    private static String normalizeDisplayName(String uid, String raw) {
        if (raw != null) {
            String trimmed = raw.trim();
            if (trimmed.length() > 0) {
                return trimmed;
            }
        }
        return "OA " + uid;
    }

    private static boolean isPlaceholderName(String uid, String name) {
        return name == null || name.trim().length() == 0 || ("OA " + uid).equals(name);
    }

    private static String pickDisplayName(
        String uid,
        ContactProfile primary,
        ContactProfile cached,
        String convFallback
    ) {
        if (cached != null && !isPlaceholderName(uid, cached.d)) {
            return cached.d.trim();
        }
        if (primary != null && !isPlaceholderName(uid, primary.d)) {
            return primary.d.trim();
        }
        if (!isPlaceholderName(uid, convFallback)) {
            return convFallback.trim();
        }
        synchronized (LOCK) {
            String existing = sKnown.get(uid);
            if (existing != null && existing.length() > 0) {
                return existing;
            }
        }
        return "OA " + uid;
    }

    private static void recordKnownOA(String uid, String displayName) {
        if (isExcludedUid(uid)) {
            return;
        }
        String normalized = normalizeDisplayName(uid, displayName);
        boolean changed = false;
        synchronized (LOCK) {
            String prev = sKnown.get(uid);
            if (prev == null) {
                sKnown.put(uid, normalized);
                changed = true;
            } else if (isPlaceholderName(uid, prev) && !isPlaceholderName(uid, normalized)) {
                sKnown.put(uid, normalized);
                changed = true;
            }
            if (changed) {
                persistKnownLocked(CoreUtility.getAppContext());
            }
        }
    }

    private static boolean shouldBlockOA(String uid) {
        synchronized (LOCK) {
            return sHideAll ? !sAllowed.contains(uid) : sBlocked.contains(uid);
        }
    }

    /**
     * Resolves whether {@code uid} is an OA and returns its best-effort cached profile if needed
     * (either to confirm OA status or upgrade a missing display name). Returns {@code cached} via
     * caller handling or {@code null} when not an OA.
     */
    private static boolean detectOfficialAndRecord(
        String uid,
        ContactProfile primary,
        String convFallback
    ) {
        boolean known;
        boolean hasRealName;
        synchronized (LOCK) {
            known = isKnownOrTrackedLocked(uid);
            hasRealName = hasRealKnownNameLocked(uid);
        }
        boolean oa = safeIsOfficialProfile(primary) || known;
        boolean needName = !hasRealName && (primary == null || isPlaceholderName(uid, primary.d));
        ContactProfile cached = (!oa || needName) ? safeLookupCachedProfile(uid) : null;
        if (!oa) {
            oa = safeIsOfficialProfile(cached);
        }
        if (!oa) {
            return false;
        }
        recordKnownOA(uid, pickDisplayName(uid, primary, cached, convFallback));
        return true;
    }

    public static boolean shouldHideConversation(Conversation conv, String uid) {
        try {
            ensureLoaded();
            if (isExcludedUid(uid)) {
                return false;
            }
            ContactProfile primary = conv != null ? conv.a : null;
            if (!detectOfficialAndRecord(uid, primary, conv != null ? conv.c : null)) {
                return false;
            }
            return shouldBlockOA(uid);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "shouldHideConversation failed", t);
            return false;
        }
    }

    public static boolean shouldSuppressNotification(ContactProfile profile) {
        try {
            ensureLoaded();
            if (profile == null) {
                return false;
            }
            String uid = profile.c;
            if (isExcludedUid(uid)) {
                return false;
            }
            if (!detectOfficialAndRecord(uid, profile, null)) {
                return false;
            }
            return shouldBlockOA(uid);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "shouldSuppressNotification failed", t);
            return false;
        }
    }

    public static List<?> maybeAddContextMenuItem(Object menuView, Object convItem, List<?> items) {
        try {
            ensureLoaded();
            if (menuView == null || convItem == null || items == null) {
                return items;
            }
            if (!menuView.getClass().getName().endsWith("TabMsgContextMenuView")) {
                return items;
            }
            ContactProfile profile = extractContextMenuProfile(convItem);
            if (profile == null) {
                return items;
            }
            String uid = profile.c;
            if (isExcludedUid(uid)) {
                return items;
            }
            if (!detectOfficialAndRecord(uid, profile, null)) {
                return items;
            }

            Context ctx = CoreUtility.getAppContext();
            boolean vi = ZaloTweaksUI.isVietnamese(ctx);
            String title = vi ? "Chặn OA này" : "Block this OA";
            Drawable icon = ctx != null ? new BlockIconDrawable(ctx) : null;
            Object entry = createBlockMenuItem(icon, title);
            if (entry == null) {
                return items;
            }
            ArrayList<Object> updated = new ArrayList<Object>(items);
            updated.add(entry);
            return updated;
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "maybeAddContextMenuItem failed", t);
            return items;
        }
    }

    public static boolean handleContextMenuClick(int menuId, Object convItem) {
        if (menuId != MENU_ID_BLOCK_OA) {
            return false;
        }
        try {
            ensureLoaded();
            ContactProfile profile = extractContextMenuProfile(convItem);
            if (profile != null && !isExcludedUid(profile.c)) {
                String uid = profile.c;
                String name = pickDisplayName(uid, profile, safeLookupCachedProfile(uid), null);
                Context ctx = CoreUtility.getAppContext();
                blockOAFromMenu(ctx, uid, name);
            }
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "handleContextMenuClick failed", t);
        }
        return true;
    }

    private static void blockOAFromMenu(Context ctx, String uid, String name) {
        synchronized (LOCK) {
            if (!sKnown.containsKey(uid) || isPlaceholderName(uid, sKnown.get(uid))) {
                sKnown.put(uid, normalizeDisplayName(uid, name));
                persistKnownLocked(ctx);
            }
            if (sHideAll) {
                sAllowed.remove(uid);
                persistSetLocked(ctx, KEY_ALLOWED_OAS, sAllowed);
            } else {
                sBlocked.add(uid);
                persistSetLocked(ctx, KEY_BLOCKED_OAS, sBlocked);
            }
        }
        ZaloTweaks.refreshMessagesList();
        if (ctx != null) {
            boolean vi = ZaloTweaksUI.isVietnamese(ctx);
            ZaloTweaksUI.showShortToast(ctx, vi ? "Đã chặn OA: " + name : "Blocked OA: " + name);
        }
    }

    public static boolean isHideAllMode() {
        ensureLoaded();
        synchronized (LOCK) {
            return sHideAll;
        }
    }

    public static void setHideAllMode(Context ctx, boolean hideAll) {
        ensureLoaded(ctx);
        Context appCtx = resolveAppContext(ctx);
        synchronized (LOCK) {
            sHideAll = hideAll;
            if (appCtx != null) {
                appCtx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_HIDE_ALL_OA, hideAll)
                    .apply();
            }
        }
        ZaloTweaks.refreshMessagesList();
    }

    public static boolean isBlocked(String uid) {
        ensureLoaded();
        synchronized (LOCK) {
            return sBlocked.contains(uid);
        }
    }

    public static void setBlocked(Context ctx, String uid, boolean blocked) {
        if (isExcludedUid(uid)) {
            return;
        }
        ensureLoaded(ctx);
        Context appCtx = resolveAppContext(ctx);
        synchronized (LOCK) {
            if (blocked) {
                sBlocked.add(uid);
            } else {
                sBlocked.remove(uid);
            }
            persistSetLocked(appCtx, KEY_BLOCKED_OAS, sBlocked);
        }
        ZaloTweaks.refreshMessagesList();
    }

    public static boolean isAllowed(String uid) {
        ensureLoaded();
        synchronized (LOCK) {
            return sAllowed.contains(uid);
        }
    }

    public static void setAllowed(Context ctx, String uid, boolean allowed) {
        if (isExcludedUid(uid)) {
            return;
        }
        ensureLoaded(ctx);
        Context appCtx = resolveAppContext(ctx);
        synchronized (LOCK) {
            if (allowed) {
                sAllowed.add(uid);
            } else {
                sAllowed.remove(uid);
            }
            persistSetLocked(appCtx, KEY_ALLOWED_OAS, sAllowed);
        }
        ZaloTweaks.refreshMessagesList();
    }

    public static void clearBlocked(Context ctx) {
        ensureLoaded(ctx);
        Context appCtx = resolveAppContext(ctx);
        synchronized (LOCK) {
            sBlocked.clear();
            persistSetLocked(appCtx, KEY_BLOCKED_OAS, sBlocked);
        }
        ZaloTweaks.refreshMessagesList();
    }

    public static void clearAllowed(Context ctx) {
        ensureLoaded(ctx);
        Context appCtx = resolveAppContext(ctx);
        synchronized (LOCK) {
            sAllowed.clear();
            persistSetLocked(appCtx, KEY_ALLOWED_OAS, sAllowed);
        }
        ZaloTweaks.refreshMessagesList();
    }

    public static int getBlockedCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return sBlocked.size();
        }
    }

    public static int getAllowedCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return sAllowed.size();
        }
    }

    public static List<OAEntry> getKnownOAs() {
        ensureLoaded();
        final boolean hideAll;
        final HashSet<String> activeSet;
        final ArrayList<OAEntry> list = new ArrayList<OAEntry>();
        synchronized (LOCK) {
            hideAll = sHideAll;
            activeSet = new HashSet<String>(hideAll ? sAllowed : sBlocked);
            HashMap<String, String> merged = new HashMap<String, String>(sKnown);
            for (String uid : activeSet) {
                if (!merged.containsKey(uid)) {
                    merged.put(uid, "OA " + uid);
                }
            }
            for (Map.Entry<String, String> entry : merged.entrySet()) {
                list.add(new OAEntry(entry.getKey(), entry.getValue()));
            }
        }
        Collections.sort(list, new Comparator<OAEntry>() {
            @Override
            public int compare(OAEntry a, OAEntry b) {
                boolean aActive = activeSet.contains(a.uid);
                boolean bActive = activeSet.contains(b.uid);
                if (aActive != bActive) {
                    return aActive ? -1 : 1;
                }
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });
        return list;
    }

    public static String getSummaryText(Context ctx) {
        ensureLoaded(ctx);
        boolean vi = ZaloTweaksUI.isVietnamese(ctx);
        boolean hideAll;
        int blocked;
        int allowed;
        int known;
        synchronized (LOCK) {
            hideAll = sHideAll;
            blocked = sBlocked.size();
            allowed = sAllowed.size();
            known = sKnown.size();
        }
        if (hideAll) {
            return vi
                ? "Đang ẩn tất cả OA (" + allowed + " ngoại lệ)"
                : "Hiding all OAs (" + allowed + " allowed)";
        }
        if (blocked > 0) {
            return vi
                ? "Đang chặn " + blocked + " OA"
                : "Blocking " + blocked + " OA(s)";
        }
        if (known > 0) {
            return vi
                ? "Đã nhận diện " + known + " OA \u2022 Chưa chặn"
                : known + " OA(s) detected \u2022 None blocked";
        }
        return vi
            ? "Chọn OA để chặn hoặc ẩn tất cả OA"
            : "Block individual OAs or hide all OAs";
    }

    private static Context resolveAppContext(Context ctx) {
        Context appCtx = ctx != null ? ctx.getApplicationContext() : null;
        return appCtx != null ? appCtx : CoreUtility.getAppContext();
    }

    private static void persistKnownLocked(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            JSONObject json = new JSONObject(sKnown);
            ctx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_KNOWN_OAS, json.toString())
                .apply();
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "persistKnownLocked failed", t);
        }
    }

    private static void persistSetLocked(Context ctx, String key, HashSet<String> set) {
        if (ctx == null) {
            return;
        }
        try {
            ctx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(key, new HashSet<String>(set))
                .apply();
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlocker", "persistSetLocked failed", t);
        }
    }

    private static final class BlockIconDrawable extends Drawable {
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BlockIconDrawable(Context ctx) {
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeWidth(1.8f * this.density);
            this.paint.setColor(0xFFE53935);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(20f * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(20f * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = Math.min(b.width(), b.height()) * 0.38f;
            if (r <= 0f) {
                return;
            }
            canvas.drawCircle(cx, cy, r, paint);
            float d = r * 0.707f;
            canvas.drawLine(cx - d, cy - d, cx + d, cy + d, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
