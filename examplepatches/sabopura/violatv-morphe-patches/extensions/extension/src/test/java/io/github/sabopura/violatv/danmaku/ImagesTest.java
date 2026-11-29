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
import java.util.Set;
import java.util.concurrent.Executor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.emotes.Emotes;

/** An emote's image is read once in the background, then kept within a byte budget, the least used let go first. */
public class ImagesTest {
    private static final byte[] BYTES = {1, 2, 3};

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        ((Map<?, ?>) Fields.read(Images.class, "KEPT")).clear();
        ((Set<?>) Fields.read(Images.class, "ASKED")).clear();
        Fields.write(Images.class, "bytes", 0L);
        Fields.write(Images.class, "io", (Executor) Runnable::run);
        java.lang.reflect.Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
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
            // Not an image: nothing is kept, and it isn't asked for again.
            emotes.when(() -> Emotes.fetch("text")).thenReturn(BYTES);
            decoder.when(() -> BitmapFactory.decodeByteArray(BYTES, 0, 3)).thenReturn(null);
            assertNull(Images.get("text"));
            assertNull(Images.get("text"));
            emotes.verify(() -> Emotes.fetch("text"), times(1));
        }
    }

    @Test
    public void anImageThatCantBeHadFliesAsItsNameAndABadOneTurnsDanmakuOff() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("offline")).thenThrow(new IOException("offline"));
            assertNull(Images.get("offline"));
            assertNull(Images.get("offline"));
            emotes.verify(() -> Emotes.fetch(anyString()), times(1));
            assertFalse(Guard.failed(Features.DANMAKU_CHAT));
            emotes.when(() -> Emotes.fetch("broken")).thenThrow(new IllegalStateException("a bad answer"));
            Images.get("broken");
            assertTrue(Guard.failed(Features.DANMAKU_CHAT));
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
        Images.get("small");
        Images.keep("small", bitmap(1));
        Images.keep("other", bitmap((int) Images.BUDGET));
        assertFalse(((Set<?>) Fields.read(Images.class, "ASKED")).contains("small"));
    }

    @Test
    public void imagesAreReadOnAThreadOfTheirOwn() {
        Fields.write(Images.class, "io", null);
        assertNull(Images.get("not an address"));
        assertTrue(Fields.read(Images.class, "io") != null);
    }
}
