package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Lock chosen chats (#372). Lock this chat in a chat's long-press menu puts that chat behind the phone's own lock: each
 * time the chat opens it stays blank until the fingerprint, face, PIN, pattern or password says yes, and a no goes back
 * out of it. The chat locks again when Messenger leaves the screen. Its message notifications go up as "Locked chat" and
 * "New message", without the text, the sender or the picture.
 *
 * It has no hooks of its own. The chat menu's row rides Hide chosen chats' menu hooks, the gate rides the chat fragment's
 * view handover Jump to uses (both of Messenger's chat routes show that fragment), and the notification rides Quiet
 * mode's call at the top of the message notification poster. The poster isn't told which chat a notification is for, so
 * the chat's name, kept when it was locked, picks it there, and a sweep right after re-posts any notification Messenger
 * tagged with a locked chat's key that the name missed.
 */
public final class ChatLock {
    static final String KEY = "chat_lock";
    /** "HU" and a 7, next to the other rows of ours in the chat menu. Export chat has the 6. */
    static final int ROW_ID = 0x48550007;
    static final String SAVED = "locked_chat_keys_";
    /** Marks a notification this already emptied, so the sweep leaves it alone. */
    static final String HIDDEN_MARK = "hush.chat_lock";
    static final String THREAD_KEY = "com.facebook.messaging.model.threadkey.ThreadKey";
    private static final String ROW_NAME = "hush_lock_chat";
    private static final String[] LOCK_ICONS = {"LOCK", "LOCK_CLOSED", "PADLOCK", "SHIELD", "EYE_CROSS"};
    private static final String[] UNLOCK_ICONS = {"LOCK_OPEN", "UNLOCK", "PADLOCK_OPEN", "EYE"};
    /** Any fingerprint or face, or the screen lock. Compile-time constants, so nothing here needs Android 11 to load. */
    static final int AUTHENTICATORS = android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK
        | android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL;
    private static final long SWEEP_MS = 500;
    private static final long RELOAD_MILLIS = 2000;
    /** Extras that can carry a message's words, its sender or a picture of them. */
    static final String[] TEXT_EXTRAS = {Notification.EXTRA_TEXT, Notification.EXTRA_BIG_TEXT, Notification.EXTRA_SUB_TEXT,
        Notification.EXTRA_INFO_TEXT, Notification.EXTRA_SUMMARY_TEXT, Notification.EXTRA_TEXT_LINES,
        Notification.EXTRA_MESSAGES, Notification.EXTRA_HISTORIC_MESSAGES, Notification.EXTRA_CONVERSATION_TITLE,
        Notification.EXTRA_TITLE_BIG, Notification.EXTRA_PICTURE, Notification.EXTRA_LARGE_ICON,
        Notification.EXTRA_LARGE_ICON_BIG, Notification.EXTRA_PEOPLE, Notification.EXTRA_PEOPLE_LIST, Notification.EXTRA_MESSAGING_PERSON,
        Notification.EXTRA_SELF_DISPLAY_NAME, Notification.EXTRA_TEMPLATE, Notification.EXTRA_IS_GROUP_CONVERSATION,
        "android.wearable.EXTENSIONS", "android.car.EXTENSIONS", "android.tv.EXTENSIONS"};

    /**
     * Asks the phone's own lock. [no] is the person saying no or the lock giving up; [later] is Android calling the prompt
     * off before anyone answered, like when Messenger wasn't in front yet (#437), so it's asked again. Tests swap it.
     */
    interface Asker {
        void ask(Context context, String title, Runnable yes, Runnable no, Runnable later);
    }

    static volatile Asker asker = ChatLock::askPhone;
    /** Whether the phone can ask at all: Android 11 or newer with a screen lock. Tests swap it. */
    static volatile Predicate<Context> canAsk = ChatLock::phoneCanAsk;

    /** Null until an account's locked chats are read: each chat's key and the name it had when it was locked. */
    private static LinkedHashMap<String, String> locked;
    private static String savedUnder;
    private static long noAccountUntil;
    private static final List<Gate> gates = new ArrayList<>();
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean watching, sweepPosted, loggedGate, loggedNotification;

    private ChatLock() {}

    static synchronized void resetForTests() {
        locked = null;
        savedUnder = null;
        noAccountUntil = 0;
        gates.clear();
        resumed = new WeakReference<>(null);
        watching = sweepPosted = loggedGate = loggedNotification = false;
        asker = ChatLock::askPhone;
        canAsk = ChatLock::phoneCanAsk;
    }

    /** A restored backup wrote the locked chats straight to the preferences, so the account's list is read again. */
    static synchronized void forget() {
        locked = null;
        savedUnder = null;
        noAccountUntil = 0;
    }

    // ---- The chat menu's row ----

    /** Lock this chat, or Unlock this chat for a locked one, in the chat menu Hide chosen chats fills. */
    static void menuRow(ChatHiding.Route target, Object summary, ArrayList<Object> rows) {
        try {
            if (!Settings.wouldUse(KEY)) return;
            boolean isLocked;
            synchronized (ChatLock.class) {
                isLocked = asked().containsKey(target.key(summary));
            }
            Object row = target.row(ROW_ID, ROW_NAME, text(isLocked ? "chat_lock_unlock" : "chat_lock_lock"),
                isLocked ? UNLOCK_ICONS : LOCK_ICONS);
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add Lock this chat", error);
        }
    }

    /** The row's tap. Locking needs a phone that can ask; unlocking asks first, so a borrowed phone can't. */
    static void menuTapped(ChatHiding.Route target, Object menu) throws ReflectiveOperationException {
        if (target == null || !target.menu.isInstance(menu) || !Settings.enabled(KEY)) return;
        Object summary = target.menuSummary.get(menu);
        if (!target.summary.isInstance(summary)) return;
        String key = target.key(summary);
        Context context = Settings.appContext;
        if (context == null) return;
        watch(context);
        boolean isLocked;
        String user;
        synchronized (ChatLock.class) {
            isLocked = asked().containsKey(key);
            user = savedUnder;
        }
        if (user == null) {
            toast("chat_lock_failed");
            return;
        }
        if (isLocked) {
            asker.ask(askFrom(context), text("chat_lock_prompt"), () -> {
                synchronized (ChatLock.class) {
                    if (asked().remove(key) != null) save();
                }
                toast("chat_lock_unlocked");
            }, null, null);
            return;
        }
        if (!canAsk.test(context)) {
            toast("chat_lock_no_screen_lock");
            return;
        }
        String name = target.name(summary, user);
        synchronized (ChatLock.class) {
            asked().put(key, name);
            save();
        }
        toast("chat_lock_locked");
    }

    // ---- The gate on the chat ----

    /**
     * The chat fragment's view handover, first thing. A locked chat's view goes blank before Messenger draws it, and the
     * phone's lock is asked once the chat is on screen.
     */
    public static void chatShown(Object fragment, View view) {
        if (fragment == null || view == null) return;
        try {
            if (!Settings.wouldUse(KEY)) return;
            String key;
            synchronized (ChatLock.class) {
                if (saved().isEmpty()) return;
                key = keyOf(fragment);
                if (key == null || !saved().containsKey(key)) return;
            }
            Settings.enabled(KEY);
            // A view Messenger hands over again keeps one gate, the new one.
            Gate before = null;
            synchronized (ChatLock.class) {
                for (Gate gate : gates) if (gate.chat.get() == view) before = gate;
            }
            if (before != null) before.drop(view);
            new Gate(view, fragment, key).start();
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't lock the chat", error);
        }
    }

    /** The chat a chat fragment shows: a ThreadKey it holds, else one in a Bundle it holds (its arguments). */
    static String keyOf(Object fragment) throws IllegalAccessException {
        Object key = StrangerSend.held(fragment, THREAD_KEY);
        if (key != null) return String.valueOf(key);
        for (Field field : StrangerSend.fields(fragment.getClass())) {
            if (field.getType() != Bundle.class) continue;
            String found = keyIn((Bundle) field.get(fragment), fragment.getClass().getClassLoader(), 2);
            if (found != null) return found;
        }
        return null;
    }

    private static String keyIn(Bundle bundle, ClassLoader loader, int depth) {
        if (bundle == null || depth <= 0) return null;
        try {
            bundle.setClassLoader(loader);
            for (String name : new ArrayList<>(bundle.keySet())) {
                Object value;
                try {
                    value = bundle.get(name);
                } catch (RuntimeException unreadable) {
                    continue;
                }
                if (value == null) continue;
                if (THREAD_KEY.equals(value.getClass().getName())) return String.valueOf(value);
                if (value instanceof Bundle) {
                    String inner = keyIn((Bundle) value, loader, depth - 1);
                    if (inner != null) return inner;
                }
            }
        } catch (RuntimeException unreadable) {
            return null;
        }
        return null;
    }

    /**
     * One locked chat's view. Only touched on the main thread. It stays with the view while it comes and goes, since
     * Messenger can put the same chat view back without handing it over again, which left it blank with nothing asked
     * (#437).
     */
    static final class Gate implements View.OnAttachStateChangeListener, ViewTreeObserver.OnDrawListener,
            ViewTreeObserver.OnWindowFocusChangeListener {
        final WeakReference<View> chat;
        final WeakReference<Object> fragment;
        final String key;
        boolean open;
        boolean asking;
        /** Said no, or the phone can't ask: nothing more is asked until the chat closes or comes back. */
        boolean declined;
        /** Messenger hid the chat for another screen, which counts as closing it. */
        boolean away;

        Gate(View view, Object fragment, String key) {
            chat = new WeakReference<>(view);
            this.fragment = new WeakReference<>(fragment);
            this.key = key;
        }

        void start() {
            View view = chat.get();
            if (view == null) return;
            view.setVisibility(View.INVISIBLE);
            synchronized (ChatLock.class) {
                gates.add(this);
            }
            watch(view.getContext());
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (!stillLocked()) {
                drop(view);
                view.setVisibility(View.VISIBLE);
                return;
            }
            open = false;
            declined = false;
            away = false;
            view.setVisibility(View.INVISIBLE);
            ViewTreeObserver tree = view.getViewTreeObserver();
            tree.addOnDrawListener(this);
            tree.addOnWindowFocusChangeListener(this);
            askWhenInFront(view);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            // The chat closed. It locks, and asks again if the same view comes back.
            open = false;
            declined = false;
            ViewTreeObserver tree = view.getViewTreeObserver();
            tree.removeOnDrawListener(this);
            tree.removeOnWindowFocusChangeListener(this);
        }

        /** Messenger's window in front again, after the prompt, another app or the screen going off. */
        @Override public void onWindowFocusChanged(boolean focused) {
            View view = chat.get();
            if (focused && view != null) askWhenInFront(view);
        }

        /**
         * Asks once Messenger's window has focus. Android refuses a prompt from an app that isn't in front yet, and asking
         * as the screen started got that refusal on a reopen from the launcher, which read as a no and backed out of
         * Messenger every time (#437).
         */
        void askWhenInFront(View view) {
            if (open || asking || declined || view.getVisibility() == View.GONE || !view.hasWindowFocus()) return;
            view.post(this::ask);
        }

        /** Whether the chat on this view is still a locked one, with the switch on. */
        boolean stillLocked() {
            String now = key;
            Object owner = fragment.get();
            if (owner != null) {
                try {
                    String read = keyOf(owner);
                    if (read != null) now = read;
                } catch (IllegalAccessException | RuntimeException unreadable) {
                    // The key it had when it was handed over.
                }
            }
            if (!Settings.wouldUse(KEY)) return false;
            synchronized (ChatLock.class) {
                return saved().containsKey(now);
            }
        }

        /** Lets go of the view for good. */
        void drop(View view) {
            view.removeOnAttachStateChangeListener(this);
            ViewTreeObserver tree = view.getViewTreeObserver();
            tree.removeOnDrawListener(this);
            tree.removeOnWindowFocusChangeListener(this);
            synchronized (ChatLock.class) {
                gates.remove(this);
            }
        }

        /**
         * Messenger setting its view visible again while locked doesn't show the chat for more than that frame. Messenger
         * 591 hides a chat it backs out of and shows the same view when that chat opens again, with no detach in between,
         * so a hidden chat locks and asks again when it's shown. That reopen stayed blank with nothing asked (#437).
         */
        @Override public void onDraw() {
            View view = chat.get();
            if (view == null) return;
            if (view.getVisibility() == View.GONE) {
                if (!away) {
                    away = true;
                    open = false;
                    declined = false;
                }
                return;
            }
            if (!open && view.getVisibility() == View.VISIBLE) view.post(() -> {
                if (open || view.getVisibility() != View.VISIBLE) return;
                if (away) {
                    away = false;
                    cameBack(view);
                    return;
                }
                view.setVisibility(View.INVISIBLE);
            });
        }

        /** Shown again after Messenger hid it: a chat still locked blanks and asks, one unlocked since lets go. */
        private void cameBack(View view) {
            if (!stillLocked()) {
                drop(view);
                return;
            }
            view.setVisibility(View.INVISIBLE);
            askWhenInFront(view);
        }

        void ask() {
            View view = chat.get();
            if (view == null || asking || open || declined || view.getVisibility() == View.GONE || !view.isAttachedToWindow()
                    || !view.hasWindowFocus()) return;
            Context context = view.getContext();
            if (!canAsk.test(context)) {
                declined = true;
                toast("chat_lock_no_screen_lock");
                leave(view);
                return;
            }
            asking = true;
            if (!loggedGate) {
                loggedGate = true;
                android.util.Log.i("HushMessenger", "chat_lock: a locked chat asked for the phone's lock before it showed");
            }
            asker.ask(context, text("chat_lock_prompt"), () -> {
                asking = false;
                open = true;
                View shown = chat.get();
                if (shown != null) shown.setVisibility(View.VISIBLE);
            }, () -> {
                asking = false;
                declined = true;
                View closing = chat.get();
                if (closing != null) leave(closing);
            }, () -> {
                // Called off before anyone answered: the chat stays blank and asks when the window has focus again.
                asking = false;
            });
        }

        /** Messenger left the screen: the chat locks again and asks when it's back. */
        void relock() {
            if (!open) return;
            open = false;
            View view = chat.get();
            if (view != null) view.setVisibility(View.INVISIBLE);
        }

        Activity activity() {
            View view = chat.get();
            return view == null ? null : activityOf(view.getContext());
        }
    }

    /** Back out of a chat whose lock said no, the way the back button would. */
    static void leave(View view) {
        Activity activity = activityOf(view.getContext());
        if (activity != null && !activity.isFinishing()) activity.onBackPressed();
    }

    static Activity activityOf(Context context) {
        for (Context at = context; at != null; at = at instanceof ContextWrapper ? ((ContextWrapper) at).getBaseContext() : null) {
            if (at instanceof Activity) return (Activity) at;
            if (!(at instanceof ContextWrapper)) break;
        }
        return null;
    }

    /**
     * Watches Messenger's screens once, so a chat locks again when its screen stops. It asks again once its window has
     * focus, which the gate itself listens for.
     */
    private static void watch(Context context) {
        synchronized (ChatLock.class) {
            if (watching) return;
            watching = true;
        }
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityStopped(Activity activity) {
                for (Gate gate : gatesOf(activity)) gate.relock();
            }

            @Override public void onActivityStarted(Activity activity) { }

            @Override public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    private static List<Gate> gatesOf(Activity activity) {
        List<Gate> found = new ArrayList<>();
        synchronized (ChatLock.class) {
            for (Iterator<Gate> it = gates.iterator(); it.hasNext(); ) {
                Gate gate = it.next();
                if (gate.chat.get() == null) it.remove();
                else if (gate.activity() == activity) found.add(gate);
            }
        }
        return found;
    }

    private static Context askFrom(Context fallback) {
        Activity activity = resumed.get();
        return activity != null && !activity.isFinishing() ? activity : fallback;
    }

    // Lint reads the extension's own manifest; Messenger's holds USE_BIOMETRIC, an install-time permission.
    @android.annotation.SuppressLint("MissingPermission")
    static boolean phoneCanAsk(Context context) {
        if (Build.VERSION.SDK_INT < 30 || context == null) return false;
        try {
            android.hardware.biometrics.BiometricManager manager = context.getSystemService(android.hardware.biometrics.BiometricManager.class);
            return manager != null && manager.canAuthenticate(AUTHENTICATORS) == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS;
        } catch (RuntimeException error) {
            return false;
        }
    }

    /** The phone's own prompt: fingerprint or face, or the screen lock's PIN, pattern or password. */
    // Lint reads the extension's own manifest; Messenger's holds USE_BIOMETRIC, an install-time permission.
    @android.annotation.SuppressLint("MissingPermission")
    @TargetApi(30)
    static void askPhone(Context context, String title, Runnable yes, Runnable no, Runnable later) {
        try {
            android.hardware.biometrics.BiometricPrompt prompt = new android.hardware.biometrics.BiometricPrompt.Builder(context)
                .setTitle(title)
                .setAllowedAuthenticators(AUTHENTICATORS)
                .setConfirmationRequired(false)
                .build();
            prompt.authenticate(new CancellationSignal(), context.getMainExecutor(), new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                    yes.run();
                }

                @Override public void onAuthenticationError(int code, CharSequence why) {
                    // Android calling it off isn't an answer, so the chat asks again (#437).
                    if (code == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_CANCELED) {
                        if (later != null) later.run();
                        return;
                    }
                    // A cancel says nothing. Anything else, like too many tries, gets the phone's own words.
                    if (code != android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                            && why != null && why.length() > 0) {
                        Toast.makeText(context, why, Toast.LENGTH_SHORT).show();
                    }
                    if (no != null) no.run();
                }
            });
        } catch (RuntimeException error) {
            android.util.Log.w("HushMessenger", "chat_lock: the phone's lock prompt didn't open: " + error.getClass().getSimpleName());
            toast("chat_lock_prompt_failed");
            if (no != null) no.run();
        }
    }

    // ---- Notifications ----

    /**
     * A message notification on its way up, from Quiet mode's call. One for a locked chat comes back as a copy without
     * its words, sender or picture. Every other one comes back as it was.
     */
    static Notification notification(Notification notification) {
        if (notification == null) return null;
        try {
            if (!Settings.wouldUse(KEY)) return notification;
            Context context = Settings.appContext;
            Map<String, String> names;
            synchronized (ChatLock.class) {
                if (saved().isEmpty()) return notification;
                names = new LinkedHashMap<>(saved());
            }
            if (context == null) return notification;
            sweepSoon(context);
            if (!forLocked(notification, names)) return notification;
            Settings.enabled(KEY);
            return emptied(context, notification);
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't hide a locked chat's notification", error);
            return notification;
        }
    }

    /** Whether a notification belongs to one of [names]' chats: its shortcut is the chat's key, or it's titled with the chat's name. */
    static boolean forLocked(Notification notification, Map<String, String> names) {
        String shortcut = Build.VERSION.SDK_INT >= 26 ? notification.getShortcutId() : null;
        if (shortcut != null && names.containsKey(shortcut)) return true;
        Bundle extras = notification.extras;
        if (extras == null) return false;
        List<String> said = new ArrayList<>();
        CharSequence group = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
        if (group != null) said.add(group.toString());
        else {
            CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
            if (title != null) said.add(title.toString());
            String sender = QuietMode.senderName(notification);
            if (sender != null) said.add(sender);
        }
        for (String name : names.values()) {
            String chat = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
            if (chat.isEmpty()) continue;
            for (String text : said) if (chat.equals(text.trim().toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }

    /** A copy titled Locked chat that says New message, with nothing else from the chat in it. */
    static Notification emptied(Context context, Notification notification) {
        Notification.Builder builder = Notification.Builder.recoverBuilder(context, notification.clone())
            .setStyle(null)
            .setContentTitle(text("chat_lock_notification_title"))
            .setContentText(text("chat_lock_notification_text"))
            .setSubText(null)
            .setTicker(null)
            .setLargeIcon((Icon) null)
            .setNumber(0);
        if (Build.VERSION.SDK_INT >= 29) builder.setBubbleMetadata(null).setAllowSystemGeneratedContextualActions(false);
        Notification out = builder.build();
        for (String extra : TEXT_EXTRAS) out.extras.remove(extra);
        out.extras.putCharSequence(Notification.EXTRA_TITLE, text("chat_lock_notification_title"));
        out.extras.putCharSequence(Notification.EXTRA_TEXT, text("chat_lock_notification_text"));
        out.extras.putBoolean(HIDDEN_MARK, true);
        out.tickerText = null;
        out.publicVersion = null;
        if (!loggedNotification) {
            loggedNotification = true;
            android.util.Log.i("HushMessenger", "chat_lock: a locked chat's notification went up without its text");
        }
        return out;
    }

    private static void sweepSoon(Context context) {
        synchronized (ChatLock.class) {
            if (sweepPosted) return;
            sweepPosted = true;
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            synchronized (ChatLock.class) {
                sweepPosted = false;
            }
            sweep(context);
        }, SWEEP_MS);
    }

    /** Re-posts, emptied and silent, any notification up for a locked chat that still shows its words. */
    // Lint reads the extension's own manifest; this only re-posts notifications Messenger already showed, so the grant is there.
    @android.annotation.SuppressLint("NotificationPermission")
    static void sweep(Context context) {
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            Map<String, String> names;
            synchronized (ChatLock.class) {
                names = new LinkedHashMap<>(saved());
            }
            if (names.isEmpty()) return;
            for (StatusBarNotification shown : manager.getActiveNotifications()) {
                Notification posted = shown.getNotification();
                if (shown.getTag() == null || !names.containsKey(shown.getTag())) continue;
                if (posted.extras != null && posted.extras.getBoolean(HIDDEN_MARK)) continue;
                Notification quiet = emptied(context, posted);
                quiet.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                manager.notify(shown.getTag(), shown.getId(), quiet);
            }
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Couldn't check notifications for locked chats", error);
        }
    }

    // ---- This account's locked chats ----

    /** The locked chats for a menu or a tap. Someone acting on a chat asks for the account at once. */
    private static Map<String, String> asked() {
        noAccountUntil = 0;
        return saved();
    }

    /** This account's locked chats. Empty, and not kept, until the account can be told, asked at most every RELOAD_MILLIS. */
    private static Map<String, String> saved() {
        if (locked != null) return locked;
        long now = android.os.SystemClock.uptimeMillis();
        if (now < noAccountUntil) return new LinkedHashMap<>();
        Context context = Settings.appContext;
        String user = context == null ? null : LocalSearchStore.currentUser(context.getDatabasePath(KEY).getParentFile());
        if (user == null || Settings.preferences == null) {
            noAccountUntil = now + RELOAD_MILLIS;
            return new LinkedHashMap<>();
        }
        LinkedHashMap<String, String> read = new LinkedHashMap<>();
        for (String line : Settings.preferences.getString(SAVED + user, "").split("\n")) {
            int tab = line.indexOf('\t');
            if (tab > 0) read.put(line.substring(0, tab), line.substring(tab + 1));
            else if (!line.isEmpty()) read.put(line, "");
        }
        savedUnder = user;
        locked = read;
        return read;
    }

    private static void save() {
        if (savedUnder == null) return;
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String> chat : locked.entrySet()) lines.add(chat.getKey() + "\t" + chat.getValue());
        Settings.preferences.edit().putString(SAVED + savedUnder, String.join("\n", lines)).apply();
    }

    private static String text(String key) {
        Context context = Settings.appContext;
        return context == null ? SettingsText.ENGLISH.get(key) : new SettingsText(context).get(key);
    }

    private static void toast(String key) {
        Context context = Settings.appContext;
        if (context == null) return;
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, text(key), Toast.LENGTH_SHORT).show());
    }
}
