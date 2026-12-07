package com.amazonaws.ivs.net;

// Stub of a class of the Amazon IVS player that is inside the Twitch app. Only for compiling.

public interface ResponseCallback {
    void onError(Exception exception);

    void onResponse(Response response);
}
