import androidx.compose.ui.Modifier;

/** Stand-in for Modifier.onGloballyPositioned (4.64.0 name). */
public final class fjh {
    static vd5 moved;
    public static Modifier b(Modifier modifier, vd5 callback) {
        moved = callback;
        return Modifier.of(modifier + " positioned");
    }
}
