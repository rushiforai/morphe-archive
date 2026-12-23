package app.morphe.extension.youtube.patches;

public final class MiniplayerPatch {
    public static final class Probe {
        public static boolean initialized;
        public static int reads;
        public static String activeType;
    }

    private enum Type { MODERN_1, MINIMAL }

    static {
        Probe.initialized = true;
    }

    public static Enum<?> getCurrentMiniplayerType() {
        Probe.reads++;
        return Probe.activeType == null ? null : Type.valueOf(Probe.activeType);
    }
}
