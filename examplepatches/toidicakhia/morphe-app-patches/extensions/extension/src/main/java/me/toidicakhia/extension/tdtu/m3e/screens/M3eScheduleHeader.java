package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Top chrome and header controls of the schedule screen. */
final class M3eScheduleHeader {
    private final M3eScheduleScreen self;

    M3eScheduleHeader(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Chrome Helpers & Header
    // -------------------------------------------------------------------------

    void bindDomainGroupItems() {
        self.domainGroup.setItems(
                Arrays.asList(
                        TdtuM3eStrings.get("nav_schedule"),
                        TdtuM3eStrings.get("nav_exams")
                ),
                Arrays.asList(M3eIcons.Icon.CALENDAR, M3eIcons.Icon.EXAM)
        );
    }

    void applyTopScrim() {
        M3eScreenKit.applyTopScrim(self.ctx, self.topScrim, self.scheme, self.topInsetPx);
    }

    void syncDomainTermRowLayout() {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        self.lastCompactLandscape = land;
        if (self.headerWrap != null) {
            self.headerWrap.setVisibility(land ? View.GONE : View.VISIBLE);
        }
        if (self.domainTermRow == null || self.domainGroup == null || self.compactTermSlot == null) {
            return;
        }
        self.domainTermRow.setMinimumHeight(land ? M3eComponents.dp(self.ctx, 48) : 0);
        int targetTop = M3eComponents.dp(self.ctx, land ? 0 : 10);
        int targetBot = M3eComponents.dp(self.ctx, land ? 2 : 10);
        if (self.domainTermRow.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams rowLp = (LinearLayout.LayoutParams) self.domainTermRow.getLayoutParams();
            if (rowLp.topMargin != targetTop || rowLp.bottomMargin != targetBot) {
                rowLp.topMargin = targetTop;
                rowLp.bottomMargin = targetBot;
                self.domainTermRow.setLayoutParams(rowLp);
            }
        }
        if (land) {
            LinearLayout.LayoutParams dgLp = (self.domainGroup.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) self.domainGroup.getLayoutParams()
                    : new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 0.46f);
            if (dgLp.width != 0 || dgLp.weight != 0.46f) {
                dgLp.width = 0;
                dgLp.height = M3eScheduleScreen.WRAP;
                dgLp.weight = 0.46f;
                self.domainGroup.setLayoutParams(dgLp);
            }
            LinearLayout.LayoutParams slotLp = (self.compactTermSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) self.compactTermSlot.getLayoutParams()
                    : new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 0.54f);
            int slotLeft = M3eComponents.dp(self.ctx, 6);
            if (slotLp.width != 0 || slotLp.weight != 0.54f || slotLp.leftMargin != slotLeft) {
                slotLp.width = 0;
                slotLp.height = M3eScheduleScreen.WRAP;
                slotLp.weight = 0.54f;
                slotLp.leftMargin = slotLeft;
                self.compactTermSlot.setLayoutParams(slotLp);
            }
            self.compactTermSlot.setVisibility(View.VISIBLE);

            if (self.compactActionsSlot != null) {
                LinearLayout.LayoutParams actLp = (self.compactActionsSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                        ? (LinearLayout.LayoutParams) self.compactActionsSlot.getLayoutParams()
                        : M3eComponents.wrapWrap();
                if (actLp.width != M3eScheduleScreen.WRAP || actLp.weight != 0f || actLp.leftMargin != slotLeft) {
                    actLp.width = M3eScheduleScreen.WRAP;
                    actLp.height = M3eScheduleScreen.WRAP;
                    actLp.weight = 0f;
                    actLp.leftMargin = slotLeft;
                    self.compactActionsSlot.setLayoutParams(actLp);
                }
                self.compactActionsSlot.setVisibility(View.VISIBLE);

                FrameLayout pill = self.viewTogglePill;
                boolean alreadyOrdered = pill != null && self.searchBtn != null && self.refreshBtn != null
                        && self.compactActionsSlot.getChildCount() == 3
                        && self.compactActionsSlot.getChildAt(0) == pill
                        && self.compactActionsSlot.getChildAt(1) == self.searchBtn
                        && self.compactActionsSlot.getChildAt(2) == self.refreshBtn;
                if (!alreadyOrdered) {
                    int btnSize = M3eComponents.dp(self.ctx, 48);
                    int gap = M3eComponents.dp(self.ctx, 4);
                    self.compactActionsSlot.removeAllViews();
                    if (pill != null) {
                        detachViewToggle();
                        self.compactActionsSlot.addView(pill, new LinearLayout.LayoutParams(
                                M3eComponents.dp(self.ctx, 96), btnSize));
                    }
                    if (self.searchBtn != null) {
                        detachFromParent(self.searchBtn);
                        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                        sLp.leftMargin = pill != null ? gap : 0;
                        self.compactActionsSlot.addView(self.searchBtn, sLp);
                    }
                    if (self.refreshBtn != null) {
                        detachFromParent(self.refreshBtn);
                        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                        rLp.leftMargin = (pill != null || self.searchBtn != null) ? gap : 0;
                        self.compactActionsSlot.addView(self.refreshBtn, rLp);
                    }
                }
            }
        } else {
            LinearLayout.LayoutParams dgLp = (self.domainGroup.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) self.domainGroup.getLayoutParams()
                    : new LinearLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP);
            if (dgLp.width != M3eScheduleScreen.MATCH || dgLp.weight != 0f) {
                dgLp.width = M3eScheduleScreen.MATCH;
                dgLp.height = M3eScheduleScreen.WRAP;
                dgLp.weight = 0f;
                self.domainGroup.setLayoutParams(dgLp);
            }
            LinearLayout.LayoutParams slotLp = (self.compactTermSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) self.compactTermSlot.getLayoutParams()
                    : M3eComponents.wrapWrap();
            if (slotLp.width != M3eScheduleScreen.WRAP || slotLp.weight != 0f || slotLp.leftMargin != 0) {
                slotLp.width = M3eScheduleScreen.WRAP;
                slotLp.height = M3eScheduleScreen.WRAP;
                slotLp.weight = 0f;
                slotLp.leftMargin = 0;
                self.compactTermSlot.setLayoutParams(slotLp);
            }
            self.compactTermSlot.setVisibility(View.GONE);

            if (self.compactActionsSlot != null) {
                if (self.viewTogglePill != null && self.viewTogglePill.getParent() == self.compactActionsSlot) {
                    detachViewToggle();
                }
                LinearLayout.LayoutParams actLp = (self.compactActionsSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                        ? (LinearLayout.LayoutParams) self.compactActionsSlot.getLayoutParams()
                        : M3eComponents.wrapWrap();
                if (actLp.width != M3eScheduleScreen.WRAP || actLp.weight != 0f || actLp.leftMargin != 0) {
                    actLp.width = M3eScheduleScreen.WRAP;
                    actLp.height = M3eScheduleScreen.WRAP;
                    actLp.weight = 0f;
                    actLp.leftMargin = 0;
                    self.compactActionsSlot.setLayoutParams(actLp);
                }
                self.compactActionsSlot.setVisibility(View.GONE);
            }
            if (self.headerBtnRow != null && self.searchBtn != null && self.refreshBtn != null) {
                boolean alreadyInHeader = self.searchBtn.getParent() == self.headerBtnRow
                        && self.refreshBtn.getParent() == self.headerBtnRow;
                if (!alreadyInHeader) {
                    int btnSize = M3eComponents.dp(self.ctx, 48);
                    detachFromParent(self.searchBtn);
                    detachFromParent(self.refreshBtn);
                    LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                    sLp.rightMargin = M3eComponents.dp(self.ctx, 4);
                    self.headerBtnRow.addView(self.searchBtn, sLp);
                    self.headerBtnRow.addView(self.refreshBtn, new LinearLayout.LayoutParams(btnSize, btnSize));
                }
            }
        }
    }

    private static void detachFromParent(View v) {
        if (v == null) {
            return;
        }
        v.animate().cancel();
        v.setScaleX(1f);
        v.setScaleY(1f);
        ViewGroup parent = (ViewGroup) v.getParent();
        if (parent != null) {
            parent.removeView(v);
        }
    }

    boolean isNarrowPortrait() {
        if (self.ctx == null || self.ctx.getResources() == null || self.ctx.getResources().getDisplayMetrics() == null) {
            return false;
        }
        android.util.DisplayMetrics dm = self.ctx.getResources().getDisplayMetrics();
        float wDp = dm.density > 0f ? dm.widthPixels / dm.density : dm.widthPixels;
        return wDp < 380f;
    }

    void applyScrollPadding() {
        if (self.rootCol == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        int hPad = M3eComponents.dp(self.ctx, 16);
        int topPad = self.topInsetPx + M3eComponents.dp(self.ctx, land ? 0 : 10);
        int bottomPad = self.bottomClearancePx + M3eComponents.dp(self.ctx, 28);
        self.rootCol.setPadding(hPad, topPad, hPad, bottomPad);
    }

    void applyFullscreenPadding() {
        if (self.fullscreenOverlay == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        int hPad = M3eComponents.dp(self.ctx, 6);
        int topPad = self.topInsetPx + M3eComponents.dp(self.ctx, land ? 2 : 6);
        // Strictly uses system navigation bar inset, never bottomClearancePx.
        int bottomPad = self.systemBottomInsetPx + M3eComponents.dp(self.ctx, land ? 4 : 8);
        self.fullscreenOverlay.setPadding(hPad, topPad, hPad, bottomPad);
    }

    void renderHeaderTitle() {
        if (self.headerWrap == null || self.headerWrap.getChildCount() == 0) {
            return;
        }
        View child = self.headerWrap.getChildAt(0);
        if (child instanceof LinearLayout) {
            View first = ((LinearLayout) child).getChildAt(0);
            if (first instanceof TextView) {
                String heading = self.section == M3eScheduleScreen.SECTION_EXAMS
                        ? TdtuM3eStrings.get("exams_title")
                        : TdtuM3eStrings.get("schedule_title");
                ((TextView) first).setText(heading);
            }
        }
    }

    void renderHeader() {
        if (self.headerWrap == null) {
            return;
        }
        if (self.searchBtnCornerAnim != null) {
            self.searchBtnCornerAnim.cancel();
            self.searchBtnCornerAnim = null;
        }
        self.headerWrap.removeAllViews();

        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        int btnSize = M3eComponents.dp(self.ctx, 48);
        LinearLayout row = M3eComponents.hRow(self.ctx);
        self.headerBtnRow = row;
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(self.ctx, land ? 44 : 48));

        String heading = self.section == M3eScheduleScreen.SECTION_EXAMS
                ? TdtuM3eStrings.get("exams_title")
                : TdtuM3eStrings.get("schedule_title");
        TextView titleTv = M3eTypography.text(
                self.ctx, heading,
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_MEDIUM,
                self.scheme.onSurface);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f);
        titleLp.rightMargin = M3eComponents.dp(self.ctx, 6);
        row.addView(titleTv, titleLp);

        float initRadiusDp = self.searchExpanded ? 14f : 24f;
        self.searchBtnRadiusPx = M3eComponents.dp(self.ctx, initRadiusDp);
        self.searchBtn = new FrameLayout(self.ctx);
        self.searchBtn.setMinimumWidth(btnSize);
        self.searchBtn.setMinimumHeight(btnSize);
        self.searchBtn.setClickable(true);
        self.searchBtn.setFocusable(true);
        self.searchBtn.setContentDescription(TdtuM3eStrings.get("search"));
        self.searchBtnBg = M3eShapes.roundedRect(
                self.ctx, self.searchExpanded ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh, initRadiusDp);
        self.searchBtnMask = M3eShapes.roundedRect(self.ctx, Color.WHITE, initRadiusDp);
        self.searchBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(
                        self.searchExpanded ? self.scheme.onPrimaryContainer : self.scheme.onSurface, 30)),
                self.searchBtnBg,
                self.searchBtnMask
        ));

        self.searchBtnIcon = new ImageView(self.ctx);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 20), Gravity.CENTER);
        self.searchBtn.addView(self.searchBtnIcon, iconLp);

        M3eMotion.attachSpringPress(self.searchBtn, 0.90f);
        self.searchBtn.setOnClickListener(v -> {
            self.searchExpanded = !self.searchExpanded;
            syncSearchButtonVisuals(true);
            if (self.searchPanel != null) {
                M3eMotion.animateReveal(self.searchPanel, self.searchExpanded, -10f, null);
            }
        });

        self.searchIndicatorDot = new View(self.ctx);
        int dotPx = M3eComponents.dp(self.ctx, 8);
        self.searchIndicatorDot.setBackground(M3eShapes.pill(self.scheme.primary));
        FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(dotPx, dotPx, Gravity.TOP | Gravity.END);
        dotLp.setMargins(0, M3eComponents.dp(self.ctx, 9), M3eComponents.dp(self.ctx, 9), 0);
        self.searchBtn.addView(self.searchIndicatorDot, dotLp);
        syncSearchIndicatorDot();
        syncSearchButtonVisuals(false);

        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(btnSize, btnSize);
        searchLp.rightMargin = M3eComponents.dp(self.ctx, 4);
        row.addView(self.searchBtn, searchLp);

        self.refreshBtn = self.uiHelpers.buildIconButton(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"), v -> {
            if (!TdtuM3eSession.isLoggedIn()) {
                return;
            }
            if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                self.loader.loadExams(true);
            } else {
                self.loader.loadTimetable(true);
            }
        });
        row.addView(self.refreshBtn, new LinearLayout.LayoutParams(btnSize, btnSize));
        self.headerWrap.addView(row, M3eComponents.matchWrap());
        syncDomainTermRowLayout();
    }

    void syncSearchButtonVisuals(boolean animate) {
        if (self.searchBtn == null || self.searchBtnBg == null || self.searchBtnIcon == null) {
            return;
        }
        int bg = self.searchExpanded ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh;
        int fg = self.searchExpanded ? self.scheme.onPrimaryContainer : self.scheme.onSurface;
        float targetR = M3eComponents.dp(self.ctx, self.searchExpanded ? 14f : 24f);

        self.searchBtnBg.setColor(bg);
        self.searchBtnIcon.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.SEARCH, 20f, fg));
        if (self.searchBtn.getBackground() instanceof RippleDrawable) {
            ((RippleDrawable) self.searchBtn.getBackground()).setColor(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 30)));
        }

        if (self.searchBtnCornerAnim != null) {
            self.searchBtnCornerAnim.cancel();
            self.searchBtnCornerAnim = null;
        }

        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            self.searchBtnRadiusPx = targetR;
            self.searchBtnBg.setCornerRadius(targetR);
            if (self.searchBtnMask != null) {
                self.searchBtnMask.setCornerRadius(targetR);
            }
            return;
        }

        float startR = self.searchBtnRadiusPx >= 0f
                ? self.searchBtnRadiusPx
                : M3eComponents.dp(self.ctx, self.searchExpanded ? 24f : 14f);
        ValueAnimator rAnim = M3eMotion.animateFloat(
                startR, targetR, 240L, M3eMotion.defaultSpatial(),
                r -> {
                    float clamped = Math.max(0f, r);
                    self.searchBtnRadiusPx = clamped;
                    self.searchBtnBg.setCornerRadius(clamped);
                    if (self.searchBtnMask != null) {
                        self.searchBtnMask.setCornerRadius(clamped);
                    }
                },
                () -> {
                    self.searchBtnRadiusPx = targetR;
                    self.searchBtnBg.setCornerRadius(targetR);
                    if (self.searchBtnMask != null) {
                        self.searchBtnMask.setCornerRadius(targetR);
                    }
                    self.searchBtnCornerAnim = null;
                }
        );
        self.searchBtnCornerAnim = rAnim;
    }

    FrameLayout ensureViewTogglePill() {
        if (self.viewTogglePill == null) {
            self.viewTogglePill = buildViewTogglePill();
        }
        return self.viewTogglePill;
    }

    private FrameLayout detachViewToggle() {
        FrameLayout pill = ensureViewTogglePill();
        ViewGroup prevParent = (ViewGroup) pill.getParent();
        if (prevParent != null) {
            if (self.viewToggleListCell != null) {
                self.viewToggleListCell.animate().cancel();
                self.viewToggleListCell.setScaleX(1f);
                self.viewToggleListCell.setScaleY(1f);
            }
            if (self.viewToggleGridCell != null) {
                self.viewToggleGridCell.animate().cancel();
                self.viewToggleGridCell.setScaleX(1f);
                self.viewToggleGridCell.setScaleY(1f);
            }
            prevParent.removeView(pill);
        }
        return pill;
    }

    void attachViewToggleTo(LinearLayout bar, int leftMarginPx) {
        if (bar == null) {
            return;
        }
        FrameLayout pill = detachViewToggle();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 96), M3eComponents.dp(self.ctx, 48));
        lp.leftMargin = leftMarginPx;
        bar.addView(pill, lp);
    }

    private FrameLayout buildViewTogglePill() {
        int totalW = M3eComponents.dp(self.ctx, 96);
        int totalH = M3eComponents.dp(self.ctx, 48);
        int cellW = M3eComponents.dp(self.ctx, 48);
        int insetX = M3eComponents.dp(self.ctx, 3);
        int insetY = M3eComponents.dp(self.ctx, 4);
        int indW = cellW - insetX * 2;
        int indH = totalH - insetY * 2;

        FrameLayout pill = new FrameLayout(self.ctx);
        pill.setBackground(M3eShapes.roundedRectWithStroke(
                self.ctx, self.scheme.surfaceContainerHigh, 99f,
                M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f
        ));
        pill.setMinimumWidth(totalW);
        pill.setMinimumHeight(totalH);

        self.viewToggleIndicatorBg = M3eShapes.roundedRect(self.ctx, self.scheme.primaryContainer, 20f);
        self.viewToggleIndicator = new View(self.ctx);
        self.viewToggleIndicator.setBackground(self.viewToggleIndicatorBg);
        FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(indW, indH, Gravity.START | Gravity.CENTER_VERTICAL);
        indLp.leftMargin = insetX;
        self.viewToggleIndicator.setTranslationX(self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID ? cellW : 0f);
        pill.addView(self.viewToggleIndicator, indLp);

        LinearLayout iconsRow = M3eComponents.hRow(self.ctx);
        iconsRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout listCell = new FrameLayout(self.ctx);
        self.viewToggleListCell = listCell;
        listCell.setMinimumWidth(cellW);
        listCell.setMinimumHeight(totalH);
        listCell.setClickable(true);
        listCell.setFocusable(true);
        listCell.setContentDescription(TdtuM3eStrings.get("schedule_view_agenda"));
        listCell.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 22)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        self.viewToggleListIv = new ImageView(self.ctx);
        listCell.addView(self.viewToggleListIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 20), Gravity.CENTER));
        M3eMotion.attachSpringPress(listCell, 0.90f);
        listCell.setOnClickListener(v -> onViewToggleSelected(M3eScheduleScreen.VIEW_MODE_AGENDA));
        iconsRow.addView(listCell, new LinearLayout.LayoutParams(cellW, totalH));

        FrameLayout gridCell = new FrameLayout(self.ctx);
        self.viewToggleGridCell = gridCell;
        gridCell.setMinimumWidth(cellW);
        gridCell.setMinimumHeight(totalH);
        gridCell.setClickable(true);
        gridCell.setFocusable(true);
        gridCell.setContentDescription(TdtuM3eStrings.get("schedule_view_grid_plain"));
        gridCell.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 22)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        self.viewToggleGridIv = new ImageView(self.ctx);
        gridCell.addView(self.viewToggleGridIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 20), Gravity.CENTER));
        M3eMotion.attachSpringPress(gridCell, 0.90f);
        gridCell.setOnClickListener(v -> onViewToggleSelected(M3eScheduleScreen.VIEW_MODE_GRID));
        iconsRow.addView(gridCell, new LinearLayout.LayoutParams(cellW, totalH));

        pill.addView(iconsRow, new FrameLayout.LayoutParams(M3eScheduleScreen.MATCH, M3eScheduleScreen.MATCH));
        syncViewToggleVisuals(false);
        return pill;
    }

    private void onViewToggleSelected(int nextView) {
        if (nextView == self.viewMode) {
            ImageView activeIv = nextView == M3eScheduleScreen.VIEW_MODE_GRID ? self.viewToggleGridIv : self.viewToggleListIv;
            M3eMotion.animateIconHop(activeIv);
            return;
        }
        self.viewMode = nextView;
        self.persistScheduleView(self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID ? M3eScheduleScreen.VIEW_GRID : M3eScheduleScreen.VIEW_AGENDA);
        self.lastSelectedDayAnimKey = "";
        self.renderBody(M3eScheduleScreen.ANIM_SECTION_SWITCH);
        syncViewToggleVisuals(true);
    }

    void syncViewToggleVisuals(boolean animate) {
        if (self.viewToggleIndicator == null || self.viewToggleListIv == null || self.viewToggleGridIv == null) {
            return;
        }
        boolean isGrid = (self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID);
        int listColor = isGrid ? self.scheme.onSurfaceVariant : self.scheme.onPrimaryContainer;
        int gridColor = isGrid ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant;
        if (self.viewToggleListCell != null) {
            self.viewToggleListCell.setSelected(!isGrid);
        }
        if (self.viewToggleGridCell != null) {
            self.viewToggleGridCell.setSelected(isGrid);
        }
        self.viewToggleListIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.LIST, 20f, listColor));
        self.viewToggleGridIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.GRID, 20f, gridColor));

        float targetX = isGrid ? M3eComponents.dp(self.ctx, 48) : 0f;
        float restR = M3eComponents.dp(self.ctx, 20f);
        float midR = M3eComponents.dp(self.ctx, 13f);
        cancelViewToggleAnim();

        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            self.viewToggleIndicator.setTranslationX(targetX);
            self.viewToggleIndicator.setScaleX(1f);
            self.viewToggleIndicator.setScaleY(1f);
            if (self.viewToggleIndicatorBg != null) {
                self.viewToggleIndicatorBg.setCornerRadius(restR);
            }
            return;
        }

        final float startX = self.viewToggleIndicator.getTranslationX();
        final ImageView activeIv = isGrid ? self.viewToggleGridIv : self.viewToggleListIv;
        activeIv.animate().setListener(null).cancel();
        activeIv.setScaleX(0.80f);
        activeIv.setScaleY(0.80f);
        activeIv.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(260L)
                .setInterpolator(M3eMotion.bouncyFab())
                .start();

        self.viewToggleMorphAnim = ValueAnimator.ofFloat(0f, 1f);
        self.viewToggleMorphAnim.setDuration(260L);
        self.viewToggleMorphAnim.setInterpolator(M3eMotion.expressiveSpatial());
        self.viewToggleMorphAnim.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            float clamped = Math.max(0f, Math.min(1f, t));
            self.viewToggleIndicator.setTranslationX(startX + (targetX - startX) * t);
            float pulse = (float) Math.sin(Math.PI * clamped);
            self.viewToggleIndicator.setScaleX(1f + 0.08f * pulse);
            self.viewToggleIndicator.setScaleY(1f - 0.08f * pulse);
            if (self.viewToggleIndicatorBg != null) {
                self.viewToggleIndicatorBg.setCornerRadius(restR + (midR - restR) * pulse);
            }
        });
        self.viewToggleMorphAnim.addListener(new AnimatorListenerAdapter() {
            private boolean done;

            private void finish() {
                if (done) {
                    return;
                }
                done = true;
                self.viewToggleIndicator.setTranslationX(targetX);
                self.viewToggleIndicator.setScaleX(1f);
                self.viewToggleIndicator.setScaleY(1f);
                if (self.viewToggleIndicatorBg != null) {
                    self.viewToggleIndicatorBg.setCornerRadius(restR);
                }
                self.viewToggleMorphAnim = null;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                finish();
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                finish();
            }
        });
        self.viewToggleMorphAnim.start();
    }

    void cancelViewToggleAnim() {
        if (self.viewToggleMorphAnim != null) {
            self.viewToggleMorphAnim.cancel();
            self.viewToggleMorphAnim = null;
        }
    }

    void cancelCornerAnims() {
        for (int i = 0; i < self.activeCornerAnims.size(); i++) {
            ValueAnimator a = self.activeCornerAnims.get(i);
            if (a != null) {
                a.cancel();
            }
        }
        self.activeCornerAnims.clear();
    }

    LinearLayout buildSearchPanel() {
        LinearLayout panel = M3eComponents.col(self.ctx);
        self.searchBar = new M3eComponents.ExpressiveSearchBar(
                self.ctx, self.scheme, TdtuM3eStrings.get("schedule_search_hint"));
        self.searchBar.setQuery(self.searchQuery);
        self.searchBar.setOnQueryChangeListener(self.searchQueryListener);
        panel.addView(self.searchBar, M3eComponents.matchWrap());

        HorizontalScrollView chipsHsv = new HorizontalScrollView(self.ctx);
        chipsHsv.setHorizontalScrollBarEnabled(false);
        self.filterChipsRow = M3eComponents.hRow(self.ctx);
        self.filterChipsRow.setGravity(Gravity.CENTER_VERTICAL);
        chipsHsv.addView(self.filterChipsRow, new ViewGroup.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP));
        panel.addView(chipsHsv, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0));
        return panel;
    }

    void toggleHideAbsent() {
        self.hideAbsent = !self.hideAbsent;
        self.widgetShowCancelled = false; // An explicit choice applies to the opened day too.
        self.persistHideAbsent(self.hideAbsent);
        renderFilterChips();
        self.renderBody(M3eScheduleScreen.ANIM_NONE);
        if (self.gridFullscreen) {
            self.fullscreenGrid.renderFullscreenOverlay();
        }
    }

    void renderFilterChips() {
        if (self.filterChipsRow == null) {
            return;
        }
        self.filterChipsRow.removeAllViews();

        if (self.section != M3eScheduleScreen.SECTION_EXAMS) {
            addFilterChip(
                    self.filterChipsRow,
                    TdtuM3eStrings.get("schedule_filter_hide_absent"),
                    self.hideAbsent,
                    false,
                    v -> toggleHideAbsent()
            );
        }
        addFilterChip(
                self.filterChipsRow,
                TdtuM3eStrings.get("schedule_filter_room_hints"),
                self.showRoomHints,
                false,
                v -> {
                    self.showRoomHints = !self.showRoomHints;
                    self.persistRoomHints(self.showRoomHints);
                    renderFilterChips();
                    self.renderBody(M3eScheduleScreen.ANIM_NONE);
                    if (self.gridFullscreen) {
                        self.fullscreenGrid.renderFullscreenOverlay();
                    }
                }
        );
        addFilterChip(
                self.filterChipsRow,
                TdtuM3eStrings.get("schedule_filter_conflicts"),
                self.conflictsOnly,
                true,
                v -> {
                    self.conflictsOnly = !self.conflictsOnly;
                    syncSearchIndicatorDot();
                    renderFilterChips();
                    self.renderBody(M3eScheduleScreen.ANIM_NONE);
                    if (self.gridFullscreen) {
                        self.fullscreenGrid.renderFullscreenOverlay();
                    }
                }
        );
    }

    private void addFilterChip(
            LinearLayout parent,
            String label,
            boolean selected,
            boolean dangerTone,
            View.OnClickListener onClick
    ) {
        int bg;
        int fg;
        if (selected) {
            bg = dangerTone ? self.scheme.errorContainer : self.scheme.primaryContainer;
            fg = dangerTone ? self.scheme.onErrorContainer : self.scheme.onPrimaryContainer;
        } else {
            bg = self.scheme.surfaceContainerHigh;
            fg = self.scheme.onSurfaceVariant;
        }
        FrameLayout target = self.uiHelpers.buildTouchPill(
                label,
                selected ? M3eIcons.Icon.CHECK : null,
                bg,
                fg,
                selected ? Color.TRANSPARENT : M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90),
                12,
                selected,
                onClick
        );
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP);
        if (parent.getChildCount() > 0) {
            lp.leftMargin = M3eComponents.dp(self.ctx, 8);
        }
        parent.addView(target, lp);
    }

    void syncSearchIndicatorDot() {
        if (self.searchIndicatorDot == null) {
            return;
        }
        boolean active = !self.searchQuery.trim().isEmpty() || self.conflictsOnly;
        self.searchIndicatorDot.setVisibility(active ? View.VISIBLE : View.GONE);
    }
}
