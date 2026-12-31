package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Stores manually entered month/day birthdays and decorates the friend directory. */
public final class LocketFriendBirthdays {
    private static final String KEY_PREFIX = "locket_extra_friend_birthday.";
    private static final String CAKE = "\uD83C\uDF82";

    private LocketFriendBirthdays() {}

    public static boolean isApplied() {
        return LocketSettings.isApplied("friendBirthdayTracker");
    }

    static boolean canEdit(String uid) {
        return uid != null && !uid.trim().isEmpty() && isApplied() && !LocketSettings.isPaused()
                && LocketFriendRows.friends().containsKey(uid);
    }

    static MonthDay birthday(String uid) {
        SharedPreferences prefs = LocketPreferences.get();
        if (prefs == null) {
            return null;
        }
        try {
            String date = prefs.getString(KEY_PREFIX + uid, "");
            return date.isEmpty() ? null : MonthDay.parse(date);
        } catch (ClassCastException | DateTimeParseException invalid) {
            return null;
        }
    }

    static boolean save(Context context, String uid, MonthDay date) {
        if (!canEdit(uid)) {
            return false;
        }
        SharedPreferences prefs = LocketPreferences.getForWrite(context);
        if (prefs == null) {
            return false;
        }
        SharedPreferences.Editor edit = prefs.edit();
        if (date == null) {
            edit.remove(KEY_PREFIX + uid);
        } else {
            edit.putString(KEY_PREFIX + uid, date.toString());
        }
        edit.apply();
        LocketComposeBridge.notifyFriendRowsChanged();
        return true;
    }

    /** Returns a replacement subtitle only for a birthday. */
    static String badgeOverride(String uid, String subtitle) {
        if (!canEdit(uid)) {
            return null;
        }
        MonthDay saved = birthday(uid);
        return saved == null ? null : badgeOverride(saved, subtitle, LocalDate.now());
    }

    static String badgeOverride(MonthDay saved, String subtitle, LocalDate today) {
        if (!MonthDay.from(today).equals(saved)) {
            return null;
        }
        if (subtitle == null || subtitle.isEmpty()) {
            return CAKE;
        }
        return subtitle.equals(CAKE) || subtitle.startsWith(CAKE + " ") ? subtitle : CAKE + " " + subtitle;
    }

    public static void showManager(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || !isApplied() || LocketSettings.isPaused()) {
            return;
        }
        Map<String, String> friends = LocketFriendRows.friends();
        if (friends.isEmpty()) {
            LocketUiKit.toast(activity, LocketStrings.t("locket.friends_not_loaded"));
            return;
        }
        List<String> names = new ArrayList<>(friends.values());
        List<Map.Entry<String, String>> entries = new ArrayList<>(friends.entrySet());
        String[] labels = new String[entries.size()];
        Locale locale = Locale.getDefault();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, String> entry = entries.get(i);
            String name = entry.getValue();
            if (Collections.frequency(names, name) > 1) {
                name += " · " + entry.getKey();
            }
            MonthDay date = birthday(entry.getKey());
            labels[i] = date == null ? name : LocketStrings.t("locket.friend_birthday_label", name,
                    date.getMonth().getDisplayName(TextStyle.SHORT, locale), date.getDayOfMonth());
        }
        LocketUiKit.showIfAlive(activity, new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.friend_birthday_tracker"))
                .setItems(labels, (dialog, index) -> {
                    Map.Entry<String, String> friend = entries.get(index);
                    showEditor(activity, friend.getKey(), friend.getValue());
                })
                .setNegativeButton(LocketStrings.t("locket.close"), null)
                .create());
    }

    static void showEditor(Activity activity, String uid, String name) {
        if (!LocketUiKit.isActivityAlive(activity) || !canEdit(uid)) {
            return;
        }
        MonthDay saved = birthday(uid);
        MonthDay initial = saved == null ? MonthDay.now() : saved;
        Locale locale = Locale.getDefault();
        String[] months = new String[12];
        for (Month month : Month.values()) {
            months[month.getValue() - 1] = month.getDisplayName(TextStyle.SHORT, locale);
        }
        NumberPicker month = picker(activity, 12, initial.getMonthValue(), "locket.friend_birthday_month");
        month.setDisplayedValues(months);
        NumberPicker day = picker(activity, initial.getMonth().maxLength(), initial.getDayOfMonth(),
                "locket.friend_birthday_day");
        month.setOnValueChangedListener((picker, oldValue, newValue) ->
                day.setMaxValue(Month.of(newValue).maxLength()));

        LinearLayout date = new LinearLayout(activity);
        date.setGravity(Gravity.CENTER);
        date.addView(month);
        date.addView(day);

        AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.edit_friend_birthday"))
                .setMessage(name)
                .setView(date)
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .setPositiveButton(LocketStrings.t("locket.save"), (ignored, which) ->
                        save(activity, uid, MonthDay.of(month.getValue(), day.getValue())));
        if (saved != null) {
            dialog.setNeutralButton(LocketStrings.t("locket.remove"), (ignored, which) ->
                    save(activity, uid, null));
        }
        LocketUiKit.showIfAlive(activity, dialog.create());
    }

    private static NumberPicker picker(Activity activity, int max, int value, String label) {
        NumberPicker picker = new NumberPicker(activity);
        picker.setMinValue(1);
        picker.setMaxValue(max);
        picker.setValue(value);
        picker.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        picker.setContentDescription(LocketStrings.t(label));
        return picker;
    }
}
