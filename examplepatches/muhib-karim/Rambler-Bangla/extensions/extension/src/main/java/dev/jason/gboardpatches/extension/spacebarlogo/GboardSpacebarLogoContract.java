package dev.jason.gboardpatches.extension.spacebarlogo;

public final class GboardSpacebarLogoContract {
    public static final String ICON_GOOGLE_G = "GOOGLE_G", ICON_HEART = "HEART", ICON_EMOJI = "EMOJI",
            ICON_GOOGLE_G_COLOR = "GOOGLE_G_COLOR", ICON_CUSTOM_IMAGE = "CUSTOM_IMAGE", DEFAULT_ICON = ICON_GOOGLE_G;
    public static final int MAX_IMAGE_WIDTH = 1024, MAX_IMAGE_HEIGHT = 256, MAX_IMAGE_BYTES = 128 * 1024,
            MAX_BASE64_LENGTH = ((MAX_IMAGE_BYTES + 2) / 3) * 4, DEFAULT_SIZE_PERCENT = 60,
            MIN_SIZE_PERCENT = 10, MAX_SIZE_PERCENT = 100, LEGACY_FULL_SIZE_DP = 40;
    private static final String[] KNOWN_ICONS = {ICON_GOOGLE_G_COLOR, ICON_CUSTOM_IMAGE, ICON_HEART, ICON_EMOJI};
    private GboardSpacebarLogoContract() {}

    public static String normalizeIcon(String icon) {
        String n = icon == null ? "" : icon.trim();
        for (String c : KNOWN_ICONS) if (c.equalsIgnoreCase(n)) return c;
        return ICON_GOOGLE_G;
    }
    public static String boundedImageValue(String value) { return value != null && value.length() <= MAX_BASE64_LENGTH ? value : ""; }
    public static boolean isValidSizePercent(int sizePercent) { return sizePercent >= MIN_SIZE_PERCENT && sizePercent <= MAX_SIZE_PERCENT; }
    public static int normalizeSizePercent(int sizePercent) { return Math.max(MIN_SIZE_PERCENT, Math.min(MAX_SIZE_PERCENT, sizePercent)); }
    public static int sizePercentFromLegacyDp(int sizeDp) { return normalizeSizePercent(Math.round(sizeDp * 100f / LEGACY_FULL_SIZE_DP)); }
}
