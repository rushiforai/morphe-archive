package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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

/** Guest hero card, the live / next schedule hero card and the bento row. */
final class M3eTodayHero {
    private final M3eTodayScreen self;
    boolean examChangesToday;
    boolean scheduleChangesToday;

    M3eTodayHero(M3eTodayScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Guest Hero Card
    // -------------------------------------------------------------------------

    View buildGuestHeroCard() {
        FrameLayout outer = new FrameLayout(self.ctx);
        outer.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.primaryContainer, 32f));
        M3eShapes.clipToRoundedRect(outer, 32f);

        // Decorative geometric shape peeking off corner
        M3eShapes.ExpressiveShapeView deco = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.SOFT_BURST, M3eColorScheme.withAlpha(self.scheme.primary, 36));
        deco.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int decoSize = M3eComponents.dp(self.ctx, 140);
        FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(decoSize, decoSize);
        dLp.gravity = Gravity.TOP | Gravity.END;
        dLp.setMargins(0, -M3eComponents.dp(self.ctx, 36), -M3eComponents.dp(self.ctx, 32), 0);
        outer.addView(deco, dLp);

        LinearLayout inner = M3eComponents.col(self.ctx);
        int pad = M3eComponents.dp(self.ctx, 22);
        inner.setPadding(pad, pad, pad, pad);

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.COOKIE_7, self.scheme.primary);
        badge.setIcon(M3eIcons.get(self.ctx, M3eIcons.Icon.SPARKLE, 22f, self.scheme.onPrimary), 0.48f);
        inner.addView(badge, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48)));

        TextView title = M3eTypography.text(
                self.ctx,
                TdtuM3eStrings.get("today_guest_banner_title"),
                M3eTypography.Role.HEADLINE_MEDIUM,
                self.scheme.onPrimaryContainer
        );
        inner.addView(title, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));

        TextView sub = M3eTypography.text(
                self.ctx,
                TdtuM3eStrings.get("today_guest_banner_sub"),
                M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 215)
        );
        inner.addView(sub, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, M3eComponents.dp(self.ctx, 18)));

        TextView cta = M3eTypography.text(
                self.ctx,
                TdtuM3eStrings.get("today_guest_sign_in"),
                M3eTypography.Role.LABEL_LARGE,
                self.scheme.onPrimary
        );
        cta.setGravity(Gravity.CENTER);
        cta.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        cta.setPadding(M3eComponents.dp(self.ctx, 24), M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 24), M3eComponents.dp(self.ctx, 12));
        cta.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onPrimary, 40)),
                M3eShapes.pill(self.scheme.primary),
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(cta, 0.95f);
        cta.setOnClickListener(v -> {
            if (self.host != null) {
                self.host.openLogin();
            }
        });
        inner.addView(cta, M3eComponents.wrapWrap());

        outer.addView(inner, new FrameLayout.LayoutParams(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP));
        return outer;
    }

    // -------------------------------------------------------------------------
    // Hero Live / Next Schedule Card (32dp radius)
    // -------------------------------------------------------------------------

    View buildScheduleHeroCard() {
        scheduleChangesToday = false;
        FrameLayout outer = new FrameLayout(self.ctx);
        outer.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.primaryContainer, 32f));
        M3eShapes.clipToRoundedRect(outer, 32f);

        // Subtle sculpted shape motif in top-right corner
        M3eShapes.ExpressiveShapeView deco = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.SUNNY, M3eColorScheme.withAlpha(self.scheme.primary, 28));
        deco.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int decoSize = M3eComponents.dp(self.ctx, 156);
        FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(decoSize, decoSize);
        dLp.gravity = Gravity.TOP | Gravity.END;
        dLp.setMargins(0, -M3eComponents.dp(self.ctx, 44), -M3eComponents.dp(self.ctx, 40), 0);
        outer.addView(deco, dLp);

        LinearLayout inner = M3eComponents.col(self.ctx);
        int pad = M3eComponents.dp(self.ctx, M3eComponents.isCompactLandscape(self.ctx) ? 14 : 20);
        inner.setPadding(pad, pad, pad, pad);

        if (self.loadingTimetable && self.timetableBundle == null) {
            LinearLayout loadRow = M3eComponents.hRow(self.ctx);
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(self.ctx);
            loader.setColors(self.scheme.primary, self.scheme.onPrimary);
            loadRow.addView(loader, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 44), M3eComponents.dp(self.ctx, 44)));
            TextView loadTv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.TITLE_MEDIUM, self.scheme.onPrimaryContainer);
            loadRow.addView(loadTv, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 14), 0, 0, 0));
            inner.addView(loadRow, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, M3eComponents.dp(self.ctx, 14)));
            outer.addView(inner, new FrameLayout.LayoutParams(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP));
            return outer;
        }

        if (self.timetableError != null && self.timetableBundle == null) {
            String msg = !TextUtils.isEmpty(self.timetableError)
                    ? self.timetableError : TdtuM3eStrings.get("error_generic");
            TextView errTitle = M3eTypography.text(
                    self.ctx,
                    M3eScreenKit.resolveErrorTitle(msg),
                    M3eTypography.Role.TITLE_MEDIUM,
                    self.scheme.onPrimaryContainer);
            inner.addView(errTitle);
            TextView errDetail = M3eTypography.text(
                    self.ctx,
                    msg,
                    M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 215));
            inner.addView(errDetail, M3eComponents.marginLp(
                    M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 4), 0, 0));
            TextView retryBtn = self.uiBuilders.buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), self.scheme.primary, self.scheme.onPrimary, v -> self.loader.loadData(true));
            inner.addView(retryBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));
            outer.addView(inner, new FrameLayout.LayoutParams(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP));
            return outer;
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int nowMin = TdtuM3eModels.currentMinutesOfDayVietnam();
        List<TdtuM3eModels.ScheduleClassItem> todayClasses =
                TdtuM3eModels.expandClassesForDate(self.timetableBundle, todayIso);
        TdtuM3eModels.ActiveClassState activeState =
                TdtuM3eModels.findCurrentOrNextClass(todayClasses, nowMin);
        scheduleChangesToday = activeState.current != null || activeState.next != null;

        TdtuM3eModels.ScheduleClassItem heroClass = null;
        String statusBadgeText;
        String timeHintText = "";
        boolean isLiveNow = false;
        boolean showingFutureDay = false;
        String futureDateIso = null;
        List<TdtuM3eModels.ScheduleClassItem> previewClasses = new ArrayList<>();

        if (activeState.current != null) {
            heroClass = activeState.current;
            isLiveNow = true;
            statusBadgeText = TdtuM3eStrings.get("today_hero_ongoing");
            timeHintText = TdtuM3eStrings.format("today_minutes_left", activeState.minutesUntilOrRemaining);
            for (TdtuM3eModels.ScheduleClassItem item : todayClasses) {
                if (item != heroClass && !"absent".equalsIgnoreCase(item.status) && !M3eTodayUi.hasClassEnded(item, nowMin)) {
                    previewClasses.add(item);
                }
            }
        } else if (activeState.next != null) {
            heroClass = activeState.next;
            statusBadgeText = TdtuM3eStrings.get("today_hero_upcoming");
            int mins = activeState.minutesUntilOrRemaining;
            if (mins >= 60) {
                timeHintText = TdtuM3eStrings.format("today_hours_until", mins / 60, mins % 60);
            } else {
                timeHintText = TdtuM3eStrings.format("today_minutes_until", Math.max(1, mins));
            }
            for (TdtuM3eModels.ScheduleClassItem item : todayClasses) {
                if (item != heroClass && !"absent".equalsIgnoreCase(item.status) && !M3eTodayUi.hasClassEnded(item, nowMin)) {
                    previewClasses.add(item);
                }
            }
        } else {
            // Either done for today or no classes today -> look ahead for next scheduled class day
            TdtuM3eModels.NextClassDay nextDay =
                    TdtuM3eModels.findNextScheduledClassDay(self.timetableBundle, todayIso, 60);
            if (nextDay != null && !nextDay.classes.isEmpty()) {
                showingFutureDay = true;
                futureDateIso = nextDay.dateIso;
                heroClass = nextDay.classes.get(0);
                int diff = TdtuM3eModels.diffDaysIso(todayIso, nextDay.dateIso);
                if (diff == 1) {
                    statusBadgeText = TdtuM3eStrings.get("tomorrow");
                } else {
                    int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(nextDay.dateIso);
                    statusBadgeText = (thu >= 2 ? TdtuM3eStrings.dayShort(thu) + " · " : "")
                            + TdtuM3eModels.isoToDmy(nextDay.dateIso);
                }
                for (int i = 1; i < nextDay.classes.size(); i++) {
                    previewClasses.add(nextDay.classes.get(i));
                }
            } else {
                if (todayClasses.isEmpty()) {
                    int todayThu = TdtuTodayScheduleEngine.isoDateToTdtuThu(todayIso);
                    boolean isWeekend = (todayThu == 7 || todayThu == 8);
                    if (TdtuM3eStrings.isVietnamese()) {
                        statusBadgeText = isWeekend ? "Cuối tuần" : "Trống lịch";
                    } else {
                        statusBadgeText = isWeekend ? "Weekend" : "Free day";
                    }
                } else {
                    statusBadgeText = TdtuM3eStrings.isVietnamese() ? "Hoàn thành" : "All done";
                }
            }
        }

        // Top Row: Live Status Pill + COOKIE_4 / SUNNY count medallion
        LinearLayout topRow = M3eComponents.hRow(self.ctx);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        int statusBg = isLiveNow ? self.scheme.primary : (showingFutureDay ? self.scheme.tertiaryContainer : self.scheme.surfaceContainerLowest);
        int statusFg = isLiveNow ? self.scheme.onPrimary : (showingFutureDay ? self.scheme.onTertiaryContainer : self.scheme.onSurface);
        LinearLayout statusPill = M3eComponents.hRow(self.ctx);
        statusPill.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6)
        );
        statusPill.setBackground(M3eShapes.pill(statusBg));
        if (isLiveNow) {
            View liveDot = new View(self.ctx);
            liveDot.setBackground(M3eShapes.pill(statusFg));
            statusPill.addView(liveDot, M3eComponents.marginLp(
                    M3eComponents.dp(self.ctx, 7), M3eComponents.dp(self.ctx, 7), 0, 0, M3eComponents.dp(self.ctx, 7), 0));
        }
        TextView statusTv = M3eTypography.tabularText(self.ctx, statusBadgeText, M3eTypography.Role.LABEL_MEDIUM, statusFg);
        statusTv.setSingleLine(true);
        statusPill.addView(statusTv);
        topRow.addView(statusPill, M3eComponents.wrapWrap());

        if (!timeHintText.isEmpty()) {
            TextView hintTv = M3eTypography.tabularText(
                    self.ctx, timeHintText, M3eTypography.Role.LABEL_MEDIUM,
                    M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 210)
            );
            hintTv.setSingleLine(true);
            hintTv.setEllipsize(TextUtils.TruncateAt.END);
            topRow.addView(hintTv, M3eComponents.marginLp(0, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 10), 0, 0, 0));
            ((LinearLayout.LayoutParams) hintTv.getLayoutParams()).weight = 1f;
        } else {
            View fill = new View(self.ctx);
            topRow.addView(fill, new LinearLayout.LayoutParams(0, 1, 1f));
        }

        // Expressive medallion showing count of classes today (or SUNNY badge when free)
        int medallionSize = M3eComponents.dp(self.ctx, 44);
        M3eShapes.ExpressiveShapeView medallion = new M3eShapes.ExpressiveShapeView(
                self.ctx,
                showingFutureDay ? M3eShapes.ShapeType.SUNNY : M3eShapes.ShapeType.COOKIE_4,
                showingFutureDay ? self.scheme.tertiary : self.scheme.primary
        );
        int displayCount = showingFutureDay
                ? (previewClasses.size() + (heroClass != null ? 1 : 0))
                : M3eTodayUi.countNonAbsent(todayClasses);
        if (displayCount > 0) {
            medallion.setLabel(String.valueOf(displayCount),
                    showingFutureDay ? self.scheme.onTertiary : self.scheme.onPrimary, 15f);
        } else {
            medallion.setIcon(M3eIcons.get(self.ctx, M3eIcons.Icon.SUN, 20f,
                    showingFutureDay ? self.scheme.onTertiary : self.scheme.onPrimary), 0.50f);
        }
        topRow.addView(medallion, new LinearLayout.LayoutParams(medallionSize, medallionSize));
        inner.addView(topRow, M3eComponents.matchWrap());

        // Center content
        if (heroClass != null) {
            TextView courseTv = M3eTypography.text(
                    self.ctx,
                    !heroClass.courseName.isEmpty() ? heroClass.courseName : heroClass.courseCode,
                    M3eTypography.Role.HEADLINE_MEDIUM,
                    self.scheme.onPrimaryContainer
            );
            courseTv.setMaxLines(2);
            courseTv.setEllipsize(TextUtils.TruncateAt.END);
            inner.addView(courseTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));

            // Meta pills flow row: wraps cleanly so chips never clip at any width or font scale
            boolean vi = TdtuM3eStrings.isVietnamese();
            boolean showRoomHints = self.uiBuilders.isRoomHintsEnabled();
            final int metaHSpacing = M3eComponents.dp(self.ctx, 6);
            final int metaVSpacing = M3eComponents.dp(self.ctx, 6);
            ViewGroup metaRow = new ViewGroup(self.ctx) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int maxW = MeasureSpec.getSize(widthMeasureSpec);
                    boolean bounded = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED;
                    int padL = getPaddingLeft();
                    int padR = getPaddingRight();
                    int padT = getPaddingTop();
                    int padB = getPaddingBottom();
                    int availW = bounded ? Math.max(0, maxW - padL - padR) : Integer.MAX_VALUE;
                    int x = 0;
                    int y = 0;
                    int rowH = 0;
                    int usedW = 0;
                    int childHSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child.getVisibility() == GONE) {
                            continue;
                        }
                        int childWSpec = bounded
                                ? MeasureSpec.makeMeasureSpec(availW, MeasureSpec.AT_MOST)
                                : MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                        child.measure(childWSpec, childHSpec);
                        int cw = child.getMeasuredWidth();
                        int ch = child.getMeasuredHeight();
                        if (x > 0 && x + metaHSpacing + cw > availW) {
                            y += rowH + metaVSpacing;
                            x = 0;
                            rowH = 0;
                        }
                        if (x > 0) {
                            x += metaHSpacing;
                        }
                        x += cw;
                        rowH = Math.max(rowH, ch);
                        usedW = Math.max(usedW, x);
                    }
                    int totalH = padT + padB + (getChildCount() > 0 ? y + rowH : 0);
                    int totalW = bounded ? maxW : (usedW + padL + padR);
                    setMeasuredDimension(
                            resolveSize(totalW, widthMeasureSpec),
                            resolveSize(totalH, heightMeasureSpec));
                }

                @Override
                protected void onLayout(boolean changed, int l, int t, int r, int b) {
                    int availW = Math.max(0, (r - l) - getPaddingLeft() - getPaddingRight());
                    int x = 0;
                    int y = 0;
                    int rowH = 0;
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child.getVisibility() == GONE) {
                            continue;
                        }
                        int cw = child.getMeasuredWidth();
                        int ch = child.getMeasuredHeight();
                        if (x > 0 && x + metaHSpacing + cw > availW) {
                            y += rowH + metaVSpacing;
                            x = 0;
                            rowH = 0;
                        }
                        if (x > 0) {
                            x += metaHSpacing;
                        }
                        int cl = getPaddingLeft() + x;
                        int ct = getPaddingTop() + y;
                        child.layout(cl, ct, cl + cw, ct + ch);
                        x += cw;
                        rowH = Math.max(rowH, ch);
                    }
                }
            };
            int[] heroShiftRange = TdtuScheduleAnalytics.shiftRangeForClass(heroClass);
            if (heroShiftRange != null) {
                String shiftLabel = TdtuScheduleAnalytics.formatShiftLabel(
                        heroShiftRange[0], heroShiftRange[1], vi);
                if (!shiftLabel.isEmpty()) {
                    metaRow.addView(self.uiBuilders.buildTextPill(
                            shiftLabel, self.scheme.primary, self.scheme.onPrimary, true),
                            new ViewGroup.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP));
                }
            }
            String timeStr = M3eTodayUi.formatTimeRange(heroClass);
            if (!timeStr.isEmpty()) {
                View timePill = self.uiBuilders.buildIconPill(
                        M3eIcons.Icon.CLOCK, timeStr,
                        M3eColorScheme.withAlpha(self.scheme.surfaceContainerLowest, 220),
                        self.scheme.onSurface, true
                );
                metaRow.addView(timePill, new ViewGroup.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP));
            }
            if (!heroClass.room.isEmpty()) {
                String roomLabel = heroClass.room;
                if (showRoomHints) {
                    TdtuScheduleAnalytics.RoomInfo info = TdtuScheduleAnalytics.parseRoomInfo(heroClass.room);
                    if (info != null) {
                        String hint = info.label(vi);
                        String roomLower = heroClass.room.toLowerCase(Locale.ROOT);
                        if (!hint.isEmpty()
                                && !(info.online && roomLower.contains("online"))
                                && !roomLower.equals(hint.toLowerCase(Locale.ROOT))) {
                            roomLabel = heroClass.room + " \u00B7 " + hint;
                        }
                    }
                }
                View chip = self.uiBuilders.buildIconPill(
                        M3eIcons.Icon.ROOM, roomLabel,
                        M3eColorScheme.withAlpha(self.scheme.surfaceContainerLowest, 220),
                        self.scheme.onSurface, true
                );
                metaRow.addView(chip, new ViewGroup.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP));
            }
            if (showingFutureDay && futureDateIso != null) {
                TextView nextLbl = M3eTypography.text(
                        self.ctx, TdtuM3eStrings.get("today_next_day_title"),
                        M3eTypography.Role.LABEL_MEDIUM,
                        M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 200)
                );
                nextLbl.setPadding(M3eComponents.dp(self.ctx, 2), 0, 0, 0);
                inner.addView(nextLbl, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
            }
            inner.addView(metaRow, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 10), 0, 0));

            // Wavy live progress bar when a class is in session!
            if (isLiveNow) {
                M3eComponents.WavyProgressView wave = new M3eComponents.WavyProgressView(
                        self.ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
                wave.setIndicatorColor(self.scheme.primary);
                wave.setTrackColor(M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 55));
                wave.setThicknessDp(4.5f);
                wave.setAmplitudeDp(3.2f);
                wave.setWavelengthDp(26f);
                wave.setProgress(activeState.progress);
                inner.addView(wave, M3eComponents.marginLp(
                        M3eTodayScreen.MATCH, M3eComponents.dp(self.ctx, 18), 0, M3eComponents.dp(self.ctx, 14), 0, 0));
            }

            // Compact preview of up to 2 remaining classes
            int maxPreview = Math.min(2, previewClasses.size());
            if (maxPreview > 0) {
                LinearLayout prevCol = M3eComponents.col(self.ctx);
                for (int i = 0; i < maxPreview; i++) {
                    TdtuM3eModels.ScheduleClassItem pc = previewClasses.get(i);
                    LinearLayout pRow = M3eComponents.hRow(self.ctx);
                    pRow.setPadding(
                            M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 8),
                            M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 8)
                    );
                    pRow.setBackground(M3eShapes.roundedRect(
                            self.ctx, M3eColorScheme.withAlpha(self.scheme.surfaceContainerLowest, 140), 14f));
                    int[] pcShiftRange = TdtuScheduleAnalytics.shiftRangeForClass(pc);
                    if (pcShiftRange != null) {
                        String pcShiftCompact = TdtuScheduleAnalytics.formatShiftCompact(
                                pcShiftRange[0], pcShiftRange[1], vi);
                        if (!pcShiftCompact.isEmpty()) {
                            TextView pShift = M3eTypography.tabularText(
                                    self.ctx, pcShiftCompact, M3eTypography.Role.LABEL_SMALL, self.scheme.onSecondaryContainer);
                            pShift.setPadding(
                                    M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 2),
                                    M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 2)
                            );
                            pShift.setBackground(M3eShapes.pill(self.scheme.secondaryContainer));
                            pShift.setSingleLine(true);
                            pRow.addView(pShift, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, 0, M3eComponents.dp(self.ctx, 6), 0));
                        }
                    }
                    TextView pTime = M3eTypography.tabularText(
                            self.ctx, pc.startTime, M3eTypography.Role.LABEL_MEDIUM, self.scheme.primary);
                    pRow.addView(pTime, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, 0, M3eComponents.dp(self.ctx, 10), 0));
                    TextView pName = M3eTypography.text(
                            self.ctx, pc.courseName, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface);
                    pName.setSingleLine(true);
                    pName.setEllipsize(TextUtils.TruncateAt.END);
                    pRow.addView(pName, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));
                    if (!pc.room.isEmpty()) {
                        TextView pRoom = M3eTypography.tabularText(
                                self.ctx, pc.room, M3eTypography.Role.LABEL_SMALL,
                                M3eColorScheme.withAlpha(self.scheme.onSurface, 190));
                        pRow.addView(pRoom, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 8), 0, 0, 0));
                    }
                    prevCol.addView(pRow, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, i == 0 ? 0 : M3eComponents.dp(self.ctx, 6), 0, 0));
                }
                inner.addView(prevCol, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));
            }
        } else {
            TextView emptyTitle = M3eTypography.text(
                    self.ctx,
                    todayClasses.isEmpty()
                            ? TdtuM3eStrings.get("today_hero_free")
                            : TdtuM3eStrings.get("today_hero_done"),
                    M3eTypography.Role.HEADLINE_MEDIUM,
                    self.scheme.onPrimaryContainer
            );
            inner.addView(emptyTitle, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));
            TextView emptySub = M3eTypography.text(
                    self.ctx,
                    todayClasses.isEmpty()
                            ? TdtuM3eStrings.get("today_hero_free_sub")
                            : TdtuM3eStrings.get("today_hero_done_sub"),
                    M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 210)
            );
            inner.addView(emptySub, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0));
        }

        // Bottom SplitButton ("Xem TKB | v")
        final M3eComponents.SplitButton splitBtn = new M3eComponents.SplitButton(
                self.ctx,
                self.scheme,
                M3eComponents.SplitButton.Variant.PRIMARY,
                TdtuM3eStrings.get("nav_schedule"),
                M3eIcons.Icon.CALENDAR
        );
        splitBtn.setOnPrimaryClick(v -> {
            if (self.host != null) {
                self.host.scheduleSubView(M3eScheduleScreen.MODE_SAVED);
            }
        });
        splitBtn.setOnMenuClick(v -> {
            if (self.activeSheetDialog != null && self.activeSheetDialog.isShowing()) {
                return;
            }
            splitBtn.setMenuExpanded(true, true);
            List<M3eComponents.SheetOption> opts = new ArrayList<>();
            opts.add(new M3eComponents.SheetOption("day", TdtuM3eStrings.get("schedule_view_agenda"), null, null, M3eIcons.Icon.LIST));
            opts.add(new M3eComponents.SheetOption("week", TdtuM3eStrings.get("schedule_view_grid"), null, null, M3eIcons.Icon.GRID));
            opts.add(new M3eComponents.SheetOption("exams", TdtuM3eStrings.get("nav_exams"), null, null, M3eIcons.Icon.EXAM));
            opts.add(new M3eComponents.SheetOption("refresh", TdtuM3eStrings.get("fab_refresh"), null, null, M3eIcons.Icon.REFRESH));
            android.app.Dialog dlg = M3eComponents.showM3eOptionSheet(
                    self.ctx, self.scheme, TdtuM3eStrings.get("schedule_title"), opts, "day",
                    picked -> {
                        if ("day".equals(picked.value) && self.host != null) {
                            self.host.scheduleSubView(0);
                        } else if ("week".equals(picked.value) && self.host != null) {
                            self.host.scheduleSubView(1);
                        } else if ("exams".equals(picked.value) && self.host != null) {
                            self.host.scheduleSubView(2);
                        } else if ("refresh".equals(picked.value)) {
                            self.loader.loadData(true);
                        }
                    }
            );
            if (dlg != null) {
                self.activeSheetDialog = dlg;
                dlg.setOnDismissListener(d -> {
                    if (self.activeSheetDialog == dlg) {
                        self.activeSheetDialog = null;
                    }
                    splitBtn.setMenuExpanded(false, true);
                });
            } else {
                splitBtn.setMenuExpanded(false, false);
            }
        });
        inner.addView(splitBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, M3eComponents.isCompactLandscape(self.ctx) ? 10 : 18), 0, 0));

        outer.addView(inner, new FrameLayout.LayoutParams(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP));
        return outer;
    }

    // -------------------------------------------------------------------------
    // Asymmetric 58% / 42% Bento Row: Exam Countdown & DRL Score Medallion
    // -------------------------------------------------------------------------

    View buildAsymmetricBentoRow() {
        final int gapPx = M3eComponents.dp(self.ctx, 6);
        LinearLayout row = new LinearLayout(self.ctx) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int totalW = MeasureSpec.getSize(widthMeasureSpec);
                int availW = Math.max(0, totalW - getPaddingLeft() - getPaddingRight() - gapPx * 2);
                int leftW = Math.round(availW * 0.58f);
                int rightW = Math.max(0, availW - leftW);
                View left = getChildAt(0);
                View right = getChildAt(1);
                if (left == null || right == null) {
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                    return;
                }
                int unspecH = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                left.measure(MeasureSpec.makeMeasureSpec(leftW, MeasureSpec.EXACTLY), unspecH);
                right.measure(MeasureSpec.makeMeasureSpec(rightW, MeasureSpec.EXACTLY), unspecH);
                int maxH = Math.max(left.getMeasuredHeight(), right.getMeasuredHeight());
                int exactH = MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.EXACTLY);
                left.measure(MeasureSpec.makeMeasureSpec(leftW, MeasureSpec.EXACTLY), exactH);
                right.measure(MeasureSpec.makeMeasureSpec(rightW, MeasureSpec.EXACTLY), exactH);
                setMeasuredDimension(
                        resolveSize(totalW, widthMeasureSpec),
                        resolveSize(maxH + getPaddingTop() + getPaddingBottom(), heightMeasureSpec)
                );
            }
        };
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.TOP);

        View examCard = buildExamBentoCard();
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 0.58f);
        leftLp.rightMargin = gapPx;
        row.addView(examCard, leftLp);

        View drlCard = buildDrlBentoCard();
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 0.42f);
        rightLp.leftMargin = gapPx;
        row.addView(drlCard, rightLp);

        return row;
    }

    View buildExamBentoCard() {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout card = M3eComponents.col(self.ctx);
        int pad = M3eComponents.dp(self.ctx, land ? 12 : 18);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(self.ctx, land ? 140 : 168));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 30)),
                M3eShapes.roundedRect(self.ctx, self.scheme.tertiaryContainer, 28f),
                M3eShapes.roundedRect(self.ctx, Color.WHITE, 28f)
        ));
        M3eMotion.attachSpringPress(card, 0.96f);
        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        TdtuM3eModels.ExamItem nextExam = findNextUpcomingExam(today);
        card.setOnClickListener(v -> {
            if (self.host != null) {
                if (nextExam != null) {
                    self.host.openExamDate(nextExam.dateIso);
                } else {
                    self.host.scheduleSubView(2);
                }
            }
        });
        int daysUntil = nextExam == null ? 0 : TdtuM3eModels.diffDaysIso(today, nextExam.dateIso);
        examChangesToday = nextExam != null && daysUntil == 0;
        LinearLayout topRow = M3eComponents.hRow(self.ctx);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView cardTitle = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("exams_title"), M3eTypography.Role.TITLE_SMALL, self.scheme.onTertiaryContainer);
        topRow.addView(cardTitle, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));

        // COOKIE_7 countdown badge
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.COOKIE_7, self.scheme.tertiary);
        if (nextExam != null) {
            badge.setLabel(String.valueOf(daysUntil), self.scheme.onTertiary, 17f);
        } else {
            badge.setIcon(M3eIcons.get(self.ctx, M3eIcons.Icon.EXAM, 20f, self.scheme.onTertiary), 0.48f);
        }
        topRow.addView(badge, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48)));
        card.addView(topRow, M3eComponents.matchWrap());

        if (self.loadingExams && self.exams.isEmpty()) {
            TextView loadTv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 190));
            card.addView(loadTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 18), 0, 0));
        } else if (self.examsError != null && self.exams.isEmpty()) {
            TextView errTv = M3eTypography.text(
                    self.ctx, self.examsError, M3eTypography.Role.BODY_SMALL, self.scheme.onTertiaryContainer);
            errTv.setMaxLines(2);
            errTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(errTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 10), 0, 0));
            TextView retryBtn = self.uiBuilders.buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), self.scheme.tertiary, self.scheme.onTertiary, v -> self.loader.loadData(true));
            card.addView(retryBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 10), 0, 0));
        } else if (nextExam != null) {
            String countdown = daysUntil == 0
                    ? TdtuM3eStrings.get("exams_countdown_today")
                    : (daysUntil == 1
                    ? TdtuM3eStrings.get("exams_countdown_tomorrow")
                    : TdtuM3eStrings.format("exams_countdown_in_days", daysUntil));
            TextView cdTv = M3eTypography.tabularText(
                    self.ctx, countdown, M3eTypography.Role.LABEL_LARGE, self.scheme.tertiary);
            card.addView(cdTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));

            TextView nameTv = M3eTypography.text(
                    self.ctx, nextExam.courseName, M3eTypography.Role.TITLE_SMALL, self.scheme.onTertiaryContainer);
            nameTv.setMaxLines(2);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(nameTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 4), 0, 0));

            String meta = nextExam.dateStr;
            if (!nextExam.room.isEmpty()) {
                meta = meta.isEmpty() ? nextExam.room : meta + " · " + nextExam.room;
            }
            if (!meta.isEmpty()) {
                TextView metaTv = M3eTypography.tabularText(
                        self.ctx, meta, M3eTypography.Role.LABEL_SMALL,
                        M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 200));
                metaTv.setSingleLine(true);
                metaTv.setEllipsize(TextUtils.TruncateAt.END);
                card.addView(metaTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
            }
        } else {
            TextView emptyTv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("exams_empty"), M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 200));
            emptyTv.setMaxLines(3);
            card.addView(emptyTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 16), 0, 0));
        }

        return card;
    }

    private View buildDrlBentoCard() {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout card = M3eComponents.col(self.ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(self.ctx, land ? 10 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(self.ctx, land ? 140 : 168));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 30)),
                M3eShapes.roundedRect(self.ctx, self.scheme.secondaryContainer, 28f),
                M3eShapes.roundedRect(self.ctx, Color.WHITE, 28f)
        ));
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> {
            if (self.host != null) {
                self.host.openDrl();
            }
        });

        String drlTitle = TdtuM3eStrings.get("drl_term_points");
        if (drlTitle.isEmpty()) {
            drlTitle = TdtuM3eStrings.get("drl_title");
        }
        TextView cardTitle = M3eTypography.text(
                self.ctx,
                drlTitle,
                M3eTypography.Role.TITLE_SMALL,
                self.scheme.onSecondaryContainer
        );
        cardTitle.setGravity(Gravity.CENTER);
        cardTitle.setMaxLines(2);
        cardTitle.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(cardTitle, M3eComponents.matchWrap());

        if (self.drlError != null && self.drlBundle == null && !self.loadingDrl) {
            TextView errTv = M3eTypography.text(
                    self.ctx, self.drlError, M3eTypography.Role.BODY_SMALL, self.scheme.onSecondaryContainer);
            errTv.setGravity(Gravity.CENTER);
            errTv.setMaxLines(2);
            errTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(errTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));
            TextView retryBtn = self.uiBuilders.buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), self.scheme.secondary, self.scheme.onSecondary, v -> self.loader.loadData(true));
            card.addView(retryBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 10), 0, 0));
            return card;
        }

        // Circular WavyProgressView ring wrapping CLOVER_4 shape displaying score
        FrameLayout ringWrap = new FrameLayout(self.ctx);
        int ringSize = M3eComponents.dp(self.ctx, land ? 64 : 78);

        double score = self.drlBundle != null ? self.drlBundle.totalScore : 0;
        float frac = (float) Math.max(0.0, Math.min(1.0, score / 100.0));

        M3eComponents.WavyProgressView ring = new M3eComponents.WavyProgressView(
                self.ctx, M3eComponents.WavyProgressView.Mode.CIRCULAR);
        ring.setIndicatorColor(self.scheme.secondary);
        ring.setTrackColor(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 50));
        ring.setThicknessDp(land ? 3.5f : 4.5f);
        ring.setAmplitudeDp(land ? 1.6f : 2.0f);
        ring.setWavelengthDp(18f);
        ring.setProgress(self.drlBundle != null ? frac : 0f);
        ring.setIndeterminate(self.loadingDrl && self.drlBundle == null);
        ringWrap.addView(ring, new FrameLayout.LayoutParams(ringSize, ringSize));

        int shapeSize = M3eComponents.dp(self.ctx, land ? 46 : 56);
        M3eShapes.ExpressiveShapeView clover = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.CLOVER_4, self.scheme.secondary);
        String scoreText = self.drlBundle != null ? String.valueOf((int) Math.round(score)) : "\u2014";
        clover.setLabel(scoreText, self.scheme.onSecondary, land ? 15f : 18f);
        if (self.drlBundle != null) {
            clover.setContentDescription(drlTitle + ": " + scoreText + "/100");
        }
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(shapeSize, shapeSize);
        cLp.gravity = Gravity.CENTER;
        ringWrap.addView(clover, cLp);

        card.addView(ringWrap, M3eComponents.marginLp(ringSize, ringSize, 0, M3eComponents.dp(self.ctx, 10), 0, 0));

        String ratingText = resolveDrlRatingDisplay(self.drlBundle);
        TextView ratingTv = M3eTypography.text(
                self.ctx, ratingText, M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSecondaryContainer);
        ratingTv.setMaxLines(2);
        ratingTv.setEllipsize(TextUtils.TruncateAt.END);
        ratingTv.setGravity(Gravity.CENTER);
        card.addView(ratingTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));

        return card;
    }

    private String resolveDrlRatingDisplay(TdtuM3eModels.DrlBundle b) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        if (b == null) {
            return self.loadingDrl ? TdtuM3eStrings.get("loading") : TdtuM3eStrings.get("unknown");
        }
        String localized = TdtuM3eModels.localizeDrlRating(b.rating, b.totalScore, vi);
        return !localized.isEmpty() ? localized : TdtuM3eStrings.get("unknown");
    }

    private TdtuM3eModels.ExamItem findNextUpcomingExam(String today) {
        int nowMinutes = TdtuM3eModels.currentMinutesOfDayVietnam();
        TdtuM3eModels.ExamItem best = null;
        for (TdtuM3eModels.ExamItem e : self.exams) {
            if (e == null || e.dateIso.compareTo(today) < 0
                    || (e.dateIso.equals(today) && M3eExamGridRenderer.isPastExamToday(e, nowMinutes))) {
                continue;
            }
            if (best == null || e.dateIso.compareTo(best.dateIso) < 0
                    || (e.dateIso.equals(best.dateIso) && e.startTime.compareTo(best.startTime) < 0)) {
                best = e;
            }
        }
        return best;
    }
}
