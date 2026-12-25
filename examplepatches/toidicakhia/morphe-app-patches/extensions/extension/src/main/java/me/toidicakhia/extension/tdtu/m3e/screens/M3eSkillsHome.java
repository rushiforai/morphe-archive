package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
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
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAnnouncement;

/** Skills home view: hero, action tiles and announcements. */
final class M3eSkillsHome {
    private final M3eSkillsRenderer self;

    M3eSkillsHome(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // VIEW_HOME — Expressive Hero + 3 Sculpted Action Tiles + Announcements
    // -------------------------------------------------------------------------

    void buildHomeContent(LinearLayout root, boolean compactLandscape, boolean stagger) {
        List<View> animateList = new ArrayList<>();

        if (compactLandscape) {
            LinearLayout split = new LinearLayout(self.activity);
            split.setOrientation(LinearLayout.HORIZONTAL);
            split.setGravity(Gravity.TOP);

            LinearLayout leftCol = M3eComponents.col(self.activity);
            View hero = buildHomeHeroCard(true);
            leftCol.addView(hero, M3eComponents.matchWrap());
            animateList.add(hero);

            View tiles = buildHomeActionTiles(true);
            leftCol.addView(tiles, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));
            animateList.add(tiles);

            View links = buildFooterLinks();
            leftCol.addView(links, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));
            animateList.add(links);

            LinearLayout rightCol = M3eComponents.col(self.activity);
            buildAnnouncementsSection(rightCol, animateList);

            split.addView(leftCol, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 0.46f));
            split.addView(M3eComponents.hSpacer(self.activity, 16));
            split.addView(rightCol, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 0.54f));
            root.addView(split, M3eComponents.matchWrap());
        } else {
            View hero = buildHomeHeroCard(false);
            root.addView(hero, M3eComponents.matchWrap());
            animateList.add(hero);

            View tiles = buildHomeActionTiles(false);
            root.addView(tiles, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));
            animateList.add(tiles);

            LinearLayout newsWrap = M3eComponents.col(self.activity);
            buildAnnouncementsSection(newsWrap, animateList);
            root.addView(newsWrap, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 20), 0, 0));

            View links = buildFooterLinks();
            root.addView(links, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 22), 0, 0));
            animateList.add(links);
        }

        if (stagger) {
            M3eMotion.staggerEntrance(animateList, 0L, 42L);
        }
    }

    private View buildHomeHeroCard(boolean compact) {
        FrameLayout card = new FrameLayout(self.activity);
        card.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.primaryContainer, compact ? 24f : 32f));
        M3eShapes.clipToRoundedRect(card, compact ? 24f : 32f);

        // Decorative organic shapes tucked cleanly into the trailing corner
        M3eShapes.ExpressiveShapeView burst = new M3eShapes.ExpressiveShapeView(
                self.activity,
                M3eShapes.ShapeType.SOFT_BURST,
                M3eColorScheme.withAlpha(self.scheme.primary, self.scheme.isDark ? 68 : 40)
        );
        burst.setRotationDeg(18f);
        burst.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int burstSz = M3eComponents.dp(self.activity, compact ? 88 : 116);
        FrameLayout.LayoutParams burstLp = new FrameLayout.LayoutParams(burstSz, burstSz);
        burstLp.gravity = Gravity.TOP | Gravity.END;
        burstLp.topMargin = -M3eComponents.dp(self.activity, 24);
        burstLp.rightMargin = -M3eComponents.dp(self.activity, 22);
        card.addView(burst, burstLp);

        M3eShapes.ExpressiveShapeView cookie = new M3eShapes.ExpressiveShapeView(
                self.activity,
                M3eShapes.ShapeType.COOKIE_7,
                M3eColorScheme.withAlpha(self.scheme.tertiary, self.scheme.isDark ? 72 : 46)
        );
        cookie.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int cSz = M3eComponents.dp(self.activity, compact ? 42 : 52);
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(cSz, cSz);
        cLp.gravity = Gravity.BOTTOM | Gravity.END;
        cLp.bottomMargin = -M3eComponents.dp(self.activity, 12);
        cLp.rightMargin = M3eComponents.dp(self.activity, compact ? 38 : 54);
        card.addView(cookie, cLp);

        LinearLayout inner = M3eComponents.col(self.activity);
        int padH = M3eComponents.dp(self.activity, compact ? 16 : 22);
        int padV = M3eComponents.dp(self.activity, compact ? 14 : 20);
        inner.setPadding(padH, padV, padH, padV);

        LinearLayout badgeRow = M3eComponents.hRow(self.activity);
        badgeRow.addView(M3eScreenKit.buildSmallPill(
                self.activity,
                M3eIcons.Icon.SPARKLE,
                TdtuM3eStrings.get("skills_title"),
                M3eColorScheme.withAlpha(self.scheme.primary, 36),
                self.scheme.onPrimaryContainer,
                false
        ));
        if (self.coursesLoaded && !self.myCourses.isEmpty()) {
            badgeRow.addView(M3eComponents.hSpacer(self.activity, 8));
            badgeRow.addView(M3eScreenKit.buildSmallPill(
                    self.activity,
                    M3eIcons.Icon.CHECK,
                    self.myCourses.size() + " " + TdtuM3eStrings.get("skills_enrolled"),
                    self.scheme.secondaryContainer,
                    self.scheme.onSecondaryContainer,
                    true
            ));
        }
        inner.addView(badgeRow, M3eComponents.wrapWrap());

        TextView headline = M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("skills_sub"),
                compact ? M3eTypography.Role.TITLE_MEDIUM : M3eTypography.Role.HEADLINE_MEDIUM,
                self.scheme.onPrimaryContainer
        );
        headline.setTypeface(M3eTypography.typeface(800));
        headline.setMaxLines(3);
        inner.addView(headline, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, compact ? 8 : 12),
                M3eComponents.dp(self.activity, compact ? 16 : 28), 0));

        if (self.newsFromCache || self.coursesFromCache) {
            inner.addView(M3eScreenKit.buildSmallPill(
                    self.activity,
                    M3eIcons.Icon.INFO,
                    TdtuM3eStrings.get("cached_offline_hint"),
                    M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 24),
                    self.scheme.onPrimaryContainer,
                    false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        }

        card.addView(inner, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP));
        return card;
    }

    private View buildHomeActionTiles(boolean compact) {
        LinearLayout row = new LinearLayout(self.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);

        View catalogTile = buildActionTile(
                M3eShapes.ShapeType.COOKIE_4,
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("skills_catalog"),
                self.scheme.primaryContainer,
                self.scheme.onPrimaryContainer,
                self.scheme.primary,
                self.scheme.onPrimary,
                0,
                compact,
                v -> {
                    self.navigateTo(M3eSkillsRenderer.VIEW_CATALOG, self.activeContainer, true);
                    self.loaders.loadCatalog(false);
                }
        );

        int enrolledCount = self.coursesLoaded ? self.myCourses.size() : 0;
        View myCoursesTile = buildActionTile(
                M3eShapes.ShapeType.GEM,
                M3eIcons.Icon.STAR,
                TdtuM3eStrings.get("skills_my_courses"),
                self.scheme.secondaryContainer,
                self.scheme.onSecondaryContainer,
                self.scheme.secondary,
                self.scheme.onSecondary,
                enrolledCount,
                compact,
                v -> {
                    self.navigateTo(M3eSkillsRenderer.VIEW_MY_COURSES, self.activeContainer, true);
                    self.loaders.loadMyCourses(false);
                }
        );

        View attendanceTile = buildActionTile(
                M3eShapes.ShapeType.CLOVER_4,
                M3eIcons.Icon.CALENDAR,
                TdtuM3eStrings.get("skills_attendance"),
                self.scheme.tertiaryContainer,
                self.scheme.onTertiaryContainer,
                self.scheme.tertiary,
                self.scheme.onTertiary,
                0,
                compact,
                v -> {
                    self.navigateTo(M3eSkillsRenderer.VIEW_ATTENDANCE, self.activeContainer, true);
                    self.loaders.loadAggregatedAttendance(false);
                }
        );

        int gap = M3eComponents.dp(self.activity, compact ? 8 : 10);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f);
        lp2.leftMargin = gap;
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f);
        lp3.leftMargin = gap;
        row.addView(catalogTile, lp1);
        row.addView(myCoursesTile, lp2);
        row.addView(attendanceTile, lp3);
        return row;
    }

    private View buildActionTile(
            M3eShapes.ShapeType shape,
            M3eIcons.Icon icon,
            String label,
            int medallionBg,
            int medallionFg,
            int badgeBg,
            int badgeFg,
            int badgeCount,
            boolean compact,
            View.OnClickListener onClick
    ) {
        FrameLayout outer = new FrameLayout(self.activity);
        outer.setClickable(true);
        outer.setFocusable(true);
        outer.setMinimumHeight(M3eComponents.dp(self.activity, compact ? 98 : 120));
        outer.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 28)),
                M3eShapes.roundedRectWithStroke(
                        self.activity, self.scheme.surfaceContainer, 24f,
                        M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f),
                M3eShapes.roundedRect(self.activity, Color.WHITE, 24f)
        ));
        M3eSkillsText.applyButtonAccessibility(outer);

        LinearLayout inner = M3eComponents.col(self.activity);
        inner.setGravity(Gravity.CENTER_HORIZONTAL);
        int padH = M3eComponents.dp(self.activity, compact ? 6 : 8);
        int padV = M3eComponents.dp(self.activity, compact ? 10 : 14);
        inner.setPadding(padH, padV, padH, padV);

        FrameLayout medallionWrap = new FrameLayout(self.activity);
        int medSize = M3eComponents.dp(self.activity, compact ? 44 : 52);
        M3eShapes.ExpressiveShapeView medallion = new M3eShapes.ExpressiveShapeView(
                self.activity, shape, medallionBg);
        medallion.setIcon(M3eIcons.get(self.activity, icon, compact ? 20f : 23f, medallionFg), 0.48f);
        medallionWrap.addView(medallion, new FrameLayout.LayoutParams(medSize, medSize, Gravity.CENTER));
        inner.addView(medallionWrap, new LinearLayout.LayoutParams(medSize, medSize));

        TextView tv = M3eTypography.text(
                self.activity, label,
                compact ? M3eTypography.Role.LABEL_SMALL : M3eTypography.Role.LABEL_MEDIUM,
                self.scheme.onSurface
        );
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        tv.setMaxLines(2);
        tv.setTypeface(M3eTypography.typeface(700));
        tv.setLineSpacing(0f, 1.15f);
        inner.addView(tv, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, compact ? 6 : 10), 0, 0));

        outer.addView(inner, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, Gravity.CENTER));

        if (badgeCount > 0) {
            TextView badge = M3eTypography.tabularText(
                    self.activity, String.valueOf(badgeCount), M3eTypography.Role.LABEL_SMALL, badgeFg);
            badge.setGravity(Gravity.CENTER);
            badge.setMinWidth(M3eComponents.dp(self.activity, 22));
            badge.setMinHeight(M3eComponents.dp(self.activity, 22));
            badge.setPadding(
                    M3eComponents.dp(self.activity, 6), M3eComponents.dp(self.activity, 2),
                    M3eComponents.dp(self.activity, 6), M3eComponents.dp(self.activity, 2));
            badge.setBackground(M3eShapes.pill(badgeBg));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP);
            bLp.gravity = Gravity.TOP | Gravity.END;
            bLp.topMargin = M3eComponents.dp(self.activity, 8);
            bLp.rightMargin = M3eComponents.dp(self.activity, 8);
            outer.addView(badge, bLp);
        }

        M3eMotion.attachSpringPress(outer, 0.93f);
        outer.setOnClickListener(onClick);
        return outer;
    }

    private void buildAnnouncementsSection(LinearLayout parent, List<View> animateList) {
        LinearLayout header = self.uiBuilders.buildSectionHeader(
                M3eIcons.Icon.BELL,
                TdtuM3eStrings.get("skills_announcements"),
                self.newsFromCache ? TdtuM3eStrings.get("cached_offline_hint") : null
        );
        parent.addView(header, M3eComponents.matchWrap());
        animateList.add(header);

        if (self.newsLoading && !self.newsLoaded) {
            View loading = M3eScreenKit.buildLoadingCard(self.activity, self.scheme);
            parent.addView(loading, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            return;
        }
        if (!isBlank(self.newsError) && self.announcements.isEmpty()) {
            View err = M3eScreenKit.buildErrorCard(self.activity, self.scheme, self.newsError, v -> self.loaders.loadHomeData(true));
            parent.addView(err, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            return;
        }
        if (self.announcements.isEmpty()) {
            View empty = M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_announcements_empty"));
            parent.addView(empty, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
            return;
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        for (int i = 0; i < self.announcements.size(); i++) {
            final SkillsAnnouncement item = self.announcements.get(i);
            LinearLayout row = M3eComponents.hRow(self.activity);
            int padH = M3eComponents.dp(self.activity, 14);
            int padV = M3eComponents.dp(self.activity, 13);
            row.setPadding(padH, padV, padH, padV);
            row.setMinimumHeight(M3eComponents.dp(self.activity, 64));

            M3eShapes.ExpressiveShapeView bellBadge = new M3eShapes.ExpressiveShapeView(
                    self.activity, M3eShapes.ShapeType.ARCH, self.scheme.tertiaryContainer);
            bellBadge.setIcon(M3eIcons.get(self.activity, M3eIcons.Icon.BELL, 18f, self.scheme.onTertiaryContainer), 0.50f);
            row.addView(bellBadge, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 40), M3eComponents.dp(self.activity, 40),
                    0, 0, M3eComponents.dp(self.activity, 12), 0));

            LinearLayout textCol = M3eComponents.col(self.activity);
            TextView titleTv = M3eTypography.text(
                    self.activity, M3eSkillsText.safeStr(item.title), M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            titleTv.setMaxLines(2);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(titleTv, M3eComponents.matchWrap());

            LinearLayout metaRow = M3eComponents.hRow(self.activity);
            String postDate = M3eSkillsText.formatSkillsDate(item.postDateStr);
            if (!isBlank(postDate)) {
                metaRow.addView(M3eScreenKit.buildSmallPill(
                        self.activity,
                        M3eIcons.Icon.CLOCK,
                        postDate,
                        self.scheme.surfaceContainerHigh,
                        self.scheme.onSurfaceVariant,
                        true
                ));
            }
            String termTag = !isBlank(item.term) ? item.term : M3eSkillsText.joinNonEmpty(" ", item.semester, item.academicYear);
            if (!isBlank(termTag)) {
                if (metaRow.getChildCount() > 0) {
                    metaRow.addView(M3eComponents.hSpacer(self.activity, 6));
                }
                metaRow.addView(M3eScreenKit.buildSmallPill(
                        self.activity,
                        null,
                        termTag,
                        self.scheme.secondaryContainer,
                        self.scheme.onSecondaryContainer,
                        false
                ));
            }
            if (metaRow.getChildCount() > 0) {
                textCol.addView(metaRow, M3eComponents.marginLp(
                        M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            ImageView chev = new ImageView(self.activity);
            chev.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, self.scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                    M3eComponents.dp(self.activity, 8), 0, 0, 0));

            list.addRow(row, v -> {
                self.selectedNews = item;
                self.navigateTo(M3eSkillsRenderer.VIEW_NEWS_DETAIL, self.activeContainer, true);
            });
            animateList.add(row);
        }
        parent.addView(list, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
    }

    private View buildFooterLinks() {
        LinearLayout wrap = M3eComponents.col(self.activity);
        wrap.addView(self.uiBuilders.buildSectionHeader(
                M3eIcons.Icon.EXTERNAL,
                TdtuM3eStrings.get("skills_portals_section"),
                null
        ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 8)));

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        list.addRow(buildPortalRow(
                M3eShapes.ShapeType.SOFT_BURST,
                self.scheme.primaryContainer,
                self.scheme.onPrimaryContainer,
                M3eIcons.Icon.EXTERNAL,
                TdtuM3eStrings.get("skills_open_web"),
                TdtuM3eStrings.get("skills_web_sub")
        ), v -> self.textHelpers.openPortal(TdtuM3eStrings.get("skills_title"), TdtuSkillsModels.SKILLS_BASE_URL + "/"));

        list.addRow(buildPortalRow(
                M3eShapes.ShapeType.COOKIE_4,
                self.scheme.secondaryContainer,
                self.scheme.onSecondaryContainer,
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("skills_moodle_academic"),
                TdtuM3eStrings.get("skills_academic_sub")
        ), v -> self.textHelpers.openPortal(TdtuM3eStrings.get("skills_moodle_academic"), M3eSkillsRenderer.MOODLE_ACADEMIC_URL));

        wrap.addView(list, M3eComponents.matchWrap());
        return wrap;
    }

    private View buildPortalRow(
            M3eShapes.ShapeType shape,
            int badgeBg,
            int badgeFg,
            M3eIcons.Icon icon,
            String title,
            String subtitle
    ) {
        LinearLayout row = M3eComponents.hRow(self.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(self.activity, 64));
        row.setPadding(
                M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 12),
                M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 12));

        FrameLayout medallion = new FrameLayout(self.activity);
        int mSz = M3eComponents.dp(self.activity, 44);
        M3eShapes.ExpressiveShapeView shapeView = new M3eShapes.ExpressiveShapeView(self.activity, shape, badgeBg);
        shapeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medallion.addView(shapeView, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.MATCH));
        ImageView iconIv = new ImageView(self.activity);
        iconIv.setImageDrawable(M3eIcons.get(self.activity, icon, 20f, badgeFg));
        iconIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medallion.addView(iconIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 20), M3eComponents.dp(self.activity, 20), Gravity.CENTER));
        row.addView(medallion, M3eComponents.marginLp(
                mSz, mSz, 0, 0, M3eComponents.dp(self.activity, 14), 0));

        LinearLayout textCol = M3eComponents.col(self.activity);
        TextView titleTv = M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        titleTv.setTypeface(M3eTypography.typeface(800));
        textCol.addView(titleTv, M3eComponents.matchWrap());
        if (!isBlank(subtitle)) {
            TextView subTv = M3eTypography.text(self.activity, subtitle, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            subTv.setMaxLines(2);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(subTv, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 2), 0, 0));
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

        FrameLayout arrowWrap = new FrameLayout(self.activity);
        int aSz = M3eComponents.dp(self.activity, 32);
        arrowWrap.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.surfaceContainerHighest, 16f));
        ImageView arrowIv = new ImageView(self.activity);
        arrowIv.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 16f, self.scheme.onSurfaceVariant));
        arrowIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        arrowWrap.addView(arrowIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 16), Gravity.CENTER));
        row.addView(arrowWrap, M3eComponents.marginLp(
                aSz, aSz, M3eComponents.dp(self.activity, 10), 0, 0, 0));
        return row;
    }
}
