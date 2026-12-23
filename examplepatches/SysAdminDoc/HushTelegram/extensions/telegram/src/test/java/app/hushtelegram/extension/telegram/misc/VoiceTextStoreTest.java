/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Looper;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import java.util.Collections;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/** The phone's own table of read voice messages (#124): what it keeps, for how long, and what a wipe leaves. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class VoiceTextStoreTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final VoiceTextStore.Key ONE = new VoiceTextStore.Key(-100123L, 7, 9_000_000_001L);
    private static final VoiceTextStore.Key TWO = new VoiceTextStore.Key(42L, 7, 9_000_000_002L);

    private Context context;

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        clear();
    }

    @After public void clear() throws Exception {
        settle();
        VoiceTextStore.forgetAll(RuntimeEnvironment.getApplication());
        VoiceTextStore.restartForTests();
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private void restart() throws Exception {
        settle();
        VoiceTextStore.restartForTests();
        VoiceTextStore.load(() -> {});
        settle();
    }

    @Test public void aTextIsFoundByItsChatItsMessageAndItsSound() throws Exception {
        VoiceTextStore.keep(ONE, "first", false);
        VoiceTextStore.keep(TWO, "second", false);
        assertEquals("at once, before the table is written", "first", VoiceTextStore.text(ONE));
        restart();
        assertEquals("first", VoiceTextStore.text(ONE));
        assertEquals("second", VoiceTextStore.text(TWO));
        assertNull("the same number in another chat", VoiceTextStore.text(new VoiceTextStore.Key(43L, 7, ONE.sound)));
        assertNull("another account's message with the same numbers", VoiceTextStore.text(new VoiceTextStore.Key(ONE.dialog, ONE.message, 5L)));
        assertNull(VoiceTextStore.text(null));
    }

    @Test public void aNewReadingTakesTheOldOnesPlaceAndRemoveTakesOnlyItsOwn() throws Exception {
        VoiceTextStore.keep(ONE, "first try", false);
        VoiceTextStore.keep(TWO, "other", false);
        VoiceTextStore.keep(ONE, "second try", false);
        restart();
        assertEquals("second try", VoiceTextStore.text(ONE));
        VoiceTextStore.remove(ONE);
        assertNull(VoiceTextStore.text(ONE));
        restart();
        assertNull(VoiceTextStore.text(ONE));
        assertEquals("other", VoiceTextStore.text(TWO));
    }

    @Test public void whoReadItIsKeptWithTheText() throws Exception {
        VoiceTextStore.keep(ONE, "by the service", false, true);
        VoiceTextStore.keep(TWO, "by the phone", false);
        assertTrue(VoiceTextStore.byService(ONE));
        assertFalse(VoiceTextStore.byService(TWO) || VoiceTextStore.byService(null));
        restart();
        assertTrue(VoiceTextStore.byService(ONE));
        assertFalse(VoiceTextStore.byService(TWO));
        VoiceTextStore.keep(ONE, "by the phone now", false);
        assertFalse(VoiceTextStore.byService(ONE));
        restart();
        assertEquals("by the phone now", VoiceTextStore.text(ONE));
        assertFalse(VoiceTextStore.byService(ONE));
        VoiceTextStore.keep(ONE, "by the service again", false, true);
        VoiceTextStore.remove(ONE);
        assertFalse(VoiceTextStore.byService(ONE));
        VoiceTextStore.keep(TWO, "by the service", false, true);
        VoiceTextStore.forgetAll(context);
        assertFalse(VoiceTextStore.byService(TWO));
    }

    /** The table 0.0.29 made has no column for who read it. Its texts stay, and the older app can still use the file after. */
    @Test public void aTableFromAnOlderBuildKeepsItsTexts() throws Exception {
        java.io.File file = context.getDatabasePath(VoiceTextStore.NAME);
        assertTrue(file.getParentFile().isDirectory() || file.getParentFile().mkdirs());
        String columns = " (dialog, message, sound, text, made) VALUES (?, ?, ?, ?, ?)";
        try (SQLiteDatabase table = SQLiteDatabase.openOrCreateDatabase(file, null)) {
            table.execSQL("CREATE TABLE " + VoiceTextStore.TABLE + " (dialog INTEGER NOT NULL, message INTEGER NOT NULL, sound INTEGER NOT NULL, "
                    + "text TEXT NOT NULL, made INTEGER NOT NULL, PRIMARY KEY (dialog, message, sound))");
            table.execSQL("INSERT INTO " + VoiceTextStore.TABLE + columns, new Object[] {ONE.dialog, ONE.message, ONE.sound, "from before", System.currentTimeMillis()});
            table.setVersion(1);
        }
        restart();
        assertEquals("from before", VoiceTextStore.text(ONE));
        assertFalse(VoiceTextStore.byService(ONE));
        VoiceTextStore.keep(TWO, "new", false, true);
        restart();
        assertEquals("from before", VoiceTextStore.text(ONE));
        assertTrue(VoiceTextStore.byService(TWO));
        try (SQLiteDatabase table = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            assertEquals("an older app refuses a newer version", 1, table.getVersion());
            table.execSQL("INSERT OR REPLACE INTO " + VoiceTextStore.TABLE + columns, new Object[] {TWO.dialog, TWO.message, TWO.sound, "old app", System.currentTimeMillis()});
        }
        restart();
        assertEquals("old app", VoiceTextStore.text(TWO));
        assertFalse(VoiceTextStore.byService(TWO));
    }

    @Test public void lookingMakesNoFileAndASecretChatsTextNeverReachesOne() throws Exception {
        restart();
        VoiceTextStore.keep(ONE, "between us", true);
        settle();
        assertEquals("between us", VoiceTextStore.text(ONE));
        assertFalse(context.getDatabasePath(VoiceTextStore.NAME).exists());
        restart();
        assertNull(VoiceTextStore.text(ONE));
    }

    @Test public void textsGoAfterNinetyDays() throws Exception {
        VoiceTextStore.keep(ONE, "old", false);
        settle();
        long now = System.currentTimeMillis();
        assertEquals("old", VoiceTextStore.read(context, now + VoiceTextStore.KEPT_MILLIS - 60_000).get(ONE));
        assertEquals(Collections.emptyMap(), VoiceTextStore.read(context, now + VoiceTextStore.KEPT_MILLIS + 60_000));
        assertEquals("deleted, not just skipped", Collections.emptyMap(), VoiceTextStore.read(context, now));
    }

    @Test public void theOldestGoOnceThereAreTooMany() throws Exception {
        VoiceTextStore.keep(ONE, "newest", false);
        settle();
        long now = System.currentTimeMillis();
        try (SQLiteDatabase table = SQLiteDatabase.openDatabase(context.getDatabasePath(VoiceTextStore.NAME).getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            table.beginTransaction();
            for (int i = 1; i <= VoiceTextStore.MOST; i++) {
                table.execSQL("INSERT INTO " + VoiceTextStore.TABLE + " (dialog, message, sound, text, made) VALUES (5, ?, 6, 'text', ?)",
                        new Object[] {i, now - 1000L * i});
            }
            table.setTransactionSuccessful();
            table.endTransaction();
        }
        java.util.Map<VoiceTextStore.Key, String> left = VoiceTextStore.read(context, now);
        assertEquals(VoiceTextStore.MOST, left.size());
        assertEquals("newest", left.get(ONE));
        assertNull("the oldest one", left.get(new VoiceTextStore.Key(5, VoiceTextStore.MOST, 6)));
        assertNotNull(left.get(new VoiceTextStore.Key(5, VoiceTextStore.MOST - 1, 6)));
    }

    @Test public void aWipeLeavesNothingInMemoryOrOnThePhoneAndALateSaveCantBringItBack() throws Exception {
        VoiceTextStore.keep(ONE, "gone soon", false);
        settle();
        assertTrue(context.getDatabasePath(VoiceTextStore.NAME).exists());
        java.util.concurrent.CountDownLatch hold = new java.util.concurrent.CountDownLatch(1);
        Utils.runInOrderOnBackgroundThread(() -> {
            try {
                hold.await();
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            }
        });
        VoiceTextStore.keep(TWO, "written after the wipe", false);
        VoiceTextStore.forgetAll(context);
        hold.countDown();
        settle();
        assertNull(VoiceTextStore.text(ONE));
        assertNull(VoiceTextStore.text(TWO));
        assertFalse(context.getDatabasePath(VoiceTextStore.NAME).exists());
    }

    @Test public void theCellsAreToldOnlyWhenTextsWereFound() throws Exception {
        int[] told = new int[1];
        VoiceTextStore.load(() -> told[0]++);
        settle();
        assertEquals(0, told[0]);
        VoiceTextStore.keep(ONE, "there", false);
        settle();
        VoiceTextStore.restartForTests();
        VoiceTextStore.load(() -> told[0]++);
        VoiceTextStore.load(() -> told[0]++);
        settle();
        assertEquals("read once", 1, told[0]);
    }
}
