package app.morphe.extension.youtube.patches;

/** The public getters read by the add-on at runtime. */
public final class VideoInformation {
    public static String videoId = "";
    public static long position;
    public static float speed = 1f;

    public static LinkageError failure;

    public static String getVideoId() {
        if (failure != null) throw failure;
        return videoId;
    }
    public static Runnable onReadTime;
    public static long getVideoTime() {
        if (onReadTime != null) onReadTime.run();
        return position;
    }
    public static float getPlaybackSpeed() { return speed; }
}
