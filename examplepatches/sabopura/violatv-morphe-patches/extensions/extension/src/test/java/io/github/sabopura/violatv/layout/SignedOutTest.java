package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Routing while signed out: on to the main screen for screens that need no account; the login screens stay. */
public class SignedOutTest {
    /** Twitch's screens, as its enum names them; [account] screens need an account. */
    enum Screen {
        Default(false), Browse(false), Game(false), Following(true), Inventory(true), Login(false), Signup(false),
        PasswordReset(false), Onboarding(false);

        final boolean account;

        Screen(boolean account) {
            this.account = account;
        }
    }

    @Before
    @After
    public void reset() {
        Switches.resetFlags();
        SignedOut.routing(null);
    }

    /** The screens of [screens] the routing treats as signed in, for someone [signedIn] or not. */
    private static String signedInFor(boolean signedIn, Screen... screens) {
        StringBuilder out = new StringBuilder();
        try (MockedStatic<SignedOut> signedOut = mockStatic(SignedOut.class, CALLS_REAL_METHODS)) {
            signedOut.when(() -> SignedOut.signedIn(any())).thenReturn(signedIn);
            signedOut.when(() -> SignedOut.requiresLogin(any())).thenAnswer(call -> ((Screen) call.getArgument(0)).account);
            for (Screen screen : screens) {
                assertFalse(SignedOut.routing(screen));
                if (SignedOut.asSignedIn(new Object())) out.append(screen.name()).append(' ');
            }
        }
        return out.toString().trim();
    }

    @Test
    public void signedOutOnlyScreensWithoutAnAccountOpen() {
        assertEquals("Default Browse Game", signedInFor(false, Screen.values()));
        assertEquals(String.join(" ", Arrays.stream(Screen.values()).map(Enum::name).toArray(String[]::new)),
                signedInFor(true, Screen.values()));
    }

    @Test
    public void offOrAfterAFailureEverySignedOutRouteGoesToLogin() {
        Switches.defaultsWithOff(Features.INTERFACE_SIGNED_OUT);
        assertEquals("", signedInFor(false, Screen.Default, Screen.Browse));
        Switches.truncateAt(Features.INTERFACE_SIGNED_OUT);
        assertEquals("", signedInFor(false, Screen.Default));
        assertTrue(Guard.failed(Features.INTERFACE_SIGNED_OUT));
    }

    /** What the main screen picks for someone [signedIn] or not: tabs or the login wall. */
    private static boolean tabs(boolean signedIn) {
        try (MockedStatic<SignedOut> signedOut = mockStatic(SignedOut.class, CALLS_REAL_METHODS)) {
            signedOut.when(() -> SignedOut.signedIn(any())).thenReturn(signedIn);
            return SignedOut.showTabs(new Object());
        }
    }

    @Test
    public void theMainScreenShowsItsTabsSignedOutWhileOn() {
        assertTrue(tabs(true));
        assertTrue(tabs(false));
        Switches.defaultsWithOff(Features.INTERFACE_SIGNED_OUT);
        assertFalse(tabs(false));
        assertTrue(tabs(true));
        Switches.truncateAt(Features.INTERFACE_SIGNED_OUT);
        assertFalse(tabs(false));
        assertTrue(Guard.failed(Features.INTERFACE_SIGNED_OUT));
    }

    @Test
    public void anUnknownScreenGoesToLogin() {
        assertFalse(SignedOut.opensSignedOut(null));
        assertFalse(SignedOut.opensSignedOut("Default"));
        assertTrue(SignedOut.opensSignedOut(Screen.Default));
    }
}
