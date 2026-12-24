package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Prefs;

/**
 * BC63 approved local icon-pack preview for ChapChap's own controls. Standard Snapchat glyphs are
 * untouched; preview changes stay in memory until Apply, and Cancel restores the previous pack.
 */
public final class IconPacks {
    private IconPacks() {}

    public static final String PACK_REGULAR = "regular";
    public static final String PACK_BOLD = "bold";
    public static final String PACK_LIGHT = "light";
    public static final String[] PACKS = {PACK_REGULAR, PACK_BOLD, PACK_LIGHT};
    public static final String[] LABELS = {"Regular", "Bold", "Light"};

    public static String normalize(String pack) {
        if (PACK_BOLD.equals(pack)) return PACK_BOLD;
        if (PACK_LIGHT.equals(pack)) return PACK_LIGHT;
        return PACK_REGULAR;
    }

    public static String activePack() {
        try {
            return normalize(Prefs.getString(Prefs.BC_ICON_PACK, PACK_REGULAR));
        } catch (Throwable ignored) {
            return PACK_REGULAR;
        }
    }

    public static float strokeMultiplier(String pack) {
        String p = normalize(pack);
        if (PACK_BOLD.equals(p)) return 1.35f;
        if (PACK_LIGHT.equals(p)) return 0.75f;
        return 1.0f;
    }

    public static float strokeMultiplier() {
        return strokeMultiplier(activePack());
    }

    public static String label(String pack) {
        String p = normalize(pack);
        if (PACK_BOLD.equals(p)) return "Bold";
        if (PACK_LIGHT.equals(p)) return "Light";
        return "Regular";
    }

    public static boolean applyPack(String pack) {
        String p = normalize(pack);
        Prefs.setString(Prefs.BC_ICON_PACK, p);
        return activePack().equals(p);
    }

    /** Preview state: choose() affects only this object; commit() persists; cancel() restores original. */
    public static final class Preview {
        private final String original;
        private String candidate;

        public Preview(String active) {
            original = normalize(active);
            candidate = original;
        }

        public String choose(String pack) {
            candidate = normalize(pack);
            return candidate;
        }

        public String cancel() {
            candidate = original;
            return original;
        }

        public String commit() {
            applyPack(candidate);
            return candidate;
        }

        public String original() { return original; }
        public String candidate() { return candidate; }
        public boolean changed() { return !original.equals(candidate); }
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String old = Prefs.getString(Prefs.BC_ICON_PACK, null);
        try {
            boolean multOk = Math.abs(strokeMultiplier(PACK_REGULAR) - 1.0f) < 0.001f
                    && Math.abs(strokeMultiplier(PACK_BOLD) - 1.35f) < 0.001f
                    && Math.abs(strokeMultiplier(PACK_LIGHT) - 0.75f) < 0.001f
                    && strokeMultiplier("unknown") == 1.0f
                    && "Regular".equals(label("weird")) && "Bold".equals(label(PACK_BOLD));
            sb.append((multOk ? "PASS " : "FAIL ") + "icon_pack_multipliers_and_fallback\n");
            if (multOk) pass++; else fail++;

            applyPack(PACK_REGULAR);
            Preview p = new Preview(activePack());
            String chosen = p.choose(PACK_BOLD);
            boolean previewOnly = PACK_BOLD.equals(chosen) && p.changed() && PACK_BOLD.equals(p.candidate())
                    && PACK_REGULAR.equals(activePack());
            String cancelled = p.cancel();
            boolean cancelOk = PACK_REGULAR.equals(cancelled) && !p.changed() && PACK_REGULAR.equals(activePack());
            sb.append((previewOnly && cancelOk ? "PASS " : "FAIL ") + "icon_pack_preview_cancel_keeps_active\n");
            if (previewOnly && cancelOk) pass++; else fail++;

            p.choose(PACK_LIGHT);
            String committed = p.commit();
            boolean applyOk = PACK_LIGHT.equals(committed) && PACK_LIGHT.equals(activePack()) && p.changed();
            sb.append((applyOk ? "PASS " : "FAIL ") + "icon_pack_apply_persists\n");
            if (applyOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL icon_pack_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                if (old == null) Prefs.remove(Prefs.BC_ICON_PACK);
                else Prefs.setString(Prefs.BC_ICON_PACK, old);
            } catch (Throwable ignored) {
            }
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
