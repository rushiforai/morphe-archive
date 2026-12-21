import java.util.List;
public class vcj {
    public final zd0 raw;
    public vcj(zd0 raw, zd0 translated, List<?> segments, List<?> comments) {
        if (translated != null || segments == null || !segments.isEmpty()
                || comments == null || !comments.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
