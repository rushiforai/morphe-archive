package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class FeedGlassTest {
    private ActivityController<Activity> controller;
    private FeedGlass glass;
    private ThemeNavigation palette;
    private FrameLayout tabs, home, pager, bar;

    @Before public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        FrameLayout host = new FrameLayout(activity);
        host.setId(0x7f0a4c43);
        activity.setContentView(host);
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 800);
        host.layout(0, 0, 350, 500);
        tabs = block(host, 0x7f0a800e);
        home = block(tabs, 0x7f0a2ded);
        FrameLayout wrap = block(block(home, 0x7f0a9b12), 0x7f0a9a2c);
        wrap.layout(0, 0, 350, 440);
        pager = block(wrap, 0x7f0a9b0f);
        bar = block(host, ThemeNavigation.BOTTOM);
        bar.layout(0, 440, 350, 500);
        glass = new FeedGlass();
        palette = new ThemeNavigation();
        palette.surface = 0xff0c202e;
        palette.divider = 0xff234658;
    }

    @After public void tearDown() {
        glass.stop();
        controller.pause().stop().destroy();
    }

    @Test public void liveWithoutNormalPlayerAndFriendsUseGlassOnFirstDraw() {
        block(pager, 0x7f0a9a4f); // LIVE preview without a normal video slot
        assertTrue(glass.update(bar, palette));
        assertSame(home, glass.feedHost());
        home.setVisibility(View.GONE);
        assertFalse(glass.update(bar, palette));
        assertNull(glass.feedHost());

        FrameLayout friends = block(tabs, View.NO_ID);
        FrameLayout wrap = block(friends, 0x7f0a9a26); // reaches behind the tabs
        FrameLayout pages = block(block(wrap, 0x7f0a9b12), 0x7f0a9b0f);
        pages.layout(0, 0, 350, 440);
        video(pages);
        assertTrue(glass.update(bar, palette));
        assertSame(friends, glass.feedHost());
        friends.setVisibility(View.GONE);
        assertFalse(glass.update(bar, palette));
        assertNull(glass.feedHost());
    }

    @Test public void cachedVideoDoesNotTintLivePreviewAfterSwipe() throws Exception {
        View slot = video(pager);
        View previous = (View) slot.getParent();
        View live = block(pager, 0x7f0a9a4f);
        live.layout(0, 440, 350, 880);
        assertTrue(glass.update(bar, palette));
        assertSame(slot, source());
        pager.setClipChildren(false);
        previous.layout(0, -320, 350, 120);
        live.layout(0, 120, 350, 560);
        assertTrue(glass.update(bar, palette));
        assertSame(pager, source());
    }

    @Test public void statusMaskFollowsFeedAndNeverExtendsIntoContent() throws Exception {
        FeedStatusInset inset = new FeedStatusInset();
        Field backing = FeedStatusInset.class.getDeclaredField("backing");
        backing.setAccessible(true);
        Drawable mask = (Drawable) backing.get(inset);
        int[] origin = new int[2];
        home.getLocationInWindow(origin);
        int top = origin[1] + 24;
        int childCount = home.getChildCount();
        inset.update(home, top);
        assertEquals(new Rect(0, 0, home.getWidth(), 24), mask.getBounds());
        assertNotNull(mask.getCallback());
        assertEquals(childCount, home.getChildCount());
        FrameLayout friends = block(tabs, View.NO_ID);
        friends.offsetTopAndBottom(12);
        inset.update(friends, top);
        assertEquals(new Rect(0, 0, friends.getWidth(), 12), mask.getBounds());
        friends.offsetTopAndBottom(12);
        inset.update(friends, top);
        assertNull(mask.getCallback());
        inset.update(home, top);
        inset.update(home, 0);
        assertNull(mask.getCallback());
        inset.update(home, top);
        inset.update(null);
        assertNull(mask.getCallback());
    }

    private View source() throws Exception {
        Field field = FeedGlass.class.getDeclaredField("player");
        field.setAccessible(true);
        return (View) ((WeakReference<?>) field.get(glass)).get();
    }

    private View video(FrameLayout pages) {
        FrameLayout cell = block(pages, 0x7f0a9a4f);
        block(cell, 0x7f0a8843);
        return block(cell, 0x7f0a5c76);
    }

    private FrameLayout block(ViewGroup parent, int id) {
        FrameLayout child = new FrameLayout(parent.getContext());
        child.setId(id);
        parent.addView(child);
        child.layout(0, 0, parent.getWidth(), parent.getHeight());
        return child;
    }
}
