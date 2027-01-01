package app.laftel.extension.clipboard;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.laftel.extension.shared.Utils;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Reads the titles in the app's own responses for the user's 시청 기록, 보고싶다 and 다 본 작품 lists.
 *
 * <p>React Native's {@code NetworkingModule} has a public hook for its OkHttp clients
 * ({@code setCustomClientBuilder}), which the app does not use. The interceptor added there passes
 * every request and response on unchanged and makes no request of its own: a list is known only once
 * the user opened it in the app. Of the headers only the response's Content-Encoding is read, and
 * neither addresses nor contents are logged.
 */
final class WatchListReader implements Interceptor {

    private static final String NETWORK = "com.facebook.react.modules.network.";
    private static final Pattern OWNER_PATH =
            Pattern.compile("^/api/users/v\\d+/([^/]+)/(?:playhistory_set|continue_watching)/?$");
    private static final Pattern HISTORY_PATH = Pattern.compile("^/api/users/v\\d+/[^/]+/playhistory_set/?$");
    private static final Pattern WISH_PATH = Pattern.compile("^/api/items/v\\d+/wish_item/?$");
    private static final Pattern FINISHED_PATH = Pattern.compile("^/api/items/v\\d+/finished/?$");
    /** A page of 20 works is far smaller. */
    private static final long MAX_BYTES = 4L * 1024 * 1024;

    private static boolean installed;

    private WatchListReader() {
    }

    /** Main thread. Once per process. */
    static void install() throws ReflectiveOperationException {
        if (installed) return;
        installed = true;
        WatchListReader reader = new WatchListReader();
        Class<?> hook = Class.forName(NETWORK + "CustomClientBuilder");
        Object builder = Proxy.newProxyInstance(hook.getClassLoader(), new Class<?>[]{hook}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(method.getName())) return proxy == args[0];
                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                return "WatchListReader";
            }
            try {
                ((OkHttpClient.Builder) args[0]).addInterceptor(reader);
            } catch (Throwable ex) {
                Utils.logException("Title clipboard: interceptor failure", ex);
            }
            return null;
        });
        Class.forName(NETWORK + "NetworkingModule").getMethod("setCustomClientBuilder", hook).invoke(null, builder);
        Utils.logDebug("Title clipboard: reading the app's list responses");
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        try {
            read(request, response);
        } catch (JSONException | IOException ex) {
            // The message may quote the response: only its kind is logged. The app reads the body itself.
            Utils.logDebug("Title clipboard: list response not read (" + ex.getClass().getSimpleName() + ")");
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: list response failure", ex);
        }
        return response;
    }

    private static void read(Request request, Response response) throws IOException, JSONException {
        if (!"GET".equals(request.method()) || !response.isSuccessful()) return;
        String path = request.url().encodedPath();
        Matcher owner = OWNER_PATH.matcher(path);
        if (owner.matches()) WatchLists.onOwner(owner.group(1));
        if (!TitleClipboard.isOn() || !TitleClipboard.isListsOn()) return;

        String key;
        if (HISTORY_PATH.matcher(path).matches()) key = WatchLists.HISTORY;
        else if (WISH_PATH.matcher(path).matches()) key = WatchLists.WISH;
        else if (FINISHED_PATH.matcher(path).matches()) key = WatchLists.FINISHED;
        else return;
        String query = request.url().query();
        // Parts of a list ("보고 있는 작품", "안 본 작품"): only the whole one is kept.
        if (!parameter(query, "status").isEmpty() || !parameter(query, "watched").isEmpty()) return;
        if (response.header("Content-Encoding") != null) return;

        JSONObject json;
        try (ResponseBody body = response.peekBody(MAX_BYTES)) {
            json = new JSONObject(body.string());
        }
        JSONArray results = json.getJSONArray("results");
        int offset = 0;
        try {
            offset = Integer.parseInt(parameter(query, "offset"));
        } catch (NumberFormatException ignored) {
            // The first page has none.
        }
        WatchLists.onPage(key, names(results), results.length(), offset, json.optInt("count", -1),
                parameter(query, "sorting"));
    }

    static List<String> names(JSONArray results) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < results.length(); i++) {
            JSONObject work = results.optJSONObject(i);
            if (work == null) continue;
            Object name = work.opt("name");
            if (!(name instanceof String) && work.optJSONObject("item") != null) {
                name = work.optJSONObject("item").opt("name");
            }
            if (!(name instanceof String)) continue;
            String title = TitleClipboard.clean((String) name);
            if (!title.isEmpty()) names.add(title);
        }
        return names;
    }

    /** The value in a decoded query ("a=1&b=2"), or "". */
    static String parameter(String query, String name) {
        if (query == null) return "";
        for (String part : query.split("&")) {
            if (part.startsWith(name + "=")) return part.substring(name.length() + 1);
        }
        return "";
    }
}
