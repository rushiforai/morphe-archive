package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Switches;

/** Live Captions history ring buffer (max 50 entries) and Nocturne bottom sheet quick controls. */
public class CaptionHistorySheetTest {
    private PlayerFixture fixture;
    private Activity activity;
    private DisplayMetrics metrics;
    private ClipboardManager clipboard;
    private View shownView;
    private final Object presenter = new Object();
    private final Object media = new Object();

    @Before
    public void setUp() {
        fixture = new PlayerFixture();
        LiveCaptions.shutdown();
        CaptionHistorySheet.clear();
        LiveCaptions.menuOff = false;
        LiveCaptions.menuOffLoaded = true;
        LiveCaptions.sessionTranslationOverride = 0;

        activity = mock(Activity.class);
        Resources res = mock(Resources.class);
        metrics = new DisplayMetrics();
        metrics.density = 2f;
        metrics.heightPixels = 2200;
        when(res.getDisplayMetrics()).thenReturn(metrics);
        when(activity.getResources()).thenReturn(res);
        when(activity.getApplicationContext()).thenReturn(activity);
        clipboard = mock(ClipboardManager.class);
        when(activity.getSystemService(Context.CLIPBOARD_SERVICE)).thenReturn(clipboard);

        shownView = fixture.theatreView();
        when(shownView.getContext()).thenReturn(activity);
        when(shownView.isShown()).thenReturn(true);
        when(shownView.getWindowVisibility()).thenReturn(View.VISIBLE);
        fixture.onScreen(presenter, shownView, media, 0L);
    }

    @After
    public void tearDown() {
        CaptionHistorySheet.clear();
        LiveCaptions.shutdown();
        fixture.close();
    }

    @Test
    public void ringBufferBoundsTo50DeduplicatesSeparatesStreamsAndClipsSurrogates() {
        assertEquals("00:00:00", CaptionHistorySheet.formatElapsed(-500L));
        assertEquals("01:02:03", CaptionHistorySheet.formatElapsed((3600 + 120 + 3) * 1000L));
        assertEquals("", CaptionHistorySheet.clipText(null));
        assertEquals("hello", CaptionHistorySheet.clipText("  hello  "));

        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < CaptionHistorySheet.MAX_TEXT_CHARS - 1; i++) longText.append('a');
        longText.append("\uD83D\uDE00extra"); // surrogate pair straddling index MAX_TEXT_CHARS - 1
        String clipped = CaptionHistorySheet.clipText(longText.toString());
        assertEquals(CaptionHistorySheet.MAX_TEXT_CHARS, clipped.length());
        assertTrue(clipped.endsWith("…"));

        StringBuilder plainLong = new StringBuilder();
        for (int i = 0; i < CaptionHistorySheet.MAX_TEXT_CHARS + 10; i++) plainLong.append('b');
        assertEquals(CaptionHistorySheet.MAX_TEXT_CHARS + 1, CaptionHistorySheet.clipText(plainLong.toString()).length());

        // Blank entries ignored; record without prior onStreamAttached initializes streamStartMs cleanly
        CaptionHistorySheet.record("   ", "", 5_000L);
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        CaptionHistorySheet.record("First line", "最初の行", 10_000L);
        // Consecutive duplicate ignored
        CaptionHistorySheet.record("First line", "最初の行", 12_000L);
        assertEquals(1, CaptionHistorySheet.snapshot().size());
        // Same primary with different secondary is recorded
        CaptionHistorySheet.record("First line", "", 13_000L);
        assertEquals(2, CaptionHistorySheet.snapshot().size());

        // Attach same stream key twice: first switches & clears (returns true), second keeps history (returns false)
        assertTrue(CaptionHistorySheet.onStreamAttached("ch:alpha", 20_000L));
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        for (int i = 0; i < CaptionHistorySheet.MAX_ENTRIES + 5; i++) {
            CaptionHistorySheet.record("Line " + i, i % 2 == 0 ? "訳 " + i : "", 20_000L + i * 1000L);
        }
        assertFalse(CaptionHistorySheet.onStreamAttached("ch:alpha", 99_000L));
        List<CaptionHistorySheet.Entry> snap = CaptionHistorySheet.snapshot();
        assertEquals(CaptionHistorySheet.MAX_ENTRIES, snap.size());
        assertEquals("Line 5", snap.get(0).primary);
        assertEquals("00:00:05", snap.get(0).timestamp());
        assertEquals("Line 54", snap.get(snap.size() - 1).primary);
        assertEquals("Line 54\n訳 54", snap.get(snap.size() - 1).copyText());
        assertEquals("Line 5", snap.get(0).copyText());
        assertEquals("[00:00:05] Line 5", snap.get(0).exportLine());
        assertEquals("[00:00:54] Line 54\n    訳 54", snap.get(snap.size() - 1).exportLine());

        // Switching to channel beta clears alpha's history
        CaptionHistorySheet.onStreamAttached("ch:beta", 100_000L);
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
    }

    @Test
    public void sheetRendersControlsCopiesLinesUpdatesLiveAndRegistersWithScreenDialogs() {
        // Exercise BoundedScrollView constructor and AT_MOST onMeasure cap directly
        CaptionHistorySheet.BoundedScrollView realBounded = new CaptionHistorySheet.BoundedScrollView(activity, 360);
        realBounded.onMeasure(0, 0);

        Window window = mock(Window.class);
        ViewPropertyAnimator animator = mock(ViewPropertyAnimator.class, withSettings().defaultAnswer(RETURNS_SELF));
        Map<TextView, String> texts = new HashMap<>();
        Map<TextView, View.OnClickListener> chipClicks = new HashMap<>();
        List<View.OnClickListener> cardClicks = new ArrayList<>();
        List<DialogInterface.OnDismissListener> dismissListeners = new ArrayList<>();
        Set<Dialog> showingDialogs = new HashSet<>();

        try (MockedStatic<ValueAnimator> animators = mockStatic(ValueAnimator.class, CALLS_REAL_METHODS);
             MockedStatic<ScreenDialogs> screens = mockStatic(ScreenDialogs.class);
             MockedStatic<ClipData> clips = mockStatic(ClipData.class);
             MockedConstruction<Dialog> dialogs = mockConstruction(Dialog.class, (dlg, ctx) -> {
                 when(dlg.getWindow()).thenReturn(window);
                 when(dlg.isShowing()).thenAnswer(i -> showingDialogs.contains(dlg));
                 doAnswer(i -> {
                     showingDialogs.add(dlg);
                     return null;
                 }).when(dlg).show();
                 doAnswer(i -> {
                     showingDialogs.remove(dlg);
                     return null;
                 }).when(dlg).dismiss();
                 doAnswer(i -> dismissListeners.add(i.getArgument(0))).when(dlg).setOnDismissListener(any());
             });
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class, (ll, ctx) -> {
                 when(ll.animate()).thenReturn(animator);
                 when(ll.post(any(Runnable.class))).thenAnswer(call -> {
                     ((Runnable) call.getArgument(0)).run();
                     return true;
                 });
                 doAnswer(call -> cardClicks.add(call.getArgument(0))).when(ll).setOnClickListener(any());
             });
             MockedConstruction<CaptionHistorySheet.BoundedScrollView> scrolls =
                     mockConstruction(CaptionHistorySheet.BoundedScrollView.class, (sv, ctx) ->
                             when(sv.post(any(Runnable.class))).thenAnswer(call -> {
                                 ((Runnable) call.getArgument(0)).run();
                                 return true;
                             }));
             MockedConstruction<TextView> textViews = mockConstruction(TextView.class, (tv, ctx) -> {
                 doAnswer(call -> texts.put(tv, String.valueOf((Object) call.getArgument(0))))
                         .when(tv).setText(any(CharSequence.class));
                 doAnswer(call -> chipClicks.put(tv, call.getArgument(0)))
                         .when(tv).setOnClickListener(any());
             })) {
            ClipData fakeClip = mock(ClipData.class);
            clips.when(() -> ClipData.newPlainText(any(), any())).thenReturn(fakeClip);
            animators.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);

            // 1. Open empty sheet: registered immediately with ScreenDialogs, shows bilingual empty state, Copy all hidden
            CaptionHistorySheet.show();
            assertEquals(1, dialogs.constructed().size());
            Dialog dialog = dialogs.constructed().get(0);
            screens.verify(() -> ScreenDialogs.keep(dialog, Features.PLAYBACK_LIVE_CAPTIONS));
            verify(window).setGravity(Gravity.BOTTOM);
            verify(animator).setDuration(280);
            assertTrue(texts.containsValue("Live captions"));
            assertTrue(texts.containsValue("Captions spoken during this stream will appear here."));

            // Find the 4 quick-action chips by their current text
            TextView toggleChip = findChip(texts, chipClicks, "On");
            TextView translateChip = findChip(texts, chipClicks, "Translate: On");
            TextView recapChip = findChip(texts, chipClicks, "Transcribe last 30s");
            TextView copyAllChip = findChip(texts, chipClicks, "Copy all");

            // Empty copy-all guard
            chipClicks.get(copyAllChip).onClick(copyAllChip);
            verify(clipboard, never()).setPrimaryClip(any());

            // 2. Incoming captions while sheet is open refresh the list live (1 card on first record + 2 cards on second = 3)
            CaptionHistorySheet.onStreamAttached("ch:nightowl", 1_000L);
            CaptionHistorySheet.record("Welcome back", "おかえりなさい", 5_000L);
            CaptionHistorySheet.record("Let's start", "", 8_000L);
            assertEquals(3, cardClicks.size());

            // Tap bilingual entry card and single-line entry card -> copies text to clipboard with confirmation Notice
            fixture.notes.clear();
            cardClicks.get(1).onClick(layouts.constructed().get(0));
            clips.verify(() -> ClipData.newPlainText("ViolaTV captions", "Welcome back\nおかえりなさい"));
            verify(clipboard).setPrimaryClip(fakeClip);
            assertTrue(fixture.notes.contains("Copied caption"));
            cardClicks.get(2).onClick(layouts.constructed().get(0));
            clips.verify(() -> ClipData.newPlainText("ViolaTV captions", "Let's start"));

            // Tap Copy all chip -> copies formatted transcript lines
            fixture.notes.clear();
            chipClicks.get(copyAllChip).onClick(copyAllChip);
            clips.verify(() -> ClipData.newPlainText("ViolaTV captions",
                    "[00:00:04] Welcome back\n    おかえりなさい\n[00:00:07] Let's start"));
            assertTrue(fixture.notes.contains("Copied all captions"));

            // 3. Toggle Translate Off and back On in place
            chipClicks.get(translateChip).onClick(translateChip);
            assertEquals("Translate: Off", texts.get(translateChip));
            chipClicks.get(translateChip).onClick(translateChip);
            assertEquals("Translate: On", texts.get(translateChip));

            // 4. Toggle Live captions Off and back On in place
            chipClicks.get(toggleChip).onClick(toggleChip);
            assertEquals("Off", texts.get(toggleChip));
            chipClicks.get(toggleChip).onClick(toggleChip);
            assertEquals("On", texts.get(toggleChip));

            // Sticky-bottom scroll preservation: while viewer scrolled up (> 48dp from bottom), incoming caption does NOT yank scroll
            CaptionHistorySheet.BoundedScrollView sv = scrolls.constructed().get(0);
            LinearLayout listContainer = layouts.constructed().get(4);
            when(listContainer.getHeight()).thenReturn(1000);
            when(sv.getHeight()).thenReturn(400);
            when(sv.getScrollY()).thenReturn(100); // 500px from bottom (> 96px = 48dp * 2)
            org.mockito.Mockito.clearInvocations(sv);
            CaptionHistorySheet.record("While reading above", "", 9_000L);
            verify(sv, never()).fullScroll(View.FOCUS_DOWN);

            // Once viewer scrolls back near bottom (<= 48dp from bottom), incoming caption auto-scrolls again
            when(sv.getScrollY()).thenReturn(560); // 40px from bottom (<= 96px)
            CaptionHistorySheet.record("Back at bottom", "", 10_000L);
            verify(sv, times(1)).fullScroll(View.FOCUS_DOWN);

            // Double-opening show() dismisses the existing open sheet first, and late onDismiss of the first sheet
            // does NOT clobber openSheet pointing to secondDialog!
            CaptionHistorySheet.show();
            assertEquals(2, dialogs.constructed().size());
            verify(dialog, times(1)).dismiss();
            dismissListeners.get(0).onDismiss(dialog);
            Dialog secondDialog = dialogs.constructed().get(1);
            CaptionHistorySheet.clear();
            verify(secondDialog, times(1)).dismiss();

            // Re-open to test Transcribe last 30s + off-UI-thread dispatch + clipboard SecurityException guard
            texts.clear();
            chipClicks.clear();
            CaptionHistorySheet.show();
            Dialog thirdDialog = dialogs.constructed().get(2);
            recapChip = findChip(texts, chipClicks, "Transcribe last 30s");
            copyAllChip = findChip(texts, chipClicks, "Copy all");

            // Off-UI-thread record / onStreamAttached / clear post to OnScreen.main() instead of touching views off-thread
            when(fixture.main.post(any(Runnable.class))).thenAnswer(call -> fixture.posted.add(call.getArgument(0)));
            Looper fakeMainLooper = mock(Looper.class);
            when(fakeMainLooper.getThread()).thenReturn(new Thread("fake-ui"));
            try (MockedStatic<Looper> loopers = mockStatic(Looper.class)) {
                loopers.when(Looper::getMainLooper).thenReturn(fakeMainLooper);
                fixture.posted.clear();
                CaptionHistorySheet.record("From worker thread", "", 11_000L);
                CaptionHistorySheet.onStreamAttached("ch:worker", 12_000L);
                assertEquals(2, fixture.posted.size());
                fixture.runPosted();

                // Clipboard exception (e.g. TransactionTooLarge / SecurityException) is caught by guarded() (G4)
                CaptionHistorySheet.record("Too large clip", "", 13_000L);
                fixture.runPosted();
                doThrow(new SecurityException("clipboard denied")).when(clipboard).setPrimaryClip(any());
                chipClicks.get(copyAllChip).onClick(copyAllChip);
                assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
                java.util.Arrays.fill((boolean[]) PlayerFixture.read(Guard.class, "FAILED"), false);

                // Off-UI-thread clear() posts dialog.dismiss() onto OnScreen.main()
                CaptionHistorySheet.clear();
                assertEquals(1, fixture.posted.size());
                fixture.runPosted();
                verify(thirdDialog).dismiss();
            }

            // Re-open once more for Recap tap & dismiss listener checks
            texts.clear();
            chipClicks.clear();
            CaptionHistorySheet.show();
            Dialog fourthDialog = dialogs.constructed().get(3);
            recapChip = findChip(texts, chipClicks, "Transcribe last 30s");

            // 5. Tap Transcribe last 30s -> dismisses sheet and triggers recap; onDismiss of active sheet clears openSheet
            chipClicks.get(recapChip).onClick(recapChip);
            verify(fourthDialog, times(1)).dismiss();
            assertTrue(fixture.notes.contains("Captions are not active yet"));
            showingDialogs.add(fourthDialog);
            dismissListeners.get(3).onDismiss(fourthDialog);
            CaptionHistorySheet.clear();
            verify(fourthDialog, times(1)).dismiss(); // openSheet was cleared by onDismiss, so clear() did not dismiss again
            showingDialogs.remove(fourthDialog);

            // Dismissing a second time when openSheet is already cleared is a safe no-op
            CaptionHistorySheet.record("After close", "", 14_000L);
            dismissListeners.get(3).onDismiss(fourthDialog);
        }
    }

    @Test
    public void handlesJapaneseLocaleNullWindowNoClipboardZeroMetricsAndBoundaryGuards() {
        Locale.setDefault(Locale.JAPANESE);
        metrics.density = 0f;
        metrics.heightPixels = 0;
        when(activity.getSystemService(Context.CLIPBOARD_SERVICE)).thenReturn(null);

        // Guard checks when no view, non-activity context, finishing, or destroyed
        Fields.noPlayer();
        CaptionHistorySheet.show();
        View plainView = fixture.theatreView();
        CaptionHistorySheet.show();
        fixture.onScreen(presenter, plainView, media, 0L);
        CaptionHistorySheet.show();

        fixture.onScreen(presenter, shownView, media, 0L);
        when(activity.isFinishing()).thenReturn(true);
        CaptionHistorySheet.show();
        when(activity.isFinishing()).thenReturn(false);
        when(activity.isDestroyed()).thenReturn(true);
        CaptionHistorySheet.show();
        when(activity.isDestroyed()).thenReturn(false);

        Map<TextView, String> texts = new HashMap<>();
        Map<TextView, View.OnClickListener> chipClicks = new HashMap<>();
        CaptionHistorySheet.record("テスト字幕", "", 2_000L);
        try (MockedConstruction<Dialog> dialogs = mockConstruction(Dialog.class, (dlg, ctx) -> when(dlg.getWindow()).thenReturn(null));
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<CaptionHistorySheet.BoundedScrollView> scrolls =
                     mockConstruction(CaptionHistorySheet.BoundedScrollView.class);
             MockedConstruction<TextView> textViews = mockConstruction(TextView.class, (tv, ctx) -> {
                 doAnswer(call -> texts.put(tv, String.valueOf((Object) call.getArgument(0))))
                         .when(tv).setText(any(CharSequence.class));
                 doAnswer(call -> chipClicks.put(tv, call.getArgument(0)))
                         .when(tv).setOnClickListener(any());
             })) {
            // Also verify paused state in Japanese when opening sheet
            LiveCaptions.menuOff = true;
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
            CaptionHistorySheet.show();
            assertEquals(1, dialogs.constructed().size());
            verify(layouts.constructed().get(0)).setPadding(16, 10, 16, 18);
            assertTrue(texts.containsValue("リアルタイム字幕"));
            assertTrue(texts.containsValue("オフ"));
            assertTrue(texts.containsValue("翻訳：オフ"));
            TextView copyAll = findChip(texts, chipClicks, "すべてコピー");
            chipClicks.get(copyAll).onClick(copyAll);
            assertTrue(fixture.notes.contains("すべての字幕をコピーしました"));
        }

        // Null metrics branch + catch block trips Guard.failed(PLAYBACK_LIVE_CAPTIONS) cleanly
        Resources nullMetricsRes = mock(Resources.class);
        when(nullMetricsRes.getDisplayMetrics()).thenReturn(null);
        when(activity.getResources()).thenReturn(nullMetricsRes);
        try (MockedConstruction<Dialog> dialogs = mockConstruction(Dialog.class);
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<CaptionHistorySheet.BoundedScrollView> scrolls =
                     mockConstruction(CaptionHistorySheet.BoundedScrollView.class);
             MockedConstruction<TextView> textViews = mockConstruction(TextView.class)) {
            CaptionHistorySheet.show();
            assertEquals(1, dialogs.constructed().size());
        }

        when(shownView.getContext()).thenThrow(new IllegalStateException("broken view"));
        CaptionHistorySheet.show();
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
    }

    private static TextView findChip(Map<TextView, String> texts,
                                     Map<TextView, View.OnClickListener> clicks,
                                     String expected) {
        for (Map.Entry<TextView, String> e : texts.entrySet()) {
            if (expected.equals(e.getValue()) && clicks.containsKey(e.getKey())) {
                return e.getKey();
            }
        }
        throw new AssertionError("Chip not found: " + expected + " in " + texts.values());
    }
}
