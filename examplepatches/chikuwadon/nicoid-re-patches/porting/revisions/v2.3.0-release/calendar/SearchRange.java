package e.e.a;

import android.app.DatePickerDialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.DatePicker;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/** Source of fitCalendar in the cumulative SearchRange smali class. */
final class SearchRange {
    private static void fitCalendar(DatePickerDialog dialog) {
        DatePicker picker = dialog.getDatePicker();
        if (picker == null || picker.getChildCount() == 0) return;
        View content = picker.getChildAt(0);
        LayoutParams pickerParams = picker.getLayoutParams();
        LayoutParams contentParams = content.getLayoutParams();
        if (!(content instanceof LinearLayout) || pickerParams == null
                || !(contentParams instanceof FrameLayout.LayoutParams)) return;

        // Fill the rounded panel with the calendar's header. Keep the native
        // month pager's intrinsic day cell widths and center it below the header.
        LinearLayout calendar = (LinearLayout) content;
        FrameLayout.LayoutParams frame = (FrameLayout.LayoutParams) contentParams;
        pickerParams.width = LayoutParams.MATCH_PARENT;
        picker.setLayoutParams(pickerParams);
        frame.gravity = centeredHorizontally(frame.gravity);
        if (calendar.getOrientation() == LinearLayout.VERTICAL) {
            frame.width = LayoutParams.MATCH_PARENT;
            for (int index = 0; index < calendar.getChildCount(); index++) {
                View child = calendar.getChildAt(index);
                LayoutParams params = child.getLayoutParams();
                if (params instanceof LinearLayout.LayoutParams && params.width != LayoutParams.MATCH_PARENT) {
                    LinearLayout.LayoutParams row = (LinearLayout.LayoutParams) params;
                    row.gravity = centeredHorizontally(row.gravity);
                    child.setLayoutParams(row);
                }
            }
        }
        content.setLayoutParams(frame);
    }

    private static int centeredHorizontally(int gravity) {
        int vertical = gravity < 0 ? 0 : gravity & Gravity.VERTICAL_GRAVITY_MASK;
        return vertical | Gravity.CENTER_HORIZONTAL;
    }
}
