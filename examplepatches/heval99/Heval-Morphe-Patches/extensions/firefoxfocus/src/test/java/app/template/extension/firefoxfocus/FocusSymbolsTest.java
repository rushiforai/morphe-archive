package app.template.extension.firefoxfocus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Map;

public class FocusSymbolsTest {
    @Test
    public void parsesThePatchTable() {
        Map<String, String> map = FocusSymbols.parse("browserState=jg0;menu.row=m45$b;selectedTab.name=j");
        assertEquals(3, map.size());
        assertEquals("jg0", map.get("browserState"));
        assertEquals("m45$b", map.get("menu.row"));
        assertEquals("j", map.get("selectedTab.name"));
    }

    @Test
    public void unpatchedTableIsEmpty() {
        assertTrue(FocusSymbols.parse("").isEmpty());
        assertTrue(FocusSymbols.parse(null).isEmpty());
    }

    @Test
    public void unpatchedLookupFails() {
        // The stub table() returns "" in a JVM test: every symbol is missing, so the menu stays stock.
        assertThrows(IllegalStateException.class, () -> FocusSymbols.get("browserState"));
    }

    @Test
    public void malformedEntriesFail() {
        assertThrows(IllegalArgumentException.class, () -> FocusSymbols.parse("a"));
        assertThrows(IllegalArgumentException.class, () -> FocusSymbols.parse("=b"));
        assertThrows(IllegalArgumentException.class, () -> FocusSymbols.parse("a="));
        assertThrows(IllegalArgumentException.class, () -> FocusSymbols.parse("a=b=c"));
        assertThrows(IllegalArgumentException.class, () -> FocusSymbols.parse("a=b;a=c"));
    }
}
