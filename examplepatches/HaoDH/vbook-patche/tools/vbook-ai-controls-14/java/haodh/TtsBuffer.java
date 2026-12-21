package haodh;
/** Bound supported plugin lookahead; zero means the provider does not advertise prefetch. */
public final class TtsBuffer {
 public static int ahead(int requested) { return requested <= 0 ? 0 : Math.max(3, Math.min(6, requested)); }
}
