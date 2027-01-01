package app.saveinstants.extension;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PostDetailsTest {
    @Test
    public void nameHasTheSenderAndThePostsOwnPk() {
        assertEquals("instant_some.user_3456789", PostDetails.of("3456789_1122", "some.user", null).fileStem());
    }

    @Test
    public void nothingAFileNameCannotHoldSurvives() {
        assertEquals("instant_ab_77", PostDetails.of("77", "a/b\\:*?\"<>|", null).fileStem());
    }

    @Test
    public void missingPartsAreLeftOut() {
        assertEquals("instant", PostDetails.of(null, null, null).fileStem());
    }
}