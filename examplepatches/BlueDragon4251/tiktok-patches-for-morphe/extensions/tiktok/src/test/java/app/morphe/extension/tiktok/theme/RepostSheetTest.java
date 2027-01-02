package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.lang.reflect.Field;

import app.morphe.extension.shared.Utils;

import static org.junit.Assert.*;

/** Repost list opened from a feed bubble on TikTok 48.4.2. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class RepostSheetTest {
    private static final int FIRST_ID = 0x7f0afb00;
    private int next = FIRST_ID;
    private SparseArray<String> ids;
    private ActivityController<Activity> controller;
    private Activity activity;
    private View window;
    private FrameLayout header, footer;
    private LinearLayout body, list;
    private TextView title, count;
    private ImageView close;

    @Before @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        Field names = ThemePanelContrast.class.getDeclaredField("NAMES");
        names.setAccessible(true);
        ids = (SparseArray<String>) names.get(null);
        FrameLayout host = new FrameLayout(activity);
        activity.setContentView(host);
        window = activity.getWindow().getDecorView();
        ViewGroup shell = add(host, "yau", new RelativeLayout(activity));
        body = line(add(shell, "yax", new FrameLayout(activity)), "wga");
        header = add(body, "wgb", new FrameLayout(activity));
        LinearLayout labels = line(header, "title_container");
        title = label(labels, "title", new TextView(activity));
        count = label(labels, "zx0", new TextView(activity));
        close = add(header, "gnx", new ImageView(activity));
        list = line(body, "wg5");
        list.setBackgroundColor(Color.WHITE);
        footer = add(body, "ey5", new FrameLayout(activity));
        footer.setBackgroundColor(Color.WHITE);
    }

    @After public void tearDown() {
        ThemePanelContrast.restore(window);
        for (int id = FIRST_ID; id < next; id++) ids.remove(id);
        controller.pause().stop().destroy();
    }

    private <T extends View> T add(ViewGroup parent, String entry, T view) {
        if (entry != null) {
            ids.put(next, entry);
            view.setId(next++);
        }
        parent.addView(view);
        return view;
    }

    private LinearLayout line(ViewGroup parent, String entry) {
        return add(parent, entry, new LinearLayout(activity));
    }

    private TextView label(ViewGroup parent, String entry, TextView view) {
        add(parent, entry, view);
        view.setTextColor(Color.BLACK);
        return view;
    }

    private static int background(View view) {
        ColorStateList tint = view.getBackgroundTintList();
        if (tint != null) return tint.getDefaultColor();
        return ((ColorDrawable) view.getBackground()).getColor();
    }

    @Test public void repaintsRowsAndRepliesAndRestoresNativeColors() {
        LinearLayout row = line(list, null);
        row.setBackgroundColor(Color.WHITE);
        ViewGroup profile = add(row, "web", new RelativeLayout(activity));
        ImageView avatar = add(line(profile, "yw4"), "yvx", new ImageView(activity));
        avatar.setImageTintList(ColorStateList.valueOf(Color.RED));
        LinearLayout author = line(row, "r3t");
        TextView name = label(author, "username", new Button(activity));
        LinearLayout actions = line(author, "r3q");
        TextView time = label(actions, "timestamp", new TextView(activity));
        TextView reply = label(actions, "wci", new Button(activity));
        FrameLayout votes = add(row, "wfm", new FrameLayout(activity));
        add(votes, "undigg_view", new ImageView(activity));
        LinearLayout hint = line(list, "wg8");
        ImageView smallAvatar = add(hint, "wg6", new ImageView(activity));
        TextView replyHint = label(hint, "wg7", new TextView(activity));
        LinearLayout composer = line(footer, "j1q");
        add(composer, "j1p", new ImageView(activity));
        TextView identity = label(line(composer, "j1t"), "j1s", new Button(activity));
        TextView primary = label(composer, "j1v", new Button(activity));
        primary.setBackgroundTintList(ColorStateList.valueOf(Color.CYAN));

        assertTrue(ThemePanelContrast.repostSheet(window, body));
        int foreground = ThemeEngine.textColor(activity);
        int muted = ThemeEngine.secondaryTextColor(activity);
        assertEquals(foreground, title.getCurrentTextColor());
        assertEquals(foreground, name.getCurrentTextColor());
        assertNotNull(close.getImageTintList());
        assertEquals(foreground, reply.getCurrentTextColor());
        for (TextView view : new TextView[]{count, time, replyHint, identity}) {
            assertEquals(ThemePanelContrast.name(view), muted, view.getCurrentTextColor());
        }
        for (View view : new View[]{list, row, footer}) {
            assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK, background(view));
        }
        assertEquals(Color.RED, avatar.getImageTintList().getDefaultColor());
        assertNull(smallAvatar.getImageTintList());
        assertEquals(Color.CYAN, primary.getBackgroundTintList().getDefaultColor());
        assertEquals(Color.BLACK, primary.getCurrentTextColor());

        // A native rebind can reset the name without recreating the sheet.
        name.setTextColor(Color.DKGRAY);
        ThemePanelContrast.repostLayout(window);
        assertEquals(foreground, name.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemePanelContrast.restore(window);
        assertEquals(Color.DKGRAY, name.getCurrentTextColor());
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertEquals(Color.BLACK, replyHint.getCurrentTextColor());
        assertEquals(Color.WHITE, background(row));
        assertEquals(Color.WHITE, background(footer));
        assertNull(close.getImageTintList());
    }

    @Test public void rejectsSheetsWithoutTheMatchingHeaderAndList() {
        body.removeView(list);
        assertFalse(ThemePanelContrast.repostSheet(window, body));
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertNull(close.getImageTintList());
        body.addView(list, 1);
        body.removeView(header);
        assertFalse(ThemePanelContrast.repostSheet(window, body));
        assertEquals(Color.WHITE, background(list));
        assertEquals(Color.WHITE, background(footer));
    }
}
