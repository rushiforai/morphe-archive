package app.ch4s3r.extension.oebb;

import java.util.Set;
import java.util.TreeSet;

public final class SeatCapacity {
    public static final SeatCapacity UNKNOWN = new SeatCapacity(0, 0, 0);

    public final int firstClass;
    public final int secondClass;
    public final int businessClass;

    public SeatCapacity(int firstClass, int secondClass, int businessClass) {
        this.firstClass = firstClass;
        this.secondClass = secondClass;
        this.businessClass = businessClass;
    }

    public int total() {
        return firstClass + secondClass + businessClass;
    }

    public Set<String> classes() {
        Set<String> classes = new TreeSet<>();
        if (firstClass > 0) {
            classes.add("1");
        }
        if (secondClass > 0) {
            classes.add("2");
        }
        if (businessClass > 0) {
            classes.add("B");
        }
        return classes;
    }
}
