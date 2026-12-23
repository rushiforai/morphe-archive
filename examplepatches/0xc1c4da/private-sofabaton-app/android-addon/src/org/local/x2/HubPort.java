package org.local.x2;

/** Main-thread port to the connected X2. The caller serializes requests and owns timeouts. */
public interface HubPort {
    interface Reply {
        void done(String json);
        void failed(String reason);
    }

    String identity();
    void read(String section, int id, Reply reply);
    void write(String section, String json, Reply reply);
    void sync(Reply reply);
    void cancel();
}
