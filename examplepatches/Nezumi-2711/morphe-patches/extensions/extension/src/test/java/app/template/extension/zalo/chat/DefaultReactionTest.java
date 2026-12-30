package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class DefaultReactionTest {
    @Test
    public void heartComesFirstAndOnce() {
        assertEquals(Arrays.asList("/-heart", ":>", "/-strong"),
            DefaultReaction.choices(Arrays.asList(":>", "/-heart", "/-strong", ":>"), ""));
        assertEquals(Collections.singletonList("/-heart"), DefaultReaction.choices(Collections.emptyList(), ""));
    }

    @Test
    public void chosenEmojiStaysWhenNoLongerAFavorite() {
        assertEquals(Arrays.asList("/-heart", ":>", "/-strong"),
            DefaultReaction.choices(Arrays.asList("/-heart", ":>"), "/-strong"));
        assertEquals(Arrays.asList("/-heart", ":>"), DefaultReaction.choices(Arrays.asList("/-heart", ":>"), ":>"));
    }

    @Test
    public void groupIsSplitIntoRowsWithoutTheCodesZaloHides() {
        List<Object> rows = new ArrayList<>();
        DefaultReaction.addGroup(rows, "Zalo", Arrays.asList(":>", ":-|", "", null, ":o", "/-jj", "--b"), 2);
        DefaultReaction.addGroup(rows, "Empty", Arrays.asList(":+", ";8"), 2);
        assertEquals(Arrays.asList("Zalo", Arrays.asList(":>", ":o"), Collections.singletonList("--b")), rows);
    }
}
