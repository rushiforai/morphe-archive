package app.streamiocast.extension;

/**
 * Stands for kotlin.jvm.functions.Function0, which R8 renamed in Stremio. The patch replaces it in
 * {@link CastClick}'s interfaces with the app's type; the method name {@code invoke} is the same.
 */
public interface Function0Placeholder {
    Object invoke();
}
