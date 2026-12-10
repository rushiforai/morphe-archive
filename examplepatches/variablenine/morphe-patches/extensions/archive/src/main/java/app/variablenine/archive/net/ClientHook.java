package app.variablenine.archive.net;

import java.util.List;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;

/**
 * Called by the patched app, where it builds a network client. One of the two places
 * where the app's code calls ours. The other is {@link app.variablenine.archive.core.Viewer#keeper}.
 */
public final class ClientHook {

    private ClientHook() {
    }

    /**
     * Called at the top of {@code OkHttpClient.Builder.build()}, for every client the
     * app builds, the first of them while the app starts. So it does the least possible:
     * no settings, no files, nothing that could fail the build of a client.
     */
    public static void onClientBuild(OkHttpClient.Builder builder) {
        try {
            List<Interceptor> interceptors = builder.interceptors();
            Interceptor ours = ArchiveInterceptor.INSTANCE;
            if (!interceptors.isEmpty() && interceptors.get(0) == ours) return;
            // Copied over from the client this builder was made from, to some other place.
            interceptors.remove(ours);
            interceptors.add(0, ours);
        } catch (Throwable ignored) {
            // The app gets its client either way.
        }
    }
}
