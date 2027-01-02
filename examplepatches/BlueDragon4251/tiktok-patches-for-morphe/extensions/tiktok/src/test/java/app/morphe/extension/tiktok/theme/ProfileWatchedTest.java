package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import app.morphe.extension.shared.Utils;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public final class ProfileWatchedTest {
    private static final class TuxNavBar extends FrameLayout {
        TuxNavBar(Context c) { super(c); }
    }

    private static <T extends View> T add(ViewGroup parent, T view, int id) {
        view.setId(id);
        parent.addView(view);
        view.layout(0, 0, 400, 700);
        return view;
    }

    private static FrameLayout group(ViewGroup parent, int id) {
        return add(parent, new FrameLayout(parent.getContext()), id);
    }

    private static TextView pair(ViewGroup parent, int icon, int title) {
        ImageView symbol = add(parent, new ImageView(parent.getContext()), icon);
        symbol.setImageDrawable(new ColorDrawable(Color.BLACK));
        TextView label = add(parent, new TextView(parent.getContext()), title);
        label.setTextColor(Color.BLACK);
        return label;
    }

    @Test public void visibleProfileThemesBothWatchedControlsAndPlaylistWithoutTouchingThumbnail() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        try {
            FrameLayout pages = new FrameLayout(activity);
            activity.setContentView(pages);
            ViewGroup root = (ViewGroup) activity.getWindow().getDecorView();
            root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 400, 800);
            pages.layout(0, 0, 400, 700);
            FrameLayout profile = group(pages, 0x7f0a64fe);
            group(profile, 0x7f0a0a1a);
            group(profile, 0x7f0a7b2e);
            group(add(profile, new TuxNavBar(activity), 0x7f0a5249), 0x7f0a5268);
            FrameLayout body = group(group(profile, 0x7f0a1ab4), 0x7f0a69fc);
            FrameLayout content = group(body, 0x7f0a6f4e);
            group(content, 0x7f0a6501);
            FrameLayout tab = group(content, 0x7f0a647f);
            FrameLayout grid = group(group(group(tab, 0x7f0a3b29), 0x7f0a1b3c), 0x7f0a2b98);
            FrameLayout list = group(group(grid, 0x7f0a3cd2), 0x7f0a6261);
            FrameLayout chip = group(group(list, View.NO_ID), 0x7f0a5b14);
            TextView playlist = pair(chip, 0x7f0a5b13, 0x7f0a5b15);
            FrameLayout tile = group(grid, 0x7f0a1ab4);
            tile.setBackgroundColor(Color.RED);
            TextView unrelated = pair(tile, 0x7f0a41f2, 0x7f0a41f3);
            FrameLayout mask = group(tile, 0x7f0a41f0);
            mask.setBackgroundColor(Color.WHITE);
            TextView watched = pair(group(mask, View.NO_ID), 0x7f0a41f2, 0x7f0a41f3);
            FrameLayout button = group(profile, 0x7f0a9706);
            FrameLayout pill = group(button, 0x7f0a41f1);
            pill.setBackgroundColor(Color.WHITE);
            TextView sticky = pair(pill, 0x7f0a41f2, 0x7f0a41f3);
            button.setVisibility(View.GONE);

            ProfileContrast.observe(root, false);
            assertSame(profile, ProfileContrast.frontProfile(root));
            assertEquals(ThemeEngine.textColor(activity), playlist.getCurrentTextColor());
            assertNotNull(((ImageView) chip.findViewById(0x7f0a5b13)).getColorFilter());
            assertEquals(0x99000000, ((ColorDrawable) mask.getBackground()).getColor());
            assertEquals(Color.WHITE, watched.getCurrentTextColor());
            assertEquals(Color.RED, ((ColorDrawable) tile.getBackground()).getColor());
            assertEquals(Color.BLACK, unrelated.getCurrentTextColor());

            mask.setVisibility(View.GONE);
            button.setVisibility(View.VISIBLE);
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            assertSame(profile, ProfileContrast.frontProfile(root));
            assertEquals(ThemeEngine.surfaceColor(activity) | 0xff000000, pill.getBackgroundTintList().getDefaultColor());
            assertEquals(ThemeEngine.textColor(activity), sticky.getCurrentTextColor());

            profile.layout(400, 0, 800, 700);
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            assertNull(ProfileContrast.frontProfile(root));
            assertEquals(Color.WHITE, ((ColorDrawable) mask.getBackground()).getColor());
            assertNull(pill.getBackgroundTintList());
            assertEquals(Color.BLACK, watched.getCurrentTextColor());
            assertEquals(Color.BLACK, sticky.getCurrentTextColor());
            assertEquals(Color.BLACK, playlist.getCurrentTextColor());
            assertNull(((ImageView) chip.findViewById(0x7f0a5b13)).getColorFilter());
        } finally {
            ThemeStateStore.saveUserPreset(activity, "default");
            controller.pause().stop().destroy();
        }
    }
}
