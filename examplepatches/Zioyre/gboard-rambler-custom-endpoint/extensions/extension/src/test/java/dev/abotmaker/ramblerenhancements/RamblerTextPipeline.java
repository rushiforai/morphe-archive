package dev.abotmaker.ramblerenhancements;

/**
 * Test double with the exact public ABI of Gboard Rambler Enhancements v1.3.8's
 * {@code RamblerTextPipeline.processCommitText(Object, String)} (strips the trailing period like
 * its "Strip trailing period" option). Exists only on the unit-test classpath.
 */
public final class RamblerTextPipeline {
    public static volatile Object lastPcn;
    public static volatile String lastRaw;

    private RamblerTextPipeline() {
    }

    public static String processCommitText(Object pcn, String rawText) {
        lastPcn = pcn;
        lastRaw = rawText;
        return rawText.endsWith(".") ? rawText.substring(0, rawText.length() - 1) : rawText;
    }
}
