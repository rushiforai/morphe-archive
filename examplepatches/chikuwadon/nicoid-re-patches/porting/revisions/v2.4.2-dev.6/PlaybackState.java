package e.e.a;

/** Read the retained player through the same API across local handoffs. */
public final class PlaybackState {
    private PlaybackState() {}

    public static long position(Object player) throws ReflectiveOperationException {
        return ((Number) player.getClass().getMethod("getCurrentPosition").invoke(player)).longValue();
    }

    public static long nonnegativePosition(Object player) throws ReflectiveOperationException {
        return Math.max(0L, position(player));
    }

    public static boolean isPlaying(Object player) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(player.getClass().getMethod("isPlaying").invoke(player));
    }
}
