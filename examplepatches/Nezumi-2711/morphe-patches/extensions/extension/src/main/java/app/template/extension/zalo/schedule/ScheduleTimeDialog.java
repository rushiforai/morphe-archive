package app.template.extension.zalo.schedule;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import java.util.Calendar;
import java.util.TimeZone;

import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** Asks when to send: once on a date, every day or on chosen weekdays, at a time. The button says the answer. */
final class ScheduleTimeDialog {
    interface OnChosen {
        void chosen(long at, int days);
    }

    private enum Repeat { ONCE, DAILY, WEEKLY }

    private static final int DAYS_AHEAD = 366;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    /** The sheet's content. */
    final LinearLayout box;
    private final Calendar today = Calendar.getInstance();
    private final NumberPicker day;
    private final NumberPicker hour;
    private final NumberPicker minute;
    private final LinearLayout week;
    private final TextView ok;
    private Repeat repeat;
    private int weekdays;

    /** {@code at} 0: an hour from now. Backing out calls nothing. */
    static void show(Context context, long at, int days, OnChosen onChosen) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ZaloForm.showSheet(dialog, new ScheduleTimeDialog(context, ZaloUi.isDarkMode(context), ScheduleMessages.vi(context),
            at, days, dialog::dismiss, onChosen).box, context);
    }

    /** Only the content, for What's new. */
    ScheduleTimeDialog(Context context, boolean dark, boolean vi, long at, int days, Runnable close, OnChosen onChosen) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        Calendar time = (Calendar) today.clone();
        if (at != 0) time.setTimeInMillis(at);
        else time.add(Calendar.HOUR_OF_DAY, 1);
        repeat = days == 0 ? Repeat.ONCE : days == ScheduleRules.EVERY_DAY ? Repeat.DAILY : Repeat.WEEKLY;
        weekdays = repeat == Repeat.WEEKLY ? days : 0;

        box = ZaloForm.sheet(context, dark);
        box.addView(ZaloForm.heading(context, dark, vi ? "Gửi lúc nào?" : "Send when?"));

        int ahead = Math.max(0, ScheduleLabels.dayNumber(time) - ScheduleLabels.dayNumber(today));
        String[] dates = new String[Math.max(DAYS_AHEAD, ahead + 1)];
        for (int index = 0; index < dates.length; index++) dates[index] = ScheduleLabels.date(date(index).getTimeInMillis(), vi);
        day = ZaloForm.wheel(context, dark, vi ? "Ngày" : "Date", dates);
        hour = ZaloForm.wheel(context, dark, vi ? "Giờ" : "Hour", 24);
        minute = ZaloForm.wheel(context, dark, vi ? "Phút" : "Minute", 60);
        day.setValue(ahead);
        hour.setValue(time.get(Calendar.HOUR_OF_DAY));
        minute.setValue(time.get(Calendar.MINUTE));
        FrameLayout wheels = new FrameLayout(context);
        View band = new View(context);
        band.setBackground(rounded(dark ? 0xFF34363A : 0xFFEAEDF0, 0));
        wheels.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(44), Gravity.CENTER));
        LinearLayout columns = new LinearLayout(context);
        columns.addView(day, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2));
        columns.addView(hour, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        columns.addView(minute, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        wheels.addView(columns);
        for (NumberPicker wheel : new NumberPicker[] { day, hour, minute }) {
            wheel.setOnValueChangedListener((picker, before, now) -> update());
        }
        add(wheels, 170, 8);

        TextView label = ZaloUi.text(context, vi ? "Lặp lại" : "Repeat", dark);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        add(label, ViewGroup.LayoutParams.WRAP_CONTENT, 12);

        LinearLayout repeats = new LinearLayout(context);
        String[] names = vi ? new String[] { "Không", "Hằng ngày", "Hằng tuần" } : new String[] { "Never", "Daily", "Weekly" };
        for (Repeat option : Repeat.values()) {
            if (option != Repeat.ONCE) {
                View line = new View(context);
                line.setBackgroundColor(outline());
                repeats.addView(line, new LinearLayout.LayoutParams(px(1), ViewGroup.LayoutParams.MATCH_PARENT));
            }
            TextView button = choice(names[option.ordinal()], option.name());
            button.setOnClickListener(view -> {
                repeat = option;
                if (weekdays == 0) weekdays = ScheduleRules.dayBit(date(day.getValue()).get(Calendar.DAY_OF_WEEK));
                update();
            });
            repeats.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        }
        ZaloUi.clipRounded(repeats, px(12));
        repeats.setForeground(rounded(0, px(1)));
        add(repeats, 44, 8);

        week = new LinearLayout(context);
        for (int weekday : ScheduleLabels.WEEK) {
            if (week.getChildCount() > 0) week.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));
            TextView button = choice(ScheduleLabels.day(weekday, vi), weekday);
            button.setOnClickListener(view -> {
                weekdays ^= ScheduleRules.dayBit(weekday);
                update();
            });
            week.addView(button, new LinearLayout.LayoutParams(px(40), ViewGroup.LayoutParams.MATCH_PARENT));
        }
        add(week, 40, 12);

        ok = ZaloUi.button(context, "", true, dark);
        ok.setPadding(px(12), 0, px(12), 0);
        // Six weekdays are a long answer: smaller rather than cut off.
        ok.setAutoSizeTextTypeUniformWithConfiguration(11, 16, 1, TypedValue.COMPLEX_UNIT_SP);
        ok.setTag("ok");
        ok.setOnClickListener(view -> {
            // Checked again: the sheet may have been open past the chosen time.
            long first = first();
            if (first == 0) {
                update();
                return;
            }
            close.run();
            onChosen.chosen(first, days());
        });
        add(ok, 48, 16);
        update();
    }

    private int days() {
        return repeat == Repeat.ONCE ? 0 : repeat == Repeat.DAILY ? ScheduleRules.EVERY_DAY : weekdays;
    }

    private Calendar date(int ahead) {
        Calendar date = (Calendar) today.clone();
        date.add(Calendar.DATE, ahead);
        return date;
    }

    /** The chosen date, or today for a repeat, at the chosen time. */
    private long chosen() {
        Calendar time = date(repeat == Repeat.ONCE ? day.getValue() : 0);
        time.set(Calendar.HOUR_OF_DAY, hour.getValue());
        time.set(Calendar.MINUTE, minute.getValue());
        time.set(Calendar.SECOND, 0);
        time.set(Calendar.MILLISECOND, 0);
        return time.getTimeInMillis();
    }

    /** The first send, or 0 when the choice is not valid. A repeat starts at the next matching time. */
    private long first() {
        long now = System.currentTimeMillis();
        if (repeat == Repeat.ONCE) return chosen() > now ? chosen() : 0;
        if (days() == 0) return 0;
        return ScheduleRules.next(now, hour.getValue(), minute.getValue(), days(), TimeZone.getDefault());
    }

    private void update() {
        day.setVisibility(repeat == Repeat.ONCE ? View.VISIBLE : View.GONE);
        week.setVisibility(repeat == Repeat.WEEKLY ? View.VISIBLE : View.GONE);
        for (Repeat option : Repeat.values()) paint(box.findViewWithTag(option.name()), repeat == option, false);
        for (int weekday : ScheduleLabels.WEEK) {
            paint(week.findViewWithTag(weekday), (weekdays & ScheduleRules.dayBit(weekday)) != 0, true);
        }
        boolean valid = first() != 0;
        ok.setEnabled(valid);
        ok.setText(answer(valid));
        ok.setTextColor(valid ? ZaloUi.onAccentColor(dark) : ZaloUi.secondaryText(dark));
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(valid ? ZaloUi.accentColor(dark) : dark ? 0xFF34363A : 0xFFEAEDF0);
        fill.setCornerRadius(px(24));
        ok.setBackground(fill);
    }

    private String answer(boolean valid) {
        if (!valid) {
            return repeat == Repeat.ONCE ? (vi ? "Giờ này đã qua" : "This time has passed")
                : vi ? "Chọn ít nhất một ngày" : "Choose at least one day";
        }
        String clock = (vi ? "Hẹn gửi " : "Schedule for ") + ScheduleLabels.clock(context, chosen());
        if (repeat == Repeat.ONCE) return clock + ", " + ScheduleLabels.dateInText(chosen(), vi);
        if (days() == ScheduleRules.EVERY_DAY) return clock + (vi ? " hằng ngày" : " every day");
        return clock + ", " + ScheduleLabels.weekdays(days(), vi);
    }

    private TextView choice(String label, Object tag) {
        TextView button = ZaloUi.text(context, label, dark);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setTag(tag);
        return button;
    }

    private void paint(TextView button, boolean on, boolean circle) {
        int accent = ZaloUi.accentColor(dark);
        int tint = accent & 0x00FFFFFF | 0x1F000000;
        button.setSelected(on);
        button.setTextColor(on ? accent : circle ? ZaloUi.secondaryText(dark) : ZaloUi.primaryText(context, dark));
        button.setTypeface(Typeface.create(button.getTypeface(), on ? Typeface.BOLD : Typeface.NORMAL));
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(on ? tint : 0);
        if (circle) {
            fill.setShape(GradientDrawable.OVAL);
            if (on) fill.setStroke(px(1.5f), accent);
        }
        button.setBackground(fill);
    }

    private GradientDrawable rounded(int color, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(px(12));
        if (stroke > 0) shape.setStroke(stroke, outline());
        return shape;
    }

    private int outline() {
        return dark ? 0xFF3A3D42 : 0xFFD6DAE0;
    }

    private void add(View view, int heightDp, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            heightDp < 0 ? heightDp : px(heightDp));
        params.topMargin = px(topDp);
        box.addView(view, params);
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
