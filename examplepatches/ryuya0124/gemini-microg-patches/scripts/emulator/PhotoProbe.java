import android.graphics.Bitmap;
import android.os.Looper;
import dalvik.system.DexClassLoader;
import java.lang.reflect.*;
import java.util.concurrent.*;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;

// Offline. Exercise the patched app's own async photo dispatch with synthetic providers.
public final class PhotoProbe {
    static ClassLoader loader;
    static Method dispatch;
    static Object owner, primary;
    static boolean fixed;
    static Class<?> future;
    static int tests;

    static Object completed(Object value) {
        return Proxy.newProxyInstance(loader, new Class<?>[]{future}, (p, m, args) -> {
            switch (m.getName()) {
                case "addListener": ((Executor)args[1]).execute((Runnable)args[0]); return null;
                case "isDone": return true;
                case "isCancelled": case "cancel": return false;
                case "get":
                    if (value instanceof Throwable) throw new ExecutionException((Throwable)value);
                    return value;
                default: throw new AssertionError(m.getName());
            }
        });
    }

    static void test(String account, Object first, Object second, Object expected) throws Exception {
        int[] calls = {0};
        Object request = Proxy.newProxyInstance(loader, new Class<?>[]{dispatch.getParameterTypes()[0]}, (p, m, args) -> {
            int i = calls[0]++;
            if (i > 1 || args[0] != (i == 0 ? null : primary) ||
                    !account.equals(args[1]) || !Integer.valueOf(64).equals(args[2]))
                throw new AssertionError("Wrong source, request or account");
            return completed(i == 0 ? first : second);
        });
        Future<?> result = (Future<?>)dispatch.invoke(owner, request, account, 64);
        Object actual;
        try { actual = result.get(4, TimeUnit.SECONDS); }
        catch (ExecutionException failure) { actual = failure.getCause(); }
        if (actual != expected || calls[0] != (fixed && first == null ? 2 : 1))
            throw new AssertionError("case " + tests + ", calls " + calls[0]);
        tests++;
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        loader = new DexClassLoader(args[0], args[1], null, PhotoProbe.class.getClassLoader());
        fixed = args[2].equals("fixed");
        future = loader.loadClass("com.google.common.util.concurrent.ListenableFuture");
        JSONObject profile = new JSONObject(new String(Files.readAllBytes(Paths.get(args[1], "profile.json")), "UTF-8"));
        String method = profile.getJSONObject("hooks").getJSONObject("GEMINI_ACCOUNT_AVATAR")
            .getJSONObject("values").getString("photoMethod");
        Class<?> type = loader.loadClass(method.substring(1, method.indexOf(';')));
        for (Method m : type.getDeclaredMethods()) {
            if (m.getName().equals(method.substring(method.indexOf("->")+2, method.indexOf('(')))
                    && m.getParameterCount() == 3) dispatch = m;
        }
        dispatch.setAccessible(true);
        Constructor<?> ctor = type.getDeclaredConstructors()[0];
        ctor.setAccessible(true);
        Constructor<?> source = ctor.getParameterTypes()[1].getDeclaredConstructors()[0];
        source.setAccessible(true);
        Object[] values = new Object[source.getParameterCount()];
        for (int i=0; i<values.length; i++) {
            if (source.getParameterTypes()[i] == int.class) values[i]=0;
            if (source.getParameterTypes()[i] == String.class) values[i]="test";
        }
        primary = source.newInstance(values);
        owner = ctor.newInstance(null, primary, null);
        Bitmap a = Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888);
        Bitmap b = Bitmap.createBitmap(2,2,Bitmap.Config.ARGB_8888);
        test("A",a,b,a);
        test("B",null,b,fixed ? b : null);
        test("A",null,a,fixed ? a : null);
        test("B",null,null,null);
        test("A",null,new java.io.IOException(),null);
        SecurityException denied = new SecurityException();
        test("A",denied,b,denied);
        test("B",null,denied,fixed ? denied : null);
        test("A",a,null,a);
        System.out.println("Verified " + tests + " offline avatar cases");
        System.out.println("PASS " + args[3] + " " + args[2]);
    }
}
