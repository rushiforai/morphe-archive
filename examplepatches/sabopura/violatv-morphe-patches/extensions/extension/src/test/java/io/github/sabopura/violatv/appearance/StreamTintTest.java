package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.layout.Amoled;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Stream Tint: only on the stream screen with the switch on, the screen's named backgrounds take the stream's hue as
 * read from the stream's own video (off the main thread), they move and come back, Twitch's own changes are left
 * alone, and every background is given back as it was when the stream goes, the screen is destroyed, the switch goes
 * off or something fails.
 */
public class StreamTintTest {
    private static final int VIDEO = 7;
    private static final int SHEET = 8;
    private static final int SETTINGS = 9;
    private static final int WARM = TintColorTest.WARM;
    private static final int COLD = TintColorTest.COLD;
    /** A green stream, as the review measured names on. */
    private static final int GREEN = 0xFF3FA34D;
    /** The screen's named colours as Nocturne gives them at night. */
    private static final Map<String, Integer> NOCTURNE = new HashMap<>();
    /** Twitch's own, without Nocturne, by night and by day. */
    private static final Map<String, Integer> TWITCH_NIGHT = new HashMap<>();
    private static final Map<String, Integer> TWITCH_DAY = new HashMap<>();
    private static final List<String> NAMES = new ArrayList<>();

    static {
        NOCTURNE.put("background_body", Nocturne.BG);
        NOCTURNE.put("background_base", Nocturne.BG);
        NOCTURNE.put("transparent_background", 0xD90C0B11);
        NOCTURNE.put("background_alt", Nocturne.S1);
        NOCTURNE.put("background_float", Nocturne.S2);
        NOCTURNE.put("message_input_view_bg_color", Nocturne.S1);
        NOCTURNE.put("border_base", Nocturne.LINE);
        NOCTURNE.put("background_button_brand", Nocturne.ACC);
        NOCTURNE.put("background_accent", 0xFF772CE8);
        NOCTURNE.put("text_base", Nocturne.TX1);
        NOCTURNE.put("text_alt", Nocturne.TX2);
        NOCTURNE.put("text_alt_2", Nocturne.TX3);
        NOCTURNE.put("text_link", Nocturne.ACC);
        NOCTURNE.put("text_button_brand", Nocturne.ACC_TX);

        TWITCH_NIGHT.put("background_body", 0xFF0E0E10);
        TWITCH_NIGHT.put("background_base", 0xFF18181B);
        TWITCH_NIGHT.put("transparent_background", 0xD9000000);
        TWITCH_NIGHT.put("background_alt", 0xFF1F1F23);
        TWITCH_NIGHT.put("background_alt2", 0xFF26262C);
        TWITCH_NIGHT.put("background_float", 0xFF1F1F23);
        TWITCH_NIGHT.put("message_input_view_bg_color", 0x8C53535F);
        TWITCH_NIGHT.put("border_base", 0x7A53535F);
        TWITCH_NIGHT.put("elevation_divider", 0x21FFFFFF);
        TWITCH_NIGHT.put("list_divider_color", 0xFF0E0E10);
        TWITCH_NIGHT.put("background_button_brand", 0xFF9147FF);
        TWITCH_NIGHT.put("fill_brand", 0xFFA970FF);
        TWITCH_NIGHT.put("background_accent", 0xFF772CE8);
        TWITCH_NIGHT.put("twitch_purple", 0xFF9147FF);
        TWITCH_NIGHT.put("text_base", 0xFFEFEFF1);
        TWITCH_NIGHT.put("text_alt", 0xFFDEDEE3);
        TWITCH_NIGHT.put("text_alt_2", 0xFFADADB8);
        TWITCH_NIGHT.put("text_link", 0xFFBF94FF);
        TWITCH_NIGHT.put("text_button_brand", 0xFFFFFFFF);

        TWITCH_DAY.putAll(TWITCH_NIGHT);
        TWITCH_DAY.put("background_body", 0xFFF7F7F8);
        TWITCH_DAY.put("background_base", 0xFFFFFFFF);
        TWITCH_DAY.put("transparent_background", 0xF2FFFFFF);
        TWITCH_DAY.put("background_alt", 0xFFEFEFF1);
        TWITCH_DAY.put("background_alt2", 0xFFE6E6EA);
        TWITCH_DAY.put("background_float", 0xFFFFFFFF);
        TWITCH_DAY.put("message_input_view_bg_color", 0x38ADADB8);
        TWITCH_DAY.put("border_base", 0x59ADADB8);
        TWITCH_DAY.put("elevation_divider", 0x00000000);
        TWITCH_DAY.put("list_divider_color", 0xFFF7F7F8);
        TWITCH_DAY.put("fill_brand", 0xFF9147FF);
        TWITCH_DAY.put("text_base", 0xFF0E0E10);
        TWITCH_DAY.put("text_alt", 0xFF1F1F23);
        TWITCH_DAY.put("text_alt_2", 0xFF3B3B44);
        TWITCH_DAY.put("text_link", 0xFF5C16C5);

        NAMES.addAll(TWITCH_NIGHT.keySet());
    }

    /** ViolaTV's own view (as a second stream's layer is), by its class's name. */
    static class OwnLayer extends ViewGroup {
        OwnLayer() {
            super(null);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
        }
    }

    private final Activity activity = mock(Activity.class);
    private final Resources resources = mock(Resources.class);
    private final Configuration configuration = new Configuration();
    private final ViewGroup decor = mock(ViewGroup.class);
    private final ViewGroup video = mock(ViewGroup.class);
    private final TextureView texture = mock(TextureView.class);
    private final SurfaceTexture frames = mock(SurfaceTexture.class);
    private final Bitmap bitmap = mock(Bitmap.class);
    private final ViewTreeObserver observer = mock(ViewTreeObserver.class);
    private final Window window = mock(Window.class);
    /** Runs what is posted at once, and keeps what is posted for later. */
    private final Handler now = mock(Handler.class);
    private final List<Runnable> later = new ArrayList<>();
    private final List<View> children = new ArrayList<>();
    private final int[] frame = new int[1];
    private final int[] copied = {PixelCopy.SUCCESS};
    private Map<String, Integer> colors = NOCTURNE;
    private MockedStatic<Bitmap> bitmaps;
    private MockedStatic<ValueAnimator> animators;
    private MockedStatic<PixelCopy> copies;
    private boolean moving;

    @Before
    public void screen() {
        Switches.reset();
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        ids().clear();
        StreamTint.session = null;
        StreamTint.carried = null;
        StreamTint.UNDER.clear();
        StreamTint.reader = now;
        frame[0] = WARM;
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(activity.getResources()).thenReturn(resources);
        when(activity.getPackageName()).thenReturn("tv.twitch.android.app");
        when(activity.getApplicationInfo()).thenReturn(new android.content.pm.ApplicationInfo());
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenAnswer(call -> {
            String name = call.getArgument(0);
            if (name.equals(StreamTint.VIDEO)) return VIDEO;
            if (name.equals("bottom_sheet")) return SHEET;
            if (name.equals("stream_settings_container")) return SETTINGS;
            return colors.containsKey(name) ? 100 + NAMES.indexOf(name) : 0;
        });
        when(activity.getColor(anyInt())).thenAnswer(call -> colors.get(NAMES.get((int) call.getArgument(0) - 100)));
        when(decor.getContext()).thenReturn(activity);
        when(decor.getWidth()).thenReturn(1080);
        when(decor.isAttachedToWindow()).thenReturn(true);
        when(decor.hasWindowFocus()).thenReturn(true);
        when(decor.getVisibility()).thenReturn(View.VISIBLE);
        when(decor.getId()).thenReturn(View.NO_ID);
        when(decor.findViewById(VIDEO)).thenReturn(video);
        when(decor.getViewTreeObserver()).thenReturn(observer);
        when(observer.isAlive()).thenReturn(true);
        when(video.getId()).thenReturn(VIDEO);
        when(video.isShown()).thenReturn(true);
        when(video.isAttachedToWindow()).thenReturn(true);
        when(video.getWidth()).thenReturn(1080);
        when(video.getHeight()).thenReturn(608);
        when(video.getVisibility()).thenReturn(View.VISIBLE);
        // The stream screen holds the video's TextureView and the views around it.
        when(video.getChildCount()).thenAnswer(call -> children.size());
        when(video.getChildAt(anyInt())).thenAnswer(call -> children.get((int) call.getArgument(0)));
        when(texture.getWidth()).thenReturn(1080);
        when(texture.getHeight()).thenReturn(608);
        when(texture.getVisibility()).thenReturn(View.VISIBLE);
        when(texture.isAvailable()).thenReturn(true);
        when(texture.getSurfaceTexture()).thenReturn(frames);
        doAnswer(call -> {
            Arrays.fill((int[]) call.getArgument(0), frame[0]);
            return null;
        }).when(bitmap).getPixels(any(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt());
        when(now.post(any())).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        when(now.postDelayed(any(), anyLong())).thenAnswer(call -> later.add(call.getArgument(0)));
        children.add(texture);
        bitmaps = mockStatic(Bitmap.class);
        bitmaps.when(() -> Bitmap.createBitmap(anyInt(), anyInt(), any())).thenReturn(bitmap);
        animators = mockStatic(ValueAnimator.class);
        animators.when(ValueAnimator::areAnimatorsEnabled).thenAnswer(call -> moving);
        copies = mockStatic(PixelCopy.class);
        copies.when(() -> PixelCopy.request(any(Surface.class), any(Bitmap.class), any(PixelCopy.OnPixelCopyFinishedListener.class), any(Handler.class)))
            .thenAnswer(call -> {
                ((PixelCopy.OnPixelCopyFinishedListener) call.getArgument(2)).onPixelCopyFinished(copied[0]);
                return null;
            });
    }

    @After
    public void reset() {
        bitmaps.close();
        animators.close();
        copies.close();
        StreamTint.session = null;
        StreamTint.carried = null;
        StreamTint.reader = null;
        StreamTint.UNDER.clear();
        Switches.reset();
        ids().clear();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> ids() {
        return (Map<String, Integer>) Fields.read(StageColors.class, "IDS");
    }

    /** A look at the stream screen, its session answering on this thread. */
    private StreamTint.Session looked() {
        StreamTint.look(activity, decor);
        StreamTint.Session session = StreamTint.session;
        session.main = now;
        return session;
    }

    /** A view showing [background], which Android would keep when it is set. */
    private View viewWith(Drawable background) {
        View view = mock(View.class);
        Drawable[] shown = {background};
        when(view.getBackground()).thenAnswer(call -> shown[0]);
        doAnswer(call -> shown[0] = call.getArgument(0)).when(view).setBackground(any());
        when(view.getVisibility()).thenReturn(View.VISIBLE);
        when(view.getId()).thenReturn(View.NO_ID);
        doAnswer(call -> {
            ((int[]) call.getArgument(0))[1] = 700;
            return null;
        }).when(view).getLocationInWindow(any());
        children.add(view);
        return view;
    }

    private static ColorDrawable plain(int color) {
        ColorDrawable drawable = mock(ColorDrawable.class);
        when(drawable.getColor()).thenReturn(color);
        return drawable;
    }

    /** A shape of [color], whose colour Android would keep when it is set. */
    private static GradientDrawable shape(int color, boolean stateful) {
        GradientDrawable shape = mock(GradientDrawable.class);
        int[] now = {color};
        when(shape.getColor()).thenAnswer(call -> {
            ColorStateList list = mock(ColorStateList.class);
            when(list.getDefaultColor()).thenReturn(now[0]);
            when(list.isStateful()).thenReturn(stateful);
            return list;
        });
        doAnswer(call -> now[0] = call.getArgument(0)).when(shape).setColor(anyInt());
        when(shape.mutate()).thenReturn(shape);
        return shape;
    }

    /** [tinted] with the bounds [left, top, right, bottom] (Drawable keeps none on the JVM). */
    private static StreamTint.Tinted sized(StreamTint.Tinted tinted, int left, int top, int right, int bottom) {
        StreamTint.Tinted sized = spy(tinted);
        Rect box = new Rect();
        box.left = left;
        box.top = top;
        box.right = right;
        box.bottom = bottom;
        doReturn(box).when(sized).getBounds();
        return sized;
    }

    private static int current(GradientDrawable shape) {
        return shape.getColor().getDefaultColor();
    }

    private static double hue(int color) {
        double[] lab = ReadableNames.oklab(color);
        return Math.toDegrees(Math.atan2(lab[2], lab[1]));
    }

    @Test
    public void offOrNoStreamOnScreenTouchesNothing() {
        ColorDrawable body = plain(Nocturne.BG);
        View screen = viewWith(body);
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        StreamTint.look(activity, decor);
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "0");
        StreamTint.look(activity, decor);
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "30");
        // The mini player over another screen, a hidden player, a screen without one.
        when(texture.getWidth()).thenReturn(400);
        StreamTint.look(activity, decor);
        when(texture.getWidth()).thenReturn(1080);
        when(video.isShown()).thenReturn(false);
        StreamTint.look(activity, decor);
        when(decor.findViewById(VIDEO)).thenReturn(null);
        StreamTint.look(activity, decor);
        assertNull(StreamTint.session);
        verify(screen, never()).setBackground(any());
        assertEquals(30, Math.round(StreamTint.strength() * 100));
        // An app without the video's container.
        ids().clear();
        when(resources.getIdentifier(eq(StreamTint.VIDEO), anyString(), anyString())).thenReturn(0);
        when(activity.getApplicationInfo()).thenReturn(new android.content.pm.ApplicationInfo());
        assertNull(StreamTint.stage(decor));
    }

    @Test
    public void theStreamsHueMovesIntoTheNamedBackgroundsAndOutAgain() {
        ColorDrawable body = plain(Nocturne.BG);
        View screen = viewWith(body);
        GradientDrawable box = shape(Nocturne.S1, false);
        viewWith(box);
        ColorDrawable other = plain(0xFF336699);
        View picture = viewWith(other);
        // The player's own black background is no named colour.
        ColorDrawable behind = plain(0xFF000000);
        View playerBackground = viewWith(behind);
        View hidden = viewWith(plain(Nocturne.BG));
        when(hidden.getVisibility()).thenReturn(View.GONE);
        StageButton button = mock(StageButton.class);
        when(button.getVisibility()).thenReturn(View.VISIBLE);
        children.add(button);
        // At full strength the screen takes the stream's hue itself (at 30% it leans from the ink's toward it).
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "100");
        StreamTint.Session session = looked();
        assertNotNull(session);
        assertTrue(session.ticking);
        // Before a colour is read, the backgrounds wear the tint's own background, showing the screen's colour.
        StreamTint.Tinted tinted = (StreamTint.Tinted) screen.getBackground();
        assertSame(body, tinted.original);
        assertEquals(Nocturne.BG, tinted.entry.shown);
        assertEquals(Nocturne.S1, current(box));
        assertSame(other, picture.getBackground());
        verify(hidden, never()).setBackground(any());
        verify(playerBackground, never()).setBackground(any());
        assertEquals(Nocturne.S1, StreamTint.face(Nocturne.S1));

        // The first read, on the reading thread: the warm stream's hue, at its lightness, everywhere at once (animations
        // off); the next read is asked for in 5 seconds.
        session.tick();
        copies.verify(() -> PixelCopy.request(any(Surface.class), eq(bitmap), any(PixelCopy.OnPixelCopyFinishedListener.class), eq(now)));
        verify(bitmap).recycle();
        assertFalse(session.reading);
        assertTrue(session.settled);
        verify(now).postDelayed(any(), eq(StreamTint.SAMPLE_MILLIS));
        int warmBody = tinted.entry.shown;
        assertNotEquals(Nocturne.BG, warmBody);
        assertEquals(hue(WARM), hue(warmBody), 15);
        assertEquals(ReadableNames.oklab(Nocturne.BG)[0], ReadableNames.oklab(warmBody)[0], 0.012);
        assertEquals(hue(WARM), hue(current(box)), 15);
        assertEquals(current(box), StreamTint.face(Nocturne.S1));
        verify(button, atLeastOnce()).invalidate();
        assertTrue(session.glowShown >>> 24 > 0);
        // A frame much the same is no new colour; a cold one is.
        frame[0] = 0xFFD8653E;
        session.tick();
        assertEquals(warmBody, tinted.entry.shown);
        frame[0] = COLD;
        session.tick();
        assertEquals(hue(COLD), hue(tinted.entry.shown), 15);

        // Drawn: its colour, then the glow from the video's bottom (608 above it: it begins at the view's top).
        Canvas canvas = mock(Canvas.class);
        tinted.place(screen, false);
        assertEquals(608 - 700, tinted.videoAt, 0);
        assertTrue(tinted.glowAllowed);
        StreamTint.Tinted drawn = sized(tinted, 0, 0, 1080, 1200);
        drawn.draw(canvas);
        drawn.draw(canvas);
        verify(canvas, atLeastOnce()).drawRect(any(Rect.class), any());
        verify(canvas, atLeastOnce()).drawRect(eq(0f), eq(0f), eq(1080f), eq(720f - 92f), any());
        tinted.setAlpha(10);
        tinted.setColorFilter(null);
        assertEquals(PixelFormat.OPAQUE, tinted.getOpacity());
        StreamTint.Entry veil = session.entries.get(0xD90C0B11);
        assertEquals(PixelFormat.TRANSLUCENT, new StreamTint.Tinted(plain(0xD90C0B11), veil, session).getOpacity());

        // Switched off: the colours go back, then every background is given back and the screen let go.
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        StreamTint.look(activity, decor);
        assertNull(StreamTint.session);
        assertSame(body, screen.getBackground());
        assertEquals(Nocturne.S1, current(box));
        assertEquals(Nocturne.S1, StreamTint.face(Nocturne.S1));
        verify(observer).removeOnWindowFocusChangeListener(session.focus);
        // What still draws for it draws the background it stood in for.
        drawn.draw(canvas);
        verify(body).draw(canvas);
    }

    @Test
    public void colourMovesOverAFewFramesOneMoveAtATimeAndAReturnBringsItBack() {
        moving = true;
        View screen = viewWith(plain(Nocturne.BG));
        StreamTint.Session session = looked();
        session.retarget(StreamTint.stream(WARM), 0.3, 1000, false);
        StreamTint.Tinted tinted = (StreamTint.Tinted) screen.getBackground();
        ArgumentCaptor<Runnable> next = ArgumentCaptor.forClass(Runnable.class);
        verify(decor).postOnAnimation(next.capture());
        assertEquals(Nocturne.BG, tinted.entry.shown);
        // A new colour in the middle of a move takes the frame already on its way off first: one move at a time.
        session.retarget(StreamTint.stream(WARM), 0.3, 1000, false);
        InOrder order = inOrder(decor);
        order.verify(decor).removeCallbacks(next.getValue());
        order.verify(decor).postOnAnimation(next.getValue());
        verify(decor, times(2)).removeCallbacks(next.getValue());
        session.frame(1600);
        int halfway = tinted.entry.shown;
        assertNotEquals(Nocturne.BG, halfway);
        session.frame(2200);
        assertNotEquals(halfway, tinted.entry.shown);
        assertFalse(session.moving);
        session.frame(2300);
        next.getValue().run();
        int full = tinted.entry.shown;

        // Leaving (the stream screen goes) takes the colours back; coming back before the end brings them again.
        when(video.isShown()).thenReturn(false);
        StreamTint.look(activity, decor);
        assertTrue(session.leaving);
        StreamTint.look(activity, decor);
        when(video.isShown()).thenReturn(true);
        StreamTint.look(activity, decor);
        assertFalse(session.leaving);
        assertSame(session, StreamTint.session);
        session.frame(Long.MAX_VALUE / 2);
        assertEquals(full, tinted.entry.shown);
        // A new strength moves them too.
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "60");
        StreamTint.look(activity, decor);
        assertEquals(0.6, session.strength, 1e-9);
        assertTrue(session.moving);
        assertEquals(full, tinted.entry.shown);
        session.frame(Long.MAX_VALUE / 2);
        assertNotEquals(full, tinted.entry.shown);
        // The screen leaves its window in the middle of a move: the move ends where it was going, and the tint with it.
        session.retarget(StreamTint.stream(COLD), 0.6, 0, false);
        when(decor.isAttachedToWindow()).thenReturn(false);
        session.frame(1);
        assertFalse(session.moving);
        assertNull(StreamTint.session);
        assertTrue(session.ended);
        assertTrue(screen.getBackground() instanceof ColorDrawable);
        // A move whose screen has gone altogether ends too.
        when(decor.isAttachedToWindow()).thenReturn(true);
        StreamTint.Session again = looked();
        again.retarget(StreamTint.stream(COLD), 0.6, 0, false);
        ((java.lang.ref.Reference<?>) readField(again, "decor")).clear();
        again.frame(1);
        assertFalse(again.moving);
        assertNull(StreamTint.session);
    }

    private static Object readField(Object owner, String name) {
        try {
            java.lang.reflect.Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    @Test
    public void nothingIsReadBehindAnotherWindowOrFromAProtectedOrBlankVideo() {
        viewWith(plain(Nocturne.BG));
        StreamTint.Session session = looked();
        // A black frame, a copy that fails, a protected video, none yet: no colour, read again each second.
        frame[0] = 0xFF000000;
        session.tick();
        assertNull(session.stream);
        assertFalse(session.settled);
        assertEquals(1, session.misses);
        verify(now).postDelayed(any(), eq(StreamTint.FIRST_MILLIS));
        frame[0] = WARM;
        copied[0] = PixelCopy.ERROR_SOURCE_NO_DATA;
        session.tick();
        copied[0] = PixelCopy.SUCCESS;
        // A copy refused (its surface gone that moment) reads nothing, and the feature goes on.
        copies.when(() -> PixelCopy.request(any(Surface.class), any(Bitmap.class), any(PixelCopy.OnPixelCopyFinishedListener.class), any(Handler.class)))
            .thenThrow(new IllegalArgumentException("Surface isn't valid"));
        session.tick();
        assertNull(session.stream);
        assertFalse(Guard.failed(Features.INTERFACE_STREAM_TINT));
        SurfaceView secure = mock(SurfaceView.class);
        children.set(0, secure);
        session.tick();
        assertNull(StreamTint.playback(video));
        children.set(0, mock(View.class));
        session.tick();
        children.set(0, texture);
        when(texture.isAvailable()).thenReturn(false);
        session.tick();
        when(texture.isAvailable()).thenReturn(true);
        when(texture.getSurfaceTexture()).thenReturn(null);
        session.tick();
        when(texture.getSurfaceTexture()).thenReturn(frames);
        // Frames let go the moment the surface is made: nothing to read this time.
        try (MockedConstruction<Surface> released = mockConstruction(Surface.class, (made, context) -> {
            throw new IllegalStateException("released");
        })) {
            session.tick();
        }
        assertNull(session.stream);
        // Ten reads of a video without a colour in a row, and it is read every 5 seconds.
        session.misses = StreamTint.MISSES;
        session.took(texture, null, 0, null);
        verify(now).postDelayed(any(), eq(StreamTint.SAMPLE_MILLIS));
        // A read that took longer than any before is noted (for the detailed log); a quicker one is not.
        session.took(texture, null, 12, null);
        assertEquals(12, session.slowest);
        session.took(texture, null, 3, null);
        assertEquals(12, session.slowest);
        // While a read is on its way, a tick asks for no other.
        session.reading = true;
        session.tick();
        assertTrue(session.reading);
        session.reading = false;
        // Behind another window, or once the video has gone, the reading stops until a look or the focus.
        when(decor.hasWindowFocus()).thenReturn(false);
        session.tick();
        assertFalse(session.ticking);
        when(decor.hasWindowFocus()).thenReturn(true);
        when(video.isAttachedToWindow()).thenReturn(false);
        session.tick();
        when(video.isAttachedToWindow()).thenReturn(true);
        // An answer for a session that has gone, or once its reading stopped, changes nothing.
        session.ticking = false;
        session.took(texture, StreamTint.stream(WARM), 3, null);
        assertNull(session.stream);
        Fields.write(StreamTint.class, "session", null);
        session.tick();
        assertFalse(session.ticking);
        assertFalse(session.ended);
    }

    @Test
    public void theReadingStartsAgainWhenTheFocusComesBack() {
        viewWith(plain(Nocturne.BG));
        StreamTint.Session session = looked();
        ArgumentCaptor<ViewTreeObserver.OnWindowFocusChangeListener> focus = ArgumentCaptor.forClass(ViewTreeObserver.OnWindowFocusChangeListener.class);
        verify(observer).addOnWindowFocusChangeListener(focus.capture());
        // A sheet over the screen for longer than a read's wait: the reading stops.
        when(decor.hasWindowFocus()).thenReturn(false);
        session.tick();
        assertFalse(session.ticking);
        focus.getValue().onWindowFocusChanged(false);
        assertFalse(session.ticking);
        // The sheet closes, with no layout: the reading starts again at once.
        when(decor.hasWindowFocus()).thenReturn(true);
        focus.getValue().onWindowFocusChanged(true);
        assertTrue(session.ticking);
        assertNotNull(session.stream);
        // Leaving, it does not.
        session.ticking = false;
        session.leaving = true;
        session.focused(true);
        assertFalse(session.ticking);
        // Nor for a screen whose tint has ended.
        session.leaving = false;
        session.end();
        session.focused(true);
        assertFalse(session.ticking);
        // A focus that fails stops the feature.
        StreamTint.Session again = looked();
        again.ticking = false;
        Handler broken = mock(Handler.class);
        when(broken.post(any())).thenThrow(new IllegalStateException("post"));
        again.main = broken;
        again.focused(true);
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        assertNull(StreamTint.session);
    }

    @Test
    public void theStreamsVideoIsTheMainPlayersNeverViolaTvsOwn() {
        // A second stream's video, in ViolaTV's own layer, comes first on the screen.
        OwnLayer layer = mock(OwnLayer.class);
        TextureView second = mock(TextureView.class);
        when(layer.getChildCount()).thenReturn(1);
        when(layer.getChildAt(0)).thenReturn(second);
        children.add(0, layer);
        assertSame(texture, StreamTint.player(video));
        // With the player hooks, the main player's own view is looked in first.
        ViewGroup main = mock(ViewGroup.class);
        TextureView inMain = mock(TextureView.class);
        when(main.getChildCount()).thenReturn(1);
        when(main.getChildAt(0)).thenReturn(inMain);
        when(main.getParent()).thenReturn(video);
        try (MockedStatic<Tools> tools = mockStatic(Tools.class)) {
            tools.when(Tools::player).thenReturn(main);
            assertSame(inMain, StreamTint.player(video));
            // A main player with no video in it yet, or one outside this stream screen: the screen's own is looked for.
            when(main.getChildCount()).thenReturn(0);
            assertSame(texture, StreamTint.player(video));
            when(main.getParent()).thenReturn(null);
            when(main.getChildCount()).thenReturn(1);
            assertSame(texture, StreamTint.player(video));
        }
        assertTrue(StreamTint.within(video, video));
    }

    @Test
    public void aDestroyedScreenGivesItsTintBackAndATurnedOneStartsTinted() {
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "100");
        View screen = viewWith(plain(Nocturne.BG));
        StreamTint.Session first = looked();
        first.tick();
        Drawable firstTint = screen.getBackground();
        // Another screen over it leaves the tint alone, and its end does too.
        ViewGroup other = mock(ViewGroup.class);
        when(other.getContext()).thenReturn(activity);
        StreamTint.look(activity, other);
        assertSame(first, StreamTint.session);
        Activity sheet = mock(Activity.class);
        Window sheetWindow = mock(Window.class);
        when(sheet.getWindow()).thenReturn(sheetWindow);
        when(sheetWindow.getDecorView()).thenReturn(other);
        StreamTint.gone(sheet);
        assertSame(first, StreamTint.session);
        // The phone turned: the screen is destroyed for it, and the new one starts in the colour read.
        when(activity.isChangingConfigurations()).thenReturn(true);
        new StreamTint.Watch().gone(activity);
        assertNull(StreamTint.session);
        assertTrue(first.ended);
        assertTrue(screen.getBackground() instanceof ColorDrawable);
        ViewGroup turned = mock(ViewGroup.class);
        when(turned.getContext()).thenReturn(activity);
        when(turned.getWidth()).thenReturn(2400);
        when(turned.getVisibility()).thenReturn(View.VISIBLE);
        when(turned.findViewById(VIDEO)).thenReturn(video);
        when(turned.isAttachedToWindow()).thenReturn(true);
        when(texture.getWidth()).thenReturn(2400);
        new StreamTint.Watch().look(activity, turned);
        StreamTint.Session second = StreamTint.session;
        assertNotEquals(first, second);
        assertNull(StreamTint.carried);
        assertEquals(hue(WARM), hue(second.shown(Nocturne.BG)), 15);
        assertTrue(screen.getBackground() instanceof StreamTint.Tinted);
        assertNotEquals(firstTint, screen.getBackground());
        // Destroyed for good (not turned): nothing carries over.
        when(window.getDecorView()).thenReturn(turned);
        when(activity.isChangingConfigurations()).thenReturn(false);
        StreamTint.gone(activity);
        assertNull(StreamTint.carried);
        assertNull(StreamTint.session);
        StreamTint.gone(activity);
        // A screen lost before a look: the tint simply goes, and a new one starts plain.
        when(texture.getWidth()).thenReturn(1080);
        StreamTint.Session third = looked();
        ((java.lang.ref.Reference<?>) readField(third, "decor")).clear();
        StreamTint.look(activity, decor);
        assertNotEquals(third, StreamTint.session);
        assertNull(StreamTint.session.stream);
        // A tick of a screen that left its window ends its tint.
        StreamTint.Session fourth = StreamTint.session;
        when(decor.isAttachedToWindow()).thenReturn(false);
        fourth.tick();
        assertTrue(fourth.ended);
        assertNull(StreamTint.session);
        when(decor.isAttachedToWindow()).thenReturn(true);
        // A stream screen whose video has no view yet is judged by its own width.
        children.clear();
        StreamTint.look(activity, decor);
        assertNotNull(StreamTint.session);
        // An end that fails stops the feature.
        when(activity.getWindow()).thenThrow(new IllegalStateException("window"));
        StreamTint.gone(activity);
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
    }

    @Test
    public void backgroundsTwitchChangesAreLeftToTwitch() {
        ColorDrawable body = plain(Nocturne.BG);
        View screen = viewWith(body);
        GradientDrawable stateful = shape(Nocturne.S1, true);
        GradientDrawable empty = mock(GradientDrawable.class);
        GradientDrawable purple = shape(0xFF9147FF, false);
        viewWith(stateful);
        viewWith(empty);
        viewWith(purple);
        GradientDrawable box = shape(Nocturne.S1, false);
        viewWith(box);
        StreamTint.Session session = looked();
        session.tick();
        verify(stateful, never()).setColor(anyInt());
        verify(purple, never()).setColor(anyInt());
        int tinted = current(box);
        // Laid out again: the tinted shape keeps what it had and is not set again; the replaced background stays.
        StreamTint.look(activity, decor);
        verify(box, atLeastOnce()).mutate();
        assertEquals(tinted, current(box));
        StreamTint.Tinted mine = (StreamTint.Tinted) screen.getBackground();
        // Twitch changes the colour under it (its colour's state is shared): it draws Twitch's, and the next look gives
        // the background back and leaves it, a colour not named.
        when(body.getColor()).thenReturn(0xFF331111);
        Canvas canvas = mock(Canvas.class);
        sized(mine, 0, 0, 10, 10).draw(canvas);
        verify(body).draw(canvas);
        StreamTint.look(activity, decor);
        assertSame(body, screen.getBackground());
        assertTrue(session.surfaces.isEmpty());
        // Back to a named colour: tinted again.
        when(body.getColor()).thenReturn(Nocturne.BG);
        StreamTint.look(activity, decor);
        assertTrue(screen.getBackground() instanceof StreamTint.Tinted);
        // Twitch sets a background of its own: it is Twitch's, and is not given back later.
        ColorDrawable twitchs = plain(0xFF222222);
        screen.setBackground(twitchs);
        StreamTint.look(activity, decor);
        assertTrue(session.surfaces.isEmpty());
        // A view (a row used again) showing the tint of an earlier screen: what it stands in for goes back, tinted anew.
        StreamTint.Session old = new StreamTint.Session(activity, decor);
        old.end();
        ColorDrawable reused = plain(Nocturne.S1);
        View row = viewWith(new StreamTint.Tinted(reused, old.entries.get(Nocturne.S1), old));
        StreamTint.look(activity, decor);
        StreamTint.Tinted anew = (StreamTint.Tinted) row.getBackground();
        assertSame(reused, anew.original);
        assertSame(anew, session.surfaces.get(row));
        // That one set on another view too (Twitch moved it): there it is given back, and tinted anew of its own.
        View moved = viewWith(anew);
        StreamTint.look(activity, decor);
        assertNotSame(anew, moved.getBackground());
        assertSame(reused, ((StreamTint.Tinted) moved.getBackground()).original);
        assertSame(anew, row.getBackground());
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        StreamTint.look(activity, decor);
        assertSame(twitchs, screen.getBackground());
        assertEquals(Nocturne.S1, current(box));
        assertSame(reused, row.getBackground());
    }

    @Test
    public void aFailureStopsTheFeatureAndGivesEverythingBack() {
        View screen = viewWith(plain(Nocturne.BG));
        looked().tick();
        View broken = mock(View.class);
        when(broken.getVisibility()).thenThrow(new IllegalStateException("broken"));
        children.add(broken);
        StreamTint.look(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        assertNull(StreamTint.session);
        assertTrue(screen.getBackground() instanceof ColorDrawable);
        // Failed, it stays off.
        children.remove(broken);
        StreamTint.look(activity, decor);
        assertNull(StreamTint.session);
    }

    @Test
    public void everyCallbackCatchesItsOwnFailure() {
        View screen = viewWith(plain(Nocturne.BG));
        StreamTint.Session session = looked();
        session.tick();
        StreamTint.Tinted tinted = (StreamTint.Tinted) screen.getBackground();
        // A canvas that fails: the feature stops, the background is given back.
        Canvas canvas = mock(Canvas.class);
        doThrow(new IllegalStateException("canvas")).when(canvas).drawRect(any(Rect.class), any());
        sized(tinted, 0, 0, 10, 10).draw(canvas);
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        assertNull(StreamTint.session);
        Switches.reset();
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        // A tick that fails stops the feature.
        StreamTint.Session again = looked();
        when(video.isAttachedToWindow()).thenThrow(new IllegalStateException("tick"));
        again.tick();
        assertNull(StreamTint.session);
        Switches.reset();
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        // A frame read that fails on the reading thread (its pixels) stops it on the main thread.
        doReturn(true).when(video).isAttachedToWindow();
        StreamTint.Session reading = looked();
        doThrow(new IllegalStateException("pixels")).when(bitmap).getPixels(any(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt());
        reading.tick();
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        assertNull(StreamTint.session);
        Switches.reset();
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        // A frame of a move that fails.
        StreamTint.Session third = new StreamTint.Session(activity, decor);
        Fields.write(StreamTint.class, "session", third);
        animators.when(ValueAnimator::areAnimatorsEnabled).thenThrow(new IllegalStateException("frame"));
        third.moving = true;
        third.frame(0);
        assertNull(StreamTint.session);
        // Clear Stage's faces: a session that fails to say its colour gives the face's own.
        Switches.reset();
        StreamTint.Session failing = mock(StreamTint.Session.class);
        when(failing.shown(anyInt())).thenThrow(new IllegalStateException("face"));
        Fields.write(StreamTint.class, "session", failing);
        assertEquals(Nocturne.S1, StreamTint.face(Nocturne.S1));
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
    }

    @Test
    public void aCopyThatFailsOtherwiseStopsTheFeature() {
        View screen = viewWith(plain(Nocturne.BG));
        StreamTint.Session session = looked();
        copies.when(() -> PixelCopy.request(any(Surface.class), any(Bitmap.class), any(PixelCopy.OnPixelCopyFinishedListener.class), any(Handler.class)))
            .thenThrow(new IllegalStateException("copy"));
        session.tick();
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        assertNull(StreamTint.session);
        assertTrue(screen.getBackground() instanceof ColorDrawable);
    }

    @Test
    public void anEndGivesBackAllItCanWhenOneFails() {
        View stuck = viewWith(plain(Nocturne.BG));
        View screen = viewWith(plain(Nocturne.BG));
        GradientDrawable box = shape(Nocturne.S1, false);
        GradientDrawable brittle = shape(Nocturne.S2, false);
        viewWith(box);
        viewWith(brittle);
        StreamTint.Session session = looked();
        session.tick();
        doThrow(new IllegalStateException("background")).when(stuck).setBackground(any());
        doThrow(new IllegalStateException("shape")).when(brittle).setColor(Nocturne.S2);
        session.end();
        assertTrue(screen.getBackground() instanceof ColorDrawable);
        assertEquals(Nocturne.S1, current(box));
        assertTrue(session.surfaces.isEmpty());
        assertTrue(session.painted.isEmpty());
        assertEquals(0, session.glowShown);
        assertNull(StreamTint.session);
        // The one that stayed draws what it stood in for.
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
        Canvas canvas = mock(Canvas.class);
        StreamTint.Tinted left = sized((StreamTint.Tinted) stuck.getBackground(), 0, 0, 10, 10);
        left.draw(canvas);
        verify(left.original).draw(canvas);
        // An end whose screen's observer is gone, or that fails as a whole, still lets everything go.
        children.remove(stuck);
        Switches.reset();
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        StreamTint.Session second = looked();
        when(observer.isAlive()).thenReturn(false);
        Handler broken = mock(Handler.class);
        doThrow(new IllegalStateException("callbacks")).when(broken).removeCallbacks(any());
        second.main = broken;
        second.end();
        assertNull(StreamTint.session);
        assertTrue(second.surfaces.isEmpty());
        StreamTint.Session third = new StreamTint.Session(activity, decor);
        when(decor.getViewTreeObserver()).thenReturn(null);
        third.end();
        assertNotNull(new StreamTint.Session(activity, decor));
    }

    @Test
    public void theGlowLiesUnderTheVideoAndOnlyThere() {
        View screen = viewWith(plain(Nocturne.BG));
        GradientDrawable accent = shape(Nocturne.ACC, false);
        viewWith(accent);
        StreamTint.Session session = looked();
        session.tick();
        StreamTint.Tinted tinted = (StreamTint.Tinted) screen.getBackground();
        Canvas canvas = mock(Canvas.class);
        // A background wholly above the video's bottom, or below the glow's reach: no glow.
        tinted = sized(tinted, 0, 0, 1080, 100);
        tinted.videoAt = 200;
        tinted.draw(canvas);
        tinted.videoAt = -2000;
        tinted.draw(canvas);
        verify(canvas, never()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any());
        // By day there is none; on the accent there is none.
        session.glowShown = 0;
        tinted.videoAt = 0;
        tinted.draw(canvas);
        verify(canvas, never()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any());
        StreamTint.Entry accentEntry = session.entries.get(Nocturne.ACC);
        StreamTint.Tinted onAccent = sized(new StreamTint.Tinted(plain(Nocturne.ACC), accentEntry, session), 0, 0, 100, 100);
        session.glowShown = 0x80FF0000;
        onAccent.draw(canvas);
        verify(canvas, never()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any());
        // The accent's fill took the stream's hue, its own text (not white, which never lies on it) still reading on it.
        assertArrayEquals(new int[] {Nocturne.ACC_TX}, accentEntry.reading);
        assertArrayEquals(new int[] {StreamTint.WHITE}, session.entries.get(0xFF772CE8).reading);
        assertNotEquals(Nocturne.ACC, current(accent));
        assertTrue(ReadableNames.contrast(Nocturne.ACC_TX, current(accent)) >= 4.5);
        // The glow fades in from nothing, and moves between two colours.
        session.glowShown = 0;
        session.retarget(StreamTint.stream(COLD), 0.3, 0, false);
        session.retarget(StreamTint.stream(WARM), 0.3, 0, false);
        assertTrue(session.glowShown >>> 24 > 0);
    }

    @Test
    public void withTwitchsOwnColoursTheGlowShowsAndClearOnesAreLeftOut() {
        // Twitch's colours by night (Nocturne off): the lines (a 13% white divider, a translucent border) carry no
        // text, and the translucent message box is judged over the screen, so the glow is not held back to nothing.
        colors = TWITCH_NIGHT;
        viewWith(plain(0xFF0E0E10));
        StreamTint.Session session = looked();
        assertEquals(TintColor.LINE, session.entries.get(0x21FFFFFF).role);
        assertEquals(0, session.entries.get(0x21FFFFFF).reading.length);
        assertEquals(0xFF0E0E10, session.screen);
        // Two fills of one colour (the brand button's and the callout's purple): both their texts.
        assertArrayEquals(new int[] {0xFFFFFFFF, 0xFFFFFFFF}, session.entries.get(0xFF9147FF).reading);
        frame[0] = GREEN;
        session.tick();
        assertTrue("glow " + (session.glowTo >>> 24), session.glowTo >>> 24 >= Math.round(0.3 * TintColor.GLOW_OPACITY * 255) - 1);
        session.end();
        // By day the divider is clear: no background of it is wrapped.
        colors = TWITCH_DAY;
        ids().clear();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_NO;
        StreamTint.Session day = new StreamTint.Session(activity, decor);
        assertNull(day.entries.get(0x00000000));
        assertNotNull(day.entries.get(0xF2FFFFFF));
        // A screen without its own colour shows the surfaces that are not opaque over white by day, black by night.
        colors = new HashMap<>(TWITCH_DAY);
        colors.remove("background_body");
        ids().clear();
        assertEquals(StreamTint.WHITE, new StreamTint.Session(activity, decor).screen);
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        assertEquals(0xFF000000, new StreamTint.Session(activity, decor).screen);
    }

    @Test
    public void namesReadOnTheWeakestTheTintCanShow() {
        // Off, a name's background is the chat's own.
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        assertEquals(Nocturne.BG, StreamTint.under(Nocturne.BG));
        // On, the lightest the tint and its glow can make it, at any strength: a green stream's glow at 30% and at
        // 100% leaves a dark name made readable at 4.5 to 1 or more.
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        int under = StreamTint.under(Nocturne.BG);
        assertEquals(TintColor.weakest(Nocturne.BG, 1), under);
        assertEquals(under, StreamTint.under(Nocturne.BG));
        int navy = 0xFF1F3A93;
        int name = ReadableNames.readable(navy, under);
        double[] green = StreamTint.stream(GREEN);
        int[] texts = {Nocturne.TX1, Nocturne.TX2, Nocturne.TX3, Nocturne.ACC};
        for (double strength : new double[] {0.3, 1}) {
            int tinted = TintColor.tint(Nocturne.BG, TintColor.SCREEN, green,
                TintColor.safe(Nocturne.BG, TintColor.SCREEN, green, strength, true, texts, Nocturne.BG), true);
            int glow = TintColor.glow(green);
            double opacity = TintColor.safeGlow(glow, TintColor.glowOpacity(green, strength, true), new int[] {Nocturne.BG}, new int[] {tinted}, texts);
            assertTrue(ReadableNames.contrast(name, TintColor.over(glow, opacity, tinted)) >= 4.5);
        }
        // Without it, the same name falls below on the glow at full strength.
        int plainName = ReadableNames.readable(navy, Nocturne.BG);
        int glowing = TintColor.over(TintColor.glow(green), TintColor.GLOW_OPACITY, Nocturne.BG);
        assertTrue(ReadableNames.contrast(plainName, glowing) < 4.5);
        // A chat of many backgrounds keeps a few.
        for (int i = 0; i < 20; i++) StreamTint.under(0xFF000000 | i);
        assertTrue(StreamTint.UNDER.size() <= 16);
        // A strength that cannot be read stops the feature and leaves the background.
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "x");
        assertEquals(Nocturne.BG, StreamTint.under(Nocturne.BG));
        assertTrue(Guard.failed(Features.INTERFACE_STREAM_TINT));
    }

    @Test
    public void namesTheAppLacksAreLeftOut() {
        doThrow(new Resources.NotFoundException("gone")).when(activity).getColor(anyInt());
        StreamTint.Session session = new StreamTint.Session(activity, decor);
        assertTrue(session.entries.isEmpty());
        assertEquals(0, session.texts.length);
        assertEquals(Nocturne.BG, session.shown(Nocturne.BG));
        ids().clear();
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(0);
        when(activity.getApplicationInfo()).thenReturn(new android.content.pm.ApplicationInfo());
        assertTrue(new StreamTint.Session(activity, decor).entries.isEmpty());
    }

    @Test
    public void theSettingsPreviewShowsTheSlidersStrength() {
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "60");
        int strong = StreamTint.preview(Nocturne.BG, TintColor.SCREEN, true, Nocturne.TX1);
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "30");
        int weak = StreamTint.preview(Nocturne.BG, TintColor.SCREEN, true, Nocturne.TX1);
        assertTrue(Math.hypot(ReadableNames.oklab(strong)[1], ReadableNames.oklab(strong)[2])
            > Math.hypot(ReadableNames.oklab(weak)[1], ReadableNames.oklab(weak)[2]));
        assertEquals(Math.round(0.18 * 255), StreamTint.previewGlow(Nocturne.BG, true, Nocturne.TX1) >>> 24);
        assertEquals(0, StreamTint.previewGlow(Nocturne.DAY_BG, false, Nocturne.DAY_TX1) >>> 24);
    }

    @Test
    public void aFrameIsCopiedOnTheReadingThreadNeverOnTheScreens() {
        Handler reading = mock(Handler.class);
        List<Runnable> queued = new ArrayList<>();
        when(reading.post(any())).thenAnswer(call -> queued.add(call.getArgument(0)));
        StreamTint.reader = reading;
        StreamTint.Session session = looked();
        session.tick();
        // The screen's thread only asks: the copy waits for the reading thread.
        copies.verifyNoInteractions();
        assertTrue(session.reading);
        assertEquals(1, queued.size());
        queued.get(0).run();
        copies.verify(() -> PixelCopy.request(any(Surface.class), eq(bitmap), any(PixelCopy.OnPixelCopyFinishedListener.class), eq(reading)));
        assertFalse(session.reading);
        assertTrue(session.settled);
    }

    @Test
    public void startsWatchingTheAppsScreensOnOneReadingThread() {
        Application app = mock(Application.class);
        StreamTint.start(app);
        verify(app).registerActivityLifecycleCallbacks(any());
        StreamTint.reader = null;
        Handler made = StreamTint.reader();
        assertSame(made, StreamTint.reader());
    }

    @Test
    public void modalSheetsAndOverlaysOverTheVideoNeverTakeTintOrGlowSeam() {
        // QA 1.1.0, Q19-2: player options (stream_settings_container inside bottom_sheet) sit inside video_presenter_container;
        // tinting them painted a hard-edged under-video glow right across the middle of the options screen.
        ViewGroup sheet = mock(ViewGroup.class);
        ColorDrawable sheetBg = plain(Nocturne.BG);
        Drawable[] sheetShown = {sheetBg};
        when(sheet.getId()).thenReturn(SHEET);
        when(sheet.getVisibility()).thenReturn(View.VISIBLE);
        when(sheet.getBackground()).thenAnswer(call -> sheetShown[0]);
        doAnswer(call -> sheetShown[0] = call.getArgument(0)).when(sheet).setBackground(any());
        View sheetChild = mock(View.class);
        ColorDrawable childBg = plain(Nocturne.BG);
        Drawable[] childShown = {childBg};
        when(sheetChild.getId()).thenReturn(SETTINGS);
        when(sheetChild.getVisibility()).thenReturn(View.VISIBLE);
        when(sheetChild.getBackground()).thenAnswer(call -> childShown[0]);
        doAnswer(call -> childShown[0] = call.getArgument(0)).when(sheetChild).setBackground(any());
        when(sheet.getChildCount()).thenReturn(1);
        when(sheet.getChildAt(0)).thenReturn(sheetChild);
        children.add(sheet);

        // A non-overlay view with an unknown id sitting ABOVE the video's bottom (covering the video) must not draw glow.
        View overlay = mock(View.class);
        ColorDrawable overlayBg = plain(Nocturne.BG);
        Drawable[] overlayShown = {overlayBg};
        when(overlay.getId()).thenReturn(999);
        when(overlay.getVisibility()).thenReturn(View.VISIBLE);
        when(overlay.getBackground()).thenAnswer(call -> overlayShown[0]);
        doAnswer(call -> overlayShown[0] = call.getArgument(0)).when(overlay).setBackground(any());
        doAnswer(call -> {
            ((int[]) call.getArgument(0))[1] = 0;
            return null;
        }).when(overlay).getLocationInWindow(any());
        children.add(overlay);

        // The stage itself is behind the video (ancestor of texture): it may draw glow even though its top is 0.
        ColorDrawable stageBg = plain(Nocturne.BG);
        Drawable[] stageShown = {stageBg};
        when(video.getBackground()).thenAnswer(call -> stageShown[0]);
        doAnswer(call -> stageShown[0] = call.getArgument(0)).when(video).setBackground(any());
        when(texture.getParent()).thenReturn(video);

        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "100");
        StreamTint.Session session = looked();
        session.tick();

        // Modal sheet and its descendants stay untouched (not tinted).
        assertSame(sheetBg, sheet.getBackground());
        assertSame(childBg, sheetChild.getBackground());

        // Unknown view covering the video gets no under-video glow (only flat base drawRect, never the 2nd glow drawRect).
        StreamTint.Tinted overlayTinted = (StreamTint.Tinted) overlay.getBackground();
        assertFalse(overlayTinted.glowAllowed);
        Canvas overlayCanvas = mock(Canvas.class);
        sized(overlayTinted, 0, 0, 1080, 2000).draw(overlayCanvas);
        verify(overlayCanvas, times(1)).drawRect(any(Rect.class), any());
        verify(overlayCanvas, never()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any());

        // Ancestor behind the video keeps its glow.
        StreamTint.Tinted stageTinted = (StreamTint.Tinted) video.getBackground();
        assertTrue(stageTinted.glowAllowed);
        Canvas stageCanvas = mock(Canvas.class);
        sized(stageTinted, 0, 0, 1080, 2000).draw(stageCanvas);
        verify(stageCanvas, atLeastOnce()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any());
    }

    @Test
    public void amoledTakesChatBeforeTheFirstFrameAndKeepsItWhenTintStops() {
        when(decor.getChildCount()).thenReturn(1);
        when(decor.getChildAt(0)).thenReturn(video);
        int[] color = {Nocturne.CHAT_VEIL};
        ColorDrawable veil = mock(ColorDrawable.class);
        when(veil.getColor()).thenAnswer(call -> color[0]);
        when(veil.mutate()).thenReturn(veil);
        doAnswer(call -> color[0] = call.getArgument(0)).when(veil).setColor(anyInt());
        View chat = viewWith(veil);
        GradientDrawable body = shape(Nocturne.BG, false);
        viewWith(body);
        StreamTint.Session session = looked();
        assertTrue(chat.getBackground() instanceof StreamTint.Tinted);
        assertNull(session.stream);

        Switches.set(Features.INTERFACE_AMOLED, true);
        Amoled.paint(activity, decor);
        session = looked();
        assertNull(session.stream);
        assertSame(veil, chat.getBackground());
        assertEquals(0xD9000000, veil.getColor());
        assertEquals(0xFF000000, current(body));
        session.tick();
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        Amoled.paint(activity, decor);
        StreamTint.look(activity, decor);
        assertNull(StreamTint.session);
        assertEquals(0xD9000000, veil.getColor());
        assertEquals(0xFF000000, current(body));
        Switches.set(Features.INTERFACE_AMOLED, false);
        Amoled.paint(activity, decor);
        assertEquals(Nocturne.CHAT_VEIL, veil.getColor());
        assertEquals(Nocturne.BG, current(body));

        // Both switches can change while the player is behind settings.
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        looked().tick();
        Switches.set(Features.INTERFACE_STREAM_TINT, false);
        Switches.set(Features.INTERFACE_AMOLED, true);
        Amoled.paint(activity, decor);
        StreamTint.look(activity, decor);
        assertNull(StreamTint.session);
        assertNull(StreamTint.carried);
        assertEquals(0xD9000000, veil.getColor());
        assertEquals(0xFF000000, current(body));
        Switches.set(Features.INTERFACE_AMOLED, false);
        Amoled.paint(activity, decor);
    }

    @Test
    public void withAmoledOnTheScreenBasesAndGlowStayUntintedWhileSurfacesTint() {
        // QA 1.1.0, Q20-2: AMOLED paints Nocturne.BG pure black; screen bases and under-video glow must stay untinted
        // so the chat list does not jump from pure black header to a bright tinted green band.
        Switches.set(Features.INTERFACE_AMOLED, true);
        Switches.choose(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH, "80");
        StreamTint.Session session = looked();
        session.tick();
        assertEquals("screen base is black under AMOLED", 0xFF000000, session.shown(Nocturne.BG));
        assertEquals("chat stays black at its original opacity", 0xD9000000, session.shown(0xD90C0B11));
        assertEquals("under-video glow is suppressed under AMOLED", 0, session.glowShown >>> 24);
        assertNotEquals("surfaces still take the stream tint under AMOLED", Nocturne.S1, session.shown(Nocturne.S1));

        // Toggling AMOLED off live brings back the screen tint and under-video glow.
        Switches.set(Features.INTERFACE_AMOLED, false);
        session = looked();
        assertNotEquals("screen base tints once AMOLED turns off", Nocturne.BG, session.shown(Nocturne.BG));
        assertNotEquals(0xD9000000, session.shown(0xD90C0B11));
        assertTrue("under-video glow returns once AMOLED turns off", (session.glowShown >>> 24) > 0);

        // If AMOLED failed in Guard, StreamTint treats it as off.
        Switches.set(Features.INTERFACE_AMOLED, true);
        Guard.failed(Features.INTERFACE_AMOLED, new IllegalStateException("amoled"));
        assertFalse(StreamTint.amoled());
        Arrays.fill((boolean[]) Fields.read(Guard.class, "FAILED"), false);
    }
}
