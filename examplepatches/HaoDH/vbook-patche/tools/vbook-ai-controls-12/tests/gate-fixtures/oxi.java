import java.util.List;
public class oxi {
    public final td0 raw;
    public oxi(td0 raw, td0 translated, mia annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
