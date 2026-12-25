package app.morphe.extension.mfp.settings.preference;

import android.app.DatePickerDialog;
import android.content.Context;
import android.preference.Preference;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

import app.morphe.extension.mfp.patches.GoalDate;

/** The optional goal weight date: tap to pick a date, or to remove it. */
@SuppressWarnings("deprecation")
public final class GoalDatePreference {
    private GoalDatePreference() {
    }

    static Preference create(Context context) {
        Preference pref = new Preference(context);
        pref.setTitle("Goal weight date");
        pref.setPersistent(false);
        update(pref);
        pref.setOnPreferenceClickListener(preference -> {
            pick(context, () -> update(preference));
            return true;
        });
        return pref;
    }

    private static void update(Preference pref) {
        LocalDate date = GoalDate.goalDate();
        pref.setSummary(date == null ? "Not set. The date to reach your goal weight by, shown as a goal line on the weight chart"
                : date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)));
    }

    /** Shows a date picker for the goal date, with a button to remove it. */
    public static void pick(Context context, Runnable onChange) {
        LocalDate current = GoalDate.goalDate();
        LocalDate initial = current != null ? current : LocalDate.now().plusMonths(3);
        DatePickerDialog dialog = new DatePickerDialog(context, (view, year, month, day) -> {
            GoalDate.save(LocalDate.of(year, month + 1, day));
            onChange.run();
        }, initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.setButton(DatePickerDialog.BUTTON_NEUTRAL, "No date", (d, which) -> {
            GoalDate.save(null);
            onChange.run();
        });
        dialog.show();
    }
}
