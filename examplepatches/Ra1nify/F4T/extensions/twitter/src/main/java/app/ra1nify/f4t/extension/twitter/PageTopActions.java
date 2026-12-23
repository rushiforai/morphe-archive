package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reusable page top-action component. Pages provide a dynamic action list once;
 * this component renders the same actions either inline in the page header or
 * (through PageActionFab) as a floating expandable button selected by the host.
 */
final class PageTopActions {

    interface Provider {
        List<PageAction> actions();
    }

    private static final class Slot {
        final LinearLayout view;
        final boolean row;

        Slot(LinearLayout view, boolean row) {
            this.view = view;
            this.row = row;
        }
    }

    private final Activity activity;
    private final String ownerTag;
    private final Provider provider;
    private final List<Slot> slots = new ArrayList<>();
    private HarpyTheme theme;
    private boolean floatingMode;
    private boolean inlineEnabled = true;

    PageTopActions(Activity activity, HarpyTheme theme, String ownerTag, Provider provider) {
        this.activity = activity;
        this.theme = theme;
        this.ownerTag = ownerTag != null ? ownerTag : "";
        this.provider = provider;
    }

    List<PageAction> actions() {
        if (provider == null) return Collections.emptyList();
        List<PageAction> list = provider.actions();
        return list != null ? list : Collections.emptyList();
    }

    String ownerTag() {
        return ownerTag;
    }

    /** Removes references to views detached by a page that rebuilds its content. */
    void clearContainers() {
        slots.clear();
    }

    void setTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        rebuildAll();
    }

    void setFloatingMode(boolean floating) {
        if (floatingMode == floating) {
            refreshVisibility();
            return;
        }
        floatingMode = floating;
        if (floating) {
            refreshVisibility();
        } else {
            rebuildAll();
        }
    }

    boolean isFloatingMode() {
        return floatingMode;
    }

    /** Lets pages with data-dependent headers hide/show the inline actions. */
    void setInlineEnabled(boolean enabled) {
        if (inlineEnabled == enabled) return;
        inlineEnabled = enabled;
        refreshVisibility();
    }

    void notifyChanged() {
        rebuildAll();
        PageActionFab.requestSync(activity);
    }

    /** Standard full-width row: leading actions, flexible spacer, trailing actions. */
    LinearLayout createRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        slots.add(new Slot(row, true));
        populate(row, true);
        refreshVisibility();
        return row;
    }

    /** Compact strip for headers that also contain a title or custom buttons. */
    LinearLayout createActionStrip() {
        LinearLayout strip = new LinearLayout(activity);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        slots.add(new Slot(strip, false));
        populate(strip, false);
        refreshVisibility();
        return strip;
    }

    private void rebuildAll() {
        for (Slot slot : slots) {
            populate(slot.view, slot.row);
        }
        refreshVisibility();
    }

    private void populate(LinearLayout container, boolean rowMode) {
        if (container == null) return;
        container.removeAllViews();
        List<PageAction> list = actions();
        if (list.isEmpty()) return;
        if (rowMode) {
            boolean hasEnd = false;
            for (PageAction action : list) {
                if (action != null && action.alignEnd) {
                    hasEnd = true;
                    break;
                }
            }
            int leading = 0;
            for (PageAction action : list) {
                if (action == null || action.alignEnd) continue;
                View button = buildButton(action);
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(dp(44), dp(44));
                if (leading > 0) lp.leftMargin = dp(16);
                container.addView(button, lp);
                leading++;
            }
            if (hasEnd) {
                View spacer = new View(activity);
                container.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
            }
            int trailing = 0;
            for (PageAction action : list) {
                if (action == null || !action.alignEnd) continue;
                View button = buildButton(action);
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(dp(44), dp(44));
                if (trailing > 0) lp.leftMargin = dp(16);
                container.addView(button, lp);
                trailing++;
            }
        } else {
            int index = 0;
            for (PageAction action : list) {
                if (action == null) continue;
                View button = buildButton(action);
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(dp(44), dp(44));
                if (index > 0) lp.leftMargin = dp(8);
                container.addView(button, lp);
                index++;
            }
        }
    }

    private void refreshVisibility() {
        boolean show = inlineEnabled && !floatingMode && !actions().isEmpty();
        for (Slot slot : slots) {
            int target = show ? View.VISIBLE : View.GONE;
            if (slot.view.getVisibility() != target) {
                slot.view.setVisibility(target);
            }
        }
    }

    private View buildButton(final PageAction action) {
        FrameLayout button = new FrameLayout(activity);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        button.setBackground(bg);
        ImageView image = HarpyIcons.create(activity, action.effectiveIcon(), dp(20),
                action.selected ? theme.accent : theme.text);
        FrameLayout.LayoutParams imageParams =
                new FrameLayout.LayoutParams(dp(20), dp(20));
        imageParams.gravity = Gravity.CENTER;
        button.addView(image, imageParams);
        if (action.label != null && action.label.length() > 0) {
            HarpyA11y.button(button, action.label);
        }
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (action.run != null) action.run.run();
            }
        });
        return button;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
