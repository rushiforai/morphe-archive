package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.PixelFormat;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.text.style.ReplacementSpan;
import android.view.View;
import android.widget.TextView;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.RetryTest;
import io.github.sabopura.violatv.core.Switches;

/**
 * An emote's image is read once, shared by every message showing it, sized to its shape, and played when animated;
 * the image is shown on the main thread, only in rows that still show the emote (QA 1.1.0, Q13c).
 */
public class EmoteDrawableTest {
    private static final byte[] BYTES = {1, 2, 3};
    private static final long[] now = {1_000};
    /** The reads put in line, and what was posted to the main thread, run by the test. */
    private final List<Runnable> work = new ArrayList<>();
    private final List<Runnable> main = new ArrayList<>();
    private final List<TextView> keptRows = new ArrayList<>();

    @Before
    @After
    public void reset() {
        keptRows.clear();
        EmoteDrawable.IMAGES.clear();
        EmoteDrawable.imageBytes = 0L;
        EmoteDrawable.WAITING.clear();
        EmoteDrawable.RELAYOUT_PENDING.clear();
        RetryTest.forget(EmoteDrawable.NETWORK);
        EmoteDrawable.NETWORK.io = work::add;
        Retry.clock = () -> now[0];
        Retry.ready = () -> true;
        Switches.reset();
        Switches.set(Features.EMOTES_THIRD_PARTY, true);
    }

    /** A row on screen whose text shows the emotes in [shows]; what it is handed waits in [main]. */
    private TextView row(List<EmoteDrawable> shows) {
        TextView view = mock(TextView.class);
        when(view.post(any())).thenAnswer(call -> main.add(call.getArgument(0)));
        Spanned text = mock(Spanned.class);
        when(text.length()).thenReturn(4);
        when(text.getSpans(anyInt(), anyInt(), eq(ImageSpan.class))).thenAnswer(call -> {
            ImageSpan[] spans = new ImageSpan[shows.size()];
            for (int i = 0; i < spans.length; i++) {
                spans[i] = mock(ImageSpan.class);
                when(spans[i].getDrawable()).thenReturn(shows.get(i));
            }
            return spans;
        });
        when(text.getSpans(anyInt(), anyInt(), eq(Overlay.class))).thenReturn(new Overlay[0]);
        when(view.getText()).thenReturn(text);
        when(view.isAttachedToWindow()).thenReturn(true);
        keptRows.add(view);
        return view;
    }

    private void runAll() {
        while (!work.isEmpty() || !main.isEmpty()) {
            while (!work.isEmpty()) work.remove(0).run();
            while (!main.isEmpty()) main.remove(0).run();
        }
    }

    /** An animated image 56 by 28. */
    private static Drawable animated(boolean running) {
        Drawable image = mock(Drawable.class, withSettings().extraInterfaces(Animatable.class));
        when(image.getIntrinsicWidth()).thenReturn(56);
        when(image.getIntrinsicHeight()).thenReturn(28);
        when(((Animatable) image).isRunning()).thenReturn(running);
        return image;
    }

    @Test
    public void anImageIsReadOnceSizedToItsShapeAndPlayed() {
        Drawable image = animated(false), playing = animated(true);
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView first = row(shows), second = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            EmoteDrawable shown = new EmoteDrawable("kekw", 20, first, true);
            shows.add(shown);
            runAll();
            assertEquals(40, shown.getIntrinsicWidth());
            assertEquals(20, shown.getIntrinsicHeight());
            CharSequence firstText = first.getText();
            verify(first).setText(firstText);
            verify((Animatable) image).start();
            EmoteDrawable again = new EmoteDrawable("kekw", 20, second, true);
            assertEquals(40, again.getIntrinsicWidth());
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            verify(second, never()).setText(any(CharSequence.class));
            // A row gone before its image came is left alone.
            emotes.when(() -> Emotes.fetch("gone")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(playing);
            EmoteDrawable gone = new EmoteDrawable("gone", 20, null, true);
            runAll();
            assertEquals(20, gone.getIntrinsicWidth());
        }
        Canvas canvas = mock(Canvas.class);
        EmoteDrawable known = new EmoteDrawable("kekw", 20, row(shows), true);
        known.draw(canvas);
        verify(image).draw(canvas);
    }

    @Test
    public void anImageStandsStillWhileTwitchsAnimatedEmotesIsOff() {
        Drawable image = animated(true), still = animated(false);
        List<EmoteDrawable> shows = new ArrayList<>();
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("moving")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            shows.add(new EmoteDrawable("moving", 20, row(shows), false));
            runAll();
            verify((Animatable) image).stop();
            verify((Animatable) image, never()).start();
            emotes.when(() -> Emotes.fetch("still")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(still);
            shows.add(new EmoteDrawable("still", 20, row(shows), false));
            runAll();
            verify((Animatable) still, never()).stop();
            verify((Animatable) still, never()).start();
        }
    }

    @Test
    public void anImageTheNetworkFailedForIsAskedAgainAfterAWaitAndARefusedOneNever() {
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView view = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch(anyString())).thenThrow(new IOException("offline"));
            EmoteDrawable empty = new EmoteDrawable("kekw", 20, view, true);
            new EmoteDrawable("kekw", 20, view, true);
            runAll();
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            assertEquals(20, empty.getIntrinsicWidth());
            Canvas canvas = mock(Canvas.class);
            empty.draw(canvas);
            assertTrue("its wait did not go by", work.isEmpty());
            // The network is back (a tunnel left behind): once its wait went by, the row drawn asks again.
            now[0] += Retry.FIRST_MILLIS;
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            Drawable image = animated(false);
            shows.add(empty);
            try (MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
                drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
                empty.draw(canvas);
                runAll();
            }
            assertEquals(40, empty.getIntrinsicWidth());
            emotes.verify(() -> Emotes.fetch("kekw"), times(2));
            // The server refused it (gone): not asked again, however long it waits.
            emotes.when(() -> Emotes.fetch("gone")).thenThrow(new Retry.Refused("answered 404"));
            new EmoteDrawable("gone", 20, view, true);
            runAll();
            now[0] += 100 * Retry.FIRST_MILLIS;
            new EmoteDrawable("gone", 20, view, true);
            runAll();
            emotes.verify(() -> Emotes.fetch("gone"), times(1));
            // Read whole, but not an image (a Wi-Fi's login page): asked again after a wait, not forgotten (QA 1.1.0, Q13b).
            emotes.when(() -> Emotes.fetch("text")).thenReturn(BYTES);
            emotes.when(() -> Emotes.fetch("broken")).thenReturn(new byte[] {9});
            try (MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
                drawables.when(() -> EmoteDrawable.decode(BYTES)).thenThrow(new IOException("not an image"));
                new EmoteDrawable("text", 20, view, true);
                runAll();
                new EmoteDrawable("text", 20, view, true);
                runAll();
                emotes.verify(() -> Emotes.fetch("text"), times(1));
                now[0] += Retry.FIRST_MILLIS;
                new EmoteDrawable("text", 20, view, true);
                runAll();
                emotes.verify(() -> Emotes.fetch("text"), times(2));
                // An image the decoder breaks on (a bad WebP) is refused alone; the feature goes on (QA 1.1.0, Q13c).
                drawables.when(() -> EmoteDrawable.decode(new byte[] {9})).thenThrow(new IllegalStateException("a bad WebP"));
                new EmoteDrawable("broken", 20, view, true);
                runAll();
                now[0] += 100 * Retry.FIRST_MILLIS;
                new EmoteDrawable("broken", 20, view, true);
                runAll();
                emotes.verify(() -> Emotes.fetch("broken"), times(1));
                assertFalse(Guard.failed(Features.EMOTES_THIRD_PARTY));
            }
            // A busy server (a 503) is asked again too.
            emotes.when(() -> Emotes.fetch("busy")).thenAnswer(call -> {
                Retry.answered("busy", 503);
                return BYTES;
            });
            new EmoteDrawable("busy", 20, view, true);
            runAll();
            now[0] += Retry.FIRST_MILLIS;
            assertTrue(EmoteDrawable.NETWORK.due("busy"));
        }
    }

    @Test
    public void oneReadServesEveryMessageThatShowsTheEmoteBeforeItComes() {
        Drawable image = animated(false);
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView first = row(shows), second = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            EmoteDrawable a = new EmoteDrawable("kekw", 20, first, true);
            EmoteDrawable b = new EmoteDrawable("kekw", 20, second, true);
            shows.add(a);
            shows.add(b);
            assertEquals(1, work.size());
            work.remove(0).run();
            // Off the main thread no view is touched: whether a row is on screen is seen on the main thread.
            verify(first, never()).isAttachedToWindow();
            verify(first, never()).getWindowVisibility();
            runAll();
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            assertEquals(40, a.getIntrinsicWidth());
            assertEquals(40, b.getIntrinsicWidth());
            assertTrue(EmoteDrawable.WAITING.isEmpty());
            // Every emote waiting was let go before the turn came (the chat left): nothing is read, and a later
            // message asks again.
            new EmoteDrawable("other", 20, first, true);
            EmoteDrawable.WAITING.get("other").clear();
            work.remove(0).run();
            emotes.verify(() -> Emotes.fetch("other"), never());
            new EmoteDrawable("other", 20, first, true);
            assertEquals(1, work.size());
        }
    }

    @Test
    public void anEmoteThatAsksWhileTheImageIsReadGetsItFromThatRead() {
        // A message's emote asked between the read's end and the image's keeping: it waited for good, or it read the
        // image twice (QA 1.1.0, Q13c).
        Drawable image = animated(false);
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView row = row(shows);
        EmoteDrawable[] late = new EmoteDrawable[1];
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenAnswer(call -> {
                late[0] = new EmoteDrawable("kekw", 20, row, true);
                shows.add(late[0]);
                return BYTES;
            });
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            shows.add(new EmoteDrawable("kekw", 20, row, true));
            runAll();
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            assertEquals(40, late[0].getIntrinsicWidth());
            CharSequence rowText = row.getText();
            verify(row, times(1)).setText(rowText);
        }
    }

    @Test
    public void aRowBoundBeforeItIsOnScreenGetsItsImageWhenItIsDrawn() {
        // RecyclerView binds a row before it puts it on screen: a read that ran in between found no view on screen
        // and dropped the image for good (QA 1.1.0, Q13b). The read goes on; the row takes the image as it is drawn.
        Drawable image = animated(false);
        boolean[] attached = {false};
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView row = row(shows);
        when(row.isAttachedToWindow()).thenAnswer(call -> attached[0]);
        Canvas canvas = mock(Canvas.class);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            EmoteDrawable bound = new EmoteDrawable("kekw", 20, row, true);
            shows.add(bound);
            runAll();
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            assertEquals(20, bound.getIntrinsicWidth());
            attached[0] = true;
            bound.draw(canvas);
            runAll();
            assertEquals(40, bound.getIntrinsicWidth());
            CharSequence boundText = row.getText();
            verify(row).setText(boundText);
            // A row back from RecyclerView's cache, not bound again: the image another message brought meanwhile
            // is taken as it is drawn.
            attached[0] = false;
            emotes.when(() -> Emotes.fetch("other")).thenReturn(BYTES);
            EmoteDrawable cached = new EmoteDrawable("other", 20, row, true);
            EmoteDrawable other = new EmoteDrawable("other", 20, row(new ArrayList<>()), true);
            runAll();
            java.lang.ref.Reference.reachabilityFence(other);
            assertEquals(20, cached.getIntrinsicWidth());
            attached[0] = true;
            cached.draw(canvas);
            assertEquals(40, cached.getIntrinsicWidth());
            emotes.verify(() -> Emotes.fetch("other"), times(1));
        }
    }

    @Test
    public void aRowBoundAgainToAnotherMessageIsNotGivenTheImage() {
        // A fast chat recycles a row before its emote's image comes: the row shows another message by then (QA 1.1.0, Q13c).
        Drawable image = animated(false);
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView row = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            EmoteDrawable before = new EmoteDrawable("kekw", 20, row, true);
            runAll();
            assertEquals(20, before.getIntrinsicWidth());
            verify(row, never()).setText(any(CharSequence.class));
            assertTrue(EmoteDrawable.IMAGES.get("kekw").views.isEmpty());
        }
    }

    @Test
    public void aRowBoundAgainWhileItsImageComesIsLaidOutOnceAndNoneIsReadWhileOff() {
        // A fast chat showing one emote while it comes: every row is laid out again once, however many emotes wait.
        Drawable image = animated(false);
        List<EmoteDrawable> shows = new ArrayList<>();
        TextView row = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            for (int i = 0; i < 50; i++) shows.add(new EmoteDrawable("kekw", 20, row, true));
            assertEquals(1, work.size());
            runAll();
            verify(row, times(1)).setText(any(CharSequence.class));
            for (EmoteDrawable each : shows) assertEquals(40, each.getIntrinsicWidth());
            // Switched off while a read waits: nothing is read, and the empty emote drawn again asks for nothing.
            EmoteDrawable later = new EmoteDrawable("later", 20, row, true);
            Switches.set(Features.EMOTES_THIRD_PARTY, false);
            runAll();
            emotes.verify(() -> Emotes.fetch("later"), never());
            later.draw(mock(Canvas.class));
            assertTrue(work.isEmpty());
        }
    }

    @Test
    public void anErrorOnTheMainThreadStopsTheFeatureAndNotTwitch() {
        Drawable image = mock(Drawable.class);
        doThrow(new IllegalStateException("a bad frame")).when(image).draw(any());
        EmoteDrawable.IMAGES.put("bad", new EmoteDrawable.Image(image));
        EmoteDrawable shown = new EmoteDrawable("bad", 20, row(new ArrayList<>()), true);
        shown.draw(mock(Canvas.class));
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        Switches.reset();
        TextView broken = mock(TextView.class);
        when(broken.isAttachedToWindow()).thenReturn(true);
        when(broken.getText()).thenThrow(new IllegalStateException("a newer Twitch"));
        EmoteDrawable.loaded(new EmoteDrawable.Image(image), broken, new ArrayList<>());
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        Switches.reset();
        EmoteDrawable.relayout(broken);
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void aRowHoldsAnEmoteShownAsAnImageOrOverAnother() {
        EmoteDrawable.IMAGES.put("e", new EmoteDrawable.Image(mock(Drawable.class)));
        EmoteDrawable emote = new EmoteDrawable("e", 20, null, true);
        assertFalse(EmoteDrawable.holds("plain text", emote));
        Spanned text = mock(Spanned.class);
        when(text.getSpans(anyInt(), anyInt(), eq(ImageSpan.class))).thenReturn(new ImageSpan[0]);
        when(text.getSpans(anyInt(), anyInt(), eq(Overlay.class))).thenReturn(new Overlay[] {new Overlay(emote, mock(ReplacementSpan.class), 0, 1)});
        assertTrue(EmoteDrawable.holds(text, emote));
        when(text.getSpans(anyInt(), anyInt(), eq(Overlay.class))).thenReturn(new Overlay[] {new Overlay(mock(Drawable.class), mock(ReplacementSpan.class), 0, 1)});
        assertFalse(EmoteDrawable.holds(text, emote));
    }

    @Test
    public void imagesAreDecodedAnimatedFromAndroid9AndAsAFrameBefore() throws IOException {
        Drawable decoded = mock(Drawable.class);
        ImageDecoder.Source source = mock(ImageDecoder.Source.class);
        try (MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS);
             MockedStatic<ImageDecoder> decoder = mockStatic(ImageDecoder.class);
             MockedStatic<BitmapFactory> bitmaps = mockStatic(BitmapFactory.class)) {
            drawables.when(EmoteDrawable::sdk).thenReturn(Build.VERSION_CODES.P);
            decoder.when(() -> ImageDecoder.createSource(any(ByteBuffer.class))).thenReturn(source);
            decoder.when(() -> ImageDecoder.decodeDrawable(source)).thenReturn(decoded);
            assertSame(decoded, EmoteDrawable.decode(BYTES));
            drawables.when(EmoteDrawable::sdk).thenReturn(Build.VERSION_CODES.O);
            bitmaps.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(mock(Bitmap.class));
            assertTrue(EmoteDrawable.decode(BYTES) instanceof BitmapDrawable);
            bitmaps.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(null);
            try {
                EmoteDrawable.decode(BYTES);
                throw new AssertionError("not an image was taken");
            } catch (IOException expected) {
                assertEquals("not an image", expected.getMessage());
            }
        }
        assertEquals(Build.VERSION.SDK_INT, EmoteDrawable.sdk());
    }

    @Test
    public void anAnimatedImageMovesInEveryViewShowingIt() {
        Drawable drawable = mock(Drawable.class);
        EmoteDrawable.Image image = new EmoteDrawable.Image(drawable);
        verify(drawable).setCallback(image);
        Runnable frame = () -> { };
        image.scheduleDrawable(drawable, frame, 100);
        View view = mock(View.class);
        image.views.add(view);
        // Off screen (the chat left, or the app in the background): no frame is asked of it.
        image.invalidateDrawable(drawable);
        image.scheduleDrawable(drawable, frame, 100);
        verify(view, never()).invalidate();
        verify(view, never()).postDelayed(any(Runnable.class), anyLong());
        when(view.isAttachedToWindow()).thenReturn(true);
        when(view.getWindowVisibility()).thenReturn(View.GONE);
        image.invalidateDrawable(drawable);
        verify(view, never()).invalidate();
        when(view.getWindowVisibility()).thenReturn(View.VISIBLE);
        image.invalidateDrawable(drawable);
        verify(view).invalidate();
        image.scheduleDrawable(drawable, frame, 100);
        verify(view).postDelayed(frame, 100);
        image.unscheduleDrawable(drawable, frame);
        verify(view).removeCallbacks(frame);
    }

    @Test
    public void anErrorOfAnAnimationStopsTheFeatureNotTheDrawing() {
        // Android calls the three from its drawing of an animation, outside every catch of ViolaTV (QA 1.1.0, Q13d).
        Drawable drawable = mock(Drawable.class);
        EmoteDrawable.Image image = new EmoteDrawable.Image(drawable);
        View view = mock(View.class);
        when(view.isAttachedToWindow()).thenThrow(new IllegalStateException("a newer Android"));
        doThrow(new IllegalStateException("a newer Android")).when(view).removeCallbacks(any());
        image.views.add(view);
        image.invalidateDrawable(drawable);
        image.scheduleDrawable(drawable, () -> { }, 100);
        image.unscheduleDrawable(drawable, () -> { });
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void aBurstOfImagesNeverHoldsBackTheEmoteLists() throws Exception {
        // The images shared the lists' two threads and their line: a burst of them held a channel's list back, or
        // pushed it out of the line (QA 1.1.0, Q13d). Sixty: more than a line holds.
        EmoteDrawable.NETWORK.io = null;
        Emotes.LISTS.io = null;
        CountDownLatch hold = new CountDownLatch(1);
        CountDownLatch list = new CountDownLatch(1);
        try {
            for (int i = 0; i < 60; i++) {
                EmoteDrawable.NETWORK.read("image" + i, Features.EMOTES_THIRD_PARTY, () -> true, () -> hold.await(5, TimeUnit.SECONDS));
            }
            Emotes.LISTS.read("list", Features.EMOTES_THIRD_PARTY, () -> true, list::countDown);
            assertTrue(list.await(5, TimeUnit.SECONDS));
        } finally {
            Executor netIo = EmoteDrawable.NETWORK.io;
            Executor listIo = Emotes.LISTS.io;
            hold.countDown();
            if (netIo instanceof ExecutorService) {
                ((ExecutorService) netIo).shutdownNow();
                ((ExecutorService) netIo).awaitTermination(5, TimeUnit.SECONDS);
            }
            if (listIo instanceof ExecutorService) {
                ((ExecutorService) listIo).shutdownNow();
                ((ExecutorService) listIo).awaitTermination(5, TimeUnit.SECONDS);
            }
            RetryTest.forget(Emotes.LISTS);
        }
    }

    @Test
    public void onlyTheMostUsedImagesAreKept() {
        for (int i = 0; i <= 300; i++) EmoteDrawable.cacheImage("emote" + i, new EmoteDrawable.Image(mock(Drawable.class)));
        assertEquals(300, EmoteDrawable.IMAGES.size());
        assertTrue(!EmoteDrawable.IMAGES.containsKey("emote0"));

        // Byte-budget LRU eviction at MAX_BYTES (32 MB), BitmapDrawable allocation count, and per-image cap.
        EmoteDrawable.IMAGES.clear();
        EmoteDrawable.imageBytes = 0L;

        Bitmap bmp = mock(Bitmap.class);
        when(bmp.getAllocationByteCount()).thenReturn(2 * 1024 * 1024);
        BitmapDrawable bmpDrawable = mock(BitmapDrawable.class);
        when(bmpDrawable.getBitmap()).thenReturn(bmp);
        assertEquals(2L * 1024 * 1024, EmoteDrawable.estimateBytes(bmpDrawable));

        BitmapDrawable nullBmp = mock(BitmapDrawable.class);
        when(nullBmp.getBitmap()).thenReturn(null);
        when(nullBmp.getIntrinsicWidth()).thenReturn(10);
        when(nullBmp.getIntrinsicHeight()).thenReturn(10);
        assertEquals(400L, EmoteDrawable.estimateBytes(nullBmp));

        Bitmap zeroBmp = mock(Bitmap.class);
        when(zeroBmp.getAllocationByteCount()).thenReturn(0);
        when(nullBmp.getBitmap()).thenReturn(zeroBmp);
        assertEquals(400L, EmoteDrawable.estimateBytes(nullBmp));

        // Huge single animated image is capped at MAX_SINGLE_BYTES (4 MB) so it cannot flush the whole 32 MB cache.
        Drawable huge = mock(Drawable.class);
        when(huge.getIntrinsicWidth()).thenReturn(2048);
        when(huge.getIntrinsicHeight()).thenReturn(2048);
        assertEquals(EmoteDrawable.MAX_SINGLE_BYTES, EmoteDrawable.estimateBytes(huge));

        // Insert 20 x 2 MB images (40 MB > 32 MB, count 20 << 300): evicts LRU entries to keep total <= 32 MB.
        for (int i = 0; i < 20; i++) {
            Bitmap b = mock(Bitmap.class);
            when(b.getAllocationByteCount()).thenReturn(2 * 1024 * 1024);
            BitmapDrawable d = mock(BitmapDrawable.class);
            when(d.getBitmap()).thenReturn(b);
            if (i == 16) {
                // Touch "b0" so LRU keeps "b0" and evicts "b1".."b4" instead!
                EmoteDrawable.IMAGES.get("b0");
            }
            EmoteDrawable.cacheImage("b" + i, new EmoteDrawable.Image(d));
        }
        assertTrue(EmoteDrawable.imageBytes <= EmoteDrawable.MAX_BYTES);
        assertEquals(16, EmoteDrawable.IMAGES.size());
        assertTrue("recently accessed b0 stays in cache", EmoteDrawable.IMAGES.containsKey("b0"));
        assertFalse("unaccessed eldest b1 was evicted", EmoteDrawable.IMAGES.containsKey("b1"));

        // Overwriting an existing key subtracts previous bytes cleanly.
        long beforeReplace = EmoteDrawable.imageBytes;
        EmoteDrawable.cacheImage("b0", new EmoteDrawable.Image(nullBmp));
        assertEquals(beforeReplace - 2L * 1024 * 1024 + 400L, EmoteDrawable.imageBytes);
    }

    @Test
    public void multipleEmotesFinishingInOneFrameCoalesceRelayoutToOncePerTextView() {
        Drawable wide1 = animated(false), wide2 = animated(false), wide3 = animated(false);
        Drawable square = mock(Drawable.class);
        when(square.getIntrinsicWidth()).thenReturn(20);
        when(square.getIntrinsicHeight()).thenReturn(20);

        List<EmoteDrawable> shows = new ArrayList<>();
        TextView view = row(shows);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            byte[] b1 = {1}, b2 = {2}, b3 = {3}, bSq = {4};
            emotes.when(() -> Emotes.fetch("w1")).thenReturn(b1);
            emotes.when(() -> Emotes.fetch("w2")).thenReturn(b2);
            emotes.when(() -> Emotes.fetch("w3")).thenReturn(b3);
            emotes.when(() -> Emotes.fetch("sq")).thenReturn(bSq);
            drawables.when(() -> EmoteDrawable.decode(b1)).thenReturn(wide1);
            drawables.when(() -> EmoteDrawable.decode(b2)).thenReturn(wide2);
            drawables.when(() -> EmoteDrawable.decode(b3)).thenReturn(wide3);
            drawables.when(() -> EmoteDrawable.decode(bSq)).thenReturn(square);

            EmoteDrawable e1 = new EmoteDrawable("w1", 20, view, true);
            EmoteDrawable e2 = new EmoteDrawable("w2", 20, view, true);
            EmoteDrawable e3 = new EmoteDrawable("w3", 20, view, true);
            shows.add(e1);
            shows.add(e2);
            shows.add(e3);

            // All 3 network jobs finish before main thread drains its frame queue.
            while (!work.isEmpty()) work.remove(0).run();
            assertEquals(3, main.size());
            runAll();
            assertEquals(40, e1.getIntrinsicWidth());
            assertEquals(40, e2.getIntrinsicWidth());
            assertEquals(40, e3.getIntrinsicWidth());
            CharSequence coalescedText = view.getText();
            verify(view, times(1)).setText(coalescedText);

            // Square emote decode invalidates without triggering setText relayout.
            List<EmoteDrawable> sqShows = new ArrayList<>();
            TextView sqRow = row(sqShows);
            EmoteDrawable sqEmote = new EmoteDrawable("sq", 20, sqRow, false);
            sqShows.add(sqEmote);
            runAll();
            verify(sqRow, never()).setText(any(CharSequence.class));
            verify(sqRow, times(1)).invalidate();

            // Cached square emote drawn on unattached->attached row also invalidates without setText.
            boolean[] attached = {false};
            List<EmoteDrawable> sqCachedShows = new ArrayList<>();
            TextView sqCachedRow = row(sqCachedShows);
            when(sqCachedRow.isAttachedToWindow()).thenAnswer(c -> attached[0]);
            EmoteDrawable sqCached = new EmoteDrawable("sq2", 20, sqCachedRow, false);
            emotes.when(() -> Emotes.fetch("sq2")).thenReturn(bSq);
            EmoteDrawable sqOther = new EmoteDrawable("sq2", 20, row(new ArrayList<>()), false);
            runAll();
            java.lang.ref.Reference.reachabilityFence(sqOther);
            attached[0] = true;
            sqCached.draw(mock(Canvas.class));
            verify(sqCachedRow, times(1)).invalidate();
            verify(sqCachedRow, never()).setText(any(CharSequence.class));
        }

        // Rejecting post() removes from RELAYOUT_PENDING, and detached view skips setText inside relayout().
        TextView rejecting = mock(TextView.class);
        when(rejecting.post(any())).thenReturn(false);
        EmoteDrawable.requestRelayout(rejecting);
        assertFalse(EmoteDrawable.RELAYOUT_PENDING.contains(rejecting));

        TextView detached = mock(TextView.class);
        when(detached.isAttachedToWindow()).thenReturn(false);
        EmoteDrawable.relayout(detached);
        verify(detached, never()).setText(any(CharSequence.class));
    }

    @Test
    public void aSquareWhenTheImagesSizeIsUnknown() {
        assertEquals(20, EmoteDrawable.widthFor(0, 28, 20));
        assertEquals(20, EmoteDrawable.widthFor(56, 0, 20));
        assertEquals(1, EmoteDrawable.widthFor(1, 1000, 20));
        Switches.set(Features.EMOTES_THIRD_PARTY, false);
        EmoteDrawable drawable = new EmoteDrawable("failed", 20, null, true);
        runAll();
        drawable.setAlpha(128);
        drawable.setColorFilter(null);
        assertEquals(PixelFormat.TRANSLUCENT, drawable.getOpacity());
    }
}
