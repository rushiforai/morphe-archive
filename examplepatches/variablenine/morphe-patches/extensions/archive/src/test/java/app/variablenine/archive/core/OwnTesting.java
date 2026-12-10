package app.variablenine.archive.core;

import java.util.Arrays;
import java.util.List;

/** Lets tests in other packages say which accounts are signed in. */
public final class OwnTesting {

    private OwnTesting() {
    }

    /** These accounts are signed in, and no others. */
    public static void signedIn(final String... names) {
        Own.reset();
        Own.accounts = new Own.Accounts() {
            @Override
            public List<String> names() {
                return Arrays.asList(names);
            }
        };
    }

    /** The accounts cannot be read. */
    public static void unreadable() {
        Own.reset();
        Own.accounts = new Own.Accounts() {
            @Override
            public List<String> names() {
                throw new SecurityException("not for you");
            }
        };
    }

    /** As in the app: the accounts are read from Android. */
    public static void restore() {
        Own.reset();
    }
}
