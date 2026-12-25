/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RemoteViews;

import java.text.DateFormatSymbols;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons.Icon;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes.SegPos;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes.ShapeType;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Countdown;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Event;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Row;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Unit;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets.Kind;

/**
 * Draws one widget. Launchers reuse views between updates, so every state is set both ways.
 * Colours are {@code {light, dark}} pairs, see {@link #tint}.
 */
public final class TdtuWidgetRenderer {

    private static final int PADDING_DP = 12; // 6 on each side
    private static final int HEADER_DP = 48;
    private static final int WEEKDAYS_DP = 20;
    private static final int MIN_CELL_DP = 22;
    private static final int BAR_DP = 15;
    private static final int PREVIEW_ROWS = 8;
    private static final int[] TITLE_SP = {14, 16, 18, 20};
    private static final int[] SUB_SP = {12, 14, 14, 16};

    private static final Map<String, Integer> RES_IDS = new ConcurrentHashMap<>();
    private static final Map<String, Bitmap> SHAPES = new ConcurrentHashMap<>();

    private final Context ctx;
    private final Kind kind;
    private final int widgetId;
    private final TdtuWidgetOptions options;
    private final ScheduleSnapshot snapshot;
    private final int width;
    private final int height;
    private final boolean preview;

    private final String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
    private final int now = TdtuM3eModels.currentMinutesOfDayVietnam();
    private final Map<String, String> subjectColors =
            TdtuScheduleAnalytics.parseSubjectColorMap(TdtuRuntimeConfig.m3eSubjectColors);

    private final M3eColorScheme light;
    private final M3eColorScheme dark;
    private final int[] fill;
    private final int[] card;
    private final int[] onCard;
    private final int[] onCardDim;
    /** Text straight on the widget background. */
    private final int[] onFill;
    private final int[] onFillDim;
    private final int[] primary;
    private final int[] onPrimary;
    private final boolean transparent;
    private final boolean classic;

    public static RemoteViews render(
            Context ctx, Kind kind, int id, TdtuWidgetOptions options, ScheduleSnapshot snapshot,
            int wDp, int hDp, boolean preview
    ) {
        return new TdtuWidgetRenderer(ctx, kind, id, options, snapshot, wDp, hDp, preview).frame();
    }

    TdtuWidgetRenderer(
            Context ctx, Kind kind, int id, TdtuWidgetOptions options, ScheduleSnapshot snapshot,
            int wDp, int hDp, boolean preview
    ) {
        this.ctx = ctx;
        this.kind = kind;
        this.widgetId = id;
        this.options = options;
        this.snapshot = snapshot;
        this.width = wDp;
        this.height = hDp;
        this.preview = preview;

        String palette = TdtuRuntimeConfig.m3eColorScheme;
        M3eColorScheme day = M3eColorScheme.resolve(ctx, palette, M3eColorScheme.MODE_LIGHT, false);
        M3eColorScheme night = M3eColorScheme.resolve(ctx, palette, M3eColorScheme.MODE_DARK, false);
        String mode = "app".equals(options.theme) ? TdtuRuntimeConfig.m3eThemeMode : options.theme;
        light = M3eColorScheme.MODE_DARK.equals(mode) ? night : day;
        dark = M3eColorScheme.MODE_LIGHT.equals(mode) ? day : night;

        transparent = "transparent".equals(options.background);
        classic = kind == Kind.AGENDA && "classic".equals(options.style);
        boolean tinted = "tinted".equals(options.background);
        fill = pair(fill(light, tinted), fill(dark, tinted));
        card = pair(card(light, tinted), card(dark, tinted));
        onCard = pair(light.onSurface, dark.onSurface);
        onCardDim = pair(light.onSurfaceVariant, dark.onSurfaceVariant);
        if (classic && options.invertText && !transparent) {
            M3eColorScheme lightText = light == day ? night : day;
            M3eColorScheme darkText = dark == day ? night : day;
            onFill = pair(lightText.onSurface, darkText.onSurface);
            onFillDim = pair(lightText.onSurfaceVariant, darkText.onSurfaceVariant);
        } else {
            onFill = onCard;
            onFillDim = onCardDim;
        }
        primary = pair(light.primary, dark.primary);
        onPrimary = pair(light.onPrimary, dark.onPrimary);
    }

    private static int[] pair(int light, int dark) {
        return new int[]{light, dark};
    }

    private static int fill(M3eColorScheme scheme, boolean tinted) {
        return tinted
                ? M3eColorScheme.blendArgb(scheme.surfaceContainerLow, scheme.primaryContainer,
                        scheme.isDark ? .2f : .45f)
                : scheme.surfaceContainerLow;
    }

    /** Lighter than a tinted background in both modes; plain grey would look disabled on it. */
    private static int card(M3eColorScheme scheme, boolean tinted) {
        if (!tinted) {
            return scheme.surfaceContainerHigh;
        }
        return scheme.isDark
                ? M3eColorScheme.blendArgb(scheme.surfaceContainerHigh, scheme.primaryContainer, .3f)
                : M3eColorScheme.blendArgb(scheme.surface, scheme.primaryContainer, .12f);
    }

    // ---- frame ----

    private RemoteViews frame() {
        RemoteViews frame = layout("frame");
        show(frame, "bg", !transparent);
        tint(frame, id("bg"), "setColorFilter", fill);
        frame.setInt(id("bg"), "setImageAlpha", options.opacity * 255 / 100);
        frame.removeAllViews(id("side"));
        frame.removeAllViews(id("slot_top"));
        frame.removeAllViews(id("slot_bottom"));
        frame.removeAllViews(id("content"));

        List<Row> rows = rows();
        Event next = kind == Kind.COUNTDOWN && hasData()
                ? TdtuWidgetLogic.countdownEvent(snapshot, today, now, options)
                : null;
        String message = null;
        PendingIntent tap = null;
        if (!snapshot.signedIn) {
            message = TdtuM3eStrings.get("widget_sign_in");
            tap = TdtuWidgets.openApp(ctx);
        } else if (!hasData()) {
            message = TdtuM3eStrings.get("widget_no_data");
            tap = TdtuWidgets.action(ctx, TdtuWidgets.ACTION_REFRESH, widgetId, 0);
        } else if (kind == Kind.AGENDA ? rows.isEmpty() : kind == Kind.COUNTDOWN && next == null) {
            message = TdtuM3eStrings.get("widget_empty");
            tap = TdtuWidgets.openSchedule(ctx, today, false);
        }

        show(frame, "message", message != null);
        show(frame, "message_bg", message != null && transparent);
        text(frame, "message", message, onFill);
        tint(frame, id("message_bg"), "setColorFilter", card);
        // 14sp lines of about 19dp, less the 8dp padding of the message.
        frame.setInt(id("message"), "setMaxLines",
                Math.max(1, Math.min(3, (height - PADDING_DP - 8) / 19)));
        click(frame, android.R.id.background, message, tap);

        boolean list = kind.hasList() && message == null && !preview;
        frame.removeAllViews(id("list_slot"));
        show(frame, "content", message == null && !list);
        show(frame, "side", kind == Kind.TODAY && message == null);
        if (list) {
            // A list keeps its old rows until new ones arrive, so each student gets a list of
            // their own. The action is part of the adapter's identity, extras are not.
            int account = TdtuM3eSession.getAccountCacheScope().hashCode();
            RemoteViews listView = layout("list");
            Intent rowsIntent = new Intent(ctx, TdtuWidgetListService.class)
                    .setAction(widgetId + ":" + height + ":" + account)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    .putExtra(TdtuWidgetListService.EXTRA_HEIGHT, height);
            if (Build.VERSION.SDK_INT >= 31) {
                // Same id = same view, which keeps the scroll position.
                frame.addStableView(id("list_slot"), listView, account);
            } else {
                frame.addView(id("list_slot"), listView);
            }
            // Android only takes an adapter from the root, so not from listView.
            frame.setRemoteAdapter(id("list"), rowsIntent);
            frame.setPendingIntentTemplate(id("list"), TdtuWidgets.listTemplate(ctx));
        }
        if (!hasData()) {
            return frame;
        }

        switch (kind) {
            case AGENDA:
                if (!"hidden".equals(options.header)) {
                    int month = TdtuWidgetLogic.monthIndex(today);
                    String title = options.showMonth
                            ? monthName(month, false) : TdtuM3eStrings.get(kind.nameKey);
                    frame.addView(id("bottom".equals(options.header) ? "slot_bottom" : "slot_top"),
                            header(title, today, false));
                }
                addPreviewRows(frame, rows);
                break;
            case TODAY:
                frame.addView(id("side"), tile(today, options.showMonth, View.GONE));
                addPreviewRows(frame, rows);
                break;
            case MONTH:
                addMonth(frame);
                break;
            case WEEK:
                frame.addView(id("content"), week());
                break;
            case COUNTDOWN:
                if (next != null) {
                    frame.addView(id("content"), countdown(next));
                }
                break;
        }
        return frame;
    }

    private boolean hasData() {
        return snapshot.signedIn && (snapshot.timetable != null
                || (!"classes".equals(options.content) && !snapshot.exams.isEmpty()));
    }

    private void addPreviewRows(RemoteViews frame, List<Row> rows) {
        if (preview) {
            for (Row row : rows.subList(0, Math.min(PREVIEW_ROWS, rows.size()))) {
                frame.addView(id("content"), row(row));
            }
        }
    }

    /** Title and refresh; {@code month} adds previous, today and next. */
    private RemoteViews header(String title, String titleDate, boolean month) {
        RemoteViews header = layout("header");
        text(header, "title", title, onFill);
        pill(header, "title_bg", true);
        click(header, id("title_box"), title, TdtuWidgets.openSchedule(ctx, titleDate, false));

        button(header, "prev", month, "widget_prev_month", TdtuWidgets.ACTION_MONTH, -1);
        button(header, "today", month && width - PADDING_DP >= 180,
                "widget_this_month", TdtuWidgets.ACTION_MONTH, 0);
        button(header, "next", month, "widget_next_month", TdtuWidgets.ACTION_MONTH, 1);
        button(header, "refresh", !month || width >= 290,
                "widget_refresh", TdtuWidgets.ACTION_REFRESH, 0);
        icon(header, "prev_icon", Icon.CHEVRON_RIGHT, 20, onCard);
        icon(header, "next_icon", Icon.CHEVRON_RIGHT, 20, onCard);
        icon(header, "refresh_icon", Icon.REFRESH, 20, onCard);
        text(header, "today_text", dayOfMonth(today), onCard);
        return header;
    }

    private void button(
            RemoteViews header, String name, boolean visible, String labelKey, String action, int delta
    ) {
        show(header, name, visible);
        tint(header, id(name + "_bg"), "setColorFilter", card);
        click(header, id(name), TdtuM3eStrings.get(labelKey),
                TdtuWidgets.action(ctx, action, widgetId, delta));
    }

    // ---- list rows ----

    /** Agenda or Today rows; empty for other kinds and without data. */
    List<Row> rows() {
        if (!kind.hasList() || !hasData()) {
            return Collections.emptyList();
        }
        return kind == Kind.AGENDA
                ? TdtuWidgetLogic.agendaRows(snapshot, today, now, options)
                : TdtuWidgetLogic.todayRows(snapshot, today, now, options);
    }

    RemoteViews row(Row row) {
        return row.type == Row.Type.LABEL ? label(row) : card(row);
    }

    private RemoteViews label(Row row) {
        RemoteViews label = layout("label");
        String text = kind == Kind.TODAY
                ? TdtuM3eStrings.get("widget_nothing_left")
                : dayName(row.dateIso, row.monthLabelIso != null);
        text(label, "label_text", text, onFill);
        textSize(label, "label_text", subSp());
        pill(label, "label_text_bg", true);
        show(label, "rule", classic);
        tint(label, id("rule"), "setColorFilter", onFillDim);
        rowClick(label, id("label"), text, row.dateIso, false);
        return label;
    }

    private RemoteViews card(Row row) {
        RemoteViews view = layout("row");
        Event event = row.event;
        boolean dim = row.dimmed || event == null;

        text(view, "month", row.monthLabelIso == null
                ? "" : monthName(TdtuWidgetLogic.monthIndex(row.monthLabelIso), false), onFill);
        show(view, "month", row.monthLabelIso != null);
        pill(view, "month_bg", row.monthLabelIso != null);
        gutter(view, row);

        int[] background = card;
        int[] foreground = classic
                ? (dim ? onFillDim : onFill)
                : (dim ? onCardDim : onCard);
        if (!classic && !dim && !row.quiet) {
            background = container(event);
            foreground = onContainer(event);
        }
        show(view, "card_bg", !classic);
        view.setImageViewResource(id("card_bg"), res("drawable", shape(row.pos)));
        tint(view, id("card_bg"), "setColorFilter", background);
        show(view, "stripe", classic && event != null);
        if (event != null) {
            tint(view, id("stripe"), "setColorFilter", dim ? onFillDim : accent(event));
        }

        // A quiet card shares the widget with a label of one line and 12dp of padding.
        boolean compact = compact() || (row.quiet && height - PADDING_DP
                < 12 + 1.35f * fontScale() * subSp() + cardHeight(false));
        String sub = "";
        CharSequence title;
        String description;
        if (event == null) {
            title = row.type == Row.Type.PLACEHOLDER
                    ? TdtuM3eStrings.get("widget_nothing_left")
                    : TdtuM3eStrings.get("widget_empty_day");
            description = dayName(row.dateIso, true) + ": " + title;
        } else {
            String makeup = isMakeup(event) ? TdtuM3eStrings.get("widget_makeup") : "";
            String tomorrow = row.quiet ? TdtuM3eStrings.get("tomorrow") : "";
            sub = join(" · ", tomorrow, times(event), event.room, makeup);
            title = strike(event, compact
                    ? join(" · ", tomorrow, (event.startTime + " " + event.title).trim(), makeup)
                    : event.title);
            description = dayName(row.dateIso, true) + ": " + describe(event);
        }
        text(view, "title", title, foreground);
        textSize(view, "title", TITLE_SP[sizeIndex()]);
        text(view, "sub", sub, foreground);
        textSize(view, "sub", subSp());
        show(view, "sub", !compact && !sub.isEmpty());

        int vertical = px(compact ? 4 : 8);
        view.setViewPadding(id("text"), px(14), vertical, px(14), vertical);
        // 2dp between the cards of a day, more after its last one.
        boolean dayEnds = kind == Kind.AGENDA
                && (row.pos == SegPos.SINGLE || row.pos == SegPos.BOTTOM);
        view.setViewPadding(id("row"), 0, 0, 0, px(!dayEnds ? 2 : compact ? 4 : 6));
        if (Build.VERSION.SDK_INT >= 31) {
            // Whole cards fill a Today widget, instead of a cut one at its bottom. Quiet cards
            // stay low, since they share the widget with a label.
            if (kind == Kind.TODAY && !row.quiet) {
                view.setViewLayoutHeight(id("card"), todayCardHeight(), TypedValue.COMPLEX_UNIT_DIP);
            } else {
                view.setViewLayoutHeight(id("card"), ViewGroup.LayoutParams.MATCH_PARENT,
                        TypedValue.COMPLEX_UNIT_PX);
            }
        }
        rowClick(view, id("row"), description, row.dateIso, event != null && event.exam);
        return view;
    }

    private void gutter(RemoteViews view, Row row) {
        boolean visible = kind == Kind.AGENDA && !classic && "side".equals(options.dayLabels);
        boolean isToday = row.dateIso.equals(today);
        show(view, "gutter", visible);
        show(view, "gutter_date", row.firstOfDay);
        show(view, "gutter_bg", row.firstOfDay && (isToday || transparent));
        if (isToday) {
            view.setImageViewBitmap(id("gutter_bg"), shape(ShapeType.COOKIE_7, 48));
        } else {
            view.setImageViewResource(id("gutter_bg"), res("drawable", "cell"));
        }
        tint(view, id("gutter_bg"), "setColorFilter", isToday ? primary : card);
        text(view, "weekday", weekday(row.dateIso), isToday ? onPrimary : onFillDim);
        text(view, "day", dayOfMonth(row.dateIso), isToday ? onPrimary : onFill);
    }

    /** One line per event: chosen for Agenda, forced on a Today widget too low for two. */
    private boolean compact() {
        if (kind == Kind.AGENDA) {
            return "compact".equals(options.density);
        }
        return height - PADDING_DP < cardHeight(false) + 2;
    }

    /** What a card needs for its text, in dp. */
    private float cardHeight(boolean compact) {
        float title = 1.35f * fontScale() * TITLE_SP[sizeIndex()];
        return compact ? 8 + title : 16 + title + 1.35f * fontScale() * subSp();
    }

    private float todayCardHeight() {
        int room = height - PADDING_DP;
        int cards = Math.max(1, (int) (room / (cardHeight(compact()) + 2)));
        return (room + 2f) / cards - 2; // The gap below the last card may fall outside.
    }

    private float fontScale() {
        return ctx.getResources().getConfiguration().fontScale;
    }

    private int sizeIndex() {
        return Arrays.asList(TdtuWidgetOptions.TEXT_SIZES).indexOf(options.textSize);
    }

    private int subSp() {
        return SUB_SP[sizeIndex()];
    }

    private static String shape(SegPos pos) {
        switch (pos) {
            case TOP:
                return "top";
            case MIDDLE:
                return "middle";
            case BOTTOM:
                return "bottom";
            default:
                return "single";
        }
    }

    // ---- month ----

    private void addMonth(RemoteViews frame) {
        int current = TdtuWidgetLogic.monthIndex(today);
        int shown = preview ? current : TdtuWidgets.shownMonth(ctx, widgetId, current);
        List<String> days = TdtuWidgetLogic.monthDays(shown);
        int weeks = days.size() / 7;
        int grid = height - PADDING_DP - WEEKDAYS_DP;
        int cell = (grid - HEADER_DP) / weeks;
        // Away from the current month the header stays, being the only way back.
        if (cell >= MIN_CELL_DP || shown != current) {
            String first = today;
            for (int i = 0; shown != current && i < 7; i++) {
                if (days.get(i).endsWith("-01")) {
                    first = days.get(i);
                }
            }
            String title = shown / 12 == current / 12
                    ? monthName(shown, false) : monthName(shown, true) + " " + shown / 12;
            frame.addView(id("slot_top"), header(title, first, true));
        } else {
            cell = grid / weeks;
        }
        int bars = Math.max(0, Math.min(3, (cell - MIN_CELL_DP) / BAR_DP));

        RemoteViews names = layout("weekdays");
        plate(names, id("weekdays"), "pill");
        for (int i = 0; i < 7; i++) {
            RemoteViews name = layout("weekday");
            text(name, "weekday", weekday(days.get(i)), onFillDim);
            names.addView(id("weekdays"), name);
        }
        frame.addView(id("content"), names);
        for (int w = 0; w < weeks; w++) {
            RemoteViews week = layout("week");
            for (int d = 0; d < 7; d++) {
                String iso = days.get(w * 7 + d);
                week.addView(id("week"), cell(iso, TdtuWidgetLogic.monthIndex(iso) == shown, bars));
            }
            frame.addView(id("content"), week);
        }
    }

    private RemoteViews cell(String iso, boolean inMonth, int bars) {
        RemoteViews cell = layout("cell");
        List<Event> events = TdtuWidgetLogic.eventsOn(snapshot, iso, options);
        boolean isToday = iso.equals(today);
        show(cell, "cell_bg", inMonth || transparent);
        tint(cell, id("cell_bg"), "setColorFilter", card);
        show(cell, "number_bg", isToday);
        if (isToday) {
            cell.setImageViewBitmap(id("number_bg"), shape(ShapeType.COOKIE_9, 20));
            tint(cell, id("number_bg"), "setColorFilter", primary);
        }
        // Without room for bars, the number's colour is what marks a day with events.
        text(cell, "number", dayOfMonth(iso), isToday ? onPrimary
                : bars == 0 && !events.isEmpty() ? primary : inMonth ? onCard : onCardDim);

        int shown = events.size() <= bars ? events.size() : Math.max(0, bars - 1);
        for (int i = 1; i <= 3; i++) {
            show(cell, "bar_" + i, i <= shown);
            if (i <= shown) {
                Event event = events.get(i - 1);
                tint(cell, id("bar_bg_" + i), "setColorFilter", container(event));
                text(cell, "bar_text_" + i, strike(event, event.title), onContainer(event));
            }
        }
        boolean more = bars > 0 && events.size() > shown;
        show(cell, "more", more);
        text(cell, "more", more ? "+" + (events.size() - shown) : "", onCardDim);
        dayClick(cell, id("cell"), iso, events);
        return cell;
    }

    // ---- day tiles ----

    private RemoteViews week() {
        RemoteViews week = layout("week");
        int weekday = TdtuTodayScheduleEngine.isoDateToTdtuThu(today) - 2;
        for (int i = 0; i < 7; i++) {
            String iso = TdtuM3eModels.addDaysToIsoDate(today, i - weekday);
            // Missing parts keep their space, so the numbers of all days line up.
            week.addView(id("week"), tile(iso,
                    options.showMonth && (i == 0 || iso.endsWith("-01")), View.INVISIBLE));
        }
        return week;
    }

    private RemoteViews tile(String iso, boolean showMonth, int missing) {
        RemoteViews tile = layout("tile");
        List<Event> events = TdtuWidgetLogic.eventsOn(snapshot, iso, options);
        boolean isToday = iso.equals(today);
        int room = height - PADDING_DP;
        // Weekday, number and month at 10, 16 and 9sp, then the dots.
        boolean tall = room >= 7 + 42 * fontScale();
        int[] dim = isToday ? onPrimary : onCardDim;
        tile.setImageViewResource(id("tile_bg"), res("drawable", isToday ? "single" : "cell"));
        tint(tile, id("tile_bg"), "setColorFilter", isToday ? primary : card);
        text(tile, "weekday", weekday(iso), dim);
        show(tile, "weekday", room >= 30);
        text(tile, "number", dayOfMonth(iso), isToday ? onPrimary : onCard);
        text(tile, "month", monthName(TdtuWidgetLogic.monthIndex(iso), true), dim);
        tile.setViewVisibility(id("month"), !tall || !options.showMonth
                ? View.GONE : showMonth ? View.VISIBLE : missing);
        tile.setViewVisibility(id("dots"), !tall
                ? View.GONE : !events.isEmpty() ? View.VISIBLE : missing);
        for (int i = 1; i <= 3; i++) {
            show(tile, "dot_" + i, i == 1 || i <= events.size()); // The first one holds the height.
            if (i <= events.size()) {
                tint(tile, id("dot_" + i), "setColorFilter", isToday ? onPrimary : accent(events.get(i - 1)));
            }
        }
        dayClick(tile, id("tile"), iso, events);
        return tile;
    }

    // ---- countdown ----

    private RemoteViews countdown(Event event) {
        RemoteViews view = layout("countdown");
        Countdown c = TdtuWidgetLogic.countdown(event, today, now);
        plate(view, id("countdown"), "single");
        show(view, "badge", height >= 56 && width >= 170 * fontScale()); // The time left matters more.
        view.setImageViewBitmap(id("badge_bg"), shape(ShapeType.COOKIE_7, 44));
        tint(view, id("badge_bg"), "setColorFilter",
                event.exam ? pair(light.tertiary, dark.tertiary) : primary);
        icon(view, "badge_icon", event.exam ? Icon.EXAM : Icon.CLOCK, 22,
                event.exam ? pair(light.onTertiary, dark.onTertiary) : onPrimary);

        boolean clock = c.unit == Unit.CLOCK && Build.VERSION.SDK_INT >= 24;
        String value;
        if (c.unit == Unit.DAYS) {
            value = c.amount == 1
                    ? TdtuM3eStrings.get("tomorrow") : TdtuM3eStrings.format("widget_in_days", c.amount);
        } else if (c.unit == Unit.HOURS) {
            value = TdtuM3eStrings.format(c.running ? "widget_ends_hours" : "widget_in_hours", c.amount);
        } else if (clock) {
            value = TdtuM3eStrings.get(c.running ? "widget_ends_soon" : "widget_starts_soon");
        } else {
            value = TdtuM3eStrings.format(c.running ? "today_minutes_left" : "widget_in_minutes", c.amount);
        }
        String details = join(" · ", times(event), event.room,
                isMakeup(event) ? TdtuM3eStrings.get("widget_makeup") : "");
        // One short line: the value already says "tomorrow" or how many hours are left.
        String when = c.unit == Unit.DAYS && c.amount > 1
                ? join(" · ", weekday(event.dateIso) + ", " + dayOfMonth(event.dateIso) + " "
                        + monthName(TdtuWidgetLogic.monthIndex(event.dateIso), true),
                        event.startTime, event.room)
                : details;
        int room = height - PADDING_DP;
        text(view, "title", event.title, onCardDim);
        show(view, "title", room >= 50);
        text(view, "value", value, onCard);
        text(view, "when", when, onCardDim);
        show(view, "when", room >= 70);

        show(view, "clock", clock);
        tint(view, id("clock"), "setTextColor", onCard);
        if (Build.VERSION.SDK_INT >= 24) {
            view.setChronometerCountDown(id("clock"), true);
        }
        view.setChronometer(id("clock"), SystemClock.elapsedRealtime()
                + vietnamMillis(c.targetIso, c.targetMin) - System.currentTimeMillis(), null, clock);
        click(view, id("countdown"),
                join(", ", event.title, value, dayName(event.dateIso, true), details),
                TdtuWidgets.openSchedule(ctx, event.dateIso, event.exam));
        return view;
    }

    private static long vietnamMillis(String iso, int minuteOfDay) {
        // Vietnam is UTC+7 all year.
        long days = TdtuM3eModels.diffDaysIso("1970-01-01", iso);
        return (days * 24 * 60 + minuteOfDay - 7 * 60) * 60_000L;
    }

    // ---- wording ----

    private static String weekday(String iso) {
        return TdtuM3eStrings.dayShort(TdtuTodayScheduleEngine.isoDateToTdtuThu(iso));
    }

    private static String dayOfMonth(String iso) {
        return String.valueOf(Integer.parseInt(iso.substring(8)));
    }

    private String dayName(String iso, boolean withMonth) {
        int ahead = TdtuM3eModels.diffDaysIso(today, iso);
        String name = ahead == 0 ? TdtuM3eStrings.get("today")
                : ahead == 1 ? TdtuM3eStrings.get("tomorrow")
                : TdtuM3eStrings.dayFull(TdtuTodayScheduleEngine.isoDateToTdtuThu(iso));
        name += ", " + dayOfMonth(iso);
        if (!withMonth) {
            return name;
        }
        String month = monthName(TdtuWidgetLogic.monthIndex(iso), false);
        return name + " " + (TdtuM3eStrings.isVietnamese() ? month.toLowerCase(Locale.ROOT) : month);
    }

    private static String monthName(int index, boolean brief) {
        int month = index % 12;
        if (TdtuM3eStrings.isVietnamese()) {
            return (brief ? "Thg " : "Tháng ") + (month + 1);
        }
        DateFormatSymbols names = DateFormatSymbols.getInstance(Locale.US);
        return (brief ? names.getShortMonths() : names.getMonths())[month];
    }

    private static String times(Event event) {
        return join(" – ", event.startTime, event.startTime.isEmpty() ? "" : event.endTime);
    }

    private static String describe(Event event) {
        return join(", ", event.title, times(event), event.room,
                isAbsent(event) ? TdtuM3eStrings.get("schedule_status_absent") : "",
                isMakeup(event) ? TdtuM3eStrings.get("widget_makeup") : "");
    }

    private static String join(String separator, String... parts) {
        StringBuilder joined = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                joined.append(joined.length() > 0 ? separator : "").append(part);
            }
        }
        return joined.toString();
    }

    private static boolean isMakeup(Event event) {
        return "makeup".equalsIgnoreCase(event.status);
    }

    private static boolean isAbsent(Event event) {
        return "absent".equalsIgnoreCase(event.status);
    }

    private static CharSequence strike(Event event, String text) {
        if (!isAbsent(event)) {
            return text;
        }
        SpannableString struck = new SpannableString(text);
        struck.setSpan(new StrikethroughSpan(), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return struck;
    }

    // ---- event colours ----

    private TdtuScheduleAnalytics.SubjectColorSpec subject(Event event) {
        return TdtuScheduleAnalytics.resolveSubjectColor(event.code, event.title, subjectColors);
    }

    private int[] container(Event event) {
        return event.exam
                ? pair(light.tertiaryContainer, dark.tertiaryContainer)
                : pair(subjectFill(event, light), subjectFill(event, dark));
    }

    /** A little stronger than in the app: the grey and pale ones would vanish in a small chip. */
    private int subjectFill(Event event, M3eColorScheme scheme) {
        TdtuScheduleAnalytics.SubjectColorSpec subject = subject(event);
        return M3eColorScheme.blendArgb(subject.bg(scheme.isDark), subject.dotArgb, .2f);
    }

    private int[] onContainer(Event event) {
        return event.exam
                ? pair(light.onTertiaryContainer, dark.onTertiaryContainer)
                : pair(subject(event).fg(light.isDark), subject(event).fg(dark.isDark));
    }

    /** For stripes and dots, which sit on a neutral colour. */
    private int[] accent(Event event) {
        int subject = subject(event).dotArgb;
        return event.exam ? pair(light.tertiary, dark.tertiary) : pair(subject, subject);
    }

    // ---- RemoteViews helpers; names are ids and layouts without the tdtu_w_ prefix ----

    static int listId(Context ctx) {
        return res(ctx, "id", "list");
    }

    private static int res(Context ctx, String type, String name) {
        String key = type + "/tdtu_w_" + name;
        Integer cached = RES_IDS.get(key);
        if (cached == null) {
            cached = ctx.getResources().getIdentifier("tdtu_w_" + name, type, ctx.getPackageName());
            if (cached == 0) {
                throw new Resources.NotFoundException(key);
            }
            RES_IDS.put(key, cached);
        }
        return cached;
    }

    private int res(String type, String name) {
        return res(ctx, type, name);
    }

    private int id(String name) {
        return res("id", name);
    }

    private RemoteViews layout(String name) {
        return new RemoteViews(ctx.getPackageName(), res("layout", name));
    }

    private int px(int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private void show(RemoteViews views, String name, boolean visible) {
        views.setViewVisibility(id(name), visible ? View.VISIBLE : View.GONE);
    }

    private void text(RemoteViews views, String name, CharSequence text, int[] color) {
        views.setTextViewText(id(name), text);
        tint(views, id(name), "setTextColor", color);
    }

    private void textSize(RemoteViews views, String name, int sp) {
        views.setTextViewTextSize(id(name), TypedValue.COMPLEX_UNIT_SP, sp);
    }

    /** From API 31 the launcher picks the colour itself, so night mode applies without an update. */
    private void tint(RemoteViews views, int viewId, String method, int[] color) {
        if (Build.VERSION.SDK_INT >= 31) {
            views.setColorInt(viewId, method, color[0], color[1]);
        } else {
            views.setInt(viewId, method, color[TdtuRuntimeConfig.isSystemNight(ctx) ? 1 : 0]);
        }
    }

    private void icon(RemoteViews views, String name, Icon icon, int dp, int[] color) {
        views.setImageViewBitmap(id(name),
                ((BitmapDrawable) M3eIcons.get(ctx, icon, dp, Color.WHITE)).getBitmap());
        tint(views, id(name), "setColorFilter", color);
    }

    /** Backing for a text on the widget background; only needed when that is the wallpaper. */
    private void pill(RemoteViews views, String name, boolean textVisible) {
        show(views, name, textVisible && transparent);
        tint(views, id(name), "setColorFilter", card);
    }

    /** As {@link #pill}, for layouts that have no image behind their text. */
    private void plate(RemoteViews views, int viewId, String shape) {
        if (!transparent) {
            views.setInt(viewId, "setBackgroundResource", 0);
        } else if (Build.VERSION.SDK_INT >= 31) {
            views.setInt(viewId, "setBackgroundResource", res("drawable", shape));
            views.setColorStateList(viewId, "setBackgroundTintList",
                    ColorStateList.valueOf(card[0]), ColorStateList.valueOf(card[1]));
        } else {
            tint(views, viewId, "setBackgroundColor", card); // Tints cannot be sent before API 31.
        }
    }

    private void click(RemoteViews views, int viewId, String description, PendingIntent intent) {
        views.setContentDescription(viewId, description);
        views.setOnClickPendingIntent(viewId, preview ? null : intent); // Null clears the click.
    }

    private void dayClick(RemoteViews views, int viewId, String iso, List<Event> events) {
        StringBuilder description = new StringBuilder(dayName(iso, true));
        boolean exams = !events.isEmpty();
        for (Event event : events) {
            description.append(". ").append(describe(event));
            exams &= event.exam;
        }
        click(views, viewId, description.toString(), TdtuWidgets.openSchedule(ctx, iso, exams));
    }

    private void rowClick(RemoteViews views, int viewId, String description, String iso, boolean exams) {
        views.setContentDescription(viewId, description);
        if (!preview) {
            views.setOnClickFillInIntent(viewId, TdtuWidgets.scheduleExtras(new Intent(), iso, exams));
        }
    }

    /** White, to be tinted; drawn once per size. */
    private Bitmap shape(ShapeType type, int dp) {
        int size = px(dp);
        String key = type + ":" + size;
        Bitmap bitmap = SHAPES.get(key);
        if (bitmap == null) {
            bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Path path = new Path();
            M3eShapes.buildMorphedPath(type, type, 0f, new RectF(0, 0, size, size), 0f, path);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.WHITE);
            new Canvas(bitmap).drawPath(path, paint);
            SHAPES.put(key, bitmap);
        }
        return bitmap;
    }
}
