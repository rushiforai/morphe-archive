package androidx.preference;

/**
 * A group of settings rows, which is what a `PreferenceCategory` is.
 *
 * <p>Compile only, and named as the library names it. Only what is used is declared: whether the
 * group is drawn is inherited from {@link Preference}, and a group being hidden is what hides
 * everything inside it.
 */
public class PreferenceGroup extends Preference {
    public PreferenceGroup(android.content.Context context, android.util.AttributeSet attributes) {
        super(context, attributes);
    }

    /** getPreferenceCount: how many rows are directly inside, hidden ones included. */
    public int U0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** getPreference: the row at that place, hidden ones counted. */
    public Preference T0(int index) {
        throw new UnsupportedOperationException("Stub");
    }
}
