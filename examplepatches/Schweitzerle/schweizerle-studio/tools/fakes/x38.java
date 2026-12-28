import androidx.compose.ui.Modifier;

/** Stand-in for Modifier.background. */
public final class x38 {
    public static long color;
    public static Modifier c(long argb, Object shape, Modifier modifier) {
        color = argb;
        return Modifier.of(modifier + " background " + shape);
    }
}
