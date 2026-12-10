package app.morphe.extension.syncforreddit.mirror;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Where a mirrored site's instance is, and whether the site is on at all.
 *
 * <p>Kept apart from what it takes to <i>reach</i> that instance — the password, the client
 * certificate — because the gate every injected hook asks is this one, and it has to stay
 * light enough to check offline against stubs. A gate that reached into a certificate dialog
 * would drag the whole of androidx into a test about link grammar.
 *
 * <p><b>The address lives in `sync_up_servers`, which Sync has never heard of.</b> Sync\'s
 * Backup walks the settings it knows and writes every one of them out, and that file is copied
 * between devices and handed to whoever is helping — so the address of a server the reader runs
 * has no business in it.
 */
public final class MirrorAddress {
    private MirrorAddress() {}

    /** The one file every site\'s address and secrets live in. Sync cannot write it out. */
    /**
     * What marks the one address that is meant to leave the app.
     *
     * <p>Where a post cannot be shown, this bundle offers the post on the service itself as the
     * way out -- and that address is on the service, so our own rewriting caught it and opened
     * it straight back in Sync. The reader was handed a way out that went nowhere.
     *
     * <p>A parameter rather than a list of addresses, because the only thing that tells it
     * apart is that <b>we</b> wrote it: an identical address tapped anywhere else should still
     * be read in the app, which is the whole feature. It lives here, with the addresses, so
     * that everything which rewrites one can see it without reaching into the view layer.
     */
    public static final String LEAVES_THE_APP = "sync-up=out";

    private static final String STORE = "sync_up_servers";

    /**
     * @return Whether the reader has asked for this site, whatever else is or is not set up.
     *
     *         <p>Apart from {@link #isOn} because the alerts have to tell the two cases apart:
     *         asked for with nothing to read from is exactly what a copy restored from a backup
     *         looks like, and it is the one worth saying something about. The patch flag is what
     *         keeps the alerts quiet in a build without the patch, where the switch can still be
     *         set: it is one of Sync's own and so travels in a backup, which may well land in a
     *         copy that was never patched for this at all.
     */
    public static boolean isAskedFor(MirrorSite site) {
        return site.isPatchIncluded() && askedFor(site);
    }

    /**
     * @return Whether a link for this service should be read in Sync, which needs both halves:
     *         the reader has asked for it, and there is an instance to ask. Nothing whatever is
     *         fetched until both are true.
     *
     *         <p>Not the patch flag: every caller is code the patch injected, so reaching one at
     *         all says the patch is there, and asking again would only make this untestable.
     */
    public static boolean isOn(MirrorSite site) {
        if (!askedFor(site)) {
            return false;
        }
        String instance = instance(site);
        return instance != null && !instance.isEmpty();
    }

    /** @return What the switch says, without asking whether this build has the patch. */
    private static boolean askedFor(MirrorSite site) {
        adoptWhatTheAddressSaid(site);
        return SyncUpSettings.flag(site.onKey(), false);
    }

    /**
     * Called once, so that a site set up before there was a switch keeps working.
     *
     * <p>Before there was a switch, an address being set <b>was</b> the switch. Somebody who had
     * set one would otherwise come back to a mirror that had silently stopped working.
     */
    private static void adoptWhatTheAddressSaid(MirrorSite site) {
        try {
            SharedPreferences ours = store();
            if (ours == null || ours.getBoolean(site.adoptedKey(), false)) {
                return;
            }
            ours.edit().putBoolean(site.adoptedKey(), true).apply();

            String instance = instance(site);
            if (instance == null || instance.isEmpty()) {
                return;
            }
            SharedPreferences syncs = SyncUpSettings.store();
            if (syncs != null && !syncs.contains(site.onKey())) {
                syncs.edit().putBoolean(site.onKey(), true).apply();
                Logger.printInfo(() -> "mirror: turned " + site.service()
                        + " on for the instance already set");
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not adopt the address: " + ex);
        }
    }

    /** @return The reader's own instance as a base address, or null where none is set. */
    @Nullable
    public static String instance(MirrorSite site) {
        try {
            SharedPreferences settings = store();
            String typed = settings == null ? null : settings.getString(site.addressKey(), "");
            return tidy(typed);
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not read the " + site.frontEnd() + ": " + ex);
            return null;
        }
    }

    /**
     * Sets it, which is the whole of turning a site on or, with nothing, off again.
     *
     * <p>Setting a <b>first</b> address turns the switch on as well. Two gates is one too many
     * for somebody who has just typed in the address of a server they run: a reader who sets one
     * and does not notice a switch elsewhere gets nothing, and nothing is exactly what a broken
     * feature looks like. Only the first time, so a switch deliberately turned off is not turned
     * back on by correcting a port.
     */
    public static void setInstance(MirrorSite site, @Nullable String typed) {
        SharedPreferences settings = store();
        if (settings == null) {
            return;
        }
        String address = tidy(typed);
        String before = instance(site);
        settings.edit().putString(site.addressKey(), address == null ? "" : address).apply();

        if (address != null && !address.isEmpty() && (before == null || before.isEmpty())) {
            try {
                SharedPreferences syncs = SyncUpSettings.store();
                if (syncs != null && !syncs.getBoolean(site.onKey(), false)) {
                    syncs.edit().putBoolean(site.onKey(), true).apply();
                    Logger.printInfo(() -> "mirror: turned " + site.service()
                            + " on with the address");
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "mirror: could not turn " + site.service() + " on: " + ex);
            }
        }
    }

    /**
     * @return Whether this address is on the reader's own instance.
     *
     *         <p>Asked wherever an address is about to be handed to somebody else. A mirrored
     *         post's media and its page both live on a server the reader runs, and that server's
     *         name is the one thing about this that is theirs alone: it says what they self-host
     *         and, on a home address, where they are.
     */
    public static boolean isOurAddress(MirrorSite site, @Nullable String address) {
        if (address == null || address.isEmpty()) {
            return false;
        }
        String instance = instance(site);
        if (instance == null || instance.isEmpty() || !address.startsWith(instance)) {
            return false;
        }
        // Up to a boundary, so that a host merely beginning with the same characters is not
        // taken for it: the instance is kept without its trailing slash, so what follows is
        // either nothing or the start of a path.
        String rest = address.substring(instance.length());
        return rest.isEmpty() || rest.charAt(0) == '/' || rest.charAt(0) == '?';
    }

    /**
     * @return The address with no trailing slash and a scheme, or null where what was typed
     *         cannot be one. A bare host is taken as https, since a reader types a name.
     */
    @Nullable
    public static String tidy(@Nullable String typed) {
        if (typed == null) {
            return null;
        }
        String address = typed.trim();
        while (address.endsWith("/")) {
            address = address.substring(0, address.length() - 1);
        }
        if (address.isEmpty()) {
            return null;
        }
        if (!address.contains("://")) {
            address = "https://" + address;
        }
        if (!address.startsWith("http://") && !address.startsWith("https://")) {
            return null;
        }
        // A host and nothing else. Anything carrying a path is a misunderstanding of the
        // setting rather than an instance, and quietly appending to it would ask the wrong
        // server for the wrong thing.
        String host = address.substring(address.indexOf("://") + 3);
        if (host.isEmpty() || host.contains("/")) {
            return null;
        }
        return address;
    }


    // endregion

    @Nullable
    public static SharedPreferences store() {
        Context context = Utils.getContext();
        return context == null
                ? null
                : context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

public static String hostOf(String address) {
        try {
            String host = Uri.parse(address).getHost();
            return host == null ? address : host;
        } catch (Exception ex) {
            return address;
        }
    }
}
