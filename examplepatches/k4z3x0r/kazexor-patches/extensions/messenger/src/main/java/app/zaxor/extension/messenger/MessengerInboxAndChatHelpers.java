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
    public static final int ROW_ID_SCHEDULE_MESSAGE = 0x48550005;
    private static final String TAG_JUMP_TOP_BTN = "zaxor_chat_jump_top_btn";
    private static final String TAG_LOCAL_SEARCH_BTN = "zaxor_local_search_btn";
    private static final String TAG_PINNED_BANNER = "zaxor_pinned_banner";
    private static final String TAG_MARK_READ_BTN = "zaxor_mark_read_btn";
    private static final String TAG_SELECT_ALL_CHATS_BTN = "zaxor_select_all_chats_btn";
    private static final String TAG_BATCH_UNSEND_BAR = "zaxor_batch_unsend_bar";
    private static final int MAX_LOCAL_PINS = 20;
    private static final int MAX_SCHEDULED_MSGS = 50;
    private static final int MAX_BATCH_UNSEND = 25;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object SCHEDULED_LOCK = new Object();
    private static final Map<String, String> HIDDEN_CHATS = Collections.synchronizedMap(new LinkedHashMap<>());
    private static final Set<String> LOCAL_PINS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Map<View, java.lang.ref.WeakReference<View>> OVERLAY_OWNERS =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.concurrent.atomic.AtomicInteger SCROLL_SESSION_ID =
            new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean scrollInProgress = false;
    private static volatile String pinnedSheetShowMethod = "";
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

    // ── Chat Bar Buttons in + Menu ──────────────────────────────────────────

    public static boolean chatBarPlusFlag(boolean stock) {
        if (stock) return true;
        return MessengerSettings.isActive(MessengerPatchFeature.CHAT_BAR_PLUS);
    }

    // ── Unified MsysThreadViewFragment.onViewCreated Seam ───────────────────

    public static void onMsysChatViewCreated(Object fragment, View root) {
        if (root == null) return;
        try {
            String openedKey = extractThreadKeyString(fragment);
            if (openedKey != null && !openedKey.isEmpty()) {
                MessengerPrivacySafetyHelpers.onChatViewOpened(openedKey);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.JUMP_TO_FIRST_OR_DATE)) {
                attachJumpToTopButton(root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.MARK_READ_BUTTON)) {
                attachMarkAsReadButton(fragment, root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.SHOW_PINNED_MESSAGES)) {
                attachPinnedMessagesBarIfNeeded(fragment, root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.SEARCH_SAVED_MESSAGES)
                    && fragment != null
                    && fragment.getClass().getName().toLowerCase(Locale.ROOT).contains("search")) {
                attachLocalSearchButton(root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS)) {
                MessengerAppearanceWave3Helpers.onChatViewCreatedForTranslucentBars(fragment, root);
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.INVISIBLE_BUTTONS)) {
                MessengerAppearanceWave3Helpers.onChatViewCreatedForInvisibleButtons(fragment, root);
            }
        } catch (Throwable t) {
            MessengerLogger.w("onMsysChatViewCreated skipped: " + t.getMessage());
        }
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
                new AlertDialog.Builder(act, android.R.style.Theme_Material_Dialog_Alert)
                        .setTitle(MessengerI18n.t("Gửi báo Đã xem?", "Send Seen receipt?"))
                        .setMessage(MessengerI18n.t(
                                "Xác nhận gửi trạng thái Đã xem lên máy chủ cho đoạn chat này?",
                                "Send a remote Seen receipt to the sender for this chat?"))
                        .setPositiveButton(MessengerI18n.t("Gửi Đã xem", "Send Seen"), (d, w) -> {
                            boolean sent = MessengerPrivacyAndContactsHelpers.triggerManualMarkAsRead(key);
                            if (sent) {
                                styleMarkReadButton(btn, ctx, true);
                                Toast.makeText(ctx, MessengerI18n.t(
                                        "Đã gửi trạng thái Đã xem cho đoạn chat này!",
                                        "Sent Seen receipt for this chat!"), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton(MessengerI18n.t("Hủy", "Cancel"), null)
                        .show();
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

    public static void setPinnedSheetShowMethod(String methodName) {
        if (methodName != null && !methodName.isEmpty()) {
            pinnedSheetShowMethod = methodName;
        }
    }

    public static void setUnsendExecutorMeta(String meta) {
        if (meta != null && !meta.isEmpty()) {
            unsendExecutorMeta = meta;
        }
    }

    private static void attachPinnedMessagesBarIfNeeded(final Object fragment, View root) {
        if (fragment == null) return;
        try {
            final android.os.Parcelable threadKey = extractThreadKeyParcelable(fragment);
            if (threadKey == null) return;
            renderPinnedBanner(root,
                    MessengerI18n.t("Tin nhắn đã ghim", "Pinned messages"),
                    () -> openNativePinnedMessagesSheet(fragment, root.getContext(), threadKey));
        } catch (Throwable ignored) {}
    }

    private static void openNativePinnedMessagesSheet(Object hostFragment, Context ctx, android.os.Parcelable threadKey) {
        try {
            ClassLoader cl = hostFragment.getClass().getClassLoader();
            if (cl == null) cl = MessengerInboxAndChatHelpers.class.getClassLoader();
            Class<?> sheetCls = Class.forName(
                    "com.facebook.messaging.pinnedmessages.bottomsheet.MsysPinnedMessagesListBottomSheet", false, cl);
            Class<?> opaqueCls = Class.forName(
                    "com.facebook.base.activity.parcel.OpaqueParcelable", false, cl);
            Object opaque = opaqueCls.getConstructor(android.os.Parcelable.class).newInstance(threadKey);
            android.os.Bundle args = new android.os.Bundle();
            args.putParcelable("thread_key", (android.os.Parcelable) opaque);
            Object sheet = sheetCls.getDeclaredConstructor().newInstance();
            Method setArgs = findMethodInHierarchy(sheetCls, "setArguments", android.os.Bundle.class);
            if (setArgs != null) setArgs.invoke(sheet, args);

            Object fm = resolveFragmentManager(hostFragment);
            if (fm == null) {
                Toast.makeText(ctx, MessengerI18n.t("Không tìm thấy trình quản lý đoạn chat.", "Fragment manager unavailable."), Toast.LENGTH_SHORT).show();
                return;
            }
            Method showM = findShowMethod(sheetCls, fm.getClass());
            if (showM != null) {
                showM.invoke(sheet, fm, "MsysPinnedMessagesListBottomSheet");
                return;
            }
            Toast.makeText(ctx, MessengerI18n.t("Không thể mở danh sách tin nhắn đã ghim.", "Could not open pinned messages sheet."), Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            MessengerLogger.w("openNativePinnedMessagesSheet failed: " + t.getMessage());
            if (ctx != null) {
                Toast.makeText(ctx, MessengerI18n.t("Không thể mở tin nhắn đã ghim lúc này.", "Could not open pinned messages right now."), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static Object resolveFragmentManager(Object fragment) {
        for (String name : new String[]{"getParentFragmentManager", "getChildFragmentManager", "getFragmentManager"}) {
            try {
                Method m = findMethodInHierarchy(fragment.getClass(), name);
                if (m != null) {
                    Object fm = m.invoke(fragment);
                    if (fm != null) return fm;
                }
            } catch (Throwable ignored) {}
        }
        for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                String n = f.getName();
                if ("mFragmentManager".equals(n) || "mChildFragmentManager".equals(n)) {
                    try {
                        f.setAccessible(true);
                        Object fm = f.get(fragment);
                        if (fm != null) return fm;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    private static Method findShowMethod(Class<?> sheetCls, Class<?> fmCls) {
        String preferred = pinnedSheetShowMethod;
        for (Class<?> c = sheetCls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                Class<?>[] pts = m.getParameterTypes();
                if (pts.length == 2 && pts[1] == String.class && pts[0].isAssignableFrom(fmCls)
                        && m.getReturnType() == Void.TYPE) {
                    if (preferred != null && !preferred.isEmpty() && preferred.equals(m.getName())) {
                        m.setAccessible(true);
                        return m;
                    }
                }
            }
        }
        for (Class<?> c = sheetCls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                Class<?>[] pts = m.getParameterTypes();
                if (pts.length == 2 && pts[1] == String.class && pts[0].isAssignableFrom(fmCls)
                        && m.getReturnType() == Void.TYPE && "show".equals(m.getName())) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static Method findMethodInHierarchy(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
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
            Class<?> tkCls = Class.forName("com.facebook.messaging.model.threadkey.ThreadKey", false, loader);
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
        boolean hideComm = MessengerSettings.isActive(MessengerPatchFeature.HIDE_JOINED_COMMUNITY_CHATS);
        boolean pinMore = MessengerSettings.isActive(MessengerPatchFeature.PIN_MORE_CHATS);
        if (!hideChosen && !hideComm && !pinMore) return listObj;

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
            if (hideComm && isJoinedCommunitySummary(item)) {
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

    // ── Hide Joined Community Chats ─────────────────────────────────────────

    static boolean isJoinedCommunitySummary(Object summary) {
        if (summary == null) return false;
        try {
            String s = summary.toString();
            if (s != null && (s.contains("COMMUNITY_CHANNEL") || s.contains("COMMUNITY_ANNOUNCEMENT_CHANNEL"))) {
                return true;
            }
            for (Field f : summary.getClass().getDeclaredFields()) {
                if (f.getType().getName().endsWith("ThreadKey")) {
                    f.setAccessible(true);
                    Object tk = f.get(summary);
                    if (tk != null) {
                        String tks = tk.toString();
                        if (tks.contains("COMMUNITY_CHANNEL") || tks.contains("COMMUNITY_ANNOUNCEMENT_CHANNEL")) {
                            return true;
                        }
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {}
        return false;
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

    // ── Show Pinned Messages Bar (E2EE) ─────────────────────────────────────

    public static boolean isShowPinnedMessagesEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SHOW_PINNED_MESSAGES);
    }

    public static void renderPinnedBanner(View root, final String previewText, final Runnable onTap) {
        if (root == null || previewText == null || previewText.trim().isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.SHOW_PINNED_MESSAGES)) return;
        final FrameLayout vg = resolveOverlayFrame(root);
        if (vg == null) return;
        MAIN.post(() -> {
            try {
                View existing = vg.findViewWithTag(TAG_PINNED_BANNER);
                if (existing instanceof TextView) {
                    ((TextView) existing).setText("📌 " + previewText.trim());
                    existing.setOnClickListener(v -> {
                        if (onTap != null) onTap.run();
                    });
                    bindOverlayDetachCleanup(root, vg, existing);
                    return;
                }
                Context ctx = vg.getContext();
                TextView bar = new TextView(ctx);
                bar.setTag(TAG_PINNED_BANNER);
                bar.setText("📌 " + previewText.trim());
                bar.setTextColor(Color.WHITE);
                bar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                bar.setSingleLine(true);
                bar.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xDD131B2E);
                bg.setCornerRadius(dp(ctx, 10));
                bg.setStroke(dp(ctx, 1), 0x443B82F6);
                bar.setBackground(bg);
                bar.setOnClickListener(v -> {
                    if (onTap != null) onTap.run();
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.END);
                lp.topMargin = dp(ctx, 56);
                lp.rightMargin = dp(ctx, 12);
                vg.addView(bar, lp);
                bindOverlayDetachCleanup(root, vg, bar);
            } catch (Throwable ignored) {}
        });
    }

    // ── Select All Chats (Inbox Multi-Select) ───────────────────────────────

    public static boolean isSelectAllChatsEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SELECT_ALL_CHATS);
    }

    public static void onMultiSelectBarBuilt(List<?> buttons) {
        if (buttons == null || !isSelectAllChatsEnabled()) return;
        MAIN.post(() -> {
            try {
                Activity act = MessengerRuntime.getCurrentActivity();
                if (act == null || act.isFinishing() || act.isDestroyed()) return;
                View content = act.findViewById(android.R.id.content);
                if (!(content instanceof FrameLayout)) return;
                final FrameLayout root = (FrameLayout) content;
                if (root.findViewWithTag(TAG_SELECT_ALL_CHATS_BTN) != null) return;
                final boolean[] selected = new boolean[]{false};
                final TextView pill = new TextView(act);
                pill.setTag(TAG_SELECT_ALL_CHATS_BTN);
                pill.setText(selectAllChatsLabel(false));
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setPadding(dp(act, 12), dp(act, 7), dp(act, 12), dp(act, 7));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xEE0A66FF);
                bg.setCornerRadius(dp(act, 18));
                pill.setBackground(bg);
                pill.setOnClickListener(v -> {
                    selected[0] = !selected[0];
                    pill.setText(selectAllChatsLabel(selected[0]));
                    View rv = findRecyclerView(root);
                    if (rv instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) rv;
                        int toggled = 0;
                        for (int i = 0; i < vg.getChildCount(); i++) {
                            View child = vg.getChildAt(i);
                            if (child != null && child.isClickable()) {
                                child.performClick();
                                toggled++;
                            }
                        }
                        Toast.makeText(act, MessengerI18n.t(
                                "Đã chuyển trạng thái " + toggled + " đoạn chat hiển thị.",
                                "Toggled " + toggled + " visible chats."), Toast.LENGTH_SHORT).show();
                    }
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.END);
                lp.rightMargin = dp(act, 14);
                lp.bottomMargin = dp(act, 86);
                root.addView(pill, lp);
                MAIN.postDelayed(() -> {
                    try {
                        View cur = root.findViewWithTag(TAG_SELECT_ALL_CHATS_BTN);
                        if (cur != null) root.removeView(cur);
                    } catch (Throwable ignored) {}
                }, 15_000L);
            } catch (Throwable ignored) {}
        });
    }

    public static String selectAllChatsLabel(boolean allSelected) {
        return allSelected
                ? MessengerI18n.t("Bỏ chọn tất cả", "Unselect all")
                : MessengerI18n.t("Chọn tất cả", "Select all");
    }

    // ── Jump to First Message or Date (API 26 clean) ────────────────────────

    private static void attachJumpToTopButton(final View root) {
        final FrameLayout vg = resolveOverlayFrame(root);
        if (vg == null) return;
        try {
            Context ctx = vg.getContext();
            View existing = vg.findViewWithTag(TAG_JUMP_TOP_BTN);
            if (existing != null) {
                existing.setOnClickListener(v -> scrollChatListUp(vg));
                existing.setOnLongClickListener(v -> {
                    showJumpDatePicker(ctx, vg);
                    return true;
                });
                bindOverlayDetachCleanup(root, vg, existing);
                return;
            }
            TextView btn = new TextView(ctx);
            btn.setTag(TAG_JUMP_TOP_BTN);
            btn.setText("↑");
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setContentDescription(MessengerI18n.t("Nhảy tới tin nhắn đầu tiên hoặc chọn ngày", "Jump to first message or date"));
            if (Build.VERSION.SDK_INT >= 28) {
                Api28UiHelper.setAccessibilityPaneTitle(btn, btn.getContentDescription());
            }
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(0xCC131B2E);
            bg.setStroke(dp(ctx, 1), 0x55FFFFFF);
            btn.setBackground(bg);
            int sz = dp(ctx, 36);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sz, sz, Gravity.BOTTOM | Gravity.START);
            lp.setMarginStart(dp(ctx, 12));
            lp.bottomMargin = dp(ctx, 84);
            btn.setOnClickListener(v -> scrollChatListUp(vg));
            btn.setOnLongClickListener(v -> {
                showJumpDatePicker(ctx, vg);
                return true;
            });
            vg.addView(btn, lp);
            bindOverlayDetachCleanup(root, vg, btn);
        } catch (Throwable ignored) {}
    }

    private static void scrollChatListUp(ViewGroup root) {
        if (scrollInProgress) {
            SCROLL_SESSION_ID.incrementAndGet();
            scrollInProgress = false;
            Context ctx = root != null ? root.getContext() : MessengerSettings.getAppContext();
            if (ctx != null) {
                Toast.makeText(ctx, MessengerI18n.t("Đã dừng cuộn ngược.", "Stopped scrolling."), Toast.LENGTH_SHORT).show();
            }
            return;
        }
        startIterativeScroll(root, null, null);
    }

    private static void showJumpDatePicker(Context ctx, final ViewGroup root) {
        Activity a = unwrapActivity(ctx);
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(a, (picker, year, month, day) -> {
            List<String> tokens = buildDateMatchTokens(year, month + 1, day);
            String label = day + "/" + (month + 1) + "/" + year;
            Toast.makeText(a, MessengerI18n.t(
                    "Đang cuộn ngược tìm ngày " + label + " (chạm ↑ để dừng)...",
                    "Scrolling back to " + year + "-" + (month + 1) + "-" + day + " (tap ↑ to stop)..."),
                    Toast.LENGTH_SHORT).show();
            startIterativeScroll(root, tokens, label);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    static List<String> buildDateMatchTokens(int year, int monthOneBased, int day) {
        List<String> out = new ArrayList<>();
        out.add(String.format(Locale.US, "%d/%d/%d", day, monthOneBased, year));
        out.add(String.format(Locale.US, "%02d/%02d/%d", day, monthOneBased, year));
        out.add(String.format(Locale.US, "%d thg %d", day, monthOneBased));
        out.add(String.format(Locale.US, "%d tháng %d", day, monthOneBased));
        String[] enMonths = {"", "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
        if (monthOneBased >= 1 && monthOneBased <= 12) {
            out.add(enMonths[monthOneBased] + " " + day);
            out.add(day + " " + enMonths[monthOneBased]);
        }
        out.add(String.format(Locale.US, "%d-%02d-%02d", year, monthOneBased, day));
        return out;
    }

    static boolean matchesAnyDateToken(String text, List<String> tokens) {
        if (text == null || text.isEmpty() || tokens == null || tokens.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String t : tokens) {
            if (t != null && !t.isEmpty() && containsTokenWithBoundary(lower, t.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsTokenWithBoundary(String haystack, String needle) {
        int nLen = needle.length();
        int hLen = haystack.length();
        int from = 0;
        while (from <= hLen - nLen) {
            int idx = haystack.indexOf(needle, from);
            if (idx < 0) return false;
            boolean leftOk = (idx == 0) || !Character.isLetterOrDigit(haystack.charAt(idx - 1));
            int end = idx + nLen;
            boolean rightOk = (end == hLen) || !Character.isLetterOrDigit(haystack.charAt(end));
            if (leftOk && rightOk) return true;
            from = idx + 1;
        }
        return false;
    }

    private static boolean viewTreeContainsDateToken(View v, List<String> tokens, int depth) {
        if (v == null || depth > 8) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && matchesAnyDateToken(cs.toString(), tokens)) return true;
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null && matchesAnyDateToken(cd.toString(), tokens)) return true;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (viewTreeContainsDateToken(vg.getChildAt(i), tokens, depth + 1)) return true;
            }
        }
        return false;
    }

    private static void startIterativeScroll(final ViewGroup root, final List<String> dateTokens, final String dateLabel) {
        if (root == null) return;
        final View rv = findRecyclerView(root);
        if (rv == null) return;
        final int sessionId = SCROLL_SESSION_ID.incrementAndGet();
        scrollInProgress = true;
        final int[] steps = new int[]{0};
        final int[] topStalls = new int[]{0};
        final int maxSteps = 45;
        final Runnable step = new Runnable() {
            @Override
            public void run() {
                if (SCROLL_SESSION_ID.get() != sessionId) {
                    return;
                }
                if (!rv.isAttachedToWindow()) {
                    scrollInProgress = false;
                    return;
                }
                if (dateTokens != null && viewTreeContainsDateToken(rv, dateTokens, 0)) {
                    scrollInProgress = false;
                    Toast.makeText(rv.getContext(), MessengerI18n.t(
                            "Đã tìm thấy mốc ngày " + dateLabel + "!",
                            "Reached date " + dateLabel + "!"), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (steps[0] >= maxSteps) {
                    scrollInProgress = false;
                    Toast.makeText(rv.getContext(), MessengerI18n.t(
                            "Đã cuộn xong loạt " + maxSteps + " trang — chạm ↑ để cuộn tiếp.",
                            "Scrolled " + maxSteps + " pages — tap ↑ to continue."), Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    int delta = -Math.max(600, rv.getHeight() * 3);
                    boolean canUp = rv.canScrollVertically(-1);
                    rv.scrollBy(0, delta);
                    if (!canUp) {
                        topStalls[0]++;
                        if (topStalls[0] >= 3) {
                            scrollInProgress = false;
                            Toast.makeText(rv.getContext(), MessengerI18n.t(
                                    "Đã cuộn tới đầu đoạn chat!",
                                    "Reached the top of this conversation!"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } else {
                        topStalls[0] = 0;
                    }
                } catch (Throwable ignored) {
                    scrollInProgress = false;
                    return;
                }
                steps[0]++;
                MAIN.postDelayed(this, 140L);
            }
        };
        MAIN.post(step);
    }

    @TargetApi(28)
    private static final class Api28UiHelper {
        static void setAccessibilityPaneTitle(View v, CharSequence title) {
            v.setAccessibilityPaneTitle(title);
        }
    }

    // ── Search Saved Messages (Local Search Button) ─────────────────────────

    public static void onChatSearchQuery(Object threadKey, String query) {
        if (threadKey != null) lastSearchThreadKey = threadKey.toString();
        lastSearchQuery = query != null ? query : "";
    }

    public static void attachLocalSearchButton(View root) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.SEARCH_SAVED_MESSAGES)) return;
        final FrameLayout vg = resolveOverlayFrame(root);
        if (vg == null) return;
        if (vg.findViewWithTag(TAG_LOCAL_SEARCH_BTN) != null) return;
        try {
            Context ctx = vg.getContext();
            TextView btn = new TextView(ctx);
            btn.setTag(TAG_LOCAL_SEARCH_BTN);
            btn.setText(MessengerI18n.t("🔍 Tìm trong tin nhắn lưu trên máy", "🔍 Search saved messages on device"));
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE0A66FF);
            bg.setCornerRadius(dp(ctx, 20));
            btn.setBackground(bg);
            btn.setOnClickListener(v -> {
                try {
                    Intent i = new Intent(ctx, MessengerLocalSearchActivity.class);
                    i.putExtra("thread_key", lastSearchThreadKey);
                    i.putExtra("query", lastSearchQuery);
                    if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(i);
                } catch (Throwable t) {
                    Toast.makeText(ctx, MessengerI18n.t("Mở Nhật ký tin nhắn trong Messenger X0R để tìm.", "Open Message Log in Messenger X0R to search."), Toast.LENGTH_SHORT).show();
                }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.bottomMargin = dp(ctx, 24);
            vg.addView(btn, lp);
            bindOverlayDetachCleanup(root, vg, btn);
        } catch (Throwable ignored) {}
    }

    // ── Scheduled Messages (AlarmManager + Non-Root Queue) ──────────────────

    public static boolean isScheduledMessagesEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.SCHEDULED_MESSAGES);
    }

    public static List<JSONObject> listScheduledMessages() {
        List<JSONObject> out = new ArrayList<>();
        try {
            String raw = MessengerSettings.getString(MessengerSettings.KEY_SCHEDULED_MSGS_JSON, "");
            if (raw != null && !raw.isEmpty()) {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null) out.add(o);
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static boolean enqueueScheduledMessage(Context ctx, String threadKey, String chatName, String text, long sendAtMs) {
        if (threadKey == null || text == null || text.trim().isEmpty() || sendAtMs <= 0) return false;
        synchronized (SCHEDULED_LOCK) {
            try {
                List<JSONObject> items = listScheduledMessages();
                if (items.size() >= MAX_SCHEDULED_MSGS) return false;
                JSONObject entry = new JSONObject();
                entry.put("id", "sch_" + java.util.UUID.randomUUID().toString());
                entry.put("threadKey", threadKey);
                entry.put("chatName", chatName != null ? chatName : threadKey);
                entry.put("text", text.trim());
                entry.put("sendAt", sendAtMs);
                items.add(entry);
                saveScheduledMessages(items);
                armNextAlarm(ctx);
                return true;
            } catch (Throwable t) {
                MessengerLogger.e("enqueueScheduledMessage failed", t);
                return false;
            }
        }
    }

    public static boolean cancelScheduledMessage(Context ctx, String id) {
        if (id == null) return false;
        synchronized (SCHEDULED_LOCK) {
            List<JSONObject> items = listScheduledMessages();
            boolean removed = false;
            Iterator<JSONObject> it = items.iterator();
            while (it.hasNext()) {
                if (id.equals(it.next().optString("id"))) {
                    it.remove();
                    removed = true;
                }
            }
            if (removed) {
                saveScheduledMessages(items);
                armNextAlarm(ctx);
            }
            return removed;
        }
    }

    private static void saveScheduledMessages(List<JSONObject> items) {
        JSONArray arr = new JSONArray();
        for (JSONObject o : items) arr.put(o);
        MessengerSettings.putString(MessengerSettings.KEY_SCHEDULED_MSGS_JSON, arr.toString());
    }

    @SuppressLint("ScheduleExactAlarm")
    public static void armNextAlarm(Context ctx) {
        if (ctx == null) return;
        synchronized (SCHEDULED_LOCK) {
            try {
                AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
                if (am == null) return;
                Intent intent = new Intent(ctx, MessengerScheduledSendReceiver.class);
                intent.setAction(MessengerScheduledSendReceiver.ACTION_SEND_SCHEDULED);
                int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
                PendingIntent pi = PendingIntent.getBroadcast(ctx, 0x5A01, intent, flags);

                List<JSONObject> items = listScheduledMessages();
                if (items.isEmpty()) {
                    am.cancel(pi);
                    return;
                }
                long earliest = Long.MAX_VALUE;
                for (JSONObject o : items) {
                    long t = o.optLong("sendAt", Long.MAX_VALUE);
                    if (t < earliest) earliest = t;
                }
                if (earliest == Long.MAX_VALUE) {
                    am.cancel(pi);
                    return;
                }
                boolean canExact = Build.VERSION.SDK_INT < 31 || Api31AlarmHelper.canScheduleExact(am);
                if (canExact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Math.max(System.currentTimeMillis() + 1000L, earliest), pi);
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Math.max(System.currentTimeMillis() + 1000L, earliest), pi);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void processDueScheduledMessages(Context ctx) {
        if (ctx == null || !isScheduledMessagesEnabled()) return;
        synchronized (SCHEDULED_LOCK) {
            long now = System.currentTimeMillis();
            List<JSONObject> items = listScheduledMessages();
            List<JSONObject> remaining = new ArrayList<>();
            for (JSONObject o : items) {
                long due = o.optLong("sendAt", 0L);
                if (due > now + 2000L) {
                    remaining.add(o);
                } else if (now - due <= 3600_000L) {
                    String tk = o.optString("threadKey", "");
                    String txt = o.optString("text", "");
                    if (!dispatchScheduledText(ctx, tk, txt)) {
                        remaining.add(o);
                    }
                }
            }
            saveScheduledMessages(remaining);
            armNextAlarm(ctx);
        }
    }

    /** Dispatches scheduled text via public Android RemoteInput notification reply (E2EE-safe, 100% Non-Root). */
    public static boolean dispatchScheduledText(Context ctx, String threadKey, String text) {
        if (ctx == null || threadKey == null || text == null || text.isEmpty()) return true;
        try {
            android.app.NotificationManager nm =
                    (android.app.NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && Build.VERSION.SDK_INT >= 23) {
                android.service.notification.StatusBarNotification[] active = nm.getActiveNotifications();
                if (active != null) {
                    for (android.service.notification.StatusBarNotification sbn : active) {
                        String tag = sbn.getTag();
                        if (tag == null || (!tag.equals(threadKey) && !tag.contains(threadKey))) continue;
                        android.app.Notification n = sbn.getNotification();
                        if (n == null || n.actions == null) continue;
                        for (android.app.Notification.Action act : n.actions) {
                            android.app.RemoteInput[] inputs = act.getRemoteInputs();
                            if (inputs == null || inputs.length == 0 || act.actionIntent == null) continue;
                            Intent fill = new Intent();
                            android.os.Bundle bundle = new android.os.Bundle();
                            bundle.putCharSequence(inputs[0].getResultKey(), text);
                            android.app.RemoteInput.addResultsToIntent(inputs, fill, bundle);
                            act.actionIntent.send(ctx, 0, fill);
                            MessengerLogger.i("Scheduled message sent via RemoteInput to " + threadKey);
                            return true;
                        }
                    }
                }
            }
            // Fallback: copy scheduled text to clipboard & show user-visible due toast so message is never lost
            MAIN.post(() -> {
                try {
                    android.content.ClipboardManager cm =
                            (android.content.ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        android.content.ClipData clip = android.content.ClipData.newPlainText("Scheduled Message", text);
                        if (android.os.Build.VERSION.SDK_INT >= 24) {
                            android.os.PersistableBundle extras = new android.os.PersistableBundle();
                            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                            clip.getDescription().setExtras(extras);
                        }
                        cm.setPrimaryClip(clip);
                    }
                    Toast.makeText(ctx, MessengerI18n.t(
                            "⏰ Đến giờ gửi tin nhắn hẹn giờ (đã sao chép bảo mật vào bộ nhớ tạm)",
                            "⏰ Scheduled message due (copied securely to clipboard)"), Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {}
            });
            MessengerLogger.i("Scheduled message due (copied fallback) for " + threadKey);
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("dispatchScheduledText error: " + t.getMessage());
            return false;
        }
    }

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
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(instance);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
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

    public static void adoptPreviewTapLayer(View tapLayer) {
        if (tapLayer == null) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.KEEP_TAPS_IN_CHAT_PREVIEW)) {
            tapLayer.setClickable(false);
            tapLayer.setFocusable(false);
            tapLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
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
        SCROLL_SESSION_ID.incrementAndGet();
        scrollInProgress = false;
        pinnedSheetShowMethod = "";
        unsendExecutorMeta = "";
        hiddenLoaded = false;
        pinsLoaded = false;
        lastSearchThreadKey = "";
        lastSearchQuery = "";
    }
}
