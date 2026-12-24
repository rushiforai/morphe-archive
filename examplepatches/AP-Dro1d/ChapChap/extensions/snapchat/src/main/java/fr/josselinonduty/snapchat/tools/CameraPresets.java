package fr.josselinonduty.snapchat.tools;

/** CC05 camera preset comparison: names, descriptions and a preview/cancel/commit state machine. */
public final class CameraPresets {
    private CameraPresets() {}

    public static final String[] NAMES = {"Original", "Warm", "Cool", "Mono", "Sepia", "Vivid", "Night"};
    public static final String[] DESCRIPTIONS = {
            "No colour shift",
            "Warmer highlights",
            "Cooler blue cast",
            "Black and white",
            "Vintage sepia tone",
            "Bold contrast and colour",
            "Dim, low-light style"
    };

    public static int clamp(int idx) {
        return Math.max(0, Math.min(NAMES.length - 1, idx));
    }

    public static String labelFor(int idx) {
        return NAMES[clamp(idx)];
    }

    public static String descriptionFor(int idx) {
        return DESCRIPTIONS[clamp(idx)];
    }

    /** Previewing a preset never touches the active filter until commit(); cancel() restores it. */
    public static final class CompareState {
        private final int original;
        private int preview;

        public CompareState(int current) {
            original = clamp(current);
            preview = original;
        }

        public int preview(int candidate) {
            preview = clamp(candidate);
            return preview;
        }

        public int cancel() {
            preview = original;
            return original;
        }

        public int commit() {
            return preview;
        }

        public int original() { return original; }
        public int previewIndex() { return preview; }
        public boolean changed() { return preview != original; }
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean tableOk = NAMES.length == DESCRIPTIONS.length && NAMES.length == 7
                    && "Original".equals(labelFor(0)) && "Warm".equals(labelFor(1))
                    && "Night".equals(labelFor(6)) && "No colour shift".equals(descriptionFor(0));
            sb.append((tableOk ? "PASS " : "FAIL ") + "preset_table_and_descriptions\n");
            if (tableOk) pass++; else fail++;

            CompareState st = new CompareState(1);
            int p = st.preview(3);
            boolean previewOk = p == 3 && st.previewIndex() == 3 && st.changed() && st.original() == 1 && st.commit() == 3;
            sb.append((previewOk ? "PASS " : "FAIL ") + "preset_preview_and_commit\n");
            if (previewOk) pass++; else fail++;

            CompareState c = new CompareState(2);
            c.preview(5);
            int restored = c.cancel();
            boolean cancelOk = restored == 2 && c.previewIndex() == 2 && !c.changed() && c.commit() == 2;
            sb.append((cancelOk ? "PASS " : "FAIL ") + "preset_cancel_restores_previous\n");
            if (cancelOk) pass++; else fail++;

            CompareState cl = new CompareState(-9);
            boolean clampOk = cl.original() == 0 && cl.preview(99) == 6 && cl.commit() == 6
                    && "Original".equals(labelFor(-1)) && "Night".equals(labelFor(100));
            sb.append((clampOk ? "PASS " : "FAIL ") + "preset_index_clamped\n");
            if (clampOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL camera_presets_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
