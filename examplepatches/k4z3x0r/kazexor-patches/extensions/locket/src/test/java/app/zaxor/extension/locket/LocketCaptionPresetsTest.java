// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketCaptionPresetsTest.java
// Java / JUnit 4 / Unit tests for Vietnamese Viral Caption Pack JSON & 24/7 Monthly Rewind schedule

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketCaptionPresetsTest {

    @Test
    public void overlayItemsJsonContainsStockExtraVnAndCustomSections() {
        String json = LocketCaptionPresets.buildOverlayItemsJson(
                true,
                true,
                "🚀|Bay cao|#000000|#333333;🧋|Trà đào"
        );
        assertTrue(json.startsWith("[{\"section\":\"General\""));
        assertTrue(json.endsWith("]"));
        assertTrue(json.contains("\"caption:standard\""));
        assertTrue(json.contains("\"caption:fit_check\""));
        assertTrue(json.contains("\"caption:vn_slay\""));
        assertTrue(json.contains("Slay quá trời"));
        assertTrue(json.contains("Cà phê chill"));
        assertTrue(json.contains("Trend VN"));
        assertTrue(json.contains("\"caption:custom_0\""));
        assertTrue(json.contains("Bay cao"));
        assertTrue(json.contains("\"caption:custom_1\""));
        assertTrue(json.contains("Trà đào"));
        // Verify JSON escaping safety
        String escaped = LocketCaptionPresets.buildOverlayItemsJson(false, true, "✨|Quote \"test\" \\ ok");
        assertTrue(escaped.contains("Quote \\\"test\\\" \\\\ ok"));
        assertFalse(escaped.contains("\"caption:fit_check\""));
    }

    @Test
    public void monthlyRewindScheduleCoversEveryDayWithoutPreviousMonthOverlap() {
        for (int day = 1; day <= 31; day++) {
            String json = LocketCaptionPresets.buildMonthlyRewindScheduleJson(day);
            assertTrue(json.contains("\"opens_hours_before_month_turn\":0"));
            assertTrue(json.contains("\"time_zone\":\"current\""));
            assertTrue(json.contains("\"event_id_template\":\"rewind_monthly_#month#_#year#\""));
            assertTrue(json.contains("\"playback_config\":{}"));

            int start = json.indexOf("\"closes_hours_after_month_turn\":") + 32;
            int end = json.indexOf(',', start);
            int closesHours = Integer.parseInt(json.substring(start, end));
            // Must exceed elapsed hours in current month ((day-1)*24 + 24)
            assertTrue("day=" + day + " closes=" + closesHours, closesHours >= day * 24);
            // Must be strictly less than shortest previous month (28 days = 672h) + elapsed hours
            assertTrue("day=" + day + " closes=" + closesHours, closesHours < (28 + day - 1) * 24 + 24);
        }
    }
}
