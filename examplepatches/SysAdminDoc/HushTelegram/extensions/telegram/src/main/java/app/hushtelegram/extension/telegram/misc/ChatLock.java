/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.view.View;
import androidx.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PasscodePrompt;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Lock picked chats, a switch under Hide picked chats (#66). A chat locked from the chat list's long
 * press menu asks for Telegram's own passcode before it opens, or a strong fingerprint or face first
 * when Telegram unlocks with the fingerprint. The patch asks {@link #opens} at the start of the chat
 * screen's onFragmentCreate, which every way into a chat goes through: the chat list, search, a
 * notification, a link, a preview and a forward's go to chat alike. A no there stops Telegram from
 * showing the screen at all, and the right answer shows that same screen again. The chat's profile
 * and shared media ask the same way ({@link #profileOpens}, {@link #mediaOpens}), and so does a locked
 * forum's topic list ({@link #topicsOpens}); one unlock opens them all. An unlock lasts until Telegram
 * goes to the background: then it's forgotten, and each locked chat's screen still open closes.
 * Until then search leaves a locked chat's messages out of what it finds in every chat ({@link #keepFound}).
 *
 * <p>The lock is on only while the switch is and Telegram has a passcode, so it's never weaker than
 * Telegram's own lock screen: the passcode is Telegram's, checked by Telegram, with the same count of
 * wrong tries ({@link AppPasscode}). Nothing about it is kept here, and the unlocks live in memory
 * only. The locked chats are kept per account on this phone, like the hidden ones, and stay out of a
 * settings backup the same way. Off or paused, every chat opens as stock.
 */
public final class ChatLock {
    private ChatLock() {}

    /** Where each account's locked chats are kept, by user ID. */
    static final String PREFS = "hushtelegram_locked_chats";

    /** The long press menu's Lock chat and Unlock chat, ids far from Telegram's own. */
    static final int LOCK_ID = 0x48544818;
    static final int UNLOCK_ID = 0x48544819;

    private static final String FAMILY = FamilyNames.HIDE_FOLDER_COUNTERS;

    static Function<Context, SharedPreferences> store = context -> context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

    /** What this needs from Telegram, through the stubs below. A test answers it itself. */
    interface Telegram {
        /** The chat screen's arguments, which name the chat it opens. */
        @Nullable
        Bundle arguments(Object chat);

        /** The account slot the chat screen opens under. */
        int account(Object chat);

        /** Shows the chat screen over the one in front, the way Telegram opens a chat. */
        boolean present(Object chat);

        /** Takes the chat screen off Telegram's stack. */
        void close(Object chat);

        /** Whether Telegram unlocks with the fingerprint. */
        boolean fingerprintOn();

        /** Whether the topic list is one the chat list made for its side panel. */
        boolean slidingTopics(Object topics);

        /** A topic list for the same forum, made to show full screen, or null. */
        @Nullable
        Object freshTopics(Object topics);

        /** The chat a message search found is in. */
        long foundChat(Object message);

        /** The account slot a message search found belongs to. */
        int foundAccount(Object message);

        /** The message an entry of the attach menu's music search holds, or null. */
        @Nullable
        Object foundEntry(Object entry);

        /** How many messages the server has for the search a page of results answers. */
        int pageCount(Object page);

        /** A page of search results' messages, as Telegram's list, or null. */
        @Nullable
        List<?> pageMessages(Object page);

        /** The rate a page of search results says the next page starts after, 0 with none. */
        int pageNextRate(Object page);

        /** The chat a message as the server sent it is in. */
        long rawChat(Object message);

        /** A message's ID as the server sent it. */
        int rawId(Object message);

        /** How many messages [request] asks for when it's a search the lock pages (one across chats), or 0. */
        int requestLimit(Object request);

        /** Where a paged search [request] asks from. */
        Offsets offsets(Object request);

        /** Makes a paged search [request] ask from [offsets]. */
        void setOffsets(Object request, Offsets offsets);

        /** The chat [dialog] as [account] sends it in a request. */
        @Nullable
        Object inputPeer(int account, long dialog);

        /** The account a connection manager sends for, or -1 when it can't be read. */
        int connectionsAccount(Object connections);

        /** Sends [request] again through [connections] with [callback]. */
        void resend(Object connections, Object request, Object callback);

        /** The type of Telegram's request callback. */
        @Nullable
        Class<?> callbackType();

        /** Sets how many messages the server has for the search a page answers. */
        void setPageCount(Object page, int count);

        /** Whether a page holds every result of its search and no count (messages.messages). */
        boolean wholeAnswer(Object page);

        /** What a paged search [request] searches for, the same on each of its pages. */
        String searchKey(Object request);
    }

    static Telegram telegram = new Stubs();

    /** How the question is put. A test answers it itself. */
    interface Prompt {
        /**
         * Asks over [activity], a strong biometric first when [biometric], and runs [granted] after
         * a right answer. [ended] runs once the question is over, whatever the answer.
         */
        void ask(Activity activity, boolean biometric, Runnable granted, Runnable ended);
    }

    static Prompt prompt = ChatLock::askNow;

    // Main thread only, all of it, but the unlocks: search reads them on Telegram's network thread too.
    private static final Set<String> UNLOCKED = ConcurrentHashMap.newKeySet();
    /** Each locked chat's screen open now (the chat, its profile or media, a forum's topics), so going to the background can close it. */
    private static final Map<Object, Boolean> OPEN = new WeakHashMap<>();
    /** The screen waiting for an answer, the keys it unlocks, and whether it's the side panel's topic list. */
    private static Object waiting;
    private static List<String> waitingKeys = Collections.emptyList();
    private static boolean waitingSliding;
    private static boolean asking;
    private static WeakReference<Activity> askedOver = new WeakReference<>(null);
    /** Telegram's screen that's resumed, which the question goes over. */
    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static int started;

    /** Each chat list's two items, so they can follow the selection. Main thread only. */
    private static final Map<Object, WeakReference<View>> LOCK_ITEMS = new WeakHashMap<>();
    private static final Map<Object, WeakReference<View>> UNLOCK_ITEMS = new WeakHashMap<>();

    /** Watches Telegram's screens: a pending question shows on the next one, and leaving Telegram locks again. */
    public static void onTelegramStart(Context context) {
        if (context instanceof Application) ((Application) context).registerActivityLifecycleCallbacks(new Screens());
    }

    /**
     * Called first in the chat screen's onFragmentCreate. True lets Telegram go on as stock. False
     * makes onFragmentCreate answer false, so Telegram doesn't show the screen; the question goes up
     * instead, and the right answer shows this same screen again.
     */
    public static boolean opens(Object chat) {
        return gate(chat, Screen.CHAT);
    }

    /**
     * Called first in a profile's onFragmentCreate, like {@link #opens}: a locked person's or group's
     * profile, a locked secret chat's, and a saved chat's while Saved Messages is locked all ask. The
     * profile tab of Telegram's main screen is yours, and its host can't keep it closed.
     */
    public static boolean profileOpens(Object profile) {
        return gate(profile, Screen.PROFILE);
    }

    /** Called first in the shared media screen's onFragmentCreate, like {@link #opens}. */
    public static boolean mediaOpens(Object media) {
        return gate(media, Screen.MEDIA);
    }

    /**
     * Called first in a forum's topic list onFragmentCreate, like {@link #opens}. The chat list opens a
     * forum in a side panel, which the patch makes heed a no; a locked forum opens full screen instead,
     * where leaving Telegram can close it like any other screen.
     */
    public static boolean topicsOpens(Object topics) {
        return gate(topics, Screen.TOPICS);
    }

    /**
     * Called in place of Telegram's add of a message search found in every chat to the list it shows:
     * the Chats tab's Messages and the Channels and Apps tabs on the main thread, and the media tabs'
     * list on Telegram's network thread. The Posts tab, the public posts a hashtag finds (the Chats
     * tab's few and Show more's list) and the search a hashtag in a chat opens go the same way, and so
     * do the music search sheet and the attach menu's file search. A
     * message of a locked chat that hasn't been unlocked since
     * Telegram came to the front stays out, and every other message goes in as stock. The chat's own
     * row in the Chats tab stays, and opening it asks as always.
     */
    public static boolean keepFound(ArrayList<Object> results, Object message) {
        if (leavesOut(message)) {
            HookStatus.counted(FAMILY, "locked chat search results left out");
            return false;
        }
        return results.add(message);
    }

    /**
     * {@link #keepFound} for the attach menu's music search, whose list takes an entry holding the
     * message rather than the message.
     */
    public static boolean keepFoundEntry(ArrayList<Object> results, Object entry) {
        Object message = null;
        try {
            message = telegram.foundEntry(entry);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search entry", failure);
        }
        if (leavesOut(message)) {
            HookStatus.counted(FAMILY, "locked chat search results left out");
            return false;
        }
        return results.add(entry);
    }

    /**
     * {@link #keepFound} for the music player's next page of a playlist search made, which puts each
     * message at {@code index}: a locked chat's track isn't queued.
     */
    public static void keepFoundAt(ArrayList<Object> results, int index, Object message) {
        if (leavesOut(message)) {
            HookStatus.counted(FAMILY, "locked chat search results left out");
            return;
        }
        results.add(index, message);
    }

    /**
     * Called in place of the media tabs' read of how many messages the server has for a search, which
     * their list ends by once it holds that many, with the page of results and what it added to the
     * list. A list the lock left messages out of never holds that many, and the next page starts after
     * the last message the list holds, so a page that added nothing would come back the same on every
     * scroll to the end. While the lock is on, such a page ends the list: 0 here. Otherwise the server's
     * count, as stock.
     */
    public static int foundCount(Object page, @Nullable ArrayList<?> added) {
        int count = telegram.pageCount(page);
        try {
            if (added != null && added.isEmpty() && active()) {
                HookStatus.counted(FAMILY, "search list ended on a page with nothing to show");
                return 0;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search end", failure);
        }
        return count;
    }

    /** How many pages in a row with nothing but locked chats' messages a search goes past before it stops. */
    static final int SKIPPED_PAGES = 5;

    /** The searches going past a page of locked chats' messages right now, by the token the app holds. */
    private static final Map<Integer, Pager> PAGERS = new ConcurrentHashMap<>();

    /**
     * Called at the start of ConnectionsManager's one request send with the manager, the request, its
     * callback and the token the app holds for it, in place of that callback. Every list the lock
     * filters pages through messages.searchGlobal, messages.search or channels.searchPosts, each page
     * asked for after the last message the list holds. A page whose messages are all from locked chats
     * adds nothing, so the next page would start from the same message: an empty first page while
     * other chats have matches, or the list stopping early. While the lock is on such a search's
     * callback is the lock's: when a page is all locked chats and the server has more, it asks for the
     * page after it right away, from that page's last message, and the list only sees a page with
     * something to show or the server's last. After {@link #SKIPPED_PAGES} such pages in a row it hands
     * the list an empty page, which ends it. Anything else gets its own callback.
     */
    public static Object foundSend(Object connections, Object request, @Nullable Object callback, int token) {
        try {
            if (callback == null || telegram.requestLimit(request) <= 0 || pager(callback) != null || !active()) return callback;
            Class<?> type = telegram.callbackType();
            if (type == null || !type.isInstance(callback)) return callback;
            Pager pager = new Pager(connections, request, callback, token);
            pager.proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, pager);
            return pager.proxy;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search pages", failure);
            return callback;
        }
    }

    /**
     * Called at the start of ConnectionsManager's cancelRequest with the token the app holds. A search
     * going past locked pages under that token stops there, and its list never hears back, as stock.
     */
    public static void foundCancel(int token) {
        Pager pager = PAGERS.remove(token);
        if (pager != null) pager.cancelled = true;
    }

    /**
     * Called before the music player decides whether a playlist search made has ended, which stock
     * does once the playlist holds as many tracks as the search found ([total]). One the lock left
     * tracks out of never does, so the player asked for more every time. While the lock is on, a page
     * with nothing to add (empty, or only locked chats' tracks, which the server sends only as its
     * last now) ends it: the answer is the playlist's [size]. Otherwise [total], as stock.
     */
    public static int foundTotal(Object page, int account, int size, int total) {
        try {
            if (size < total && active()) {
                List<?> messages = telegram.pageMessages(page);
                boolean nothing = true;
                if (messages != null) {
                    for (Object message : messages) {
                        if (!lockedNow(account, telegram.rawChat(message))) {
                            nothing = false;
                            break;
                        }
                    }
                }
                if (nothing) {
                    HookStatus.counted(FAMILY, "search list ended on a page with nothing to show");
                    return size;
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock playlist end", failure);
        }
        return total;
    }

    /** The lock's side of [callback] when it's one {@link #foundSend} made, or null. */
    @Nullable
    private static Pager pager(Object callback) {
        if (!Proxy.isProxyClass(callback.getClass())) return null;
        InvocationHandler handler = Proxy.getInvocationHandler(callback);
        return handler instanceof Pager ? (Pager) handler : null;
    }

    /** Where a paged search asks from: the last message's ID, the server's rate and the last message's chat. */
    static final class Offsets {
        final int id;
        final int rate;
        @Nullable final Object peer;

        Offsets(int id, int rate, @Nullable Object peer) {
            this.id = id;
            this.rate = rate;
            this.peer = peer;
        }
    }

    /** One search's callback while the lock is on, which can ask for the next page before the list hears. */
    static final class Pager implements InvocationHandler {
        final Object connections;
        final Object request;
        final Object callback;
        final int token;
        Object proxy;
        int skipped;
        /** The locked chats' messages on the pages this request went past or emptied. */
        int dropped;
        @Nullable Offsets asked;
        volatile boolean cancelled;

        Pager(Object connections, Object request, Object callback, int token) {
            this.connections = connections;
            this.request = request;
            this.callback = callback;
            this.token = token;
        }

        @Override
        public Object invoke(Object self, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return self == args[0];
                    case "hashCode": return System.identityHashCode(self);
                    default: return "HushTelegram search pages";
                }
            }
            if (cancelled) return null;
            if (args != null && args.length == 2 && skips(this, args[0], args[1])) return null;
            PAGERS.remove(token, this);
            if (asked != null) {
                try {
                    telegram.setOffsets(request, asked);
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "chat lock search pages", failure);
                }
            }
            if (args != null && args.length == 2 && args[1] == null) settle(this, args[0]);
            try {
                return method.invoke(callback, args);
            } catch (InvocationTargetException thrown) {
                throw thrown.getCause();
            }
        }
    }

    /**
     * Whether [pager] asked for the next page in place of handing [response] to the list: a page of
     * only locked chats' messages the server has more after, up to {@link #SKIPPED_PAGES} in a row.
     * Past that the page is emptied, so the list ends. The request keeps the offsets it asked with
     * ([Pager.asked]) for the list to read once it hears back.
     */
    static boolean skips(Pager pager, @Nullable Object response, @Nullable Object error) {
        try {
            if (error != null || response == null || !active()) return false;
            List<?> messages = telegram.pageMessages(response);
            if (messages == null || messages.isEmpty()) return false;
            int account = telegram.connectionsAccount(pager.connections);
            if (account < 0) return false;
            for (Object message : messages) {
                if (!lockedNow(account, telegram.rawChat(message))) return false;
            }
            int rate = telegram.pageNextRate(response);
            if (messages.size() < telegram.requestLimit(pager.request) && rate == 0) return false;
            if (pager.skipped >= SKIPPED_PAGES) {
                pager.dropped += messages.size();
                messages.clear();
                HookStatus.counted(FAMILY, "search stopped after pages of locked chats only");
                return false;
            }
            Object last = messages.get(messages.size() - 1);
            if (pager.asked == null) pager.asked = telegram.offsets(pager.request);
            long chat = telegram.rawChat(last);
            telegram.setOffsets(pager.request, new Offsets(telegram.rawId(last), rate, telegram.inputPeer(account, chat)));
            pager.skipped++;
            PAGERS.put(pager.token, pager);
            HookStatus.counted(FAMILY, "search page of locked chats gone past");
            // Counted before the next page can come back; a send that fails hands this page over instead.
            int gone = messages.size();
            pager.dropped += gone;
            try {
                telegram.resend(pager.connections, pager.request, pager.proxy);
            } catch (Throwable failure) {
                pager.dropped -= gone;
                throw failure;
            }
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search pages", failure);
            return false;
        }
    }

    /** How many locked chats' messages each recent search has left out so far, by what it searches for. */
    private static final Map<String, Integer> DROPPED = Collections.synchronizedMap(new LinkedHashMap<String, Integer>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > 32;
        }
    });

    /**
     * Makes what a page tells its list about the search leave out what the lock leaves out, right
     * before the list hears: the counter in a chat's hashtag search, the Chats tab's public posts and
     * the total a list ends by all come from it. A page with every result in it (messages.messages,
     * which has no count) loses its locked chats' messages, since the lists count it by its size. Any
     * other page's count goes down by the locked chats' messages the same search has met so far: on
     * its pages before, from the one asked from the start on, on the pages the lock went past, and on
     * this one. Nothing changes with the lock off.
     */
    static void settle(Pager pager, @Nullable Object response) {
        try {
            if (response == null || !active()) return;
            List<?> messages = telegram.pageMessages(response);
            int account = telegram.connectionsAccount(pager.connections);
            if (messages == null || account < 0) return;
            boolean whole = telegram.wholeAnswer(response);
            int locked = 0;
            for (Iterator<?> each = messages.iterator(); each.hasNext(); ) {
                if (!lockedNow(account, telegram.rawChat(each.next()))) continue;
                locked++;
                if (whole) each.remove();
            }
            if (whole) {
                if (locked > 0) HookStatus.counted(FAMILY, "search answer left locked chats' messages out");
                return;
            }
            Offsets asked = telegram.offsets(pager.request);
            String key = telegram.searchKey(pager.request);
            Integer before = asked.id == 0 && asked.rate == 0 ? null : DROPPED.get(key);
            int dropped = (before == null ? 0 : before) + pager.dropped + locked;
            DROPPED.put(key, dropped);
            if (dropped == 0) return;
            telegram.setPageCount(response, Math.max(0, telegram.pageCount(response) - dropped));
            HookStatus.counted(FAMILY, "search count left locked chats' messages out");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search count", failure);
        }
    }

    /**
     * Called in place of {@code Math.max(count, size)} where a chat's hashtag search counts what a page
     * found, the counter its search bar shows. The page's size takes in the locked chats' messages the
     * lock leaves out, so while the lock is on the count goes, which {@link #settle} already brought
     * down. A page with every result in it has no count; its size, which lost them, goes instead.
     */
    public static int foundMax(int count, int size) {
        try {
            if (count > 0 && active()) return count;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search count", failure);
        }
        return Math.max(count, size);
    }

    /** Whether [message] is in a locked chat that isn't unlocked now. One it can't read goes in. */
    static boolean leavesOut(@Nullable Object message) {
        HookStatus.invoked(FAMILY);
        long dialog;
        int account;
        try {
            if (message == null || !active()) return false;
            dialog = telegram.foundChat(message);
            if (dialog == 0) return false;
            account = telegram.foundAccount(message);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock search", failure);
            return false;
        }
        return lockedNow(account, dialog);
    }

    /** Whether [account]'s chat [dialog] is locked and not unlocked now, with the lock on. */
    static boolean lockedNow(int account, long dialog) {
        if (dialog == 0) return false;
        long user = 0;
        Set<Long> locked = null;
        try {
            user = HiddenChats.telegram.userId(account);
            if (user == 0) return false;
            locked = lockedChats(user);
        } catch (Throwable failure) {
            // The chat is known but not whether it's locked: left out, as its screen would ask.
            HookStatus.threw(FAMILY, "chat lock list", failure);
        }
        if (locked != null && !locked.contains(dialog)) return false;
        return !UNLOCKED.contains(user + ":" + dialog);
    }

    /** The screens the lock stands in front of, each with the name its failures go on record under. */
    private enum Screen {
        CHAT("chat lock"), PROFILE("chat lock profile"), MEDIA("chat lock media"), TOPICS("chat lock topics");

        final String what;

        Screen(String what) {
            this.what = what;
        }
    }

    private static boolean gate(Object screen, Screen kind) {
        HookStatus.invoked(FAMILY);
        Bundle arguments;
        int account;
        try {
            if (!active()) return true;
            arguments = telegram.arguments(screen);
            if (arguments == null || kind == Screen.CHAT && dialogOf(arguments) == 0) return true;
            if (kind == Screen.PROFILE && arguments.getBoolean("hasMainTabs", false)) return true;
            account = telegram.account(screen);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, kind.what, failure);
            return true;
        }
        long user = 0;
        Set<Long> locked = null;
        try {
            user = HiddenChats.telegram.userId(account);
            if (user == 0) return true;
            locked = lockedChats(user);
        } catch (Throwable failure) {
            // The chat is known but not whether it's locked: it asks rather than opens.
            HookStatus.threw(FAMILY, "chat lock list", failure);
        }
        Set<Long> shown = kind == Screen.CHAT ? Collections.singleton(dialogOf(arguments)) : dialogsOf(arguments, user);
        List<String> keys = new ArrayList<>();
        for (long dialog : shown) {
            if (locked == null || locked.contains(dialog)) keys.add(user + ":" + dialog);
        }
        if (keys.isEmpty()) return true;
        boolean sliding = kind == Screen.TOPICS && sliding(screen);
        if (UNLOCKED.containsAll(keys)) {
            if (sliding) {
                openFullScreen(screen);
                return false;
            }
            OPEN.put(screen, Boolean.TRUE);
            return true;
        }
        HookStatus.counted(FAMILY, "locked chats asked for");
        request(screen, keys, sliding);
        return false;
    }

    /**
     * Every chat a profile, shared media or topic list shows, from its arguments: the group or person,
     * a secret chat with them, and Saved Messages ([self]) for a saved chat's profile.
     */
    static Set<Long> dialogsOf(Bundle arguments, long self) {
        Set<Long> dialogs = new LinkedHashSet<>();
        long chat = arguments.getLong("chat_id", 0);
        if (chat != 0) dialogs.add(-chat);
        long user = arguments.getLong("user_id", 0);
        if (user != 0) dialogs.add(user);
        long dialog = arguments.getLong("dialog_id", 0);
        if (dialog != 0) dialogs.add(dialog);
        if (self != 0 && arguments.getBoolean("saved", false)) dialogs.add(self);
        return dialogs;
    }

    private static boolean sliding(Object topics) {
        try {
            return telegram.slidingTopics(topics);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock side panel", failure);
            return false;
        }
    }

    /** Shows the side panel's locked forum full screen instead, once the side panel's own call is over. */
    private static void openFullScreen(Object panel) {
        Utils.runOnMainThreadDelayed(() -> showUnlocked(panel, true), 0);
    }

    private static void showUnlocked(Object screen, boolean sliding) {
        try {
            Object shown = sliding ? telegram.freshTopics(screen) : screen;
            if (shown == null || !telegram.present(shown)) HookStatus.counted(FAMILY, "unlocked chats Telegram didn't show");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "unlocked chat", failure);
        }
    }

    /**
     * Whether the lock is on: the switch, with a Telegram passcode set. The Pause switch turns it off
     * (pausing asked for the passcode); the marker file and safe mode don't ({@link Settings}).
     */
    static boolean active() {
        return Utils.settingsReady() && Settings.CHAT_LOCK.get() && AppPasscode.isSet();
    }

    /** HushTelegram classes the question runs through. */
    private static final String[] QUESTION = {"ChatLock", "PasscodePrompt", "AppPasscode"};

    /**
     * Whether a pause nobody gave the passcode for follows a crash the question could have caused: it
     * went through the question's code, or the start that held the lock crashed young. The locked chat
     * then stays closed without asking, so the question can't keep a crash loop going.
     */
    static boolean questionRefused() {
        return HushTelegramPause.pausedWithoutPasscode()
                && (HushTelegramPause.locksCrashedWhilePaused() || HushTelegramPause.lastCrashWentThrough(QUESTION));
    }

    /** The dialog ID the chat screen's arguments name, the way the chat screen reads them, or 0. */
    static long dialogOf(@Nullable Bundle arguments) {
        if (arguments == null) return 0;
        long chat = arguments.getLong("chat_id", 0);
        if (chat != 0) return -chat;
        long user = arguments.getLong("user_id", 0);
        if (user != 0) return user;
        int secret = arguments.getInt("enc_id", 0);
        // DialogObject.makeEncryptedDialogId.
        if (secret != 0) return 0x4000000000000000L | (secret & 0xffffffffL);
        return 0;
    }

    private static void request(Object chat, List<String> keys, boolean sliding) {
        if (questionRefused()) {
            HookStatus.counted(FAMILY, "locked chats kept shut after a crash");
            Utils.showToastShort(L10n.t("Locked with your Telegram passcode."));
            return;
        }
        // One question at a time: a second chat asked for meanwhile stays closed.
        if (asking) return;
        waiting = chat;
        waitingKeys = keys;
        waitingSliding = sliding;
        Activity activity = inFront();
        // Opened from a notification, the chat list's screen isn't in front yet: it asks once it is.
        if (activity != null) show(activity);
    }

    @Nullable
    private static Activity inFront() {
        Activity activity = front.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed() ? null : activity;
    }

    private static void show(Activity activity) {
        if (waiting == null || asking) return;
        Object chat = waiting;
        List<String> keys = waitingKeys;
        boolean sliding = waitingSliding;
        asking = true;
        askedOver = new WeakReference<>(activity);
        try {
            prompt.ask(activity, fingerprint(), () -> granted(chat, keys, sliding), ChatLock::ended);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock question", failure);
            ended();
        }
    }

    /** The right answer unlocks every chat the screen shows, and shows it, full screen for one from the side panel. */
    private static void granted(Object chat, List<String> keys, boolean sliding) {
        UNLOCKED.addAll(keys);
        showUnlocked(chat, sliding);
    }

    private static void ended() {
        asking = false;
        waiting = null;
        waitingKeys = Collections.emptyList();
        waitingSliding = false;
        askedOver = new WeakReference<>(null);
    }

    private static boolean fingerprint() {
        try {
            return telegram.fingerprintOn();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock fingerprint", failure);
            return false;
        }
    }

    /** Telegram went to the background: every unlock is forgotten and each locked chat still open closes. */
    static void wentBack() {
        UNLOCKED.clear();
        if (!asking) {
            waiting = null;
            waitingKeys = Collections.emptyList();
            waitingSliding = false;
        }
        List<Object> open = new ArrayList<>(OPEN.keySet());
        OPEN.clear();
        for (Object chat : open) {
            try {
                telegram.close(chat);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "locked chat closing", failure);
            }
        }
    }

    /** Started counts Telegram's visible screens; none left, outside a rotation, means it went to the background. */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityStarted(Activity activity) { started++; }

        @Override public void onActivityStopped(Activity activity) {
            started = Math.max(0, started - 1);
            if (started == 0 && !activity.isChangingConfigurations()) wentBack();
        }

        @Override public void onActivityResumed(Activity activity) {
            front = new WeakReference<>(activity);
            if (waiting != null && !asking) show(activity);
        }

        @Override public void onActivityPaused(Activity activity) {
            if (front.get() == activity) front = new WeakReference<>(null);
        }

        @Override public void onActivityDestroyed(Activity activity) {
            // The question goes with the screen it was over, and its dialog never says so itself.
            if (asking && askedOver.get() == activity) ended();
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    }

    /**
     * The real question: with Telegram's fingerprint unlock on, Android's prompt for a strong
     * biometric, and Telegram's passcode behind its Use passcode button or when it can't run. A
     * cancel leaves the chat closed. Without the fingerprint unlock, the passcode alone.
     */
    private static void askNow(Activity activity, boolean biometric, Runnable granted, Runnable ended) {
        if (biometric && biometricReady(activity)) {
            try {
                askBiometric(activity, granted, ended);
                return;
            } catch (RuntimeException failure) {
                // Android's prompt wouldn't start: the passcode still guards the chat.
                HookStatus.threw(FAMILY, "chat lock fingerprint prompt", failure);
            }
        }
        askPasscode(activity, granted, ended);
    }

    private static void askPasscode(Activity activity, Runnable granted, Runnable ended) {
        AlertDialog dialog = PasscodePrompt.ask(activity, L10n.t("Passcode needed"), granted);
        if (dialog == null) {
            ended.run();
            return;
        }
        dialog.setOnDismissListener(ignored -> ended.run());
    }

    private static boolean biometricReady(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true;
        BiometricManager manager = activity.getSystemService(BiometricManager.class);
        if (manager == null) return false;
        int answer = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                : manager.canAuthenticate();
        return answer == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private static void askBiometric(Activity activity, Runnable granted, Runnable ended) {
        CancellationSignal cancel = new CancellationSignal();
        BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                .setTitle(L10n.t("Unlock chat"))
                .setNegativeButton(L10n.t("Use passcode"), activity.getMainExecutor(),
                        (ignored, which) -> askPasscode(activity, granted, ended));
        // Before Android 11 the prompt takes only strong biometrics; from then on it's asked to.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        }
        builder.build().authenticate(cancel, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                ended.run();
                granted.run();
            }

            @Override public void onAuthenticationError(int code, CharSequence message) {
                if (code == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED || code == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                        || activity.isFinishing() || activity.isDestroyed()) {
                    ended.run();
                    return;
                }
                // Locked out or unavailable: the passcode is never weaker, and it's still Telegram's.
                askPasscode(activity, granted, ended);
            }
        });
    }

    /** Each account's locked chats, or null when they can't be read. */
    @Nullable
    static Set<Long> lockedChats(long user) {
        Context context = Utils.getContext();
        if (context == null) return null;
        Set<String> saved = store.apply(context).getStringSet(String.valueOf(user), null);
        if (saved == null || saved.isEmpty()) return Collections.emptySet();
        Set<Long> ids = new LinkedHashSet<>();
        for (String id : saved) {
            try {
                ids.add(Long.parseLong(id));
            } catch (NumberFormatException skipped) {
                // Not one this wrote.
            }
        }
        return ids;
    }

    /** Saves [user]'s locked chats, or says it couldn't. */
    static boolean lockChats(long user, Set<Long> ids) {
        Context context = Utils.getContext();
        if (user == 0 || context == null) return false;
        SharedPreferences.Editor edit = store.apply(context).edit();
        if (ids.isEmpty()) {
            edit.remove(String.valueOf(user));
        } else {
            Set<String> saved = new LinkedHashSet<>();
            for (long id : ids) saved.add(String.valueOf(id));
            edit.putStringSet(String.valueOf(user), saved);
        }
        return edit.commit();
    }

    /** Called by {@link HiddenChats#menuItem}: Lock chat and Unlock chat under the long press menu's other items. */
    static void menuItem(Object list, Object more) {
        try {
            Context context = Utils.getContext();
            int icon = context == null ? 0 : context.getResources().getIdentifier("msg_secret", "drawable", context.getPackageName());
            Object lock = HiddenChats.telegram.addMenuItem(more, LOCK_ID, icon, L10n.t("Lock chat"));
            Object unlock = HiddenChats.telegram.addMenuItem(more, UNLOCK_ID, icon, L10n.t("Unlock chat"));
            if (lock instanceof View) LOCK_ITEMS.put(list, new WeakReference<>((View) lock));
            if (unlock instanceof View) UNLOCK_ITEMS.put(list, new WeakReference<>((View) unlock));
            menuShown(list);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock items", failure);
        }
    }

    /**
     * Called by {@link HiddenChats#menuShown} each time the selection changes. With the lock on,
     * Unlock chat shows when every picked chat is locked and Lock chat when any isn't.
     */
    static void menuShown(Object list) {
        boolean lockShown = false;
        boolean unlockShown = false;
        try {
            if (PatchFamily.Capability.CHAT_LOCK.installed() && active()) {
                Set<Long> picked = picked(HiddenChats.telegram.selectedOf(list));
                long user = HiddenChats.telegram.userId(HiddenChats.telegram.selectedAccount());
                Set<Long> locked = user == 0 ? null : lockedChats(user);
                boolean all = !picked.isEmpty() && locked != null && locked.containsAll(picked);
                unlockShown = all;
                lockShown = !all && user != 0;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock items", failure);
        }
        shown(LOCK_ITEMS.get(list), lockShown);
        shown(UNLOCK_ITEMS.get(list), unlockShown);
    }

    private static void shown(@Nullable WeakReference<View> held, boolean shown) {
        View item = held == null ? null : held.get();
        if (item != null) item.setVisibility(shown ? View.VISIBLE : View.GONE);
    }

    /**
     * Called by {@link HiddenChats#menuChoice} for a tap on either item. Lock chat locks the picked
     * chats at once. Unlock chat asks the same question a locked chat does first, and takes the settings
     * lock's word too, since it lets the chats open freely again. Either closes the selection.
     */
    static int menuChoice(Object listener, int id) {
        try {
            if (id == UNLOCK_ID && SettingsLock.refuses()) return id;
            Set<Long> picked = picked(HiddenChats.telegram.selectedChats(listener));
            long user = HiddenChats.telegram.userId(HiddenChats.telegram.selectedAccount());
            if (picked.isEmpty() || user == 0 || !active()) return HiddenChats.CLOSE_SELECTION;
            if (id == LOCK_ID) {
                change(user, picked, true);
                return HiddenChats.CLOSE_SELECTION;
            }
            if (questionRefused()) {
                Utils.showToastShort(L10n.t("Locked with your Telegram passcode."));
                return HiddenChats.CLOSE_SELECTION;
            }
            Activity activity = inFront();
            if (activity != null) prompt.ask(activity, fingerprint(), () -> change(user, picked, false), () -> { });
            return HiddenChats.CLOSE_SELECTION;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "chat lock", failure);
            return id;
        }
    }

    /** Locks or unlocks [picked] for [user], read and written in one queued task so quick taps don't drop each other's chats. */
    private static void change(long user, Set<Long> picked, boolean lock) {
        boolean queued = Utils.runInOrderOnBackgroundThread(() -> {
            Set<Long> now = lockedChats(user);
            boolean saved = false;
            if (now != null) {
                Set<Long> next = new LinkedHashSet<>(now);
                if (lock) next.addAll(picked);
                else next.removeAll(picked);
                saved = lockChats(user, next);
            }
            boolean landed = saved;
            Utils.runOnMainThread(() -> {
                if (!landed) {
                    Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
                    return;
                }
                if (!lock) {
                    for (long dialog : picked) UNLOCKED.remove(user + ":" + dialog);
                }
                Utils.showToastShort(lock ? L10n.t("Locked with your Telegram passcode.") : L10n.t("Unlocked."));
            });
        });
        if (!queued) Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
    }

    private static Set<Long> picked(@Nullable List<?> selected) {
        Set<Long> picked = new LinkedHashSet<>();
        for (int i = 0; selected != null && i < selected.size(); i++) {
            Object chat = selected.get(i);
            if (chat instanceof Long && (Long) chat != 0) picked.add((Long) chat);
        }
        return picked;
    }

    /** Forgets every unlock and anything waiting. For tests. */
    static void forget() {
        UNLOCKED.clear();
        OPEN.clear();
        LOCK_ITEMS.clear();
        UNLOCK_ITEMS.clear();
        PAGERS.clear();
        DROPPED.clear();
        ended();
        front = new WeakReference<>(null);
        started = 0;
    }

    private static final class Stubs implements Telegram {
        @Override public Bundle arguments(Object chat) { return ChatLock.arguments(chat); }
        @Override public int account(Object chat) { return ChatLock.account(chat); }
        @Override public boolean present(Object chat) { return ChatLock.present(chat); }
        @Override public void close(Object chat) { ChatLock.close(chat); }
        @Override public boolean fingerprintOn() { return ChatLock.fingerprintOn(); }
        @Override public boolean slidingTopics(Object topics) { return ChatLock.slidingTopics(topics); }
        @Override public Object freshTopics(Object topics) { return ChatLock.freshTopics(topics); }
        @Override public long foundChat(Object message) { return ChatLock.foundChat(message); }
        @Override public int foundAccount(Object message) { return ChatLock.foundAccount(message); }
        @Override public Object foundEntry(Object entry) { return ChatLock.foundEntry(entry); }
        @Override public int pageCount(Object page) { return ChatLock.pageCount(page); }
        @Override public List<?> pageMessages(Object page) { return (List<?>) field(page, "messages"); }
        @Override public int pageNextRate(Object page) { return ((Number) field(page, "next_rate")).intValue(); }
        @Override public int rawId(Object message) { return ((Number) field(message, "id")).intValue(); }
        @Override public Object inputPeer(int account, long dialog) { return ChatLock.inputPeer(account, dialog); }
        @Override public int connectionsAccount(Object connections) { return Accounts.indexOf(connections); }
        @Override public void resend(Object connections, Object request, Object callback) { ChatLock.resend(connections, request, callback); }
        @Override public Class<?> callbackType() { return ChatLock.callbackType(); }

        /** TLRPC's own MessageObject.getDialogId(Message), on the fields the server filled in. */
        @Override
        public long rawChat(Object message) {
            long dialog = ((Number) field(message, "dialog_id")).longValue();
            if (dialog != 0) return dialog;
            Object peer = field(message, "peer_id");
            if (peer == null) return 0;
            long chat = ((Number) field(peer, "chat_id")).longValue();
            if (chat != 0) return -chat;
            long channel = ((Number) field(peer, "channel_id")).longValue();
            if (channel != 0) return -channel;
            Object from = field(message, "from_id");
            if (from == null || Boolean.TRUE.equals(field(message, "out"))) return ((Number) field(peer, "user_id")).longValue();
            return ((Number) field(from, "user_id")).longValue();
        }

        @Override
        public int requestLimit(Object request) {
            String name = request.getClass().getName();
            if (!PAGED_SEARCHES.contains(name)) return 0;
            if (name.endsWith("TL_messages_search")) {
                // One chat's search finds only that chat's messages, so there's nothing past a locked one to page to.
                Object peer = field(request, "peer");
                if (peer == null || !peer.getClass().getName().endsWith("TL_inputPeerEmpty")) return 0;
            }
            return ((Number) field(request, "limit")).intValue();
        }

        @Override
        public Offsets offsets(Object request) {
            boolean global = !request.getClass().getName().endsWith("TL_messages_search");
            return new Offsets(((Number) field(request, "offset_id")).intValue(),
                global ? ((Number) field(request, "offset_rate")).intValue() : 0, global ? field(request, "offset_peer") : null);
        }

        @Override
        public void setOffsets(Object request, Offsets offsets) {
            try {
                request.getClass().getField("offset_id").setInt(request, offsets.id);
                if (request.getClass().getName().endsWith("TL_messages_search")) return;
                request.getClass().getField("offset_rate").setInt(request, offsets.rate);
                if (offsets.peer != null) request.getClass().getField("offset_peer").set(request, offsets.peer);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(failure);
            }
        }

        @Override
        public void setPageCount(Object page, int count) {
            try {
                page.getClass().getField("count").setInt(page, count);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(failure);
            }
        }

        @Override
        public boolean wholeAnswer(Object page) {
            return page.getClass().getName().equals("org.telegram.tgnet.TLRPC$TL_messages_messages");
        }

        /** The request's class and every field but where it pages from, an object field by its class. */
        @Override
        public String searchKey(Object request) {
            Field[] fields = request.getClass().getFields();
            Arrays.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
            StringBuilder key = new StringBuilder(request.getClass().getName());
            try {
                for (Field field : fields) {
                    if (Modifier.isStatic(field.getModifiers()) || PAGING_FIELDS.contains(field.getName())) continue;
                    Object value = field.get(request);
                    key.append(';').append(field.getName()).append('=');
                    if (value == null || value instanceof Number || value instanceof Boolean || value instanceof CharSequence) key.append(value);
                    else key.append(value.getClass().getName());
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(failure);
            }
            return key.toString();
        }

        @Nullable
        private static Object field(Object owner, String name) {
            try {
                return owner.getClass().getField(name).get(owner);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(name, failure);
            }
        }
    }

    /** The requests whose pages the lock can go past: TLRPC keeps these names and their fields. */
    private static final Set<String> PAGED_SEARCHES = new HashSet<>(Arrays.asList(
        "org.telegram.tgnet.TLRPC$TL_messages_searchGlobal",
        "org.telegram.tgnet.TLRPC$TL_messages_search",
        "org.telegram.tgnet.TLRPC$TL_channels_searchPosts"));

    /** The fields of those requests that say where a page starts or how it goes out, left out of what a search searches for. */
    private static final Set<String> PAGING_FIELDS = new HashSet<>(Arrays.asList(
        "offset_id", "offset_rate", "offset_peer", "add_offset", "limit", "max_id", "min_id", "hash", "flags",
        "networkType", "disableFree", "forceTryIpV6"));

    // Stubs. The patch gives each one Telegram's code; until then they do nothing.

    /** {@code ((BaseFragment) chat).getArguments()}. */
    @Nullable
    public static Bundle arguments(Object chat) { return null; }

    /** {@code ((BaseFragment) chat).getCurrentAccount()}. */
    public static int account(Object chat) { return 0; }

    /** {@code LaunchActivity.getLastFragment().presentFragment((BaseFragment) chat)}, false with no screen to show it over. */
    public static boolean present(Object chat) { return false; }

    /** {@code ((BaseFragment) chat).removeSelfFromStack()}. */
    public static void close(Object chat) {}

    /** {@code SharedConfig.useFingerprintLock}. */
    public static boolean fingerprintOn() { return false; }

    /** {@code ((TopicsFragment) topics).parentDialogsActivity != null}: the chat list put it in its side panel. */
    public static boolean slidingTopics(Object topics) { return false; }

    /** {@code new TopicsFragment(((BaseFragment) topics).getArguments())}. */
    @Nullable
    public static Object freshTopics(Object topics) { return null; }

    /** {@code ((MessageObject) message).getDialogId()}. */
    public static long foundChat(Object message) { return 0; }

    /** {@code ((MessageObject) message).currentAccount}. */
    public static int foundAccount(Object message) { return 0; }

    /** {@code ((AudioEntry) entry).messageObject}, the attach menu's music search entry. */
    @Nullable
    public static Object foundEntry(Object entry) { return null; }

    /** {@code ((TLRPC.messages_Messages) page).count}. */
    public static int pageCount(Object page) { return 0; }

    /** {@code MessagesController.getInstance(account).getInputPeer(dialog)}. */
    @Nullable
    public static Object inputPeer(int account, long dialog) { return null; }

    /** {@code ((ConnectionsManager) connections).sendRequest((TLObject) request, (RequestDelegate) callback)}. */
    public static void resend(Object connections, Object request, Object callback) {}

    /** {@code RequestDelegate.class}. */
    @Nullable
    public static Class<?> callbackType() { return null; }
}
