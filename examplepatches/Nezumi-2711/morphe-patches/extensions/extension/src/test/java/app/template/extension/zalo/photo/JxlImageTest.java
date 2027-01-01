package app.template.extension.zalo.photo;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class JxlImageTest {
    @Test
    public void shrinksWithoutGoingBelowTheWantedSize() {
        assertEquals(1, JxlImage.sample(4000, 3000, 0));
        assertEquals(1, JxlImage.sample(4000, 1500, 1080));
        assertEquals(2, JxlImage.sample(4000, 3000, 1080));
        assertEquals(16, JxlImage.sample(4000, 3000, 160));
    }
}
