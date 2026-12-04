/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.BadgeViewModel;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ComponentType;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ElementModel;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ElementType;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ListItemElement;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ListItemViewModel;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.SubtitleBadge;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ViewModelHolder;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.YoutubeModel;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class PremiumMenuPromotionPatchTest {
    private static final int PREMIUM_STYLE = 11;
    private static final int OTHER_STYLE = 4;
    /** A field of the element that the proto of the patch does not declare, such as its template and its title. */
    private static final int TEMPLATE_FIELD = 3;
    private static final int UNDECLARED_ITEM_FIELD = 997;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        Settings.HIDE_PREMIUM_MENU_PROMOTION.resetToDefault();
    }

    @Test
    public void premiumBadgeAndTrialLineAreRemovedFromTheDownloadItem() throws Exception {
        byte[] bytes = element("list_item.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);

        byte[] hidden = PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(bytes);

        ListItemViewModel listItem = listItemOf(hidden);
        assertFalse(listItem.hasSubtitleBadge());
        assertFalse(listItem.hasSubtitle());
        // The fields the patch does not know stay in the element, including its template.
        assertTrue(new String(hidden, StandardCharsets.ISO_8859_1).contains("list_item.eml-fe|47a3fbcb36e00cc0"));
        assertEquals(UNDECLARED_ITEM_FIELD, undeclaredItemFieldNumber(listItem));
    }

    @Test
    public void shorterTemplateNameOfTheNewerTestIsHandledToo() throws Exception {
        byte[] bytes = element("list_item.e-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);

        assertFalse(listItemOf(PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(bytes)).hasSubtitleBadge());
    }

    @Test
    public void otherBadgeStylesAndItemsWithoutBadgeAreKept() throws Exception {
        byte[] otherBadge = element("list_item.eml-fe|47a3fbcb36e00cc0", OTHER_STYLE, true);
        byte[] noBadge = element("list_item.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, false);

        assertSame(otherBadge, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(otherBadge));
        assertSame(noBadge, PremiumMenuPromotionPatch.removePremiumPromotion(noBadge));
    }

    @Test
    public void musicListItemsAndOuterElementsAreKept() throws Exception {
        byte[] musicListItem = element("music_list_item.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);
        byte[] otherElement = element("carousel.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);
        // The template is named too far from the start, as in an outer element that embeds a menu.
        byte[] embedded = element("x".repeat(80) + "list_item.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);

        assertSame(musicListItem, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(musicListItem));
        assertSame(otherElement, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(otherElement));
        assertSame(embedded, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(embedded));
    }

    @Test
    public void settingOffKeepsTheOffer() throws Exception {
        Settings.HIDE_PREMIUM_MENU_PROMOTION.save(false);
        byte[] bytes = element("list_item.eml-fe|47a3fbcb36e00cc0", PREMIUM_STYLE, true);

        assertSame(bytes, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(bytes));
    }

    @Test
    public void unreadableBytesAreReturnedUnchanged() throws IOException {
        // A root list item whose first field claims more bytes than the element has.
        byte[] truncated = concat(new byte[]{0x1a, 0x7f},
                "list_item.eml-fe|47a3fbcb36e00cc0".getBytes(StandardCharsets.US_ASCII));
        byte[] notAMessage = {0x12, 0x7f, 'l', 'i', 's', 't'};

        assertSame(truncated, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(truncated));
        assertSame(notAMessage, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(notAMessage));
        assertNull(PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(null));
        byte[] empty = new byte[0];
        assertSame(empty, PremiumMenuPromotionPatch.hideMenuItemPremiumPromo(empty));
    }

    /**
     * The bytes of a list item element: its template, and the Download item with a trial line and an optional badge of
     * the given style. The item carries a field the patch does not declare.
     */
    private static byte[] element(String template, int badgeStyle, boolean withBadge) throws IOException {
        ListItemViewModel.Builder listItem = ListItemViewModel.newBuilder()
                .setSubtitle(ByteString.copyFromUtf8("Try 1 month for $0"));
        if (withBadge) {
            listItem.setSubtitleBadge(SubtitleBadge.newBuilder()
                    .setBadgeViewModel(BadgeViewModel.newBuilder().setBadgeStyle(badgeStyle)));
        }
        byte[] withUndeclaredField = concat(listItem.build().toByteArray(), undeclaredItemField());
        listItem = ListItemViewModel.parseFrom(withUndeclaredField).toBuilder();

        ListItemElement element = ListItemElement.newBuilder().setType(ElementType.newBuilder()
                .setComponentType(ComponentType.newBuilder().setModel(ElementModel.newBuilder()
                        .setYoutubeModel(YoutubeModel.newBuilder().setViewModel(ViewModelHolder.newBuilder()
                                .setListItemViewModel(listItem)))))).build();

        // The template comes first, as the root list item names it near the start of its bytes.
        return concat(templateField(template), element.toByteArray());
    }

    private static byte[] templateField(String template) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        out.writeString(TEMPLATE_FIELD, template);
        out.flush();
        return bytes.toByteArray();
    }

    private static byte[] undeclaredItemField() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        out.writeString(UNDECLARED_ITEM_FIELD, "keep me");
        out.flush();
        return bytes.toByteArray();
    }

    private static byte[] concat(byte[] first, byte[] second) {
        byte[] bytes = new byte[first.length + second.length];
        System.arraycopy(first, 0, bytes, 0, first.length);
        System.arraycopy(second, 0, bytes, first.length, second.length);
        return bytes;
    }

    private static ListItemViewModel listItemOf(byte[] bytes) throws IOException {
        return ListItemElement.parseFrom(bytes).getType().getComponentType().getModel().getYoutubeModel()
                .getViewModel().getListItemViewModel();
    }

    /** The number of the one field of the item that the proto does not declare. */
    private static int undeclaredItemFieldNumber(ListItemViewModel listItem) throws IOException {
        var unknown = com.google.protobuf.CodedInputStream.newInstance(listItem.toByteArray());
        int tag;
        while ((tag = unknown.readTag()) != 0) {
            int field = tag >>> 3;
            if (field != 2 && field != 15) {
                return field;
            }
            unknown.skipField(tag);
        }
        return -1;
    }
}
