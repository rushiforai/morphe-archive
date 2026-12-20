package dev.jason.gboardpatches.extension.roundedkeyboard;

public final class GboardRoundedKeyboardConfig {
    public static final boolean DEFAULT_ENABLED = false;
    public static final Mode DEFAULT_MODE = Mode.ALL;
    public static final int MIN_RADIUS_DP = 0, MAX_RADIUS_DP = 64, DEFAULT_RADIUS_DP = 32;

    public enum Mode {
        ALL("all"), TOP("top"), BOTTOM("bottom");
        private final String storedValue;
        Mode(String storedValue) { this.storedValue = storedValue; }
        public String storedValue() { return storedValue; }
        public static Mode fromStoredValue(String v) {
            if (v != null) for (Mode m : values()) if (m.storedValue.equalsIgnoreCase(v.trim())) return m;
            return null;
        }
    }

    private final boolean enabled; private final Mode mode; private final int topRadiusDp, bottomRadiusDp;

    public GboardRoundedKeyboardConfig(boolean enabled, Mode mode, int topRadiusDp, int bottomRadiusDp) {
        this.enabled = enabled; this.mode = mode == null ? DEFAULT_MODE : mode;
        this.topRadiusDp = sanitizeRadiusDp(topRadiusDp); this.bottomRadiusDp = sanitizeRadiusDp(bottomRadiusDp);
    }

    public static GboardRoundedKeyboardConfig defaults() { return new GboardRoundedKeyboardConfig(DEFAULT_ENABLED, DEFAULT_MODE, DEFAULT_RADIUS_DP, DEFAULT_RADIUS_DP); }
    public boolean isEnabled() { return enabled; }
    public Mode getMode() { return mode; }
    public int getTopRadiusDp() { return topRadiusDp; }
    public int getBottomRadiusDp() { return bottomRadiusDp; }
    public static int sanitizeRadiusDp(int v) { return Math.max(MIN_RADIUS_DP, Math.min(v, MAX_RADIUS_DP)); }
}
