package d8;

import android.content.Context;

import java.util.Map;

/**
 * Sync's paints: which users the reader has painted, and in what colour.
 *
 * <p>Compile only, and named as the app names it. Only the members used are declared.
 */
public class z {
    /** The one instance, rebuilt from the settings whenever a paint changes. */
    public static z p() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Every painted user, by name, with the colour as a packed int. */
    public Map<String, Integer> n() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Opens the colour picker for a user, whether or not they are painted yet. */
    public void F(Context context, String username) {
        throw new UnsupportedOperationException("Stub");
    }

    /** Takes a user's paint away, for the given account. */
    public void B(String account, String username) {
        throw new UnsupportedOperationException("Stub");
    }
}
