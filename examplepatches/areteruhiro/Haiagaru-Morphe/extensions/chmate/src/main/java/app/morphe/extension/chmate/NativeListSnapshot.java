package app.morphe.extension.chmate;
import java.util.ArrayList;
import java.util.List;
/** Freeze native list contents before asynchronous diffing. Items retain identity. */
public final class NativeListSnapshot {
    public static List<?> copy(List<?> source) { return new ArrayList<>(source); }
    private NativeListSnapshot() { }
}
