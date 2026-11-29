package com.amazonaws.ivs.net;

import java.nio.ByteBuffer;

/** A stand-in for IVS's package-private read callback. */
interface ReadCallback {
    void onData(ByteBuffer buffer, boolean last);

    void onError(Exception error);
}
