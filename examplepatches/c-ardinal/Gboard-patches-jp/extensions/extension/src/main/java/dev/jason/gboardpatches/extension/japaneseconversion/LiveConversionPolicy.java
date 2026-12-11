package dev.jason.gboardpatches.extension.japaneseconversion;

/** Which compositions live conversion converts. */
final class LiveConversionPolicy {
    /** A single kana is usually a particle; converting it tends to be wrong. */
    static final int MIN_READING_LENGTH = 2;

    private LiveConversionPolicy() {
    }

    /** True when {@code candidate} should replace the composing {@code reading} on screen. */
    static boolean shouldConvert(String reading, String candidate) {
        return ZenzPrompt.isReading(reading) && reading.length() >= MIN_READING_LENGTH
                && candidate != null && !candidate.isEmpty() && !candidate.equals(reading)
                && candidate.indexOf('\n') < 0;
    }
}
