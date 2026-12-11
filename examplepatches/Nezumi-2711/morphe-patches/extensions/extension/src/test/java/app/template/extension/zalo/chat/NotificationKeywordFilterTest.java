package app.template.extension.zalo.chat;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NotificationKeywordFilterTest {
    @Test
    public void callNotificationsAreNeverFiltered() {
        String[] callTypes = {"incoming_call", "incall", "miss_call_zalo", "miss_call_native",
            "miss_call_stranger_zalo", "miss_call_stranger_native"};
        for (String type : callTypes) {
            assertTrue(type, NotificationKeywordFilter.SYSTEM_SKIPPED_TYPES.contains(type));
        }
    }
}
