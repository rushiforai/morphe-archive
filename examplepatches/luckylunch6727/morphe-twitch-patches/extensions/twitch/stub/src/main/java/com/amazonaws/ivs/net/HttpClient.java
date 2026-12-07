package com.amazonaws.ivs.net;

// Stub of a class of the Amazon IVS player that is inside the Twitch app. Only for compiling.

public interface HttpClient {
    String description();

    void execute(Request request, ResponseCallback responseCallback);

    void release();
}
