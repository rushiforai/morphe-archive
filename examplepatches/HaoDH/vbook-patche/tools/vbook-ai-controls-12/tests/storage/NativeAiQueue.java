package haodh;
import java.lang.reflect.*;
import java.util.*;
public class NativeAiQueue {
    public static List<?> current;
    public static boolean failAwait;
    private static List<?> profile(Object reader) { return current; }
    private static Object await(Object manager, String name, Object... args) throws Exception {
        if (failAwait) throw new IllegalStateException("storage open failed");
        return manager.getClass().getMethod(name, String.class, Class.forName("gu7")).invoke(manager, args);
    }
}
