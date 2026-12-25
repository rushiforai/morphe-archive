package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAttendance;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsCourse;

/** My Courses and aggregated attendance views. */
final class M3eSkillsCoursesView {
    private final M3eSkillsRenderer self;

    M3eSkillsCoursesView(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // VIEW_MY_COURSES
    // -------------------------------------------------------------------------

    void buildMyCoursesContent(LinearLayout root, boolean stagger) {
        if (self.coursesFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }

        if (self.coursesLoading && !self.coursesLoaded) {
            root.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.coursesError) && self.myCourses.isEmpty()) {
            root.addView(
                    M3eScreenKit.buildErrorCard(self.activity, self.scheme, self.coursesError, v -> self.loaders.loadMyCourses(true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (self.myCourses.isEmpty()) {
            root.addView(
                    M3eScreenKit.buildEmptyCard(self.activity, self.scheme, TdtuM3eStrings.get("skills_courses_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        long nowMs = System.currentTimeMillis();
        List<SkillsCourse> activeCourses = new ArrayList<>();
        List<SkillsCourse> upcomingCourses = new ArrayList<>();
        List<SkillsCourse> endedCourses = new ArrayList<>();
        List<SkillsCourse> unknownCourses = new ArrayList<>();
        for (int i = 0; i < self.myCourses.size(); i++) {
            SkillsCourse c = self.myCourses.get(i);
            int phase = TdtuSkillsModels.classifyCoursePhase(c, nowMs);
            if (phase == TdtuSkillsModels.COURSE_PHASE_ACTIVE) {
                activeCourses.add(c);
            } else if (phase == TdtuSkillsModels.COURSE_PHASE_UPCOMING) {
                upcomingCourses.add(c);
            } else if (phase == TdtuSkillsModels.COURSE_PHASE_ENDED) {
                endedCourses.add(c);
            } else {
                unknownCourses.add(c);
            }
        }

        List<View> cards = new ArrayList<>();
        if (!activeCourses.isEmpty()) {
            root.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.STAR,
                    TdtuM3eStrings.get("skills_course_active"),
                    String.valueOf(activeCourses.size())
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
            for (int i = 0; i < activeCourses.size(); i++) {
                View card = buildCourseListCard(activeCourses.get(i), TdtuSkillsModels.COURSE_PHASE_ACTIVE);
                root.addView(card, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
                cards.add(card);
            }
        }

        if (!upcomingCourses.isEmpty()) {
            root.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.CALENDAR,
                    TdtuM3eStrings.get("skills_course_upcoming"),
                    String.valueOf(upcomingCourses.size())
            ), M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0,
                    activeCourses.isEmpty() ? 0 : M3eComponents.dp(self.activity, 8),
                    0, M3eComponents.dp(self.activity, 10)));
            for (int i = 0; i < upcomingCourses.size(); i++) {
                View card = buildCourseListCard(upcomingCourses.get(i), TdtuSkillsModels.COURSE_PHASE_UPCOMING);
                root.addView(card, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
                cards.add(card);
            }
        }

        if (!endedCourses.isEmpty()) {
            root.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.CHECK,
                    TdtuM3eStrings.get("skills_course_ended"),
                    String.valueOf(endedCourses.size())
            ), M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0,
                    (activeCourses.isEmpty() && upcomingCourses.isEmpty()) ? 0 : M3eComponents.dp(self.activity, 8),
                    0, M3eComponents.dp(self.activity, 10)));
            for (int i = 0; i < endedCourses.size(); i++) {
                View card = buildCourseListCard(endedCourses.get(i), TdtuSkillsModels.COURSE_PHASE_ENDED);
                root.addView(card, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
                cards.add(card);
            }
        }

        if (!unknownCourses.isEmpty()) {
            for (int i = 0; i < unknownCourses.size(); i++) {
                View card = buildCourseListCard(unknownCourses.get(i), TdtuSkillsModels.COURSE_PHASE_UNKNOWN);
                root.addView(card, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
                cards.add(card);
            }
        }

        if (stagger) {
            M3eMotion.staggerEntrance(cards, 0L, 38L);
        }
    }

    private View buildCourseListCard(final SkillsCourse course, int phase) {
        boolean isActive = (phase == TdtuSkillsModels.COURSE_PHASE_ACTIVE);
        boolean isUpcoming = (phase == TdtuSkillsModels.COURSE_PHASE_UPCOMING);
        boolean isEnded = (phase == TdtuSkillsModels.COURSE_PHASE_ENDED);

        LinearLayout card = M3eComponents.hRow(self.activity);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = M3eComponents.dp(self.activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setClickable(true);
        card.setFocusable(true);
        int cardBg = isActive
                ? M3eColorScheme.blendArgb(self.scheme.surfaceContainer, self.scheme.primaryContainer, 0.28f)
                : self.scheme.surfaceContainerLow;
        int strokeColor = isActive
                ? self.scheme.primary
                : M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90);
        float strokeWidth = isActive ? 1.5f : 0.75f;
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                M3eShapes.roundedRectWithStroke(self.activity, cardBg, 28f, strokeColor, strokeWidth),
                M3eShapes.roundedRect(self.activity, Color.WHITE, 28f)
        ));
        M3eSkillsText.applyButtonAccessibility(card);

        View thumb = self.uiBuilders.buildThumbnailView(
                course.imageUrl, 74, 18f, M3eShapes.ShapeType.GEM,
                isActive ? self.scheme.primaryContainer : self.scheme.secondaryContainer,
                isActive ? self.scheme.onPrimaryContainer : self.scheme.onSecondaryContainer,
                M3eIcons.Icon.STAR);
        card.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 74), M3eComponents.dp(self.activity, 74),
                0, 0, M3eComponents.dp(self.activity, 14), 0));

        LinearLayout col = M3eComponents.col(self.activity);
        if (isActive) {
            col.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.STAR, TdtuM3eStrings.get("skills_course_active"),
                    self.scheme.primary, self.scheme.onPrimary, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 6)));
        }

        TextView title = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(course.courseName), M3eTypography.Role.TITLE_MEDIUM,
                isActive ? self.scheme.onSurface : M3eColorScheme.withAlpha(self.scheme.onSurface, 225));
        title.setTypeface(M3eTypography.typeface(800));
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(title, M3eComponents.matchWrap());

        String termLabel = TdtuSkillsModels.formatCourseTermLabel(course, TdtuM3eStrings.isVietnamese());
        String subMeta = M3eSkillsText.joinNonEmpty(M3eSkillsRenderer.MIDDLE_DOT, course.subjectId, M3eSkillsText.formatGroupLabel(course.groupId));
        if (!isBlank(subMeta)) {
            TextView metaTv = M3eTypography.text(
                    self.activity, subMeta, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            metaTv.setMaxLines(1);
            metaTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(metaTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 4), 0, 0));
        }
        if (!isBlank(termLabel)) {
            TextView termTv = M3eTypography.tabularText(
                    self.activity, termLabel, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            termTv.setMaxLines(1);
            termTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(termTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 1), 0, 0));
        }

        if (isUpcoming && !isBlank(course.startDate)) {
            String startFmt = M3eSkillsText.formatSkillsDate(course.startDate);
            col.addView(self.uiBuilders.buildWrappingPill(
                    M3eIcons.Icon.CALENDAR,
                    self.textHelpers.formatWithFallback("skills_course_starts_fmt", startFmt, startFmt),
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
        } else if (isEnded) {
            col.addView(self.uiBuilders.buildWrappingPill(
                    M3eIcons.Icon.CHECK,
                    TdtuM3eStrings.get("skills_course_ended"),
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
        } else if (!isBlank(course.endOnlineTime) || !isBlank(course.startDate)) {
            String cleanEndOnline = M3eSkillsText.formatSkillsDate(course.endOnlineTime);
            String cleanStart = M3eSkillsText.formatSkillsDate(course.startDate);
            String cleanEnd = TdtuSkillsModels.isSentinelEndDate(course.endDate)
                    ? "" : M3eSkillsText.formatSkillsDate(course.endDate);
            String dateText = !isBlank(cleanEndOnline)
                    ? self.textHelpers.formatWithFallback("skills_online_until_fmt", cleanEndOnline, cleanEndOnline)
                    : M3eSkillsText.joinNonEmpty(M3eSkillsRenderer.EN_DASH, cleanStart, cleanEnd);
            if (!isBlank(dateText)) {
                col.addView(self.uiBuilders.buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dateText,
                        isActive ? self.scheme.tertiaryContainer : self.scheme.surfaceContainerHigh,
                        isActive ? self.scheme.onTertiaryContainer : self.scheme.onSurfaceVariant,
                        true
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
            }
        }
        card.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

        ImageView chev = new ImageView(self.activity);
        chev.setImageDrawable(M3eIcons.get(
                self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f,
                isActive ? self.scheme.primary : self.scheme.onSurfaceVariant));
        chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(chev, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                M3eComponents.dp(self.activity, 8), 0, 0, 0));

        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> openCourseDetail(course, M3eSkillsRenderer.VIEW_MY_COURSES));
        return card;
    }

    private void openCourseDetail(SkillsCourse course, int originView) {
        if (course == null) {
            return;
        }
        if (self.selectedCourse == null || !M3eSkillsText.safeStr(self.selectedCourse.courseId).equals(M3eSkillsText.safeStr(course.courseId))) {
            self.clearCourseScopedState();
            self.clearUnitScopedState();
            self.selectedTab = M3eSkillsRenderer.TAB_ONLINE;
            self.courseTabScrollX = 0;
        }
        self.selectedCourse = course;
        self.courseDetailOrigin = originView;
        self.navigateTo(M3eSkillsRenderer.VIEW_COURSE_DETAIL, self.activeContainer, true);
        self.loaders.loadCourseDetailHeader(course.courseId, false);
        self.loaders.loadCourseTab(self.selectedTab, false);
    }

    // -------------------------------------------------------------------------
    // VIEW_ATTENDANCE — Aggregated History
    // -------------------------------------------------------------------------

    void buildAttendanceContent(LinearLayout root, boolean stagger) {
        if (self.aggAttFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        buildAttendanceListInto(root, self.aggregatedAttendance, self.aggAttLoading && !self.aggAttLoaded,
                self.aggAttError, v -> self.loaders.loadAggregatedAttendance(true), true, stagger);
    }

    void buildAttendanceListInto(
            LinearLayout parent,
            List<SkillsAttendance> items,
            boolean showLoading,
            String errorMsg,
            View.OnClickListener onRetry,
            boolean showCourseName,
            boolean stagger
    ) {
        if (showLoading) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(errorMsg) && items.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(self.activity, self.scheme, errorMsg, onRetry),
                    M3eComponents.matchWrap());
            return;
        }
        if (items.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_attendance_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        // Semantic summary strip
        int passCount = 0;
        int failCount = 0;
        for (int i = 0; i < items.size(); i++) {
            int tone = self.textHelpers.classifyStatusTone(items.get(i).status);
            if (tone > 0) {
                passCount++;
            } else if (tone < 0) {
                failCount++;
            }
        }
        LinearLayout summaryRow = M3eComponents.hRow(self.activity);
        summaryRow.addView(M3eScreenKit.buildSmallPill(
                self.activity, M3eIcons.Icon.LIST, String.valueOf(items.size()),
                self.scheme.surfaceContainerHigh, self.scheme.onSurface, true));
        if (passCount > 0) {
            summaryRow.addView(M3eComponents.hSpacer(self.activity, 6));
            summaryRow.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.CHECK, String.valueOf(passCount),
                    self.textHelpers.positiveBg(), self.textHelpers.positiveFg(), true));
        }
        if (failCount > 0) {
            summaryRow.addView(M3eComponents.hSpacer(self.activity, 6));
            summaryRow.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.ERROR, String.valueOf(failCount),
                    self.scheme.errorContainer, self.scheme.onErrorContainer, true));
        }
        parent.addView(summaryRow, M3eComponents.marginLp(
                M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        List<View> animateRows = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            SkillsAttendance att = items.get(i);
            LinearLayout row = M3eComponents.hRow(self.activity);
            int padH = M3eComponents.dp(self.activity, 14);
            int padV = M3eComponents.dp(self.activity, 12);
            row.setPadding(padH, padV, padH, padV);

            LinearLayout col = M3eComponents.col(self.activity);
            String cleanDate = M3eSkillsText.formatSkillsDate(att.dateStr);
            String primary = showCourseName && !isBlank(att.courseName)
                    ? att.courseName
                    : (!isBlank(cleanDate) ? cleanDate : M3eSkillsText.safeStr(att.courseId));
            TextView title = M3eTypography.text(
                    self.activity, primary, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            title.setMaxLines(2);
            col.addView(title, M3eComponents.matchWrap());

            String meta = M3eSkillsText.joinNonEmpty(
                    M3eSkillsRenderer.MIDDLE_DOT,
                    showCourseName ? cleanDate : "",
                    M3eSkillsText.formatGroupLabel(att.groupId),
                    att.semester
            );
            if (!isBlank(meta)) {
                TextView metaTv = M3eTypography.tabularText(
                        self.activity, meta, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
                col.addView(metaTv, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 4), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            if (!M3eSkillsText.isRawBooleanOrNullStatus(att.status)) {
                row.addView(self.uiBuilders.buildStatusPill(att.status), M3eComponents.marginLp(
                        M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, M3eComponents.dp(self.activity, 10), 0, 0, 0));
            }
            list.addRow(row, null);
            animateRows.add(row);
        }
        parent.addView(list, M3eComponents.matchWrap());
        if (stagger) {
            M3eMotion.staggerEntrance(animateRows, 0L, 28L);
        }
    }
}
