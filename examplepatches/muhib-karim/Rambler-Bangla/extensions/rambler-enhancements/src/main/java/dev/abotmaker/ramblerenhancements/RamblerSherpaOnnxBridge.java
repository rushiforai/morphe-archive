/*
 * Reflection target invoked by RamblerDirectAsrEngine.transcribeOnDevice(...) via Class.forName.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.io.File;

/** Direct JNI bridge called by {@link RamblerDirectAsrEngine#transcribeOnDevice}. */
public final class RamblerSherpaOnnxBridge {
    private RamblerSherpaOnnxBridge() {}

    public static String transcribePcm16(File packDir, byte[] pcm16Bytes, int sampleRateHz) {
        if (packDir == null || !packDir.isDirectory() || pcm16Bytes == null || pcm16Bytes.length < 2) {
            return "";
        }
        Context ctx = RamblerFlagRuntime.resolveContext();
        short[] samples = RamblerOfflineIpc.littleEndianBytesToShorts(pcm16Bytes);
        String engineType = new File(packDir, "encoder.int8.onnx").isFile()
                && new File(packDir, "joiner.int8.onnx").isFile()
                ? RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_NEMO_TRANSDUCER
                : RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER;
        RamblerDirectAsrModelManager.ModelPackDescriptor adHoc =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        packDir.getName(), packDir.getName(), engineType, 0L, "", "", null, "");
        try (RamblerSherpaAsrEngine engine = RamblerSherpaAsrEngine.open(ctx, adHoc, packDir, null, "bn")) {
            return engine.transcribePcm16(samples, samples.length, false);
        }
    }
}
