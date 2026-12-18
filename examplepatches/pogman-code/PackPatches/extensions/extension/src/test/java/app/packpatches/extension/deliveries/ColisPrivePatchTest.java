package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ColisPrivePatchTest {
    @Test
    public void removesTheAttributesOfTheHistoryCells() {
        String row = "<tr  class=\"bandeauText\"><td class=\"tdText\" headers=\"th-date\">18/11/2026</td>"
                + "<td class=\"tdText\" headers=\"th-statut\">Livré</td></tr>";
        assertEquals("<tr  class=\"bandeauText\"><td class=\"tdText\">18/11/2026</td>"
                + "<td class=\"tdText\">Livré</td></tr>", ColisPrivePatch.detailPage(row));
    }

    @Test
    public void keepsTheOtherMarkup() {
        String html = "<div class=\"tdText\">12 RUE</div><td class=\"tdText\">x</td><td class=\"other\" headers=\"a\">y</td>";
        assertEquals(html, ColisPrivePatch.detailPage(html));
    }

    @Test
    public void acceptsNull() {
        assertNull(ColisPrivePatch.detailPage(null));
    }
}
