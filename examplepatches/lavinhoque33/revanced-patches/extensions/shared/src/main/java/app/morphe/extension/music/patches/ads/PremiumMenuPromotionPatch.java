/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5207
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.ads;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ComponentType;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ElementModel;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ElementType;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ListItemElement;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ListItemViewModel;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ViewModelHolder;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.YoutubeModel;
import app.morphe.extension.shared.utils.Logger;

/**
 * Hides the Premium offer the server puts under the Download item of a menu: a Premium badge and a trial line such as
 * "Try 1 month for $0". The menu item is a Litho list item whose bytes the app reads from the proto helper, so the
 * badge and the line are removed from the bytes before the app builds the item.
 */
@SuppressWarnings("unused")
public final class PremiumMenuPromotionPatch {
    /** The style of the badge view model of the Premium badge. */
    private static final int BADGE_STYLE_PREMIUM = 11;
    /**
     * The template of a list item, which a root element names near the start of its bytes. The name is
     * "list_item.eml", or "list_item.e" in a newer A/B test, so the template is the start both have.
     */
    private static final byte[] LIST_ITEM_TEMPLATE = "list_item.e".getBytes(StandardCharsets.US_ASCII);
    private static final int LIST_ITEM_TEMPLATE_MAX_OFFSET = 64;

    private PremiumMenuPromotionPatch() {
    }

    /**
     * Injection point.
     * <p>
     * Called for the bytes of every message the app serializes through its proto helper.
     *
     * @return The bytes without the Premium badge and the trial line of a list item, or the same bytes.
     */
    @Nullable
    public static byte[] hideMenuItemPremiumPromo(@Nullable byte[] bytes) {
        if (bytes == null || bytes.length == 0 || !Settings.HIDE_PREMIUM_MENU_PROMOTION.get()) {
            return bytes;
        }

        try {
            return removePremiumPromotion(bytes);
        } catch (Exception ex) {
            Logger.printException(() -> "PremiumMenuPromotionPatch: could not read the list item", ex);
            return bytes;
        }
    }

    static byte[] removePremiumPromotion(byte[] bytes) throws Exception {
        if (!isRootListItem(bytes)) {
            return bytes;
        }

        ListItemElement element = ListItemElement.parseFrom(bytes);
        ElementType type = element.getType();
        ComponentType component = type.getComponentType();
        ElementModel model = component.getModel();
        YoutubeModel youtubeModel = model.getYoutubeModel();
        ViewModelHolder viewModel = youtubeModel.getViewModel();
        if (!viewModel.hasListItemViewModel()) {
            return bytes;
        }

        ListItemViewModel listItem = viewModel.getListItemViewModel();
        if (!listItem.hasSubtitleBadge()
                || listItem.getSubtitleBadge().getBadgeViewModel().getBadgeStyle() != BADGE_STYLE_PREMIUM) {
            return bytes;
        }

        Logger.printDebug(() -> "Hiding the Premium offer of a menu list item");
        return element.toBuilder().setType(type.toBuilder().setComponentType(
                component.toBuilder().setModel(model.toBuilder().setYoutubeModel(
                        youtubeModel.toBuilder().setViewModel(viewModel.toBuilder().setListItemViewModel(
                                listItem.toBuilder().clearSubtitle().clearSubtitleBadge()
                        )))))).build().toByteArray();
    }

    /**
     * A root list item names its template near the start of its bytes. Outer elements that embed a menu, and the
     * music list items, which end in the same name, are no root list items.
     */
    static boolean isRootListItem(byte[] bytes) {
        int last = Math.min(bytes.length - LIST_ITEM_TEMPLATE.length, LIST_ITEM_TEMPLATE_MAX_OFFSET - 1);
        for (int index = 0; index <= last; index++) {
            if (startsWithTemplate(bytes, index)) {
                return index > 0 && bytes[index - 1] != '_';
            }
        }

        return false;
    }

    private static boolean startsWithTemplate(byte[] bytes, int index) {
        for (int offset = 0; offset < LIST_ITEM_TEMPLATE.length; offset++) {
            if (bytes[index + offset] != LIST_ITEM_TEMPLATE[offset]) {
                return false;
            }
        }

        return true;
    }
}
