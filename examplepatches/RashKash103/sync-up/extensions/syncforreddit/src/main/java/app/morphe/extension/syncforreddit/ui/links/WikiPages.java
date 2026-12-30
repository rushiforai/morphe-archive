package app.morphe.extension.syncforreddit.ui.links;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.Browsers;
import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.feedback.Problems;
import com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip;

/**
 * Opens a wiki page in the browser where Sync's wiki sheet cannot load it.
 *
 * <p>In May 2025 Reddit gave subreddits a new wiki, and the two no longer share pages. A page
 * written only on the new one is answered {@code PAGE_NOT_FOUND} by the API every app reads,
 * {@code /r/<name>/wiki/<page>}, while the website shows it. So Sync's sheet said
 * <i>Error loading wiki</i> for a link a moderator had put in their own subreddit's post.
 *
 * <p>Only a refusal (404 or 403) is sent to the browser. A dropped connection is left to Sync,
 * since the browser would fail the same way.
 *
 * <p>A wiki link on {@code sh.reddit.com}, Reddit's host for its new site, is sent there
 * before Sync is asked at all: it was written to point at the new wiki, as a subreddit's old
 * wiki does to say where its pages went, and Sync would only open the old page again.
 *
 * <p>A page Sync does load may be an old copy left behind, which nothing in the API can tell
 * apart from a page still kept up, so every page it shows carries a chip above it opening the
 * same page on the new wiki.
 *
 * @noinspection unused
 */
public final class WikiPages {
    private WikiPages() {}

    private static final Pattern WIKI =
            Pattern.compile("(?i)(?:^|/)r/([A-Za-z0-9_]+)/wiki/?([^?#]*)");

    /**
     * Called first in the sheet's error listener.
     *
     * @param sheet     The wiki sheet.
     * @param error     Volley's error.
     * @param shownWith What the sheet was opened with: the link that was tapped.
     * @return True where the page was opened in the browser, so the sheet only closes.
     */
    public static boolean failed(Object sheet, Object error, @Nullable String shownWith) {
        try {
            int status = statusOf(error);
            if (status != 404 && status != 403) {
                Logger.printInfo(() -> "wiki: " + shownWith + " failed with " + status
                        + ", left to Sync");
                return false;
            }
            String address = addressOf(shownWith);
            if (address == null) {
                Logger.printInfo(() -> "wiki: no page in " + shownWith);
                return false;
            }
            Activity activity = Problems.activityOf(sheet);
            if (activity == null) return false;
            Logger.printInfo(() -> "wiki: " + address + " answered " + status);
            if (!toTheBrowser(activity, address)) return false;
            gb.p.c(activity, "Sync can't load this wiki page, so it opened in your browser");
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "wiki: left the error to Sync: " + ex);
            return false;
        }
    }

    /**
     * Called once the sheet has drawn a page, with what it was opened with. Puts a chip above
     * the page that opens the same page on the new wiki, in the browser.
     */
    public static void loaded(Object sheet, @Nullable String shownWith) {
        try {
            String address = addressOf(shownWith);
            if (address == null) return;
            // ButterKnife's name for the page, which the minifier leaves alone.
            Field field = sheet.getClass().getDeclaredField("mContent");
            field.setAccessible(true);
            Object found = field.get(sheet);
            if (!(found instanceof LinearLayout)) return;
            LinearLayout content = (LinearLayout) found;
            for (int i = 0; i < content.getChildCount(); i++) {
                if (NEW_WIKI.equals(content.getChildAt(i).getTag())) return;
            }
            ContentChip chip = new ContentChip(content.getContext());
            chip.setTag(NEW_WIKI);
            chip.setText("Open the new wiki");
            chip.setContentDescription("Open this page on Reddit's new wiki, in the browser");
            try {
                int icon = Ids.drawable("outline_open_in_browser_24");
                if (icon != 0) chip.Q(icon);
            } catch (Throwable ignored) {
                // The words say it on their own.
            }
            // Sync fills a chip in the color its sheets are drawn in, so on a sheet a chip has
            // no edge. An outline in the page's own text color gives it one, in either theme.
            try {
                int words = chip.getCurrentTextColor();
                chip.S(android.content.res.ColorStateList.valueOf(
                        (words & 0x00FFFFFF) | 0x40000000));
                chip.T(content.getResources().getDisplayMetrics().density);
            } catch (Throwable ignored) {
                // Drawn as Sync draws it.
            }
            chip.setOnClickListener(tapped -> toTheBrowser(tapped.getContext(), address));
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            place.bottomMargin = Math.round(8 * content.getResources().getDisplayMetrics().density);
            content.addView(chip, 0, place);
            Logger.printInfo(() -> "wiki: offered " + address + " on the new wiki");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "wiki: no way to the new wiki: " + ex);
        }
    }

    private static final String NEW_WIKI = "sync_up_new_wiki";

    /**
     * Called first where Sync decides what to do with a tapped link.
     *
     * @return True where the link was to Reddit's new wiki and was opened in the browser, so
     *         Sync does nothing more with it.
     */
    public static boolean opensNewWiki(@Nullable Context context, @Nullable String link) {
        try {
            if (context == null || link == null) return false;
            Uri uri = Uri.parse(link.trim());
            if (!"sh.reddit.com".equalsIgnoreCase(uri.getHost())) return false;
            String address = addressOf(uri.getPath());
            if (address == null) return false;
            return toTheBrowser(context, address);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "wiki: left the link to Sync: " + ex);
            return false;
        }
    }

    private static boolean toTheBrowser(Context context, String address) {
        String browser = Browsers.find(context);
        if (browser == null) {
            Logger.printInfo(() -> "wiki: no browser for " + address);
            return false;
        }
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(address))
                .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(browser);
        if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(view);
        Logger.printInfo(() -> "wiki: " + address + " opened in " + browser);
        return true;
    }

    /** @return The page on the website, or {@code null} where the link names none. */
    @Nullable
    static String addressOf(@Nullable String link) {
        if (link == null) return null;
        Matcher matcher = WIKI.matcher(link);
        if (!matcher.find()) return null;
        String page = matcher.group(2);
        while (page.endsWith("/")) page = page.substring(0, page.length() - 1);
        if (page.isEmpty()) page = "index";
        return "https://www.reddit.com/r/" + matcher.group(1) + "/wiki/" + page;
    }

    /** @return The HTTP status Volley was answered with, or 0 where there was no answer. */
    private static int statusOf(Object error) {
        try {
            Field response = error.getClass().getField("networkResponse");
            Object answer = response.get(error);
            if (answer == null) return 0;
            return answer.getClass().getField("statusCode").getInt(answer);
        } catch (Throwable ex) {
            return 0;
        }
    }
}
