package app.morphe.extension.syncforreddit.ui.report;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import androidx.fragment.app.FragmentManager;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.lang.ref.WeakReference;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.RedditCredentials;

/**
 * Offers the reasons a post can be reported for, rather than an empty box.
 *
 * <p>Sync asks the reader to type a reason and sends it as free text. Every other client offers
 * the subreddit's own rules and Reddit's site-wide ones, because that is what Reddit's own
 * report form does and what moderators act on.
 *
 * <p><b>The shape of the call is not guessable, so it is worth writing down.</b> Reddit's
 * <code>api/report</code> takes the chosen words in a field named after what <em>kind</em> of
 * reason it is, and a separate <code>reason</code> saying which kind that was:
 *
 * <pre>
 * thing_id = t3_…          the post
 * sr_name  = subreddit     without the r/
 * api_type = json
 * rule_reason  = "No reposts"             with reason = rule_reason_selected
 * site_reason  = "It Is Spam"             with reason = site_reason_selected
 * other_reason = whatever was typed       with reason = other
 * </pre>
 *
 * <p>Sending the words without that sentinel is what Sync does today and is why its reports
 * arrive as free text. The four site-wide reasons are Reddit's own wording and must be sent
 * exactly: they are matched, not read.
 *
 * <p>Taken from Infinity for Reddit and its maintained fork Continuum, both of which file
 * reports this way against current Reddit.
 *
 * @noinspection unused
 */
public final class ReportReasons {
    /** Reddit's own site-wide reasons, which are matched exactly and so cannot be reworded. */
    private static final String[] SITE_WIDE = {
            "It Is Spam",
            "It Contains Copyright Issue",
            "It Contains Child Pornography",
            "It Contains Abusive Content",
    };

    private static final String TYPED = "Something else…";

    private static final Executor ASKING = Executors.newSingleThreadExecutor();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ReportReasons() {}

    /** The words last offered and the field each has to be sent in. */
    private static final java.util.Map<String, String> offered =
            new java.util.LinkedHashMap<>();

    /** What the sheet now on the screen is about, or null where it is one of Sync's own. */
    @Nullable
    private static volatile String reporting;

    @Nullable
    private static volatile String inSubreddit;

    // Weakly, and cleared as soon as the sheet has been answered. A static field holding an
    // activity keeps the whole screen alive after it has gone, and this one would hold it from
    // the moment a report is offered until the next one is — a rotation away.
    @Nullable
    private static volatile WeakReference<Activity> on;

    @Nullable
    private static volatile WeakReference<FragmentManager> showing;

    /**
     * Called in place of Sync opening its box, with the post being reported.
     *
     * <p>The subreddit's rules are asked for first, because they are the reasons worth offering
     * and the ones Sync never had. Where they cannot be had — no credentials seen yet, or the
     * subreddit answers nothing — the site-wide ones are offered on their own rather than
     * nothing at all.
     */
    public static void offer(Activity where, FragmentManager manager, xa.d post) {
        if (where == null || manager == null || post == null) {
            return;
        }
        final String subreddit = post.V0();
        // U() is the post's id on its own; Reddit wants the kind in front of it.
        final String thing = "t3_" + post.U();
        Logger.printDebug(() -> "report: asked about " + thing + " in r/" + subreddit);

        ASKING.execute(() -> {
            final List<String> rules = rulesOf(subreddit);
            MAIN.post(() -> {
                offered.clear();
                for (String rule : rules) {
                    offered.put(rule, "rule_reason");
                }
                for (String site : SITE_WIDE) {
                    offered.put(site, "site_reason");
                }
                offered.put(TYPED, "");

                reporting = thing;
                inSubreddit = subreddit;
                on = new WeakReference<>(where);
                showing = new WeakReference<>(manager);

                String[] words = offered.keySet().toArray(new String[0]);
                // Sync's own sheet for choosing a reason — the one its moderator tools use —
                // so this is a pane from the bottom with the app's own rows rather than
                // something of ours pretending.
                s9.g.e(t9.z1.class, manager, t9.z1.C4(words));
            });
        });
    }

    /**
     * Called when a row of that sheet is tapped, before Sync handles it.
     *
     * @return Whether this was one of ours, in which case Sync must not go on to treat it as a
     *         moderator looking at the reports already made.
     */
    public static boolean chose(String words) {
        String thing = reporting;
        String subreddit = inSubreddit;
        WeakReference<Activity> held = on;
        Activity where = held == null ? null : held.get();
        if (thing == null || words == null || !offered.containsKey(words)) {
            return false;
        }
        String field = offered.get(words);
        reporting = null;

        if (TYPED.equals(words)) {
            // Sync's own box, which is what it always showed and still sends as free text.
            WeakReference<FragmentManager> heldManager = showing;
            FragmentManager manager = heldManager == null ? null : heldManager.get();
            on = null;
            showing = null;
            if (manager != null) {
                s9.g.g(t9.y1.class, manager, thing.startsWith("t3_") ? thing.substring(3) : thing);
            }
            return true;
        }
        on = null;
        showing = null;
        if (where != null && field != null && !field.isEmpty()) {
            send(where, subreddit, thing, field, words);
        }
        return true;
    }

    private static void send(Activity where, String subreddit, String thing, String field,
                             String words) {
        ASKING.execute(() -> {
            boolean went = post(subreddit, thing, field, words);
            MAIN.post(() -> {
                if (where.isFinishing()) {
                    return;
                }
                android.widget.Toast.makeText(where, app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(went ? "Reported" : "Could not report this post"),
                        android.widget.Toast.LENGTH_SHORT).show();
            });
        });
    }

    /** @return Every rule the subreddit publishes, by the short name Reddit matches on. */
    private static List<String> rulesOf(String subreddit) {
        List<String> rules = new ArrayList<>();
        String credentials = RedditCredentials.authorization();
        if (credentials == null || subreddit == null || subreddit.isEmpty()) {
            return rules;
        }
        HttpURLConnection asking = null;
        try {
            asking = (HttpURLConnection) new URL(
                    "https://oauth.reddit.com/r/" + subreddit + "/about/rules.json")
                    .openConnection();
            asking.setRequestProperty("Authorization", credentials);
            String agent = RedditCredentials.userAgent();
            if (agent != null) {
                asking.setRequestProperty("User-Agent", agent);
            }
            asking.setConnectTimeout(8000);
            asking.setReadTimeout(8000);

            if (asking.getResponseCode() != HttpURLConnection.HTTP_OK) {
                Logger.printInfo(() -> "report: no rules for r/" + subreddit);
                return rules;
            }
            JSONArray said = new JSONObject(read(asking.getInputStream()))
                    .optJSONArray("rules");
            for (int i = 0; said != null && i < said.length(); i++) {
                JSONObject rule = said.optJSONObject(i);
                if (rule == null) {
                    continue;
                }
                String name = rule.optString("short_name", "");
                if (!name.isEmpty()) {
                    rules.add(name);
                }
            }
            Logger.printDebug(() -> "report: r/" + subreddit + " has " + rules.size() + " rules");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "report: could not read the rules: " + ex);
        } finally {
            if (asking != null) {
                asking.disconnect();
            }
        }
        return rules;
    }

    private static boolean post(String subreddit, String thing, String field, String words) {
        // As the reader, not as the app: a report is a write, and the header an interceptor
        // scrapes off the wire names the client rather than the account.
        String credentials = RedditCredentials.asTheReader();
        if (credentials == null) {
            Logger.printInfo(() -> "report: nothing to ask Reddit with");
            return false;
        }
        HttpURLConnection asking = null;
        try {
            String reason = "rule_reason".equals(field) ? "rule_reason_selected"
                    : "site_reason".equals(field) ? "site_reason_selected" : "other";
            String body = "thing_id=" + URLEncoder.encode(thing, "UTF-8")
                    + "&sr_name=" + URLEncoder.encode(subreddit, "UTF-8")
                    + "&api_type=json"
                    + "&reason=" + reason
                    + "&" + field + "=" + URLEncoder.encode(words, "UTF-8");

            asking = (HttpURLConnection) new URL("https://oauth.reddit.com/api/report")
                    .openConnection();
            asking.setRequestMethod("POST");
            asking.setDoOutput(true);
            asking.setRequestProperty("Authorization", credentials);
            asking.setRequestProperty("Content-Type",
                    "application/x-www-form-urlencoded; charset=UTF-8");
            String agent = RedditCredentials.userAgent();
            if (agent != null) {
                asking.setRequestProperty("User-Agent", agent);
            }
            asking.setConnectTimeout(8000);
            asking.setReadTimeout(10000);

            try (OutputStream writing = asking.getOutputStream()) {
                writing.write(body.getBytes("UTF-8"));
            }

            int said = asking.getResponseCode();
            String answer = said == HttpURLConnection.HTTP_OK
                    ? read(asking.getInputStream()) : "";
            Logger.printDebug(() -> "report: " + field + "=" + words + " answered " + said
                    + " " + answer);
            // Reddit answers 200 with its errors inside, so the status alone proves nothing.
            return said == HttpURLConnection.HTTP_OK && !answer.contains("\"errors\": [[")
                    && !answer.contains("\"errors\":[[");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "report: could not report " + thing + ": " + ex);
            return false;
        } finally {
            if (asking != null) {
                asking.disconnect();
            }
        }
    }

    private static String read(InputStream from) throws java.io.IOException {
        ByteArrayOutputStream held = new ByteArrayOutputStream();
        byte[] block = new byte[8192];
        int read;
        while ((read = from.read(block)) > 0) {
            held.write(block, 0, read);
        }
        return held.toString("UTF-8");
    }
}
