package app.morphe.extension.mapsautomotive.patches;

/**
 * The BYD battery card's badges: the level of each value and its colors by day and by night. No Android
 * types, so the thresholds can be checked off the car.
 * <p>
 * Levels: km per 1% of SOC 3.5 and up good, 3.0 to 3.4 warn, below bad (as shown, one decimal); outside 15 to 32 °C good,
 * 33 to 37 warn, 38 and up bad, below 15 cold; battery health 90% and up good, 80 to 89 warn, below bad; battery
 * temperature 15 to 37 °C good, 38 to 44 warn, 45 and up bad (this Dolphin's DC charging slows from 44 to 45 °C), below
 * 15 cold. A value still being learned, or a reading that is not fresh, is {@link #NONE} (gray); one not reported has no
 * badge.
 */
final class BydBadge {
    private BydBadge() {
    }

    static final int NONE = 0, GOOD = 1, WARN = 2, BAD = 3, COLD = 4;

    /** [km] as the badge shows it: one decimal, rounded. */
    static int kmPerPercent(double km) {
        if (Double.isNaN(km) || km <= 0) return NONE;
        double shown = Math.round(km * 10) / 10.0;
        return shown >= 3.5 ? GOOD : shown >= 3.0 ? WARN : BAD;
    }

    static int outside(int celsius) {
        return celsius < 15 ? COLD : celsius <= 32 ? GOOD : celsius <= 37 ? WARN : BAD;
    }

    static int health(int percent) {
        return percent >= 90 ? GOOD : percent >= 80 ? WARN : BAD;
    }

    static int batteryTemperature(int celsius) {
        return celsius < 15 ? COLD : celsius <= 37 ? GOOD : celsius <= 44 ? WARN : BAD;
    }

    // Per level (NONE, GOOD, WARN, BAD, COLD): the fill, drawn over the card; the label; the value. Day: the battery icon's
    // day green, orange and red and a blue at 14% for the tint, the text darkened from them; night: the battery icon's
    // night colors and a blue at 16%, the text lighter. Every label is at least 4.5:1 on its tint over the card, every
    // value at least 5:1 (BadgeCases).
    private static final int[] DAY_FILL = {0x245F6368, 0x24188038, 0x24E37400, 0x24D93025, 0x241A73E8};
    private static final int[] DAY_LABEL = {0xFF444746, 0xFF0D652D, 0xFF9A4A00, 0xFFB31412, 0xFF185ABC};
    private static final int[] DAY_VALUE = {0xFF1F1F1F, 0xFF0D652D, 0xFF8A4A00, 0xFFA50E0E, 0xFF174EA6};
    private static final int[] NIGHT_FILL = {0x29C4C7C5, 0x2981C995, 0x29FDD663, 0x29F28B82, 0x298AB4F8};
    private static final int[] NIGHT_LABEL = {0xFFC4C7C5, 0xFFA8DAB5, 0xFFFDE293, 0xFFF6AEA9, 0xFFAECBFA};
    private static final int[] NIGHT_VALUE = {0xFFE3E3E3, 0xFFCEEAD6, 0xFFFEEFC3, 0xFFFAD2CF, 0xFFD2E3FC};

    static int fill(int level, boolean night) {
        return (night ? NIGHT_FILL : DAY_FILL)[index(level)];
    }

    static int label(int level, boolean night) {
        return (night ? NIGHT_LABEL : DAY_LABEL)[index(level)];
    }

    static int value(int level, boolean night) {
        return (night ? NIGHT_VALUE : DAY_VALUE)[index(level)];
    }

    private static int index(int level) {
        return level >= NONE && level <= COLD ? level : NONE;
    }
}
