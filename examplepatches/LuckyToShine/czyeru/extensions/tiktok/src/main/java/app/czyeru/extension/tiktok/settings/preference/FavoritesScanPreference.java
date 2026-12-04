package app.czyeru.extension.tiktok.settings.preference;

import android.content.Context;
import android.preference.Preference;
import android.view.View;

import java.lang.ref.WeakReference;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.privacy.CleanupRunner.Failure;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;

/** Reads all favorites and collections when tapped, with a running count and Stop. */
@SuppressWarnings("deprecation")
public final class FavoritesScanPreference extends Preference {
    /** The scan running now, or null. Main thread only. */
    private static FavoritesLibrary running;
    private static final Runnable STOP = () -> {
        if (running != null) running.stop();
    };

    public FavoritesScanPreference(Context context) {
        super(context);
        setKey("action_scan_favorites");
        setPersistent(false);
        setTitle("Scan favorites");
        setSummary("Read all your favorites and collections and remember them on this phone. It pauses "
                + "between pages, so a large library takes a while. Nothing on your account changes.");
        setOnPreferenceClickListener(preference -> {
            start(getContext());
            return true;
        });
    }

    private static void start(Context window) {
        if (running != null) {
            SettingsActionBanner.showNotice(window, "A scan is already running");
            return;
        }
        FavoritesLibrary library = new FavoritesLibrary();
        running = library;
        Context app = window.getApplicationContext() != null ? window.getApplicationContext() : window;
        WeakReference<Context> shown = new WeakReference<>(window);
        SettingsActionBanner.showProgress(window, "Reading your favorites", "Stop", STOP, true);
        boolean started = Utils.runOnOwnThread("czyeru-favorites-scan", () -> {
            String notice;
            try {
                FavoritesLibrary.Index index = library.scan(app, (videos, done, collections) -> {
                    String text = "Read " + videos + " videos"
                            + (collections == 0 ? "" : ", " + done + " of " + collections + " collections");
                    Utils.runOnMainThread(() -> {
                        if (running == library) {
                            SettingsActionBanner.showProgress(where(shown, app), text, "Stop", STOP, false);
                        }
                    });
                });
                notice = "Saved " + index.videos.size() + " videos and " + index.collections.size() + " collections";
            } catch (Failure failure) {
                Logger.printException(() -> "Favorites scan ended: " + failure.end() + " " + failure.getMessage(), failure);
                notice = message(failure);
            } catch (Throwable unexpected) {
                Logger.printException(() -> "Favorites scan failed", unexpected);
                notice = "The scan failed. Nothing was saved.";
            }
            String said = notice;
            Utils.runOnMainThread(() -> {
                SettingsActionBanner.dismissProgress(STOP);
                running = null;
                SettingsActionBanner.showNotice(where(shown, app), said);
            });
        });
        if (!started) {
            SettingsActionBanner.dismissProgress(STOP);
            running = null;
            SettingsActionBanner.showNotice(window, "Could not start the scan");
        }
    }

    private static String message(Failure failure) {
        String why;
        switch (failure.end()) {
            case STOPPED:
                why = "The scan stopped (" + failure.getMessage() + ").";
                break;
            case REFUSED:
                why = "TikTok refused the scan (" + failure.getMessage() + "). Wait before trying again.";
                break;
            case NETWORK:
                why = "No answer from TikTok. Check your connection.";
                break;
            default:
                why = "This TikTok version does not work with the scan (" + failure.getMessage() + ").";
                break;
        }
        return why + " Nothing was saved.";
    }

    private static Context where(WeakReference<Context> shown, Context app) {
        Context window = shown.get();
        return window != null ? window : app;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.czyeru.extension.tiktok.Utils.setTitleAndSummaryColor(view);
    }
}
