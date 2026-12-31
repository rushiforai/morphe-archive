package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.media.AudioManager;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.dynamic.loading.ClassLoadingStrategy;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** Rewind and fast forward by the chosen seconds, and the stream screen's side drags for brightness and volume. */
public class GesturesTest {
    /** A view of the class Twitch's stream screen has (made here, as the tests have no Twitch). */
    private static final Class<? extends FrameLayout> THEATRE = new ByteBuddy().subclass(FrameLayout.class).name(Gestures.THEATRE)
            .make().load(GesturesTest.class.getClassLoader(), ClassLoadingStrategy.Default.WRAPPER).getLoaded();
    private static final int WIDTH = 900, HEIGHT = 500, LEFT = 100, MIDDLE = 450, RIGHT = 800;

    private PlayerFixture fixture;
    private MockedStatic<ViewConfiguration> slop;
    private MockedStatic<android.provider.Settings.System> system;
    private MockedConstruction<TextView> notes;
    private final Map<View, ViewParent> parents = new HashMap<>();
    private final List<Runnable> later = new ArrayList<>();
    private final Configuration configuration = new Configuration();
    private final WindowManager.LayoutParams attributes = new WindowManager.LayoutParams();
    private final Activity activity = mock(Activity.class);
    private final Window window = mock(Window.class);
    private final AudioManager audio = mock(AudioManager.class);
    private final FrameLayout root = window();
    private final FrameLayout container = mock(FrameLayout.class);
    private final View player = mock(View.class);
    private ViewGroup screen;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        Fields.noDrag();
        Switches.choose(Features.CHOICE_PLAYBACK_GESTURES_BACK, "5");
        Switches.choose(Features.CHOICE_PLAYBACK_GESTURES_FORWARD, "15");
        Switches.tick(Features.CHECK_PLAYBACK_GESTURES_SWIPE, true);
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        attributes.screenBrightness = -1f;
        when(activity.getWindow()).thenReturn(window);
        when(window.getAttributes()).thenReturn(attributes);
        when(activity.getSystemService(Context.AUDIO_SERVICE)).thenReturn(audio);
        when(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).thenReturn(5);
        when(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).thenReturn(10);
        screen = screen(activity, root);
        when(player.getParent()).thenReturn(container);
        when(container.getParent()).thenReturn(screen);
        playerLarge(WIDTH);
        Fields.playerOnScreen(new Object(), player);
        ViewConfiguration touch = mock(ViewConfiguration.class);
        when(touch.getScaledTouchSlop()).thenReturn(10);
        slop = mockStatic(ViewConfiguration.class);
        slop.when(() -> ViewConfiguration.get(any())).thenReturn(touch);
        system = mockStatic(android.provider.Settings.System.class);
        system.when(() -> android.provider.Settings.System.getInt(any(), anyString(), anyInt())).thenReturn(102);
        notes = mockConstruction(TextView.class, (note, made) -> {
            when(note.getParent()).thenAnswer(call -> parents.get(note));
            when(note.postDelayed(any(Runnable.class), anyLong())).thenAnswer(call -> later.add(call.getArgument(0)));
        });
    }

    @After
    public void stop() {
        notes.close();
        system.close();
        slop.close();
        Fields.noDrag();
        fixture.close();
    }

    /** A window's root that keeps track of the notes added to it. */
    private FrameLayout window() {
        FrameLayout window = mock(FrameLayout.class);
        doAnswer(call -> parents.put(call.getArgument(0), window)).when(window).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        doAnswer(call -> parents.remove(call.getArgument(0))).when(window).removeView(any(View.class));
        return window;
    }

    /** The stream screen in [context], in the window [root]. */
    private ViewGroup screen(Context context, FrameLayout root) {
        ViewGroup screen = mock(THEATRE);
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(screen.getResources()).thenReturn(resources);
        when(screen.getContext()).thenReturn(context);
        when(screen.getWidth()).thenReturn(WIDTH);
        when(screen.getHeight()).thenReturn(HEIGHT);
        when(screen.getRootView()).thenReturn(root);
        return screen;
    }

    private static MotionEvent event(int action, float x, float y) {
        MotionEvent event = mock(MotionEvent.class);
        when(event.getActionMasked()).thenReturn(action);
        when(event.getX()).thenReturn(x);
        when(event.getY()).thenReturn(y);
        return event;
    }

    /** A finger down at [x] and a clear drag up from there: whether ViolaTV took it. */
    private boolean drag(float x) {
        assertFalse("a finger down stays Twitch's", Gestures.intercept(screen, event(MotionEvent.ACTION_DOWN, x, 300)));
        return Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, x + 5, 250));
    }

    private TextView note() {
        assertEquals(1, notes.constructed().size());
        return notes.constructed().get(0);
    }

    @Test
    public void anOpenPlayerMenuOwnsTheMoveEvenOnTheBrightnessSide() {
        MotionEvent move = event(MotionEvent.ACTION_MOVE, LEFT, 130);
        try (MockedStatic<PlayerHold> hold = mockStatic(PlayerHold.class)) {
            assertFalse(Gestures.intercept(screen, event(MotionEvent.ACTION_DOWN, LEFT, 300)));
            hold.when(() -> PlayerHold.follow(screen, move)).thenReturn(true);
            assertTrue(Gestures.intercept(screen, move));
            assertEquals(Gestures.NONE, Fields.read(Gestures.class, "side"));
            assertEquals(false, Fields.read(Gestures.class, "claimed"));
        }
    }

    @Test
    public void theStreamScreenIsTwitchsClass() {
        assertEquals(Gestures.THEATRE, screen.getClass().getName());
    }

    @Test
    public void rewindAndFastForwardJumpByTheChosenSeconds() {
        assertEquals(-5, (int) Gestures.step(-10));
        assertEquals(15, (int) Gestures.step(30));
    }

    @Test
    public void offTwitchsTenAndThirtyStay() {
        Switches.set(Features.PLAYBACK_GESTURES, false);
        assertEquals(-10, (int) Gestures.step(-10));
        assertEquals(30, (int) Gestures.step(30));
    }

    @Test
    public void aChoiceThatIsNoNumberJumpsTwitchsSeconds() {
        Switches.choose(Features.CHOICE_PLAYBACK_GESTURES_BACK, "x");
        Switches.choose(Features.CHOICE_PLAYBACK_GESTURES_FORWARD, null);
        assertEquals(-10, (int) Gestures.step(-1));
        assertEquals(30, (int) Gestures.step(1));
    }

    @Test
    public void aChoiceThatCantBeReadKeepsTwitchsJumpAndTurnsGesturesOff() {
        PlayerFixture.write(Settings.class, "chosen", new String[0]);
        assertEquals(-10, (int) Gestures.step(-10));
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
    }

    @Test
    public void theNotificationsRewindAndFastForwardJumpTheSame() {
        Object media = new Object(), origin = new Object();
        try (MockedStatic<Gestures> gestures = mockStatic(Gestures.class, CALLS_REAL_METHODS)) {
            Gestures.media(media, -10_000, origin);
            gestures.verify(() -> Gestures.seekBy(media, -5_000, origin));
            Gestures.media(media, 30_000, origin);
            gestures.verify(() -> Gestures.seekBy(media, 15_000, origin));
            Switches.set(Features.PLAYBACK_GESTURES, false);
            Gestures.media(media, 30_000, origin);
            gestures.verify(() -> Gestures.seekBy(media, 30_000, origin));
        }
    }

    @Test
    public void aFailingJumpStillSeeksTwitchsAmountAndTurnsGesturesOff() {
        Object media = new Object();
        try (MockedStatic<Gestures> gestures = mockStatic(Gestures.class, CALLS_REAL_METHODS)) {
            gestures.when(() -> Gestures.step(anyInt())).thenThrow(new IllegalStateException("choice"));
            Gestures.media(media, -10_000, null);
            gestures.verify(() -> Gestures.seekBy(media, -10_000, null));
        }
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
    }

    @Test
    public void unpatchedTheSeekDoesNothing() {
        Gestures.seekBy(new Object(), 1000, null);
    }

    @Test
    public void aDragUpOnTheLeftRaisesTheAppsBrightnessFromTheSystems() {
        assertTrue(drag(LEFT));
        assertTrue("a drag ViolaTV took stays its", Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, LEFT, 240)));
        // From the system's 102 of 255 (0.4), up a tenth of the screen.
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
        assertEquals(0.5f, attributes.screenBrightness, 0.001f);
        verify(window).setAttributes(attributes);
        verify(note()).setText("Brightness 50%");
        verify(root).addView(eq(note()), any(ViewGroup.LayoutParams.class));
        // Leaving the stream gives the app the phone's brightness back (QA 1.1.0, R1-19), once.
        Gestures.tick(null);
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, attributes.screenBrightness, 0.001f);
        verify(window, times(2)).setAttributes(attributes);
        Gestures.tick(null);
        verify(window, times(2)).setAttributes(attributes);
        // A window that can't give its attributes back stops the feature, not the app.
        assertTrue(drag(LEFT));
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200));
        when(window.getAttributes()).thenThrow(new IllegalStateException("gone"));
        Gestures.tick(null);
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
    }

    /** The player on screen: attached and shown, in [activity], [width] wide in a window 900 wide. */
    private void playerLarge(int width) {
        Resources resources = mock(Resources.class);
        when(resources.getConfiguration()).thenReturn(configuration);
        when(player.getResources()).thenReturn(resources);
        when(player.getContext()).thenReturn(activity);
        when(player.isAttachedToWindow()).thenReturn(true);
        when(player.isShown()).thenReturn(true);
        when(player.getWindowVisibility()).thenReturn(View.VISIBLE);
        when(player.getWidth()).thenReturn(width);
        View decor = mock(View.class);
        when(decor.getWidth()).thenReturn(WIDTH);
        when(window.getDecorView()).thenReturn(decor);
    }

    /** The player on screen as the tick sees it, [width] wide, with this feature alone in the app. */
    private void playerShown(int width) {
        playerLarge(width);
        // Only this feature and the player's hooks in, so the tick runs this feature alone.
        PlayerFixture.write(PlayerEvents.class, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.2.0\",\"applied\":{\"core.player_hooks\":[],\"playback.gestures\":[]},\"skipped\":{}}"));
    }

    /** A drag up on the left, which sets the brightness to 0.5. */
    private void brighten() {
        attributes.screenBrightness = -1f;
        assertTrue(drag(LEFT));
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200));
        Gestures.touch(screen, event(MotionEvent.ACTION_UP, LEFT, 200));
        assertEquals(0.5f, attributes.screenBrightness, 0.001f);
    }

    private boolean givenBack() {
        return attributes.screenBrightness == WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    }

    @Test
    public void aLookAtThePlayerThatFailsStopsTheFeatureAndStillGivesTheBrightnessBack() {
        playerShown(WIDTH);
        brighten();
        when(player.getResources()).thenThrow(new IllegalStateException("gone"));
        OnScreen.tick();
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
        assertTrue(givenBack());
    }

    @Test
    public void theBrightnessStaysWhileTheStreamIsWatchedInLandscapeAndGoesBackOnAnyWayOut() {
        // The brightness went back only when the player left the window: the mini player, picture in picture,
        // portrait, the switch off, another stream straight away and a failure kept it (QA 1.1.0, Q6-V3).
        playerShown(WIDTH);
        brighten();
        for (int i = 0; i < 3; i++) OnScreen.tick();
        assertFalse("watching on, it stays", givenBack());
        Runnable[] waysOut = {
            () -> when(player.getWidth()).thenReturn(WIDTH / 3),                                 // the mini player
            () -> when(activity.isInPictureInPictureMode()).thenReturn(true),                     // picture in picture
            () -> configuration.orientation = Configuration.ORIENTATION_PORTRAIT,                 // upright again
            () -> Switches.set(Features.PLAYBACK_GESTURES, false),                                // the switch off
            () -> Switches.tick(Features.CHECK_PLAYBACK_GESTURES_SWIPE, false),                   // the swipe unticked
            () -> Switches.pause(true),                                                           // ViolaTV paused
            () -> {                                                                               // another stream at once
                View other = mock(View.class);
                when(other.isAttachedToWindow()).thenReturn(true);
                Fields.playerOnScreen(new Object(), other);
            },
            () -> Guard.failed(Features.PLAYBACK_GESTURES, new IllegalStateException("touch")), // a failure
            () -> when(player.isAttachedToWindow()).thenReturn(false),                            // the stream left
            // The screen off or locked, another app, or another screen over Twitch's: its window can't be seen (Q6-W4).
            () -> when(player.getWindowVisibility()).thenReturn(View.GONE),
            () -> when(player.isShown()).thenReturn(false),                                       // Twitch hid the player
        };
        for (int way = 0; way < waysOut.length; way++) {
            waysOut[way].run();
            OnScreen.tick();
            assertTrue("way out " + way, givenBack());
            org.mockito.Mockito.clearInvocations(window);
            OnScreen.tick();
            verify(window, never()).setAttributes(any());
            // Back as it was for the next way out.
            when(player.getWidth()).thenReturn(WIDTH);
            when(player.isAttachedToWindow()).thenReturn(true);
            when(player.getWindowVisibility()).thenReturn(View.VISIBLE);
            when(player.isShown()).thenReturn(true);
            when(activity.isInPictureInPictureMode()).thenReturn(false);
            configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
            Switches.set(Features.PLAYBACK_GESTURES, true);
            Switches.tick(Features.CHECK_PLAYBACK_GESTURES_SWIPE, true);
            Switches.pause(false);
            Fields.playerOnScreen(new Object(), player);
            Switches.unfail(Features.PLAYBACK_GESTURES);
            if (way + 1 < waysOut.length) brighten();
        }
    }

    @Test
    public void theAppsOwnBrightnessIsWhereTheDragStartsAndTheLevelStaysInRange() {
        attributes.screenBrightness = 0.8f;
        assertTrue(drag(LEFT));
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 250 + HEIGHT / 2f));
        assertEquals(0.3f, attributes.screenBrightness, 0.001f);
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, -5000));
        assertEquals(1f, attributes.screenBrightness, 0.001f);
        verify(note()).setText("Brightness 100%");
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 5000));
        assertEquals("never quite dark", 0.01f, attributes.screenBrightness, 0.0001f);
        verify(note()).setText("Brightness 1%");
    }

    @Test
    public void aDragOnTheRightSetsTheMediaVolume() {
        assertTrue(drag(RIGHT));
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, RIGHT, 150)));
        verify(audio).setStreamVolume(AudioManager.STREAM_MUSIC, 7, 0);
        verify(note()).setText("Volume 7 / 10");
        verify(window, never()).setAttributes(any());
    }

    @Test
    public void liftingTheFingerEndsTheDragAndTakesTheNoteAwaySoon() {
        assertTrue(drag(RIGHT));
        Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, RIGHT, 200));
        TextView note = note();
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_UP, RIGHT, 200)));
        verify(note).postDelayed(any(Runnable.class), eq(Gestures.NOTE_MILLIS));
        assertFalse("after the drag, touches are Twitch's", Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, RIGHT, 100)));
        assertFalse(Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, RIGHT, 100)));
        assertEquals(1, later.size());
        later.get(0).run();
        verify(root).removeView(note);
    }

    @Test
    public void aCancelledDragEndsToo() {
        assertTrue(drag(LEFT));
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_CANCEL, LEFT, 250)));
        assertFalse(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 100)));
        assertTrue("no note was shown, none to take away", later.isEmpty());
    }

    @Test
    public void otherTouchesDuringADragAreKeptFromTwitch() {
        assertTrue(drag(LEFT));
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_POINTER_DOWN, LEFT, 100)));
        verify(window, never()).setAttributes(any());
    }

    @Test
    public void dragsInTheMiddleSidewaysOrShortStayTwitchs() {
        assertFalse(drag(MIDDLE));
        Gestures.intercept(screen, event(MotionEvent.ACTION_DOWN, LEFT, 300));
        assertFalse("sideways", Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, LEFT + 60, 330)));
        assertFalse("short", Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, LEFT, 305)));
        assertFalse(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 100)));
    }

    @Test
    public void aLiftedFingerStartsNoDrag() {
        Gestures.intercept(screen, event(MotionEvent.ACTION_DOWN, LEFT, 300));
        assertFalse(Gestures.intercept(screen, event(MotionEvent.ACTION_UP, LEFT, 300)));
        assertFalse(Gestures.intercept(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
    }

    @Test
    public void uprightOrWithoutThePlayerOnThisScreenDragsStayTwitchs() {
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        assertFalse(drag(LEFT));
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        when(container.getParent()).thenReturn(null);
        assertFalse("the player is on another screen", drag(LEFT));
        Fields.noPlayer();
        assertFalse("no player", drag(LEFT));
    }

    @Test
    public void theMiniPlayerOrPictureInPictureLeavesDragsToTwitch() {
        // Browsing Twitch in landscape with the stream in the mini player, a drag on a side third set the volume or the
        // brightness (QA 1.1.0, Q6-W4).
        when(player.getWidth()).thenReturn(WIDTH / 3);
        assertFalse("the mini player", drag(LEFT));
        when(player.getWidth()).thenReturn(WIDTH);
        when(activity.isInPictureInPictureMode()).thenReturn(true);
        assertFalse("picture in picture", drag(LEFT));
        when(activity.isInPictureInPictureMode()).thenReturn(false);
        when(player.isShown()).thenReturn(false);
        assertFalse("the player hidden", drag(LEFT));
        when(player.isShown()).thenReturn(true);
        assertTrue(drag(LEFT));
    }

    @Test
    public void offSwipesOffOrAnotherScreenDragsStayTwitchs() {
        Switches.tick(Features.CHECK_PLAYBACK_GESTURES_SWIPE, false);
        assertFalse(drag(LEFT));
        Switches.tick(Features.CHECK_PLAYBACK_GESTURES_SWIPE, true);
        Switches.set(Features.PLAYBACK_GESTURES, false);
        assertFalse(drag(LEFT));
        Switches.set(Features.PLAYBACK_GESTURES, true);
        FrameLayout other = mock(FrameLayout.class);
        assertFalse(Gestures.intercept(other, event(MotionEvent.ACTION_DOWN, LEFT, 300)));
        assertFalse(Gestures.intercept(other, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
    }

    @Test
    public void withoutAnActivityTheBrightnessIsLeftAlone() {
        Context plain = mock(Context.class);
        when(plain.getContentResolver()).thenReturn(mock(ContentResolver.class));
        screen = screen(plain, root);
        when(container.getParent()).thenReturn(screen);
        assertTrue(drag(LEFT));
        assertTrue(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
        assertTrue("no note", notes.constructed().isEmpty());
    }

    @Test
    public void aDragThatFailsGoesBackToTwitchAndTurnsGesturesOff() {
        assertTrue(drag(LEFT));
        when(screen.getHeight()).thenThrow(new IllegalStateException("gone"));
        assertFalse(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
        assertFalse(Gestures.touch(screen, event(MotionEvent.ACTION_MOVE, LEFT, 200)));
        assertFalse("off after the failure", drag(LEFT));
    }

    @Test
    public void aTouchOnSomethingElseFailsQuietlyToTwitch() {
        assertFalse(Gestures.intercept("not a view", event(MotionEvent.ACTION_DOWN, LEFT, 300)));
        assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
    }

    @Test
    public void theNoteIsReusedOnTheSameWindowAndMovesToANewOne() {
        Gestures.hideNote();
        assertTrue("no note, nothing to take away", later.isEmpty());
        Gestures.showNote(screen, "a");
        Gestures.showNote(screen, "b");
        TextView first = note();
        verify(first).setText("b");
        verify(first).setPadding(28, 16, 28, 16);
        FrameLayout other = window();
        Gestures.showNote(screen(activity, other), "c");
        verify(root).removeView(first);
        assertEquals(2, notes.constructed().size());
        verify(notes.constructed().get(1)).setText("c");
        verify(other).addView(eq(notes.constructed().get(1)), any(ViewGroup.LayoutParams.class));
    }

    @Test
    public void theNoteIsNotHeldPastItsScreen() {
        Gestures.showNote(screen, "a");
        // The screen closes (back pressed) before the note goes: nothing static keeps it, nor the screen it was made in.
        Object held = io.github.sabopura.violatv.Fields.read(Gestures.class, "note");
        assertTrue(held instanceof java.lang.ref.WeakReference);
        assertEquals(note(), ((java.lang.ref.WeakReference<?>) held).get());
        ((java.lang.ref.WeakReference<?>) held).clear();
        Gestures.hideNote();
        Gestures.showNote(screen, "b");
        assertEquals(2, notes.constructed().size());
    }

    @Test
    public void aNoteTakenOffElsewhereIsMadeAgain() {
        Gestures.showNote(screen, "a");
        parents.clear();
        Gestures.showNote(screen, "b");
        assertEquals(2, notes.constructed().size());
        verify(root, never()).removeView(any(View.class));
    }

    @Test
    public void dragsOnTheChatColumnBesideThePlayerAreLeftToTwitch() {
        // QA 1.1.0, Q20-1: landscape column chat sits right of the 600px player inside the 900px theatre container.
        playerLarge(600);
        assertFalse("chat column scroll must stay Twitch's", drag(750));
        assertTrue("right third of the player itself still adjusts volume", drag(500));
        assertTrue("left third of the player itself still adjusts brightness", drag(100));
        // Player shifted right (e.g. RTL chat on the left): touches left of the player are ignored too.
        doAnswer(call -> {
            ((int[]) call.getArgument(0))[0] = 300;
            return null;
        }).when(player).getLocationInWindow(any(int[].class));
        assertFalse("left of an offset player stays Twitch's", drag(150));
        assertTrue("left third of an offset player adjusts brightness", drag(400));
    }
}
