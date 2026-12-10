package app.variablenine.archive.net;

import java.lang.reflect.Method;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

/**
 * Reads what a request is about to send.
 *
 * <p>OkHttp can only write a request body into one of Okio's sinks, and inside Reddit
 * the Okio classes have been renamed by Reddit's build (differently in every version),
 * while OkHttp's own names were kept. Code that mentions an Okio type would therefore
 * not find it inside the app. So Okio is never mentioned here:</p>
 *
 * <ul>
 * <li>an empty response body is made with OkHttp's own factory. Behind it is one of
 * Okio's buffers, which is both something to read from and something to write to;</li>
 * <li>that buffer is fetched with {@code source()} and handed to the request body's
 * {@code writeTo}, both looked up by name, because their signatures contain the renamed
 * types;</li>
 * <li>the response body is then read as text the ordinary way.</li>
 * </ul>
 */
final class Bodies {

    /** A GraphQL request of the app is a few hundred bytes. Anything large is not one. */
    private static final long MAX_REQUEST_BYTES = 64 * 1024;

    private static volatile Method source;
    private static volatile Method writeTo;

    private Bodies() {
    }

    /**
     * @return the body as text, or null if it cannot be read without changing what is sent
     * @throws Exception if OkHttp inside the app is not built the way this relies on
     */
    static String read(RequestBody body) throws Exception {
        if (body == null || body.isOneShot() || body.isDuplex()) return null;
        long length = body.contentLength();
        if (length == 0 || length > MAX_REQUEST_BYTES) return null;

        ResponseBody scratch = ResponseBody.create("", (MediaType) null);
        Object buffer = source().invoke(scratch);
        writeTo().invoke(body, buffer);
        return scratch.string();
    }

    private static Method source() throws Exception {
        Method method = source;
        if (method == null) source = method = ResponseBody.class.getMethod("source");
        return method;
    }

    private static Method writeTo() throws Exception {
        Method method = writeTo;
        if (method == null) {
            for (Method candidate : RequestBody.class.getMethods()) {
                if (candidate.getName().equals("writeTo") && candidate.getParameterTypes().length == 1) {
                    method = candidate;
                    break;
                }
            }
            if (method == null) throw new NoSuchMethodException("writeTo");
            writeTo = method;
        }
        return method;
    }
}
