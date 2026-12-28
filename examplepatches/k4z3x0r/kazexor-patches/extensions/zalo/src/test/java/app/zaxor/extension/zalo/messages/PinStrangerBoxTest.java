package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PinStrangerBoxTest {
    @Test
    public void movesOnlyTheBoxRowToTheTop() {
        List<Object> rows = new ArrayList<>(Arrays.asList("a", "b", 2, "c"));
        MessagesTab.moveToTop(rows, Integer.class.getName());
        assertEquals(Arrays.<Object>asList(2, "a", "b", "c"), rows);
        MessagesTab.moveToTop(rows, "missing");
        assertEquals(Arrays.<Object>asList(2, "a", "b", "c"), rows);
    }
}
