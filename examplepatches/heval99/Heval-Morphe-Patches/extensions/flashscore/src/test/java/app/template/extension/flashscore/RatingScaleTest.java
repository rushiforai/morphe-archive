package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;

public class RatingScaleTest {

    @Test
    public void stockColoursAreReplacedInBothForms() {
        assertEquals("0028E6", RatingScale.colour("0B7929"));
        assertEquals("#6A3489", RatingScale.colour("#0033ff"));
        assertEquals("555E61", RatingScale.colour("555E61"));
        assertNull(RatingScale.colour(null));
    }

    @Test
    public void scaleKeepsKeysAndOrder() {
        Map<Object, Object> stock = new LinkedHashMap<>();
        stock.put(8.0, "0B7929");
        stock.put(6.0, "EC6B07");
        stock.put(0.0, "123456");
        Map<Object, Object> out = RatingScale.scale(stock);
        assertEquals(java.util.Arrays.asList(8.0, 6.0, 0.0), new java.util.ArrayList<>(out.keySet()));
        assertEquals(java.util.Arrays.asList("0028E6", "895733", "123456"), new java.util.ArrayList<>(out.values()));
        assertNull(RatingScale.scale(null));
    }
}
