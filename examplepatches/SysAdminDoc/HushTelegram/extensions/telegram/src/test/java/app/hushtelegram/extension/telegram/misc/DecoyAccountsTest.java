/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.FailingStore;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowNotificationManager;

/**
 * Decoy accounts (#136): with the switch on, the duress passcode opens the accounts picked to keep
 * showing and hides the others until Telegram's own passcode is typed. Which accounts show in each
 * mode, what happens to the hidden ones' notifications and calls, that the state is saved before
 * anything moves, and that neither the wait nor anything saved tells the two passcodes apart.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class DecoyAccountsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String REAL = "1234";
    private static final String DECOY = "5555";
    private static final long WORK = 1000L, HOME = 2000L, SIDE = 3000L;

    /** Three accounts signed in, Work in use. A config here is its slot. */
    private static final class Signed implements HiddenAccounts.Telegram {
        final Map<Integer, Long> users = new HashMap<>();
        int selected;

        @Override public boolean activated(Object config) { return users.containsKey((Integer) config); }
        @Override public long userOf(Object config) { return userId((Integer) config); }
        @Override public int selectedAccount() { return selected; }
        @Override public int accountSlots() { return 4; }
        @Override public long userId(int account) { return users.getOrDefault(account, 0L); }
        @Override public String peerName(int account, long id) { return id == WORK ? "Work" : id == HOME ? "Home" : "Side"; }
    }

    /** Telegram's passcode and screens. Writes down what moved, and whether the mode was saved by then. */
    private final class Moves implements DecoyAccounts.Telegram {
        final List<String> done = new ArrayList<>();
        final Set<Boolean> hiding = new HashSet<>();
        String hash = "";
        byte[] salt = {1, 2, 3, 4};
        boolean screen = true;
        /** How long Telegram takes to switch accounts. */
        long takes;

        void passcode(String passcode) throws Exception {
            real = passcode;
            hash = passcode == null ? "" : DecoyAccounts.telegramHash(passcode, salt);
        }

        private void moved(String what) {
            done.add(what);
            hiding.add(file().getBoolean(DecoyAccounts.ON, false));
        }

        @Override public String passcodeHash() { return hash; }
        @Override public byte[] passcodeSalt() { return salt; }
        @Override public boolean open(int slot) {
            if (!screen) return false;
            moved("open " + slot);
            signed.selected = slot;
            clock.now += takes;
            return true;
        }
        @Override public void takeDown(int slot) { moved("take down " + slot); }
        @Override public void post(int slot) { moved("post " + slot); }
        @Override public void countBadge() { moved("badge"); }
    }

    private static final class Watch implements DecoyAccounts.Clock {
        long now = 10_000;
        @Override public long now() { return now; }
        @Override public void sleep(long millis) { now += millis; }
    }

    private final Signed signed = new Signed();
    private final Watch clock = new Watch();
    private final Moves moves = new Moves();
    private String real;
    private HiddenAccounts.Telegram wasSigned;
    private DecoyAccounts.Telegram wasMoves;
    private DecoyAccounts.Clock wasClock;
    private final List<Integer> loggedOut = new ArrayList<>();

    @Before public void setUp() throws Exception {
        wasSigned = HiddenAccounts.telegram;
        wasMoves = DecoyAccounts.telegram;
        wasClock = DecoyAccounts.clock;
        HiddenAccounts.telegram = signed;
        DecoyAccounts.telegram = moves;
        DecoyAccounts.clock = clock;
        signed.users.put(0, WORK);
        signed.users.put(1, HOME);
        signed.users.put(2, SIDE);
        moves.passcode(REAL);
        DuressWipe.telegram = new NoWipe();
        DuressWipe.work = Runnable::run;
        PatchFamilyForTests.inBuild(PatchFamily.DISABLE_ANALYTICS, PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamilyForTests.installed(PatchFamily.Capability.DECOY_ACCOUNTS, PatchFamily.Capability.DURESS_WIPE,
                PatchFamily.Capability.HIDDEN_ACCOUNTS);
        assertTrue(DuressWipe.save(DECOY));
        Settings.DURESS_WIPE.save(true);
        Settings.DECOY_ACCOUNTS.save(true);
        Settings.DURESS_ACTION.save(DuressWipe.DELETE_ALL);
        assertTrue(DecoyAccounts.pick(ids(HOME)));
        DecoyAccounts.forgetForTests();
        HookStatus.clear();
    }

    @After public void tearDown() {
        HiddenAccounts.telegram = wasSigned;
        DecoyAccounts.telegram = wasMoves;
        DecoyAccounts.clock = wasClock;
        DecoyAccounts.store = context -> context.getSharedPreferences(DuressWipe.PREFS, Context.MODE_PRIVATE);
        file().edit().clear().commit();
        DecoyAccounts.forgetForTests();
        DuressWipe.forgetForTests();
        ReadNotices.resetForTests();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.DURESS_WIPE.resetToDefault();
        Settings.DECOY_ACCOUNTS.resetToDefault();
        Settings.DURESS_ACTION.resetToDefault();
        Settings.HIDE_ACCOUNTS.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** Fails a test the moment the duress passcode logs out or deletes anything. */
    private final class NoWipe implements DuressWipe.Telegram {
        @Override public List<Integer> signedIn() { return new ArrayList<>(signed.users.keySet()); }
        @Override public int selected() { return signed.selected; }
        @Override public void logOut(int account) { loggedOut.add(account); }
        @Override public java.io.File directory(int type) { return null; }
        @Override public String delete(int account, DeleteAccount.Answer answer) { loggedOut.add(account); return null; }
        @Override public void restart() { }
    }

    private static Set<Long> ids(Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static SharedPreferences file() {
        return Utils.getContext().getSharedPreferences(DuressWipe.PREFS, Context.MODE_PRIVATE);
    }

    /** What Telegram's lock screen hears for [typed], through the hooks around its check. */
    private boolean type(String typed) {
        DuressWipe.enter(typed);
        return DuressWipe.afterCheck(typed.equals(real) ? 1 : 0);
    }

    /** The slots Telegram's lists show, the hidden accounts' own hook and this one's agreeing. */
    private List<Integer> showing() {
        List<Integer> found = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++) {
            boolean shows = HiddenAccounts.activated(slot);
            assertEquals("slot " + slot, shows, DecoyAccounts.activated(slot));
            if (shows) found.add(slot);
        }
        return found;
    }

    // ---- Which accounts show -------------------------------------------------------------------

    @Test public void theDuressPasscodeShowsOnlyThePickedAccountsAndTelegramsBringsBackTheRest() {
        assertEquals(Arrays.asList(0, 1, 2), showing());

        assertTrue("the lock opens", type(DECOY));
        assertEquals(Collections.singletonList(1), showing());
        assertEquals("the open account isn't a hidden one", 1, signed.selected);
        assertEquals(1, HiddenAccounts.accounts().size());
        assertEquals("Home", HiddenAccounts.accounts().get(0).name);

        // Locked again: the same passcode opens the same accounts, and changes nothing.
        moves.done.clear();
        assertTrue(type(DECOY));
        assertEquals(Collections.singletonList(1), showing());
        assertEquals(Collections.emptyList(), moves.done);

        assertTrue(type(REAL));
        assertEquals(Arrays.asList(0, 1, 2), showing());
        assertEquals(3, HiddenAccounts.accounts().size());
        assertEquals("nobody was logged out or deleted", Collections.emptyList(), loggedOut);
    }

    @Test public void theOpenAccountStaysOpenWhenItIsAPickedOne() {
        signed.selected = 1;
        assertTrue(type(DECOY));
        assertEquals(1, signed.selected);
        assertTrue("its screens are built again, since they list the others", moves.done.contains("open 1"));
        moves.done.clear();
        assertTrue(type(REAL));
        assertEquals(1, signed.selected);
        assertTrue(moves.done.contains("open 1"));
    }

    @Test public void aDuressPasscodeBoundToTheKeystoreKeepsOpeningThePickedAccounts() throws Exception {
        SecretPrefs.Keys realKeys = SecretPrefs.keys;
        SecretPrefs.keys = new SecretPrefsTest.SoftwareKeys();
        try {
            assertTrue(DuressWipe.save(DECOY));
            assertTrue(file().getBoolean("bound", false));
            assertTrue(type(DECOY));
            assertEquals(Collections.singletonList(1), showing());
            assertTrue("the binding goes with the passcode it was made for", file().getBoolean(DecoyAccounts.KEPT + "bound", false));
            assertTrue("locked again, it still opens", type(DECOY));
            assertEquals(Collections.singletonList(1), showing());
            assertTrue(type(REAL));
            assertEquals(Arrays.asList(0, 1, 2), showing());
            assertTrue("and it's back where the duress passcode is kept", file().getBoolean("bound", false));
            assertTrue(DuressWipe.matches(DECOY));
            assertEquals("nobody was logged out or deleted", Collections.emptyList(), loggedOut);
        } finally {
            SecretPrefs.keys = realKeys;
        }
    }

    @Test public void aWrongPasscodeIsWrongInEitherModeAndChangesNothing() {
        assertFalse(type("0000"));
        assertEquals(Arrays.asList(0, 1, 2), showing());
        assertTrue(type(DECOY));
        assertFalse(type("0000"));
        assertEquals(Collections.singletonList(1), showing());
    }

    @Test public void thePickerThatOnlyAsksForAUserGetsNoneForAHiddenAccount() {
        assertTrue(type(DECOY));
        assertNull(DecoyAccounts.listed(0));
        assertTrue("a hidden account doesn't count as valid either", !DecoyAccounts.activated(2));
    }

    @Test public void withTheSwitchOffTheDuressPasscodeDoesWhatItDidBefore() {
        Settings.DECOY_ACCOUNTS.save(false);
        Settings.DURESS_ACTION.save(DuressWipe.LOG_OUT_OPEN);
        assertTrue(type(DECOY));
        assertEquals(Collections.singletonList(0), loggedOut);
        assertFalse(DecoyAccounts.on());
    }

    @Test public void withNoPickedAccountSignedInTheDuressPasscodeLooksWrongAndWipesNothing() {
        assertTrue(DecoyAccounts.pick(ids(9999L)));
        assertFalse(type(DECOY));
        assertFalse(type(DECOY));
        assertEquals(Collections.emptyList(), loggedOut);
        assertEquals(Arrays.asList(0, 1, 2), showing());
        assertFalse(DecoyAccounts.anyPicked(HiddenAccounts.accounts()));
        assertEquals("None picked yet. Until you pick one, the duress passcode looks wrong.",
                DecoyAccounts.summary(HiddenAccounts.accounts()));
        assertTrue(DecoyAccounts.pick(ids(HOME, SIDE)));
        assertEquals("Home, Side", DecoyAccounts.summary(HiddenAccounts.accounts()));
    }

    @Test public void aBuildWithoutTheHooksLooksWrongRatherThanLoggingOut() {
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.installed(PatchFamily.Capability.DURESS_WIPE);
        assertFalse(type(DECOY));
        assertFalse(type(DECOY));
        assertEquals(Collections.emptyList(), loggedOut);
        assertFalse(DecoyAccounts.on());
    }

    @Test public void pauseAndTheSwitchesDontEndTheHiding() {
        assertTrue(type(DECOY));
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals("only Telegram's passcode does", Collections.singletonList(1), showing());
        assertTrue(type(REAL));
        assertEquals(Arrays.asList(0, 1, 2), showing());
    }

    @Test public void anAccountHiddenFromTheListsBeforeStaysPickedWhenTheListIsSavedMeanwhile() {
        assertTrue(HiddenAccounts.hide(ids(SIDE)));
        assertTrue(type(DECOY));
        assertTrue(HiddenAccounts.hide(ids()));
        assertTrue(type(REAL));
        assertEquals(ids(SIDE), HiddenAccounts.hidden());
        assertTrue(HiddenAccounts.hide(ids()));
        assertEquals(ids(), HiddenAccounts.hidden());
    }

    // ---- Notifications and calls ---------------------------------------------------------------

    /** Telegram's NotificationsController as far as the hold reads it. */
    private static final class Controller {
        final int currentAccount;

        Controller(int slot) { currentAccount = slot; }
    }

    @Test public void onlyAHiddenAccountsNotificationsAreHeldAndOnlyWhileItsHidden() {
        for (int slot = 0; slot < 3; slot++) assertFalse("slot " + slot, DecoyAccounts.held(new Controller(slot)));
        assertTrue(type(DECOY));
        assertTrue(DecoyAccounts.held(new Controller(0)));
        assertFalse("the account that keeps showing keeps ringing", DecoyAccounts.held(new Controller(1)));
        assertTrue(DecoyAccounts.held(new Controller(2)));
        assertFalse("an account that can't be read isn't held", DecoyAccounts.held(new Object()));
        assertTrue(type(REAL));
        for (int slot = 0; slot < 3; slot++) assertFalse("slot " + slot, DecoyAccounts.held(new Controller(slot)));
    }

    @Test public void aHiddenAccountsNotificationsWaitAndComeBackWithTelegramsPasscode() {
        assertTrue(type(DECOY));
        assertEquals(Arrays.asList("open 1", "take down 0", "take down 2", "badge"), moves.done);
        assertTrue(DecoyAccounts.hidesSlot(0));
        assertFalse("the picked account's still show", DecoyAccounts.hidesSlot(1));
        assertTrue(DecoyAccounts.hidesSlot(2));

        moves.done.clear();
        assertTrue(type(REAL));
        assertEquals("posted once they may show again", Arrays.asList("open 1", "post 0", "post 2", "badge"), moves.done);
        for (int slot = 0; slot < 3; slot++) assertFalse(DecoyAccounts.hidesSlot(slot));
    }

    @Test public void aReadNoticeWaitsToo() {
        NotificationManager manager = Utils.getContext().getSystemService(NotificationManager.class);
        ShadowNotificationManager shade = shadowOf(manager);
        manager.notify(ReadNotices.tag(0, 42), ReadNotices.NOTIFICATION_ID, notice("Alex read your message"));
        manager.notify(ReadNotices.tag(1, 42), ReadNotices.NOTIFICATION_ID, notice("Bea read your message"));
        manager.notify(7, notice("a message"));

        ReadNotices.takeDown(0);
        assertNull(shade.getNotification(ReadNotices.tag(0, 42), ReadNotices.NOTIFICATION_ID));
        assertNotNull(shade.getNotification(ReadNotices.tag(1, 42), ReadNotices.NOTIFICATION_ID));
        assertNotNull(shade.getNotification(7));

        ReadNotices.putBack(1);
        assertNull(shade.getNotification(ReadNotices.tag(0, 42), ReadNotices.NOTIFICATION_ID));
        ReadNotices.putBack(0);
        Notification back = shade.getNotification(ReadNotices.tag(0, 42), ReadNotices.NOTIFICATION_ID);
        assertEquals("Alex read your message", String.valueOf(back.extras.getCharSequence(Notification.EXTRA_TITLE)));
        manager.cancelAll();
        ReadNotices.putBack(0);
        assertEquals("only once", 0, shade.size());
    }

    private static Notification notice(String title) {
        return new Notification.Builder(Utils.getContext(), "any").setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(title).build();
    }

    // ---- State first ---------------------------------------------------------------------------

    @Test public void theModeIsSavedBeforeAnythingMoves() {
        assertTrue(type(DECOY));
        assertEquals("hiding was saved by the first move", Collections.singleton(true), moves.hiding);
        moves.hiding.clear();
        assertTrue(type(REAL));
        assertEquals("and so was its end", Collections.singleton(false), moves.hiding);
    }

    @Test public void aProcessKilledRightAfterTheCommitFinishesTheSwitchWhenItComesBack() throws Exception {
        // Killed before the settings were written and before Telegram moved.
        moves.screen = false;
        try (FailingStore store = FailingStore.install(FailingStore.Fault.LOST)) {
            assertTrue(type(DECOY));
        }
        assertEquals("still on the account that's hidden now", 0, signed.selected);
        assertTrue(Settings.DURESS_WIPE.savedValue());

        DecoyAccounts.forgetForTests();
        moves.done.clear();
        moves.screen = true;
        assertEquals("the new process hides the same accounts", Collections.singletonList(1), showing());
        assertTrue(DecoyAccounts.held(new Controller(0)));
        assertTrue(DecoyAccounts.held(new Controller(0)));
        assertEquals("what it had left in the shade goes too, once", Collections.singletonList("take down 0"), moves.done);
        moves.done.clear();
        DecoyAccounts.onTelegramStart();
        assertFalse("the settings caught up", Settings.DURESS_WIPE.savedValue());
        assertFalse(Settings.DECOY_ACCOUNTS.savedValue());
        DecoyAccounts.settle();
        assertEquals("and so did the open account", 1, signed.selected);
        assertEquals(Collections.singletonList("open 1"), moves.done);

        // Killed the same way on the way back.
        moves.done.clear();
        try (FailingStore store = FailingStore.install(FailingStore.Fault.LOST)) {
            assertTrue(type(REAL));
        }
        DecoyAccounts.forgetForTests();
        assertEquals(Arrays.asList(0, 1, 2), showing());
        DecoyAccounts.onTelegramStart();
        assertTrue(Settings.DURESS_WIPE.savedValue());
        assertTrue(Settings.DECOY_ACCOUNTS.savedValue());
        assertEquals(DuressWipe.DELETE_ALL, Settings.DURESS_ACTION.savedValue());
        assertEquals("the same passcode and picks as before", ids(HOME), DecoyAccounts.picks());
        assertTrue(type(DECOY));
        assertEquals(Collections.singletonList(1), showing());
    }

    @Test public void withNoMainScreenInFrontTheNextOneIsBuiltAgain() {
        signed.selected = 1;
        moves.screen = false;
        assertTrue(type(DECOY));
        assertFalse(moves.done.contains("open 1"));
        moves.screen = true;
        DecoyAccounts.settle();
        assertTrue("its lists are from before", moves.done.contains("open 1"));
        moves.done.clear();
        DecoyAccounts.settle();
        assertEquals("once is enough", Collections.emptyList(), moves.done);
    }

    @Test public void aModeThatCantBeSavedChangesNothing() {
        DecoyAccounts.store = context -> refusing(context.getSharedPreferences(DuressWipe.PREFS, Context.MODE_PRIVATE));
        Map<String, ?> before = new HashMap<>(file().getAll());
        assertFalse("it looks wrong", type(DECOY));
        assertEquals(Arrays.asList(0, 1, 2), showing());
        assertEquals(Collections.emptyList(), moves.done);
        assertEquals("the failed commit's values are taken back", before, file().getAll());
        assertEquals(Collections.emptyList(), loggedOut);
    }

    /** The store on a full disk: a commit answers false, and Android keeps its values in memory. */
    private static SharedPreferences refusing(SharedPreferences real) {
        return (SharedPreferences) Proxy.newProxyInstance(DecoyAccountsTest.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class}, (proxy, method, args) -> {
                    Object answer = call(method, real, args);
                    if (!method.getName().equals("edit")) return answer;
                    return Proxy.newProxyInstance(DecoyAccountsTest.class.getClassLoader(),
                            new Class<?>[]{SharedPreferences.Editor.class}, (edit, step, values) -> {
                                Object result = call(step, answer, values);
                                if (step.getName().equals("commit")) return false;
                                return step.getReturnType() == SharedPreferences.Editor.class ? edit : result;
                            });
                });
    }

    private static Object call(java.lang.reflect.Method method, Object target, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException thrown) {
            throw thrown.getCause();
        }
    }

    // ---- Nothing tells the two apart -----------------------------------------------------------

    @Test public void bothPasscodesOpenTheLockOnTheSameBeat() {
        moves.takes = 180;
        for (String typed : new String[]{REAL, DECOY, DECOY, REAL, REAL, DECOY, REAL}) {
            long began = clock.now;
            assertTrue(type(typed));
            assertEquals(typed + ", the switch included", DecoyAccounts.ANSWER_AFTER_MS, clock.now - began);
        }
    }

    @Test public void whileAccountsAreHiddenTheSettingsReadAsIfNoneOfThisWasSetUp() {
        assertTrue(type(DECOY));
        assertFalse(Settings.DURESS_WIPE.savedValue());
        assertFalse(Settings.DECOY_ACCOUNTS.savedValue());
        assertEquals("", Settings.DURESS_ACTION.savedValue());
        assertFalse("no duress passcode is set", DuressWipe.isSet());
        assertEquals("nor any account picked", ids(), DecoyAccounts.picks());
        String report = String.join("\n", HookStatus.report()).toLowerCase(java.util.Locale.ROOT);
        for (String word : new String[]{"duress", "decoy", "left out", "app passcode"}) {
            assertFalse(word + " in the report: " + report, report.contains(word));
        }

        assertTrue(type(REAL));
        assertTrue(Settings.DURESS_WIPE.savedValue());
        assertTrue(Settings.DECOY_ACCOUNTS.savedValue());
        assertEquals(DuressWipe.DELETE_ALL, Settings.DURESS_ACTION.savedValue());
        assertTrue(DuressWipe.isSet());
        assertEquals(ids(HOME), DecoyAccounts.picks());
    }

    @Test public void theOldPasscodeStillBringsTheAccountsBackAfterTelegramsWasChanged() throws Exception {
        assertTrue(type(DECOY));
        // Somebody who only knows the decoy passcode, which looks like Telegram's, picks a new one.
        moves.passcode("9876");
        assertTrue(type("9876"));
        assertEquals("the new one opens what it saw", Collections.singletonList(1), showing());
        assertFalse("and the old one stopped working, as it would have", type(DECOY));
        assertTrue("the owner's always works", type(REAL));
        assertEquals(Arrays.asList(0, 1, 2), showing());
    }

    @Test public void theDuressPasscodeCantBePickedAgainWhileItLooksLikeTelegrams() {
        AppPasscodeForTests.use(REAL);
        try {
            assertTrue(type(DECOY));
            assertEquals("That's your Telegram passcode. Pick a different one.", DuressWipe.refusal(DECOY));
            assertNull(DuressWipe.refusal("8642"));
        } finally {
            AppPasscodeForTests.restore();
        }
    }

    @Test public void aDuressPasscodeSetUpMeanwhileGivesWayToTheOneFromBefore() {
        assertTrue(type(DECOY));
        assertTrue(DuressWipe.save("8642"));
        assertTrue(DecoyAccounts.pick(ids(WORK)));
        Settings.DURESS_WIPE.save(true);
        Settings.DECOY_ACCOUNTS.save(true);
        assertFalse(type("8642"));
        assertEquals(Collections.emptyList(), loggedOut);

        assertTrue(type(REAL));
        assertEquals(ids(HOME), DecoyAccounts.picks());
        assertTrue(type(DECOY));
        assertEquals(Collections.singletonList(1), showing());
    }

    @Test public void telegramsHashIsTheOneItSaves() throws Exception {
        // MD5 and SHA-256 test vectors: Telegram hashes salt, passcode, salt, and used plain MD5 before it had a salt.
        assertEquals("900150983cd24fb0d6963f7d28e17f72", DecoyAccounts.telegramHash("abc", new byte[0]));
        byte[] salt = {'a', 'b', 'c', 'd'};
        byte[] expected = java.security.MessageDigest.getInstance("SHA-256").digest("abcd1234abcd".getBytes("UTF-8"));
        assertEquals(DuressWipe.hex(expected), DecoyAccounts.telegramHash("1234", salt));
    }
}
