import java.util.List;
public class jni {
    public final id0 raw;
    public jni(id0 raw, id0 translated, List<?> annotations, List<?> links) {
        if (translated != null || annotations != null || !links.isEmpty()) throw new AssertionError();
        this.raw = raw;
    }
}
