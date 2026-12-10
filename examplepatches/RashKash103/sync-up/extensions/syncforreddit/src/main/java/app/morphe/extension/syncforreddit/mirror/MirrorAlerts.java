package app.morphe.extension.syncforreddit.mirror;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.redirects.CertificateDialog;
import app.morphe.extension.syncforreddit.settings.SettingsAlert;

/**
 * What a mirrored site has to say at the top of the settings.
 *
 * <p>All of it is one thing seen from different angles: the parts that identify the reader — the
 * address of their own server, the password it is reached with, and the client certificate it
 * asks for — are kept out of Sync's Backup on purpose, while the switches saying they are
 * <i>needed</i> are Sync's own and travel in it. So a copy restored onto another device comes
 * back set up to use them and without them, and nothing on any screen says so: posts simply stop
 * being mirrored, which reads as the feature having broken.
 *
 * <p>Each alert takes the reader to the thing that fixes it, opened there and then rather than
 * three screens away.
 *
 * @noinspection unused
 */
public final class MirrorAlerts {
    private MirrorAlerts() {}

    /** @return Everything wrong with every site's settings, which is usually nothing. */
    public static List<SettingsAlert> whatIsWrong() {
        List<SettingsAlert> saying = new ArrayList<>();
        for (MirrorSite site : MirrorSites.all()) {
            saying.addAll(whatIsWrong(site));
        }
        return saying;
    }

    /** @return Everything wrong with this one site's settings. */
    public static List<SettingsAlert> whatIsWrong(MirrorSite site) {
        List<SettingsAlert> saying = new ArrayList<>();
        try {
            // Only where the reader has asked for the site at all. Something missing from a
            // feature nobody has turned on is not worth opening the settings to be told about.
            if (!MirrorAddress.isAskedFor(site)) {
                return saying;
            }

            String instance = MirrorAddress.instance(site);
            if (instance == null || instance.isEmpty()) {
                saying.add(noAddress(site));
                // Nothing else can be said until there is a server to say it about.
                return saying;
            }

            if (MirrorServer.asksForAPassword(site)
                    && MirrorCredentials.held(site, MirrorCredentials.Which.PASSWORD) == null) {
                saying.add(noPassword(site, instance));
            }
            if (MirrorServer.asksForACertificate(site)
                    && !MirrorServer.hasACertificate(site)) {
                saying.add(noCertificate(site, instance));
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not work out what is wrong: " + ex);
        }
        return saying;
    }

    /**
     * Turned on with nowhere to read from, which is what a restored copy looks like: the switch
     * travels in a backup and the address does not.
     */
    private static SettingsAlert noAddress(MirrorSite site) {
        return new SettingsAlert(
                site.keyPrefix() + ".address",
                SettingsAlert.Level.ERROR,
                "No " + site.frontEnd() + " to read " + site.service() + " posts from",
                site.service() + " posts are set to open in Sync, and a backup does not carry "
                        + "the address of a server you host. Tap to set it again.",
                (context, afterwards) -> askForTheAddress(context, site, afterwards));
    }

    private static SettingsAlert noPassword(MirrorSite site, String instance) {
        return new SettingsAlert(
                site.keyPrefix() + ".password",
                SettingsAlert.Level.WARNING,
                "No password for " + MirrorAddress.hostOf(instance),
                "This instance is set to be reached with one, and a backup does not carry it. "
                        + "Tap to type it again.",
                (context, afterwards) -> MirrorCredentials.ask(
                        context, site, MirrorCredentials.Which.PASSWORD, afterwards));
    }

    private static SettingsAlert noCertificate(MirrorSite site, String instance) {
        return new SettingsAlert(
                site.keyPrefix() + ".certificate",
                SettingsAlert.Level.WARNING,
                "No client certificate for " + MirrorAddress.hostOf(instance),
                "This instance is set to be sent one, and a backup does not carry it. "
                        + "Tap to attach it again.",
                (context, afterwards) -> CertificateDialog.ask(
                        context, MirrorServer.certificateHolder(site), afterwards));
    }

    /**
     * Puts the sheet that asks for the address up, from wherever the reader is.
     *
     * <p>Shown on the manager of the activity being looked at, found by shape: androidx is
     * minified with everything else, so there is no asking for one by name.
     */
    public static void askForTheAddress(Context context, MirrorSite site,
                                        @Nullable Runnable afterwards) {
        try {
            Activity where = activityOf(context);
            FragmentManager manager = where == null ? null : managerOf(where);
            if (manager == null) {
                Logger.printInfo(() -> "mirror: nothing to show the address sheet on");
                return;
            }
            MirrorInstanceInput.show(manager, site, afterwards);
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not ask for the address: " + ex);
        }
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    @Nullable
    public static FragmentManager managerOf(Object of) {
        for (Method each : of.getClass().getMethods()) {
            if (each.getParameterTypes().length != 0
                    || !FragmentManager.class.isAssignableFrom(each.getReturnType())) {
                continue;
            }
            try {
                FragmentManager found = (FragmentManager) each.invoke(of);
                if (found != null) {
                    return found;
                }
            } catch (Throwable ignored) {
                // Not that one, or not attached. Try the next.
            }
        }
        return null;
    }
}
