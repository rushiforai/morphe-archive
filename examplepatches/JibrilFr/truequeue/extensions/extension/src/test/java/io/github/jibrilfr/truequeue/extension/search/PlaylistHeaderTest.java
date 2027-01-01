package io.github.jibrilfr.truequeue.extension.search;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import io.github.jibrilfr.truequeue.extension.commands.Proto;
import io.github.jibrilfr.truequeue.extension.commands.Proto.Field;
import io.github.jibrilfr.truequeue.extension.search.PlaylistHeader.Changed;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class PlaylistHeaderTest {

    private static final int[] HEADER = {2, 153_515_154, 172_660_663, 1, 168_777_401, 5, 373_186_255, 14};
    private static final byte[] SHARE_COMMAND = Proto.message(90_650_344, text("share"));
    private static final byte[] COMMENTS_COMMAND = Proto.message(138_681_778, text("comments"));

    private static final byte[] SAVE = Proto.message(7, Proto.message(27, text("save")));
    private static final byte[] PLAY = button("yt_fill_experimental_play_vd_theme_24", "Play", text("play"));
    private static final byte[] SHARE = button("yt_outline_experimental_share_vd_theme_24", "Share", SHARE_COMMAND);
    private static final byte[] COMMENTS =
            button("yt_outline_experimental_text_bubble_vd_theme_24", "View comments", COMMENTS_COMMAND);
    private static final byte[] MENU =
            button("yt_outline_experimental_overflow_vertical_vd_theme_24", "Action menu", text("menu"));

    private static byte[] text(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] button(String icon, String label, byte[] command) {
        return Proto.message(7, Proto.message(1, Proto.join(Proto.message(1, text(icon)),
                Proto.message(6, Proto.message(169_495_254, command)), Proto.message(7, text(label)), Proto.number(8, 2))));
    }

    private static byte[] download(String playlistId) {
        return Proto.message(7, Proto.message(3, Proto.message(9,
                Proto.message(73_082_583, Proto.message(1, text(playlistId))))));
    }

    /** The data of a page, with other fields around the ones that are read. */
    private static byte[] page(byte[]... header) {
        byte[] data = Proto.join(Proto.message(1, text("Title")), Proto.join(header), Proto.number(8, 0));
        for (int index = HEADER.length - 1; index >= 0; index--) {
            data = Proto.join(Proto.number(500, index), Proto.message(HEADER[index], data), Proto.number(600, index));
        }
        return data;
    }

    private static List<String> icons(byte[] data) {
        List<String> icons = new ArrayList<>();
        for (Field field : Proto.fields(Proto.read(data, HEADER))) {
            if (field.number() != 7) continue;
            byte[] icon = Proto.read(field.content(), 1, 1);
            icons.add(icon == null ? "other" : new String(icon, StandardCharsets.UTF_8).split("_")[3]);
        }
        return icons;
    }

    @Test
    public void theSearchTakesThePlaceOfShare() {
        byte[] page = page(download("PLabc"), SAVE, PLAY, SHARE, MENU);
        Changed changed = PlaylistHeader.addSearch(page, "Find");

        assertEquals("PLabc", changed.playlistId());
        assertEquals(List.of("other", "other", "play", "search", "overflow"), icons(changed.data()));
        assertEquals("Share", changed.moved().label());
        assertEquals(48, changed.moved().icon());
        assertArrayEquals(SHARE_COMMAND, changed.moved().command());

        // Nothing else changes.
        byte[] search = button("yt_outline_experimental_search_vd_theme_24", "Find", SearchCommand.of("PLabc"));
        assertArrayEquals(page(download("PLabc"), SAVE, PLAY, search, MENU), changed.data());
    }

    @Test
    public void theSearchTakesThePlaceOfTheComments() {
        Changed changed = PlaylistHeader.addSearch(page(download("PLabc"), SAVE, PLAY, COMMENTS, MENU), "Find");
        assertEquals(List.of("other", "other", "play", "search", "overflow"), icons(changed.data()));
        assertEquals(243, changed.moved().icon());
        assertArrayEquals(COMMENTS_COMMAND, changed.moved().command());
    }

    @Test
    public void theSearchIsAddedWhenThereIsRoom() {
        Changed changed = PlaylistHeader.addSearch(page(download("LM"), PLAY, MENU), "Find");
        assertEquals(List.of("other", "play", "search", "overflow"), icons(changed.data()));
        assertNull(changed.moved());
    }

    @Test
    public void pagesWithoutSearchStayTheSame() {
        assertNull("album", PlaylistHeader.addSearch(page(download("OLAK5uy_abc"), SAVE, PLAY, COMMENTS, MENU), "Find"));
        assertNull("no id", PlaylistHeader.addSearch(page(SAVE, PLAY, SHARE, MENU), "Find"));
        assertNull("no menu", PlaylistHeader.addSearch(page(download("PLabc"), SAVE, PLAY, SHARE), "Find"));
        assertNull("another button", PlaylistHeader.addSearch(page(download("PLabc"), SAVE, PLAY, PLAY, MENU), "Find"));
        assertNull("another page", PlaylistHeader.addSearch(Proto.message(2, text("something else")), "Find"));
        assertNull("empty", PlaylistHeader.addSearch(new byte[0], "Find"));
    }

    @Test
    public void otherPlaylistsAreSearchedIfTheirMenuHasIt() {
        byte[] menu = button("yt_outline_experimental_overflow_vertical_vd_theme_24", "Action menu",
                Proto.message(5, SearchCommand.of("RDabc")));
        assertNotNull(PlaylistHeader.addSearch(page(download("RDabc"), SAVE, PLAY, SHARE, menu), "Find"));
        assertNull(PlaylistHeader.addSearch(page(download("RDabc"), SAVE, PLAY, SHARE, MENU), "Find"));
    }

    @Test
    public void damagedDataNeverFails() {
        byte[] page = page(download("PLabc"), SAVE, PLAY, SHARE, MENU);
        for (int length = 0; length < page.length; length++) {
            PlaylistHeader.addSearch(Arrays.copyOf(page, length), "Find");
        }
        Random random = new Random(1);
        for (int count = 0; count < 20_000; count++) {
            byte[] damaged = page.clone();
            damaged[random.nextInt(damaged.length)] = (byte) random.nextInt();
            PlaylistHeader.addSearch(damaged, "Find");
        }
    }
}
