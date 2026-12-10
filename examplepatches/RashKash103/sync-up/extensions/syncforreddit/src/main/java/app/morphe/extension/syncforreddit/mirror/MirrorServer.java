package app.morphe.extension.syncforreddit.mirror;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Base64;

import androidx.annotation.Nullable;

import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.redirects.CertificateDialog;
import app.morphe.extension.syncforreddit.redirects.ClientCertificate;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The instance a reader hosts, and what it takes to reach it.
 *
 * <p>A front end somebody runs for themselves is very often not open to the world — it sits
 * behind a reverse proxy asking for a password, or behind one asking for a client certificate,
 * because publishing a front end with nothing in front of it invites everybody else's traffic
 * and the rate limit that comes with it. Neither can be typed into an address, so both are
 * asked for here, for whichever service this is.
 *
 * <p><b>The address and the secrets are kept in `sync_up_servers`, which Sync has never heard
 * of.</b> Sync's Backup walks the settings it knows and writes every one of them out, and that
 * file is copied between devices and handed to whoever is helping — so the address of a server
 * the reader runs has no business in it, and a password for it even less. The switches saying a
 * password or a certificate is <b>needed</b> are Sync's own and do travel, deliberately: a
 * restored copy that already knows to ask leaves only the secret itself to fill in.
 */
public final class MirrorServer {
    private MirrorServer() {}

    /** The one file every site's address and secrets live in. Sync cannot write it out. */
    private static final String STORE = "sync_up_servers";

    // region Whether it is on at all









    // endregion

    // region The address









    // endregion

    // region What it asks for

    /**
     * @return Whether the instance is asked for a password.
     *
     *         <p>The two switches are Sync's own kind and so are kept where Sync keeps its
     *         settings, which means they travel in a backup — deliberately. What the password
     *         <b>is</b> stays in our own file, which a backup cannot reach.
     */
    public static boolean asksForAPassword(MirrorSite site) {
        return SyncUpSettings.flag(site.basicKey(), false);
    }

    /** @return Whether a client certificate is offered to the instance. Kept as above. */
    public static boolean asksForACertificate(MirrorSite site) {
        return SyncUpSettings.flag(site.certificateSwitchKey(), false);
    }

    @Nullable
    public static String user(MirrorSite site) {
        return text(site.userKey());
    }

    @Nullable
    public static String password(MirrorSite site) {
        return text(site.passwordKey());
    }

    public static void setUser(MirrorSite site, @Nullable String typed) {
        put(site.userKey(), typed);
    }

    public static void setPassword(MirrorSite site, @Nullable String typed) {
        put(site.passwordKey(), typed);
    }

    @Nullable
    public static String certificate(MirrorSite site) {
        return text(site.certificateKey());
    }

    @Nullable
    public static String certificatePassword(MirrorSite site) {
        return text(site.certificatePasswordKey());
    }

    public static boolean hasACertificate(MirrorSite site) {
        return ClientCertificate.looksSet(certificate(site));
    }

    public static boolean wasCertified(MirrorSite site) {
        try {
            SharedPreferences settings = MirrorAddress.store();
            return settings != null && settings.getBoolean(site.wasCertifiedKey(), false);
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not read " + site.wasCertifiedKey() + ": " + ex);
            return false;
        }
    }

    /**
     * @return Where this instance's certificate is kept, in the shape the dialog that asks for
     *         one speaks. The dialog is the redirects' — a certificate is a certificate, and the
     *         reader should be asked for one the same way wherever they are asked.
     */
    public static CertificateDialog.Holder certificateHolder(MirrorSite site) {
        return new CertificateDialog.Holder() {
            @Override
            public String name() {
                String instance = MirrorAddress.instance(site);
                return instance == null ? "your " + site.frontEnd() : MirrorAddress.hostOf(instance);
            }

            @Override
            public String whoItGoesTo() {
                String instance = MirrorAddress.instance(site);
                return instance == null
                        ? "Offered to your " + site.frontEnd()
                                + " once its address is set, and to nothing else."
                        : "Offered to " + MirrorAddress.hostOf(instance) + " and to nothing else.";
            }

            @Override
            public boolean isSet() {
                return hasACertificate(site);
            }

            @Override
            public boolean wasSet() {
                return wasCertified(site);
            }

            @Override
            public void set(String pasted, String password) {
                put(site.certificateKey(), pasted);
                put(site.certificatePasswordKey(), password);
                SharedPreferences settings = MirrorAddress.store();
                if (settings != null) {
                    settings.edit().putBoolean(site.wasCertifiedKey(), true).apply();
                }
            }

            @Override
            public void clear() {
                put(site.certificateKey(), null);
                put(site.certificatePasswordKey(), null);
                SharedPreferences settings = MirrorAddress.store();
                if (settings != null) {
                    settings.edit().remove(site.wasCertifiedKey()).apply();
                }
            }
        };
    }

    // endregion

    // region Reaching it

    /**
     * @return The `Authorization` header the instance is asked with, or null where it is not
     *         asked for a password. Built here rather than at each call so that the one place
     *         that knows the password is the one place that encodes it.
     */
    @Nullable
    public static String authorization(MirrorSite site) {
        if (!asksForAPassword(site)) {
            return null;
        }
        String user = user(site);
        String password = password(site);
        if (user == null || user.isEmpty()) {
            return null;
        }
        try {
            String pair = user + ":" + (password == null ? "" : password);
            return "Basic " + Base64.encodeToString(pair.getBytes("UTF-8"), Base64.NO_WRAP);
        } catch (UnsupportedEncodingException ex) {
            Logger.printInfo(() -> "mirror: could not encode the password: " + ex);
            return null;
        }
    }



    @Nullable
    private static String text(String key) {
        try {
            SharedPreferences settings = MirrorAddress.store();
            String held = settings == null ? null : settings.getString(key, "");
            return held == null || held.isEmpty() ? null : held;
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not read " + key + ": " + ex);
            return null;
        }
    }

    private static void put(String key, @Nullable String value) {
        SharedPreferences settings = MirrorAddress.store();
        if (settings == null) {
            return;
        }
        if (value == null || value.isEmpty()) {
            settings.edit().remove(key).apply();
        } else {
            settings.edit().putString(key, value).apply();
        }
    }

    /**
     * Offers this instance's client certificate to a connection about to be made to it.
     *
     * <p>Asked of every request to that instance and of nothing else: a certificate names
     * whoever holds it, so offering one to a host that merely asked would hand the reader's
     * name to whoever cared to ask for it.
     */
    public static void offerOn(MirrorSite site, HttpURLConnection asking) {
        if (!asksForACertificate(site)) {
            return;
        }
        String pasted = certificate(site);
        if (ClientCertificate.looksSet(pasted)) {
            ClientCertificate.offerOn(asking, pasted, certificatePassword(site));
        }
    }
}
