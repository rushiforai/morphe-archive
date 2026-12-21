package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LocketConfigOverridesTest {

    @Test
    void roundTripsOverridesIncludingEqualsInValues() {
        Map<String, String> overrides = new LinkedHashMap<>();
        overrides.put("android_catch_up_enabled", "true");
        overrides.put("some_json_config", "{\"a\":1,\"b\":\"x=y\"}");
        overrides.put("empty_value", "");
        String stored = LocketSettings.serializeConfigOverrides(overrides);
        assertEquals(overrides, LocketSettings.parseConfigOverrides(stored));
    }

    @Test
    void emptyAndInvalidLinesParseToEmpty() {
        assertTrue(LocketSettings.parseConfigOverrides(null).isEmpty());
        assertTrue(LocketSettings.parseConfigOverrides("").isEmpty());
        assertTrue(LocketSettings.parseConfigOverrides("no-separator\n=nokey\nbad key!=v").isEmpty());
    }

    @Test
    void laterLinesWinOnDuplicateKeys() {
        Map<String, String> parsed = LocketSettings.parseConfigOverrides("a_key=1\na_key=2");
        assertEquals("2", parsed.get("a_key"));
        assertEquals(1, parsed.size());
    }

    @Test
    void stripsTrailingCarriageReturnFromCrlfInput() {
        Map<String, String> parsed = LocketSettings.parseConfigOverrides("alpha=one\r\nbeta=two\r\n");
        assertEquals("one", parsed.get("alpha"));
        assertEquals("two", parsed.get("beta"));
        assertEquals(2, parsed.size());
    }
}
