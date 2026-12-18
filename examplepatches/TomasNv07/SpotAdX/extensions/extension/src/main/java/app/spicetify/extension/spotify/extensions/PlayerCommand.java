package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The ContextPlayer commands the ports send, whose failure is told as the other extensions tell theirs.
 * Seeks and queue changes go only through here: when the player's state forbids one, nothing is sent.
 */
final class PlayerCommand {
    private PlayerCommand() {}

    /**
     * Sends {@code method} from the bridge thread and returns at once. Once Spotify takes it,
     * {@code done} runs there; otherwise extension {@code id}'s status and a Toast say
     * {@code failure} and why.
     */
    static void send(Context context, String id, String method, byte[] request, String failure, Runnable done) {
        Context app = context.getApplicationContext();
        call(method, request, answer(done, reason -> RandomSong.tell(app, id, failure + ": " + reason)));
    }

    /** A command's answer, on the bridge thread: {@code done} once Spotify takes it, else {@code failed} with why. */
    static PlayerBridge.Result answer(Runnable done, Consumer<String> failed) {
        return RandomSong.step(body -> {
            int error = Esperanto.parseResult(body);
            if (error == Esperanto.FORBIDDEN) throw new IOException("Spotify refused it");
            if (error != Esperanto.OK) throw new IOException("Spotify answered error " + error);
            done.run();
        }, (reason, e) -> {
            Log.w("Spicetify", "A player command failed: " + reason, e);
            failed.accept(reason);
        });
    }

    /** Why the player won't allow it, from the reasons in its state, or null when it does. */
    static String refused(Set<String> reasons, String what) {
        return reasons.isEmpty() ? null : "Spotify doesn't allow " + what + " now (" + TextUtils.join(", ", reasons) + ")";
    }

    /**
     * Moves the playback of {@code state} to {@code millis}. When the player forbids seeking, sends nothing and
     * returns why; else null, and {@code result} hears the answer.
     */
    static String seek(Esperanto.PlayerState state, long millis, PlayerBridge.Result result) {
        String why = refused(state.noSeeking, "seeking");
        if (why == null) call("SeekTo", Esperanto.seekTo(millis, state.playbackId), result);
        return why;
    }

    /** As {@link #seek}, for putting {@code uris} first in the queue. */
    static String playNext(Esperanto.PlayerState state, List<String> uris, PlayerBridge.Result result) {
        String why = refused(state.noPlayNext, "adding to the queue");
        if (why == null) call("PlayAsNextInQueue", Esperanto.playNext(uris), result);
        return why;
    }

    private static void call(String method, byte[] request, PlayerBridge.Result result) {
        PlayerBridge.post(() -> PlayerBridge.call(Esperanto.CONTEXT_PLAYER, method, request, result));
    }
}
