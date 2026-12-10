package app.morphe.extension.syncforreddit.help;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.Logger;

/**
 * Opens one of the repository's help pages inside Sync.
 *
 * <p>A page is a Markdown file in {@code docs/help/} — the same file GitHub shows — which the
 * build carries into the bundle and the help patch writes into the app's assets. Anything that
 * wants a help row calls {@link #show} with the file's name and depends on that patch; nothing
 * else is needed, and a page added to the folder is in the next build with no code at all.
 *
 * @noinspection unused
 */
public final class Help {
    /** Where the pages are in the app's assets. */
    static final String FOLDER = "sync_up_help/";

    /** What the reader last chose on each page, so going back shows the same steps. */
    private static final String STORE = "sync_up_help";

    private static final String REPOSITORY = "https://github.com/RashKash103/sync-up";

    private Help() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** The version of the bundle the pages were built into. Overridden by the patch. */
    public static String version() {
        // Overridden by patch.
        return "";
    }

    /** @return The page on GitHub, at exactly the version this copy carries. */
    static String onGitHub(String page) {
        String version = version();
        String at = version.isEmpty() ? "main" : "v" + version;
        return REPOSITORY + "/blob/" + at + "/docs/help/" + page + ".md";
    }

    /** @return The page, or null where this copy does not carry it. */
    @Nullable
    static HelpDocument read(Context context, String page) {
        try (InputStream in = context.getAssets().open(FOLDER + page + ".md")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return HelpDocument.parse(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (Exception ex) {
            Logger.printInfo(() -> "help: could not read " + page + ": " + ex);
            return null;
        }
    }

    /**
     * Shows a page in a window of its own. Where it cannot be read, the page on GitHub is opened
     * instead, so a help row never does nothing.
     *
     * @param page The file's name in {@code docs/help/}, without {@code .md}.
     */
    public static void show(Context context, String page) {
        HelpDocument document = isPatchIncluded() ? read(context, page) : null;
        if (document == null) {
            HelpWindow.openInBrowser(context, onGitHub(page));
            return;
        }
        try {
            new HelpWindow(context, page, document).show();
        } catch (Exception ex) {
            Logger.printInfo(() -> "help: could not show " + page + ": " + ex);
            HelpWindow.openInBrowser(context, onGitHub(page));
        }
    }

    @Nullable
    static String chosen(Context context, String page, String question) {
        try {
            return prefs(context).getString(page + "#" + question, null);
        } catch (Exception ex) {
            return null;
        }
    }

    static void choose(Context context, String page, String question, String option) {
        try {
            prefs(context).edit().putString(page + "#" + question, option).apply();
        } catch (Exception ignored) {
            // Remembering is a convenience; the page works without it.
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }
}
