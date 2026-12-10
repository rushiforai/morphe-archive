package t7;

/**
 * Sync's settings store, which is not the one an app has by default.
 *
 * <p>Sync keeps a separate set of settings for each account signed in, in a file named after
 * that account, and points its settings screens at it. Anything reading what those screens
 * wrote has to be pointed at the same place.
 *
 * <p>Compile only, and named as the app names it: the extension refers to this class by the
 * same descriptor, so the name is not ours to choose. Only the members used are declared.
 */
public class z {
    /** Whether settings are being kept per account rather than in the one default file. */
    public static boolean i() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The name of the file the settings of the account now signed in are kept in. */
    public static String a() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * The settings of one named account. The third argument is the name of whatever is asking,
     * which the app varies and which does not change which file is opened.
     */
    public static android.content.SharedPreferences h(android.content.Context context,
                                                      String account, String asking) {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * The settings whichever account is signed in, which is what every settings screen is
     * pointed at and what Sync's own backup writes out.
     *
     * @param asking The name of whatever is asking, which the app varies and which does not
     *               change which file is opened.
     */
    public static android.content.SharedPreferences g(String asking) {
        throw new UnsupportedOperationException("Stub");
    }
}
