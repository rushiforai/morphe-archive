package app.morphe.extension.syncforreddit.mirror;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.preference.Preference;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.redirects.CertificateDialog;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Where a reader's own instance is set up, as a screen of Sync's own settings.
 *
 * <p>One screen for every site there is: an address, a password where the instance asks for one,
 * a client certificate where it asks for that, a row that says whether it answered, and a credit
 * to whoever wrote the front end. What differs between sites is the words and the keys, and
 * those come from the {@link MirrorSite}.
 *
 * <p><b>A screen is a class of its own</b> rather than one class told which screen it is: a
 * fragment is rebuilt from its class name when the screen rotates or the activity comes back,
 * and nothing calls the lookup again at that point, so a class that had been handed its id would
 * come back not knowing which screen it was and load the wrong one. Each site therefore declares
 * a near-empty subclass of this.
 *
 * @noinspection unused
 */
public abstract class MirrorScreen extends pa.d {
    /** How a site makes one of its own. */
    public interface Maker {
        MirrorScreen make();
    }

    /**
     * Which site each screen belongs to.
     *
     * <p>Here rather than on {@link MirrorSite} so that a site stays light enough to be checked
     * offline: the gate every injected hook asks is a site's, and one that knew how to build a
     * settings screen would drag the whole of androidx into a test about link grammar.
     */
    private static final java.util.Map<Integer, Maker> screens =
            new java.util.LinkedHashMap<>();

    private static final java.util.Map<Integer, MirrorSite> sites =
            new java.util.LinkedHashMap<>();

    /** Called once per site, by something that is already drawing settings. */
    public static synchronized void register(MirrorSite site, Maker maker) {
        screens.put(site.screenId(), maker);
        sites.put(site.screenId(), site);
    }

    /** @return Which site this screen is for. */
    protected abstract MirrorSite site();

    /**
     * Kept for as long as the screen is: the settings keep only a weak hold on a listener, and
     * one that is not kept anywhere is collected and stops being told anything.
     */
    private final List<SharedPreferences.OnSharedPreferenceChangeListener> watching =
            new ArrayList<>();

    @Override
    public void C3(Bundle state, String rootKey) {
        MirrorSite site = site();
        t3(ResourceUtils.getIdentifier(ResourceType.XML, site.screenXml()));
        super.C3(state, rootKey);

        try {
            address(site);
            typedInto(site, site.userKey(), MirrorCredentials.Which.USER);
            typedInto(site, site.passwordKey(), MirrorCredentials.Which.PASSWORD);
            theCertificate(site);
            follow(site.basicKey(), this::showWhatApplies);
            follow(site.certificateSwitchKey(), this::showWhatApplies);
            tryIt(site);
            opens(site.projectRowKey(), site.projectUrl());
            showWhatApplies();
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not set the screen up: " + ex);
        }
    }

    // region The rows

    private void address(MirrorSite site) {
        Preference row = y(site.addressRowKey());
        if (row == null) {
            return;
        }
        sayTheAddress(site, row);
        row.A0(tapped -> {
            FragmentManager manager = MirrorAlerts.managerOf(this);
            if (manager == null) {
                Logger.printInfo(() -> "mirror: nothing to show the sheet on");
                return true;
            }
            // Told when the sheet saves rather than after a wait, since the reader takes as
            // long as they take to type an address.
            MirrorInstanceInput.show(manager, site, () -> sayTheAddress(site, tapped));
            return true;
        });
    }

    private static void sayTheAddress(MirrorSite site, Preference row) {
        String set = MirrorAddress.instance(site);
        row.D0(set == null || set.isEmpty()
                ? "Not set. Nothing is asked of anything until it is"
                : set);
    }

    /** What is of no use until the switch above it is on. */
    private void showWhatApplies() {
        MirrorSite site = site();
        enable(new String[]{site.userKey(), site.passwordKey()},
                MirrorServer.asksForAPassword(site));
        enable(new String[]{site.certificateKey()},
                MirrorServer.asksForACertificate(site));
    }

    /**
     * The certificate, asked for by the same dialog as a Rimgo instance's: one row rather than a
     * row for the certificate and another for its password, because the two are of no use apart.
     */
    private void theCertificate(MirrorSite site) {
        Preference row = y(site.certificateKey());
        if (row == null) {
            return;
        }
        sayAboutTheCertificate(site, row);
        row.A0(tapped -> {
            CertificateDialog.ask(tapped.k(), MirrorServer.certificateHolder(site),
                    () -> sayAboutTheCertificate(site, tapped));
            return true;
        });
    }

    private static void sayAboutTheCertificate(MirrorSite site, Preference row) {
        if (MirrorServer.hasACertificate(site)) {
            row.D0("Set");
        } else if (MirrorServer.wasCertified(site)) {
            row.D0("Set up, but not here: a backup does not carry it");
        } else {
            row.D0("Not set");
        }
    }

    private void tryIt(MirrorSite site) {
        Preference row = y(site.checkRowKey());
        if (row == null) {
            return;
        }
        row.A0(tapped -> {
            tapped.D0("Asking…");
            // Off the drawing thread: this opens a connection, and an instance that is not
            // there takes as long as the timeout to say so.
            new Thread(() -> {
                String said = MirrorCheck.tryIt(site);
                onTheScreen(() -> tapped.D0(said));
            }, "sync-up-mirror-check").start();
            return true;
        });
    }

    /**
     * The username and the password, asked for by the same dialog the alert at the top of the
     * settings uses: a restored copy is told there that its password did not come with it, and
     * being asked for it in two different ways would be two things to get right.
     */
    private void typedInto(MirrorSite site, String key, MirrorCredentials.Which which) {
        try {
            Preference row = y(key);
            if (row == null) {
                return;
            }
            row.D0(MirrorCredentials.saying(site, which));
            row.A0(tapped -> {
                MirrorCredentials.ask(tapped.k(), site, which,
                        () -> tapped.D0(MirrorCredentials.saying(site, which)));
                return true;
            });
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not make " + key
                    + " something to type into: " + ex);
        }
    }

    /**
     * Makes a row open a page in whatever the reader opens pages with.
     *
     * <p>Usable whether the site is turned on or not: what the front end is, and that it has to
     * be run rather than borrowed, are exactly what somebody deciding whether to turn this on
     * wants to read first.
     */
    private void opens(String key, String address) {
        try {
            Preference row = y(key);
            if (row == null) {
                return;
            }
            row.A0(tapped -> {
                try {
                    Intent going = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
                    going.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    tapped.k().startActivity(going);
                } catch (Exception ex) {
                    Logger.printInfo(() -> "mirror: could not open " + address + ": " + ex);
                }
                return true;
            });
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not make " + key + " open a page: " + ex);
        }
    }

    // endregion

    private void follow(String key, Runnable what) {
        try {
            SharedPreferences settings = SyncUpSettings.store();
            if (settings == null) {
                return;
            }
            SharedPreferences.OnSharedPreferenceChangeListener told = (changed, changedKey) -> {
                if (key.equals(changedKey)) {
                    what.run();
                }
            };
            watching.add(told);
            settings.registerOnSharedPreferenceChangeListener(told);
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not follow " + key + ": " + ex);
        }
    }

    private void enable(String[] keys, boolean enabled) {
        for (String key : keys) {
            Preference row = y(key);
            if (row != null) {
                row.q0(enabled);
            }
        }
    }

    private void onTheScreen(Runnable what) {
        try {
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    what.run();
                } catch (Exception ex) {
                    // The screen may have been left by the time an answer arrives.
                    Logger.printDebug(() -> "mirror: nothing to draw on any more: " + ex);
                }
            });
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not get back to the screen: " + ex);
        }
    }

    /**
     * Called where Sync looks up the fragment for a screen.
     *
     * @return The screen where the id belongs to a site in this build, and null for every other,
     *         which leaves Sync to look the id up as it always did.
     */
    @Nullable
    /** Each site's settings class, which registers its screen as it loads. */
    private static final String[] SETTINGS_CLASSES = {
            "app.morphe.extension.syncforreddit.http.instagram.InstagramSettings",
            "app.morphe.extension.syncforreddit.http.x.XSettings",
    };

    private static volatile boolean loaded;

    /**
     * Loads every site's settings class, so that its screen is known however it is reached.
     *
     * <p><b>A screen was only registered once some settings screen had been drawn</b>, since
     * that is what first touches the class registering it. A mirror screen reached any other
     * way — opened straight from an intent, or rebuilt by Android after the process was killed
     * while it was on the screen — found nothing and fell through to Sync's own lookup, which
     * throws "Unsupported preference fragment" and takes the app down. Measured by opening the
     * Instagram screen straight from a cold start.
     */
    private static void loadEverySite() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (String each : SETTINGS_CLASSES) {
            try {
                Class.forName(each);
            } catch (Throwable ignored) {
                // Not in this extension, which leaves its screen unregistered as before.
            }
        }
    }

    public static pa.d screenFor(int id) {
        loadEverySite();
        Maker maker;
        synchronized (MirrorScreen.class) {
            maker = screens.get(id);
        }
        if (maker == null) {
            return null;
        }
        try {
            pa.d screen = maker.make();
            // Given the same argument Sync gives its own, which is a search term.
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not open screen " + id + ": " + ex);
            return null;
        }
    }

    /** @return The name at the top, where the id is one of ours, and null for every other. */
    @Nullable
    public static String titleFor(int id) {
        loadEverySite();
        MirrorSite site;
        synchronized (MirrorScreen.class) {
            site = sites.get(id);
        }
        return site == null ? null : site.screenTitle();
    }
}
