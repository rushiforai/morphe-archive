package app.morphe.extension.instagram.patches.feed.rounded;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Outline;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.time.Duration;

import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class ReelCornersTest {
    private static final int VIDEO_ID = 0x7F0A0101;
    private static final int SINGLE_PHOTO_ID = 0x7F0A0102;
    private static final int CAROUSEL_PHOTO_ID = 0x7F0A0103;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SharedPref.setBooleanPref(Settings.ROUNDED_REEL_CORNERS.key, false);
        ReelCorners.resetForTests();
        ReelCorners.idsForTests(VIDEO_ID, SINGLE_PHOTO_ID, CAROUSEL_PHOTO_ID);
    }

    @After
    public void tearDown() {
        SharedPref.setBooleanPref(Settings.ROUNDED_REEL_CORNERS.key, false);
        ReelCorners.resetForTests();
    }

    @Test
    public void shownBoundsFollowLetterboxedAndTranslatedChild() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        FrameLayout frame = new FrameLayout(activity);
        frame.layout(0, 0, 1080, 1920);

        // No children: falls back to whole frame.
        assertEquals(new Rect(0, 0, 1080, 1920), RoundedFrames.shown(frame));

        View video = new View(activity);
        video.layout(0, 420, 1080, 1500);
        frame.addView(video);
        assertEquals(new Rect(0, 420, 1080, 1500), RoundedFrames.shown(frame));

        // Translated upward (comments sheet opening) clamps to frame top.
        video.setTranslationY(-500f);
        assertEquals(new Rect(0, 0, 1080, 1000), RoundedFrames.shown(frame));

        // Hidden child is ignored and falls back to whole frame.
        video.setVisibility(View.INVISIBLE);
        assertEquals(new Rect(0, 0, 1080, 1920), RoundedFrames.shown(frame));
    }

    @Test
    public void roundsVideoAndPhotoFramesAndRestoresWhenDisabled() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout root = new FrameLayout(activity);
        FrameLayout videoFrame = new FrameLayout(activity);
        videoFrame.setId(VIDEO_ID);
        videoFrame.layout(0, 0, 1080, 1920);
        View videoChild = new View(activity);
        videoChild.layout(0, 300, 1080, 1620);
        videoFrame.addView(videoChild);

        View singlePhoto = new View(activity);
        singlePhoto.setId(SINGLE_PHOTO_ID);
        singlePhoto.layout(0, 0, 1080, 1350);

        View carouselPhoto = new View(activity);
        carouselPhoto.setId(CAROUSEL_PHOTO_ID);
        carouselPhoto.layout(0, 0, 1080, 1350);

        ViewOutlineProvider original = ViewOutlineProvider.BACKGROUND;
        videoFrame.setOutlineProvider(original);
        singlePhoto.setOutlineProvider(original);
        carouselPhoto.setOutlineProvider(original);

        root.addView(videoFrame);
        root.addView(singlePhoto);
        root.addView(carouselPhoto);
        activity.setContentView(root);

        Field memberField = ReelCorners.class.getDeclaredField("MEMBER");
        memberField.setAccessible(true);
        RoundedViewWatcher.Member member = (RoundedViewWatcher.Member) memberField.get(null);

        SharedPref.setBooleanPref(Settings.ROUNDED_REEL_CORNERS.key, true);
        member.preDraw(activity, true);

        assertTrue(videoFrame.getClipToOutline());
        assertTrue(singlePhoto.getClipToOutline());
        assertTrue(carouselPhoto.getClipToOutline());

        Outline outline = new Outline();
        videoFrame.getOutlineProvider().getOutline(videoFrame, outline);
        Rect outRect = new Rect();
        assertTrue(outline.getRect(outRect));
        assertEquals(new Rect(0, 300, 1080, 1620), outRect);

        // Turning off restores original outline providers and unclips.
        SharedPref.setBooleanPref(Settings.ROUNDED_REEL_CORNERS.key, false);
        member.preDraw(activity, true);
        assertFalse(videoFrame.getClipToOutline());
        assertFalse(singlePhoto.getClipToOutline());
        assertFalse(carouselPhoto.getClipToOutline());
        assertEquals(original, videoFrame.getOutlineProvider());
    }

    @Test
    public void retriesDiscoveryAfterCooldownExpires() throws Exception {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        controller.visible();

        Field memberField = ReelCorners.class.getDeclaredField("MEMBER");
        memberField.setAccessible(true);
        RoundedViewWatcher.Member member = (RoundedViewWatcher.Member) memberField.get(null);

        SharedPref.setBooleanPref(Settings.ROUNDED_REEL_CORNERS.key, true);

        // Initial empty layout pass starts the cooldown window.
        member.preDraw(activity, true);

        // A Reel appears shortly after, still inside the cooldown window.
        ShadowSystemClock.advanceBy(Duration.ofMillis(100));
        View reel = new View(activity);
        reel.setId(VIDEO_ID);
        reel.layout(0, 0, 1080, 1920);
        root.addView(reel);

        member.preDraw(activity, true);
        assertFalse(reel.getClipToOutline());

        // Advance past the remaining cooldown; the scheduled retry sets retryDue.
        ShadowLooper.shadowMainLooper().idleFor(Duration.ofMillis(250));
        member.preDraw(activity, false);
        assertTrue(reel.getClipToOutline());
    }

    @Test
    public void radiusSettingClampsAndAppliesPerSurface() {
        SharedPref.setStringPref(Settings.ROUNDED_POST_CORNER_RADIUS.key, "24");
        SharedPref.setStringPref(Settings.ROUNDED_STORY_CORNER_RADIUS.key, "8");
        SharedPref.setStringPref(Settings.ROUNDED_REEL_CORNER_RADIUS.key, "99");

        assertEquals(24f, RoundedFrames.radiusDp(Settings.ROUNDED_POST_CORNER_RADIUS), 0.01f);
        assertEquals(8f, RoundedFrames.radiusDp(Settings.ROUNDED_STORY_CORNER_RADIUS), 0.01f);
        assertEquals(48f, RoundedFrames.radiusDp(Settings.ROUNDED_REEL_CORNER_RADIUS), 0.01f);

        SharedPref.setStringPref(Settings.ROUNDED_REEL_CORNER_RADIUS.key, "-5");
        assertEquals(0f, RoundedFrames.radiusDp(Settings.ROUNDED_REEL_CORNER_RADIUS), 0.01f);

        SharedPref.setStringPref(Settings.ROUNDED_REEL_CORNER_RADIUS.key, "invalid");
        assertEquals(16f, RoundedFrames.radiusDp(Settings.ROUNDED_REEL_CORNER_RADIUS), 0.01f);

        SharedPref.setStringPref(Settings.ROUNDED_POST_CORNER_RADIUS.key, "16");
        SharedPref.setStringPref(Settings.ROUNDED_STORY_CORNER_RADIUS.key, "16");
        SharedPref.setStringPref(Settings.ROUNDED_REEL_CORNER_RADIUS.key, "16");
    }
}
