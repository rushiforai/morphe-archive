package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.TimeZone;

public class SlashNameVariableTest {
    @Test public void fillsThePeerName() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("Chào Lan, Lan", ZaloSlashSnippets.expandVariables("Chào {name}, {ten}", 0L, utc, true, "Lan"));
        assertEquals("Chào {date}", ZaloSlashSnippets.expandVariables("Chào {name}", 0L, utc, true, "{date}"));
        assertEquals("Chào ", ZaloSlashSnippets.expandVariables("Chào {name}", 0L, utc, true, null));
    }
}
