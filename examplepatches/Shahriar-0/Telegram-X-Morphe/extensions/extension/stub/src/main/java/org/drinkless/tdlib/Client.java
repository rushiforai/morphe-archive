package org.drinkless.tdlib;

/**
 * The bridge between Java and the native TDLib library.
 * JNI finds these methods by name, so they are never obfuscated.
 * They are private in the app, and made public by TdlibHookPatch.kt.
 */
public final class Client {
    public static native int nativeClientReceive(int[] clientIds, long[] eventIds, TdApi.Object[] events, double timeout);

    public static native void nativeClientSend(int clientId, long eventId, TdApi.Function<?> function);

    private Client() {
    }
}
