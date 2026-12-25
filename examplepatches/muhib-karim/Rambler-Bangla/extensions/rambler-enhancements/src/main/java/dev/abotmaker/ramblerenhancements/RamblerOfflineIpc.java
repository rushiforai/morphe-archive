/*
 * Lightweight chunked Binder IPC contract between IME process and :offline_voice inference process.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.os.*;
import java.nio.*;

/** Custom zero-AIDL Binder protocol keeping audio payloads under 32 KB per transaction. */
public final class RamblerOfflineIpc {
    public static final String DESCRIPTOR = "dev.abotmaker.ramblerenhancements.IRamblerOfflineInference";
    public static final int MAX_SHORTS_PER_CHUNK = 16_000, TX_PING = IBinder.FIRST_CALL_TRANSACTION,
            TX_BEGIN_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 1, TX_APPEND_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 2,
            TX_TRANSCRIBE = IBinder.FIRST_CALL_TRANSACTION + 3, TX_END_AUDIO = IBinder.FIRST_CALL_TRANSACTION + 4,
            TX_UNLOAD_IDLE = IBinder.FIRST_CALL_TRANSACTION + 5, TX_TRANSLATE_OFFLINE = IBinder.FIRST_CALL_TRANSACTION + 6,
            TX_ABORT = IBinder.FIRST_CALL_TRANSACTION + 7, TX_LLM_GENERATE = IBinder.FIRST_CALL_TRANSACTION + 8,
            TX_PREWARM_PACK = IBinder.FIRST_CALL_TRANSACTION + 9;

    public interface ServiceHandler {
        String onPing();
        void onBeginAudio(String sessionId);
        void onAppendAudio(String sessionId, byte[] pcm16Le);
        String onTranscribe(String sessionId, String packId, String language, boolean isPartial, boolean useVad);
        default String onTranscribe(String sid, String packId, String lang, boolean partial, boolean useVad, String prompt) {
            return onTranscribe(sid, packId, lang, partial, useVad);
        }
        void onEndAudio(String sessionId);
        void onUnloadIdle();
        String onTranslateOffline(String packId, String text, String sourceLang, String targetLang);
        default void onAbort() {}
        default String onLlmGenerate(String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) {
            throw new IllegalStateException("LLM engine unavailable");
        }
        default void onPrewarmPack(String packId, String language) {}
        default boolean onPrewarmPackConfirmed(String packId, String language) { onPrewarmPack(packId, language); return false; }
    }

    private interface ParcelWriter { void write(Parcel p); }
    private interface ParcelReader<T> { T read(Parcel p); }
    private interface StringCall { String run(); }

    private RamblerOfflineIpc() {}

    public static Binder createServerBinder(ServiceHandler h) {
        return new Binder() {
            @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
                if (code == INTERFACE_TRANSACTION) { if (reply != null) reply.writeString(DESCRIPTOR); return true; }
                if (code < TX_PING || code > TX_PREWARM_PACK) return super.onTransact(code, data, reply, flags);
                data.enforceInterface(DESCRIPTOR);
                switch (code) {
                    case TX_PING -> { reply.writeNoException(); reply.writeString(h.onPing()); }
                    case TX_BEGIN_AUDIO -> { h.onBeginAudio(data.readString()); reply.writeNoException(); }
                    case TX_APPEND_AUDIO -> { h.onAppendAudio(data.readString(), data.createByteArray()); reply.writeNoException(); }
                    case TX_TRANSCRIBE -> {
                        String sid = data.readString(), pid = data.readString(), lang = data.readString();
                        boolean partial = data.readInt() != 0, vad = data.readInt() != 0;
                        String pr = data.dataAvail() > 0 ? data.readString() : "";
                        writeSafeStringReply(reply, () -> h.onTranscribe(sid, pid, lang, partial, vad, pr == null ? "" : pr));
                    }
                    case TX_END_AUDIO -> { h.onEndAudio(data.readString()); reply.writeNoException(); }
                    case TX_UNLOAD_IDLE -> { h.onUnloadIdle(); reply.writeNoException(); }
                    case TX_TRANSLATE_OFFLINE -> {
                        String pid = data.readString(), txt = data.readString(), src = data.readString(), dst = data.readString();
                        writeSafeStringReply(reply, () -> h.onTranslateOffline(pid, txt, src, dst));
                    }
                    case TX_ABORT -> { h.onAbort(); if (reply != null) reply.writeNoException(); }
                    case TX_LLM_GENERATE -> {
                        String pid = data.readString(), sys = data.readString(), usr = data.readString();
                        int maxTok = data.readInt();
                        float temp = data.readFloat();
                        writeSafeStringReply(reply, () -> h.onLlmGenerate(pid, sys, usr, maxTok, temp));
                    }
                    case TX_PREWARM_PACK -> {
                        String pid = data.readString(), lang = data.readString();
                        boolean ready = h.onPrewarmPackConfirmed(pid, lang);
                        if (reply != null) { reply.writeNoException(); reply.writeInt(ready ? 1 : 0); }
                    }
                    default -> { return super.onTransact(code, data, reply, flags); }
                }
                return true;
            }
        };
    }

    private static void writeSafeStringReply(Parcel reply, StringCall fn) {
        try { String out = fn.run(); reply.writeNoException(); reply.writeString(out); }
        catch (Throwable err) {
            String msg = err == null ? "Offline IPC error" : ((err.getMessage() == null || err.getMessage().trim().isEmpty()) ? err.getClass().getSimpleName() : err.getMessage());
            reply.writeException(new IllegalStateException(msg));
        }
    }

    private static <T> T call(IBinder remote, int code, ParcelWriter writer, ParcelReader<T> reader) throws RemoteException {
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR); if (writer != null) writer.write(data);
            remote.transact(code, data, reply, 0); reply.readException();
            return reader != null ? reader.read(reply) : null;
        } finally { reply.recycle(); data.recycle(); }
    }

    public static String ping(IBinder remote) throws RemoteException { return call(remote, TX_PING, null, Parcel::readString); }
    public static void beginAudio(IBinder remote, String sid) throws RemoteException { call(remote, TX_BEGIN_AUDIO, p -> p.writeString(sid), null); }
    public static void appendAudioShorts(IBinder remote, String sid, short[] pcm, int off, int cnt) throws RemoteException {
        if (pcm == null || cnt <= 0) return; byte[] bytes = shortsToLittleEndianBytes(pcm, off, cnt);
        call(remote, TX_APPEND_AUDIO, p -> { p.writeString(sid); p.writeByteArray(bytes); }, null);
    }
    public static String transcribe(IBinder remote, String sid, String pid, String lang, boolean partial, boolean vad) throws RemoteException {
        return transcribe(remote, sid, pid, lang, partial, vad, "");
    }
    public static String transcribe(IBinder remote, String sid, String pid, String lang, boolean partial, boolean vad, String prompt) throws RemoteException {
        return call(remote, TX_TRANSCRIBE, p -> {
            p.writeString(sid); p.writeString(pid); p.writeString(lang);
            p.writeInt(partial ? 1 : 0); p.writeInt(vad ? 1 : 0); p.writeString(prompt == null ? "" : prompt);
        }, Parcel::readString);
    }
    public static void endAudio(IBinder remote, String sid) throws RemoteException { call(remote, TX_END_AUDIO, p -> p.writeString(sid), null); }
    public static void unloadIdle(IBinder remote) throws RemoteException { call(remote, TX_UNLOAD_IDLE, null, null); }
    public static String translateOffline(IBinder remote, String pid, String txt, String src, String dst) throws RemoteException {
        return call(remote, TX_TRANSLATE_OFFLINE, p -> { p.writeString(pid); p.writeString(txt); p.writeString(src); p.writeString(dst); }, Parcel::readString);
    }
    public static void abort(IBinder remote) throws RemoteException { if (remote != null) call(remote, TX_ABORT, null, null); }
    public static String generateLlm(IBinder remote, String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) throws RemoteException {
        return call(remote, TX_LLM_GENERATE, p -> {
            p.writeString(packId);
            p.writeString(systemPrompt == null ? "" : systemPrompt);
            p.writeString(userPrompt == null ? "" : userPrompt);
            p.writeInt(maxTokens);
            p.writeFloat(temperature);
        }, Parcel::readString);
    }
    public static boolean prewarmPack(IBinder remote, String packId, String language) throws RemoteException {
        if (remote == null || packId == null || packId.isEmpty()) return false;
        Boolean ok = call(remote, TX_PREWARM_PACK, p -> { p.writeString(packId); p.writeString(language == null ? "" : language); },
                p -> p.dataAvail() > 0 && p.readInt() != 0);
        return Boolean.TRUE.equals(ok);
    }

    public static byte[] shortsToLittleEndianBytes(short[] pcm, int off, int cnt) {
        byte[] bytes = new byte[cnt * 2]; ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm, off, cnt); return bytes;
    }
    public static short[] littleEndianBytesToShorts(byte[] bytes) {
        if (bytes == null || bytes.length < 2) return new short[0];
        int cnt = bytes.length / 2; short[] out = new short[cnt];
        ByteBuffer.wrap(bytes, 0, cnt * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(out); return out;
    }
}
