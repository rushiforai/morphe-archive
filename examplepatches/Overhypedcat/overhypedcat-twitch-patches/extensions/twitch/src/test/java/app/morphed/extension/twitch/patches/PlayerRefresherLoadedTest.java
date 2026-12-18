package app.morphed.extension.twitch.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.amazonaws.ivs.player.Player;

import org.junit.Test;

import java.lang.reflect.Proxy;

/** Each player is known with what its own HTTP client loaded. */
public class PlayerRefresherLoadedTest {
    private static Player player() {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class}, (self, method, args) -> {
            if (method.getName().equals("hashCode")) return System.identityHashCode(self);
            if (method.getName().equals("equals")) return self == args[0];
            return null;
        });
    }

    @Test
    public void aPlayerHasWhatItsOwnClientLoaded() {
        LoadedStream preview = new LoadedStream(), opened = new LoadedStream();
        Player first = player(), second = player(), unknown = player();
        PlayerRefresher.clientCreated(preview);
        PlayerRefresher.register(first);
        PlayerRefresher.clientCreated(opened);
        PlayerRefresher.register(second);
        PlayerRefresher.register(unknown); // (no client made for it on this thread)

        assertNull("nothing loaded yet", PlayerRefresher.loadedUrl(first));
        preview.asked("a");
        opened.asked("b");
        assertEquals("a", PlayerRefresher.loadedUrl(first));
        assertEquals("b", PlayerRefresher.loadedUrl(second));
        assertNull(PlayerRefresher.loadedUrl(unknown));
        assertNull(PlayerRefresher.loadedUrl(null));
    }

    @Test
    public void aPreviewsListIsKeptUntilItsPlayerLoadsAnotherStream() {
        LoadedStream loaded = new LoadedStream();
        loaded.asked("a");
        loaded.previewCame("a", "list");
        assertEquals("list", loaded.preview().list);
        loaded.asked("b");
        assertNull(loaded.preview());
        loaded.previewCame("a", "late"); // (its answer came after the player went on)
        assertNull(loaded.preview());
    }
}
