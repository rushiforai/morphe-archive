import java.util.List;

/** Exact verified static-caption factory signature; no claim of a rich social-card class. */
public final class jo9 {
    private jo9() {}

    public static ve2 Z(String idSuffix, String text, String emoji,
            List<String> colors, String textColor) {
        return new ve2("caption:" + idSuffix, text, colors, textColor);
    }
}
