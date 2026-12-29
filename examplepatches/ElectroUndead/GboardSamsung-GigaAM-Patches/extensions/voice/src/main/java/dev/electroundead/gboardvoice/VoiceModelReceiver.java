package dev.electroundead.gboardvoice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;

public final class VoiceModelReceiver extends BroadcastReceiver {
    private static final String TAG = "GboardVoice.Receiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        VoiceRuntime.seedAppContext(context);
        String provider = intent.getStringExtra("provider");
        if (provider != null && !provider.isEmpty()) {
            VoiceSettings.setProvider(context, provider);
            Log.i(TAG, "Provider set to " + provider);
        }
        String variant = intent.getStringExtra("variant");
        if (variant != null && !variant.isEmpty()) {
            VoiceSettings.setModelVariant(context, variant);
            Log.i(TAG, "Variant set to " + variant);
        }
        String multiLang = intent.getStringExtra("multi_lang");
        if (multiLang != null && !multiLang.isEmpty()) {
            VoiceSettings.setGigaAmMultiLanguage(context, multiLang);
            Log.i(TAG, "Multilingual lang set to " + multiLang);
        }
        if (intent.hasExtra("shared")) {
            VoiceSettings.setUseSharedFolder(context, intent.getBooleanExtra("shared", false));
        }
        String wavPath = intent.getStringExtra("test_wav");
        if (wavPath != null && !wavPath.isEmpty()) {
            PendingResult pr = goAsync();
            new Thread(() -> {
                try {
                    long t0 = System.currentTimeMillis();
                    float[] pcm = readWav16k(new File(wavPath));
                    String text = VoiceRuntime.transcribeWithConfiguredProvider(context, pcm);
                    long ms = System.currentTimeMillis() - t0;
                    Log.i(TAG, "TEST_WAV_OK (" + ms + "ms): " + text);
                } catch (Throwable t) {
                    Log.e(TAG, "TEST_WAV_ERR", t);
                } finally {
                    pr.finish();
                }
            }, "gboard-voice-test").start();
        }
    }

    private static float[] readWav16k(File f) throws Exception {
        byte[] bytes = new byte[(int) f.length()];
        try (FileInputStream fis = new FileInputStream(f)) {
            int off = 0;
            while (off < bytes.length) {
                int r = fis.read(bytes, off, bytes.length - off);
                if (r < 0) break;
                off += r;
            }
        }
        int dataOff = 44;
        int dataLen = bytes.length - 44;
        for (int off = 12; off + 8 <= bytes.length; ) {
            String id = new String(bytes, off, 4, "ASCII");
            int sz = ByteBuffer.wrap(bytes, off + 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
            if ("data".equals(id)) {
                dataOff = off + 8;
                dataLen = Math.min(sz, bytes.length - dataOff);
                break;
            }
            off += 8 + sz + (sz & 1);
        }
        int n = dataLen / 2;
        ShortBuffer sb = ByteBuffer.wrap(bytes, dataOff, dataLen).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
        float[] pcm = new float[n];
        for (int i = 0; i < n; i++) pcm[i] = sb.get(i) / 32768.0f;
        return pcm;
    }
}