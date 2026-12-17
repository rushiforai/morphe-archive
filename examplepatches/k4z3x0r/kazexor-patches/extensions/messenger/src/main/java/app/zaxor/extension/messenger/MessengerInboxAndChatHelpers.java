/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime helpers for Wave 3 Inbox & Chat Power Tools:
 * ChatBarPlus, HideChosenChats, HideJoinedCommunityChats, PinMoreChats, ShowPinnedMessages,
 * SelectAllChats, JumpToFirstMessageOrDate, SearchSavedMessages, ScheduledMessages,
 * UnsendSeveralMessages, BiggerChatPreview, and KeepTapsInChatPreview.
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerInboxAndChatHelpers {
    public static final int ROW_ID_HIDE_CHAT = 0x48550001;
    public static final int ROW_ID_OPEN_PREVIEW_CHAT = 0x48550004;
    private static final String TAG_MARK_READ_BTN = "zaxor_mark_read_btn";
    private static final String TAG_BATCH_UNSEND_BAR = "zaxor_batch_unsend_bar";
    private static final int MAX_LOCAL_PINS = 20;
    private static final int MAX_BATCH_UNSEND = 25;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, String> HIDDEN_CHATS = Collections.synchronizedMap(new LinkedHashMap<>());
    private static final Set<String> LOCAL_PINS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Map<View, java.lang.ref.WeakReference<View>> OVERLAY_OWNERS =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile String unsendExecutorMeta = "";

    static final class PendingUnsendJob {
        final Object controller;
        final Object session;
        final Object message;
        final boolean isCutover;
        final boolean extraFlag;
        final String dedupKey;

        PendingUnsendJob(Object controller, Object session, Object message, boolean isCutover, boolean extraFlag, String dedupKey) {
            this.controller = controller;
            this.session = session;
            this.message = message;
            this.isCutover = isCutover;
            this.extraFlag = extraFlag;
            this.dedupKey = dedupKey;
        }
    }

    private static final List<PendingUnsendJob> PENDING_UNSEND_QUEUE =
            Collections.synchronizedList(new ArrayList<>());
    private static volatile boolean hiddenLoaded;
    private static volatile boolean pinsLoaded;
    private static volatile String lastSearchThreadKey = "";
    private static volatile String lastSearchQuery = "";

    private MessengerInboxAndChatHelpers() {}

    public static void resetCaches() {
        synchronized (HIDDEN_CHATS) {
            HIDDEN_CHATS.clear();
            hiddenLoaded = false;
        }
        synchronized (LOCAL_PINS) {
            LOCAL_PINS.clear();
            pinsLoaded = false;
        }
    }

    private static FrameLayout resolveOverlayFrame(View root) {
        if (root == null) return null;
        if (root instanceof FrameLayout && !root.getClass().getName().contains("Litho")) {
            return (FrameLayout) root;
        }
        android.view.ViewParent parent = root.getParent();
        while (parent instanceof View) {
            View pv = (View) parent;
            if (pv instanceof FrameLayout && !pv.getClass().getName().contains("Litho")) {
                return (FrameLayout) pv;
            }
            parent = pv.getParent();
        }
        Activity a = MessengerRuntime.getCurrentActivity();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            View c = a.findViewById(android.R.id.content);
            if (c instanceof FrameLayout) return (FrameLayout) c;
        }
        return null;
    }

    // ── Unified MsysThreadViewFragment.onViewCreated Seam ───────────────────

    public static void onMsysChatViewCreated(Object fragment, View root) {
        if (root == null) return;
        try {
            String openedKey = extractThreadKeyString(fragment);
            if (openedKey != null && !openedKey.isEmpty()) {
                MessengerPrivacySafetyHelpers.onChatViewOpened(openedKey);
            }
            // Messenger 590.0.0.61.199 pre-creates the chat fragment before a thread is bound to it, so the key
            // is often still empty here. Keep watching the view until a (new) thread key appears.
            watchChatThreadKey(fragment, root);
            MessengerWave7Helpers.clearEphemeralSecureFlagForFragment(fragment);
            root.post(() -> MessengerWave7Helpers.clearEphemeralSecureFlagForFragment(fragment));
            if (MessengerSettings.isActive(MessengerPatchFeature.MARK_READ_BUTTON)) {
                attachMarkAsReadButton(fragment, root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS)) {
                MessengerAppearanceWave3Helpers.onChatViewCreatedForTranslucentBars(fragment, root);
            }
        } catch (Throwable t) {
            MessengerLogger.w("onMsysChatViewCreated skipped: " + t.getMessage());
        }
    }

    private static final java.util.WeakHashMap<View, Boolean> CHAT_KEY_WATCHERS = new java.util.WeakHashMap<>();

    /**
     * Fallback for fragments that keep the opened thread only in their arguments Bundle (no ThreadKey field).
     * Uses reflection so the extension does not depend on androidx at compile time.
     */

    private static String threadKeyFromFragmentArguments(Object fragment) {
        try {
            Object args = fragment.getClass().getMethod("getArguments").invoke(fragment);
            if (!(args instanceof android.os.Bundle)) return null;
            android.os.Parcelable unwrapped = extractThreadKeyFromBundle(
                    (android.os.Bundle) args, fragment.getClass().getClassLoader());
            if (unwrapped != null) return unwrapped.toString();
            android.os.Bundle bundle = (android.os.Bundle) args;
            for (String name : bundle.keySet()) {
                Object value = bundle.get(name);
                if (value != null && value.getClass().getName().endsWith("ThreadKey")) {
                    return value.toString();
                }
            }
        } catch (Throwable ignored) {
            // no arguments available
        }
        return null;
    }
    private static void watchChatThreadKey(final Object fragment, final View root) {
        if (fragment == null || root == null || CHAT_KEY_WATCHERS.containsKey(root)) return;
        CHAT_KEY_WATCHERS.put(root, Boolean.TRUE);
        final String[] lastKey = new String[] {null};
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            try {
                String key = extractThreadKeyString(fragment);
                if (key == null || key.isEmpty()) key = threadKeyFromFragmentArguments(fragment);
                if (key != null && !key.isEmpty() && !key.equals(lastKey[0])) {
                    lastKey[0] = key;
                    MessengerPrivacySafetyHelpers.onChatViewOpened(key);
                }
            } catch (Throwable t) {
                MessengerLogger.w("chat key watcher skipped: " + t.getMessage());
            }
        });
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                lastKey[0] = null;
            }
        });
    }
    private static void bindOverlayDetachCleanup(final View chatRoot, final FrameLayout overlayHost, final View overlayView) {
        if (chatRoot == null || overlayHost == null || overlayView == null) return;
        OVERLAY_OWNERS.put(overlayView, new java.lang.ref.WeakReference<>(chatRoot));
        chatRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                java.lang.ref.WeakReference<View> ownerRef = OVERLAY_OWNERS.get(overlayView);
                if (ownerRef != null && ownerRef.get() == chatRoot) {
                    OVERLAY_OWNERS.remove(overlayView);
                    if (chatRoot != overlayHost && overlayView.getParent() == overlayHost) {
                        overlayHost.removeView(overlayView);
                    }
                    PENDING_UNSEND_QUEUE.clear();
                    View unsendBar = overlayHost.findViewWithTag(TAG_BATCH_UNSEND_BAR);
                    if (unsendBar != null && unsendBar.getParent() instanceof ViewGroup) {
                        ((ViewGroup) unsendBar.getParent()).removeView(unsendBar);
                    }
                    Activity act = unwrapActivity(chatRoot.getContext());
                    if (act != null) {
                        View content = act.findViewById(android.R.id.content);
                        if (content instanceof ViewGroup) {
                            View contentBar = content.findViewWithTag(TAG_BATCH_UNSEND_BAR);
                            if (contentBar != null && contentBar.getParent() == content) {
                                ((ViewGroup) content).removeView(contentBar);
                            }
                        }
                    }
                }
            }
        });
    }

    private static Activity unwrapActivity(Context ctx) {
        Context c = ctx;
        while (c instanceof android.content.ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((android.content.ContextWrapper) c).getBaseContext();
        }
        return MessengerRuntime.getCurrentActivity();
    }

    private static void attachMarkAsReadButton(final Object fragment, final View root) {
        final FrameLayout vg = resolveOverlayFrame(root);
        if (vg == null) {
            root.post(() -> {
                FrameLayout deferred = resolveOverlayFrame(root);
                if (deferred != null) {
                    installMarkAsReadButton(fragment, root, deferred);
                }
            });
            return;
        }
        installMarkAsReadButton(fragment, root, vg);
    }

    private static void installMarkAsReadButton(final Object fragment, final View root, final FrameLayout vg) {
        try {
            final Context ctx = vg.getContext();
            final View existing = vg.findViewWithTag(TAG_MARK_READ_BTN);
            final TextView btn;
            if (existing instanceof TextView) {
                btn = (TextView) existing;
            } else {
                btn = new TextView(ctx);
                btn.setTag(TAG_MARK_READ_BTN);
                btn.setText("✓");
                btn.setTextColor(Color.WHITE);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setGravity(Gravity.CENTER);
                btn.setClickable(true);
                btn.setFocusable(true);
                btn.setElevation(dp(ctx, 6));
                int sz = dp(ctx, 36);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sz, sz, Gravity.BOTTOM | Gravity.START);
                lp.setMarginStart(dp(ctx, 12));
                lp.bottomMargin = dp(ctx, 128);
                vg.addView(btn, lp);
            }
            btn.setContentDescription(MessengerI18n.t(
                    "Đánh dấu đã đọc cục bộ (nhấn giữ để gửi Đã xem)",
                    "Mark as read locally (long-press to send Seen)"));

            String initialKey = resolveLiveChatThreadKey(fragment);
            styleMarkReadButton(btn, ctx, MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(initialKey));

            // Single tap: ALWAYS mark this conversation read locally — NEVER send a remote Seen receipt!
            btn.setOnClickListener(v -> {
                String key = resolveLiveChatThreadKey(fragment);
                if (key == null || key.isEmpty()) {
                    MessengerLogger.w("Mark-read button tapped but ThreadKey could not be resolved.");
                    Toast.makeText(ctx, MessengerI18n.t(
                            "Chưa xác định được đoạn chat để đánh dấu đã đọc.",
                            "Could not resolve chat thread key."), Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean marked = MessengerPrivacySafetyHelpers.markThreadLocallyReadManual(key);
                styleMarkReadButton(btn, ctx, marked);
                Toast.makeText(ctx, MessengerI18n.t(
                        "Đã đánh dấu đã đọc cục bộ!",
                        "Marked as read locally!"), Toast.LENGTH_SHORT).show();
            });

            // Long press: optional explicit confirmation before transmitting a held remote Seen receipt.
            btn.setOnLongClickListener(v -> {
                String key = resolveLiveChatThreadKey(fragment);
                if (key == null || key.isEmpty()) return true;
                if (!MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS)
                        || !MessengerPrivacyAndContactsHelpers.hasHeldReadForThread(key)) {
                    Toast.makeText(ctx, MessengerI18n.t(
                            "Không có báo Đã xem đang giữ cho đoạn chat này.",
                            "No held Seen receipt for this chat."), Toast.LENGTH_SHORT).show();
                    return true;
                }
                Activity act = unwrapActivity(ctx);
                if (act == null || act.isFinishing() || act.isDestroyed()) return true;
                MessengerSettingsDialog.showAuroraConfirmSheet(
                        act,
                        MessengerI18n.t("✓ Gửi báo Đã xem?", "✓ Send Seen receipt?"),
                        MessengerI18n.t(
                                "Xác nhận gửi trạng thái Đã xem lên máy chủ cho đoạn chat này?",
                                "Send a remote Seen receipt to the sender for this chat?"),
                        false, true,
                        MessengerI18n.t("Gửi Đã xem", "Send Seen"),
                        () -> {
                            boolean sent = MessengerPrivacyAndContactsHelpers.triggerManualMarkAsRead(key);
                            if (sent) {
                                styleMarkReadButton(btn, ctx, true);
                                Toast.makeText(ctx, MessengerI18n.t(
                                        "Đã gửi trạng thái Đã xem cho đoạn chat này!",
                                        "Sent Seen receipt for this chat!"), Toast.LENGTH_SHORT).show();
                            }
                        },
                        MessengerI18n.t("Hủy", "Cancel"),
                        null);
                return true;
            });

            btn.bringToFront();
            bindOverlayDetachCleanup(root, vg, btn);
        } catch (Throwable t) {
            MessengerLogger.w("attachMarkAsReadButton skipped: " + t.getMessage());
        }
    }

    private static void styleMarkReadButton(TextView btn, Context ctx, boolean markedLocally) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        if (markedLocally) {
            bg.setColor(0xDD10B981); // Emerald confirmation state: locally read
            bg.setStroke(dp(ctx, 1), 0x88A7F3D0);
        } else {
            bg.setColor(0xDD0A66FF); // Vivid Messenger blue checkmark
            bg.setStroke(dp(ctx, 1), 0x887DD3FC);
        }
        btn.setBackground(bg);
    }

    private static String resolveLiveChatThreadKey(Object fragment) {
        String tk = extractThreadKeyString(fragment);
        if (tk != null && !tk.isEmpty()) return tk;
        String last = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
        return (last != null && !last.isEmpty()) ? last : null;
    }

    public static void setUnsendExecutorMeta(String meta) {
        if (meta != null && !meta.isEmpty()) {
            unsendExecutorMeta = meta;
        }
    }

    private static Method findMethodInHierarchy(Class<?> cls, String name, Class<?>... params) {
        return app.zaxor.aurora.AuroraReflectCache.findMethod(cls, name, params);
    }

    private static android.os.Parcelable extractThreadKeyParcelable(Object obj) {
        return extractThreadKeyParcelable(obj, 0);
    }

    private static android.os.Parcelable extractThreadKeyParcelable(Object obj, int depth) {
        if (obj == null || depth > 2) return null;
        try {
            if (obj instanceof android.os.Parcelable && obj.getClass().getName().endsWith("ThreadKey")) {
                return (android.os.Parcelable) obj;
            }
            for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    String tn = f.getType().getName();
                    if (tn.endsWith("ThreadKey")) {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof android.os.Parcelable) return (android.os.Parcelable) v;
                    }
                }
            }
            for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    String tn = f.getType().getName();
                    if (tn.endsWith("ThreadSummary") || f.getName().contains("threadViewCreator")) {
                        f.setAccessible(true);
                        Object nestedObj = f.get(obj);
                        if (nestedObj != null && nestedObj != obj) {
                            android.os.Parcelable nested = extractThreadKeyParcelable(nestedObj, depth + 1);
                            if (nested != null) return nested;
                        }
                    }
                }
            }
            // Fragment getArguments() fallback, including Meta OpaqueParcelable unwrapping
            if (depth == 0) {
                Method getArgs = findMethodInHierarchy(obj.getClass(), "getArguments");
                if (getArgs != null) {
                    Object args = getArgs.invoke(obj);
                    if (args instanceof android.os.Bundle) {
                        android.os.Parcelable fromBundle = extractThreadKeyFromBundle(
                                (android.os.Bundle) args, obj.getClass().getClassLoader());
                        if (fromBundle != null) return fromBundle;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    @SuppressWarnings("deprecation")
    private static android.os.Parcelable extractThreadKeyFromBundle(android.os.Bundle b, ClassLoader cl) {
        if (b == null) return null;
        try {
            Object preferred = b.get("thread_key");
            android.os.Parcelable hit = unwrapThreadKeyCandidate(preferred, cl);
            if (hit != null) return hit;
            for (String k : b.keySet()) {
                if (k == null || "thread_key".equals(k)
                        || !k.toLowerCase(Locale.ROOT).contains("thread")) continue;
                Object val = b.get(k);
                hit = unwrapThreadKeyCandidate(val, cl);
                if (hit != null) return hit;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static android.os.Parcelable unwrapThreadKeyCandidate(Object val, ClassLoader cl) {
        if (val == null) return null;
        String clsName = val.getClass().getName();
        if (clsName.endsWith("ThreadKey") && val instanceof android.os.Parcelable) {
            return (android.os.Parcelable) val;
        }
        if (clsName.endsWith("OpaqueParcelable")) {
            return unwrapOpaqueThreadKey(val, cl != null ? cl : val.getClass().getClassLoader());
        }
        return null;
    }

    static android.os.Parcelable unwrapOpaqueThreadKey(Object opaque, ClassLoader cl) {
        if (opaque == null) return null;
        try {
            byte[] raw = null;
            for (Field f : opaque.getClass().getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == byte[].class) {
                    f.setAccessible(true);
                    raw = (byte[]) f.get(opaque);
                    break;
                }
            }
            if (raw == null || raw.length == 0 || raw.length > 4096) return null;
            ClassLoader loader = cl != null ? cl : MessengerInboxAndChatHelpers.class.getClassLoader();
            Class<?> tkCls = app.zaxor.aurora.AuroraReflectCache.findClass(loader, "com.facebook.messaging.model.threadkey.ThreadKey");
            if (tkCls == null) return null;
            Object creatorObj = tkCls.getField("CREATOR").get(null);
            if (!(creatorObj instanceof android.os.Parcelable.Creator<?>)) return null;
            android.os.Parcel parcel = android.os.Parcel.obtain();
            try {
                parcel.unmarshall(raw, 0, raw.length);
                parcel.setDataPosition(0);
                Object created = ((android.os.Parcelable.Creator<?>) creatorObj).createFromParcel(parcel);
                if (parcel.dataAvail() == 0 && created instanceof android.os.Parcelable && tkCls.isInstance(created)) {
                    return (android.os.Parcelable) created;
                }
            } finally {
                parcel.recycle();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    // ── Hide Chosen Chats ───────────────────────────────────────────────────

    private static void ensureHiddenChatsLoaded() {
        if (hiddenLoaded) return;
        synchronized (HIDDEN_CHATS) {
            if (hiddenLoaded) return;
            try {
                String raw = MessengerSettings.getString(MessengerSettings.KEY_HIDDEN_CHAT_KEYS, "");
                if (raw != null && !raw.isEmpty()) {
                    JSONObject obj = new JSONObject(raw);
                    Iterator<String> it = obj.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        HIDDEN_CHATS.put(k, obj.optString(k, k));
                    }
                }
            } catch (Throwable ignored) {}
            hiddenLoaded = true;
        }
    }

    private static void persistHiddenChats() {
        try {
            JSONObject obj = new JSONObject();
            synchronized (HIDDEN_CHATS) {
                for (Map.Entry<String, String> e : HIDDEN_CHATS.entrySet()) {
                    obj.put(e.getKey(), e.getValue());
                }
            }
            MessengerSettings.putString(MessengerSettings.KEY_HIDDEN_CHAT_KEYS, obj.toString());
        } catch (Throwable ignored) {}
    }

    public static boolean hideChat(String threadKey, String title) {
        if (threadKey == null || threadKey.isEmpty()) return false;
        ensureHiddenChatsLoaded();
        HIDDEN_CHATS.put(threadKey, title != null && !title.isEmpty() ? title : threadKey);
        persistHiddenChats();
        return true;
    }

    public static boolean unhideChat(String threadKey) {
        if (threadKey == null) return false;
        ensureHiddenChatsLoaded();
        boolean removed = HIDDEN_CHATS.remove(threadKey) != null;
        if (removed) persistHiddenChats();
        return removed;
    }

    public static boolean isChatHidden(String threadKey) {
        if (threadKey == null || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_CHOSEN_CHATS)) return false;
        ensureHiddenChatsLoaded();
        return HIDDEN_CHATS.containsKey(threadKey);
    }

    public static Map<String, String> snapshotHiddenChats() {
        ensureHiddenChatsLoaded();
        synchronized (HIDDEN_CHATS) {
            return new LinkedHashMap<>(HIDDEN_CHATS);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object filterInboxThreadSummaries(Object listObj) {
        if (listObj == null || !(listObj instanceof List)) return listObj;
        boolean hideChosen = MessengerSettings.isActive(MessengerPatchFeature.HIDE_CHOSEN_CHATS);
        boolean pinMore = MessengerSettings.isActive(MessengerPatchFeature.PIN_MORE_CHATS);
        if (!hideChosen && !pinMore) return listObj;

        ensureHiddenChatsLoaded();
        ensureLocalPinsLoaded();
        List src = (List) listObj;
        if (src.isEmpty()) return listObj;

        List pinned = new ArrayList();
        List rest = new ArrayList(src.size());
        boolean changed = false;

        for (Object item : src) {
            String keyStr = extractThreadKeyString(item);
            if (hideChosen && keyStr != null && HIDDEN_CHATS.containsKey(keyStr)) {
                changed = true;
                continue;
            }
            if (pinMore && keyStr != null && LOCAL_PINS.contains(keyStr)) {
                pinned.add(item);
                changed = true;
            } else {
                rest.add(item);
            }
        }
        if (!changed) return listObj;
        List merged = new ArrayList(pinned.size() + rest.size());
        merged.addAll(pinned);
        merged.addAll(rest);
        return MessengerPrivacyAndContactsHelpers.toImmutableListIfNeeded(listObj, merged);
    }

    // ── Pin More Chats (Local Overflow Pins up to 20) ───────────────────────

    private static void ensureLocalPinsLoaded() {
        if (pinsLoaded) return;
        synchronized (LOCAL_PINS) {
            if (pinsLoaded) return;
            try {
                String raw = MessengerSettings.getString(MessengerSettings.KEY_LOCAL_PIN_KEYS, "");
                if (raw != null && !raw.isEmpty()) {
                    JSONArray arr = new JSONArray(raw);
                    for (int i = 0; i < arr.length(); i++) {
                        String k = arr.optString(i, "");
                        if (!k.isEmpty()) LOCAL_PINS.add(k);
                    }
                }
            } catch (Throwable ignored) {}
            pinsLoaded = true;
        }
    }

    private static void persistLocalPins() {
        try {
            JSONArray arr = new JSONArray();
            synchronized (LOCAL_PINS) {
                for (String k : LOCAL_PINS) arr.put(k);
            }
            MessengerSettings.putString(MessengerSettings.KEY_LOCAL_PIN_KEYS, arr.toString());
        } catch (Throwable ignored) {}
    }

    public static int pinnedChatLimit(int stockLimit) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.PIN_MORE_CHATS)) return stockLimit;
        return Math.max(stockLimit, MAX_LOCAL_PINS);
    }

    public static boolean toggleLocalPin(String threadKey) {
        if (threadKey == null || threadKey.isEmpty()) return false;
        ensureLocalPinsLoaded();
        boolean added;
        synchronized (LOCAL_PINS) {
            if (LOCAL_PINS.contains(threadKey)) {
                LOCAL_PINS.remove(threadKey);
                added = false;
            } else {
                if (LOCAL_PINS.size() >= MAX_LOCAL_PINS) return false;
                LOCAL_PINS.add(threadKey);
                added = true;
            }
        }
        persistLocalPins();
        return added;
    }

    public static boolean isLocallyPinned(String threadKey) {
        if (threadKey == null || !MessengerSettings.isActive(MessengerPatchFeature.PIN_MORE_CHATS)) return false;
        ensureLocalPinsLoaded();
        return LOCAL_PINS.contains(threadKey);
    }

    public static List<String> snapshotLocalPins() {
        ensureLocalPinsLoaded();
        synchronized (LOCAL_PINS) {
            return new ArrayList<>(LOCAL_PINS);
        }
    }

    // ── Batch Unsend Multiple Messages ──────────────────────────────────────

    public static void onConfirmActionNeutralClicked(Object dialogFragment) {
        if (dialogFragment == null || !isUnsendSeveralEnabled()) return;
        if (!dialogFragment.getClass().getName().endsWith("UnsendMessageDialogFragment")) return;
        try {
            String meta = unsendExecutorMeta;
            String[] parts = meta != null ? meta.split("\\|") : new String[0];
            if (parts.length < 6) {
                MessengerLogger.w("UnsendSeveralMessages: missing dynamic executor metadata");
                return;
            }
            Class<?> dlgCls = dialogFragment.getClass();
            Object cbObj = readField(dlgCls, dialogFragment, parts[0]);
            Object controller = cbObj != null ? readField(cbObj.getClass(), cbObj, parts[1]) : null;
            Object session = readField(dlgCls, dialogFragment, parts[2]);
            Object message = readField(dlgCls, dialogFragment, parts[3]);
            Object boolObj = readField(dlgCls, dialogFragment, parts[4]);
            boolean extraFlag = Boolean.TRUE.equals(boolObj);
            boolean isCutover = false;
            try {
                Method getArgs = findMethodInHierarchy(dlgCls, "getArguments");
                Object b = getArgs != null ? getArgs.invoke(dialogFragment) : null;
                if (b instanceof android.os.Bundle) {
                    isCutover = ((android.os.Bundle) b).getBoolean("isCutoverThread", false);
                }
            } catch (Throwable ignored) {}

            if (controller == null || session == null || message == null) {
                MessengerLogger.w("UnsendSeveralMessages: incomplete dialog state for queueing");
                return;
            }
            String dedupKey = String.valueOf(System.identityHashCode(message));
            try {
                for (Field f : message.getClass().getDeclaredFields()) {
                    if (f.getType() == String.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                        f.setAccessible(true);
                        Object sv = f.get(message);
                        if (sv instanceof String && ((String) sv).startsWith("mid.")) {
                            dedupKey = (String) sv;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {}

            int total = enqueueBatchUnsendJob(new PendingUnsendJob(controller, session, message, isCutover, extraFlag, dedupKey));
            MAIN.post(() -> showOrUpdateBatchUnsendBar(total));
            MessengerLogger.i("UnsendSeveralMessages: queued message (total=" + total + ")");
        } catch (Throwable t) {
            MessengerLogger.w("onConfirmActionNeutralClicked error: " + t.getMessage());
        }
    }

    static int enqueueBatchUnsendJob(PendingUnsendJob job) {
        if (job == null) return PENDING_UNSEND_QUEUE.size();
        synchronized (PENDING_UNSEND_QUEUE) {
            for (PendingUnsendJob existing : PENDING_UNSEND_QUEUE) {
                if (existing.dedupKey.equals(job.dedupKey)) {
                    return PENDING_UNSEND_QUEUE.size();
                }
            }
            if (PENDING_UNSEND_QUEUE.size() < MAX_BATCH_UNSEND) {
                PENDING_UNSEND_QUEUE.add(job);
            }
            return PENDING_UNSEND_QUEUE.size();
        }
    }

    static int getPendingBatchUnsendCount() {
        return PENDING_UNSEND_QUEUE.size();
    }

    private static void showOrUpdateBatchUnsendBar(int count) {
        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed() || count <= 0) return;
        try {
            View content = act.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) content;
            View prev = root.findViewWithTag(TAG_BATCH_UNSEND_BAR);
            if (prev != null) root.removeView(prev);

            LinearLayout bar = new LinearLayout(act);
            bar.setTag(TAG_BATCH_UNSEND_BAR);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(dp(act, 14), dp(act, 8), dp(act, 10), dp(act, 8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEEB91C1C);
            bg.setCornerRadius(dp(act, 22));
            bg.setStroke(dp(act, 1), 0x66FCA5A5);
            bar.setBackground(bg);
            bar.setElevation(dp(act, 10));

            TextView runBtn = new TextView(act);
            runBtn.setText(MessengerI18n.t("🗑 Thu hồi " + count + " tin", "🗑 Unsend " + count));
            runBtn.setTextColor(Color.WHITE);
            runBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            runBtn.setTypeface(Typeface.DEFAULT_BOLD);
            runBtn.setPadding(dp(act, 4), dp(act, 4), dp(act, 10), dp(act, 4));
            runBtn.setOnClickListener(v -> {
                root.removeView(bar);
                executeQueuedBatchUnsend(act);
            });
            bar.addView(runBtn);

            TextView cancelBtn = new TextView(act);
            cancelBtn.setText("✕");
            cancelBtn.setTextColor(0xFFFECACA);
            cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
            cancelBtn.setPadding(dp(act, 8), dp(act, 4), dp(act, 6), dp(act, 4));
            cancelBtn.setOnClickListener(v -> {
                PENDING_UNSEND_QUEUE.clear();
                root.removeView(bar);
                Toast.makeText(act, MessengerI18n.t("Đã hủy hàng đợi thu hồi.", "Cleared batch unsend queue."), Toast.LENGTH_SHORT).show();
            });
            bar.addView(cancelBtn);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.bottomMargin = dp(act, 92);
            root.addView(bar, lp);
        } catch (Throwable ignored) {}
    }

    private static void executeQueuedBatchUnsend(final Activity act) {
        final List<PendingUnsendJob> batch;
        synchronized (PENDING_UNSEND_QUEUE) {
            batch = new ArrayList<>(PENDING_UNSEND_QUEUE);
            PENDING_UNSEND_QUEUE.clear();
        }
        if (batch.isEmpty()) return;
        String meta = unsendExecutorMeta;
        String[] parts = meta != null ? meta.split("\\|") : new String[0];
        if (parts.length < 6) return;
        final String methodName = parts[5];
        final int[] okCount = new int[]{0};
        for (int i = 0; i < batch.size(); i++) {
            final PendingUnsendJob job = batch.get(i);
            final boolean isLast = (i == batch.size() - 1);
            MAIN.postDelayed(() -> {
                try {
                    Context ctx = (act != null && !act.isFinishing() && !act.isDestroyed())
                            ? act : MessengerSettings.getAppContext();
                    if (ctx == null) return;
                    Method target = null;
                    for (Class<?> c = job.controller.getClass(); c != null && c != Object.class && target == null; c = c.getSuperclass()) {
                        for (Method m : c.getDeclaredMethods()) {
                            Class<?>[] pts = m.getParameterTypes();
                            if (m.getName().equals(methodName) && pts.length == 5
                                    && pts[0] == Context.class && pts[3] == boolean.class && pts[4] == boolean.class) {
                                m.setAccessible(true);
                                target = m;
                                break;
                            }
                        }
                    }
                    if (target != null) {
                        target.invoke(job.controller, ctx, job.session, job.message, job.isCutover, job.extraFlag);
                        okCount[0]++;
                    }
                } catch (Throwable t) {
                    MessengerLogger.w("Batch unsend item failed: " + t.getMessage());
                }
                if (isLast) {
                    Context c = MessengerSettings.getAppContext();
                    if (c != null) {
                        Toast.makeText(c, MessengerI18n.t(
                                "Đã thu hồi hàng loạt " + okCount[0] + "/" + batch.size() + " tin nhắn!",
                                "Batch unsent " + okCount[0] + "/" + batch.size() + " messages!"), Toast.LENGTH_SHORT).show();
                    }
                }
            }, i * 250L);
        }
    }

    private static Object readField(Class<?> cls, Object instance, String fieldName) {
        Field f = app.zaxor.aurora.AuroraReflectCache.findField(cls, fieldName);
        if (f == null) return null;
        try {
            return f.get(instance);
        } catch (Throwable t) {
            return null;
        }
    }

    @TargetApi(31)
    private static final class Api31AlarmHelper {
        static boolean canScheduleExact(AlarmManager am) {
            return am.canScheduleExactAlarms();
        }
    }

    // ── Unsend Several Messages ─────────────────────────────────────────────

    public static String unsendPickMoreLabel(String stockNeutralLabel) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.UNSEND_SEVERAL_MESSAGES)) {
            return stockNeutralLabel;
        }
        return MessengerI18n.t("Chọn thêm", "Pick more");
    }

    public static boolean isUnsendSeveralEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.UNSEND_SEVERAL_MESSAGES);
    }

    // ── Bigger Chat Preview & Keep Taps in Chat Preview ─────────────────────

    public static int previewChatHeight(int maxHeight, int stockHeight) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.BIGGER_CHAT_PREVIEW)) {
            return stockHeight;
        }
        return Math.max(stockHeight, Math.round(maxHeight * 0.65f));
    }

    public static int previewChatMinHeight(int stockMin, int expandedHeight) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.BIGGER_CHAT_PREVIEW)) {
            return stockMin;
        }
        return expandedHeight;
    }

    public static void adoptPreviewTapLayer(final View tapLayer) {
        if (tapLayer == null) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.KEEP_TAPS_IN_CHAT_PREVIEW)) {
            neutralizePreviewDismissClick(tapLayer);
            tapLayer.post(() -> {
                if (MessengerSettings.isActive(MessengerPatchFeature.KEEP_TAPS_IN_CHAT_PREVIEW)) {
                    neutralizePreviewDismissClick(tapLayer);
                }
            });
        }
    }

    private static void neutralizePreviewDismissClick(View tapLayer) {
        try {
            tapLayer.setOnClickListener(null);
            tapLayer.setClickable(false);
            tapLayer.setFocusable(false);
            tapLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        } catch (Throwable ignored) {}
    }

    public static boolean isKeepTapsInPreviewEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.KEEP_TAPS_IN_CHAT_PREVIEW);
    }

    // ── Shared Utilities ────────────────────────────────────────────────────

    static String extractThreadKeyString(Object summary) {
        return extractThreadKeyString(summary, 0);
    }

    private static String extractThreadKeyString(Object summary, int depth) {
        if (summary == null || depth > 2) return null;
        try {
            if (summary.getClass().getName().endsWith("ThreadKey")) {
                return summary.toString();
            }
            for (Class<?> c = summary.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    String tname = f.getType().getName();
                    if (tname.endsWith("ThreadKey")) {
                        f.setAccessible(true);
                        Object tk = f.get(summary);
                        if (tk != null) return tk.toString();
                    } else if (tname.endsWith("ThreadSummary") || f.getName().contains("threadViewCreator")) {
                        f.setAccessible(true);
                        Object ts = f.get(summary);
                        if (ts != null && ts != summary) {
                            String nested = extractThreadKeyString(ts, depth + 1);
                            if (nested != null) return nested;
                        }
                    }
                }
            }
            // Fragment getArguments() fallback (unwrapping Meta OpaqueParcelable)
            if (depth == 0) {
                Method getArgs = findMethodInHierarchy(summary.getClass(), "getArguments");
                if (getArgs != null) {
                    Object args = getArgs.invoke(summary);
                    if (args instanceof android.os.Bundle) {
                        android.os.Parcelable tk = extractThreadKeyFromBundle(
                                (android.os.Bundle) args, summary.getClass().getClassLoader());
                        if (tk != null) return tk.toString();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static View findRecyclerView(View v) {
        if (v == null) return null;
        if (v.getClass().getName().contains("RecyclerView")) return v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findRecyclerView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    static void clearTestState() {
        HIDDEN_CHATS.clear();
        LOCAL_PINS.clear();
        PENDING_UNSEND_QUEUE.clear();
        unsendExecutorMeta = "";
        hiddenLoaded = false;
        pinsLoaded = false;
        lastSearchThreadKey = "";
        lastSearchQuery = "";
    }
}
