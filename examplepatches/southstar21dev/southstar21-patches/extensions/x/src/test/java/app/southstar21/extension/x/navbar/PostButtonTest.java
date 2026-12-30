package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PostButtonTest {
    @Test
    public void theRoomEndsHalfwayBetweenTheBarAndTheButton() {
        assertEquals(100 + 60 + 12, PostButton.room(100, 120, 3));
    }

    @Test
    public void aButtonPastThePagesEndNeedsNoRoom() {
        assertEquals(0, PostButton.room(-1300, 120, 3));
    }
}
