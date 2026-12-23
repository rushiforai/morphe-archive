/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Ultra lite mode (#138): one switch for a slow or costly connection. While it's on, Telegram loads
 * nothing on its own that a tap can ask for, channels and supergroups outside the essential chats
 * aren't brought up to date in the background, and only the essential chats notify.
 *
 * <p>It never touches a setting. Each part is a question Telegram's code asks at the moment it's
 * about to load, fetch or notify, so turning the mode off leaves every setting where it was. The
 * one thing saved is the switch, which is how the mode survives a restart, along with the channels
 * whose updates waited, so they can be fetched when it goes off.
 *
 * <p>What the phone can't choose: Telegram's servers send the messages of private chats and basic
 * groups, and of any channel they decide to push, down one shared stream. Those still arrive.
 */
public final class UltraLite {
    private UltraLite() {}

    static final String FAMILY = FamilyNames.FASTER_DOWNLOADS;
    /** Telegram's own update for a channel nobody is looking at. A chat being opened asks with another number. */
    private static final int BACKGROUND = 0;
    /** Between two channels when they catch up, so a long list doesn't ask for everything at once. */
    static final long BETWEEN_MS = 250;

    /** What the switch last said, or null before it was first read. */
    @Nullable private static volatile Boolean last;
    /** Each MessagesController that asked, one per account, kept no longer than Telegram keeps it. */
    private static final Map<Object, Boolean> controllers = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicBoolean catching = new AtomicBoolean();

    /** Runs a task later on the main thread. */
    interface Later {
        void in(long millis, Runnable task);
    }

    static volatile Executor main = Utils::runOnMainThread;
    static volatile Later later = (millis, task) -> Utils.runOnMainThreadDelayed(task, millis);

    /** Whether this build has the mode, the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        boolean on;
        try {
            on = PatchFamily.Capability.ULTRA_LITE.installed() && Utils.settingsReady() && Settings.ULTRA_LITE.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "ultra lite mode switch", failure);
            return false;
        }
        Boolean before = last;
        if (before == null || before != on) {
            last = on;
            // Whatever turned it (the settings, the button, a backup, a pause), the next question notices.
            if (before != null) main.execute(() -> turned(on));
        }
        return on;
    }

    /** The switch, or what it's restored from, changed: whatever waited follows it now. */
    public static void switched() {
        Boolean before = last;
        boolean now = on();
        // A question asked since the save told everyone already, and telling them twice does nothing more.
        if (before == null || before == now) main.execute(() -> turned(now));
    }

    private static void turned(boolean on) {
        try {
            // Telegram's own check of its download queue, the one it runs when the network changes.
            DataSaverDownloads.switched();
            if (on) return;
            UltraLitePictures.release();
            catchUp();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "ultra lite mode change", failure);
        }
    }

    /** Whether [dialog] is one of the chats the mode leaves alone. Telegram's own service chat, which sends login codes, always is. */
    static boolean essential(long dialog) {
        return dialog == NonContacts.SERVICE || PickedChats.ESSENTIAL.contains(dialog);
    }

    /** The essential chats were picked again: channels that joined them catch up. */
    public static void essentialsChanged() {
        main.execute(UltraLite::catchUp);
    }

    /** The settings page's line while the mode is on, or null. */
    @Nullable
    public static String statusLine() {
        return on() ? L10n.t("Ultra lite mode is on. Pictures and downloads wait for a tap.") : null;
    }

    // ---- Downloads -----------------------------------------------------------------------------

    /** Asked with {@link DataSaverDownloads#hold}: true to start nothing on its own. */
    static boolean holdsDownloads() {
        if (!on()) return false;
        HookStatus.counted(FAMILY, "automatic download held for ultra lite mode");
        return true;
    }

    // ---- Pictures ------------------------------------------------------------------------------

    /**
     * Injected at the start of ImageLoader.createLoadOperationForImageReceiver, where a picture's
     * place on screen asks for its file.
     *
     * @return true to leave the place with its placeholder
     */
    public static boolean skipPicture(Object receiver, String key, String url, String ext, Object location) {
        HookStatus.invoked(FAMILY);
        if (!on()) return false;
        try {
            if (!UltraLitePictures.waits(receiver, key, url, location)) return false;
            HookStatus.counted(FAMILY, "picture left as a placeholder");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "picture hold", failure);
            return false;
        }
    }

    // ---- Channels in the background ------------------------------------------------------------

    /**
     * Injected at the start of MessagesController.getChannelDifference, which asks Telegram for
     * everything a channel or supergroup got since the last time.
     *
     * @param type 0 in the background, something else when a chat is opened or joined
     * @param task the saved request this finishes, or 0 for a new one
     * @return true to not ask now
     */
    public static boolean holdDifference(Object controller, long channel, int type, long task) {
        HookStatus.invoked(FAMILY);
        try {
            if (controller != null) controllers.put(controller, Boolean.TRUE);
            boolean on = on();
            if (on && type == BACKGROUND && task == 0 && !essential(-channel) && !opened(controller, channel)) {
                PickedChats.WAITING.add(-channel);
                HookStatus.counted(FAMILY, "channel update held");
                return true;
            }
            if (PickedChats.WAITING.contains(-channel)) PickedChats.WAITING.remove(-channel);
            // The mode went off in an earlier run, or before any account had asked.
            if (!on && !PickedChats.WAITING.chats().isEmpty()) main.execute(UltraLite::catchUp);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "channel update hold", failure);
            return false;
        }
    }

    /**
     * Whether a chat screen is showing [channel], from the list Telegram polls for the chats that
     * are open. Its keys are the channels, looked up by the list's one method from a long to an int.
     */
    static boolean opened(Object controller, long channel) throws ReflectiveOperationException {
        Field polled = HostNames.declaredField(controller.getClass(), "needShortPollChannels");
        polled.setAccessible(true);
        Object open = polled.get(controller);
        for (Method each : open.getClass().getMethods()) {
            Class<?>[] takes = each.getParameterTypes();
            if (each.getReturnType() == int.class && takes.length == 1 && takes[0] == long.class) {
                return (Integer) each.invoke(open, channel) >= 0;
            }
        }
        throw new NoSuchMethodException("the open channels have no lookup");
    }

    /** Fetches what each channel missed, one after another, once nothing holds it anymore. */
    static void catchUp() {
        if (catching.compareAndSet(false, true)) next();
    }

    private static void next() {
        try {
            boolean on = on();
            long due = 0;
            for (long id : PickedChats.WAITING.chats()) {
                if (!on || essential(id)) {
                    due = id;
                    break;
                }
            }
            List<Object> each;
            synchronized (controllers) {
                each = new ArrayList<>(controllers.keySet());
            }
            if (due != 0 && !each.isEmpty()) {
                PickedChats.WAITING.remove(due);
                // An account that doesn't have the channel has nothing saved for it and asks for nothing.
                for (Object controller : each) fetch(controller, -due);
                HookStatus.counted(FAMILY, "channel caught up");
                later.in(BETWEEN_MS, UltraLite::next);
                return;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "channel catch-up", failure);
        }
        catching.set(false);
    }

    /** {@code getChannelDifference(channel)} on the queue Telegram calls it from. */
    private static void fetch(Object controller, long channel) throws ReflectiveOperationException {
        Class<?> utilities = Class.forName("org.telegram.messenger.Utilities", true, controller.getClass().getClassLoader());
        Object queue = HostNames.field(utilities, "stageQueue").get(null);
        Method ask = HostNames.declaredMethod(controller.getClass(), "getChannelDifference", long.class);
        ask.setAccessible(true);
        HostNames.method(queue.getClass(), "postRunnable", Runnable.class).invoke(queue, (Runnable) () -> {
            try {
                ask.invoke(controller, channel);
            } catch (ReflectiveOperationException failure) {
                HookStatus.threw(FAMILY, "channel catch-up", failure);
            }
        });
    }

    // ---- Notifications -------------------------------------------------------------------------

    /**
     * Injected at the start of NotificationsController.processNewMessages and of the runnable that
     * lists unread messages again after a start, with the messages about to notify.
     *
     * @return the ones that still may: [messages] itself when that's all of them
     */
    public static ArrayList<?> notices(ArrayList<?> messages) {
        HookStatus.invoked(FAMILY);
        if (messages == null || messages.isEmpty() || !on()) return messages;
        ArrayList<Object> shown = new ArrayList<>(messages.size());
        for (Object message : messages) {
            if (message == null || notifies(message)) shown.add(message);
        }
        if (shown.size() == messages.size()) return messages;
        HookStatus.counted(FAMILY, "notification held for a chat that isn't essential");
        return shown;
    }

    /** Whether [message], Telegram's message or the saved one inside it, may notify. One that can't be read may. */
    private static boolean notifies(Object message) {
        try {
            Class<?> wrapper = Class.forName("org.telegram.messenger.MessageObject", true, message.getClass().getClassLoader());
            boolean wrapped = wrapper.isInstance(message);
            long dialog = (Long) (wrapped ? HostNames.method(wrapper, "getDialogId").invoke(message)
                    : HostNames.method(wrapper, "getDialogId", saved(wrapper)).invoke(null, message));
            if (dialog == 0 || essential(dialog)) return true;
            // A sign-in request, and a group call that rings, aren't a chat's news.
            if (wrapped && HostNames.field(wrapper, "isOauthPush").getBoolean(message)) return true;
            Object inner = wrapped ? HostNames.field(wrapper, "messageOwner").get(message) : message;
            Object action = inner == null ? null : HostNames.field(inner.getClass(), "action").get(inner);
            return action != null && action.getClass().getName().endsWith("ConferenceCall");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "notification hold", failure);
            return true;
        }
    }

    private static Class<?> saved(Class<?> wrapper) throws ClassNotFoundException {
        return Class.forName("org.telegram.tgnet.TLRPC$Message", true, wrapper.getClassLoader());
    }

    /** Forgets everything that isn't saved, for tests, where each gets a new app. */
    static void reset() {
        last = null;
        controllers.clear();
        catching.set(false);
        main = Utils::runOnMainThread;
        later = (millis, task) -> Utils.runOnMainThreadDelayed(task, millis);
        UltraLitePictures.reset();
    }
}
