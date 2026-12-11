package app.template.extension.zalo.export;

/**
 * Typed access to Zalo's message class for the export. The body is a placeholder: the Export chat history patch
 * replaces it with a call to the member it resolved from a fingerprint. A surviving placeholder returns null, and
 * the photo is exported as a placeholder.
 */
public final class ExportBridge {
    private ExportBridge() { }

    /** Local media path of a photo message ({@code vv3.S0(Boolean.TRUE)}); may not exist on disk. May throw. */
    public static String photoPath(Object message) {
        return null;
    }
}
