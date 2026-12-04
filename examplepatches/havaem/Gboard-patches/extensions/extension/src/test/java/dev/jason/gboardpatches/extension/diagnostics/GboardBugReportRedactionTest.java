package dev.jason.gboardpatches.extension.diagnostics;

import org.junit.Assert;
import org.junit.Test;

import java.util.Set;

public final class GboardBugReportRedactionTest {
    @Test
    public void onlySwitchesAndNumbersAreWrittenAsIs() {
        Assert.assertEquals("true", GboardBugReportSettingsFeature.redacted(true));
        Assert.assertEquals("42", GboardBugReportSettingsFeature.redacted(42));
        Assert.assertEquals("<text, 12 chars>",
                GboardBugReportSettingsFeature.redacted(";addr\tHanoi!"));
        Assert.assertEquals("<set, 2 items>",
                GboardBugReportSettingsFeature.redacted(Set.of("a", "b")));
        Assert.assertEquals("null", GboardBugReportSettingsFeature.redacted(null));
    }
}
