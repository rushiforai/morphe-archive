package miui.cloud.os;

public final class SystemProperties {
    private SystemProperties() {}

    /** Only feeds the user-agent (ro.product.marketname); the app skips it when empty. */
    public static String get(String key) {
        return "";
    }
}
