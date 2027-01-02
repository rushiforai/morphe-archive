package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;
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

import app.morphe.extension.shared.Utils;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class ThemeFirstDrawTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private View decor;

    @Before public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        decor = activity.getWindow().getDecorView();
    }

    @After public void tearDown() {
        ThemePanelContrast.restore(decor);
        controller.pause().stop().destroy();
    }

    private void draw() {
        decor.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 800);
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        assertFalse(decor.getViewTreeObserver().dispatchOnPreDraw());
    }

    @Test public void initialActivityPassRunsOnceBeforePostedTasks() {
        activity.setContentView(new FrameLayout(activity));
        ThemeRealtimeUiGuard.install(activity);
        assertTrue(ThemeRealtimeUiGuard.requestApply(decor));
        assertTrue(ThemeRealtimeUiGuard.requestApply(decor));
        activity.getWindow().setStatusBarColor(Color.WHITE);
        draw();
        assertEquals(ThemeEngine.backgroundColor(activity) | Color.BLACK,
                activity.getWindow().getStatusBarColor());
        activity.getWindow().setStatusBarColor(Color.RED);
        draw();
        assertEquals(Color.RED, activity.getWindow().getStatusBarColor());
    }

    @Test public void sheetAttachedAfterDiscoveryStylesBothOpeningLayoutsWithoutAdvancingClock() {
        ThemeRealtimeUiGuard.install(activity);
        FrameLayout sheet = new FrameLayout(activity);
        ThemeRealtimeUiGuard.watchDialog(decor, sheet);
        activity.setContentView(sheet);
        FrameLayout first = row(sheet, "Feedback");
        draw();
        assertTrue(sheet.isAttachedToWindow());
        assertTrue(first.getWidth() > decor.getWidth() * .7f);
        assertTrue("first dialog layout must paint the entire row", ThemePanelContrast.ownsPlane(first));
        FrameLayout next = row(sheet, "Option");
        draw();
        assertTrue(ThemePanelContrast.ownsPlane(next));
        ThemePanelContrast.restore(sheet);
        assertEquals(Color.WHITE, ((ColorDrawable) next.getBackground()).getColor());
    }

    private FrameLayout row(FrameLayout parent, String title) {
        FrameLayout row = new FrameLayout(activity);
        row.setBackgroundColor(Color.WHITE);
        TextView text = new TextView(activity);
        text.setText(title);
        row.addView(text);
        parent.addView(row, new FrameLayout.LayoutParams(400, 90));
        return row;
    }
}
