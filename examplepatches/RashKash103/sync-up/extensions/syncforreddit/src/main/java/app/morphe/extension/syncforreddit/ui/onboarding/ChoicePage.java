package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;
import com.laurencedawson.reddit_sync.ui.views.onboarding.OnboardingFrameLayout;
import com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.Ids;

/**
 * One of Sync Up's settings offered as Sync offers its header and navigation: a chip per choice,
 * a picture of it drawn like Sync's, and a few words, all writing the same setting its row on
 * its own screen writes.
 */
abstract class ChoicePage extends AbstractOnboardingViewHolder {
    /** The keys whose rows are in this build, written as the app is patched. */
    private static final String OFFERED = "sync_up_onboarding_offered";

    // Not initialized where declared: Sync's constructor calls setup() before initializers run.
    private List<ContentChip> chips;
    private ImageView picture;
    private TextView words;

    ChoicePage(ViewGroup parent) {
        super(parent);
    }

    /** The setting. */
    abstract String key();

    /** Each choice: what is stored, the chip's words, and what is said about it. */
    abstract String[][] choices();

    /** Whether the setting is a switch, stored as true or false, rather than a word. */
    boolean isSwitch() {
        return false;
    }

    /** What the setting is before anybody has chosen. */
    abstract String fallback();

    /** The start of the pictures' names, each ending in the value it shows. */
    abstract String pictures();

    static boolean offered(String key) {
        int id = ResourceUtils.getIdentifier(ResourceType.ARRAY, OFFERED);
        return id != 0 && Arrays.asList(Utils.getContext().getResources().getStringArray(id))
                .contains(key);
    }

    @Override
    public boolean showChipGroup() {
        return true;
    }

    @Override
    protected void setup() {
        Pages.markAsOurs(itemView);
        chips = new ArrayList<>();
        try {
            Context context = itemView.getContext();
            for (String[] choice : choices()) {
                ContentChip chip = new ContentChip(context);
                chip.setText(choice[1]);
                chip.setOnClickListener(tapped -> choose(choice[0]));
                chips.add(chip);
                chipGroup.addView(chip);
            }
            ViewGroup content = Pages.content(itemView);
            if (content != null) {
                LinearLayout column = new LinearLayout(context);
                column.setOrientation(LinearLayout.VERTICAL);
                int side = Pages.dp(context, 16);
                column.setPadding(side, 0, side, 0);

                // As Sync's own pictures sit: a panel, 32dp in, and a picture 160dp tall.
                OnboardingFrameLayout panel = new OnboardingFrameLayout(context);
                picture = new ImageView(context);
                picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
                FrameLayout.LayoutParams inPanel = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Pages.dp(context, 160),
                        Gravity.CENTER);
                int margin = Pages.dp(context, 32);
                inPanel.setMargins(margin, margin, margin, margin);
                panel.addView(picture, inPanel);
                column.addView(panel, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                words = Pages.text(context, 18);
                words.setTextColor(Pages.textColor(itemView));
                LinearLayout.LayoutParams under = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                under.topMargin = Pages.dp(context, 16);
                column.addView(words, under);
                content.addView(column);
            }
            show();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "onboarding: could not build " + getTitle() + ": " + ex);
        }
    }

    private String current() {
        return isSwitch()
                ? String.valueOf(SyncUpSettings.flag(key(), Boolean.parseBoolean(fallback())))
                : SyncUpSettings.word(key(), fallback());
    }

    private void choose(String value) {
        SharedPreferences store = SyncUpSettings.store();
        if (store != null) {
            if (isSwitch()) {
                store.edit().putBoolean(key(), Boolean.parseBoolean(value)).apply();
            } else {
                store.edit().putString(key(), value).apply();
            }
        }
        show();
    }

    private void show() {
        String chosen = current();
        String[][] all = choices();
        for (int i = 0; i < chips.size(); i++) {
            boolean on = all[i][0].equals(chosen);
            chips.get(i).setSelected(on);
            if (on && words != null) {
                words.setText(all[i][2]);
            }
        }
        if (picture != null) {
            int id = Ids.drawable(pictures() + chosen);
            if (id != 0) {
                picture.setImageResource(id);
            }
        }
    }
}
