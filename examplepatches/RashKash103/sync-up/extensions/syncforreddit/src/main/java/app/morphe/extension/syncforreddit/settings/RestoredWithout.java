package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.redirects.RedirectSettings;
import app.morphe.extension.syncforreddit.translate.TranslationSettings;
import app.morphe.extension.syncforreddit.ui.lock.AccountPin;

/**
 * Says what a restored backup could not bring with it.
 *
 * <p>A backup never carries a secret ({@link PrivateSettings}), so a copy restored from one comes
 * back without the reader's API keys, their own Rimgo instances, their S3 storage, or their PIN,
 * and nothing on any screen says so: translation quietly falls back, Imgur goes back to the
 * default instances, and the lock simply stops asking. So a backup carries a marker for each of
 * these that was set up where it was made — a plain switch, saying only that it was — and where
 * a marker arrives and the thing it names is not set up here, the settings say so and offer the
 * way to set it again.
 *
 * <p>A mirror's address, password, and certificate, and the Imgur proxy's address and
 * certificate, are not here, because they already say so for themselves: the switch that turns
 * each of them on travels in a backup, and each alerts when it is on with nothing behind it. The
 * proxy's sign-in has no switch of its own, and a Rimgo certificate's mark names the instance, so
 * neither can travel and both are here.
 *
 * @noinspection unused
 */
public final class RestoredWithout {
    /** Sync's settings, and the numbers of the screens these are set on. */
    private static final String SETTINGS =
            "com.laurencedawson.reddit_sync.ui.activities.PreferencesActivity";

    /** {@code @integer/BACKUP} and {@code @integer/SECURITY}, Sync's own screens. */
    private static final int BACKUP_SCREEN = 17;

    private static final int SECURITY_SCREEN = 20;

    /** The translation screen and the Rimgo screen, which are this bundle's. */
    private static final int TRANSLATION_SCREEN = 8100;

    /** Settings > Media, where the AI check's rows are. */
    private static final int MEDIA_SCREEN = 10;

    private static final int RIMGO_SCREEN = 8212;

    private static final int PROXY_SCREEN = 8213;

    /** What each marker is called: this, then the name of what it is about. */
    static final String MARKER = "sync_up_had_";

    private RestoredWithout() {}

    /** Whether a thing is set up on this device, asked of the class that keeps it. */
    private interface Check {
        boolean holds(Context context);
    }

    private static final class Kept {
        final String name;
        final String title;
        final String summary;
        final int screen;
        final String row;
        final Check included;
        final Check set;

        Kept(String name, String title, String summary, int screen, String row,
             Check included, Check set) {
            this.name = name;
            this.title = title;
            this.summary = summary;
            this.screen = screen;
            this.row = row;
            this.included = included;
            this.set = set;
        }
    }

    private static final Kept[] KEPT = {
            new Kept("ai_openai", "Your OpenAI API key did not come across",
                    "The copy these settings were backed up from checked pictures with OpenAI, "
                            + "and a key is never put in a backup. Tap to enter it again.",
                    MEDIA_SCREEN, "sync_up_ai_openai_key",
                    context -> app.morphe.extension.syncforreddit.ui.aipatterns.AiSettings
                            .isPatchIncluded(),
                    context -> !PrivateSettings.text(context, "sync_up_ai_openai_key")
                            .isEmpty()),
            new Kept("ai_google", "Your Google service account did not come across",
                    "The copy these settings were backed up from checked pictures with Google, "
                            + "and a service account's key is never put in a backup. Tap to "
                            + "paste it again.",
                    MEDIA_SCREEN, "sync_up_ai_google_account",
                    context -> app.morphe.extension.syncforreddit.ui.aipatterns.AiSettings
                            .isPatchIncluded(),
                    context -> !PrivateSettings.text(context, "sync_up_ai_google_account")
                            .isEmpty()),
            new Kept("deepl", "Your DeepL API key did not come across",
                    "The copy these settings were backed up from had a DeepL API key, and a "
                            + "key is never put in a backup. Tap to enter it again.",
                    TRANSLATION_SCREEN, TranslationSettings.DEEPL_KEY,
                    context -> TranslationSettings.isPatchIncluded(),
                    context -> !PrivateSettings.text(context,
                            TranslationSettings.DEEPL_KEY).isEmpty()),
            new Kept("google", "Your Google Cloud API key did not come across",
                    "The copy these settings were backed up from had a Google Cloud API key, "
                            + "and a key is never put in a backup. Tap to enter it again.",
                    TRANSLATION_SCREEN, TranslationSettings.GOOGLE_KEY,
                    context -> TranslationSettings.isPatchIncluded(),
                    context -> !PrivateSettings.text(context,
                            TranslationSettings.GOOGLE_KEY).isEmpty()),
            new Kept("rimgo", "Your Rimgo instances did not come across",
                    "The copy these settings were backed up from had Rimgo instances chosen or "
                            + "added, and those are never put in a backup, since one may be your "
                            + "own server. Tap to choose them again.",
                    RIMGO_SCREEN, RedirectSettings.RIMGO_CHOSEN,
                    context -> RedirectSettings.isPatchIncluded(),
                    context -> !RedirectSettings.text(RedirectSettings.RIMGO_OWN, "").isEmpty()
                            || !RedirectSettings.text(RedirectSettings.RIMGO_CHOSEN, "")
                            .isEmpty()),
            new Kept("rimgo_certificates", "Your Rimgo client certificates did not come across",
                    "The copy these settings were backed up from sent client certificates to "
                            + "Rimgo instances, and a certificate is never put in a backup. Tap "
                            + "to attach them again.",
                    RIMGO_SCREEN, RedirectSettings.RIMGO_CHOSEN,
                    // A backup from before the list was kept back still names the instances,
                    // and each of those already says so by name; this is for the backups since.
                    context -> RedirectSettings.isPatchIncluded()
                            && RedirectSettings.instancesMissingACertificate().isEmpty(),
                    context -> RedirectSettings.anyInstanceHasACertificate()),
            new Kept("proxy_sign_in", "Your Imgur proxy sign-in did not come across",
                    "The copy these settings were backed up from reached the Imgur proxy with a "
                            + "username and password, and those are never put in a backup. Tap to "
                            + "enter them again.",
                    PROXY_SCREEN, RedirectSettings.PROXY_USER,
                    context -> RedirectSettings.isPatchIncluded(),
                    context -> RedirectSettings.proxySignsIn()),
            new Kept("s3", "Your S3 storage did not come across",
                    "The copy these settings were backed up from sent backups to S3, and where "
                            + "that storage is and the keys to it are never put in a backup. Tap "
                            + "to set it up again.",
                    BACKUP_SCREEN, S3Settings.ENDPOINT,
                    context -> S3Backup.isPatchIncluded(),
                    context -> S3Settings.configured()),
            new Kept("pin", "Your PIN did not come across",
                    "The copy these settings were backed up from locked this account with a PIN, "
                            + "and a PIN is never put in a backup, so it is not locked here. Tap to "
                            + "set one again.",
                    SECURITY_SCREEN, AccountPin.PIN,
                    context -> AccountPin.isPatchIncluded(),
                    context -> AccountPin.isSet(context, null)),
    };

    /**
     * Put beside a backup's settings as it is written: a marker for each thing set up here,
     * and none for anything that is not, so that a backup says exactly what it left behind.
     *
     * @param settings What the backup is about to write. Written to.
     */
    static void mark(Map<String, Object> settings) {
        Context context = Utils.getContext();
        if (context == null) {
            return;
        }
        for (Kept each : KEPT) {
            try {
                if (each.included.holds(context) && each.set.holds(context)) {
                    settings.put(MARKER + each.name, Boolean.TRUE);
                } else {
                    settings.remove(MARKER + each.name);
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "restored: could not tell whether " + each.name
                        + " is set up: " + ex);
            }
        }
    }

    /** @return An alert for each thing a restored backup said was set up and is not here. */
    public static List<SettingsAlert> whatIsWrong() {
        List<SettingsAlert> saying = new ArrayList<>();
        Context context = Utils.getContext();
        SharedPreferences settings = SyncUpSettings.store();
        if (context == null || settings == null) {
            return saying;
        }
        for (Kept each : KEPT) {
            try {
                String marker = MARKER + each.name;
                if (!settings.getBoolean(marker, false) || !each.included.holds(context)) {
                    continue;
                }
                if (each.set.holds(context)) {
                    // Set up again, so the marker has said what it had to. Taken away so that
                    // clearing it on purpose later is not taken for something a restore lost;
                    // the next backup writes a fresh one.
                    settings.edit().remove(marker).apply();
                    continue;
                }
                saying.add(new SettingsAlert("restored-without:" + each.name,
                        SettingsAlert.Level.WARNING, each.title, each.summary,
                        (tapped, afterwards) -> open(tapped, each.screen, each.row)));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "restored: could not ask about " + each.name + ": " + ex);
            }
        }
        return saying;
    }

    /** Opens Sync's settings at the screen holding the row, with the row picked out. */
    private static void open(Context context, int screen, @Nullable String row) {
        try {
            Intent intent = new Intent(context, Class.forName(SETTINGS));
            intent.putExtra("mode", screen);
            if (row != null) {
                intent.putExtra("highlight", row);
            }
            context.startActivity(intent);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "restored: could not open screen " + screen + ": " + ex);
        }
    }
}
