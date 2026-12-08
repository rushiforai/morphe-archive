package e.e.a;

import java.util.HashMap;
import java.util.Map;

public final class PlayerStateTest {
    public static final class Player {
        long time;
        boolean playing;
        public long getCurrentPosition() { return time; }
        public boolean isPlaying() { return playing; }
    }

    public static void main(String[] args) throws Exception {
        Player player = new Player();
        player.time = -100;
        if (PlaybackState.position(player) != -100 || PlaybackState.nonnegativePosition(player) != 0
                || PlaybackState.isPlaying(player)) {
            throw new AssertionError("Paused player or unavailable position changed");
        }
        player.time = 1050;
        player.playing = true;
        if (PlaybackState.position(player) != 1050 || PlaybackState.nonnegativePosition(player) != 1050
                || !PlaybackState.isPlaying(player)) {
            throw new AssertionError("Live player state was not read");
        }
        Map<String, String> types = new HashMap<>();
        types.put("player_rotation", "string");
        PlayerSettings.registerBackupTypes(types);
        if (!"boolean".equals(types.get(PlayerSettings.inertiaKey()))
                || !"boolean".equals(types.get("popup_double_tap_seek"))
                || !"string".equals(types.get("player_rotation")) || types.size() != 3) {
            throw new AssertionError("Backup types or existing keys changed");
        }
        System.out.println("PASS: local player state and settings backup types");
    }
}
