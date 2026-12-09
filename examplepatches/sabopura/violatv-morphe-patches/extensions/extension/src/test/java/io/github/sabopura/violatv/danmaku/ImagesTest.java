package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.RetryTest;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.emotes.Emotes;

/** An emote's image is read once in the background, then kept within a byte budget, the least used let go first. */
public class ImagesTest {
    private static final byte[] BYTES = {1, 2, 3};
    private static final long[] now = {1_000};

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        ((Map<?, ?>) Fields.read(Images.class, "KEPT")).clear();
        Fields.write(Images.class, "bytes", 0L);
        RetryTest.forget(Images.NETWORK);
        Retry.clock = () -> now[0];
        Retry.ready = () -> true;
        java.lang.reflect.Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        Switches.reset();
        Switches.set(Features.DANMAKU_CHAT, true);
        Switches.set(Features.CHAT_LAYERS, true);
    }

    private static Bitmap bitmap(int bytes) {
        Bitmap image = mock(Bitmap.class);
        when(image.getByteCount()).thenReturn(bytes);
        return image;
    }

    @Test
    public void anImageIsReadOnceAndThenKept() {
        Bitmap image = bitmap(100);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<BitmapFactory> decoder = mockStatic(BitmapFactory.class)) {
            emotes.when(() -> Emotes.fetch("kappa")).thenReturn(BYTES);
            decoder.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(image);
            assertNull("the first time it is read, and isn't here yet", Images.get("kappa"));
            assertSame(image, Images.get("kappa"));
            emotes.verify(() -> Emotes.fetch("kappa"), times(1));
            // Not an image (a Wi-Fi's login page, say): nothing is kept, and it is asked for again after a wait, not
            // forgotten for good (QA 1.1.0, Q13b).
            emotes.when(() -> Emotes.fetch("text")).thenReturn(BYTES);
            decoder.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(null);
            assertNull(Images.get("text"));
            assertNull(Images.get("text"));
            emotes.verify(() -> Emotes.fetch("text"), times(1));
            now[0] += Retry.FIRST_MILLIS;
            decoder.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(image);
            Images.get("text");
            assertSame(image, Images.get("text"));
        }
    }

    @Test
    public void anImageThatCantBeHadFliesAsItsNameAndABadOneTurnsDanmakuOff() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("offline")).thenThrow(new IOException("offline"));
            assertNull(Images.get("offline"));
            assertNull(Images.get("offline"));
            emotes.verify(() -> Emotes.fetch(anyString()), times(1));
            // Once the wait for the network went by, it is asked again (QA 1.1.0, Q6-R2-55); a refused one is not.
            now[0] += Retry.FIRST_MILLIS;
            assertNull(Images.get("offline"));
            emotes.verify(() -> Emotes.fetch("offline"), times(2));
            emotes.when(() -> Emotes.fetch("gone")).thenThrow(new Retry.Refused("answered 404"));
            Images.get("gone");
            now[0] += 100 * Retry.FIRST_MILLIS;
            Images.get("gone");
            emotes.verify(() -> Emotes.fetch("gone"), times(1));
            assertFalse(Guard.failed(Features.DANMAKU_CHAT));
            emotes.when(() -> Emotes.fetch("broken")).thenThrow(new IllegalStateException("a bad answer"));
            Images.get("broken");
            assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        }
    }

    @Test
    public void aBadImageOfChatLayersStripStopsItAloneAndDanmakuFlies() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("broken")).thenThrow(new IllegalStateException("a bad answer"));
            assertNull(Images.get("broken", Features.CHAT_LAYERS));
            assertTrue(Guard.failed(Features.CHAT_LAYERS));
            assertFalse(Guard.failed(Features.DANMAKU_CHAT));
        }
    }

    @Test
    public void theLeastUsedImagesGoOnceTheBudgetIsFullAndAreReadAgainWhenNeeded() {
        int quarter = (int) (Images.BUDGET / 4);
        for (String url : new String[] {"a", "b", "c", "d"}) Images.keep(url, bitmap(quarter));
        Images.get("a");
        Images.keep("e", bitmap(quarter));
        Map<?, ?> kept = (Map<?, ?>) Fields.read(Images.class, "KEPT");
        assertEquals(Arrays.asList("c", "d", "a", "e"), Arrays.asList(kept.keySet().toArray()));
        assertEquals(Images.BUDGET, (long) (Long) Fields.read(Images.class, "bytes"));
        // One image larger than the budget is still kept, alone.
        Images.keep("huge", bitmap((int) Images.BUDGET + 1));
        assertEquals(Arrays.asList("huge"), Arrays.asList(kept.keySet().toArray()));
        // An image let go is read again when a message names it.
        Images.keep("small", bitmap(1));
        Images.keep("other", bitmap((int) Images.BUDGET));
        assertFalse(kept.containsKey("small"));
        assertTrue(Images.NETWORK.due("small"));
    }

    @Test
    public void aReadWaitingTooLongOrWhileOffOrWithoutANetworkIsLetGoAndAskedAgainLater() {
        // A tunnel's queue of images read one after another for minutes after the stream was left (QA 1.1.0, Q13b).
        java.util.List<Runnable> work = new java.util.ArrayList<>();
        Images.NETWORK.io = work::add;
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch(anyString())).thenThrow(new java.net.SocketTimeoutException("no network"));
            for (int i = 0; i < 20; i++) Images.get("emote" + i);
            assertEquals(20, work.size());
            Retry.ready = () -> false;
            while (!work.isEmpty()) work.remove(0).run();
            emotes.verify(() -> Emotes.fetch(anyString()), times(0));
            // Let go, not failed: asked again by the next message once the network is back.
            assertTrue(Images.NETWORK.due("emote7"));
            Retry.ready = () -> true;
            Images.get("late");
            now[0] += Images.STALE_MILLIS + 1;
            work.remove(0).run();
            emotes.verify(() -> Emotes.fetch("late"), times(0));
            Images.get("off");
            Switches.set(Features.DANMAKU_CHAT, false);
            work.remove(0).run();
            emotes.verify(() -> Emotes.fetch("off"), times(0));
        }
    }

    @Test
    public void imagesAreReadOnAThreadOfTheirOwn() throws InterruptedException {
        // Off, the read on that thread is dropped and asks nothing; it ends before the next test starts.
        Switches.set(Features.DANMAKU_CHAT, false);
        Images.NETWORK.io = null;
        assertNull(Images.get("not an address"));
        java.util.concurrent.ExecutorService thread = (java.util.concurrent.ExecutorService) Images.NETWORK.io;
        thread.shutdown();
        assertTrue(thread.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS));
        assertTrue(Images.NETWORK.due("not an address"));
    }
}
