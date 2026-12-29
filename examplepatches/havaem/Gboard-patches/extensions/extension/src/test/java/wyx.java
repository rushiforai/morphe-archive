import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class wyx extends AbstractList<Object> {
    static int copyCalls;
    private final List<Object> values;
    wyx(Collection<?> input) { values=Collections.unmodifiableList(new ArrayList<Object>(input)); }
    public Object get(int index) { return values.get(index); }
    public int size() { return values.size(); }
    public static wyx n(Collection<?> values) { copyCalls++; return new wyx(values); }
}
