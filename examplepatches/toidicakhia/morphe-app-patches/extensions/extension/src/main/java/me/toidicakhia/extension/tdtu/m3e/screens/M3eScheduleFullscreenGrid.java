package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.graphics.Color;
import android.graphics.Outline;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Map;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eBackdropBlurView;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Fullscreen timetable grid overlay. */
final class M3eScheduleFullscreenGrid {
    private final M3eScheduleScreen self;

    M3eScheduleFullscreenGrid(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Fullscreen Grid Overlay
    // -------------------------------------------------------------------------

    void syncFullscreenA11yMask(boolean fullScreen) {
        if (self.rootFrame == null) {
            return;
        }
        if (fullScreen) {
            for (int i = 0; i < self.rootFrame.getChildCount(); i++) {
                View child = self.rootFrame.getChildAt(i);
                if (child == null || child == self.fullscreenOverlay) {
                    continue;
                }
                if (!self.savedFullscreenA11y.containsKey(child)) {
                    self.savedFullscreenA11y.put(child, child.getImportantForAccessibility());
                }
                if (child.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                    child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                }
            }
        } else {
            for (int i = 0; i < self.rootFrame.getChildCount(); i++) {
                View child = self.rootFrame.getChildAt(i);
                if (child == null || child == self.fullscreenOverlay) {
                    continue;
                }
                Integer prev = self.savedFullscreenA11y.remove(child);
                int restore = prev != null
                        ? prev
                        : (child == self.topScrim
                                ? View.IMPORTANT_FOR_ACCESSIBILITY_NO
                                : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
                if (child.getImportantForAccessibility() != restore) {
                    child.setImportantForAccessibility(restore);
                }
            }
            for (Map.Entry<View, Integer> entry : self.savedFullscreenA11y.entrySet()) {
                View v = entry.getKey();
                Integer prev = entry.getValue();
                if (v != null && prev != null && v.getImportantForAccessibility() != prev) {
                    v.setImportantForAccessibility(prev);
                }
            }
            self.savedFullscreenA11y.clear();
        }
    }

    void setGridFullscreen(boolean enter) {
        if (self.fullscreenOverlay == null || enter == self.gridFullscreen) {
            return;
        }
        self.gridFullscreen = enter;
        self.fullscreenOverlay.animate().setListener(null).cancel();
        M3eBlur.applyViewBlur(self.scrollView, self.ctx, enter);

        if (enter) {
            syncFullscreenA11yMask(true);
            self.header.applyFullscreenPadding();
            renderFullscreenOverlay();
            self.fullscreenOverlay.setVisibility(View.VISIBLE);
            if (self.fullScreenChromeListener != null) {
                self.fullScreenChromeListener.onFullScreenChanged(true);
            }
            if (M3eMotion.areAnimationsEnabled()) {
                self.fullscreenOverlay.setAlpha(0f);
                self.fullscreenOverlay.setScaleX(0.94f);
                self.fullscreenOverlay.setScaleY(0.94f);
                self.fullscreenOverlay.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(260L)
                        .setInterpolator(M3eMotion.expressiveSpatial())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                self.fullscreenOverlay.setAlpha(1f);
                                self.fullscreenOverlay.setScaleX(1f);
                                self.fullscreenOverlay.setScaleY(1f);
                                self.fullscreenOverlay.animate().setListener(null);
                                if (self.gridFullscreen && self.scrollView != null) {
                                    self.scrollView.setVisibility(View.INVISIBLE);
                                }
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            } else {
                self.fullscreenOverlay.setAlpha(1f);
                self.fullscreenOverlay.setScaleX(1f);
                self.fullscreenOverlay.setScaleY(1f);
                if (self.scrollView != null) {
                    self.scrollView.setVisibility(View.INVISIBLE);
                }
            }
        } else {
            if (self.scrollView != null) {
                self.scrollView.setVisibility(View.VISIBLE);
            }
            syncFullscreenA11yMask(false);
            if (self.fullScreenChromeListener != null) {
                self.fullScreenChromeListener.onFullScreenChanged(false);
            }
            if (M3eMotion.areAnimationsEnabled()) {
                self.fullscreenOverlay.animate()
                        .alpha(0f)
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .setDuration(200L)
                        .setInterpolator(M3eMotion.defaultEffects())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                self.fullscreenOverlay.setVisibility(View.GONE);
                                if (self.fullscreenToolbarBlur != null) {
                                    self.fullscreenToolbarBlur.detachBackdropSource();
                                    self.fullscreenToolbarBlur = null;
                                }
                                self.fullscreenOverlay.removeAllViews();
                                self.fullscreenOverlay.setAlpha(1f);
                                self.fullscreenOverlay.setScaleX(1f);
                                self.fullscreenOverlay.setScaleY(1f);
                                self.fullscreenOverlay.animate().setListener(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            } else {
                self.fullscreenOverlay.setVisibility(View.GONE);
                if (self.fullscreenToolbarBlur != null) {
                    self.fullscreenToolbarBlur.detachBackdropSource();
                    self.fullscreenToolbarBlur = null;
                }
                self.fullscreenOverlay.removeAllViews();
                self.fullscreenOverlay.setAlpha(1f);
                self.fullscreenOverlay.setScaleX(1f);
                self.fullscreenOverlay.setScaleY(1f);
            }
        }
    }

    void exitFullscreenImmediate() {
        boolean wasOpen = self.gridFullscreen;
        self.gridFullscreen = false;
        self.fsScrollY = 0;
        if (self.activeFsScroll != null && self.pendingFsScrollRestore != null) {
            self.activeFsScroll.removeCallbacks(self.pendingFsScrollRestore);
            self.pendingFsScrollRestore = null;
        }
        self.activeFsScroll = null;
        if (self.scrollView != null) {
            self.scrollView.setVisibility(View.VISIBLE);
        }
        syncFullscreenA11yMask(false);
        M3eBlur.applyViewBlur(self.scrollView, self.ctx, false);
        if (self.fullscreenOverlay != null) {
            self.fullscreenOverlay.animate().setListener(null).cancel();
            self.fullscreenOverlay.setVisibility(View.GONE);
            if (self.fullscreenToolbarBlur != null) {
                self.fullscreenToolbarBlur.detachBackdropSource();
                self.fullscreenToolbarBlur = null;
            }
            self.fullscreenOverlay.removeAllViews();
            self.fullscreenOverlay.setAlpha(1f);
            self.fullscreenOverlay.setScaleX(1f);
            self.fullscreenOverlay.setScaleY(1f);
        }
        if (wasOpen && self.fullScreenChromeListener != null) {
            self.fullScreenChromeListener.onFullScreenChanged(false);
        }
    }

    void renderFullscreenOverlay() {
        if (self.fullscreenOverlay == null) {
            return;
        }
        if (self.activeFsScroll != null) {
            if (self.pendingFsScrollRestore != null) {
                self.activeFsScroll.removeCallbacks(self.pendingFsScrollRestore);
                self.pendingFsScrollRestore = null;
            }
            self.activeFsScroll = null;
        }
        if (self.fullscreenToolbarBlur != null) {
            self.fullscreenToolbarBlur.detachBackdropSource();
            self.fullscreenToolbarBlur = null;
        }
        self.fullscreenOverlay.removeAllViews();

        FrameLayout container = new FrameLayout(self.ctx);
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();

        boolean isExams = (self.section == M3eScheduleScreen.SECTION_EXAMS);
        boolean canPrev;
        boolean canNext;
        String rangeLabel;
        View.OnClickListener onPrev;
        View.OnClickListener onNext;

        if (isExams) {
            self.examSection.recomputeExamWeekBounds();
            String monday = self.examWeekMondayIso != null && !self.examWeekMondayIso.isEmpty()
                    ? self.examWeekMondayIso
                    : M3eScheduleUi.mondayOfIso(todayIso);
            canPrev = self.examMinWeekMondayIso != null && monday != null
                    && monday.compareTo(self.examMinWeekMondayIso) > 0;
            canNext = self.examMaxWeekMondayIso != null && monday != null
                    && monday.compareTo(self.examMaxWeekMondayIso) < 0;
            rangeLabel = M3eScheduleUi.formatCompactDayMonthRange(monday);
            onPrev = v -> self.examSection.shiftExamWeek(-1);
            onNext = v -> self.examSection.shiftExamWeek(1);
        } else {
            TdtuM3eModels.WeekData curWeek = self.uiHelpers.getActiveWeekData();
            String monday = self.uiHelpers.resolveWeekMondayIso(curWeek, self.selectedDateIso);
            boolean hasBoundWeeks = self.bundle != null && !self.bundle.weeks.isEmpty() && self.activeWeekIndex >= 0;
            canPrev = !hasBoundWeeks || self.activeWeekIndex > 0;
            canNext = !hasBoundWeeks || self.activeWeekIndex < self.bundle.weeks.size() - 1;
            rangeLabel = M3eScheduleUi.formatCompactDayMonthRange(monday);
            onPrev = v -> self.timetable.shiftWeek(-1);
            onNext = v -> self.timetable.shiftWeek(1);
        }

        // Floating 48dp MD3E toolbar wrapped in a clipped 24dp blur surface
        FrameLayout toolbarWrap = new FrameLayout(self.ctx);
        toolbarWrap.setElevation(M3eComponents.dpF(self.ctx, 8f));
        toolbarWrap.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (view.getWidth() > 0 && view.getHeight() > 0) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), M3eComponents.dpF(self.ctx, 24f));
                }
            }
        });
        toolbarWrap.setClipToOutline(true);

        M3eBackdropBlurView toolbarBlur = new M3eBackdropBlurView(self.ctx);
        toolbarWrap.addView(toolbarBlur, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));

        LinearLayout toolbar = M3eComponents.hRow(self.ctx);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        toolbar.setPadding(
                M3eComponents.dp(self.ctx, 2), 0,
                M3eComponents.dp(self.ctx, 2), 0
        );
        if (M3eBlur.isEnabled()) {
            toolbar.setBackground(null);
            toolbarBlur.updateStyle(self.scheme, self.scheme.surfaceContainerHigh, 24f, true);
        } else {
            toolbarBlur.updateStyle(self.scheme, self.scheme.surfaceContainerHigh, 24f, true);
            toolbar.setBackground(M3eBlur.createGlassBackground(
                    self.ctx, self.scheme, self.scheme.surfaceContainerHigh, 24f, true));
        }
        toolbarWrap.addView(toolbar, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));

        int btnSize = M3eComponents.dp(self.ctx, 48);
        FrameLayout exitBtn = self.uiHelpers.buildIconButton(
                M3eIcons.Icon.FULLSCREEN_EXIT,
                TdtuM3eStrings.get("schedule_grid_exit_fullscreen"),
                v -> setGridFullscreen(false)
        );
        toolbar.addView(exitBtn, new LinearLayout.LayoutParams(btnSize, btnSize));

        LinearLayout weekNav = M3eComponents.hRow(self.ctx);
        weekNav.setGravity(Gravity.CENTER);
        weekNav.addView(self.uiHelpers.buildSmallNavBtn(true, canPrev, onPrev), new LinearLayout.LayoutParams(btnSize, btnSize));

        boolean narrowFs = self.header.isNarrowPortrait();
        TextView rangeTv = M3eTypography.tabularText(self.ctx, rangeLabel, M3eTypography.Role.LABEL_LARGE, self.scheme.onSurface);
        rangeTv.setSingleLine(true);
        rangeTv.setEllipsize(TextUtils.TruncateAt.END);
        rangeTv.setGravity(Gravity.CENTER);
        rangeTv.setPadding(0, 0, 0, 0);
        if (narrowFs) {
            rangeTv.setLetterSpacing(-0.02f);
        }
        weekNav.addView(rangeTv, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));

        weekNav.addView(self.uiHelpers.buildSmallNavBtn(false, canNext, onNext), new LinearLayout.LayoutParams(btnSize, btnSize));
        toolbar.addView(weekNav, new LinearLayout.LayoutParams(0, btnSize, 1f));

        String fitLabel = self.gridFitToViewport
                ? TdtuM3eStrings.get("schedule_grid_scroll_week")
                : TdtuM3eStrings.get("schedule_grid_fit_week");
        FrameLayout fitBtn = self.uiHelpers.buildTouchPill(
                fitLabel,
                null,
                self.gridFitToViewport ? self.scheme.primaryContainer : self.scheme.secondaryContainer,
                self.gridFitToViewport ? self.scheme.onPrimaryContainer : self.scheme.onSecondaryContainer,
                Color.TRANSPARENT,
                narrowFs ? 8 : 10,
                v -> {
                    self.gridFitToViewport = !self.gridFitToViewport;
                    self.loader.renderBodyPreservingScroll();
                }
        );
        toolbar.addView(fitBtn, M3eComponents.wrapWrap());

        ScrollView fsScroll = new ScrollView(self.ctx);
        self.activeFsScroll = fsScroll;
        fsScroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
            if (self.activeFsScroll == v) {
                self.fsScrollY = y;
            }
        });
        fsScroll.setVerticalScrollBarEnabled(false);
        fsScroll.setFillViewport(false);
        fsScroll.setClipToPadding(false);
        boolean landFs = M3eComponents.isCompactLandscape(self.ctx);
        fsScroll.setPadding(0, M3eComponents.dp(self.ctx, landFs ? 50 : 56), 0, M3eComponents.dp(self.ctx, landFs ? 4 : 8));
        LinearLayout fsBody = M3eComponents.col(self.ctx);

        if (isExams) {
            if (self.loadingExams && self.exams.isEmpty()) {
                fsBody.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            } else if (self.examsError != null && self.exams.isEmpty()) {
                fsBody.addView(self.uiHelpers.buildErrorCard(self.examsError, v -> self.loader.loadExams(true)), M3eComponents.matchWrap());
            } else {
                String monday = self.examWeekMondayIso != null && !self.examWeekMondayIso.isEmpty()
                        ? self.examWeekMondayIso
                        : M3eScheduleUi.mondayOfIso(todayIso);
                M3eScheduleScreen.ExamContext ec = self.buildExamContext(todayIso, monday);
                self.examSection.renderExamGridView(fsBody, ec, true, self.gridFitToViewport, false);
            }
        } else {
            if (self.loadingTimetable && self.bundle == null) {
                fsBody.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            } else if (self.timetableError != null && self.bundle == null) {
                fsBody.addView(self.uiHelpers.buildErrorCard(self.timetableError, v -> self.loader.loadTimetable(true)), M3eComponents.matchWrap());
            } else {
                TdtuM3eModels.WeekData curWeek = self.uiHelpers.getActiveWeekData();
                String monday = self.uiHelpers.resolveWeekMondayIso(curWeek, self.selectedDateIso);
                M3eScheduleScreen.WeekContext wc = self.buildWeekContext(curWeek, monday, todayIso);
                self.agendaViews.renderShiftGridView(fsBody, wc, true, self.gridFitToViewport);
            }
        }

        if (self.fsScrollY > 0) {
            final int targetY = self.fsScrollY;
            self.pendingFsScrollRestore = () -> {
                self.pendingFsScrollRestore = null;
                if (self.activeFsScroll == fsScroll) {
                    fsScroll.scrollTo(0, targetY);
                }
            };
            fsScroll.post(self.pendingFsScrollRestore);
        }

        M3eBlur.BackdropSourceLayout fsBackdropSource = new M3eBlur.BackdropSourceLayout(self.ctx);
        fsScroll.addView(fsBody, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP));
        fsBackdropSource.addView(fsScroll, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));
        if (M3eBlur.isEnabled()) {
            toolbarBlur.setBackdropSource(fsBackdropSource);
            self.fullscreenToolbarBlur = toolbarBlur;
        } else {
            self.fullscreenToolbarBlur = null;
        }
        container.addView(fsBackdropSource, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));
        container.addView(toolbarWrap, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eComponents.dp(self.ctx, 48), Gravity.TOP));
        self.fullscreenOverlay.addView(container, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));
    }
}
