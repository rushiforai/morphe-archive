package app.noam.extension.bump;

/** Client-side premium unlock: spoofs the isEntitled field on ClubState so the app treats the account as Bump Club. */
public final class Premium {
    private Premium() {
    }

    static final String KEY = "premium_unlock";

    public static boolean isEnabled() {
        return Utils.getBoolean(KEY, false);
    }

    public static void setEnabled(boolean value) {
        Utils.setBoolean(KEY, value);
    }

    /**
     * Replaces Bump's ClubState.isEntitled() getter. When the switch is on this returns true,
     * otherwise it reads the real field so nothing else changes.
     */
    public static boolean isEntitled(Object clubState) {
        if (isEnabled()) return true;
        try {
            java.lang.reflect.Field f = clubState.getClass().getDeclaredField("a");
            f.setAccessible(true);
            return f.getBoolean(clubState);
        } catch (Exception e) {
            return false;
        }
    }
}
