package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/** The settings travel as a file: what goes in, what comes back, what is left out, and a file that isn't one. */
public class BackupTest {
    private final MemoryPreferences stored = new MemoryPreferences();
    private final Context context = mock(Context.class);
    private final ContentResolver resolver = mock(ContentResolver.class);
    private final Uri file = mock(Uri.class);
    private Object before;

    @Before
    public void start() throws ReflectiveOperationException {
        Switches.reset();
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        before = preferences.get(null);
        preferences.set(null, stored);
        when(context.getContentResolver()).thenReturn(resolver);
    }

    @After
    public void stop() throws ReflectiveOperationException {
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, before);
        Switches.reset();
    }

    private static final int[] ALL_SECRETS = {
        Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
        Features.LIST_CHAT_TRANSLATE_DEEPL_KEY,
        Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY,
        Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY,
        Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY,
        Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY,
    };

    @Test
    public void everySettingGoesOutButEverySecretListIsLeftOut() throws Exception {
        assertEquals(6, Backup.LEFT_OUT.length);
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        stored.values.put(Features.CHOICE_KEYS[Features.CHOICE_DANMAKU_CHAT_SPEED], "fast");
        stored.values.put(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE], true);
        stored.values.put(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS], "spoiler\nネタバレ");
        for (int i = 0; i < ALL_SECRETS.length; i++) {
            assertTrue(Features.LIST_SECRET[ALL_SECRETS[i]]);
            stored.values.put(Features.LIST_KEYS[ALL_SECRETS[i]], "secret-value-" + i);
        }
        JSONObject backup = new JSONObject(Backup.current(context));
        assertEquals("ViolaTV", backup.getString("app"));
        assertTrue(backup.getJSONObject("switches").getBoolean(Features.KEYS[Features.DANMAKU_CHAT]));
        assertEquals("fast", backup.getJSONObject("choices").getString(Features.CHOICE_KEYS[Features.CHOICE_DANMAKU_CHAT_SPEED]));
        assertTrue(backup.getJSONObject("checks").getBoolean(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE]));
        assertEquals("ネタバレ", backup.getJSONObject("lists").getJSONArray(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS]).getString(1));
        for (int secret : ALL_SECRETS) {
            assertFalse(backup.getJSONObject("lists").has(Features.LIST_KEYS[secret]));
        }
        assertFalse(backup.toString().contains("secret-value-"));
    }

    @Test
    public void whatTheFileHoldsComesBackAndHooksSeeItAtOnce() throws Exception {
        JSONObject lists = new JSONObject().put(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS],
                new org.json.JSONArray().put(" a ").put("a").put(JSONObject.NULL).put("b"));
        for (int secret : ALL_SECRETS) lists.put(Features.LIST_KEYS[secret], new org.json.JSONArray().put("leaked-" + secret));
        JSONObject backup = new JSONObject().put("app", "ViolaTV").put("paused", true)
                .put("switches", new JSONObject().put(Features.KEYS[Features.DANMAKU_CHAT], true).put("gone.feature", true)
                        .put(Features.KEYS[Features.CHAT_LOOK], "yes"))
                .put("choices", new JSONObject().put(Features.CHOICE_KEYS[Features.CHOICE_DANMAKU_CHAT_SPEED], "slow")
                        .put(Features.CHOICE_KEYS[Features.CHOICE_DANMAKU_CHAT_SIZE], "huge"))
                .put("checks", new JSONObject().put(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP], false))
                .put("lists", lists);
        // One switch, one offered choice, one check and one list: a value of another type or one not offered stays out.
        assertEquals(4, Backup.restore(context, backup.toString()));
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        assertTrue(Settings.paused());
        assertFalse("paused, it does not work", Settings.enabled(Features.DANMAKU_CHAT));
        assertEquals("slow", Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        assertEquals(Features.CHOICE_DEFAULT[Features.CHOICE_DANMAKU_CHAT_SIZE], Settings.choice(Features.CHOICE_DANMAKU_CHAT_SIZE));
        assertFalse(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertEquals(2, Settings.words(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS).length);
        for (int secret : ALL_SECRETS) assertEquals(0, Settings.words(secret).length);
    }

    @Test
    public void aStoredValueOfAnotherTypeGivesNoBackup() {
        // Android's preferences throw when a key holds another type than the one asked for.
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], "yes");
        MemoryPreferences strict = new MemoryPreferences() {
            @Override
            public boolean getBoolean(String key, boolean fallback) {
                if (values.get(key) instanceof String) throw new ClassCastException("a String");
                return super.getBoolean(key, fallback);
            }
        };
        strict.values.putAll(stored.values);
        try {
            Field preferences = Settings.class.getDeclaredField("preferences");
            preferences.setAccessible(true);
            preferences.set(null, strict);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
        assertEquals("", Backup.current(context));
        // Saved to a file, it is empty the same way.
        ByteArrayOutputStream written = new ByteArrayOutputStream();
        try {
            when(resolver.openOutputStream(file)).thenReturn(written);
        } catch (java.io.FileNotFoundException impossible) {
            throw new AssertionError(impossible);
        }
        assertTrue(Backup.save(context, file));
        assertEquals(0, written.size());
    }

    @Test
    public void undoAfterAResetBringsBackAllSixSecretsButNoFileCarriesThem() throws Exception {
        for (int i = 0; i < ALL_SECRETS.length; i++) {
            stored.values.put(Features.LIST_KEYS[ALL_SECRETS[i]], "secret-token-" + i);
        }
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        String before = Backup.current(context);
        assertFalse(before.contains("secret-token-"));
        Settings.reset(context);
        assertTrue(stored.values.isEmpty());
        // Undo: the snapshot of a moment ago comes back whole, with all 6 secret lists restored.
        Backup.restore(context, before);
        for (int i = 0; i < ALL_SECRETS.length; i++) {
            assertEquals("secret-token-" + i, stored.values.get(Features.LIST_KEYS[ALL_SECRETS[i]]));
        }
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        // A file saved holds neither them nor the mark; one read from a file (another phone's mark) brings back nothing.
        ByteArrayOutputStream written = new ByteArrayOutputStream();
        when(resolver.openOutputStream(file)).thenReturn(written);
        assertTrue(Backup.save(context, file));
        String saved = written.toString("UTF-8");
        assertFalse(saved.contains("secret-token-"));
        assertFalse(saved.contains(Backup.MARK));
        stored.values.clear();
        assertTrue(Backup.restore(context, new JSONObject(saved).put(Backup.MARK, "elsewhere").toString()) > 0);
        for (int secret : ALL_SECRETS) assertFalse(stored.values.containsKey(Features.LIST_KEYS[secret]));
        // Only the last few snapshots are kept.
        for (int i = 0; i <= Backup.UNDOS; i++) Backup.current(context);
        assertEquals(Backup.UNDOS, Backup.SECRETS.size());
    }

    @Test
    public void theKeptProxyAndKeyGoOnceUndoIsUsedTheSettingsCloseOrAMinuteWentBy() throws Exception {
        // They stayed in memory until the app ended, after "Reset everything" was meant to wipe them (QA 1.1.0, Q13b).
        java.util.List<Runnable> later = new java.util.ArrayList<>();
        java.util.function.BiConsumer<Runnable, Long> was = Backup.later;
        Backup.later = (work, millis) -> {
            assertEquals(Backup.UNDO_MILLIS, (long) millis);
            later.add(work);
        };
        try {
            Backup.SECRETS.clear();
            String deepl = Features.LIST_KEYS[Features.LIST_CHAT_TRANSLATE_DEEPL_KEY];
            stored.values.put(deepl, "key-secret:fx");
            String before = Backup.current(context);
            Backup.restore(context, before);
            assertTrue("Undo used: gone", Backup.SECRETS.isEmpty());
            Backup.current(context);
            assertEquals(1, Backup.SECRETS.size());
            later.get(1).run();
            assertTrue("a minute went by: gone", Backup.SECRETS.isEmpty());
            Backup.current(context);
            Backup.forgetUndos();
            assertTrue("the settings closed: gone", Backup.SECRETS.isEmpty());
        } finally {
            Backup.later = was;
        }
    }

    @Test
    public void aFileThatIsNotABackupChangesNothing() {
        assertEquals(-1, Backup.restore(context, "{\"app\":\"Other\"}"));
        assertEquals(-1, Backup.restore(context, "not json"));
        assertTrue(stored.values.isEmpty());
    }

    @Test
    public void theFileIsWrittenAndReadThroughThePicker() throws IOException {
        ByteArrayOutputStream written = new ByteArrayOutputStream();
        when(resolver.openOutputStream(file)).thenReturn(written);
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        assertTrue(Backup.save(context, file));
        stored.values.clear();
        when(resolver.openInputStream(file)).thenReturn(new ByteArrayInputStream(written.toByteArray()));
        assertTrue(Backup.load(context, file) > 0);
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        // A file past MOST is not read on: the same backup with a long tail (QA 1.1.0, R3-7).
        byte[] tail = new byte[Backup.MOST + 1];
        java.util.Arrays.fill(tail, (byte) ' ');
        ByteArrayOutputStream large = new ByteArrayOutputStream();
        large.write(written.toByteArray());
        large.write(tail);
        when(resolver.openInputStream(file)).thenReturn(new ByteArrayInputStream(large.toByteArray()));
        assertEquals(-1, Backup.load(context, file));
        when(resolver.openOutputStream(any(Uri.class))).thenThrow(new java.io.FileNotFoundException("full"));
        assertFalse(Backup.save(context, file));
        when(resolver.openInputStream(any(Uri.class))).thenReturn(new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)));
        assertEquals(-1, Backup.load(context, file));
        when(resolver.openInputStream(any(Uri.class))).thenThrow(new java.io.FileNotFoundException("gone"));
        assertEquals(-1, Backup.load(context, file));
    }

    @Test
    public void pausedEveryFeatureButTheCoreIsOffAndAResetClearsEverything() {
        Settings.pause(context, true);
        assertTrue(Settings.enabled(Features.CORE_SELF_REPAIR) == Features.DEFAULT_ON[Features.CORE_SELF_REPAIR]);
        assertFalse(Settings.enabled(Features.ADS_STITCHED));
        assertEquals(Features.DEFAULT_ON[Features.ADS_STITCHED], Settings.switched(Features.ADS_STITCHED));
        Settings.pause(context, false);
        assertEquals(Features.DEFAULT_ON[Features.ADS_STITCHED], Settings.enabled(Features.ADS_STITCHED));
        Settings.set(context, Features.DANMAKU_CHAT, true);
        Settings.pause(context, true);
        Settings.reset(context);
        assertFalse(Settings.paused());
        assertFalse(Settings.switched(Features.DANMAKU_CHAT));
        assertTrue(stored.values.isEmpty());
    }
}
