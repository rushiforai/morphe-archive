package com.amazonaws.ivs.net;

import java.nio.ByteBuffer;

/** A stand-in for IVS's body consumer, with the private fields and package-private types the extension reads by reflection. */
public class ByteBufferConsumer {
    private final Request request;
    private final Provider provider;

    public ByteBufferConsumer(Request request, Provider provider) {
        this.request = request;
        this.provider = provider;
    }

    interface Provider {
        int writeTo(ByteBuffer buffer) throws java.io.IOException;
    }

    /** A provider that gives [body] in pieces of at most [piece] bytes, the last with -1, or fails with [failure]. */
    public static Object provider(byte[] body, int piece, java.io.IOException failure) {
        return new Provider() {
            int at;

            @Override
            public int writeTo(ByteBuffer buffer) throws java.io.IOException {
                if (failure != null) throw failure;
                int length = Math.min(Math.min(piece, buffer.remaining()), body.length - at);
                buffer.put(body, at, length);
                at += length;
                return at >= body.length ? -1 : length;
            }
        };
    }

    public static ByteBufferConsumer of(Request request, Object provider) {
        return new ByteBufferConsumer(request, (Provider) provider);
    }
}
