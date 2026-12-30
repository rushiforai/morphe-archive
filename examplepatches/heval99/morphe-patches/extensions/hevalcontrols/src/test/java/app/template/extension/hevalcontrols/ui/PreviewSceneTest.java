package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class PreviewSceneTest {
    @Test
    public void appsShareTheDrawingOfTheSameOption() {
        assertEquals(PreviewScene.GLASS_BAR, PreviewScene.of("sofascore.glass_navigation_bar"));
        assertEquals(PreviewScene.GLASS_BAR, PreviewScene.of("truecaller.floating_navigation_bar"));
        assertEquals(PreviewScene.NO_ODDS, PreviewScene.of("flashscore.hide_betting"));
        assertEquals(PreviewScene.NO_ODDS, PreviewScene.of("fotmob.hide_betting_content"));
    }

    @Test
    public void keyboardSettingsShowAKeyboard() {
        assertEquals(PreviewScene.KEYBOARD_GLASS, PreviewScene.of("samsungkeyboard.frosted_glass"));
        assertEquals(PreviewScene.KEYBOARD_FEWER_BUTTONS, PreviewScene.of("samsungkeyboard.hide_translate"));
        for (PreviewScene scene : PreviewScene.values()) assertEquals(scene.name().startsWith("KEYBOARD_"), scene.isKeyboard());
    }

    @Test
    public void otherSettingsHaveNoDrawing() {
        // This row's page has a live preview of its own.
        assertNull(PreviewScene.of("fotmob.floating_navigation_bar_page"));
        assertNull(PreviewScene.of("sofascore.keep_screen_on"));
        assertNull(PreviewScene.of("no_app"));
        assertNull(PreviewScene.of(null));
    }
}
