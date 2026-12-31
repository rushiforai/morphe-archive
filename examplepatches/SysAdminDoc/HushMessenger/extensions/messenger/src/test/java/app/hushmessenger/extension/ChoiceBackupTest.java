package app.hushmessenger.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.ContentResolver;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowContentResolver;
import org.robolectric.shadows.ShadowParcelFileDescriptor;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 29, 36}, shadows = {ChoiceBackupTest.DocumentResolver.class, ChoiceBackupTest.SeekableDescriptor.class, ChoiceBackupTest.SeekableOs.class, ChoiceBackupTest.MediaDocuments.class})
public class ChoiceBackupTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.all();
        CrashGuard.resetForTests();
        DocumentResolver.opener = null;
        DocumentResolver.onOpen = null;
        DocumentResolver.query = null;
        MediaDocuments.alias = null;
        SeekableDescriptor.files.clear();
        SeekableOs.errno = 0;
        ChoicesBackup.documentTimeoutMillis = 30_000;
        // A picture, font or followed person another class left behind would turn Save into a zip.
        ChoiceFilesTest.clearFiles(RuntimeEnvironment.getApplication());
    }

    /** Keep the original stream fault fixtures while exercising cancellable descriptor opens. */
    @Implements(ContentResolver.class)
    public static class DocumentResolver extends ShadowContentResolver {
        static java.util.function.BiFunction<Uri, CancellationSignal, AssetFileDescriptor> opener;
        static java.util.function.Consumer<CancellationSignal> onOpen;
        static java.util.function.BiFunction<Uri, CancellationSignal, android.database.Cursor> query;

        @Implementation protected android.database.Cursor query(Uri uri, String[] projection, String selection,
                String[] selectionArgs, String sortOrder, CancellationSignal signal) {
            assertArrayEquals(new String[] {"owner_package_name"}, projection);
            assertNotNull(signal);
            signal.throwIfCanceled();
            return query == null ? null : query.apply(uri, signal);
        }

        @Implementation protected AssetFileDescriptor openAssetFileDescriptor(Uri uri, String mode, CancellationSignal signal)
                throws java.io.FileNotFoundException {
            signal.throwIfCanceled();
            if (onOpen != null) onOpen.accept(signal);
            if (opener != null) return opener.apply(uri, signal);
            java.io.InputStream input = "r".equals(mode) ? super.openInputStream(uri) : null;
            java.io.OutputStream output = "r".equals(mode) ? null : super.openOutputStream(uri, mode);
            if (input == null && output == null) return null;
            try {
                java.io.File file = Files.createTempFile("choices-descriptor", ".tmp").toFile();
                ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE);
                return new AssetFileDescriptor(descriptor, 0, AssetFileDescriptor.UNKNOWN_LENGTH) {
                    @Override public java.io.FileInputStream createInputStream() {
                        return new ParcelFileDescriptor.AutoCloseInputStream(descriptor) {
                            @Override public int read() throws java.io.IOException { return input.read(); }
                            @Override public int read(byte[] bytes) throws java.io.IOException { return input.read(bytes); }
                            @Override public int read(byte[] bytes, int offset, int length) throws java.io.IOException {
                                return input.read(bytes, offset, length);
                            }
                            @Override public void close() throws java.io.IOException {
                                try { input.close(); } finally { super.close(); }
                            }
                        };
                    }
                    @Override public java.io.FileOutputStream createOutputStream() {
                        return new ParcelFileDescriptor.AutoCloseOutputStream(descriptor) {
                            @Override public void write(int value) throws java.io.IOException { output.write(value); }
                            @Override public void write(byte[] bytes) throws java.io.IOException { output.write(bytes); }
                            @Override public void write(byte[] bytes, int offset, int length) throws java.io.IOException {
                                output.write(bytes, offset, length);
                            }
                            @Override public void close() throws java.io.IOException {
                                try { output.close(); } finally { super.close(); }
                            }
                        };
                    }
                    @Override public void close() throws java.io.IOException {
                        try { super.close(); } finally { file.delete(); }
                    }
                };
            } catch (java.io.IOException error) { throw new java.io.FileNotFoundException("Fixture descriptor failed"); }
        }
    }

    /** The system provider bridge is outside these in-process document fixtures. */
    @Implements(android.provider.MediaStore.class)
    public static class MediaDocuments {
        static Uri alias;
        @Implementation(minSdk = 29) protected static Uri getMediaUri(android.content.Context context, Uri document) {
            return alias;
        }
    }

    /** Robolectric 4.17 doesn't implement the seek used by Android's sliced output stream. */
    @Implements(ParcelFileDescriptor.class)
    public static class SeekableDescriptor extends ShadowParcelFileDescriptor {
        static final java.util.Map<java.io.FileDescriptor, java.io.RandomAccessFile> files = new java.util.concurrent.ConcurrentHashMap<>();
        @Implementation protected java.io.FileDescriptor getFileDescriptor() {
            java.io.FileDescriptor descriptor = super.getFileDescriptor();
            java.io.RandomAccessFile file = org.robolectric.util.ReflectionHelpers.getField(this, "file");
            if (file != null) files.put(descriptor, file);
            return descriptor;
        }
        @Implementation protected long seekTo(long position) throws java.io.IOException {
            java.io.RandomAccessFile file = org.robolectric.util.ReflectionHelpers.getField(this, "file");
            file.seek(position);
            return file.getFilePointer();
        }
    }

    /** ShadowOs tracks offsets separately from real host descriptors. Supply the actual seek primitive. */
    @Implements(android.system.Os.class)
    public static class SeekableOs {
        static int errno;
        @Implementation protected static long sysconf(int name) {
            return org.robolectric.util.ReflectionHelpers.callStaticMethod(org.robolectric.shadows.ShadowOs.class,
                "sysconf", org.robolectric.util.ReflectionHelpers.ClassParameter.from(int.class, name));
        }
        @Implementation protected static long lseek(java.io.FileDescriptor descriptor, long offset, int whence)
                throws android.system.ErrnoException {
            if (errno != 0) throw new android.system.ErrnoException("lseek", errno);
            java.io.RandomAccessFile file = SeekableDescriptor.files.get(descriptor);
            if (file == null) throw new android.system.ErrnoException("lseek", android.system.OsConstants.ESPIPE);
            try {
                long base = whence == android.system.OsConstants.SEEK_SET ? 0 :
                    whence == android.system.OsConstants.SEEK_CUR ? file.getFilePointer() : file.length();
                file.seek(base + offset);
                return file.getFilePointer();
            } catch (java.io.IOException error) {
                throw new android.system.ErrnoException("lseek", android.system.OsConstants.EBADF, error);
            }
        }
    }

    @Test public void bothVersionsRoundTripOnlyInstalledChoices() {
        Settings.preferences.edit().putBoolean("stories", true).putBoolean("paused", true)
            .putBoolean("safe_mode", true).putString("account", "private").putString("hook_error_stories", "private")
            .putBoolean("check_updates", true).commit();
        String backup = ChoiceCodec.encode(Settings.preferences, new HashSet<>(Set.of("stories")));
        assertEquals(ChoiceCodec.HEADER + "\npaused=true\nstories=true\n", backup);
        assertEquals(Map.of("paused", true, "stories", true), ChoiceCodec.parse(backup));
        assertEquals(ChoiceCodec.parse(backup), ChoiceCodec.parse(backup.replace(ChoiceCodec.HEADER, ChoiceCodec.V1_HEADER)));
        assertEquals(ChoiceCodec.parse(backup), ChoiceCodec.parse(backup.replace(ChoiceCodec.HEADER, ChoiceCodec.LEGACY_HEADER)));
        assertEquals(ChoiceCodec.parse(backup), ChoiceCodec.parse(backup.replace("\n", "\r\n")));
    }

    /** Text keeps its percent signs, equals signs and line breaks, and only a v2 backup can hold typed lines. */
    @Test public void typedLinesEscapeTheirTextAndNeedTheV2Header() {
        Settings.preferences.edit().putString(HiddenWords.WORDS, "50%, a=b\nnext\r\nline %0A")
            .putString(ChatHiding.SAVED + "a=b", "one").putInt(QuietMode.FROM, 1320).putBoolean(QuietCalls.CHAT_PREFIX + "1001", true)
            .putInt(HiddenWords.WORDS + "_other", 3).putString(QuietMode.TO, "wrong type").commit();
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(HiddenWords.KEY, ChatHiding.KEY, QuietMode.KEY, QuietCalls.KEY));
        assertTrue(backup, backup.startsWith(ChoiceCodec.HEADER + "\n"));
        assertEquals("s:hidden_chat_keys_a%3Db=one\ns:hidden_words_text=50%25, a=b%0Anext%0D%0Aline %250A\n" +
            "b:quiet_call_chat_1001=true\ni:quiet_mode_from=1320", typedLines(backup));
        Map<String, Object> parsed = ChoiceCodec.parse(backup);
        assertEquals("50%, a=b\nnext\r\nline %0A", parsed.get(HiddenWords.WORDS));
        assertEquals("one", parsed.get(ChatHiding.SAVED + "a=b"));
        assertEquals(1320, parsed.get(QuietMode.FROM));
        assertEquals(true, parsed.get(QuietCalls.CHAT_PREFIX + "1001"));
        assertThrows(IllegalArgumentException.class, () -> ChoiceCodec.parse(backup.replace(ChoiceCodec.HEADER, ChoiceCodec.V1_HEADER)));
        assertThrows(IllegalArgumentException.class, () -> ChoiceCodec.parse(backup.replace(ChoiceCodec.HEADER, ChoiceCodec.LEGACY_HEADER)));
        // A patch that isn't installed keeps its typed lines out too.
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of(QuietMode.KEY)).contains(HiddenWords.WORDS));
        // A key that were both a switch and a typed line would come out twice, and the backup would never restore.
        for (String[] spec : SettingsActivity.CONTROLS) assertNull(spec[0], ChoiceCodec.value(spec[0]));
        for (String sub : Settings.SUB_SWITCHES.keySet()) assertNull(sub, ChoiceCodec.value(sub));
        assertNull(ChoiceCodec.value("paused"));
    }

    private static String typedLines(String backup) {
        return java.util.Arrays.stream(backup.split("\n")).filter(line -> line.matches("[sib]:.*"))
            .collect(java.util.stream.Collectors.joining("\n"));
    }

    @Test public void everyMalformedBackupLeavesAllPreferencesUntouched() {
        String[] invalid = {"", "hushmessenger:choices-extra\nstories=true", "hushmessenger:choices:v3\nstories=true",
            "hushmessenger:choices\nstories=true\nstories=false", "hushmessenger:choices\nstories=true\npeople=maybe",
            "hushmessenger:choices\nstories=true\nbroken", "hushmessenger:choices\nstories=TRUE",
            "hushmessenger:choices\nstories=true\n\npeople=false", "hushmessenger:choices\nstories=true\nunknown=bad",
            "hushmessenger:choices:v1\nstories=true\ns:hidden_words_text=a",
            "hushmessenger:choices:v2\nstories=true\ns:hidden_words_text=50%",
            "hushmessenger:choices:v2\nstories=true\ns:hidden_words_text=50%zz",
            "hushmessenger:choices:v2\nstories=true\ni:quiet_mode_from=noon",
            "hushmessenger:choices:v2\nstories=true\ni:quiet_mode_from=99999999999",
            "hushmessenger:choices:v2\nstories=true\nb:quiet_call_chat_1=yes",
            "hushmessenger:choices:v2\nstories=true\ns:Hidden_words_text=a",
            "hushmessenger:choices:v2\nstories=true\ns:=a",
            "hushmessenger:choices:v2\nstories=true\nb:stories=false",
            "hushmessenger:choices:v2\nstories=true\nx:hidden_words_text=a"};
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.preferences.edit().putBoolean("stories", false).putBoolean("people", true).commit();
            Map<String, ?> before = Settings.preferences.getAll();
            for (String raw : invalid) {
                clipboard(raw);
                screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
                assertEquals(raw.substring(0, Math.min(60, raw.length())), before, Settings.preferences.getAll());
                assertTrue(raw, ShadowToast.getTextOfLatestToast().startsWith("Not a choices backup"));
            }
            // Too big is its own message, so nobody hunts for a damaged line in a backup that was only too long.
            clipboard("hushmessenger:choices\nstories=true\n" + "x".repeat(ChoiceCodec.MAX_BYTES));
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals(before, Settings.preferences.getAll());
            assertEquals("That backup is bigger than 128 KB, so nothing changed.", ShadowToast.getTextOfLatestToast());
        }
    }

    /**
     * #152: the lists, words and numbers behind the switches come back on a fresh install, so a restored phone answers,
     * hides and keeps what the old one did. A v1 backup still restores its switches.
     */
    @Test public void aV2BackupRestoresRepliesChatsRetentionAndHeaderOnAFreshInstall() {
        Set<String> installed = new HashSet<>(Set.of(AutoReply.KEY, ChatHiding.KEY, LocalPins.KEY, MessageLog.KEY,
            HomeHeader.KEY, HiddenWords.KEY, QuietMode.KEY, MessageActions.KEY, MaterialYouTheme.KEY, "stories"));
        AutoReply.save(Settings.preferences, java.util.List.of(new AutoReply.Rule("eta, where", "On my way"),
            new AutoReply.Rule("", "Driving, back soon")), true);
        String rules = Settings.preferences.getString(AutoReply.RULES, null);
        Settings.preferences.edit().putBoolean(AutoReply.KEY, true).putBoolean("stories", true)
            .putString(ChatHiding.SAVED + "100", "thread_1\nthread_2").putString(LocalPins.SAVED + "100", "pin_1\npin_2")
            .putString(HomeHeader.TEXT, "Good morning").putString(HiddenWords.WORDS, "spoiler, 100% off")
            .putInt(QuietMode.FROM, 1380).putInt(QuietMode.TO, 420).putString(MessageActions.ORDER + "mine", "reply,react")
            .putString(MaterialYouTheme.STYLE_KEY, "vibrant").commit();
        MessageLog.keepFor(90, System.currentTimeMillis());
        String backup = ChoiceCodec.encode(Settings.preferences, installed);

        Settings.preferences.edit().clear().commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = installed;
            clipboard(backup + "s:future_choice=later\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals(rules, Settings.preferences.getString(AutoReply.RULES, null));
            assertEquals(2, AutoReply.rules(Settings.preferences).size());
            assertTrue(Settings.preferences.getBoolean(AutoReply.GROUPS, false));
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertEquals("thread_1\nthread_2", Settings.preferences.getString(ChatHiding.SAVED + "100", null));
            assertEquals("pin_1\npin_2", Settings.preferences.getString(LocalPins.SAVED + "100", null));
            assertEquals("Good morning", Settings.preferences.getString(HomeHeader.TEXT, null));
            assertEquals("spoiler, 100% off", Settings.preferences.getString(HiddenWords.WORDS, null));
            assertEquals(1380, Settings.preferences.getInt(QuietMode.FROM, -1));
            assertEquals(420, Settings.preferences.getInt(QuietMode.TO, -1));
            assertEquals("reply,react", Settings.preferences.getString(MessageActions.ORDER + "mine", null));
            assertEquals("vibrant", Settings.preferences.getString(MaterialYouTheme.STYLE_KEY, null));
            assertEquals(90, MessageLog.keepDays());
            // The restored page opened again with the lists drawn from them, and the skipped line is still on the card.
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            assertEquals(View.VISIBLE, result.getVisibility());
            assertTrue(result.getText().toString(), result.getText().toString().endsWith(" Skipped 1 choice this version doesn't know."));
            // Restoring it again changes nothing, and says so.
            clipboard(backup);
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals("Your choices already match that backup.", ShadowToast.getTextOfLatestToast());

            // A v1 backup carries only switches, and they still restore.
            clipboard(ChoiceCodec.V1_HEADER + "\nstories=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertFalse(Settings.preferences.getBoolean("stories", true));
            assertEquals("Restored 1 choice.", ShadowToast.getTextOfLatestToast());
            assertEquals("pin_1\npin_2", Settings.preferences.getString(LocalPins.SAVED + "100", null));
        }
    }

    /** A typed line of the wrong type, out of range or past what its row allows is skipped, never saved as it is. */
    @Test public void damagedTypedChoicesAreSkippedAndValuesAreCutLikeTheirRows() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of(HomeHeader.KEY, QuietMode.KEY, MaterialYouTheme.KEY, AutoReply.KEY, HiddenWords.KEY));
            Map<String, ?> before = Settings.preferences.getAll();
            clipboard(ChoiceCodec.HEADER + "\ni:home_header_text=5\ns:quiet_mode_from=noon\ni:quiet_mode_to=" + QuietMode.DAY +
                "\ns:material_you_style=neon\ns:auto_reply_rules=not json\ns:material_you_theme=not a theme\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals(before, Settings.preferences.getAll());
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            assertEquals("Nothing to restore. None of those match your patches. Skipped 6 choices this version doesn't know.",
                result.getText().toString());

            clipboard(ChoiceCodec.HEADER + "\ns:hidden_words_text=" + "w".repeat(HiddenWords.MAX_LENGTH + 50) +
                "\ns:home_header_text=" + "h".repeat(HomeHeader.MAX_LENGTH + 10) + "\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(HiddenWords.MAX_LENGTH, Settings.preferences.getString(HiddenWords.WORDS, "").length());
            assertEquals(HomeHeader.clean("h".repeat(HomeHeader.MAX_LENGTH + 10)), Settings.preferences.getString(HomeHeader.TEXT, null));
        }
    }

    /** A backup with replies in it can turn Auto reply on, since it brings the replies it answers with. */
    @Test public void aBackupWithRepliesTurnsAutoReplyOn() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of(AutoReply.KEY));
            clipboard(ChoiceCodec.HEADER + "\nauto_reply=true\ns:auto_reply_rules=[]\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals(new SettingsText(screen.get()).get("import_auto_reply_off"),
                ((TextView) screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status")).getText().toString()
                    .replaceFirst("^[^.]*\\. ", ""));

            clipboard(ChoiceCodec.HEADER + "\nauto_reply=true\ns:auto_reply_rules=[{\"when\":\"\",\"reply\":\"  Back soon  \"}]\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals("Back soon", AutoReply.rules(Settings.preferences).get(0).reply);
            assertEquals("Restored 2 choices.", ShadowToast.getTextOfLatestToast());
        }
    }

    /** A backup too big to read back is never made, and the message names whose settings filled it. */
    @Test public void anOversizedBackupIsNeitherCopiedNorSavedAndNamesItsBiggestPart() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of(LocalPins.KEY, HiddenWords.KEY));
            Settings.preferences.edit().putString(LocalPins.SAVED + "100", "pin\n".repeat(ChoiceCodec.MAX_BYTES / 4))
                .putString(HiddenWords.WORDS, "spoiler").commit();
            clipboard("earlier");
            SettingsActivity activity = screen.get();
            String title = new SettingsText(activity).control(java.util.Arrays.stream(SettingsActivity.CONTROLS)
                .filter(control -> control[0].equals(LocalPins.KEY)).findFirst().orElseThrow(), 1);
            String headline = "Your choices are too big for one backup.";
            String card = headline + " Most of it is from " + title + ". Nothing was copied or saved.";
            TextView result = activity.getWindow().getDecorView().findViewWithTag("choices_restore_status");
            activity.getWindow().getDecorView().findViewWithTag("export_choices").performClick();
            assertEquals(headline, ShadowToast.getTextOfLatestToast());
            assertEquals(View.VISIBLE, result.getVisibility());
            assertEquals(card, result.getText().toString());
            assertEquals("earlier", RuntimeEnvironment.getApplication().getSystemService(ClipboardManager.class)
                .getPrimaryClip().getItemAt(0).getText().toString());
            ShadowToast.reset();
            result.setVisibility(View.GONE);
            activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            assertEquals(headline, ShadowToast.getTextOfLatestToast());
            assertEquals(card, result.getText().toString());
            assertEquals(View.VISIBLE, result.getVisibility());
            assertNull(Shadows.shadowOf(activity).getNextStartedActivityForResult());
        }
    }

    @Test public void omittedAbsentAndUnknownChoicesAreNotOverwritten() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of("stories"));
            Settings.preferences.edit().putBoolean("people", true).putBoolean("typing", true).commit();
            clipboard(ChoiceCodec.HEADER + "\nstories=true\npeople=false\nnew_control=true\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertTrue(Settings.preferences.getBoolean("people", false));
            assertTrue(Settings.preferences.getBoolean("typing", false));
            assertFalse(Settings.preferences.contains("new_control"));
            // Android 12+ cuts a toast after two lines, so the skips go on the card instead of off the end of the toast.
            assertEquals("Restored 1 choice.", ShadowToast.getTextOfLatestToast());
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            assertEquals(View.VISIBLE, result.getVisibility());
            assertEquals("Restored 1 choice. Skipped 1 choice this version doesn't know. Skipped 1 choice whose patch isn't installed.", result.getText().toString());
            Map<String, ?> before = Settings.preferences.getAll();
            clipboard(ChoiceCodec.HEADER + "\nnew_control=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals(before, Settings.preferences.getAll());
            assertEquals("Nothing to restore. None of those match your patches.", ShadowToast.getTextOfLatestToast());
            assertEquals("Nothing to restore. None of those match your patches. Skipped 1 choice this version doesn't know.", result.getText().toString());
            assertEquals(View.VISIBLE, result.getVisibility());
            // A backup that can't be read leaves no earlier result standing under the buttons.
            clipboard("not a backup");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals(View.GONE, result.getVisibility());
        }
    }

    /** A backup saved before Unlock app icons and Unlock app themes were removed still restores everything else. */
    @Test public void aBackupWithTheRemovedIconAndThemeSwitchesRestoresTheRest() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of("stories", "typing"));
            clipboard(ChoiceCodec.HEADER + "\nstories=true\napp_icons=true\ntyping=true\napp_themes=true\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertTrue(Settings.preferences.getBoolean("typing", false));
            assertFalse(Settings.preferences.contains("app_icons"));
            assertFalse(Settings.preferences.contains("app_themes"));
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            SettingsText words = new SettingsText(screen.get());
            assertEquals("Restored 2 choices. " + words.count("import_unknown", 2), result.getText().toString());
        }
    }

    /** With every note at once, the toast still fits the two lines Android 12+ shows, and the card holds the rest. */
    @Test public void aRestoreWithEveryNoteKeepsItsToastToTwoLines() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            java.util.Set<String> installed = new HashSet<>(Set.of(AutoReply.KEY));
            StringBuilder backup = new StringBuilder(ChoiceCodec.HEADER + "\npaused=true\nauto_reply=true\n");
            // Eleven switches and the pause: a two-digit count, as long as a real backup's gets.
            int restored = 0;
            for (String[] control : SettingsActivity.CONTROLS) {
                if (restored == 11 || control[0].equals(AutoReply.KEY)) continue;
                installed.add(control[0]);
                backup.append(control[0]).append("=false\n");
                restored++;
            }
            backup.append("people_extra=true\nnew_control=true\n");
            Settings.installed = installed;
            String missing = java.util.Arrays.stream(SettingsActivity.CONTROLS).map(c -> c[0])
                .filter(key -> !installed.contains(key)).findFirst().orElseThrow();
            backup.append(missing).append("=true\n");
            clipboard(backup.toString());
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            String toast = ShadowToast.getTextOfLatestToast();
            // The eleven switches restore off, as they already were, and the pause has its own sentence.
            assertEquals("None of your choices changed. Changes paused.", toast);
            assertTrue(toast, ToastLengthTest.lines(toast) <= 2);
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            SettingsText words = new SettingsText(screen.get());
            assertEquals(toast + " " + words.get("import_auto_reply_off") + " " + words.count("import_unknown", 2) + " " +
                words.count("import_unavailable", 1), result.getText().toString());
            assertTrue(result.getText().toString(), ToastLengthTest.lines(result.getText().toString()) > 2);
        }
    }

    /** A backup's values often match this phone's already, so the restore counts only the choices it changed. */
    @Test public void aRestoreCountsOnlyTheChoicesItChanged() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of("stories", "typing", "people"));
            Settings.preferences.edit().putBoolean("stories", true).commit();
            clipboard(ChoiceCodec.HEADER + "\nstories=true\ntyping=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals("Your choices already match that backup.", ShadowToast.getTextOfLatestToast());
            clipboard(ChoiceCodec.HEADER + "\nstories=true\ntyping=true\npeople=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertTrue(Settings.preferences.getBoolean("typing", false));
            assertEquals("Restored 1 of 3 choices.", ShadowToast.getTextOfLatestToast());
            clipboard(ChoiceCodec.HEADER + "\nstories=false\ntyping=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertFalse(Settings.preferences.getBoolean("stories", true));
            assertEquals("Restored 2 choices.", ShadowToast.getTextOfLatestToast());

            // A skipped entry or a pause the backup lifts means the backup and this phone don't match after all.
            clipboard(ChoiceCodec.HEADER + "\nstories=false\nnew_control=true\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals("None of your choices changed.", ShadowToast.getTextOfLatestToast());
            Settings.preferences.edit().putBoolean("paused", true).commit();
            clipboard(ChoiceCodec.HEADER + "\nstories=false\npaused=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertFalse(Settings.preferences.getBoolean("paused", true));
            assertEquals("None of your choices changed. Changes resumed.", ShadowToast.getTextOfLatestToast());
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertEquals("Your choices already match that backup.", ShadowToast.getTextOfLatestToast());
        }
    }

    /**
     * A backup with Auto reply's switch but none of its replies would start this phone's own replies if restored on. The
     * switch stays off, this phone's replies and group choice are kept, and the toast says why. Off still applies.
     */
    @Test public void aRestoredBackupNeverTurnsOnThisPhonesAutoReplies() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.installed = new HashSet<>(Set.of("stories", AutoReply.KEY));
            AutoReply.save(Settings.preferences, java.util.List.of(new AutoReply.Rule("", "Not this one")), true);
            String rules = Settings.preferences.getString(AutoReply.RULES, null);
            String notice = new SettingsText(screen.get()).get("import_auto_reply_off");
            clipboard(ChoiceCodec.HEADER + "\nstories=true\nauto_reply=true\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertFalse(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals(rules, Settings.preferences.getString(AutoReply.RULES, null));
            assertTrue(Settings.preferences.getBoolean(AutoReply.GROUPS, false));
            assertEquals("Restored 1 choice.", ShadowToast.getTextOfLatestToast());
            TextView result = screen.get().getWindow().getDecorView().findViewWithTag("choices_restore_status");
            assertEquals(View.VISIBLE, result.getVisibility());
            assertEquals("Restored 1 choice. " + notice, result.getText().toString());

            clipboard(ChoiceCodec.HEADER + "\nauto_reply=true\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertFalse(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals(notice, ShadowToast.getTextOfLatestToast());
            // The notice is the whole result, so the toast says all of it and the card line goes away.
            assertEquals(View.GONE, result.getVisibility());

            Settings.preferences.edit().putBoolean(AutoReply.KEY, true).commit();
            clipboard(ChoiceCodec.HEADER + "\nauto_reply=false\n");
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertFalse(Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertEquals("Restored 1 choice.", ShadowToast.getTextOfLatestToast());
            assertEquals(View.GONE, result.getVisibility());
            assertEquals(rules, Settings.preferences.getString(AutoReply.RULES, null));
        }
    }

    @Test public void streamLimitCountsBytesAndAllowsTheExactBoundary() throws Exception {
        assertEquals(ChoiceCodec.MAX_BYTES, ChoiceCodec.read(new ByteArrayInputStream(new byte[ChoiceCodec.MAX_BYTES])).length());
        assertThrows(java.io.IOException.class, () -> ChoiceCodec.read(new ByteArrayInputStream(new byte[ChoiceCodec.MAX_BYTES + 1])));
        assertThrows(IllegalArgumentException.class, () -> ChoiceCodec.parse("\u20ac".repeat(ChoiceCodec.MAX_BYTES / 2)));
        assertThrows(java.io.IOException.class, () -> ChoiceCodec.read(null));
    }

    @Test public void malformedUtf8CannotTurnIntoAnAcceptedUnknownKey() throws Exception {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        raw.write((ChoiceCodec.HEADER + "\nstories=true\nnew_").getBytes(StandardCharsets.UTF_8));
        raw.write(0xc3);
        raw.write("=true\n".getBytes(StandardCharsets.UTF_8));
        String decoded = ChoiceCodec.read(new ByteArrayInputStream(raw.toByteArray()));
        assertThrows(IllegalArgumentException.class, () -> ChoiceCodec.parse(decoded));
    }

    @Test public void onlyOnePickerCanBePendingAndCancelAllowsRetry() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            View root = activity.getWindow().getDecorView();
            root.findViewWithTag("read_choices_file").performClick();
            root.findViewWithTag("read_choices_file").performClick();
            root.findViewWithTag("save_choices_file").performClick();
            var first = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, first.intent.getAction());
            assertNull(Shadows.shadowOf(activity).getNextStartedActivityForResult());
            activity.onActivityResult(first.requestCode, Activity.RESULT_CANCELED, null);
            root.findViewWithTag("save_choices_file").performClick();
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, Shadows.shadowOf(activity).getNextStartedActivityForResult().intent.getAction());
        }
    }

    @Test public void filePickerExportUsesTheSameSettingsOnlyFormat() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Settings.preferences.edit().putBoolean("stories", true).commit();
            SettingsActivity activity = screen.get();
            activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, request.intent.getAction());
            assertTrue(request.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            assertEquals("text/plain", request.intent.getType());
            Uri uri = Uri.parse("content://choices/export");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(uri, output);
            activity.onActivityResult(request.requestCode, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Choices file saved");
            assertEquals(ChoiceCodec.encode(Settings.preferences, Settings.installed), output.toString(StandardCharsets.UTF_8));
        }
    }

    @Test public void legacyFileImportAndCancelPreserveOmittedChoices() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            Settings.preferences.edit().putBoolean("people", true).commit();
            View button = activity.getWindow().getDecorView().findViewWithTag("read_choices_file");
            button.performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, request.intent.getAction());
            assertTrue(request.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            Map<String, ?> before = Settings.preferences.getAll();
            activity.onActivityResult(request.requestCode, Activity.RESULT_CANCELED, null);
            assertEquals(before, Settings.preferences.getAll());
            button.performClick();
            Uri uri = Uri.parse("content://choices/import");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream((ChoiceCodec.LEGACY_HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)));
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Restored 1 choice");
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertTrue(Settings.preferences.getBoolean("people", false));
        }
    }

    @Test public void unreadableCorruptAndRecreatedFileResultsChangeNothing() throws Exception {
        for (String data : new String[] {"corrupt", "oversized", "unreadable"}) {
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                SettingsActivity activity = screen.get();
                Map<String, ?> before = Settings.preferences.getAll();
                activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
                Uri uri = Uri.parse("content://choices/" + data);
                if (!"unreadable".equals(data)) Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                    new ByteArrayInputStream(("oversized".equals(data) ? "x".repeat(ChoiceCodec.MAX_BYTES + 1) :
                        ChoiceCodec.HEADER + "\nstories=true\npeople=bad").getBytes(StandardCharsets.UTF_8)));
                else Shadows.shadowOf(activity.getContentResolver()).registerInputStreamSupplier(uri,
                    () -> { throw new SecurityException("Refused"); });
                ShadowToast.reset();
                activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                // A document that can't be read gets different advice from one that isn't a backup.
                awaitToast("unreadable".equals(data) ? "Couldn't read that file"
                    : "oversized".equals(data) ? "That backup is bigger than 128 KB" : "Not a choices backup");
                assertEquals(before, Settings.preferences.getAll());
            }
        }
        Bundle saved = new Bundle();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
            screen.get().onSaveInstanceState(saved);
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).create(saved).start().resume()) {
            Map<String, ?> before = Settings.preferences.getAll();
            screen.get().onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(Uri.parse("content://choices/import")));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(before, Settings.preferences.getAll());
        }
    }

    /** #452: Messenger closed while the picker was open, and the page that came back for its answer left the file empty. */
    @Test public void aSaveWaitingOnItsPickerStillWritesTheFileAfterThePageOpensAgain() throws Exception {
        Settings.preferences.edit().putBoolean("stories", true).commit();
        Bundle saved = new Bundle();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            screen.get().onSaveInstanceState(saved);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).create(saved).start().resume()) {
            Uri uri = Uri.parse("content://choices/save-after-reopen");
            Shadows.shadowOf(screen.get().getContentResolver()).registerOutputStream(uri, output);
            ShadowToast.reset();
            screen.get().onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Choices file saved");
        }
        String written = output.toString(StandardCharsets.UTF_8);
        assertTrue(written, written.startsWith(ChoiceCodec.HEADER));
        assertEquals(true, ChoiceCodec.parse(written).get("stories"));
    }

    @Test public void pickerCannotReadOrOverwritePrivateFiles() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            java.io.File file = new java.io.File(activity.getFilesDir(), "private-sentinel.txt");
            byte[] original = (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
            Files.write(file.toPath(), original);
            Map<String, ?> before = Settings.preferences.getAll();
            Uri uri = Uri.fromFile(file);
            activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Couldn't read that file");
            assertEquals(before, Settings.preferences.getAll());
            ShadowToast.reset();
            activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Couldn't save your choices to the file");
            assertArrayEquals(original, Files.readAllBytes(file.toPath()));
        }
    }

    @Test public void documentProviderRuntimeFailuresLeaveChoicesAlone() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            Map<String, ?> before = Settings.preferences.getAll();
            Uri uri = Uri.parse("content://choices/provider-failed");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStreamSupplier(uri,
                () -> { throw new IllegalStateException("private provider details"); });
            activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Couldn't read that file");
            assertEquals(before, Settings.preferences.getAll());
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("HushMessenger").stream()
                .noneMatch(log -> log.throwable != null && "private provider details".equals(log.throwable.getMessage())));
        }
    }

    @Test public void pickerCannotUseAProviderOwnedByMessenger() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            android.content.pm.ProviderInfo provider = new android.content.pm.ProviderInfo();
            provider.name = "PrivateProvider";
            provider.authority = "choices.private";
            provider.packageName = activity.getPackageName();
            provider.applicationInfo = new android.content.pm.ApplicationInfo();
            provider.applicationInfo.uid = android.os.Process.myUid();
            var owner = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            owner.providers = new android.content.pm.ProviderInfo[] {provider};
            Shadows.shadowOf(activity.getPackageManager()).installPackage(owner);
            Uri uri = Uri.parse("content://choices.private/sentinel");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(uri, output);
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)));
            Map<String, ?> before = Settings.preferences.getAll();
            activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Couldn't read that file");
            assertEquals(before, Settings.preferences.getAll());
            activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Couldn't save your choices to the file");
            assertEquals(0, output.size());
        }
    }

    @Test public void pickerCannotUseAUserPrefixedPrivateProvider() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            android.content.pm.ProviderInfo provider = new android.content.pm.ProviderInfo();
            provider.name = "PrivateProvider";
            provider.authority = "choices.user.private";
            provider.packageName = activity.getPackageName();
            provider.applicationInfo = new android.content.pm.ApplicationInfo();
            provider.applicationInfo.uid = android.os.Process.myUid();
            var owner = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            owner.providers = new android.content.pm.ProviderInfo[] {provider};
            Shadows.shadowOf(activity.getPackageManager()).installPackage(owner);
            for (String authority : new String[] {"0@choices.user.private", "0%40choices.user.private"}) {
                Uri uri = Uri.parse("content://" + authority + "/sentinel");
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                var reads = new java.util.concurrent.atomic.AtomicInteger();
                ByteArrayInputStream input = new ByteArrayInputStream(
                    (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)) {
                    @Override public synchronized int read(byte[] bytes, int offset, int length) {
                        reads.incrementAndGet();
                        return super.read(bytes, offset, length);
                    }
                };
                Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(uri, output);
                Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri, input);
                Map<String, ?> before = Settings.preferences.getAll();
                ShadowToast.reset();
                activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
                activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                awaitToast("Couldn't read that file");
                assertEquals(before, Settings.preferences.getAll());
                assertEquals(0, reads.get());
                ShadowToast.reset();
                activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
                activity.onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                awaitToast("Couldn't save your choices to the file");
                assertEquals(0, output.size());
            }
        }
    }

    @Test public void pickerCannotPointTheChoicesFileAtAPath() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            // A file URI that names a host still opens a path, and with Messenger's own access.
            for (String path : new String[] {"file:///data/data/x/shared_prefs/hushmessenger.xml",
                    "file://choices.external/data/data/x/shared_prefs/hushmessenger.xml"}) {
                Uri uri = Uri.parse(path);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(uri, output);
                Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                    new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)));
                Map<String, ?> before = Settings.preferences.getAll();
                ShadowToast.reset();
                activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
                activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                awaitToast("Couldn't read that file");
                assertEquals(path, before, Settings.preferences.getAll());
                ShadowToast.reset();
                activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
                activity.onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                awaitToast("Couldn't save your choices to the file");
                assertEquals(path, 0, output.size());
            }
        }
    }

    @Test public void mediaDestinationsRequireKnownForeignOwnershipBeforeOpeningForWrite() throws Exception {
        for (String authority : new String[] {"media", "0@media", "com.android.providers.media.documents", "com.android.externalstorage.documents"}) {
            for (String owner : new String[] {RuntimeEnvironment.getApplication().getPackageName(), "org.example.files", "", "missing", "error"}) {
                try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                    Uri uri = Uri.parse("content://" + authority + "/document/17");
                    Uri media = authority.endsWith("media") ? uri : Uri.parse("content://media/external/file/17");
                    MediaDocuments.alias = media;
                    var queries = new java.util.concurrent.atomic.AtomicInteger();
                    var opens = new java.util.concurrent.atomic.AtomicInteger();
                    var cursor = new android.database.MatrixCursor(new String[] {"owner_package_name"});
                    if (!owner.equals("missing")) cursor.addRow(new Object[] {owner.isEmpty() ? null : owner});
                    DocumentResolver.query = (requested, signal) -> {
                        assertEquals(media, requested);
                        queries.incrementAndGet();
                        if (owner.equals("error")) throw new SecurityException("Unavailable owner");
                        return cursor;
                    };
                    byte[] original = "existing Messenger content".getBytes(StandardCharsets.UTF_8);
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    output.write(original);
                    DocumentResolver.onOpen = signal -> { opens.incrementAndGet(); output.reset(); };
                    Shadows.shadowOf(screen.get().getContentResolver()).registerOutputStream(uri, output);
                    // API 28 has no ownership column or document-to-media bridge.
                    boolean ordinaryOldDocument = android.os.Build.VERSION.SDK_INT == 28 && authority.equals("com.android.externalstorage.documents");
                    boolean allowed = ordinaryOldDocument || android.os.Build.VERSION.SDK_INT >= 29 && owner.equals("org.example.files");
                    startFile(screen.get(), true, uri);
                    awaitToast(allowed ? "Choices file saved" : "Couldn't save your choices to the file");
                    finishWorkers();
                    assertEquals(allowed ? 1 : 0, opens.get());
                    if (!allowed) assertArrayEquals(original, output.toByteArray());
                    else assertEquals(ChoiceCodec.encode(Settings.preferences, Settings.installed), output.toString(StandardCharsets.UTF_8));
                    if (android.os.Build.VERSION.SDK_INT >= 29) {
                        assertEquals(1, queries.get());
                        if (!owner.equals("error")) assertTrue(cursor.isClosed());
                    } else assertEquals(0, queries.get());
                }
            }
        }
    }

    @Test public void userPrefixedExternalDocumentsStillRoundTrip() throws Exception {
        Settings.installed = new HashSet<>(Set.of("stories"));
        Settings.preferences.edit().putBoolean("stories", false).commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            var provider = new android.content.pm.ProviderInfo();
            provider.name = "DocumentProvider";
            provider.authority = "choices.external";
            provider.packageName = "org.example.documents";
            provider.applicationInfo = new android.content.pm.ApplicationInfo();
            provider.applicationInfo.uid = android.os.Process.myUid() + 1;
            var owner = new android.content.pm.PackageInfo();
            owner.packageName = provider.packageName;
            owner.applicationInfo = provider.applicationInfo;
            owner.providers = new android.content.pm.ProviderInfo[] {provider};
            Shadows.shadowOf(activity.getPackageManager()).installPackage(owner);
            Uri uri = Uri.parse("content://0@choices.external/backup");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(uri, output);
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)));
            ShadowToast.reset();
            activity.getWindow().getDecorView().findViewWithTag("save_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.SAVE_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Choices file saved");
            assertEquals(ChoiceCodec.encode(Settings.preferences, Settings.installed), output.toString(StandardCharsets.UTF_8));
            ShadowToast.reset();
            activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            awaitToast("Restored 1 choice");
            assertTrue(Settings.preferences.getBoolean("stories", false));
        }
    }

    @Test public void slowImportCannotOverwriteANewerImportOrChoice() throws Exception {
        for (boolean clipboard : new boolean[] {true, false}) {
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                SettingsActivity activity = screen.get();
                CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1), closed = new CountDownLatch(1);
                Uri uri = Uri.parse("content://choices/slow");
                Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                    new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)) {
                        @Override public synchronized int read(byte[] bytes, int offset, int length) {
                            started.countDown();
                            try { if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Timed out"); }
                            catch (InterruptedException error) { throw new IllegalStateException(error); }
                            return super.read(bytes, offset, length);
                        }
                        @Override public void close() { closed.countDown(); }
                    });
                activity.getWindow().getDecorView().findViewWithTag("read_choices_file").performClick();
                activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
                try {
                    assertTrue(started.await(5, TimeUnit.SECONDS));
                    assertFalse(activity.getWindow().getDecorView().findViewWithTag("read_choices_file").isEnabled());
                    assertFalse(activity.getWindow().getDecorView().findViewWithTag("save_choices_file").isEnabled());
                    assertEquals("Reading choices file...", ((android.widget.TextView) activity.getWindow().getDecorView()
                        .findViewWithTag("choices_file_status")).getText().toString());
                    if (clipboard) {
                        clipboard(ChoiceCodec.HEADER + "\nstories=false\n");
                        activity.getWindow().getDecorView().findViewWithTag("import_choices").performClick();
                    } else {
                        Settings.preferences.edit().putBoolean("people", true).commit();
                    }
                } finally { release.countDown(); }
                assertTrue(closed.await(5, TimeUnit.SECONDS));
                // Closing the stream precedes posting the result, so drain after the worker exits.
                for (Thread thread : Thread.getAllStackTraces().keySet())
                    if ("HushChoicesDocument".equals(thread.getName())) thread.join(5000);
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertFalse(Settings.preferences.getBoolean("stories", false));
                assertTrue(activity.getWindow().getDecorView().findViewWithTag("read_choices_file").isEnabled());
                assertEquals(View.GONE, activity.getWindow().getDecorView().findViewWithTag("choices_file_status").getVisibility());
            }
        }
    }

    @Test public void cancelBlockedReadRestoresActionsAndPreventsLateChoices() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            Settings.installed = new HashSet<>(Set.of("stories"));
            CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1);
            Uri uri = Uri.parse("content://choices/cancel");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)) {
                    @Override public synchronized int read(byte[] bytes, int offset, int length) {
                        started.countDown();
                        try { if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Timed out"); }
                        catch (InterruptedException error) { throw new IllegalStateException(error); }
                        return super.read(bytes, offset, length);
                    }
                });
            View root = activity.getWindow().getDecorView();
            root.findViewWithTag("read_choices_file").performClick();
            activity.onActivityResult(SettingsActivity.READ_CHOICES, Activity.RESULT_OK, new Intent().setData(uri));
            try {
                assertTrue(started.await(5, TimeUnit.SECONDS));
                View cancel = root.findViewWithTag("cancel_choices_file");
                assertNotNull("An in-flight document must have a Cancel action", cancel);
                assertEquals(View.VISIBLE, cancel.getVisibility());
                cancel.performClick();
                assertTrue(root.findViewWithTag("save_choices_file").isEnabled());
                assertTrue(root.findViewWithTag("read_choices_file").isEnabled());
            } finally { release.countDown(); }
            for (Thread thread : Thread.getAllStackTraces().keySet())
                if ("HushChoicesDocument".equals(thread.getName())) thread.join(5000);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(Settings.preferences.getBoolean("stories", false));
        }
    }

    @Test public void blockedOpenReceivesCancellationAndAllowsRetry() throws Exception {
        CountDownLatch started = new CountDownLatch(1), canceled = new CountDownLatch(1);
        DocumentResolver.opener = (uri, signal) -> {
            signal.setOnCancelListener(canceled::countDown);
            started.countDown();
            try { assertTrue(canceled.await(5, TimeUnit.SECONDS)); }
            catch (InterruptedException ignored) { }
            signal.throwIfCanceled();
            return null;
        };
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            startFile(activity, false, Uri.parse("content://choices/open"));
            assertTrue(started.await(5, TimeUnit.SECONDS));
            activity.getWindow().getDecorView().findViewWithTag("cancel_choices_file").performClick();
            assertTrue(canceled.await(5, TimeUnit.SECONDS));
            finishWorkers();
            DocumentResolver.opener = null;
            Uri retry = Uri.parse("content://choices/retry");
            Settings.installed = new HashSet<>(Set.of("stories"));
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(retry,
                new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)));
            startFile(activity, false, retry);
            awaitToast("Restored 1 choice");
            assertTrue(Settings.preferences.getBoolean("stories", false));
        }
    }

    @Test public void deadlineDetachesUncooperativeOpensAndBoundsRetryWorkers() throws Exception {
        CountDownLatch started = new CountDownLatch(2), release = new CountDownLatch(1);
        var opens = new java.util.concurrent.atomic.AtomicInteger();
        DocumentResolver.opener = (uri, signal) -> {
            opens.incrementAndGet();
            started.countDown();
            while (release.getCount() != 0) {
                try { release.await(); }
                catch (InterruptedException ignored) { }
            }
            return null;
        };
        ChoicesBackup.documentTimeoutMillis = 50;
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            View root = activity.getWindow().getDecorView();
            Uri uri = Uri.parse("content://choices/ignores-cancellation");
            startFile(activity, false, uri);
            long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (opens.get() == 0 && System.nanoTime() < until) Thread.sleep(10);
            assertEquals(1, opens.get());
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(51, TimeUnit.MILLISECONDS);
            // A read that ran out of time left the choices alone. Only a save can leave a cut-off file.
            assertEquals("Took too long. Your choices didn't change. Try again.",
                ((android.widget.TextView) root.findViewWithTag("choices_file_status")).getText().toString());
            assertTrue(root.findViewWithTag("read_choices_file").isEnabled());
            startFile(activity, false, uri);
            assertTrue(started.await(5, TimeUnit.SECONDS));
            root.findViewWithTag("cancel_choices_file").performClick();
            startFile(activity, false, uri);
            assertEquals(2, opens.get());
            assertTrue(((android.widget.TextView) root.findViewWithTag("choices_file_status")).getText().toString().startsWith("Earlier file"));
            assertTrue(root.findViewWithTag("save_choices_file").isEnabled());
            release.countDown();
            finishWorkers();
            DocumentResolver.opener = null;
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream((ChoiceCodec.HEADER + "\npaused=true\n").getBytes(StandardCharsets.UTF_8)));
            startFile(activity, false, uri);
            // The backup only pauses, and the pause isn't a choice.
            awaitToast("None of your choices changed. Changes paused.");
            assertTrue(Settings.preferences.getBoolean("paused", false));
        } finally {
            release.countDown();
            finishWorkers();
            ChoicesBackup.documentTimeoutMillis = 30_000;
        }
    }

    @Test public void destructionClearsOwnerAndClosesAfterAThrowingCancelListener() throws Exception {
        CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1), closed = new CountDownLatch(1);
        var canceled = new CountDownLatch(1);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            Uri uri = Uri.parse("content://choices/destroy");
            var input = new ByteArrayInputStream((ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8)) {
                @Override public synchronized int read(byte[] bytes, int offset, int length) {
                    started.countDown();
                    while (release.getCount() != 0) {
                        try { release.await(); } catch (InterruptedException ignored) { }
                    }
                    return super.read(bytes, offset, length);
                }
                @Override public void close() { release.countDown(); closed.countDown(); }
            };
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri, input);
            // Install the listener on the actual signal without changing the stream fault fixture.
            DocumentResolver.onOpen = signal -> signal.setOnCancelListener(() -> {
                canceled.countDown();
                throw new IllegalStateException("private provider details");
            });
            Settings.installed = new HashSet<>(Set.of("stories"));
            startFile(activity, false, uri);
            assertTrue(started.await(5, TimeUnit.SECONDS));
            Object backup = org.robolectric.util.ReflectionHelpers.getField(activity, "backup");
            Object job = org.robolectric.util.ReflectionHelpers.getField(backup, "documentJob");
            var ownerField = job.getClass().getDeclaredField("owner");
            ownerField.setAccessible(true);
            var owner = (java.lang.ref.WeakReference<?>) ownerField.get(job);
            assertSame(backup, owner.get());
            screen.pause().stop().destroy();
            assertNull(owner.get());
            assertTrue(canceled.await(5, TimeUnit.SECONDS));
            assertTrue(closed.await(5, TimeUnit.SECONDS));
            finishWorkers();
            assertFalse(Settings.preferences.getBoolean("stories", false));
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("HushMessenger").stream()
                .noneMatch(log -> log.throwable != null || log.msg.contains("private provider details")));
        } finally { release.countDown(); finishWorkers(); }
    }

    @Test public void aStartedSaveFinishesAfterRotationOrBackWithoutKeepingTheScreen() throws Exception {
        for (boolean rotate : new boolean[] {false, true}) {
            CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1);
            var canceled = new java.util.concurrent.atomic.AtomicBoolean();
            var bytes = new ByteArrayOutputStream() {
                @Override public synchronized void write(byte[] data) throws java.io.IOException {
                    started.countDown();
                    while (release.getCount() != 0) {
                        try { release.await(); } catch (InterruptedException ignored) { }
                    }
                    super.write(data);
                }
            };
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                SettingsActivity original = screen.get();
                Settings.installed = new HashSet<>(Set.of("stories"));
                String expected = ChoiceCodec.encode(Settings.preferences, Settings.installed);
                Uri uri = Uri.parse("content://choices/save-after-close");
                Shadows.shadowOf(original.getContentResolver()).registerOutputStream(uri, bytes);
                DocumentResolver.onOpen = signal -> signal.setOnCancelListener(() -> canceled.set(true));
                startFile(original, true, uri);
                assertTrue(started.await(5, TimeUnit.SECONDS));
                Object job = org.robolectric.util.ReflectionHelpers.getField(
                    org.robolectric.util.ReflectionHelpers.getField(original, "backup"), "documentJob");
                java.lang.ref.WeakReference<?> owner = org.robolectric.util.ReflectionHelpers.getField(job, "owner");
                if (rotate) screen.recreate();
                else screen.pause().stop().destroy();
                assertNull(owner.get());
                release.countDown();
                finishWorkers();
                assertFalse("Closing the screen must not cancel an authorized save", canceled.get());
                assertEquals(expected, bytes.toString(StandardCharsets.UTF_8));
                assertEquals("Choices file saved", ShadowToast.getTextOfLatestToast());
            } finally { release.countDown(); finishWorkers(); }
        }
    }

    @Test public void aDetachedSaveStillTimesOutAndReportsTheIncompleteFile() throws Exception {
        CountDownLatch started = new CountDownLatch(1), canceled = new CountDownLatch(1);
        ChoicesBackup.documentTimeoutMillis = 100;
        DocumentResolver.onOpen = signal -> {
            signal.setOnCancelListener(canceled::countDown);
            started.countDown();
            try { canceled.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
            signal.throwIfCanceled();
        };
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            startFile(screen.get(), true, Uri.parse("content://choices/detached-timeout"));
            assertTrue(started.await(5, TimeUnit.SECONDS));
            screen.pause().stop().destroy();
            assertEquals(1, canceled.getCount());
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(101));
            assertTrue(canceled.await(5, TimeUnit.SECONDS));
            finishWorkers();
            assertEquals("Took too long. A saved file may be cut off. Try again.", ShadowToast.getTextOfLatestToast());
        } finally { canceled.countDown(); finishWorkers(); ChoicesBackup.documentTimeoutMillis = 30_000; }
    }

    @Test public void realDescriptorSlicesPreserveInputAndOutputBoundaries() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            Settings.installed = new HashSet<>(Set.of("stories"));
            for (boolean saving : new boolean[] {false, true}) {
                byte[] payload = (saving ? ChoiceCodec.encode(Settings.preferences, Settings.installed) :
                    ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
                var file = Files.createTempFile("choices-slice", ".txt");
                byte[] prefix = "prefix:".getBytes(StandardCharsets.UTF_8), suffix = ":suffix".getBytes(StandardCharsets.UTF_8);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                bytes.write(prefix);
                bytes.write(saving ? new byte[payload.length] : payload);
                bytes.write(suffix);
                Files.write(file, bytes.toByteArray());
                ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file.toFile(), saving ?
                    ParcelFileDescriptor.MODE_READ_WRITE : ParcelFileDescriptor.MODE_READ_ONLY);
                DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, prefix.length, payload.length);
                try {
                    ShadowToast.reset();
                    startFile(activity, saving, Uri.parse("content://choices/slice"));
                    awaitToast(saving ? "Choices file saved" : "Restored 1 choice");
                    finishWorkers();
                    byte[] result = Files.readAllBytes(file);
                    assertArrayEquals(prefix, java.util.Arrays.copyOfRange(result, 0, prefix.length));
                    assertArrayEquals(payload, java.util.Arrays.copyOfRange(result, prefix.length, prefix.length + payload.length));
                    assertArrayEquals(suffix, java.util.Arrays.copyOfRange(result, prefix.length + payload.length, result.length));
                } finally { descriptor.close(); Files.deleteIfExists(file); }
            }
        }
    }

    @Test public void tooSmallOutputSliceFailsWithoutChangingAnyBytes() throws Exception {
        var file = Files.createTempFile("choices-short-slice", ".txt");
        byte[] original = "prefix:short:suffix".getBytes(StandardCharsets.UTF_8);
        Files.write(file, original);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
             ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file.toFile(), ParcelFileDescriptor.MODE_READ_WRITE)) {
            DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, 7, 5);
            startFile(screen.get(), true, Uri.parse("content://choices/short-slice"));
            awaitToast("Couldn't save your choices to the file");
            finishWorkers();
            assertArrayEquals(original, Files.readAllBytes(file));
        } finally { Files.deleteIfExists(file); }
    }

    @Test public void prepositionedInputSlicesUseTheirAbsoluteStartOffset() throws Exception {
        byte[] payload = (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
        byte[] prefix = "provider prefix:".getBytes(StandardCharsets.UTF_8);
        byte[] suffix = ":provider suffix".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(prefix); bytes.write(payload); bytes.write(suffix);
        var file = Files.createTempFile("choices-positioned-slice", ".txt");
        Files.write(file, bytes.toByteArray());
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
             var descriptor = ParcelFileDescriptor.open(file.toFile(), ParcelFileDescriptor.MODE_READ_ONLY)) {
            Settings.installed = new HashSet<>(Set.of("stories"));
            // Providers may pass an already-used descriptor rather than a newly opened one.
            ShadowParcelFileDescriptor shadow = org.robolectric.shadow.api.Shadow.extract(descriptor);
            java.io.RandomAccessFile underlying = org.robolectric.util.ReflectionHelpers.getField(shadow, "file");
            underlying.seek(prefix.length + 4);
            DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, prefix.length, payload.length);
            startFile(screen.get(), false, Uri.parse("content://choices/positioned-slice"));
            awaitToast("Restored 1 choice");
            finishWorkers();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertArrayEquals(bytes.toByteArray(), Files.readAllBytes(file));
        } finally { Files.deleteIfExists(file); }
    }

    @Test public void aFailedAbsoluteSeekKeepsExistingChoicesAndReportsFailure() throws Exception {
        var file = Files.createTempFile("choices-bad-seek", ".txt");
        byte[] original = (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
        Files.write(file, original);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
             var descriptor = ParcelFileDescriptor.open(file.toFile(), ParcelFileDescriptor.MODE_READ_ONLY)) {
            Settings.installed = new HashSet<>(Set.of("stories"));
            SeekableOs.errno = android.system.OsConstants.EBADF;
            DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, 0, original.length);
            startFile(screen.get(), false, Uri.parse("content://choices/bad-seek"));
            // A seek that fails is a read failure, not a bad backup.
            awaitToast("Couldn't read that file");
            finishWorkers();
            assertFalse(Settings.preferences.getBoolean("stories", false));
            assertArrayEquals(original, Files.readAllBytes(file));
        } finally { Files.deleteIfExists(file); }
    }

    @Test @Config(sdk = {30, 36}) public void atomicReplacementUsesPosixSemanticsAlongsideDocumentShadows() throws Exception {
        var file = Files.createTempFile("choices-atomic", ".txt");
        var atomic = new android.util.AtomicFile(file.toFile());
        try {
            Files.write(file, "old".getBytes(StandardCharsets.UTF_8));
            var output = atomic.startWrite();
            output.write("new".getBytes(StandardCharsets.UTF_8));
            atomic.finishWrite(output);
            assertArrayEquals("new".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(file));
            assertFalse(Files.exists(java.nio.file.Path.of(file + ".new")));
        } finally { atomic.delete(); }
    }

    @Test @Config(sdk = {28, 29, 36}) public void aNonSeekableFiniteStreamStillRestoresChoices() throws Exception {
        var file = Files.createTempFile("choices-nonseekable", ".txt");
        byte[] original = (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
        Files.write(file, original);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
             var descriptor = ParcelFileDescriptor.open(file.toFile(), ParcelFileDescriptor.MODE_READ_ONLY)) {
            Settings.installed = new HashSet<>(Set.of("stories"));
            SeekableOs.errno = android.system.OsConstants.ESPIPE;
            DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, 0, original.length);
            startFile(screen.get(), false, Uri.parse("content://choices/nonseekable"));
            awaitToast("Restored 1 choice");
            finishWorkers();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertArrayEquals(original, Files.readAllBytes(file));
        } finally { Files.deleteIfExists(file); }
    }

    @Test @Config(sdk = {28, 29, 36}) public void aNonSeekableSliceWithAStartOffsetRestoresChoices() throws Exception {
        var file = Files.createTempFile("choices-pipe-slice", ".txt");
        byte[] prefix = "provider framing ".getBytes(StandardCharsets.UTF_8);
        byte[] payload = (ChoiceCodec.HEADER + "\nstories=true\n").getBytes(StandardCharsets.UTF_8);
        var bytes = new java.io.ByteArrayOutputStream();
        bytes.write(prefix);
        bytes.write(payload);
        bytes.write("trailing provider bytes".getBytes(StandardCharsets.UTF_8));
        Files.write(file, bytes.toByteArray());
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
             var descriptor = ParcelFileDescriptor.open(file.toFile(), ParcelFileDescriptor.MODE_READ_ONLY)) {
            Settings.installed = new HashSet<>(Set.of("stories"));
            SeekableOs.errno = android.system.OsConstants.ESPIPE;
            // The host file can seek, so stand in for a pipe on Android 9 and 10: their input stream skips to the
            // start before it knows the length, which on a pipe reads nothing, and so starts at the front.
            DocumentResolver.opener = (uri, signal) -> new AssetFileDescriptor(descriptor, prefix.length, payload.length) {
                @Override public java.io.FileInputStream createInputStream() throws java.io.IOException {
                    return android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R
                        ? new ParcelFileDescriptor.AutoCloseInputStream(descriptor) : super.createInputStream();
                }
            };
            startFile(screen.get(), false, Uri.parse("content://choices/pipe-slice"));
            awaitToast("Restored 1 choice");
            finishWorkers();
            assertTrue(Settings.preferences.getBoolean("stories", false));
            assertArrayEquals(bytes.toByteArray(), Files.readAllBytes(file));
        } finally { Files.deleteIfExists(file); }
    }

    @Test @Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void cancelFileActionIsReachableWithNativeRenderingAndLargeText() throws Exception {
        for (boolean light : new boolean[] {false, true}) for (float scale : new float[] {1f, 2f}) {
            RuntimeEnvironment.setFontScale(scale);
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1);
            DocumentResolver.opener = (uri, signal) -> {
                signal.setOnCancelListener(release::countDown);
                started.countDown();
                while (release.getCount() != 0) {
                    try { release.await(); } catch (InterruptedException ignored) { }
                }
                return null;
            };
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                SettingsActivity activity = screen.get();
                View root = activity.getWindow().getDecorView();
                startFile(activity, true, Uri.parse("content://choices/native-render"));
                assertTrue(started.await(5, TimeUnit.SECONDS));
                View cancel = root.findViewWithTag("cancel_choices_file");
                assertEquals(View.VISIBLE, cancel.getVisibility());
                renderFileState(root, cancel, light, scale, "busy");
                assertTrue(cancel.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
                assertTrue(root.findViewWithTag("save_choices_file").isEnabled());
                assertTrue(root.findViewWithTag("read_choices_file").isEnabled());
                assertEquals(View.GONE, cancel.getVisibility());
                var status = (android.widget.TextView) root.findViewWithTag("choices_file_status");
                assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, status.getAccessibilityLiveRegion());
                assertTrue(status.getText().toString().contains("incomplete file"));
                renderFileState(root, status, light, scale, "canceled");
            } finally { release.countDown(); finishWorkers(); }
        }
        RuntimeEnvironment.setFontScale(1f);
    }

    private static void renderFileState(View root, View target, boolean light, float scale, String state) throws Exception {
        for (int pass = 0; pass < 3; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(411, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(914, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 411, 914);
            if (pass == 1) target.requestRectangleOnScreen(new android.graphics.Rect(0, 0, target.getWidth(), target.getHeight()), true);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        android.graphics.Rect visible = new android.graphics.Rect();
        assertTrue(target.getGlobalVisibleRect(visible));
        assertEquals("Whole action/status remains visible", target.getHeight(), visible.height());
        String output = System.getenv("HUSH_SETTINGS_CAPTURES");
        if (output != null) {
            var directory = java.nio.file.Path.of(output);
            Files.createDirectories(directory);
            var pixels = android.graphics.Bitmap.createBitmap(411, 914, android.graphics.Bitmap.Config.ARGB_8888);
            root.draw(new android.graphics.Canvas(pixels));
            try (var stream = Files.newOutputStream(directory.resolve("choices-" + (light ? "light" : "dark") +
                    "-" + (int) scale + "-" + state + ".png"))) {
                assertTrue(pixels.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream));
            } finally { pixels.recycle(); }
        }
    }

    private static void startFile(SettingsActivity activity, boolean saving, Uri uri) {
        activity.getWindow().getDecorView().findViewWithTag(saving ? "save_choices_file" : "read_choices_file").performClick();
        activity.onActivityResult(saving ? SettingsActivity.SAVE_CHOICES : SettingsActivity.READ_CHOICES,
            Activity.RESULT_OK, new Intent().setData(uri));
    }

    private static void finishWorkers() throws InterruptedException {
        for (Thread thread : Thread.getAllStackTraces().keySet())
            if (thread.getName().equals("HushChoicesDocument") || thread.getName().equals("HushChoicesCancel")) thread.join(5000);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static void clipboard(String text) {
        RuntimeEnvironment.getApplication().getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("choices", text));
    }

    private static void awaitToast(String prefix) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            String toast = ShadowToast.getTextOfLatestToast();
            if (toast != null && toast.startsWith(prefix)) return;
            Thread.sleep(20);
        } while (System.currentTimeMillis() < deadline);
        StringBuilder logged = new StringBuilder();
        for (var item : org.robolectric.shadows.ShadowLog.getLogsForTag("HushMessenger")) logged.append(" | ").append(item.msg);
        fail("Missing document result: " + prefix + "; latest toast: " + ShadowToast.getTextOfLatestToast() + "; log" + logged);
    }

    @Test public void cleanRejectsOutOfRangeValuesAcrossBackedUpKeys() {
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SCALE_KEY), FontFile.SCALE_LEAST - 1));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SCALE_KEY), FontFile.SCALE_MOST + 1));
        assertEquals(100, ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SCALE_KEY), 100));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SHIFT_KEY), FontFile.SHIFT_MOST + 1));
        assertNull("Integer.MIN_VALUE must not bypass shift bounds via Math.abs overflow",
            ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SHIFT_KEY), Integer.MIN_VALUE));
        Settings.preferences.edit().putInt(OwnFont.SHIFT_KEY, Integer.MIN_VALUE).commit();
        assertEquals(0, OwnFont.shift(Settings.preferences));
        assertEquals(-10, ChoiceCodec.clean(ChoiceCodec.value(OwnFont.SHIFT_KEY), -10));
        assertEquals(0xFF123456, ChoiceCodec.clean(ChoiceCodec.value(HomeHeader.COLOR), 0x00123456));
        assertEquals("Chat tags come back through their own reader", "t\t1\t3\tWork\nc\tana\t1\tAna",
            ChoiceCodec.clean(ChoiceCodec.value(ChatTags.SAVED + "100"), "t\t1\t11\tWork\nnonsense\nc\tana\t1,9\tAna"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), "999\tReply"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), "bad line without tab"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), "-1\tReply"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), "50\tReply\u0000"));
        assertEquals("50\tReply\n0\tCopy", ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), "50\tReply\n0\tCopy"));
        assertEquals("", ChoiceCodec.clean(ChoiceCodec.value(InvisibleButtons.LEVELS), ""));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(SeeThroughTabBar.LEVEL), "bogus"));
        assertEquals(SeeThroughTabBar.FROSTED, ChoiceCodec.clean(ChoiceCodec.value(SeeThroughTabBar.LEVEL), SeeThroughTabBar.FROSTED));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(StoryRowSize.LEVEL), "10"));
        assertEquals("90", ChoiceCodec.clean(ChoiceCodec.value(StoryRowSize.LEVEL), "90"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(MessageEffect.PICK), "1000"));
        assertEquals("4", ChoiceCodec.clean(ChoiceCodec.value(MessageEffect.PICK), "4"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(Settings.THIN_RING_LEVEL), "99"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(TabIcons.SIZE), "999"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(BubbleCorners.SIZE), "16"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.KEEP), "999"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.SCOPE), "unknown"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.FORMAT), "mp3"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.TRACKS), "quad"));
        assertEquals("48", ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.BITRATE), "48"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.BITRATE), "128"));
        assertEquals("1080_60", ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.VIDEO_QUALITY), "1080_60"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallRecordings.VIDEO_QUALITY), "2160_60"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.HEARD_LANGUAGE), "bad tag!"));
        assertEquals(CallCaptions.DETECT, ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.HEARD_LANGUAGE), CallCaptions.DETECT));
        assertEquals("en-US", ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.HEARD_LANGUAGE), "en-US"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.SHOWN_LANGUAGE), "bad/tag"));
        assertEquals(CallCaptions.UNTRANSLATED, ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.SHOWN_LANGUAGE), CallCaptions.UNTRANSLATED));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.DETECT_LANGUAGES), "en-US,not a tag"));
        assertEquals("en-US,es-ES", ChoiceCodec.clean(ChoiceCodec.value(CallCaptions.DETECT_LANGUAGES), "en-US,es-ES"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(OwnChatSounds.LEVEL), "110"));
        assertEquals("50", ChoiceCodec.clean(ChoiceCodec.value(OwnChatSounds.LEVEL), "50"));
        assertNull(ChoiceCodec.clean(ChoiceCodec.value(ChatMenuItems.HIDDEN), "row\u0000evil"));
        assertEquals("Archive\nMute", ChoiceCodec.clean(ChoiceCodec.value(ChatMenuItems.HIDDEN), "Archive\nMute"));
    }
}
