package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class LiquidGlassControllerTest {

    @Test
    public void registerListenersDeduplicatesPreDrawAndGlobalLayout() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        FrameLayout parent = new FrameLayout(activity);
        FrameLayout bar = new FrameLayout(activity);
        View shadow = new View(activity);
        parent.addView(bar, new FrameLayout.LayoutParams(400, 120));
        parent.addView(shadow, new FrameLayout.LayoutParams(400, 10));
        activity.setContentView(parent);

        LiquidGlassController ctrl = new LiquidGlassController(bar, shadow, false, () -> null);

        Method register = LiquidGlassController.class.getDeclaredMethod("registerListeners", View.class);
        Method unregister = LiquidGlassController.class.getDeclaredMethod("unregisterListeners", View.class);
        register.setAccessible(true);
        unregister.setAccessible(true);

        ViewTreeObserver vto = bar.getViewTreeObserver();
        register.invoke(ctrl, bar);
        register.invoke(ctrl, bar);
        assertEquals(1, countListener(vto, "mOnPreDrawListeners", ctrl));
        assertEquals(1, countGlobalLayoutListener(vto, ctrl));

        unregister.invoke(ctrl, bar);
        assertEquals(0, countListener(vto, "mOnPreDrawListeners", ctrl));
        assertEquals(0, countGlobalLayoutListener(vto, ctrl));
    }

    private static int countListener(ViewTreeObserver vto, String fieldName, Object target) throws Exception {
        Field field = ViewTreeObserver.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(vto);
        if (value == null) return 0;
        List<?> list;
        if (value instanceof List<?>) {
            list = (List<?>) value;
        } else {
            Field dataField = value.getClass().getDeclaredField("mData");
            dataField.setAccessible(true);
            list = (List<?>) dataField.get(value);
        }
        if (list == null) return 0;
        int count = 0;
        for (Object item : list) {
            if (item == target) count++;
        }
        return count;
    }

    private static int countGlobalLayoutListener(ViewTreeObserver vto, LiquidGlassController ctrl) throws Exception {
        Field gapField = LiquidGlassController.class.getDeclaredField("gapKeeper");
        gapField.setAccessible(true);
        return countListener(vto, "mOnGlobalLayoutListeners", gapField.get(ctrl));
    }
}
