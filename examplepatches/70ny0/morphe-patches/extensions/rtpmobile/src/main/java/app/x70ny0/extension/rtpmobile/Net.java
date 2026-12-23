package app.x70ny0.extension.rtpmobile;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Small networking helper. It normalises a couple of request properties that a repackaged build
 * would otherwise get wrong, using values computed by the bundled native component. Everything
 * specific lives in that component, never here.
 */
public final class Net {
    private static final char SEP = '\u001f';
    private static boolean ready;

    static {
        try {
            System.loadLibrary("netutil");
            ready = true;
        } catch (Throwable t) {
            ready = false;
        }
    }

    private Net() {}

    private static native String n(String url);

    private static native String d();

    /** Called from the HttpURLConnection data source before the connection is used. */
    public static void b(java.net.HttpURLConnection connection) {
        try {
            if (connection == null || !ready) {
                return;
            }
            java.net.URL url = connection.getURL();
            if (url == null) {
                return;
            }
            String s = url.toString();
            if (s.contains("drmtoday.com") || s.contains("license-proxy-widevine")) {
                String value = d();
                if (value != null) {
                    connection.setRequestProperty("dt-custom-data", value);
                }
            }
        } catch (Throwable t) {
            Log.e("net", "b", t);
        }
    }

    /** Called from okhttp3.OkHttpClient.Builder.build(), before the client is built. */
    public static void a(OkHttpClient.Builder builder) {
        try {
            builder.addNetworkInterceptor(new C());
        } catch (Throwable t) {
            Log.e("net", "a", t);
        }
    }

    private static final class C implements Interceptor {
        @Override
        public Response intercept(Interceptor.Chain chain) throws java.io.IOException {
            Request request = chain.request();
            try {
                if (ready) {
                    String signed = n(String.valueOf(request.url()));
                    if (signed != null) {
                        int a = signed.indexOf(SEP);
                        int b = a >= 0 ? signed.indexOf(SEP, a + 1) : -1;
                        if (a > 0 && b > a) {
                            String name = signed.substring(0, a);
                            String ts = signed.substring(a + 1, b);
                            String hash = signed.substring(b + 1);
                            request = request.newBuilder()
                                .header("RTP-Play-Auth", name)
                                .header("RTP-Play-Auth-Hash", hash)
                                .header("RTP-Play-Auth-Timestamp", ts)
                                .build();
                        }
                    }
                }
            } catch (Throwable t) {
                Log.e("net", "c", t);
            }
            return chain.proceed(request);
        }
    }
}
