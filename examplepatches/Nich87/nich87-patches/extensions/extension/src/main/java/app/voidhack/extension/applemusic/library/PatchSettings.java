package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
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
    private static final String TITLE = "Nich87 Patches";
    private static final String GITHUB_PROFILE = "https://github.com/Nich87";
    private static WeakReference<Activity> owner = new WeakReference<>(null);

    private PatchSettings() {}

    // Each selected patch enables its own entry. Its resources may otherwise be absent.
    static boolean customFont() { return false; }
    static boolean navigation() { return false; }
    static boolean liquidGlass() { return false; }
    static boolean minimizeBottomBar() { return false; }
    static boolean immersive() { return false; }
    static boolean lyrics() { return false; }
    static boolean sing() { return false; }
    static boolean libraryTools() { return false; }
    static boolean metadataRepair() { return false; }
    static boolean unavailableRepair() { return false; }
    static boolean discord() { return false; }

    public static void attach(Object fragment) {
        try {
            owner = new WeakReference<>((Activity) MusicReflection.call(fragment, "getActivity"));
        } catch (ReflectiveOperationException | RuntimeException error) {
            owner.clear();
            Log.w(TITLE, "Could not attach to Apple Music settings", error);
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
            if (!hasAppearance(activity) && lyricsTitle == null && !hasAudio()
                    && !hasLibrary() && !discord() && licenses.isEmpty()) return items;

            Object action = MusicReflection.action(() -> {
                Activity current = reference.get();
                if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                    new Page(current, lyricsTitle, licenses);
                }
            });
            Object row = MusicReflection.create("com.apple.android.music.settings2.model.b$b$b",
                    TITLE, null, false, null, null, action, 382);
            Object category = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    null, Collections.singletonList(row), null, 59);
            List<Object> result = new ArrayList<>(items);
            result.add(Math.min(1, result.size()), category);
            return result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TITLE, "Could not add the patch settings entry", error);
            return items;
        }
    }

    private static boolean hasAppearance(Context context) {
        return customFont() || navigation() || hasGlass() || hasBottomBarMinimizer(context) || immersive();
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
        return BinauralSettings.available() || sing();
    }

    private static boolean hasLibrary() {
        return libraryTools() || metadataRepair() || unavailableRepair();
    }

    public static String label(Context context, String key) {
        return context.getString(LibraryStrings.id(context, "string", "voidhack_settings_" + key));
    }

    static String backLabel(Context context) {
        return label(context, "back");
    }

    private static final class Page extends SettingsPage {
        private final LinearLayout body = createScrollBody();

        Page(Activity activity, String lyricsTitle, List<LicenseDocument> licenses) {
            super(activity, TITLE, backLabel(activity));
            if (hasAppearance(activity)) showAppearance(section("appearance"));
            if (lyricsTitle != null) {
                entry(section("lyrics"), lyricsTitle, () -> LrclibController.openSettings(activity));
            }
            if (hasAudio()) {
                LinearLayout audio = section("audio");
                if (BinauralSettings.available()) {
                    entry(audio, BinauralSettings.title(activity), () -> BinauralSettings.open(activity));
                }
                if (sing()) entry(audio, SingSettings.title(activity), () -> SingSettings.open(activity));
            }
            if (hasLibrary()) {
                LinearLayout library = section("library");
                if (libraryTools()) entry(library, label(activity, "backup"), this::showBackup);
                if (metadataRepair()) entry(library, MetadataStrings.text(activity, "scan_action"),
                        () -> MetadataRepair.open(activity));
                if (unavailableRepair()) entry(library, UnavailableStrings.text(activity, "scan_action"),
                        () -> UnavailableRepair.open(activity));
            }
            if (discord()) {
                entry(section("services"), "Discord Rich Presence", () -> DiscordSettings.open(activity));
            }
            if (!licenses.isEmpty()) {
                entry(section("about"), label(activity, "licenses"), () -> LicensePage.open(activity, licenses));
            }
            body.addView(sectionHeader("GitHub"));
            LinearLayout links = addListGroup(body);
            Drawable mark = icon("github");
            mark.setTint(primary);
            addActionRow(links, label(activity, "repository"), "Nich87/nich87-patches", mark,
                    () -> openLink(GITHUB_PROFILE + "/nich87-patches"));
            addActionRow(links, label(activity, "profile"), "@Nich87", icon("nich87"),
                    () -> openLink(GITHUB_PROFILE));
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
            if (navigation()) entry(group, MenuSettings.title(activity), () -> MenuSettings.open(activity, refresh));
            if (hasGlass()) entry(group, label(activity, "glass"), () -> new GlassSettings(activity));
            if (hasBottomBarMinimizer(activity)) {
                SharedPreferences preferences = appearancePreferences(activity);
                boolean enabled = preferences.getBoolean(MINIMIZE_BOTTOM_BAR, true);
                separateRows(group);
                Switch control = addSwitchRow(group, label(activity, "minimize_bottom_bar"),
                        label(activity, "minimize_bottom_bar_summary"), enabled, checked -> {
                            preferences.edit().putBoolean(MINIMIZE_BOTTOM_BAR, checked).apply();
                            refresh.run();
                        });
                ((View) control.getParent()).setPadding(0, dp(10), 0, dp(10));
                if (enabled) MenuSettings.addMinimizedLeftTabRow(this, group, refresh);
            }
            if (immersive()) {
                addActionRow(group, ImmersiveSettings.settingsTitle(activity), ImmersiveSettings.summary(activity),
                        () -> ImmersiveSettings.open(activity, refresh));
            }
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
