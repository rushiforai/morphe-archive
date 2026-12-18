package app.morphe.extension.miuicamera;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Replacement for {@code Stream.toList()} (Java 16 / newer Android), which does not exist
 * on Android 13 and below: the Xiaomi camera (targetSdk 36) calls it on startup paths and
 * dies with NoSuchMethodError on such phones. {@code collect(Collectors.toList())} is the
 * exact equivalent available since API 24.
 */
public final class StreamCompat {
    private StreamCompat() {
    }

    public static List<Object> toList(Stream<?> stream) {
        return stream.collect(Collectors.toList());
    }
}
