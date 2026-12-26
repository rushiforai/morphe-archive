package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.pages.NavigationModeViewHolder;
import com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Sync's *Navigation type* page with a fourth choice, the floating bar. It is Sync's page with
 * one chip added: Bottom, Drawer, and Both are Sync's own and do exactly what they did. Floating
 * is the bottom bar drawn floating, so choosing it chooses Bottom underneath; any other choice
 * turns the floating bar off.
 *
 * <p>Sync's chips each hold a listener that calls {@code onChipClicked} on the page, so
 * overriding it hears every tap on them as well as on ours.
 *
 * @noinspection unused
 */
public class NavigationPage extends NavigationModeViewHolder {
    private static final String FLOATING = "sync_up_bar_floating";

    // Not initialized where declared: Sync's constructor calls setup() before initializers run.
    private ContentChip floating;

    public NavigationPage(ViewGroup parent) {
        super(parent);
    }

    @Override
    protected void setup() {
        super.setup();
        try {
            floating = new ContentChip(itemView.getContext());
            floating.setText("Floating");
            floating.setOnClickListener(this::onChipClicked);
            // Beside Bottom, which it is a kind of.
            chipGroup.addView(floating, Math.min(1, chipGroup.getChildCount()));
            settle();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "onboarding: could not add the floating bar: " + ex);
        }
    }

    @Override
    public void onChipClicked(View chip) {
        try {
            boolean isFloating = chip == floating;
            SharedPreferences store = SyncUpSettings.store();
            if (store != null) {
                store.edit().putBoolean(FLOATING, isFloating).apply();
            }
            View bottom = isFloating ? chipSaying("Bottom") : null;
            super.onChipClicked(bottom != null ? bottom : chip);
            settle();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "onboarding: could not choose the navigation: " + ex);
            super.onChipClicked(chip);
        }
    }

    /** Sync marks Bottom for any bottom bar; where the bar floats, Floating is marked instead. */
    private void settle() {
        if (floating == null) {
            return;
        }
        ContentChip bottom = chipSaying("Bottom");
        boolean on = SyncUpSettings.flag(FLOATING, false)
                && bottom != null && bottom.isSelected();
        floating.setSelected(on);
        picture(on);
        if (on) {
            bottom.setSelected(false);
            TextView words = itemView.findViewById(Pages.id("navigation_description"));
            if (words != null) {
                words.setText("A bar that floats over the feed with rounded ends, and the "
                        + "floating button beside it. The floating bar comes from Sync Up.");
            }
        }
    }

    /**
     * Sync shows its bottom bar picture for Bottom, Floating's underneath; while Floating is
     * chosen it shows the same phone with the bar floating, and Sync's own the rest of the time.
     */
    private void picture(boolean floats) {
        View found = itemView.findViewById(Pages.id("preview_bottom"));
        if (!(found instanceof ImageView)) {
            return;
        }
        String name = floats ? "sync_up_onboarding_navigation_floating" : "navigation_bottom";
        int id = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, name);
        if (id != 0) {
            ((ImageView) found).setImageResource(id);
        }
    }

    private ContentChip chipSaying(String words) {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof ContentChip && child != floating
                    && words.contentEquals(((ContentChip) child).getText())) {
                return (ContentChip) child;
            }
        }
        return null;
    }
}
