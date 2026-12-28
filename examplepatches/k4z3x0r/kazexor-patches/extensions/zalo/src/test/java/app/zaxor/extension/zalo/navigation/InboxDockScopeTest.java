package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** The Messages page's filter dock must not stop the Personal tab from clearing the floating search pill. */
@RunWith(RobolectricTestRunner.class)
public class InboxDockScopeTest {
    @Test
    public void anotherPagesDockDoesNotCount() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout pager = new FrameLayout(context);
        FrameLayout messages = new FrameLayout(context);
        FrameLayout me = new FrameLayout(context);
        FrameLayout content = new FrameLayout(context);
        ScrollView meScroller = new ScrollView(context);
        ScrollView inboxScroller = new ScrollView(context);
        View dock = new View(context);
        dock.setTag("zaxor-inbox-filter-bar");
        messages.addView(inboxScroller);
        messages.addView(dock);
        content.addView(meScroller);
        me.addView(content);
        pager.addView(messages);
        pager.addView(me);

        assertFalse(LiquidGlassNav.hasVisibleInboxDock(meScroller, pager));
        assertTrue(LiquidGlassNav.hasVisibleInboxDock(inboxScroller, pager));
    }
}
