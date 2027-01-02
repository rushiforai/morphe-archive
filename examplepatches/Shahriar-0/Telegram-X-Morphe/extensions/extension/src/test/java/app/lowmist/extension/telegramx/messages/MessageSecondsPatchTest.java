package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MessageSecondsPatchTest {

    @Test
    public void secondsAreAfterTheMinutes() {
        assertEquals("21:41:07", MessageSecondsPatch.addSeconds("21:41", 7));
        assertEquals("9:41:27 PM", MessageSecondsPatch.addSeconds("9:41 PM", 27));
        assertEquals("\u0645 9:41:00", MessageSecondsPatch.addSeconds("\u0645 9:41", 0));
    }

    @Test
    public void digitsAreTheOnesOfTheLanguage() {
        assertEquals("\u06f9:\u06f4\u06f1:\u06f5\u06f9", MessageSecondsPatch.addSeconds("\u06f9:\u06f4\u06f1", 59));
    }

    @Test
    public void textWithoutATimeIsNotChanged() {
        assertEquals("", MessageSecondsPatch.addSeconds("", 5));
    }
}
