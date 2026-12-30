package kotlin.jvm.functions;

/** Kotlin's interface for the unit tests: the extension has no Kotlin library, the app brings it. */
public interface Function1<P1, R> {
    R invoke(P1 p1);
}
