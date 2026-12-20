/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-18.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.google.protobuf.CodedOutputStream;

import org.junit.Test;

import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.*;
import app.morphe.extension.youtube.patches.components.FeedComponentsFilter.HorizontalShelfHeader;

public class FeedComponentsFilterTest {
    @Test
    public void recognizesTheShelfHeadersCommunityEndpoint() throws IOException {
        InnertubeCommandHolder community = browse("FEcommunity_page");
        assertTrue(HorizontalShelfHeader.linksToCommunities(shelf(ShelfHeaderData.newBuilder().setOnTap(community),
                null)));
        assertTrue(HorizontalShelfHeader.linksToCommunities(shelf(ShelfHeaderData.newBuilder()
                .setButton(ShelfHeaderButton.newBuilder().setOnTap(community)), null)));
    }

    @Test
    public void leavesAnOrdinaryShelfWithCommunityLinksInItsCards() throws IOException {
        ShelfHeaderData.Builder header = ShelfHeaderData.newBuilder()
                .setButton(ShelfHeaderButton.newBuilder().setOnTap(browse("FEshorts")));
        assertFalse(HorizontalShelfHeader.linksToCommunities(shelf(header, browse("FEcommunity_page"))));
    }

    @Test
    public void recognizesAShelfOfCommunityPostsWithoutALinkedHeader() throws IOException {
        ShelfHeaderData.Builder header = ShelfHeaderData.newBuilder();
        assertTrue(HorizontalShelfHeader.holdsCommunityPosts(shelf(header, null, "post_base_wrapper_slim.eml-fe|1")));
        assertTrue(HorizontalShelfHeader.holdsCommunityPosts(shelf(header, null, "lockup.eml-fe FEpost_home")));
    }

    @Test
    public void leavesAShelfOfVideosAlone() throws IOException {
        ShelfHeaderData.Builder header = ShelfHeaderData.newBuilder()
                .setButton(ShelfHeaderButton.newBuilder().setOnTap(browse("FEshorts")));
        assertFalse(HorizontalShelfHeader.holdsCommunityPosts(shelf(header, null, "video_card.eml-fe|1")));
    }

    private static InnertubeCommandHolder browse(String browseId) {
        return InnertubeCommandHolder.newBuilder().setInnertubeCommand(InnertubeCommand.newBuilder()
                .setBrowseEndpoint(BrowseEndpoint.newBuilder().setBrowseId(browseId))).build();
    }

    private static byte[] shelf(ShelfHeaderData.Builder header, InnertubeCommandHolder cardLink) throws IOException {
        return shelf(header, cardLink, null);
    }

    private static byte[] shelf(ShelfHeaderData.Builder header, InnertubeCommandHolder cardLink, String cardTemplate)
            throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        HorizontalShelfData.newBuilder().setHeader(header).build().writeTo(bytes);
        CodedOutputStream output = CodedOutputStream.newInstance(bytes);
        if (cardLink != null) {
            output.writeMessage(2, cardLink);
        }
        if (cardTemplate != null) {
            output.writeString(3, cardTemplate);
        }
        output.flush();

        HorizontalShelfData data = HorizontalShelfData.parseFrom(bytes.toByteArray());
        ElementModel.Builder model = ElementModel.newBuilder().setHorizontalShelfModel(
                HorizontalShelfModel.newBuilder().setData(data));
        return Element.newBuilder().setType(ElementType.newBuilder().setComponentType(
                ComponentType.newBuilder().setModel(model))).build().toByteArray();
    }
}
