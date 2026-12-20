package dev.jason.gboardpatches.extension.writingtools;

public final class GboardAiWritingToolsOfficialPreferences {
    public static final int PROOFREAD_PREF_KEY = 0x7f1409b3,
            WRITING_TOOLS_PREF_KEY = 0x7f140abd, WRITING_TOOLS_CATEGORY_KEY = 0x7f140cb1;
    private static final Object LOCK = new Object();
    private static volatile Snapshot observedSnapshot = new Snapshot(null, null);

    private GboardAiWritingToolsOfficialPreferences() {}

    public static void notePreferenceValue(int keyResId, boolean v) {
        synchronized (LOCK) {
            Snapshot c = observedSnapshot;
            if (keyResId == PROOFREAD_PREF_KEY) observedSnapshot = new Snapshot(v, c.writingToolsEnabled);
            else if (keyResId == WRITING_TOOLS_PREF_KEY) observedSnapshot = new Snapshot(c.proofreadEnabled, v);
        }
    }

    public static Snapshot snapshot() { return observedSnapshot; }
    public static void clearForTest() { synchronized (LOCK) { observedSnapshot = new Snapshot(null, null); } }

    public static final class Snapshot {
        public final Boolean proofreadEnabled, writingToolsEnabled;
        public Snapshot(Boolean p, Boolean w) { this.proofreadEnabled = p; this.writingToolsEnabled = w; }
        public boolean shouldEnableProofread() { return !Boolean.FALSE.equals(proofreadEnabled); }
        public boolean shouldEnableWritingTools() { return !Boolean.FALSE.equals(writingToolsEnabled); }
        public boolean shouldEnableAnyFeature() { return shouldEnableProofread() || shouldEnableWritingTools(); }
    }
}
