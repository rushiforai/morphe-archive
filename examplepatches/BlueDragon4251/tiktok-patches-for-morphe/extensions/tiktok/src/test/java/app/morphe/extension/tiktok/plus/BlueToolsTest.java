package app.morphe.extension.tiktok.plus;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import app.morphe.extension.tiktok.plus.video.VideoTools;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class BlueToolsTest {
    @Before public void freshToolProcess() {
        // Robolectric replaces the Application between tests but reuses extension statics.
        Context application = RuntimeEnvironment.getApplication();
        app.morphe.extension.shared.Utils.setContext(application);
        ReflectionHelpers.setStaticField(BlueTools.class, "initialized", false);
        ReflectionHelpers.setStaticField(BlueTools.class, "installed", 0);
        ReflectionHelpers.setStaticField(BlueTools.class, "active", 0);
        ReflectionHelpers.setStaticField(BlueTools.class, "prefs", null);
        BlueTools.preferences(application).edit().clear().commit();
        VideoTools.clear(application);
        ToolMenu.detach();
    }

    @Test public void toolsOwnOnlyTheirDialogAndNeverTheNativeHost() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        android.app.Dialog picker = new android.app.Dialog(activity);
        ToolDialog.register(picker);
        assertTrue(ToolDialog.owns(picker.getWindow().getDecorView()));
        assertFalse(ToolDialog.owns(activity.getWindow().getDecorView()));
        android.app.AlertDialog dialog = new ToolDialog(activity).setTitle("Test").show();
        try {
            assertTrue(ToolDialog.owns(dialog.getWindow().getDecorView()));
        } finally {
            dialog.dismiss();
        }
    }

    @Test public void shortcutDoesNotStackMenusBehindTheElementPicker() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        android.app.AlertDialog first = ToolMenu.actions(activity);
        try {
            assertSame(first, ToolMenu.actions(activity));
            assertTrue(ToolDialog.owns(first.getWindow().getDecorView()));
        } finally {
            first.dismiss();
        }
        android.app.AlertDialog reopened = ToolMenu.actions(activity);
        try {
            assertNotSame(first, reopened);
            assertTrue(reopened.isShowing());
        } finally {
            reopened.dismiss();
        }
    }

    static final class OldPanel {
        public Object LJII() { return "old"; }
    }
    static final class CurrentPanel {
        public Object getCurrentAweme() { return "new"; }
        public Object LJII() { throw new AssertionError(); }
    }

    @Test public void gettersResolveTheCorrectActivePostWithoutOpeningAnAccount() {
        assertEquals("new", BlueTools.panelAweme(new CurrentPanel()));
        assertEquals("old", BlueTools.panelAweme(new OldPanel()));
        assertNull(BlueTools.panelAweme(null));
        assertNull(BlueTools.panelAweme(new Object()));
        assertEquals("", BlueTools.account());
        assertEquals("", BlueTools.handle());
    }

    @Test public void toolsKeepIndependentSwitchesAndStoredPreferencesAcrossUpdates() {
        assertArrayEquals(new String[]{"share", "search", "guard", "series", "comments", "editor"}, BlueTools.KEYS);
        assertEquals(BlueTools.KEYS.length, BlueTools.LABELS.length);
        Context c = RuntimeEnvironment.getApplication();
        BlueTools.preferences(c).edit().putBoolean("comments", true).putBoolean("editor", true).apply();
        BlueTools.installEditor();
        BlueTools.boot(c);
        assertTrue(BlueTools.enabled("editor"));
        assertFalse(BlueTools.selected("comments"));
        assertFalse(BlueTools.enabled("comments"));
        BlueTools.installComments();
        BlueTools.refresh();
        assertTrue(BlueTools.enabled("comments"));
        assertTrue(BlueTools.enabled("editor"));
        BlueTools.preferences(c).edit().putBoolean("editor", false).apply();
        BlueTools.refresh();
        assertTrue(BlueTools.enabled("comments"));
        assertFalse(BlueTools.enabled("editor"));
    }

    @Test public void runtimePreferenceCannotActivateAnUnselectedPatch() {
        Context c = RuntimeEnvironment.getApplication();
        BlueTools.installSearch();
        BlueTools.installComments();
        BlueTools.boot(c);
        assertFalse(BlueTools.enabled("comments"));
        assertFalse(BlueTools.enabled("search"));
        BlueTools.preferences(c).edit().putBoolean("series", true).putBoolean("search", true).apply();
        BlueTools.refresh();
        assertTrue(BlueTools.enabled("search"));
        assertFalse(BlueTools.enabled("series"));
        assertFalse(BlueTools.enabled("comments"));
        assertFalse(BlueTools.enabled("unknown"));
        BlueTools.preferences(c).edit().clear().apply();
        BlueTools.refresh();
        assertFalse(BlueTools.enabled("search"));
    }

    private static final class Post {
        final String aid, desc;
        final String uid = "23", uniqueId = "test.author";
        final Object author = this, status = this;
        final int privateStatus = 0;

        Post(int n) {
            aid = Integer.toString(n);
            desc = "Mountain trip part " + n;
        }
    }

    private static void setVideoTools(boolean search, boolean series) {
        Context c = RuntimeEnvironment.getApplication();
        BlueTools.installSearch();
        BlueTools.installSeries();
        BlueTools.boot(c);
        BlueTools.preferences(c).edit().putBoolean("series", series).putBoolean("search", search).apply();
        BlueTools.refresh();
        ShadowLooper.idleMainLooper();
    }

    @Test public void partFinderIndexesFollowingWrappersAndDirectPosts() {
        setVideoTools(false, true);
        VideoTools.onVideo(new Post(1));
        VideoTools.onBatch(Arrays.asList(new Post(2), new Object() { final Post aweme = new Post(3); },
                new Object() { final Post mAweme = new Post(4); },
                new Object() { final Post awemeValue = new Post(5); },
                new Object() { final Post aweme = null; }, null));
        assertEquals(4, VideoTools.relatedParts());
        setVideoTools(false, false);
    }

    @Test public void togglingSearchPreservesLoadedParts() {
        setVideoTools(false, true);
        VideoTools.onVideo(new Post(1));
        VideoTools.onBatch(Arrays.asList(new Post(2), new Post(3)));
        setVideoTools(true, true);
        assertEquals(1, VideoTools.partNumber());
        assertEquals(2, VideoTools.relatedParts());
        setVideoTools(false, true);
        assertEquals(2, VideoTools.relatedParts());
        setVideoTools(false, false);
    }

    @Test public void togglingPartFinderKeepsCaptionRequestsAndReplayAlive() {
        setVideoTools(true, false);
        Post current = new Post(7);
        VideoTools.onVideo(current);
        AtomicInteger session = ReflectionHelpers.getStaticField(VideoTools.class, "SESSION");
        int request = session.get();
        setVideoTools(true, true);
        VideoTools.onVideo(current);
        assertEquals(7, VideoTools.partNumber());
        assertEquals(request, session.get());
        setVideoTools(true, false);
        assertEquals(0, VideoTools.partNumber());
        assertEquals(request, session.get());
        setVideoTools(false, false);
        assertNotEquals(request, session.get());
    }

    @Test public void multipleCallsKeepOneMovableShortcutAndHideRestoresTheRoot() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(a) {
            @Override public boolean hasWindowFocus() { return true; }
        };
        root.layout(0, 0, 1080, a.getResources().getDisplayMetrics().heightPixels);
        BlueTools.preferences(a).edit().putFloat("top", .01f).apply();
        ToolMenu.update(a, root);
        ToolMenu.update(a, root);
        assertEquals(1, root.getChildCount());
        View child = root.getChildAt(0);
        assertEquals("BlueIT tools", child.getContentDescription());
        assertTrue(child.getY() >= Math.round(62 * a.getResources().getDisplayMetrics().density));
        assertEquals(.01f, BlueTools.preferences(a).getFloat("top", 0), 0f);
        assertTrue(child.isClickable());
        BlueTools.preferences(a).edit().putBoolean("hide", true).apply();
        ToolMenu.update(a, root);
        assertEquals(0, root.getChildCount());
    }
}
