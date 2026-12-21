import java.util.List;
public class kej {
    public final ee0 raw;
    public kej(ee0 raw, ee0 translated, csa annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
