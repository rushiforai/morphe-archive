package app.morphe.extension.syncforreddit.http.x;

import androidx.annotation.Nullable;

/**
 * Turning what an instance said about a failure into something a reader can act on.
 *
 * <p>Shitter answers a post it cannot fetch with a page rather than with anything structured,
 * and the interesting part is the status: it has no account sessions, X refused it, the post is
 * gone. Those are all different things to do about it, and a status code on its own says none
 * of them.
 */
final class XReasons {
    private XReasons() {}


    /**
     * @param code What the instance answered with, or zero where it answered nothing.
     * @param page What it sent, which is a page.
     * @return What to tell the reader, in their own language rather than in HTTP's.
     */
    static String from(int code, @Nullable String page) {
        String said = page == null ? "" : page;

        // Shitter cannot read anything without an X account session, and the first thing a
        // reader hits after setting one up is this. It says so plainly on the page.
        if (said.contains("Instance has no auth tokens")
                || said.contains("no sessions available")
                || said.contains("sessions.jsonl")) {
            return "Your Shitter has no X account to read with.\n\nShitter is a Nitter fork, "
                    + "and since X removed guest access in 2024 an instance can only read "
                    + "posts while signed in to a real account. Its own documentation covers "
                    + "making session tokens — note that X has been known to ban accounts "
                    + "used this way.";
        }
        if (said.contains("User has been suspended")) {
            return "X has suspended that account, so the post cannot be read.";
        }
        if (said.contains("protected") && said.contains("account")) {
            return "That account is protected, so only people it has approved can read it.";
        }

        switch (code) {
            case 404:
                return "That post is not there any more, or it was never public.";
            case 429:
                return "X is rate-limiting your instance. It should answer again shortly.";
            case 0:
                return "Your Shitter could not be reached. Check the address under "
                        + "Settings → Link handling, and that the device can reach it on "
                        + "this network.";
            default:
                return "Your Shitter answered " + code + " for this post.";
        }
    }
}
