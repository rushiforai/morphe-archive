package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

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
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        SignedOut.routing(null);
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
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
    public void offOrAfterAFailureEverySignedOutRouteGoesToLogin() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_SIGNED_OUT] = false;
        switches(values);
        assertEquals("", signedInFor(false, Screen.Default, Screen.Browse));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_SIGNED_OUT));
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
    public void theMainScreenShowsItsTabsSignedOutWhileOn() throws ReflectiveOperationException {
        assertTrue(tabs(true));
        assertTrue(tabs(false));
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_SIGNED_OUT] = false;
        switches(values);
        assertFalse(tabs(false));
        assertTrue(tabs(true));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_SIGNED_OUT));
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
