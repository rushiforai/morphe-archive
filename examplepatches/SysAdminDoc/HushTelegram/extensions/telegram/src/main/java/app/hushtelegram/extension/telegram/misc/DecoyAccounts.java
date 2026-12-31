/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;

/**
 * Decoy accounts (#136): with this on, the duress passcode opens Telegram instead of logging out,
 * on the accounts picked to keep showing. The others stay signed in and keep syncing. They're left
 * out of Telegram's account lists, their notifications wait and calls to them don't ring until
 * Telegram's own passcode is typed.
 *
 * <p><b>State first.</b> What changes is one commit to the duress passcode's own file, and only then
 * does anything move on screen. A process killed right after it starts again in the same mode, and
 * {@link #settle} finishes what was left: the open account, and the settings page. No account is
 * signed out or changed, and Telegram loads unread messages again at every start, so a held
 * notification is never the only copy of anything.
 *
 * <p><b>Nothing to tell the two apart.</b> While the accounts are hidden, the duress passcode, its
 * action and the picks are put away with that same commit, and the settings go back to their
 * defaults, so the settings page, a backup and the diagnostic report read as if none of this had
 * been set up. Both passcodes hash once and answer on the same beat ({@link #ANSWER_AFTER_MS}),
 * after the account has been switched, so the lock opens on the finished screen either way. Nothing
 * is counted or logged for the decoy.
 */
public final class DecoyAccounts {
    private DecoyAccounts() {}

    /** How long after the last digit either passcode opens the lock. Longer than switching accounts takes. */
    static final long ANSWER_AFTER_MS = 500;

    // In the duress passcode's file, which no backup or report reads.
    /** The user ids that keep showing. */
    static final String PICKS = "decoy_picks";
    /** Set while the other accounts are hidden, with their user ids. */
    static final String ON = "decoy_on";
    static final String HIDDEN = "decoy_hidden";
    /** Telegram's passcode as it was then: its own salted hash, which still opens after a change. */
    static final String TELEGRAM_HASH = "decoy_telegram_hash";
    static final String TELEGRAM_SALT = "decoy_telegram_salt";
    /** The duress passcode and what was picked with it, put away while the accounts are hidden. */
    static final String KEPT = "decoy_kept_";
    static final String KEPT_ACTION = KEPT + "action";
    /** The settings still have to follow the commit: back to their defaults, or back to what they were. */
    static final String CLEAR_SETTINGS = "decoy_clear_settings";
    static final String RETURN_SETTINGS = "decoy_return_settings";

    /** What a report may say went wrong here. It must fit a phone where none of this is set up. */
    private static final String STEP = "app passcode";

    /** What this needs from Telegram, besides the accounts {@link HiddenAccounts#telegram} reads. */
    interface Telegram {
        String passcodeHash() throws Exception;

        byte[] passcodeSalt() throws Exception;

        /** Shows [slot] on its chat list, even when it's the open account; false with no main screen to do it. */
        boolean open(int slot) throws Exception;

        /** Takes [slot]'s message notifications down. Telegram keeps the messages themselves. */
        void takeDown(int slot) throws Exception;

        /** Posts what [slot] has waiting, the way a new message would, without a sound. */
        void post(int slot) throws Exception;

        /** Counts the number on the app's icon again. */
        void countBadge() throws Exception;
    }

    /** The time, and the wait that keeps the two passcodes on the same beat. */
    interface Clock {
        long now();

        void sleep(long millis);
    }

    static Function<Context, SharedPreferences> store = context -> context.getSharedPreferences(DuressWipe.PREFS, Context.MODE_PRIVATE);
    static Telegram telegram = new Reflected();
    static Clock clock = new Clock() {
        @Override public long now() { return SystemClock.uptimeMillis(); }

        @Override public void sleep(long millis) { SystemClock.sleep(millis); }
    };

    /** When the check running on this thread began. */
    private static final ThreadLocal<Long> BEGAN = new ThreadLocal<>();

    /** The hidden accounts' user ids, or null while none are hidden. Read once, then kept with each commit. */
    private static volatile Set<Long> hidden;
    private static volatile boolean read;
    /** Set with a commit until the main screen has been built again: its lists are from before it. */
    private static volatile boolean stale;
    /** The slots whose notifications this process has taken down since they were hidden. */
    private static final Set<Integer> TAKEN_DOWN = ConcurrentHashMap.newKeySet();

    // ---- What's hidden --------------------------------------------------------------------------

    /** Whether this build can hide accounts: its own hooks, the account lists' and the passcode's. */
    public static boolean installed() {
        return PatchFamily.Capability.DECOY_ACCOUNTS.installed() && PatchFamily.Capability.HIDDEN_ACCOUNTS.installed()
                && PatchFamily.Capability.DURESS_WIPE.installed();
    }

    private static SharedPreferences prefs() {
        return store.apply(Utils.getContext());
    }

    /** Whether accounts are hidden now. The switch and Pause don't matter to it: only Telegram's passcode ends it. */
    static boolean on() {
        return hiddenNow() != null;
    }

    private static Set<Long> hiddenNow() {
        if (read) return hidden;
        synchronized (DecoyAccounts.class) {
            if (read || Utils.getContext() == null) return hidden;
            SharedPreferences prefs = prefs();
            hidden = prefs.getBoolean(ON, false) ? ids(prefs.getStringSet(HIDDEN, null)) : null;
            read = true;
            return hidden;
        }
    }

    /** Whether the account [user] signed in as is hidden now. */
    static boolean hides(long user) {
        Set<Long> now = hiddenNow();
        return now != null && user != 0 && now.contains(user);
    }

    /** Whether the account in [slot] is hidden now. */
    static boolean hidesSlot(int slot) {
        return on() && slot >= 0 && hides(HiddenAccounts.telegram.userId(slot));
    }

    /**
     * Stands in for {@code UserConfig.isClientActivated()} where Telegram counts its accounts, checks
     * one before it opens it, picks the next one after a log-out, adds up the badge or lists them for
     * a share: a hidden account says it isn't signed in.
     */
    public static boolean activated(Object config) {
        boolean real = HiddenAccounts.telegram.activated(config);
        try {
            return real && !(on() && hides(HiddenAccounts.telegram.userOf(config)));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
            return real;
        }
    }

    /**
     * Stands in for {@code UserConfig.getCurrentUser()} where Telegram's account picker asks it only
     * for a yes or no: a hidden account has none.
     */
    public static Object listed(Object config) {
        try {
            if (on() && hides(HiddenAccounts.telegram.userOf(config))) return null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
        }
        return currentUser(config);
    }

    /**
     * Injected at the start of {@code NotificationsController.showOrUpdateNotification}: true keeps a
     * hidden account's notification back. The messages stay on Telegram's list of what to show. The
     * first one a process holds takes down what the account had posted too, which is what's left when
     * the last process was killed between the commit and that.
     */
    public static boolean held(Object controller) {
        try {
            if (!on()) return false;
            int slot = Accounts.indexOf(controller);
            if (!hidesSlot(slot)) return false;
            takeDown(slot);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
            return false;
        }
    }

    /**
     * Injected where Telegram asks whether a call that just came in is a new one: no for a hidden
     * account, so it doesn't ring and ends as a missed call in its chat.
     */
    public static int rings(Object call, int isNew) {
        try {
            return isNew != 0 && on() && hides(calleeOf(call)) ? 0 : isNew;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
            return isNew;
        }
    }

    // ---- The two passcodes ----------------------------------------------------------------------

    /** Called with each passcode as it's typed, before Telegram looks at it. */
    static void began() {
        BEGAN.set(clock.now());
    }

    /**
     * Whether the duress passcode opens the accounts picked here rather than logging out. A build
     * that lost these hooks doesn't change the answer: the passcode looks wrong there, and never
     * logs out or deletes anything its owner picked this instead of.
     */
    static boolean ready() {
        return Utils.settingsReady() && Settings.DECOY_ACCOUNTS.get() && Settings.DURESS_WIPE.get() && DuressWipe.isSet();
    }

    /**
     * Telegram's answer to [typed] once this has had its say: yes or no, or null when the check is
     * none of its business and goes on as if this weren't here.
     */
    static Boolean answer(boolean telegramSaid, String typed) throws Exception {
        Long began = BEGAN.get();
        BEGAN.remove();
        if (on()) {
            // Hashed first and whatever Telegram said, so every answer below costs the same.
            boolean decoy = opens(typed);
            boolean owner = owner(telegramSaid, typed);
            if (!owner && !decoy && !telegramSaid) {
                // Somebody set up a duress passcode of their own meanwhile. Only the logging out works for it.
                return Settings.DECOY_ACCOUNTS.get() ? false : null;
            }
            if (owner) release();
            else onMain(DecoyAccounts::settle);
        } else {
            if (!ready()) return null;
            boolean decoy = DuressWipe.matches(prefs(), "", typed);
            if (!telegramSaid && !(decoy && begin())) return false;
        }
        // Telegram's own passcode still calls off a deletion the duress passcode armed earlier.
        if (telegramSaid) DuressWipe.disarm();
        if (began != null) {
            long left = began + ANSWER_AFTER_MS - clock.now();
            if (left > 0) clock.sleep(left);
        }
        return true;
    }

    /**
     * Whether [typed] is the duress passcode the accounts are hidden behind. It opens for as long as
     * Telegram's passcode is the one from then: to whoever only knows this one it is Telegram's, and
     * one they changed has to stop working.
     */
    static boolean opens(String typed) throws Exception {
        if (!on() || !DuressWipe.matches(prefs(), KEPT, typed)) return false;
        String then = prefs().getString(TELEGRAM_HASH, "");
        return then.isEmpty() || then.equals(telegram.passcodeHash());
    }

    /**
     * Whether [typed] is the passcode Telegram had when the accounts were hidden. It still counts
     * after somebody changed or turned off Telegram's passcode in between, and the new one doesn't.
     */
    private static boolean owner(boolean telegramSaid, String typed) throws Exception {
        SharedPreferences prefs = prefs();
        String hash = prefs.getString(TELEGRAM_HASH, "");
        if (hash.isEmpty()) return telegramSaid;
        byte[] salt = DuressWipe.unhex(prefs.getString(TELEGRAM_SALT, ""));
        boolean same = MessageDigest.isEqual(telegramHash(typed, salt).getBytes(StandardCharsets.UTF_8),
                hash.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
        return same || (telegramSaid && hash.equals(telegram.passcodeHash()));
    }

    /** Telegram's hash of a passcode: SHA-256 with its salt on both sides, or MD5 from before it had one. */
    static String telegramHash(String typed, byte[] salt) throws Exception {
        byte[] text = typed.getBytes(StandardCharsets.UTF_8);
        MessageDigest digest = MessageDigest.getInstance(salt.length == 0 ? "MD5" : "SHA-256");
        digest.update(salt);
        digest.update(text);
        digest.update(salt);
        return DuressWipe.hex(digest.digest());
    }

    /**
     * The duress passcode was typed. Hides every signed-in account that wasn't picked.
     *
     * @return false, with nothing changed, when no picked account is signed in or it can't be saved
     */
    private static boolean begin() {
        if (!installed()) return false;
        SharedPreferences prefs = prefs();
        Set<Long> picks = ids(prefs.getStringSet(PICKS, null));
        Set<Long> hide = new LinkedHashSet<>();
        boolean one = false;
        for (HiddenAccounts.Account account : signedIn()) {
            if (picks.contains(account.user)) one = true;
            else hide.add(account.user);
        }
        if (!one) return false;
        // Without these the passcode Telegram has when it's typed still ends it, so a failed read stops nothing.
        String[] passcode = {"", ""};
        step(() -> {
            byte[] salt = telegram.passcodeSalt();
            String hash = telegram.passcodeHash();
            passcode[0] = hash == null ? "" : hash;
            passcode[1] = DuressWipe.hex(salt == null ? new byte[0] : salt);
        });
        String action = Settings.DURESS_ACTION.savedValue();
        if (!commit(prefs, edit -> {
            edit.putBoolean(ON, true).putStringSet(HIDDEN, text(hide)).putBoolean(CLEAR_SETTINGS, true)
                    .remove(RETURN_SETTINGS)
                    .putString(TELEGRAM_HASH, passcode[0]).putString(TELEGRAM_SALT, passcode[1])
                    .putString(KEPT_ACTION, action).remove(DuressWipe.ARMED);
            move(prefs, edit, "", KEPT);
        })) return false;
        hidden = Collections.unmodifiableSet(hide);
        read = true;
        stale = true;
        TAKEN_DOWN.clear();
        onMain(() -> {
            settle();
            for (int slot : slotsOf(hide)) takeDown(slot);
            step(telegram::countBadge);
        });
        return true;
    }

    /** Telegram's own passcode was typed. Everything shows again, and what was put away comes back. */
    private static void release() {
        SharedPreferences prefs = prefs();
        Set<Long> held = hiddenNow();
        if (!commit(prefs, edit -> {
            edit.remove(ON).remove(HIDDEN).remove(TELEGRAM_HASH).remove(TELEGRAM_SALT).remove(CLEAR_SETTINGS)
                    .putBoolean(RETURN_SETTINGS, true);
            move(prefs, edit, KEPT, "");
        })) return;
        hidden = null;
        stale = true;
        onMain(() -> {
            settle();
            for (int slot : slotsOf(held)) step(() -> telegram.post(slot));
            step(telegram::countBadge);
        });
    }

    /** Moves the duress passcode and the picks from under one prefix to under the other. */
    private static void move(SharedPreferences prefs, SharedPreferences.Editor edit, String from, String to) {
        for (String key : new String[]{DuressWipe.SALT, DuressWipe.HASH}) {
            String saved = prefs.getString(from + key, null);
            if (saved == null) edit.remove(to + key);
            else edit.putString(to + key, saved);
            edit.remove(from + key);
        }
        edit.putInt(to + DuressWipe.ROUNDS, prefs.getInt(from + DuressWipe.ROUNDS, DuressWipe.OLD_ROUNDS))
                .remove(from + DuressWipe.ROUNDS);
        // A hash bound to the Keystore's key only checks bound, so the mark goes with it.
        edit.putBoolean(to + DuressWipe.BOUND, prefs.getBoolean(from + DuressWipe.BOUND, false))
                .remove(from + DuressWipe.BOUND);
        edit.putStringSet(to + PICKS, new HashSet<>(prefs.getStringSet(from + PICKS, Collections.emptySet())))
                .remove(from + PICKS);
    }

    // ---- After the commit -----------------------------------------------------------------------

    /** Finishes the settings' side of a change the last process was killed in the middle of. */
    public static void onTelegramStart() {
        step(DecoyAccounts::followSettings);
    }

    /**
     * Called as each Telegram screen comes to the front. A main screen that opens on a hidden
     * account moves to a picked one before it's drawn, which is what a process killed between the
     * commit and the switch comes back to.
     */
    public static void onScreenShown(Activity screen) {
        try {
            if (!(on() || stale) || !SettingsEntry.isMainScreen(screen)) return;
            new Handler(Looper.getMainLooper()).postAtFrontOfQueue(DecoyAccounts::settle);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
        }
    }

    /** Brings the settings and the open account in line with what's saved. Main thread. */
    static void settle() {
        step(DecoyAccounts::followSettings);
        step(() -> {
            boolean afresh = stale;
            int selected = HiddenAccounts.telegram.selectedAccount();
            long user = HiddenAccounts.telegram.userId(selected);
            boolean stays = user != 0 && !hides(user);
            if (stays && !afresh) return;
            if (afresh) SettingsEntry.close();
            // Nobody signed in shows Telegram's own log-in screen, so that's left alone.
            for (HiddenAccounts.Account account : signedIn()) {
                if (hides(account.user) || (stays && account.slot != selected)) continue;
                // With no main screen in front this waits for the next one: onScreenShown runs it again.
                if (telegram.open(account.slot)) stale = false;
                return;
            }
        });
    }

    /** The settings follow the commit, in one write of their own, and are only then ticked off. */
    private static void followSettings() throws Exception {
        SharedPreferences prefs = prefs();
        boolean clear = prefs.getBoolean(CLEAR_SETTINGS, false);
        if (!clear && !prefs.getBoolean(RETURN_SETTINGS, false)) return;
        if (!Utils.settingsReady()) return;
        Map<Setting<?>, Object> values = new HashMap<>();
        values.put(Settings.DURESS_WIPE, !clear);
        values.put(Settings.DECOY_ACCOUNTS, !clear);
        values.put(Settings.DURESS_ACTION, clear ? DuressWipe.LOG_OUT_ALL : prefs.getString(KEPT_ACTION, DuressWipe.LOG_OUT_ALL));
        Setting.saveAll(values);
        SharedPreferences.Editor followed = prefs.edit().remove(CLEAR_SETTINGS).remove(RETURN_SETTINGS);
        if (!clear) followed.remove(KEPT_ACTION);
        followed.commit();
    }

    // ---- Picking the accounts -------------------------------------------------------------------

    /** The user ids picked to keep showing. */
    public static Set<Long> picks() {
        return Utils.getContext() == null ? Collections.emptySet() : ids(prefs().getStringSet(PICKS, null));
    }

    /** Saves [users] as the accounts that keep showing. It's written before this returns, so call it off the main thread. */
    public static boolean pick(Set<Long> users) {
        if (Utils.getContext() == null) return false;
        return commit(prefs(), edit -> edit.putStringSet(PICKS, text(users)));
    }

    /** Whether one of the picked accounts is among [all]. */
    public static boolean anyPicked(List<HiddenAccounts.Account> all) {
        Set<Long> picks = picks();
        if (all != null) for (HiddenAccounts.Account account : all) if (picks.contains(account.user)) return true;
        return false;
    }

    /** What the row says: the picked accounts signed in now, or what happens until there's one. */
    public static String summary(List<HiddenAccounts.Account> all) {
        Set<Long> picks = picks();
        List<String> names = new ArrayList<>();
        if (all != null) for (HiddenAccounts.Account account : all) if (picks.contains(account.user)) names.add(account.name);
        return names.isEmpty() ? L10n.t("None picked yet. Until you pick one, the duress passcode looks wrong.")
                : String.join(", ", names);
    }

    /** A log-out of every account forgets the picks too, unless accounts are hidden: what's put away stays. */
    static void forgetPicks() {
        if (!on() && !commit(prefs(), edit -> edit.remove(PICKS))) throw new IllegalStateException("Couldn't clear the picks");
    }

    // ---- Helpers --------------------------------------------------------------------------------

    private interface Edit {
        void on(SharedPreferences.Editor edit);
    }

    private interface Part {
        void run() throws Exception;
    }

    /**
     * One commit for everything [change] does. Android keeps a failed commit's values in memory, so
     * they're put back as they were. Under the duress hash's lock, so a hash saved again after a
     * match can't land beside one this moves.
     */
    private static boolean commit(SharedPreferences prefs, Edit change) {
        synchronized (DuressWipe.HASHING) {
            Map<String, ?> before = new HashMap<>(prefs.getAll());
            SharedPreferences.Editor edit = prefs.edit();
            change.on(edit);
            if (edit.commit()) return true;
            SharedPreferences.Editor back = prefs.edit().clear();
            for (Map.Entry<String, ?> entry : before.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String) back.putString(entry.getKey(), (String) value);
                else if (value instanceof Boolean) back.putBoolean(entry.getKey(), (Boolean) value);
                else if (value instanceof Integer) back.putInt(entry.getKey(), (Integer) value);
                else if (value instanceof Set) back.putStringSet(entry.getKey(), strings((Set<?>) value));
            }
            back.apply();
            return false;
        }
    }

    private static Set<String> strings(Set<?> values) {
        Set<String> copy = new LinkedHashSet<>();
        for (Object value : values) copy.add(String.valueOf(value));
        return copy;
    }

    private static Set<String> text(Set<Long> ids) {
        return strings(ids);
    }

    private static Set<Long> ids(Set<String> saved) {
        Set<Long> ids = new LinkedHashSet<>();
        if (saved != null) for (String id : saved) {
            try {
                ids.add(Long.parseLong(id));
            } catch (NumberFormatException skipped) {
                // Not one of ours.
            }
        }
        return Collections.unmodifiableSet(ids);
    }

    /** Every signed-in account, the hidden ones included. */
    private static List<HiddenAccounts.Account> signedIn() {
        List<HiddenAccounts.Account> found = new ArrayList<>();
        for (int slot = 0; slot < HiddenAccounts.telegram.accountSlots(); slot++) {
            long user = HiddenAccounts.telegram.userId(slot);
            if (user != 0) found.add(new HiddenAccounts.Account(slot, user, ""));
        }
        return found;
    }

    private static List<Integer> slotsOf(Set<Long> users) {
        List<Integer> slots = new ArrayList<>();
        for (HiddenAccounts.Account account : signedIn()) if (users.contains(account.user)) slots.add(account.slot);
        return slots;
    }

    /** Telegram checks its passcode on the main thread, so this runs at once there. */
    private static void onMain(Runnable work) {
        if (Looper.myLooper() == Looper.getMainLooper()) work.run();
        else new Handler(Looper.getMainLooper()).postAtFrontOfQueue(work);
    }

    /** Takes a hidden account's notifications down, once for each process they're hidden in. */
    private static void takeDown(int slot) {
        if (TAKEN_DOWN.add(slot)) step(() -> telegram.takeDown(slot));
    }

    /** One part of what follows the commit. One that fails is noted, and the rest still runs. */
    private static void step(Part part) {
        try {
            part.run();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, STEP, failure);
        }
    }

    /** Forgets what this process read, as a new one would. */
    static void forgetForTests() {
        hidden = null;
        read = false;
        stale = false;
        TAKEN_DOWN.clear();
        BEGAN.remove();
    }

    // ---- Telegram -------------------------------------------------------------------------------

    /** Telegram's side, by the names the patch gives this build and the stubs below. */
    private static final class Reflected implements Telegram {
        private static final String CONFIG = "org.telegram.messenger.SharedConfig";
        private static final String USERS = "org.telegram.messenger.UserConfig";
        private static final String NOTIFICATIONS = "org.telegram.messenger.NotificationsController";
        private static final String QUEUE = "org.telegram.messenger.DispatchQueue";

        @Override public String passcodeHash() throws Exception {
            return (String) HostNames.field(Class.forName(CONFIG), "passcodeHash").get(null);
        }

        @Override public byte[] passcodeSalt() throws Exception {
            return (byte[]) HostNames.field(Class.forName(CONFIG), "passcodeSalt").get(null);
        }

        @Override public boolean open(int slot) throws Exception {
            Activity screen = SettingsEntry.inFront();
            if (screen == null || !SettingsEntry.isMainScreen(screen)) return false;
            Field selected = HostNames.field(Class.forName(USERS), "selectedAccount");
            // Telegram does nothing when asked for the account it's on, and this wants its screens built again.
            // It's saved only once Telegram has switched, so a process killed here starts where it was.
            int was = selected.getInt(null);
            boolean there = false;
            try {
                if (was == slot) selected.setInt(null, slot == 0 ? 1 : 0);
                switchTo(screen, slot);
                there = selected.getInt(null) == slot;
            } finally {
                if (!there) selected.setInt(null, was);
            }
            return there;
        }

        @Override public void takeDown(int slot) throws Exception {
            ReadNotices.takeDown(slot);
            clearShade(slot);
            // A post already under way on Telegram's notification thread lands before this second look.
            queue(() -> clearShade(slot));
        }

        private static void clearShade(int slot) {
            NotificationManager manager = Utils.getContext().getSystemService(NotificationManager.class);
            if (manager == null) return;
            // NotificationsController's group: "messages", with the slot after it past the first.
            String group = "messages" + (slot == 0 ? "" : String.valueOf(slot));
            for (StatusBarNotification shown : manager.getActiveNotifications()) {
                if (group.equals(shown.getNotification().getGroup())) manager.cancel(shown.getTag(), shown.getId());
            }
        }

        @Override public void post(int slot) throws Exception {
            ReadNotices.putBack(slot);
            Object controller = controller(slot);
            queue(() -> step(() -> {
                Method show = HostNames.declaredMethod(controller.getClass(), "showOrUpdateNotification", boolean.class);
                show.setAccessible(true);
                show.invoke(controller, false);
            }));
        }

        @Override public void countBadge() throws Exception {
            Object controller = controller(HiddenAccounts.telegram.selectedAccount());
            queue(() -> step(() -> {
                Method unread = HostNames.declaredMethod(controller.getClass(), "getTotalAllUnreadCount");
                Method badge = HostNames.declaredMethod(controller.getClass(), "setBadge", int.class);
                unread.setAccessible(true);
                badge.setAccessible(true);
                badge.invoke(controller, unread.invoke(controller));
            }));
        }

        private static Object controller(int slot) throws Exception {
            return HostNames.method(Class.forName(NOTIFICATIONS), "getInstance", int.class).invoke(null, slot);
        }

        private static void queue(Runnable work) throws Exception {
            Object queue = HostNames.field(Class.forName(NOTIFICATIONS), "notificationsQueue").get(null);
            HostNames.method(Class.forName(QUEUE), "postRunnable", Runnable.class).invoke(queue, work);
        }
    }

    // Stubs. The patch gives each one Telegram's code; until then they do nothing.

    /** {@code screen.switchToAccount(slot, true)}, Telegram's own switch from its account list. */
    public static void switchTo(Object screen, int slot) {}

    /** {@code config.getCurrentUser()}. */
    public static Object currentUser(Object config) { return null; }

    /** {@code call.participant_id}: for a call that comes in, the account it's for. */
    public static long calleeOf(Object call) { return 0; }
}
