package app.onlynazril.extension.tiktok;

import app.onlynazril.extension.tiktok.internal.Debug;
import app.onlynazril.extension.tiktok.internal.Reflect;
import app.onlynazril.extension.tiktok.settings.HandleSettings;

/**
 * Called at entry of User.getNickname(). Returns "@handle", or null to let the original method run
 * (no flip, no mutation of the model).
 * <p>
 * This class is the handle element and nothing else. The region and the post time are written by
 * the view bridges (`AuthorInfoBridge`, `CommentDateBridge`), which ask this class nothing; whether
 * the stamp may appear here is one question with one answer, `HandleSettings.handleOn(surface)`.
 * <p>
 * The surface is read from the class on the stack — exact, per-thread, and independent of which
 * obfuscated method calls the getter. Detection never consults a switch: a surface that is switched
 * off is still recognized and says so, so a quiet log means "the stamp is not rendered here" rather
 * than "turned off".
 */
public final class HandleDelegate {
    /** Enough frames to see the binder; short enough to keep the walk cheap. */
    private static final int MAX_FRAMES = 40;
    /**
     * Raised by hand while a surface outside the feed is being traced. The miss budget matters most:
     * the first second of a process spends all of a small one on background reads, so a UI miss, the
     * one line that names the class drawing a name where we do not look, was never reported.
     */
    private static final int MAX_MISS_REPORTS = 60;
    private static final int MAX_RENDER_REPORTS = 120;
    private static final int MAX_SKIP_REPORTS = 40;
    /** Deep enough to see past the helpers a render goes through and reach the cell. */
    private static final int MAX_RENDER_FRAMES = 16;
    private static final int MAX_MISS_FRAMES = 8;

    private static int reportedMisses;
    private static int reportedRenders;
    private static int reportedSkips;

    private HandleDelegate() {}

    public static String getDisplayName(Object user) {
        try {
            if (user == null) return null;

            // Learned before any switch is asked: this index is what lets a reply name find a handle,
            // and every render carrying a uid can fill it, whether or not that render is stamped.
            UserIndex.learnUser(Reflect.string(user, "getUid", "uid"), RegionSource.handleOf(user));

            String surface = surface();
            if (surface == null) return null;

            if (!HandleSettings.handleOn(surface)) {
                reportSkip(surface, HandleSettings.isEnabled() ? "surface off" : "handle off");
                return null;
            }

            // A reply line draws two names through this getter: the commenter, whose user payload
            // carries an uid, and the person being replied to, for which the app builds a stand-in
            // user. The stand-in has no uid and its uniqueId reads back as the nickname, so the
            // render says nothing about the account. The uid comes from the comment this thread is
            // binding (`replyToUserId`), and both the name and the parent comment are checks
            // against it.
            String uid = Reflect.string(user, "getUid", "uid");
            String raw = rawNickname(user);
            if (uid == null || uid.isEmpty()) {
                // The stand-in has no handle of its own, so it is resolved through the uid the
                // comment carries. No answer means no stamp: the name stays as TikTok drew it
                // instead of becoming an @ in front of a nickname.
                String reply = UserIndex.handleOfReply(raw);
                if (reply == null) {
                    reportSkip(
                            surface,
                            UserIndex.replyNameDisagrees(raw)
                                    ? "a reply name that disagrees with its uid"
                                    : "a reply with no handle seen for its uid");
                    return null;
                }
                String replyTarget = StampText.handle(reply);
                if (replyTarget.equals(raw)) return null;
                reportRender(surface, replyTarget, user);
                return replyTarget;
            }

            String unique = RegionSource.handleOf(user);
            if (unique == null) return null;

            String target = StampText.handle(unique);
            // Idempotent: if it already equals the raw field, let the original return.
            if (target.equals(raw)) return null;

            reportRender(surface, target, user);
            return target;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Where this render is happening, or null when it is not a surface we stamp. */
    private static String surface() {
        String marked = BindBridge.currentSurface();
        // The comment binder marks itself, so the list pays no stack walk per name. The stack check
        // stays for the paths outside a comment bind.
        if (Surfaces.COMMENTS.equals(marked)) return Surfaces.COMMENTS;
        // One walk answers both questions below: the capture is the cost, and it used to be paid
        // twice for a render that is neither a comment nor a feed one.
        StackTraceElement[] stack = stack();
        if (onStackAny(stack, Surfaces.COMMENT_CLASSES)) return Surfaces.COMMENTS;
        if (marked != null) return marked;
        // Kept from the feed path: a render can slip just outside the binder's window.
        if (mentionsFeed(stack)) return Surfaces.FEED;
        reportMiss();
        return null;
    }

    /** This thread's frames, cut to the depth the surface checks look at. */
    private static StackTraceElement[] stack() {
        StackTraceElement[] frames = Thread.currentThread().getStackTrace();
        return frames.length > MAX_FRAMES
                ? java.util.Arrays.copyOf(frames, MAX_FRAMES)
                : frames;
    }

    private static boolean onStackAny(StackTraceElement[] frames, String[] classNames) {
        for (StackTraceElement frame : frames) {
            String name = frame.getClassName();
            if (name == null) continue;
            for (String candidate : classNames) {
                if (name.startsWith(candidate)) return true;
            }
        }
        return false;
    }

    /**
     * Prints the first few frames of renders that matched no surface. Reported whether or not any
     * surface is switched on: which class draws a name is the one thing that cannot be worked out
     * from the dex, and a switch must not be what decides whether that is visible.
     */
    private static void reportMiss() {
        // Gated the same way as `reportRender`, and before `frames` walks the stack: with the
        // diagnostics off this line could never be written, so the walk was spent for nothing.
        if (reportedMisses >= MAX_MISS_REPORTS || !Debug.verbose()) return;
        reportedMisses++;
        Debug.print("surface miss: " + frames(MAX_MISS_FRAMES));
    }

    private static boolean mentionsFeed(StackTraceElement[] frames) {
        for (StackTraceElement frame : frames) {
            String name = frame.getClassName();
            if (name == null) continue;
            for (String hint : Surfaces.FEED_HINTS) {
                if (name.contains(hint)) return true;
            }
        }
        return false;
    }

    /** The nickname field, read directly: this getter is the method being hooked, so it cannot ask. */
    private static String rawNickname(Object user) {
        Object raw = user == null ? null : Reflect.readField(user, "nickname");
        return raw instanceof String ? (String) raw : null;
    }

    /**
     * Frames of a name that was stamped, capped, with method names and without this extension's own
     * frames or the VM's. The classes that render a name are obfuscated — and a render goes through
     * helpers, so the interesting frame is several down. This is what says which class drew it.
     */
    private static void reportRender(String surface, String target, Object user) {
        // Checked before anything is composed: this runs on every name drawn, and `gates`, `model`
        // and `frames` each cost a reflection read or a stack walk. The message is built only when
        // the line can actually be written.
        if (reportedRenders >= MAX_RENDER_REPORTS || !Debug.verbose()) return;
        reportedRenders++;
        Debug.print("name render on " + surface + ": '" + target + "'" + gates(surface)
                + model(user) + " via " + frames(MAX_RENDER_FRAMES));
    }

    /**
     * The payload behind a rendered name: uid, handle and the raw nickname field.
     * <p>
     * A reply line draws two names of two different people through this one getter, and the expected
     * stamp differs between them: the commenter becomes "@handle" while the person being replied to
     * is a reference to someone else and has to stay as TikTok drew it. Which render is which cannot
     * be read from the getter's argument alone, so the values are printed next to the cast, and the
     * nickname is read from the field because this getter is the method being hooked.
     */
    private static String model(Object user) {
        if (user == null) return " model=no user";
        Object nickname = Reflect.readField(user, "nickname");
        return " model=uid:" + Reflect.string(user, "getUid", "uid")
                + " uniqueId:" + RegionSource.handleOf(user)
                + " nickname:'" + (nickname instanceof String ? nickname : "") + "'";
    }

    /** A render that the switches stopped. Printed with the switch that stopped it. */
    private static void reportSkip(String surface, String why) {
        // Same gate as `reportRender`: `gates` reads four preferences, and with the diagnostics off
        // the line it feeds is dropped by `Debug.print` anyway.
        if (reportedSkips >= MAX_SKIP_REPORTS || !Debug.verbose()) return;
        reportedSkips++;
        Debug.print("name skip on " + surface + ": " + why + gates(surface));
    }

    /**
     * Every switch in the state it was read in, so one line says both what was drawn and why. The
     * elements are independent, so a claim about one of them can be checked from any other's line.
     */
    private static String gates(String surface) {
        return " (surface=" + onOff(HandleSettings.surfaceEnabled(surface))
                + " handle=" + onOff(HandleSettings.isEnabled())
                + " region=" + onOff(HandleSettings.isRegionEnabled())
                + " time=" + onOff(HandleSettings.isPostTimeEnabled()) + ")";
    }

    private static String onOff(boolean value) {
        return value ? "on" : "off";
    }

    /**
     * Up to [limit] frames of this thread that are worth reading: the extension's own frames and the
     * VM's say nothing about who is rendering, and they are what filled the first report.
     */
    private static String frames(int limit) {
        if (!Debug.verbose()) return "";
        StringBuilder chain = new StringBuilder();
        int taken = 0;
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String name = frame.getClassName();
            if (name.startsWith("app.onlynazril.extension")
                    || name.startsWith("dalvik.")
                    || name.startsWith("java.lang.Thread")) {
                continue;
            }
            if (taken++ > 0) chain.append(" <- ");
            chain.append(name).append('#').append(frame.getMethodName());
            if (taken >= limit) break;
        }
        return chain.toString();
    }
}
