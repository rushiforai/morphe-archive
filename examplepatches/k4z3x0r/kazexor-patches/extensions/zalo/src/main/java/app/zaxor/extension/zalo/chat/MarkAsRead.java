/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * "Mark as read" toolbar button shown in the chat screen while Hide read receipts is enabled
 * and the "Show Mark as read button" option is on.
 * Sends a one-shot seen ACK that bypasses the hide hook, then clears Zalo's local unread state.
 */
public final class MarkAsRead {
    private static final String TAG = "MarkAsRead";
    private static final String VIEW_TAG = "zaxor_mark_as_read";
    private static final int ICON_FALLBACK = 0x7f081632;
    private static final int TITLE_FALLBACK = 0x7f1018eb;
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

            Object presenter = fieldValue(chatView, "H1");
            Context context = container.getContext();
            boolean show = presenter != null && ChatOptions.isReadReceiptsHidden(context)
                && ChatOptions.isMarkAsReadButtonShown(context)
                && !Boolean.TRUE.equals(presenter.getClass().getMethod("I3").invoke(presenter))
                && drawer.getVisibility() == View.VISIBLE;
            if (!show) {
                if (button != null) container.removeView(button);
                return;
            }

            if (button == null) button = createButton(context);
            if (button == null) return;
            bindButton(button, chatView);
            if (button.getParent() != null) ((ViewGroup) button.getParent()).removeView(button);
            container.addView(button, Math.max(0, container.indexOfChild(drawer)));
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to attach mark as read button", error);
        }
    }

    private static View findButton(ViewGroup container) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (VIEW_TAG.equals(child.getTag())) return child;
        }
        return null;
    }

    private static View createButton(Context context) {
        try {
            Constructor<?> constructor = Class.forName("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton")
                .getConstructor(Context.class, android.util.AttributeSet.class);
            View button = (View) constructor.newInstance(context, null);
            Resources resources = context.getResources();
            String pkg = context.getPackageName();
            int icon = resources.getIdentifier("zds_ic_read_message_line_24", "drawable", pkg);
            if (icon == 0) icon = ICON_FALLBACK;
            int title = resources.getIdentifier("str_mark_as_read_title", "string", pkg);
            if (title == 0) title = TITLE_FALLBACK;
            Drawable drawable = context.getDrawable(icon);
            if (drawable != null) {
                button.getClass().getMethod("setIconDrawable", Drawable.class).invoke(button, drawable.mutate());
            }
            CharSequence label = context.getText(title);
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
            String convId = (String) presenter.getClass().getMethod("g2").invoke(presenter);
            if (convId == null || convId.isEmpty()) return;
            boolean group = convId.startsWith("group_");
            Object chat = presenter.getClass().getMethod("h2").invoke(presenter);
            Object messages = chat == null ? null : chat.getClass().getMethod("R").invoke(chat);
            List<?> snapshot = messages instanceof List ? (List<?>) messages : null;
            Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            Thread worker = new Thread(() -> run(appContext, convId, group, snapshot), "zaxor-mark-read");
            worker.start();
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Mark as read click failed", error);
        }
    }

    private static void run(Context context, String convId, boolean group, List<?> messages) {
        boolean ok = false;
        try {
            sendSeen(convId, group, messages);
            ok = true;
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to send seen ACK", error);
        }
        try {
            clearLocalUnread(convId);
        } catch (Exception | LinkageError error) {
            ZaxorLog.w(Patch.HIDE_READ_RECEIPTS, TAG, "Unable to clear local unread state", error);
        }
        if (ok) {
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.HIDE_READ_RECEIPTS, context);
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context,
                vietnamese ? "Đã đánh dấu đã xem" : "Marked as read", Toast.LENGTH_SHORT).show());
        }
    }

    private static void sendSeen(String convId, boolean group, List<?> messages) throws Exception {
        Object qc = lastIncomingAck(convId, messages);
        if (qc == null) throw new IllegalStateException("No incoming message to acknowledge");
        qc.getClass().getField("a").setInt(qc, 3);
        ArrayList<Object> list = new ArrayList<>();
        list.add(qc);
        Object manager = Class.forName("qmn").getMethod("c").invoke(null);
        SEEN_BYPASS.set(Boolean.TRUE);
        try {
            manager.getClass().getMethod("j", ArrayList.class).invoke(manager, list);
            manager.getClass().getMethod("i", ArrayList.class, boolean.class).invoke(manager, list, group);
        } finally {
            SEEN_BYPASS.remove();
        }
    }

    /** Prefer Zalo's tracked ACK entry; use the newest incoming message when it is missing or older. */
    private static Object lastIncomingAck(String convId, List<?> messages) throws Exception {
        Object tracked = null;
        try {
            Object store = Class.forName("png").getMethod("a").invoke(null);
            tracked = store.getClass().getMethod("t", String.class).invoke(store, convId);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_READ_RECEIPTS, TAG, "tracked conversation lookup unavailable (png)", failure);
        }
        if (tracked != null && !isValid(tracked)) tracked = null;

        Object latest = null;
        if (messages != null) {
            Class<?> messageClass = Class.forName("h04");
            Constructor<?> constructor = Class.forName("sc").getConstructor(messageClass);
            for (int i = messages.size() - 1; i >= 0; i--) {
                Object message = messages.get(i);
                if (message == null || !messageClass.isInstance(message)) continue;
                if (Boolean.TRUE.equals(messageClass.getMethod("R3").invoke(message))) continue;
                Object candidate = constructor.newInstance(message);
                if (isValid(candidate)) {
                    latest = candidate;
                    break;
                }
            }
        }
        if (tracked == null) return latest;
        if (latest == null) return tracked;
        return field(latest, "c") > field(tracked, "c") ? latest : tracked;
    }

    private static boolean isValid(Object qc) throws ReflectiveOperationException {
        return field(qc, "b") != 0L && field(qc, "c") != 0L;
    }

    private static long field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).getLong(owner);
    }

    private static void clearLocalUnread(String convId) throws Exception {
        // MarkAsReadConversation: clears notification, manual unread flag and the local badge.
        Object useCase = Class.forName("avj").getMethod("l0").invoke(null);
        ArrayList<String> ids = new ArrayList<>();
        ids.add(convId);
        Object request = Class.forName("hrf").getConstructor(List.class).newInstance(ids);
        useCase.getClass().getMethod("b0", Object.class).invoke(useCase, request);
    }

    private static Object fieldValue(Object owner, String name) throws ReflectiveOperationException {
        Field field = owner.getClass().getField(name);
        return field.get(owner);
    }
}
