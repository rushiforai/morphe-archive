package app.template.extension.monefy;

/**
 * Tells leaving the app from going to another of its screens: the next screen is resumed before the old one is
 * stopped. Free of Android types so it runs in plain JVM tests.
 */
final class Foreground {
    private Object resumed;

    void resumed(Object screen) {
        resumed = screen;
    }

    void paused(Object screen) {
        if (resumed == screen) resumed = null;
    }

    /** True when the last screen is gone from view, and not only to be made again (a rotation). */
    boolean leftOnStop(boolean isChangingConfigurations) {
        return resumed == null && !isChangingConfigurations;
    }
}
