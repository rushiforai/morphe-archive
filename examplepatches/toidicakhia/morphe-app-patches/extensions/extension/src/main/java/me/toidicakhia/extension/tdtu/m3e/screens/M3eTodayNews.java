package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Important notices stack and editorial news carousel. */
final class M3eTodayNews {
    private final M3eTodayScreen self;

    M3eTodayNews(M3eTodayScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Segmented Important Notices Stack (top 4)
    // -------------------------------------------------------------------------

    View buildNoticesStackSection() {
        LinearLayout section = M3eComponents.col(self.ctx);

        LinearLayout header = M3eComponents.hRow(self.ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("notices_tab_important"), M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        header.addView(title, M3eComponents.marginLp(0, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 4), 0, 0, 0));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;

        TextView seeAll = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("view_all"), M3eTypography.Role.LABEL_LARGE, self.scheme.primary);
        seeAll.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setPadding(M3eComponents.dp(self.ctx, 10), 0, M3eComponents.dp(self.ctx, 6), 0);
        seeAll.setClickable(true);
        seeAll.setFocusable(true);
        seeAll.setOnClickListener(v -> {
            if (self.host != null) {
                self.host.openNoticesTab(0);
            }
        });
        header.addView(seeAll, M3eComponents.wrapWrap());
        section.addView(header, M3eComponents.matchWrap());

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);

        if (self.loadingNotices && self.importantNotices.isEmpty()) {
            LinearLayout loadRow = M3eComponents.hRow(self.ctx);
            loadRow.setPadding(M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 18));
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(self.ctx);
            loader.applyScheme(self.scheme);
            loadRow.addView(loader, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 28), M3eComponents.dp(self.ctx, 28)));
            TextView tv = M3eTypography.text(self.ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            loadRow.addView(tv, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 12), 0, 0, 0));
            list.addRow(loadRow, null);
        } else if (self.noticesError != null && self.importantNotices.isEmpty()) {
            LinearLayout errRow = M3eComponents.hRow(self.ctx);
            errRow.setGravity(Gravity.CENTER_VERTICAL);
            errRow.setPadding(M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14));
            TextView tv = M3eTypography.text(
                    self.ctx, self.noticesError, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            errRow.addView(tv, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));
            TextView retryBtn = self.uiBuilders.buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                    v -> self.loader.loadData(true));
            errRow.addView(retryBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 10), 0, 0, 0));
            list.addRow(errRow, null);
        } else if (self.importantNotices.isEmpty()) {
            LinearLayout emptyRow = M3eComponents.hRow(self.ctx);
            emptyRow.setPadding(M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18));
            TextView tv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("notices_empty_important"),
                    M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            emptyRow.addView(tv);
            list.addRow(emptyRow, null);
        } else {
            int count = Math.min(4, self.importantNotices.size());
            for (int i = 0; i < count; i++) {
                TdtuM3eModels.NoticeItem n = self.importantNotices.get(i);
                LinearLayout row = M3eComponents.hRow(self.ctx);
                row.setPadding(
                        M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 14),
                        M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14)
                );
                row.setMinimumHeight(M3eComponents.dp(self.ctx, 64));

                LinearLayout col = M3eComponents.col(self.ctx);
                TextView nt = M3eTypography.text(self.ctx, n.title, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
                nt.setMaxLines(2);
                nt.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(nt);

                LinearLayout meta = M3eComponents.hRow(self.ctx);
                if (!n.dateStr.isEmpty()) {
                    TextView dTv = M3eTypography.tabularText(
                            self.ctx, n.dateStr, M3eTypography.Role.LABEL_SMALL, self.scheme.primary);
                    meta.addView(dTv, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, 0, 0, M3eComponents.dp(self.ctx, 8), 0));
                }
                if (!n.department.isEmpty()) {
                    TextView depTv = M3eTypography.text(
                            self.ctx, n.department, M3eTypography.Role.LABEL_SMALL, self.scheme.onSurfaceVariant);
                    depTv.setSingleLine(true);
                    depTv.setEllipsize(TextUtils.TruncateAt.END);
                    meta.addView(depTv);
                }
                col.addView(meta, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 5), 0, 0));

                row.addView(col, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));

                ImageView chev = new ImageView(self.ctx);
                chev.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHEVRON_RIGHT, 18f, self.scheme.onSurfaceVariant));
                row.addView(chev, M3eComponents.marginLp(
                        M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 10), 0, 0, 0));

                list.addRow(row, v -> {
                    if (self.host != null) {
                        self.host.openNoticeItem(n);
                    }
                });
            }
        }

        section.addView(list, M3eComponents.matchWrap());
        return section;
    }

    // -------------------------------------------------------------------------
    // Editorial News Carousel (public TDTU news, gated by m3eShowNews)
    // -------------------------------------------------------------------------

    View buildNewsCarouselSection() {
        LinearLayout section = M3eComponents.col(self.ctx);

        LinearLayout header = M3eComponents.hRow(self.ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("news_title"), M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        header.addView(title, M3eComponents.marginLp(0, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 4), 0, 0, 0));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;

        TextView seeAll = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("view_all"), M3eTypography.Role.LABEL_LARGE, self.scheme.primary);
        seeAll.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setPadding(M3eComponents.dp(self.ctx, 10), 0, M3eComponents.dp(self.ctx, 6), 0);
        seeAll.setClickable(true);
        seeAll.setFocusable(true);
        M3eMotion.attachSpringPress(seeAll, 0.94f);
        seeAll.setOnClickListener(v -> {
            if (self.host != null) {
                self.host.openNoticesTab(3);
            }
        });
        header.addView(seeAll, M3eComponents.wrapWrap());
        section.addView(header, M3eComponents.matchWrap());

        int strokeColor = M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90);

        if (self.loadingNews && self.newsItems.isEmpty()) {
            LinearLayout loadCard = M3eComponents.hRow(self.ctx);
            loadCard.setGravity(Gravity.CENTER_VERTICAL);
            loadCard.setPadding(
                    M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 18),
                    M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 18));
            loadCard.setBackground(M3eShapes.roundedRectWithStroke(
                    self.ctx, self.scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(self.ctx);
            loader.applyScheme(self.scheme);
            loadCard.addView(loader, new LinearLayout.LayoutParams(
                    M3eComponents.dp(self.ctx, 28), M3eComponents.dp(self.ctx, 28)));
            TextView tv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            loadCard.addView(tv, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 12), 0, 0, 0));
            section.addView(loadCard, M3eComponents.matchWrap());
            return section;
        }

        if (self.newsError != null && self.newsItems.isEmpty()) {
            LinearLayout errCard = M3eComponents.hRow(self.ctx);
            errCard.setGravity(Gravity.CENTER_VERTICAL);
            errCard.setPadding(
                    M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 14),
                    M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14));
            errCard.setBackground(M3eShapes.roundedRectWithStroke(
                    self.ctx, self.scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            TextView tv = M3eTypography.text(
                    self.ctx, self.newsError, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            errCard.addView(tv, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));
            TextView retryBtn = self.uiBuilders.buildInlinePillButton(
                    TdtuM3eStrings.get("retry"),
                    self.scheme.primaryContainer,
                    self.scheme.onPrimaryContainer,
                    v -> {
                        self.loader.loadNews(true);
                        self.render();
                    });
            errCard.addView(retryBtn, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 10), 0, 0, 0));
            section.addView(errCard, M3eComponents.matchWrap());
            return section;
        }

        if (self.newsItems.isEmpty()) {
            LinearLayout emptyCard = M3eComponents.hRow(self.ctx);
            emptyCard.setPadding(
                    M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18),
                    M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18));
            emptyCard.setBackground(M3eShapes.roundedRectWithStroke(
                    self.ctx, self.scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            TextView tv = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("news_empty"),
                    M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            emptyCard.addView(tv);
            section.addView(emptyCard, M3eComponents.matchWrap());
            return section;
        }

        HorizontalScrollView hsv = new HorizontalScrollView(self.ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);

        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(
                M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 2),
                M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 4));

        int cardW = M3eComponents.dp(self.ctx, 236);
        int imgH = M3eComponents.dp(self.ctx, 128);
        int bodyPad = M3eComponents.dp(self.ctx, 12);
        int cardGap = M3eComponents.dp(self.ctx, 12);
        int rippleColor = M3eColorScheme.withAlpha(self.scheme.onSurface, 28);
        M3eImageLoader imageLoader = M3eImageLoader.getInstance(self.ctx);

        for (int i = 0; i < self.newsItems.size(); i++) {
            final TdtuM3eModels.NewsItem item = self.newsItems.get(i);
            if (item == null) {
                continue;
            }
            LinearLayout card = M3eComponents.col(self.ctx);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(M3eShapes.roundedRectWithStroke(
                    self.ctx, self.scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            card.setForeground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor),
                    null,
                    M3eShapes.roundedRect(self.ctx, Color.WHITE, 22f)
            ));
            M3eShapes.clipToRoundedRect(card, 22f);

            ImageView cover = new ImageView(self.ctx);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cover.setBackgroundColor(self.scheme.surfaceContainerHighest);
            card.addView(cover, new LinearLayout.LayoutParams(M3eTodayScreen.MATCH, imgH));
            imageLoader.loadInto(cover, item.imageUrl, cardW, imgH, self.scheme.surfaceContainerHighest);

            LinearLayout body = M3eComponents.col(self.ctx);
            body.setPadding(bodyPad, bodyPad, bodyPad, bodyPad);
            body.setMinimumHeight(M3eComponents.dp(self.ctx, 74));

            if (!TextUtils.isEmpty(item.dateStr)) {
                TextView dateTv = M3eTypography.tabularText(
                        self.ctx, item.dateStr, M3eTypography.Role.LABEL_SMALL, self.scheme.primary);
                dateTv.setSingleLine(true);
                dateTv.setEllipsize(TextUtils.TruncateAt.END);
                body.addView(dateTv, M3eComponents.marginLp(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 4)));
            }

            TextView headlineTv = M3eTypography.text(
                    self.ctx, item.title, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            headlineTv.setMaxLines(2);
            headlineTv.setEllipsize(TextUtils.TruncateAt.END);
            body.addView(headlineTv, M3eComponents.matchWrap());

            card.addView(body, M3eComponents.matchWrap());

            String desc = !TextUtils.isEmpty(item.dateStr)
                    ? (item.title + ", " + item.dateStr)
                    : item.title;
            card.setContentDescription(desc);

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> {
                if (self.host != null) {
                    self.host.openNewsItem(item);
                }
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cardW, M3eTodayScreen.WRAP);
            if (i < self.newsItems.size() - 1) {
                lp.rightMargin = cardGap;
            }
            row.addView(card, lp);
        }

        hsv.addView(row, new ViewGroup.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP));
        section.addView(hsv, M3eComponents.matchWrap());
        return section;
    }
}
