package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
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

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class FeedActionSheetTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private FrameLayout window;
    private SparseArray<String> ids;
    private int next = 0x7f0afc00;

    @Before @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        window = new FrameLayout(activity);
        activity.setContentView(window);
        Field names = ThemePanelContrast.class.getDeclaredField("NAMES");
        names.setAccessible(true);
        ids = (SparseArray<String>) names.get(null);
    }

    @After public void tearDown() {
        ThemePanelContrast.restore(window);
        for (int id = 0x7f0afc00; id < next; id++) ids.remove(id);
        controller.pause().stop().destroy();
    }

    private <T extends View> T add(ViewGroup parent, String entry, T view) {
        ids.put(next, entry);
        view.setId(next++);
        parent.addView(view);
        return view;
    }

    private FrameLayout block(ViewGroup parent, String entry) {
        return add(parent, entry, new FrameLayout(activity));
    }

    @Test public void longPressHandlesShapesAndReboundRowsWithoutChangingSpeedControls() {
        FrameLayout body = block(block(window, "kzv"), "q9v");
        FrameLayout actions = block(body, "cmc");
        FrameLayout row = block(actions, "cm6");
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.WHITE);
        shape.setCornerRadius(16);
        row.setBackground(shape);
        TextView title = add(row, "y5s", new TextView(activity));
        title.setTextColor(Color.BLACK);
        ImageView icon = add(row, "y5p", new ImageView(activity));
        Button speed = add(block(row, "k9q"), "speed", new Button(activity));
        speed.setBackgroundTintList(ColorStateList.valueOf(Color.BLUE));
        assertTrue(FeedActionSheet.apply(window, body, actions, null));
        assertSame(shape, row.getBackground());
        assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK, row.getBackgroundTintList().getDefaultColor());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertNotNull(icon.getImageTintList());
        assertEquals(Color.BLUE, speed.getBackgroundTintList().getDefaultColor());

        FrameLayout late = block(actions, "cm6");
        add(late, "y5s", new TextView(activity));
        assertTrue(FeedActionSheet.apply(window, body, actions, null));
        assertTrue(ThemePanelContrast.ownsPlane(late));
        ThemePanelContrast.restore(window);
        assertNull(late.getBackground());
        assertNull(row.getBackgroundTintList());
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertNull(icon.getImageTintList());
    }

    @Test public void friendsNeedsItsShareHeaderAndSiblingListAndKeepsBrandAndRecipientControls() {
        FrameLayout host = block(window, "ggy");
        FrameLayout body = block(block(host, "kzv"), "q9v");
        FrameLayout share = block(body, "ehv");
        TextView title = add(share, "y71", new TextView(activity));
        title.setTextColor(Color.BLACK);
        ImageView brand = add(block(share, "gap"), "gaj", new ImageView(activity));
        FrameLayout carousel = block(block(host, "kyj"), "cmc");
        assertFalse(FeedActionSheet.apply(window, body, carousel, share));
        assertEquals(Color.BLACK, title.getCurrentTextColor());

        FrameLayout list = block(host, "x02");
        list.setBackgroundColor(Color.WHITE);
        FrameLayout repost = block(list, "nsk");
        ImageView repostIcon = add(block(repost, "upvote_entrance_img_container"),
                "upvote_entrance_img", new ImageView(activity));
        repostIcon.setImageTintList(ColorStateList.valueOf(Color.YELLOW));
        TextView label = add(repost, "upvote_entrance_tv", new TextView(activity));
        label.setTextColor(Color.BLACK);
        ImageView arrow = new ImageView(activity);
        repost.addView(arrow);
        repost.layout(0, 0, 366, 56);
        label.layout(64, 18, 338, 38);
        arrow.layout(338, 20, 354, 36);
        FrameLayout row = block(list, "nsj");
        ImageView photo = add(row, "e5a", new ImageView(activity));
        TextView contact = new TextView(activity);
        contact.setId(0x7f0a5240);
        contact.setTextColor(Color.BLACK);
        row.addView(contact);
        Button confirm = new Button(activity);
        confirm.setId(0x7f0a106f);
        confirm.setTextColor(Color.GREEN);
        confirm.setBackgroundTintList(ColorStateList.valueOf(Color.MAGENTA));
        row.addView(confirm);

        assertTrue(FeedActionSheet.apply(window, body, null, share));
        assertTrue(ThemePanelContrast.ownsPlane(list));
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), contact.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), arrow.getImageTintList().getDefaultColor());
        assertEquals(Color.YELLOW, repostIcon.getImageTintList().getDefaultColor());
        assertNull(brand.getImageTintList());
        assertNull(photo.getImageTintList());
        assertEquals(Color.MAGENTA, confirm.getBackgroundTintList().getDefaultColor());
        assertEquals(Color.GREEN, confirm.getCurrentTextColor());
        ThemePanelContrast.restore(window);
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertEquals(Color.BLACK, contact.getCurrentTextColor());
        assertNull(arrow.getImageTintList());
        arrow.layout(338, 0, 394, 56);
        assertTrue(FeedActionSheet.apply(window, body, null, share));
        assertNull(arrow.getImageTintList());
    }
}
