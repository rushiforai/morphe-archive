package app.morphe.extension.syncforreddit.ui.polls;

import android.content.ContentValues;
import android.text.TextUtils;
import android.text.format.DateUtils;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirrored.Mirrored;
import app.morphe.extension.syncforreddit.ui.rich.RichContent;

/**
 * Draws a poll into the body of the post it belongs to.
 *
 * <p>Reddit answers a poll post with a {@code poll_data} object holding the options, what each
 * has been given, when voting closes and which one the reader chose. Sync has never read it — the
 * whole app holds no such string — so a poll arrives as a self post whose {@code selftext} is
 * usually empty, and is drawn as nothing at all.
 *
 * <p>The options are written into the HTML Sync has just built for the body, so they are drawn by
 * the same text view as everything else and need no view of their own. Only the built HTML is
 * touched: the raw markdown beside it is what the app hands to the editor when the author edits
 * their own post, and a poll written into that would be saved back to Reddit as the body.
 *
 * <p><b>Nothing here casts a vote</b>, because the public API has no way to. Reddit's own
 * endpoint table — the one every library is written against — carries {@code api/submit_poll_post}
 * for making a poll and {@code api/vote} for the arrows beside a post, and nothing for choosing
 * an option. Voting happens on Reddit's private GraphQL, which needs the official app's
 * credentials. So the way to vote is to leave the app, which Reddit's own {@code View Poll} link
 * in the body already does and which this keeps rather than replaces.
 *
 * @noinspection unused
 */
public final class Polls {
    /** Reddit's own cap on a poll, used only to refuse something malformed. */
    private static final int MOST_OPTIONS = 12;

    private static final int LONGEST_OPTION = 300;

    private static final int REMEMBERED = 64;

    /** The one link shape Sync lets out of the app. See {@link #linkTo(JSONObject)}. */
    private static final String POLL_LINK = "https://www.reddit.com/poll/";

    /**
     * What each post's poll comes to, by the post's id.
     *
     * <p>Keyed rather than simply held, because the parser calls itself: a crosspost is parsed
     * from inside the parse of the post that carries it, and a single remembered value would be
     * the inner post's by the time the outer one came to be written.
     */
    private static final Map<String, String> drawn = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(REMEMBERED, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > REMEMBERED;
                }
            });

    private Polls() {}

    /** Called with each post as it arrives, before anything has been read out of it. */
    public static void notice(@Nullable JSONObject post) {
        if (post == null) {
            return;
        }
        try {
            JSONObject poll = post.optJSONObject("poll_data");
            if (poll == null) {
                return;
            }
            String id = post.optString("id", "");
            if (id.isEmpty()) {
                return;
            }
            String block = render(post, poll);
            if (block != null) {
                drawn.put(id, block);
                Logger.printDebug(() -> "polls: " + id + " carries a poll");
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "polls: could not read the poll: " + ex);
        }
    }

    /**
     * Called where Sync is about to store the built body, with the values it is building.
     *
     * @return That body with the post's poll drawn under it, or exactly what was passed where the
     *         post has no poll.
     */
    public static String body(@Nullable ContentValues values, @Nullable String html) {
        try {
            if (values == null) {
                return html;
            }
            String id = values.getAsString("_id");
            if (id == null) {
                return html;
            }
            String block = drawn.get(id);
            if (block == null) {
                return html;
            }
            // An empty body is the ordinary case: a poll is usually posted with nothing else.
            // The rule is drawn only where there is something above it to be ruled off from --
            // on its own it is a bare dash at the top of the post, which is what a mirrored
            // poll, whose words stand as the title, came out as.
            if (html == null || html.isEmpty()) {
                return block;
            }
            return hideLinkFromPlain(html) + "<hr>" + block;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "polls: could not draw the poll: " + ex);
            return html;
        }
    }

    /**
     * Wraps Reddit's own <i>View Poll</i> link so that it is still drawn under the post, where it
     * is the way to vote, and left out of the shortened copy kept for a feed row, where it is a
     * line spent saying what the heading under it already says.
     *
     * <p>The markers go inside the element rather than around it: text of ours at the top level
     * of the HTML would be put in a paragraph of its own by the parse and drawn as a blank line.
     */
    private static String hideLinkFromPlain(String html) {
        int opens = html.indexOf("<a href=\"" + POLL_LINK);
        if (opens < 0) {
            return html;
        }
        int shuts = html.indexOf("</a>", opens);
        if (shuts < 0) {
            return html;
        }
        shuts += "</a>".length();
        return html.substring(0, opens) + RichContent.open("swap", "")
                + html.substring(opens, shuts) + RichContent.close() + html.substring(shuts);
    }

    /** How much of the choices a feed row is worth showing before it is only noise. */
    private static final int LONGEST_CHOICES = 160;

    /**
     * @return The options run together, for a row that has no room to draw them. Where the
     *         results are out each one carries its share, since that is the whole of what a
     *         finished poll has to say and a row of bare names would throw it away.
     */
    private static String choices(JSONArray options, boolean counted, long total) {
        StringBuilder said = new StringBuilder(LONGEST_CHOICES);
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option == null) {
                continue;
            }
            String text = readable(option.optString("text", "")).replace('\n', ' ').trim();
            if (text.isEmpty()) {
                continue;
            }
            if (counted && total > 0L) {
                double share = (option.optLong("vote_count", 0L) * 100.0) / total;
                text += " " + (share > 0.0 && share < 0.5
                        ? "<1%"
                        : String.format(Locale.getDefault(), "%.0f%%", share));
            }
            if (said.length() > 0) {
                said.append(" · ");
            }
            if (said.length() + text.length() > LONGEST_CHOICES) {
                said.append('…');
                break;
            }
            said.append(text);
        }
        return said.toString();
    }

    /**
     * @return Reddit's text with its own escaping taken back off.
     *
     *         <p>Sync asks for none of its JSON raw — no request it makes carries
     *         {@code raw_json=1} — so Reddit escapes {@code <}, {@code >} and {@code &} in every
     *         string it sends. Handing that to an encoder escapes the ampersand a second time
     *         and the reader is shown {@code (&gt;80%)} where the option said {@code (>80%)}.
     *         An apostrophe hides this: Reddit sends it as itself, so it survives a single
     *         encoding and looks right while its neighbours do not.
     *
     *         <p>The ampersand goes last, or the text put back by the others is unescaped twice.
     */
    private static String readable(String said) {
        return numeric(said
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&amp;", "&"));
    }

    /** Anything written as a character's number, in either spelling. */
    private static final java.util.regex.Pattern A_NUMBER =
            java.util.regex.Pattern.compile("&#([xX][0-9a-fA-F]{1,6}|[0-9]{1,7});");

    /**
     * @return The same text with numeric character references put back.
     *
     *         <p><b>A mirror does not escape the way Reddit does, and a real poll is what said
     *         so.</b> Reddit writes an apostrophe as itself or as `&amp;#39;`, which the named
     *         list above covers; Nim's own XML escaping, which is what a Shitter writes with,
     *         uses the <i>hexadecimal</i> form — so the first real X poll read off the wire
     *         carried an option saying `Zebec&amp;#x27;s December teaser`, and that is what a
     *         reader would have been shown.
     *
     *         <p>Done last, so that a number standing for an ampersand cannot feed the named
     *         replacements above it, and tolerant of anything it does not recognise: a
     *         reference left as it was reads oddly, where a throw would take the poll away.
     */
    private static String numeric(String said) {
        if (said.indexOf("&#") < 0) {
            return said;
        }
        try {
            java.util.regex.Matcher found = A_NUMBER.matcher(said);
            StringBuffer out = new StringBuffer(said.length());
            while (found.find()) {
                String digits = found.group(1);
                boolean hex = digits.charAt(0) == 'x' || digits.charAt(0) == 'X';
                int which = Integer.parseInt(hex ? digits.substring(1) : digits, hex ? 16 : 10);
                found.appendReplacement(out, java.util.regex.Matcher.quoteReplacement(
                        which > 0 && which <= 0x10FFFF
                                ? new String(Character.toChars(which))
                                : found.group()));
            }
            found.appendTail(out);
            return out.toString();
        } catch (Exception ex) {
            Logger.printInfo(() -> "polls: could not read a character's number: " + ex);
            return said;
        }
    }

    @Nullable
    private static String render(JSONObject post, JSONObject poll) {
        JSONArray options = poll.optJSONArray("options");
        if (options == null || options.length() == 0 || options.length() > MOST_OPTIONS) {
            return null;
        }

        long closes = poll.optLong("voting_end_timestamp", 0L);
        boolean closed = closes > 0L && closes <= System.currentTimeMillis();
        // A mirrored poll says where it stands in words rather than by a moment, because that
        // is all its own service's page holds -- see `pollInto` on the X mirror. Building a
        // moment back out of `1 hour` would be a guess drawn as a fact.
        String says = poll.optString(SAYS, "");
        if (!says.isEmpty() || poll.has(IS_CLOSED)) {
            closed = poll.optBoolean(IS_CLOSED, closed);
        }
        String chose = poll.optString("user_selection", "");

        // Reddit keeps the counts back until the reader has voted or the poll has closed, and
        // says so by leaving them out rather than by sending nought.
        long total = 0L;
        boolean counted = true;
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option == null || !option.has("vote_count")) {
                counted = false;
                break;
            }
            total += option.optLong("vote_count", 0L);
        }
        long said = poll.optLong("total_vote_count", 0L);
        if (said > total) {
            total = said;
        }

        StringBuilder out = new StringBuilder(512);
        out.append("<p><strong>Poll</strong>");
        // Reddit gives the running total even where it keeps the breakdown back, so a poll still
        // open says how many have answered it even though it will not say what they answered.
        if (total > 0L) {
            out.append(" · ").append(total).append(total == 1 ? " vote" : " votes");
        }
        String standing = !says.isEmpty() ? says
                : closes > 0L ? (closed ? "closed " : "closes ") + when(closes)
                : "";
        if (!standing.isEmpty()) {
            // Set against the right-hand end of the same line, which a text view cannot be asked
            // for and so is drawn. See RichContent.
            out.append(RichContent.open("right", TextUtils.htmlEncode(standing)));
            out.append("&#8203;");
            out.append(RichContent.close());
        }

        // What the shortened copy says instead of the options, on a line of its own: the choices
        // run together, which reads as a poll where one option's words alone do not. A drawn
        // body never sees it, and it never carries a bar, so each form says the right thing in
        // its own place.
        String choices = choices(options, counted, total);
        if (!choices.isEmpty()) {
            out.append(RichContent.open("swap", TextUtils.htmlEncode(choices)));
            out.append("&#8203;");
            out.append(RichContent.close());
        }
        out.append("</p>");

        // Every option is drawn the same way whether or not Reddit has given the results out:
        // its words, and a bar under them. A poll still running simply has nothing filled in and
        // no figures against it, so the two read as the same thing in two states rather than as
        // two unrelated screens.
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option == null) {
                continue;
            }
            // Read back to the characters themselves before anything is done with them, and
            // shortened only afterwards, so that a cut can never fall in the middle of one.
            String text = readable(option.optString("text", ""));
            if (text.length() > LONGEST_OPTION) {
                text = text.substring(0, LONGEST_OPTION);
            }
            boolean chosen = !chose.isEmpty() && chose.equals(option.optString("id", ""));

            long got = option.optLong("vote_count", 0L);
            double share = counted && total > 0L ? (got * 100.0) / total : 0.0;

            String figure = "";
            if (counted) {
                // One vote in two hundred is not none, and saying 0% beside a 1 reads as a
                // contradiction rather than as rounding. Escaped, because the payload is written
                // into the HTML like everything else and a bare "<" opens a tag: it swallowed
                // the two options after it when it was not.
                figure = (got > 0L && share < 0.5
                        ? "&lt;1%"
                        : String.format(Locale.getDefault(), "%.0f%%", share)) + " · " + got;
            }

            // Each option is a paragraph of its own, so that the app's own paragraph spacing
            // keeps a name with its bar and holds the pairs apart.
            out.append("<p>");
            // Wrapped so the words are drawn as they stand and left out of the shortened copy
            // kept for a feed row, where one option's words sitting alone under the heading read
            // as something gone wrong rather than as a poll.
            out.append(RichContent.open("swap", ""));
            out.append(chosen ? "<strong>" : "")
                    .append(TextUtils.htmlEncode(text))
                    .append(chosen ? "</strong>" : "");
            out.append(RichContent.close());
            out.append("<br>");

            // Then a line of its own holding nothing but a zero-width space, over which the bar
            // and the figures are drawn. The marker is ordinary characters here and is covered
            // over once the body has been built — see RichContent.
            out.append(RichContent.open("bar", String.format(Locale.ROOT, "%.2f,%d,%s",
                    share, chosen ? 1 : 0, figure)));
            out.append("&#8203;");
            out.append(RichContent.close());
            out.append("</p>");
        }

        if (!counted) {
            out.append("<p><em>").append(where(poll))
                    .append(" gives the results out once you have voted.</em></p>");
        }

        // Reddit writes its own "View Poll" link into the body of a poll, and Sync already draws
        // it, so a second one of ours going to the same place is only clutter. One is added
        // solely where the body carries none.
        String where = linkTo(post, poll);
        if (!where.isEmpty() && !post.optString("selftext", "").contains(POLL_LINK)) {
            // Wrapped so that it is drawn under the post, where it is the way to answer the
            // poll, and left out of the shortened copy kept for a feed row -- which is what
            // `hideLinkFromPlain` already does to Reddit's own `View Poll`. Without it a card
            // read `Poll · 482 votes …` and then `Vote on this poll on X` underneath, where a
            // Reddit poll in the same shape says nothing of the kind.
            out.append("<p>").append(RichContent.open("swap", ""))
                    .append("<a href=\"").append(TextUtils.htmlEncode(where)).append("\">")
                    .append(closed ? "See this poll on " : "Vote on this poll on ")
                    .append(where(poll))
                    .append("</a>").append(RichContent.close()).append("</p>");
        }

        return out.toString();
    }

    /**
     * @return How far off a moment is, in words, to follow "closes" or "closed".
     *
     *         <p>Android answers a moment within the week relatively and capitalised — <i>In 3
     *         days</i> — which reads as a mistake in the middle of a sentence, and anything
     *         further off as a plain date, <i>Nov 11, 2025</i>, whose capital is its own. So only
     *         the one form is put back down, found by what it starts with rather than by
     *         lowercasing whatever arrives: doing that to every answer is what turned a poll that
     *         closed a year ago into one that closed <i>nov 11, 2025</i>.
     */
    private static String when(long moment) {
        String said = String.valueOf(DateUtils.getRelativeTimeSpanString(
                moment, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
        return said.startsWith("In ") ? "in " + said.substring(3) : said;
    }

    /**
     * @return Where to send a reader who wants to vote.
     *
     *         <p>This exact shape and no other. Sync's link router tests for
     *         {@code reddit.com/poll/} by name and hands anything matching it straight out of the
     *         app, which is the one escape it keeps for a post it cannot draw; everything else
     *         carrying {@code reddit.com} is opened as a post inside Sync instead. A link to the
     *         thread — by permalink, or through the {@code sh.reddit.com} host Reddit itself uses
     *         elsewhere — is therefore swallowed and reopens the post the reader is already
     *         looking at, which is measured and looks exactly like a tap that did nothing.
     */
    private static String linkTo(JSONObject post, JSONObject poll) {
        String id = post.optString("id", "");
        if (poll.has(ON)) {
            // A poll of another service's. Reddit's own poll address means nothing for one, and
            // handing `reddit.com/poll/<an id of ours>` to a browser would open nothing at all.
            String elsewhere = Mirrored.onTheService(id);
            if (elsewhere == null) {
                return "";
            }
            // **Marked as the one link meant to leave.** Without it this bundle's own rewriting
            // catches an address on X and opens it straight back as the mirrored post the
            // reader is already looking at -- a tap that, on a device, does nothing at all.
            return elsewhere + (elsewhere.indexOf('?') < 0 ? "?" : "&")
                    + app.morphe.extension.syncforreddit.mirror.MirrorAddress.LEAVES_THE_APP;
        }
        return POLL_LINK + id;
    }

    /** @return Whose poll this is, for the words beside the link and under the options. */
    private static String where(JSONObject poll) {
        String named = poll.optString(ON, "");
        return named.isEmpty() ? "Reddit" : named;
    }

    /** What a mirrored poll says about where it stands, in place of a closing moment. */
    private static final String SAYS = "sync_up_poll_says";

    private static final String IS_CLOSED = "sync_up_poll_closed";

    /** Which service a mirrored poll is really on. */
    private static final String ON = "sync_up_poll_on";
}
