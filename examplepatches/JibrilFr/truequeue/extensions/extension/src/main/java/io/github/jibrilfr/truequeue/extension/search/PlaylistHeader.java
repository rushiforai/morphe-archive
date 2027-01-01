package io.github.jibrilfr.truequeue.extension.search;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import io.github.jibrilfr.truequeue.extension.commands.Proto;
import io.github.jibrilfr.truequeue.extension.commands.Proto.Field;

/**
 * Adds a search button to the buttons at the top of a playlist.
 *
 * <p>The app draws the page from data of its server, which has a list of buttons. The button is added to this list, so the
 * app draws it as its own. If the data is not as expected, nothing changes.
 */
final class PlaylistHeader {

    /** Where the header is in the data. The numbers in between are the ones of the kind of element. */
    private static final int[] HEADER = {2, 153_515_154, 172_660_663, 1, 168_777_401, 5, 373_186_255, 14};
    private static final int BUTTONS = 7;
    /** The playlist that the download button downloads. */
    private static final int[] PLAYLIST_ID = {3, 9, 73_082_583, 1};

    private static final int BUTTON = 1;
    private static final int ICON = 1;
    private static final int COMMAND = 6;
    /** Every command of an element is inside this field. */
    private static final int COMMAND_CONTENT = 169_495_254;
    private static final int LABEL = 7;
    private static final int STYLE = 8;
    private static final int ROUND_STYLE = 2;

    private static final String SEARCH_ICON = "yt_outline_experimental_search_vd_theme_24";
    private static final String MENU_ICON = "_overflow_";
    private static final String SHARE_ICON = "_share_";
    private static final String COMMENTS_ICON = "_text_bubble_";
    private static final int SHARE_MENU_ICON = 48;
    private static final int COMMENTS_MENU_ICON = 243;
    /** What fits on a small phone. */
    private static final int MAXIMUM_BUTTONS = 5;

    /**
     * A header with a search button.
     *
     * @param moved The button that made room for it, or null if there was enough room.
     */
    record Changed(byte[] data, String playlistId, @Nullable MovedButton moved) {
    }

    private PlaylistHeader() {
    }

    /**
     * @param data  The data of the header.
     * @param label What the button is called for screen readers.
     * @return The new data, or null if the page is not a playlist that can be searched.
     */
    @Nullable
    static Changed addSearch(byte[] data, String label) {
        byte[] header = Proto.read(data, HEADER);
        List<Field> fields = header == null ? null : Proto.fields(header);
        if (fields == null) return null;

        String playlistId = null;
        List<Integer> buttons = new ArrayList<>();
        for (int index = 0; index < fields.size(); index++) {
            if (fields.get(index).number() != BUTTONS || fields.get(index).content() == null) continue;
            buttons.add(index);
            if (playlistId == null) playlistId = text(Proto.read(fields.get(index).content(), PLAYLIST_ID));
        }
        if (playlistId == null || !canSearch(playlistId, header)) return null;

        final int menu = buttons.get(buttons.size() - 1);
        if (!icon(fields.get(menu)).contains(MENU_ICON)) return null;
        MovedButton moved = null;
        Field search = Field.of(BUTTONS, Proto.message(BUTTON, button(playlistId, label)));
        if (buttons.size() < MAXIMUM_BUTTONS) {
            fields.add(menu, search);
        } else {
            final int previous = buttons.get(buttons.size() - 2);
            moved = moved(fields.get(previous));
            if (moved == null) return null;
            fields.set(previous, search);
        }

        byte[] changed = Proto.edit(data, content -> Proto.message(fields), HEADER);
        return changed == null ? null : new Changed(changed, playlistId, moved);
    }

    /** The search only exists for playlists. An album looks the same, but the app cannot search in it. */
    private static boolean canSearch(String playlistId, byte[] header) {
        return playlistId.startsWith("PL") || playlistId.equals("LM")
                || contains(header, SearchCommand.of(playlistId));
    }

    private static byte[] button(String playlistId, String label) {
        return Proto.join(
                Proto.message(ICON, SEARCH_ICON.getBytes(StandardCharsets.UTF_8)),
                Proto.message(COMMAND, Proto.message(COMMAND_CONTENT, SearchCommand.of(playlistId))),
                Proto.message(LABEL, label.getBytes(StandardCharsets.UTF_8)),
                Proto.number(STYLE, ROUND_STYLE));
    }

    /** @return The button to show in the menu instead, or null if it is one that must stay. */
    @Nullable
    private static MovedButton moved(Field field) {
        String icon = icon(field);
        final int menuIcon;
        if (icon.contains(SHARE_ICON)) {
            menuIcon = SHARE_MENU_ICON;
        } else if (icon.contains(COMMENTS_ICON)) {
            menuIcon = COMMENTS_MENU_ICON;
        } else {
            return null;
        }
        String label = text(Proto.read(field.content(), BUTTON, LABEL));
        byte[] command = Proto.read(field.content(), BUTTON, COMMAND, COMMAND_CONTENT);
        return label == null || command == null ? null : new MovedButton(label, menuIcon, command);
    }

    private static String icon(Field field) {
        String icon = text(Proto.read(field.content(), BUTTON, ICON));
        return icon == null ? "" : icon;
    }

    @Nullable
    private static String text(@Nullable byte[] text) {
        return text == null ? null : new String(text, StandardCharsets.UTF_8);
    }

    private static boolean contains(byte[] data, byte[] wanted) {
        for (int start = 0; start <= data.length - wanted.length; start++) {
            int same = 0;
            while (same < wanted.length && data[start + same] == wanted[same]) same++;
            if (same == wanted.length) return true;
        }
        return false;
    }
}
