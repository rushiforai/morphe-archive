import java.util.List;
public class a8j {
    public final ud0 raw;
    public a8j(ud0 raw, ud0 translated, List<?> annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
