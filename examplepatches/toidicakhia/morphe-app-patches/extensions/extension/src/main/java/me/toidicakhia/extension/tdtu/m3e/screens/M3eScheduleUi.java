package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Comparator;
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

/** Shared view builders and date helpers for the schedule screen. */
final class M3eScheduleUi {
    private final M3eScheduleScreen self;

    M3eScheduleUi(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Common UI & Date Helpers
    // -------------------------------------------------------------------------

    TdtuM3eModels.WeekData getActiveWeekData() {
        if (self.bundle == null || self.bundle.weeks.isEmpty()) {
            return null;
        }
        if (self.activeWeekIndex >= 0 && self.activeWeekIndex < self.bundle.weeks.size()) {
            return self.bundle.weeks.get(self.activeWeekIndex);
        }
        return null;
    }

    String resolveWeekMondayIso(TdtuM3eModels.WeekData week, String fallbackIso) {
        if (week != null && !week.startIso.isEmpty()) {
            String mon = mondayOfIso(week.startIso);
            return (mon != null && !mon.isEmpty()) ? mon : week.startIso;
        }
        String mon = mondayOfIso(fallbackIso);
        return (mon != null && !mon.isEmpty()) ? mon : fallbackIso;
    }

    static String mondayOfIso(String iso) {
        String norm = TdtuTodayScheduleEngine.parseTdtuDate(iso);
        if (norm == null) {
            return "";
        }
        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(norm);
        if (thu < 2 || thu > 8) {
            return norm;
        }
        String mon = TdtuM3eModels.addDaysToIsoDate(norm, -(thu - 2));
        return mon != null ? mon : norm;
    }

    static String formatConciseWeekRange(String mondayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return "";
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        String d1 = TdtuM3eModels.isoToDmy(mondayIso);
        String d2 = TdtuM3eModels.isoToDmy(sundayIso);
        if (d1.length() >= 10 && d2.length() >= 10) {
            String y1 = d1.substring(6, 10);
            String y2 = d2.substring(6, 10);
            if (y1.equals(y2)) {
                return d1.substring(0, 5) + " \u2013 " + d2;
            }
        }
        return d1 + " \u2013 " + d2;
    }

    static String formatCompactDayMonthRange(String mondayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return "";
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        String d1 = TdtuM3eModels.isoToDmy(mondayIso);
        String d2 = TdtuM3eModels.isoToDmy(sundayIso);
        if (d1.length() >= 5 && d2.length() >= 5) {
            return d1.substring(0, 5) + "\u2013" + d2.substring(0, 5);
        }
        return d1 + "\u2013" + d2;
    }

    static String examKindLabel(String kind) {
        return TdtuScheduleAnalytics.examKindLabel(kind);
    }

    static Comparator<TdtuM3eModels.ExamItem> examStartComparator() {
        return (a, b) -> {
            String ta = a != null && a.startTime != null ? a.startTime : "";
            String tb = b != null && b.startTime != null ? b.startTime : "";
            int cmp = ta.compareTo(tb);
            if (cmp != 0) {
                return cmp;
            }
            String ca = a != null && a.courseCode != null ? a.courseCode : "";
            String cb = b != null && b.courseCode != null ? b.courseCode : "";
            return ca.compareTo(cb);
        };
    }

    static boolean sameTerm(TdtuM3eModels.TermData a, TdtuM3eModels.TermData b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.termId.equals(b.termId)
                && a.year.equals(b.year)
                && a.displayName.equals(b.displayName);
    }

    boolean isSameScheduleSlot(TdtuM3eModels.ScheduleClassItem a, TdtuM3eModels.ScheduleClassItem b) {
        if (a == null || b == null) {
            return false;
        }
        if (a == b) {
            return true;
        }
        return a.startPeriod == b.startPeriod
                && a.periodCount == b.periodCount
                && a.courseCode.equals(b.courseCode)
                && a.room.equals(b.room);
    }

    FrameLayout buildTouchPill(
            String label,
            M3eIcons.Icon icon,
            int bg,
            int fg,
            int strokeColor,
            int hPadDp,
            View.OnClickListener onClick
    ) {
        return buildTouchPill(label, icon, bg, fg, strokeColor, hPadDp, false, onClick);
    }

    FrameLayout buildTouchPill(
            String label,
            M3eIcons.Icon icon,
            int bg,
            int fg,
            int strokeColor,
            int hPadDp,
            boolean selected,
            View.OnClickListener onClick
    ) {
        FrameLayout wrapper = new FrameLayout(self.ctx);
        wrapper.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        wrapper.setClickable(true);
        wrapper.setFocusable(true);
        wrapper.setSelected(selected);
        wrapper.setContentDescription(label);
        LinearLayout pill = M3eComponents.hRow(self.ctx);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(
                M3eComponents.dp(self.ctx, hPadDp), M3eComponents.dp(self.ctx, 7),
                M3eComponents.dp(self.ctx, hPadDp), M3eComponents.dp(self.ctx, 7));
        GradientDrawable gd = strokeColor != Color.TRANSPARENT
                ? M3eShapes.roundedRectWithStroke(self.ctx, bg, 99f, strokeColor, 0.75f)
                : M3eShapes.pill(bg);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 28)),
                gd,
                M3eShapes.pill(Color.WHITE)
        ));
        if (icon != null) {
            ImageView iv = new ImageView(self.ctx);
            iv.setImageDrawable(M3eIcons.get(self.ctx, icon, 14f, fg));
            pill.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14),
                    0, 0, M3eComponents.dp(self.ctx, 5), 0));
        }
        TextView tv = M3eTypography.tabularText(self.ctx, label, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        pill.addView(tv);

        wrapper.addView(pill, new FrameLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, Gravity.CENTER));
        M3eMotion.attachSpringPress(wrapper, 0.94f);
        wrapper.setOnClickListener(onClick);
        return wrapper;
    }

    FrameLayout buildIconButton(M3eIcons.Icon icon, String contentDesc, View.OnClickListener onClick) {
        return M3eScreenKit.buildIconButton(self.ctx, self.scheme, icon, contentDesc, onClick);
    }

    FrameLayout buildSmallNavBtn(boolean isPrev, boolean enabled, View.OnClickListener onClick) {
        return buildSmallNavBtn(isPrev, enabled, 48, onClick);
    }

    FrameLayout buildSmallNavBtn(boolean isPrev, boolean enabled, int sizeDp, View.OnClickListener onClick) {
        FrameLayout fl = new FrameLayout(self.ctx);
        int sz = M3eComponents.dp(self.ctx, sizeDp);
        fl.setMinimumWidth(sz);
        fl.setMinimumHeight(sz);
        fl.setEnabled(enabled);
        fl.setClickable(enabled);
        fl.setFocusable(enabled);
        fl.setAlpha(enabled ? 1f : 0.38f);
        String navCd = TdtuM3eStrings.get(isPrev ? "cd_prev_week" : "cd_next_week");
        if (!navCd.isEmpty()) {
            fl.setContentDescription(navCd);
        }
        if (enabled) {
            fl.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                    M3eShapes.pill(Color.TRANSPARENT),
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        ImageView iv = new ImageView(self.ctx);
        iv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHEVRON_RIGHT, 20f, self.scheme.onSurface));
        if (isPrev) {
            iv.setScaleX(-1f);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 20));
        lp.gravity = Gravity.CENTER;
        fl.addView(iv, lp);
        if (enabled) {
            M3eMotion.attachSpringPress(fl, 0.88f);
            fl.setOnClickListener(onClick);
        }
        return fl;
    }

    View buildSmallPill(M3eIcons.Icon icon, String text, int fill, int fg, boolean tabular) {
        return M3eScreenKit.buildSmallPill(self.ctx, icon, text, fill, fg, tabular);
    }

    View buildLoadingCard() {
        return M3eScreenKit.buildLoadingCard(self.ctx, self.scheme);
    }

    View buildEmptyCard(String message) {
        return M3eScreenKit.buildEmptyCard(self.ctx, self.scheme, message);
    }

    View buildErrorCard(String errMsg, View.OnClickListener onRetry) {
        return M3eScreenKit.buildErrorCard(self.ctx, self.scheme, errMsg, onRetry);
    }

    View buildGuestCard() {
        return M3eScreenKit.buildGuestCard(self.ctx, self.scheme, M3eIcons.Icon.CALENDAR, v -> {
            if (self.host != null) {
                self.host.openLogin();
            }
        });
    }

    String resolveFullscreenButtonLabel() {
        if (self.header.isNarrowPortrait()) {
            String shortLabel = TdtuM3eStrings.get("schedule_grid_fullscreen_short");
            if (!shortLabel.isEmpty()) {
                return shortLabel;
            }
        }
        return TdtuM3eStrings.get("schedule_grid_fullscreen");
    }

    void addCachedHintLine(LinearLayout parent, String staleError, View.OnClickListener onRetry) {
        if (parent == null) {
            return;
        }
        View banner = M3eScreenKit.buildStaleHintBanner(self.ctx, self.scheme, staleError, onRetry);
        if (banner == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        int topMargin = M3eComponents.dp(self.ctx, land ? 2 : 6);
        parent.addView(banner, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, topMargin, 0, 0));
    }

    static String nonEmpty(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value : fallback;
    }

    static String localizedTermLabel(String raw) {
        return M3eScreenKit.localizeTermLabel(raw);
    }

    /**
     * Minimal pure-Android horizontal wrapping flow layout for metadata and status pills.
     */
    static final class FlowRowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        FlowRowLayout(Context ctx, int hGapPx, int vGapPx) {
            super(ctx);
            this.hGap = hGapPx;
            this.vGap = vGapPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxW = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? Integer.MAX_VALUE
                    : MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
            int count = getChildCount();
            int lineW = 0;
            int lineH = 0;
            int totalW = 0;
            int totalH = 0;

            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                measureChild(child, widthMeasureSpec, heightMeasureSpec);
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (lineW > 0 && lineW + hGap + cw > maxW) {
                    totalW = Math.max(totalW, lineW);
                    totalH += lineH + vGap;
                    lineW = cw;
                    lineH = ch;
                } else {
                    if (lineW > 0) {
                        lineW += hGap;
                    }
                    lineW += cw;
                    lineH = Math.max(lineH, ch);
                }
            }
            totalW = Math.max(totalW, lineW) + getPaddingLeft() + getPaddingRight();
            totalH += lineH + getPaddingTop() + getPaddingBottom();

            setMeasuredDimension(
                    resolveSize(totalW, widthMeasureSpec),
                    resolveSize(totalH, heightMeasureSpec)
            );
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int maxW = (r - l) - getPaddingRight();
            int startX = getPaddingLeft();
            int x = startX;
            int y = getPaddingTop();
            int lineH = 0;
            int count = getChildCount();

            int lineStart = 0;
            while (lineStart < count) {
                int lineEnd = lineStart;
                lineH = 0;
                int lineW = 0;
                while (lineEnd < count) {
                    View child = getChildAt(lineEnd);
                    if (child.getVisibility() == GONE) {
                        lineEnd++;
                        continue;
                    }
                    int cw = child.getMeasuredWidth();
                    int ch = child.getMeasuredHeight();
                    if (lineW > 0 && startX + lineW + hGap + cw > maxW) {
                        break;
                    }
                    if (lineW > 0) {
                        lineW += hGap;
                    }
                    lineW += cw;
                    lineH = Math.max(lineH, ch);
                    lineEnd++;
                }
                x = startX;
                for (int i = lineStart; i < lineEnd; i++) {
                    View child = getChildAt(i);
                    if (child.getVisibility() == GONE) {
                        continue;
                    }
                    int cw = child.getMeasuredWidth();
                    int ch = child.getMeasuredHeight();
                    int cy = y + (lineH - ch) / 2;
                    child.layout(x, cy, x + cw, cy + ch);
                    x += cw + hGap;
                }
                y += lineH + vGap;
                lineStart = lineEnd;
            }
        }
    }
}
