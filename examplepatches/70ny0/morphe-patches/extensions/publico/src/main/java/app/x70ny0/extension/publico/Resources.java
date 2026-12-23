package app.x70ny0.extension.publico;

/**
 * Carries the injected scripts and the local subscriber configuration. Each method's body is
 * replaced by the Local subscriber patch with the matching file from the patch resources, so the
 * app needs no added asset files.
 */
@SuppressWarnings("unused")
public final class Resources {
    private Resources() {}

    public static String config() {
        return "";
    }

    public static String modJs() {
        return "";
    }

    public static String earlyJs() {
        return "";
    }
}
