package io.github.jibrilfr.truequeue.extension.search;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;

import io.github.jibrilfr.truequeue.extension.commands.Proto;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class PlaylistMenuTest {

    private static final MovedButton SHARE = new MovedButton("Share", 48, Proto.message(90_650_344, text("share")));

    private static byte[] text(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] item(String label, int icon, byte[] command) {
        return Proto.message(1, Proto.message(66_441_108, Proto.join(
                Proto.message(1, Proto.message(1, Proto.message(1, text(label)))),
                Proto.message(2, Proto.number(1, icon)),
                Proto.message(3, command))));
    }

    @Test
    public void theButtonTakesThePlaceOfTheSearch() {
        byte[] shuffle = item("Shuffle play", 5, Proto.message(48_687_757, text("play")));
        byte[] search = item("Find in playlist", 60, Proto.join(Proto.message(2, text("tracking")), SearchCommand.of("PLabc")));
        byte[] title = Proto.message(4, text("title"));

        assertArrayEquals(
                Proto.join(shuffle, item("Share", 48, SHARE.command()), shuffle, title),
                PlaylistMenu.replaceSearch(Proto.join(shuffle, search, shuffle, title), Map.of("PLabc", SHARE)::get));
    }

    @Test
    public void otherMenusStayTheSame() {
        byte[] search = item("Find in playlist", 60, SearchCommand.of("PLother"));
        assertNull("another playlist", PlaylistMenu.replaceSearch(search, Map.of("PLabc", SHARE)::get));
        assertNull(PlaylistMenu.replaceSearch(item("Start mix", 17, text("")), Map.of("PLabc", SHARE)::get));
        assertNull(PlaylistMenu.replaceSearch(new byte[0], Map.of("PLabc", SHARE)::get));
        assertNull("not a menu", PlaylistMenu.replaceSearch(new byte[]{-1, -1}, Map.of("PLabc", SHARE)::get));
    }
}
