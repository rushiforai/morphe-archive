package org.telegram.tgnet;

/**
 * Compile-time-only shape of org.telegram.tgnet.RequestDelegate
 * verified in Telegram Android 13.4.6 (build 74211).
 */
public interface RequestDelegate {
    void run(TLObject response, TLRPC.TL_error error);
}
