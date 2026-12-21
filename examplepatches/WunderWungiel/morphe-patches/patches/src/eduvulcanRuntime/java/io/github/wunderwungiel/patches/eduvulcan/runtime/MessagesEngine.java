package io.github.wunderwungiel.patches.eduvulcan.runtime;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandlerFactory;
import java.util.concurrent.Executor;
import org.chromium.net.CronetEngine;
import org.chromium.net.UploadDataProvider;
import org.chromium.net.UrlRequest;

/** Delegates everything except the Messages paths, which are answered in this process. */
public final class MessagesEngine extends CronetEngine {
    private final CronetEngine original;
    private final MessagesBackend backend;
    private final long timeoutMs;

    public MessagesEngine(CronetEngine original, MessagesBackend backend, long timeoutMs) {
        this.original = original;
        this.backend = backend;
        this.timeoutMs = timeoutMs;
    }

    @Override public UrlRequest.Builder newUrlRequestBuilder(String url, UrlRequest.Callback callback, Executor executor) {
        if (MessagesProtocol.owns(url)) return new Builder(url, callback, executor);
        return original.newUrlRequestBuilder(url, callback, executor);
    }

    @Override public String getVersionString() { return original.getVersionString(); }
    @Override public void shutdown() { original.shutdown(); }
    @Override public void startNetLogToFile(String fileName, boolean logAll) { original.startNetLogToFile(fileName, logAll); }
    @Override public void stopNetLog() { original.stopNetLog(); }
    @Override public byte[] getGlobalMetricsDeltas() { return original.getGlobalMetricsDeltas(); }
    @Override public URLConnection openConnection(URL url) throws IOException { return original.openConnection(url); }
    @Override public URLStreamHandlerFactory createURLStreamHandlerFactory() { return original.createURLStreamHandlerFactory(); }

    private final class Builder extends UrlRequest.Builder {
        private final String url;
        private final UrlRequest.Callback callback;
        private final Executor executor;
        private String method;
        private UploadDataProvider upload;

        Builder(String url, UrlRequest.Callback callback, Executor executor) {
            this.url = url;
            this.callback = callback;
            this.executor = executor;
        }

        @Override public UrlRequest.Builder setHttpMethod(String value) {
            method = value;
            return this;
        }

        @Override public UrlRequest.Builder setUploadDataProvider(UploadDataProvider provider, Executor ignored) {
            upload = provider;
            return this;
        }

        // Signed headers of the mobile API have no use in the web session and are dropped.
        @Override public UrlRequest.Builder addHeader(String header, String value) { return this; }
        @Override public UrlRequest.Builder disableCache() { return this; }
        @Override public UrlRequest.Builder setPriority(int priority) { return this; }
        @Override public UrlRequest.Builder allowDirectExecutor() { return this; }

        @Override public UrlRequest build() {
            String verb = method != null ? method : upload != null ? "POST" : "GET";
            return new MessagesRequest(url, verb, upload, callback, executor, backend, timeoutMs);
        }
    }
}
