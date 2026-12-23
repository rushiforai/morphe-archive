package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * Expandable floating action button rendering the current page's PageAction list.
 * Owned by HarpyActivity; pages never touch it directly.
 */
final class PageActionFab {

    private static volatile PageActionFab active;

    private final Activity activity;
    private HarpyTheme theme;
    private final FrameLayout fab;
    private final ImageView iconView;
    private final View badgeDot;
    private String ownerTag = "";
    private List<PageAction> actions = new ArrayList<>();
    private boolean badgeVisible;
    private boolean destroyed;

    PageActionFab(Activity activity, HarpyTheme theme, int navBarHeight, boolean bottomAppBar) {
        this.activity = activity;
        this.theme = theme;
        fab = new FrameLayout(activity);
        fab.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        fab.setBackground(bg);

        iconView = HarpyIcons.create(activity, HarpyIcons.Icon.SLIDERS, dp(20), theme.text);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(20), dp(20));
        ip.gravity = Gravity.CENTER;
        iconView.setLayoutParams(ip);
        fab.addView(iconView, ip);

        badgeDot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(theme.primary);
        badgeDot.setBackground(dotBg);
        FrameLayout.LayoutParams dpParams = new FrameLayout.LayoutParams(dp(10), dp(10));
        dpParams.gravity = Gravity.TOP | Gravity.END;
        dpParams.topMargin = dp(6);
        dpParams.rightMargin = dp(6);
        badgeDot.setLayoutParams(dpParams);
        badgeDot.setVisibility(View.GONE);
        fab.addView(badgeDot, dpParams);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMenu();
            }
        });
        HarpyA11y.button(fab, HarpyI18n.t("fab.page_actions", "page actions"));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.BOTTOM | Gravity.END;
        params.rightMargin = dp(16);
        params.bottomMargin = navBarHeight + dp(bottomAppBar ? 76 : 16);
        fab.setLayoutParams(params);
        fab.setVisibility(View.GONE);
    }

    static PageActionFab get(Activity activity) {
        PageActionFab current = active;
        if (current != null && !current.destroyed && current.activity == activity) {
            return current;
        }
        return null;
    }

    static void install(PageActionFab created) {
        active = created;
    }

    /** Asks the hosting activity (sole owner of fab state) to recompute actions. */
    static void requestSync(Activity activity) {
        if (activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).syncPageActionFab();
        }
    }

    static void destroyActive(Activity activity) {
        PageActionFab current = active;
        if (current != null && current.activity == activity) {
            current.destroy();
            active = null;
        }
    }

    View getView() {
        return fab;
    }

    boolean hasActions() {
        return actions != null && !actions.isEmpty();
    }

    void setActions(String ownerTag, List<PageAction> newActions) {
        this.ownerTag = ownerTag != null ? ownerTag : "";
        this.actions = newActions != null ? newActions : new ArrayList<PageAction>();
        updateVisibility();
    }

    void clearActions(String ownerTag) {
        if (ownerTag == null || !ownerTag.equals(this.ownerTag)) return;
        actions = new ArrayList<>();
        updateVisibility();
    }

    void setBadgeVisible(boolean visible) {
        badgeVisible = visible;
        if (badgeDot != null) {
            badgeDot.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    void setIcon(HarpyIcons.Icon icon, int color) {
        if (iconView != null && icon != null) {
            HarpyIcons.setIcon(iconView, icon, dp(20), color);
        }
    }

    void show() {
        updateVisibility();
    }

    void setTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        fab.setBackground(bg);
        if (iconView != null) {
            HarpyIcons.setColor(iconView, theme.text);
        }
        if (badgeDot != null) {
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            badgeDot.setBackground(dotBg);
        }
    }

    void hide() {
        HarpyMenu.dismissActive();
        fab.setVisibility(View.GONE);
    }

    void destroy() {
        destroyed = true;
        HarpyMenu.dismissActive();
        if (fab.getParent() instanceof ViewGroup) {
            ((ViewGroup) fab.getParent()).removeView(fab);
        }
    }

    private void updateVisibility() {
        if (destroyed) return;
        boolean show = actions != null && !actions.isEmpty();
        if (show) {
            fab.setVisibility(View.VISIBLE);
            fab.setAlpha(1f);
            fab.setScaleX(1f);
            fab.setScaleY(1f);
        } else {
            HarpyMenu.dismissActive();
            fab.setVisibility(View.GONE);
        }
    }

    private void showMenu() {
        if (actions == null || actions.isEmpty()) return;
        fab.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed) return;
                List<HarpyMenu.Item> items = new ArrayList<>();
                for (final PageAction a : actions) {
                    if (a == null) continue;
                    items.add(new HarpyMenu.Item(a.effectiveIcon(), a.label, a.selected, false,
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (a.run != null) a.run.run();
                                }
                            }));
                }
                HarpyMenu.show(fab, theme, items);
            }
        });
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
