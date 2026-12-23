/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.hushthreads.download.DownloadQuality;
import app.morphe.extension.hushthreads.download.SaveSettings;
import app.morphe.extension.hushthreads.misc.SimRegions;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.FailingStore;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;
import app.morphe.extension.shared.settings.Setting;

/**
 * A later build's new default never changes a setting nobody stored. Each start is played the way
 * Threads runs it: the switches load (onSwitchesLoaded), then Threads' start ends
 * (onThreadsStarted). Code defaults can't change inside one test run, so an earlier build is the
 * receipt it left: one naming a different default for a setting is a build whose default changed.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SettingsUpgradeTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Asked for inside a test only: naming a family loads every setting, which needs the rule's context first. */
    private static Set<PatchFamily> everyFamily() {
        return EnumSet.allOf(PatchFamily.class);
    }

    @Before
    public void fromDefaults() {
        for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) setting.resetToDefault();
        for (Setting<?> setting : SettingsUpgrade.values().keySet()) setting.resetToDefault();
        PatchFamily.inBuildForTests = everyFamily();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) setting.resetToDefault();
        for (Setting<?> setting : SettingsUpgrade.values().keySet()) setting.resetToDefault();
        PatchFamily.inBuildForTests = null;
    }

    @Test
    public void theReceiptCoversExactlyTheSwitchesSettingsDeclares() {
        assertEquals(new HashSet<>(SettingsUpgrade.declaredSwitches(Settings.class)),
                SettingsUpgrade.switches().keySet());
        Set<BooleanSetting> filed = new HashSet<>(SettingsBackup.ALLOWLIST);
        filed.add(Settings.CHECK_FOR_RELEASES);
        assertEquals("a switch that isn't a person's choice is in the receipt", filed, SettingsUpgrade.switches().keySet());
        assertEquals("the receipt and a settings file disagree on what else a person chooses",
                new HashSet<>(SettingsBackup.VALUE_ALLOWLIST), SettingsUpgrade.values().keySet());
    }

    /**
     * The text file switches came after Save photos and videos. An install whose last receipt had
     * Save without them starts them off and stores nothing for them, and the receipt names them
     * from then on, so a later default can't turn them on either.
     */
    @Test
    public void theTextFileSwitchesStartOffForAnInstallThatHadSave() {
        Map<String, Boolean> earlier = todaysDefaults();
        List<BooleanSetting> added = Arrays.asList(Settings.SAVE_POST_AUTHOR, Settings.SAVE_POST_TEXT,
                Settings.SAVE_POST_LIKES, Settings.SAVE_POST_REPLIES);
        for (BooleanSetting setting : added) earlier.remove(setting.key);
        writeReceipt(everyFamily(), earlier);

        start(everyFamily());

        for (BooleanSetting setting : added) {
            assertTrue(setting.key + " isn't one of Save's switches", PatchFamily.SAVE_MEDIA.switches.contains(setting));
            assertFalse(setting.key + " starts on", setting.defaultValue);
            assertFalse(setting.key + " was stored", store().contains(setting.key));
            assertFalse(setting.key, setting.savedValue());
            assertEquals(setting.key, Boolean.FALSE, receipt().defaults.get(setting.key));
        }
    }

    /** No receipt: nothing is guessed, and the receipt starts from this build. */
    @Test
    public void anInstallWithNoReceiptKeepsTodaysDefaultsAndStartsOne() {
        assertTrue(Settings.HIDE_ADS.save(false));
        Map<String, ?> before = new HashMap<>(store().getAll());

        start(everyFamily());

        Map<String, Object> after = new HashMap<>(store().getAll());
        assertNotNull("no receipt was kept", after.remove(SettingsUpgrade.RECEIPT));
        assertEquals("a switch was saved without a receipt to go on", before, after);
        assertFalse(Settings.HIDE_ADS.savedValue());
        SettingsUpgrade.Receipt receipt = receipt();
        assertEquals(everyFamily().size(), receipt.families.size());
        for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) {
            assertEquals(setting.key, setting.defaultValue, receipt.defaults.get(setting.key));
        }
        assertEquals(todaysValues(), receipt.values);
        assertTrue("the receipt for every family is past its bound",
                receiptText().getBytes(StandardCharsets.UTF_8).length < SettingsUpgrade.MAX_BYTES / 2);
    }

    /**
     * A default that went from off to on, and one that went from on to off, both keep the earlier
     * value for a switch nobody stored. A stored switch stays as stored either way.
     */
    @Test
    public void aChangedDefaultKeepsTheEarlierOneBothWays() {
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.HIDE_ADS.key, false);                // on today
        earlier.put(Settings.PURE_BLACK.key, true);               // off today
        earlier.put(Settings.SANITIZE_SHARING_LINKS.key, false);  // on today, stored on below
        writeReceipt(everyFamily(), earlier);
        store().edit().putBoolean(Settings.SANITIZE_SHARING_LINKS.key, true).commit();
        assertTrue(Settings.DISABLE_ANALYTICS.save(false));

        start(everyFamily());

        assertStored(Settings.HIDE_ADS, false);
        assertStored(Settings.PURE_BLACK, true);
        assertStored(Settings.SANITIZE_SHARING_LINKS, true);
        assertStored(Settings.DISABLE_ANALYTICS, false);
        assertFalse(store().contains(Settings.HIDE_SUGGESTED_USERS.key));
        assertEquals("the receipt still names the earlier default", todaysDefaults(), receipt().defaults);
    }

    /**
     * The settings that aren't switches keep their earlier default the same way, a choice, a number
     * and a text alike. One the person stored stays as stored.
     */
    @Test
    public void aChangedDefaultKeepsTheEarlierValueOfASettingThatIsntASwitch() {
        Map<String, String> earlier = todaysValues();
        earlier.put(SaveSettings.DOWNLOAD_QUALITY.key, DownloadQuality.P720.name());
        earlier.put(SaveSettings.REPLY_LIMIT.key, "25");
        earlier.put(SaveSettings.SAVE_FOLDER.key, "Earlier folder");
        earlier.put(SimRegions.REGION.key, "de");
        writeReceipt(everyFamily(), todaysDefaults(), earlier);
        assertTrue(SimRegions.REGION.save("fr"));

        start(everyFamily());

        assertEquals(DownloadQuality.P720, SaveSettings.DOWNLOAD_QUALITY.savedValue());
        assertEquals("P720", store().getString(SaveSettings.DOWNLOAD_QUALITY.key, null));
        assertEquals(25, (int) SaveSettings.REPLY_LIMIT.savedValue());
        assertEquals("25", store().getString(SaveSettings.REPLY_LIMIT.key, null));
        assertEquals("Earlier folder", SaveSettings.SAVE_FOLDER.savedValue());
        assertEquals("Earlier folder", store().getString(SaveSettings.SAVE_FOLDER.key, null));
        assertEquals("fr", SimRegions.REGION.savedValue());
        assertFalse("an unchanged default was stored", store().contains(SaveSettings.FILENAME_TEMPLATE.key));
        assertEquals("the receipt still names the earlier defaults", todaysValues(), receipt().values);
        assertEquals(todaysDefaults(), receipt().defaults);

        // Taking today's default by hand afterwards sticks.
        assertTrue(SaveSettings.REPLY_LIMIT.save(SaveSettings.REPLY_LIMIT.defaultValue));
        start(everyFamily());
        assertEquals(SaveSettings.REPLY_LIMIT.defaultValue, SaveSettings.REPLY_LIMIT.savedValue());
    }

    /**
     * 0.0.20's receipt names the switches alone. Nothing is guessed for the rest, the switches'
     * earlier defaults still count, and the receipt names the rest from then on.
     */
    @Test
    public void aReceiptWithoutTheOtherSettingsStillKeepsTheSwitches() throws Exception {
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.PURE_BLACK.key, true);
        JSONObject root = receiptJson(everyFamily(), earlier);
        assertNotNull("the receipt had no such part to leave out", root.remove(SettingsUpgrade.VALUES_NAME));
        store().edit().putString(SettingsUpgrade.RECEIPT, root.toString()).commit();

        start(everyFamily());

        assertStored(Settings.PURE_BLACK, true);
        for (Setting<?> setting : SettingsUpgrade.values().keySet()) {
            assertFalse(setting.key + " was stored", store().contains(setting.key));
        }
        assertEquals(todaysValues(), receipt().values);
    }

    /** A choice or a number this build can't hold isn't stored, and the others still are. */
    @Test
    public void anEarlierValueThisBuildCantHoldIsLeftOut() {
        Map<String, String> earlier = todaysValues();
        earlier.put(SaveSettings.DOWNLOAD_QUALITY.key, "P1440");
        earlier.put(SaveSettings.REPLY_DEPTH.key, "deep");
        earlier.put(SaveSettings.SAVE_FOLDER.key, "Earlier folder");
        writeReceipt(everyFamily(), todaysDefaults(), earlier);

        start(everyFamily());

        assertFalse(store().contains(SaveSettings.DOWNLOAD_QUALITY.key));
        assertFalse(store().contains(SaveSettings.REPLY_DEPTH.key));
        assertEquals("Earlier folder", store().getString(SaveSettings.SAVE_FOLDER.key, null));
        assertEquals(todaysValues(), receipt().values);
    }

    /** A setting whose patches no build here carried starts on the new build's default. */
    @Test
    public void aSettingWhosePatchesNoBuildHadIsntInTheReceipt() {
        Set<PatchFamily> without = EnumSet.allOf(PatchFamily.class);
        without.remove(PatchFamily.SPOOF_SIM_REGION);
        without.remove(PatchFamily.FILTER_COMMENTS);
        start(without);
        Map<String, String> expected = todaysValues();
        expected.remove(SimRegions.REGION.key);
        assertEquals("the word list is Filter feed posts' too", expected, receipt().values);

        // Left out later, it stays known.
        start(everyFamily());
        assertEquals(todaysValues(), receipt().values);
        start(without);
        assertEquals(todaysValues(), receipt().values);
    }

    /** A value commit that fails changes nothing and keeps the receipt, and the next start finishes. */
    @Test
    public void anInterruptedValueUpgradeIsFinishedByTheNextStart() {
        for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.COMMIT_THROWS,
                FailingStore.Fault.LOST, FailingStore.Fault.EDIT_THROWS, FailingStore.Fault.STAGE_THROWS}) {
            store().edit().clear().commit();
            SaveSettings.REPLY_LIMIT.resetToDefault();
            Map<String, String> earlier = todaysValues();
            earlier.put(SaveSettings.REPLY_LIMIT.key, "25");
            writeReceipt(everyFamily(), todaysDefaults(), earlier);
            String receipt = receiptText();

            try (FailingStore ignored = FailingStore.install(fault)) {
                start(everyFamily());
            }
            assertFalse(fault + " saved the setting", store().contains(SaveSettings.REPLY_LIMIT.key));
            assertEquals(fault + " changed the running value",
                    SaveSettings.REPLY_LIMIT.defaultValue, SaveSettings.REPLY_LIMIT.savedValue());
            assertEquals(fault + " replaced the receipt the next start needs", receipt, receiptText());

            start(everyFamily());
            assertEquals(fault.name(), 25, (int) SaveSettings.REPLY_LIMIT.savedValue());
            assertEquals(todaysValues(), receipt().values);
        }

        // The value lands and the full receipt doesn't: today's default, taken by hand, still sticks.
        store().edit().clear().commit();
        SaveSettings.REPLY_LIMIT.resetToDefault();
        Set<PatchFamily> earlierBuild = EnumSet.allOf(PatchFamily.class);
        earlierBuild.remove(PatchFamily.PURE_BLACK);
        Map<String, String> earlier = todaysValues();
        earlier.put(SaveSettings.REPLY_LIMIT.key, "25");
        writeReceipt(earlierBuild, todaysDefaults(), earlier);
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE, FailingStore.Fault.COMMIT_THROWS)) {
            start(everyFamily());
        }
        assertEquals("25", store().getString(SaveSettings.REPLY_LIMIT.key, null));
        assertEquals("the failed receipt commit still replaced the families", earlierBuild.size(), receipt().families.size());
        assertTrue(SaveSettings.REPLY_LIMIT.save(SaveSettings.REPLY_LIMIT.defaultValue));
        start(everyFamily());
        assertFalse("the earlier value came back over the person's choice", store().contains(SaveSettings.REPLY_LIMIT.key));
        assertEquals(everyFamily().size(), receipt().families.size());
    }

    /** A second start of the same build finds nothing to do and opens no editor. */
    @Test
    public void repeatedStartsWriteNothing() {
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.PURE_BLACK.key, true);
        writeReceipt(everyFamily(), earlier);
        start(everyFamily());
        Map<String, ?> settled = new HashMap<>(store().getAll());

        try (FailingStore store = FailingStore.install(FailingStore.Fault.EDIT_THROWS)) {
            start(everyFamily());
            start(everyFamily());
            assertEquals("a repeated start opened an editor", 0, store.editors.get());
        }
        assertEquals(settled, store().getAll());
        assertTrue(Settings.PURE_BLACK.savedValue());
    }

    /**
     * A family no build on this phone carried isn't in the receipt, so its switch starts on the
     * new build's default when the family arrives. A switch new to the receipt does the same.
     */
    @Test
    public void aFamilyOrSwitchNoBuildHadGetsTheNewDefault() {
        Set<PatchFamily> without = EnumSet.allOf(PatchFamily.class);
        without.remove(PatchFamily.PURE_BLACK);
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.remove(Settings.PURE_BLACK.key);
        earlier.remove(Settings.COPY_TEXT.key);
        writeReceipt(without, earlier);

        start(without);
        assertFalse("a family this phone never had is in the receipt",
                receipt().defaults.containsKey(Settings.PURE_BLACK.key));
        assertTrue("the entry's own new switch isn't in the receipt",
                receipt().defaults.containsKey(Settings.COPY_TEXT.key));

        start(everyFamily());
        assertFalse(store().contains(Settings.PURE_BLACK.key));
        assertFalse(store().contains(Settings.COPY_TEXT.key));
        assertEquals(Settings.PURE_BLACK.defaultValue, receipt().defaults.get(Settings.PURE_BLACK.key));
    }

    /**
     * A family a build leaves out stays in the receipt, so its earlier default is still known
     * when a later build brings it back.
     */
    @Test
    public void aFamilyLeftOutAndBroughtBackKeepsItsEarlierDefault() {
        Set<PatchFamily> without = EnumSet.allOf(PatchFamily.class);
        without.remove(PatchFamily.HIDE_INSTAGRAM_BUTTON);
        without.remove(PatchFamily.VIDEO_AUTOPLAY);
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.HIDE_INSTAGRAM_BUTTON.key, true);
        writeReceipt(everyFamily(), earlier);

        start(without);
        assertStored(Settings.HIDE_INSTAGRAM_BUTTON, true);
        assertTrue("a left-out family's switch fell out of the receipt",
                receipt().defaults.containsKey(Settings.DISABLE_VIDEO_AUTOPLAY.key));
        assertFalse(receipt().families.contains(PatchFamily.VIDEO_AUTOPLAY.name()));

        start(everyFamily());
        assertStored(Settings.HIDE_INSTAGRAM_BUTTON, true);
        assertFalse(store().contains(Settings.DISABLE_VIDEO_AUTOPLAY.key));
        assertTrue(receipt().families.contains(PatchFamily.VIDEO_AUTOPLAY.name()));
    }

    /** Paused or in safe mode, every switch answers off. None of that becomes a saved value. */
    @Test
    public void pauseAndSafeModeDontTurnIntoSavedChoices() {
        for (HushThreadsPause.Reason reason : new HushThreadsPause.Reason[]{
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP}) {
            store().edit().clear().commit();
            for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) setting.resetToDefault();
            Map<String, Boolean> earlier = todaysDefaults();
            earlier.put(Settings.PURE_BLACK.key, true);
            writeReceipt(everyFamily(), earlier);
            assertTrue(Settings.SAVE_MEDIA.save(false));
            PauseForTests.pause(reason);
            try {
                start(everyFamily());
                assertFalse("paused, the switch should answer off", Settings.PURE_BLACK.get());
            } finally {
                PauseForTests.resume();
            }

            Set<String> stored = new HashSet<>(store().getAll().keySet());
            stored.remove(SettingsUpgrade.RECEIPT);
            assertEquals(reason + " stored", new HashSet<>(Arrays.asList(
                    Settings.PURE_BLACK.key, Settings.SAVE_MEDIA.key)), stored);
            assertStored(Settings.PURE_BLACK, true);
            assertStored(Settings.SAVE_MEDIA, false);
            assertTrue(Settings.HIDE_ADS.savedValue());
        }
    }

    /**
     * A commit that fails changes nothing, keeps the receipt it needed and holds the new one back.
     * The next start finishes the job. A receipt commit that fails after the defaults landed is
     * finished the same way, with nothing kept twice.
     */
    @Test
    public void anInterruptedUpgradeChangesNothingAndTheNextStartFinishesIt() {
        for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.COMMIT_THROWS,
                FailingStore.Fault.LOST, FailingStore.Fault.EDIT_THROWS, FailingStore.Fault.STAGE_THROWS}) {
            store().edit().clear().commit();
            for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) setting.resetToDefault();
            Map<String, Boolean> earlier = todaysDefaults();
            earlier.put(Settings.HIDE_ADS.key, false);
            writeReceipt(everyFamily(), earlier);
            String receipt = receiptText();

            try (FailingStore ignored = FailingStore.install(fault)) {
                start(everyFamily());
            }
            assertFalse(fault + " saved the switch", store().contains(Settings.HIDE_ADS.key));
            assertTrue(fault + " changed the running value", Settings.HIDE_ADS.savedValue());
            assertEquals(fault + " replaced the receipt the next start needs", receipt, receiptText());

            start(everyFamily());
            assertStored(Settings.HIDE_ADS, false);
            assertEquals(todaysDefaults(), receipt().defaults);
        }

        // The kept default lands and the full receipt doesn't. The person then turns the switch to
        // today's default, which isn't stored, and the next start mustn't take it back.
        store().edit().clear().commit();
        Settings.HIDE_ADS.resetToDefault();
        Set<PatchFamily> earlierBuild = EnumSet.allOf(PatchFamily.class);
        earlierBuild.remove(PatchFamily.PURE_BLACK);
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.HIDE_ADS.key, false);
        writeReceipt(earlierBuild, earlier);
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE, FailingStore.Fault.COMMIT_THROWS)) {
            start(everyFamily());
        }
        assertStored(Settings.HIDE_ADS, false);
        assertEquals("the failed receipt commit still replaced the families", earlierBuild.size(), receipt().families.size());
        assertEquals(Settings.HIDE_ADS.defaultValue, receipt().defaults.get(Settings.HIDE_ADS.key));
        assertTrue(Settings.HIDE_ADS.save(true));
        assertFalse(store().contains(Settings.HIDE_ADS.key));

        start(everyFamily());
        assertFalse("the earlier default came back over the person's choice", store().contains(Settings.HIDE_ADS.key));
        assertTrue(Settings.HIDE_ADS.savedValue());
        assertEquals(everyFamily().size(), receipt().families.size());
    }

    /**
     * Back to an older build and up again: the older one reads the newer receipt, keeps what it
     * knows and drops what it doesn't, and its own receipt is one the newer build reads. A receipt
     * in a newer shape is read as none.
     */
    @Test
    public void aDowngradeAndReUpgradeKeepEveryChoice() throws Exception {
        Map<String, Boolean> newer = todaysDefaults();
        newer.put(Settings.HIDE_ADS.key, false);
        newer.put("hushthreads_a_later_switch", true);
        JSONObject root = receiptJson(everyFamily(), newer);
        root.getJSONArray(SettingsUpgrade.FAMILIES_NAME).put("A_LATER_FAMILY");
        store().edit().putString(SettingsUpgrade.RECEIPT, root.toString()).commit();

        start(everyFamily());
        assertStored(Settings.HIDE_ADS, false);
        assertFalse(receipt().defaults.containsKey("hushthreads_a_later_switch"));
        assertFalse(receipt().families.contains("A_LATER_FAMILY"));
        assertFalse(store().contains("hushthreads_a_later_switch"));

        // Up again: the newer build's receipt comes back, and the choice is stored by now.
        store().edit().putString(SettingsUpgrade.RECEIPT, root.toString()).commit();
        start(everyFamily());
        assertStored(Settings.HIDE_ADS, false);

        store().edit().clear().commit();
        Settings.HIDE_ADS.resetToDefault();
        JSONObject laterShape = receiptJson(everyFamily(), newer).put(SettingsUpgrade.SCHEMA_NAME, SettingsUpgrade.SCHEMA + 1);
        store().edit().putString(SettingsUpgrade.RECEIPT, laterShape.toString()).commit();
        start(everyFamily());
        assertFalse("a receipt in a newer shape was guessed at", store().contains(Settings.HIDE_ADS.key));
        assertEquals(todaysDefaults(), receipt().defaults);
    }

    /** A receipt this build can't read is never guessed at, and a readable one replaces it. */
    @Test
    public void aReceiptThisBuildCantReadIsntGuessedAt() throws Exception {
        String key = Settings.HIDE_ADS.key;
        String good = receiptJson(everyFamily(), Map.of(key, false)).toString();
        StringBuilder filler = new StringBuilder("\"defaults\":{");
        while (filler.length() <= SettingsUpgrade.MAX_BYTES) filler.append("\"k").append(filler.length()).append("\":true,");
        String huge = good.replace("\"defaults\":{", filler);
        assertTrue("the oversized receipt isn't", huge.length() > SettingsUpgrade.MAX_BYTES);
        String[] unreadable = {
                "not json",
                good.substring(0, good.length() / 2),
                huge,
                "{\"schema\":1,\"families\":[],\"defaults\":{\"" + key + "\":false,\"" + key + "\":false}}",
                "{\"schema\":1,\"families\":[],\"defaults\":{\"" + key + "\":\"false\"}}",
                "{\"schema\":1,\"families\":[1],\"defaults\":{\"" + key + "\":false}}",
                "{\"schema\":\"1\",\"families\":[],\"defaults\":{\"" + key + "\":false}}",
                "{\"schema\":0,\"families\":[],\"defaults\":{\"" + key + "\":false}}",
                "{\"families\":[],\"defaults\":{\"" + key + "\":false}}",
                "{\"schema\":1,\"families\":[],\"defaults\":{\"" + key + "\":false},\"values\":[]}",
                "{\"schema\":1,\"families\":[],\"defaults\":{\"" + key + "\":false},\"values\":{\"k\":1}}",
        };
        assertNotNull("the control receipt isn't readable", SettingsUpgrade.Receipt.parse(good));
        for (String text : unreadable) {
            store().edit().clear().putString(SettingsUpgrade.RECEIPT, text).commit();
            start(everyFamily());
            assertFalse("guessed from " + text, store().contains(key));
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertEquals(todaysDefaults(), receipt().defaults);
        }
        store().edit().clear().putBoolean(SettingsUpgrade.RECEIPT, true).commit();
        start(everyFamily());
        assertFalse(store().contains(key));
        assertEquals(todaysDefaults(), receipt().defaults);
    }

    /** Another of Threads' processes runs on the earlier defaults and writes nothing. */
    @Test
    public void anotherProcessRunsOnTheEarlierDefaultsAndWritesNothing() {
        Map<String, Boolean> earlier = todaysDefaults();
        earlier.put(Settings.HIDE_ADS.key, false);
        writeReceipt(everyFamily(), earlier);
        Map<String, ?> before = new HashMap<>(store().getAll());
        ApplicationInfo info = RuntimeEnvironment.getApplication().getApplicationInfo();
        String mainProcess = info.processName;
        info.processName = RuntimeEnvironment.getApplication().getPackageName() + ":fbns";
        try {
            start(everyFamily());
            assertFalse("the push process doesn't run on the earlier default", Settings.HIDE_ADS.savedValue());
        } finally {
            info.processName = mainProcess;
        }
        assertEquals("another process wrote to the settings store", before, store().getAll());
    }

    /** The receipt is HushThreads' own: a settings file never carries it, and can't write it. */
    @Test
    public void settingsFilesNeitherCarryNorWriteTheReceipt() throws Exception {
        start(everyFamily());
        String receipt = receiptText();
        assertFalse(SettingsBackup.create().contains(SettingsUpgrade.RECEIPT));

        String file = "{\"format\":\"hushthreads-settings\",\"schema\":1,\"settings\":{\""
                + SettingsUpgrade.RECEIPT + "\":true,\"" + Settings.HIDE_ADS.key + "\":false}}";
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(1, snapshot.unknown);
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertEquals(receipt, receiptText());
    }

    // Helpers

    /** One start of the main process: the switches load, then Threads' start ends. */
    private static void start(Set<PatchFamily> build) {
        PatchFamily.inBuildForTests = build;
        SettingsUpgrade.onSwitchesLoaded(Settings.class);
        SettingsUpgrade.onThreadsStarted();
    }

    private static SharedPreferences store() {
        return Setting.preferences.preferences;
    }

    private static Map<String, Boolean> todaysDefaults() {
        Map<String, Boolean> defaults = new LinkedHashMap<>();
        for (BooleanSetting setting : SettingsUpgrade.switches().keySet()) defaults.put(setting.key, setting.defaultValue);
        return defaults;
    }

    private static Map<String, String> todaysValues() {
        Map<String, String> values = new HashMap<>();
        for (Setting<?> setting : SettingsUpgrade.values().keySet()) {
            Object value = setting.defaultValue;
            values.put(setting.key, value instanceof Enum ? ((Enum<?>) value).name() : String.valueOf(value));
        }
        return values;
    }

    private static List<String> names(Set<PatchFamily> build) {
        List<String> names = new ArrayList<>();
        for (PatchFamily family : build) names.add(family.name());
        return names;
    }

    private static JSONObject receiptJson(Set<PatchFamily> build, Map<String, Boolean> defaults) throws Exception {
        return new JSONObject(SettingsUpgrade.Receipt.write(names(build), defaults, Collections.emptyMap()));
    }

    private static void writeReceipt(Set<PatchFamily> build, Map<String, Boolean> defaults) {
        writeReceipt(build, defaults, todaysValues());
    }

    private static void writeReceipt(Set<PatchFamily> build, Map<String, Boolean> defaults, Map<String, String> values) {
        store().edit().putString(SettingsUpgrade.RECEIPT,
                SettingsUpgrade.Receipt.write(names(build), defaults, values)).commit();
    }

    private static String receiptText() {
        return store().getString(SettingsUpgrade.RECEIPT, null);
    }

    private static SettingsUpgrade.Receipt receipt() {
        SettingsUpgrade.Receipt receipt = SettingsUpgrade.Receipt.parse(receiptText());
        assertNotNull("no readable receipt: " + receiptText(), receipt);
        return receipt;
    }

    private static void assertStored(BooleanSetting setting, boolean value) {
        assertTrue(setting.key + " isn't stored", store().contains(setting.key));
        assertEquals(setting.key + " stored", value, store().getBoolean(setting.key, !value));
        assertEquals(setting.key + " running", value, setting.savedValue());
    }
}
