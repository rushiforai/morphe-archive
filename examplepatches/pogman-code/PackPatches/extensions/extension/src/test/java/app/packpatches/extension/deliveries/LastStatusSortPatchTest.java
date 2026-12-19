package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class LastStatusSortPatchTest {
    private static final String ESTIMATED_DATE = "COALESCE((SELECT MIN(NULLIF(deliverychild.estimateddate, ''))"
            + " FROM deliverychild WHERE deliverychild.delivery = delivery._id), NULLIF(delivery.estimateddate, ''))";

    @Test
    public void descendingPutsTheNearestEstimatedDateFirst() {
        assertEquals(expected("ASC"), LastStatusSortPatch.orderExpression(false));
    }

    @Test
    public void ascendingPutsTheFarthestEstimatedDateFirst() {
        assertEquals(expected("DESC"), LastStatusSortPatch.orderExpression(true));
    }

    private static String expected(String estimatedDirection) {
        return "CASE WHEN latestStatus.maxDate IS NOT NULL THEN 0 WHEN " + ESTIMATED_DATE + " IS NOT NULL THEN 1 ELSE 2 END ASC, "
                + "CASE WHEN latestStatus.maxDate IS NULL THEN " + ESTIMATED_DATE + " END " + estimatedDirection
                + ", latestStatus.maxDate";
    }

    @Test
    public void keepsTheAppOrderWhenTheFieldCannotBeBuilt() {
        // The app's field class is absent here, as it would be in another app version.
        Object original = new Object();
        assertSame(original, LastStatusSortPatch.orderField(original, true));
    }
}
