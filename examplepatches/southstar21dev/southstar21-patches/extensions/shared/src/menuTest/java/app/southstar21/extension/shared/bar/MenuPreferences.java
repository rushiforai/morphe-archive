package app.southstar21.extension.shared.bar;

/** Puts the kit's test preferences in place for the menu's tests, which are in another package. */
public final class MenuPreferences {
    private MenuPreferences() {
    }

    public static void install() {
        TestPreferences.install();
    }

    /** An app without anything of its own, that doesn't offer the setting {@code left}. */
    public static BarApp appWithout(String left) {
        return new TestPreferences.TestApp('R', "Reddit") {
            @Override
            public boolean offers(String settingKey) {
                return !settingKey.equals(left);
            }
        };
    }
}
