package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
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
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlActivityItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlCategoryItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlTermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Pure-Android Material 3 Expressive DRL (Training Score) sub-screen renderer.
 * Owns category expansion state, hero score count-up animator, Roman-numeral quick-jump strip,
 * expandable category drawers with critically damped height transitions, and activity rows.
 */
public final class M3eDrlRenderer {

    private static final String BULLET = "\u2022";
    private static final String EN_DASH = "\u2013";
    private static final String MIDDLE_DOT = "\u00B7";

    private final Set<String> expandedDrlCategories = new LinkedHashSet<>();
    private String lastDrlExpandedTermKey = "";
    private String lastDrlAnimatedTermKey = "";
    private ValueAnimator drlHeroAnimator;

    private static final class DrlCategoryCardHandle {
        final View card;
        final LinearLayout header;
        final ImageView chevron;
        final FrameLayout drawer;
        final LinearLayout drawerInner;
        boolean expanded;
        ValueAnimator drawerAnimator;
        ValueAnimator chevronAnimator;

        DrlCategoryCardHandle(
                View card,
                LinearLayout header,
                ImageView chevron,
                FrameLayout drawer,
                LinearLayout drawerInner,
                boolean expanded
        ) {
            this.card = card;
            this.header = header;
            this.chevron = chevron;
            this.drawer = drawer;
            this.drawerInner = drawerInner;
            this.expanded = expanded;
        }

        void cancelAnimators() {
            if (drawerAnimator != null) {
                drawerAnimator.cancel();
                drawerAnimator = null;
            }
            if (chevronAnimator != null) {
                chevronAnimator.cancel();
                chevronAnimator = null;
            }
        }
    }

    void cancelHeroAnimator() {
        if (drlHeroAnimator != null) {
            drlHeroAnimator.cancel();
            drlHeroAnimator = null;
        }
    }

    void resetAnimatedTerm() {
        lastDrlAnimatedTermKey = "";
    }

    void resetForAccountChange() {
        cancelHeroAnimator();
        expandedDrlCategories.clear();
        lastDrlExpandedTermKey = "";
        lastDrlAnimatedTermKey = "";
    }

    void render(
            final Activity activity,
            final M3eColorScheme scheme,
            LinearLayout content,
            final ScrollView drlScroll,
            DrlBundle drlBundle,
            boolean vi,
            boolean loadingDrl,
            String drlError,
            DrlTermData selectedDrlTerm,
            final Runnable onPickTerm,
            final Runnable onRefresh
    ) {
        cancelHeroAnimator();

        final boolean land = M3eComponents.isCompactLandscape(activity);

        String termLabel = selectedDrlTerm != null
                ? selectedDrlTerm.displayLabel(vi)
                : TdtuM3eStrings.get("drl_term_picker");
        M3eComponents.SplitButton termBtn = new M3eComponents.SplitButton(
                activity, scheme, M3eComponents.SplitButton.Variant.TONAL, termLabel, M3eIcons.Icon.CALENDAR);
        View.OnClickListener pick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onPickTerm != null) {
                    onPickTerm.run();
                }
            }
        };
        termBtn.setOnPrimaryClick(pick);
        termBtn.setOnMenuClick(pick);

        if (!land || drlBundle == null) {
            content.addView(termBtn, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, land ? 10 : 16)));
        }

        if (loadingDrl && drlBundle == null) {
            content.addView(M3eScreenKit.buildLoadingCard(activity, scheme));
            return;
        }
        if (drlBundle == null) {
            if (drlError != null && !drlError.isEmpty()) {
                content.addView(M3eScreenKit.buildErrorCard(activity, scheme, drlError, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (onRefresh != null) {
                            onRefresh.run();
                        }
                    }
                }));
            } else {
                content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("drl_empty")));
            }
            return;
        }

        final String termKey = resolveDrlTermKey(selectedDrlTerm, drlBundle);
        if (!termKey.equals(lastDrlExpandedTermKey)) {
            expandedDrlCategories.clear();
            for (DrlCategoryItem cat : drlBundle.categories) {
                if (cat != null && !cat.activities.isEmpty()) {
                    expandedDrlCategories.add(drlCategoryKey(cat));
                }
            }
            lastDrlExpandedTermKey = termKey;
        }
        final boolean shouldAnimateHero = !termKey.equals(lastDrlAnimatedTermKey)
                && M3eMotion.areAnimationsEnabled();
        lastDrlAnimatedTermKey = termKey;

        // Expressive Hero Card: SUNNY medallion + live circular wavy ring + count-up
        final double targetScore = Math.max(0.0, drlBundle.totalScore);
        final float targetFraction = (float) Math.max(0.0, Math.min(1.0, targetScore / 100.0));
        final boolean isWholeScore = Math.abs(targetScore - Math.rint(targetScore)) < 0.01;
        final float scoreLabelSp = land ? 20f : 34f;

        FrameLayout medallionWrap = new FrameLayout(activity);
        int medSize = M3eComponents.dp(activity, land ? 78 : 148);
        int sunnySize = M3eComponents.dp(activity, land ? 62 : 118);
        final M3eShapes.ExpressiveShapeView sunny = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.SUNNY, scheme.secondary);
        sunny.setLabel(shouldAnimateHero ? "0" : formatScore(targetScore), scheme.onSecondary, scoreLabelSp);
        FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(sunnySize, sunnySize);
        sLp.gravity = Gravity.CENTER;
        medallionWrap.addView(sunny, sLp);

        final M3eComponents.WavyProgressView ring =
                new M3eComponents.WavyProgressView(activity, M3eComponents.WavyProgressView.Mode.CIRCULAR);
        ring.setTrackColor(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 44));
        ring.setIndicatorColor(scheme.onSecondaryContainer);
        ring.setThicknessDp(land ? 3.5f : 4.5f);
        ring.setAmplitudeDp(land ? 1.8f : 2.5f);
        ring.setProgress(shouldAnimateHero ? 0f : targetFraction);
        medallionWrap.addView(ring, new FrameLayout.LayoutParams(medSize, medSize, Gravity.CENTER));

        String drlRating = resolveDrlRating(drlBundle, vi);
        if (land) {
            // Compact horizontal hero strip so category cards II-VII appear visibly above the fold
            LinearLayout heroStrip = M3eComponents.hRow(activity);
            heroStrip.setGravity(Gravity.CENTER_VERTICAL);
            heroStrip.setBackground(M3eShapes.segmentedDrawable(
                    activity, M3eShapes.SegPos.HERO, scheme.secondaryContainer, Color.TRANSPARENT, 0f));
            heroStrip.setPadding(
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10),
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10));

            heroStrip.addView(medallionWrap, new LinearLayout.LayoutParams(medSize, medSize));

            LinearLayout summaryCol = M3eComponents.col(activity);
            summaryCol.setGravity(Gravity.CENTER_VERTICAL);
            summaryCol.addView(M3eTypography.tabularText(
                    activity,
                    formatScore(targetScore) + " " + TdtuM3eStrings.get("drl_out_of_100"),
                    M3eTypography.Role.TITLE_MEDIUM,
                    scheme.onSecondaryContainer));
            if (!drlRating.isEmpty()) {
                summaryCol.addView(buildPillChip(activity, drlRating, scheme.secondary, scheme.onSecondary),
                        M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                0, M3eComponents.dp(activity, 4), 0, 0));
            }
            LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            sumLp.setMarginStart(M3eComponents.dp(activity, 12));
            sumLp.setMarginEnd(M3eComponents.dp(activity, 10));
            heroStrip.addView(summaryCol, sumLp);

            LinearLayout rightCol = M3eComponents.col(activity);
            rightCol.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            rightCol.addView(termBtn, M3eComponents.wrapWrap());
            heroStrip.addView(rightCol, M3eComponents.wrapWrap());

            content.addView(heroStrip, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 10)));
        } else {
            LinearLayout hero = M3eComponents.col(activity);
            hero.setGravity(Gravity.CENTER_HORIZONTAL);
            hero.setBackground(M3eShapes.segmentedDrawable(
                    activity, M3eShapes.SegPos.HERO, scheme.secondaryContainer, Color.TRANSPARENT, 0f));
            int pad = M3eComponents.dp(activity, 24);
            hero.setPadding(pad, pad, pad, pad);
            hero.addView(medallionWrap, new LinearLayout.LayoutParams(medSize, medSize));

            if (!drlRating.isEmpty()) {
                hero.addView(buildPillChip(activity, drlRating, scheme.onSecondaryContainer, scheme.secondaryContainer),
                        M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                0, M3eComponents.dp(activity, 14), 0, 0));
            }
            hero.addView(M3eTypography.tabularText(
                    activity,
                    formatScore(targetScore) + " " + TdtuM3eStrings.get("drl_out_of_100"),
                    M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 215)),
                    M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, M3eComponents.dp(activity, 6), 0, 0));

            content.addView(hero, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 14)));
        }

        if (shouldAnimateHero) {
            drlHeroAnimator = M3eMotion.animateFloat(
                    0f,
                    1f,
                    520L,
                    M3eMotion.expressiveSpatial(),
                    new M3eMotion.FloatConsumer() {
                        @Override
                        public void accept(float t) {
                            float ringFrac = Math.max(0f, Math.min(1f, targetFraction * t));
                            float textFrac = Math.max(0f, Math.min(1f, t));
                            double cur = Math.max(0.0, Math.min(targetScore, targetScore * textFrac));
                            String lbl = isWholeScore
                                    ? String.valueOf(Math.round(cur))
                                    : formatScore(cur);
                            sunny.setLabel(lbl, scheme.onSecondary, scoreLabelSp);
                            ring.setProgress(ringFrac);
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            drlHeroAnimator = null;
                            sunny.setLabel(formatScore(targetScore), scheme.onSecondary, scoreLabelSp);
                            ring.setProgress(targetFraction);
                        }
                    }
            );
        }

        final List<DrlCategoryItem> validCategories = new ArrayList<>();
        for (DrlCategoryItem cat : drlBundle.categories) {
            if (cat != null) {
                validCategories.add(cat);
            }
        }

        if (!validCategories.isEmpty()) {
            final Map<String, DrlCategoryCardHandle> cardHandles = new HashMap<>();
            final TextView[] toggleAllBtnRef = new TextView[1];
            final Runnable syncToggleAllLabel = new Runnable() {
                @Override
                public void run() {
                    if (toggleAllBtnRef[0] == null) {
                        return;
                    }
                    boolean allExpanded = true;
                    for (DrlCategoryCardHandle h : cardHandles.values()) {
                        if (!h.expanded) {
                            allExpanded = false;
                            break;
                        }
                    }
                    toggleAllBtnRef[0].setText(allExpanded
                            ? TdtuM3eStrings.get("drl_collapse_all")
                            : TdtuM3eStrings.get("drl_expand_all"));
                }
            };

            // Roman-numeral quick-jump strip (II -> VII)
            HorizontalScrollView jumpScroll = new HorizontalScrollView(activity);
            jumpScroll.setHorizontalScrollBarEnabled(false);
            jumpScroll.setClipToPadding(false);
            LinearLayout jumpRow = M3eComponents.hRow(activity);
            jumpRow.setPadding(M3eComponents.dp(activity, 2), 0, M3eComponents.dp(activity, 2), 0);

            for (int i = 0; i < validCategories.size(); i++) {
                final DrlCategoryItem cat = validCategories.get(i);
                final String catKey = drlCategoryKey(cat);
                final String badgeText = !catKey.isEmpty() ? catKey : BULLET;
                final boolean isFull = isDrlCategoryFull(cat);
                final boolean hasScore = cat.total > 0.001d;

                int chipBg;
                int chipFg;
                int chipStroke = Color.TRANSPARENT;
                float chipStrokeDp = 0f;
                if (isFull) {
                    chipBg = scheme.primaryContainer;
                    chipFg = scheme.onPrimaryContainer;
                } else if (hasScore) {
                    chipBg = scheme.surfaceContainerHigh;
                    chipFg = scheme.onSurface;
                } else {
                    chipBg = scheme.surfaceContainerLow;
                    chipFg = scheme.onSurfaceVariant;
                    chipStroke = M3eColorScheme.withAlpha(scheme.outlineVariant, 150);
                    chipStrokeDp = 1f;
                }

                LinearLayout chip = M3eComponents.hRow(activity);
                chip.setGravity(Gravity.CENTER);
                chip.setMinimumHeight(M3eComponents.dp(activity, 48));
                chip.setPadding(M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10),
                        M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10));
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(chipFg, 28)),
                        M3eShapes.pillWithStroke(activity, chipBg, chipStroke, chipStrokeDp),
                        M3eShapes.pill(Color.WHITE)
                ));
                if (isFull) {
                    ImageView checkIv = new ImageView(activity);
                    checkIv.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHECK, 14f, chipFg));
                    checkIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    chip.addView(checkIv, M3eComponents.marginLp(
                            M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 14),
                            0, 0, M3eComponents.dp(activity, 5), 0));
                }
                TextView chipTv = M3eTypography.tabularText(
                        activity,
                        badgeText + " " + MIDDLE_DOT + " " + formatScore(cat.total),
                        M3eTypography.Role.LABEL_LARGE,
                        chipFg
                );
                chipTv.setSingleLine(true);
                chip.addView(chipTv, M3eComponents.wrapWrap());
                M3eMotion.attachSpringPress(chip, 0.94f);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final DrlCategoryCardHandle handle = cardHandles.get(catKey);
                        if (handle == null) {
                            return;
                        }
                        if (!handle.expanded) {
                            setDrlCategoryExpanded(activity, catKey, handle, true, true);
                            syncToggleAllLabel.run();
                        }
                        if (drlScroll != null) {
                            drlScroll.post(new Runnable() {
                                @Override
                                public void run() {
                                    int y = Math.max(0, computeScrollTargetY(drlScroll, handle.card)
                                            - M3eComponents.dp(activity, 12));
                                    if (M3eMotion.areAnimationsEnabled()) {
                                        drlScroll.smoothScrollTo(0, y);
                                    } else {
                                        drlScroll.scrollTo(0, y);
                                    }
                                }
                            });
                        }
                    }
                });

                LinearLayout.LayoutParams cLp = M3eComponents.wrapWrap();
                if (i > 0) {
                    cLp.setMarginStart(M3eComponents.dp(activity, 8));
                }
                jumpRow.addView(chip, cLp);
            }
            jumpScroll.addView(jumpRow, new HorizontalScrollView.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            content.addView(jumpScroll, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, land ? 8 : 16)));

            // Section heading row + Expand/Collapse-All pill
            LinearLayout headingRow = M3eComponents.hRow(activity);
            headingRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView headingTv = M3eTypography.text(
                    activity,
                    TdtuM3eStrings.get("drl_categories_title") + " (II " + EN_DASH + " VII)",
                    M3eTypography.Role.TITLE_MEDIUM,
                    scheme.onBackground
            );
            headingTv.setPadding(M3eComponents.dp(activity, 4), 0, M3eComponents.dp(activity, 8), 0);
            headingRow.addView(headingTv,
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView toggleAllBtn = M3eTypography.text(
                    activity,
                    TdtuM3eStrings.get("drl_expand_all"),
                    M3eTypography.Role.LABEL_LARGE,
                    scheme.primary
            );
            toggleAllBtn.setGravity(Gravity.CENTER);
            toggleAllBtn.setMinimumHeight(M3eComponents.dp(activity, 48));
            toggleAllBtn.setPadding(M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10),
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10));
            toggleAllBtn.setSingleLine(true);
            toggleAllBtn.setClickable(true);
            toggleAllBtn.setFocusable(true);
            toggleAllBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.primary, 28)),
                    M3eShapes.pill(scheme.surfaceContainerHighest),
                    M3eShapes.pill(Color.WHITE)
            ));
            M3eMotion.attachSpringPress(toggleAllBtn, 0.94f);
            toggleAllBtnRef[0] = toggleAllBtn;
            toggleAllBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean allExpanded = true;
                    for (DrlCategoryCardHandle h : cardHandles.values()) {
                        if (!h.expanded) {
                            allExpanded = false;
                            break;
                        }
                    }
                    boolean targetExpand = !allExpanded;
                    for (Map.Entry<String, DrlCategoryCardHandle> entry : cardHandles.entrySet()) {
                        setDrlCategoryExpanded(activity, entry.getKey(), entry.getValue(), targetExpand, true);
                    }
                    syncToggleAllLabel.run();
                }
            });
            headingRow.addView(toggleAllBtn, M3eComponents.wrapWrap());
            content.addView(headingRow, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, land ? 6 : 10)));

            // Unified Expandable M3E Category Cards (II -> VII)
            for (int i = 0; i < validCategories.size(); i++) {
                final DrlCategoryItem cat = validCategories.get(i);
                final String catKey = drlCategoryKey(cat);
                final boolean initialExpanded = expandedDrlCategories.contains(catKey);
                final DrlCategoryCardHandle handle =
                        buildDrlCategoryCard(activity, scheme, cat, catKey, initialExpanded, vi);
                cardHandles.put(catKey, handle);
                handle.header.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        setDrlCategoryExpanded(activity, catKey, handle, !handle.expanded, true);
                        syncToggleAllLabel.run();
                    }
                });
                content.addView(handle.card, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, 0, 0, M3eComponents.dp(activity, i == validCategories.size() - 1 ? 16 : 12)));
            }
            syncToggleAllLabel.run();
        } else {
            content.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("drl_empty_activities")));
        }

        // Uncategorized fallback section (only shown when non-empty)
        if (!drlBundle.uncategorizedActivities.isEmpty()) {
            content.addView(sectionHeading(activity, scheme, TdtuM3eStrings.get("drl_uncategorized_title")));
            M3eComponents.SegmentedListContainer uncatList =
                    new M3eComponents.SegmentedListContainer(activity, scheme);
            for (DrlActivityItem act : drlBundle.uncategorizedActivities) {
                if (act != null) {
                    uncatList.addRow(buildDrlActivityRow(activity, scheme, act), null);
                }
            }
            content.addView(uncatList, M3eComponents.matchWrap());
        }
    }

    static String resolveDrlRating(DrlBundle bundle, boolean vi) {
        if (bundle == null) {
            return "";
        }
        return TdtuM3eModels.localizeDrlRating(bundle.rating, bundle.totalScore, vi);
    }

    private DrlCategoryCardHandle buildDrlCategoryCard(
            Activity activity,
            M3eColorScheme scheme,
            DrlCategoryItem cat,
            String catKey,
            boolean expanded,
            boolean vi
    ) {
        final boolean isFull = isDrlCategoryFull(cat);
        int strokeColor = cat.isCapped()
                ? M3eColorScheme.withAlpha(scheme.primary, 110)
                : M3eColorScheme.withAlpha(scheme.outlineVariant, 130);

        final LinearLayout card = M3eComponents.col(activity);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, scheme.surfaceContainerLow, 24f, strokeColor, 1f));
        M3eShapes.clipToRoundedRect(card, 24f);

        LinearLayout header = M3eComponents.col(activity);
        header.setMinimumHeight(M3eComponents.dp(activity, 48));
        header.setPadding(
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 14),
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 14));
        header.setClickable(true);
        header.setFocusable(true);
        header.setSelected(expanded);
        header.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 22)),
                null,
                M3eShapes.roundedRect(activity, Color.WHITE, 24f)
        ));
        M3eMotion.attachSpringPress(header, 0.98f);

        // Header top row: sculpted Roman medallion + title/count + score/chevron
        LinearLayout top = M3eComponents.hRow(activity);
        top.setGravity(Gravity.CENTER_VERTICAL);

        int[] medColors = resolveDrlMedallionColors(scheme, catKey, cat);
        M3eShapes.ExpressiveShapeView medallion = new M3eShapes.ExpressiveShapeView(
                activity, resolveDrlCategoryShape(catKey), medColors[0]);
        medallion.setLabel(!catKey.isEmpty() ? catKey : BULLET, medColors[1], 13.5f);
        if (isFull) {
            medallion.startSlowSpin(24000L);
        }
        top.addView(medallion, M3eComponents.marginLp(
                M3eComponents.dp(activity, 44), M3eComponents.dp(activity, 44),
                0, 0, M3eComponents.dp(activity, 12), 0));

        LinearLayout titleCol = M3eComponents.col(activity);
        String localizedTitle = cat.displayShortName(vi);
        String catTitle = (localizedTitle != null && !localizedTitle.isEmpty()) ? localizedTitle : cat.name;
        TextView titleTv = M3eTypography.text(
                activity, catTitle, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        titleTv.setMaxLines(2);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(titleTv);

        int actCount = cat.activities.size();
        String countText = actCount == 1
                ? TdtuM3eStrings.get("drl_cat_activity_singular")
                : TdtuM3eStrings.format("drl_cat_activities_count", actCount);
        TextView countTv = M3eTypography.tabularText(
                activity, countText, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
        titleCol.addView(countTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 2), 0, 0));
        top.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout trailing = M3eComponents.hRow(activity);
        trailing.setGravity(Gravity.CENTER_VERTICAL);
        String scoreText = formatScore(cat.total) + " / " + formatScore(cat.maxScore);
        int scoreColor = cat.total > 0.001d ? scheme.primary : scheme.onSurfaceVariant;
        TextView scoreTv = M3eTypography.tabularText(
                activity, scoreText, M3eTypography.Role.TITLE_SMALL, scoreColor);
        scoreTv.setSingleLine(true);
        trailing.addView(scoreTv, M3eComponents.wrapWrap());

        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_DOWN, 20f, scheme.onSurfaceVariant));
        chevron.setRotation(expanded ? 180f : 0f);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        trailing.addView(chevron, M3eComponents.marginLp(
                M3eComponents.dp(activity, 20), M3eComponents.dp(activity, 20),
                M3eComponents.dp(activity, 6), 0, 0, 0));

        LinearLayout.LayoutParams trailLp = M3eComponents.wrapWrap();
        trailLp.setMarginStart(M3eComponents.dp(activity, 8));
        top.addView(trailing, trailLp);
        header.addView(top, M3eComponents.matchWrap());

        // Capped linear wavy progress bar normalized strictly to total / maxScore (20.0)
        M3eComponents.WavyProgressView bar =
                new M3eComponents.WavyProgressView(activity, M3eComponents.WavyProgressView.Mode.LINEAR);
        bar.applyScheme(scheme);
        bar.setThicknessDp(4f);
        bar.setAmplitudeDp(cat.total > 0.001d ? 2f : 0f);
        float barFrac = cat.maxScore > 0d
                ? (float) Math.max(0.0, Math.min(1.0, cat.total / cat.maxScore))
                : 0f;
        bar.setProgress(barFrac);
        header.addView(bar, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 14),
                0, M3eComponents.dp(activity, 10), 0, 0));

        // Tonal overflow cap badge when rawTotal > maxScore
        if (cat.isCapped()) {
            LinearLayout capPill = M3eComponents.hRow(activity);
            capPill.setGravity(Gravity.CENTER_VERTICAL);
            capPill.setPadding(M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4),
                    M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4));
            capPill.setBackground(M3eShapes.pill(scheme.tertiaryContainer));

            ImageView capCheck = new ImageView(activity);
            capCheck.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHECK, 13f, scheme.onTertiaryContainer));
            capCheck.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            capPill.addView(capCheck, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 13), M3eComponents.dp(activity, 13),
                    0, 0, M3eComponents.dp(activity, 4), 0));

            String badgeLabel = TdtuM3eStrings.format(
                    "drl_cap_badge",
                    formatScore(cat.total),
                    formatScore(cat.maxScore),
                    formatScore(cat.overflowPoints)
            );
            TextView capTv = M3eTypography.tabularText(
                    activity, badgeLabel, M3eTypography.Role.LABEL_MEDIUM, scheme.onTertiaryContainer);
            capTv.setMaxLines(2);
            capPill.addView(capTv, M3eComponents.wrapWrap());

            header.addView(capPill, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(activity, 8), 0, 0));
        }

        card.addView(header, M3eComponents.matchWrap());

        // Spring-animated expandable activity drawer
        final FrameLayout drawer = new FrameLayout(activity);
        final LinearLayout drawerInner = M3eComponents.col(activity);
        drawerInner.setPadding(
                M3eComponents.dp(activity, 12),
                0,
                M3eComponents.dp(activity, 12),
                M3eComponents.dp(activity, 12)
        );

        if (cat.activities.isEmpty()) {
            TextView emptyTv = M3eTypography.text(
                    activity,
                    TdtuM3eStrings.get("drl_cat_empty"),
                    M3eTypography.Role.BODY_SMALL,
                    scheme.onSurfaceVariant
            );
            emptyTv.setPadding(
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12),
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12));
            emptyTv.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainer, 16f));
            drawerInner.addView(emptyTv, M3eComponents.matchWrap());
        } else {
            M3eComponents.SegmentedListContainer segList =
                    new M3eComponents.SegmentedListContainer(activity, scheme);
            for (DrlActivityItem act : cat.activities) {
                if (act != null) {
                    segList.addRow(buildDrlActivityRow(activity, scheme, act), null);
                }
            }
            drawerInner.addView(segList, M3eComponents.matchWrap());
        }

        if (cat.isCapped()) {
            String summaryText = TdtuM3eStrings.format(
                    "drl_cap_summary",
                    formatScore(cat.rawTotal),
                    formatScore(cat.maxScore)
            );
            TextView summaryTv = M3eTypography.tabularText(
                    activity, summaryText, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            summaryTv.setPadding(
                    M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 8),
                    M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 2));
            drawerInner.addView(summaryTv, M3eComponents.matchWrap());
        }

        drawer.addView(drawerInner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams drawerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                expanded ? ViewGroup.LayoutParams.WRAP_CONTENT : 0
        );
        drawer.setVisibility(expanded ? View.VISIBLE : View.GONE);
        drawer.setAlpha(expanded ? 1f : 0f);
        card.addView(drawer, drawerLp);

        final DrlCategoryCardHandle handle = new DrlCategoryCardHandle(
                card, header, chevron, drawer, drawerInner, expanded);
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                handle.cancelAnimators();
                ViewGroup.LayoutParams lp = handle.drawer.getLayoutParams();
                if (handle.expanded) {
                    handle.drawer.setVisibility(View.VISIBLE);
                    handle.drawer.setAlpha(1f);
                    handle.chevron.setRotation(180f);
                    if (lp != null) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        handle.drawer.setLayoutParams(lp);
                    }
                } else {
                    handle.drawer.setVisibility(View.GONE);
                    handle.drawer.setAlpha(0f);
                    handle.chevron.setRotation(0f);
                    if (lp != null) {
                        lp.height = 0;
                        handle.drawer.setLayoutParams(lp);
                    }
                }
            }
        });
        return handle;
    }

    private View buildDrlActivityRow(Activity activity, M3eColorScheme scheme, DrlActivityItem act) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12),
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12));

        LinearLayout left = M3eComponents.col(activity);
        TextView nameTv = M3eTypography.text(
                activity, act.name, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        nameTv.setMaxLines(3);
        nameTv.setEllipsize(TextUtils.TruncateAt.END);
        left.addView(nameTv);

        String cleanResult = isDigitsOnly(act.result) ? "" : act.result;
        String meta = joinMeta(act.startStr, cleanResult);
        if (!meta.isEmpty()) {
            TextView metaTv = M3eTypography.tabularText(
                    activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            left.addView(metaTv, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(activity, 2), 0, 0));
        }

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.setMarginEnd(M3eComponents.dp(activity, 10));
        row.addView(left, leftLp);

        String scoreStr;
        int pillBg;
        int pillFg;
        if (act.penalty > 0.001d) {
            scoreStr = "-" + formatScore(act.penalty);
            pillBg = scheme.errorContainer;
            pillFg = scheme.onErrorContainer;
        } else if (act.bonus > 0.001d) {
            scoreStr = "+" + formatScore(act.bonus);
            pillBg = scheme.secondaryContainer;
            pillFg = scheme.onSecondaryContainer;
        } else {
            scoreStr = "0";
            pillBg = scheme.surfaceContainerHighest;
            pillFg = scheme.onSurfaceVariant;
        }
        TextView ptsPill = M3eTypography.tabularText(
                activity, scoreStr, M3eTypography.Role.LABEL_LARGE, pillFg);
        ptsPill.setSingleLine(true);
        ptsPill.setPadding(
                M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4));
        ptsPill.setBackground(M3eShapes.pill(pillBg));
        row.addView(ptsPill, M3eComponents.wrapWrap());
        return row;
    }

    private void setDrlCategoryExpanded(
            Activity activity,
            String catKey,
            final DrlCategoryCardHandle handle,
            final boolean expand,
            boolean animate
    ) {
        if (handle == null) {
            return;
        }
        handle.cancelAnimators();
        handle.expanded = expand;
        handle.header.setSelected(expand);
        if (expand) {
            expandedDrlCategories.add(catKey);
        } else {
            expandedDrlCategories.remove(catKey);
        }

        final ViewGroup.LayoutParams lp = handle.drawer.getLayoutParams();
        final float targetRot = expand ? 180f : 0f;
        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            handle.chevron.setRotation(targetRot);
            if (expand) {
                handle.drawer.setVisibility(View.VISIBLE);
                handle.drawer.setAlpha(1f);
                if (lp != null) {
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    handle.drawer.setLayoutParams(lp);
                }
            } else {
                handle.drawer.setVisibility(View.GONE);
                handle.drawer.setAlpha(0f);
                if (lp != null) {
                    lp.height = 0;
                    handle.drawer.setLayoutParams(lp);
                }
            }
            return;
        }

        final float startRot = handle.chevron.getRotation();
        handle.chevronAnimator = M3eMotion.animateFloat(
                startRot,
                targetRot,
                220L,
                M3eMotion.fastSpatial(),
                new M3eMotion.FloatConsumer() {
                    @Override
                    public void accept(float value) {
                        handle.chevron.setRotation(value);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        handle.chevronAnimator = null;
                        handle.chevron.setRotation(targetRot);
                    }
                }
        );

        int measureW = handle.card.getWidth();
        if (measureW <= 0) {
            int railPx = M3eComponents.shouldUseNavigationRail(activity)
                    ? M3eComponents.dp(activity, M3eNavigationRail.RAIL_WIDTH_DP)
                    : 0;
            int availW = Math.max(1, activity.getResources().getDisplayMetrics().widthPixels
                    - railPx - M3eComponents.dp(activity, 32));
            measureW = Math.min(availW, M3eComponents.dp(activity, 680));
        }
        handle.drawerInner.measure(
                View.MeasureSpec.makeMeasureSpec(measureW, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        final int measuredHeight = Math.max(1, handle.drawerInner.getMeasuredHeight());

        final int startHeight;
        final float startAlpha;
        if (handle.drawer.getVisibility() == View.VISIBLE) {
            startHeight = Math.max(0, handle.drawer.getHeight());
            startAlpha = handle.drawer.getAlpha();
        } else {
            startHeight = 0;
            startAlpha = 0f;
        }

        if (expand) {
            handle.drawer.setVisibility(View.VISIBLE);
            if (lp != null) {
                lp.height = startHeight;
                handle.drawer.setLayoutParams(lp);
            }
            handle.drawer.setAlpha(startAlpha);
        }

        final int endHeight = expand ? measuredHeight : 0;
        final float endAlpha = expand ? 1f : 0f;
        final ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(260L);
        anim.setInterpolator(M3eMotion.defaultEffects());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float frac = (float) animation.getAnimatedValue();
                int curH = Math.max(0, Math.round(startHeight + (endHeight - startHeight) * frac));
                float curA = Math.max(0f, Math.min(1f, startAlpha + (endAlpha - startAlpha) * frac));
                if (lp != null) {
                    lp.height = curH;
                    handle.drawer.setLayoutParams(lp);
                }
                handle.drawer.setAlpha(curA);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled = false;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (handle.drawerAnimator == anim) {
                    handle.drawerAnimator = null;
                }
                if (cancelled) {
                    return;
                }
                if (expand) {
                    handle.drawer.setVisibility(View.VISIBLE);
                    handle.drawer.setAlpha(1f);
                    if (lp != null) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        handle.drawer.setLayoutParams(lp);
                    }
                } else {
                    handle.drawer.setVisibility(View.GONE);
                    handle.drawer.setAlpha(0f);
                    if (lp != null) {
                        lp.height = 0;
                        handle.drawer.setLayoutParams(lp);
                    }
                }
            }
        });
        handle.drawerAnimator = anim;
        anim.start();
    }

    private static String resolveDrlTermKey(DrlTermData selectedDrlTerm, DrlBundle drlBundle) {
        if (selectedDrlTerm != null && selectedDrlTerm.nhhk != null && !selectedDrlTerm.nhhk.isEmpty()) {
            return selectedDrlTerm.nhhk;
        }
        if (drlBundle != null && drlBundle.activeTerm != null
                && drlBundle.activeTerm.nhhk != null && !drlBundle.activeTerm.nhhk.isEmpty()) {
            return drlBundle.activeTerm.nhhk;
        }
        return "__default__";
    }

    private static String drlCategoryKey(DrlCategoryItem cat) {
        if (cat == null) {
            return "";
        }
        String norm = TdtuM3eModels.normalizeDrlMucKey(cat.id);
        if (!norm.isEmpty()) {
            return norm;
        }
        return cat.name != null ? cat.name : "";
    }

    private static boolean isDrlCategoryFull(DrlCategoryItem cat) {
        return cat != null && (cat.isCapped() || (cat.maxScore > 0d && cat.total >= cat.maxScore - 0.001d));
    }

    private static M3eShapes.ShapeType resolveDrlCategoryShape(String mucKey) {
        if ("II".equals(mucKey)) {
            return M3eShapes.ShapeType.COOKIE_4;
        } else if ("III".equals(mucKey)) {
            return M3eShapes.ShapeType.GEM;
        } else if ("IV".equals(mucKey)) {
            return M3eShapes.ShapeType.CLOVER_4;
        } else if ("V".equals(mucKey)) {
            return M3eShapes.ShapeType.COOKIE_7;
        } else if ("VI".equals(mucKey)) {
            return M3eShapes.ShapeType.ARCH;
        } else if ("VII".equals(mucKey)) {
            return M3eShapes.ShapeType.SOFT_BURST;
        }
        return M3eShapes.ShapeType.OVAL;
    }

    private static int[] resolveDrlMedallionColors(M3eColorScheme scheme, String mucKey, DrlCategoryItem cat) {
        if (isDrlCategoryFull(cat)) {
            return new int[]{scheme.primary, scheme.onPrimary};
        }
        if (cat == null || cat.total <= 0.001d) {
            return new int[]{scheme.surfaceContainerHighest, scheme.onSurfaceVariant};
        }
        if ("II".equals(mucKey)) {
            return new int[]{scheme.primaryContainer, scheme.onPrimaryContainer};
        } else if ("III".equals(mucKey) || "V".equals(mucKey)) {
            return new int[]{scheme.secondaryContainer, scheme.onSecondaryContainer};
        } else if ("IV".equals(mucKey)) {
            return new int[]{scheme.tertiaryContainer, scheme.onTertiaryContainer};
        }
        return new int[]{scheme.secondaryContainer, scheme.onSecondaryContainer};
    }

    private static int computeScrollTargetY(ScrollView scrollView, View target) {
        if (scrollView == null || target == null) {
            return 0;
        }
        int y = 0;
        View cur = target;
        while (cur != null && cur != scrollView) {
            y += cur.getTop();
            if (cur.getParent() instanceof View) {
                cur = (View) cur.getParent();
            } else {
                break;
            }
        }
        return y;
    }

    private static View buildPillChip(Activity activity, String text, int bg, int fg) {
        TextView tv = M3eTypography.text(activity, text, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setPadding(M3eComponents.dp(activity, 12), M3eComponents.dp(activity, 5),
                M3eComponents.dp(activity, 12), M3eComponents.dp(activity, 5));
        tv.setBackground(M3eShapes.pill(bg));
        return tv;
    }

    private static View sectionHeading(Activity activity, M3eColorScheme scheme, String title) {
        TextView tv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_MEDIUM, scheme.onBackground);
        LinearLayout.LayoutParams lp = M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 10));
        tv.setLayoutParams(lp);
        return tv;
    }

    private static String joinMeta(String... parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" " + MIDDLE_DOT + " ");
            }
            sb.append(trimmed);
        }
        return sb.toString();
    }

    private static boolean isDigitsOnly(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    private static String formatScore(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.01) {
            return String.valueOf(Math.round(score));
        }
        return String.format(Locale.US, "%.1f", score);
    }
}
