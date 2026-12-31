package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.annotation.TargetApi;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Notice and photo-news list rendering and the in-place article reader overlay. */
final class M3eNoticesList {
    private final M3eNoticesScreen self;

    M3eNoticesList(M3eNoticesScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // List Rendering (Notices + Editorial Photo News)
    // -------------------------------------------------------------------------

    void renderList() {
        if (self.bodyCol == null) {
            return;
        }
        boolean filterChanged = (self.lastRenderedFilter != self.activeFilter);
        final int savedY = (!filterChanged && self.listScroll != null) ? self.listScroll.getScrollY() : 0;
        self.lastRenderedFilter = self.activeFilter;
        if (filterChanged && self.listScroll != null) {
            self.listScroll.scrollTo(0, 0);
        }
        self.loader.syncRefreshBar();
        self.bodyCol.removeAllViews();

        if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
            renderNewsList(savedY);
            return;
        }

        if (!TdtuM3eSession.isLoggedIn()) {
            self.bodyCol.addView(self.uiHelpers.buildGuestCard(), M3eComponents.matchWrap());
            return;
        }

        if (self.loading[self.activeFilter] && isCurrentListEmpty()) {
            self.bodyCol.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }

        if (self.errors[self.activeFilter] != null && isCurrentListEmpty()) {
            self.bodyCol.addView(self.uiHelpers.buildErrorCard(self.errors[self.activeFilter], v -> self.loader.loadFilter(self.activeFilter, true)),
                    M3eComponents.matchWrap());
            return;
        }

        String q = TdtuTodayScheduleEngine.normalizeVietnamese(self.searchQuery);
        List<TdtuM3eModels.NoticeItem> source = getCurrentNoticeSource();
        List<TdtuM3eModels.NoticeItem> filtered = new ArrayList<>();
        for (TdtuM3eModels.NoticeItem n : source) {
            if (n == null) {
                continue;
            }
            if (q.isEmpty() || M3eNoticesUi.matches(n.title, q) || M3eNoticesUi.matches(n.summary, q) || M3eNoticesUi.matches(n.department, q)) {
                filtered.add(n);
            }
        }
        if (!isBlank(self.staleErrors[self.activeFilter])) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    self.ctx, self.scheme, self.staleErrors[self.activeFilter], v -> self.loader.loadFilter(self.activeFilter, true));
            if (banner != null) {
                self.bodyCol.addView(banner, M3eComponents.marginLp(
                        M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
            }
        }

        if (filtered.isEmpty()) {
            if (!q.isEmpty()) {
                self.bodyCol.addView(self.uiHelpers.buildSearchEmptyCard(), M3eComponents.matchWrap());
            } else {
                String emptyKey;
                if (self.activeFilter == M3eNoticesScreen.FILTER_IMPORTANT) {
                    emptyKey = "notices_empty_important";
                } else if (self.activeFilter == M3eNoticesScreen.FILTER_PERSONAL) {
                    emptyKey = "notices_empty_inbox";
                } else {
                    emptyKey = "notices_empty_all";
                }
                self.bodyCol.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get(emptyKey)), M3eComponents.matchWrap());
            }
            return;
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
        for (final TdtuM3eModels.NoticeItem item : filtered) {
            list.addRow(buildNoticeRow(item), v -> self.openNotice(item));
        }
        self.bodyCol.addView(list, M3eComponents.matchWrap());

        if (self.activeFilter == M3eNoticesScreen.FILTER_ALL
                && self.allHasMore
                && q.isEmpty()
                && self.selectedTopicId != M3eNoticesScreen.TOPIC_LATEST_ID) {
            self.bodyCol.addView(
                    buildLoadMoreButton(
                            TdtuM3eStrings.get("notices_load_more"),
                            self.allLoadingMore,
                            v -> self.loader.loadMoreAllNotices()
                    ),
                    M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0)
            );
        }

        restoreScrollY(savedY);
    }

    private void renderNewsList(int savedY) {
        if (!self.isNewsEnabled()) {
            return;
        }
        if (self.loading[M3eNoticesScreen.FILTER_NEWS] && self.newsList.isEmpty()) {
            self.bodyCol.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (self.errors[M3eNoticesScreen.FILTER_NEWS] != null && self.newsList.isEmpty()) {
            self.bodyCol.addView(self.uiHelpers.buildErrorCard(self.errors[M3eNoticesScreen.FILTER_NEWS], v -> self.loader.loadFilter(M3eNoticesScreen.FILTER_NEWS, true)),
                    M3eComponents.matchWrap());
            return;
        }

        String q = TdtuTodayScheduleEngine.normalizeVietnamese(self.searchQuery);
        List<TdtuM3eModels.NewsItem> filtered = new ArrayList<>();
        for (TdtuM3eModels.NewsItem item : self.newsList) {
            if (item == null) {
                continue;
            }
            if (q.isEmpty() || M3eNoticesUi.matches(item.title, q) || M3eNoticesUi.matches(item.summary, q) || M3eNoticesUi.matches(item.dateStr, q)) {
                filtered.add(item);
            }
        }
        if (!isBlank(self.staleErrors[self.activeFilter])) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    self.ctx, self.scheme, self.staleErrors[self.activeFilter], v -> self.loader.loadFilter(self.activeFilter, true));
            if (banner != null) {
                self.bodyCol.addView(banner, M3eComponents.marginLp(
                        M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
            }
        }

        if (filtered.isEmpty()) {
            if (!q.isEmpty()) {
                self.bodyCol.addView(self.uiHelpers.buildSearchEmptyCard(), M3eComponents.matchWrap());
            } else {
                self.bodyCol.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("news_empty")), M3eComponents.matchWrap());
            }
            return;
        }

        int startIdx = 0;
        if (q.isEmpty()) {
            TdtuM3eModels.NewsItem hero = filtered.get(0);
            self.bodyCol.addView(buildNewsHeroCard(hero),
                    M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 12)));
            startIdx = 1;
            if (filtered.size() > 1) {
                LinearLayout sectionRow = M3eComponents.hRow(self.ctx);
                sectionRow.setGravity(Gravity.CENTER_VERTICAL);
                ImageView newsIc = new ImageView(self.ctx);
                newsIc.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                newsIc.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.NEWS, 16f, self.scheme.tertiary));
                sectionRow.addView(newsIc, M3eComponents.marginLp(
                        M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 16), 0, 0, M3eComponents.dp(self.ctx, 8), 0));
                TextView sectionTv = M3eTypography.text(
                        self.ctx, TdtuM3eStrings.get("news_more_stories"), M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
                sectionRow.addView(sectionTv, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));
                sectionRow.addView(self.uiHelpers.buildSmallPill(
                        String.valueOf(filtered.size() - 1),
                        self.scheme.tertiaryContainer,
                        self.scheme.onTertiaryContainer,
                        true
                ));
                self.bodyCol.addView(sectionRow, M3eComponents.marginLp(
                        M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 14), 0, M3eComponents.dp(self.ctx, 8)));
            }
        }

        for (int i = startIdx; i < filtered.size(); i++) {
            TdtuM3eModels.NewsItem item = filtered.get(i);
            self.bodyCol.addView(buildNewsStoryCard(item),
                    M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
        }

        if (self.newsHasMore && q.isEmpty()) {
            self.bodyCol.addView(
                    buildLoadMoreButton(
                            TdtuM3eStrings.get("news_load_more"),
                            self.newsLoadingMore,
                            v -> self.loader.loadMoreNews()
                    ),
                    M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0)
            );
        }

        restoreScrollY(savedY);
    }

    private View buildNewsHeroCard(final TdtuM3eModels.NewsItem item) {
        LinearLayout card = M3eComponents.col(self.ctx);
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 22)),
                M3eShapes.roundedRectWithStroke(
                        self.ctx, self.scheme.surfaceContainerHigh, 32f,
                        M3eColorScheme.withAlpha(self.scheme.tertiary, 120), 1.25f),
                M3eShapes.roundedRect(self.ctx, Color.WHITE, 32f)
        ));
        M3eShapes.clipToRoundedRect(card, 32f);
        M3eMotion.attachSpringPress(card, 0.98f);

        DisplayMetrics dm = self.ctx.getResources().getDisplayMetrics();
        int measuredW = self.bodyCol != null ? self.bodyCol.getWidth() : 0;
        int railPx = M3eComponents.shouldUseNavigationRail(self.ctx)
                ? M3eComponents.dp(self.ctx, M3eNavigationRail.RAIL_WIDTH_DP)
                : 0;
        int availW = measuredW > 0
                ? measuredW
                : (dm.widthPixels - railPx - M3eComponents.dp(self.ctx, 32));
        int cardWidthPx = Math.max(M3eComponents.dp(self.ctx, 240), availW);
        int rawHeroH = Math.round(cardWidthPx * 9f / 16f);
        int heroHeightPx = M3eComponents.isCompactLandscape(self.ctx)
                ? Math.min(rawHeroH, M3eComponents.dp(self.ctx, 220))
                : rawHeroH;

        FrameLayout coverWrap = new FrameLayout(self.ctx);
        ImageView cover = new ImageView(self.ctx);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        coverWrap.addView(cover, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, heroHeightPx));
        M3eImageLoader.getInstance(self.ctx).loadInto(
                cover, item.imageUrl, cardWidthPx, heroHeightPx, self.scheme.surfaceContainerHighest);

        // Top-left floating Featured badge
        View featuredPill = M3eScreenKit.buildSmallPill(
                self.ctx, M3eIcons.Icon.SPARKLE,
                TdtuM3eStrings.get("news_featured_badge"),
                self.scheme.tertiary, self.scheme.onTertiary, false);
        FrameLayout.LayoutParams featLp = new FrameLayout.LayoutParams(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP);
        featLp.gravity = Gravity.TOP | Gravity.START;
        featLp.setMargins(M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14), 0, 0);
        coverWrap.addView(featuredPill, featLp);

        // Bottom 3-stop dark scrim for legible date + Read CTA overlay
        View scrim = new View(self.ctx);
        scrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x00000000, 0x70000000, 0xE6000000}
        ));
        FrameLayout.LayoutParams scrimLp = new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eComponents.dp(self.ctx, 112));
        scrimLp.gravity = Gravity.BOTTOM;
        coverWrap.addView(scrim, scrimLp);

        LinearLayout overlayMeta = M3eComponents.hRow(self.ctx);
        overlayMeta.setGravity(Gravity.CENTER_VERTICAL);
        overlayMeta.setPadding(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 8),
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 12)
        );
        if (!isBlank(item.dateStr)) {
            View datePill = self.uiHelpers.buildSmallPill(
                    item.dateStr,
                    M3eColorScheme.withAlpha(Color.BLACK, 180),
                    Color.WHITE,
                    true);
            overlayMeta.addView(datePill);
        }
        overlayMeta.addView(new View(self.ctx), new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout readPill = M3eComponents.hRow(self.ctx);
        readPill.setGravity(Gravity.CENTER_VERTICAL);
        readPill.setPadding(
                M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 4),
                M3eComponents.dp(self.ctx, 8), M3eComponents.dp(self.ctx, 4)
        );
        readPill.setBackground(M3eShapes.pill(self.scheme.tertiaryContainer));
        TextView readTv = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("news_read_cta"), M3eTypography.Role.LABEL_SMALL, self.scheme.onTertiaryContainer);
        readTv.setSingleLine(true);
        readTv.setTypeface(M3eTypography.typeface(700));
        readPill.addView(readTv);
        ImageView readArrow = new ImageView(self.ctx);
        readArrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        readArrow.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 13f, self.scheme.onTertiaryContainer));
        readPill.addView(readArrow, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 13), M3eComponents.dp(self.ctx, 13), M3eComponents.dp(self.ctx, 4), 0, 0, 0));
        overlayMeta.addView(readPill);

        FrameLayout.LayoutParams metaLp = new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP);
        metaLp.gravity = Gravity.BOTTOM | Gravity.START;
        coverWrap.addView(overlayMeta, metaLp);

        card.addView(coverWrap, new LinearLayout.LayoutParams(M3eNoticesScreen.MATCH, heroHeightPx));

        LinearLayout textCol = M3eComponents.col(self.ctx);
        int pad = M3eComponents.dp(self.ctx, 16);
        textCol.setPadding(pad, M3eComponents.dp(self.ctx, 14), pad, pad);

        TextView headline = M3eTypography.text(self.ctx, item.title, M3eTypography.Role.TITLE_LARGE, self.scheme.onSurface);
        headline.setTypeface(M3eTypography.typeface(800));
        headline.setMaxLines(3);
        headline.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(headline, M3eComponents.matchWrap());

        if (!isBlank(item.summary)) {
            TextView sum = M3eTypography.text(self.ctx, item.summary, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
            sum.setMaxLines(2);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sum, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0));
        }

        card.addView(textCol, M3eComponents.matchWrap());
        card.setContentDescription(buildNewsContentDescription(item, true));
        card.setOnClickListener(v -> self.openNews(item));
        return card;
    }

    private View buildNewsStoryCard(final TdtuM3eModels.NewsItem item) {
        LinearLayout card = M3eComponents.hRow(self.ctx);
        card.setGravity(Gravity.TOP);
        int pad = M3eComponents.dp(self.ctx, 12);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(self.ctx, 108));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 20)),
                M3eShapes.roundedRectWithStroke(
                        self.ctx, self.scheme.surfaceContainer, 24f,
                        M3eColorScheme.withAlpha(self.scheme.outlineVariant, 130), 1f),
                M3eShapes.roundedRect(self.ctx, Color.WHITE, 24f)
        ));
        M3eMotion.attachSpringPress(card, 0.97f);

        int thumbW = M3eComponents.dp(self.ctx, 112);
        int thumbH = M3eComponents.dp(self.ctx, 84);
        FrameLayout thumbWrap = new FrameLayout(self.ctx);
        thumbWrap.setBackground(M3eShapes.roundedRectWithStroke(
                self.ctx, self.scheme.surfaceContainerHighest, 16f,
                M3eColorScheme.withAlpha(self.scheme.outlineVariant, 110), 1f));
        M3eShapes.clipToRoundedRect(thumbWrap, 16f);
        ImageView thumb = new ImageView(self.ctx);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.MATCH));
        card.addView(thumbWrap, M3eComponents.marginLp(thumbW, thumbH, 0, 0, M3eComponents.dp(self.ctx, 12), 0));
        M3eImageLoader.getInstance(self.ctx).loadInto(
                thumb, item.imageUrl, thumbW, thumbH, self.scheme.surfaceContainerHighest);

        LinearLayout textCol = M3eComponents.col(self.ctx);
        TextView title = M3eTypography.text(self.ctx, item.title, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(title, M3eComponents.matchWrap());

        if (!isBlank(item.summary)) {
            TextView sum = M3eTypography.text(self.ctx, item.summary, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            sum.setMaxLines(2);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sum, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 3), 0, 0));
        }

        LinearLayout metaRow = M3eComponents.hRow(self.ctx);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        if (!isBlank(item.dateStr)) {
            View datePill = self.uiHelpers.buildSmallPill(item.dateStr, self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true);
            metaRow.addView(datePill);
        }
        metaRow.addView(new View(self.ctx), new LinearLayout.LayoutParams(0, 1, 1f));
        ImageView arrowIv = new ImageView(self.ctx);
        arrowIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        arrowIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 15f, self.scheme.tertiary));
        metaRow.addView(arrowIv, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 15), M3eComponents.dp(self.ctx, 15)));
        textCol.addView(metaRow, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0));

        card.addView(textCol, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));
        card.setContentDescription(buildNewsContentDescription(item, false));
        card.setOnClickListener(v -> self.openNews(item));
        return card;
    }

    private String buildNewsContentDescription(TdtuM3eModels.NewsItem item, boolean featured) {
        StringBuilder sb = new StringBuilder();
        if (featured) {
            sb.append(TdtuM3eStrings.get("news_featured_badge"));
        }
        if (!isBlank(item.title)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item.title);
        }
        if (!isBlank(item.dateStr)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item.dateStr);
        }
        return sb.toString();
    }

    private View buildLoadMoreButton(String label, boolean isLoading, View.OnClickListener onClick) {
        LinearLayout btn = M3eComponents.hRow(self.ctx);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        btn.setPadding(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 10),
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 10)
        );
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(M3eComponents.dpF(self.ctx, 99f));
        bg.setColor(self.scheme.surfaceContainerHigh);
        bg.setStroke(Math.max(1, M3eComponents.dp(self.ctx, 1)), self.scheme.outlineVariant);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.primary, 28)),
                bg,
                M3eShapes.pill(Color.WHITE)
        ));
        btn.setClickable(!isLoading);
        btn.setFocusable(true);
        btn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });

        if (isLoading) {
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(self.ctx);
            loader.applyScheme(self.scheme);
            int sz = M3eComponents.dp(self.ctx, 22);
            btn.addView(loader, M3eComponents.marginLp(sz, sz, 0, 0, M3eComponents.dp(self.ctx, 10), 0));
        }

        TextView tv = M3eTypography.text(
                self.ctx,
                isLoading ? TdtuM3eStrings.get("loading") : label,
                M3eTypography.Role.LABEL_LARGE,
                self.scheme.primary
        );
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        btn.addView(tv);

        if (!isLoading) {
            M3eMotion.attachSpringPress(btn, 0.96f);
            btn.setOnClickListener(onClick);
        }
        return btn;
    }

    private void restoreScrollY(final int savedY) {
        if (savedY > 0 && self.listScroll != null) {
            self.listScroll.post(() -> {
                if (self.listScroll != null) {
                    self.listScroll.scrollTo(0, savedY);
                }
            });
        }
    }

    private View buildNoticeRow(TdtuM3eModels.NoticeItem n) {
        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.TOP);
        row.setMinimumHeight(M3eComponents.dp(self.ctx, 68));
        row.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 12),
                M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 12)
        );

        View dot = new View(self.ctx);
        int sz = M3eComponents.dp(self.ctx, 7);
        dot.setBackground(M3eShapes.pill(self.scheme.primary));
        dot.setVisibility(n.isUnread ? View.VISIBLE : View.INVISIBLE);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(dot, M3eComponents.marginLp(
                sz, sz, 0, M3eComponents.dp(self.ctx, 7), M3eComponents.dp(self.ctx, 11), 0));

        LinearLayout col = M3eComponents.col(self.ctx);
        TextView title = M3eTypography.text(self.ctx, n.title, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
        if (n.isUnread) {
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
        }
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(title);

        if (!isBlank(n.summary)) {
            TextView sum = M3eTypography.text(self.ctx, n.summary, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            sum.setMaxLines(1);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(sum, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 4), 0, 0));
        }

        if (n.isImportant || !isBlank(n.department) || !isBlank(n.dateStr)) {
            col.addView(buildNoticeMetadata(n), M3eComponents.marginLp(
                    M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
        }

        row.addView(col, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));

        StringBuilder cd = new StringBuilder();
        if (n.isUnread) {
            cd.append(TdtuM3eStrings.get("unread_label"));
        }
        if (!isBlank(n.title)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.title);
        }
        if (n.isImportant) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(TdtuM3eStrings.get("notices_badge_important"));
        }
        if (!isBlank(n.department)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.department);
        }
        if (!isBlank(n.dateStr)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.dateStr);
        }
        if (cd.length() > 0) {
            row.setContentDescription(cd.toString());
        }

        return row;
    }

    private View buildNoticeMetadata(TdtuM3eModels.NoticeItem n) {
        View important = n.isImportant ? self.uiHelpers.buildSmallPill(TdtuM3eStrings.get("notices_badge_important"),
                self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer, false) : null;
        View sender = !isBlank(n.department) ? self.uiHelpers.buildSmallPill(n.department,
                self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false) : null;
        TextView date = !isBlank(n.dateStr) ? M3eTypography.tabularText(self.ctx, n.dateStr,
                M3eTypography.Role.LABEL_SMALL, self.scheme.onSurfaceVariant) : null;
        if (date != null) date.setGravity(Gravity.END);

        // Only the uncolored slot expands to fill spare width; the pill wraps its text.
        FrameLayout slot = new FrameLayout(self.ctx);
        if (sender != null) {
            slot.addView(sender, new FrameLayout.LayoutParams(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP, Gravity.START | Gravity.CENTER_VERTICAL));
        }
        int gap = M3eComponents.dp(self.ctx, 6);
        int dateGap = M3eComponents.dp(self.ctx, 12);
        LinearLayout meta = new LinearLayout(self.ctx) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                if (important != null) important.measure(free, free);
                if (sender != null) sender.measure(free, free);
                if (date != null) date.measure(free, free);
                int required = important != null ? important.getMeasuredWidth() + gap : 0;
                if (date != null) required += date.getMeasuredWidth() + dateGap;
                if (sender != null) required += Math.min(sender.getMeasuredWidth(), M3eComponents.dp(self.ctx, 80));
                boolean stack = MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED
                        && required > MeasureSpec.getSize(widthSpec);
                setOrientation(stack ? VERTICAL : HORIZONTAL);
                setGravity(stack ? Gravity.START : Gravity.CENTER_VERTICAL);
                if (important != null) {
                    LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) important.getLayoutParams();
                    p.setMargins(0, 0, stack ? 0 : gap, stack ? gap : 0);
                }
                LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) slot.getLayoutParams();
                p.width = stack ? M3eNoticesScreen.MATCH : date != null ? 0 : M3eNoticesScreen.WRAP;
                p.weight = !stack && date != null ? 1f : 0f;
                p.rightMargin = !stack && date != null && sender != null ? dateGap : 0;
                if (date != null) {
                    LinearLayout.LayoutParams d = (LinearLayout.LayoutParams) date.getLayoutParams();
                    d.gravity = stack ? Gravity.END : Gravity.CENTER_VERTICAL;
                    d.topMargin = stack && (important != null || sender != null) ? gap : 0;
                }
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        if (important != null) meta.addView(important, M3eComponents.wrapWrap());
        meta.addView(slot, M3eComponents.wrapWrap());
        if (date != null) meta.addView(date, M3eComponents.wrapWrap());
        return meta;
    }

    private List<TdtuM3eModels.NoticeItem> getCurrentNoticeSource() {
        if (self.activeFilter == M3eNoticesScreen.FILTER_IMPORTANT) {
            return self.importantList;
        }
        if (self.activeFilter == M3eNoticesScreen.FILTER_PERSONAL) {
            return self.personalList;
        }
        return self.allList;
    }

    boolean isCurrentListEmpty() {
        if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
            return self.newsList.isEmpty();
        }
        return getCurrentNoticeSource().isEmpty();
    }

    // -------------------------------------------------------------------------
    // In-Place Unified M3E Article Reader Overlay
    // -------------------------------------------------------------------------

    void showReaderOverlay() {
        if (self.readerOverlay == null) {
            return;
        }
        self.readerOverlay.animate().cancel();
        self.readerOpen = true;
        if (self.listScroll != null) {
            self.listScroll.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        self.readerOverlay.setVisibility(View.VISIBLE);
        self.readerOverlay.setAlpha(1f);
        if (M3eMotion.areAnimationsEnabled()) {
            float startY = Math.max(M3eComponents.dpF(self.ctx, 80f), self.rootFrame.getHeight() * 0.14f);
            self.readerOverlay.setTranslationY(startY);
            self.readerOverlay.animate()
                    .translationY(0f)
                    .setDuration(280L)
                    .setInterpolator(M3eMotion.defaultSpatial())
                    .withEndAction(() -> {
                        WebView wv = self.activeWebView;
                        if (wv != null) {
                            wv.invalidate();
                        }
                    })
                    .start();
        } else {
            self.readerOverlay.setTranslationY(0f);
            WebView wv = self.activeWebView;
            if (wv != null) {
                wv.invalidate();
            }
        }
    }

    void closeReaderOverlay() {
        if (self.readerOverlay == null) {
            self.readerOpen = false;
            self.readerNotice = null;
            self.readerNews = null;
            return;
        }
        self.readerOverlay.animate().cancel();
        self.readerOpen = false;
        self.readerNotice = null;
        self.readerNews = null;
        self.readerGen++;
        self.readerTopBar = null;
        self.readerAttBar = null;
        if (self.listScroll != null) {
            self.listScroll.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
        if (M3eMotion.areAnimationsEnabled()) {
            self.readerOverlay.animate()
                    .translationY(M3eComponents.dpF(self.ctx, 64f))
                    .alpha(0f)
                    .setDuration(220L)
                    .setInterpolator(M3eMotion.defaultEffects())
                    .withEndAction(() -> {
                        if (!self.readerOpen && self.readerOverlay != null) {
                            destroyActiveWebView();
                            self.readerOverlay.setVisibility(View.GONE);
                            self.readerOverlay.removeAllViews();
                        }
                    })
                    .start();
        } else {
            destroyActiveWebView();
            self.readerOverlay.setVisibility(View.GONE);
            self.readerOverlay.removeAllViews();
        }
    }

    void destroyActiveWebView() {
        WebView wv = self.activeWebView;
        self.activeWebView = null;
        if (wv != null) {
            try {
                ViewParent parent = wv.getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).removeView(wv);
                }
                wv.stopLoading();
                wv.loadUrl("about:blank");
                wv.onPause();
                wv.removeAllViews();
                wv.destroy();
            } catch (Throwable ignored) {
            }
        }
    }

    private void retryActiveReaderItem() {
        if (self.readerNews != null) {
            self.openNews(self.readerNews);
        } else if (self.readerNotice != null) {
            self.openNotice(self.readerNotice);
        }
    }

    void renderReaderContent() {
        if (self.readerOverlay == null) {
            return;
        }
        self.readerTopBar = null;
        self.readerAttBar = null;
        destroyActiveWebView();
        self.readerOverlay.removeAllViews();
        self.readerOverlay.setBackgroundColor(self.scheme.surface);

        LinearLayout container = M3eComponents.col(self.ctx);

        // Top Bar
        LinearLayout topBar = M3eComponents.hRow(self.ctx);
        self.readerTopBar = topBar;
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(self.scheme.surfaceContainerLow);
        topBar.setPadding(
                M3eComponents.dp(self.ctx, 8),
                self.topInsetPx + M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 8),
                M3eComponents.dp(self.ctx, 8)
        );

        FrameLayout backBtn = self.uiHelpers.buildIconButton(
                M3eIcons.Icon.BACK,
                TdtuM3eStrings.get("back"),
                v -> {
                    if (self.host != null) self.host.handleBack();
                    else closeReaderOverlay();
                }
        );
        topBar.addView(backBtn, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48)));
        backBtn.post(() -> {
            if (self.readerOpen) {
                backBtn.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
            }
        });

        TextView topTitle = M3eTypography.text(
                self.ctx,
                self.readerNews != null ? TdtuM3eStrings.get("news_title") : TdtuM3eStrings.get("reader_title"),
                M3eTypography.Role.TITLE_MEDIUM,
                self.scheme.onSurface
        );
        topTitle.setSingleLine(true);
        topTitle.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(topTitle, M3eComponents.marginLp(0, M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 12), 0, M3eComponents.dp(self.ctx, 8), 0));
        ((LinearLayout.LayoutParams) topTitle.getLayoutParams()).weight = 1f;

        final String extUrl = self.readerNews != null
                ? self.readerNews.detailUrl()
                : (self.readerNotice != null ? self.readerNotice.detailUrl : "");
        if (!extUrl.isEmpty()) {
            FrameLayout extBtn = self.uiHelpers.buildIconButton(
                    M3eIcons.Icon.EXTERNAL,
                    TdtuM3eStrings.get("cd_open_in_browser"),
                    v -> openExternalUrl(extUrl)
            );
            topBar.addView(extBtn, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48)));
        }

        container.addView(topBar, M3eComponents.matchWrap());

        final String headline;
        final String dateStr;
        final String dept;
        final String fallbackSummary;
        final String heroImageUrl;
        if (self.readerNews != null) {
            headline = self.readerNews.title;
            dateStr = self.readerNews.dateStr;
            dept = TdtuM3eStrings.get("news_title");
            fallbackSummary = self.readerNews.summary;
            heroImageUrl = self.readerNews.imageUrl;
        } else {
            headline = self.readerNotice != null ? self.readerNotice.title : "";
            dateStr = self.readerNotice != null ? self.readerNotice.dateStr : "";
            dept = self.readerNotice != null ? self.readerNotice.department : "";
            fallbackSummary = self.readerNotice != null ? self.readerNotice.summary : "";
            heroImageUrl = "";
        }

        String bodyContent = !isBlank(self.readerHtml) ? self.readerHtml : fallbackSummary;
        int bottomPadDp = Math.max(24, Math.round(self.bottomClearancePx / Math.max(1f, self.ctx.getResources().getDisplayMetrics().density)) + 24);
        boolean hasAttachments = self.readerNotice != null && !self.readerNotice.attachments.isEmpty();

        if (self.readerLoading) {
            LinearLayout loadWrap = M3eComponents.col(self.ctx);
            int pad = M3eComponents.dp(self.ctx, 18);
            loadWrap.setPadding(pad, pad, pad, pad);
            addNativeReaderHeader(loadWrap, headline, dateStr, dept);
            loadWrap.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            container.addView(loadWrap, new LinearLayout.LayoutParams(M3eNoticesScreen.MATCH, 0, 1f));
        } else if (self.readerError != null && isBlank(bodyContent)) {
            ScrollView errScroll = new ScrollView(self.ctx);
            LinearLayout errWrap = M3eComponents.col(self.ctx);
            int pad = M3eComponents.dp(self.ctx, 18);
            errWrap.setPadding(pad, pad, pad, M3eComponents.dp(self.ctx, bottomPadDp));
            addNativeReaderHeader(errWrap, headline, dateStr, dept);
            errWrap.addView(self.uiHelpers.buildErrorCard(self.readerError, v -> retryActiveReaderItem()), M3eComponents.matchWrap());
            errScroll.addView(errWrap, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP));
            container.addView(errScroll, new LinearLayout.LayoutParams(M3eNoticesScreen.MATCH, 0, 1f));
        } else {
            if (self.readerError != null) {
                LinearLayout banner = M3eComponents.hRow(self.ctx);
                banner.setGravity(Gravity.CENTER_VERTICAL);
                banner.setBackgroundColor(self.scheme.errorContainer);
                banner.setPadding(
                        M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 8),
                        M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 8)
                );
                TextView errTv = M3eTypography.text(self.ctx, self.readerError, M3eTypography.Role.BODY_SMALL, self.scheme.onErrorContainer);
                errTv.setMaxLines(2);
                errTv.setEllipsize(TextUtils.TruncateAt.END);
                banner.addView(errTv, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));
                TextView retryTv = M3eTypography.text(self.ctx, TdtuM3eStrings.get("retry"), M3eTypography.Role.LABEL_LARGE, self.scheme.onErrorContainer);
                retryTv.setGravity(Gravity.CENTER);
                retryTv.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
                retryTv.setPadding(M3eComponents.dp(self.ctx, 12), 0, M3eComponents.dp(self.ctx, 12), 0);
                retryTv.setClickable(true);
                retryTv.setFocusable(true);
                retryTv.setOnClickListener(v -> retryActiveReaderItem());
                banner.addView(retryTv, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 8), 0, 0, 0));
                container.addView(banner, M3eComponents.matchWrap());
            }
            String effectiveBody = !isBlank(bodyContent) ? bodyContent : TdtuM3eStrings.get("reader_empty");
            View readerBody = buildFullHeightReaderView(
                    headline, dateStr, dept, heroImageUrl, effectiveBody, hasAttachments ? 20 : bottomPadDp);
            container.addView(readerBody, new LinearLayout.LayoutParams(M3eNoticesScreen.MATCH, 0, 1f));
        }

        // Compact attachment bar pinned above floating nav bar when attachments exist
        if (hasAttachments) {
            LinearLayout attBar = M3eComponents.col(self.ctx);
            self.readerAttBar = attBar;
            attBar.setBackgroundColor(self.scheme.surfaceContainerLow);
            attBar.setPadding(
                    M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 12),
                    M3eComponents.dp(self.ctx, 16), self.bottomClearancePx + M3eComponents.dp(self.ctx, 14)
            );
            TextView attHeader = M3eTypography.text(
                    self.ctx, TdtuM3eStrings.get("notices_attachments"),
                    M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            attBar.addView(attHeader, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 8)));

            for (final TdtuM3eModels.AttachmentItem att : self.readerNotice.attachments) {
                LinearLayout chip = M3eComponents.hRow(self.ctx);
                chip.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
                chip.setPadding(
                        M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 10),
                        M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 10)
                );
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 30)),
                        M3eShapes.roundedRect(self.ctx, self.scheme.secondaryContainer, 18f),
                        M3eShapes.roundedRect(self.ctx, Color.WHITE, 18f)
                ));
                M3eMotion.attachSpringPress(chip, 0.96f);
                ImageView iv = new ImageView(self.ctx);
                iv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.DOCUMENT, 18f, self.scheme.onSecondaryContainer));
                chip.addView(iv, M3eComponents.marginLp(
                        M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18), 0, 0, M3eComponents.dp(self.ctx, 10), 0));
                TextView nameTv = M3eTypography.text(
                        self.ctx, !att.name.isEmpty() ? att.name : TdtuM3eStrings.get("reader_open_attachment"),
                        M3eTypography.Role.LABEL_LARGE, self.scheme.onSecondaryContainer);
                nameTv.setMaxLines(2);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                chip.addView(nameTv, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));
                ImageView ext = new ImageView(self.ctx);
                ext.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 16f, self.scheme.onSecondaryContainer));
                chip.addView(ext, M3eComponents.marginLp(
                        M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 8), 0, 0, 0));
                chip.setOnClickListener(v -> openExternalUrl(att.url));
                attBar.addView(chip, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 6)));
            }
            container.addView(attBar, M3eComponents.matchWrap());
        }

        self.readerOverlay.addView(container, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.MATCH));
    }

    private void addNativeReaderHeader(LinearLayout parent, String headline, String dateStr, String dept) {
        if (!dateStr.isEmpty() || !dept.isEmpty()) {
            float fontScale = self.ctx.getResources().getConfiguration().fontScale;
            boolean stackMeta = fontScale >= 1.2f && !dateStr.isEmpty() && !dept.isEmpty();
            LinearLayout meta = stackMeta ? M3eComponents.col(self.ctx) : M3eComponents.hRow(self.ctx);
            if (!dateStr.isEmpty()) {
                meta.addView(self.uiHelpers.buildSmallPill(dateStr, self.scheme.primaryContainer, self.scheme.onPrimaryContainer, true));
            }
            if (!dept.isEmpty()) {
                View dp = self.uiHelpers.buildSmallPill(dept, self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false);
                meta.addView(dp, M3eComponents.marginLp(
                        M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP,
                        stackMeta ? 0 : M3eComponents.dp(self.ctx, 8),
                        stackMeta ? M3eComponents.dp(self.ctx, 6) : 0,
                        0, 0
                ));
            }
            parent.addView(meta, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 12)));
        }
        TextView headTv = M3eTypography.text(self.ctx, headline, M3eTypography.Role.HEADLINE_MEDIUM, self.scheme.onSurface);
        parent.addView(headTv, M3eComponents.marginLp(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 16)));
    }

    private View buildFullHeightReaderView(
            String headline, String dateStr, String dept, String heroImageUrl, String rawBody, int bottomPadDp
    ) {
        String safeBody = normalizeBodyHtml(rawBody);
        String heroHtml = (!isBlank(heroImageUrl) && M3eImageLoader.isSafeImageUrl(heroImageUrl))
                ? "<img class='hero' decoding='async' src='" + escapeHtml(heroImageUrl) + "' alt=''/>"
                : "";
        try {
            WebView wv = new WebView(self.ctx);
            wv.setBackgroundColor(self.scheme.surface);
            wv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setDomStorageEnabled(false);
            settings.setLoadWithOverviewMode(false);
            settings.setUseWideViewPort(false);
            try {
                float fontScale = Math.max(0.75f, Math.min(2.0f, self.ctx.getResources().getConfiguration().fontScale));
                settings.setTextZoom(Math.round(fontScale * 100f));
            } catch (Throwable ignored) {
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    openExternalUrl(target);
                    return true;
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    openExternalUrl(url);
                    return true;
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    if (view != null) {
                        view.invalidate();
                    }
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    ViewGroup parent = null;
                    int idx = -1;
                    if (view != null) {
                        ViewParent vp = view.getParent();
                        if (vp instanceof ViewGroup) {
                            parent = (ViewGroup) vp;
                            idx = parent.indexOfChild(view);
                            parent.removeView(view);
                        }
                        try {
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (self.activeWebView == view) {
                            self.activeWebView = null;
                        }
                    }
                    self.readerError = TdtuM3eStrings.get("error_generic");
                    self.readerLoading = false;
                    if (parent != null && self.readerOpen) {
                        ScrollView errScroll = new ScrollView(self.ctx);
                        LinearLayout errWrap = M3eComponents.col(self.ctx);
                        int pad = M3eComponents.dp(self.ctx, 18);
                        errWrap.setPadding(pad, pad, pad, M3eComponents.dp(self.ctx, bottomPadDp));
                        addNativeReaderHeader(errWrap, headline, dateStr, dept);
                        errWrap.addView(self.uiHelpers.buildErrorCard(self.readerError, v -> {
                            self.readerError = null;
                            renderReaderContent();
                        }), M3eComponents.matchWrap());
                        errScroll.addView(errWrap, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M3eNoticesScreen.MATCH, 0, 1f);
                        if (idx >= 0 && idx <= parent.getChildCount()) {
                            parent.addView(errScroll, idx, lp);
                        } else {
                            parent.addView(errScroll, lp);
                        }
                    }
                    return true;
                }
            });

            String doc = buildReaderDocumentHtml(
                    headline, dateStr, dept, heroImageUrl, rawBody, self.scheme, bottomPadDp);

            wv.loadDataWithBaseURL("about:blank", doc, "text/html", "UTF-8", null);
            self.activeWebView = wv;
            return wv;
        } catch (Throwable ignored) {
            ScrollView sv = new ScrollView(self.ctx);
            sv.setVerticalScrollBarEnabled(false);
            sv.setClipToPadding(false);
            LinearLayout fallback = new LinearLayout(self.ctx) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int maxW = M3eComponents.dp(self.ctx, 680) + getPaddingLeft() + getPaddingRight();
                    int size = MeasureSpec.getSize(widthMeasureSpec);
                    int mode = MeasureSpec.getMode(widthMeasureSpec);
                    if (size > maxW && mode != MeasureSpec.UNSPECIFIED) {
                        widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                    }
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
            };
            fallback.setOrientation(LinearLayout.VERTICAL);
            int hPad = M3eComponents.dp(self.ctx, 18);
            fallback.setPadding(hPad, M3eComponents.dp(self.ctx, 16), hPad, M3eComponents.dp(self.ctx, bottomPadDp));
            addNativeReaderHeader(fallback, headline, dateStr, dept);
            TextView tv = M3eTypography.text(self.ctx, "", M3eTypography.Role.BODY_LARGE, self.scheme.onSurface);
            Spanned spanned;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                spanned = Html.fromHtml(safeBody, Html.FROM_HTML_MODE_COMPACT);
            } else {
                spanned = Html.fromHtml(safeBody);
            }
            SpannableStringBuilder ssb = new SpannableStringBuilder(spanned);
            URLSpan[] spans = ssb.getSpans(0, ssb.length(), URLSpan.class);
            for (URLSpan span : spans) {
                final String url = span.getURL();
                int start = ssb.getSpanStart(span);
                int end = ssb.getSpanEnd(span);
                int flags = ssb.getSpanFlags(span);
                ssb.removeSpan(span);
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        openExternalUrl(url);
                    }
                }, start, end, flags);
            }
            tv.setText(ssb);
            tv.setMovementMethod(LinkMovementMethod.getInstance());
            tv.setLinkTextColor(self.scheme.primary);
            fallback.addView(tv, M3eComponents.matchWrap());
            sv.addView(fallback, new FrameLayout.LayoutParams(M3eNoticesScreen.MATCH, M3eNoticesScreen.WRAP, Gravity.CENTER_HORIZONTAL));
            return sv;
        }
    }

    public static String buildReaderDocumentHtml(
            String headline,
            String dateStr,
            String dept,
            String heroImageUrl,
            String rawBody,
            M3eColorScheme scheme,
            int bottomPadDp
    ) {
        M3eColorScheme cs = scheme != null
                ? scheme
                : M3eColorScheme.resolve(null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, false);
        String safeBody = normalizeBodyHtml(rawBody);
        String heroHtml = (!isBlank(heroImageUrl) && M3eImageLoader.isSafeImageUrl(heroImageUrl))
                ? "<img class='hero' decoding='async' src='" + escapeHtml(heroImageUrl) + "' alt=''/>"
                : "";
        String bgHex = toCssHex(cs.surface);
        String fgHex = toCssHex(cs.onSurface);
        String mutedHex = toCssHex(cs.onSurfaceVariant);
        String linkHex = toCssHex(cs.primary);
        String borderHex = toCssHex(cs.outlineVariant);
        String pillBg = toCssHex(cs.primaryContainer);
        String pillFg = toCssHex(cs.onPrimaryContainer);
        String deptBg = toCssHex(cs.secondaryContainer);
        String deptFg = toCssHex(cs.onSecondaryContainer);

        StringBuilder metaHtml = new StringBuilder();
        if (!isBlank(dateStr) || !isBlank(dept)) {
            metaHtml.append("<div class='meta'>");
            if (!isBlank(dateStr)) {
                metaHtml.append("<span class='pill p1'>").append(escapeHtml(dateStr)).append("</span>");
            }
            if (!isBlank(dept)) {
                metaHtml.append("<span class='pill p2'>").append(escapeHtml(dept)).append("</span>");
            }
            metaHtml.append("</div>");
        }

        return "<!DOCTYPE html><html><head><meta charset='utf-8'/>"
                + "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; img-src https:; style-src 'unsafe-inline'\"/>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1.0'/>"
                + "<style>"
                + "*{box-sizing:border-box;}"
                + "body{background:" + bgHex + ";color:" + fgHex + ";margin:0;"
                + "padding:16px 18px " + bottomPadDp + "px 18px;"
                + "font-family:sans-serif;font-size:15.5px;line-height:1.62;word-wrap:break-word;}"
                + ".article-wrap{max-width:680px;margin:0 auto;}"
                + ".meta{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:12px;}"
                + ".pill{display:inline-block;padding:4px 10px;border-radius:999px;font-size:12px;font-weight:700;font-variant-numeric:tabular-nums;}"
                + ".p1{background:" + pillBg + ";color:" + pillFg + ";}"
                + ".p2{background:" + deptBg + ";color:" + deptFg + ";}"
                + "h1.headline{font-size:22px;line-height:1.25;font-weight:700;letter-spacing:-0.015em;margin:0 0 16px 0;color:" + fgHex + ";}"
                + "a{color:" + linkHex + ";text-decoration:underline;}"
                + ".content, .content *{color:inherit!important;background-color:transparent!important;background-image:none!important;}"
                + ".content h1{font-size:17px!important;line-height:1.5!important;font-weight:600!important;margin:0 0 10px 0!important;}"
                + ".content h2{font-size:16.5px!important;line-height:1.5!important;font-weight:600!important;margin:0 0 10px 0!important;}"
                + ".content h3,.content h4{font-size:16px!important;line-height:1.5!important;font-weight:600!important;margin:0 0 8px 0!important;}"
                + ".content a, .content a *{color:" + linkHex + "!important;}"
                + ".content font{color:inherit!important;}"
                + "img{max-width:100%!important;height:auto!important;border-radius:14px;margin:10px 0;}"
                + "img.hero{max-height:240px;width:100%!important;aspect-ratio:16/9;object-fit:cover;border-radius:18px;margin:0 0 14px 0;display:block;}"
                + "table{max-width:100%!important;border-collapse:collapse;display:block;overflow-x:auto;margin:10px 0;}"
                + "td,th{border:1px solid " + borderHex + ";padding:6px 8px;color:" + fgHex + ";}"
                + "blockquote{margin:10px 0;padding:8px 12px;color:" + mutedHex + ";border-radius:10px;}"
                + "p{margin:0 0 12px 0;}"
                + ".content div{max-width:100%!important;}"
                + "</style></head><body><div class='article-wrap'>"
                + metaHtml
                + (!isBlank(headline) ? "<h1 class='headline'>" + escapeHtml(headline) + "</h1>" : "")
                + heroHtml
                + "<div class='content'>" + safeBody + "</div>"
                + "</div></body></html>";
    }

    static List<TdtuM3eModels.NewsItem> mergeNewsLists(
            List<TdtuM3eModels.NewsItem> primary,
            List<TdtuM3eModels.NewsItem> secondary
    ) {
        Map<String, TdtuM3eModels.NewsItem> seen = new LinkedHashMap<>();
        appendNewsUnique(seen, primary);
        appendNewsUnique(seen, secondary);
        return new ArrayList<>(seen.values());
    }

    private static void appendNewsUnique(
            Map<String, TdtuM3eModels.NewsItem> seen,
            List<TdtuM3eModels.NewsItem> items
    ) {
        if (items == null) {
            return;
        }
        for (TdtuM3eModels.NewsItem item : items) {
            if (item == null) {
                continue;
            }
            String key = !isBlank(item.id)
                    ? ("id:" + item.id.trim())
                    : ("td:" + item.title.trim() + "|" + item.dateStr.trim());
            if (!seen.containsKey(key)) {
                seen.put(key, item);
            }
        }
    }

    private static String normalizeBodyHtml(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.indexOf('<') >= 0 && trimmed.indexOf('>') > trimmed.indexOf('<')) {
            String resolved = M3eScreenKit.resolveArticleRelativeUrls(trimmed);
            return addLazyLoadingToImages(M3eScreenKit.sanitizeArticleHtml(resolved));
        }
        return "<p>" + escapeHtml(trimmed).replace("\r\n", "<br/>").replace("\n", "<br/>") + "</p>";
    }

    private static String addLazyLoadingToImages(String html) {
        if (html == null || html.isEmpty() || html.indexOf('<') < 0) {
            return html;
        }
        Matcher m = M3eNoticesScreen.IMG_TAG_PATTERN.matcher(html);
        StringBuffer sb = new StringBuffer(html.length() + 64);
        while (m.find()) {
            String attrs = m.group(1);
            if (attrs != null && M3eNoticesScreen.LOADING_ATTR_PATTERN.matcher(attrs).find()) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
            } else {
                m.appendReplacement(
                        sb,
                        Matcher.quoteReplacement("<img loading=\"lazy\" decoding=\"async\"" + (attrs != null ? attrs : "") + ">")
                );
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String toCssHex(int argb) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & argb));
    }

    private void openExternalUrl(String url) {
        if (!M3eScreenKit.openHttpUrl(self.ctx, url) && self.host != null) {
            self.host.showToast(TdtuM3eStrings.get("error_generic"));
        }
    }
}
