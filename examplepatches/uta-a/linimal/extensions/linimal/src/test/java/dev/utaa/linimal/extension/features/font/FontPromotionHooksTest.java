package dev.utaa.linimal.extension.features.font;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.utaa.linimal.extension.config.LinimalConfigHealth;
import dev.utaa.linimal.extension.i18n.LinimalText;

public final class FontPromotionHooksTest {
    @Test
    public void hidesPromotionOnlyWhenConfigIsHealthyAndSuppressionIsEnabled() {
        assertTrue(FontPromotionHooks.canHide(LinimalConfigHealth.OK, true));
        assertFalse(FontPromotionHooks.canHide(LinimalConfigHealth.OK, false));
        assertFalse(FontPromotionHooks.canHide(LinimalConfigHealth.ERROR, true));
        assertFalse(FontPromotionHooks.canHide(null, true));
    }

    @Test
    public void keepsOfficialPromotionBeforeInitialization() {
        assertFalse(FontPromotionHooks.shouldHidePromotion());
        assertTrue(FontPromotionHooks.allowCmsPopup(true));
        assertFalse(FontPromotionHooks.allowCmsPopup(false));
        assertFalse(FontPromotionHooks.replacePromotionDialog());
    }

    @Test
    public void onlyEnabledDialogReplacementPostsOneLocalizedNotice() {
        List<String> messages = new ArrayList<>();
        assertFalse(FontPromotionHooks.replacePromotionDialog(false, messages::add));
        assertTrue(messages.isEmpty());
        assertTrue(FontPromotionHooks.replacePromotionDialog(true, messages::add));
        assertEquals(Collections.singletonList(LinimalText.t("このフォントの利用には対象のプランへの加入が必要です。")),
                messages);
    }

    @Test
    public void rejectedOrFailedPostKeepsOfficialDialog() {
        assertFalse(FontPromotionHooks.replacePromotionDialog(true, message -> false));
        assertFalse(FontPromotionHooks.replacePromotionDialog(true, message -> {
            throw new IllegalStateException();
        }));
    }
}
