package app.morphe.extension.instagram.patches.feed.rounded;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class RoundedCornersWatcherTest {

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SharedPref.setBooleanPref(Settings.ROUNDED_POST_CORNERS.key, false);
        SharedPref.setBooleanPref(Settings.ROUNDED_STORY_CORNERS.key, false);
        SharedPref.setBooleanPref(Settings.CAROUSEL_PEEK.key, false);
    }

    @After
    public void tearDown() {
        StoryCorners.resetForTests();
        SharedPref.setBooleanPref(Settings.ROUNDED_POST_CORNERS.key, Settings.ROUNDED_POST_CORNERS.defaultValue);
        SharedPref.setBooleanPref(Settings.ROUNDED_STORY_CORNERS.key, Settings.ROUNDED_STORY_CORNERS.defaultValue);
        SharedPref.setBooleanPref(Settings.CAROUSEL_PEEK.key, Settings.CAROUSEL_PEEK.defaultValue);
    }

    @Test
    public void postBindingDoesNotAttachStoryOrCarouselWatchersWhenDisabled() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        View frame = new View(activity);
        root.addView(frame, new ViewGroup.LayoutParams(200, 200));
        activity.setContentView(root);
        controller.visible();

        RoundedCorners.made(frame);

        assertFalse(RoundedViewWatcher.joined(activity, storyMember()));
        assertFalse(RoundedViewWatcher.joined(activity, carouselMember()));
    }

    @Test
    public void storyAndCarouselWatchersLeaveWhenTurnedOff() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        View frame = new View(activity);
        root.addView(frame, new ViewGroup.LayoutParams(200, 200));
        activity.setContentView(root);
        controller.visible();

        SharedPref.setBooleanPref(Settings.ROUNDED_STORY_CORNERS.key, true);
        SharedPref.setBooleanPref(Settings.CAROUSEL_PEEK.key, true);
        RoundedCorners.made(frame);

        assertTrue(RoundedViewWatcher.joined(activity, storyMember()));
        assertTrue(RoundedViewWatcher.joined(activity, carouselMember()));

        SharedPref.setBooleanPref(Settings.ROUNDED_STORY_CORNERS.key, false);
        SharedPref.setBooleanPref(Settings.CAROUSEL_PEEK.key, false);

        assertFalse(storyMember().preDraw(activity, false));
        assertFalse(carouselMember().preDraw(activity, false));
        assertFalse(RoundedViewWatcher.joined(activity, storyMember()));
        assertFalse(RoundedViewWatcher.joined(activity, carouselMember()));
    }

    @Test
    public void carouselPreDrawWithoutLayoutDoesNotDropFrame() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        controller.visible();

        SharedPref.setBooleanPref(Settings.CAROUSEL_PEEK.key, true);
        assertFalse(carouselMember().preDraw(activity, false));
    }

    @Test
    public void watcherDoesNotDropDrawFramesWhenMemberUpdates() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        controller.visible();

        final int[] calls = {0};
        RoundedViewWatcher.Member alwaysChanged = new RoundedViewWatcher.Member() {
            @Override public boolean active() { return true; }
            @Override public boolean preDraw(Activity owner, boolean laidOut) {
                calls[0]++;
                return true;
            }
        };
        RoundedViewWatcher.join(activity, alwaysChanged);
        // ViewTreeObserver.dispatchOnPreDraw() returns cancelDraw (false == proceed with frame).
        assertFalse(activity.getWindow().getDecorView().getViewTreeObserver().dispatchOnPreDraw());
        assertTrue(calls[0] > 0);
        RoundedViewWatcher.leave(activity, alwaysChanged);
    }

    @Test
    public void storyFramesRoundImmediatelyAfterEmptyLayoutAndWhenGone() {
        final int storyFrameId = 0x7F0A0201;
        StoryCorners.resetForTests();
        StoryCorners.idForTests(storyFrameId);

        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        controller.visible();

        SharedPref.setBooleanPref(Settings.ROUNDED_STORY_CORNERS.key, true);

        // Initial empty layout pass (e.g. feed tap transition before story mounts).
        storyMember().preDraw(activity, true);

        // Story mounts shortly afterward as GONE before its first visible frame.
        ShadowSystemClock.advanceBy(Duration.ofMillis(50));
        FrameLayout storyWrapper = new FrameLayout(activity);
        storyWrapper.setVisibility(View.GONE);
        View storyFrame = new View(activity);
        storyFrame.setId(storyFrameId);
        storyFrame.layout(0, 0, 1080, 1920);
        storyWrapper.addView(storyFrame);
        root.addView(storyWrapper);

        storyMember().preDraw(activity, true);
        assertTrue(storyFrame.getClipToOutline());
    }

    private static RoundedViewWatcher.Member storyMember() {
        try {
            java.lang.reflect.Field field = StoryCorners.class.getDeclaredField("MEMBER");
            field.setAccessible(true);
            return (RoundedViewWatcher.Member) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static RoundedViewWatcher.Member carouselMember() {
        try {
            java.lang.reflect.Field field = CarouselPeek.class.getDeclaredField("MEMBER");
            field.setAccessible(true);
            return (RoundedViewWatcher.Member) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
