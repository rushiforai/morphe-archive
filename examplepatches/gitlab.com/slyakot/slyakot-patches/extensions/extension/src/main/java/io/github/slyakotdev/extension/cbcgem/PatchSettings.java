package io.github.slyakotdev.extension.cbcgem;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Set;

/**
 * The "Patch settings" page of CBC Gem's settings. It is built from the app's own layouts and styles
 * so that it looks like the page around it. On Android TV it is worked with the remote.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchSettings {
    private static final String TITLE = "Patch settings";

    private final Context context;
    private final Resources resources;
    private LinearLayout list;

    private PatchSettings(Context context) {
        this.context = context;
        resources = context.getResources();
    }

    /** The settings page was created. Puts an entry above the app's own list. */
    public static void attach(View page) {
        PlayerHooks.guard("patch settings", () -> {
            PatchSettings settings = new PatchSettings(page.getContext());
            View appList = page.findViewById(settings.id("settings_recycler_view", "id"));
            ViewGroup parent = (ViewGroup) appList.getParent();
            View entry = settings.textRow(parent, TITLE);
            entry.setOnClickListener(view -> PlayerHooks.guard("open patch settings", () -> settings.open(page)));
            parent.addView(entry, 0);
        });
    }

    /** The names of the pages under My Gem (Sign in) on Android TV. Adds this one at the top. */
    public static String[] tvPages(String[] pages) {
        String[] all = new String[pages.length + 1];
        all[0] = TITLE;
        System.arraycopy(pages, 0, all, 1, pages.length);
        return all;
    }

    /** OK was pressed on one of those names. */
    public static void onTvPageClicked(Context context, String name) {
        if (!TITLE.equals(name)) {
            return;
        }
        PlayerHooks.guard("open patch settings", () -> {
            Context activity = context;
            while (!(activity instanceof Activity)) {
                activity = ((ContextWrapper) activity).getBaseContext();
            }
            int theme = context.getResources().getIdentifier("Theme.Ott", "style", context.getPackageName());
            new PatchSettings(new ContextThemeWrapper(activity, theme))
                    .open(((Activity) activity).getWindow().getDecorView());
        });
    }

    private void open(View page) {
        Dialog dialog = new Dialog(context, id("Theme.Ott.FullScreenDialog", "style"));
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(onTv() ? 160 : 20);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(margin + insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    margin + insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });

        if (!onTv()) {
            root.addView(closeButton(dialog));
        }
        root.addView(text(TITLE, "TextAppearance.Ott.Title2", 8, 16));

        list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(24));
        ScrollView scroll = new ScrollView(context);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        if (skipEnabled()) {
            addPlayerSection();
        }
        if (homeEnabled()) {
            addHomeSection();
        }

        dialog.setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // The app's settings page can go away (rotation, a link) while this one is open.
        View.OnAttachStateChangeListener closeWithPage = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                dialog.dismiss();
            }
        };
        page.addOnAttachStateChangeListener(closeWithPage);
        dialog.setOnDismissListener(closed -> {
            page.removeOnAttachStateChangeListener(closeWithPage);
            if (homeEnabled()) {
                PlayerHooks.guard("refresh home", HomeScreen::refresh);
            }
        });
        dialog.show();
        if (onTv()) {
            // Rows cannot take the focus before they are laid out.
            list.post(list::requestFocus);
        }
    }

    private View closeButton(Dialog dialog) {
        ImageView back = new ImageView(context);
        back.setImageResource(id("ic_arrow_back", "drawable"));
        back.setColorFilter(0xffffffff);
        back.setContentDescription("Close");
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setOnClickListener(view -> dialog.dismiss());
        LinearLayout.LayoutParams backSize = new LinearLayout.LayoutParams(dp(48), dp(48));
        backSize.setMargins(-dp(12), dp(6), 0, 0);
        back.setLayoutParams(backSize);
        return back;
    }

    // region Sections

    private void addPlayerSection() {
        list.addView(text("Player", "TextAppearance.Ott.Title3", 16, 0));
        addLength("Rewind", PatchPreferences.REWIND, SkipLength.rewindSeconds());
        addLength("Fast forward", PatchPreferences.FORWARD, SkipLength.forwardSeconds());
    }

    private void addLength(String name, String key, int current) {
        View row = textRow(list, name + ": " + current + " seconds");
        row.setOnClickListener(view -> {
            String[] choices = new String[SkipLength.LENGTHS.length];
            int selected = -1;
            int now = PatchPreferences.number(key, current);
            for (int i = 0; i < choices.length; i++) {
                choices[i] = SkipLength.LENGTHS[i] + " seconds";
                if (SkipLength.LENGTHS[i] == now) {
                    selected = i;
                }
            }
            new AlertDialog.Builder(context, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(name)
                    .setSingleChoiceItems(choices, selected, (dialog, which) -> {
                        PatchPreferences.set(key, SkipLength.LENGTHS[which]);
                        label(row).setText(name + ": " + choices[which]);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        list.addView(row);
    }

    private void addHomeSection() {
        list.addView(text("Home screen", "TextAppearance.Ott.Title3", 32, 0));
        if (!onTv()) {
            addSwitch("Open the app on My Gem", PatchPreferences.isOn(PatchPreferences.OPEN_MY_GEM),
                    on -> PatchPreferences.set(PatchPreferences.OPEN_MY_GEM, on));
        }
        addSwitch("Show the large carousel", PatchPreferences.isOn(PatchPreferences.SHOW_CAROUSEL),
                on -> PatchPreferences.set(PatchPreferences.SHOW_CAROUSEL, on));

        list.addView(text("Rows to show", "TextAppearance.Ott.Title3", 32, 0));
        Set<String> offered = HomeScreen.titles();
        Set<String> hidden = PatchPreferences.hiddenRows();
        for (String title : offered) {
            addRowSwitch(title, title, !hidden.contains(title));
        }
        if (offered.isEmpty()) {
            list.addView(text("Open Home once, then come back here to choose its rows.",
                    "TextAppearance.Ott.Text2.Regular", 16, 0));
        }
        // Rows come and go (seasons, events). Keep hidden ones here so they can be brought back.
        for (String title : hidden) {
            if (!offered.contains(title)) {
                addRowSwitch(title, title + " (not on Home right now)", false);
            }
        }
    }

    private void addRowSwitch(String title, String label, boolean shown) {
        addSwitch(label, shown, on -> PatchPreferences.setRowHidden(title, !on));
    }

    // endregion

    // region Views

    private interface OnChange {
        void changed(boolean on);
    }

    private void addSwitch(String text, boolean on, OnChange onChange) {
        View row = inflate("ott_settings_switch", list);
        label(row).setText(text);
        CompoundButton toggle = row.findViewById(id("settings_switch", "id"));
        toggle.setChecked(on);
        toggle.setContentDescription(text);
        toggle.setOnCheckedChangeListener((view, checked) -> onChange.changed(checked));
        row.setOnClickListener(view -> toggle.toggle());
        if (onTv()) {
            // The remote moves from row to row, not to the switch in it.
            toggle.setFocusable(false);
            toggle.setClickable(false);
        } else {
            // The switch already says the text to screen readers.
            row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            label(row).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        list.addView(row);
    }

    private View textRow(ViewGroup parent, String text) {
        View row = inflate("ott_settings_text", parent);
        label(row).setText(text);
        return row;
    }

    private TextView label(View row) {
        return row.findViewById(id("settings_text", "id"));
    }

    private TextView text(String text, String style, int top, int bottom) {
        TextView view = new TextView(context);
        view.setTextAppearance(context, id(style, "style"));
        view.setTextColor(0xffffffff);
        view.setText(text);
        view.setPadding(0, dp(top), 0, dp(bottom));
        return view;
    }

    private View inflate(String layout, ViewGroup parent) {
        View row = LayoutInflater.from(context).inflate(id(layout, "layout"), parent, false);
        if (onTv()) {
            row.setFocusable(true);
            row.setBackground(focusBackground());
            row.setPadding(dp(16), 0, dp(16), 0);
        }
        return row;
    }

    /** Shows which row the remote is on. */
    private Drawable focusBackground() {
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(0x40ffffff);
        focused.setCornerRadius(dp(4));
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_focused}, focused);
        return background;
    }

    private int id(String name, String type) {
        int id = resources.getIdentifier(name, type, context.getPackageName());
        if (id == 0) {
            throw new IllegalStateException("Missing " + type + " " + name);
        }
        return id;
    }

    private int dp(int value) {
        return Math.round(value * resources.getDisplayMetrics().density);
    }

    // endregion

    // region Stubs

    /** Body supplied by the patch: whether this is the Android TV app. */
    private static boolean onTv() {
        return false;
    }

    /** Body supplied by the patch. */
    private static boolean homeEnabled() {
        return false;
    }

    /** Body supplied by the patch. */
    private static boolean skipEnabled() {
        return false;
    }

    // endregion
}
