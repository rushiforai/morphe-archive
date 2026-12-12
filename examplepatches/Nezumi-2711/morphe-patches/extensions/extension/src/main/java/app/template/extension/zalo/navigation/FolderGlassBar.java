package app.template.extension.zalo.navigation;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.folders.FolderDialogs;
import app.template.extension.zalo.folders.FolderStore;
import app.template.extension.zalo.folders.Folders;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The Messages tab strip of Conversation folders: a liquid-glass pill in Zalo's own label tab
 * container (MessagesView.L1, tab_container), whose children it hides. Living there, it keeps Zalo's
 * behaviour for that container: the list is padded by its height and scrolls under it, and it slides
 * away while the list scrolls. Tabs are text only, scroll sideways, and the selected one carries the
 * same glass drop as the bottom bar.
 */
public final class FolderGlassBar {
    private static final String TAG = "FolderGlassBar";
    private static final Patch PATCH = Patch.CONVERSATION_FOLDERS;
    private static final int HEIGHT_DP = 40;
    private static final int SIDE_DP = 12;
    private static final int GAP_DP = 6;
    /** Small inset at the pill's ends; the fading edge keeps scrolled labels off the rounded curve. */
    private static final int END_INSET_DP = 2;
    private static final int BADGE_COLOR = 0xFFF5333F;
    private static final int LIST_SLIDE_DP = 36;
    private static final long LIST_ANIMATION_MS = 240;

    /** Keyed by MessagesView; the bar holds it only weakly so the map can drop it. */
    private static final Map<Object, FolderGlassBar> BARS = new WeakHashMap<>();
    /** Last unread counts per MessagesView; the first list is built before the bar exists. */
    private static final Map<Object, Map<String, Integer>> COUNTS = new WeakHashMap<>();

    private final WeakReference<Object> messagesView;
    private final LinearLayout container;
    private final LiquidGlassView pill;
    private final Tabs scroll;
    private final LinearLayout row;
    private final TextView hint;
    private final View list;
    private final boolean dark;
    private final List<String> tabs = new ArrayList<>();
    private String signature;

    private FolderGlassBar(Object messagesView, LinearLayout container, View list) {
        this.messagesView = new WeakReference<>(messagesView);
        this.container = container;
        this.list = list;
        Context context = container.getContext();
        dark = ZaloUi.isDarkMode(context);

        pill = new LiquidGlassView(context);
        pill.setCornerRadius(LiquidGlassNav.dp(container, HEIGHT_DP) / 2f);
        View frame = (View) container.getParent();
        int base = LiquidGlassNav.baseColor(frame, context);
        pill.setBackdropBaseColor(base);
        if (list != null) pill.setBackdropSource(list);
        pill.setDynamicBackground(true);
        LiquidGlassNav.GlassConfig config = LiquidGlassNav.GlassConfig.fromPrefs(context);
        LiquidGlassNav.applyLook(pill, context, config, dark);
        LiquidGlassNav.applyThemeEdge(pill, dark);

        scroll = new Tabs(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(true);
        // Fade the tabs out before the pill's rounded ends instead of cutting them at the curve.
        scroll.setHorizontalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(LiquidGlassNav.dp(container, 16));
        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        FrameLayout.LayoutParams scrollParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        scrollParams.leftMargin = LiquidGlassNav.dp(container, END_INSET_DP);
        scrollParams.rightMargin = LiquidGlassNav.dp(container, END_INSET_DP);
        pill.addView(scroll, scrollParams);
        try {
            GlassTabIndicator indicator = GlassTabIndicator.attach(pill, scroll, list != null ? list : frame, base, dark);
            if (indicator != null) {
                indicator.applyConfig(config);
                // Sideways swipes scroll the tabs here; a drop that also follows the finger would fight that.
                indicator.setDragEnabled(false);
                // The drop re-recording the list on every scrolled frame doubled the GPU time of the
                // Messages screen; it is small and milky, so a backdrop that catches up after the scroll reads the same.
                indicator.setSettledBackdrop(true);
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "tab indicator failed", failure);
        }

        hint = ZaloUi.text(context, "", dark);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hint.setTextColor(ZaloUi.secondaryText(dark));
        hint.setGravity(Gravity.CENTER);
        hint.setVisibility(View.GONE);
        int padding = LiquidGlassNav.dp(container, 32);
        hint.setPadding(padding, 0, padding, 0);
    }

    private void install() {
        Context context = container.getContext();
        hideNative();
        container.setBackground(null);
        container.setMinimumHeight(0);
        ViewGroup.LayoutParams params = container.getLayoutParams();
        if (params != null) {
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            container.setLayoutParams(params);
        }
        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(0, LiquidGlassNav.dp(container, HEIGHT_DP), 1f);
        int side = LiquidGlassNav.dp(container, SIDE_DP);
        int gap = LiquidGlassNav.dp(container, GAP_DP);
        pillParams.setMargins(side, gap, side, gap);
        container.addView(pill, pillParams);
        if (container.getParent() instanceof FrameLayout) {
            FrameLayout.LayoutParams hintParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
            hintParams.topMargin = LiquidGlassNav.dp(container, HEIGHT_DP + 2 * GAP_DP + 40);
            ((FrameLayout) container.getParent()).addView(hint, hintParams);
        }
        // Zalo caches the container height once (G3) to pad the list; it was measured at 44dp or not at all.
        container.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (container.getHeight() <= 0) return;
                container.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                Object view = messagesView.get();
                if (view != null && container.getVisibility() == View.VISIBLE) Folders.remeasureLabelBar(view);
            }
        });
        Folders.rememberActivity(context);
    }

    /** Zalo's label tabs, "All" title and filter button stay in the container, hidden. */
    private void hideNative() {
        for (int index = 0; index < container.getChildCount(); index++) {
            View child = container.getChildAt(index);
            if (child != pill && child.getVisibility() != View.GONE) child.setVisibility(View.GONE);
        }
    }

    // ==================== hooks ====================

    /** After Zalo updated its label tabs (MessagesView.X7): install once, then show the current tab. */
    public static void sync(Object messagesView) {
        try {
            LinearLayout container = (LinearLayout) messagesView.getClass().getField("L1").get(messagesView);
            if (container == null) return;
            FolderGlassBar bar = BARS.get(messagesView);
            if (bar == null || bar.container != container) {
                View list = (View) messagesView.getClass().getField("n2").get(messagesView);
                bar = new FolderGlassBar(messagesView, container, list);
                bar.install();
                BARS.put(messagesView, bar);
                bar.alignFirstTab();
            }
            bar.hideNative();
            bar.render();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "bar sync failed", failure);
        }
    }

    /** The list for {@code tab} was built: show or hide the empty hint right away. */
    public static void onEmpty(Object messagesView, String tab, boolean empty) {
        FolderGlassBar bar = BARS.get(messagesView);
        if (bar == null) return;
        bar.container.post(() -> {
            try {
                bar.showHint(tab, empty);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(PATCH, TAG, "empty hint failed", failure);
            }
        });
    }

    /** Unread counts per tab for the list on screen (they lag the list a little). */
    public static void onListBuilt(Object messagesView, String tab, Map<String, Integer> counts) {
        COUNTS.put(messagesView, counts);
        FolderGlassBar bar = BARS.get(messagesView);
        if (bar == null) return;
        try {
            bar.updateTabs();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "badge update failed", failure);
        }
    }

    /** Folders or tab settings changed: redraw every live bar. */
    public static void refreshAll() {
        for (FolderGlassBar bar : new ArrayList<>(BARS.values())) {
            try {
                bar.render();
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(PATCH, TAG, "bar refresh failed", failure);
            }
        }
    }

    // ==================== rendering ====================

    /**
     * Zalo restores its own label index; the first time (or when the remembered tab is gone) make it
     * match the tab we show, "All" by default.
     */
    private void alignFirstTab() {
        Object view = messagesView.get();
        if (view == null) return;
        Context context = container.getContext();
        String tab = Folders.selected(context, Folders.load(context));
        int wanted = Folders.labelIndexOf(tab);
        if (Folders.labelIndex(view) != wanted) container.post(() -> Folders.selectLabelIndex(view, wanted));
    }

    private String currentTab(FolderStore store) {
        Object view = messagesView.get();
        int index = view == null ? Folders.labelIndexOf(FolderStore.ALL) : Folders.labelIndex(view);
        if (index == 1) return FolderStore.OTHER;
        String tab = Folders.selected(container.getContext(), store);
        return Folders.labelIndexOf(tab) == index ? tab : FolderStore.ALL;
    }

    private void render() {
        Context context = container.getContext();
        FolderStore store = Folders.load(context);
        boolean vi = ZaloEnv.isVietnamese(PATCH, context);
        List<String> visible = store.visibleTabs();
        StringBuilder key = new StringBuilder(vi ? "vi" : "en");
        for (String id : visible) key.append('|').append(id).append('=').append(label(context, store, id, vi));
        if (!key.toString().equals(signature)) {
            signature = key.toString();
            tabs.clear();
            tabs.addAll(visible);
            row.removeAllViews();
            for (String id : tabs) row.addView(tabView(context, id, label(context, store, id, vi)));
            row.addView(addButton(context, vi));
        }
        scroll.selected = tabs.indexOf(currentTab(store));
        updateTabs();
        pill.postInvalidateOnAnimation();
        if (scroll.selected >= 0) {
            View selected = row.getChildAt(scroll.selected);
            scroll.post(() -> revealTab(selected));
        }
    }

    /** Scrolls only when the selected tab is (partly) out of view, just enough to show it. */
    private void revealTab(View tab) {
        int margin = LiquidGlassNav.dp(container, 16);
        int left = scroll.getScrollX();
        int right = left + scroll.getWidth();
        if (tab.getLeft() - margin < left) {
            scroll.smoothScrollTo(Math.max(0, tab.getLeft() - margin), 0);
        } else if (tab.getRight() + margin > right) {
            scroll.smoothScrollTo(tab.getRight() + margin - scroll.getWidth(), 0);
        }
    }

    private View tabView(Context context, String id, String title) {
        LinearLayout tab = new LinearLayout(context);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER);
        int padding = LiquidGlassNav.dp(container, 14);
        tab.setPadding(padding, 0, padding, 0);
        TextView label = new TextView(context);
        label.setText(title);
        label.setSingleLine(true);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tab.addView(label);
        TextView badge = new TextView(context);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        badge.setTextColor(0xFFFFFFFF);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        int size = LiquidGlassNav.dp(container, 16);
        badge.setMinWidth(size);
        badge.setPadding(LiquidGlassNav.dp(container, 4), 0, LiquidGlassNav.dp(container, 4), 0);
        GradientDrawable background = new GradientDrawable();
        background.setColor(BADGE_COLOR);
        background.setCornerRadius(size / 2f);
        badge.setBackground(background);
        badge.setVisibility(View.GONE);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size);
        badgeParams.leftMargin = LiquidGlassNav.dp(container, 4);
        tab.addView(badge, badgeParams);
        tab.setContentDescription(title);
        tab.setOnClickListener(view -> onTab(id));
        tab.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return tab;
    }

    private View addButton(Context context, boolean vi) {
        // An icon, not a "+" glyph: the glyph sits on the text baseline, below the labels' centre.
        ImageView add = new ImageView(context);
        Drawable icon = ZaloUi.zdsIcon(context, "plus", dark);
        if (icon != null) {
            icon = icon.mutate();
            icon.setTint(ZaloUi.secondaryText(dark));
        }
        add.setImageDrawable(icon);
        add.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padding = LiquidGlassNav.dp(container, 10);
        add.setPadding(padding, padding, padding, padding);
        add.setContentDescription(vi ? "Tạo thư mục mới" : "New folder");
        add.setOnClickListener(view -> FolderDialogs.create(view.getContext(), id -> Folders.refresh()));
        add.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return add;
    }

    /** Colours of the labels and the unread counts. */
    private void updateTabs() {
        Context context = container.getContext();
        int accent = ZaloUi.accentColor(dark);
        int text = ZaloUi.primaryText(context, dark);
        Object view = messagesView.get();
        Map<String, Integer> counts = view == null ? null : COUNTS.get(view);
        if (counts == null) counts = Collections.emptyMap();
        for (int index = 0; index < tabs.size() && index < row.getChildCount(); index++) {
            LinearLayout tab = (LinearLayout) row.getChildAt(index);
            ((TextView) tab.getChildAt(0)).setTextColor(index == scroll.selected ? accent : text);
            Integer count = counts.get(tabs.get(index));
            TextView badge = (TextView) tab.getChildAt(1);
            if (count == null || count <= 0) {
                badge.setVisibility(View.GONE);
            } else {
                badge.setText(count > 99 ? "99+" : String.valueOf(count));
                badge.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showHint(String tab, boolean empty) {
        if (!empty) {
            hint.setVisibility(View.GONE);
            return;
        }
        Context context = container.getContext();
        boolean vi = ZaloEnv.isVietnamese(PATCH, context);
        boolean folder = FolderStore.isFolderId(tab);
        hint.setText(folder
            ? (vi ? "Chưa có hội thoại. Nhấn giữ một hội thoại để thêm vào thư mục này."
                : "No conversations yet. Long-press a conversation to add it to this folder.")
            : (vi ? "Không có hội thoại nào" : "No conversations"));
        hint.setVisibility(View.VISIBLE);
    }

    private void onTab(String id) {
        Object view = messagesView.get();
        if (view == null) return;
        int from = scroll.selected;
        int to = tabs.indexOf(id);
        Folders.selectTab(container.getContext(), view, id);
        if (from >= 0 && to >= 0 && from != to) slideIn(to > from);
        // Show the choice at once: switching between two tabs on the same Zalo label index does not
        // always come back through X7.
        render();
    }

    /**
     * Zalo swaps the list in place; slide the new one in from the side of the picked tab and fade it
     * up, so a tab change reads as moving between pages.
     */
    private void slideIn(boolean fromRight) {
        if (list == null) return;
        list.animate().cancel();
        list.setTranslationX(LiquidGlassNav.dp(container, LIST_SLIDE_DP) * (fromRight ? 1 : -1));
        list.setAlpha(0.35f);
        list.animate().translationX(0f).alpha(1f).setDuration(LIST_ANIMATION_MS)
            .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    public static String label(Context context, FolderStore store, String id, boolean vi) {
        switch (id) {
            case FolderStore.ALL: return vi ? "Tất cả" : "All";
            case FolderStore.OTHER: return zaloString(context, "str_others_tab", vi ? "Khác" : "Other");
            case FolderStore.UNREAD: return vi ? "Chưa đọc" : "Unread";
            case FolderStore.PERSONAL: return vi ? "Cá nhân" : "Personal";
            case FolderStore.GROUPS: return vi ? "Nhóm" : "Groups";
            default: {
                String name = store.name(id);
                return name == null ? id : name;
            }
        }
    }

    /** Zalo's own label tab titles, so they read the same as in the rest of the app. */
    private static String zaloString(Context context, String name, String fallback) {
        int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
        if (id == 0) return fallback;
        try {
            return context.getString(id);
        } catch (RuntimeException failure) {
            return fallback;
        }
    }

    /** The scrolling tab row; tells the glass drop which tab is selected. */
    private static final class Tabs extends HorizontalScrollView implements GlassTabIndicator.Selection {
        int selected = -1;

        Tabs(Context context) {
            super(context);
        }

        @Override
        public int selectedTab() {
            return selected;
        }
    }
}
