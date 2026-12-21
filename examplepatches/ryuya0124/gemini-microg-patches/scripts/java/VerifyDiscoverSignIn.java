package app.geminipatch.extension;

import java.net.UnknownHostException;

/** Verify only the specific Discover refusal changes the sign-in prompt. */
public final class VerifyDiscoverSignIn {
    public static void main(String[] args) {
        Throwable rejected = new Exception("INVALID_ARGUMENT: Application credential header not valid. Details");
        check(true, rejected);
        check(true, new Exception(new Exception(rejected)));
        check(false, null);
        check(false, new Exception());
        check(false, new UnknownHostException("offline"));
        check(false, new Exception("INVALID_ARGUMENT: Different reason"));
        check(false, new Exception("UNAVAILABLE: Application credential header not valid."));
        check(false, new Exception("UNAUTHENTICATED"));
        System.out.println("Discover sign-in error classification verified");
    }

    private static void check(boolean expected, Throwable failure) {
        if (DiscoverSignIn.rejected(failure) != expected) throw new AssertionError(failure);
    }
}
