package app.variablenine.archive.core;

import android.content.Context;
import android.content.res.Configuration;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.ContextThemeWrapper;

import app.variablenine.archive.core.Switches.Switch;

/**
 * The switches of these patches, in the settings screen of the Morphe patches for Reddit.
 *
 * <p>That screen belongs to another bundle of patches and has no place where a bundle
 * like this one could enter its own settings. So the patches of this bundle look for it
 * while they are applied, and where it is in the app, they add one call to the end of
 * the method that builds it (SettingsHook.kt): {@link #add}, with the screen's fragment.
 * Nothing else of that bundle is touched or called. What is added here is made of
 * Android's own preference classes only, which is what that screen is made of, so its
 * search and its styling treat these rows like its own.</p>
 *
 * <p>The switches are not saved by the screen, whose file is Morphe's, but by
 * {@link Switches}. In an app without that screen there are no switches and everything
 * is on.</p>
 */
@SuppressWarnings("deprecation")
public final class SettingsScreen {

    /** Every key on the screen starts with this, so that none can be one of Morphe's. */
    static final String KEY = "variablenine_archive_";

    static final String TITLE = "Archive";
    static final String PREVIEW = "Markdown preview";

    private SettingsScreen() {
    }

    /**
     * Called by the settings screen when it has put its own entries together.
     *
     * @param screen its fragment. Taken as any object, so that the method that calls this
     *               stays valid whatever that fragment is.
     */
    public static void add(Object screen) {
        try {
            if (!(screen instanceof PreferenceFragment)) return;
            if (!archive() && !Features.preview()) return;
            PreferenceFragment fragment = (PreferenceFragment) screen;
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null || root.findPreference(KEY + "screen") != null) return;
            Context context = root.getContext();
            if (context == null) return;
            Switches.attach(context);

            // The screen comes in two forms: a list of pages, each opened by its row, or one
            // long list under headings. Which one it is shows in what it is made of.
            boolean pages = false;
            for (int i = 0; i < root.getPreferenceCount(); i++) {
                if (root.getPreference(i) instanceof PreferenceScreen) pages = true;
            }
            if (pages) {
                PreferenceScreen page = fragment.getPreferenceManager().createPreferenceScreen(themed(context));
                page.setKey(KEY + "screen");
                page.setTitle(title());
                page.setSummary(applied());
                root.addPreference(page);
                fill(context, page, true);
            } else {
                PreferenceCategory heading = new PreferenceCategory(context);
                heading.setKey(KEY + "screen");
                heading.setTitle(title());
                root.addPreference(heading);
                fill(context, heading, false);
            }
        } catch (Throwable t) {
            // The screen is another bundle's. Whatever goes wrong here, it must still open.
            Log.w("settings not added", t);
        }
    }

    private static boolean archive() {
        return Features.profile() || Features.thread() || Features.community();
    }

    /** What the page is called, by what is on it. */
    private static String title() {
        if (!Features.preview()) return TITLE;
        return archive() ? TITLE + " and preview" : PREVIEW;
    }

    /** The names of the patches that were applied, for the row that opens the page. */
    private static String applied() {
        StringBuilder names = new StringBuilder();
        if (Features.profile()) names.append("Profile archive");
        if (Features.thread()) names.append(names.length() > 0 ? ", " : "").append("Thread archive");
        if (Features.community()) names.append(names.length() > 0 ? ", " : "").append("Subreddit archive");
        if (Features.preview()) names.append(names.length() > 0 ? ", " : "").append(PREVIEW);
        return names.toString();
    }

    /**
     * @param headings whether each patch gets a heading of its own. A heading cannot stand
     *                 under another one, so in the long list everything stands under one.
     */
    private static void fill(Context context, PreferenceGroup group, boolean headings) {
        if (Features.profile()) {
            PreferenceGroup part = part(context, group, headings, "Profile archive");
            add(context, part, Switch.PROFILE, "Fill profiles",
                    "Posts and comments from the archive are added to the lists on a profile. "
                            + "Off: nothing is asked about a profile.");
            add(context, part, Switch.PROFILE_MARK, "Sign on a hiding profile",
                    "\uD83D\uDE48 behind the name at the top of a profile that keeps posts or comments off it.");
        }
        if (Features.thread()) {
            PreferenceGroup part = part(context, group, headings, "Thread archive");
            add(context, part, Switch.COMMENTS, "Removed and deleted comments",
                    "Under a post, they get their text back from the archive.");
            add(context, part, Switch.UNLISTED, "Removed comments nobody answered",
                    "Reddit leaves them out of the list. To find them, the archive is asked about "
                            + "every post whose comments you open.");
            add(context, part, Switch.POST_TEXT, "Removed and deleted posts",
                    "On its page, such a post gets its text back from the archive.");
            add(context, part, Switch.EDITS, "Earlier text of what was edited",
                    "An edited post or comment shows below it what the archive saw before.");
            add(context, part, Switch.NAMES, "Deleted and suspended accounts",
                    "A deleted account gets the name the archive saw, a suspended one a note.");
        }
        if (Features.community()) {
            PreferenceGroup part = part(context, group, headings, "Subreddit archive");
            add(context, part, Switch.COMMUNITY_NEW, "Gone posts in New",
                    "Removed and deleted posts stand where they stood in a community's list by New.");
            add(context, part, Switch.COMMUNITY_REMOVED, "\"Removed\" in the sort menu",
                    "An entry that lists nothing but a community's removed and deleted posts.");
        }
        if (Features.preview()) {
            PreferenceGroup part = part(context, group, headings, PREVIEW);
            add(context, part, Switch.PREVIEW, "Markdown while writing a comment",
                    "A comment you write is drawn the way it will come out, with the signs in grey.");
        }
        // The rest is about the archive.
        if (!archive()) return;
        PreferenceGroup part = part(context, group, headings, "Everywhere");
        if (Features.profile() || Features.community()) {
            add(context, part, Switch.ROW_SIGNS, "Signs in lists",
                    "A post from the archive shows a sign of what became of it next to its time.");
        }
        add(context, part, Switch.MESSAGES, "Messages",
                "A short message where the archive answers late, is behind, or has nothing.");
    }

    private static PreferenceGroup part(Context context, PreferenceGroup group, boolean headings, String title) {
        if (!headings) return group;
        PreferenceCategory heading = new PreferenceCategory(context);
        heading.setTitle(title);
        // Into the page first: a heading takes rows only once it belongs to a screen.
        group.addPreference(heading);
        return heading;
    }

    private static void add(Context context, PreferenceGroup group, final Switch which, String title, String says) {
        SwitchPreference row = new SwitchPreference(context);
        row.setKey(KEY + which.key);
        // Saved by Switches, into a file of its own. The screen's file is Morphe's.
        row.setPersistent(false);
        row.setTitle(title);
        row.setSummary(says);
        row.setChecked(Switches.on(which));
        row.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference preference, Object value) {
                try {
                    Switches.set(which, Boolean.TRUE.equals(value));
                } catch (Throwable t) {
                    Log.w("switch not set", t);
                }
                return true;
            }
        });
        group.addPreference(row);
    }

    /** A page opens as a window of its own, which is dark where the app is. */
    private static Context themed(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return new ContextThemeWrapper(context, night == Configuration.UI_MODE_NIGHT_YES
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
    }
}
