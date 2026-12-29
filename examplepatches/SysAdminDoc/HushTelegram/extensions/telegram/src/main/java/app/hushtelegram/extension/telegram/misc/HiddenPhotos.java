/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Hide profile picture: a person's profile menu gets a row that puts Telegram's own letter picture
 * where their picture would be, everywhere Telegram draws it, on the account it was picked on.
 *
 * <p>Telegram draws a person's picture from the user object's {@code photo}. Each place that reads
 * it to draw it asks {@link #photo} instead, which answers the empty photo Telegram gives someone
 * who has none, so every screen draws what it already draws for such a person. The profile's page
 * of pictures is emptied the same way ({@link #pager}, {@link #pagerFull}), and so is the moving
 * emoji picture ({@link #fullPhoto}). The object itself, what's stored and what's sent never change:
 * places that write a photo, keep a file reference fresh or compare two photos aren't touched.
 *
 * <p>The list is owner:person pairs, the owner being the signed-in account's own user ID, comma
 * separated, at most {@link #LIMIT} of them.
 */
public final class HiddenPhotos {
    private HiddenPhotos() {}

    /** How many pairs the list keeps; the earliest added goes past it. */
    public static final int LIMIT = 200;

    static final String FAMILY = FamilyNames.SHOW_LOCAL_IDS;

    /** What the diagnostic report counts each picture left out as. */
    static final String HIDDEN = "profile pictures hidden";

    /** MessagesController's UPDATE_MASK_AVATAR, what a redraw covers. */
    static final int REDRAW_MASK = 2;

    /** Whether an ID is one of this phone's own accounts, whose picture can't be hidden. A test answers it itself. */
    static LongPredicate mine = id -> Accounts.ofUser(id) >= 0;

    /** What this needs from Telegram past the stubs below. A test answers it itself. */
    interface Telegram {
        /** How many account slots there are. */
        int slots() throws ReflectiveOperationException;

        /** Has each of [accounts]' screens draw their pictures again. */
        void redraw(List<Accounts.Entry> accounts) throws ReflectiveOperationException;

        /** Has an open page of [person]'s pictures on [account] load again. */
        void refreshPager(int account, long person) throws ReflectiveOperationException;
    }

    static Telegram telegram = new Reflected();

    private static volatile Parsed parsed = new Parsed("", Collections.emptyList());
    @Nullable
    private static volatile Object empty;

    // ---- What Telegram's drawing asks -------------------------------------------------------

    /**
     * Stands in for each read of {@code user.photo} that draws it: the photo itself, or Telegram's
     * empty photo for a person hidden on the account the user object belongs to. A null user fails
     * as Telegram's own read would.
     */
    public static Object photo(Object user) {
        Object photo = nativePhoto(user);
        if (photo == null) return null;
        try {
            if (!hidden(user)) return photo;
            Object none = empty;
            if (none == null) empty = none = nativeEmptyPhoto();
            if (none == null) return photo;
            HookStatus.counted(FAMILY, HIDDEN);
            return none;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hidden profile picture", failure);
            return photo;
        }
    }

    /** Stands in for the reads of {@code userFull.profile_photo} that draw a moving emoji picture. */
    public static Object fullPhoto(Object full) {
        Object photo = nativeFullPhoto(full);
        return photo != null && hiddenOnSelected(full) ? null : photo;
    }

    /** Before the profile's page of pictures is filled from [photos]: empties them for a hidden person. */
    public static void pager(Object photos, long dialog) {
        try {
            if (dialog > 0 && photos instanceof List && hidden(nativeSelected(), dialog)) ((List<?>) photos).clear();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hidden profile pictures page", failure);
        }
    }

    /** What the profile's page of pictures reads its first picture from: nothing for a hidden person. */
    public static Object pagerFull(Object full) {
        return hiddenOnSelected(full) ? null : full;
    }

    private static boolean hiddenOnSelected(@Nullable Object full) {
        if (full == null) return false;
        try {
            return hidden(nativeSelected(), nativeFullId(full));
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hidden profile picture details", failure);
            return false;
        }
    }

    // ---- Who is hidden ----------------------------------------------------------------------

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.HIDE_PROFILE_PICTURES.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hidden profile pictures switch", failure);
            return false;
        }
    }

    /** Whether [user]'s picture is hidden on the account that holds this very object. */
    private static boolean hidden(Object user) throws ReflectiveOperationException {
        watch();
        if (!on()) return false;
        long id = nativeUserId(user);
        Set<Long> owners = list().byPerson.get(id);
        return owners != null && owners.contains(ownerOf(user, id));
    }

    /** Whether [person]'s picture is hidden on [account]. */
    static boolean hidden(int account, long person) {
        if (account < 0 || person <= 0 || !on()) return false;
        Set<Long> owners = list().byPerson.get(person);
        return owners != null && owners.contains(nativeOwner(account));
    }

    /**
     * The user ID of the signed-in account whose controller holds [user]. Notifications and widgets
     * draw people of an account that isn't showing. An object no controller holds, a search result
     * not stored yet, belongs to the one that is.
     */
    private static long ownerOf(Object user, long id) throws ReflectiveOperationException {
        int selected = nativeSelected();
        if (nativeUser(selected, id) == user) return nativeOwner(selected);
        int slots = telegram.slots();
        for (int account = 0; account < slots; account++) {
            // An unused slot has no owner, and asking it for a user would make its controller.
            long owner = account == selected ? 0 : nativeOwner(account);
            if (owner != 0 && nativeUser(account, id) == user) return owner;
        }
        return nativeOwner(selected);
    }

    /** One reading of the setting: its text, the pairs in it, and each person's owners. */
    private static final class Parsed {
        final String source;
        final List<String> keys;
        final Map<Long, Set<Long>> byPerson = new HashMap<>();

        Parsed(String source, List<String> keys) {
            this.source = source;
            this.keys = keys;
            for (String key : keys) {
                int colon = key.indexOf(':');
                byPerson.computeIfAbsent(Long.parseLong(key.substring(colon + 1)), person -> new HashSet<>())
                        .add(Long.parseLong(key.substring(0, colon)));
            }
        }
    }

    private static Parsed list() {
        String saved = Settings.HIDDEN_PROFILE_PICTURES.get();
        String text = saved == null ? "" : saved;
        Parsed cached = parsed;
        if (!cached.source.equals(text)) {
            cached = new Parsed(text, allowed(text) && !text.isEmpty()
                    ? Arrays.asList(text.split(",")) : Collections.emptyList());
            parsed = cached;
        }
        return cached;
    }

    /**
     * Whether [text] is a list this class would save: owner:person pairs, both positive numbers in
     * plain digits, each pair once, comma separated, at most {@link #LIMIT} of them, or nothing. A
     * settings file is held to it.
     */
    public static boolean allowed(@Nullable String text) {
        if (text == null) return false;
        if (text.isEmpty()) return true;
        String[] parts = text.split(",", -1);
        if (parts.length > LIMIT) return false;
        Set<String> seen = new HashSet<>();
        for (String part : parts) {
            int colon = part.indexOf(':');
            if (colon <= 0 || !number(part.substring(0, colon)) || !number(part.substring(colon + 1)) || !seen.add(part)) return false;
        }
        return true;
    }

    /** Whether [part] is a positive number as Java writes one: digits, no leading zero, no more than a long holds. */
    private static boolean number(String part) {
        if (part.isEmpty() || part.length() > 19 || part.charAt(0) == '0') return false;
        for (int i = 0; i < part.length(); i++) {
            if (part.charAt(i) < '0' || part.charAt(i) > '9') return false;
        }
        try {
            return Long.parseLong(part) > 0;
        } catch (NumberFormatException tooBig) {
            return false;
        }
    }

    /** How many people [text] hides, someone hidden on two accounts counted once. */
    public static int count(@Nullable String text) {
        if (text == null || text.isEmpty() || !allowed(text)) return 0;
        Set<String> people = new HashSet<>();
        for (String part : text.split(",")) people.add(part.substring(part.indexOf(':') + 1));
        return people.size();
    }

    /** Hides [person]'s picture on the account that signed in as [owner], or shows it again. Answers whether it was saved. */
    static synchronized boolean set(long owner, long person, boolean hide) {
        if (owner <= 0 || person <= 0) return false;
        LinkedHashSet<String> next = new LinkedHashSet<>(list().keys);
        String key = owner + ":" + person;
        next.remove(key);
        if (hide) next.add(key);
        while (next.size() > LIMIT) next.remove(next.iterator().next());
        return Settings.HIDDEN_PROFILE_PICTURES.save(String.join(",", next));
    }

    // ---- Profile menu -----------------------------------------------------------------------

    /** Called by {@link LocalIds#addToProfile}: Hide profile picture, or Show profile picture, on a person's profile. */
    static void addToProfile(View menu, long userId, long chatId) {
        if (menu == null || userId <= 0 || chatId != 0 || !on()) return;
        try {
            if (!PatchFamily.Capability.HIDDEN_PHOTOS.installed() || mine.test(userId)) return;
            int account = nativeSelected();
            View row = LocalIds.nativeAddRow(menu, rowLabel(menu.getContext(), account, userId));
            if (row != null) bindRow(menu, row, account, userId);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hide profile picture row", failure);
        }
    }

    static String rowLabel(Context context, int account, long userId) {
        return hidden(account, userId) ? L10n.t(context, "Show profile picture") : L10n.t(context, "Hide profile picture");
    }

    private static void bindRow(View menu, View row, int account, long userId) {
        row.setOnClickListener(clicked -> {
            if (!on()) return;
            try {
                LocalIds.nativeDismiss(menu);
                if (SettingsLock.refuses()) return;
                Context context = clicked.getContext();
                ToastText.show(context, toggle(context, account, userId), Toast.LENGTH_SHORT);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "hide profile picture toggle", failure);
            }
        });
        // A switch change, Pause or safe mode hides an already built menu before its next draw.
        row.getViewTreeObserver().addOnPreDrawListener(() -> {
            refresh(row, account, userId);
            return true;
        });
        refresh(row, account, userId);
    }

    /** Hides [userId]'s picture on [account], or shows it again. Answers the toast to show. */
    static String toggle(Context context, int account, long userId) {
        boolean hide = !hidden(account, userId);
        watch();
        if (!set(nativeOwner(account), userId, hide)) return L10n.t(context, "Couldn't save that. Try again.");
        try {
            telegram.refreshPager(account, userId);
        } catch (Throwable failure) {
            // The list is saved, and the page follows the next time it opens.
            HookStatus.threw(FAMILY, "hidden profile pictures page refresh", failure);
        }
        return hide ? L10n.t(context, "Profile picture hidden") : L10n.t(context, "Profile picture is back");
    }

    private static void refresh(View row, int account, long userId) {
        int visibility = on() ? View.VISIBLE : View.GONE;
        if (row.getVisibility() != visibility) row.setVisibility(visibility);
        TextView text = textOf(row);
        String label = rowLabel(row.getContext(), account, userId);
        if (text != null && !label.contentEquals(text.getText())) text.setText(label);
        if (!label.contentEquals(String.valueOf(row.getContentDescription()))) row.setContentDescription(label);
    }

    @Nullable
    private static TextView textOf(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            TextView found = textOf(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    // ---- Redraw -----------------------------------------------------------------------------

    /** Hears the switch and the list change (a menu row, the switch, an import, a reset), so the pictures on screen follow. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener WATCH = (store, changed) -> {
        if (!Settings.HIDE_PROFILE_PICTURES.key.equals(changed) && !Settings.HIDDEN_PROFILE_PICTURES.key.equals(changed)) return;
        Utils.runOnMainThread(HiddenPhotos::redraw);
    };

    /** The store {@link #WATCH} listens to. Held here: the settings file keeps only a weak reference to it. */
    private static volatile SharedPreferences watched;

    /** Watches the switch and the list from the first picture Telegram draws. */
    private static void watch() {
        if (!Utils.settingsReady()) return;
        SharedPreferences store = Setting.preferences.preferences;
        if (watched == store) return;
        synchronized (HiddenPhotos.class) {
            if (watched == store) return;
            if (watched != null) watched.unregisterOnSharedPreferenceChangeListener(WATCH);
            store.registerOnSharedPreferenceChangeListener(WATCH);
            watched = store;
        }
    }

    static void redraw() {
        try {
            telegram.redraw(Accounts.signedIn());
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hidden profile pictures refresh", failure);
        }
    }

    private static final class Reflected implements Telegram {
        private static final String NOTIFICATION_CENTER = "org.telegram.messenger.NotificationCenter";

        /** Telegram's slot count, which never changes while it runs; 0 until it's read. */
        private static volatile int slots;

        @Override public int slots() throws ReflectiveOperationException {
            int known = slots;
            if (known == 0) slots = known = Math.min(Accounts.MAX, Accounts.slots(HiddenPhotos.class.getClassLoader()));
            return known;
        }

        @Override public void redraw(List<Accounts.Entry> accounts) throws ReflectiveOperationException {
            int interfaces = HostNames.intConstant(Class.forName(NOTIFICATION_CENTER), "updateInterfaces", HidePhone.UPDATE_INTERFACES);
            // Screens that read updateInterfaces cast its first argument to the mask of what changed.
            for (Accounts.Entry each : accounts) post(each.index, interfaces, Integer.valueOf(REDRAW_MASK));
        }

        @Override public void refreshPager(int account, long person) throws ReflectiveOperationException {
            Object photos = nativeDialogPhotos(account, person);
            if (photos != null) post(account, HostNames.field(Class.forName(NOTIFICATION_CENTER), "dialogPhotosUpdate").getInt(null), photos);
        }

        private static void post(int account, int event, Object argument) throws ReflectiveOperationException {
            Class<?> centers = Class.forName(NOTIFICATION_CENTER);
            Object center = HostNames.method(centers, "getInstance", int.class).invoke(null, account);
            if (center != null) {
                HostNames.method(centers, "postNotificationName", int.class, Object[].class)
                        .invoke(center, event, new Object[] {argument});
            }
        }
    }

    // ---- Replaced with Telegram's own members when patching ---------------------------------

    /** {@code user.photo}. */
    public static Object nativePhoto(Object user) { return null; }
    /** {@code user.id}. */
    public static long nativeUserId(Object user) { return 0; }
    /** {@code userFull.profile_photo}. */
    public static Object nativeFullPhoto(Object full) { return null; }
    /** {@code userFull.id}. */
    public static long nativeFullId(Object full) { return 0; }
    /** A new empty photo, what Telegram gives a user without one. */
    public static Object nativeEmptyPhoto() { return null; }
    /** {@code UserConfig.selectedAccount}. */
    public static int nativeSelected() { return 0; }
    /** The user ID an account signed in as, or 0 for an unused slot. */
    public static long nativeOwner(int account) { return 0; }
    /** The user an account's controller holds under an ID, or null. */
    public static Object nativeUser(int account, long id) { return null; }
    /** The pictures an account has loaded for a dialog, an object of Telegram's own. */
    public static Object nativeDialogPhotos(int account, long dialog) { return null; }
}
