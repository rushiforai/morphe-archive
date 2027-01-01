package dev.cliplink.extension.core;

/** The JSON text is not valid for our strict flat-object rules. */
public final class JsonException extends Exception {
    private static final long serialVersionUID = 1L;

    public JsonException(String message) {
        super(message);
    }
}
