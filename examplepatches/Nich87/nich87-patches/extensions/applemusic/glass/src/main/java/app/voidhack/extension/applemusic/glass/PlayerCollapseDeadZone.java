package app.voidhack.extension.applemusic.glass;

import android.view.View;
import app.voidhack.extension.applemusic.shared.PlayerUiBridge;

public final class PlayerCollapseDeadZone {
    private PlayerCollapseDeadZone() {}
    public static boolean protects(View page, int x, int y) { return PlayerUiBridge.protects(page, null, x, y); }
    public static boolean protects(View page, View controls, int x, int y) { return PlayerUiBridge.protects(page, controls, x, y); }
}
