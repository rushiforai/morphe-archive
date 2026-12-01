package com.amazonaws.ivs.net;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.Future;

public class Request {
    public interface Cancellable {
        void cancel();
    }

    public Request(String url, String method) {
        throw new UnsupportedOperationException("Stub");
    }

    public void cancel() {
        throw new UnsupportedOperationException("Stub");
    }

    public ByteBuffer getContent() {
        throw new UnsupportedOperationException("Stub");
    }

    public Map<String, String> getHeaders() {
        throw new UnsupportedOperationException("Stub");
    }

    public Method getMethod() {
        throw new UnsupportedOperationException("Stub");
    }

    public int getTimeout() {
        throw new UnsupportedOperationException("Stub");
    }

    public String getUrl() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isCancelled() {
        throw new UnsupportedOperationException("Stub");
    }

    public void setCancellable(Cancellable cancellable) {
        throw new UnsupportedOperationException("Stub");
    }

    public void setFuture(Future<?> future) {
        throw new UnsupportedOperationException("Stub");
    }

    public Object lock() {
        throw new UnsupportedOperationException("Stub");
    }
}
