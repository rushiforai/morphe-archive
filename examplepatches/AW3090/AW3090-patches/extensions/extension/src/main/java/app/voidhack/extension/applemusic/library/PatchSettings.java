package app.voidhack.extension.applemusic.library;

import java.util.Locale;
import java.text.Normalizer;
import android.text.TextWatcher;
import android.text.Editable;
import android.graphics.Color;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.appearance.AccentText;
import app.voidhack.extension.applemusic.appearance.AppleToggle;
import android.app.Activity;
import app.voidhack.extension.applemusic.diagnostics.DiagnosticsPage;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.text.InputType;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.AccentPreferences;
import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.analysis.TempoKeyController;
import app.voidhack.extension.applemusic.canvas.CanvasSettings;
import app.voidhack.extension.applemusic.mornye.MornyeDownload;
import app.voidhack.extension.applemusic.font.FontController;
import app.voidhack.extension.applemusic.glass.GlassSettings;
import app.voidhack.extension.applemusic.immersive.ImmersiveSettings;
import app.voidhack.extension.applemusic.lyrics.LrclibController;
import app.voidhack.extension.applemusic.lyrics.LyricsFeatures;
import app.voidhack.extension.applemusic.quality.AudioQualityFeatures;
import app.voidhack.extension.applemusic.quality.BinauralSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PatchSettings {
    public static final String MINIMIZE_BOTTOM_BAR = "minimize_bottom_bar";
    public static final String MINIMIZED_LEFT_TAB = "minimized_left_tab";
    private static final String TITLE = "AW3090 Patches settings";
    private static final String GITHUB_PROFILE = "https://github.com/Nich87";
    private static final String AW3090_PROFILE = "https://github.com/AW3090";
    private static final String AW3090_REPOSITORY = AW3090_PROFILE + "/AW3090-patches";
    private static WeakReference<Activity> owner = new WeakReference<>(null);

    private PatchSettings() {}

    // Each selected patch enables its own entry. Its resources may otherwise be absent.
    static boolean customFont() { return false; }
    static boolean navigation() { return false; }
    static boolean liquidGlass() { return false; }
    static boolean minimizeBottomBar() { return false; }
    static boolean lyrics() { return false; }
    static boolean sing() { return false; }
    static boolean libraryTools() { return false; }
    static boolean metadataRepair() { return false; }
    static boolean unavailableRepair() { return false; }
    static boolean canvas() { return false; }
    static boolean gestures() { return false; }
    static boolean tempoKey() { return false; }
    static boolean backgroundPlayback() { return false; }
    static boolean zeroVolume() { return false; }
    static boolean mornye() { return false; }
    static boolean immersive() { return false; }
    static boolean discord() { return false; }
    static boolean materialYouAccent() { return false; }

    public static boolean hasCanvas() { return canvas(); }
    public static boolean hasGestures() { return gestures() || canvas(); }

    public static void attach(Object fragment) {
        try {
            owner = new WeakReference<>((Activity) MusicReflection.call(fragment, "getActivity"));
        } catch (ReflectiveOperationException | RuntimeException error) {
            owner.clear();
            PatchLog.w(TITLE, "Could not attach to Apple Music settings", error);
        }
    }

    public static List<?> withEntry(List<?> items) {
        WeakReference<Activity> reference = owner;
        Activity activity = reference.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return items;
        try {
            String lyricsTitle = lyrics() ? LrclibController.settingsTitle(activity) : null;
            List<LicenseDocument> licenses = LicenseDocument.forPatches(
                    LyricsFeatures.pronunciation(), AudioQualityFeatures.usbDacOutput(), sing());
            if (canvas()) licenses.add(LicenseDocument.spotifyCanvas());
            if (app.voidhack.extension.applemusic.effects.ReverbUi.installed()) {
                licenses.add(LicenseDocument.musicEffect());
            }

            Object action = MusicReflection.action(() -> {
                Activity current = reference.get();
                if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                    new Page(current, lyricsTitle, licenses);
                }
            });
            Object row = MusicReflection.create("com.apple.android.music.settings2.model.b$b$b",
                    label(activity, "title"), null, false, null, null, action, 382);
            Object category = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    null, Collections.singletonList(row), null, 59);
            List<Object> result = new ArrayList<>(items);
            result.add(0, category);
            return result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TITLE, "Could not add the patch settings entry", error);
            return items;
        }
    }

    private static boolean hasAppearance(Context context) {
        return customFont() || navigation() || hasGlass() || hasBottomBarMinimizer(context)
                || canvas() || gestures() || tempoKey() || materialYouAccent() || immersive();
    }

    private static boolean hasBottomBarMinimizer(Context context) {
        return minimizeBottomBar() && !usesNavigationDrawer(context);
    }

    public static boolean usesNavigationDrawer(Context context) {
        var resources = context.getResources();
        int id = resources.getIdentifier("useNavigationDrawer", "bool", context.getPackageName());
        return id != 0 && resources.getBoolean(id);
    }

    public static SharedPreferences appearancePreferences(Context context) {
        return context.getSharedPreferences("voidhack_appearance", Context.MODE_PRIVATE);
    }

    private static boolean hasGlass() {
        return Build.VERSION.SDK_INT >= 33 && liquidGlass();
    }

    private static boolean hasAudio() {
        return BinauralSettings.available() || sing() || backgroundPlayback() || zeroVolume();
    }

    private static boolean hasLibrary() {
        return libraryTools() || metadataRepair() || unavailableRepair();
    }

    public static String label(Context context, String key) {
        return context.getString(LibraryStrings.id(context, "string", "voidhack_settings_" + key));
    }

    public static String backLabel(Context context) {
        return label(context, "back");
    }

    private static final class Page extends SettingsPage {
        private final LinearLayout body = createScrollBody();

        Page(Activity activity, String lyricsTitle, List<LicenseDocument> licenses) {
            super(activity, label(activity, "title"), backLabel(activity));
            addSearch();
            group("appearance", this::showAppearance);
            group("navigation", this::showNavigation);
            group("now_playing", this::showNowPlaying);
            if (lyricsTitle != null) {
                entry(section("lyrics"), lyricsTitle, () -> LrclibController.openSettings(activity));
            }
            if (hasAudio()) {
                LinearLayout audio = section("audio");
                if (BinauralSettings.available()) {
                    entry(audio, BinauralSettings.title(activity), () -> BinauralSettings.open(activity));
                }
                if (sing()) entry(audio, SingSettings.title(activity), () -> SingSettings.open(activity));
                if (backgroundPlayback()) {
                    separateRows(audio);
                    AppleToggle keep = addSwitchRow(audio, BackgroundPlayback.title(), BackgroundPlayback.summary(),
                            BackgroundPlayback.keepPlaying(activity), on -> BackgroundPlayback.set(activity, on));
                    ((View) keep.getParent()).setPadding(0, dp(15), 0, dp(15));
                }
                if (zeroVolume()) {
                    separateRows(audio);
                    AppleToggle mute = addSwitchRow(audio, ZeroVolumePause.title(), ZeroVolumePause.summary(),
                            ZeroVolumePause.enabled(activity), on -> ZeroVolumePause.set(activity, on));
                    ((View) mute.getParent()).setPadding(0, dp(15), 0, dp(15));
                }
            }
            if (hasLibrary()) {
                LinearLayout library = section("library");
                if (libraryTools()) entry(library, label(activity, "backup"), this::showBackup);
                if (metadataRepair()) entry(library, MetadataStrings.text(activity, "scan_action"),
                        () -> MetadataRepair.open(activity));
                if (unavailableRepair()) entry(library, UnavailableStrings.text(activity, "scan_action"),
                        () -> UnavailableRepair.open(activity));
            }
            LinearLayout services = discord() || canvas() || mornye() ? section("services") : null;
            if (discord()) {
                entry(services, "Discord Rich Presence", () -> DiscordSettings.open(activity));
            }
            if (canvas()) {
                entry(services, "Spotify Canvas", () -> CanvasSettings.open(activity));
            }
            if (mornye()) {
                entry(services, MornyeDownload.text(activity, "warm"), this::showMornye);
            }
            LinearLayout about = section("about");
            DiagnosticsPage.populateAbout(this, about, () -> {
                if (!licenses.isEmpty()) {
                    entry(about, label(activity, "licenses"), () -> LicensePage.open(activity, licenses));
                }
            });
            body.addView(sectionHeader("GitHub"));
            LinearLayout links = addListGroup(body);
            Drawable mark = icon("github");
            mark.setTint(primary);
            addActionRow(links, label(activity, "repository"), "Nich87/nich87-patches", mark,
                    () -> openLink(GITHUB_PROFILE + "/nich87-patches"));
            Drawable aw3090Mark = icon("github");
            aw3090Mark.setTint(primary);
            addActionRow(links, label(activity, "repository"), "AW3090/AW3090-patches", aw3090Mark,
                    () -> openLink(AW3090_REPOSITORY));
            addActionRow(links, label(activity, "profile"), "@Nich87", icon("nich87"),
                    () -> openLink(GITHUB_PROFILE));
            Drawable aw3090Profile = icon("github");
            aw3090Profile.setTint(primary);
            addActionRow(links, label(activity, "profile"), "@AW3090", aw3090Profile,
                    () -> openLink(AW3090_PROFILE));
        }

        private EditText search;
        private TextView empty;

        private void addSearch() {
            search = SearchField.create(activity, label(activity, "search"),
                    Color.luminance(background) < 0.5f, primary);
            LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(-1, dp(53));
            field.setMargins(0, 0, 0, dp(8));
            body.addView(search, field);
            empty = text(label(activity, "no_results"), 15, false, secondary);
            empty.setVisibility(View.GONE);
            body.addView(empty);
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) { filter(); }
            });
        }

        /** Body holds the search box, the empty notice, then header and group pairs. */
        private void filter() {
            String query = fold(search.getText().toString().trim());
            boolean any = false;
            for (int i = 2; i + 1 < body.getChildCount(); i += 2) {
                TextView header = (TextView) body.getChildAt(i);
                LinearLayout group = (LinearLayout) body.getChildAt(i + 1);
                // The header's text is upper-cased; folding lower-cases it again.
                boolean whole = query.isEmpty() || fold(header.getText().toString()).contains(query);
                boolean shown = false;
                for (int j = 0; j < group.getChildCount(); j++) {
                    View row = group.getChildAt(j);
                    boolean separator = !(row instanceof ViewGroup) && !(row instanceof TextView);
                    boolean match = separator ? query.isEmpty() : whole || fold(textOf(row)).contains(query);
                    row.setVisibility(match ? View.VISIBLE : View.GONE);
                    shown |= match && !separator;
                }
                int visibility = whole || shown ? View.VISIBLE : View.GONE;
                header.setVisibility(visibility);
                group.setVisibility(visibility);
                any |= whole || shown;
            }
            empty.setVisibility(any ? View.GONE : View.VISIBLE);
        }

        private String textOf(View view) {
            if (view instanceof TextView) return ((TextView) view).getText().toString();
            StringBuilder result = new StringBuilder();
            if (view instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) view;
                for (int i = 0; i < parent.getChildCount(); i++) {
                    result.append(textOf(parent.getChildAt(i))).append(' ');
                }
            }
            return result.toString();
        }

        /** Ignores case and accents, so "am thanh" finds "Âm thanh". */
        private String fold(String value) {
            return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "").replace('đ', 'd');
        }

        private Drawable icon(String name) {
            int id = LibraryStrings.id(activity, "drawable", "voidhack_settings_" + name);
            return activity.getDrawable(id).mutate();
        }

        private void openLink(String url) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException | SecurityException error) {
                Toast.makeText(activity, label(activity, "link_error"), Toast.LENGTH_SHORT).show();
            }
        }

        private LinearLayout section(String key) {
            body.addView(sectionHeader(label(activity, key)));
            return addListGroup(body);
        }

        private void entry(LinearLayout group, String title, Runnable open) {
            addActionRow(group, title, null, open);
        }

        private void showAppearance(LinearLayout group) {
            group.removeAllViews();
            Runnable refresh = () -> {
                if (dialog.isShowing()) showAppearance(group);
            };
            if (customFont()) entry(group, FontController.settingsTitle(activity),
                    () -> FontController.openSettings(activity));
            if (hasGlass()) entry(group, label(activity, "glass"), () -> new GlassSettings(activity));
            if (materialYouAccent()) {
                String customHex = AccentPreferences.customHex(activity);
                String summary = customHex != null ? "#" + customHex.toUpperCase()
                        : AccentText.get(activity, "system_summary");
                entry(group, AccentText.get(activity, "title"), this::showMaterialYouAccent);
                // Reuse the last row's summary slot without adding a brand-new row type.
                View lastRow = group.getChildAt(group.getChildCount() - 1);
                if (lastRow instanceof LinearLayout) {
                    LinearLayout row = (LinearLayout) lastRow;
                    if (row.getChildCount() > 0 && row.getChildAt(0) instanceof LinearLayout) {
                        LinearLayout labels = (LinearLayout) row.getChildAt(0);
                        TextView detail = text(summary, 13, false, secondary);
                        detail.setPadding(0, dp(3), 0, 0);
                        labels.addView(detail);
                    }
                }
            }
        }

        private void showNavigation(LinearLayout group) {
            group.removeAllViews();
            Runnable refresh = () -> {
                if (dialog.isShowing()) showNavigation(group);
            };
            if (navigation()) entry(group, MenuSettings.title(activity), () -> MenuSettings.open(activity, refresh));
            if (hasBottomBarMinimizer(activity)) {
                SharedPreferences preferences = appearancePreferences(activity);
                boolean enabled = preferences.getBoolean(MINIMIZE_BOTTOM_BAR, true);
                separateRows(group);
                AppleToggle control = addSwitchRow(group, label(activity, "minimize_bottom_bar"),
                        label(activity, "minimize_bottom_bar_summary"), enabled, checked -> {
                            preferences.edit().putBoolean(MINIMIZE_BOTTOM_BAR, checked).apply();
                            refresh.run();
                        });
                ((View) control.getParent()).setPadding(0, dp(15), 0, dp(15));
                if (enabled) MenuSettings.addMinimizedLeftTabRow(this, group, refresh);
            }
            // Rows rebuilt while a search is active must be filtered again.
            if (search.length() > 0) filter();
        }

        private void showNowPlaying(LinearLayout group) {
            group.removeAllViews();
            Runnable refresh = () -> {
                if (dialog.isShowing()) showNowPlaying(group);
            };
            if (immersive()) {
                addActionRow(group, ImmersiveSettings.settingsTitle(activity), ImmersiveSettings.summary(activity),
                        () -> ImmersiveSettings.open(activity, refresh));
            }
            if (tempoKey()) {
                separateRows(group);
                AppleToggle tempo = addSwitchRow(group, TempoKeyController.title(), TempoKeyController.summary(),
                        TempoKeyController.enabled(activity), on -> TempoKeyController.setEnabled(activity, on));
                ((View) tempo.getParent()).setPadding(0, dp(15), 0, dp(15));
            }
            if (canvas() || gestures()) {
                separateRows(group);
                AppleToggle hold = addSwitchRow(group, CanvasSettings.text(activity, "seek"),
                        CanvasSettings.text(activity, "seek_d"), CanvasSettings.holdSeek(activity),
                        on -> CanvasSettings.setHoldSeek(activity, on));
                ((View) hold.getParent()).setPadding(0, dp(15), 0, dp(15));
            }
            if (gestures()) {
                separateRows(group);
                AppleToggle up = addSwitchRow(group, CanvasSettings.text(activity, "swipe_up"),
                        CanvasSettings.text(activity, "swipe_up_d"), CanvasSettings.swipeUp(activity),
                        on -> CanvasSettings.setSwipeUp(activity, on));
                ((View) up.getParent()).setPadding(0, dp(15), 0, dp(15));
            }
        }

        /** Adds a titled section, and drops it again when no patch contributed a row. */
        private void group(String key, java.util.function.Consumer<LinearLayout> rows) {
            int start = body.getChildCount();
            LinearLayout group = section(key);
            rows.accept(group);
            if (group.getChildCount() == 0) {
                while (body.getChildCount() > start) body.removeViewAt(start);
            }
        }

        private void showMaterialYouAccent() {
            SettingsPage page = new SettingsPage(activity, AccentText.get(activity, "title"), backLabel(activity));
            LinearLayout body = page.createScrollBody();

            boolean systemAvailable = Build.VERSION.SDK_INT >= 31;
            String currentHex = AccentPreferences.customHex(activity);

            body.addView(page.sectionHeader(AccentText.get(activity, "current")));
            LinearLayout statusGroup = page.addListGroup(body);
            TextView status = page.text(currentHex != null ? "#" + currentHex.toUpperCase()
                            : (systemAvailable ? AccentText.get(activity, "follow_system") : AccentText.get(activity, "unset")),
                    17, true, page.primary);
            status.setPadding(0, dp(15), 0, dp(15));
            statusGroup.addView(status);

            body.addView(page.sectionHeader(AccentText.get(activity, "custom")));
            LinearLayout inputGroup = page.addListGroup(body);
            EditText hexInput = new EditText(activity);
            hexInput.setHint(AccentText.get(activity, "hint"));
            hexInput.setInputType(InputType.TYPE_CLASS_TEXT);
            hexInput.setSingleLine(true);
            hexInput.setTextColor(page.primary);
            hexInput.setHintTextColor(page.secondary);
            if (currentHex != null) hexInput.setText("#" + currentHex);
            app.voidhack.extension.applemusic.appearance.ColorPicker.attach(activity, inputGroup, hexInput,
                    currentHex != null ? AccentPreferences.customArgb(activity) : page.accent);

            LinearLayout buttons = new LinearLayout(activity);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.END);
            buttons.setPadding(0, dp(10), 0, 0);

            TextView save = page.text(AccentText.get(activity, "save"), 15, true, page.accent);
            save.setPadding(dp(14), dp(8), dp(14), dp(8));
            save.setBackground(page.ripple(page.round(0, 8)));
            save.setOnClickListener(v -> {
                String value = hexInput.getText().toString().trim();
                if (value.isEmpty()) {
                    AccentPreferences.clear(activity);
                } else if (AccentPreferences.isValidHex(value)) {
                    AccentPreferences.setCustomHex(activity, value);
                } else {
                    Toast.makeText(activity, AccentText.get(activity, "invalid"), Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(activity, AccentText.get(activity, "saved"),
                        Toast.LENGTH_LONG).show();
                page.dialog.dismiss();
            });
            buttons.addView(save);

            if (systemAvailable) {
                TextView useSystem = page.text(AccentText.get(activity, "use_system"), 15, false, page.accent);
                useSystem.setPadding(dp(14), dp(8), dp(14), dp(8));
                useSystem.setBackground(page.ripple(page.round(0, 8)));
                useSystem.setOnClickListener(v -> {
                    AccentPreferences.clear(activity);
                    Toast.makeText(activity, AccentText.get(activity, "reset"),
                            Toast.LENGTH_LONG).show();
                    page.dialog.dismiss();
                });
                buttons.addView(useSystem);
            }
            inputGroup.addView(buttons);

            body.addView(page.sectionFooter(
                    AccentText.get(activity, "footer")));
        }

        private void showMornye() {
            SettingsPage page = new SettingsPage(activity, "Mornye", backLabel(activity));
            LinearLayout body = page.createScrollBody();
            LinearLayout group = page.addListGroup(body);
            AppleToggle enabled = page.addSwitchRow(group, MornyeDownload.text(activity, "enable"), null,
                    MornyeDownload.enabled(activity), on -> MornyeDownload.setEnabled(activity, on));
            ((View) enabled.getParent()).setPadding(0, dp(15), 0, dp(15));
            page.addActionRow(group, MornyeDownload.text(activity, "check"), null,
                    () -> MornyeDownload.check(activity));
            body.addView(page.sectionFooter(MornyeDownload.text(activity, "tip")));
        }

        private void showBackup() {
            SettingsPage page = new SettingsPage(activity, label(activity, "backup"), backLabel(activity));
            LinearLayout group = page.addListGroup(page.createScrollBody());
            String[] labels = {"export_all", "export_playlists", "import_backup"};
            for (int i = 0; i < labels.length; i++) {
                int action = i;
                page.addActionRow(group, LibraryStrings.text(activity, labels[i]), null,
                        () -> LibraryTools.open(activity, action));
            }
        }
    }
}
