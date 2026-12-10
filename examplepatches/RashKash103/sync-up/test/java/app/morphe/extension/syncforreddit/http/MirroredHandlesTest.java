package app.morphe.extension.syncforreddit.http;

import app.morphe.extension.syncforreddit.mirrored.MirroredHandles;

/**
 * Which service a mirrored account belongs to.
 *
 * <p><b>Why this is held offline.</b> A handle is a handle on either service, so with both
 * mirrors installed each claimed every `@name` and whichever interceptor came first answered —
 * tapping the author of an X post asked Kittygram for an account it has never had, and the
 * screen said there was nothing there. The symptom is identical to the feature simply not
 * working, and which mirror loses depends on the order the interceptors were registered in, so
 * it is exactly the kind of thing to hold still rather than to measure on a device.
 */
public final class MirroredHandlesTest {
    private static final String X = "sync_up_x";
    private static final String INSTAGRAM = "sync_up_instagram";

    private static int checks;

    public static void main(String[] args) {
        // Nobody has it until a post carrying it has been read.
        check(!MirroredHandles.isKnownTo(X, "jack"), "An unread handle was claimed");
        check(!MirroredHandles.isKnownTo(INSTAGRAM, "jack"), "An unread handle was claimed");

        MirroredHandles.note(X, "jack");
        check(MirroredHandles.isKnownTo(X, "jack"), "The service that read it did not claim it");
        check(!MirroredHandles.isKnownTo(INSTAGRAM, "jack"),
                "The other service claimed a handle it has never read");

        // The feed name carries the `@` and the request may carry several, and X is not case
        // sensitive about a handle while a reader's typing is.
        MirroredHandles.note(X, "@KomodoSSBM");
        for (String each : new String[]{"KomodoSSBM", "@KomodoSSBM", "komodossbm", "@@komodoSSBM",
                " @KomodoSSBM "}) {
            check(MirroredHandles.isKnownTo(X, each), "Lost the handle as `" + each + "`");
        }

        // One account can be on both, and the last read is the one that answers: a reader who
        // has just opened a post is asking about the service they opened it from.
        MirroredHandles.note(INSTAGRAM, "natgeo");
        check(MirroredHandles.isKnownTo(INSTAGRAM, "natgeo"), "Lost an Instagram handle");
        MirroredHandles.note(X, "natgeo");
        check(MirroredHandles.isKnownTo(X, "natgeo"), "A second service could not take it over");
        check(!MirroredHandles.isKnownTo(INSTAGRAM, "natgeo"),
                "Both services claimed one handle, which is the bug this exists for");

        // Nothing worth noting is noted, rather than throwing inside a thread being built.
        MirroredHandles.note(X, null);
        MirroredHandles.note(X, "@");
        MirroredHandles.note(null, "someone");
        check(!MirroredHandles.isKnownTo(X, null), "Null was claimed");
        check(!MirroredHandles.isKnownTo(X, "@"), "An empty handle was claimed");
        check(!MirroredHandles.isKnownTo(null, "jack"), "A handle with no service was claimed");

        // Bounded, and what a session reads is far inside the bound: a thread and a timeline
        // together are a few dozen accounts.
        for (int each = 0; each < 2000; each++) {
            MirroredHandles.note(X, "filler" + each);
        }
        check(MirroredHandles.isKnownTo(X, "filler1999"), "Lost the newest handle");
        check(!MirroredHandles.isKnownTo(X, "filler0"),
                "Kept every handle a session has ever seen");

        // **With one mirror set up there is nothing to be ambiguous about**, so a handle
        // nobody has read is still that service's — which is what lets an account typed into
        // the search panel be opened at all. That branch asks the settings, which a harness has
        // none of, so it answers "no mirror is set up" here: every claim then rests on what was
        // read, which is what the checks above hold.
        check(!MirroredHandles.mayBeClaimedBy(X, "nobody-has-read-this"),
                "A handle was claimed with no mirror set up and nothing read");
        MirroredHandles.note(X, "@read-just-now");
        check(MirroredHandles.mayBeClaimedBy(X, "read-just-now"),
                "A handle that was read stopped being claimed");

        System.out.println("Passed " + checks + " mirrored handle checks.");
    }

    private static void check(boolean held, String saying) {
        checks++;
        if (!held) {
            throw new AssertionError(saying);
        }
    }
}
