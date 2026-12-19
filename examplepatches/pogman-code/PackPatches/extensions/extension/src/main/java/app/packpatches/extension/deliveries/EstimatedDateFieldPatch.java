package app.packpatches.extension.deliveries;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Adds an estimated date field below the category of the delivery form.
 */
@SuppressWarnings("unused")
public final class EstimatedDateFieldPatch {
    private EstimatedDateFieldPatch() {
    }

    /**
     * Builds the field (the app's DatePickerView) and puts it below the category. Returns null if the form changed.
     */
    public static View create(View form) {
        try {
            Context context = form.getContext();
            Resources resources = context.getResources();
            String app = context.getPackageName();
            View category = form.findViewById(resources.getIdentifier("spnCategory", "id", app));
            View createdDate = form.findViewById(resources.getIdentifier("dpvCreatedDate", "id", app));
            ViewGroup container = (ViewGroup) category.getParent();
            View divider = container.getChildAt(container.indexOfChild(category) + 1);
            ImageView createdIcon = (ImageView) ((ViewGroup) createdDate.getParent()).getChildAt(0);

            View picker = (View) Class.forName("de.orrs.deliveries.ui.DatePickerView")
                    .getConstructor(Context.class, AttributeSet.class)
                    .newInstance(context, null);
            // Empty, the picker hides its label and shows it in the date line instead, in large.
            // Its label is replaced by a fixed one, so that the field looks the same empty or not.
            TextView pickerLabel = picker.findViewById(resources.getIdentifier("txtLabel", "id", app));
            pickerLabel.setVisibility(View.GONE);
            TextView label = new TextView(context);
            label.setText(resources.getIdentifier("SettingsDesignShowEstimatedDateTitle", "string", app));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            label.setTextColor(pickerLabel.getTextColors());
            label.setSingleLine(true);
            label.setOnClickListener(v -> picker.performClick());
            LinearLayout field = new LinearLayout(context);
            field.setOrientation(LinearLayout.VERTICAL);
            field.setGravity(Gravity.CENTER_VERTICAL);
            field.addView(label);
            field.addView(picker);

            // Same row as the creation date: icon, then the picker.
            float density = resources.getDisplayMetrics().density;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setMinimumHeight((int) (56 * density));

            ImageView icon = new ImageView(context);
            icon.setImageResource(resources.getIdentifier("ic_clock", "drawable", app));
            icon.setColorFilter(createdIcon.getColorFilter());
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams((int) (24 * density), (int) (24 * density));
            iconParams.gravity = Gravity.CENTER_VERTICAL;
            iconParams.setMarginStart((int) (24 * density));
            row.addView(icon, iconParams);

            LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            fieldParams.setMarginStart((int) (24 * density));
            fieldParams.setMarginEnd((int) (16 * density));
            row.addView(field, fieldParams);

            View newDivider = new View(context);
            newDivider.setBackground(divider.getBackground().getConstantState().newDrawable());

            int index = container.indexOfChild(divider) + 1;
            container.addView(row, index, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            // The margin copy keeps the divider's start margin, like the app's.
            container.addView(newDivider, index + 1,
                    new LinearLayout.LayoutParams((ViewGroup.MarginLayoutParams) divider.getLayoutParams()));
            return picker;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * The value to store: the end of the picked day, so that tomorrow is 1 day away in the list, not 0.
     */
    public static String value(Date picked) {
        if (picked == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(picked);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(calendar.getTime());
    }

    /**
     * Only another day is a change, so that the time set by a carrier is kept.
     */
    public static boolean changed(String value, Object stored) {
        String current = stored instanceof String && !((String) stored).isEmpty() ? (String) stored : null;
        if (value == null || current == null) return value != current;
        return !value.regionMatches(0, current, 0, 10);
    }
}
