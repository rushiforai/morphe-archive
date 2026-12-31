package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/**
 * Your own Chats background (#326). The picture goes on the frame around the home screen, and while Chats is open the
 * solid colours on the full-screen views between that frame and the list come off, so it shows through.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ChatsBackgroundTest {
    private static final String HOME = "Lapp/hushmessenger/extension/TabSwipeTest$Home;";
    private static final String BAR = "Lapp/hushmessenger/extension/TabSwipeTest$Bar;";
    private static final String TAB = "Lapp/hushmessenger/extension/TabSwipeTest$Tab;";
    private static final String ROUTE = HOME + "->current()" + TAB + "|" + HOME + "->bar:" + BAR + "|"
        + BAR + "->tabs:Ljava/util/List;|" + HOME + "->select(" + TAB + ")V";
    /** Messenger's dark background, the colour the page holder carries. */
    private static final int SURFACE = 0xFF101010;
    private Context app;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        restart();
    }

    @After public void restart() {
        Settings.tabSwiping = null;
        Settings.bottomTabs.clear();
        ChatsBackground.file(RuntimeEnvironment.getApplication()).delete();
    }

    private void picture() throws IOException {
        Bitmap picked = Bitmap.createBitmap(90, 160, Bitmap.Config.ARGB_8888);
        picked.eraseColor(Color.RED);
        try (FileOutputStream out = new FileOutputStream(ChatsBackground.file(app))) {
            assertTrue(picked.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
    }

    /** The home screen as the patched builder hands it over: a solid holder, a header with its own colour, the list's page and a row. */
    private ViewGroup home() {
        FrameLayout root = new FrameLayout(app);
        root.setBackground(new ColorDrawable(SURFACE));
        View header = new View(app);
        header.setBackground(new ColorDrawable(0xFF202020));
        root.addView(header, new FrameLayout.LayoutParams(-1, 150));
        FrameLayout page = new FrameLayout(app);
        page.setBackground(new ColorDrawable(SURFACE));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        View row = new View(app);
        row.setBackground(new ColorDrawable(0xFF303030));
        page.addView(row, new FrameLayout.LayoutParams(-1, 200));
        root.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        return root;
    }

    private static void layOut(View view) {
        view.requestLayout();
        view.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 1080, 1920);
    }

    @Test public void onChatsThePictureShowsThroughAndAnotherTabGetsMessengersBackgroundBack() throws Exception {
        Settings.preferences.edit().putBoolean(ChatsBackground.KEY, true).commit();
        picture();
        TabSwipeTest.Home home = new TabSwipeTest.Home();
        ViewGroup root = home();
        View header = root.getChildAt(0), page = root.getChildAt(1), row = ((ViewGroup) page).getChildAt(0);
        View wrapped = TabSwipe.wrap(root, home, ROUTE);
        assertTrue("The frame goes on for the picture alone, with Swipe between tabs off", wrapped instanceof TabSwipe.SwipeFrame);
        assertTrue(wrapped.getBackground() instanceof ChatsBackground.Backdrop);
        ChatsBackground.Backdrop backdrop = (ChatsBackground.Backdrop) wrapped.getBackground();

        layOut(wrapped);
        assertNull("The full-screen holder's colour comes off", root.getBackground());
        assertNull("So does the page's", page.getBackground());
        assertEquals("The header keeps its own", 0xFF202020, ((ColorDrawable) header.getBackground()).getColor());
        assertEquals("So does a row", 0xFF303030, ((ColorDrawable) row.getBackground()).getColor());
        assertTrue(backdrop.showing);
        assertEquals("Dark mode dims with black, 40% unless another dim was picked", Color.argb(102, 0, 0, 0), backdrop.veil());
        assertTrue(Settings.lastActive(ChatsBackground.KEY) > 0);

        home.open = TabSwipeTest.Tab.MORE;
        layOut(wrapped);
        assertEquals("Another tab gets Messenger's background back", SURFACE, ((ColorDrawable) root.getBackground()).getColor());
        assertEquals(SURFACE, ((ColorDrawable) page.getBackground()).getColor());
        assertFalse(backdrop.showing);

        home.open = TabSwipeTest.Tab.INBOX;
        layOut(wrapped);
        assertNull(root.getBackground());
        for (int i = 0; i < 200 && backdrop.picture == null; i++) {
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertNotNull("The picture is read off the main thread, then drawn", backdrop.picture);
        assertNull(Settings.hookErrors.get(ChatsBackground.KEY));
    }

    /** #445: Message requests opens as a page over Chats in the same holder while the route still says Chats. */
    @Test public void aPageOpenedOverChatsKeepsItsColourSoTheChatListDoesntShowThrough() throws Exception {
        Settings.preferences.edit().putBoolean(ChatsBackground.KEY, true).commit();
        picture();
        TabSwipeTest.Home home = new TabSwipeTest.Home();
        ViewGroup root = home();
        View chats = root.getChildAt(1);
        View wrapped = TabSwipe.wrap(root, home, ROUTE);
        layOut(wrapped);
        assertNull("Chats alone: its page goes see-through", chats.getBackground());

        FrameLayout requests = new FrameLayout(app);
        requests.setBackground(new ColorDrawable(SURFACE));
        View request = new View(app);
        request.setBackground(new ColorDrawable(0xFF303030));
        requests.addView(request, new FrameLayout.LayoutParams(-1, 200));
        root.addView(requests, new FrameLayout.LayoutParams(-1, -1));
        // It slides in from the side, laid out where Chats is.
        requests.setTranslationX(1080);
        layOut(wrapped);
        assertNull("Chats under it stays see-through", chats.getBackground());
        assertNull(root.getBackground());
        assertEquals("The page over Chats keeps Messenger's colour", SURFACE, ((ColorDrawable) requests.getBackground()).getColor());
        assertEquals(0xFF303030, ((ColorDrawable) request.getBackground()).getColor());

        // A colour taken off before the page counted as over Chats goes back once it does.
        ChatsBackground.Keeper keeper = ((TabSwipe.SwipeFrame) wrapped).background;
        keeper.taken.put(requests, requests.getBackground());
        requests.setBackground(null);
        layOut(wrapped);
        assertEquals(SURFACE, ((ColorDrawable) requests.getBackground()).getColor());
        assertFalse(keeper.taken.containsKey(requests));
    }

    @Test public void offPausedOrNoPictureLeaveEveryBackgroundAsMessengerSetIt() throws Exception {
        TabSwipeTest.Home home = new TabSwipeTest.Home();
        ViewGroup root = home();
        assertSame("Off leaves Messenger the hierarchy it built", root, TabSwipe.wrap(root, home, ROUTE));

        Settings.preferences.edit().putBoolean(ChatsBackground.KEY, true).commit();
        View wrapped = TabSwipe.wrap(root, home, ROUTE);
        assertNotSame(root, wrapped);
        layOut(wrapped);
        assertNull("No picture picked yet", wrapped.getBackground());
        assertEquals(SURFACE, ((ColorDrawable) root.getBackground()).getColor());

        picture();
        Settings.preferences.edit().putBoolean("paused", true).commit();
        ViewGroup again = home();
        assertSame("Pause keeps the stock home screen", again, TabSwipe.wrap(again, home, ROUTE));

        // The picture is cropped to the screen's shape from its middle.
        Rect kept = new Rect();
        ChatsBackground.Backdrop.crop(200, 100, 100, 100, kept);
        assertEquals(new Rect(50, 0, 150, 100), kept);
        ChatsBackground.Backdrop.crop(90, 160, 1080, 1920, kept);
        assertEquals(new Rect(0, 0, 90, 160), kept);
    }
}
