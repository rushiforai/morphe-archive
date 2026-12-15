package app.template.extension.truecaller;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

public class InboxCategoriesTest {
    @Test
    public void featureOnHidesOnlyWithRecents() {
        assertTrue(InboxCategories.decide(true, Collections.singletonList("recent")));
        assertFalse(InboxCategories.decide(true, Collections.emptyList()));
        assertFalse(InboxCategories.decide(true, null));
        assertFalse(InboxCategories.decide(true, "not a list"));
    }

    @Test
    public void featureOffKeepsTheTiles() {
        assertFalse(InboxCategories.decide(false, Collections.singletonList("recent")));
        assertFalse(InboxCategories.decide(false, Collections.emptyList()));
    }
}
