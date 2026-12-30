package app.southstar21.extension.youtubemusic;

import android.app.Activity;
import android.util.Log;

import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.youtubemusic.askmusic.HideAskMusicPatch;
import app.southstar21.extension.youtubemusic.compat.Compatibility;
import app.southstar21.extension.youtubemusic.home.HomeBackgroundPatch;
import app.southstar21.extension.youtubemusic.home.HomeShelvesPatch;
import app.southstar21.extension.youtubemusic.library.LibraryTweaksPatch;
import app.southstar21.extension.youtubemusic.lists.ListCoverSizePatch;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.logo.CustomLogoPatch;
import app.southstar21.extension.youtubemusic.notification.NotificationTweaksPatch;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;
import app.southstar21.extension.youtubemusic.playercolor.PlayerColorPatch;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.youtubemusic.settings.SettingsButton;
import app.southstar21.extension.youtubemusic.settings.SettingsMenu;
import app.southstar21.extension.youtubemusic.settings.WelcomeBanner;

/**
 * Shared entry point, called from MusicActivity.onWindowFocusChanged by the shared extension
 * patch. Starts each included patch.
 */
@SuppressWarnings("unused")
public final class YouTubeMusicHooks {
    public static final String TAG = "southstar21";

    private static java.lang.ref.WeakReference<Activity> main = new java.lang.ref.WeakReference<>(null);

    private YouTubeMusicHooks() {
    }

    /**
     * YouTube Music's main screen, which the patches change, for a setting changed from the menu:
     * that may be open over YouTube Music's own Settings, another activity. {@code other} without one.
     */
    public static Activity mainOr(Activity other) {
        Activity activity = main.get();
        return activity == null || activity.isDestroyed() ? other : activity;
    }

    public static void onMainActivityWindowFocusChanged(Activity activity) {
        try {
            main = new java.lang.ref.WeakReference<>(activity);
            Settings.init(activity);
            // After a restart from the menu: "Changes applied", then YouTube Music.
            RestartSplash.continueAfterRestart(activity, SettingsMenu.SPLASH);
        } catch (Throwable t) {
            // Never take the app down over a patch.
            Log.e(TAG, "Main activity hook failed", t);
            return;
        }
        // Each on its own, so one that fails doesn't keep the others (and the menu) from starting.
        boolean glass = LiquidGlassNavBarPatch.isIncluded();
        if (glass) start("Liquid Glass", () -> LiquidGlassNavBarPatch.onMainActivityReady(activity));
        boolean askMusic = HideAskMusicPatch.isIncluded();
        if (askMusic) start("Hide Ask Music", () -> HideAskMusicPatch.onMainActivityReady(activity));
        boolean player = PlayerTweaksPatch.isIncluded();
        if (player) start("Player tweaks", () -> PlayerTweaksPatch.onMainActivityReady(activity));
        boolean color = PlayerColorPatch.isIncluded();
        if (color) start("Neutral player color", () -> PlayerColorPatch.onMainActivityReady(activity));
        boolean home = HomeBackgroundPatch.isIncluded();
        if (home) start("Hide Home background", () -> HomeBackgroundPatch.onMainActivityReady(activity));
        boolean library = LibraryTweaksPatch.isIncluded();
        if (library) start("Library tweaks", () -> LibraryTweaksPatch.onMainActivityReady(activity));
        boolean shelves = HomeShelvesPatch.isIncluded();
        if (shelves) start("Hide Home shelves", () -> HomeShelvesPatch.onMainActivityReady(activity));
        // The menu, for every patch with settings.
        if (glass || askMusic || player || home || color
                || NotificationTweaksPatch.isIncluded() || shelves
                || ListCoverSizePatch.isIncluded() || library || CustomLogoPatch.isIncluded()) {
            start("Settings button", () -> SettingsButton.ensureInstalled(activity));
        }
        // Once ever: thanks, where the settings are, and how to get the full glass.
        // Not while Morphe Patches' glass bar stands in for this one: it's about the glass.
        start("Welcome", () -> {
            if (LiquidGlassNavBarPatch.active()) WelcomeBanner.maybeShow(activity);
        });
        if (glass) start("Theme links", () -> ThemeLinks.follow(activity, SettingsMenu::openTheme)); // i18n: skip
        // A toast when one of Morphe Patches' settings that break these patches comes on.
        start("Compatibility", () -> Compatibility.onFocus(activity));
    }

    private static void start(String name, Runnable start) {
        try {
            start.run();
        } catch (Throwable t) {
            // Never take the app down over a patch.
            Log.e(TAG, name + " failed to start", t);
        }
    }
}
