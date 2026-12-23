package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Harpy shell geometry and tablet navigation sidebar.
 *
 * Mobile mode keeps the existing top/bottom capsule tab bar and centered content.
 * Tablet mode shows a persistent left sidebar (icon rail at 600-839dp, icon+label
 * sidebar at >=840dp), removes the capsule bar, and aligns content/FABs inside the
 * centered content column. Overlay scrims remain full-window; callers constrain only
 * their content panels.
 */
final class HarpyShellLayout {

    interface Host {
        void onSidebarTab(TabSpec spec);

        void onSidebarMenu();

        void onSidebarCompose();

        void onSidebarSettings();
    }

    private final Activity activity;
    private final Host host;
    private final LinearLayout sideNav;
    private final LinearLayout sideTop;
    private final ScrollView sideScroll;
    private final LinearLayout sideList;
    private final FrameLayout sideColumnHost;

    private FrameLayout pageHost;
    private LinearLayout topBar;
    private View composeFab;
    private View pageActionFabView;

    private HarpyLayout layout;
    private HarpyTheme theme;
    private int statusBarHeightPx;
    private int navBarHeightPx;
    private int safeLeftPx;
    private int safeRightPx;
    private boolean sidebarVisible = true;
    private boolean sideColumnEnabled = true;

    HarpyShellLayout(Activity activity, FrameLayout rootView, Host host) {
        this.activity = activity;
        this.host = host;
        this.sideNav = new LinearLayout(activity);
        sideNav.setOrientation(LinearLayout.VERTICAL);
        sideNav.setClickable(true);
        sideNav.setVisibility(View.GONE);

        sideTop = new LinearLayout(activity);
        sideTop.setOrientation(LinearLayout.VERTICAL);

        sideScroll = new ScrollView(activity);
        sideScroll.setFillViewport(false);
        sideScroll.setVerticalScrollBarEnabled(false);
        sideScroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        sideList = new LinearLayout(activity);
        sideList.setOrientation(LinearLayout.VERTICAL);
        sideScroll.addView(sideList, new ScrollView.LayoutParams(-1, -2));

        sideNav.addView(sideTop, new LinearLayout.LayoutParams(-1, -2));
        sideNav.addView(sideScroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(0, -1, Gravity.START);
        rootView.addView(sideNav, lp);

        sideColumnHost = new FrameLayout(activity);
        sideColumnHost.setVisibility(View.GONE);
        FrameLayout.LayoutParams scp = new FrameLayout.LayoutParams(0, -1, Gravity.END);
        rootView.addView(sideColumnHost, scp);
    }

    FrameLayout sideColumnHost() {
        return sideColumnHost;
    }

    void setSideColumnEnabled(boolean enabled) {
        sideColumnEnabled = enabled;
        syncChromeVisibility();
    }

    void setSafeCutoutInsets(int leftPx, int rightPx) {
        this.safeLeftPx = Math.max(0, leftPx);
        this.safeRightPx = Math.max(0, rightPx);
    }

    void bindViews(FrameLayout pageHost, LinearLayout topBar, View composeFab,
                   View pageActionFabView) {
        this.pageHost = pageHost;
        this.topBar = topBar;
        this.composeFab = composeFab;
        this.pageActionFabView = pageActionFabView;
    }

    void setVisible(boolean visible) {
        sidebarVisible = visible;
        syncChromeVisibility();
    }

    private void syncChromeVisibility() {
        boolean tablet = layout != null && layout.isTablet();
        int navVisibility = sidebarVisible && tablet ? View.VISIBLE : View.GONE;
        if (sideNav.getVisibility() != navVisibility) sideNav.setVisibility(navVisibility);
        boolean sideColumnShown = sidebarVisible && tablet && layout.canUseSideColumn()
                && sideColumnEnabled;
        int sideVisibility = sideColumnShown ? View.VISIBLE : View.GONE;
        if (sideColumnHost.getVisibility() != sideVisibility) {
            sideColumnHost.setVisibility(sideVisibility);
        }
    }

    int sidebarWidthPx() {
        return layout != null ? layout.sidebarWidthPx(activity) : 0;
    }

    void applyGeometry(HarpyLayout nextLayout, HarpyTheme nextTheme,
                       int statusBarHeight, int navBarHeight, int pageBottomInsetPx,
                       int composeFabBottomMarginPx, int pageActionFabBottomMarginPx) {
        this.layout = nextLayout != null
                ? nextLayout : HarpyLayout.resolve(activity, HarpyLayout.MODE_AUTO);
        this.theme = nextTheme;
        this.statusBarHeightPx = statusBarHeight;
        this.navBarHeightPx = navBarHeight;

        boolean tablet = layout.isTablet();
        int sidebarPx = layout.sidebarWidthPx(activity);
        int sideColumnPx = tablet && layout.canUseSideColumn() && sideColumnEnabled
                ? layout.sideColumnWidthPx(activity) : 0;
        int leftSafe = tablet ? safeLeftPx : 0;
        int rightSafe = safeRightPx;
        int windowPx = layout.resolvedWindowWidthPx(activity);
        int maxContentPx = layout.maxContentWidthPx(activity);
        int available = Math.max(0, windowPx - sidebarPx - leftSafe - sideColumnPx - rightSafe);
        int sidePad = maxContentPx > 0
                ? Math.max(0, (available - maxContentPx) / 2) : 0;

        if (sideNav != null) {
            sideNav.setVisibility(tablet && sidebarVisible ? View.VISIBLE : View.GONE);
            // Keep sidebar background edge-to-edge while padding interactive items past cutouts.
            FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                    sidebarPx + leftSafe, -1, Gravity.START);
            sideNav.setLayoutParams(slp);
            sideNav.setPadding(leftSafe, 0, 0, 0);
            if (theme != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(theme.solidCard1);
                sideNav.setBackground(bg);
            }
        }
        if (sideColumnHost != null) {
            boolean showColumn = sideColumnPx > 0 && sidebarVisible;
            sideColumnHost.setVisibility(showColumn ? View.VISIBLE : View.GONE);
            FrameLayout.LayoutParams scp = new FrameLayout.LayoutParams(
                    sideColumnPx + rightSafe, -1, Gravity.END);
            sideColumnHost.setLayoutParams(scp);
            sideColumnHost.setPadding(0, 0, rightSafe, 0);
            if (theme != null) {
                sideColumnHost.setBackgroundColor(theme.solidCard1);
            }
        }
        if (pageHost != null) {
            FrameLayout.LayoutParams php = new FrameLayout.LayoutParams(-1, -1);
            php.leftMargin = tablet ? (sidebarPx + leftSafe) : safeLeftPx;
            php.rightMargin = sideColumnPx + rightSafe;
            pageHost.setLayoutParams(php);
            pageHost.setPadding(sidePad, pageHost.getPaddingTop(),
                    sidePad, Math.max(0, pageBottomInsetPx));
        }
        if (topBar != null) {
            if (tablet) {
                topBar.setVisibility(View.GONE);
            }
        }
        updateFabMargin(composeFab, sidePad + sideColumnPx + rightSafe, composeFabBottomMarginPx);
        updateFabMargin(pageActionFabView, sidePad + sideColumnPx + rightSafe,
                pageActionFabBottomMarginPx);
    }

    private void updateFabMargin(View fab, int sidePad, int bottomMarginPx) {
        if (fab == null) return;
        if (fab.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) fab.getLayoutParams();
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.rightMargin = sidePad + HarpyLayout.dp(activity, 16);
            lp.bottomMargin = Math.max(0, bottomMarginPx);
            fab.setLayoutParams(lp);
        }
    }

    void rebuildSidebar(HarpyLayout currentLayout, HarpyTheme currentTheme,
                        List<TabSpec> specs, int currentIndex, String activeListTabId,
                        boolean hasUnreadMentions, boolean menuSelected) {
        this.layout = currentLayout;
        this.theme = currentTheme;
        if (sideNav == null || sideTop == null || sideList == null) return;
        sideTop.removeAllViews();
        sideList.removeAllViews();
        if (currentLayout == null || !currentLayout.isTablet()) {
            sideNav.setVisibility(View.GONE);
            return;
        }
        sideNav.setVisibility(sidebarVisible ? View.VISIBLE : View.GONE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(currentTheme.solidCard1);
        sideNav.setBackground(bg);

        boolean expanded = currentLayout.isExpandedSidebar();
        int padTop = statusBarHeightPx + HarpyLayout.dp(activity, 8);
        int hPad = HarpyLayout.dp(activity, 8);
        sideTop.setPadding(hPad, padTop, hPad, 0);
        sideList.setPadding(hPad, HarpyLayout.dp(activity, 4), hPad,
                navBarHeightPx + HarpyLayout.dp(activity, 12));

        // Pin Drawer/Menu at the top of the sidebar; Compose uses global FAB, Settings lives in Drawer.
        sideTop.addView(buildSideItem(HarpyIcons.Icon.LIST_BULLET, null,
                HarpyI18n.t("tab.menu", "menu"), expanded, menuSelected, false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onSidebarMenu();
                    }
                }));
        sideTop.addView(buildDivider());

        if (specs != null) {
            for (TabSpec spec : specs) {
                if (spec == null || spec.hidden) continue;
                boolean selected = spec.isList()
                        ? (!activeListTabId.isEmpty() && spec.id.equals(activeListTabId))
                        : (activeListTabId.isEmpty() && spec.pageIndex == currentIndex);
                String label = spec.displayName() != null ? spec.displayName().trim() : "";
                if (label.isEmpty()) label = spec.id;
                boolean showUnread = !spec.isList()
                        && spec.pageIndex == TabSpec.PAGE_MENTIONS && hasUnreadMentions;
                final TabSpec target = spec;
                View item = buildSideItem(TabSpec.resolveIcon(spec.iconKey),
                        TabSpec.resolveGlyph(spec), label, expanded, selected, showUnread,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                host.onSidebarTab(target);
                            }
                        });
                sideList.addView(item);
            }
        }
    }

    private View buildDivider() {
        View divider = new View(activity);
        divider.setBackgroundColor(theme != null ? theme.divider : 0x33FFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, HarpyLayout.dp(activity, 1)));
        lp.topMargin = HarpyLayout.dp(activity, 4);
        lp.bottomMargin = HarpyLayout.dp(activity, 4);
        divider.setLayoutParams(lp);
        return divider;
    }

    private View buildSideItem(HarpyIcons.Icon icon, String glyph, String label,
                               boolean expanded, boolean selected, boolean badge,
                               View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(expanded ? Gravity.CENTER_VERTICAL : Gravity.CENTER);
        row.setClickable(true);
        row.setFocusable(true);
        row.setPadding(expanded ? HarpyLayout.dp(activity, 12) : 0, 0,
                expanded ? HarpyLayout.dp(activity, 12) : 0, 0);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(HarpyLayout.dp(activity, 12));
        if (selected) {
            bg.setColor(theme.alternateCard);
            bg.setStroke(Math.max(1, HarpyLayout.dp(activity, 1)), theme.primary);
        } else {
            bg.setColor(0x00000000);
        }
        row.setBackground(bg);
        int fg = selected ? theme.accent : theme.text;

        FrameLayout iconSlot = new FrameLayout(activity);
        int iconSize = HarpyLayout.dp(activity, 20);
        if (icon != null) {
            ImageView iconView = HarpyIcons.create(activity, icon, iconSize, fg);
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(iconSize, iconSize);
            ilp.gravity = Gravity.CENTER;
            iconSlot.addView(iconView, ilp);
            HarpyA11y.decorative(iconView);
        } else {
            TextView glyphView = new TextView(activity);
            glyphView.setText(glyph != null && !glyph.isEmpty() ? glyph : "#");
            glyphView.setTextSize(18);
            glyphView.setGravity(Gravity.CENTER);
            glyphView.setTextColor(fg);
            iconSlot.addView(glyphView, new FrameLayout.LayoutParams(-1, -1));
            HarpyA11y.decorative(glyphView);
        }
        if (badge) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                    HarpyLayout.dp(activity, 8), HarpyLayout.dp(activity, 8));
            dlp.gravity = Gravity.TOP | Gravity.END;
            iconSlot.addView(dot, dlp);
        }
        boolean compactHeight = layout != null && layout.heightDp > 0 && layout.heightDp < 480;
        int rowHeightDp = compactHeight ? 40 : 48;
        int slotHeightDp = compactHeight ? 34 : 40;
        LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(
                expanded ? HarpyLayout.dp(activity, 32) : HarpyLayout.dp(activity, 36),
                HarpyLayout.dp(activity, slotHeightDp));
        row.addView(iconSlot, slotLp);

        if (expanded) {
            TextView labelView = new TextView(activity);
            labelView.setText(label != null ? label : "");
            labelView.setTextSize(compactHeight ? 13 : 14);
            labelView.setTypeface(Fonts.comfortaa(activity, selected));
            labelView.setTextColor(fg);
            labelView.setSingleLine(true);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.leftMargin = HarpyLayout.dp(activity, 8);
            row.addView(labelView, tlp);
        }
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                -1, HarpyLayout.dp(activity, rowHeightDp));
        rlp.topMargin = HarpyLayout.dp(activity, 2);
        rlp.bottomMargin = HarpyLayout.dp(activity, 2);
        row.setLayoutParams(rlp);
        row.setOnClickListener(onClick);
        HarpyA11y.tab(row, label != null && !label.isEmpty() ? label : "tab", selected);
        return row;
    }
}
