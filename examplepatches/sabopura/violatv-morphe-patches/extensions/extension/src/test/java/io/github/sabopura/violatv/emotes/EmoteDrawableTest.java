package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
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
import android.view.View;
import android.widget.TextView;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

/** An emote's image is read once, shared by every message showing it, sized to its shape, and played when animated. */
public class EmoteDrawableTest {
    private static final byte[] BYTES = {1, 2, 3};

    @Before
    @After
    public void reset() {
        EmoteDrawable.IMAGES.clear();
        EmoteDrawable.FAILED.clear();
        Emotes.io = Runnable::run;
    }

    /** A view that runs what it is handed at once, as its main thread would soon. */
    private static TextView view() {
        TextView view = mock(TextView.class);
        when(view.post(any())).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        when(view.getText()).thenReturn("KEKW");
        return view;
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
        TextView first = view(), second = view();
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedStatic<EmoteDrawable> drawables = mockStatic(EmoteDrawable.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch("kekw")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(image);
            EmoteDrawable shown = new EmoteDrawable("kekw", 20, first);
            assertEquals(40, shown.getIntrinsicWidth());
            assertEquals(20, shown.getIntrinsicHeight());
            verify(first).setText("KEKW");
            verify((Animatable) image).start();
            EmoteDrawable again = new EmoteDrawable("kekw", 20, second);
            assertEquals(40, again.getIntrinsicWidth());
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            verify(second, never()).setText(any(CharSequence.class));
            // A row gone before its image came is left alone.
            emotes.when(() -> Emotes.fetch("gone")).thenReturn(BYTES);
            drawables.when(() -> EmoteDrawable.decode(BYTES)).thenReturn(playing);
            assertEquals(20, new EmoteDrawable("gone", 20, null).getIntrinsicWidth());
        }
        Canvas canvas = mock(Canvas.class);
        EmoteDrawable known = new EmoteDrawable("kekw", 20, view());
        known.draw(canvas);
        verify(image).draw(canvas);
    }

    @Test
    public void anImageThatCantBeHadStaysAnEmptySquareAndIsntAskedForAgain() {
        TextView view = view();
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetch(anyString())).thenThrow(new IOException("offline"));
            EmoteDrawable empty = new EmoteDrawable("kekw", 20, view);
            new EmoteDrawable("kekw", 20, view);
            emotes.verify(() -> Emotes.fetch("kekw"), times(1));
            assertEquals(20, empty.getIntrinsicWidth());
            Canvas canvas = mock(Canvas.class);
            empty.draw(canvas);
            verify(view, never()).post(any());
        }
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
        image.invalidateDrawable(drawable);
        verify(view).invalidate();
        image.scheduleDrawable(drawable, frame, 100);
        verify(view).postDelayed(frame, 100);
        image.unscheduleDrawable(drawable, frame);
        verify(view).removeCallbacks(frame);
    }

    @Test
    public void onlyTheMostUsedImagesAreKept() {
        for (int i = 0; i <= 300; i++) EmoteDrawable.IMAGES.put("emote" + i, new EmoteDrawable.Image(mock(Drawable.class)));
        assertEquals(300, EmoteDrawable.IMAGES.size());
        assertTrue(!EmoteDrawable.IMAGES.containsKey("emote0"));
    }

    @Test
    public void aSquareWhenTheImagesSizeIsUnknown() {
        assertEquals(20, EmoteDrawable.widthFor(0, 28, 20));
        assertEquals(20, EmoteDrawable.widthFor(56, 0, 20));
        assertEquals(1, EmoteDrawable.widthFor(1, 1000, 20));
        EmoteDrawable.FAILED.add("failed");
        EmoteDrawable drawable = new EmoteDrawable("failed", 20, null);
        drawable.setAlpha(128);
        drawable.setColorFilter(null);
        assertEquals(PixelFormat.TRANSLUCENT, drawable.getOpacity());
    }
}
