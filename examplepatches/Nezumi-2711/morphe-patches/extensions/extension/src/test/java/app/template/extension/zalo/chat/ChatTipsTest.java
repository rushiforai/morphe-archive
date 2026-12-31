package app.template.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatTipsTest {
    @Test
    public void functionalTipsAreNotPromotions() {
        assertTrue(ChatTips.isPromotion("tip.csc.plus.hd"));
        assertTrue(ChatTips.isPromotion("tip.csc.sticker.promotion"));
        assertFalse(ChatTips.isPromotion("tip.csc.have.request.joingroup"));
        assertFalse(ChatTips.isPromotion("tip.csc.remind.download.file"));
        assertFalse(ChatTips.isPromotion(null));
    }
}
