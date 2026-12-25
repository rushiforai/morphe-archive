package app.hushmessenger.extension;

import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.net.URLDecoder;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/** #356: a PIN or password on HushMessenger's own settings, apart from Messenger's App lock. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsLockTest {
    private static final String PIN = "2468";
    private final Application app = RuntimeEnvironment.getApplication();
    private final long[] now = {1_800_000_000_000L};
    private final long[] elapsed = {50_000_000L};

    @Before public void reset() {
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        SettingsLock.store(app).edit().clear().commit();
        SettingsLock.clock = () -> now[0];
        SettingsLock.elapsed = () -> elapsed[0];
        SettingsLock.forgetRun();
        OpenSections.only();
    }

    @After public void clocks() {
        SettingsLock.clock = System::currentTimeMillis;
        SettingsLock.elapsed = android.os.SystemClock::elapsedRealtime;
        SettingsLock.forgetRun();
    }

    @Test public void thePinIsKeptAsASaltedHashThatOnlyTheRightOneMatches() {
        assertFalse(SettingsLock.on(app));
        assertTrue(SettingsLock.set(app, PIN));
        assertTrue(SettingsLock.on(app));
        String stored = SettingsLock.store(app).getString(SettingsLock.HASH, null);
        String[] parts = stored.split("\\$");
        assertEquals("pbkdf2-sha256", parts[0]);
        assertEquals(String.valueOf(SettingsLock.ITERATIONS), parts[1]);
        assertEquals("16 bytes of salt", 32, parts[2].length());
        assertEquals("A 256-bit hash", 64, parts[3].length());
        assertFalse(stored.contains(PIN));
        assertTrue(SettingsLock.matches(stored, PIN));
        for (String wrong : new String[] {"2469", "24680", " 2468", "", "246"}) assertFalse(wrong, SettingsLock.matches(stored, wrong));
        // A fresh salt each time, so the same PIN never stores the same way twice.
        assertNotEquals(SettingsLock.hashed(PIN), SettingsLock.hashed(PIN));
        // Too short, too long or only spaces can't be set at all.
        for (String bad : new String[] {"123", "    ", "x".repeat(SettingsLock.MAX_LENGTH + 1)}) {
            assertFalse(bad, SettingsLock.valid(bad));
            assertNull(bad, SettingsLock.hashed(bad));
        }
        assertTrue(SettingsLock.valid("x".repeat(SettingsLock.MAX_LENGTH)));
        assertTrue("A password works as well as a PIN", SettingsLock.matches(SettingsLock.hashed("correct horse"), "correct horse"));
        // A damaged value matches nothing and doesn't count as a lock.
        for (String damaged : new String[] {"plain", "pbkdf2-sha256$0$aa$bb", "pbkdf2-sha256$x$aa$bb", "md5$1$aa$bb", "pbkdf2-sha256$1$zz$bb"})
            assertFalse(damaged, SettingsLock.matches(damaged, PIN));
        SettingsLock.store(app).edit().putString(SettingsLock.HASH, "plain").commit();
        assertFalse(SettingsLock.on(app));
    }

    @Test public void eachWrongTryWaitsLongerAndTheWaitOutlastsARestart() {
        SettingsLock.set(app, PIN);
        SettingsLock.forgetRun();
        assertTrue(SettingsLock.asks(app));
        assertEquals(SettingsLock.Result.WRONG, SettingsLock.attempt(app, "0000"));
        assertEquals(1_000, SettingsLock.waitLeft(app));
        assertEquals("The right PIN waits too", SettingsLock.Result.WAIT, SettingsLock.attempt(app, PIN));
        assertTrue(SettingsLock.asks(app));
        now[0] += 1_000;
        assertEquals(SettingsLock.Result.WRONG, SettingsLock.attempt(app, "0000"));
        assertEquals(2_000, SettingsLock.waitLeft(app));
        now[0] += 2_000;
        assertEquals(SettingsLock.Result.WRONG, SettingsLock.attempt(app, "1111"));
        assertEquals(4_000, SettingsLock.waitLeft(app));
        assertEquals(SettingsLock.LONGEST_WAIT_MS, SettingsLock.waitAfter(40));
        // A restart keeps the count and the wait.
        SettingsLock.forgetRun();
        assertEquals(4_000, SettingsLock.waitLeft(app));
        // Setting the clock back can't stretch a wait past its length.
        now[0] -= 3_600_000;
        assertEquals(4_000, SettingsLock.waitLeft(app));
        now[0] += 3_600_000 + 4_000;
        assertEquals(SettingsLock.Result.RIGHT, SettingsLock.attempt(app, PIN));
        assertFalse(SettingsLock.asks(app));
        assertEquals(0, SettingsLock.store(app).getInt(SettingsLock.MISSES, -1));
        assertEquals(SettingsLock.Result.RIGHT, SettingsLock.attempt(app, PIN));
        assertEquals("The count started over", 1_000, wrongThenWait());
    }

    private long wrongThenWait() {
        SettingsLock.attempt(app, "0000");
        return SettingsLock.waitLeft(app);
    }

    @Test public void everyWayIntoSettingsAsksFirstAndOpensWhereItWasHeaded() {
        // The app drawer entry is an alias of the settings screen, as the manifest has it.
        android.content.pm.ActivityInfo alias = new android.content.pm.ActivityInfo();
        alias.packageName = app.getPackageName();
        alias.name = SettingsActivity.DRAWER_ALIAS;
        alias.targetActivity = SettingsActivity.class.getName();
        alias.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).addOrUpdateActivity(alias);
        SettingsLock.set(app, PIN);
        Map<String, Intent> ways = Map.of(
            "Menu tab row, logo long press and shortcut", HostScreens.intentFor(app, HostScreens.SETTINGS),
            "App drawer entry", SettingsReopen.asDrawerLaunch(new Intent(app, SettingsActivity.class)),
            "Reopen after a restart", new Intent(app, SettingsActivity.class).putExtra(SettingsReopen.EXTRA, "privacy"),
            "Link to a category", new Intent(app, SettingsActivity.class).putExtra(SettingsActivity.OPEN_EXTRA, "privacy"));
        for (Map.Entry<String, Intent> way : ways.entrySet()) {
            String name = way.getKey();
            SettingsLock.forgetRun();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class, way.getValue()).setup()) {
                View root = screen.get().getWindow().getDecorView();
                assertTrue(name, root.findViewWithTag(SettingsLockRow.GATE).isShown());
                assertNull(name + ": nothing of settings behind it", root.findViewWithTag("home_groups"));
                assertNull(name, root.findViewWithTag("find_control"));
                assertNull(name, root.findViewWithTag("hide_read_receipts"));
                assertEquals("Settings are locked", ((TextView) root.findViewWithTag(SettingsLockRow.TITLE)).getText().toString());
                assertTrue(name, ((TextView) root.findViewWithTag(SettingsLockRow.FORGOT)).getText().toString().contains("clear Messenger's data"));
                unlock(root, PIN);
                assertNull(name, root.findViewWithTag(SettingsLockRow.GATE));
                boolean toPrivacy = name.startsWith("Reopen") || name.startsWith("Link");
                assertTrue(name, root.findViewWithTag(toPrivacy ? "hide_read_receipts" : "home_groups").isShown());
            }
        }
    }

    @Test public void aWrongPinSaysSoAndWaitsBeforeTheNextTry() {
        SettingsLock.set(app, PIN);
        SettingsLock.forgetRun();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            unlock(root, "1357");
            TextView message = root.findViewWithTag(SettingsLockRow.MESSAGE);
            assertTrue(message.isShown());
            assertEquals("That's not it. Try again in 1s.", message.getText().toString());
            Button go = root.findViewWithTag(SettingsLockRow.UNLOCK);
            assertFalse("Unlock waits", go.isEnabled());
            assertEquals("", ((EditText) root.findViewWithTag(SettingsLockRow.FIELD)).getText().toString());
            now[0] += 1_000;
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(1));
            assertTrue(go.isEnabled());
            assertEquals("That's not it.", message.getText().toString());
            assertTrue(root.findViewWithTag(SettingsLockRow.GATE).isShown());
            unlock(root, PIN);
            assertNull(root.findViewWithTag(SettingsLockRow.GATE));
        }
        // A wait set before a restart shows as soon as the lock does.
        SettingsLock.forgetRun();
        SettingsLock.attempt(app, "0000");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertFalse(root.findViewWithTag(SettingsLockRow.UNLOCK).isEnabled());
            assertTrue(((TextView) root.findViewWithTag(SettingsLockRow.MESSAGE)).getText().toString().startsWith("Try again in "));
        }
    }

    @Test public void aTurnOrAShortTripDoesntAskAgainButLeavingDoes() {
        SettingsLock.set(app, PIN);
        SettingsLock.forgetRun();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            unlock(root(screen), PIN);
            root(screen).findViewWithTag("category_privacy").performClick();
            // A rotation or a dark mode change remakes the screen, on the same page, without asking.
            screen.recreate();
            assertNull(root(screen).findViewWithTag(SettingsLockRow.GATE));
            assertTrue(root(screen).findViewWithTag("hide_read_receipts").isShown());
            // The screen going off for a minute doesn't ask either.
            screen.pause().stop();
            elapsed[0] += 60_000;
            comeBack(screen);
            assertNull(root(screen).findViewWithTag(SettingsLockRow.GATE));
            // Longer than that does, and opens back on the same page.
            screen.pause().stop();
            elapsed[0] += SettingsLock.AWAY_MS + 1;
            comeBack(screen);
            assertTrue(root(screen).findViewWithTag(SettingsLockRow.GATE).isShown());
            unlock(root(screen), PIN);
            assertTrue(root(screen).findViewWithTag("hide_read_receipts").isShown());
            // Home or Recents locks at once.
            screen.userLeaving().pause().stop();
            comeBack(screen);
            assertTrue(root(screen).findViewWithTag(SettingsLockRow.GATE).isShown());
            unlock(root(screen), PIN);
        }
        // Closing settings locks them too.
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertNull(root(screen).findViewWithTag(SettingsLockRow.GATE));
            screen.get().finish();
            screen.pause().stop().destroy();
        }
        assertTrue(SettingsLock.asks(app));
    }

    @Test public void settingsBroughtBackAfterAndroidStoppedMessengerAskAndKeepTheirPage() {
        SettingsLock.set(app, PIN);
        Bundle saved = new Bundle();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            root(screen).findViewWithTag("category_privacy").performClick();
            screen.saveInstanceState(saved);
        }
        SettingsLock.forgetRun();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup(saved)) {
            assertTrue(root(screen).findViewWithTag(SettingsLockRow.GATE).isShown());
            // Stopped again while it asks: what it was going to show is kept.
            Bundle again = new Bundle();
            screen.saveInstanceState(again);
            assertEquals("privacy", again.getString("page"));
            unlock(root(screen), PIN);
            assertTrue(root(screen).findViewWithTag("hide_read_receipts").isShown());
        }
    }

    @Test public void backOnTheLockLeavesForMessengerAndKeepsItLocked() {
        SettingsLock.set(app, PIN);
        SettingsLock.forgetRun();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().onBackPressed();
            assertTrue(screen.get().isFinishing());
        }
        assertTrue(SettingsLock.asks(app));
    }

    @Test public void theMessageLogAndScheduleSheetsDontAsk() {
        SettingsLock.set(app, PIN);
        SettingsLock.forgetRun();
        Intent log = new Intent(app, SettingsActivity.class).putExtra(MessageLogSheet.OPEN_EXTRA, true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, log).setup()) {
            assertNull(root(screen).findViewWithTag(SettingsLockRow.GATE));
        }
        assertTrue("Settings still ask after", SettingsLock.asks(app));
    }

    @Test public void theRowSetsChangesAndTurnsOffTheLockWithUndo() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = root(screen);
            View row = root.findViewWithTag(SettingsLockRow.ROW);
            assertTrue(row.isShown());
            // In the App group, just below Messenger's own App lock.
            android.view.ViewGroup card = (android.view.ViewGroup) row.getParent();
            assertEquals(card.indexOfChild(root.findViewWithTag("app_lock")) + 1, card.indexOfChild(row));
            assertEquals("Off", ((TextView) root.findViewWithTag(SettingsLockRow.STATE)).getText().toString());
            assertEquals("Lock these settings. Off", row.getContentDescription().toString());
            row.performClick();
            View sheet = sheet(screen);
            assertTrue(((TextView) sheet.findViewWithTag("dialog_hint")).getText().toString().contains("Clearing Messenger's data"));
            type(sheet, SettingsLockRow.SHEET_NEW, "12");
            type(sheet, SettingsLockRow.SHEET_AGAIN, "12");
            sheet.findViewWithTag(SettingsLockRow.SAVE).performClick();
            assertEquals("Use 4 to 64 characters.", ((TextView) sheet.findViewWithTag(SettingsLockRow.SHEET_PROBLEM)).getText().toString());
            type(sheet, SettingsLockRow.SHEET_NEW, PIN);
            type(sheet, SettingsLockRow.SHEET_AGAIN, "2469");
            sheet.findViewWithTag(SettingsLockRow.SAVE).performClick();
            assertEquals("The two don't match.", ((TextView) sheet.findViewWithTag(SettingsLockRow.SHEET_PROBLEM)).getText().toString());
            assertFalse(SettingsLock.on(app));
            type(sheet, SettingsLockRow.SHEET_AGAIN, PIN);
            sheet.findViewWithTag(SettingsLockRow.SAVE).performClick();
            assertTrue(SettingsLock.on(app));
            assertEquals("Settings lock is on", ShadowToast.getTextOfLatestToast());
            assertEquals("On", ((TextView) root.findViewWithTag(SettingsLockRow.STATE)).getText().toString());
            assertFalse("Whoever set it is already in", SettingsLock.asks(app));
            String first = SettingsLock.saved(app);
            // Turn off acts at once, and Undo brings back the same PIN.
            row.performClick();
            sheet(screen).findViewWithTag(SettingsLockRow.TURN_OFF).performClick();
            assertFalse(SettingsLock.on(app));
            assertEquals("Off", ((TextView) root.findViewWithTag(SettingsLockRow.STATE)).getText().toString());
            Button undo = root.findViewWithTag("undo");
            assertTrue(undo.isShown());
            undo.performClick();
            assertEquals(first, SettingsLock.saved(app));
            assertEquals("On", ((TextView) root.findViewWithTag(SettingsLockRow.STATE)).getText().toString());
            assertTrue(SettingsLock.matches(SettingsLock.saved(app), PIN));
        }
    }

    @Test public void neitherABackupNorCopySetupNorAProblemReportCarriesTheLock() throws Exception {
        Settings.preferences.edit().putBoolean("typing", true).commit();
        SettingsLock.set(app, PIN);
        String stored = SettingsLock.saved(app);
        String hash = stored.substring(stored.lastIndexOf('$') + 1);
        String salt = stored.split("\\$")[2];
        Set<String> installed = new HashSet<>();
        for (String[] spec : SettingsActivity.CONTROLS) installed.add(spec[0]);
        String backup = ChoiceCodec.encode(Settings.preferences, installed);
        String summary = SetupSummary.build(app, new SettingsText(app));
        String report;
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            root(screen).findViewWithTag("report_problem").performClick();
            String url = Shadows.shadowOf(screen.get()).getNextStartedActivity().getDataString();
            report = URLDecoder.decode(url.substring(url.indexOf("body=") + 5), "UTF-8");
        }
        for (String out : new String[] {backup, summary, report}) {
            for (String secret : new String[] {hash, salt, SettingsLock.PREFIX, PIN, SettingsLock.STORE}) assertFalse(out, out.contains(secret));
        }
        assertTrue("The backup still has the choices", backup.contains("typing"));
        // The lock lives in its own store, not with the choices a backup reads and an import writes.
        for (Map.Entry<String, ?> entry : Settings.preferences.getAll().entrySet())
            assertFalse(entry.getKey(), String.valueOf(entry.getValue()).contains(hash));
    }

    /** Back on screen. A lock that asks again remakes the screen, which Android does on its next turn of the main loop. */
    private static void comeBack(ActivityController<SettingsActivity> screen) {
        screen.restart().resume();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static View root(ActivityController<SettingsActivity> screen) {
        return screen.get().getWindow().getDecorView();
    }

    private static View sheet(ActivityController<SettingsActivity> screen) {
        return screen.get().settingsLock.sheet().dialog.getWindow().getDecorView();
    }

    private static void type(View parent, String tag, String words) {
        ((EditText) parent.findViewWithTag(tag)).setText(words);
    }

    private static void unlock(View root, String secret) {
        ((EditText) root.findViewWithTag(SettingsLockRow.FIELD)).setText(secret);
        root.findViewWithTag(SettingsLockRow.UNLOCK).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
