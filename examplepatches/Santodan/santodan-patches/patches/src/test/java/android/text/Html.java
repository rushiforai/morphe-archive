package android.text;

/** Replaces the android.jar stub, which only throws; flairs in the host checks contain no markup. */
public class Html {
    public static final int FROM_HTML_MODE_LEGACY = 0;
    public static Spanned fromHtml(String source, int flags) {
        return (Spanned) java.lang.reflect.Proxy.newProxyInstance(Html.class.getClassLoader(), new Class<?>[] { Spanned.class },
            (proxy, method, arguments) -> {
                if (method.getName().equals("toString")) return source;
                throw new UnsupportedOperationException(method.getName());
            });
    }
}
