package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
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
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Header and topic chip rail. */
final class M3eNoticesHeader {
    private final M3eNoticesScreen self;

    M3eNoticesHeader(M3eNoticesScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Header & Topic Chip Rail
    // -------------------------------------------------------------------------

    void renderHeader() {
        if (self.headerWrap == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        self.lastCompactLandscape = land;
        self.headerWrap.removeAllViews();

        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("notices_title"),
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_LARGE,
                self.scheme.onSurface);
        row.addView(title, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));

        // Conditional "Đọc hết" pill button on Personal tab
        if (self.activeFilter == M3eNoticesScreen.FILTER_PERSONAL && TdtuM3eSession.isLoggedIn() && hasUnreadPersonal()) {
            TextView readAll = M3eTypography.text(
                    self.ctx,
                    TdtuM3eStrings.isVietnamese() ? "Đọc hết" : "Read all",
                    M3eTypography.Role.LABEL_MEDIUM,
                    self.scheme.onPrimaryContainer
            );
            readAll.setGravity(Gravity.CENTER);
            readAll.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
            readAll.setPadding(
                    M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 8),
                    M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 8)
            );
            readAll.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 32)),
                    M3eShapes.pill(self.scheme.primaryContainer),
                    M3eShapes.pill(Color.WHITE)
            ));
            M3eMotion.attachSpringPress(readAll, 0.94f);
            readAll.setOnClickListener(v -> self.loader.markAllPersonalRead());
            row.addView(readAll, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP, 0, 0, M3eComponents.dp(self.ctx, 8), 0));
        }

        FrameLayout refreshBtn = self.uiHelpers.buildIconButton(
                M3eIcons.Icon.REFRESH,
                TdtuM3eStrings.get("fab_refresh"),
                v -> self.loader.loadFilter(self.activeFilter, true)
        );
        row.addView(refreshBtn, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48)));

        self.headerWrap.addView(row, M3eComponents.matchWrap());
    }

    private void renderTopicPickerButton(boolean hasTopics) {
        if (self.topicPickerBtn == null) {
            return;
        }
        self.topicPickerBtn.setVisibility(hasTopics ? View.VISIBLE : View.GONE);
        if (!hasTopics) {
            return;
        }
        self.topicPickerBtn.removeAllViews();
        boolean active = self.selectedTopicId > 0;
        int bgColor = active ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh;
        int fgColor = active ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant;
        GradientDrawable bg = active
                ? M3eShapes.pill(bgColor)
                : M3eShapes.roundedRectWithStroke(self.ctx, bgColor, 12f, self.scheme.outlineVariant, 1f);
        android.graphics.drawable.Drawable mask = active
                ? M3eShapes.pill(Color.WHITE)
                : M3eShapes.roundedRect(self.ctx, Color.WHITE, 12f);

        LinearLayout pill = M3eComponents.hRow(self.ctx);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(
                M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6)
        );
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fgColor, 28)),
                bg,
                mask
        ));

        ImageView tuneIv = new ImageView(self.ctx);
        tuneIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tuneIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.TUNE, 16f, fgColor));
        pill.addView(tuneIv, new LinearLayout.LayoutParams(M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 16)));

        ImageView chevIv = new ImageView(self.ctx);
        chevIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHEVRON_DOWN, 14f, fgColor));
        pill.addView(chevIv, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 2), 0, 0, 0));

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 36));
        pillLp.gravity = Gravity.CENTER;
        self.topicPickerBtn.addView(pill, pillLp);
        self.topicPickerBtn.setContentDescription(TdtuM3eStrings.get("notices_topic_picker_cd"));
    }

    void renderTopicRail() {
        if (self.topicFilterBar == null || self.topicRailScroll == null || self.topicRailRow == null) {
            return;
        }
        boolean visible = (self.activeFilter == M3eNoticesScreen.FILTER_ALL) && TdtuM3eSession.isLoggedIn();
        self.topicFilterBar.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<TdtuM3eModels.NoticeTopic> sorted = TdtuM3eModels.sortTopicsByActivity(self.topics, vi);
        List<TdtuM3eModels.NoticeTopic> quick = TdtuM3eModels.selectQuickTopics(sorted, self.selectedTopicId, M3eNoticesScreen.QUICK_TOPIC_LIMIT);
        renderTopicPickerButton(!sorted.isEmpty());

        self.topicRailRow.removeAllViews();
        addTopicChip(M3eNoticesScreen.TOPIC_ALL_ID, TdtuM3eStrings.get("notices_topic_all"), 0);
        addTopicChip(M3eNoticesScreen.TOPIC_LATEST_ID, TdtuM3eStrings.get("notices_topic_latest"), 0);
        for (TdtuM3eModels.NoticeTopic topic : quick) {
            addTopicChip(topic.id, topic.localizedName(vi), topic.count);
        }
        if (sorted.size() > quick.size()) {
            addMoreTopicsChip(sorted.size());
        }
    }

    private void addMoreTopicsChip(int totalCount) {
        String label = TdtuM3eStrings.format("notices_topic_more_fmt", totalCount);
        FrameLayout touchWrap = new FrameLayout(self.ctx);
        touchWrap.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        touchWrap.setClickable(true);
        touchWrap.setFocusable(true);
        touchWrap.setContentDescription(label);
        touchWrap.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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

        LinearLayout chip = M3eComponents.hRow(self.ctx);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6)
        );
        chip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.primary, 28)),
                M3eShapes.roundedRectWithStroke(self.ctx, self.scheme.surfaceContainerHigh, 12f, self.scheme.outlineVariant, 1f),
                M3eShapes.roundedRect(self.ctx, Color.WHITE, 12f)
        ));

        TextView tv = M3eTypography.tabularText(self.ctx, label, M3eTypography.Role.LABEL_MEDIUM, self.scheme.primary);
        tv.setSingleLine(true);
        tv.setMaxLines(1);
        tv.setTypeface(M3eTypography.typeface(700));
        chip.addView(tv);

        ImageView chevIv = new ImageView(self.ctx);
        chevIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHEVRON_DOWN, 14f, self.scheme.primary));
        chip.addView(chevIv, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 4), 0, 0, 0));

        FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 36));
        chipLp.gravity = Gravity.CENTER;
        touchWrap.addView(chip, chipLp);

        M3eMotion.attachSpringPress(touchWrap, 0.94f);
        touchWrap.setOnClickListener(v -> openTopicPickerSheet());
        self.topicRailRow.addView(touchWrap, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 48), 0, 0, 0, 0));
    }

    private void addTopicChip(final int topicId, String label, int count) {
        final boolean selected = (self.selectedTopicId == topicId);
        FrameLayout touchWrap = new FrameLayout(self.ctx);
        touchWrap.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        touchWrap.setClickable(true);
        touchWrap.setFocusable(true);
        touchWrap.setSelected(selected);
        touchWrap.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
                event.setChecked(selected);
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
                info.setCheckable(true);
                info.setChecked(selected);
            }
        });

        int bgColor = selected ? self.scheme.primaryContainer : self.scheme.surfaceContainerLow;
        int fgColor = selected ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant;
        GradientDrawable pillBg = selected
                ? M3eShapes.pill(bgColor)
                : M3eShapes.roundedRectWithStroke(self.ctx, bgColor, 12f, self.scheme.outlineVariant, 1f);
        android.graphics.drawable.Drawable mask = selected
                ? M3eShapes.pill(Color.WHITE)
                : M3eShapes.roundedRect(self.ctx, Color.WHITE, 12f);

        LinearLayout chip = M3eComponents.hRow(self.ctx);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6),
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6)
        );
        chip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fgColor, 28)),
                pillBg,
                mask
        ));

        if (selected) {
            ImageView checkIv = new ImageView(self.ctx);
            checkIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            checkIv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHECK, 15f, fgColor));
            chip.addView(checkIv, M3eComponents.marginLp(
                    M3eComponents.dp(self.ctx, 15), M3eComponents.dp(self.ctx, 15), 0, 0, M3eComponents.dp(self.ctx, 4), 0));
        }

        TextView tv = M3eTypography.text(self.ctx, label, M3eTypography.Role.LABEL_MEDIUM, fgColor);
        tv.setSingleLine(true);
        tv.setMaxLines(1);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(M3eTypography.typeface(selected ? 700 : 600));
        chip.addView(tv);

        if (count > 0) {
            TextView countTv = M3eTypography.tabularText(
                    self.ctx, String.valueOf(count), M3eTypography.Role.LABEL_SMALL, fgColor);
            countTv.setSingleLine(true);
            countTv.setMaxLines(1);
            countTv.setGravity(Gravity.CENTER);
            countTv.setPadding(
                    M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 1),
                    M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 1)
            );
            countTv.setBackground(M3eShapes.pill(M3eColorScheme.withAlpha(fgColor, selected ? 28 : 20)));
            chip.addView(countTv, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 6), 0, 0, 0));
        }

        FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 36));
        chipLp.gravity = Gravity.CENTER;
        touchWrap.addView(chip, chipLp);
        touchWrap.setContentDescription(count > 0 ? (label + ", " + count) : label);

        M3eMotion.attachSpringPress(touchWrap, 0.94f);
        touchWrap.setOnClickListener(v -> selectTopic(topicId, false));

        int rightGap = M3eComponents.dp(self.ctx, 8);
        self.topicRailRow.addView(touchWrap, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eComponents.dp(self.ctx, 48), 0, 0, rightGap, 0));
    }

    private void selectTopic(int topicId, boolean scrollRailToStart) {
        if (self.selectedTopicId == topicId) {
            return;
        }
        self.selectedTopicId = topicId;
        self.allLoadingMoreGen++;
        self.allLoadingMore = false;
        self.allOffset = 0;
        self.allHasMore = false;
        self.allList.clear();
        if (self.listScroll != null) {
            self.listScroll.scrollTo(0, 0);
        }
        renderTopicRail();
        if (scrollRailToStart && self.topicRailScroll != null) {
            self.topicRailScroll.post(() -> {
                if (self.topicRailScroll != null) {
                    self.topicRailScroll.scrollTo(0, 0);
                }
            });
        }
        self.loader.loadFilter(M3eNoticesScreen.FILTER_ALL, false);
    }

    void openTopicPickerSheet() {
        if (self.topics.isEmpty() || (self.activeTopicDialog != null && self.activeTopicDialog.isShowing())) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<TdtuM3eModels.NoticeTopic> sorted = TdtuM3eModels.sortTopicsByActivity(self.topics, vi);
        if (sorted.isEmpty()) {
            return;
        }
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        opts.add(new M3eComponents.SheetOption(
                String.valueOf(M3eNoticesScreen.TOPIC_ALL_ID),
                TdtuM3eStrings.get("notices_topic_all"),
                TdtuM3eStrings.get("notices_topic_all_sub"),
                null,
                M3eIcons.Icon.LIST
        ));
        opts.add(new M3eComponents.SheetOption(
                String.valueOf(M3eNoticesScreen.TOPIC_LATEST_ID),
                TdtuM3eStrings.get("notices_topic_latest"),
                TdtuM3eStrings.get("notices_topic_latest_sub"),
                null,
                M3eIcons.Icon.SPARKLE
        ));
        for (TdtuM3eModels.NoticeTopic t : sorted) {
            String sub = null;
            if (t.count > 0 && t.unreadCount > 0) {
                sub = TdtuM3eStrings.format("notices_topic_count_unread_fmt", t.count, t.unreadCount);
            } else if (t.count > 0) {
                sub = TdtuM3eStrings.format("notices_topic_count_fmt", t.count);
            } else if (t.unreadCount > 0) {
                sub = TdtuM3eStrings.format("cd_unread_count", t.unreadCount);
            }
            opts.add(new M3eComponents.SheetOption(
                    String.valueOf(t.id),
                    t.localizedName(vi),
                    sub,
                    null,
                    M3eIcons.Icon.BELL
            ));
        }
        android.app.Dialog dlg = M3eComponents.showM3eOptionSheet(
                self.ctx,
                self.scheme,
                TdtuM3eStrings.get("notices_topic_picker_title"),
                opts,
                String.valueOf(self.selectedTopicId),
                picked -> {
                    if (picked == null || picked.value == null) {
                        return;
                    }
                    try {
                        selectTopic(Integer.parseInt(picked.value), true);
                    } catch (NumberFormatException ignored) {
                    }
                }
        );
        if (dlg != null) {
            self.activeTopicDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (self.activeTopicDialog == dlg) {
                    self.activeTopicDialog = null;
                }
            });
        }
    }

    private boolean hasUnreadPersonal() {
        for (TdtuM3eModels.NoticeItem n : self.personalList) {
            if (n != null && n.isUnread) {
                return true;
            }
        }
        return false;
    }
}
