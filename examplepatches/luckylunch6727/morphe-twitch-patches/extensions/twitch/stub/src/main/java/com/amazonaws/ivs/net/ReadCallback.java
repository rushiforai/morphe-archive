package com.amazonaws.ivs.net;

// Stub of a class of the Amazon IVS player that is inside the Twitch app. Only for compiling.

interface ReadCallback {
    int getTimeout();

    void onData(java.nio.ByteBuffer buffer, boolean endOfStream);

    void onData(byte[] data, int length, boolean endOfStream);

    void onError(Exception exception);
}
