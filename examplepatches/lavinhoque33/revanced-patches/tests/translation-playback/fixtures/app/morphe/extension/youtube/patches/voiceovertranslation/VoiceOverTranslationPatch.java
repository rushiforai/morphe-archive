package app.morphe.extension.youtube.patches.voiceovertranslation;

public class VoiceOverTranslationPatch {
    public static boolean isTranslationRequested() { return YandexPauseMethods.isTranslationRequested(); }
    public static void toggleTranslation() { YandexPauseMethods.toggleTranslation(); }
    public static String channel, author, title;
    public static long length;
    public static boolean live;
    public static String pending = "";
    public static int starts, paused, suspended, attempts;
    public static boolean active, inflight;
    /** Route controller callbacks to the extracted production methods. */
    public static boolean useProductionMethods;

    public static void newVideoStarted(String a, String b, String id, String c, long d, boolean e) {
        if (useProductionMethods) {
            YandexPauseMethods.newVideoStarted(a, b, id, c, d, e);
            return;
        }
        channel = a;
        author = b;
        title = c;
        length = d;
        live = e;
        pending = id;
        TranslationPlaybackController.metadataLoaded(id);
    }

    public static boolean startAutomaticTranslation(String id) {
        if (useProductionMethods) return YandexPauseMethods.startAutomaticTranslation(id);
        attempts++;
        if (!pending.equals(id)) return false;
        if (!active && !inflight) {
            starts++;
            inflight = true;
            TranslationPlaybackController.select(TranslationPlaybackState.YANDEX, id);
        }
        return true;
    }

    public static void suspendTranslation() {
        suspended++;
        active = false;
        inflight = false;
        TranslationPlaybackController.failed(TranslationPlaybackState.YANDEX, pending);
    }

    public static void pauseAudio() {
        paused++;
    }

    static void onVideoIdChanged(String id) {
        if (useProductionMethods) YandexPauseMethods.onVideoIdChanged(id);
    }
}
