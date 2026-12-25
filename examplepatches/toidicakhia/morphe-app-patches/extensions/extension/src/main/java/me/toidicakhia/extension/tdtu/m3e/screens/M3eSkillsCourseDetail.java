package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsCourse;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsGroupMember;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsLesson;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubmission;

/** Course detail view and its tabs. */
final class M3eSkillsCourseDetail {
    private final M3eSkillsRenderer self;

    M3eSkillsCourseDetail(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // VIEW_COURSE_DETAIL — 6 Tabs
    // -------------------------------------------------------------------------

    void buildCourseDetailContent(LinearLayout root, boolean stagger) {
        if (self.selectedCourse == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_courses_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        SkillsCourse displayCourse = self.detailCourse != null
                && M3eSkillsText.safeStr(self.detailCourse.courseId).equals(M3eSkillsText.safeStr(self.selectedCourse.courseId))
                ? self.detailCourse : self.selectedCourse;

        List<View> animateItems = new ArrayList<>();
        View headerCard = buildCourseHeaderCard(displayCourse);
        root.addView(headerCard, M3eComponents.matchWrap());
        animateItems.add(headerCard);

        View tabStrip = buildCourseTabStrip();
        root.addView(tabStrip, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, M3eComponents.dp(self.activity, 14)));

        LinearLayout tabBody = M3eComponents.col(self.activity);
        switch (self.selectedTab) {
            case M3eSkillsRenderer.TAB_ONLINE:
                buildTabOnline(tabBody);
                break;
            case M3eSkillsRenderer.TAB_RESULTS:
                buildTabResults(tabBody);
                break;
            case M3eSkillsRenderer.TAB_ATTENDANCE:
                self.coursesView.buildAttendanceListInto(
                        tabBody,
                        self.courseAttendance,
                        self.courseAttLoading && !self.courseAttLoaded,
                        self.courseAttError,
                        v -> self.loaders.loadCourseAttendance(self.selectedCourse.courseId, true),
                        false,
                        false
                );
                break;
            case M3eSkillsRenderer.TAB_REPORTS:
                buildTabReports(tabBody);
                break;
            case M3eSkillsRenderer.TAB_GROUP:
                buildTabGroup(tabBody);
                break;
            case M3eSkillsRenderer.TAB_INFO:
                buildTabInfo(tabBody, displayCourse);
                break;
            default:
                self.selectedTab = M3eSkillsRenderer.TAB_ONLINE;
                buildTabOnline(tabBody);
                break;
        }
        root.addView(tabBody, M3eComponents.matchWrap());
        animateItems.add(tabBody);

        if (stagger) {
            M3eMotion.staggerEntrance(animateItems, 0L, 40L);
        }
    }

    private View buildCourseHeaderCard(final SkillsCourse course) {
        LinearLayout card = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, self.scheme.surfaceContainerLow, 28f,
                M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f));

        LinearLayout row = M3eComponents.hRow(self.activity);
        View thumb = self.uiBuilders.buildThumbnailView(
                course.imageUrl, 68, 18f, M3eShapes.ShapeType.GEM,
                self.scheme.primaryContainer, self.scheme.onPrimaryContainer, M3eIcons.Icon.STAR);
        row.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 68), M3eComponents.dp(self.activity, 68),
                0, 0, M3eComponents.dp(self.activity, 12), 0));

        LinearLayout col = M3eComponents.col(self.activity);
        TextView title = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(course.courseName), M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        col.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(self.activity);
        if (!isBlank(course.subjectId)) {
            pills.addView(M3eScreenKit.buildSmallPill(
                    self.activity, null, course.subjectId,
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
        }
        String grp = M3eSkillsText.formatGroupLabel(course.groupId);
        if (!isBlank(grp)) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(self.activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.PERSON, grp,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, true));
        }
        if (pills.getChildCount() > 0) {
            col.addView(pills, M3eComponents.marginLp(
                    M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
        }
        row.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));
        card.addView(row, M3eComponents.matchWrap());

        String termText = TdtuSkillsModels.formatCourseTermLabel(course, TdtuM3eStrings.isVietnamese());
        String rawEnd = !isBlank(course.endOnlineTime)
                ? course.endOnlineTime
                : (TdtuSkillsModels.isSentinelEndDate(course.endDate) ? "" : course.endDate);
        String endText = M3eSkillsText.formatSkillsDate(rawEnd);
        String dateRange = M3eSkillsText.joinNonEmpty(M3eSkillsRenderer.EN_DASH, M3eSkillsText.formatSkillsDate(course.startDate), endText);
        String termAndDates = M3eSkillsText.joinNonEmpty(M3eSkillsRenderer.MIDDLE_DOT, termText, dateRange);

        if (!isBlank(termAndDates)) {
            TextView dt = M3eTypography.tabularText(
                    self.activity, termAndDates, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            card.addView(dt, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));
        }

        card.addView(M3eScreenKit.createPillButton(
                self.activity,
                TdtuM3eStrings.get("skills_open_web"),
                self.scheme.primaryContainer,
                self.scheme.onPrimaryContainer,
                v -> self.textHelpers.openPortal(course.courseName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
        ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));
        return card;
    }

    private View buildCourseTabStrip() {
        final HorizontalScrollView hsv = new HorizontalScrollView(self.activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(M3eComponents.dp(self.activity, 28));
        hsv.setClipToPadding(false);
        self.activeCourseTabScroll = hsv;

        final LinearLayout row = M3eComponents.hRow(self.activity);
        String[] labels = new String[]{
                TdtuM3eStrings.get("skills_tab_online"),
                TdtuM3eStrings.get("skills_tab_results"),
                TdtuM3eStrings.get("skills_tab_attendance"),
                TdtuM3eStrings.get("skills_tab_reports"),
                TdtuM3eStrings.get("skills_tab_group"),
                TdtuM3eStrings.get("skills_tab_info")
        };
        M3eIcons.Icon[] icons = new M3eIcons.Icon[]{
                M3eIcons.Icon.EXPLORE,
                M3eIcons.Icon.STAR,
                M3eIcons.Icon.CALENDAR,
                M3eIcons.Icon.DOCUMENT,
                M3eIcons.Icon.PERSON,
                M3eIcons.Icon.INFO
        };

        int gap = M3eComponents.dp(self.activity, 6);
        View selectedChipView = null;
        for (int i = 0; i < labels.length; i++) {
            final int tabIdx = i;
            boolean active = (i == self.selectedTab);
            LinearLayout chip = M3eComponents.hRow(self.activity);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(M3eComponents.dp(self.activity, 48));
            chip.setPadding(
                    M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 10),
                    M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 10));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setSelected(active);
            M3eSkillsText.applyButtonAccessibility(chip);

            int bg = active ? self.scheme.primary : self.scheme.surfaceContainerHigh;
            int fg = active ? self.scheme.onPrimary : self.scheme.onSurface;
            float radius = active ? 24f : 14f;
            chip.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 34)),
                    M3eShapes.roundedRect(self.activity, bg, radius),
                    M3eShapes.roundedRect(self.activity, Color.WHITE, radius)
            ));

            ImageView iv = new ImageView(self.activity);
            iv.setImageDrawable(M3eIcons.get(self.activity, icons[i], 16f, fg));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            chip.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 16),
                    0, 0, M3eComponents.dp(self.activity, 6), 0));

            TextView tv = M3eTypography.text(self.activity, labels[i], M3eTypography.Role.LABEL_LARGE, fg);
            tv.setSingleLine(true);
            chip.addView(tv, M3eComponents.wrapWrap());

            M3eMotion.attachSpringPress(chip, 0.94f);
            chip.setOnClickListener(v -> {
                self.courseTabScrollX = Math.max(0, hsv.getScrollX());
                if (self.selectedTab != tabIdx) {
                    self.saveCurrentScrollPosition();
                    self.selectedTab = tabIdx;
                    self.renderSeq++;
                    self.loaders.loadCourseTab(tabIdx, false);
                    self.renderCurrent(self.activeContainer);
                }
            });

            LinearLayout.LayoutParams lp = M3eComponents.wrapWrap();
            if (i > 0) {
                lp.leftMargin = gap;
            }
            row.addView(chip, lp);
            if (active) {
                selectedChipView = chip;
            }
        }

        hsv.addView(row, new FrameLayout.LayoutParams(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP));
        final View targetChip = selectedChipView;
        final int savedScrollX = self.courseTabScrollX;
        hsv.post(() -> {
            if (hsv != self.activeCourseTabScroll) {
                return;
            }
            int viewportW = hsv.getWidth();
            int maxScroll = Math.max(0, row.getWidth() - viewportW);
            int targetX = Math.max(0, Math.min(savedScrollX, maxScroll));
            if (targetChip != null && viewportW > 0) {
                int chipL = targetChip.getLeft();
                int chipR = targetChip.getRight();
                int margin = M3eComponents.dp(self.activity, 16);
                if (chipL - margin < targetX || chipR + margin > targetX + viewportW) {
                    int centered = chipL - (viewportW - targetChip.getWidth()) / 2;
                    targetX = Math.max(0, Math.min(centered, maxScroll));
                }
            }
            hsv.scrollTo(targetX, 0);
            self.courseTabScrollX = targetX;
        });
        return hsv;
    }

    private void buildTabOnline(LinearLayout parent) {
        if (self.lessonsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        if (self.lessonsLoading && !self.lessonsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.lessonsError) && self.lessons.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.lessonsError,
                    v -> self.loaders.loadLessons(self.selectedCourse.courseId, true)), M3eComponents.matchWrap());
            return;
        }
        if (self.lessons.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_lessons_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        for (int i = 0; i < self.lessons.size(); i++) {
            final SkillsLesson lesson = self.lessons.get(i);
            LinearLayout card = M3eComponents.hRow(self.activity);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int pad = M3eComponents.dp(self.activity, 14);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                    M3eShapes.roundedRectWithStroke(
                            self.activity, self.scheme.surfaceContainer, 24f,
                            M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f),
                    M3eShapes.roundedRect(self.activity, Color.WHITE, 24f)
            ));
            M3eSkillsText.applyButtonAccessibility(card);

            M3eShapes.ExpressiveShapeView indexBadge = new M3eShapes.ExpressiveShapeView(
                    self.activity,
                    i % 2 == 0 ? M3eShapes.ShapeType.COOKIE_4 : M3eShapes.ShapeType.SQUIRCLE,
                    self.scheme.primaryContainer
            );
            indexBadge.setLabel(String.valueOf(i + 1), self.scheme.onPrimaryContainer, 15f);
            card.addView(indexBadge, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 44), M3eComponents.dp(self.activity, 44),
                    0, 0, M3eComponents.dp(self.activity, 12), 0));

            LinearLayout col = M3eComponents.col(self.activity);
            TextView title = M3eTypography.text(
                    self.activity, M3eSkillsText.safeStr(lesson.lessonName), M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            title.setMaxLines(2);
            col.addView(title, M3eComponents.matchWrap());

            String dateRange = M3eSkillsText.joinNonEmpty(
                    M3eSkillsRenderer.EN_DASH, M3eSkillsText.formatSkillsDate(lesson.startDate), M3eSkillsText.formatSkillsDate(lesson.endDate));
            if (!isBlank(dateRange)) {
                col.addView(self.uiBuilders.buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dateRange,
                        self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
            }
            String preview = M3eSkillsText.stripHtmlPreview(lesson.descriptionHtml);
            if (!isBlank(preview)) {
                TextView pv = M3eTypography.text(
                        self.activity, preview, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
                pv.setMaxLines(2);
                pv.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(pv, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 5), 0, 0));
            }
            card.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            ImageView chev = new ImageView(self.activity);
            chev.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, self.scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                    M3eComponents.dp(self.activity, 8), 0, 0, 0));

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> openLessonUnits(lesson));
            parent.addView(card, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
    }

    private void openLessonUnits(SkillsLesson lesson) {
        if (lesson == null) {
            return;
        }
        if (self.selectedLesson == null || self.selectedLesson.id != lesson.id) {
            self.clearUnitScopedState();
        }
        self.selectedLesson = lesson;
        self.navigateTo(M3eSkillsRenderer.VIEW_UNITS, self.activeContainer, true);
        self.loaders.loadUnits(lesson.id, false);
        self.loaders.loadLessonFiles(lesson.id, false);
    }

    private void buildTabResults(LinearLayout parent) {
        if (self.resultsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        if (self.resultsLoading && !self.resultsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.resultsError) && self.courseResult == null) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.resultsError,
                    v -> self.loaders.loadCourseTab(M3eSkillsRenderer.TAB_RESULTS, true)), M3eComponents.matchWrap());
            return;
        }
        if (self.courseResult == null || (isBlank(self.courseResult.onlineResult)
                && isBlank(self.courseResult.attendanceResult)
                && isBlank(self.courseResult.practiceResult)
                && isBlank(self.courseResult.overallResult)
                && isBlank(self.courseResult.note))) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_results_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        // Calm MD3EX status hero
        int overallTone = self.textHelpers.classifyStatusTone(self.courseResult.overallResult);
        int heroBg = overallTone > 0 ? self.textHelpers.positiveBg()
                : (overallTone < 0 ? self.textHelpers.mutedErrorBg() : self.scheme.primaryContainer);
        int heroFg = overallTone > 0 ? self.textHelpers.positiveFg()
                : (overallTone < 0 ? self.textHelpers.mutedErrorFg() : self.scheme.onPrimaryContainer);
        int heroStroke = overallTone < 0 ? self.textHelpers.mutedErrorStroke() : M3eColorScheme.withAlpha(heroFg, 38);

        LinearLayout hero = M3eComponents.hRow(self.activity);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = M3eComponents.dp(self.activity, 18);
        hero.setPadding(hPad, hPad, hPad, hPad);
        hero.setBackground(M3eShapes.roundedRectWithStroke(self.activity, heroBg, 28f, heroStroke, 1f));

        FrameLayout medal = new FrameLayout(self.activity);
        int mSz = M3eComponents.dp(self.activity, 52);
        M3eShapes.ShapeType mShape = overallTone > 0 ? M3eShapes.ShapeType.CLOVER_4 : M3eShapes.ShapeType.COOKIE_7;
        M3eShapes.ExpressiveShapeView mShapeView = new M3eShapes.ExpressiveShapeView(
                self.activity, mShape, M3eColorScheme.withAlpha(heroFg, self.scheme.isDark ? 42 : 28));
        mShapeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medal.addView(mShapeView, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.MATCH));
        ImageView mIcon = new ImageView(self.activity);
        mIcon.setImageDrawable(M3eIcons.get(
                self.activity,
                overallTone > 0 ? M3eIcons.Icon.CHECK
                        : (overallTone < 0 ? M3eIcons.Icon.ERROR : M3eIcons.Icon.STAR),
                24f, heroFg));
        mIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medal.addView(mIcon, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 24), M3eComponents.dp(self.activity, 24), Gravity.CENTER));
        hero.addView(medal, M3eComponents.marginLp(
                mSz, mSz, 0, 0, M3eComponents.dp(self.activity, 16), 0));

        LinearLayout heroText = M3eComponents.col(self.activity);
        heroText.addView(M3eTypography.text(
                self.activity, TdtuM3eStrings.get("skills_results_overall"),
                M3eTypography.Role.LABEL_LARGE, M3eColorScheme.withAlpha(heroFg, 215)));
        TextView overallTv = M3eTypography.text(
                self.activity,
                !isBlank(self.courseResult.overallResult) ? self.courseResult.overallResult : "-",
                M3eTypography.Role.HEADLINE_MEDIUM,
                heroFg
        );
        overallTv.setTypeface(M3eTypography.typeface(900));
        heroText.addView(overallTv, M3eComponents.marginLp(
                M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 2), 0, 0));
        hero.addView(heroText, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));
        parent.addView(hero, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));

        // Actionable "Why it's not passed yet" callout card
        int onlineTone = self.textHelpers.classifyStatusTone(self.courseResult.onlineResult);
        int attTone = self.textHelpers.classifyStatusTone(self.courseResult.attendanceResult);
        int practiceTone = self.textHelpers.classifyStatusTone(self.courseResult.practiceResult);
        if (overallTone < 0 || onlineTone < 0 || attTone < 0 || practiceTone < 0) {
            View whyCard = buildResultWhyCard(onlineTone, attTone, practiceTone);
            if (whyCard != null) {
                parent.addView(whyCard, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
            }
        }

        // Balanced 3-row breakdown
        M3eComponents.SegmentedListContainer breakdown = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.EXPLORE,
                self.scheme.primaryContainer,
                self.scheme.onPrimaryContainer,
                TdtuM3eStrings.get("skills_results_online"),
                self.courseResult.onlineResult), null);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.CALENDAR,
                self.scheme.secondaryContainer,
                self.scheme.onSecondaryContainer,
                TdtuM3eStrings.get("skills_results_attendance"),
                self.courseResult.attendanceResult), null);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.DOCUMENT,
                self.scheme.tertiaryContainer,
                self.scheme.onTertiaryContainer,
                TdtuM3eStrings.get("skills_results_practice"),
                self.courseResult.practiceResult), null);
        parent.addView(breakdown, M3eComponents.matchWrap());

        if (!isBlank(self.courseResult.note)) {
            LinearLayout noteCard = M3eComponents.col(self.activity);
            int np = M3eComponents.dp(self.activity, 16);
            noteCard.setPadding(np, np, np, np);
            noteCard.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.surfaceContainer, 22f));
            noteCard.addView(M3eTypography.text(
                    self.activity, self.courseResult.note, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface));
            parent.addView(noteCard, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));
        }
    }

    private View buildResultWhyCard(int onlineTone, int attTone, int practiceTone) {
        LinearLayout card = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, self.textHelpers.cautionBg(), 24f,
                M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), 64), 1f));

        LinearLayout header = M3eComponents.hRow(self.activity);
        ImageView icon = new ImageView(self.activity);
        icon.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.INFO, 18f, self.textHelpers.cautionFg()));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                0, 0, M3eComponents.dp(self.activity, 8), 0));
        TextView title = M3eTypography.text(
                self.activity, TdtuM3eStrings.get("skills_result_why_title"),
                M3eTypography.Role.TITLE_SMALL, self.textHelpers.cautionFg());
        title.setTypeface(M3eTypography.typeface(800));
        header.addView(title, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        int reasonsAdded = 0;
        long nowMs = System.currentTimeMillis();

        if (practiceTone < 0) {
            SkillsSubmission targetSub = null;
            for (int i = 0; i < self.submissions.size(); i++) {
                SkillsSubmission s = self.submissions.get(i);
                if (!s.isSubmitted()) {
                    targetSub = s;
                    break;
                }
            }
            if (targetSub == null && !self.submissions.isEmpty()) {
                targetSub = self.submissions.get(0);
            }
            boolean hasUnsubmitted = (targetSub != null && !targetSub.isSubmitted());
            String msg = hasUnsubmitted
                    ? TdtuM3eStrings.get("skills_result_reason_practice_unsubmitted")
                    : TdtuM3eStrings.get("skills_result_reason_practice_generic");
            TextView rTv = M3eTypography.text(self.activity, msg, M3eTypography.Role.BODY_MEDIUM, self.textHelpers.cautionFg());
            card.addView(rTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));

            if (targetSub != null && !isBlank(targetSub.endTime)) {
                String dueText = formatDueBadge(targetSub.endTime, nowMs);
                card.addView(self.uiBuilders.buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dueText,
                        M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), self.scheme.isDark ? 36 : 26),
                        self.textHelpers.cautionFg(), true
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
            }
            card.addView(M3eScreenKit.createPillButton(
                    self.activity,
                    TdtuM3eStrings.get("skills_result_go_reports"),
                    M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), self.scheme.isDark ? 38 : 28),
                    self.textHelpers.cautionFg(),
                    v -> switchCourseTab(M3eSkillsRenderer.TAB_REPORTS)
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            reasonsAdded++;
        }

        if (onlineTone < 0) {
            TextView oTv = M3eTypography.text(
                    self.activity, TdtuM3eStrings.get("skills_result_reason_online"),
                    M3eTypography.Role.BODY_MEDIUM, self.textHelpers.cautionFg());
            card.addView(oTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            SkillsCourse c = self.detailCourse != null ? self.detailCourse : self.selectedCourse;
            if (c != null && !isBlank(c.endOnlineTime)) {
                String onDue = M3eSkillsText.formatSkillsDate(c.endOnlineTime);
                card.addView(self.uiBuilders.buildWrappingPill(
                        M3eIcons.Icon.CLOCK,
                        self.textHelpers.formatWithFallback("skills_online_until_fmt", onDue, onDue),
                        M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), self.scheme.isDark ? 36 : 26),
                        self.textHelpers.cautionFg(), true
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
            }
            card.addView(M3eScreenKit.createPillButton(
                    self.activity,
                    TdtuM3eStrings.get("skills_result_go_online"),
                    M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), self.scheme.isDark ? 38 : 28),
                    self.textHelpers.cautionFg(),
                    v -> switchCourseTab(M3eSkillsRenderer.TAB_ONLINE)
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            reasonsAdded++;
        }

        if (attTone < 0) {
            TextView aTv = M3eTypography.text(
                    self.activity, TdtuM3eStrings.get("skills_result_reason_attendance"),
                    M3eTypography.Role.BODY_MEDIUM, self.textHelpers.cautionFg());
            card.addView(aTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            reasonsAdded++;
        }

        return reasonsAdded > 0 ? card : null;
    }

    private void switchCourseTab(int tabIdx) {
        if (self.selectedTab == tabIdx) {
            return;
        }
        self.saveCurrentScrollPosition();
        self.selectedTab = tabIdx;
        self.renderSeq++;
        self.loaders.loadCourseTab(tabIdx, false);
        self.renderCurrent(self.activeContainer);
    }

    private View buildResultBreakdownRow(
            M3eIcons.Icon icon,
            int badgeBg,
            int badgeFg,
            String label,
            String value
    ) {
        LinearLayout row = M3eComponents.hRow(self.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(self.activity, 60));
        row.setPadding(
                M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 12),
                M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 12));

        FrameLayout badge = new FrameLayout(self.activity);
        int bSz = M3eComponents.dp(self.activity, 36);
        M3eShapes.ExpressiveShapeView bShape = new M3eShapes.ExpressiveShapeView(
                self.activity, M3eShapes.ShapeType.COOKIE_4, badgeBg);
        bShape.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(bShape, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.MATCH));
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 17f, badgeFg));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(iv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 17), M3eComponents.dp(self.activity, 17), Gravity.CENTER));
        row.addView(badge, M3eComponents.marginLp(
                bSz, bSz, 0, 0, M3eComponents.dp(self.activity, 12), 0));

        TextView lbl = M3eTypography.text(self.activity, label, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        lbl.setTypeface(M3eTypography.typeface(700));
        row.addView(lbl, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

        String resolved = !isBlank(value) ? value : "-";
        row.addView(self.uiBuilders.buildStatusPill(resolved), M3eComponents.marginLp(
                M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, M3eComponents.dp(self.activity, 10), 0, 0, 0));
        return row;
    }

    private String formatDueBadge(String endRaw, long nowMs) {
        String dueFmt = M3eSkillsText.formatSkillsDate(endRaw);
        String base = self.textHelpers.formatWithFallback("skills_report_due_fmt", dueFmt, dueFmt);
        int days = TdtuSkillsModels.daysRemaining(endRaw, nowMs);
        if (days == 0) {
            return base + M3eSkillsRenderer.MIDDLE_DOT + TdtuM3eStrings.get("skills_report_due_today");
        }
        if (days > 0) {
            String left = self.textHelpers.formatWithFallback("skills_report_days_left_fmt", days + "d", days);
            return base + M3eSkillsRenderer.MIDDLE_DOT + left;
        }
        return base;
    }

    private void buildTabReports(LinearLayout parent) {
        if (self.submissionsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        if (self.submissionsLoading && !self.submissionsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.submissionsError) && self.submissions.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.submissionsError,
                    v -> self.loaders.loadCourseSubmissions(self.selectedCourse.courseId, true)), M3eComponents.matchWrap());
            return;
        }

        if (self.submissions.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_reports_empty")),
                    M3eComponents.matchWrap());
        } else {
            long nowMs = System.currentTimeMillis();
            for (int i = 0; i < self.submissions.size(); i++) {
                final SkillsSubmission sub = self.submissions.get(i);
                int subState = TdtuSkillsModels.classifySubmissionState(sub, nowMs);
                LinearLayout card = M3eComponents.col(self.activity);
                int pad = M3eComponents.dp(self.activity, 16);
                card.setPadding(pad, pad, pad, pad);
                int borderColor = subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING
                        ? M3eColorScheme.withAlpha(self.textHelpers.cautionFg(), 120)
                        : (subState == TdtuSkillsModels.SUBMISSION_STATE_OVERDUE
                                ? self.textHelpers.mutedErrorStroke()
                                : M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90));
                card.setBackground(M3eShapes.roundedRectWithStroke(
                        self.activity, self.scheme.surfaceContainer, 24f, borderColor,
                        subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING ? 1.25f : 0.75f));

                TextView title = M3eTypography.text(
                        self.activity, M3eSkillsText.safeStr(sub.submissionName), M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
                title.setTypeface(M3eTypography.typeface(800));
                card.addView(title, M3eComponents.matchWrap());

                if (subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING) {
                    card.addView(buildSubmissionWarningBanner(
                            self.textHelpers.cautionBg(), self.textHelpers.cautionFg(), M3eIcons.Icon.ERROR,
                            TdtuM3eStrings.get("skills_report_not_submitted"),
                            TdtuM3eStrings.get("skills_report_not_submitted_msg"),
                            !isBlank(sub.endTime) ? formatDueBadge(sub.endTime, nowMs) : "",
                            sub.allowLate
                    ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                } else if (subState == TdtuSkillsModels.SUBMISSION_STATE_OVERDUE) {
                    card.addView(buildSubmissionWarningBanner(
                            self.textHelpers.mutedErrorBg(), self.textHelpers.mutedErrorFg(), M3eIcons.Icon.ERROR,
                            TdtuM3eStrings.get("skills_report_overdue"),
                            TdtuM3eStrings.get("skills_report_overdue_msg"),
                            !isBlank(sub.endTime) ? formatDueBadge(sub.endTime, nowMs) : "",
                            sub.allowLate
                    ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                } else if (subState == TdtuSkillsModels.SUBMISSION_STATE_SUBMITTED) {
                    card.addView(M3eScreenKit.buildSmallPill(
                            self.activity, M3eIcons.Icon.CHECK, TdtuM3eStrings.get("skills_report_submitted"),
                            self.textHelpers.positiveBg(), self.textHelpers.positiveFg(), false
                    ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
                } else {
                    card.addView(M3eScreenKit.buildSmallPill(
                            self.activity, M3eIcons.Icon.CALENDAR, TdtuM3eStrings.get("skills_report_upcoming"),
                            self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
                    ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
                }

                String window = M3eSkillsText.joinNonEmpty(
                        M3eSkillsRenderer.EN_DASH, M3eSkillsText.formatSkillsDate(sub.startTime), M3eSkillsText.formatSkillsDate(sub.endTime));
                if (!isBlank(window)) {
                    card.addView(self.uiBuilders.buildWrappingPill(
                            M3eIcons.Icon.CLOCK, window,
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true
                    ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
                }
                if (!isBlank(sub.submissionType)) {
                    card.addView(M3eScreenKit.buildSmallPill(
                            self.activity, null, sub.submissionType,
                            self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
                    ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
                }

                if (!isBlank(sub.descriptionHtml)) {
                    card.addView(self.uiBuilders.buildSafeHtmlTextView(
                            sub.descriptionHtml, M3eTypography.Role.BODY_MEDIUM,
                            self.scheme.primary, self.scheme.surfaceContainer),
                            M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                }
                if (!isBlank(sub.uploadedFiles)) {
                    card.addView(self.uiBuilders.buildWrappingPill(
                            M3eIcons.Icon.DOCUMENT, sub.uploadedFiles,
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false
                    ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
                }

                card.addView(M3eScreenKit.createPillButton(
                        self.activity,
                        TdtuM3eStrings.get("skills_open_web"),
                        self.scheme.primaryContainer,
                        self.scheme.onPrimaryContainer,
                        v -> self.textHelpers.openPortal(sub.submissionName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));

                parent.addView(card, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
            }
        }

        if (!self.sampleReports.isEmpty()) {
            parent.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_sample_reports"), null),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, M3eComponents.dp(self.activity, 8)));
            parent.addView(self.uiBuilders.buildDocumentList(self.sampleReports), M3eComponents.matchWrap());
        }
    }

    private View buildSubmissionWarningBanner(
            int bg,
            int fg,
            M3eIcons.Icon icon,
            String headline,
            String bodyMsg,
            String dueBadge,
            boolean allowLate
    ) {
        LinearLayout box = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 12);
        box.setPadding(pad, pad, pad, pad);
        box.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, bg, 18f, M3eColorScheme.withAlpha(fg, 76), 1f));

        LinearLayout top = M3eComponents.hRow(self.activity);
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 18f, fg));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        top.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                0, 0, M3eComponents.dp(self.activity, 8), 0));
        TextView headTv = M3eTypography.text(self.activity, headline, M3eTypography.Role.LABEL_LARGE, fg);
        headTv.setTypeface(M3eTypography.typeface(800));
        top.addView(headTv, M3eComponents.wrapWrap());
        box.addView(top, M3eComponents.matchWrap());

        if (!isBlank(bodyMsg)) {
            box.addView(M3eTypography.text(self.activity, bodyMsg, M3eTypography.Role.BODY_SMALL, fg),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
        }
        if (!isBlank(dueBadge)) {
            box.addView(self.uiBuilders.buildWrappingPill(
                    M3eIcons.Icon.CLOCK, dueBadge,
                    M3eColorScheme.withAlpha(fg, self.scheme.isDark ? 36 : 24), fg, true
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
        }
        if (allowLate) {
            box.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("skills_report_late_allowed"),
                    M3eColorScheme.withAlpha(fg, self.scheme.isDark ? 28 : 20), fg, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
        }
        return box;
    }

    private void buildTabGroup(LinearLayout parent) {
        if (self.groupFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        if (self.groupLoading && !self.groupLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.groupError) && self.groupMembers.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.groupError,
                    v -> self.loaders.loadGroupRoster(self.selectedCourse.courseId, self.selectedCourse.groupId, true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (self.groupMembers.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_group_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        String groupTitle = !isBlank(self.groupMembers.get(0).groupName)
                ? self.groupMembers.get(0).groupName
                : M3eSkillsText.formatGroupLabel(self.selectedCourse != null ? self.selectedCourse.groupId : "");
        if (!isBlank(groupTitle)) {
            parent.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.PERSON, groupTitle, String.valueOf(self.groupMembers.size())),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        for (int i = 0; i < self.groupMembers.size(); i++) {
            SkillsGroupMember m = self.groupMembers.get(i);
            LinearLayout row = M3eComponents.hRow(self.activity);
            int padH = M3eComponents.dp(self.activity, 14);
            int padV = M3eComponents.dp(self.activity, 12);
            row.setPadding(padH, padV, padH, padV);

            String cleanName = M3eSkillsText.stripLeadingStudentId(m.studentName, m.studentId);
            String displayName = !isBlank(cleanName) ? cleanName : M3eSkillsText.safeStr(m.studentName);

            int avatarBg = m.leader ? self.scheme.tertiaryContainer
                    : (i % 2 == 0 ? self.scheme.primaryContainer : self.scheme.secondaryContainer);
            int avatarFg = m.leader ? self.scheme.onTertiaryContainer
                    : (i % 2 == 0 ? self.scheme.onPrimaryContainer : self.scheme.onSecondaryContainer);
            M3eShapes.ExpressiveShapeView avatar = new M3eShapes.ExpressiveShapeView(
                    self.activity, m.leader ? M3eShapes.ShapeType.COOKIE_7 : M3eShapes.ShapeType.SQUIRCLE, avatarBg);
            avatar.setLabel(M3eSkillsText.computeInitials(displayName, m.studentId), avatarFg, 13f);
            row.addView(avatar, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 42), M3eComponents.dp(self.activity, 42),
                    0, 0, M3eComponents.dp(self.activity, 12), 0));

            LinearLayout col = M3eComponents.col(self.activity);
            TextView name = M3eTypography.text(
                    self.activity, displayName, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            col.addView(name, M3eComponents.matchWrap());
            if (!isBlank(m.studentId)) {
                TextView id = M3eTypography.tabularText(
                        self.activity, m.studentId, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
                col.addView(id, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 2), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            if (m.leader) {
                row.addView(M3eScreenKit.buildSmallPill(
                        self.activity, M3eIcons.Icon.STAR, TdtuM3eStrings.get("skills_group_leader"),
                        self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer, false),
                        M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, M3eComponents.dp(self.activity, 8), 0, 0, 0));
            }
            list.addRow(row, null);
        }
        parent.addView(list, M3eComponents.matchWrap());
    }

    private void buildTabInfo(LinearLayout parent, SkillsCourse course) {
        if (self.detailLoading && isBlank(course.descriptionHtml)) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
        } else if (!isBlank(course.descriptionHtml)) {
            parent.addView(self.uiBuilders.buildHtmlSectionCard(
                    M3eIcons.Icon.INFO,
                    TdtuM3eStrings.get("skills_intro_title"),
                    course.descriptionHtml,
                    self.scheme.surfaceContainer,
                    self.scheme.primary
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
        }

        if (self.rulesLoading && isBlank(self.rulesHtml)) {
            parent.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
        } else if (!isBlank(self.rulesHtml)) {
            parent.addView(self.uiBuilders.buildHtmlSectionCard(
                    M3eIcons.Icon.SHIELD,
                    TdtuM3eStrings.get("skills_rules_title"),
                    self.rulesHtml,
                    self.scheme.surfaceContainer,
                    self.scheme.tertiary
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
        } else if (!isBlank(self.rulesError)) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.rulesError,
                    v -> self.loaders.loadCourseRules(course.courseId, true)),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 12)));
        }

        if (!self.refDocs.isEmpty()) {
            parent.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_ref_docs"), null),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 4), 0, M3eComponents.dp(self.activity, 8)));
            parent.addView(self.uiBuilders.buildDocumentList(self.refDocs), M3eComponents.matchWrap());
        }

        if (isBlank(course.descriptionHtml) && isBlank(self.rulesHtml) && self.refDocs.isEmpty()
                && !self.detailLoading && !self.rulesLoading && !self.refDocsLoading) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("empty_data")), M3eComponents.matchWrap());
        }
    }
}
