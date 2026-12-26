package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/** Compact week strip card and the conflict and warning banners. */
final class M3eScheduleWeekStrip {
    private final M3eScheduleScreen self;

    M3eScheduleWeekStrip(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Shared Compact Week Strip Card (Single-Row Header + 54dp Day Pills)
    // -------------------------------------------------------------------------

    interface DayCountProvider {
        int getCount(String dayIso);
    }

    interface DayClickHandler {
        void onDayClick(String dayIso);
    }

    LinearLayout buildInlineWeekNavGroup(
            String mondayIso,
            boolean canPrev,
            boolean canNext,
            View.OnClickListener onPrev,
            View.OnClickListener onNext
    ) {
        LinearLayout navGroup = M3eComponents.hRow(self.ctx);
        navGroup.setGravity(Gravity.CENTER_VERTICAL);
        navGroup.setBackground(M3eBlur.createGlassBackground(
                self.ctx, self.scheme, self.scheme.surfaceContainerLow, 20f, true));
        int arrowSize = M3eComponents.dp(self.ctx, 48);
        navGroup.addView(self.uiHelpers.buildSmallNavBtn(true, canPrev, 48, onPrev),
                new LinearLayout.LayoutParams(arrowSize, arrowSize));
        String range = M3eScheduleUi.formatCompactDayMonthRange(mondayIso);
        TextView wTv = M3eTypography.tabularText(
                self.ctx, range, M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSurface);
        wTv.setSingleLine(true);
        wTv.setEllipsize(TextUtils.TruncateAt.END);
        wTv.setGravity(Gravity.CENTER);
        wTv.setPadding(M3eComponents.dp(self.ctx, 2), 0, M3eComponents.dp(self.ctx, 2), 0);
        navGroup.addView(wTv, M3eComponents.wrapWrap());
        navGroup.addView(self.uiHelpers.buildSmallNavBtn(false, canNext, 48, onNext),
                new LinearLayout.LayoutParams(arrowSize, arrowSize));
        return navGroup;
    }

    LinearLayout buildWeekStripCard(
            String weekTitle,
            boolean canPrev,
            boolean canNext,
            View.OnClickListener onPrev,
            View.OnClickListener onNext,
            String weekStartIso,
            String todayIso,
            String activeSelectedIso,
            boolean allowDaySelection,
            DayCountProvider countProvider,
            DayClickHandler dayClickHandler
    ) {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout card;
        LinearLayout daysRow;
        if (land) {
            card = M3eComponents.hRow(self.ctx);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
            card.setPadding(
                    M3eComponents.dp(self.ctx, 2), 0,
                    M3eComponents.dp(self.ctx, 4), 0
            );
            card.setBackground(M3eBlur.createGlassBackground(
                    self.ctx, self.scheme, self.scheme.surfaceContainerLow, 18f, true));

            LinearLayout navGroup = M3eComponents.hRow(self.ctx);
            navGroup.setGravity(Gravity.CENTER_VERTICAL);

            int arrowSize = M3eComponents.dp(self.ctx, 48);
            FrameLayout prevBtn = self.uiHelpers.buildSmallNavBtn(true, canPrev, 48, onPrev);
            navGroup.addView(prevBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            String compactRange = M3eScheduleUi.formatCompactDayMonthRange(weekStartIso);
            String navLabel = !compactRange.isEmpty() ? compactRange : weekTitle;
            TextView wTv = M3eTypography.tabularText(
                    self.ctx, navLabel, M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSurface);
            wTv.setSingleLine(true);
            wTv.setEllipsize(TextUtils.TruncateAt.END);
            wTv.setGravity(Gravity.CENTER);
            wTv.setPadding(0, 0, 0, 0);
            navGroup.addView(wTv, M3eComponents.wrapWrap());

            FrameLayout nextBtn = self.uiHelpers.buildSmallNavBtn(false, canNext, 48, onNext);
            navGroup.addView(nextBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
            navLp.rightMargin = M3eComponents.dp(self.ctx, 2);
            card.addView(navGroup, navLp);

            daysRow = M3eComponents.hRow(self.ctx);
            daysRow.setGravity(Gravity.CENTER_VERTICAL);
        } else {
            card = M3eComponents.col(self.ctx);
            card.setPadding(
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6),
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 10)
            );
            card.setBackground(M3eBlur.createGlassBackground(
                    self.ctx, self.scheme, self.scheme.surfaceContainerLow, 24f, true));

            LinearLayout navRow = M3eComponents.hRow(self.ctx);
            navRow.setGravity(Gravity.CENTER_VERTICAL);

            int arrowSize = M3eComponents.dp(self.ctx, 48);
            FrameLayout prevBtn = self.uiHelpers.buildSmallNavBtn(true, canPrev, 48, onPrev);
            navRow.addView(prevBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            TextView wTv = M3eTypography.tabularText(self.ctx, weekTitle, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            wTv.setMaxLines(2);
            wTv.setEllipsize(TextUtils.TruncateAt.END);
            wTv.setGravity(Gravity.CENTER);
            navRow.addView(wTv, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));

            FrameLayout nextBtn = self.uiHelpers.buildSmallNavBtn(false, canNext, 48, onNext);
            navRow.addView(nextBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            card.addView(navRow, M3eComponents.matchWrap());
            daysRow = M3eComponents.hRow(self.ctx);
        }
        View selectedPill = null;
        for (int i = 0; i < 7; i++) {
            final int thu = 2 + i;
            final String dayIso = TdtuM3eModels.addDaysToIsoDate(weekStartIso, i);
            boolean isSelectedDate = allowDaySelection && dayIso != null && dayIso.equals(activeSelectedIso);
            boolean isToday = dayIso != null && dayIso.equals(todayIso);
            int densityCount = dayIso != null ? Math.min(3, Math.max(0, countProvider.getCount(dayIso))) : 0;

            LinearLayout pill = M3eComponents.col(self.ctx);
            pill.setGravity(Gravity.CENTER);
            pill.setMinimumHeight(M3eComponents.dp(self.ctx, land ? 48 : 54));
            pill.setPadding(
                    M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, land ? 0 : 6),
                    M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, land ? 0 : 6));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setSelected(isSelectedDate);
            if (isSelectedDate || (selectedPill == null && isToday)) {
                selectedPill = pill;
            }

            int bg = isSelectedDate
                    ? self.scheme.primary
                    : (isToday ? self.scheme.primaryContainer : Color.TRANSPARENT);
            int fgDay = isSelectedDate
                    ? self.scheme.onPrimary
                    : (isToday ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant);
            int fgNum = isSelectedDate
                    ? self.scheme.onPrimary
                    : (isToday ? self.scheme.onPrimaryContainer : self.scheme.onSurface);

            float targetCornerDp = isSelectedDate ? 24f : 18f;
            GradientDrawable pillBg = M3eShapes.roundedRect(self.ctx, bg, targetCornerDp);
            pill.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                    pillBg,
                    M3eShapes.roundedRect(self.ctx, Color.WHITE, targetCornerDp)
            ));

            String shortName = TdtuM3eStrings.dayShort(thu);
            String dayNum = (dayIso != null && dayIso.length() >= 10) ? dayIso.substring(8, 10) : "--";
            if (land) {
                TextView compactTv = M3eTypography.tabularText(
                        self.ctx, shortName + " " + dayNum, M3eTypography.Role.LABEL_SMALL, fgNum);
                compactTv.setGravity(Gravity.CENTER);
                compactTv.setIncludeFontPadding(false);
                compactTv.setMaxLines(2);
                compactTv.setEllipsize(TextUtils.TruncateAt.END);
                pill.addView(compactTv, M3eComponents.wrapWrap());
            } else {
                TextView dLabel = M3eTypography.text(
                        self.ctx, shortName, M3eTypography.Role.LABEL_SMALL, fgDay);
                dLabel.setGravity(Gravity.CENTER);
                pill.addView(dLabel, M3eComponents.wrapWrap());

                TextView numTv = M3eTypography.tabularText(self.ctx, dayNum, M3eTypography.Role.TITLE_SMALL, fgNum);
                numTv.setGravity(Gravity.CENTER);
                pill.addView(numTv, M3eComponents.marginLp(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 1), 0, 0));
            }

            String fullDay = TdtuM3eStrings.dayFull(thu);
            String dmy = dayIso != null ? TdtuM3eModels.isoToDmy(dayIso) : "";
            StringBuilder cd = new StringBuilder();
            if (!fullDay.isEmpty()) {
                cd.append(fullDay);
            }
            if (!dmy.isEmpty()) {
                if (cd.length() > 0) {
                    cd.append(' ');
                }
                cd.append(dmy);
            }
            if (isToday) {
                cd.append(", ").append(TdtuM3eStrings.get("today"));
            }
            if (densityCount > 0) {
                cd.append(", ").append(densityCount);
            }
            pill.setContentDescription(cd.toString());

            LinearLayout dotsRow = M3eComponents.hRow(self.ctx);
            dotsRow.setGravity(Gravity.CENTER);
            int dotSize = M3eComponents.dp(self.ctx, 4f);
            int dotColor = isSelectedDate ? self.scheme.onPrimary : (isToday ? self.scheme.onPrimaryContainer : self.scheme.primary);
            for (int d = 0; d < densityCount; d++) {
                View dot = new View(self.ctx);
                dot.setBackground(M3eShapes.pill(dotColor));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dotSize, dotSize);
                if (d > 0) {
                    dlp.leftMargin = M3eComponents.dp(self.ctx, 2.5f);
                }
                dotsRow.addView(dot, dlp);
            }
            pill.addView(dotsRow, M3eComponents.marginLp(M3eScheduleScreen.WRAP, dotSize, 0, M3eComponents.dp(self.ctx, land ? 2 : 4), 0, 0));

            M3eMotion.attachSpringPress(pill, 0.90f);
            pill.setOnClickListener(v -> {
                if (dayIso != null) {
                    dayClickHandler.onDayClick(dayIso);
                }
            });

            if (isSelectedDate && M3eMotion.areAnimationsEnabled()) {
                String animKey = self.section + ":" + dayIso;
                if (!animKey.equals(self.lastSelectedDayAnimKey)) {
                    self.lastSelectedDayAnimKey = animKey;
                    pill.setScaleX(0.90f);
                    pill.setScaleY(0.90f);
                    pill.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(280L)
                            .setInterpolator(M3eMotion.bouncyFab())
                            .start();
                    float startR = M3eComponents.dp(self.ctx, 18f);
                    float endR = M3eComponents.dp(self.ctx, 24f);
                    pillBg.setCornerRadius(startR);
                    final ValueAnimator[] ref = new ValueAnimator[1];
                    ValueAnimator rAnim = M3eMotion.animateFloat(
                            startR, endR, 240L, M3eMotion.defaultSpatial(),
                            r -> pillBg.setCornerRadius(Math.max(0f, r)),
                            () -> self.activeCornerAnims.remove(ref[0])
                    );
                    if (rAnim != null) {
                        ref[0] = rAnim;
                        self.activeCornerAnims.add(rAnim);
                    }
                }
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    M3eComponents.dp(self.ctx, 48), M3eScheduleScreen.WRAP, 1f);
            if (i > 0) {
                lp.leftMargin = M3eComponents.dp(self.ctx, 3);
            }
            daysRow.addView(pill, lp);
        }
        HorizontalScrollView daysScroll = new HorizontalScrollView(self.ctx);
        daysScroll.setFillViewport(true);
        daysScroll.setHorizontalScrollBarEnabled(false);
        daysScroll.setHorizontalFadingEdgeEnabled(true);
        daysScroll.addView(daysRow, new FrameLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP));
        if (land) {
            card.addView(daysScroll, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
        } else {
            card.addView(daysScroll, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 2), 0, 0));
        }
        if (selectedPill != null) {
            final View target = selectedPill;
            daysScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (r - l != or - ol) {
                    daysScroll.scrollTo((target.getLeft() + target.getRight() - daysScroll.getWidth()) / 2, 0);
                }
            });
        }
        return card;
    }

    LinearLayout buildM3eConnectedGroup() {
        LinearLayout group = M3eComponents.hRow(self.ctx);
        group.setGravity(Gravity.CENTER_VERTICAL);
        group.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        return group;
    }

    void addM3eConnectedSegment(
            LinearLayout parent,
            String label,
            M3eIcons.Icon icon,
            boolean selected,
            int bg,
            int fg,
            float weight,
            int hPadDp,
            int index,
            int count,
            View.OnClickListener onClick
    ) {
        FrameLayout wrap = new FrameLayout(self.ctx);
        wrap.setMinimumWidth(0);
        wrap.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        wrap.setClickable(true);
        wrap.setFocusable(true);
        wrap.setSelected(selected);
        wrap.setContentDescription(label);
        float outer = 20f;
        float inner = 6f;
        float tl;
        float tr;
        float br;
        float bl;
        if (selected || count <= 1) {
            tl = outer;
            tr = outer;
            br = outer;
            bl = outer;
        } else {
            boolean isFirst = (index == 0);
            boolean isLast = (index == count - 1);
            tl = isFirst ? outer : inner;
            bl = isFirst ? outer : inner;
            tr = isLast ? outer : inner;
            br = isLast ? outer : inner;
        }

        LinearLayout seg = M3eComponents.hRow(self.ctx);
        seg.setGravity(Gravity.CENTER);
        int hPad = M3eComponents.dp(self.ctx, hPadDp);
        seg.setPadding(hPad, 0, hPad, 0);
        seg.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 28)),
                M3eShapes.asymmetricRect(self.ctx, bg, tl, tr, br, bl),
                M3eShapes.asymmetricRect(self.ctx, Color.WHITE, tl, tr, br, bl)
        ));

        if (icon != null) {
            ImageView iv = new ImageView(self.ctx);
            iv.setImageDrawable(M3eIcons.get(self.ctx, icon, 15f, fg));
            seg.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(self.ctx, 15), M3eComponents.dp(self.ctx, 15),
                    0, 0, M3eComponents.dp(self.ctx, 5), 0));
        }

        TextView tv = M3eTypography.tabularText(self.ctx, label, M3eTypography.Role.LABEL_MEDIUM, fg);
        M3eTypography.apply(tv, M3eTypography.Role.LABEL_MEDIUM, fg, selected ? 800 : 600);
        tv.setMinimumWidth(0);
        tv.setIncludeFontPadding(false);
        tv.setHorizontallyScrolling(false);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        seg.addView(tv, M3eComponents.wrapWrap());

        seg.setMinimumHeight(M3eComponents.dp(self.ctx, 40));
        FrameLayout.LayoutParams segLp = new FrameLayout.LayoutParams(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, Gravity.CENTER);
        wrap.addView(seg, segLp);

        M3eMotion.attachSpringPress(wrap, 0.94f);
        wrap.setOnClickListener(onClick);

        LinearLayout.LayoutParams wrapLp = weight > 0f
                ? new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, weight)
                : new LinearLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP);
        if (index > 0) {
            wrapLp.leftMargin = M3eComponents.dp(self.ctx, 2);
        }
        parent.addView(wrap, wrapLp);
    }

    // -------------------------------------------------------------------------
    // Conflict & Warning Banners
    // -------------------------------------------------------------------------

    View buildConflictBannerForScope(M3eScheduleScreen.WeekContext wc) {
        boolean singleDayScope = (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA && !self.agendaAllWeek);
        List<TdtuScheduleAnalytics.ClassOverlap> scopedOverlaps = new ArrayList<>();
        List<TdtuScheduleAnalytics.ExamClassClash> scopedExamClashes = new ArrayList<>();

        for (TdtuScheduleAnalytics.ClassOverlap ov : wc.weekOverlaps) {
            if (!singleDayScope || (self.selectedDateIso != null && self.selectedDateIso.equals(ov.dateIso))) {
                scopedOverlaps.add(ov);
            }
        }
        for (TdtuScheduleAnalytics.ExamClassClash cl : wc.weekExamClashes) {
            if (!singleDayScope || (self.selectedDateIso != null && self.selectedDateIso.equals(cl.dateIso))) {
                scopedExamClashes.add(cl);
            }
        }

        if (scopedOverlaps.isEmpty() && scopedExamClashes.isEmpty()) {
            return null;
        }

        List<String> lines = new ArrayList<>();
        if (!scopedOverlaps.isEmpty()) {
            lines.add(TdtuM3eStrings.format("schedule_conflict_banner", scopedOverlaps.size()));
        }
        for (int i = 0; i < Math.min(2, scopedExamClashes.size()); i++) {
            TdtuScheduleAnalytics.ExamClassClash cl = scopedExamClashes.get(i);
            String exName = !cl.exam.courseName.isEmpty() ? cl.exam.courseName : cl.exam.courseCode;
            lines.add(TdtuM3eStrings.format("schedule_exam_clash_badge", exName, cl.fromHm, cl.toHm));
        }
        return buildWarningBanner(lines);
    }

    View buildExamWarningBanner(M3eScheduleScreen.ExamContext ec, List<TdtuM3eModels.ExamItem> visibleExams) {
        if (visibleExams == null || visibleExams.isEmpty()) {
            return null;
        }
        Set<TdtuM3eModels.ExamItem> visibleSet = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TdtuM3eModels.ExamItem e : visibleExams) {
            if (e != null) {
                visibleSet.add(e);
            }
        }
        int overlapCount = 0;
        for (TdtuScheduleAnalytics.ExamOverlap ov : ec.allExamOverlaps) {
            if (visibleSet.contains(ov.a) || visibleSet.contains(ov.b)) {
                overlapCount++;
            }
        }
        List<String> lines = new ArrayList<>();
        if (overlapCount > 0) {
            lines.add(TdtuM3eStrings.format("exams_overlap_banner", overlapCount));
        }
        for (TdtuM3eModels.ExamItem e : visibleExams) {
            TdtuScheduleAnalytics.ExamClassClash cl = ec.classClashByExam.get(e);
            if (cl != null && lines.size() < 3) {
                String clsName = !cl.cls.courseName.isEmpty() ? cl.cls.courseName : cl.cls.courseCode;
                lines.add(TdtuM3eStrings.format("schedule_class_clash_badge", clsName, cl.fromHm, cl.toHm));
            }
        }
        return buildWarningBanner(lines);
    }

    View buildWarningBanner(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }
        LinearLayout banner = M3eComponents.hRow(self.ctx);
        banner.setGravity(Gravity.TOP);
        banner.setPadding(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 12),
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 12));
        banner.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.errorContainer, 20f));

        ImageView iv = new ImageView(self.ctx);
        iv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.ERROR, 20f, self.scheme.onErrorContainer));
        banner.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 20),
                0, M3eComponents.dp(self.ctx, 1), M3eComponents.dp(self.ctx, 10), 0));

        LinearLayout textCol = M3eComponents.col(self.ctx);
        for (int i = 0; i < lines.size(); i++) {
            TextView tv = M3eTypography.tabularText(
                    self.ctx,
                    lines.get(i),
                    i == 0 ? M3eTypography.Role.LABEL_LARGE : M3eTypography.Role.BODY_SMALL,
                    self.scheme.onErrorContainer
            );
            textCol.addView(tv, i == 0
                    ? M3eComponents.matchWrap()
                    : M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 2), 0, 0));
        }
        banner.addView(textCol, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
        return banner;
    }
}
