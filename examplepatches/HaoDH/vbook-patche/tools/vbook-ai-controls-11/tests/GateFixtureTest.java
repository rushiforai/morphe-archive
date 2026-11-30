import haodh.NativeAiQueue;
import java.util.*;

public class GateFixtureTest {
    public static class State { Object value; public Object getValue() { return value; } }
    public static class Cache {
        Set<Object> removed = new HashSet<>();
        public void d(Object key) { removed.add(key); }
    }
    public static class Reader {
        public final State X = new State();
        public final State T = new State(), U = new State(), Z = new State(), a0 = new State();
        public String h0 = "profile";
        public int u1 = 4;
        public final Cache j1 = new Cache(), k1 = new Cache(), l1 = new Cache();
    }
    public static void main(String[] args) throws Exception {
        Reader reader = new Reader(); id0 raw = new id0();
        reader.X.value = "197de470c37763badfff4eac96dd2e1b";
        check(NativeAiQueue.deferOffscreen(reader, 4, raw) == null);
        Object deferred = NativeAiQueue.deferOffscreen(reader, 5, raw);
        check(deferred instanceof jni && ((jni) deferred).raw == raw);
        check(NativeAiQueue.deferOffscreen(reader, 5, null) == null);
        NativeAiQueue.prepareNavigation(reader, 4);
        check(reader.j1.removed.isEmpty());
        NativeAiQueue.prepareNavigation(reader, 5);
        check(reader.j1.removed.contains(5) && reader.k1.removed.contains(5));
        check(reader.l1.removed.isEmpty());
        reader.X.value = "ordinary-engine";
        check(NativeAiQueue.deferOffscreen(reader, 6, raw) == null);
        NativeAiQueue.prepareNavigation(reader, 6);
        check(!reader.j1.removed.contains(6));
        reader.X.value = "197de470c37763badfff4eac96dd2e1b";
        boolean blocked = false;
        try { NativeAiQueue.deferOffscreen(reader, 7, new Object()); }
        catch (IllegalStateException expected) { blocked = true; }
        check(blocked);
        java.lang.reflect.Method profile = NativeAiQueue.class.getDeclaredMethod("profile", Object.class);
        profile.setAccessible(true);
        Object snapshot = profile.invoke(null, reader);
        check(snapshot.equals(profile.invoke(null, reader)));
        reader.T.value = "changed-model";
        check(!snapshot.equals(profile.invoke(null, reader)));
        snapshot = profile.invoke(null, reader);
        reader.Z.value = "changed-source-language";
        check(!snapshot.equals(profile.invoke(null, reader)));
        java.lang.reflect.Field current = NativeAiQueue.class.getDeclaredField("current");
        current.setAccessible(true); current.setInt(null, 4);
        NativeAiQueue.cancel(); check(current.getInt(null) == 4);
        NativeAiQueue.invalidateProfile(); check(current.getInt(null) == -1);
        System.out.println("PASS: current chapter, offscreen raw, coroutine resume, deferred-only eviction, ordinary engine, raw cache preserved");
    }
    private static void check(boolean condition) { if (!condition) throw new AssertionError(); }
}
