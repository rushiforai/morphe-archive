import androidx.compose.ui.Modifier;

/** Stand-in for Modifier.padding. */
public final class zjh {
    public static Object h(Modifier modifier, float x, float y) { return Modifier.of(modifier + " padding " + x + "x" + y); }
    public static Object g(Modifier modifier, float all) { return modifier; }
}
