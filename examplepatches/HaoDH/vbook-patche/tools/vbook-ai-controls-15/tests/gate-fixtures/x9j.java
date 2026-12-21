import java.util.List;
public class x9j {
    public final ud0 raw;
    public x9j(ud0 raw, ud0 translated, List<?> annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
