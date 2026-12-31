package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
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
    public void favoritesKeepTheirOrderAcrossVersionsAndAnEmptySetIsDistinctFromTheDefault() throws Exception {
        java.util.List<Integer> defaults = java.util.Arrays.asList(Features.PLAYBACK_DEFAULT_QUALITY, Features.PLAYBACK_BACKGROUND_AUDIO,
                Features.INTERFACE_CLEAR_STAGE, Features.PLAYBACK_GESTURES, Features.CHAT_LOOK, Features.INTERFACE_NOCTURNE);
        assertEquals(defaults, Settings.favorites(context));
        assertEquals(java.util.Collections.singletonList(Features.CORE_SELF_REPAIR),
                Settings.decodeFavorites("core.self_repair,core.self_repair"));
        assertFalse(Backup.export(stored).has("favorites"));
        java.util.List<Integer> picked = java.util.Arrays.asList(Features.PLAYBACK_BACKGROUND_AUDIO, Features.PLAYBACK_SLEEP_TIMER);
        Settings.saveFavorites(context, picked);
        JSONObject saved = Backup.export(stored);
        assertEquals("playback.background_audio,playback.sleep_timer", saved.getString("favorites"));
        Settings.saveFavorites(context, java.util.Collections.emptyList());
        assertTrue(Settings.favorites(context).isEmpty());
        JSONObject empty = Backup.export(stored);
        assertEquals("", empty.getString("favorites"));
        Settings.resetFavorites(context);
        assertEquals(defaults, Settings.favorites(context));
        android.content.SharedPreferences.Editor changes = stored.edit();
        saved.put("favorites", "playback.background_audio,old.unlisted,playback.sleep_timer,playback.background_audio");
        Backup.restore(saved, changes);
        changes.apply();
        assertEquals(picked, Settings.favorites(context));
        changes = stored.edit();
        Backup.restore(empty, changes);
        changes.apply();
        assertTrue(Settings.favorites(context).isEmpty());
        assertTrue(Settings.reset(context));
        assertEquals(defaults, Settings.favorites(context));
    }

    @Test
    public void everySettingGoesOutButEverySecretListIsLeftOut() throws Exception {
        int excluded = 0;
        for (boolean secret : Features.LIST_SECRET) if (secret) excluded++;
        assertEquals(6, excluded);
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        stored.values.put(Features.CHOICE_KEYS[Features.CHOICE_DANMAKU_CHAT_SPEED], "fast");
        stored.values.put(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE], true);
        stored.values.put(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS], "spoiler\nネタバレ");
        for (int i = 0; i < ALL_SECRETS.length; i++) {
            assertTrue(Features.LIST_SECRET[ALL_SECRETS[i]]);
            stored.values.put(Features.LIST_KEYS[ALL_SECRETS[i]], "secret-value-" + i);
        }
        JSONObject backup = Backup.export(stored);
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
        // The pause setting, one switch, one offered choice, one check and one list.
        assertEquals(5, Backup.restore(context, backup.toString()).count);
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
    public void aStoredValueOfAnotherTypeGivesNoBackup() throws Exception {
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
        assertFalse(Backup.save(context, file));
        verify(resolver, never()).openOutputStream(file);
        verify(resolver, never()).openOutputStream(eq(file), any());
    }

    @Test
    public void anExportTheImporterCouldNotReadDoesNotTouchThePreviousCopy() throws Exception {
        char[] large = new char[Backup.MOST / 3 + 1];
        java.util.Arrays.fill(large, '語');
        stored.values.put(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS], new String(large));
        when(resolver.openOutputStream(eq(file), any())).thenReturn(new ByteArrayOutputStream());
        when(resolver.openOutputStream(file)).thenReturn(new ByteArrayOutputStream());
        assertFalse(Backup.save(context, file));
        verify(resolver, never()).openOutputStream(eq(file), any());
        verify(resolver, never()).openOutputStream(file);
    }

    @Test
    public void aFileExactlyAtTheByteLimitCanRoundTrip() throws Exception {
        String key = Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS];
        stored.values.put(key, "a");
        int initial = Backup.export(stored).toString(2).getBytes(StandardCharsets.UTF_8).length;
        String word = "a".repeat(Backup.MOST - initial + 1);
        stored.values.put(key, word);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        when(resolver.openOutputStream(file, "wt")).thenReturn(bytes);
        assertTrue(Backup.save(context, file));
        assertEquals(Backup.MOST, bytes.size());
        stored.values.clear();
        when(resolver.openInputStream(file)).thenReturn(new ByteArrayInputStream(bytes.toByteArray()));
        assertTrue(Backup.restore(context, Backup.read(context, file)).count > 0);
        assertEquals(word, stored.getString(key, ""));
    }

    @Test
    public void failedCommitIsNotACompletedImport() throws Exception {
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
        SharedPreferences prefs = mock(SharedPreferences.class);
        when(prefs.edit()).thenReturn(editor);
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, prefs);
        String input = new JSONObject().put("app", Backup.APP)
                .put("switches", new JSONObject().put(Features.KEYS[Features.DANMAKU_CHAT], true)).toString();
        assertEquals(-1, Backup.restore(context, input).count);
        verify(editor).commit();
    }

    @Test
    public void exportLocksOnlyTheSnapshotNotTheStorageProvider() throws Exception {
        java.util.concurrent.atomic.AtomicBoolean read = new java.util.concurrent.atomic.AtomicBoolean();
        MemoryPreferences checked = new MemoryPreferences() {
            @Override public boolean getBoolean(String key, boolean fallback) {
                assertTrue(Thread.holdsLock(Settings.class));
                read.set(true);
                return super.getBoolean(key, fallback);
            }
        };
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        prefs.set(null, checked);
        when(resolver.openOutputStream(file, "wt")).thenAnswer(call -> {
            assertFalse(Thread.holdsLock(Settings.class));
            return new ByteArrayOutputStream();
        });
        assertTrue(Backup.save(context, file));
        assertTrue(read.get());
    }

    @Test
    public void failedDiskWritesRestoreThePriorInMemorySettings() throws Exception {
        MemoryPreferences broken = new MemoryPreferences() {
            @Override public java.util.Map<String, ?> getAll() {
                assertTrue(Thread.holdsLock(Settings.class));
                return super.getAll();
            }

            @Override public Editor edit() {
                Editor editor = super.edit();
                Editor failAfterApplying = org.mockito.Mockito.spy(editor);
                org.mockito.Mockito.doReturn(failAfterApplying).when(failAfterApplying).clear();
                org.mockito.Mockito.doAnswer(call -> {
                    assertTrue(Thread.holdsLock(Settings.class));
                    failAfterApplying.apply();
                    return false;
                }).when(failAfterApplying).commit();
                return failAfterApplying;
            }
        };
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        prefs.set(null, broken);
        broken.values.put(Settings.PAUSED, true);
        Backup.Change failed = Backup.restore(context, "{\"app\":\"ViolaTV\",\"paused\":false}");
        assertEquals(-1, failed.count);
        assertTrue(broken.getBoolean(Settings.PAUSED, false));
        assertFalse(failed.undo(context));
    }

    @Test
    public void aPartialBackupLeavesThePauseSwitchAlone() throws Exception {
        Settings.pause(context, true);
        String input = new JSONObject().put("app", Backup.APP)
                .put("switches", new JSONObject().put(Features.KEYS[Features.DANMAKU_CHAT], true)).toString();
        assertEquals(1, Backup.restore(context, input).count);
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        assertTrue(Settings.paused());
        assertEquals(-1, Backup.restore(context, "{\"app\":\"ViolaTV\",\"paused\":\"false\"}").count);
        assertTrue(Settings.paused());
    }

    @Test
    public void undoAfterAResetBringsBackAllSixSecretsButNoFileCarriesThem() throws Exception {
        for (int i = 0; i < ALL_SECRETS.length; i++) {
            stored.values.put(Features.LIST_KEYS[ALL_SECRETS[i]], "secret-token-" + i);
        }
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        stored.edit().putInt("int", 2).putLong("long", 4L).putFloat("float", 1.5f)
                .putStringSet("set", java.util.Collections.singleton("old")).apply();
        java.util.Map<String, ?> original = stored.getAll();
        Backup.Change reset = Backup.reset(context);
        assertTrue(stored.values.isEmpty());
        assertTrue(reset.undo(context));
        assertEquals(original, stored.getAll());
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        ByteArrayOutputStream written = new ByteArrayOutputStream();
        when(resolver.openOutputStream(file, "wt")).thenReturn(written);
        assertTrue(Backup.save(context, file));
        String saved = written.toString("UTF-8");
        assertFalse(saved.contains("secret-token-"));
        assertFalse(saved.contains("undo"));
        Settings.reset(context);
        assertTrue(Backup.restore(context, new JSONObject(saved).put("undo", "elsewhere").toString()).count > 0);
        for (int secret : ALL_SECRETS) assertFalse(stored.values.containsKey(Features.LIST_KEYS[secret]));
    }

    @Test
    public void aNewerEditFromAnyScreenInvalidatesAResetOrAnImport() throws Exception {
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        for (Runnable edit : new Runnable[] {
                () -> Settings.set(context, Features.DANMAKU_CHAT, true),
                () -> Settings.choose(context, Features.CHOICE_DANMAKU_CHAT_SPEED, "fast"),
                () -> Settings.tick(context, Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true),
                () -> Settings.keep(context, key, "replacement"),
                () -> Settings.pause(context, true),
                () -> Backup.reset(context),
                () -> Backup.restore(context, "{\"app\":\"ViolaTV\",\"paused\":true}")
        }) {
            for (boolean reset : new boolean[]{true, false}) {
                Settings.keep(context, key, "original");
                Backup.Change first = reset ? Backup.reset(context)
                        : Backup.restore(context, "{\"app\":\"ViolaTV\",\"paused\":false}");
                assertTrue(first.count >= 0);
                edit.run();
                assertFalse(first.undo(context));
                Field snapshot = Backup.Change.class.getDeclaredField("before");
                snapshot.setAccessible(true);
                assertNull(snapshot.get(first));
            }
        }
    }

    @Test
    public void theKeptProxyAndKeyGoOnceUndoIsUsedTheSettingsCloseOrAMinuteWentBy() {
        java.util.List<Runnable> later = new java.util.ArrayList<>();
        java.util.function.BiConsumer<Runnable, Long> was = Backup.later;
        Backup.later = (work, millis) -> {
            assertEquals(Backup.UNDO_MILLIS, (long) millis);
            later.add(work);
        };
        try {
            String deepl = Features.LIST_KEYS[Features.LIST_CHAT_TRANSLATE_DEEPL_KEY];
            stored.values.put(deepl, "key-secret:fx");
            Backup.Change change = Backup.reset(context);
            assertTrue(change.undo(context));
            assertFalse("Undo used: gone", change.undo(context));
            assertEquals("key-secret:fx", stored.getString(deepl, ""));
            change = Backup.reset(context);
            later.get(1).run();
            assertFalse("a minute went by: gone", change.undo(context));
            change = Backup.reset(context);
            change.forget();
            assertFalse("the settings closed: gone", change.undo(context));
            assertEquals(-1, Backup.restore(context, "{}").count);
            assertEquals("failed imports schedule no retention", 3, later.size());
        } finally {
            Backup.later = was;
        }
    }

    @Test
    public void invalidTailCannotPartiallyRestoreAnOtherwiseValidFile() {
        Settings.pause(context, true);
        assertEquals(-1, Backup.restore(context, "{\"app\":\"ViolaTV\",\"paused\":false} trailing").count);
        assertTrue(Settings.paused());
    }

    @Test
    public void aFileThatIsNotABackupChangesNothing() {
        assertEquals(-1, Backup.restore(context, "{\"app\":\"Other\"}").count);
        assertEquals(-1, Backup.restore(context, "not json").count);
        assertTrue(stored.values.isEmpty());
    }

    @Test
    public void theFileIsWrittenAndReadThroughThePicker() throws IOException {
        ByteArrayOutputStream written = new ByteArrayOutputStream();
        when(resolver.openOutputStream(file, "wt")).thenReturn(written);
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], true);
        assertTrue(Backup.save(context, file));
        stored.values.clear();
        when(resolver.openInputStream(file)).thenReturn(new ByteArrayInputStream(written.toByteArray()));
        assertTrue(Backup.restore(context, Backup.read(context, file)).count > 0);
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        // A file past MOST is not read on: the same backup with a long tail (QA 1.1.0, R3-7).
        byte[] tail = new byte[Backup.MOST + 1];
        java.util.Arrays.fill(tail, (byte) ' ');
        ByteArrayOutputStream large = new ByteArrayOutputStream();
        large.write(written.toByteArray());
        large.write(tail);
        when(resolver.openInputStream(file)).thenReturn(new ByteArrayInputStream(large.toByteArray()));
        assertEquals("", Backup.read(context, file));
        when(resolver.openOutputStream(any(Uri.class), eq("wt"))).thenThrow(new java.io.FileNotFoundException("full"));
        assertFalse(Backup.save(context, file));
        when(resolver.openInputStream(any(Uri.class))).thenReturn(new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)));
        assertEquals(-1, Backup.restore(context, Backup.read(context, file)).count);
        when(resolver.openInputStream(any(Uri.class))).thenThrow(new java.io.FileNotFoundException("gone"));
        assertEquals("", Backup.read(context, file));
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
