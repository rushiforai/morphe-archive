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
public final class ProfileDetailTest {
    private static final class TuxNavBar extends FrameLayout {
        TuxNavBar(Context c) { super(c); }
    }

    private static final class TuxTextView extends TextView {
        TuxTextView(Context c) { super(c); setTextColor(Color.BLACK); }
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

    @Test public void visibleDeepProfileDoesNotRequireRetainedPlayerOrSeekBar() {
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
            for (int i = 0; i < 26; i++) pages = group(pages, View.NO_ID);
            FrameLayout profile = group(pages, 0x7f0a64fe);
            FrameLayout shell = group(profile, View.NO_ID);
            group(shell, 0x7f0a0a1a);
            FrameLayout status = group(shell, 0x7f0a7b2e);
            status.setBackgroundColor(Color.WHITE);
            TuxNavBar bar = add(shell, new TuxNavBar(activity), 0x7f0a5249);
            bar.setBackgroundColor(Color.WHITE);
            group(bar, 0x7f0a5268);
            FrameLayout body = group(group(shell, 0x7f0a1ab4), 0x7f0a69fc);
            FrameLayout content = group(body, 0x7f0a6f4e);
            FrameLayout identity = group(content, 0x7f0a6501);
            FrameLayout row = group(group(group(identity, View.NO_ID), View.NO_ID), View.NO_ID);
            TuxTextView name = add(group(row, 0x7f0a6553), new TuxTextView(activity), View.NO_ID);
            TuxTextView handle = add(identity, new TuxTextView(activity), 0x7f0a654e);
            ImageView grid = add(group(group(content, 0x7f0a847b), View.NO_ID),
                    new ImageView(activity), 0x7f0a36a5);
            grid.setImageDrawable(new ColorDrawable(Color.BLACK));
            TuxTextView unrelated = add(group(content, 0x7f0a647f), new TuxTextView(activity), 0x7f0a654e);

            ProfileContrast.observe(root, false);
            ThemePanelContrast.visible(root);
            assertSame(profile, ProfileContrast.frontProfile(root));
            assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) bar.getBackground()).getColor());
            assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) status.getBackground()).getColor());
            assertEquals(ThemeEngine.textColor(activity), name.getCurrentTextColor());
            assertEquals(ThemeEngine.secondaryTextColor(activity), handle.getCurrentTextColor());
            assertNotNull(grid.getColorFilter());
            assertEquals(Color.BLACK, unrelated.getCurrentTextColor());

            profile.layout(400, 0, 800, 700);
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            assertNull(ProfileContrast.frontProfile(root));
            assertEquals(Color.BLACK, name.getCurrentTextColor());
            assertEquals(Color.BLACK, handle.getCurrentTextColor());
            assertNull(grid.getColorFilter());
        } finally {
            ThemeStateStore.saveUserPreset(activity, "default");
            controller.pause().stop().destroy();
        }
    }
}
