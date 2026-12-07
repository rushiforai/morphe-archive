package e.e.a;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class PlayerCastOrderTest {
    public static void main(String[] args) {
        check(Arrays.asList(PlayerActions281.append(new String[] {"speed", "quality", "ambient", "popup"}, "cast")),
                "speed", "quality", "cast", "ambient", "popup");
        check(Arrays.asList(PlayerActions281.append(new String[] {"再生速度", "アンビエントモード", "ミュート"}, "Cast")),
                "再生速度", "Cast", "アンビエントモード", "ミュート");
        List<String> legacy = new ArrayList<>(Arrays.asList("mute", "ambient", "quality"));
        PlayerActions281.placeNewCast(legacy);
        PlayerActions281.placeNewCast(legacy);
        check(legacy, "mute", "cast", "ambient", "quality");
        List<String> customized = new ArrayList<>(Arrays.asList("ambient", "quality", "cast"));
        PlayerActions281.placeNewCast(customized);
        check(customized, "ambient", "quality", "cast");
        System.out.println("PASS Cast default order, migrated preferences and explicit order");
    }

    private static void check(List<String> actual, String... expected) {
        if (!actual.equals(Arrays.asList(expected))) throw new AssertionError(actual);
    }
}
