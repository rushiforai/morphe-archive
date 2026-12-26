package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** A listener that refuses a change must leave the drawn switch and its ON/OFF pill off. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SwitchRowRestoreRobolectricTest {

    @Test
    public void refusingListenerLeavesSwitchAndPillOff() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout list = new LinearLayout(activity);
        View row = ZaloUi.toggleRow(list, activity, "Row", "lock", false, false,
            (button, checked) -> { if (checked) button.setChecked(false); });
        CompoundButton toggle = find(row, CompoundButton.class).get(0);
        List<String> before = texts(row);

        toggle.setChecked(true);

        assertFalse(toggle.isChecked());
        Field progress = toggle.getClass().getDeclaredField("progress");
        progress.setAccessible(true);
        assertEquals(0f, progress.getFloat(toggle), 0f);
        assertEquals(before, texts(row));
    }

    private static List<String> texts(View root) {
        List<String> out = new ArrayList<>();
        for (TextView view : find(root, TextView.class)) out.add(view.getText().toString());
        return out;
    }

    private static <T> List<T> find(View view, Class<T> type) {
        List<T> out = new ArrayList<>();
        if (type.isInstance(view)) out.add(type.cast(view));
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) out.addAll(find(group.getChildAt(i), type));
        }
        return out;
    }
}
