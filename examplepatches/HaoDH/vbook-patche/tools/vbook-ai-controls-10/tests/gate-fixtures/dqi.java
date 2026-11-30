import java.util.List;
public class dqi {
    public final hd0 raw;
    public dqi(hd0 raw, hd0 translated, List<?> annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
