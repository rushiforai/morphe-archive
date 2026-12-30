package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class FloatingAboveBarTest {

    @Test
    public void preservesBaseMarginAcrossDetachAndRebuild() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        activity.getResources().getDisplayMetrics().density = 2f;

        FrameLayout root = new FrameLayout(activity);
        FrameLayout page = new FrameLayout(activity);
        LinearLayout instantsWrapper = new LinearLayout(activity);
        View instants = new View(activity);
        int instantsId = View.generateViewId();
        instants.setId(instantsId);
        instantsWrapper.addView(instants, new LinearLayout.LayoutParams(100, 100));
        FrameLayout.LayoutParams wrapperLp = new FrameLayout.LayoutParams(100, 100, Gravity.BOTTOM | Gravity.END);
        wrapperLp.bottomMargin = 20;
        page.addView(instantsWrapper, wrapperLp);
        root.addView(page, new FrameLayout.LayoutParams(400, 1000));

        activity.setContentView(root);
        controller.visible();

        View decor = activity.getWindow().getDecorView();
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        FloatingAboveBar floating = new FloatingAboveBar(root, instantsId);
        floating.lookSoon();
        int[] pageLocation = new int[2];
        page.getLocationInWindow(pageLocation);
        int originalBottom = instantsWrapper.getBottom();
        int limitY = pageLocation[1] + originalBottom - 84;
        assertTrue(floating.enforce(limitY));
        assertEquals(104, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 1000);

        // Rebuilt FloatingAboveBar must still know original baseMargin is 20.
        FloatingAboveBar rebuilt = new FloatingAboveBar(root, instantsId);
        rebuilt.lookSoon();
        page.requestLayout();
        assertFalse(rebuilt.enforce(limitY - 40));
        assertEquals(104, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        decor.layout(0, 0, 400, 1000);
        assertTrue(rebuilt.enforce(FloatingAboveBar.NO_LIMIT));
        assertEquals(20, ((FrameLayout.LayoutParams) instantsWrapper.getLayoutParams()).bottomMargin);

        controller.destroy();
    }
}
