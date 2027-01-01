package io.github.jibrilfr.truequeue.extension.search;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

import io.github.jibrilfr.truequeue.extension.commands.Proto;
import io.github.jibrilfr.truequeue.extension.commands.Proto.Field;

/** Puts the button that made room for the search in the menu of the playlist, where the search was. */
final class PlaylistMenu {

    private static final int ITEMS = 1;
    private static final int SIMPLE_ITEM = 66_441_108;
    private static final int TEXT = 1;
    private static final int TEXT_PARTS = 1;
    private static final int TEXT_PART = 1;
    private static final int ICON = 2;
    private static final int ICON_NUMBER = 1;
    private static final int COMMAND = 3;

    private PlaylistMenu() {
    }

    /**
     * @param menu  The data of any menu of the app.
     * @param moved Gives the button that made room for the search of a playlist, or null if none did.
     * @return The new data, or null if nothing changes.
     */
    @Nullable
    static byte[] replaceSearch(byte[] menu, Function<String, MovedButton> moved) {
        List<Field> fields = Proto.fields(menu);
        if (fields == null) return null;
        for (int index = 0; index < fields.size(); index++) {
            Field field = fields.get(index);
            if (field.number() != ITEMS || field.content() == null) continue;
            byte[] command = Proto.read(field.content(), SIMPLE_ITEM, COMMAND);
            String playlistId = command == null ? null : SearchCommand.playlistOf(command);
            if (playlistId == null) continue;

            MovedButton button = moved.apply(playlistId);
            if (button == null) return null;
            fields.set(index, Field.of(ITEMS, Proto.message(SIMPLE_ITEM, item(button))));
            return Proto.message(fields);
        }
        return null;
    }

    private static byte[] item(MovedButton button) {
        byte[] text = Proto.message(TEXT_PART, button.label().getBytes(StandardCharsets.UTF_8));
        return Proto.join(
                Proto.message(TEXT, Proto.message(TEXT_PARTS, text)),
                Proto.message(ICON, Proto.number(ICON_NUMBER, button.icon())),
                Proto.message(COMMAND, button.command()));
    }
}
