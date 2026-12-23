package app.tikkamasalla.stremio.introskip;

/**
 * SP-41h (log): names the gate that stopped IntroSkipBridge.prepareNext from preparing the next episode,
 * so the log can say which one. One line per gate change, never one per poll. Numbers and ids only.
 */
final class NextGate {
    static final String PREF_OFF = "pref-off";
    static final String NOT_DUE = "not-due";
    static final String GOVERNOR = "governor";
    static final String NO_NEXT_ID = "no-next-id";

    private String last;

    /** The log line when this gate differs from the last one noted, else null. */
    String note(String gate, String videoId, String pos) {
        if (gate == null || gate.equals(last)) return null;
        last = gate;
        return "next-gate " + gate + " vid=" + videoId + " pos=" + pos;
    }

    /** A new media session starts over. */
    void reset() {
        last = null;
    }
}
