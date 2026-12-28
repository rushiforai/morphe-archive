import androidx.compose.ui.Modifier;

/** Stand-in for Modifier.drawBehind (4.64.0 name). */
public final class wsg {
    public static Modifier b(Modifier modifier, vd5 callback) {
        return Modifier.of(modifier + " drawBehind");
    }
}
