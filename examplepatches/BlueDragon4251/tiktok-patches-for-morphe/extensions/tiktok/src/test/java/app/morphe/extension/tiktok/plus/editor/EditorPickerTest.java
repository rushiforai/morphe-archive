package app.morphe.extension.tiktok.plus.editor;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, qualifiers = "w400dp-h800dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public final class EditorPickerTest {
    private static void layout(EditorPicker picker, int width, int height, Insets status, Insets nav) {
        picker.dispatchApplyWindowInsets(new WindowInsets.Builder()
                .setInsets(WindowInsets.Type.statusBars(), status)
                .setInsets(WindowInsets.Type.navigationBars(), nav)
                .setVisible(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars(), true)
                .build());
        picker.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        picker.layout(0, 0, width, height);
    }

    private static final class NavigationCanvas extends Canvas {
        final Rect bounds = new Rect();
        int calls, color;
        @Override public void drawRect(float left, float top, float right, float bottom, Paint paint) {
            bounds.set((int) left, (int) top, (int) right, (int) bottom);
            color = paint.getColor();
            calls++;
        }
    }

    @Test public void onlyNavigationInsetsGetADarkBackdropAndTheActivityStaysUnchanged() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        int original = activity.getWindow().getNavigationBarColor();
        Dialog dialog = EditorPicker.show(activity, activity.getWindow().getDecorView());
        try {
            ViewGroup content = dialog.findViewById(android.R.id.content);
            EditorPicker picker = (EditorPicker) content.getChildAt(0);
            NavigationCanvas canvas = new NavigationCanvas();
            Insets status = Insets.of(0, 44, 0, 0);
            layout(picker, 400, 800, status, Insets.of(0, 0, 0, 64));
            picker.drawNavigation(canvas);
            assertEquals(1, canvas.calls);
            assertEquals(new Rect(0, 736, 400, 800), canvas.bounds);
            assertEquals(0xff091824, canvas.color);
            assertEquals(canvas.color, dialog.getWindow().getNavigationBarColor());

            layout(picker, 800, 400, status, Insets.of(48, 0, 0, 0));
            picker.drawNavigation(canvas);
            assertEquals(2, canvas.calls);
            assertEquals(new Rect(0, 0, 48, 400), canvas.bounds);
            layout(picker, 800, 400, status, Insets.of(0, 0, 60, 0));
            picker.drawNavigation(canvas);
            assertEquals(3, canvas.calls);
            assertEquals(new Rect(740, 0, 800, 400), canvas.bounds);
            layout(picker, 800, 400, status, Insets.NONE);
            picker.drawNavigation(canvas);
            assertEquals(3, canvas.calls);
            assertEquals(original, activity.getWindow().getNavigationBarColor());
        } finally {
            dialog.dismiss();
            controller.pause().stop().destroy();
        }
    }

    @Test public void controlsStayInsideBarsAfterMovingAndRotating() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        Dialog dialog = EditorPicker.show(activity, activity.getWindow().getDecorView());
        try {
            ViewGroup content = dialog.findViewById(android.R.id.content);
            EditorPicker picker = (EditorPicker) content.getChildAt(0);
            ViewGroup controls = (ViewGroup) picker.getChildAt(0);
            View move = controls.getChildAt(0);
            Insets top = Insets.of(0, 44, 0, 0), bottom = Insets.of(0, 0, 0, 64);
            layout(picker, 400, 800, top, bottom);
            assertEquals(800 - 64 - 10, controls.getBottom());
            move.performClick();
            layout(picker, 400, 800, top, bottom);
            assertEquals(44 + 10, controls.getTop());

            layout(picker, 800, 400, Insets.of(0, 28, 0, 0), Insets.of(48, 0, 0, 0));
            assertEquals(28 + 10, controls.getTop());
            assertEquals(48 + 10, controls.getLeft());
            move.performClick();
            layout(picker, 800, 400, Insets.NONE, Insets.of(0, 0, 60, 0));
            assertEquals(10, controls.getLeft());
            assertEquals(800 - 60 - 10, controls.getRight());
            assertEquals(400 - 10, controls.getBottom());
        } finally {
            dialog.dismiss();
            controller.pause().stop().destroy();
        }
    }
}
