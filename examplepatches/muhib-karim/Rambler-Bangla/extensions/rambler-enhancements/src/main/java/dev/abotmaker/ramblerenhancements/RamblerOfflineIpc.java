/*
 * Lightweight chunked Binder IPC contract between IME process and :offline_voice inference process.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Custom zero-AIDL Binder protocol keeping audio payloads under 32 KB per transaction
 * ({@code MAX_SHORTS_PER_CHUNK = 16000}) so large multi-minute dictations never exceed Android's
 * 1 MB Binder transaction limit.
 */
public final class RamblerOfflineIpc {
    public static final String DESCRIPTOR = "dev.abotmaker.ramblerenhancements.IRamblerOfflineInference";
    public static final int MAX_SHORTS_PER_CHUNK = 16_000;

    public static final int TX_PING = IBinder.FIRST_CALL_TRANSACTION;
    public static final int TX_BEGIN_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 1;
    public static final int TX_APPEND_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 2;
    public static final int TX_TRANSCRIBE = IBinder.FIRST_CALL_TRANSACTION + 3;
    public static final int TX_END_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 4;
    public static final int TX_UNLOAD_IDLE = IBinder.FIRST_CALL_TRANSACTION + 5;
    public static final int TX_TRANSLATE_OFFLINE = IBinder.FIRST_CALL_TRANSACTION + 6;
    public static final int TX_ABORT = IBinder.FIRST_CALL_TRANSACTION + 7;

    public interface ServiceHandler {
        String onPing();
        void onBeginAudio(String sessionId);
        void onAppendAudio(String sessionId, byte[] pcm16Le);
        String onTranscribe(String sessionId, String packId, String language, boolean isPartial, boolean useVad);
        default String onTranscribe(
                String sessionId, String packId, String language, boolean isPartial, boolean useVad, String vocabPrompt) {
            return onTranscribe(sessionId, packId, language, isPartial, useVad);
        }
        void onEndAudio(String sessionId);
        void onUnloadIdle();
        String onTranslateOffline(String packId, String text, String sourceLang, String targetLang);
        default void onAbort() {}
    }

    private RamblerOfflineIpc() {}

    public static Binder createServerBinder(ServiceHandler handler) {
        return new Binder() {
            @Override
            protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
                if (code == INTERFACE_TRANSACTION) {
                    if (reply != null) reply.writeString(DESCRIPTOR);
                    return true;
                }
                if (code < TX_PING || code > TX_ABORT) {
                    return super.onTransact(code, data, reply, flags);
                }
                data.enforceInterface(DESCRIPTOR);
                switch (code) {
                    case TX_PING -> {
                        String json = handler.onPing();
                        reply.writeNoException();
                        reply.writeString(json);
                        return true;
                    }
                    case TX_BEGIN_AUDIO -> {
                        String sid = data.readString();
                        handler.onBeginAudio(sid);
                        reply.writeNoException();
                        return true;
                    }
                    case TX_APPEND_AUDIO -> {
                        String sid = data.readString();
                        byte[] pcm = data.createByteArray();
                        handler.onAppendAudio(sid, pcm);
                        reply.writeNoException();
                        return true;
                    }
                    case TX_TRANSCRIBE -> {
                        String sid = data.readString();
                        String packId = data.readString();
                        String lang = data.readString();
                        boolean partial = data.readInt() != 0;
                        boolean useVad = data.readInt() != 0;
                        String vocabPrompt = data.dataAvail() > 0 ? data.readString() : "";
                        try {
                            String out = handler.onTranscribe(
                                    sid, packId, lang, partial, useVad, vocabPrompt == null ? "" : vocabPrompt);
                            reply.writeNoException();
                            reply.writeString(out);
                        } catch (Throwable err) {
                            reply.writeException(new IllegalStateException(safeMessage(err)));
                        }
                        return true;
                    }
                    case TX_END_AUDIO -> {
                        String sid = data.readString();
                        handler.onEndAudio(sid);
                        reply.writeNoException();
                        return true;
                    }
                    case TX_UNLOAD_IDLE -> {
                        handler.onUnloadIdle();
                        reply.writeNoException();
                        return true;
                    }
                    case TX_TRANSLATE_OFFLINE -> {
                        String packId = data.readString();
                        String text = data.readString();
                        String src = data.readString();
                        String dst = data.readString();
                        try {
                            String out = handler.onTranslateOffline(packId, text, src, dst);
                            reply.writeNoException();
                            reply.writeString(out);
                        } catch (Throwable err) {
                            reply.writeException(new IllegalStateException(safeMessage(err)));
                        }
                        return true;
                    }
                    case TX_ABORT -> {
                        handler.onAbort();
                        if (reply != null) reply.writeNoException();
                        return true;
                    }
                    default -> {
                        return super.onTransact(code, data, reply, flags);
                    }
                }
            }
        };
    }

    public static String ping(IBinder remote) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            remote.transact(TX_PING, data, reply, 0);
            reply.readException();
            return reply.readString();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void beginAudio(IBinder remote, String sessionId) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(sessionId);
            remote.transact(TX_BEGIN_AUDIO, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void appendAudioShorts(IBinder remote, String sessionId, short[] pcm, int offset, int count)
            throws RemoteException {
        if (pcm == null || count <= 0) return;
        byte[] bytes = shortsToLittleEndianBytes(pcm, offset, count);
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(sessionId);
            data.writeByteArray(bytes);
            remote.transact(TX_APPEND_AUDIO, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static String transcribe(
            IBinder remote, String sessionId, String packId, String language, boolean isPartial, boolean useVad)
            throws RemoteException {
        return transcribe(remote, sessionId, packId, language, isPartial, useVad, "");
    }

    public static String transcribe(
            IBinder remote,
            String sessionId,
            String packId,
            String language,
            boolean isPartial,
            boolean useVad,
            String vocabPrompt) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(sessionId);
            data.writeString(packId);
            data.writeString(language);
            data.writeInt(isPartial ? 1 : 0);
            data.writeInt(useVad ? 1 : 0);
            data.writeString(vocabPrompt == null ? "" : vocabPrompt);
            remote.transact(TX_TRANSCRIBE, data, reply, 0);
            reply.readException();
            return reply.readString();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void endAudio(IBinder remote, String sessionId) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(sessionId);
            remote.transact(TX_END_AUDIO, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void unloadIdle(IBinder remote) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            remote.transact(TX_UNLOAD_IDLE, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static String translateOffline(
            IBinder remote, String packId, String text, String sourceLang, String targetLang)
            throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(packId);
            data.writeString(text);
            data.writeString(sourceLang);
            data.writeString(targetLang);
            remote.transact(TX_TRANSLATE_OFFLINE, data, reply, 0);
            reply.readException();
            return reply.readString();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void abort(IBinder remote) throws RemoteException {
        if (remote == null) return;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            remote.transact(TX_ABORT, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static byte[] shortsToLittleEndianBytes(short[] pcm, int offset, int count) {
        byte[] bytes = new byte[count * 2];
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm, offset, count);
        return bytes;
    }

    public static short[] littleEndianBytesToShorts(byte[] bytes) {
        if (bytes == null || bytes.length < 2) return new short[0];
        int count = bytes.length / 2;
        short[] out = new short[count];
        ByteBuffer.wrap(bytes, 0, count * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(out);
        return out;
    }

    private static String safeMessage(Throwable err) {
        if (err == null) return "Offline IPC error";
        String m = err.getMessage();
        return (m == null || m.trim().isEmpty()) ? err.getClass().getSimpleName() : m;
    }
}
