package dev.jason.gboardpatches.extension.manualincognito;

final class GboardManualIncognitoSessionPolicy {
    final boolean manualApplied, allowClipboardApplied, allowVoiceApplied, stockRequestedAtStart;
    final long generation;
    GboardManualIncognitoSessionPolicy(boolean m, boolean c, boolean v, boolean s, long g) {
        this.manualApplied = m; this.allowClipboardApplied = c; this.allowVoiceApplied = v; this.stockRequestedAtStart = s; this.generation = g;
    }
    static GboardManualIncognitoSessionPolicy defaults() { return new GboardManualIncognitoSessionPolicy(false, false, false, false, 0L); }
}
