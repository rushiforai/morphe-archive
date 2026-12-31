/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsBackup;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** What Ask assistant keeps (#133), and that a key is in its one file and nowhere else. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AssistantStoreTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String KEY = "sk-store-9c2a7e";

    @Before @After public void forget() {
        file().delete();
        AssistantStore.forgetForTests();
        HookStatus.clear();
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }

    private static File file() {
        return new File(context().getNoBackupFilesDir(), AssistantStore.FILE);
    }

    private static AssistantStore.Service service(String name) {
        return new AssistantStore.Service(name, "https://" + name + ".example.com/v1", "model-" + name, KEY + name);
    }

    private static List<String> names() {
        List<String> names = new ArrayList<>();
        for (AssistantStore.Service each : AssistantStore.services()) names.add(each.name);
        return names;
    }

    private static List<String> promptNames() {
        List<String> names = new ArrayList<>();
        for (AssistantStore.Prompt each : AssistantStore.prompts()) names.add(each.name);
        return names;
    }

    @Test public void thereIsNoServiceUntilOneIsAdded() {
        assertEquals(0, AssistantStore.services().size());
        assertEquals(-1, AssistantStore.using());
        assertNull(AssistantStore.service());
        assertFalse("looking writes nothing", file().exists());
        assertFalse(AssistantStore.use(0));
        assertFalse(AssistantStore.removeService(0));
        assertFalse(AssistantStore.saveService(0, service("a")));
        assertFalse(file().exists());
    }

    @Test public void fiveServicesAreKeptAcrossARestart() {
        for (String name : new String[]{"a", "b", "c", "d", "e"}) assertTrue(name, AssistantStore.saveService(-1, service(name)));
        assertFalse("a sixth has no room", AssistantStore.saveService(-1, service("f")));
        assertEquals("the newest is the one in use", 4, AssistantStore.using());
        assertTrue(AssistantStore.use(1));
        AssistantStore.forgetForTests();
        assertEquals(Arrays.asList("a", "b", "c", "d", "e"), names());
        AssistantStore.Service using = AssistantStore.service();
        assertEquals("b", using.name);
        assertEquals("https://b.example.com/v1", using.address);
        assertEquals("model-b", using.model);
        assertEquals(KEY + "b", using.key);
        assertEquals("b.example.com", using.host());
    }

    @Test public void removingAServiceKeepsTheRightOneInUse() {
        for (String name : new String[]{"a", "b", "c"}) AssistantStore.saveService(-1, service(name));
        assertTrue(AssistantStore.removeService(0));
        assertEquals("c", AssistantStore.service().name);
        assertTrue("its key goes with it", !text().contains(KEY + "a") && text().contains(KEY + "c"));
        assertTrue(AssistantStore.removeService(1));
        assertEquals("the first left takes over", "b", AssistantStore.service().name);
        assertTrue(AssistantStore.removeService(0));
        assertNull(AssistantStore.service());
        assertFalse(text().contains(KEY));
    }

    private static String text() {
        try {
            return new String(Files.readAllBytes(file().toPath()), StandardCharsets.UTF_8);
        } catch (java.io.IOException unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    @Test public void theKeyIsInOneFileOutsideEveryBackupAndSettingsFile() throws Exception {
        assertTrue(AssistantStore.saveService(-1, service("a")));
        Settings.MESSAGE_MENU_ASSISTANT.save(true);
        try {
            assertFalse(SettingsBackup.create().contains(KEY));
            assertFalse(String.join("\n", HookStatus.report()).contains(KEY));
            assertFalse(AssistantStore.service() + " " + AssistantStore.services(), (AssistantStore.service() + " " + AssistantStore.services()).contains("example.com"));
            List<String> holding = new ArrayList<>();
            File root = context().getNoBackupFilesDir().getParentFile();
            try (Stream<java.nio.file.Path> all = Files.walk(root.toPath())) {
                for (java.nio.file.Path each : (Iterable<java.nio.file.Path>) all.filter(Files::isRegularFile)::iterator) {
                    if (new String(Files.readAllBytes(each), StandardCharsets.ISO_8859_1).contains(KEY)) holding.add(each.getFileName().toString());
                }
            }
            assertEquals(Arrays.asList(AssistantStore.FILE), holding);
            assertEquals("Android's backups leave this folder out", "no_backup", file().getParentFile().getName());
        } finally {
            Settings.MESSAGE_MENU_ASSISTANT.resetToDefault();
        }
    }

    /**
     * The key is sealed with a Keystore key in the file, like the other secrets, and one saved
     * before that is sealed the first time it's read. A sealed key that won't open stays as it was
     * written while the rest changes, so a lost Keystore key doesn't also lose the file's copy.
     */
    @Test public void theKeyIsSealedInTheFile() throws Exception {
        SecretPrefs.Keys real = SecretPrefs.keys;
        SecretPrefs.keys = new SecretPrefsTest.SoftwareKeys();
        try {
            assertTrue(AssistantStore.saveService(-1, service("a")));
            assertFalse("no key in the clear", text().contains(KEY));
            AssistantStore.forgetForTests();
            assertEquals(KEY + "a", AssistantStore.service().key);

            Files.write(file().toPath(), ("{\"services\":[{\"name\":\"b\",\"address\":\"https://b.example.com/v1\","
                    + "\"model\":\"m\",\"api_key\":\"" + KEY + "b\"}],\"using\":0}").getBytes(StandardCharsets.UTF_8));
            AssistantStore.forgetForTests();
            assertEquals("a key from before reads as it was", KEY + "b", AssistantStore.service().key);
            assertFalse("and is sealed as it's read", text().contains(KEY));

            String sealed = savedKey();
            SecretPrefs.keys = new SecretPrefsTest.SoftwareKeys();
            AssistantStore.forgetForTests();
            assertEquals("a key that won't open reads as none", "", AssistantStore.service().key);
            assertTrue(AssistantStore.savePrompt(-1, new AssistantStore.Prompt("p", "text")));
            assertTrue(AssistantStore.saveService(0, new AssistantStore.Service("b2", "https://b.example.com/v1", "m", "")));
            assertEquals("its sealed copy stays", sealed, savedKey());
            assertEquals("b2", AssistantStore.service().name);
            assertTrue(AssistantStore.saveService(0, new AssistantStore.Service("b2", "https://b.example.com/v1", "m", KEY + "new")));
            assertNotEquals("a new key replaces it", sealed, savedKey());
            AssistantStore.forgetForTests();
            assertEquals(KEY + "new", AssistantStore.service().key);
        } finally {
            SecretPrefs.keys = real;
        }
    }

    private static String savedKey() throws Exception {
        return new org.json.JSONObject(text()).getJSONArray("services").getJSONObject(0).getString("api_key");
    }

    @Test public void aWriteThatFailsChangesNothing() throws Exception {
        assertTrue(AssistantStore.saveService(-1, service("a")));
        File blocked = new File(file().getPath() + ".new");
        assertTrue(new File(blocked, "in the way").mkdirs());
        try {
            assertFalse(AssistantStore.saveService(-1, service("b")));
            assertEquals("what's on screen is what a restart finds", Arrays.asList("a"), names());
            assertFalse(AssistantStore.removePrompt(0));
            assertEquals(3, AssistantStore.prompts().size());
            AssistantStore.forgetForTests();
            assertEquals(Arrays.asList("a"), names());
        } finally {
            assertTrue(new File(blocked, "in the way").delete() && blocked.delete());
        }
    }

    @Test public void aDamagedFileReadsAsNothingAndIsNotQuoted() throws Exception {
        Files.write(file().toPath(), ("{\"services\":[{\"api_key\":\"" + KEY).getBytes(StandardCharsets.UTF_8));
        assertNull(AssistantStore.service());
        assertEquals(3, AssistantStore.prompts().size());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("assistant settings unreadable"));
        assertFalse(report.contains(KEY));
    }

    @Test public void thePromptsStartWithThreeAndArePlainListsAfterThat() {
        assertEquals(Arrays.asList("Summarize", "Explain", "Fact-check"), promptNames());
        assertTrue(AssistantStore.savePrompt(-1, new AssistantStore.Prompt(" Translate to Dutch ", " Translate. ")));
        assertEquals("Translate to Dutch", AssistantStore.prompts().get(3).name);
        assertEquals("Translate.", AssistantStore.prompts().get(3).text);
        assertTrue(AssistantStore.savePrompt(0, new AssistantStore.Prompt("Sum up", "Short.")));
        assertTrue(AssistantStore.removePrompt(1));
        AssistantStore.forgetForTests();
        assertEquals(Arrays.asList("Sum up", "Fact-check", "Translate to Dutch"), promptNames());
        while (AssistantStore.prompts().size() < AssistantStore.MAX_PROMPTS) assertTrue(AssistantStore.savePrompt(-1, new AssistantStore.Prompt("n", "t")));
        assertFalse(AssistantStore.savePrompt(-1, new AssistantStore.Prompt("n", "t")));
        assertFalse(AssistantStore.savePrompt(AssistantStore.MAX_PROMPTS, new AssistantStore.Prompt("n", "t")));
        for (int left = AssistantStore.MAX_PROMPTS; left > 0; left--) assertTrue(AssistantStore.removePrompt(0));
        assertEquals("an empty list would leave the item with nothing to open", Arrays.asList("Summarize", "Explain", "Fact-check"), promptNames());
    }

    @Test @Config(qualifiers = "de") public void theStartersFollowTheLanguageUntilOneIsChanged() {
        assertEquals("Faktencheck", promptNames().get(2));
        assertTrue(AssistantStore.removePrompt(0));
        RuntimeEnvironment.setQualifiers("en-rUS");
        assertEquals("theirs from then on", "Faktencheck", promptNames().get(1));
    }

    @Test public void theNoticeIsPerAddress() {
        AssistantStore.Service first = service("a"), second = service("b");
        AssistantStore.saveService(-1, first);
        assertFalse(AssistantStore.told(first, false));
        assertTrue(AssistantStore.markTold(first, false));
        assertTrue(AssistantStore.told(first, false));
        assertFalse("another address says it again", AssistantStore.told(second, false));
        assertTrue("a new name or key at the same address doesn't",
                AssistantStore.told(new AssistantStore.Service("renamed", first.address, "other", "other"), false));
        AssistantStore.forgetForTests();
        assertTrue("a restart remembers", AssistantStore.told(first, false));
        AssistantStore.saveService(0, second);
        AssistantStore.markTold(second, false);
        assertFalse("an address that's gone is forgotten", AssistantStore.told(first, false));
    }

    @Test public void picturesAndFilesHaveANoticeOfTheirOwn() {
        AssistantStore.Service first = service("a"), second = service("b");
        AssistantStore.saveService(-1, first);
        AssistantStore.markTold(first, false);
        assertFalse("text was all it said", AssistantStore.told(first, true));
        assertTrue(AssistantStore.markTold(first, true));
        AssistantStore.markTold(first, false);
        AssistantStore.forgetForTests();
        assertTrue("both are remembered", AssistantStore.told(first, false) && AssistantStore.told(first, true));
        AssistantStore.saveService(0, second);
        assertTrue(AssistantStore.markTold(second, true));
        assertTrue("the longer notice covers text", AssistantStore.told(second, false));
        assertFalse("an address that's gone is forgotten", AssistantStore.told(first, false) || AssistantStore.told(first, true));
    }

    private static AssistantStore.Service hearing(String name, String voiceModel) {
        return new AssistantStore.Service(name, "https://" + name + ".example.com/v1", "model-" + name, KEY + name, voiceModel);
    }

    @Test public void theVoiceModelIsKeptAndTheOneInUseReadsVoiceMessagesWhenItCan() {
        assertNull(AssistantStore.voiceService());
        AssistantStore.saveService(-1, service("a"));
        assertNull("it has no voice model", AssistantStore.voiceService());
        assertFalse("nothing is written for one without", text().contains("voice_model"));
        AssistantStore.saveService(-1, hearing("b", " hears-b "));
        AssistantStore.saveService(-1, hearing("c", "hears-c"));
        AssistantStore.forgetForTests();
        assertEquals("", AssistantStore.services().get(0).voiceModel);
        assertEquals("hears-b", AssistantStore.services().get(1).voiceModel);
        assertEquals("the one in use", "c", AssistantStore.voiceService().name);
        AssistantStore.use(0);
        assertEquals("the first that can, when the one in use can't", "b", AssistantStore.voiceService().name);
        AssistantStore.saveService(1, service("b"));
        assertEquals("c", AssistantStore.voiceService().name);
        AssistantStore.removeService(2);
        assertNull(AssistantStore.voiceService());
    }

    @Test public void voiceMessagesHaveANoticeOfTheirOwnPerAddress() {
        AssistantStore.Service first = hearing("a", "v"), second = hearing("b", "v");
        AssistantStore.saveService(-1, first);
        AssistantStore.markTold(first, true);
        assertFalse("text and pictures were all it said", AssistantStore.toldOfSound(first));
        assertTrue(AssistantStore.markToldOfSound(first));
        AssistantStore.markTold(first, false);
        AssistantStore.forgetForTests();
        assertTrue("a restart remembers", AssistantStore.toldOfSound(first));
        assertTrue("and what else it said", AssistantStore.told(first, true));
        assertFalse("another address says it again", AssistantStore.toldOfSound(second));
        AssistantStore.saveService(-1, second);
        assertTrue(AssistantStore.markToldOfSound(second));
        assertFalse("it says nothing of text", AssistantStore.told(second, false));
        assertTrue(AssistantStore.toldOfSound(first));
        AssistantStore.removeService(0);
        AssistantStore.markToldOfSound(second);
        assertFalse("an address that's gone is forgotten", AssistantStore.toldOfSound(first));
    }

    @Test public void unreadPartsHaveANoticeOfTheirOwnPerAddress() {
        AssistantStore.Service first = hearing("a", "v"), second = hearing("b", "v");
        AssistantStore.saveService(-1, first);
        AssistantStore.markTold(first, true);
        AssistantStore.markToldOfSound(first);
        assertFalse("picked messages and voice were all it said", AssistantStore.toldOfUnread(first));
        assertTrue(AssistantStore.markToldOfUnread(first));
        AssistantStore.forgetForTests();
        assertTrue("a restart remembers", AssistantStore.toldOfUnread(first));
        assertTrue("and what else it said", AssistantStore.told(first, true) && AssistantStore.toldOfSound(first));
        assertFalse("another address says it again", AssistantStore.toldOfUnread(second));
        AssistantStore.saveService(-1, second);
        assertTrue(AssistantStore.markToldOfUnread(second));
        assertFalse("it says nothing of picked messages", AssistantStore.told(second, false));
        assertFalse("or of voice", AssistantStore.toldOfSound(second));
        AssistantStore.removeService(0);
        AssistantStore.markToldOfUnread(second);
        assertFalse("an address that's gone is forgotten", AssistantStore.toldOfUnread(first));
    }
}
