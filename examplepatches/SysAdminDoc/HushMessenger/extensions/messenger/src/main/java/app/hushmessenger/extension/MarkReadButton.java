package app.hushmessenger.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mark as read button: while Hide read receipts holds a chat's Seen back, the chat's top bar gets Messenger's own Mark as
 * read icon. Opening the chat still sends nothing. A tap sends the Seen Messenger was about to send, once, through
 * Messenger's own read job, so the sender sees Seen and the chat turns read here.
 */
public final class MarkReadButton {
    static final String KEY = "mark_read_button";
    /** Messenger shows the first three buttons of a chat's top bar. The patch refuses a build with a different limit. */
    static final int MOST_BUTTONS = 3;
    /** Chats whose held Seen is kept. The one used least recently is dropped first. */
    static final int MOST_HELD = 32;
    /** The button's id in the top bar, where Messenger keeps its own buttons' ids. */
    static final String VIEW_TAG = "hush_mark_read_button";

    private MarkReadButton() { }

    /** The chat a button belongs to. Weak, so a closed chat isn't kept alive by its button. */
    static final class Tag {
        final WeakReference<Object> session;
        final WeakReference<Object> thread;

        Tag(Object session, Object thread) {
            this.session = new WeakReference<>(session);
            this.thread = new WeakReference<>(thread);
        }
    }

    /** A Seen that Hide read receipts held back: Messenger's read handler for the chat and the message it was marking. */
    static final class HeldSeen {
        final WeakReference<Object> session;
        final WeakReference<Object> handler;
        final String messageId;

        HeldSeen(Object session, Object handler, String messageId) {
            this.session = new WeakReference<>(session);
            this.handler = new WeakReference<>(handler);
            this.messageId = messageId;
        }
    }

    /** Held Seens by chat. Messenger's thread key compares by value, so a reopened chat finds its entry. */
    static final Map<Object, HeldSeen> held = new LinkedHashMap<Object, HeldSeen>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Object, HeldSeen> eldest) { return size() > MOST_HELD; }
    };
    private static final ThreadLocal<Boolean> replaying = new ThreadLocal<>();

    /** Whether the button shows: both switches on, and not paused or in safe mode. */
    static boolean shown() { return Settings.wouldUse("hide_read_receipts") && Settings.enabled(KEY); }

    /** Whether the button shows in [thread]: only where Hide read receipts holds its Seen back. */
    static boolean shownIn(Object thread) { return ReadReceiptChats.covers(thread) && shown(); }

    /** True while a tap is sending the held Seen, so Hide read receipts lets that one call through. */
    static boolean replaying() { return Boolean.TRUE.equals(replaying.get()); }

    /**
     * Hide read receipts kept this Seen from going out. The latest one per chat is kept for the button and for a
     * reaction in that chat, which sends it with the button off too (#223).
     */
    static void hold(Object session, Object thread, Object handler, String messageId) {
        if (session == null || thread == null || handler == null || !Settings.wouldUse("hide_read_receipts")) return;
        synchronized (held) { held.put(thread, new HeldSeen(session, handler, messageId)); }
    }

    /**
     * You reacted to a message in [thread]. A reaction shows you read the chat, as a reply does, so the Seen held back
     * for it goes out through Messenger's own read job on the main thread, the way a tap on the button sends it (#223).
     * False when nothing was held for the chat.
     */
    static boolean reacted(Object thread) {
        HeldSeen seen;
        synchronized (held) { seen = held.get(thread); }
        Object session = seen == null ? null : seen.session.get();
        if (session == null) return false;
        Runnable send = () -> {
            try {
                sendHeld(session, thread);
            } catch (Throwable error) {
                Settings.hookFailed("hide_read_receipts", "Can't send Seen for the chat you reacted in", error);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) send.run();
        else new Handler(Looper.getMainLooper()).post(send);
        return true;
    }

    static final String THREAD_KEY = "com.facebook.messaging.model.threadkey.ThreadKey";
    /** Objects from these packages never hold a chat, so a sender's Context and the like aren't opened. */
    private static final String[] PLATFORM = {"java.", "javax.", "android.", "androidx.", "kotlin.", "dalvik.", "com.android."};

    /**
     * The chat a reaction sender reacts in. The chat's reaction bar senders (588's 6FY and 6qg, 589's Mpg and P40) keep
     * the chat in a holder of their own whose ThreadKey field is the key. Null when the sender holds no chat.
     */
    static Object threadOf(Object sender) throws IllegalAccessException {
        Object key = StrangerSend.held(sender, THREAD_KEY);
        if (key != null) return key;
        for (Field field : StrangerSend.fields(sender.getClass())) {
            Object holder = field.get(sender);
            if (holder == null || platform(holder.getClass().getName())) continue;
            key = StrangerSend.held(holder, THREAD_KEY);
            if (key != null) return key;
        }
        return null;
    }

    private static boolean platform(String name) {
        for (String prefix : PLATFORM) if (name.startsWith(prefix)) return true;
        return false;
    }

    /**
     * Messenger's older chat top bar calls this right before it shows its buttons, padded with nulls, of which it shows
     * the first three. The button goes where the chat details button sits, taking its place when the bar is full, since
     * tapping the chat's name opens the same page. A full bar that doesn't show a details button gives up its last button
     * that isn't for calls, such as Add friend, Meta AI or a group's home, so no chat goes without it and no call button
     * is ever pushed out or moved.
     */
    public static void add(List<Object> buttons, Object socket) {
        CallButtons.blank(buttons);
        FriendButton.blank(buttons);
        CallConfirm.guard(buttons);
        try {
            if (buttons != null && shown()) place(buttons, build(socket));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add the Mark as read button", error);
        }
    }

    /**
     * Messenger's newer chat top bar hands over its finished, unchangeable button list here and shows the list this
     * returns. The button goes in by the same rule as {@link #add}, in a copy; the list comes back as it was otherwise.
     */
    public static List<Object> addTo(List<Object> buttons, Object session, Object thread, Object mig) {
        buttons = FriendButton.without(CallButtons.without(buttons));
        CallConfirm.guard(buttons);
        try {
            if (buttons == null || session == null || thread == null || !shownIn(thread)) return buttons;
            Object button = button(session, thread, mig);
            if (button == null) return buttons;
            List<Object> copy = new ArrayList<>(buttons);
            return place(copy, button) ? copy : buttons;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add the Mark as read button", error);
            return buttons;
        }
    }

    /**
     * The newer bar's factory hands over its account, chat and colors as it starts, since by the time it has built its
     * list it has reused the places that held them.
     */
    public static void enter(Object session, Object thread, Object mig) {
        entered.set(new Object[] {session, thread, mig});
    }

    /** {@link #addTo(List, Object, Object, Object)} for the chat the factory handed over as it started. */
    public static List<Object> addTo(List<Object> buttons) {
        Object[] chat = entered.get();
        entered.remove();
        return chat == null ? addTo(buttons, null, null, null) : addTo(buttons, chat[0], chat[1], chat[2]);
    }

    /** What the factory running on this thread handed over, until its list comes back. */
    private static final ThreadLocal<Object[]> entered = new ThreadLocal<>();

    /** Puts a built button into the bar's list by the rule {@link #add} describes. False when it changed nothing. */
    static boolean place(List<Object> buttons, Object button) throws IllegalAccessException {
        if (button == null) return false;
        int count = 0, details = -1, spare = -1;
        for (int i = 0; i < buttons.size(); i++) {
            Object held = buttons.get(i);
            if (held == null) continue;
            // Only the buttons the bar shows count: a place past its cut wouldn't show this one either.
            if (++count > MOST_BUTTONS) continue;
            if (details < 0 && isDetails(held)) details = i;
            // Messenger's join a call button is a class of its own, so another class is given up only when it's known.
            else if ((held.getClass() == button.getClass() || givesWay(held)) && !isCall(held)) spare = i;
        }
        if (details >= 0 && count >= MOST_BUTTONS) buttons.set(details, button);
        else if (details >= 0) buttons.add(details, button);
        else if (count < MOST_BUTTONS) buttons.add(button);
        else if (spare >= 0) buttons.set(spare, button);
        else return false;
        return true;
    }

    /** The test tag Messenger gives the chat details button in both top bars. The patch checks the build sets it. */
    static final String DETAILS_TAG = "settings_button";
    /** The test tags of the call buttons in either top bar, which stay put. The patch checks the build sets the first and last. */
    static final String[] CALL_TAGS = {
        "audio_call_button", "audio_call_button_green_dot", "audio_call_button_green_icon_and_subheader", "call_request_button", "video_call_button",
    };

    /** Whether a top bar button is the chat details one, by the test tag the button keeps. */
    static boolean isDetails(Object button) throws IllegalAccessException {
        return hasTag(button, DETAILS_TAG);
    }

    /** The Meta AI chat button's test tag, on either class Messenger builds that button from. */
    static final String META_AI_TAG = "thread_view_meta_ai_button";
    /** What a group's home button keeps, by simple name: Messenger leaves that class's name as it is. */
    static final String GROUP_HOME = "HomebaseRepository";

    /**
     * Whether a button of a class of its own may give its place up: Messenger's Meta AI chat button, by its tag, or a
     * group's home button, by the repository it holds. Both go ahead of the call buttons, and the bar then drops its
     * details button to stay at three. Any other class, such as the join a call button, stays.
     */
    static boolean givesWay(Object button) throws IllegalAccessException {
        if (hasTag(button, META_AI_TAG)) return true;
        for (Object layer : layers(button)) {
            for (Class<?> type = layer.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && GROUP_HOME.equals(field.getType().getSimpleName())) return true;
                }
            }
        }
        return false;
    }

    /** How many wrappers deep a button is looked into. 586 wraps its call buttons once. */
    static final int MOST_LAYERS = 3;

    /**
     * The button and each button it wraps, outermost first. Since 586 the bar gets its audio and video call buttons
     * inside a wrapper of the same base class, which keeps the real button in a field typed as that base and adds an
     * impression logger. The test tag and the tap listeners stay on the button inside.
     */
    static List<Object> layers(Object button) throws IllegalAccessException {
        List<Object> layers = new ArrayList<>(2);
        for (Object layer = button; layer != null && layers.size() < MOST_LAYERS && !layers.contains(layer); layer = wrapped(layer)) {
            layers.add(layer);
        }
        return layers;
    }

    /** The button [button] wraps, by a field typed as one of its own base classes, or null when it wraps none. */
    static Object wrapped(Object button) throws IllegalAccessException {
        Class<?> own = button.getClass();
        for (Class<?> type = own; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                Class<?> held = field.getType();
                if (Modifier.isStatic(field.getModifiers()) || held == Object.class || held == own || held.isInterface()
                    || !held.isAssignableFrom(own)) continue;
                field.setAccessible(true);
                Object inner = field.get(button);
                if (inner != null && inner != button) return inner;
            }
        }
        return null;
    }

    /** Whether a top bar button starts a call, by the test tag the button keeps. */
    static boolean isCall(Object button) throws IllegalAccessException {
        for (String tag : CALL_TAGS) {
            if (hasTag(button, tag)) return true;
        }
        return false;
    }

    /** Whether [button], or a button it wraps, keeps [tag] as its test tag. */
    static boolean hasTag(Object button, String tag) throws IllegalAccessException {
        for (Object layer : layers(button)) {
            for (Class<?> type = layer.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
                    field.setAccessible(true);
                    if (tag.equals(field.get(layer))) return true;
                }
            }
        }
        return false;
    }

    /** Reads the older bar's chat, account and colors from its plugin socket and builds the button, or null. The patch writes its body. */
    static Object build(Object socket) { return null; }

    /** Builds the button from this Messenger's own top bar classes, or null. The patch writes its body. */
    static Object button(Object session, Object thread, Object mig) { return null; }

    /**
     * What the button's listener holds, or null when the chat isn't known yet or Hide read receipts doesn't keep it
     * unseen, so there is nothing to mark. Called by the patched button() of both top bars, which then builds nothing.
     */
    public static Object tag(Object session, Object thread) {
        return session == null || thread == null || !ReadReceiptChats.covers(thread) ? null : new Tag(session, thread);
    }

    /** The button's label, which TalkBack reads out. */
    public static String label() {
        Context context = Settings.appContext;
        return context == null ? SettingsText.ENGLISH.get("mark_read") : new SettingsText(context).get("mark_read");
    }

    /**
     * Messenger's shared top bar listener asks this first. False for any of Messenger's own buttons, which it then
     * handles as before. For ours it sends the held Seen and says so.
     */
    public static boolean clicked(Object tag, View view) {
        if (!(tag instanceof Tag)) return false;
        try {
            boolean sent = markRead((Tag) tag);
            Context context = view == null ? Settings.appContext : view.getContext();
            if (context != null) Toast.makeText(context, new SettingsText(context).get(sent ? "mark_read_done" : "mark_read_nothing"),
                Toast.LENGTH_SHORT).show();
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't mark the chat read", error);
        }
        return true;
    }

    /** Sends the button's chat's held Seen through Messenger's own read job. False when nothing was held for it. */
    static boolean markRead(Tag tag) throws ReflectiveOperationException {
        return sendHeld(tag.session.get(), tag.thread.get());
    }

    /** Sends [thread]'s held Seen in [session]'s account through Messenger's own read job. False when none was held. */
    static boolean sendHeld(Object session, Object thread) throws ReflectiveOperationException {
        if (session == null || thread == null) return false;
        HeldSeen seen;
        synchronized (held) { seen = held.get(thread); }
        Object handler = seen == null ? null : seen.handler.get();
        // The bar and the read hook read the session from different places, so an equal one counts as the same account.
        if (handler == null || !session.equals(seen.session.get())) return false;
        Method send = readJob(handler.getClass(), session);
        if (send == null) return false;
        replaying.set(Boolean.TRUE);
        try {
            send.invoke(null, session, handler, seen.messageId);
        } finally {
            replaying.remove();
        }
        synchronized (held) { held.remove(thread, seen); }
        return true;
    }

    /** The handler's one static (account, handler, message id) method, which the read receipt hook sits in. */
    static Method readJob(Class<?> handler, Object session) {
        Method found = null;
        for (Method method : handler.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != void.class || parameters.length != 3
                    || !parameters[0].isInstance(session) || parameters[1] != handler || parameters[2] != String.class) continue;
            if (found != null) return null;
            found = method;
        }
        if (found != null) found.setAccessible(true);
        return found;
    }
}
