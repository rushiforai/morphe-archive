import android.os.Looper;
import dalvik.system.DexClassLoader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
public class FilterSelfTest {
    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        Class<?> filter = new DexClassLoader(args[0], args[1], null,
                ClassLoader.getSystemClassLoader()).loadClass("cc.jb.ometv.Filter");
        Field selection = filter.getDeclaredField("selection");
        selection.setAccessible(true);
        Method decide = filter.getMethod("decide", int.class, long.class);
        selection.setInt(null, 0);
        check(decide, 0, 1, 0);
        check(decide, 1, 2, 0);
        check(decide, 2, 3, 0);
        selection.setInt(null, 1);
        check(decide, 2, 4, 0);
        check(decide, 1, 5, 1);
        check(decide, 1, 5, 3);
        check(decide, 0, 6, 2);
        selection.setInt(null, 2);
        check(decide, 1, 7, 0);
        check(decide, 2, 8, 1);
        check(decide, 2, 8, 3);
        check(decide, 9, 9, 2);
        System.out.println("PASS: All, Female, Male, duplicate suppression, unknown metadata");
    }
    private static void check(Method method, int gender, long pair, int expected) throws Exception {
        int actual = (Integer) method.invoke(null, gender, pair);
        if (actual != expected) throw new AssertionError("gender="+gender+" result="+actual);
    }
}
