package app.southstar21.extension.instagram.community;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class InstagramCommunityTest {
    @Test
    public void stoppedFramesAreWhereItWasThrownThenOurs() {
        List<String> frames = Arrays.asList("android.graphics.Canvas.drawRect(Canvas.java:1)",
                "android.view.View.draw(View.java:2)", "...", "app.southstar21.extension.instagram.look.PostGlow.draw(PostGlow.java:3)",
                "...", "app.southstar21.extension.instagram.look.PostGlow.onDraw(PostGlow.java:4)");
        assertEquals(Arrays.asList("android.graphics.Canvas.drawRect(Canvas.java:1)",
                "app.southstar21.extension.instagram.look.PostGlow.draw(PostGlow.java:3)",
                "app.southstar21.extension.instagram.look.PostGlow.onDraw(PostGlow.java:4)"), InstagramCommunity.topFrames(frames));
    }
}
