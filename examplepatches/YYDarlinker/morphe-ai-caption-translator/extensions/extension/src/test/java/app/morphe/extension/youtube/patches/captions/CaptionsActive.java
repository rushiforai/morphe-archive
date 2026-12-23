package app.morphe.extension.youtube.patches.captions;

public final class CaptionsActive {
    private static boolean enabled = true;
    private static boolean morphe = true;

    public static boolean captions() { return enabled; }
    public static boolean morpheStyle() { return morphe; }
}
