package com.amazonaws.ivs.net;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** A stand-in for IVS's request, which also records what its callback got. */
public class Request {
    public final String url;
    public final Object lock = new Object();
    public boolean cancelled;
    public final ByteArrayOutputStream body = new ByteArrayOutputStream();
    public final List<Boolean> lasts = new ArrayList<>();
    public final List<Exception> errors = new ArrayList<>();

    public Request(String url) {
        this.url = url;
    }

    /** A callback that records into this request. */
    public Object callback() {
        return new ReadCallback() {
            @Override
            public void onData(ByteBuffer buffer, boolean last) {
                byte[] chunk = new byte[buffer.remaining()];
                buffer.get(chunk);
                body.write(chunk, 0, chunk.length);
                lasts.add(last);
            }

            @Override
            public void onError(Exception error) {
                errors.add(error);
            }
        };
    }
}
