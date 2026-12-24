package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Bottom sheet calendar: single days, before, after, or a range. It knows nothing about who asks. The caller names the
 * sheet, sets the first and last day that make sense, and gets a {@link Choice} back.
 * Its height never changes between months and the month and year lists.
 */
final class DateSheet {
    enum Mode { ON, BEFORE, AFTER, BETWEEN }
    private enum Screen { CALENDAR, MONTHS, YEARS }

    /** Days for {@link Mode#ON}. Otherwise one day, and the last day of a range. */
    static final class Choice {
        final Mode mode;
        final SortedSet<LocalDate> days;
        final LocalDate end;

        private Choice(Mode mode, SortedSet<LocalDate> days, LocalDate end) {
            this.mode = mode;
            this.days = days;
            this.end = end;
        }

        static Choice on(Collection<LocalDate> days) { return new Choice(Mode.ON, new TreeSet<>(days), null); }
        static Choice before(LocalDate day) { return one(Mode.BEFORE, day, null); }
        static Choice after(LocalDate day) { return one(Mode.AFTER, day, null); }
        /** Both ends count. */
        static Choice between(LocalDate start, LocalDate end) {
            return start.equals(end) ? on(Collections.singleton(start)) : one(Mode.BETWEEN, start, end);
        }

        private static Choice one(Mode mode, LocalDate day, LocalDate end) {
            return new Choice(mode, new TreeSet<>(Collections.singleton(day)), end);
        }

        LocalDate first() { return days.first(); }
    }

    interface Callback {
        /** Null when the user cleared the date. */
        void onDateApplied(Choice choice);
        void onDateDismissed();
    }

    private final Context context;
    private final DateSheetViews views;
    private final ViewGroup overlayHost;
    private FrameLayout scrim;
    private Runnable onBackAction;

    DateSheet(Context context, ViewGroup overlayHost) {
        this.context = context;
        this.views = new DateSheetViews(context);
        this.overlayHost = overlayHost;
    }

    boolean isOpen() {
        return scrim != null;
    }

    boolean handleBack() {
        if (scrim == null) return false;
        if (onBackAction != null) {
            onBackAction.run();
            return true;
        }
        dismiss();
        return true;
    }

    void dismiss() {
        if (scrim != null && scrim.getParent() == overlayHost) {
            overlayHost.removeView(scrim);
        }
        scrim = null;
        onBackAction = null;
    }

    /** {@code current} may be null. Days outside {@code earliest} and {@code latest} cannot be chosen or browsed. */
    void show(CharSequence title, Choice current, LocalDate earliest, LocalDate latest, Callback callback) {
        dismiss();
        final int brand = accent(context);
        final int brandSoft = Color.argb(0x28, Color.red(brand), Color.green(brand), Color.blue(brand));
        final int surface = color(context, "rdt_body_color");
        final int field = color(context, "rdt_field_color");
        final int fg = color(context, "rdt_body_text_color");
        final int meta = color(context, "rdt_meta_text_color");
        final int line = color(context, "rdt_line_color");
        final LocalDate today = LocalDate.now();
        final Locale locale = context.getResources().getConfiguration().getLocales().get(0);

        final Screen[] screen = {Screen.CALENDAR};
        final DateSelection sel = new DateSelection(current);
        final YearMonth first = YearMonth.from(earliest), last = YearMonth.from(latest);
        final YearMonth[] shownMonth = {clamp(YearMonth.from(sel.primary != null ? sel.primary : latest), first, last)};

        scrim = new FrameLayout(context);
        scrim.setBackgroundColor(Color.argb(0x66, 0, 0, 0));
        scrim.setClickable(true);
        if (Diagnostics.RECORDING) Diagnostics.watch(scrim, "date.dismiss");
        scrim.setOnClickListener(v -> {
            dismiss();
            callback.onDateDismissed();
        });

        LinearLayout sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(surface);
        float topRadius = dp(context, 20);
        sheetBg.setCornerRadii(new float[]{topRadius, topRadius, topRadius, topRadius, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setElevation(dp(context, 16));
        sheet.setClickable(true);

        // Drag handle pill (stays stationary across all screens)
        View handle = new View(context);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(line);
        handleBg.setCornerRadius(dp(context, 2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(context, 36), dp(context, 4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = dp(context, 10);
        handleLp.bottomMargin = dp(context, 4);
        sheet.addView(handle, handleLp);

        // Fixed-height stage hosting both the main calendar screen and the Month/Year sub-screen.
        // Because both screens live inside the same FrameLayout (and Calendar always has 6 week rows),
        // the bottom sheet never changes size when switching months or entering Month/Year selection.
        FrameLayout stage = new FrameLayout(context);
        sheet.addView(stage, new LinearLayout.LayoutParams(-1, -2));

        // ---- Screen 1: Main Calendar Screen ----
        LinearLayout calendarScreen = new LinearLayout(context);
        calendarScreen.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(dp(context, 18), dp(context, 4), dp(context, 18), dp(context, 8));

        TextView titleView = text(context, "Body");
        titleView.setText(title);
        titleView.setTypeface(titleView.getTypeface(), Typeface.BOLD);
        titleView.setTextColor(fg);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1));

        TextView statusView = text(context, "Body.Small");
        statusView.setTextColor(brand);
        statusView.setTypeface(statusView.getTypeface(), Typeface.BOLD);
        statusView.setSingleLine(true);
        header.addView(statusView);
        calendarScreen.addView(header);

        // Segmented mode bar: On | Before | After | Between
        LinearLayout modeRow = new LinearLayout(context);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable segBg = new GradientDrawable();
        segBg.setColor(field);
        segBg.setCornerRadius(dp(context, 20));
        modeRow.setBackground(segBg);
        modeRow.setPadding(dp(context, 3), dp(context, 3), dp(context, 3), dp(context, 3));
        LinearLayout.LayoutParams modeRowLp = new LinearLayout.LayoutParams(-1, dp(context, 40));
        modeRowLp.setMargins(dp(context, 16), dp(context, 2), dp(context, 16), dp(context, 10));
        calendarScreen.addView(modeRow, modeRowLp);

        Mode[] allModes = {Mode.ON, Mode.BEFORE, Mode.AFTER, Mode.BETWEEN};
        String[] modeKeys = {"on", "before", "after", "between"};
        TextView[] modeButtons = new TextView[allModes.length];

        // 1-tap quick range presets
        LinearLayout presetsRow = new LinearLayout(context);
        presetsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams presetsLp = new LinearLayout.LayoutParams(-1, -2);
        presetsLp.setMargins(dp(context, 16), 0, dp(context, 16), dp(context, 10));
        calendarScreen.addView(presetsRow, presetsLp);

        // Navigation bar: <   [December ▾]  [2026 ▾]   >
        LinearLayout navBar = new LinearLayout(context);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setGravity(Gravity.CENTER_VERTICAL);
        navBar.setPaddingRelative(dp(context, 10), 0, dp(context, 10), dp(context, 4));

        ImageButton prevMonthBtn = views.navButton("icon_chevron_left", fg);
        navBar.addView(prevMonthBtn, new LinearLayout.LayoutParams(dp(context, 44), dp(context, 44)));

        LinearLayout centerSelectors = new LinearLayout(context);
        centerSelectors.setOrientation(LinearLayout.HORIZONTAL);
        centerSelectors.setGravity(Gravity.CENTER);

        TextView monthChip = views.selectorButton(fg, field);
        centerSelectors.addView(monthChip, new LinearLayout.LayoutParams(-2, dp(context, 36), 1f));

        TextView yearChip = views.selectorButton(fg, field);
        LinearLayout.LayoutParams yearLp = new LinearLayout.LayoutParams(-2, dp(context, 36));
        yearLp.setMarginStart(dp(context, 8));
        centerSelectors.addView(yearChip, yearLp);
        navBar.addView(centerSelectors, new LinearLayout.LayoutParams(0, -2, 1));

        ImageButton nextMonthBtn = views.navButton("icon_chevron_right", fg);
        navBar.addView(nextMonthBtn, new LinearLayout.LayoutParams(dp(context, 44), dp(context, 44)));
        calendarScreen.addView(navBar);

        // Weekday header
        LinearLayout weekHeader = new LinearLayout(context);
        weekHeader.setOrientation(LinearLayout.HORIZONTAL);
        weekHeader.setPaddingRelative(dp(context, 12), 0, dp(context, 12), dp(context, 4));
        DayOfWeek[] daysOfWeek = {
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        };
        for (DayOfWeek dow : daysOfWeek) {
            TextView w = text(context, "Meta");
            w.setText(dow.getDisplayName(TextStyle.SHORT_STANDALONE, locale).substring(0, 2));
            w.setTextColor(meta);
            w.setTypeface(w.getTypeface(), Typeface.BOLD);
            w.setGravity(Gravity.CENTER);
            weekHeader.addView(w, new LinearLayout.LayoutParams(0, dp(context, 24), 1f));
        }
        calendarScreen.addView(weekHeader);

        // Fixed 6-row day grid (always 6 x 40dp = 240dp so month transitions never resize the sheet)
        LinearLayout dayGrid = new LinearLayout(context);
        dayGrid.setOrientation(LinearLayout.VERTICAL);
        dayGrid.setPaddingRelative(dp(context, 12), 0, dp(context, 12), dp(context, 8));
        calendarScreen.addView(dayGrid);

        View rule = new View(context);
        rule.setBackgroundColor(line);
        calendarScreen.addView(rule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 1) / 2)));

        // Footer
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 18));

        if (current != null) {
            TextView clearBtn = text(context, "Body.Small");
            clearBtn.setText(string(context, "clear_recent"));
            clearBtn.setTextColor(brand);
            clearBtn.setTypeface(clearBtn.getTypeface(), Typeface.BOLD);
            clearBtn.setGravity(Gravity.CENTER);
            clearBtn.setMinHeight(dp(context, 44));
            clearBtn.setPaddingRelative(dp(context, 12), 0, dp(context, 12), 0);
            clearBtn.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
            if (Diagnostics.RECORDING) Diagnostics.watch(clearBtn, "date.clear");
            clearBtn.setOnClickListener(v -> {
                dismiss();
                callback.onDateApplied(null);
            });
            footer.addView(clearBtn);
        }

        footer.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));

        TextView cancelBtn = text(context, "Body.Small");
        cancelBtn.setText(string(context, "cancel"));
        cancelBtn.setTextColor(meta);
        cancelBtn.setTypeface(cancelBtn.getTypeface(), Typeface.BOLD);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setMinHeight(dp(context, 44));
        cancelBtn.setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0);
        cancelBtn.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
        if (Diagnostics.RECORDING) Diagnostics.watch(cancelBtn, "date.cancel");
        cancelBtn.setOnClickListener(v -> {
            dismiss();
            callback.onDateDismissed();
        });
        footer.addView(cancelBtn);

        TextView applyBtn = text(context, "Body.Small");
        applyBtn.setText(string(context, "apply"));
        applyBtn.setTextColor(Color.WHITE);
        applyBtn.setTypeface(applyBtn.getTypeface(), Typeface.BOLD);
        applyBtn.setGravity(Gravity.CENTER);
        applyBtn.setMinHeight(dp(context, 42));
        applyBtn.setPaddingRelative(dp(context, 24), 0, dp(context, 24), 0);
        GradientDrawable applyBg = new GradientDrawable();
        applyBg.setColor(brand);
        applyBg.setCornerRadius(dp(context, 21));
        applyBtn.setBackground(applyBg);
        LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(-2, dp(context, 42));
        applyLp.setMarginStart(dp(context, 8));
        footer.addView(applyBtn, applyLp);
        calendarScreen.addView(footer);

        stage.addView(calendarScreen, new FrameLayout.LayoutParams(-1, -2));

        // ---- Screen 2: Dedicated Month / Year Sub-Screen (fills exact same stage height!) ----
        LinearLayout subScreen = new LinearLayout(context);
        subScreen.setOrientation(LinearLayout.VERTICAL);
        subScreen.setBackgroundColor(surface);
        subScreen.setClickable(true);
        subScreen.setVisibility(View.GONE);

        LinearLayout subHeader = new LinearLayout(context);
        subHeader.setOrientation(LinearLayout.HORIZONTAL);
        subHeader.setGravity(Gravity.CENTER_VERTICAL);
        subHeader.setPaddingRelative(dp(context, 6), dp(context, 2), dp(context, 18), dp(context, 6));

        ImageButton backBtn = views.navButton("icon_arrow_back_24", fg);
        backBtn.setContentDescription(context.getText(string(context, "action_back")));
        subHeader.addView(backBtn, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));

        TextView subTitle = text(context, "Body");
        subTitle.setTypeface(subTitle.getTypeface(), Typeface.BOLD);
        subTitle.setTextColor(fg);
        subHeader.addView(subTitle, new LinearLayout.LayoutParams(0, -2, 1));
        subScreen.addView(subHeader);

        View subRule = new View(context);
        subRule.setBackgroundColor(line);
        subScreen.addView(subRule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 1) / 2)));

        // Months belong to one year at a time. Years are one list.
        LinearLayout subNav = new LinearLayout(context);
        subNav.setOrientation(LinearLayout.HORIZONTAL);
        subNav.setGravity(Gravity.CENTER_VERTICAL);
        subNav.setPaddingRelative(dp(context, 10), dp(context, 12), dp(context, 10), dp(context, 8));

        ImageButton subPrevBtn = views.navButton("icon_chevron_left", fg);
        subNav.addView(subPrevBtn, new LinearLayout.LayoutParams(dp(context, 44), dp(context, 44)));

        TextView subRangeLabel = text(context, "Body");
        subRangeLabel.setTypeface(subRangeLabel.getTypeface(), Typeface.BOLD);
        subRangeLabel.setTextColor(fg);
        subRangeLabel.setGravity(Gravity.CENTER);
        subNav.addView(subRangeLabel, new LinearLayout.LayoutParams(0, -2, 1));

        ImageButton subNextBtn = views.navButton("icon_chevron_right", fg);
        subNav.addView(subNextBtn, new LinearLayout.LayoutParams(dp(context, 44), dp(context, 44)));
        subScreen.addView(subNav);

        LinearLayout subGrid = new LinearLayout(context);
        subGrid.setOrientation(LinearLayout.VERTICAL);
        subGrid.setGravity(Gravity.CENTER_VERTICAL);
        subGrid.setPaddingRelative(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 24));
        ScrollView subScroll = new ScrollView(context);
        subScroll.setFillViewport(true);
        subScroll.setVerticalFadingEdgeEnabled(true);
        subScroll.addView(subGrid, new FrameLayout.LayoutParams(-1, -2));
        subScreen.addView(subScroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        // MATCH_PARENT height ensures subScreen always matches calendarScreen's exact measured height!
        stage.addView(subScreen, new FrameLayout.LayoutParams(-1, -1));

        final Runnable[] render = new Runnable[1];
        final Runnable returnToCalendar = () -> {
            screen[0] = Screen.CALENDAR;
            render[0].run();
        };
        if (Diagnostics.RECORDING) Diagnostics.watch(backBtn, "date.back");
        backBtn.setOnClickListener(v -> returnToCalendar.run());

        onBackAction = () -> {
            if (screen[0] != Screen.CALENDAR) {
                returnToCalendar.run();
            } else {
                dismiss();
                callback.onDateDismissed();
            }
        };

        render[0] = () -> {
            boolean onSub = screen[0] != Screen.CALENDAR;
            // Keep calendarScreen INVISIBLE (not GONE) when on subScreen so stage height stays 100% locked!
            calendarScreen.setVisibility(onSub ? View.INVISIBLE : View.VISIBLE);
            subScreen.setVisibility(onSub ? View.VISIBLE : View.GONE);

            if (onSub) {
                subGrid.removeAllViews();
                boolean years = screen[0] == Screen.YEARS;
                int year = shownMonth[0].getYear();
                subNav.setVisibility(years ? View.GONE : View.VISIBLE);
                subTitle.setText(string(context, years ? "select_year" : "select_month"));
                subRangeLabel.setText(String.valueOf(year));
                enable(subPrevBtn, year > first.getYear());
                enable(subNextBtn, year < last.getYear());

                int choices = years ? last.getYear() - first.getYear() + 1 : 12;
                LinearLayout row = null;
                for (int i = 0; i < choices; i++) {
                    if (i % 3 == 0) {
                        row = new LinearLayout(context);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        // An unfinished last row keeps its cells in the same columns.
                        row.setWeightSum(3f);
                        subGrid.addView(row);
                    }
                    YearMonth target = years ? YearMonth.of(first.getYear() + i, shownMonth[0].getMonth())
                            : YearMonth.of(year, i + 1);
                    boolean outside = !years && (target.isBefore(first) || target.isAfter(last));
                    boolean chosen = target.equals(shownMonth[0]);
                    TextView cell = views.gridChoiceCell(years ? String.valueOf(target.getYear())
                            : target.getMonth().getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                            chosen, outside, brand, fg, field);
                    if (!outside) {
                        if (Diagnostics.RECORDING) Diagnostics.watch(cell, "date.day");
                        cell.setOnClickListener(v -> {
                            shownMonth[0] = clamp(target, first, last);
                            screen[0] = Screen.CALENDAR;
                            render[0].run();
                        });
                    }
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(context, 52), 1f);
                    lp.setMargins(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6));
                    row.addView(cell, lp);
                    if (chosen) {
                        View shown = row;
                        subScroll.post(() -> subScroll.scrollTo(0,
                                shown.getTop() - (subScroll.getHeight() - shown.getHeight()) / 2));
                    }
                }
                return;
            }

            // Render Main Calendar Screen
            for (int i = 0; i < allModes.length; i++) {
                boolean active = allModes[i] == sel.mode;
                TextView btn = modeButtons[i];
                if (active) {
                    GradientDrawable activeBg = new GradientDrawable();
                    activeBg.setColor(brand);
                    activeBg.setCornerRadius(dp(context, 17));
                    btn.setBackground(activeBg);
                    btn.setTextColor(Color.WHITE);
                } else {
                    btn.setBackground(null);
                    btn.setTextColor(meta);
                }
            }

            if (sel.mode == Mode.BETWEEN) {
                if (sel.primary == null) statusView.setText(string(context, "pick_start"));
                else if (sel.secondary == null) {
                    statusView.setText(formatDate(sel.primary, locale) + " → "
                            + context.getString(string(context, "select_end_date")));
                } else {
                    statusView.setText(formatDate(sel.primary, locale) + " → " + formatDate(sel.secondary, locale));
                }
            } else if (sel.primary == null) {
                statusView.setText(string(context, "pick_day"));
            } else {
                String pfx = context.getString(string(context,
                        sel.mode == Mode.BEFORE ? "before" : (sel.mode == Mode.AFTER ? "after" : "on")));
                statusView.setText(pfx + " " + formatDate(sel.primary, locale)
                        + (sel.mode == Mode.ON && sel.picked.size() > 1 ? " +" + (sel.picked.size() - 1) : ""));
            }

            boolean canApply = sel.primary != null;
            applyBtn.setEnabled(canApply);
            applyBtn.setAlpha(canApply ? 1f : 0.4f);

            String monthName = shownMonth[0].getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale);
            monthChip.setText(monthName);
            yearChip.setText(String.valueOf(shownMonth[0].getYear()));

            enable(prevMonthBtn, shownMonth[0].isAfter(first));
            enable(nextMonthBtn, shownMonth[0].isBefore(last));

            dayGrid.removeAllViews();
            LocalDate firstOfMonth = shownMonth[0].atDay(1);
            int startOffset = firstOfMonth.getDayOfWeek().getValue() % 7;
            int daysInMonth = shownMonth[0].lengthOfMonth();
            int dayNum = 1 - startOffset;

            // Always render all 6 week rows so sheet height stays strictly identical across every month!
            for (int r = 0; r < 6; r++) {
                LinearLayout weekRow = new LinearLayout(context);
                weekRow.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < 7; c++, dayNum++) {
                    FrameLayout cell = new FrameLayout(context);
                    if (dayNum >= 1 && dayNum <= daysInMonth) {
                        LocalDate cellDate = shownMonth[0].atDay(dayNum);
                        boolean outside = cellDate.isAfter(latest) || cellDate.isBefore(earliest);
                        boolean isEndpoint = sel.endpoint(cellDate);
                        boolean isInRange = sel.inRange(cellDate, outside);
                        boolean isToday = cellDate.equals(today);

                        if (isInRange) {
                            View band = new View(context);
                            band.setBackgroundColor(brandSoft);
                            cell.addView(band, new FrameLayout.LayoutParams(-1, dp(context, 34), Gravity.CENTER));
                        }

                        TextView dayView = text(context, "Body.Small");
                        dayView.setText(String.valueOf(dayNum));
                        dayView.setGravity(Gravity.CENTER);
                        if (isEndpoint) {
                            GradientDrawable circle = new GradientDrawable();
                            circle.setShape(GradientDrawable.OVAL);
                            circle.setColor(brand);
                            dayView.setBackground(circle);
                            dayView.setTextColor(Color.WHITE);
                            dayView.setTypeface(dayView.getTypeface(), Typeface.BOLD);
                        } else if (isToday) {
                            GradientDrawable ring = new GradientDrawable();
                            ring.setShape(GradientDrawable.OVAL);
                            ring.setColor(Color.TRANSPARENT);
                            ring.setStroke(dp(context, 1), brand);
                            dayView.setBackground(ring);
                            dayView.setTextColor(brand);
                            dayView.setTypeface(dayView.getTypeface(), Typeface.BOLD);
                        } else {
                            dayView.setTextColor(fg);
                            if (outside) dayView.setAlpha(0.28f);
                        }
                        cell.addView(dayView, new FrameLayout.LayoutParams(dp(context, 34), dp(context, 34), Gravity.CENTER));

                        if (!outside) {
                            cell.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackgroundBorderless));
                            if (Diagnostics.RECORDING) Diagnostics.watch(cell, "date.period");
                            cell.setOnClickListener(v -> {
                                sel.tap(cellDate);
                                render[0].run();
                            });
                        }
                    }
                    weekRow.addView(cell, new LinearLayout.LayoutParams(0, dp(context, 40), 1f));
                }
                dayGrid.addView(weekRow);
            }
        };

        for (int i = 0; i < allModes.length; i++) {
            final Mode target = allModes[i];
            TextView btn = text(context, "Meta");
            btn.setText(string(context, modeKeys[i]));
            btn.setTypeface(btn.getTypeface(), Typeface.BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            if (Diagnostics.RECORDING) Diagnostics.watch(btn, "date.shortcut");
            btn.setOnClickListener(v -> {
                sel.switchTo(target);
                render[0].run();
            });
            modeButtons[i] = btn;
            modeRow.addView(btn, new LinearLayout.LayoutParams(0, -1, 1f));
        }

        views.addPresetChip(presetsRow, context.getString(string(context, "today")), field, fg, () -> {
            dismiss();
            callback.onDateApplied(Choice.between(today, today));
        });
        views.addPresetChip(presetsRow, context.getString(string(context, "yesterday")), field, fg, () -> {
            dismiss();
            callback.onDateApplied(Choice.between(today.minusDays(1), today.minusDays(1)));
        });
        views.addPresetChip(presetsRow, context.getString(string(context, "last_7_days")), field, fg, () -> {
            dismiss();
            callback.onDateApplied(Choice.between(today.minusDays(6), today));
        });
        views.addPresetChip(presetsRow, context.getString(string(context, "last_30_days")), field, fg, () -> {
            dismiss();
            callback.onDateApplied(Choice.between(today.minusDays(29), today));
        });

        if (Diagnostics.RECORDING) Diagnostics.watch(monthChip, "date.month");
        monthChip.setOnClickListener(v -> {
            screen[0] = Screen.MONTHS;
            render[0].run();
        });
        if (Diagnostics.RECORDING) Diagnostics.watch(yearChip, "date.year");
        yearChip.setOnClickListener(v -> {
            screen[0] = Screen.YEARS;
            render[0].run();
        });

        if (Diagnostics.RECORDING) Diagnostics.watch(prevMonthBtn, "date.previous");
        prevMonthBtn.setOnClickListener(v -> {
            shownMonth[0] = clamp(shownMonth[0].minusMonths(1), first, last);
            render[0].run();
        });
        if (Diagnostics.RECORDING) Diagnostics.watch(nextMonthBtn, "date.next");
        nextMonthBtn.setOnClickListener(v -> {
            shownMonth[0] = clamp(shownMonth[0].plusMonths(1), first, last);
            render[0].run();
        });
        if (Diagnostics.RECORDING) Diagnostics.watch(subPrevBtn, "date.periodPrevious");
        subPrevBtn.setOnClickListener(v -> {
            shownMonth[0] = clamp(shownMonth[0].minusYears(1), first, last);
            render[0].run();
        });
        if (Diagnostics.RECORDING) Diagnostics.watch(subNextBtn, "date.periodNext");
        subNextBtn.setOnClickListener(v -> {
            shownMonth[0] = clamp(shownMonth[0].plusYears(1), first, last);
            render[0].run();
        });

        if (Diagnostics.RECORDING) Diagnostics.watch(applyBtn, "date.apply");
        applyBtn.setOnClickListener(v -> {
            Choice choice = sel.choice();
            if (choice == null) return;
            dismiss();
            callback.onDateApplied(choice);
        });

        render[0].run();

        scrim.addView(sheet, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        overlayHost.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        sheet.setTranslationY(dp(context, 260));
        sheet.animate().translationY(0f).setDuration(220)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    static YearMonth clamp(YearMonth month, YearMonth first, YearMonth last) {
        return month.isBefore(first) ? first : month.isAfter(last) ? last : month;
    }

    private static void enable(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.28f);
    }

    private static String formatDate(LocalDate date, Locale locale) {
        String pattern = date.getYear() != LocalDate.now().getYear() ? "MMM d, yyyy" : "MMM d";
        return date.format(DateTimeFormatter.ofPattern(pattern, locale));
    }
}
