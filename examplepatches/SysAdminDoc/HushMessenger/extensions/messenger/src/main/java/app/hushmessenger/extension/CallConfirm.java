package app.hushmessenger.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;

/**
 * Ask before a call (#130): a tap on a chat's audio or video call button asks first, so a stray tap doesn't ring
 * anyone. Both top bars hand their buttons over through {@link MarkReadButton}, and the two call button builders hand
 * over each button they build (#172), which also covers the bars neither top bar seam walks. Each call button keeps its
 * tap listener in a field typed as an interface with one onClick(View) method, and that listener is wrapped in place,
 * so the button looks and sits as it did. Call runs Messenger's own tap, Cancel drops it. A chat head's call button
 * is wrapped the same way, and the question there goes up in a window of its own, since a chat head has no activity.
 * Call again on a call's bubble in the chat asks too (#310), from the top of the bubble's own button handler; Join on a
 * group call that's still going doesn't.
 */
public final class CallConfirm {
    static final String KEY = "call_confirm";
    static final String VIDEO_TAG = "video_call_button";
    /** What a group call bubble's handler holds when its button joins a call that's still going. */
    static final String JOIN = "JOIN";

    /** How the question is put on screen. Tests swap it for one that answers straight away. */
    interface Asker {
        void ask(View view, boolean video, Runnable call);
    }

    static volatile Asker asker = CallConfirm::showQuestion;

    /** The menu row whose tap Call is running, which goes straight through its own hook. */
    private static Object passing;

    private CallConfirm() { }

    /** Wraps the tap listener of every call button in [buttons] while the switch is on. Never throws. */
    static void guard(List<Object> buttons) {
        try {
            if (buttons == null || !Settings.enabled(KEY)) return;
            for (Object held : buttons) {
                if (held != null && MarkReadButton.isCall(held)) guard(held, MarkReadButton.hasTag(held, VIDEO_TAG));
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't ask before a call", error);
        }
    }

    /**
     * A tap on the audio or video row of the menu on someone's picture (#201), from the top of the row's own tap. These
     * rows start the call themselves, with no call button to wrap. True when the question took the tap, so the row starts
     * nothing yet. Call runs the row's tap again, and that one goes through. Never throws.
     */
    public static boolean profileCall(Object row, Context context, View view, Object message, int video) {
        try {
            if (row == null || row == passing || !Settings.enabled(KEY)) return false;
            Method tap = profileTap(row, message);
            if (tap == null) throw new IllegalStateException("No tap on " + row.getClass().getName());
            asker.ask(view, video != 0, () -> placeProfileCall(tap, row, context, view, message));
            return true;
        } catch (Throwable error) {
            // A question that can't go up mustn't cost the call.
            Settings.hookFailed(KEY, "Can't ask before the call", error);
            return false;
        }
    }

    /** The row's one method taking a context, a view and the message and answering with a boolean. */
    private static Method profileTap(Object row, Object message) {
        Method tap = null;
        for (Method method : row.getClass().getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) || method.getReturnType() != boolean.class || types.length != 3
                || types[0] != Context.class || types[1] != View.class || types[2].isPrimitive()
                || (message != null && !types[2].isInstance(message))) continue;
            if (tap != null) return null;
            tap = method;
        }
        if (tap != null) tap.setAccessible(true);
        return tap;
    }

    /** Messenger's own row tap, after Call. */
    private static void placeProfileCall(Method tap, Object row, Context context, View view, Object message) {
        passing = row;
        try {
            tap.invoke(row, context, view, message);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "The call didn't start after Call", error);
        } finally {
            passing = null;
        }
    }

    /**
     * A tap on the call button under a call in a chat (#310), from the top of the call bubble's own button handler:
     * Call again on a one-to-one call, and Call again or Join on a group call, whose handler holds its button's action
     * as its one text. Join joins a call that's still going and goes straight through. [video] names the yes or no that
     * says the call was a video call, as the handler's field and that field's own one ({@code A05.A07}), or the handler's
     * field alone when the object there has one yes or no ({@code A01}, a group call's log), read at patch time from the
     * handler's code. True when the question took the tap, so the handler starts nothing
     * yet. Call runs the handler again, and that one goes through. Never throws.
     */
    public static boolean callAgain(Object handler, View view, Object component, Object event, Object extra, String video) {
        try {
            if (handler == null || handler == passing || !Settings.enabled(KEY) || JOIN.equals(ctaAction(handler))) {
                return false;
            }
            Method tap = ctaTap(handler, view, component, event, extra);
            if (tap == null) throw new IllegalStateException("No tap on " + handler.getClass().getName());
            boolean byVideo = calledByVideo(handler, video);
            android.util.Log.i("HushMessenger", "call_confirm: the call button on a call in the chat, asking first (video "
                + byVideo + ")");
            asker.ask(view, byVideo, () -> placeAgain(tap, handler, view, component, event, extra));
            return true;
        } catch (Throwable error) {
            // A question that can't go up mustn't cost the call.
            Settings.hookFailed(KEY, "Can't ask before the call", error);
            return false;
        }
    }

    /** The bubble handler's one text field, or null when it has none or several. */
    static String ctaAction(Object handler) throws IllegalAccessException {
        Field action = null;
        for (Field field : handler.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
            if (action != null) return null;
            action = field;
        }
        if (action == null) return null;
        action.setAccessible(true);
        return (String) action.get(handler);
    }

    /** The handler's one method taking a view and three more objects and answering with nothing. */
    private static Method ctaTap(Object handler, View view, Object component, Object event, Object extra) {
        Object[] args = {view, component, event, extra};
        Method tap = null;
        for (Method method : handler.getClass().getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) || method.getReturnType() != void.class || types.length != 4
                || types[0] != View.class || !accepts(types, args)) continue;
            if (tap != null) return null;
            tap = method;
        }
        if (tap != null) tap.setAccessible(true);
        return tap;
    }

    private static boolean accepts(Class<?>[] types, Object[] args) {
        for (int i = 0; i < types.length; i++) {
            if (types[i].isPrimitive() || (args[i] != null && !types[i].isInstance(args[i]))) return false;
        }
        return true;
    }

    /**
     * Whether the call the bubble shows was a video call, read along [path]: the handler's field holding the call's
     * details, then that object's yes or no. A path that stops at the details object reads its one yes or no, as a group
     * call's log has. False, so the question says voice, when the path is missing or doesn't lead to a yes or no.
     */
    static boolean calledByVideo(Object handler, String path) throws IllegalAccessException {
        if (path == null || path.isEmpty()) return false;
        Object at = handler;
        for (String name : path.split("\\.")) {
            Field field = instanceField(at.getClass(), name);
            if (field == null) return false;
            field.setAccessible(true);
            if (field.getType() == boolean.class) return field.getBoolean(at);
            at = field.get(at);
            if (at == null) return false;
        }
        Field flag = null;
        for (Field held : at.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(held.getModifiers()) || held.getType() != boolean.class) continue;
            if (flag != null) return false;
            flag = held;
        }
        if (flag == null) return false;
        flag.setAccessible(true);
        return flag.getBoolean(at);
    }

    private static Field instanceField(Class<?> type, String name) {
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && field.getName().equals(name)) return field;
            }
        }
        return null;
    }

    /** Messenger's own Call again, after Call. */
    private static void placeAgain(Method tap, Object handler, View view, Object component, Object event, Object extra) {
        passing = handler;
        try {
            tap.invoke(handler, view, component, event, extra);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "The call didn't start after Call", error);
        } finally {
            passing = null;
        }
    }

    /**
     * A call button as Messenger's audio or video builder hands it back, before anything puts it on screen: a chat's top
     * bar, a business chat's catalog bar or the New message screen. Wrapped while the switch is on. Never throws.
     */
    public static void built(Object button) {
        try {
            if (button != null && Settings.enabled(KEY) && MarkReadButton.isCall(button)) {
                guard(button, MarkReadButton.hasTag(button, VIDEO_TAG));
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't ask before a call", error);
        }
    }

    /**
     * Wraps each tap listener [button] holds, or a button it wraps holds (586 keeps them on the inner one), and returns
     * how many were wrapped. One already wrapped stays as it is.
     */
    static int guard(Object button, boolean video) throws IllegalAccessException {
        int wrapped = 0;
        for (Object layer : MarkReadButton.layers(button)) {
            for (Class<?> type = layer.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || !isTapListener(field.getType())) continue;
                    field.setAccessible(true);
                    Object listener = field.get(layer);
                    if (listener == null || asking(listener) != null) continue;
                    field.set(layer, Proxy.newProxyInstance(field.getType().getClassLoader(), new Class<?>[]{field.getType()},
                        new Asking(listener, video)));
                    wrapped++;
                }
            }
        }
        return wrapped;
    }

    /** An interface whose only abstract method is onClick(View) returning nothing, like View.OnClickListener. */
    static boolean isTapListener(Class<?> type) {
        if (!type.isInterface()) return false;
        Method tap = null;
        for (Method method : type.getMethods()) {
            if (!Modifier.isAbstract(method.getModifiers())) continue;
            if (tap != null) return false;
            tap = method;
        }
        return tap != null && "onClick".equals(tap.getName()) && tap.getReturnType() == void.class
            && tap.getParameterTypes().length == 1 && tap.getParameterTypes()[0] == View.class;
    }

    /** The wrapper behind [listener] when it's one of ours, else null. */
    static Asking asking(Object listener) {
        if (listener == null || !Proxy.isProxyClass(listener.getClass())) return null;
        InvocationHandler handler = Proxy.getInvocationHandler(listener);
        return handler instanceof Asking ? (Asking) handler : null;
    }

    /** Puts the question up over the chat. Call runs [call], Cancel and a tap outside leave it. */
    static void showQuestion(View view, boolean video, Runnable call) {
        Context context = view.getContext();
        SettingsText text = new SettingsText(context);
        AlertDialog dialog = new AlertDialog.Builder(context, MaterialYouTheme.chatDialogTheme())
            .setMessage(text.get(video ? "call_confirm_video" : "call_confirm_audio"))
            .setPositiveButton(text.get("call_confirm_call"), (shown, which) -> call.run())
            .setNegativeButton(text.get("call_confirm_cancel"), null)
            .create();
        // In a chat head the question never reached the screen while the call went ahead regardless (#172).
        ChatJump.showOverChat(dialog, context);
    }

    /** Stands in for a call button's tap listener: a tap asks first while the switch is on, everything else passes through. */
    static final class Asking implements InvocationHandler {
        final Object listener;
        final boolean video;

        Asking(Object listener, boolean video) {
            this.listener = listener;
            this.video = video;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        Asking other = asking(args[0]);
                        return args[0] == proxy || listener.equals(other != null ? other.listener : args[0]);
                    case "hashCode":
                        return listener.hashCode();
                    default:
                        return listener.toString();
                }
            }
            if ("onClick".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof View) {
                View view = (View) args[0];
                try {
                    if (Settings.enabled(KEY)) {
                        asker.ask(view, video, () -> pass(method, args));
                        return null;
                    }
                } catch (Throwable error) {
                    // A question that can't go up mustn't cost the call.
                    Settings.hookFailed(KEY, "Can't ask before the call", error);
                }
            }
            return call(method, args);
        }

        /** Messenger's own tap, after Call. */
        private void pass(Method method, Object[] args) {
            try {
                call(method, args);
            } catch (Throwable error) {
                Settings.hookFailed(KEY, "The call didn't start after Call", error);
            }
        }

        private Object call(Method method, Object[] args) throws Throwable {
            method.setAccessible(true);
            try {
                return method.invoke(listener, args);
            } catch (InvocationTargetException wrapped) {
                throw wrapped.getCause();
            }
        }
    }
}
