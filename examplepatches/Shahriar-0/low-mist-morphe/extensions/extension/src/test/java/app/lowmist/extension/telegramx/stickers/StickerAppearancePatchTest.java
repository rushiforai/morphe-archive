package app.lowmist.extension.telegramx.stickers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;

public class StickerAppearancePatchTest {

    private final TdApi.Message message = new TdApi.Message();

    @Before
    public void setUp() {
        TestContext.install();
        Settings.HIDE_STICKER_TIME.save(true);
        message.content = new TdApi.MessageSticker();
    }

    @After
    public void tearDown() {
        Settings.STICKER_SIZE.resetToDefault();
        Settings.HIDE_STICKER_TIME.resetToDefault();
    }

    @Test
    public void sizeIsAPercentage() {
        assertEquals(190, StickerAppearancePatch.getSize(190));
        Settings.STICKER_SIZE.save(50);
        assertEquals(95, StickerAppearancePatch.getSize(190));
        Settings.STICKER_SIZE.save(-5);
        assertEquals(190, StickerAppearancePatch.getSize(190));
    }

    @Test
    public void onlyTheTimeOfStickersIsHidden() {
        assertTrue(StickerAppearancePatch.isTimeHidden(message));
        message.content = new TdApi.MessageText();
        assertFalse(StickerAppearancePatch.isTimeHidden(message));
    }

    @Test
    public void reactionsAreNotHidden() {
        message.interactionInfo = new TdApi.MessageInteractionInfo();
        assertTrue(StickerAppearancePatch.isTimeHidden(message));
        message.interactionInfo.reactions = new TdApi.MessageReactions();
        assertFalse(StickerAppearancePatch.isTimeHidden(message));
    }
}
