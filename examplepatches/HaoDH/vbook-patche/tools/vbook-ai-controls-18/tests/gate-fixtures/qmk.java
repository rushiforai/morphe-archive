import java.util.List;
public class qmk {
    public final gf0 raw;
    public qmk(gf0 raw, gf0 translated, List<?> segments, List<?> comments) {
        if (translated != null || segments == null || !segments.isEmpty()
                || comments == null || !comments.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
