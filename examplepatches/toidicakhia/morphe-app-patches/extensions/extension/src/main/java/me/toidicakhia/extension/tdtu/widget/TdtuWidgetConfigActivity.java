/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Outline;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.ConnectedButtonGroup;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.ExpressiveSwitch;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.SegmentedListContainer;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.SheetOption;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons.Icon;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography.Role;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets.Kind;

/**
 * Settings of one placed widget with a live preview on the wallpaper, which the manifest theme
 * shows through this window. Edits stay in memory until Save.
 */
public final class TdtuWidgetConfigActivity extends Activity {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MAX_CONTENT_DP = 560;
    private static final int EDGE_DP = 16;
    private static final String STATE_OPTIONS = "options";
    /** Sheet value for "no fixed course"; option sheets cannot mark an empty value as selected. */
    private static final String NEXT_EVENT = "*";

    private interface OnValue {
        void set(String value);
    }

    private interface OnFlag {
        void set(boolean value);
    }

    private Kind kind;
    private int widgetId;
    private TdtuWidgetOptions options;
    private M3eColorScheme scheme;
    private boolean landscape;
    /** The student's own cached schedule; null until loaded. */
    private ScheduleSnapshot own;
    /** {@link #own}, or sample data if that has nothing to show. */
    private ScheduleSnapshot shown;

    private PreviewStage stage;
    private TextView previewStatus;
    private SegmentedListContainer appearance;
    private SegmentedListContainer content;
    /** All rows of each list in order, also those not shown now. */
    private List<View> appearanceRows;
    private List<View> contentRows;
    private View opacityRow;
    private View dayLabelsRow;
    private View invertRow;
    private View hideAbsentRow;
    private View targetRow;
    private Dialog sheet;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        widgetId = getIntent().getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        setResult(RESULT_CANCELED, result());
        kind = TdtuWidgets.kindOf(this, widgetId);
        if (kind == null) {
            finish();
            return;
        }
        // The launcher may have started this process, so nothing is loaded yet.
        TdtuPreferences.init(this);
        TdtuM3eSession.init(this);
        M3eMotion.expressiveMotionEnabled = TdtuRuntimeConfig.m3eExpressiveMotion;
        scheme = TdtuM3eHost.resolveScheme(this);
        landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        options = state != null
                ? TdtuWidgetOptions.fromJson(state.getString(STATE_OPTIONS))
                : TdtuWidgetOptions.load(this, kind, widgetId);

        setTitle(TdtuM3eStrings.get(kind.nameKey));
        setContentView(buildContent());
        M3eComponents.applySheetSystemBars(getWindow(), !scheme.isDark);
        syncRows();
        loadSchedule();
    }

    private Intent result() {
        return new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (options != null) {
            state.putString(STATE_OPTIONS, options.toJson());
        }
    }

    @Override
    protected void onDestroy() {
        if (sheet != null) {
            sheet.dismiss();
        }
        super.onDestroy();
    }

    private void save() {
        options.save(this, kind, widgetId);
        setResult(RESULT_OK, result());
        // Forced: with "Manual only" this is the one refresh that every widget offers.
        TdtuWidgets.refresh(this, EnumSet.of(kind), true, true, null);
        finish();
    }

    // ---- preview ----

    private void loadSchedule() {
        final Context app = getApplicationContext();
        new Thread(() -> {
            ScheduleSnapshot loaded = TdtuWidgets.loadCached(app);
            boolean empty = !loaded.signedIn || (loaded.exams.isEmpty()
                    && (loaded.timetable == null || loaded.timetable.classes.isEmpty()));
            ScheduleSnapshot visible = empty
                    ? TdtuWidgetLogic.sample(TdtuTodayScheduleEngine.todayIsoDateVietnam()) : loaded;
            runOnUiThread(() -> {
                if (isDestroyed()) {
                    return;
                }
                own = loaded;
                shown = visible;
                if (targetRow != null) {
                    showValue(targetRow, "widget_target", targetName());
                }
                updatePreview();
            });
        }, "TdtuWidgetConfig").start();
    }

    private void updatePreview() {
        if (shown == null) {
            return;
        }
        previewStatus.setText(TdtuM3eStrings.get(shown == own ? "widget_preview" : "widget_sample_preview"));
        stage.widget.removeAllViews();
        stage.widget.addView(TdtuWidgetRenderer.render(this, kind, widgetId, options, shown,
                stage.widthDp, stage.heightDp, true).apply(this, stage.widget));
    }

    private void changed() {
        syncRows();
        updatePreview();
    }

    private void syncRows() {
        syncRows(appearance, appearanceRows);
        syncRows(content, contentRows);
    }

    private boolean isWanted(View row) {
        boolean classic = "classic".equals(options.style);
        boolean transparent = "transparent".equals(options.background);
        return row == opacityRow ? !transparent
                : row == dayLabelsRow ? !classic
                : row == invertRow ? classic && !transparent
                : row != hideAbsentRow || !"exams".equals(options.content);
    }

    private static List<View> rowsOf(SegmentedListContainer list) {
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            rows.add(list.getChildAt(i));
        }
        return rows;
    }

    /** Adds and removes single rows, so the others keep their place, focus and scroll position. */
    private void syncRows(SegmentedListContainer list, List<View> rows) {
        boolean changed = false;
        int index = 0;
        for (View row : rows) {
            boolean wanted = isWanted(row);
            boolean present = row.getParent() != null;
            if (wanted && !present) {
                list.addView(row, index);
            } else if (!wanted && present) {
                list.removeView(row);
            }
            changed |= wanted != present;
            if (wanted) {
                index++;
            }
        }
        if (changed) {
            list.reapplyCorners();
            list.setVisibility(index > 0 ? View.VISIBLE : View.GONE);
        }
    }

    // ---- layout ----

    private View buildContent() {
        LinearLayout root = M3eComponents.col(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); // Insets below are left and right.
        View topBar = buildTopBar();
        root.addView(topBar, M3eComponents.matchWrap());

        int[] size = landscape
                ? TdtuWidgets.landscapeSize(this, kind, widgetId)
                : TdtuWidgets.portraitSize(this, kind, widgetId);
        stage = new PreviewStage(this, size[0], size[1]);
        previewStatus = M3eTypography.text(this, TdtuM3eStrings.get("loading"), Role.LABEL_MEDIUM, scheme.onSurface);
        previewStatus.setGravity(Gravity.CENTER);
        previewStatus.setPadding(dp(16), dp(6), dp(16), dp(6));
        previewStatus.setBackground(M3eShapes.pill(scheme.surfaceContainerHigh));
        previewStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        FrameLayout.LayoutParams statusLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        stage.addView(previewStatus, statusLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setId(android.R.id.list); // With an id it restores its position after a rotation.
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        float corner = landscape ? 0f : 28f;
        scroll.setBackground(M3eShapes.asymmetricRect(this, scheme.background, corner, corner, 0f, 0f));
        // Scrolled rows must not stick out of the round top corners. The background's own outline
        // cannot clip before API 33, as its corners differ.
        scroll.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight() + dp(corner), dp(corner));
            }
        });
        scroll.setClipToOutline(true);
        float columnDp = getResources().getConfiguration().screenWidthDp * (landscape ? .55f : 1f);
        scroll.addView(buildSettings(), new FrameLayout.LayoutParams(
                columnDp > MAX_CONTENT_DP + 2 * EDGE_DP ? dp(MAX_CONTENT_DP) : MATCH,
                WRAP, Gravity.CENTER_HORIZONTAL));

        if (landscape) {
            LinearLayout panes = new LinearLayout(this);
            panes.addView(stage, new LinearLayout.LayoutParams(0, MATCH, 45f));
            panes.addView(scroll, new LinearLayout.LayoutParams(0, MATCH, 55f));
            root.addView(panes, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        } else {
            root.addView(stage, M3eComponents.matchWrap());
            root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        }

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets safe = Api30.safeInsets(insets);
                left = safe.left;
                top = safe.top;
                right = safe.right;
                bottom = safe.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            int edge = dp(EDGE_DP);
            topBar.setPadding(left + dp(8), top + dp(8), right + edge, dp(8));
            stage.setPadding(left + edge, edge, landscape ? edge : right + edge,
                    landscape ? bottom + edge : edge);
            scroll.setPadding(landscape ? edge : left + edge, 0, right + edge, bottom + edge);
            return insets;
        });
        return root;
    }

    private View buildTopBar() {
        LinearLayout bar = M3eComponents.hRow(this);
        bar.setBackgroundColor(scheme.background);
        bar.addView(M3eScreenKit.buildIconButton(this, scheme, Icon.CLOSE,
                TdtuM3eStrings.get("close"), v -> finish()), new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView title = M3eTypography.text(
                this, TdtuM3eStrings.get(kind.nameKey), Role.TITLE_LARGE, scheme.onSurface);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        heading(title);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        titleLp.setMargins(dp(12), 0, dp(12), 0);
        bar.addView(title, titleLp);
        bar.addView(M3eScreenKit.createPillButton(this, TdtuM3eStrings.get("widget_save"),
                scheme.primary, scheme.onPrimary, v -> save()), M3eComponents.wrapWrap());
        return bar;
    }

    private View buildSettings() {
        LinearLayout body = M3eComponents.col(this);
        boolean agenda = kind == Kind.AGENDA;
        boolean rows = kind.hasList();

        addSection(body, "widget_appearance");
        addGroup(body, "widget_bg", TdtuWidgetOptions.BACKGROUNDS, options.background,
                v -> options.background = v);
        addGroup(body, "widget_theme", TdtuWidgetOptions.THEMES, options.theme, v -> options.theme = v);
        appearance = new SegmentedListContainer(this, scheme);
        opacityRow = buildOpacityRow();
        appearance.addRow(opacityRow, null);
        if (agenda) {
            addChoice(appearance, Icon.PALETTE, "widget_style", TdtuWidgetOptions.STYLES, options.style,
                    v -> options.style = v);
            dayLabelsRow = addChoice(appearance, Icon.CALENDAR, "widget_labels",
                    TdtuWidgetOptions.DAY_LABELS, options.dayLabels, v -> options.dayLabels = v);
            invertRow = addSwitch(appearance, Icon.SUN, "widget_invert_appearance", options.invertText,
                    v -> options.invertText = v);
        }
        if (rows) {
            addChoice(appearance, Icon.DOCUMENT, "widget_size", TdtuWidgetOptions.TEXT_SIZES,
                    options.textSize, v -> options.textSize = v);
        }
        if (agenda) {
            addChoice(appearance, Icon.MENU, "widget_density", TdtuWidgetOptions.DENSITIES,
                    options.density, v -> options.density = v);
            addChoice(appearance, Icon.TUNE, "widget_header", TdtuWidgetOptions.HEADERS,
                    options.header, v -> options.header = v);
        }
        appearanceRows = rowsOf(appearance);
        body.addView(appearance, M3eComponents.matchWrap());

        addSection(body, "widget_content");
        addGroup(body, "widget_show", TdtuWidgetOptions.CONTENTS, options.content, v -> options.content = v);
        content = new SegmentedListContainer(this, scheme);
        if (kind == Kind.COUNTDOWN) {
            targetRow = buildValueRow(Icon.CLOCK, "widget_target", targetName(), true);
            content.addRow(targetRow, v -> openTargetSheet());
        }
        if (agenda) {
            addChoice(content, Icon.LIST, "widget_range", TdtuWidgetOptions.RANGES, options.range,
                    v -> options.range = v);
        }
        if (rows) {
            addChoice(content, Icon.CLOCK, "widget_past", TdtuWidgetOptions.PASTS, options.past,
                    v -> options.past = v);
        }
        if (kind != Kind.COUNTDOWN) { // A countdown always skips them.
            hideAbsentRow = addSwitch(content, Icon.EYE_OFF, "widget_hide_absent", options.hideAbsent,
                    v -> options.hideAbsent = v);
        }
        if (rows || kind == Kind.WEEK) {
            addSwitch(content, Icon.CALENDAR, "widget_show_month", options.showMonth,
                    v -> options.showMonth = v);
        }
        if (agenda) {
            addSwitch(content, Icon.STAR, "widget_keep_today", options.showToday,
                    v -> options.showToday = v);
            addSwitch(content, Icon.EMPTY, "widget_empty_days", options.emptyDays,
                    v -> options.emptyDays = v);
        }
        contentRows = rowsOf(content);
        body.addView(content, M3eComponents.matchWrap());
        return body;
    }

    // ---- controls; value labels are the title key + "_" + value ----

    private void addSection(LinearLayout body, String key) {
        TextView header = M3eTypography.text(
                this, TdtuM3eStrings.get(key), Role.TITLE_SMALL, scheme.primary);
        heading(header);
        body.addView(header, M3eComponents.marginLp(MATCH, WRAP, dp(4), dp(20), dp(4), dp(8)));
    }

    private void addGroup(LinearLayout body, String key, String[] values, String current, OnValue onValue) {
        body.addView(M3eTypography.text(
                        this, TdtuM3eStrings.get(key), Role.LABEL_LARGE, scheme.onSurfaceVariant),
                M3eComponents.marginLp(MATCH, WRAP, dp(4), 0, dp(4), dp(6)));
        ConnectedButtonGroup group = new ConnectedButtonGroup(this, scheme);
        String[] labels = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = TdtuM3eStrings.get(key + "_" + values[i]);
        }
        group.setItems(labels);
        group.setSelectedIndex(Arrays.asList(values).indexOf(current), false);
        group.setOnSelectedListener((index, label) -> {
            onValue.set(values[index]);
            changed();
        });
        body.addView(group, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(12)));
    }

    private View addChoice(
            SegmentedListContainer list, Icon icon, String key, String[] values, String initial, OnValue onValue
    ) {
        View row = buildValueRow(icon, key, TdtuM3eStrings.get(key + "_" + initial), true);
        String[] current = {initial};
        list.addRow(row, v -> {
            List<SheetOption> choices = new ArrayList<>();
            for (String value : values) {
                choices.add(new SheetOption(value, TdtuM3eStrings.get(key + "_" + value), null));
            }
            openSheet(key, choices, current[0], picked -> {
                current[0] = picked;
                onValue.set(picked);
                showValue(row, key, TdtuM3eStrings.get(key + "_" + picked));
                changed();
            });
        });
        return row;
    }

    private void openSheet(String titleKey, List<SheetOption> choices, String current, OnValue onValue) {
        if (sheet != null) {
            sheet.dismiss(); // Two quick taps.
        }
        sheet = M3eComponents.showM3eOptionSheet(this, scheme, TdtuM3eStrings.get(titleKey), choices,
                current, option -> onValue.set(option.value));
    }

    private View addSwitch(
            SegmentedListContainer list, Icon icon, String key, boolean initial, OnFlag onFlag
    ) {
        String title = TdtuM3eStrings.get(key);
        LinearLayout row = M3eComponents.hRow(this);
        row.setMinimumHeight(dp(58));
        row.setPadding(dp(16), dp(5), dp(14), dp(5));
        ImageView image = new ImageView(this);
        image.setImageDrawable(M3eIcons.get(this, icon, 22f, scheme.primary));
        row.addView(image, M3eComponents.marginLp(dp(22), dp(22), 0, 0, dp(14), 0));
        row.addView(M3eTypography.text(this, title, Role.TITLE_SMALL, scheme.onSurface),
                new LinearLayout.LayoutParams(0, WRAP, 1f));
        ExpressiveSwitch toggle = new ExpressiveSwitch(this, scheme);
        toggle.setChecked(initial, false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        toggle.setOnCheckedChangeListener((s, checked) -> {
            onFlag.set(checked);
            changed();
        });
        row.addView(toggle, M3eComponents.marginLp(WRAP, WRAP, dp(10), 0, 0, 0));
        row.setContentDescription(title);
        M3eComponents.applySwitchRowAccessibility(row, toggle);
        list.addRow(row, v -> toggle.performClick());
        return row;
    }

    private View buildValueRow(Icon icon, String key, String value, boolean below) {
        TextView[] valueView = new TextView[1];
        View row = M3eComponents.buildValueRow(this, scheme, icon, scheme.primary,
                TdtuM3eStrings.get(key), null, value, valueView, below);
        if (!below) {
            valueView[0].setMaxWidth(dp(132)); // Also on narrow phones: the longest range needs it.
        }
        row.setTag(valueView[0]);
        showValue(row, key, value);
        return row;
    }

    private static void showValue(View row, String titleKey, String value) {
        ((TextView) row.getTag()).setText(value);
        row.setContentDescription(TdtuM3eStrings.get(titleKey) + ", " + value);
    }

    private View buildOpacityRow() {
        LinearLayout row = M3eComponents.col(this);
        row.setPadding(dp(16), dp(12), dp(14), dp(4));
        String title = TdtuM3eStrings.get("widget_opacity");
        LinearLayout line = M3eComponents.hRow(this);
        // The bar says both to TalkBack.
        line.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        line.addView(M3eTypography.text(this, title, Role.TITLE_SMALL, scheme.onSurface),
                new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView percent = M3eTypography.tabularText(
                this, options.opacity + "%", Role.LABEL_LARGE, scheme.onSurfaceVariant);
        line.addView(percent, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        row.addView(line, M3eComponents.matchWrap());

        SeekBar bar = new SeekBar(this);
        bar.setContentDescription(title);
        // 0 to 100 although 20 is the least, so that TalkBack reads the real percentage.
        bar.setMax(100);
        bar.setProgress(options.opacity);
        styleSlider(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            private boolean dragging;

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                // Keys and TalkBack move by less than ten; rounding would undo their step.
                int tens = dragging ? Math.round(progress / 10f)
                        : progress > options.opacity ? (progress + 9) / 10 : progress / 10;
                int value = Math.max(20, tens * 10);
                if (value != progress) {
                    seekBar.setProgress(value);
                }
                if (value != options.opacity) {
                    options.opacity = value;
                    percent.setText(value + "%");
                    updatePreview();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                dragging = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                dragging = false;
            }
        });
        row.addView(bar, new LinearLayout.LayoutParams(MATCH, dp(48)));
        return row;
    }

    /** Material 3 Expressive slider: a thick track, and a bar handle with a gap on both sides. */
    private void styleSlider(SeekBar bar) {
        LayerDrawable track = new LayerDrawable(new Drawable[]{
                M3eShapes.roundedRect(this, scheme.secondaryContainer, 8f),
                new ClipDrawable(M3eShapes.roundedRect(this, scheme.primary, 8f),
                        Gravity.LEFT, ClipDrawable.HORIZONTAL)});
        track.setId(0, android.R.id.background);
        track.setId(1, android.R.id.progress);
        for (int i = 0; i < 2; i++) {
            track.setLayerHeight(i, dp(16));
            track.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        }
        bar.setProgressDrawable(track);

        // The gap is a block in the colour of the row.
        LayerDrawable handle = new LayerDrawable(new Drawable[]{
                new ColorDrawable(scheme.surfaceContainer), M3eShapes.roundedRect(this, scheme.primary, 2f)});
        handle.setLayerSize(0, dp(16), dp(16));
        handle.setLayerSize(1, dp(4), dp(44));
        handle.setLayerGravity(0, Gravity.CENTER);
        handle.setLayerGravity(1, Gravity.CENTER);
        bar.setThumb(handle);
        bar.setPadding(dp(8), 0, dp(8), 0); // Half a handle, so it stays inside at both ends.
        bar.setSplitTrack(false);
    }

    // ---- countdown target ----

    private String targetName() {
        if (options.target.isEmpty()) {
            return TdtuM3eStrings.get("widget_target_next");
        }
        if (own != null) {
            if (own.timetable != null) {
                for (TdtuM3eModels.ScheduleClassItem c : own.timetable.classes) {
                    if (options.target.equals(c.courseCode) && !c.courseName.isEmpty()) {
                        return c.courseName;
                    }
                }
            }
            for (TdtuM3eModels.ExamItem x : own.exams) {
                if (options.target.equals(x.courseCode) && !x.courseName.isEmpty()) {
                    return x.courseName;
                }
            }
        }
        return options.target;
    }

    private void openTargetSheet() {
        List<SheetOption> choices = new ArrayList<>();
        Map<String, String> courses = upcomingCourses();
        choices.add(new SheetOption(NEXT_EVENT, TdtuM3eStrings.get("widget_target_next"), courses.isEmpty()
                ? TdtuM3eStrings.get(own == null ? "loading" : "widget_no_targets") : null));
        for (Map.Entry<String, String> course : courses.entrySet()) {
            choices.add(new SheetOption(course.getKey(), course.getValue(), course.getKey()));
        }
        openSheet("widget_target", choices, options.target.isEmpty() ? NEXT_EVENT : options.target, picked -> {
            options.target = NEXT_EVENT.equals(picked) ? "" : picked;
            showValue(targetRow, "widget_target", targetName());
            changed();
        });
    }

    /** Titles by course code, soonest first. Never from the sample: those courses do not exist. */
    private Map<String, String> upcomingCourses() {
        Map<String, String> courses = new LinkedHashMap<>();
        if (own == null) {
            return courses;
        }
        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int now = TdtuM3eModels.currentMinutesOfDayVietnam();
        for (int d = 0; d <= TdtuWidgetLogic.COUNTDOWN_DAYS; d++) {
            for (TdtuWidgetLogic.Event event : TdtuWidgetLogic.eventsOn(
                    own, TdtuM3eModels.addDaysToIsoDate(today, d), options)) {
                if (!event.code.isEmpty() && event.startMin >= 0 && !courses.containsKey(event.code)
                        && !"absent".equalsIgnoreCase(event.status)
                        && !TdtuWidgetLogic.ended(event, today, now)) {
                    courses.put(event.code, event.title);
                }
            }
        }
        return courses;
    }

    // ---- helpers ----

    private int dp(float value) {
        return M3eComponents.dp(this, value);
    }

    private static void heading(View view) {
        if (Build.VERSION.SDK_INT >= 28) {
            view.setAccessibilityHeading(true);
        }
    }

    @TargetApi(30)
    private static final class Api30 {
        static Insets safeInsets(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        }
    }

    /** Lays the widget out at its placed size and scales it down to the room there is. */
    private static final class PreviewStage extends FrameLayout {
        final int widthDp;
        final int heightDp;
        final FrameLayout widget;

        PreviewStage(Context ctx, int widthDp, int heightDp) {
            super(ctx);
            this.widthDp = widthDp;
            this.heightDp = heightDp;
            widget = new FrameLayout(ctx);
            widget.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            widget.setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
            addView(widget, new LayoutParams(M3eComponents.dp(ctx, widthDp),
                    M3eComponents.dp(ctx, heightDp), Gravity.CENTER));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int room = MeasureSpec.getSize(heightSpec);
            boolean fill = MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY;
            int maxHeight = fill ? room : Math.min(M3eComponents.dp(getContext(), 280), room * 45 / 100);
            int paddingX = getPaddingLeft() + getPaddingRight();
            View status = getChildAt(1);
            measureChild(status, widthSpec, heightSpec);
            int labelSpace = status.getMeasuredHeight() + M3eComponents.dp(getContext(), 8);
            widget.setTranslationY(labelSpace / 2f);
            int paddingY = getPaddingTop() + getPaddingBottom() + labelSpace;
            ViewGroup.LayoutParams size = widget.getLayoutParams();
            float scale = Math.max(0f, Math.min(1f, Math.min(
                    (MeasureSpec.getSize(widthSpec) - paddingX) / (float) size.width,
                    (maxHeight - paddingY) / (float) size.height)));
            widget.setScaleX(scale);
            widget.setScaleY(scale);
            super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(
                    fill ? room : Math.round(size.height * scale) + paddingY, MeasureSpec.EXACTLY));
        }
    }
}
