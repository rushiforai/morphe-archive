package app.template.extension.zalo.chat;

/** Zalo's own members used by {@link ExpiredMedia}; the bodies are replaced at patch time. No try blocks here. */
final class ExpiredMediaBridge {
    private ExpiredMediaBridge() { }

    /** Zalo's age test of a message ({@code a84.k}). */
    static boolean expiredByAge(Object message) {
        return false;
    }

    /** Zalo's age test of a request object ({@code a84.l}). */
    static boolean expiredByAgeRequest(Object request) {
        return false;
    }

    /** Zalo's own large file rule of My Documents ({@code l530.e}). */
    static boolean bigFileExpired(Object message) {
        return false;
    }

    /** Saved as expired ({@code h04.B4}). */
    static boolean isMarked(Object message) {
        return false;
    }

    /** Saved as expired and not kept by zCloud ({@code h04.C4}). */
    static boolean isMarkedOutsideCloud(Object message) {
        return false;
    }

    static Object messageId(Object message) {
        return null;
    }

    static boolean isFile(Object message) {
        return false;
    }

    static boolean isVideo(Object message) {
        return false;
    }

    /** Sets and saves the download status. */
    static void setStatus(Object message, int status) {
    }

    /** Zalo's own download of a tapped file. */
    static void downloadFile(Object message) {
    }

    /** Zalo's own "download again" of a photo, video, voice message or GIF in a chat. */
    static void downloadAgain(Object chatView, Object message) {
    }

    static Object rowMessage(Object row) {
        return null;
    }

    /** Whether Zalo answers a tap on an expired voice message ({@code y1i.s0}: zCloud is on). */
    static boolean answersVoiceTap() {
        return false;
    }
}
