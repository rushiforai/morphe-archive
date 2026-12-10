package app.aqua.extension.zalo.chat;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * "Mark as read" toolbar button shown in the chat screen while Hide read receipts is enabled
 * and the "Show Mark as read button" option is on.
 */
@SuppressWarnings("unused")
public final class MarkAsRead {
    private static final String TAG = "AquaMarkAsRead";
    private static final String VIEW_TAG = "aqua_mark_as_read";
    private static final int ICON_FALLBACK = 0x7f081632;
    private static final int TITLE_FALLBACK = 0x7f1018eb;
    private static final ThreadLocal<Boolean> SEEN_BYPASS = new ThreadLocal<>();

    private MarkAsRead() { }

    private static String drawerField() { return "y4"; }
    private static String presenterField() { return "H1"; }
    private static String presenterIsCloudMethod() { return "C3"; }
    private static String presenterConvIdMethod() { return "g2"; }
    private static String presenterIsGroupMethod() { return "E3"; }
    private static String presenterChatMethod() { return "h2"; }
    private static String chatMessagesMethod() { return "R"; }
    private static String ackManagerClass() { return "qmn"; }
    private static String ackManagerSingletonMethod() { return "c"; }
    private static String ackManagerQueueMethod() { return "j"; }
    private static String ackManagerSendMethod() { return "i"; }
    private static String ackStoreFactoryClass() { return "png"; }
    private static String ackStoreFactoryMethod() { return "a"; }
    private static String ackStoreLookupMethod() { return "t"; }
    private static String messageClass() { return "h04"; }
    private static String messageIsOutgoingMethod() { return "R3"; }
    private static String ackItemClass() { return "sc"; }
    private static String markReadFactoryClass() { return "avj"; }
    private static String markReadFactoryMethod() { return "l0"; }
    private static String markReadRequestClass() { return "hrf"; }
    private static String markReadExecuteMethod() { return "b0"; }

    /** Read by the patched seen ACK prologue; true only inside {@link #sendSeen}. */
    public static boolean isSeenBypass() {
        return Boolean.TRUE.equals(SEEN_BYPASS.get());
    }

    /** Called at the end of ChatView's drawer button refresh (UI thread). */
    public static void attach(Object chatView) {
        try {
            Object drawerObject = fieldValue(chatView, drawerField());
            if (!(drawerObject instanceof View)) return;
            View drawer = (View) drawerObject;
            if (!(drawer.getParent() instanceof ViewGroup)) return;
            ViewGroup container = (ViewGroup) drawer.getParent();
            View button = findButton(container);

            Object presenter = fieldValue(chatView, presenterField());
            Context context = container.getContext();
            boolean show = presenter != null && ChatOptions.isReadReceiptsHidden(context)
                && ChatOptions.isMarkAsReadButtonShown(context)
                && !Boolean.TRUE.equals(presenter.getClass().getMethod(presenterIsCloudMethod()).invoke(presenter))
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
            Log.w(TAG, "Unable to attach mark as read button", error);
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
                .getConstructor(Context.class, AttributeSet.class);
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                button.setTooltipText(label);
            }
            button.setTag(VIEW_TAG);
            return button;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Unable to create mark as read button", error);
            return null;
        }
    }

    private static void bindButton(View button, Object chatView) {
        button.setOnClickListener(view -> onClick(view.getContext(), chatView));
    }

    private static void onClick(Context context, Object chatView) {
        try {
            Object presenter = fieldValue(chatView, presenterField());
            String convId = (String) presenter.getClass().getMethod(presenterConvIdMethod()).invoke(presenter);
            if (convId == null || convId.isEmpty()) return;
            boolean group = Boolean.TRUE.equals(presenter.getClass().getMethod(presenterIsGroupMethod()).invoke(presenter));
            Object chat = presenter.getClass().getMethod(presenterChatMethod()).invoke(presenter);
            Object messages = chat == null ? null : chat.getClass().getMethod(chatMessagesMethod()).invoke(chat);
            List<?> snapshot = messages instanceof List ? (List<?>) messages : null;
            Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            Thread worker = new Thread(() -> run(appContext, convId, group, snapshot), "aqua-mark-read");
            worker.start();
        } catch (Exception | LinkageError error) {
            Log.w(TAG, "Mark as read click failed", error);
        }
    }

    private static void run(Context context, String convId, boolean group, List<?> messages) {
        boolean ok = false;
        try {
            sendSeen(convId, group, messages);
            ok = true;
        } catch (Exception | LinkageError error) {
            Log.w(TAG, "Unable to send seen ACK", error);
        }
        try {
            clearLocalUnread(convId);
        } catch (Exception | LinkageError error) {
            Log.w(TAG, "Unable to clear local unread state", error);
        }
        if (ok) {
            boolean vietnamese = ZaloEnv.isVietnamese(context);
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                context,
                vietnamese ? "Đã đánh dấu đã xem" : "Marked as read",
                Toast.LENGTH_SHORT
            ).show());
        }
    }

    private static void sendSeen(String convId, boolean group, List<?> messages) throws Exception {
        Object ack = lastIncomingAck(convId, messages);
        if (ack == null) throw new IllegalStateException("No incoming message to acknowledge");
        ack.getClass().getField("a").setInt(ack, 3);
        ArrayList<Object> list = new ArrayList<>();
        list.add(ack);
        Object manager = Class.forName(ackManagerClass()).getMethod(ackManagerSingletonMethod()).invoke(null);
        SEEN_BYPASS.set(Boolean.TRUE);
        try {
            manager.getClass().getMethod(ackManagerQueueMethod(), ArrayList.class).invoke(manager, list);
            manager.getClass().getMethod(ackManagerSendMethod(), ArrayList.class, boolean.class).invoke(manager, list, group);
        } finally {
            SEEN_BYPASS.remove();
        }
    }

    private static Object lastIncomingAck(String convId, List<?> messages) throws Exception {
        Object tracked = null;
        try {
            Object store = Class.forName(ackStoreFactoryClass()).getMethod(ackStoreFactoryMethod()).invoke(null);
            tracked = store.getClass().getMethod(ackStoreLookupMethod(), String.class).invoke(store, convId);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall back to latest message in chat list.
        }
        if (tracked != null && !isValid(tracked)) tracked = null;

        Object latest = null;
        if (messages != null) {
            Class<?> msgClass = Class.forName(messageClass());
            Constructor<?> constructor = Class.forName(ackItemClass()).getConstructor(msgClass);
            String outgoingMethod = messageIsOutgoingMethod();
            for (int i = messages.size() - 1; i >= 0; i--) {
                Object message = messages.get(i);
                if (message == null || !msgClass.isInstance(message)) continue;
                if (Boolean.TRUE.equals(msgClass.getMethod(outgoingMethod).invoke(message))) continue;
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

    private static boolean isValid(Object ack) throws ReflectiveOperationException {
        return field(ack, "b") != 0L && field(ack, "c") != 0L;
    }

    private static long field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).getLong(owner);
    }

    private static void clearLocalUnread(String convId) throws Exception {
        Object useCase = Class.forName(markReadFactoryClass()).getMethod(markReadFactoryMethod()).invoke(null);
        ArrayList<String> ids = new ArrayList<>();
        ids.add(convId);
        Object request = Class.forName(markReadRequestClass()).getConstructor(List.class).newInstance(ids);
        useCase.getClass().getMethod(markReadExecuteMethod(), Object.class).invoke(useCase, request);
    }

    private static Object fieldValue(Object owner, String name) throws ReflectiveOperationException {
        Field field = owner.getClass().getField(name);
        return field.get(owner);
    }
}
