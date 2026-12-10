package app.morphe.extension.syncforreddit.mirror;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Every site this build can read through a front end, so that one can be found again by name.
 *
 * <p>A sheet of ours is rebuilt from its class name after the process has been away, and what it
 * is about has to travel in its arguments rather than in a static — so the arguments carry the
 * site's key prefix and the site itself is looked up here. The same lookup is what lets one
 * screen, one dialog and one set of alerts serve every site there is.
 */
public final class MirrorSites {
    private static final List<MirrorSite> known = new ArrayList<>(2);

    private MirrorSites() {}

    /** Called once per site, as its patch readies itself. */
    public static synchronized void register(MirrorSite site) {
        for (MirrorSite each : known) {
            if (each.keyPrefix().equals(site.keyPrefix())) {
                return;
            }
        }
        known.add(site);
    }

    /** @return Every site in this build, which is none where no mirror patch was applied. */
    public static List<MirrorSite> all() {
        // Outside the lock: a site's class registers itself as it loads, and loading one while
        // holding this lock would deadlock against a thread loading the same class on its own.
        loadEverySite();
        List<MirrorSite> every;
        synchronized (MirrorSites.class) {
            every = new ArrayList<>(known);
        }
        // Only those patched in, which is what the list held before every site was loaded here:
        // a site's class used only to load once its own patch had put it to use.
        List<MirrorSite> patched = new ArrayList<>(every.size());
        for (MirrorSite site : every) {
            if (site.isPatchIncluded()) {
                patched.add(site);
            }
        }
        return patched;
    }

    /**
     * Each site's class, which registers it as it loads. Named rather than referenced so that
     * this package does not depend on any one site's.
     */
    private static final String[] SITES = {
            "app.morphe.extension.syncforreddit.http.instagram.InstagramSite",
            "app.morphe.extension.syncforreddit.http.x.XSite",
    };

    private static volatile boolean loaded;

    /**
     * Loads every site's class, so that the list is whole however early it is asked for.
     *
     * <p><b>A site only registered once something had used it</b>, which is the first request
     * the mirror answers or the first time its settings screen is drawn. Settings opened straight
     * from a fresh start found neither mirror, so a restored copy with a mirror turned on and no
     * address for it said nothing at all — measured, and the alerts appeared once the feed had
     * been loaded first. Whether the patch for a site is in this build is still the site's own
     * question, so a site loaded here and not patched in says nothing.
     */
    private static void loadEverySite() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (String site : SITES) {
            try {
                Class.forName(site);
            } catch (Throwable ignored) {
                // Not in this extension, which leaves it unregistered as before.
            }
        }
    }

    /** @return The site that key prefix belongs to, or null where this build has no such site. */
    @Nullable
    public static MirrorSite byPrefix(@Nullable String prefix) {
        loadEverySite();
        return knownByPrefix(prefix);
    }

    @Nullable
    private static synchronized MirrorSite knownByPrefix(@Nullable String prefix) {
        if (prefix == null) {
            return null;
        }
        for (MirrorSite site : known) {
            if (site.keyPrefix().equals(prefix)) {
                return site;
            }
        }
        return null;
    }
}
