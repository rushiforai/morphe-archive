package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/** Class and exam detail bottom sheets and the subject colour picker. */
final class M3eScheduleDetailSheets {
    private final M3eScheduleScreen self;

    M3eScheduleDetailSheets(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Detail Bottom Sheets & 2x5 Subject Color Picker
    // -------------------------------------------------------------------------

    void showClassDetailSheet(
            final TdtuM3eModels.ScheduleClassItem c,
            boolean isClashing,
            TdtuScheduleAnalytics.ExamClassClash examClash,
            String dateIsoOverride
    ) {
        if (self.activeDialog != null && self.activeDialog.isShowing()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout box = M3eComponents.col(self.ctx);

        List<String> warnings = new ArrayList<>();
        if (isClashing) {
            warnings.add(TdtuM3eStrings.get("schedule_conflict_badge"));
        }
        if (examClash != null) {
            String exName = !examClash.exam.courseName.isEmpty()
                    ? examClash.exam.courseName
                    : examClash.exam.courseCode;
            warnings.add(TdtuM3eStrings.format(
                    "schedule_exam_clash_badge", exName, examClash.fromHm, examClash.toHm));
        }
        if (!warnings.isEmpty()) {
            View warnBanner = self.weekStrip.buildWarningBanner(warnings);
            if (warnBanner != null) {
                box.addView(warnBanner, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
            }
        }

        addDetailRow(box,
                TdtuM3eStrings.get("schedule_detail_time"),
                !c.startTime.isEmpty() ? (c.startTime + " \u2013 " + c.endTime) : "",
                true);

        String shiftAndPeriod = TdtuScheduleAnalytics.formatShiftAndPeriod(c, vi);
        if (!shiftAndPeriod.isEmpty()) {
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_shift"), shiftAndPeriod, true);
        } else if (c.startPeriod > 0) {
            String pFallback = c.periodCount > 1
                    ? TdtuM3eStrings.format("today_period_range", c.startPeriod, c.endPeriod())
                    : TdtuM3eStrings.format("today_period_single", c.startPeriod);
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_shift"), pFallback, true);
        }

        String dateIso = (dateIsoOverride != null && !dateIsoOverride.isEmpty()) ? dateIsoOverride : c.dateIso;
        if (dateIso != null && !dateIso.isEmpty()) {
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            String dmy = TdtuM3eModels.isoToDmy(dateIso);
            String dateLabel = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_date"), dateLabel, true);
        }

        if (!c.room.isEmpty()) {
            TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(c.room);
            String roomDisplay = c.room;
            if (rInfo != null) {
                String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                if (!hint.equalsIgnoreCase(c.room)) {
                    roomDisplay = c.room + " \u00B7 " + hint;
                }
            }
            addDetailRow(box, vi ? "Ph\u00F2ng" : "Room", roomDisplay, true);
        }
        if (!c.courseCode.isEmpty()) {
            addDetailRow(box, vi ? "M\u00E3 m\u00F4n" : "Course code", c.courseCode, true);
        }
        if (!c.group.isEmpty()) {
            addDetailRow(box, vi ? "Nh\u00F3m" : "Group", c.group, true);
        }
        if (!c.subGroup.isEmpty()) {
            String subDisplay = "0".equals(c.subGroup.trim())
                    ? M3eScheduleUi.nonEmpty(TdtuM3eStrings.get("none_label"), vi ? "Kh\u00F4ng c\u00F3" : "None")
                    : c.subGroup;
            addDetailRow(box, vi ? "T\u1ED5 th\u1EF1c h\u00E0nh" : "Lab group", subDisplay, !"0".equals(c.subGroup.trim()));
        }
        String stLabel = "makeup".equalsIgnoreCase(c.status)
                ? TdtuM3eStrings.get("schedule_status_makeup")
                : ("absent".equalsIgnoreCase(c.status)
                    ? TdtuM3eStrings.get("schedule_status_absent")
                    : TdtuM3eStrings.get("schedule_status_regular"));
        addDetailRow(box, vi ? "Tr\u1EA1ng th\u00E1i" : "Status", stLabel, false);

        final String colorKey = c.courseCode != null ? c.courseCode.trim() : "";
        if (!colorKey.isEmpty() && M3eScheduleScreen.COLOR_KEY_PATTERN.matcher(colorKey).matches()) {
            box.addView(buildSubjectColorPicker(colorKey), M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
        }

        String sheetTitle = !c.courseName.isEmpty() ? c.courseName : c.courseCode;
        Dialog dlg = M3eComponents.showM3eInfoSheet(self.ctx, self.scheme, sheetTitle, box, TdtuM3eStrings.get("close"));
        if (dlg != null) {
            self.activeDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (self.activeDialog == dlg) {
                    self.activeDialog = null;
                }
            });
        }
    }

    void showExamDetailSheet(
            TdtuM3eModels.ExamItem e,
            TdtuScheduleAnalytics.ExamOverlap examOverlap,
            TdtuScheduleAnalytics.ExamClassClash clash
    ) {
        if (self.activeDialog != null && self.activeDialog.isShowing()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout box = M3eComponents.col(self.ctx);

        List<String> warnings = new ArrayList<>();
        if (examOverlap != null) {
            TdtuM3eModels.ExamItem other = (examOverlap.a == e) ? examOverlap.b : examOverlap.a;
            String otherName = other != null
                    ? (!other.courseName.isEmpty() ? other.courseName : other.courseCode)
                    : "";
            if (!otherName.isEmpty()) {
                warnings.add(TdtuM3eStrings.format(
                        "schedule_exam_clash_badge", otherName, examOverlap.fromHm, examOverlap.toHm));
            } else {
                warnings.add(TdtuM3eStrings.get("schedule_conflict_badge"));
            }
        }
        if (clash != null) {
            String clsName = !clash.cls.courseName.isEmpty() ? clash.cls.courseName : clash.cls.courseCode;
            warnings.add(TdtuM3eStrings.format(
                    "schedule_class_clash_badge", clsName, clash.fromHm, clash.toHm));
        }
        if (!warnings.isEmpty()) {
            View warn = self.weekStrip.buildWarningBanner(warnings);
            if (warn != null) {
                box.addView(warn, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
            }
        }

        String dateIso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
        String dateDisplay = e.dateStr;
        if (dateIso != null) {
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            String dmy = TdtuM3eModels.isoToDmy(dateIso);
            dateDisplay = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
        }
        addDetailRow(box, vi ? "Ng\u00E0y thi" : "Date", dateDisplay, true);
        addDetailRow(box, vi ? "Gi\u1EDD thi" : "Time",
                e.startTime + (!e.endTime.isEmpty() ? " \u2013 " + e.endTime : ""), true);
        if (e.durationMin > 0) {
            addDetailRow(box, vi ? "Th\u1EDDi l\u01B0\u1EE3ng" : "Duration",
                    TdtuM3eStrings.format("exams_duration_min", e.durationMin), true);
        }
        if (!e.room.isEmpty()) {
            TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(e.room);
            String roomDisplay = e.room;
            if (rInfo != null) {
                String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                if (!hint.equalsIgnoreCase(e.room)) {
                    roomDisplay = e.room + " \u00B7 " + hint;
                }
            }
            addDetailRow(box, vi ? "Ph\u00F2ng thi" : "Room", roomDisplay, true);
        }
        if (!e.stt.isEmpty()) {
            addDetailRow(box, M3eScheduleUi.nonEmpty(TdtuM3eStrings.get("exam_seat"), vi ? "STT" : "Seat"), e.stt, true);
        }
        String examTypeDisplay = TdtuScheduleAnalytics.formatExamTypeDisplay(e);
        if (!examTypeDisplay.isEmpty()) {
            addDetailRow(box, vi ? "Lo\u1EA1i thi" : "Type", examTypeDisplay, false);
        }
        if (!e.courseCode.isEmpty()) {
            addDetailRow(box, vi ? "M\u00E3 m\u00F4n" : "Course code", e.courseCode, true);
        }
        if (!e.note.isEmpty()) {
            addDetailRow(box, vi ? "Ghi ch\u00FA" : "Note", e.note, false);
        }

        final String colorKey = e.courseCode != null ? e.courseCode.trim() : "";
        if (!colorKey.isEmpty() && M3eScheduleScreen.COLOR_KEY_PATTERN.matcher(colorKey).matches()) {
            box.addView(buildSubjectColorPicker(colorKey), M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
        }

        String sheetTitle = !e.courseName.isEmpty() ? e.courseName : e.courseCode;
        Dialog dlg = M3eComponents.showM3eInfoSheet(self.ctx, self.scheme, sheetTitle, box, TdtuM3eStrings.get("close"));
        if (dlg != null) {
            self.activeDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (self.activeDialog == dlg) {
                    self.activeDialog = null;
                }
            });
        }
    }

    private View buildSubjectColorPicker(final String courseCodeKey) {
        LinearLayout card = M3eComponents.col(self.ctx);
        card.setPadding(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 10),
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 10));
        card.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.surfaceContainer, 18f));

        LinearLayout header = M3eComponents.hRow(self.ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView lbl = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("schedule_detail_color"),
                M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        header.addView(lbl, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));

        final List<TdtuScheduleAnalytics.SubjectColorSpec> palette = TdtuScheduleAnalytics.getSubjectColors();
        final List<View> ringViews = new ArrayList<>(palette.size());
        final List<ImageView> checkViews = new ArrayList<>(palette.size());
        final TextView[] autoTextRef = new TextView[1];

        final Runnable refreshSelection = () -> {
            String currentOverride = self.subjectColorOverrides.get(courseCodeKey);
            if (currentOverride == null) {
                currentOverride = self.subjectColorOverrides.get(courseCodeKey.toUpperCase(Locale.ROOT));
            }
            boolean isAuto = (currentOverride == null || currentOverride.trim().isEmpty());
            if (autoTextRef[0] != null) {
                autoTextRef[0].setTextColor(isAuto ? self.scheme.onPrimary : self.scheme.onSurfaceVariant);
                autoTextRef[0].setBackground(M3eShapes.roundedRectWithStroke(
                        self.ctx,
                        isAuto ? self.scheme.primary : self.scheme.surfaceContainerHigh,
                        99f,
                        isAuto ? Color.TRANSPARENT : M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90),
                        0.75f
                ));
            }
            TdtuScheduleAnalytics.SubjectColorSpec autoSpec =
                    TdtuScheduleAnalytics.resolveSubjectColor(courseCodeKey, "", null);
            for (int i = 0; i < palette.size(); i++) {
                TdtuScheduleAnalytics.SubjectColorSpec spec = palette.get(i);
                boolean selected = !isAuto && spec.id.equalsIgnoreCase(currentOverride.trim());
                boolean isAutoResolved = isAuto && spec.id.equals(autoSpec.id);
                View ring = ringViews.get(i);
                GradientDrawable bg = M3eShapes.pill(spec.dotArgb);
                if (selected) {
                    bg.setStroke(M3eComponents.dp(self.ctx, 2.5f), self.scheme.onSurface);
                } else if (isAutoResolved) {
                    bg.setStroke(M3eComponents.dp(self.ctx, 2f), M3eColorScheme.withAlpha(self.scheme.onSurface, 150));
                }
                ring.setBackground(bg);
                ImageView checkIv = checkViews.get(i);
                checkIv.setVisibility(selected ? View.VISIBLE : View.GONE);
            }
        };

        FrameLayout autoWrap = new FrameLayout(self.ctx);
        autoWrap.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        autoWrap.setClickable(true);
        autoWrap.setFocusable(true);
        TextView autoTv = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("schedule_detail_color_auto"),
                M3eTypography.Role.LABEL_MEDIUM, self.scheme.onPrimary);
        autoTv.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6));
        autoTv.setGravity(Gravity.CENTER);
        autoWrap.addView(autoTv, new FrameLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, Gravity.CENTER));
        M3eMotion.attachSpringPress(autoWrap, 0.92f);
        autoWrap.setOnClickListener(v -> {
            self.subjectColorOverrides.remove(courseCodeKey);
            self.subjectColorOverrides.remove(courseCodeKey.toUpperCase(Locale.ROOT));
            self.persistSubjectColors();
            refreshSelection.run();
            self.loader.renderBodyPreservingScroll();
        });
        autoTextRef[0] = autoTv;
        header.addView(autoWrap, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        // 2x5 swatch grid (all 10 swatches visible with >=48dp touch cells, zero horizontal scroll)
        final int cols = 5;
        int touchPx = M3eComponents.dp(self.ctx, 48);
        int circlePx = M3eComponents.dp(self.ctx, 30);
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout grid = M3eComponents.col(self.ctx);

        for (int start = 0; start < palette.size(); start += cols) {
            LinearLayout row = M3eComponents.hRow(self.ctx);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int c = 0; c < cols; c++) {
                int idx = start + c;
                if (idx >= palette.size()) {
                    row.addView(new View(self.ctx), new LinearLayout.LayoutParams(0, touchPx, 1f));
                    continue;
                }
                final TdtuScheduleAnalytics.SubjectColorSpec spec = palette.get(idx);
                FrameLayout cell = new FrameLayout(self.ctx);
                cell.setMinimumWidth(touchPx);
                cell.setMinimumHeight(touchPx);
                cell.setClickable(true);
                cell.setFocusable(true);
                cell.setContentDescription(spec.label(vi));
                cell.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                        null,
                        M3eShapes.pill(Color.WHITE)
                ));

                View circle = new View(self.ctx);
                circle.setBackground(M3eShapes.pill(spec.dotArgb));
                cell.addView(circle, new FrameLayout.LayoutParams(circlePx, circlePx, Gravity.CENTER));
                ringViews.add(circle);

                int darkCheck = self.scheme.isDark ? self.scheme.surface : self.scheme.onSurface;
                int checkFg = M3eColorScheme.contrastRatio(Color.WHITE, spec.dotArgb)
                        >= M3eColorScheme.contrastRatio(darkCheck, spec.dotArgb)
                        ? Color.WHITE
                        : darkCheck;
                ImageView checkIv = new ImageView(self.ctx);
                checkIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHECK, 16f, checkFg));
                checkIv.setVisibility(View.GONE);
                cell.addView(checkIv, new FrameLayout.LayoutParams(
                        M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 16), Gravity.CENTER));
                checkViews.add(checkIv);

                M3eMotion.attachSpringPress(cell, 0.88f);
                cell.setOnClickListener(v -> {
                    self.subjectColorOverrides.remove(courseCodeKey.toUpperCase(Locale.ROOT));
                    self.subjectColorOverrides.put(courseCodeKey, spec.id);
                    self.persistSubjectColors();
                    refreshSelection.run();
                    self.loader.renderBodyPreservingScroll();
                });

                row.addView(cell, new LinearLayout.LayoutParams(0, touchPx, 1f));
            }
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP);
            if (start > 0) {
                rLp.topMargin = M3eComponents.dp(self.ctx, 2);
            }
            grid.addView(row, rLp);
        }

        card.addView(grid, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 4), 0, 0));

        refreshSelection.run();
        return card;
    }

    private void addDetailRow(LinearLayout parent, String label, String value, boolean tabular) {
        if (value == null || value.isEmpty()) {
            return;
        }
        LinearLayout r = M3eComponents.hRow(self.ctx);
        r.setPadding(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 12),
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 12));
        r.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.surfaceContainer, 16f));
        TextView lbl = M3eTypography.text(self.ctx, label, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 0.42f);
        lblLp.rightMargin = M3eComponents.dp(self.ctx, 12);
        r.addView(lbl, lblLp);
        TextView val = tabular
                ? M3eTypography.tabularText(self.ctx, value, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface)
                : M3eTypography.text(self.ctx, value, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        val.setGravity(Gravity.END);
        r.addView(val, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 0.58f));
        parent.addView(r, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 6)));
    }
}
