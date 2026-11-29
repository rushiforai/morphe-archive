package io.github.sabopura.violatv.layout;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G1. When Twitch routes to a screen, and again when its main screen picks its form, it sends
 * a signed-out user to the Log In / Sign Up screen (for every screen but Family Center), so the app stops
 * there. The main screen's tabs have Twitch's own signed-out mode, which asks you to sign in for account
 * actions. While the switch is on, the routing goes on to the tabs signed out, for the screens that need
 * no account; the login screens, and the screens Twitch marks as needing an account, still go to login.
 */
public final class SignedOut {
    private static final int FEATURE = Features.INTERFACE_SIGNED_OUT;
    /** The screens that are the login itself: routing to them keeps going to the login screen. */
    static final Set<String> LOGIN_SCREENS = new HashSet<>(Arrays.asList("Login", "Signup", "PasswordReset", "Onboarding"));
    /** The screen being routed to (Twitch routes on the main thread, one at a time). */
    private static volatile Object destination;

    private SignedOut() {
    }

    /** Hook (SkipIf at the entry of the routing's record of its destination, which never skips): keeps the screen. */
    public static boolean routing(Object to) {
        try {
            if (on()) destination = to;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (ReplaceCalls of the routing's "signed in?"): yes when signed in, or when the screen opens signed out. */
    public static boolean asSignedIn(Object accounts) {
        boolean opens = false;
        try {
            Object to = destination;
            opens = on() && opensSignedOut(to) && !requiresLogin(to);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return opens || signedIn(accounts);
    }

    /**
     * Hook (ReplaceCalls of the main screen's "signed in?" where it picks its tabs or the login wall): yes when
     * signed in, or while on, so the tabs open signed out. Screens that need an account never reach it signed
     * out: the routing sends them to the login screen first.
     */
    public static boolean showTabs(Object accounts) {
        boolean tabs = false;
        try {
            tabs = on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return tabs || signedIn(accounts);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Whether [to] is a screen that is not the login itself. */
    static boolean opensSignedOut(Object to) {
        return to instanceof Enum && !LOGIN_SCREENS.contains(((Enum<?>) to).name());
    }

    /** A bridge: the patch fills this with the account manager's "signed in?". */
    static boolean signedIn(Object accounts) {
        return false;
    }

    /** A bridge: the patch fills this with the destination's getRequiresLogin(). */
    static boolean requiresLogin(Object destination) {
        return true;
    }
}
