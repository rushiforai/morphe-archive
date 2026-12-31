package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.Editable;
import android.text.GetChars;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListPopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import io.github.sabopura.violatv.appearance.FontFiles;
import io.github.sabopura.violatv.core.Backup;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Presets;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.core.Totals;

/** Secret list fields in ViolaTV's settings mask characters with bullets while preserving line breaks and offering Show / Hide. */
public class SettingsActivityTest {
    private final MemoryPreferences stored = new MemoryPreferences();
    private Object previousPreferences;
    private SettingsActivity screen;

    @Before
    public void setUp() throws ReflectiveOperationException {
        Switches.reset();
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        previousPreferences = prefs.get(null);
        prefs.set(null, stored);

        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);

        screen = spy(new SettingsActivity());
        doReturn(resources).when(screen).getResources();
        doReturn(new ApplicationInfo()).when(screen).getApplicationInfo();
        doReturn("tv.twitch.android.app.violatv").when(screen).getPackageName();
        doReturn(stored).when(screen).getSharedPreferences(anyString(), anyInt());
        Intent intent = mock(Intent.class);
        when(intent.getIntExtra(anyString(), anyInt())).thenAnswer(call -> call.getArgument(1));
        doReturn(intent).when(screen).getIntent();

        setField(screen, "palette", Palette.of(screen));
        setField(screen, "style", TwitchStyle.of(screen));
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        prefs.set(null, previousPreferences);
        Switches.reset();
        // A failed file operation must not hold the next test's screen busy.
        Field busy = SettingsActivity.class.getDeclaredField("busy");
        busy.setAccessible(true);
        Object unfinished = busy.get(null);
        busy.set(null, null);
        assertNull(unfinished);
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    /** The real file worker, with the UI queue drained only when the test lets the screen update. */
    private final class Documents {
        final Thread ui = Thread.currentThread();
        final Context app = mock(Context.class);
        final Intent picked = mock(Intent.class);
        final Uri uri = mock(Uri.class);
        final ContentResolver files = mock(ContentResolver.class);
        final BlockingQueue<Runnable> callbacks = new LinkedBlockingQueue<>();
        final List<String> messages = new ArrayList<>();
        Runnable undo;
        long duration;

        Documents() throws Exception {
            doReturn(app).when(screen).getApplicationContext();
            doNothing().when(screen).showGroup(anyInt());
            doNothing().when(screen).restartBand();
            doAnswer(call -> {
                assertEquals(ui, Thread.currentThread());
                messages.add(call.getArgument(0));
                undo = call.getArgument(1);
                duration = call.getArgument(3);
                return null;
            }).when(screen).confirm(anyString(), any(), anyBoolean(), anyLong());
            when(app.getContentResolver()).thenReturn(files);
            when(app.getSharedPreferences(anyString(), anyInt())).thenReturn(stored);
            doReturn(screen.getResources()).when(app).getResources();
            when(app.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
            when(picked.getData()).thenReturn(uri);
            Handler main = mock(Handler.class);
            when(main.post(any())).thenAnswer(call -> callbacks.add(call.getArgument(0)));
            setField(screen, "handler", main);
            setField(screen, "patched", Patched.parse("{}"));
        }

        void finish() throws Exception {
            Runnable ready = callbacks.poll(5, TimeUnit.SECONDS);
            assertNotNull("the worker must finish and report back", ready);
            ready.run();
        }

        void pick(int operation) {
            screen.onActivityResult(operation, Activity.RESULT_OK, picked);
        }

        Backup.Change snapshot() throws Exception {
            Object transfer = screen.onRetainNonConfigurationInstance();
            Field undo = transfer.getClass().getDeclaredField("undo");
            undo.setAccessible(true);
            return (Backup.Change) undo.get(transfer);
        }

        void brokenDisk() throws Exception {
            SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
            when(editor.clear()).thenReturn(editor);
            SharedPreferences broken = spy(stored);
            doReturn(editor).when(broken).edit();
            Field prefs = Settings.class.getDeclaredField("preferences");
            prefs.setAccessible(true);
            prefs.set(null, broken);
        }
    }

    @Test
    public void aSlowProviderDoesNotBlockTheScreenOrSaveTheSameDocumentTwice() throws Exception {
        Documents d = new Documents();
        ByteArrayOutputStream saved = new ByteArrayOutputStream();
        CountDownLatch opened = new CountDownLatch(1), resume = new CountDownLatch(1);
        when(d.files.openOutputStream(d.uri, "wt")).thenAnswer(call -> {
            assertFalse(Thread.currentThread() == d.ui);
            opened.countDown();
            assertTrue(resume.await(5, TimeUnit.SECONDS));
            return saved;
        });
        d.pick(0);
        screen.onActivityResult(1, Activity.RESULT_CANCELED, d.picked);
        try (MockedStatic<Toast> toasts = org.mockito.Mockito.mockStatic(Toast.class)) {
            Toast notice = mock(Toast.class);
            toasts.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), anyInt())).thenReturn(notice);
            d.pick(1);
            assertTrue(opened.await(5, TimeUnit.SECONDS));
            d.pick(1);
            assertTrue(d.callbacks.isEmpty());
            assertTrue(d.messages.isEmpty());
        } finally {
            resume.countDown();
        }
        d.finish();
        assertEquals("Settings exported", d.messages.get(0));
        assertTrue(saved.toString("UTF-8").contains("ViolaTV"));
        saved.reset();
        d.pick(3);
        d.finish();
        assertTrue(saved.toString("UTF-8").contains("Detailed log:"));
        verify(d.files, times(2)).openOutputStream(d.uri, "wt");
        doReturn(null).when(d.files).openOutputStream(d.uri, "wt");
        d.pick(1);
        d.finish();
        assertEquals("Couldn't export", d.messages.get(2));
        d.pick(3);
        d.finish();
        assertEquals("Couldn't save", d.messages.get(3));
    }

    @Test
    public void aSecondOperationCannotStartSilentlyWhileTheFirstIsPending() throws Exception {
        Documents d = new Documents();
        when(d.files.openOutputStream(d.uri, "wt")).thenReturn(new ByteArrayOutputStream());
        d.pick(1);
        try (MockedStatic<Toast> toasts = org.mockito.Mockito.mockStatic(Toast.class)) {
            Toast notice = mock(Toast.class);
            toasts.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), anyInt())).thenReturn(notice);
            screen.reset();
            verify(notice).show();
            d.pick(2);
            verify(notice, times(2)).show();
        } finally {
            d.finish();
        }
        verify(d.files, never()).openInputStream(any());
        assertEquals("Settings exported", d.messages.get(0));
        assertTrue(d.callbacks.isEmpty());
    }

    @Test
    public void aBusyScreenDoesNotAskAndroidToCreateAnUnusedFile() throws Exception {
        Documents d = new Documents();
        when(d.files.openInputStream(d.uri)).thenReturn(null);
        List<String> actions = new ArrayList<>();
        try (MockedStatic<Toast> toasts = org.mockito.Mockito.mockStatic(Toast.class);
             MockedConstruction<Intent> intents = mockConstruction(Intent.class, (intent, start) -> {
                 actions.add((String) start.arguments().get(0));
                 when(intent.addCategory(Intent.CATEGORY_OPENABLE)).thenReturn(intent);
                 when(intent.setType(anyString())).thenReturn(intent);
                 when(intent.putExtra(eq(Intent.EXTRA_TITLE), anyString())).thenReturn(intent);
             })) {
            Toast notice = mock(Toast.class);
            toasts.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), anyInt())).thenReturn(notice);
            d.pick(2);
            try {
                screen.pickDocument(1, "application/json", "settings.json");
                verify(screen, never()).startActivityForResult(any(), anyInt());
                verify(notice).show();
                assertTrue(actions.isEmpty());
            } finally {
                d.finish();
            }
            screen.pickDocument(1, "application/json", "settings.json");
            screen.pickDocument(2, "*/*", "settings.json");
            screen.pickDocument(3, "text/plain", "trace.txt");
            assertEquals(java.util.Arrays.asList(Intent.ACTION_CREATE_DOCUMENT, Intent.ACTION_OPEN_DOCUMENT,
                    Intent.ACTION_CREATE_DOCUMENT), actions);
            for (int i = 0; i < actions.size(); i++) verify(screen).startActivityForResult(intents.constructed().get(i), i + 1);
        }
    }

    @Test
    public void importCanUndoAndAnUnreadableFileCannotClaimSuccess() throws Exception {
        Documents d = new Documents();
        String input = "{\"app\":\"ViolaTV\",\"switches\":{\"danmaku.chat\":true}}";
        when(d.files.openInputStream(d.uri)).thenReturn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))).thenReturn(null);
        d.pick(2);
        d.finish();
        verify(screen).showGroup(Features.GROUP_CORE);
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        assertEquals("1 setting imported", d.messages.get(0));
        d.undo.run();
        d.finish();
        assertFalse(Settings.switched(Features.DANMAKU_CHAT));
        verify(screen, times(2)).showGroup(Features.GROUP_CORE);
        d.pick(2);
        d.finish();
        assertEquals("Couldn't import this file", d.messages.get(1));
        assertNull(d.undo);
    }

    @Test
    public void undoUsesTheSettingsAtCommitIncludingEditsMadeWhileTheFileOpened() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        CountDownLatch opened = new CountDownLatch(1), resume = new CountDownLatch(1);
        when(d.files.openInputStream(d.uri)).thenAnswer(call -> {
            assertFalse(Thread.holdsLock(Settings.class));
            opened.countDown();
            assertTrue(resume.await(5, TimeUnit.SECONDS));
            return new ByteArrayInputStream("{\"app\":\"ViolaTV\",\"paused\":true}".getBytes(StandardCharsets.UTF_8));
        });
        try {
            d.pick(2);
            assertTrue(opened.await(5, TimeUnit.SECONDS));
            Settings.keep(d.app, key, "new-key");
            Settings.set(d.app, Features.DANMAKU_CHAT, true);
        } finally {
            resume.countDown();
        }
        d.finish();
        assertTrue(Settings.paused());
        d.undo.run();
        d.finish();
        assertFalse(Settings.paused());
        assertTrue(Settings.switched(Features.DANMAKU_CHAT));
        assertArrayEquals(new String[]{"new-key"}, Settings.words(key));
    }

    @Test
    public void leavingBeforeTheProviderReturnsDoesNotApplyTheImport() throws Exception {
        Documents d = new Documents();
        CountDownLatch opened = new CountDownLatch(1), resume = new CountDownLatch(1);
        when(d.files.openInputStream(d.uri)).thenAnswer(call -> {
            opened.countDown();
            assertTrue(resume.await(5, TimeUnit.SECONDS));
            return new ByteArrayInputStream("{\"app\":\"ViolaTV\",\"paused\":true}".getBytes(StandardCharsets.UTF_8));
        });
        try {
            d.pick(2);
            assertTrue(opened.await(5, TimeUnit.SECONDS));
            screen.onDestroy();
        } finally {
            resume.countDown();
        }
        d.finish();
        assertFalse(Settings.paused());
        assertTrue(d.messages.isEmpty());
    }

    @Test
    public void resetAndUndoEachReportAFailedCommit() throws Exception {
        Documents d = new Documents();
        Presets.startsOffered(screen);
        screen.reset();
        d.finish();
        assertTrue(Presets.offerStarts(screen));
        d.undo.run();
        d.finish();
        assertFalse(Presets.offerStarts(screen));
        screen.reset();
        d.finish();
        d.brokenDisk();
        d.undo.run();
        d.finish();
        assertTrue(d.messages.get(2).startsWith("Couldn't undo this change"));
        assertNotNull(d.undo);
        screen.reset();
        d.finish();
        assertTrue(d.messages.get(3).startsWith("Couldn't reset settings"));
        assertNotNull(d.undo);
    }

    @Test
    public void rotationDoesNotInterruptAnAlreadyOpenedOutputDocument() throws Exception {
        Documents d = new Documents();
        CountDownLatch opened = new CountDownLatch(1), resume = new CountDownLatch(1), done = new CountDownLatch(1);
        ByteArrayOutputStream saved = new ByteArrayOutputStream();
        when(d.files.openOutputStream(d.uri, "wt")).thenReturn(new java.io.OutputStream() {
            @Override public void write(int b) { saved.write(b); }
            @Override public void write(byte[] bytes) throws java.io.IOException {
                opened.countDown();
                try {
                    if (resume.await(3, TimeUnit.SECONDS)) saved.write(bytes);
                } catch (InterruptedException cancelled) {
                    throw new java.io.InterruptedIOException();
                } finally {
                    done.countDown();
                }
            }
        });
        d.pick(1);
        assertTrue(opened.await(3, TimeUnit.SECONDS));
        doReturn(true).when(screen).isChangingConfigurations();
        doReturn(true).when(screen).isDestroyed();
        screen.onDestroy();
        resume.countDown();
        assertTrue(done.await(3, TimeUnit.SECONDS));
        assertTrue(saved.toString("UTF-8").contains("ViolaTV"));
        d.finish();
        assertTrue(d.messages.isEmpty());
    }

    private void createPage(Object retained, Bundle state) {
        Window window = mock(Window.class);
        when(window.getDecorView()).thenReturn(mock(View.class));
        doReturn(window).when(screen).getWindow();
        doReturn(retained).when(screen).getLastNonConfigurationInstance();
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class, (frame, setup) ->
                when(frame.getViewTreeObserver()).thenReturn(mock(ViewTreeObserver.class)))) {
            screen.onCreate(state);
        }
    }

    private Documents rotate() throws Exception {
        Object retained = screen.onRetainNonConfigurationInstance();
        assertNotNull(retained);
        Resources resources = screen.getResources();
        doReturn(true).when(screen).isChangingConfigurations();
        screen.onDestroy();
        screen = spy(new SettingsActivity());
        doReturn(resources).when(screen).getResources();
        doReturn(new ApplicationInfo()).when(screen).getApplicationInfo();
        doReturn("tv.twitch.android.app.violatv").when(screen).getPackageName();
        Documents replacement = new Documents();
        createPage(retained, null);
        setField(screen, "japanese", false);
        assertEquals(retained, screen.onRetainNonConfigurationInstance());
        Intent intent = mock(Intent.class);
        when(intent.getIntExtra(anyString(), anyInt())).thenReturn(Features.GROUP_CORE);
        doReturn(intent).when(screen).getIntent();
        screen.onResume();
        verify(screen).showGroup(Features.GROUP_CORE);
        return replacement;
    }

    @Test
    public void restoringThePaneKeepsTheSelectionAndOlderStateOpensTheDirectory() {
        String key = "io.github.sabopura.violatv.group";
        Bundle old = mock(Bundle.class);
        when(old.getInt(eq(key), anyInt())).thenAnswer(call -> call.getArgument(1));
        createPage(null, old);
        assertEquals(-1, screen.activeGroup);

        int selected = Features.GROUP[Features.DANMAKU_CHAT];
        Bundle saved = mock(Bundle.class);
        when(saved.getInt(key, -1)).thenReturn(selected);
        createPage(null, saved);
        assertEquals(selected, screen.activeGroup);
        Bundle next = mock(Bundle.class);
        screen.onSaveInstanceState(next);
        verify(next).putInt(key, selected);
    }

    @Test
    public void unfoldingBeforeTheFirstFrameKeepsTheShortcutAndUsesTheCategoryDefault() {
        String group = "io.github.sabopura.violatv.group";
        String feature = "io.github.sabopura.violatv.feature";
        Configuration cfg = screen.getResources().getConfiguration();
        cfg.screenWidthDp = 760;
        cfg.screenHeightDp = 840;
        doReturn(screen.getPackageName()).when(screen).getCallingPackage();
        Intent child = screen.getIntent();
        when(child.hasExtra(group)).thenReturn(true);
        when(child.getIntExtra(group, -1)).thenReturn(Features.GROUP[Features.CHAT_LOOK]);
        when(child.getIntExtra(feature, -1)).thenReturn(Features.CHAT_LOOK);
        when(child.getBooleanExtra(anyString(), anyBoolean())).thenAnswer(call -> call.getArgument(1));
        screen.onResume();
        verify(screen).setResult(Activity.RESULT_OK, child);
        verify(child, never()).putExtra(eq("preview_collapsed"), anyBoolean());
        verify(child, never()).putExtra(eq("expanded_section"), anyInt());
        verify(child, never()).removeExtra(feature);

        Intent parent = mock(Intent.class);
        doReturn(parent).when(screen).getIntent();
        screen.onActivityResult(8, Activity.RESULT_OK, child);
        assertEquals(Features.GROUP[Features.CHAT_LOOK], screen.activeGroup);
        assertTrue(screen.previewCollapsed);
        verify(parent).putExtra(feature, Features.CHAT_LOOK);
    }

    @Test
    public void coreIsAnOpenedCategoryEvenThoughItsIndexIsZero() {
        assertRestoredCategory(Features.GROUP_CORE, -1, false);
    }

    @Test
    public void restoringOpenedSettingsDoesNotReplayTheOriginalShortcut() {
        assertRestoredCategory(Features.GROUP[Features.CHAT_LOOK], Features.CHAT_FIRST_MESSAGE, true);
    }

    private void assertRestoredCategory(int group, int section, boolean collapsed) {
        String key = "io.github.sabopura.violatv.group";
        String feature = "io.github.sabopura.violatv.feature";
        Intent child = screen.getIntent();
        when(child.hasExtra(key)).thenReturn(true);
        when(child.getIntExtra(key, -1)).thenReturn(group);
        when(child.getIntExtra(feature, -1)).thenReturn(group == Features.GROUP_CORE ? Features.CORE_SELF_REPAIR : Features.CHAT_LOOK);
        Bundle state = mock(Bundle.class);
        when(state.getInt(key, -1)).thenReturn(group);
        when(state.getInt("expanded_section", -1)).thenReturn(section);
        when(state.getBoolean("preview_collapsed", false)).thenReturn(collapsed);
        createPage(null, state);
        verify(child).removeExtra(feature);
        screen.getResources().getConfiguration().screenWidthDp = 760;
        screen.getResources().getConfiguration().screenHeightDp = 840;
        doReturn(screen.getPackageName()).when(screen).getCallingPackage();
        screen.onResume();
        verify(child).putExtra("expanded_section", section);
        verify(child).putExtra("preview_collapsed", collapsed);
        verify(screen).setResult(Activity.RESULT_OK, child);
    }

    @Test
    public void aShortcutToAnUnpatchedCategoryReturnsToTheDirectory() throws Exception {
        Intent intent = mock(Intent.class);
        int group = Features.GROUP[Features.DANMAKU_CHAT];
        when(intent.getIntExtra("io.github.sabopura.violatv.group", -1)).thenReturn(group);
        doReturn(intent).when(screen).getIntent();
        setField(screen, "patched", mock(Patched.class));
        doNothing().when(screen).restartBand();
        doNothing().when(screen).showGroup(anyInt());
        doNothing().when(screen).showTop();

        screen.onResume();

        verify(screen).showTop();
        verify(screen, never()).showGroup(anyInt());
    }

    @Test
    public void aResetCanBeUndoneAfterAConfigurationChangeIncludingItsKeys() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        d.finish();
        assertEquals(0, Settings.words(key).length);
        Documents replacement = rotate();
        assertNotNull(replacement.undo);
        replacement.undo.run();
        replacement.finish();
        assertArrayEquals(new String[]{"private"}, Settings.words(key));
    }

    @Test
    public void finishingAResetDiscardsItsPrivateUndo() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        d.finish();
        Backup.Change snapshot = d.snapshot();
        screen.onDestroy();
        d.undo.run();
        assertTrue(d.callbacks.isEmpty());
        assertFalse(snapshot.undo(d.app));
        assertEquals(0, Settings.words(key).length);
    }

    @Test
    public void invalidDocumentsCannotEvictAPreviousUndo() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        d.finish();
        when(d.files.openInputStream(d.uri)).thenAnswer(call -> new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)));
        for (int i = 0; i < 5; i++) {
            d.pick(2);
            d.finish();
            assertTrue(d.messages.get(i + 1).startsWith("Couldn't import this file"));
            assertNotNull(d.undo);
        }
        Documents replacement = rotate();
        assertNotNull(replacement.undo);
        assertEquals("You can undo the last reset.", replacement.messages.get(0));
        replacement.undo.run();
        replacement.finish();
        assertArrayEquals(new String[]{"private"}, Settings.words(key));
    }

    @Test
    public void anExportDoesNotKeepAnEarlierResetAliveAfterClosing() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        d.finish();
        Backup.Change earlier = d.snapshot();
        when(d.files.openOutputStream(d.uri, "wt")).thenReturn(new ByteArrayOutputStream());
        d.pick(1);
        d.finish();
        assertTrue(d.messages.get(1).startsWith("Settings exported"));
        screen.onDestroy();
        assertFalse(earlier.undo(d.app));
        assertEquals(0, Settings.words(key).length);
    }

    @Test
    public void aSecondResetDiscardsTheFirstPrivateSnapshot() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "first");
        screen.reset();
        d.finish();
        Backup.Change snapshot = d.snapshot();
        Runnable first = d.undo;
        Settings.keep(d.app, key, "second");
        screen.reset();
        d.finish();
        first.run();
        assertTrue(d.callbacks.isEmpty());
        assertFalse(snapshot.undo(d.app));
        assertEquals(0, Settings.words(key).length);
        assertNotNull(d.undo);
        d.undo.run();
        d.finish();
        assertArrayEquals(new String[]{"second"}, Settings.words(key));
    }

    @Test
    public void rotatingCannotExtendAnUndoDeadlineOrReplayAnExport() throws Exception {
        try (MockedStatic<SystemClock> time = org.mockito.Mockito.mockStatic(SystemClock.class)) {
            time.when(SystemClock::elapsedRealtime).thenReturn(1_000L);
            Documents d = new Documents();
            screen.reset();
            d.finish();
            time.when(SystemClock::elapsedRealtime).thenReturn(4_000L);
            Documents next = rotate();
            assertNotNull(next.undo);
            assertEquals(5_000L, next.duration);
            Backup.Change previous = next.snapshot();
            time.when(SystemClock::elapsedRealtime).thenReturn(9_000L);
            next.undo.run();
            assertTrue(next.callbacks.isEmpty());
            Documents expired = rotate();
            assertTrue(expired.messages.isEmpty());
            assertFalse(previous.undo(expired.app));
            when(expired.files.openOutputStream(expired.uri, "wt")).thenReturn(new ByteArrayOutputStream());
            expired.pick(1);
            expired.finish();
            assertEquals("Settings exported", expired.messages.get(0));
            assertNull(expired.undo);
            assertTrue(rotate().messages.isEmpty());
        }
    }

    @Test
    public void anImportCountsThePauseSettingEvenWhenItIsTheOnlyOne() throws Exception {
        Documents d = new Documents();
        String pause = "{\"app\":\"ViolaTV\",\"paused\":true}";
        String two = "{\"app\":\"ViolaTV\",\"paused\":false,\"switches\":{\"danmaku.chat\":true}}";
        when(d.files.openInputStream(d.uri)).thenReturn(new ByteArrayInputStream(pause.getBytes(StandardCharsets.UTF_8)),
                new ByteArrayInputStream(two.getBytes(StandardCharsets.UTF_8)));
        d.pick(2);
        d.finish();
        assertTrue(Settings.paused());
        assertEquals("1 setting imported", d.messages.get(0));
        d.pick(2);
        d.finish();
        assertFalse(Settings.paused());
        assertEquals("2 settings imported", d.messages.get(1));
    }

    @Test
    public void exportingAfterImportPreservesItsUndoAcrossRotation() throws Exception {
        Documents d = new Documents();
        when(d.files.openInputStream(d.uri)).thenReturn(new ByteArrayInputStream(
                "{\"app\":\"ViolaTV\",\"paused\":true}".getBytes(StandardCharsets.UTF_8)));
        d.pick(2);
        d.finish();
        assertTrue(Settings.paused());
        when(d.files.openOutputStream(d.uri, "wt")).thenReturn(new ByteArrayOutputStream());
        d.pick(1);
        d.finish();
        assertTrue(d.messages.get(1).contains("undo the last import"));
        Documents next = rotate();
        assertEquals("You can undo the last import.", next.messages.get(0));
        next.undo.run();
        next.finish();
        assertFalse(Settings.paused());
        assertTrue(rotate().messages.isEmpty());
    }

    @Test
    public void settingsEditedAfterResetCannotBeReplacedByAnOlderUndo() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        d.finish();
        Backup.Change previous = d.snapshot();
        Settings.pause(d.app, true);
        assertFalse(previous.undo(d.app));
        d.undo.run();
        verify(screen).getApplicationContext(); // Only the original reset started a worker.
        assertTrue(d.callbacks.isEmpty());
        assertTrue(Settings.paused());
        assertEquals(0, Settings.words(key).length);
        assertTrue(rotate().messages.isEmpty());
    }

    @Test
    public void anEditWhileTheResetResultIsQueuedKeepsItsValueAndDiscardsTheOldKey() throws Exception {
        Documents d = new Documents();
        int key = Features.LIST_CHAT_TRANSLATE_DEEPL_KEY;
        Settings.keep(d.app, key, "private");
        screen.reset();
        Runnable callback = d.callbacks.poll(5, TimeUnit.SECONDS);
        assertNotNull(callback);
        Settings.keep(d.app, key, "replacement");
        callback.run();
        assertNull(d.undo);
        assertNull(d.snapshot());
        assertTrue(rotate().messages.isEmpty());
        assertArrayEquals(new String[]{"replacement"}, Settings.words(key));
    }

    @Test
    public void backgroundCompletionCannotOfferAnExpiredUndoWhenTheScreenReturns() throws Exception {
        try (MockedStatic<SystemClock> time = org.mockito.Mockito.mockStatic(SystemClock.class)) {
            time.when(SystemClock::elapsedRealtime).thenReturn(100L);
            Documents d = new Documents();
            doReturn(true).when(screen).isDestroyed();
            screen.reset();
            d.finish();
            assertTrue(d.messages.isEmpty());
            Backup.Change previous = d.snapshot();
            time.when(SystemClock::elapsedRealtime).thenReturn(60_200L);
            Documents next = rotate();
            assertNull(next.undo);
            assertFalse(previous.undo(next.app));
            assertTrue(rotate().messages.isEmpty());
        }
    }

    @Test
    public void anImmediateRebuildBeforeLayoutKeepsTheRestoredScrollPosition() throws Exception {
        Bundle state = mock(Bundle.class);
        when(state.getInt("scrolled", 0)).thenReturn(724);
        createPage(null, state);
        List<ViewTreeObserver.OnGlobalLayoutListener> listeners = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> labels = mockConstruction(TextView.class);
             MockedConstruction<ScrollView> rows = mockConstruction(ScrollView.class, (row, setup) -> {
                 ViewTreeObserver observer = mock(ViewTreeObserver.class);
                 when(row.getViewTreeObserver()).thenReturn(observer);
                 doAnswer(call -> listeners.add(call.getArgument(0))).when(observer).addOnGlobalLayoutListener(any());
             })) {
            screen.newPage(mock(View.class), mock(PreviewFrame.class), () -> {});
            Bundle pending = mock(Bundle.class);
            screen.onSaveInstanceState(pending);
            verify(pending).putInt("scrolled", 724);
            screen.newPage(mock(View.class), mock(PreviewFrame.class), () -> {});
            ScrollView current = rows.constructed().get(1);
            when(current.isLaidOut()).thenReturn(true);
            for (ViewTreeObserver.OnGlobalLayoutListener listener : listeners) listener.onGlobalLayout();
            verify(current).scrollTo(0, 724);
            when(current.getScrollY()).thenReturn(321);
            Bundle laidOut = mock(Bundle.class);
            screen.onSaveInstanceState(laidOut);
            verify(laidOut).putInt("scrolled", 321);
        }
    }

    @Test
    public void aCompletedExportIsNotRepeatedOnRotation() throws Exception {
        Documents d = new Documents();
        when(d.files.openOutputStream(d.uri, "wt")).thenReturn(new ByteArrayOutputStream());
        d.pick(1);
        d.finish();
        assertTrue(rotate().messages.isEmpty());
    }

    @Test
    public void aFinishedOrRotatedScreenDoesNotTakeAFileCallback() throws Exception {
        Documents d = new Documents();
        d.pick(1);
        doReturn(true).when(screen).isDestroyed();
        d.finish();
        assertTrue(d.messages.isEmpty());
        screen.onDestroy();
    }

    @Test
    public void anUnexpectedStorageErrorStillLetsTheNextTransferRun() throws Exception {
        Documents d = new Documents();
        doReturn(null).doReturn(d.app).when(screen).getApplicationContext();
        d.pick(3);
        d.finish();
        assertEquals("Couldn't finish the settings operation", d.messages.get(0));
        d.pick(1);
        d.finish();
        assertEquals("Couldn't export", d.messages.get(1));
    }

    @Test
    public void notificationDetailsReadOnceInTheBackgroundAndIgnoreDetachedRows() throws Exception {
        Documents d = new Documents();
        PackageManager packages = mock(PackageManager.class);
        when(packages.getApplicationInfo(anyString(), eq(0))).thenReturn(new ApplicationInfo());
        when(d.app.getPackageManager()).thenReturn(packages);
        doReturn(mock(NotificationManager.class)).when(d.app).getSystemService(Context.NOTIFICATION_SERVICE);
        doReturn(mock(PowerManager.class)).when(d.app).getSystemService(Context.POWER_SERVICE);
        java.util.concurrent.atomic.AtomicReference<Thread> reader = new java.util.concurrent.atomic.AtomicReference<>();
        when(d.app.getFilesDir()).thenAnswer(call -> {
            reader.set(Thread.currentThread());
            return null;
        });
        try (MockedConstruction<TextView> labels = mockConstruction(TextView.class);
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class)) {
            LinearLayout page = mock(LinearLayout.class);
            setField(screen, "page", page);
            LinearLayout details = (LinearLayout) screen.notifications(true);
            // During the first onResume, a fast check completes before Android has attached the page.
            when(details.getParent()).thenReturn(page);
            assertFalse(details.isAttachedToWindow());
            d.finish();
            verify(d.app).getFilesDir();
            assertNotNull(reader.get());
            assertFalse("notification check ran on the UI thread", reader.get() == d.ui);
            verify(details).removeAllViews();
            LinearLayout top = (LinearLayout) screen.notifications(false);
            when(top.getParent()).thenReturn(page);
            when(top.isAttachedToWindow()).thenReturn(true);
            d.finish();
            verify(top).removeAllViews();
            LinearLayout closed = (LinearLayout) screen.notifications(false);
            when(closed.getParent()).thenReturn(page);
            setField(screen, "page", mock(LinearLayout.class));
            d.finish();
            verify(closed, never()).removeAllViews();
            screen.onDestroy();
        }
    }

    @Test
    public void secretMaskReplacesCharactersWithBulletsWhilePreservingLineBreaksAndLiveEdits() {
        SettingsActivity.SecretMask mask = SettingsActivity.SecretMask.INSTANCE;
        assertTrue(mask instanceof PasswordTransformationMethod);
        assertNull(mask.getTransformation(null, null));
        mask.onFocusChanged(mock(View.class), "secret", true, View.FOCUS_DOWN, new Rect());

        StringBuilder live = new StringBuilder("sk-12\r\nhttps://p.example/live?k=秘密\nok");
        CharSequence transformed = mask.getTransformation(live, mock(View.class));
        assertNotNull(transformed);
        assertEquals(live.length(), transformed.length());
        assertEquals("•••••\r\n•••••••••••••••••••••••••••\n••", transformed.toString());
        assertEquals("•\r\n••", transformed.subSequence(4, 9).toString());

        char[] dest = new char[]{'_', '_', '_', '_', '_', '_'};
        ((GetChars) transformed).getChars(4, 8, dest, 1);
        assertArrayEquals(new char[]{'_', '•', '\r', '\n', '•', '_'}, dest);

        // Mutating the underlying CharSequence (as EditText's Editable does) updates the masked view immediately.
        live.append("\nend");
        assertEquals(live.length(), transformed.length());
        assertEquals("•••••\r\n•••••••••••••••••••••••••••\n••\n•••", transformed.toString());
    }

    @Test
    public void secretListRowMasksByDefaultTogglesShowAndHideInBothLanguagesAndSavesChanges() throws ReflectiveOperationException {
        Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                "https://a.example/{channel}?token=abc",
                "https://b.example/{url}?key=xyz");
        int[] changedCount = {0};

        int baseType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        int maskedType = baseType | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        int visibleType = baseType | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;

        // Japanese secret row: starts masked with PasswordTransformationMethod, autofill disabled, TalkBack masked,
        // 48dp "表示" toggle; tapping reveals & hides while preserving cursor selection and suppressing spurious saves.
        setField(screen, "japanese", true);
        String[] currentText = {""};
        int[] sel = {5, 12};
        List<TextWatcher> watchers = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class, (field, ctx) -> {
                 doAnswer(inv -> {
                     CharSequence arg = inv.getArgument(0);
                     currentText[0] = arg == null ? "" : arg.toString();
                     return null;
                 }).when(field).setText(any(CharSequence.class));
                 when(field.getText()).thenAnswer(inv -> {
                     if (currentText[0] == null) return null;
                     Editable ed = mock(Editable.class);
                     String val = currentText[0];
                     when(ed.length()).thenReturn(val.length());
                     when(ed.charAt(anyInt())).thenAnswer(c -> val.charAt(c.getArgument(0)));
                     when(ed.subSequence(anyInt(), anyInt())).thenAnswer(c -> val.subSequence(c.getArgument(0), c.getArgument(1)));
                     when(ed.toString()).thenReturn(val);
                     return ed;
                 });
                 when(field.length()).thenAnswer(inv -> currentText[0] == null ? 0 : currentText[0].length());
                 when(field.getSelectionStart()).thenAnswer(inv -> sel[0]);
                 when(field.getSelectionEnd()).thenAnswer(inv -> sel[1]);
                 doAnswer(inv -> {
                     watchers.add(inv.getArgument(0));
                     return null;
                 }).when(field).addTextChangedListener(any(TextWatcher.class));
                 // Real Android TextView.setInputType re-applies transformation and fires afterTextChanged.
                 doAnswer(inv -> {
                     Editable ed = field.getText();
                     for (TextWatcher w : watchers) w.afterTextChanged(ed);
                     return null;
                 }).when(field).setInputType(anyInt());
             })) {
            assertNotNull(screen.listRow(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, () -> changedCount[0]++));
            assertEquals(2, layouts.constructed().size());
            assertEquals(2, texts.constructed().size());
            assertEquals(1, edits.constructed().size());

            TextView title = texts.constructed().get(0);
            TextView toggle = texts.constructed().get(1);
            EditText field = edits.constructed().get(0);

            verify(title).setText("カスタム URL");
            verify(toggle).setText("表示");
            verify(toggle).setMinHeight(96);
            verify(toggle).setMinWidth(96);
            verify(toggle).setContentDescription("カスタム URLを表示");
            verify(field).setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            verify(field).setInputType(maskedType);
            verify(field).setText("https://a.example/{channel}?token=abc\nhttps://b.example/{url}?key=xyz");
            verify(field).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);

            // AccessibilityDelegate masks TalkBack node info while hidden, preserves hint when empty, and leaves unmasked when shown.
            ArgumentCaptor<View.AccessibilityDelegate> a11y = ArgumentCaptor.forClass(View.AccessibilityDelegate.class);
            verify(field).setAccessibilityDelegate(a11y.capture());
            AccessibilityNodeInfo maskedInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, maskedInfo);
            verify(maskedInfo).setPassword(true);
            verify(maskedInfo).setText("•••••••••••••••••••••••••••••••••••••\n•••••••••••••••••••••••••••••••");

            String savedText = currentText[0];
            currentText[0] = "";
            AccessibilityNodeInfo emptyInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, emptyInfo);
            verify(emptyInfo).setPassword(true);
            verify(emptyInfo, never()).setText(any());

            currentText[0] = null;
            AccessibilityNodeInfo nullInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, nullInfo);
            verify(nullInfo).setPassword(true);
            verify(nullInfo, never()).setText(any());
            currentText[0] = savedText;

            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(toggle).setOnClickListener(click.capture());

            InOrder order = inOrder(field, toggle);
            click.getValue().onClick(toggle);
            order.verify(field).setInputType(visibleType);
            order.verify(field).setTypeface(any());
            order.verify(field).setTransformationMethod(null);
            order.verify(field).setSelection(5, 12);
            order.verify(toggle).setText("隠す");
            order.verify(toggle).setContentDescription("カスタム URLを隠す");
            assertEquals("Show/Hide toggle must not fire spurious Settings.keep/onChanged", 0, changedCount[0]);

            AccessibilityNodeInfo visibleInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, visibleInfo);
            verify(visibleInfo, never()).setPassword(true);
            verify(visibleInfo, never()).setText(any());

            // Selection past length is clamped cleanly on re-mask.
            sel[0] = 500;
            sel[1] = 600;
            int expectedLen = savedText.length();
            click.getValue().onClick(toggle);
            order.verify(field).setInputType(maskedType);
            order.verify(field).setTypeface(any());
            order.verify(field).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);
            order.verify(field).setSelection(expectedLen, expectedLen);
            order.verify(toggle).setText("表示");
            order.verify(toggle).setContentDescription("カスタム URLを表示");
            assertEquals(0, changedCount[0]);

            // Negative selection (unfocused field) skips setSelection without throwing.
            sel[0] = -1;
            sel[1] = 0;
            click.getValue().onClick(toggle);
            sel[0] = 0;
            sel[1] = -1;
            click.getValue().onClick(toggle);
            verify(field, times(2)).setSelection(anyInt(), anyInt());

            ArgumentCaptor<TextWatcher> watcher = ArgumentCaptor.forClass(TextWatcher.class);
            verify(field).addTextChangedListener(watcher.capture());
            watcher.getValue().beforeTextChanged("x", 0, 0, 1);
            watcher.getValue().onTextChanged("x", 0, 0, 1);
            Editable edited = mock(Editable.class);
            when(edited.toString()).thenReturn("https://c.example/{channel}?token=new\nhttps://d.example/{channel}");
            watcher.getValue().afterTextChanged(edited);
            assertEquals(1, changedCount[0]);
            assertArrayEquals(
                    new String[]{"https://c.example/{channel}?token=new", "https://d.example/{channel}"},
                    Settings.words(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS));
        }

        // English secret row: "Show" <-> "Hide" with accessible English descriptions.
        setField(screen, "japanese", false);
        try (MockedConstruction<LinearLayout> ignored = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class)) {
            assertNotNull(screen.listRow(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, () -> changedCount[0]++));
            assertEquals(2, texts.constructed().size());
            TextView toggle = texts.constructed().get(1);
            EditText field = edits.constructed().get(0);

            verify(toggle).setText("Show");
            verify(toggle).setContentDescription("Show OpenAI API key");
            verify(field, times(1)).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);

            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(toggle).setOnClickListener(click.capture());
            click.getValue().onClick(toggle);
            verify(field).setInputType(visibleType);
            verify(field).setTransformationMethod(null);
            verify(toggle).setText("Hide");
            verify(toggle).setContentDescription("Hide OpenAI API key");

            click.getValue().onClick(toggle);
            verify(field, times(2)).setInputType(maskedType);
            verify(field, times(2)).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);
            verify(toggle, atLeastOnce()).setText("Show");
            verify(toggle, atLeastOnce()).setContentDescription("Show OpenAI API key");
        }
    }

    @Test
    public void menuVisibilityHasSwitchesInsteadOfAnEditableListOfCodes() {
        Runnable redraw = mock(Runnable.class);
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<io.github.sabopura.violatv.appearance.MenuVisibility> rows =
                     mockConstruction(io.github.sabopura.violatv.appearance.MenuVisibility.class,
                             (row, call) -> assertSame(redraw, call.arguments().get(1)))) {
            assertNotNull(screen.listRow(Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN, redraw));
            assertEquals(1, rows.constructed().size());
        }
    }

    @Test
    public void nonSecretListRowStaysPlainTextWithoutShowHideToggle() throws ReflectiveOperationException {
        Switches.list(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "spoiler");
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class);
                 MockedConstruction<EditText> edits = mockConstruction(EditText.class)) {
                assertNotNull(screen.listRow(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, () -> {}));
                assertEquals(1, layouts.constructed().size());
                assertEquals(1, texts.constructed().size());
                assertEquals(1, edits.constructed().size());
                verify(edits.constructed().get(0), never()).setTransformationMethod(any());
                verify(texts.constructed().get(0), never()).setOnClickListener(any());
            }
        }
    }

    @Test
    public void firstSentenceAndDetailsSplitCleanlyAndMatchSearch() throws ReflectiveOperationException {
        assertEquals("", SettingsActivity.firstSentence(null, false));
        assertEquals("", SettingsActivity.firstSentence("", true));
        assertEquals("Single sentence.", SettingsActivity.firstSentence("Single sentence.", false));
        assertEquals("1 文だけです。", SettingsActivity.firstSentence("1 文だけです。", true));

        // Ignores periods inside quotes, parentheses, and domain/version tokens.
        assertEquals(
                "Stops Comscore (scorecardresearch.com and \"a. b.\") from starting.",
                SettingsActivity.firstSentence("Stops Comscore (scorecardresearch.com and \"a. b.\") from starting. Nothing is sent.", false));
        assertEquals(
                "帯（例：「😂。草。」や 1 行に 1 つ。）にまとめます。",
                SettingsActivity.firstSentence("帯（例：「😂。草。」や 1 行に 1 つ。）にまとめます。会話が残ります。", true));
        assertEquals("", SettingsActivity.remainderAfterFirstSentence(null, "a"));
        assertEquals("", SettingsActivity.remainderAfterFirstSentence("abc", "abc"));
        assertEquals("Second line.", SettingsActivity.remainderAfterFirstSentence("First line. Second line.", "First line."));

        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            String proxyDetails = SettingsActivity.detailsText(Features.ADS_PLAYLIST_PROXY, ja, true);
            assertTrue(proxyDetails.startsWith(ja ? Features.DOES_JA[Features.ADS_PLAYLIST_PROXY] : Features.DOES_EN[Features.ADS_PLAYLIST_PROXY]));
            String visible = SettingsActivity.shortTitle(Features.ADS_PLAYLIST_PROXY, ja);
            assertTrue(proxyDetails.contains("as.luminous.dev"));
            assertTrue(proxyDetails.contains(ja ? "通信先：" : "Connects to:"));
            assertTrue(proxyDetails.contains(ja ? "補足・しないこと：" : "Notes & limits: "));

            String plainDetails = SettingsActivity.detailsText(Features.CORE_SELF_REPAIR, ja, false);
            org.junit.Assert.assertFalse(plainDetails.contains("as.luminous.dev"));
            assertTrue(plainDetails.contains(ja ? "補足・しないこと：" : "Notes & limits: "));

            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(visible, proxyDetails, null));
            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(visible, proxyDetails, ""));
            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(visible, proxyDetails, ja ? "プロキシ" : "proxy"));
            assertTrue(SettingsActivity.searchMatchesCollapsedDetails(visible, proxyDetails, "luminous.dev"));
            assertTrue(screen.searchable(Features.ADS_PLAYLIST_PROXY).contains("luminous.dev"));
        }

        // 48dp ⓘ button toggles inline details visibility and updates accessibility labels in both languages.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                TextView body = mock(TextView.class);
                TextView btn = screen.detailsInfoButton("Danmaku", body, false);
                assertNotNull(btn);
                verify(btn).setMinWidth(96);
                verify(btn).setMinHeight(96);
                verify(btn).setContentDescription(ja ? "Danmakuの詳細を開く" : "Show details for Danmaku");

                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(btn).setOnClickListener(click.capture());
                click.getValue().onClick(btn);
                verify(body).setVisibility(View.VISIBLE);
                verify(btn).setContentDescription(ja ? "Danmakuの詳細を閉じる" : "Hide details for Danmaku");

                click.getValue().onClick(btn);
                verify(body).setVisibility(View.GONE);
            }
        }
    }

    @Test
    public void onOnlyFilterChipAndControlStripToggleStateAndAccessibility() throws ReflectiveOperationException {
        Switches.set(Features.DANMAKU_CHAT, false);
        assertTrue(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, false));
        org.junit.Assert.assertFalse(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, true));
        Switches.set(Features.DANMAKU_CHAT, true);
        assertTrue(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, true));

        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            screen.onOnly = false;
            int[] toggled = {0};
            try (MockedConstruction<LinearLayout> ignored = mockConstruction(LinearLayout.class);
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                assertNotNull(screen.controlStrip(() -> toggled[0]++, mock(View.class)));
                TextView chip = texts.constructed().get(0);
                verify(chip).setMinHeight(96);
                verify(chip).setMinWidth(96);
                verify(chip).setText(ja ? "オンのみ" : "On only");

                ArgumentCaptor<View.AccessibilityDelegate> a11y = ArgumentCaptor.forClass(View.AccessibilityDelegate.class);
                verify(chip).setAccessibilityDelegate(a11y.capture());
                AccessibilityNodeInfo info = mock(AccessibilityNodeInfo.class);
                a11y.getValue().onInitializeAccessibilityNodeInfo(chip, info);
                verify(info).setCheckable(true);
                verify(info).setChecked(false);

                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(chip).setOnClickListener(click.capture());
                click.getValue().onClick(chip);
                assertTrue(screen.onOnly);
                assertEquals(1, toggled[0]);
            }
        }
    }

    @Test
    public void previewLayoutModesTwoPanePinnedTopAndShortLandscapeWorkCleanly() throws ReflectiveOperationException {
        assertEquals(SettingsActivity.PREVIEW_INLINE, SettingsActivity.previewLayoutMode(null));

        Configuration shortLandscape = new Configuration();
        shortLandscape.screenWidthDp = 840;
        shortLandscape.screenHeightDp = 390;
        assertEquals(SettingsActivity.PREVIEW_INLINE, SettingsActivity.previewLayoutMode(shortLandscape));

        Configuration phonePortrait = new Configuration();
        phonePortrait.screenWidthDp = 411;
        phonePortrait.screenHeightDp = 891;
        assertEquals(SettingsActivity.PREVIEW_PINNED_TOP, SettingsActivity.previewLayoutMode(phonePortrait));

        Configuration foldUnfolded = new Configuration();
        foldUnfolded.screenWidthDp = 720;
        foldUnfolded.screenHeightDp = 840;
        assertEquals(SettingsActivity.PREVIEW_TWO_PANE, SettingsActivity.previewLayoutMode(foldUnfolded));

        // Verify preview(group) selection across groups and screen widths.
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse("{\"twitch\":\"32.5.0\",\"applied\":{\"playback.live_captions\":[\"x\"],\"playback.hide_buttons\":[\"x\"]},\"skipped\":{}}"));
        Configuration cfg = screen.getResources().getConfiguration();
        cfg.screenWidthDp = 411;
        cfg.screenHeightDp = 891;
        assertNull(screen.preview(Features.GROUP[Features.ADS_STITCHED]));
        assertNotNull(screen.preview(Features.GROUP[Features.CHAT_LOOK]));
        assertNotNull(screen.preview(Features.GROUP[Features.DANMAKU_CHAT]));
        assertNotNull(screen.preview(Features.GROUP[Features.INTERFACE_AMOLED]));
        assertNotNull(screen.preview(Features.GROUP[Features.INTERFACE_NOCTURNE]));

        // Playback group: null while both off; CaptionPreview when live_captions is on; PlayerPreview on 2-pane when hide_buttons is on.
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        assertNull("phone portrait keeps PlayerPreview inline under Hide player buttons",
                screen.preview(Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS]));
        cfg.screenWidthDp = 720;
        assertTrue(screen.preview(Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS]) instanceof PlayerPreview);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        assertTrue(screen.preview(Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS]) instanceof CaptionPreview);

        // Preview collapse toggle chip updates text, state, and invokes sync callback in both languages.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            screen.previewCollapsed = false;
            int[] synced = {0};
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                TextView btn = screen.previewToggleChip(() -> synced[0]++);
                verify(btn).setMinHeight(96);
                verify(btn).setMinWidth(96);
                verify(btn).setText(ja ? "▴ 見本を隠す" : "▴ Hide preview");
                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(btn).setOnClickListener(click.capture());
                click.getValue().onClick(btn);
                assertTrue(screen.previewCollapsed);
                assertEquals(1, synced[0]);
                verify(btn).setText(ja ? "▾ 見本を表示" : "▾ Show preview");
            }
        }

        // Exercise newPage(bar, pinned, onFilterToggle) across Two-Pane, Pinned-Top (open & collapsed + layout/scroll listeners), and Inline modes.
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        for (int[] dims : new int[][]{{720, 840}, {411, 891}, {840, 390}}) {
            cfg.screenWidthDp = dims[0];
            cfg.screenHeightDp = dims[1];
            screen.previewCollapsed = false;
            List<View.OnLayoutChangeListener> layoutListeners = new ArrayList<>();
            List<View.OnScrollChangeListener> scrollListeners = new ArrayList<>();
            int[] paddingTop = {0};
            try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class, (ll, c) -> {
                     when(ll.getPaddingTop()).thenAnswer(inv -> paddingTop[0]);
                     doAnswer(inv -> {
                         paddingTop[0] = inv.getArgument(1);
                         return null;
                     }).when(ll).setPadding(anyInt(), anyInt(), anyInt(), anyInt());
                 });
                 MockedConstruction<android.widget.FrameLayout> ignored2 = mockConstruction(android.widget.FrameLayout.class);
                 MockedConstruction<android.widget.ScrollView> scrolls = mockConstruction(android.widget.ScrollView.class, (sv, c) -> {
                     when(sv.getViewTreeObserver()).thenReturn(mock(android.view.ViewTreeObserver.class));
                     doAnswer(inv -> {
                         scrollListeners.add(inv.getArgument(0));
                         return null;
                     }).when(sv).setOnScrollChangeListener(any());
                 });
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                PreviewFrame mockPreview = mock(PreviewFrame.class);
                when(mockPreview.openHeight(anyInt())).thenReturn(300);
                when(mockPreview.shownHeight()).thenReturn(300);
                doAnswer(inv -> {
                    layoutListeners.add(inv.getArgument(0));
                    return null;
                }).when(mockPreview).addOnLayoutChangeListener(any());
                LinearLayout built = screen.newPage(mock(View.class), mockPreview, () -> {});
                assertNotNull(built);
                if (dims[0] == 411) {
                    assertEquals(300, paddingTop[0]);
                    when(mockPreview.open()).thenReturn(300);
                    for (View.OnLayoutChangeListener l : layoutListeners) l.onLayoutChange(mockPreview, 0, 0, 400, 300, 0, 0, 0, 0);
                    for (View.OnScrollChangeListener s : scrollListeners) s.onScrollChange(scrolls.constructed().get(0), 0, 120, 0, 0);
                    // Collapsing hides pinned preview + edge and zeroes page top padding without rebuilding page.
                    screen.previewCollapsed = true;
                    for (View.OnLayoutChangeListener l : layoutListeners) l.onLayoutChange(mockPreview, 0, 0, 400, 300, 0, 0, 0, 0);
                    verify(mockPreview).setVisibility(View.GONE);
                    assertEquals(0, paddingTop[0]);
                }
            }
        }
    }

    @Test
    public void foldedAdvancedSubOptionsModelPrimaryVsAdvancedControlsAndToggle() throws ReflectiveOperationException {
        assertTrue(SettingsActivity.foldsSubControls(Features.PLAYBACK_LIVE_CAPTIONS));
        assertTrue(SettingsActivity.foldsSubControls(Features.DANMAKU_CHAT));
        assertTrue(SettingsActivity.foldsSubControls(Features.DANMAKU_TRANSLATE));
        assertTrue(SettingsActivity.foldsSubControls(Features.INTERFACE_WATCH));
        assertTrue(SettingsActivity.foldsSubControls(Features.CHAT_FILTERS));

        // Pure checkbox hiding list (Hide player buttons) and <=3 control features do NOT fold.
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.PLAYBACK_HIDE_BUTTONS));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.ADS_PLAYLIST_PROXY));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.CHAT_TRANSLATE));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.CHAT_LOOK));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.PLAYBACK_MEDIA_NOTIFICATION));

        // Live captions keeps ASR engine, model, speech language, target language, and ASR keys primary; styling/threads/clean/deepl advanced.
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, -1, 0));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, -1, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, -1, 9));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, -1, 3));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 1));
        assertTrue(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 0));
        assertTrue(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, 0));

        // Danmaku keeps speed, size, opacity primary; color (+ hex), area, keep_clear, filter advanced.
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_SPEED, -1, 0));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_SIZE, -1, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_OPACITY, -1, 3));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_COLOR, -1, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.DANMAKU_CHAT, Features.LIST_DANMAKU_CHAT_COLOR_HEX,
                Features.CHOICE_DANMAKU_CHAT_COLOR, 0));

        // Watch keeps its 3 lists primary and folds schedule choices + checks.
        assertTrue(SettingsActivity.isPrimaryList(Features.INTERFACE_WATCH, Features.LIST_INTERFACE_WATCH_CHANNELS, -1, 0));
        assertTrue(SettingsActivity.isPrimaryList(Features.INTERFACE_WATCH, Features.LIST_INTERFACE_WATCH_WORDS, -1, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.INTERFACE_WATCH, Features.CHOICE_INTERFACE_WATCH_EVERY, -1, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryCheck(Features.INTERFACE_WATCH, 0));

        // Danmaku translate keeps its 3 choices + conditional deepl_key primary and folds exclude list.
        assertEquals(2, SettingsActivity.unconditionalChoiceOrder(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE));
        assertTrue(SettingsActivity.unconditionalChoiceOrder(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE) >= 4);
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, -1, 2));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE,
                Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, 9));
        assertTrue(SettingsActivity.isPrimaryList(Features.DANMAKU_TRANSLATE, Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY,
                Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.DANMAKU_TRANSLATE, Features.LIST_DANMAKU_TRANSLATE_EXCLUDE, -1, 0));

        // Generic fallback (e.g. chat.filters): first 3 primary, 4th advanced.
        assertTrue(SettingsActivity.isPrimaryList(Features.CHAT_FILTERS, Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, -1, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.CHAT_FILTERS, Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, -1, 3));
        assertTrue(SettingsActivity.isPrimaryCheck(Features.CHAT_FILTERS, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryCheck(Features.CHAT_FILTERS, 3));

        // Advanced section toggle expands and collapses in both languages with 48dp touch height.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                LinearLayout adv = mock(LinearLayout.class);
                TextView toggle = screen.advancedControlsToggle(adv, false);
                verify(toggle).setMinHeight(96);
                verify(toggle).setMinWidth(96);
                verify(toggle).setText(ja ? "▾ 見た目と詳細設定" : "▾ Appearance & advanced");
                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(toggle).setOnClickListener(click.capture());
                click.getValue().onClick(toggle);
                verify(adv).setVisibility(View.VISIBLE);
                verify(toggle).setText(ja ? "▴ 見た目と詳細設定を閉じる" : "▴ Hide appearance & advanced");
                click.getValue().onClick(toggle);
                verify(adv).setVisibility(View.GONE);
            }
        }
    }

    @Test
    public void searchFoundFiltersByOnOnlyAutoExpandsDetailsAndAdvancedAndRendersEmptyNote() throws ReflectiveOperationException {
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"core.notification_check\":[\"x\"],\"danmaku.chat\":[\"x\"],\"interface.watch\":[\"x\"]},\"skipped\":{}}"));
        setField(screen, "page", mock(LinearLayout.class));
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class);
             MockedConstruction<android.widget.ImageView> images = mockConstruction(android.widget.ImageView.class);
             MockedConstruction<Tick> ticks = mockConstruction(Tick.class);
             MockedConstruction<Toggle> toggles = mockConstruction(Toggle.class)) {
            LinearLayout results = mock(LinearLayout.class);
            Switches.set(Features.DANMAKU_CHAT, !Features.DEFAULT_ON[Features.DANMAKU_CHAT]);
            // With no query, browse the patched groups and About instead of a blank page.
            screen.onOnly = false;
            LinearLayout browse = mock(LinearLayout.class);
            screen.found(browse, "");
            verify(browse, times(4)).addView(any());
            verify(texts.constructed().get(0)).setText(Features.GROUP_TITLE_EN[Features.GROUP[Features.DANMAKU_CHAT]]);
            verify(texts.constructed().get(2)).setTextColor(Palette.of(screen).accent);

            // onOnly=true with all applied switches off renders emptyFilterNote().
            Switches.set(Features.DANMAKU_CHAT, false);
            Switches.set(Features.INTERFACE_WATCH, false);
            screen.onOnly = true;
            screen.found(results, "");
            verify(results, times(1)).addView(any());
            screen.found(results, "nonsense");
            verify(texts.constructed().get(texts.constructed().size() - 1))
                    .setText("No matches. Try turning off “On only”.");

            // Searching a destination host ("cdn.7tv.app") with danmaku.chat on renders featureRow with auto-expanded details & advanced controls,
            // and searching "battery" with onOnly=false renders patchRow for core.notification_check.
            Switches.set(Features.DANMAKU_CHAT, true);
            Switches.set(Features.INTERFACE_WATCH, true);
            screen.onOnly = false;
            setField(screen, "japanese", false);
            int before = texts.constructed().size();
            screen.found(results, "cdn.7tv.app");
            verify(texts.constructed().get(before + 1)).setText(Features.TITLE_EN[Features.DANMAKU_CHAT]);
            for (TextView value : texts.constructed()) verify(value, never()).setText((CharSequence) null);
            screen.found(results, "sleeping apps");
            screen.found(results, "morning digest");
            assertEquals("", screen.activeSearchNeedle);
        }
    }

    @Test
    public void searchRestoresRawTextNormalizesWidthAndClearsWithoutChangingFilters() throws Exception {
        Bundle state = mock(Bundle.class);
        when(state.getString("query", "")).thenReturn("  ｐＲＯＸＹ  ");
        when(state.getInt("search_limit", 8)).thenReturn(16);
        createPage(null, state);
        setField(screen, "japanese", false);
        setField(screen, "patched", Patched.parse("{\"applied\":{\"ads.playlist_proxy\":[]}}"));
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<ScrollView> scrolls = mockConstruction(ScrollView.class,
                     (view, args) -> when(view.getViewTreeObserver()).thenReturn(mock(ViewTreeObserver.class)));
             MockedConstruction<TextView> labels = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class);
             MockedConstruction<android.widget.ImageView> icons = mockConstruction(android.widget.ImageView.class)) {
            doNothing().when(screen).found(any(), anyString());
            screen.showSearch();
            EditText field = edits.constructed().get(0);
            verify(field).setText("  ｐＲＯＸＹ  ");
            verify(screen).found(any(), eq("proxy"));
            Bundle restored = mock(Bundle.class);
            screen.onSaveInstanceState(restored);
            verify(restored).putInt("search_limit", 16);
            ArgumentCaptor<TextWatcher> watch = ArgumentCaptor.forClass(TextWatcher.class);
            verify(field).addTextChangedListener(watch.capture());
            Editable typed = mock(Editable.class);
            when(typed.toString()).thenReturn("弾幕");
            watch.getValue().afterTextChanged(typed);
            ArgumentCaptor<Runnable> pending = ArgumentCaptor.forClass(Runnable.class);
            verify(field).postDelayed(pending.capture(), eq(100L));
            verify(field).removeCallbacks(pending.getValue());
            pending.getValue().run();
            verify(screen).found(any(), eq("弾幕"));
            screen.onSaveInstanceState(state);
            verify(state).putString("query", "弾幕");
            verify(state).putInt("search_limit", 8);
            tap(icons.constructed().get(2));
            verify(field).setText("");
            verify(field, times(2)).requestFocus();
        }
    }

    private static MockedConstruction<TextView> collectLabels(List<CharSequence> rows) {
        return mockConstruction(TextView.class, (label, setup) -> {
            when(label.getPaint()).thenReturn(mock(android.text.TextPaint.class));
            doAnswer(call -> rows.add(call.getArgument(0))).when(label).setText(any(CharSequence.class));
        });
    }

    @Test
    public void onlyUnpinnedAppliedSwitchesCanBeAddedAndPresetsStayInRegularSearch() throws Exception {
        setField(screen, "patched", Patched.parse("{\"applied\":{\"install.separate_app\":[],"
                + "\"playback.default_quality\":[],\"playback.sleep_timer\":[]},\"skipped\":{}}"));
        String preset = "Save data and battery";
        List<CharSequence> rows = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> labels = collectLabels(rows)) {
            LinearLayout results = mock(LinearLayout.class);
            screen.found(results, "save data and battery");
            assertTrue(rows.contains(preset));
            rows.clear();
            screen.onOnly = true;
            screen.found(results, "save data and battery");
            assertFalse(rows.contains(preset));
            screen.onOnly = false;
            when(screen.getIntent().getStringExtra("io.github.sabopura.violatv.screen")).thenReturn("add_favorite");
            rows.clear();
            screen.found(results, "");
            assertFalse(rows.contains(preset));
            assertEquals(java.util.List.of("＋  Sleep timer"),
                    rows.stream().filter(name -> name.toString().startsWith("＋  ")).toList());
        }
    }

    @Test
    public void addFavoritesRanksMatchingNamesBeforeDescriptions() throws Exception {
        when(screen.getIntent().getStringExtra("io.github.sabopura.violatv.screen")).thenReturn("add_favorite");
        setField(screen, "patched", Patched.parse("{\"applied\":{\"playback.channel_memory\":[],"
                + "\"playback.live_captions\":[],\"playback.mute_lock\":[],\"playback.sleep_timer\":[]},\"skipped\":{}}"));
        doNothing().when(screen).showSearch();
        doNothing().when(screen).restartBand();
        screen.onResume();
        List<CharSequence> rows = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> labels = collectLabels(rows)) {
            for (boolean ja : new boolean[]{true, false}) {
                setField(screen, "japanese", ja);
                setField(screen, "searchIndex", null);
                rows.clear();
                screen.found(mock(LinearLayout.class), ja ? "字幕" : "captions");
                assertEquals(ja ? "＋  リアルタイム字幕と翻訳" : "＋  Live captions and translation", rows.get(0));
                assertTrue(rows.contains(ja ? "＋  チャンネル別の設定を記憶" : "＋  Remember channel settings"));
                rows.clear();
                screen.found(mock(LinearLayout.class), ja ? "消音" : "mute");
                assertEquals(ja ? "＋  消音と画面ロック" : "＋  Mute and screen lock", rows.get(0));
                assertTrue(rows.contains(ja ? "＋  スリープタイマー" : "＋  Sleep timer"));
            }
        }
    }

    @Test
    public void broadSearchBatchesEditorsAndReportsNoMatches() throws Exception {
        Patched patched = mock(Patched.class);
        when(patched.shown(anyInt())).thenReturn(true);
        setField(screen, "patched", patched);
        LinearLayout results = mock(LinearLayout.class);
        doReturn(mock(View.class)).when(screen).featureRow(anyInt());
        doReturn(mock(View.class)).when(screen).patchRow(anyInt());
        try (MockedConstruction<TextView> labels = mockConstruction(TextView.class)) {
            screen.found(results, "a");
            verify(results, times(8)).addView(any());
            TextView more = labels.constructed().get(1);
            verify(more).setText("Show more");
            tap(more);
            verify(results).removeView(more);
            verify(results, times(16)).addView(any());
            LinearLayout rebuilt = mock(LinearLayout.class);
            screen.found(rebuilt, "a");
            verify(rebuilt, times(16)).addView(any());
            screen.found(results, "impossible-query-999");
            verify(labels.constructed().get(labels.constructed().size() - 1)).setText("No matches. Try a shorter search.");
        }
    }

    @Test
    public void searchPreservesQueryOnFilterToggleAndTopGroupAndScrollAnchoringCoverAllPaths() throws ReflectiveOperationException {

        // Verify anchorScrollY & shouldRefreshPinnedPreview geometry across pinned and unpinned states.
        assertEquals(0, SettingsActivity.anchorScrollY(0, 0));
        assertEquals(1400, SettingsActivity.anchorScrollY(1400, 0));
        assertEquals(0, SettingsActivity.anchorScrollY(567, 567));
        assertEquals(1567 - Math.round(567 * PreviewFrame.FOLDED), SettingsActivity.anchorScrollY(1567, 567));

        int playbackGroup = Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS];
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(-1, Features.PLAYBACK_LIVE_CAPTIONS, SettingsActivity.PREVIEW_PINNED_TOP));
        assertTrue(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_LIVE_CAPTIONS, SettingsActivity.PREVIEW_PINNED_TOP));
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_HIDE_BUTTONS, SettingsActivity.PREVIEW_PINNED_TOP));
        assertTrue(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_HIDE_BUTTONS, SettingsActivity.PREVIEW_TWO_PANE));
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_MEDIA_NOTIFICATION, SettingsActivity.PREVIEW_TWO_PANE));

        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"ads.playlist_proxy\":[\"x\"],\"chat.translate\":[\"x\"],\"danmaku.chat\":[\"x\"],\"playback.live_captions\":[\"x\"],\"playback.hide_buttons\":[\"x\"],\"playback.media_notification\":[\"x\"]},\"skipped\":{}}"));
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());

        android.content.Intent intent = mock(android.content.Intent.class);
        when(intent.getIntExtra(anyString(), anyInt())).thenAnswer(inv -> inv.getArgument(1));
        doReturn(intent).when(screen).getIntent();

        Configuration cfg = screen.getResources().getConfiguration();
        cfg.screenWidthDp = 411;
        cfg.screenHeightDp = 891;

        List<android.view.ViewTreeObserver.OnGlobalLayoutListener> globalLayouts = new ArrayList<>();
        String[] searchText = {"danmaku"};
        List<CharSequence> rows = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class, (ll, c) -> {
                 int[] children = {0};
                 doAnswer(inv -> {
                     children[0]++;
                     return null;
                 }).when(ll).addView(any());
                 doAnswer(inv -> {
                     children[0]++;
                     return null;
                 }).when(ll).addView(any(), any(android.view.ViewGroup.LayoutParams.class));
                 when(ll.getChildCount()).thenAnswer(inv -> children[0]);
             });
             MockedConstruction<android.widget.FrameLayout> frames = mockConstruction(android.widget.FrameLayout.class);
             MockedConstruction<android.widget.ScrollView> scrolls = mockConstruction(android.widget.ScrollView.class, (sv, c) -> {
                 android.view.ViewTreeObserver vto = mock(android.view.ViewTreeObserver.class);
                 doAnswer(inv -> {
                     globalLayouts.add(inv.getArgument(0));
                     return null;
                 }).when(vto).addOnGlobalLayoutListener(any());
                 when(sv.getViewTreeObserver()).thenReturn(vto);
             });
             MockedConstruction<TextView> texts = collectLabels(rows);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class, (ed, c) -> {
                 when(ed.getText()).thenAnswer(inv -> {
                     if (searchText[0] == null) return null;
                     Editable e = mock(Editable.class);
                     when(e.toString()).thenReturn(searchText[0]);
                     return e;
                 });
             });
             MockedConstruction<android.widget.ImageView> images = mockConstruction(android.widget.ImageView.class);
             MockedConstruction<android.widget.SeekBar> sliders = mockConstruction(android.widget.SeekBar.class);
             MockedConstruction<Tick> ticks = mockConstruction(Tick.class);
             MockedConstruction<Toggle> toggles = mockConstruction(Toggle.class);
             MockedConstruction<PlayerPreview> playerPreviews = mockConstruction(PlayerPreview.class);
             MockedConstruction<CaptionPreview> captionPreviews = mockConstruction(CaptionPreview.class);
             MockedConstruction<NocturnePreview> appearances = mockConstruction(NocturnePreview.class);
             MockedConstruction<DanmakuPreview> danmakuPreviews = mockConstruction(DanmakuPreview.class)) {

            Bundle initial = mock(Bundle.class);
            screen.onSaveInstanceState(initial);
            verify(initial).putInt("expanded_section", -1);

            // 1. showSearch() preserves typed query when toggling "On only" in-place, and handles initial onOnly=true & null text.
            Switches.set(Features.DANMAKU_CHAT, true);
            screen.onOnly = false;
            setField(screen, "japanese", false);
            int textsBeforeSearch = texts.constructed().size();
            int editsBeforeSearch = edits.constructed().size();
            screen.showSearch();
            EditText searchField = edits.constructed().get(editsBeforeSearch);
            verify(searchField).setSingleLine(true);
            // Capture the filter chip's click listener (the chip inside controlStrip created by showSearch).
            View.OnClickListener chipClick = null;
            for (int i = textsBeforeSearch; i < texts.constructed().size(); i++) {
                ArgumentCaptor<View.OnClickListener> cap = ArgumentCaptor.forClass(View.OnClickListener.class);
                org.mockito.Mockito.verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(cap.capture());
                if (!cap.getAllValues().isEmpty() && cap.getValue() != null) {
                    chipClick = cap.getValue();
                    break;
                }
            }
            assertNotNull(chipClick);
            int pagesBeforeToggle = scrolls.constructed().size();
            chipClick.onClick(mock(View.class));
            assertTrue(screen.onOnly);
            assertEquals("Toggling On-only in search must update results in-place without rebuilding page",
                    pagesBeforeToggle, scrolls.constructed().size());
            assertEquals("danmaku", searchField.getText().toString());
            searchText[0] = null;
            screen.showSearch();

            // 2. showTop() with onOnly=true (empty and multi-group populated) and onOnly=false.
            Switches.set(Features.DANMAKU_CHAT, false);
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
            Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, false);
            screen.onOnly = true;
            screen.showTop();
            Switches.set(Features.DANMAKU_CHAT, true);
            Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, true);
            screen.showTop();
            // Opening the list directly must not highlight a feature before the viewer has picked one.
            verify(screen.featureRow(1), never()).setBackgroundColor(anyInt());
            try (MockedStatic<Totals> totals = org.mockito.Mockito.mockStatic(Totals.class)) {
                totals.when(() -> Totals.line(eq(screen), anyBoolean())).thenReturn("7 ads");
                screen.showTop();
                assertFalse(rows.contains("7 ads"));
                screen.onOnly = false;
                rows.clear();
                int beforeTop = layouts.constructed().size();
                screen.showTop();
                // The search ripple must not paint beyond the capsule.
                verify(layouts.constructed().get(beforeTop + 2)).setClipToOutline(true);
                assertTrue(rows.contains("7 ads"));
                assertTrue(rows.contains(Features.GROUP_SUMMARY_EN[playbackGroup]));
                assertTrue(java.util.Arrays.stream(Features.GROUP_SUMMARY_EN).anyMatch(summary -> !rows.contains(summary)));
            }

            // 3. showGroup() for unsectioned group (Danmaku) with onOnly=true empty & populated, and sectioned group (Playback)
            // with Live Captions + Hide Buttons both ON (verifying inline PlayerPreview invalidates on check tick, and
            // toggling Live Captions OFF refreshes pinned preview with anchored scroll).
            Switches.set(Features.DANMAKU_CHAT, false);
            screen.onOnly = true;
            screen.showGroup(Features.GROUP[Features.DANMAKU_CHAT]);
            Switches.set(Features.DANMAKU_CHAT, true);
            screen.showGroup(Features.GROUP[Features.DANMAKU_CHAT]);

            // Turning off the last visible feature in a filtered group must update the list.
            int first = layouts.constructed().size();
            screen.featureRow(Features.DANMAKU_CHAT);
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.group"), anyInt()))
                    .thenReturn(Features.GROUP[Features.DANMAKU_CHAT]);
            rows.clear();
            verify(layouts.constructed().get(first), never()).setBackground(any(GradientDrawable.class));
            tap(layouts.constructed().get(first + 1));
            assertTrue(rows.contains("No features are turned on."));
            assertFalse(Settings.switched(Features.DANMAKU_CHAT));

            screen.onOnly = false;
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
            Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.feature"), anyInt()))
                    .thenReturn(Features.PLAYBACK_MEDIA_NOTIFICATION);
            int playerPreviewsBefore = playerPreviews.constructed().size();
            rows.clear();
            screen.showGroup(playbackGroup);
            assertTrue(rows.contains("Screen and controls"));
            assertFalse(rows.contains("Quality and delay"));
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.feature"), anyInt())).thenReturn(-1);
            // A direct link expands Playback alone. The controls preview is only constructed on expansion.
            assertEquals(0, playerPreviews.constructed().size() - playerPreviewsBefore);
            assertTrue(rows.contains("Live captions and translation"));
            assertFalse(rows.contains("Hide controls"));
            LinearLayout controls = described(layouts.constructed(), "Screen and controls, 1 item, expand");
            rows.clear();
            tap(controls);
            assertTrue(rows.contains("Hide controls"));
            assertFalse(rows.contains("Live captions and translation"));
            assertEquals(1, playerPreviews.constructed().size() - playerPreviewsBefore);
            PlayerPreview inlineButtonsPreview = playerPreviews.constructed().get(playerPreviews.constructed().size() - 1);

            tap(settingRow(layouts.constructed(), texts.constructed(), "Hide controls"));
            assertFalse(Settings.switched(Features.PLAYBACK_HIDE_BUTTONS));
            verify(inlineButtonsPreview, atLeastOnce()).invalidate();
            rows.clear();
            tap(described(layouts.constructed(), "Screen and controls, 1 item, collapse"));
            assertFalse(rows.contains("Hide controls"));
            tap(described(layouts.constructed(), "Playback, 2 items, expand"));
            tap(settingRow(layouts.constructed(), texts.constructed(), "Live captions and translation"));
            assertFalse(Settings.switched(Features.PLAYBACK_LIVE_CAPTIONS));
            View anchored = mock(View.class);
            for (LinearLayout layout : layouts.constructed()) when(layout.findViewWithTag(any())).thenReturn(anchored);

            // Fire all registered OnGlobalLayoutListeners to cover scrollAfterLayout anchorScrollY lambdas, plus proxy/translate feature rows & onSaveInstanceState.
            for (android.view.ViewTreeObserver.OnGlobalLayoutListener l : new ArrayList<>(globalLayouts)) {
                l.onGlobalLayout();
            }
            screen.featureRow(Features.ADS_PLAYLIST_PROXY);
            screen.featureRow(Features.CHAT_TRANSLATE);
            screen.featureRow(Features.PLAYBACK_AUDIO_ONLY);
            screen.featureRow(Features.PLAYBACK_WEAK_NETWORK);
            assertTrue(rows.contains("On mobile data or when face down"));
            assertTrue(rows.contains("Use audio temporarily if video stalls"));
            android.os.Bundle savedState = mock(android.os.Bundle.class);
            screen.onSaveInstanceState(savedState);
            verify(savedState).putBoolean(eq("on_only"), any(Boolean.class));
            verify(savedState).putBoolean(eq("preview_collapsed"), any(Boolean.class));

            int appearance = Features.GROUP[Features.INTERFACE_NOCTURNE];
            screen.onOnly = false;
            Patched sample = Patched.parse("{\"twitch\":\"32.5.0\",\"applied\":{\"interface.nocturne\":[],\"danmaku.chat\":[]},\"skipped\":{}}");
            setField(screen, "patched", Patched.parse("{\"twitch\":\"32.5.0\",\"applied\":{"
                    + "\"playback.default_quality\":[],\"playback.background_audio\":[],\"interface.clear_stage\":[],"
                    + "\"chat.look\":[],\"playback.gestures\":[],\"playback.sleep_timer\":[],\"interface.nocturne\":[]},\"skipped\":{}}"));
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.group"), anyInt())).thenReturn(-1);
            for (boolean ja : new boolean[]{true, false}) {
                setField(screen, "japanese", ja);
                setField(screen, "searchIndex", null);
                screen.found(mock(LinearLayout.class), ja ? "チャットの表示" : "chat appearance");
                TextView link = described(texts.constructed(), ja ? "チャットの文字と間隔の設定を開く" : "Open settings for Chat text and spacing");
                try (MockedConstruction<android.content.Intent> nav = mockConstruction(android.content.Intent.class,
                        (value, ctx) -> when(value.putExtra(anyString(), anyInt())).thenReturn(value))) {
                    tap(link);
                    android.content.Intent opened = nav.constructed().get(0);
                    verify(opened).putExtra("io.github.sabopura.violatv.group", Features.GROUP[Features.CHAT_LOOK]);
                    verify(opened).putExtra("io.github.sabopura.violatv.feature", Features.CHAT_LOOK);
                    verify(screen).startActivity(opened);
                }
            }
            screen.showTop();
            assertTrue(rows.contains("Favorites"));
            LinearLayout allButton = described(layouts.constructed(), "All settings, expand");
            verify(parentOf(layouts.constructed(), allButton)).setBackground(any(GradientDrawable.class));
            tap(allButton);
            tap(described(layouts.constructed(), "All settings, collapse"));
            int editorStart = texts.constructed().size();
            tap(described(texts.constructed(), "Edit favorites"));
            for (TextView button : texts.constructed().subList(editorStart, texts.constructed().size())) {
                verify(button, never()).setContentDescription("Move Quality up");
                verify(button, never()).setContentDescription("Move Theme and fonts down");
            }
            tap(described(texts.constructed(), "Move Quality down"));
            assertEquals(Features.PLAYBACK_BACKGROUND_AUDIO, (int) Settings.favorites(screen).get(0));
            tap(described(texts.constructed(), "Move Quality up"));
            assertEquals(Features.PLAYBACK_DEFAULT_QUALITY, (int) Settings.favorites(screen).get(0));
            tap(described(texts.constructed(), "Remove Player controls"));
            assertFalse(Settings.favorites(screen).contains(Features.INTERFACE_CLEAR_STAGE));
            try (MockedConstruction<android.content.Intent> navigation = mockConstruction(android.content.Intent.class,
                    (value, ctx) -> when(value.putExtra(anyString(), anyString())).thenReturn(value))) {
                tap(described(texts.constructed(), "Add a setting"));
                verify(navigation.constructed().get(0)).putExtra("io.github.sabopura.violatv.screen", "add_favorite");
                verify(screen).startActivity(navigation.constructed().get(0));
            }
            when(intent.getStringExtra("io.github.sabopura.violatv.screen")).thenReturn("add_favorite");
            screen.onResume();
            screen.found(mock(LinearLayout.class), "no-such-setting-123");
            screen.found(mock(LinearLayout.class), "sleep");
            tap(settingRow(layouts.constructed(), texts.constructed(), "＋  Sleep timer"));
            assertEquals(Features.PLAYBACK_SLEEP_TIMER, (int) Settings.favorites(screen).get(5));
            verify(screen).finish();
            when(intent.getStringExtra("io.github.sabopura.violatv.screen")).thenReturn(null);
            screen.onResume();
            tap(described(texts.constructed(), "Restore default favorites"));
            tap(described(texts.constructed(), "Done"));
            assertFalse(Settings.favorites(screen).contains(Features.PLAYBACK_SLEEP_TIMER));
            boolean background = Settings.switched(Features.PLAYBACK_BACKGROUND_AUDIO);
            tap(parentOf(layouts.constructed(), printed(texts.constructed(), "Background audio")));
            assertEquals(!background, Settings.switched(Features.PLAYBACK_BACKGROUND_AUDIO));
            try (MockedConstruction<android.content.Intent> navigation = mockConstruction(android.content.Intent.class)) {
                tap(parentOf(layouts.constructed(), printed(texts.constructed(), "Quality")));
                verify(navigation.constructed().get(0)).putExtra("io.github.sabopura.violatv.feature", Features.PLAYBACK_DEFAULT_QUALITY);
            }
            cfg.screenWidthDp = 760;
            screen.showTop();
            tap(parentOf(layouts.constructed(), printed(texts.constructed(), "Hold menu")));
            verify(intent).putExtra("io.github.sabopura.violatv.feature", Features.PLAYBACK_GESTURES);
            cfg.screenWidthDp = 411;
            setField(screen, "patched", sample);
            // A first-time suggestion and its compact replacement must never appear together.
            try (MockedConstruction<Starts> suggestions = mockConstruction(Starts.class,
                    (widget, setup) -> when(widget.any()).thenReturn(true))) {
                stored.edit().remove("core.starts_offered").apply();
                screen.showTop();
                verify(suggestions.constructed().get(0)).card(any(), any());
                verify(suggestions.constructed().get(0), never()).row(any());
                Presets.startsOffered(screen);
                screen.showTop();
                verify(suggestions.constructed().get(1)).row(any());
                verify(suggestions.constructed().get(1), never()).card(any(), any());
            }
            int phone = scrolls.constructed().size();
            int firstIcon = images.constructed().size();
            screen.showTop();
            // The masthead shortcut opens the same core settings as the last category.
            try (MockedConstruction<android.content.Intent> navigation = mockConstruction(android.content.Intent.class)) {
                tap(images.constructed().get(firstIcon + 2));
                verify(navigation.constructed().get(0)).putExtra("io.github.sabopura.violatv.group", Features.GROUP_CORE);
                verify(screen).startActivityForResult(navigation.constructed().get(0), 8);
            }
            assertEquals(-1, screen.activeGroup);
            assertEquals(phone + 1, scrolls.constructed().size());
            cfg.screenWidthDp = 760;
            int firstPane = scrolls.constructed().size();
            screen.showTop();
            assertEquals(appearance, screen.activeGroup);
            assertEquals(firstPane + 2, scrolls.constructed().size());
            android.widget.ScrollView left = scrolls.constructed().get(firstPane + 1);
            when(left.getScrollY()).thenReturn(95);
            int last = images.constructed().size() - 1;
            // The trailing info tile stays after Appearance. Pick the Danmaku row in the left pane.
            LinearLayout danmakuRow = parentOf(layouts.constructed(), images.constructed().get(last - 2));
            tap(danmakuRow);
            String groupKey = "io.github.sabopura.violatv.group";
            verify(intent, never()).putExtra(eq(groupKey), anyInt());
            assertEquals(Features.GROUP[Features.DANMAKU_CHAT], screen.activeGroup);
            globalLayouts.get(globalLayouts.size() - 1).onGlobalLayout();
            verify(scrolls.constructed().get(firstPane + 3)).scrollTo(0, 95);
            ArgumentCaptor<View> rowsInPane = ArgumentCaptor.forClass(View.class);
            verify(scrolls.constructed().get(firstPane + 3)).addView(rowsInPane.capture());
            int beforeToggle = layouts.constructed().size();
            screen.featureRow(Features.DANMAKU_CHAT);
            rows.clear();
            tap(layouts.constructed().get(beforeToggle + 1));
            verify((LinearLayout) rowsInPane.getValue()).removeAllViews();
            assertTrue(rows.contains(Features.GROUP_SUMMARY_EN[Features.GROUP[Features.DANMAKU_CHAT]]));

            Switches.set(Features.INTERFACE_NOCTURNE, !Features.DEFAULT_ON[Features.INTERFACE_NOCTURNE]);
            screen.restartBand();
            verify(rowsInPane.getValue(), atLeastOnce()).setPadding(0, 0, 0,
                    Math.round(88 * screen.getResources().getDisplayMetrics().density));

            when(intent.getIntExtra(groupKey, -1)).thenReturn(-1);
            screen.onResume();
            assertEquals(Features.GROUP[Features.DANMAKU_CHAT], screen.activeGroup);
            cfg.screenWidthDp = 411;
            screen.onResume();
            assertEquals(-1, screen.activeGroup);

            // Core is category zero. Its filter belongs to the detail, not the directory on the cover.
            screen.activeGroup = Features.GROUP_CORE;
            screen.onOnly = true;
            screen.onResume();
            assertFalse(screen.onOnly);
            assertEquals(-1, screen.activeGroup);

            // Opening a category on the cover and then unfolding returns the selection to its parent.
            cfg.screenWidthDp = 760;
            // Application preferences call through the SettingsEntry alias, not the child's component name.
            doReturn(screen.getPackageName()).when(screen).getCallingPackage();
            when(intent.hasExtra(groupKey)).thenReturn(true);
            screen.activeGroup = Features.GROUP[Features.DANMAKU_CHAT];
            screen.previewCollapsed = true;
            screen.onResume();
            verify(intent).putExtra("preview_collapsed", true);
            verify(screen).setResult(Activity.RESULT_OK, intent);
            verify(screen, times(2)).finish();
            doReturn(null).when(screen).getCallingPackage();
            when(intent.hasExtra(groupKey)).thenReturn(false);
            android.content.Intent result = mock(android.content.Intent.class);
            when(result.getIntExtra(anyString(), anyInt())).thenAnswer(call -> call.getArgument(1));
            when(result.getIntExtra(groupKey, -1)).thenReturn(Features.GROUP[Features.DANMAKU_CHAT]);
            screen.previewCollapsed = false;
            when(result.getBooleanExtra(eq("preview_collapsed"), any(Boolean.class))).thenReturn(true);
            screen.onActivityResult(8, Activity.RESULT_OK, result);
            assertTrue(screen.previewCollapsed);
            when(result.getBooleanExtra(eq("preview_collapsed"), any(Boolean.class))).thenReturn(false);
            screen.onActivityResult(8, Activity.RESULT_OK, result);
            assertFalse(screen.previewCollapsed);
            screen.onResume();
            assertEquals(Features.GROUP[Features.DANMAKU_CHAT], screen.activeGroup);

            // Builds without Appearance open directly on the first available category, never an empty pane.
            int panes = scrolls.constructed().size();
            setField(screen, "patched", Patched.parse("{\"applied\":{\"danmaku.chat\":[],\"interface.amoled\":[]},\"skipped\":{}}"));
            screen.showTop();
            assertEquals(Features.GROUP[Features.DANMAKU_CHAT], screen.activeGroup);
            assertEquals(panes + 2, scrolls.constructed().size());

            // Even a core-only build has a detail pane. Pausing and Undo both update its adjacent directory.
            setField(screen, "patched", Patched.parse("{\"applied\":{},\"skipped\":{}}"));
            int oldTexts = texts.constructed().size();
            screen.showTop();
            assertEquals(Features.GROUP_CORE, screen.activeGroup);
            TextView title = texts.constructed().stream().skip(oldTexts)
                    .filter(label -> org.mockito.Mockito.mockingDetails(label).getInvocations().stream()
                            .anyMatch(call -> call.getMethod().getName().equals("setText") && "Pause ViolaTV".equals(call.getArgument(0))))
                    .findFirst().orElseThrow();
            LinearLayout pause = parentOf(layouts.constructed(), parentOf(layouts.constructed(), title));
            rows.clear();
            tap(pause);
            assertTrue(Settings.paused());
            assertTrue(rows.stream().anyMatch(line -> line != null && line.toString().startsWith("Paused.")));
            ArgumentCaptor<Runnable> undo = ArgumentCaptor.forClass(Runnable.class);
            verify(screen).confirm(eq("ViolaTV is paused"), undo.capture(), eq(true));
            rows.clear();
            undo.getValue().run();
            assertFalse(Settings.paused());
            assertTrue(rows.contains("ViolaTV"));
            assertFalse(rows.stream().anyMatch(line -> line != null && line.toString().startsWith("Paused.")));
        }
    }

    @Test
    public void compactTitlesAreReadableInBothLanguagesAndLeaveTheOriginalsSearchable() throws Exception {
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            setField(screen, "searchIndex", null);
            for (int feature = 0; feature < Features.COUNT; feature++) {
                if (!Features.SWITCH[feature]) continue;
                for (String title : new String[]{ja ? Features.TITLE_JA[feature] : Features.TITLE_EN[feature],
                        SettingsActivity.shortTitle(feature, ja), screen.favoriteName(feature)}) {
                    assertFalse(title.isEmpty());
                    assertTrue(title, screen.searchable(feature).contains(java.text.Normalizer.normalize(title,
                            java.text.Normalizer.Form.NFKC).trim().toLowerCase(java.util.Locale.ROOT)));
                }
            }
        }
        assertEquals("バックグラウンド再生", SettingsActivity.shortTitle(Features.PLAYBACK_BACKGROUND_AUDIO, true));
        assertEquals("Live captions and translation", SettingsActivity.shortTitle(Features.PLAYBACK_LIVE_CAPTIONS, false));
    }

    private static <T extends View> T described(List<T> views, String description) {
        return views.stream().filter(view -> org.mockito.Mockito.mockingDetails(view).getInvocations().stream()
                .anyMatch(call -> call.getMethod().getName().equals("setContentDescription") && description.equals(call.getArgument(0))))
                .reduce((old, latest) -> latest).orElseThrow(() -> new AssertionError(description));
    }

    private static TextView printed(List<TextView> labels, String text) {
        return labels.stream().filter(view -> org.mockito.Mockito.mockingDetails(view).getInvocations().stream()
                .anyMatch(call -> call.getMethod().getName().equals("setText") && text.equals(call.getArgument(0))))
                .reduce((old, latest) -> latest).orElseThrow(() -> new AssertionError(text));
    }

    private static LinearLayout settingRow(List<LinearLayout> layouts, List<TextView> labels, String name) {
        return parentOf(layouts, parentOf(layouts, printed(labels, name)));
    }

    private static LinearLayout parentOf(List<LinearLayout> layouts, View child) {
        return layouts.stream().filter(layout -> org.mockito.Mockito.mockingDetails(layout).getInvocations().stream()
                .anyMatch(call -> call.getMethod().getName().equals("addView") && call.getArgument(0) == child))
                .findFirst().orElseThrow();
    }

    @Test
    public void proxyHealthCardAndSmartDropDownProtectSelectionAndRunLiveChecksWithoutAutoNetworkOnOpen() throws Exception {
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        setField(screen, "page", mock(LinearLayout.class));
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"ads.playlist_proxy\":[\"x\"]},\"skipped\":{}}"));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());

        // Intercept Handler.post so async UI callbacks run deterministically on the test thread.
        android.os.Handler mockHandler = mock(android.os.Handler.class);
        when(mockHandler.post(any(Runnable.class))).thenAnswer(inv -> {
            ((Runnable) inv.getArgument(0)).run();
            return true;
        });
        setField(screen, "handler", mockHandler);

        try (org.mockito.MockedStatic<io.github.sabopura.violatv.ads.PlaylistProxy> proxy =
                     org.mockito.Mockito.mockStatic(io.github.sabopura.violatv.ads.PlaylistProxy.class, org.mockito.Mockito.CALLS_REAL_METHODS);
             org.mockito.MockedStatic<io.github.sabopura.violatv.core.Report> report =
                     org.mockito.Mockito.mockStatic(io.github.sabopura.violatv.core.Report.class);
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class, (tv, c) -> {
                 CharSequence[] held = {""};
                 doAnswer(inv -> {
                     held[0] = inv.getArgument(0);
                     return null;
                 }).when(tv).setText(any());
                 when(tv.getText()).thenAnswer(inv -> held[0]);
             });
             MockedConstruction<android.widget.ListPopupWindow> popups = mockConstruction(android.widget.ListPopupWindow.class)) {

            java.util.concurrent.atomic.AtomicInteger networkCalls = new java.util.concurrent.atomic.AtomicInteger();
            java.util.concurrent.CountDownLatch holdProbes = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.CountDownLatch checkFinished = new java.util.concurrent.CountDownLatch(1);
            Class<?> httpProbe = Class.forName("io.github.sabopura.violatv.ads.PlaylistProxy$HttpProbe");
            Object realTransport = io.github.sabopura.violatv.Fields.read(httpProbe, "transport");
            io.github.sabopura.violatv.Fields.write(httpProbe, "transport", (java.util.function.Function<String, Object>) u -> {
                networkCalls.incrementAndGet();
                try {
                    holdProbes.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                }
                return null;
            });

            List<Runnable> shows = new ArrayList<>();
            int layoutsBefore = layouts.constructed().size();
            int textsBefore = texts.constructed().size();
            try {
                // 1. Opening proxyHealthCard in Japanese & English makes ZERO network calls; refreshes banner, presets, and buttons.
                setField(screen, "japanese", true);
                View firstWrap = screen.proxyHealthCard(shows);
                assertNotNull(firstWrap);
                assertEquals("opening settings must never probe third-party hosts", 0, networkCalls.get());
                assertEquals(1, shows.size());

                ArgumentCaptor<View.OnAttachStateChangeListener> attachCap1 =
                        ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
                verify(layouts.constructed().get(layoutsBefore)).addOnAttachStateChangeListener(attachCap1.capture());
                attachCap1.getValue().onViewAttachedToWindow(firstWrap);

                // Simulate temporary outage on selected preset (perfprod_europe).
                Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_europe");
                proxy.when(() -> io.github.sabopura.violatv.ads.PlaylistProxy.optionInfo(any(), eq("luminous_asia"), any(Boolean.class)))
                        .thenReturn(new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                                io.github.sabopura.violatv.ads.PlaylistProxy.STATE_ONLINE, true, "稼働中（420 ms）"));
                proxy.when(() -> io.github.sabopura.violatv.ads.PlaylistProxy.optionInfo(any(), eq("perfprod_europe"), any(Boolean.class)))
                        .thenReturn(new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                                io.github.sabopura.violatv.ads.PlaylistProxy.STATE_DOWN_TEMP, false, "一時応答なし • 普段は稼働"));
                shows.get(0).run();

                // Find checkBtn and historyBtn (the two clickable TextViews inside firstWrap).
                List<View.OnClickListener> cardClicks = new ArrayList<>();
                List<TextView> cardButtons = new ArrayList<>();
                for (int i = textsBefore; i < texts.constructed().size(); i++) {
                    ArgumentCaptor<View.OnClickListener> cap = ArgumentCaptor.forClass(View.OnClickListener.class);
                    verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(cap.capture());
                    if (!cap.getAllValues().isEmpty() && cap.getValue() != null) {
                        cardButtons.add(texts.constructed().get(i));
                        cardClicks.add(cap.getValue());
                    }
                }
                assertEquals(2, cardClicks.size());
                // Start real async check -> CHECKING becomes true ("稼働を確認中…"), double-tap while running is ignored.
                cardClicks.get(0).onClick(cardButtons.get(0));
                assertTrue(io.github.sabopura.violatv.ads.PlaylistProxy.isChecking());
                assertEquals("稼働を確認中…", cardButtons.get(0).getText().toString());
                cardClicks.get(0).onClick(cardButtons.get(0));

                // Rebuild proxyHealthCard mid-check (simulating rotation / folding / On-only filter toggle): detach card 1, attach card 2,
                // then release probes -> card 2 receives completion and re-enables its button ("今の稼働を確認") while detached card 1 stays untouched!
                attachCap1.getValue().onViewDetachedFromWindow(firstWrap);
                List<Runnable> shows2 = new ArrayList<>();
                int layoutsBefore2 = layouts.constructed().size();
                int textsBefore2 = texts.constructed().size();
                View secondWrap = screen.proxyHealthCard(shows2);
                ArgumentCaptor<View.OnAttachStateChangeListener> attachCap2 =
                        ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
                verify(layouts.constructed().get(layoutsBefore2)).addOnAttachStateChangeListener(attachCap2.capture());
                attachCap2.getValue().onViewAttachedToWindow(secondWrap);
                io.github.sabopura.violatv.ads.PlaylistProxy.addListener(checkFinished::countDown);
                TextView secondCheckBtn = null;
                for (int i = textsBefore2; i < texts.constructed().size(); i++) {
                    if ("稼働を確認中…".equals(String.valueOf(texts.constructed().get(i).getText()))) {
                        secondCheckBtn = texts.constructed().get(i);
                        break;
                    }
                }
                assertNotNull("newly built card shows in-progress state while check runs", secondCheckBtn);
                holdProbes.countDown();
                assertTrue(checkFinished.await(5, java.util.concurrent.TimeUnit.SECONDS));
                assertTrue(networkCalls.get() >= 5);
                assertEquals("今の稼働を確認", secondCheckBtn.getText().toString());
                assertEquals("detached card must not receive completion after detach", "稼働を確認中…", cardButtons.get(0).getText().toString());
                attachCap2.getValue().onViewDetachedFromWindow(secondWrap);

                // Clicking historyBtn opens PerfProd's public uptime dashboard in the browser.
                cardClicks.get(1).onClick(cardButtons.get(1));
                report.verify(() -> io.github.sabopura.violatv.core.Report.open(
                        screen, io.github.sabopura.violatv.ads.PlaylistProxy.PUBLIC_STATUS_URL));
            } finally {
                holdProbes.countDown();
                io.github.sabopura.violatv.Fields.write(httpProbe, "transport", realTransport);
            }

            // English mode rendering of proxyHealthCard (both idle and checking states).
            setField(screen, "japanese", false);
            shows.get(0).run();
            ((java.util.concurrent.atomic.AtomicBoolean) io.github.sabopura.violatv.Fields.read(
                    io.github.sabopura.violatv.ads.PlaylistProxy.class, "CHECKING")).set(true);
            shows.get(0).run();
            ((java.util.concurrent.atomic.AtomicBoolean) io.github.sabopura.violatv.Fields.read(
                    io.github.sabopura.violatv.ads.PlaylistProxy.class, "CHECKING")).set(false);

            // 2. Smart dropDown: regular choices enable all items; proxy server choice disables unreachable/deprecated presets
            // while keeping healthy presets & Custom URL selectable, formatting 2-line status spans, and blocking disabled clicks.
            View anchor = mock(View.class);
            when(anchor.getWidth()).thenReturn(600);
            TextView picked = texts.constructed().get(textsBefore);
            int[] changedCalls = {0};

            // 2a. Non-proxy choice (CHOICE_ADS_PLAYLIST_PROXY_WHEN).
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow regularPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.ListAdapter> regAdapterCap = ArgumentCaptor.forClass(android.widget.ListAdapter.class);
            verify(regularPopup).setAdapter(regAdapterCap.capture());
            assertTrue(regAdapterCap.getValue().areAllItemsEnabled());
            assertTrue(regAdapterCap.getValue().isEnabled(0));
            assertNotNull(regAdapterCap.getValue().getView(0, null, mock(android.view.ViewGroup.class)));

            // 2b. Proxy server choice (CHOICE_ADS_PLAYLIST_PROXY_SERVER): 6 items (luminous_asia, luminous_europe, perfprod_asia,
            // perfprod_europe [STATE_DOWN_TEMP, disabled], custom [selectable], perfprod_north_america [STATE_DOWN_LONG, disabled]).
            Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow proxyPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.ListAdapter> proxyAdapterCap = ArgumentCaptor.forClass(android.widget.ListAdapter.class);
            ArgumentCaptor<android.widget.AdapterView.OnItemClickListener> clickCap =
                    ArgumentCaptor.forClass(android.widget.AdapterView.OnItemClickListener.class);
            verify(proxyPopup).setAdapter(proxyAdapterCap.capture());
            verify(proxyPopup).setOnItemClickListener(clickCap.capture());

            android.widget.ListAdapter adapter = proxyAdapterCap.getValue();
            org.junit.Assert.assertFalse(adapter.areAllItemsEnabled());
            assertTrue("luminous_asia is selectable", adapter.isEnabled(0));
            org.junit.Assert.assertFalse("temporarily unreachable perfprod_europe is locked", adapter.isEnabled(3));
            assertTrue("Custom URL is always selectable", adapter.isEnabled(4));
            org.junit.Assert.assertFalse("long-term dead perfprod_north_america is locked", adapter.isEnabled(5));

            int optionCount = Features.CHOICE_VALUES[Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER].length;
            for (int pos = 0; pos < optionCount; pos++) {
                assertNotNull(adapter.getView(pos, null, mock(android.view.ViewGroup.class)));
            }
            // Also verify proxyOptionSpan when STATE_DOWN_TEMP IS selectable (e.g. Custom URL or stale check).
            CharSequence selectableTemp = screen.proxyOptionSpan("Custom URL…",
                    new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                            io.github.sabopura.violatv.ads.PlaylistProxy.STATE_DOWN_TEMP, true, "Unreachable"));
            assertNotNull(selectableTemp);

            // Clicking disabled items (3 = perfprod_europe, 5 = perfprod_north_america) does not change choice or dismiss popup.
            clickCap.getValue().onItemClick(null, mock(View.class), 3, 3);
            clickCap.getValue().onItemClick(null, mock(View.class), 5, 5);
            assertEquals("luminous_asia", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            assertEquals(0, changedCalls[0]);

            // Clicking selectable Custom URL (position 4) saves it, updates picked label, and Undo restores luminous_asia (EN & JA).
            int textsBeforePick = texts.constructed().size();
            clickCap.getValue().onItemClick(null, mock(View.class), 4, 4);
            assertEquals("custom", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            assertEquals(1, changedCalls[0]);
            // A filter change has detached the original editor before Undo.
            setField(screen, "query", "PROXY");
            screen.onOnly = true;
            when(picked.isAttachedToWindow()).thenReturn(false);
            for (int i = textsBeforePick; i < texts.constructed().size(); i++) {
                ArgumentCaptor<View.OnClickListener> undoCap = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(undoCap.capture());
                if (!undoCap.getAllValues().isEmpty() && undoCap.getValue() != null) {
                    undoCap.getValue().onClick(texts.constructed().get(i));
                }
            }
            assertEquals("luminous_asia", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            verify(screen).found(any(), eq("proxy"));
            assertEquals(1, changedCalls[0]);

            setField(screen, "japanese", true);
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow jaPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.AdapterView.OnItemClickListener> jaClick =
                    ArgumentCaptor.forClass(android.widget.AdapterView.OnItemClickListener.class);
            verify(jaPopup).setOnItemClickListener(jaClick.capture());
            jaClick.getValue().onItemClick(null, mock(View.class), 4, 4);
            assertEquals("custom", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
        } finally {
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }
    }

    private static void tap(View target) {
        ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(target).setOnClickListener(click.capture());
        click.getValue().onClick(target);
    }

    @Test public void eachFontButtonOpensItsOwnDocumentAndResetOnlyRemovesThatSlot() throws Exception {
        Documents d = new Documents();
        TemporaryFolder storage = new TemporaryFolder();
        storage.create();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
                MockedConstruction<TextView> labels = mockConstruction(TextView.class, (label, args) -> {
                    doAnswer(call -> {
                        doReturn(call.getArgument(0)).when(label).getText();
                        return null;
                    }).when(label).setText(any(CharSequence.class));
                });
                MockedConstruction<Intent> intents = mockConstruction(Intent.class, (intent, args) -> {
                    when(intent.addCategory(Intent.CATEGORY_OPENABLE)).thenReturn(intent);
                    when(intent.setType("*/*")).thenReturn(intent);
                })) {
            when(d.app.getNoBackupFilesDir()).thenReturn(storage.getRoot());
            java.io.File text = storage.newFile("violatv-text.ttf");
            java.io.File emoji = storage.newFile("violatv-emoji.ttf");
            try (MockedStatic<FontFiles> files = mockStatic(FontFiles.class)) {
                files.when(() -> FontFiles.name(true)).thenReturn(null, "Symbols");
                screen.featureRow(Features.INTERFACE_CUSTOM_FONTS);
                assertTrue(labels.constructed().stream().anyMatch(label -> "Emoji · Choose TTF".equals(label.getText())));
                d.finish();
            }
            List<TextView> resets = new ArrayList<>();
            for (TextView label : labels.constructed()) {
                if ("Text · Choose TTF".equals(label.getText())) tap(label);
                if ("Emoji · Symbols".equals(label.getText())) tap(label);
                if ("Reset".equals(label.getText())) resets.add(label);
            }
            assertEquals(2, intents.constructed().size());
            verify(screen).startActivityForResult(intents.constructed().get(0), 4);
            verify(screen).startActivityForResult(intents.constructed().get(1), 5);
            assertEquals(2, resets.size());
            verify(resets.get(1)).setVisibility(View.VISIBLE);
            tap(resets.get(1));
            d.finish();
            assertEquals("Restored the default", d.messages.get(0));
            assertTrue(text.isFile());
            assertFalse(emoji.exists());
        } finally {
            storage.delete();
        }
    }

    @Test public void pickerErrorsAreSpecificAndNeverPostedToAClosedScreen() throws Exception {
        Documents d = new Documents();
        TemporaryFolder storage = new TemporaryFolder();
        storage.create();
        try {
            when(d.app.getNoBackupFilesDir()).thenReturn(storage.getRoot());
            Runnable refresh = mock(Runnable.class);
            setField(screen, "refreshFonts", refresh);
            when(d.files.openInputStream(d.uri)).thenReturn(new ByteArrayInputStream(new byte[0]))
                    .thenThrow(new java.io.FileNotFoundException("no_emoji"))
                    .thenThrow(new java.io.FileNotFoundException("too_large"))
                    .thenThrow(new SecurityException("permission withdrawn"));
            for (int request : new int[] {4, 5, 4, 5}) {
                d.pick(request);
                d.finish();
            }
            assertEquals(java.util.Arrays.asList("Choose a valid TTF file", "Choose a TTF with emoji",
                    "Choose a TTF up to 64 MB", "Couldn't change the font"), d.messages);
            // Don't restub the Activity while the worker is calling getApplicationContext().
            java.util.concurrent.atomic.AtomicBoolean closing = new java.util.concurrent.atomic.AtomicBoolean();
            doAnswer(call -> closing.get()).when(screen).isFinishing();
            d.pick(4);
            closing.set(true);
            d.finish();
            verify(refresh, times(4)).run();
            assertEquals(4, d.messages.size());
            assertEquals(0, storage.getRoot().listFiles().length);
        } finally {
            storage.delete();
        }
    }

    @Test public void successfulFileSelectionReportsTheRightSlotAndRefreshesAfterTheResult() throws Exception {
        Documents d = new Documents();
        Runnable preview = mock(Runnable.class);
        setField(screen, "refreshFonts", preview);
        // Run the captured work on this thread so the scoped file mock also sees the install.
        List<Runnable> jobs = new ArrayList<>();
        try (MockedStatic<FontFiles> files = mockStatic(FontFiles.class);
                MockedConstruction<Thread> threads = mockConstruction(Thread.class, (thread, args) ->
                        doAnswer(call -> jobs.add((Runnable) args.arguments().get(0))).when(thread).start())) {
            screen.onActivityResult(4, Activity.RESULT_CANCELED, d.picked);
            assertTrue(jobs.isEmpty());
            d.pick(4);
            assertTrue(d.callbacks.isEmpty());
            assertEquals(1, jobs.size());
            jobs.remove(0).run();
            files.verify(() -> FontFiles.install(d.app, false, d.uri));
            verify(preview, never()).run();
            d.finish();
            verify(preview).run();
            assertEquals("Font loaded", d.messages.get(0));
            d.pick(5);
            jobs.remove(0).run();
            files.verify(() -> FontFiles.install(d.app, true, d.uri));
            doReturn(true).when(screen).isDestroyed();
            d.finish();
            verify(preview).run();
            assertEquals(1, d.messages.size());
        }
    }
}
