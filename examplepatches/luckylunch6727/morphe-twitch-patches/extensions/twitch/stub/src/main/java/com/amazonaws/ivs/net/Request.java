package com.amazonaws.ivs.net;

// Stub of a class of the Amazon IVS player that is inside the Twitch app. Only for compiling.

public class Request {
    public interface Cancellable {
        void cancel();
    }

    public Request(String url, String method) {
        throw new UnsupportedOperationException("Stub");
    }

    public Request(String url, Method method) {
        throw new UnsupportedOperationException("Stub");
    }

    public void cancel() {
        throw new UnsupportedOperationException("Stub");
    }

    public java.nio.ByteBuffer getContent() {
        throw new UnsupportedOperationException("Stub");
    }

    public java.util.Map<String, String> getHeaders() {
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

    public void setContent(java.nio.ByteBuffer content) {
        throw new UnsupportedOperationException("Stub");
    }

    public void setHeader(String name, String value) {
        throw new UnsupportedOperationException("Stub");
    }

    public void setTimeout(int seconds) {
        throw new UnsupportedOperationException("Stub");
    }

    public Object lock() {
        throw new UnsupportedOperationException("Stub");
    }
}
