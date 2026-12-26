package app.noam.extension.bump;

import kotlin.jvm.functions.Function1;

/**
 * Bump reads some of the core's answers with a small decoder per stream. These wrap a decoder: it still reads the
 * answer, so the stream stays in step, and the app gets ours instead.
 */
public final class CoreAnswers {
    private CoreAnswers() {
    }

    /** "Force an update?": always no. */
    public static Function1<Object, Object> never(Function1<Object, Object> decoder) {
        return reader -> {
            decoder.invoke(reader);
            return Boolean.FALSE;
        };
    }

    /** The Bump Club banner to show: none. */
    public static Function1<Object, Object> none(Function1<Object, Object> decoder) {
        return reader -> {
            decoder.invoke(reader);
            return null;
        };
    }
}
