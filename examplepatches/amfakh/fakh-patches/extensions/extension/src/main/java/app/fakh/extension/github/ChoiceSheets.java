/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.GlassTabs;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.RowDrag;
import app.fakh.extension.shared.TabSheet;

/**
 * The Fakh Patches rows that open a sheet: the tabs of the navigation bar, its landscape position, the tab width and
 * the download folder. Each is the shared {@link TabSheet}, drawn in the colors of the app's own sheets. The patch tells this class the Settings
 * fragment, and adds a helper to it that sets the summary of a row.
 */
final class ChoiceSheets {
    /** Keys of the rows that open a sheet. */
    static final String NAV_TABS = "fakh_nav_tabs";
    static final String NAV_POSITION = "fakh_nav_position";
    static final String DOWNLOAD_LOCATION = NativeAssetDownload.FOLDER_KEY;
    static final String OVERRIDE_TAB_WIDTH = "fakh_tab_width";
    static final String HOME_HEADER_TEXT = HomeHeaderText.KEY;
    static final String PIN_RECENT_BRANCHES = BranchOrder.RECENT_FEATURE;
    static final String REPOSITORY_MENU = RepositoryMenu.FEATURE;
    static final String FILE_ICON_THEME = "fakh_file_icon_theme";
    static final String START_PAGE = StartPage.KEY;
    static final String SEARCH_DEFAULT = SearchDefault.KEY;
    static final String FONT_SIZE = FontSize.KEY;
    static final String FONT_STYLE = FontStyle.KEY;
    /** The row of the Theme page, which stands for the rows of every theme patch. */
    static final String THEME = "fakh_theme";
    private static final int[] RECENT_COUNTS = {0, 3, 5, 10, 15};
    private static final int[] TAB_WIDTHS = {2, 4, 8};
    private static final String[] START_PAGES = {StartPage.HOME, StartPage.ISSUES, StartPage.PULLS};
    private static final String[] HOME_MODES = {HomeHeaderText.MODE_USERNAME, HomeHeaderText.MODE_NAME, HomeHeaderText.MODE_HOME};
    /** The Fakh Patches page of the colors and the file icons. */
    static final String THEME_PAGE = "Theme";
    /** The tag of the scrolling column of a page, which the restart bar pads like the Settings list. */
    static final String PAGE_TAG = "fakh_page";
    private static final String SETTINGS_FRAGMENT = "com.github.android.settings.SettingsFragment";
    private static final String TAG = "FakhPatches";

    private static WeakReference<Object> fragment = new WeakReference<>(null);
    private static WeakReference<Activity> activity = new WeakReference<>(null);
    /** The preference of each row, to update its summary when the user chooses. */
    private static final Map<String, WeakReference<Object>> rows = new HashMap<>();

    private ChoiceSheets() {
    }

    /** Whether the row with this key opens a sheet instead of being a switch. */
    static boolean opens(String key) {
        return NAV_TABS.equals(key) || NAV_POSITION.equals(key) || DOWNLOAD_LOCATION.equals(key)
                || NavigationBar.BOTTOM_MARGIN.equals(key)
                || OVERRIDE_TAB_WIDTH.equals(key) || HOME_HEADER_TEXT.equals(key) || PIN_RECENT_BRANCHES.equals(key)
                || THEME.equals(key) || START_PAGE.equals(key) || SEARCH_DEFAULT.equals(key) || FONT_SIZE.equals(key)
                || FONT_STYLE.equals(key) || FontStyle.MONO_KEY.equals(key) || REPOSITORY_MENU.equals(key);
    }

    /** The Settings fragment, which the sheets are shown from. */
    static void settings(Object settings) {
        fragment = new WeakReference<>(settings);
    }

    /** Opens the sheet of the row [key] that the user tapped. */
    static void open(Activity from, String key, Object preference) {
        Object settings = fragment.get();
        if (settings == null) return;
        activity = new WeakReference<>(from);
        rows.put(key, new WeakReference<>(preference));
        try {
            if (NAV_TABS.equals(key)) openTabs();
            else if (NavigationBar.BOTTOM_MARGIN.equals(key)) openBottomMargin();
            else if (DOWNLOAD_LOCATION.equals(key)) openDownloadLocation();
            else if (OVERRIDE_TAB_WIDTH.equals(key)) openTabWidth();
            else if (HOME_HEADER_TEXT.equals(key)) openHomeHeaderText();
            else if (PIN_RECENT_BRANCHES.equals(key)) openRecentBranches();
            else if (START_PAGE.equals(key)) openStartPage();
            else if (SEARCH_DEFAULT.equals(key)) openSearchDefault();
            else if (FONT_SIZE.equals(key)) openFontSize();
            else if (FONT_STYLE.equals(key)) openFontStyle();
            else if (FontStyle.MONO_KEY.equals(key)) openFontStyle(true);
            else if (REPOSITORY_MENU.equals(key)) openRepositoryMenu();
            else if (THEME.equals(key)) PatchMenu.openPage(from, THEME_PAGE);
            else openPosition();
        } catch (RuntimeException error) {
            Log.w(TAG, "Choice sheet", error);
        }
    }

    /**
     * The sheet of tabs: a row per tab of the bar with its icon, a check while the tab is shown, and a handle to drag
     * it to another place. Home is checked, disabled and stays first. The bar is built once, so a restart is offered
     * when the sheet closes after a change.
     */
    private static void openTabs() {
        Activity from = activity.get();
        if (from == null || NavigationBar.allTabs.isEmpty()) return;
        int[] colors = colors(from);
        int surface = colors[0];
        int text = colors[1];
        int secondary = colors[2];
        int accent = colors[3];
        float density = from.getResources().getDisplayMetrics().density;
        int size = Math.round(24 * density);
        int grip = from.getResources().getIdentifier("drag_indicator_24", "drawable", from.getPackageName());
        boolean[] changed = {false};
        LinearLayout rows = new LinearLayout(from);
        rows.setOrientation(LinearLayout.VERTICAL);
        for (Object tab : NavigationBar.allTabs) {
            String name = NavigationBar.labelName(tab);
            int label = NavigationBar.labelId(tab);
            boolean home = NavigationBar.HOME_TAB.equals(name);
            LinearLayout row = (LinearLayout) TabSheet.checkRow(from, label == 0 ? name : from.getString(label),
                    !NavigationBar.hidden(name), !home, text, accent, checked -> {
                        Features.set(NavigationBar.HIDE_TAB + name, !checked);
                        changed[0] = true;
                    });
            row.setTag(name);
            ImageView icon = new ImageView(from);
            int iconId = NavigationBar.iconId(tab);
            if (iconId != 0) {
                Drawable drawable = from.getDrawable(iconId).mutate();
                drawable.setTint(text);
                icon.setImageDrawable(drawable);
            }
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(size, size);
            iconParams.setMarginEnd(Math.round(16 * density));
            row.addView(icon, 0, iconParams);
            ImageView handle = new ImageView(from);
            if (!home) {
                if (grip != 0) {
                    Drawable drawable = from.getDrawable(grip).mutate();
                    drawable.setTint(secondary);
                    handle.setImageDrawable(drawable);
                }
                handle.setOnTouchListener(new RowDrag(rows, row, surface, () -> {
                    StringBuilder order = new StringBuilder();
                    for (int i = 1; i < rows.getChildCount(); i++) {
                        if (order.length() > 0) order.append(',');
                        order.append(rows.getChildAt(i).getTag());
                    }
                    Features.setText(NavigationBar.TAB_ORDER, order.toString());
                    changed[0] = true;
                }));
            }
            LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(size, size);
            handleParams.setMarginEnd(Math.round(12 * density));
            row.addView(handle, 0, handleParams);
            rows.addView(row);
        }
        TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Navigation bar tabs"),
                I18n.tr("Home is always shown first. Drag the handle to sort."), surface, text, secondary, rows, () -> {
                    if (!changed[0]) return;
                    refreshSummary(NAV_TABS);
                    MaterialYou.showRestartBar(from);
                });
    }

    /** The sheet of the repository screen's items: a check each, and the unchecked ones are left out of the screen. */
    private static void openRepositoryMenu() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        LinearLayout rows = new LinearLayout(from);
        rows.setOrientation(LinearLayout.VERTICAL);
        float density = from.getResources().getDisplayMetrics().density;
        int side = Math.round(24 * density);
        for (String[] item : RepositoryMenu.ITEMS) {
            LinearLayout row = (LinearLayout) TabSheet.checkRow(from, I18n.tr(item[1]), !RepositoryMenu.hidden(item[0]),
                    true, colors[1], colors[3], checked -> RepositoryMenu.hide(item[0], !checked));
            // The tile the app draws for the item on the repository screen: its icon on its color.
            int icon = from.getResources().getIdentifier(item[2], "drawable", from.getPackageName());
            int color = from.getResources().getIdentifier(item[3], "color", from.getPackageName());
            if (icon != 0 && color != 0) {
                GradientDrawable tile = new GradientDrawable();
                tile.setColor(from.getColor(color));
                tile.setCornerRadius(6 * density);
                ImageView image = new ImageView(from);
                Drawable drawable = from.getDrawable(icon).mutate();
                drawable.setTint("menuButtonOtherBackground".equals(item[3]) ? colors[1] : Color.WHITE);
                image.setImageDrawable(drawable);
                image.setBackground(tile);
                int pad = Math.round(4 * density);
                image.setPadding(pad, pad, pad, pad);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(side, side);
                params.setMarginEnd(Math.round(16 * density));
                row.addView(image, 0, params);
            }
            rows.addView(row);
        }
        TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Repository menu"),
                I18n.tr("Unchecked items are hidden from the repository screen."), colors[0], colors[1], colors[2], rows,
                () -> refreshSummary(REPOSITORY_MENU));
    }

    /** The sheet of the landscape bar position: left or right, chosen with a tap, which also closes it. */
    private static void openPosition() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, new String[] {I18n.tr("Left"), I18n.tr("Right")},
                Features.saved(NavigationBar.NAV_RIGHT) ? 1 : 0, colors[1], colors[3], colors[2], index -> {
                    boolean right = index == 1;
                    boolean moved = right != Features.saved(NavigationBar.NAV_RIGHT);
                    Features.set(NavigationBar.NAV_RIGHT, right);
                    if (sheet[0] != null) sheet[0].close();
                    if (!moved) return;
                    refreshSummary(NAV_POSITION);
                    MaterialYou.showRestartBar(from);
                });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content),
                I18n.tr("Landscape navigation bar position"), null, colors[0], colors[1], colors[2], rows, null);
    }

    /** The sheet of the tab width in code, chosen with a tap, which also closes it. */
    private static void openTabWidth() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[TAB_WIDTHS.length];
        int chosen = 0;
        for (int i = 0; i < TAB_WIDTHS.length; i++) {
            labels[i] = spaces(TAB_WIDTHS[i]);
            if (TAB_WIDTHS[i] == MarkdownSettings.pickedTabWidth()) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            Features.setText(MarkdownSettings.TAB_WIDTH, String.valueOf(TAB_WIDTHS[index]));
            // A width other than the app's 8 turns on the switch that the Code Options screen shows.
            if (TAB_WIDTHS[index] != 8) Features.set(OVERRIDE_TAB_WIDTH, true);
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(OVERRIDE_TAB_WIDTH);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Override tab width"),
                I18n.tr("In files, diffs and code blocks. The app uses 8."), colors[0], colors[1], colors[2], rows,
                null);
    }

    /** Opens the portrait navigation bar's bottom margin choices. */
    private static void openBottomMargin() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[12];
        int chosen = 0;
        for (int i = 0; i < labels.length; i++) {
            int margin = -12 + 4 * i;
            labels[i] = margin + " dp";
            if (Math.abs(margin - NavigationBar.bottomMarginDp()) < Math.abs(-12 + 4 * chosen - NavigationBar.bottomMarginDp())) {
                chosen = i;
            }
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            int margin = -12 + 4 * index;
            if (margin != NavigationBar.bottomMarginDp()) {
                Features.setText(NavigationBar.BOTTOM_MARGIN, String.valueOf(margin));
                MaterialYou.showRestartBar(from);
            }
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(NavigationBar.BOTTOM_MARGIN);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Navigation bar bottom margin"),
                null, colors[0], colors[1], colors[2], rows, null);
    }

    /** A tab width as the sheet and its row word it. */
    private static String spaces(int width) {
        return width + " " + I18n.tr("spaces");
    }

    /**
     * The colors a sheet is drawn in: the raised surface of the app's own sheets, then the primary and secondary text
     * and the accent.
     */
    static int[] colors(Activity from) {
        TypedArray theme = from.obtainStyledAttributes(new int[] {android.R.attr.colorBackground,
                android.R.attr.textColorPrimary, android.R.attr.textColorSecondary, android.R.attr.colorAccent});
        int raised = from.getResources().getIdentifier("backgroundElevatedPrimary", "color", from.getPackageName());
        int surface = raised != 0 ? from.getColor(raised) : theme.getColor(0, Color.WHITE);
        int text = theme.getColor(1, Color.BLACK);
        int[] colors = {surface, text, theme.getColor(2, Color.GRAY), theme.getColor(3, text)};
        theme.recycle();
        return colors;
    }

    /** Draws the field, buttons and status of a link input again in other colors, as {@link #colors} lists them. */
    static void restyle(View root, int[] colors) {
        EditText input = root.findViewWithTag("fakh_input");
        if (input != null) {
            input.setTextColor(colors[1]);
            input.setHintTextColor(colors[2]);
            input.setBackgroundTintList(ColorStateList.valueOf(colors[3]));
        }
        TextView install = root.findViewWithTag("fakh_install");
        if (install != null && install.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) install.getBackground()).setColor(colors[3]);
        }
        TextView chip = root.findViewWithTag("fakh_chip");
        if (chip != null && chip.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) chip.getBackground()).setColor(blend(colors[0], colors[1]));
            chip.setTextColor(colors[1]);
        }
        TextView status = root.findViewWithTag("fakh_status");
        if (status != null) status.setTextColor(colors[2]);
    }

    /** Sets the summary of the row [key] to what it should show now. */
    static void refreshSummary(String key) {
        try {
            WeakReference<Object> row = rows.get(key);
            if (row == null || row.get() == null) return;
            for (Method method : Class.forName(SETTINGS_FRAGMENT).getDeclaredMethods()) {
                if (method.getName().equals("fakhSummary")) method.invoke(null, row.get(), summary(key));
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Summary", error);
        }
    }

    /** The sheet of the download subfolder under Download, with a text field and Save button. */
    private static void openDownloadLocation() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        int text = colors[1];
        int secondary = colors[2];
        int accent = colors[3];
        float density = from.getResources().getDisplayMetrics().density;
        int padH = Math.round(20 * density);
        int padV = Math.round(12 * density);

        LinearLayout content = new LinearLayout(from);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padH, 0, padH, padV);

        EditText input = new EditText(from);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(NativeAssetDownload.folder());
        input.setHint(NativeAssetDownload.DEFAULT_FOLDER);
        input.setTextColor(text);
        input.setHintTextColor(secondary);
        input.setBackgroundTintList(ColorStateList.valueOf(accent));
        input.setSelection(input.getText().length());
        content.addView(input);

        TabSheet[] sheet = new TabSheet[1];
        TextView save = new TextView(from);
        save.setText(I18n.tr("Save"));
        save.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        save.setTextColor(Color.WHITE);
        save.setGravity(Gravity.CENTER);
        save.setPadding(padH, padV, padH, padV);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(accent);
        pill.setCornerRadius(12 * density);
        save.setBackground(pill);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        saveParams.topMargin = Math.round(16 * density);
        save.setOnClickListener(v -> {
            Features.setText(DOWNLOAD_LOCATION, NativeAssetDownload.sanitize(input.getText().toString()));
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(DOWNLOAD_LOCATION);
        });
        content.addView(save, saveParams);

        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content),
                I18n.tr("Download location"),
                I18n.tr("Use \"/\" for nested folders, for example LinkedIn/Media. Leave empty to save directly in the main folder.")
                        .replace("LinkedIn/Media", "GitHub/APKs"),
                colors[0], text, secondary, content, null);
    }

    /** The first color with a little of the second over it. */
    static int blend(int base, int over) {
        return Color.rgb((Color.red(base) * 92 + Color.red(over) * 8) / 100,
                (Color.green(base) * 92 + Color.green(over) * 8) / 100,
                (Color.blue(base) * 92 + Color.blue(over) * 8) / 100);
    }

    /** The name of the icon theme in use, or Off. */
    static String fileIconThemeName() {
        String id = Features.text(FILE_ICON_THEME, "");
        SavedTheme theme = id.isEmpty() ? null : SavedTheme.read(new File(FileIcons.root(), id));
        return theme == null ? I18n.tr("Off") : theme.displayName;
    }


    /** The files and folders a card shows the icons of, in the order of the grid. */
    private static final String[][] SAMPLES = {
            {"src", "d"}, {"README.md", "f"}, {".gitignore", "f"},
            {"package.json", "f"}, {"tsconfig.json", "f"}, {"build.gradle", "f"},
    };

    /** Installs the extension a link points to and returns the id of its folder. */
    interface Installer {
        String install(String link) throws java.io.IOException;
    }

    /**
     * The field for the link of an extension, with a button that pastes the clipboard while the field is empty and
     * installs the link once it holds one, a shortcut to search Open VSX, and a line for the outcome.
     *
     * @param search    The Open VSX search the shortcut opens.
     * @param installer What installs a link, off the main thread.
     * @param installed What runs on the main thread with the id of an installed extension, and returns the line to show.
     */
    static View linkInput(Activity from, int[] colors, String search, Installer installer,
            java.util.function.Function<String, String> installed) {
        int text = colors[1];
        int secondary = colors[2];
        int accent = colors[3];
        float density = from.getResources().getDisplayMetrics().density;
        int padH = Math.round(16 * density);
        int padV = Math.round(12 * density);

        LinearLayout content = new LinearLayout(from);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout add = new LinearLayout(from);
        add.setOrientation(LinearLayout.HORIZONTAL);
        add.setGravity(Gravity.CENTER_VERTICAL);
        EditText input = new EditText(from);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setOnEditorActionListener((view, action, event) -> {
            ((android.view.inputmethod.InputMethodManager) from.getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(view.getWindowToken(), 0);
            return true;
        });
        input.setHint("Open VSX link");
        input.setTextColor(text);
        input.setHintTextColor(secondary);
        input.setBackgroundTintList(ColorStateList.valueOf(accent));
        add.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView install = pill(from, I18n.tr("Paste"), accent, Color.WHITE, density, padH, padV);
        input.setTag("fakh_input");
        install.setTag("fakh_install");
        TextView chip = pill(from, "Open VSX \u2197", blend(colors[0], text), text,
                density, Math.round(12 * density), padV);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        chip.setTag("fakh_chip");
        chip.setOnClickListener(v -> from.startActivity(new android.content.Intent(
                android.content.Intent.ACTION_VIEW, android.net.Uri.parse(search))));
        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        chipParams.setMarginStart(padH / 2);
        add.addView(chip, chipParams);
        LinearLayout.LayoutParams installParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        installParams.setMarginStart(padH / 2);
        add.addView(install, installParams);
        content.addView(add);

        TextView status = new TextView(from);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        status.setTextColor(secondary);
        status.setTag("fakh_status");
        // The line takes room only while it says something.
        status.setVisibility(View.GONE);
        status.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                status.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
            }
        });
        status.setPadding(0, padV / 2, 0, padV / 2);
        content.addView(status);

        // With nothing typed the button pastes the clipboard, with a link in the field it installs it.
        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                install.setText(I18n.tr(s.toString().trim().isEmpty() ? "Paste" : "Install"));
            }
        });
        install.setOnClickListener(v -> {
            String link = input.getText().toString().trim();
            if (link.isEmpty()) {
                android.content.ClipData clip = ((android.content.ClipboardManager) from
                        .getSystemService(Context.CLIPBOARD_SERVICE)).getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
                    input.setText(clip.getItemAt(0).getText().toString().trim());
                }
                return;
            }
            install.setEnabled(false);
            status.setText(I18n.tr("Installing..."));
            new Thread(() -> {
                String error = null;
                String id = null;
                try {
                    id = installer.install(link);
                } catch (java.io.IOException | RuntimeException e) {
                    error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                }
                String failure = error;
                String saved = id;
                from.runOnUiThread(() -> {
                    install.setEnabled(true);
                    if (failure != null) {
                        status.setText(I18n.f("Could not install the theme: %1$s", failure));
                        return;
                    }
                    input.setText("");
                    status.setText(installed.apply(saved));
                });
            }).start();
        });
        return content;
    }

    /** Where the page scrolled to before it was recreated, put back once the new one is laid out. */
    private static int pageScroll;

    /** Recreates the screen and keeps the page where it is scrolled. */
    static void recreatePage(Activity from) {
        View scroll = from.findViewById(android.R.id.content).findViewWithTag(PAGE_TAG);
        pageScroll = scroll == null ? 0 : scroll.getScrollY();
        from.recreate();
    }

    /**
     * Shows a page of a hint, then a fixed part that stays in view, then a scrolling column of [parts], in place of the
     * Settings list.
     *
     * @param fixed What stays under the hint while the rest scrolls, or null.
     */
    static void showPage(Activity from, String hintText, View fixed, View... parts) {
        float density = from.getResources().getDisplayMetrics().density;
        int padH = Math.round(16 * density);
        int padV = Math.round(12 * density);
        LinearLayout content = new LinearLayout(from);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padH, 0, padH, padV);
        for (View part : parts) content.addView(part);
        TextView hint = new TextView(from);
        hint.setText(hintText);
        hint.setTextColor(colors(from)[2]);
        hint.setTextSize(14);
        hint.setPadding(padH, padV, padH, padV);
        ScrollView scroll = new ScrollView(from);
        scroll.setTag(PAGE_TAG);
        scroll.addView(content);
        int restore = pageScroll;
        if (restore > 0) {
            scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    if (content.getHeight() == 0) return;
                    scroll.removeOnLayoutChangeListener(this);
                    pageScroll = 0;
                    scroll.scrollTo(0, restore);
                }
            });
        }
        LinearLayout column = new LinearLayout(from);
        column.setOrientation(LinearLayout.VERTICAL);
        if (!hintText.isEmpty()) column.addView(hint);
        if (fixed != null) {
            fixed.setPadding(padH, 0, padH, 0);
            column.addView(fixed);
        }
        column.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        showOnPage(from, column, 0);
    }

    /**
     * Puts a layout in place of the empty list of the Settings page, which keeps the app's toolbar, back button and
     * transition. The list is built a little after the page, so this waits for it.
     */
    private static void showOnPage(Activity from, View column, int attempt) {
        ViewGroup root = from.findViewById(android.R.id.content);
        View list = root == null ? null : root.findViewById(
                from.getResources().getIdentifier("recycler_view", "id", from.getPackageName()));
        if (list == null || !(list.getParent() instanceof ViewGroup)) {
            if (attempt < 20 && root != null) root.postDelayed(() -> showOnPage(from, column, attempt + 1), 50);
            return;
        }
        ViewGroup parent = (ViewGroup) list.getParent();
        list.setVisibility(View.GONE);
        column.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), 0);
        // The list's bottom padding goes inside the scrolling part, so the grid still shows under the system bars.
        View scroll = column.findViewWithTag(PAGE_TAG);
        if (scroll instanceof ViewGroup) {
            ((ViewGroup) scroll).setClipToPadding(false);
            scroll.setPadding(scroll.getPaddingLeft(), scroll.getPaddingTop(), scroll.getPaddingRight(),
                    Math.max(scroll.getPaddingBottom(), list.getPaddingBottom()));
        }
        // The column fills the page even when the grid is short, so a preview's background reaches the bottom.
        ViewGroup.LayoutParams params = list.getLayoutParams();
        params.height = ViewGroup.LayoutParams.MATCH_PARENT;
        parent.addView(column, parent.indexOfChild(list) + 1, params);
        // The list's container wraps its content; on this page it takes the rest of the screen.
        if (parent.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams fill = (LinearLayout.LayoutParams) parent.getLayoutParams();
            fill.height = 0;
            fill.weight = 1f;
            parent.setLayoutParams(fill);
        }
        // A restart bar drawn before the column was there padded the hidden list; it pads the column now.
        column.post(() -> MaterialYou.refreshRestartBar(from));
    }

    /** Fills the grid with the card of the app's icons and the card of each saved theme, two to a row. */
    static void fillThemeGrid(Activity from, LinearLayout grid, int[] colors, Runnable refresh) {
        grid.removeAllViews();
        float density = from.getResources().getDisplayMetrics().density;
        boolean light = (from.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                != Configuration.UI_MODE_NIGHT_YES;
        List<SavedTheme> saved = SavedTheme.list(FileIcons.root());
        String active = Features.text(FILE_ICON_THEME, "");
        boolean known = false;
        for (SavedTheme theme : saved) known |= theme.id.equals(active);
        int icon = Math.round(28 * density);

        List<View> cards = new ArrayList<>();
        // The app's own icons: a blue folder and gray files, as its file list draws them.
        List<Drawable> own = new ArrayList<>();
        for (int i = 0; i < SAMPLES.length; i++) {
            boolean folder = i < 3;
            Drawable drawable = from.getDrawable(from.getResources().getIdentifier(
                    folder ? "ic_file_directory_fill_24" : "ic_file_24", "drawable", from.getPackageName()));
            if (drawable != null) {
                drawable = drawable.mutate();
                drawable.setTint(folder ? 0xFF54AEFF : 0xFF8B949E);
            }
            own.add(drawable);
        }
        int panel = blend(colors[0], colors[1]);
        cards.add(themeCard(from, colors, I18n.tr("GitHub's icons"), I18n.tr("Default"), null, iconPreview(from, own),
                panel, !known, v -> chooseTheme(from, null, refresh), null));

        for (SavedTheme theme : saved) {
            List<Drawable> previews = new ArrayList<>();
            for (String[] sample : SAMPLES) {
                Bitmap bitmap = FileIcons.preview(theme.dir, sample[0], sample[1].equals("d"), light, icon);
                previews.add(bitmap == null ? null : new BitmapDrawable(from.getResources(), bitmap));
            }
            File logoFile = theme.logo();
            Bitmap logo = logoFile == null ? null : BitmapFactory.decodeFile(logoFile.getPath());
            cards.add(themeCard(from, colors, theme.displayName,
                    theme.publisher(), logo, iconPreview(from, previews), panel,
                    theme.id.equals(active), v -> chooseTheme(from, theme, refresh), v -> {
                        ThemePage.confirmIcons(from, colors, theme, logo, refresh);
                        return true;
                    }));
        }

        addCardRows(from, grid, cards);
    }

    /** Adds cards to a grid, two to a row. */
    static void addCardRows(Activity from, LinearLayout grid, List<View> cards) {
        int gap = Math.round(12 * from.getResources().getDisplayMetrics().density);
        for (int i = 0; i < cards.size(); i += 2) {
            LinearLayout row = new LinearLayout(from);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 2; j++) {
                View card = i + j < cards.size() ? cards.get(i + j) : new View(from);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (j == 1) params.setMarginStart(gap);
                row.addView(card, params);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = gap;
            grid.addView(row, rowParams);
        }
    }

    /** Asks, in a card at the bottom of the screen, whether to remove a saved extension from the phone. */
    static void confirmDelete(Activity from, int[] colors, String title, String[] details, Bitmap logo,
            Runnable onDelete) {
        confirmDelete(from, colors, title, details, logo, I18n.tr("Delete Pack"), onDelete);
    }

    /** Asks, in a card at the bottom of the screen, whether to go on with a deletion that the button [action] names. */
    static void confirmDelete(Activity from, int[] colors, String title, String[] details, Bitmap logo,
            String action, Runnable onDelete) {
        float density = from.getResources().getDisplayMetrics().density;
        int pad = Math.round(24 * density);
        Dialog dialog = new Dialog(from);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(from);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(28 * density);
        shape.setColor(blend(colors[0], colors[1]));
        card.setBackground(shape);

        LinearLayout head = new LinearLayout(from);
        head.setGravity(Gravity.CENTER_VERTICAL);
        if (logo != null) {
            ImageView mark = new ImageView(from);
            mark.setImageBitmap(logo);
            int side = Math.round(40 * density);
            LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(side, side);
            markParams.setMarginEnd(Math.round(14 * density));
            head.addView(mark, markParams);
        }
        LinearLayout names = new LinearLayout(from);
        names.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(from);
        name.setText(title);
        name.setTextColor(colors[1]);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        names.addView(name);
        for (String detail : details) {
            TextView line = new TextView(from);
            line.setText(detail);
            line.setTextColor(colors[2]);
            line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            names.addView(line);
        }
        head.addView(names, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(head);


        LinearLayout buttons = new LinearLayout(from);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, Math.round(20 * density), 0, 0);
        int padH = Math.round(20 * density);
        int padV = Math.round(10 * density);
        TextView cancel = pill(from, I18n.tr("Cancel"), Color.TRANSPARENT, colors[1], density, padH, padV);
        ripple(cancel, colors[1], density);
        cancel.setOnClickListener(v -> dialog.dismiss());
        TextView delete = pill(from, action, 0xFFD1242F, Color.WHITE, density, padH, padV);
        ripple(delete, Color.WHITE, density);
        delete.setOnClickListener(v -> {
            dialog.dismiss();
            onDelete.run();
        });
        buttons.addView(cancel);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        deleteParams.setMarginStart(Math.round(8 * density));
        buttons.addView(delete, deleteParams);
        card.addView(buttons);

        dialog.setContentView(card);
        android.view.Window window = dialog.getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);
        window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        android.view.WindowManager.LayoutParams params = window.getAttributes();
        params.horizontalMargin = 0;
        params.y = Math.round(16 * density);
        params.dimAmount = 0.6f;
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setAttributes(params);
        dialog.show();
    }

    /** Switches to a saved theme, or to the app's icons for null; icons already handed out keep theirs until a restart. */
    private static void chooseTheme(Activity from, SavedTheme theme, Runnable refresh) {
        String id = theme == null ? "" : theme.id;
        if (id.equals(Features.text(FILE_ICON_THEME, ""))) return;
        Features.setText(FILE_ICON_THEME, id);
        FileIcons.use(theme == null ? null : theme.dir);
        refreshSummary(THEME);
        MaterialYou.showRestartBar(from);
        refresh.run();
    }

    /** Removes a saved theme from the phone. */
    static void deleteTheme(Activity from, SavedTheme theme, Runnable refresh) {
        if (theme.id.equals(Features.text(FILE_ICON_THEME, ""))) chooseTheme(from, null, () -> { });
        IconThemeInstaller.deleteTree(theme.dir);
        refresh.run();
    }

    /** The six icons of an icon theme card, in two rows of three. */
    private static View iconPreview(Activity from, List<Drawable> icons) {
        float density = from.getResources().getDisplayMetrics().density;
        LinearLayout previews = new LinearLayout(from);
        previews.setOrientation(LinearLayout.VERTICAL);
        previews.setGravity(Gravity.CENTER);
        previews.setPadding(0, Math.round(14 * density), 0, Math.round(14 * density));
        int icon = Math.round(28 * density);
        for (int row = 0; row < 2; row++) {
            LinearLayout line = new LinearLayout(from);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < 3; column++) {
                ImageView view = new ImageView(from);
                Drawable drawable = icons.get(row * 3 + column);
                if (drawable != null) view.setImageDrawable(drawable);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, icon, 1f);
                params.topMargin = row == 1 ? Math.round(14 * density) : 0;
                line.addView(view, params);
            }
            previews.addView(line);
        }
        return previews;
    }

    /**
     * One card of the grid: a panel with a preview, then the name with the logo of the extension and a line under it.
     * The chosen card has an accent border and a check on its panel.
     */
    static View themeCard(Activity from, int[] colors, String title, String subtitle, Bitmap logo,
            View preview, int panelColor, boolean chosen, View.OnClickListener tap, View.OnLongClickListener hold) {
        float density = from.getResources().getDisplayMetrics().density;
        int surface = colors[0];
        int text = colors[1];
        int secondary = colors[2];
        int accent = colors[3];
        int pad = Math.round(8 * density);

        LinearLayout card = new LinearLayout(from);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable frame = new GradientDrawable();
        frame.setCornerRadius(24 * density);
        frame.setColor(Color.TRANSPARENT);
        frame.setStroke(Math.round(2 * density), chosen ? accent : Color.TRANSPARENT);
        card.setBackground(frame);
        card.setOnClickListener(tap);
        if (hold != null) card.setOnLongClickListener(hold);

        // The panel is the sheet's color with a little of the text color over it.
        FrameLayout panel = new FrameLayout(from);
        GradientDrawable panelShape = new GradientDrawable();
        panelShape.setCornerRadius(18 * density);
        panelShape.setColor(panelColor);
        panelShape.setStroke(Math.round(density), (text & 0xFFFFFF) | 0x33000000);
        panel.setBackground(panelShape);
        panel.addView(preview);
        if (chosen) {
            TextView check = new TextView(from);
            check.setText("\u2713");
            check.setTextColor(Color.WHITE);
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            check.setGravity(Gravity.CENTER);
            GradientDrawable badge = new GradientDrawable();
            badge.setShape(GradientDrawable.OVAL);
            badge.setColor(accent);
            check.setBackground(badge);
            int size = Math.round(24 * density);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
            params.setMargins(0, Math.round(6 * density), Math.round(6 * density), 0);
            panel.addView(check, params);
        }
        card.addView(panel);

        LinearLayout name = new LinearLayout(from);
        name.setOrientation(LinearLayout.HORIZONTAL);
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setPadding(Math.round(4 * density), Math.round(10 * density), 0, 0);
        if (logo != null) {
            ImageView mark = new ImageView(from);
            mark.setImageBitmap(logo);
            mark.setClipToOutline(true);
            mark.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 5 * density);
                }
            });
            LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(Math.round(20 * density), Math.round(20 * density));
            markParams.setMarginEnd(Math.round(8 * density));
            name.addView(mark, markParams);
        }
        TextView heading = new TextView(from);
        heading.setText(title);
        heading.setTextColor(text);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        heading.setSingleLine(true);
        heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.addView(heading, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(name);

        TextView line = new TextView(from);
        line.setText(chosen ? I18n.tr("In use") : subtitle);
        line.setTextColor(secondary);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        line.setPadding(Math.round(4 * density), Math.round(2 * density), 0, 0);
        card.addView(line);
        return card;
    }

    /** Lays a press ripple of the color over the button's own background, clipped to a rounded rectangle. */
    private static void ripple(View button, int color, float density) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(12 * density);
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf((color & 0x00FFFFFF) | 0x33000000), button.getBackground(), mask));
    }

    /** A rounded button: filled with [fill] unless it is 0, in which case it is plain text. */
    static TextView pill(Context context, String label, int fill, int color, float density, int padH, int padV) {
        TextView button = new TextView(context);
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTextColor(color);
        button.setGravity(Gravity.CENTER);
        button.setPadding(padH, padV, padH, padV);
        if (fill != 0) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(fill);
            shape.setCornerRadius(12 * density);
            button.setBackground(shape);
        }
        return button;
    }

    /** The sheet of what the Home header shows: Username, Name, or Home. */
    private static void openHomeHeaderText() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[HOME_MODES.length];
        for (int i = 0; i < HOME_MODES.length; i++) labels[i] = HomeHeaderText.choice(HOME_MODES[i]);
        String current = HomeHeaderText.mode();
        int chosen = 0;
        for (int i = 0; i < HOME_MODES.length; i++) {
            if (HOME_MODES[i].equals(current)) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            boolean changed = !HOME_MODES[index].equals(HomeHeaderText.mode());
            Features.setText(HOME_HEADER_TEXT, HOME_MODES[index]);
            if (sheet[0] != null) sheet[0].close();
            if (!changed) return;
            refreshSummary(HOME_HEADER_TEXT);
            MaterialYou.showRestartBar(from);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Home header text"),
                null, colors[0], colors[1], colors[2], rows, null);
    }

    /** The sheet of the screen the app opens on: Home, Issues or Pull requests, chosen with a tap, which also closes it. */
    private static void openStartPage() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[START_PAGES.length];
        int chosen = 0;
        for (int i = 0; i < START_PAGES.length; i++) {
            labels[i] = StartPage.choice(START_PAGES[i]);
            if (START_PAGES[i].equals(StartPage.page())) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            Features.setText(START_PAGE, START_PAGES[index]);
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(START_PAGE);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Start page"),
                I18n.tr("The screen the app opens on when you start it from the launcher."), colors[0], colors[1],
                colors[2], rows, null);
    }

    /** The sheet of the text size: a percentage of the system's, chosen with a tap, which also closes it. */
    private static void openFontSize() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[FontSize.PERCENTS.length];
        int chosen = 0;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = FontSize.choice(FontSize.PERCENTS[i]);
            if (FontSize.PERCENTS[i] == FontSize.percent()) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            boolean changed = FontSize.PERCENTS[index] != FontSize.percent();
            Features.setText(FONT_SIZE, String.valueOf(FontSize.PERCENTS[index]));
            if (sheet[0] != null) sheet[0].close();
            if (!changed) return;
            refreshSummary(FONT_SIZE);
            MaterialYou.showRestartBar(from);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Font size"),
                I18n.tr("The size of the text in the app, compared to your system font size."), colors[0], colors[1],
                colors[2], rows, null);
    }

    /** The sheet of the font style: the app's own font, the system's or a font file, chosen with a tap, which also closes it. */
    private static void openFontStyle() {
        openFontStyle(false);
    }

    /** Opens the font choices for prose or code. */
    private static void openFontStyle(boolean mono) {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] styles = {FontStyle.DEFAULT, FontStyle.SYSTEM, FontStyle.CUSTOM};
        String[] labels = new String[styles.length];
        int chosen = 0;
        for (int i = 0; i < styles.length; i++) {
            labels[i] = FontStyle.choice(styles[i], mono);
            if (styles[i].equals(FontStyle.style(mono))) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            if (FontStyle.CUSTOM.equals(styles[index])) {
                // A tap on the font file always asks for a file, so it also replaces the one kept.
                if (sheet[0] != null) sheet[0].close();
                FontStyle.pick(from, mono, () -> {
                    refreshSummary(mono ? FontStyle.MONO_KEY : FONT_STYLE);
                    MaterialYou.showRestartBar(from);
                });
                return;
            }
            boolean changed = !styles[index].equals(FontStyle.style(mono));
            Features.setText(mono ? FontStyle.MONO_KEY : FONT_STYLE, styles[index]);
            if (sheet[0] != null) sheet[0].close();
            if (!changed) return;
            refreshSummary(mono ? FontStyle.MONO_KEY : FONT_STYLE);
            MaterialYou.showRestartBar(from);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr(mono ? "Monospace font style" : "Font style"),
                I18n.tr(mono ? "The font used for code." : "The font of the text in the app: its own, your system font or a font file you pick. Code keeps its monospace font."), colors[0], colors[1],
                colors[2], rows, null);
    }

    /** The sheet of how many recently pushed branches the branch picker lists first. */
    private static void openRecentBranches() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[RECENT_COUNTS.length];
        int chosen = 0;
        for (int i = 0; i < RECENT_COUNTS.length; i++) {
            labels[i] = recent(RECENT_COUNTS[i]);
            if (RECENT_COUNTS[i] == BranchOrder.recentCount()) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            BranchOrder.setRecentCount(RECENT_COUNTS[index]);
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(PIN_RECENT_BRANCHES);
        });
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Pin recent branches"),
                I18n.tr("Recently pushed branches listed first in the branch picker."), colors[0], colors[1],
                colors[2], rows, null);
    }

    /** A number of recent branches as the sheet and its row word it. */
    /** The sheet of the category Enter opens in search: Code, Repositories, Issues and so on, chosen with a tap. */
    private static void openSearchDefault() {
        Activity from = activity.get();
        if (from == null) return;
        int[] colors = colors(from);
        String[] labels = new String[SearchDefault.CATEGORIES.length];
        int chosen = 0;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = SearchDefault.choice(SearchDefault.CATEGORIES[i]);
            if (SearchDefault.CATEGORIES[i].equals(SearchDefault.category())) chosen = i;
        }
        TabSheet[] sheet = new TabSheet[1];
        View rows = TabSheet.radioRows(from, labels, chosen, colors[1], colors[3], colors[2], index -> {
            Features.setText(SEARCH_DEFAULT, SearchDefault.CATEGORIES[index]);
            if (sheet[0] != null) sheet[0].close();
            refreshSummary(SEARCH_DEFAULT);
        });
        // The icon of each category as the search suggestions draw it.
        String[] icons = {"ic_search_24", "ic_code_24", "ic_repo_24", "ic_issue_opened_24", "ic_git_pull_request_24", "ic_person_24",
                "ic_organization_24"};
        float density = from.getResources().getDisplayMetrics().density;
        int size = Math.round(24 * density);
        for (int i = 0; i < icons.length; i++) {
            int iconId = from.getResources().getIdentifier(icons[i], "drawable", from.getPackageName());
            if (iconId == 0) continue;
            Drawable drawable = from.getDrawable(iconId).mutate();
            drawable.setTint(colors[1]);
            ImageView icon = new ImageView(from);
            icon.setImageDrawable(drawable);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(Math.round(16 * density));
            ((LinearLayout) ((LinearLayout) rows).getChildAt(i)).addView(icon, 0, params);
        }
        sheet[0] = TabSheet.show(from, from.findViewById(android.R.id.content), I18n.tr("Default search category"),
                I18n.tr("Opens this category when you press Enter in search."), colors[0], colors[1], colors[2], rows, null);
    }

    private static String recent(int count) {
        return count == 0 ? I18n.tr("Off") : String.valueOf(count);
    }

    /** What a row shows under its title, such as the position or the number of shown tabs; null while unknown. */
    static String summary(String key) {
        if (NavigationBar.BOTTOM_MARGIN.equals(key)) return NavigationBar.bottomMarginDp() + " dp";
        if (NAV_POSITION.equals(key)) return I18n.tr(Features.saved(NavigationBar.NAV_RIGHT) ? "Right" : "Left");
        if (DOWNLOAD_LOCATION.equals(key)) return NativeAssetDownload.location();
        if (OVERRIDE_TAB_WIDTH.equals(key)) return spaces(MarkdownSettings.pickedTabWidth());
        if (PIN_RECENT_BRANCHES.equals(key)) return recent(BranchOrder.recentCount());
        if (REPOSITORY_MENU.equals(key)) {
            int shown = 0;
            for (String[] item : RepositoryMenu.ITEMS) {
                if (!RepositoryMenu.hidden(item[0])) shown++;
            }
            return GlassTabs.summary(shown, RepositoryMenu.ITEMS.length);
        }
        if (THEME.equals(key)) return ThemePage.summary();
        if (START_PAGE.equals(key)) return StartPage.choice(StartPage.page());
        if (SEARCH_DEFAULT.equals(key)) return SearchDefault.choice(SearchDefault.category());
        if (FONT_SIZE.equals(key)) return FontSize.choice(FontSize.percent());
        if (FONT_STYLE.equals(key)) return FontStyle.choice(FontStyle.style());
        if (FontStyle.MONO_KEY.equals(key)) return FontStyle.choice(FontStyle.style(true), true);
        if (HOME_HEADER_TEXT.equals(key)) {
            String mode = HomeHeaderText.mode();
            if (HomeHeaderText.MODE_NAME.equals(mode)) return I18n.tr("Name");
            if (HomeHeaderText.MODE_HOME.equals(mode)) return I18n.tr("Home");
            return I18n.tr("Username");
        }
        if (!NAV_TABS.equals(key) || NavigationBar.allTabs.isEmpty()) return null;
        int shown = 0;
        for (Object tab : NavigationBar.allTabs) {
            if (!NavigationBar.hidden(NavigationBar.labelName(tab))) shown++;
        }
        return GlassTabs.summary(shown, NavigationBar.allTabs.size());
    }
}
