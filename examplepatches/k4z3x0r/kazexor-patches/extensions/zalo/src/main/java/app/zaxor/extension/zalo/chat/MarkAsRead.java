/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * "Mark as read" toolbar button shown in the chat screen while Hide read receipts is enabled
 * and the "Show Mark as read button" option is on.
 * Sends a one-shot seen ACK that bypasses the hide hook, then clears Zalo's local unread state.
 */
public final class MarkAsRead {
    private static final String TAG = "MarkAsRead";
    private static final String VIEW_TAG = "zaxor_mark_as_read";
    private static final String QUICK_SEEN_TAG = "zaxor_quick_seen_toggle";
    private static final int MAX_PENDING_ATTACH_DEPTH = 8;
    private static final ThreadLocal<Boolean> SEEN_BYPASS = new ThreadLocal<>();
    private static final ThreadLocal<Deque<WeakReference<Object>>> PENDING_CHAT_VIEW = new ThreadLocal<>();

    private MarkAsRead() { }

    /** Read by the patched seen ACK prologue; true only inside {@link #sendSeen}. */
    public static boolean isSeenBypass() {
        return Boolean.TRUE.equals(SEEN_BYPASS.get());
    }

    /** Captures ChatView at method entry before D8 can reuse p0 (Issue #22 / ART VerifyError safe). */
    public static void rememberAttachTarget(Object chatView) {
        if (chatView == null) return;
        Deque<WeakReference<Object>> stack = PENDING_CHAT_VIEW.get();
        if (stack == null) {
            stack = new ArrayDeque<>(4);
            PENDING_CHAT_VIEW.set(stack);
        } else {
            pruneClearedRefs(stack);
        }
        while (stack.size() >= MAX_PENDING_ATTACH_DEPTH) {
            stack.removeFirst();
        }
        stack.addLast(new WeakReference<>(chatView));
    }

    /** Zero-arg exit hook paired with {@link #rememberAttachTarget(Object)} for branch-safe RETURN_VOID. */
    public static void attachPending() {
        Deque<WeakReference<Object>> stack = PENDING_CHAT_VIEW.get();
        if (stack == null) {
            PENDING_CHAT_VIEW.remove();
            return;
        }
        pruneClearedRefs(stack);
        if (stack.isEmpty()) {
            PENDING_CHAT_VIEW.remove();
            return;
        }
        WeakReference<Object> ref = stack.pollLast();
        pruneClearedRefs(stack);
        if (stack.isEmpty()) {
            PENDING_CHAT_VIEW.remove();
        }
        Object chatView = ref == null ? null : ref.get();
        if (chatView != null) {
            attach(chatView);
        }
    }

    private static void pruneClearedRefs(Deque<WeakReference<Object>> stack) {
        Iterator<WeakReference<Object>> it = stack.iterator();
        while (it.hasNext()) {
            WeakReference<Object> ref = it.next();
            if (ref == null || ref.get() == null) {
                it.remove();
            }
        }
    }

    /** Called at the end of ChatView's drawer button refresh (UI thread). */
    public static void attach(Object chatView) {
        try {
            Object drawerObject = fieldValue(chatView, "y4");
            if (!(drawerObject instanceof View)) return;
            View drawer = (View) drawerObject;
            if (!(drawer.getParent() instanceof ViewGroup)) return;
            ViewGroup container = (ViewGroup) drawer.getParent();
            View button = findButton(container);
            View quickSeenBtn = findButtonByTag(container, QUICK_SEEN_TAG);

            Object presenter = fieldValue(chatView, "H1");
            Context context = container.getContext();
            Method isGroupOrHidden = presenter == null ? null : ZaloReflectCache.findPublicMethod(presenter.getClass(), "I3");
            boolean normalChat = presenter != null && isGroupOrHidden != null
                && !Boolean.TRUE.equals(isGroupOrHidden.invoke(presenter))
                && drawer.getVisibility() == View.VISIBLE;

            // 1. Optional 1-tap Quick "Hide Seen" stealth toggle button in Chat Header toolbar.
            boolean showQuickSeen = normalChat && ChatOptions.isQuickSeenToggleShown(context);
            if (!showQuickSeen) {
                if (quickSeenBtn != null) {
                    container.removeView(quickSeenBtn);
                }
            } else {
                if (quickSeenBtn == null) quickSeenBtn = createQuickSeenButton(context);
                if (quickSeenBtn != null) {
                    updateQuickSeenVisual(quickSeenBtn, context);
                    quickSeenBtn.setOnClickListener(view -> onQuickSeenToggleClick(view.getContext(), chatView));
                    // Avoid unconditional removeView/addView when already mounted ahead of drawer
                    // so header action icons never collapse & jump horizontally for 1 frame (Issue #115).
                    int drawerIdx = container.indexOfChild(drawer);
                    if (quickSeenBtn.getParent() != container) {
                        if (quickSeenBtn.getParent() instanceof ViewGroup) {
                            ((ViewGroup) quickSeenBtn.getParent()).removeView(quickSeenBtn);
                        }
                        container.addView(quickSeenBtn, Math.max(0, drawerIdx));
                    } else {
                        int curIdx = container.indexOfChild(quickSeenBtn);
                        if (drawerIdx >= 0 && curIdx > drawerIdx) {
                            container.removeView(quickSeenBtn);
                            container.addView(quickSeenBtn, Math.max(0, container.indexOfChild(drawer)));
                        }
                    }
                }
            }

            // 2. On-demand "Mark as read" button while Hide read receipts is active.
            boolean show = normalChat
                && ChatOptions.isReadReceiptsHidden(context)
                && ChatOptions.isMarkAsReadButtonShown(context);
            if (!show) {
                if (button != null) {
                    container.removeView(button);
                }
            } else {
                if (button == null) button = createButton(context);
                if (button != null) {
                    bindButton(button, chatView);
                    int drawerIdx = container.indexOfChild(drawer);
                    if (button.getParent() != container) {
                        if (button.getParent() instanceof ViewGroup) {
                            ((ViewGroup) button.getParent()).removeView(button);
                        }
                        container.addView(button, Math.max(0, drawerIdx));
                    } else {
                        int curIdx = container.indexOfChild(button);
                        if (drawerIdx >= 0 && curIdx > drawerIdx) {
                            container.removeView(button);
                            container.addView(button, Math.max(0, container.indexOfChild(drawer)));
                        }
                    }
                }
            }
            // Always verify the Message Shield header eye button synchronously right after
            // Zalo's drawer/action-bar refresh (even when QuickSeen/MarkAsRead are OFF and
            // across 1:1, group, and My Documents chats) with zero flicker if already mounted (#115).
            if (drawer.getVisibility() == View.VISIBLE) {
                app.zaxor.extension.zalo.ui.MessageShield.ensureChatHeaderSynced(container);
            }
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to attach mark as read button", error);
        }
    }

    private static View findButton(ViewGroup container) {
        return findButtonByTag(container, VIEW_TAG);
    }

    private static View findButtonByTag(ViewGroup container, String tag) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (tag.equals(child.getTag())) return child;
        }
        return null;
    }

    private static View createQuickSeenButton(Context context) {
        try {
            Class<?> btnClass = ZaloReflectCache.findClass("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton");
            Constructor<?> constructor = ZaloReflectCache.findConstructor(btnClass, Context.class, android.util.AttributeSet.class);
            if (constructor == null) return null;
            View button = (View) constructor.newInstance(context, null);
            button.setTag(QUICK_SEEN_TAG);
            return button;
        } catch (ReflectiveOperationException | RuntimeException error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to create quick seen toggle button", error);
            return null;
        }
    }

    private static void updateQuickSeenVisual(View button, Context context) {
        try {
            boolean hiding = ChatOptions.isReadReceiptsHidden(context);
            boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_READ_RECEIPTS, context);
            Resources resources = context.getResources();
            String pkg = context.getPackageName();
            String iconName = hiding ? "zds_ic_hide_line_24" : "zds_ic_unhide_line_24";
            int icon = resources.getIdentifier(iconName, "drawable", pkg);
            if (icon == 0) icon = resources.getIdentifier(iconName, "drawable", "com.zing.zalo");
            if (icon == 0) icon = resources.getIdentifier("zds_ic_read_message_line_24", "drawable", pkg);
            if (icon == 0) icon = android.R.drawable.ic_menu_view;
            Drawable drawable = context.getDrawable(icon);
            if (drawable != null) {
                Drawable mutated = drawable.mutate();
                if (hiding) {
                    mutated.setTint(0xFFFFB020);
                }
                Method setIcon = ZaloReflectCache.findPublicMethod(button.getClass(), "setIconDrawable", Drawable.class);
                if (setIcon != null) setIcon.invoke(button, mutated);
            }
            button.setAlpha(hiding ? 1.0f : 0.78f);
            CharSequence label = hiding
                ? (vi ? "Đang ẩn Đã xem (chạm để tắt)" : "Hide Seen ON (tap to disable)")
                : (vi ? "Đang hiện Đã xem (chạm để ẩn)" : "Hide Seen OFF (tap to hide)");
            button.setContentDescription(label);
            button.setTooltipText(label);
        } catch (ReflectiveOperationException | RuntimeException error) {
            ZaxorLog.swallowedOnce(Patch.HIDE_READ_RECEIPTS, TAG, "updateQuickSeenVisual failed", error);
        }
    }

    private static void onQuickSeenToggleClick(Context context, Object chatView) {
        if (context == null) return;
        boolean nowHiding = ChatOptions.toggleReadReceiptsHidden(context);
        boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_READ_RECEIPTS, context);
        Toast.makeText(context,
            nowHiding
                ? (vi ? "Đã BẬT Ẩn Đã Xem" : "Hide Read Receipts: ON")
                : (vi ? "Đã TẮT Ẩn Đã Xem" : "Hide Read Receipts: OFF"),
            Toast.LENGTH_SHORT).show();
        attach(chatView);
    }

    /** Only called after the explicit receipt warning in the preview. */
    static void confirmedPeekReceipt(Context context, String convId, String account) {
        if (context == null || convId == null || convId.isEmpty()) return;
        Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        boolean group = convId.startsWith("group_");
        Thread worker = new Thread(() -> run(appContext, convId, group, null, account, true), "zaxor-peek-mark-read");
        worker.setDaemon(true);
        worker.start();
    }

    private static View createButton(Context context) {
        try {
            Class<?> btnClass = ZaloReflectCache.findClass("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton");
            Constructor<?> constructor = ZaloReflectCache.findConstructor(btnClass, Context.class, android.util.AttributeSet.class);
            if (constructor == null) return null;
            View button = (View) constructor.newInstance(context, null);
            Resources resources = context.getResources();
            String pkg = context.getPackageName();
            int icon = resources.getIdentifier("zds_ic_read_message_line_24", "drawable", pkg);
            if (icon == 0) icon = resources.getIdentifier("zds_ic_read_message_line_24", "drawable", "com.zing.zalo");
            if (icon == 0) icon = android.R.drawable.ic_menu_view;
            int title = resources.getIdentifier("str_mark_as_read_title", "string", pkg);
            if (title == 0) title = resources.getIdentifier("str_mark_as_read_title", "string", "com.zing.zalo");
            Drawable drawable = context.getDrawable(icon);
            if (drawable != null) {
                Method setIcon = ZaloReflectCache.findPublicMethod(button.getClass(), "setIconDrawable", Drawable.class);
                if (setIcon != null) setIcon.invoke(button, drawable.mutate());
            }
            CharSequence label = title != 0
                ? context.getText(title)
                : (ZaloEnv.isVietnamese(Patch.HIDE_READ_RECEIPTS, context) ? "Đánh dấu đã xem" : "Mark as read");
            button.setContentDescription(label);
            button.setTooltipText(label);
            button.setTag(VIEW_TAG);
            return button;
        } catch (ReflectiveOperationException | RuntimeException error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to create mark as read button", error);
            return null;
        }
    }

    private static void bindButton(View button, Object chatView) {
        button.setOnClickListener(view -> onClick(view.getContext(), chatView));
    }

    private static void onClick(Context context, Object chatView) {
        try {
            Object presenter = fieldValue(chatView, "H1");
            if (presenter == null) return;
            Method getConvId = ZaloReflectCache.findPublicMethod(presenter.getClass(), "g2");
            if (getConvId == null) return;
            String convId = (String) getConvId.invoke(presenter);
            if (convId == null || convId.isEmpty()) return;
            boolean group = convId.startsWith("group_");
            Method getChat = ZaloReflectCache.findPublicMethod(presenter.getClass(), "h2");
            Object chat = getChat == null ? null : getChat.invoke(presenter);
            Method getMsgs = chat == null ? null : ZaloReflectCache.findPublicMethod(chat.getClass(), "R");
            Object messages = getMsgs == null ? null : getMsgs.invoke(chat);
            List<?> snapshot = messages instanceof List<?> list ? new ArrayList<>(list) : null;
            String account = ZaloEnv.currentAccount(Patch.HIDE_READ_RECEIPTS);
            Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            Thread worker = new Thread(() -> run(appContext, convId, group, snapshot, account, false), "zaxor-mark-read");
            worker.start();
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Mark as read click failed", error);
        }
    }

    private static boolean current(Context context, String account, String convId, boolean peek) {
        return !ZaxorPrefs.isMasterPaused(context)
            && ChatPeekPreview.sameAccount(account, ZaloEnv.currentAccount(Patch.HIDE_READ_RECEIPTS))
            && (peek ? ChatPeekPreview.isEnabled(context)
                : ChatOptions.isMarkAsReadButtonShown(context) && PerChatStealthRules.resolveEffectiveStealth(
                    PerChatStealthRules.modeForChat(context, convId), ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_READ_RECEIPTS, false)));
    }

    private static void run(Context context, String convId, boolean group, List<?> messages, String account, boolean peek) {
        if (!current(context, account, convId, peek)) return;
        try {
            sendSeen(convId, group, messages, () -> current(context, account, convId, peek));
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to send seen ACK", error);
            if (current(context, account, convId, peek)) receiptNotice(context, false);
            return;
        }
        if (!current(context, account, convId, peek)) return;
        try {
            clearLocalUnread(convId);
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to clear local unread state", error);
        }
        receiptNotice(context, true);
    }

    private static void receiptNotice(Context context, boolean requested) {
        boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_READ_RECEIPTS, context);
        String notice = requested ? (vi ? "Đã yêu cầu gửi trạng thái đã xem" : "Read receipt requested")
            : (vi ? "Không xác nhận được yêu cầu đã xem" : "Could not confirm the read request");
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, notice, Toast.LENGTH_SHORT).show());
    }

    private static void sendSeen(String convId, boolean group, List<?> messages,
            java.util.function.BooleanSupplier current) throws Exception {
        Object qc = lastIncomingAck(convId, messages);
        if (qc == null) throw new IllegalStateException("No incoming message to acknowledge");
        Field stateField = ZaloReflectCache.findPublicField(qc.getClass(), "a");
        if (stateField == null) throw new NoSuchFieldException("a");
        Class<?> mgrCls = ZaloReflectCache.findClass("qmn");
        Method getMgr = ZaloReflectCache.findPublicMethod(mgrCls, "c");
        if (getMgr == null) throw new NoSuchMethodException("qmn.c");
        Object manager = getMgr.invoke(null);
        Method sendJ = ZaloReflectCache.findPublicMethod(manager.getClass(), "j", ArrayList.class);
        Method sendI = ZaloReflectCache.findPublicMethod(manager.getClass(), "i", ArrayList.class, boolean.class);
        if (sendJ == null || sendI == null) throw new NoSuchMethodException("qmn.j/i");
        submit(manager, sendJ, sendI, stateField, qc, convId, group, current);
    }

    static void submit(Object manager, Method stage, Method request, Field state, Object ack, String conversation,
            boolean group, java.util.function.BooleanSupplier current) throws ReflectiveOperationException {
        synchronized (manager) {
            if (!current.getAsBoolean() || !isValid(ack, conversation))
                throw new IllegalStateException("Stale read receipt");
            ArrayList<Object> list = new ArrayList<>();
            list.add(ack);
            int original = state.getInt(ack);
            state.setInt(ack, 3);
            try {
                stage.invoke(manager, list);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                if (state.getInt(ack) == 3) state.setInt(ack, original);
                throw failure;
            }
            if (!current.getAsBoolean() || !isValid(ack, conversation) || list.size() != 1 || list.get(0) != ack)
                throw new IllegalStateException("Changed read receipt");
            SEEN_BYPASS.set(Boolean.TRUE);
            try {
                request.invoke(manager, list, group);
            } finally {
                SEEN_BYPASS.remove();
            }
        }
    }

    /** Prefer Zalo's tracked ACK entry; use the newest incoming message when it is missing or older. */
    private static Object lastIncomingAck(String convId, List<?> messages) throws Exception {
        Object tracked = null;
        try {
            Class<?> storeCls = ZaloReflectCache.findClass("png");
            Method getStore = ZaloReflectCache.findPublicMethod(storeCls, "a");
            Object store = getStore == null ? null : getStore.invoke(null);
            Method lookup = store == null ? null : ZaloReflectCache.findPublicMethod(store.getClass(), "t", String.class);
            if (lookup != null) tracked = lookup.invoke(store, convId);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_READ_RECEIPTS, TAG, "tracked conversation lookup unavailable (png)", failure);
        }
        if (tracked != null && !isValid(tracked, convId)) tracked = null;

        Object latest = null;
        if (messages != null) {
            Class<?> messageClass = ZaloReflectCache.findClass("h04");
            Class<?> ackClass = ZaloReflectCache.findClass("sc");
            Constructor<?> constructor = ZaloReflectCache.findConstructor(ackClass, messageClass);
            Method isOutgoing = ZaloReflectCache.findPublicMethod(messageClass, "R3");
            if (messageClass != null && constructor != null && isOutgoing != null) {
                latest = incoming(convId, messages, messageClass, constructor, isOutgoing);
            }
        }
        if (tracked == null) return latest;
        if (latest == null) return tracked;
        return field(latest, "c") > field(tracked, "c") ? latest : tracked;
    }

    static Object incoming(String convId, List<?> messages, Class<?> messageClass, Constructor<?> constructor,
            Method isOutgoing) throws ReflectiveOperationException {
        for (int i = messages.size() - 1; i >= 0; i--) {
            Object message = messages.get(i);
            if (!messageClass.isInstance(message)) continue;
            try {
                if (!Boolean.FALSE.equals(isOutgoing.invoke(message))) continue;
                Object candidate = constructor.newInstance(message);
                if (isValid(candidate, convId)) return candidate;
            } catch (java.lang.reflect.InvocationTargetException invalidRow) {
                // System rows can lack the numeric sender required by the host ACK constructor.
                if (!(invalidRow.getCause() instanceof RuntimeException)) throw invalidRow;
            }
        }
        return null;
    }

    private static boolean isValid(Object qc, String convId) throws ReflectiveOperationException {
        return qc != null && convId != null && !convId.isEmpty() && convId.equals(fieldValue(qc, "g"))
            && field(qc, "b") != 0L && field(qc, "c") != 0L;
    }

    private static long field(Object owner, String name) throws ReflectiveOperationException {
        Field f = ZaloReflectCache.findPublicField(owner.getClass(), name);
        if (f == null) throw new NoSuchFieldException(owner.getClass().getName() + "." + name);
        return f.getLong(owner);
    }

    private static void clearLocalUnread(String convId) throws Exception {
        // MarkAsReadConversation: clears notification, manual unread flag and the local badge.
        Class<?> ucCls = ZaloReflectCache.findClass("avj");
        Method getUc = ZaloReflectCache.findPublicMethod(ucCls, "l0");
        Class<?> reqCls = ZaloReflectCache.findClass("hrf");
        Constructor<?> reqCtor = ZaloReflectCache.findConstructor(reqCls, List.class);
        if (getUc == null || reqCtor == null) throw new ClassNotFoundException("avj/hrf");
        Object useCase = getUc.invoke(null);
        ArrayList<String> ids = new ArrayList<>();
        ids.add(convId);
        Object request = reqCtor.newInstance(ids);
        Method exec = ZaloReflectCache.findPublicMethod(useCase.getClass(), "b0", Object.class);
        if (exec == null) throw new NoSuchMethodException("avj.b0");
        exec.invoke(useCase, request);
    }

    private static Object fieldValue(Object owner, String name) throws ReflectiveOperationException {
        Field field = ZaloReflectCache.findPublicField(owner.getClass(), name);
        if (field == null) throw new NoSuchFieldException(owner.getClass().getName() + "." + name);
        return field.get(owner);
    }
}
