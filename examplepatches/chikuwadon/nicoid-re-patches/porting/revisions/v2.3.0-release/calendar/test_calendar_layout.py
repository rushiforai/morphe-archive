"""Run the actual Java calendar sizing helper against a modeled Android view tree."""
from pathlib import Path
import subprocess
import tempfile

fixtures = {
    'android/view/View.java': '''
package android.view;
public class View {
    private ViewGroup.LayoutParams params;
    public ViewGroup.LayoutParams getLayoutParams() { return params; }
    public void setLayoutParams(ViewGroup.LayoutParams params) { this.params = params; }
}
''',
    'android/view/ViewGroup.java': '''
package android.view;
import java.util.ArrayList;
public class ViewGroup extends View {
    private final ArrayList<View> children = new ArrayList<View>();
    public int getChildCount() { return children.size(); }
    public View getChildAt(int index) { return children.get(index); }
    public void addView(View view) { children.add(view); }
    public static class LayoutParams {
        public static final int MATCH_PARENT = -1, WRAP_CONTENT = -2;
        public int width;
        public int height;
        public LayoutParams(int width, int height) { this.width = width; this.height = height; }
    }
}
''',
    'android/view/Gravity.java': '''
package android.view;
public class Gravity {
    public static final int VERTICAL_GRAVITY_MASK = 0x70, CENTER_HORIZONTAL = 1;
}
''',
    'android/widget/FrameLayout.java': '''
package android.widget;
import android.view.ViewGroup;
public class FrameLayout extends ViewGroup {
    public static class LayoutParams extends ViewGroup.LayoutParams {
        public int gravity;
        public LayoutParams(int width, int height, int gravity) {
            super(width, height);
            this.gravity = gravity;
        }
    }
}
''',
    'android/widget/LinearLayout.java': '''
package android.widget;
import android.view.ViewGroup;
public class LinearLayout extends ViewGroup {
    public static final int VERTICAL = 1;
    private final int orientation;
    public LinearLayout(int orientation) { this.orientation = orientation; }
    public int getOrientation() { return orientation; }
    public static class LayoutParams extends ViewGroup.LayoutParams {
        public int gravity;
        public LayoutParams(int width, int height, int gravity) {
            super(width, height);
            this.gravity = gravity;
        }
    }
}
''',
    'android/widget/DatePicker.java': '''
package android.widget;
public class DatePicker extends FrameLayout {}
''',
    'android/app/DatePickerDialog.java': '''
package android.app;
import android.widget.DatePicker;
public class DatePickerDialog {
    private final DatePicker picker;
    public DatePickerDialog(DatePicker picker) { this.picker = picker; }
    public DatePicker getDatePicker() { return picker; }
}
''',
    'e/e/a/VerifyCalendarLayout.java': '''
package e.e.a;
import android.app.DatePickerDialog;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.*;
public final class VerifyCalendarLayout {
    public static void main(String[] args) throws Exception {
        var method = SearchRange.class.getDeclaredMethod("fitCalendar", DatePickerDialog.class);
        method.setAccessible(true);
        for (int orientation : new int[] {0, LinearLayout.VERTICAL}) {
            var picker = new DatePicker();
            picker.setLayoutParams(new LayoutParams(-2, 600));
            var calendar = new LinearLayout(orientation);
            var root = new FrameLayout.LayoutParams(-2, 560, 0x35);
            calendar.setLayoutParams(root);
            picker.addView(calendar);
            var header = new View();
            var headerParams = new LinearLayout.LayoutParams(-1, 90, -1);
            header.setLayoutParams(headerParams);
            calendar.addView(header);
            var grid = new View();
            var gridParams = new LinearLayout.LayoutParams(344, 470, 0x53);
            grid.setLayoutParams(gridParams);
            calendar.addView(grid);
            method.invoke(null, new DatePickerDialog(picker));
            require(picker.getLayoutParams().width == -1 && picker.getLayoutParams().height == 600, "picker");
            require(root.gravity == 0x31 && root.height == 560, "content alignment");
            require(headerParams.width == -1 && headerParams.gravity == -1, "header");
            require(gridParams.width == 344 && gridParams.height == 470, "day cell grid dimensions");
            boolean portrait = orientation == LinearLayout.VERTICAL;
            require(root.width == (portrait ? -1 : -2), "portrait content width");
            require(gridParams.gravity == (portrait ? 0x51 : 0x53), "grid alignment");
        }
        var picker = new DatePicker();
        picker.setLayoutParams(new LayoutParams(-2, 99));
        picker.addView(new View());
        method.invoke(null, new DatePickerDialog(picker));
        require(picker.getLayoutParams().width == -2, "unknown OEM layout");
        method.invoke(null, new DatePickerDialog(null));
        System.out.println("PASS portrait uses full header and centered pager; landscape geometry and unknown OEM layout preserved");
    }
    private static void require(boolean matches, String label) {
        if (!matches) throw new AssertionError(label);
    }
}
''',
}

with tempfile.TemporaryDirectory() as temp:
    work = Path(temp)
    for name, contents in fixtures.items():
        target = work / name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(contents)
    java = Path(__file__).with_name('SearchRange.java')
    subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-d', work,
                    java, *sorted(work.rglob('*.java'))], check=True)
    subprocess.run(['java', '-cp', work, 'e.e.a.VerifyCalendarLayout'], check=True)
