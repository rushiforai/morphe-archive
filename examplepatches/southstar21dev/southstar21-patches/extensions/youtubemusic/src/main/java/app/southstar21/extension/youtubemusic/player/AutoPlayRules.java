package app.southstar21.extension.youtubemusic.player;

/** When music may start by itself. Everything here has to agree; if in doubt, it stays quiet. */
final class AutoPlayRules {
    /** What asks for music. */
    static final int BLUETOOTH = 0, WIRED = 1, APP_OPENED = 2;
    /** One start is enough for this long (ms): headphones may show up as more than one device. */
    static final long AGAIN_MS = 10_000;

    private AutoPlayRules() {
    }

    /**
     * @param output what music would play on now, one of {@link AudioOutput}'s
     * @param quiet  no call going on or ringing (the phone's audio mode is the normal one)
     * @param music  something plays already, in this app or another
     * @param since  how long ago this last started music (ms), below 0 if it never did
     */
    static boolean mayStart(int why, int output, boolean quiet, boolean music, long since) {
        if (!quiet || music) return false;
        if (since >= 0 && since < AGAIN_MS) return false;
        // Never on the speaker because of headphones that are gone again.
        if (why == BLUETOOTH) return output == AudioOutput.BLUETOOTH;
        if (why == WIRED) return output == AudioOutput.WIRED;
        return why == APP_OPENED;
    }
}
