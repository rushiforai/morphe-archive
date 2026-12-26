package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;
import com.laurencedawson.reddit_sync.ui.views.onboarding.OnboardingFrameLayout;
import com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.style.StylePreviewView;

/**
 * Which style Sync is drawn in, offered the way Sync offers its header and navigation: a chip per
 * style, a picture of it, and a few words about it. Only the styles in the build are offered,
 * read from the arrays the Style page is written from.
 *
 * @noinspection unused
 */
public class StylePage extends AbstractOnboardingViewHolder {
    private static final String KEY = "sync_up_style";

    // None of these may be given a value where it is declared: Sync's constructor calls setup()
    // before this class's initializers run, and an initializer would then wipe what it built.
    private List<ContentChip> chips;
    private String[] names;
    private String[] values;
    private StylePreviewView preview;
    private FrameLayout panel;
    private TextView words;

    public StylePage(ViewGroup parent) {
        super(parent);
    }

    /** Whether there is more than one style to choose between. */
    static boolean available() {
        return ResourceUtils.getIdentifier(ResourceType.ARRAY, KEY + "_values") != 0
                && values(Utils.getContext()).length > 1;
    }

    private static String[] values(Context context) {
        int id = ResourceUtils.getIdentifier(ResourceType.ARRAY, KEY + "_values");
        return id == 0 ? new String[0] : context.getResources().getStringArray(id);
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "outline_color_lens_24", "outline_palette_24");
    }

    @Override
    public String getTitle() {
        return "Style";
    }

    @Override
    public boolean showChipGroup() {
        return true;
    }

    @Override
    protected void setup() {
        Context context = itemView.getContext();
        Pages.markAsOurs(itemView);
        chips = new ArrayList<>();
        values = new String[0];
        try {
            values = values(context);
            int named = ResourceUtils.getIdentifier(ResourceType.ARRAY, KEY + "_entries");
            names = named == 0 ? values : context.getResources().getStringArray(named);

            for (int i = 0; i < values.length; i++) {
                ContentChip chip = new ContentChip(context);
                chip.setText(i < names.length ? names[i] : values[i]);
                String value = values[i];
                chip.setOnClickListener(tapped -> choose(value));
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
                panel = new OnboardingFrameLayout(context);
                preview = new StylePreviewView(context);
                FrameLayout.LayoutParams inPanel = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Pages.dp(context, 160),
                        Gravity.CENTER);
                int margin = Pages.dp(context, 32);
                inPanel.setMargins(margin, margin, margin, margin);
                panel.addView(preview, inPanel);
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
            Logger.printInfo(() -> "onboarding: could not build the Style page: " + ex);
        }
    }

    private String current() {
        String chosen = SyncUpSettings.word(KEY, null);
        if (chosen == null || chosen.isEmpty()) {
            chosen = values.length > 0 ? values[0] : "stock";
        }
        return chosen;
    }

    private void choose(String value) {
        SharedPreferences store = SyncUpSettings.store();
        if (store != null) {
            store.edit().putString(KEY, value).apply();
        }
        show();
    }

    private void show() {
        String chosen = current();
        for (int i = 0; i < chips.size(); i++) {
            chips.get(i).setSelected(values[i].equals(chosen));
        }
        if (words != null) {
            words.setText(describe(chosen));
        }
        if (preview != null) {
            preview.show(chosen);
        }
    }

    private static String describe(String style) {
        switch (style) {
            case "stock":
                return "Sync as it was made, in its own colors, with Monet and dark mode from "
                        + "Theme management.";
            case "glass":
                return "Panes of frosted glass over a soft wash of color, with rounded cards "
                        + "and a bar of glass.";
            case "expressive":
                return "Material 3 Expressive: bolder shapes, Material colors, and buttons that "
                        + "change shape when pressed.";
            default:
                return "";
        }
    }
}
