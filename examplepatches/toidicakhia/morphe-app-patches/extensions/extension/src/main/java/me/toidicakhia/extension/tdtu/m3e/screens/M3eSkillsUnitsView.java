package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAnnouncement;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsUnit;

/** Units list, unit viewer and news detail views. */
final class M3eSkillsUnitsView {
    private final M3eSkillsRenderer self;

    M3eSkillsUnitsView(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // VIEW_UNITS & VIEW_UNIT_VIEWER
    // -------------------------------------------------------------------------

    void buildUnitsContent(LinearLayout root, boolean stagger) {
        if (self.selectedLesson == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        List<View> animateItems = new ArrayList<>();

        // Lesson header card
        LinearLayout header = M3eComponents.col(self.activity);
        int hp = M3eComponents.dp(self.activity, 16);
        header.setPadding(hp, hp, hp, hp);
        header.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.primaryContainer, 28f));

        TextView lt = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(self.selectedLesson.lessonName),
                M3eTypography.Role.TITLE_LARGE, self.scheme.onPrimaryContainer);
        lt.setTypeface(M3eTypography.typeface(800));
        header.addView(lt, M3eComponents.matchWrap());

        String dateRange = M3eSkillsText.joinNonEmpty(
                M3eSkillsRenderer.EN_DASH,
                M3eSkillsText.formatSkillsDate(self.selectedLesson.startDate),
                M3eSkillsText.formatSkillsDate(self.selectedLesson.endDate));
        if (!isBlank(dateRange)) {
            header.addView(self.uiBuilders.buildWrappingPill(
                    M3eIcons.Icon.CLOCK, dateRange,
                    M3eColorScheme.withAlpha(self.scheme.primary, 36), self.scheme.onPrimaryContainer, true
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
        }
        if (!isBlank(self.selectedLesson.descriptionHtml)) {
            TextView desc = self.uiBuilders.buildSafeHtmlTextView(
                    self.selectedLesson.descriptionHtml,
                    M3eTypography.Role.BODY_MEDIUM,
                    self.scheme.onPrimaryContainer,
                    self.scheme.primaryContainer);
            desc.setTextColor(M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 225));
            header.addView(desc, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, 0));
        }
        root.addView(header, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 14)));
        animateItems.add(header);

        if (self.unitsFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }

        if (self.unitsLoading && !self.unitsLoaded) {
            root.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.unitsError) && self.units.isEmpty()) {
            root.addView(M3eScreenKit.buildErrorCard(
                    self.activity, self.scheme, self.unitsError, v -> self.loaders.loadUnits(self.selectedLesson.id, true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (self.units.isEmpty()) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
        } else {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
            for (int i = 0; i < self.units.size(); i++) {
                final SkillsUnit unit = self.units.get(i);
                LinearLayout row = M3eComponents.hRow(self.activity);
                int padH = M3eComponents.dp(self.activity, 14);
                int padV = M3eComponents.dp(self.activity, 13);
                row.setPadding(padH, padV, padH, padV);

                M3eShapes.ExpressiveShapeView num = new M3eShapes.ExpressiveShapeView(
                        self.activity, M3eShapes.ShapeType.SQUIRCLE,
                        self.textHelpers.classifyStatusTone(unit.studyStatus) > 0 ? self.textHelpers.positiveBg() : self.scheme.secondaryContainer);
                num.setLabel(String.valueOf(i + 1),
                        self.textHelpers.classifyStatusTone(unit.studyStatus) > 0 ? self.textHelpers.positiveFg() : self.scheme.onSecondaryContainer, 13f);
                row.addView(num, M3eComponents.marginLp(
                        M3eComponents.dp(self.activity, 38), M3eComponents.dp(self.activity, 38),
                        0, 0, M3eComponents.dp(self.activity, 12), 0));

                LinearLayout col = M3eComponents.col(self.activity);
                TextView title = M3eTypography.text(
                        self.activity, M3eSkillsText.safeStr(unit.unitName), M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
                title.setMaxLines(2);
                col.addView(title, M3eComponents.matchWrap());

                LinearLayout pills = M3eComponents.hRow(self.activity);
                if (!M3eSkillsText.isRawBooleanOrNullStatus(unit.studyStatus)) {
                    pills.addView(self.uiBuilders.buildStatusPill(unit.studyStatus));
                }
                if (!isBlank(unit.fileType)) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(self.activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            self.activity, M3eIcons.Icon.DOCUMENT, unit.fileType.toUpperCase(Locale.ROOT),
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false));
                }
                if (!isBlank(unit.linkVideo)) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(self.activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            self.activity, M3eIcons.Icon.ARROW_UP_RIGHT, "Video",
                            self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer, false));
                }
                if (unit.timeOut > 0) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(self.activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            self.activity, M3eIcons.Icon.CLOCK, unit.timeOut + "s",
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
                }
                if (pills.getChildCount() > 0) {
                    col.addView(pills, M3eComponents.marginLp(
                            M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
                }
                row.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

                ImageView chev = new ImageView(self.activity);
                chev.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, self.scheme.onSurfaceVariant));
                chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(chev, M3eComponents.marginLp(
                        M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                        M3eComponents.dp(self.activity, 8), 0, 0, 0));

                list.addRow(row, v -> {
                    self.selectedUnit = unit;
                    self.navigateTo(M3eSkillsRenderer.VIEW_UNIT_VIEWER, self.activeContainer, true);
                });
                animateItems.add(row);
            }
            root.addView(list, M3eComponents.matchWrap());
        }

        if (!self.lessonFiles.isEmpty()) {
            root.addView(self.uiBuilders.buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_ref_docs"), null),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 18), 0, M3eComponents.dp(self.activity, 8)));
            root.addView(self.uiBuilders.buildDocumentList(self.lessonFiles), M3eComponents.matchWrap());
        }

        if (stagger) {
            M3eMotion.staggerEntrance(animateItems, 0L, 32L);
        }
    }

    void buildUnitViewerContent(LinearLayout root) {
        if (self.selectedUnit == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        final SkillsUnit unit = self.selectedUnit;

        TextView title = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(unit.unitName), M3eTypography.Role.HEADLINE_MEDIUM, self.scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        root.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(self.activity);
        if (!M3eSkillsText.isRawBooleanOrNullStatus(unit.studyStatus)) {
            pills.addView(self.uiBuilders.buildStatusPill(unit.studyStatus));
        }
        if (!isBlank(unit.fileType)) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(self.activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.DOCUMENT, unit.fileType.toUpperCase(Locale.ROOT),
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false));
        }
        if (pills.getChildCount() > 0) {
            root.addView(pills, M3eComponents.marginLp(
                    M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        }

        // Slide image (aspect-fit full width)
        String imgUrl = M3eSkillsText.resolveSkillsUrl(unit.imageUrl);
        if (M3eImageLoader.isSafeImageUrl(imgUrl)) {
            FrameLayout imgCard = new FrameLayout(self.activity);
            imgCard.setBackground(M3eShapes.roundedRectWithStroke(
                    self.activity, self.scheme.surfaceContainer, 24f,
                    M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f));
            M3eShapes.clipToRoundedRect(imgCard, 24f);
            ImageView iv = new ImageView(self.activity);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setMinimumHeight(M3eComponents.dp(self.activity, 180));
            M3eImageLoader.getInstance(self.activity).loadInto(
                    iv, imgUrl, 1080, 1080, self.scheme.surfaceContainer);
            imgCard.addView(iv, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP));
            imgCard.setClickable(true);
            imgCard.setOnClickListener(v -> M3eScreenKit.openHttpUrl(self.activity, imgUrl));
            root.addView(imgCard, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));
        }

        if (!isBlank(unit.contentHtml)) {
            LinearLayout htmlCard = M3eComponents.col(self.activity);
            int pad = M3eComponents.dp(self.activity, 18);
            htmlCard.setPadding(pad, pad, pad, pad);
            htmlCard.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.surfaceContainer, 24f));
            htmlCard.addView(self.uiBuilders.buildSafeHtmlTextView(unit.contentHtml, M3eTypography.Role.BODY_LARGE),
                    M3eComponents.matchWrap());
            root.addView(htmlCard, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));
        }

        // Action buttons (video / file / external link / survey)
        LinearLayout actions = M3eComponents.col(self.activity);
        final String videoUrl = M3eSkillsText.resolveSkillsUrl(unit.linkVideo);
        if (M3eScreenKit.isSafeHttpUrl(videoUrl)) {
            actions.addView(M3eScreenKit.createPillButton(
                    self.activity,
                    TdtuM3eStrings.get("skills_watch_video"),
                    self.scheme.primary,
                    self.scheme.onPrimary,
                    v -> M3eScreenKit.openHttpUrl(self.activity, videoUrl)
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        final String fileUrl = M3eSkillsText.resolveSkillsUrl(unit.fileUrl);
        if (M3eScreenKit.isSafeHttpUrl(fileUrl)) {
            String fLabel = !isBlank(unit.fileName)
                    ? TdtuM3eStrings.get("skills_open_file") + " (" + unit.fileName + ")"
                    : TdtuM3eStrings.get("skills_open_file");
            actions.addView(M3eScreenKit.createPillButton(
                    self.activity, fLabel, self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                    v -> self.textHelpers.openDocumentUrl(fileUrl)
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        final String extUrl = M3eSkillsText.resolveSkillsUrl(unit.externalLink);
        if (M3eScreenKit.isSafeHttpUrl(extUrl)) {
            actions.addView(M3eScreenKit.createPillButton(
                    self.activity, TdtuM3eStrings.get("skills_open_web"),
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> self.textHelpers.openPortal(TdtuM3eStrings.get("skills_title"), extUrl)
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        } else if (unit.surveyId > 0) {
            actions.addView(M3eScreenKit.createPillButton(
                    self.activity, TdtuM3eStrings.get("skills_open_web"),
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> self.textHelpers.openPortal(unit.unitName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
            ), M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
        }
        if (actions.getChildCount() > 0) {
            root.addView(actions, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 16), 0, 0));
        }
    }

    // -------------------------------------------------------------------------
    // VIEW_NEWS_DETAIL — Sanitized Reader
    // -------------------------------------------------------------------------

    void buildNewsDetailContent(LinearLayout root) {
        if (self.selectedNews == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    self.activity, self.scheme, TdtuM3eStrings.get("skills_announcements_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        final SkillsAnnouncement item = self.selectedNews;

        LinearLayout card = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 20);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, self.scheme.surfaceContainer, 28f,
                M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f));

        TextView title = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(item.title), M3eTypography.Role.HEADLINE_MEDIUM, self.scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        card.addView(title, M3eComponents.matchWrap());

        LinearLayout meta = M3eComponents.hRow(self.activity);
        String newsDate = M3eSkillsText.formatSkillsDate(item.postDateStr);
        if (!isBlank(newsDate)) {
            meta.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.CLOCK, newsDate,
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
        }
        String termTag = !isBlank(item.term) ? item.term : M3eSkillsText.joinNonEmpty(" ", item.semester, item.academicYear);
        if (!isBlank(termTag)) {
            if (meta.getChildCount() > 0) {
                meta.addView(M3eComponents.hSpacer(self.activity, 6));
            }
            meta.addView(M3eScreenKit.buildSmallPill(
                    self.activity, null, termTag,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false));
        }
        if (meta.getChildCount() > 0) {
            card.addView(meta, M3eComponents.marginLp(
                    M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        }

        if (!isBlank(item.contentHtml)) {
            View divider = new View(self.activity);
            divider.setBackgroundColor(M3eColorScheme.withAlpha(self.scheme.outlineVariant, 120));
            card.addView(divider, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, Math.max(1, M3eComponents.dp(self.activity, 1)),
                    0, M3eComponents.dp(self.activity, 14), 0, M3eComponents.dp(self.activity, 14)));
            card.addView(self.uiBuilders.buildSafeHtmlTextView(item.contentHtml, M3eTypography.Role.BODY_LARGE),
                    M3eComponents.matchWrap());
        }

        card.addView(M3eScreenKit.createPillButton(
                self.activity, TdtuM3eStrings.get("skills_open_web"),
                self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                v -> self.textHelpers.openPortal(item.title, TdtuSkillsModels.SKILLS_BASE_URL + "/")
        ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 18), 0, 0));

        root.addView(card, M3eComponents.matchWrap());
    }
}
