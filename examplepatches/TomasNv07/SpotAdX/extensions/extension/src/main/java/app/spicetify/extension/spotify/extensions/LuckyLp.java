package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * LuckyLP, after Akasiek's desktop extension, which opens a random saved album from a Home button.
 * Here its settings sheet plays one.
 */
final class LuckyLp extends Port {
    static final String ID = "lucky_lp";

    LuckyLp() {
        super(ID, "Akasiek/spicetify-lucky-lp/dist/LuckyLP.js", "LuckyLP",
                "Play a random album from your library, from LuckyLP's sheet in Spicetify settings.");
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        SpotifyStyle.actionRow(whileOn, "Play a random saved album", "Pick one of the albums saved in Your Library",
                view -> playOne(view.getContext()));
    }

    private static void playOne(Context context) {
        try {
            Context app = context.getApplicationContext();
            Library.fetch(app, new Library.Callback() {
                @Override
                public void loaded(List<Library.Item> items) {
                    try {
                        play(app, items);
                    } catch (Throwable e) {
                        failed(String.valueOf(e));
                    }
                }

                @Override
                public void failed(String reason) {
                    RandomSong.tell(app, ID, "Couldn't play an album: " + reason);
                }
            });
        } catch (Throwable e) {
            Log.w("Spicetify", "LuckyLP couldn't read the library", e);
            Extensions.status(ID, "Couldn't play an album: " + e);
        }
    }

    private static void play(Context app, List<Library.Item> items) {
        List<Library.Item> albums = new ArrayList<>();
        for (Library.Item item : items) if (item.album) albums.add(item);
        if (albums.isEmpty()) {
            RandomSong.tell(app, ID, "You have no saved albums");
            return;
        }
        Library.Item album = albums.get(ThreadLocalRandom.current().nextInt(albums.size()));
        String name = album.title == null ? "a saved album" : album.title;
        PlayerCommand.send(app, ID, "Play", Esperanto.playContext(album.uri, null), "Couldn't play " + name,
                () -> RandomSong.tell(app, ID, "Playing " + name));
    }
}
