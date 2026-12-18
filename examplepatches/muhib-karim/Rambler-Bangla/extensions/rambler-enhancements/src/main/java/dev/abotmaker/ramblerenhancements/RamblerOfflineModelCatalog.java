/*
 * Pinned catalog of verified on-device ASR, VAD & repair model packs (Apache-2.0 / MIT / CC-BY-4.0).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.ActivityManager;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Curated offline speech model catalog combining:
 * <ul>
 *   <li><b>Shobdo Ear FC22 (INT8 + KN3-LM):</b> 24.65 MB causal streaming Bangladeshi Bangla + Banglish CTC</li>
 *   <li><b>Zipformer BN (INT8):</b> 87.3 MB streaming Bengali transducer</li>
 *   <li><b>Parakeet CTC 110M EN (INT8):</b> 104.3 MB fast English NeMo CTC</li>
 *   <li><b>Hex Whisper Tiny/Base/Small (Q5_1 GGML):</b> 99-language whisper.cpp engines</li>
 *   <li><b>Silero VAD (INT8):</b> 213 KB auto-managed speech pause detector</li>
 *   <li><b>Offline NMT (INT8):</b> 4 optional OPUS-MT translation packs</li>
 * </ul>
 */
public final class RamblerOfflineModelCatalog {
    public static final String PACK_SILERO_VAD = "silero-vad-int8";
    public static final String PACK_SHOBDO_EAR = "shobdo-ear-fc22-int8";
    public static final String PACK_SHOBDO_SENSE = "shobdo-sense-v2-int8";
    public static final String PACK_ZIPFORMER_BN = "zipformer-bn-vosk-int8";
    public static final String PACK_PARAKEET_FAST = "parakeet-tdt-ctc-110m-en-int8";
    public static final String PACK_PARAKEET_BEST = "parakeet-tdt-0.6b-v2-en-int8";
    public static final String PACK_PARAKEET_MULTI = "parakeet-tdt-0.6b-v3-multi-int8";
    public static final String PACK_SENSEVOICE = "sensevoice-multi-int8";
    public static final String PACK_WHISPER_TINY = "whisper-tiny-multi-int8";
    public static final String PACK_WHISPER_BASE = "whisper-base-multi-int8";
    public static final String PACK_HEX_WHISPER_TINY = "hex-whisper-tiny-q5_1";
    public static final String PACK_HEX_WHISPER_BASE = "hex-whisper-base-q5_1";
    public static final String PACK_HEX_WHISPER_SMALL = "hex-whisper-small-q5_1";
    public static final String PACK_NMT_BN_EN = "nmt-bn-en-int8";
    public static final String PACK_NMT_EN_BN = "nmt-en-bn-int8";
    public static final String PACK_NMT_MUL_EN = "nmt-mul-en-int8";
    public static final String PACK_NMT_EN_MUL = "nmt-en-mul-int8";

    public static final String ENGINE_TYPE_VAD = "silero_vad_onnx";
    public static final String ENGINE_TYPE_SHOBDO_EAR = "shobdo_ear_ort";
    public static final String ENGINE_TYPE_SHOBDO_SENSE = "shobdo_sense_ort";
    public static final String ENGINE_TYPE_SHERPA_NEMO_CTC = "sherpa_nemo_ctc";
    public static final String ENGINE_TYPE_SHERPA_NEMO_TRANSDUCER = "sherpa_nemo_transducer";
    public static final String ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER = "sherpa_online_transducer";
    public static final String ENGINE_TYPE_SHERPA_SENSEVOICE = "sherpa_sensevoice";
    public static final String ENGINE_TYPE_SHERPA_WHISPER = "sherpa_whisper";
    public static final String ENGINE_TYPE_HEX_WHISPER = "hex_whisper_cpp";
    public static final String ENGINE_TYPE_ONNX_NMT = "onnx_nmt_translate";

    private static final String SHOBDO_V2_BASE =
            "https://github.com/muhib-karim/shobdo/releases/download/v2.0.0/";
    private static final String SHERPA_ASR_BASE =
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/";
    private static final String HEX_WHISPER_BASE =
            "https://huggingface.co/ggerganov/whisper.cpp/resolve/5359861c739e955e79d9a303bcbc70fb988958b1/";
    private static final String NMT_V1_BASE =
            "https://github.com/muhib-karim/Rambler-Bangla/releases/download/offline-nmt-models-v1/";

    /** Verified target ISO-639-1 codes supported directly by {@link #PACK_NMT_EN_MUL} via {@code >>iso3<<} prefix tokens. */
    public static final java.util.Set<String> EN_MUL_SUPPORTED_TARGETS = Collections.unmodifiableSet(
            new java.util.HashSet<>(Arrays.asList(
                    "af", "ar", "bn", "ca", "cs", "da", "de", "el", "es", "fa", "fi", "fr",
                    "gu", "he", "hi", "hu", "id", "it", "ja", "mr", "ms", "nl", "no", "pa",
                    "pl", "pt", "ro", "ru", "si", "sv", "ta", "te", "th", "tr", "uk", "ur",
                    "vi", "zh")));

    public static final class TranslationHop {
        public final String packId;
        public final String sourceLang;
        public final String targetLang;

        public TranslationHop(String packId, String sourceLang, String targetLang) {
            this.packId = packId;
            this.sourceLang = sourceLang;
            this.targetLang = targetLang;
        }
    }

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_SILERO_VAD =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_SILERO_VAD,
                    "Silero VAD (INT8, Humming Pause Detector)",
                    ENGINE_TYPE_VAD,
                    212_860L,
                    SHERPA_ASR_BASE + "silero_vad.int8.onnx",
                    "c36d490aff5ab924ca6c7aeec4d8f6bd3d22db6fa17611b9c5b17eae58ac3a20",
                    Collections.singletonList("silero_vad.int8.onnx"),
                    null,
                    512,
                    16,
                    "213 KB auto-managed Silero VAD ONNX model powering pause segmentation.");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_SHOBDO_EAR =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_SHOBDO_EAR,
                    "Shobdo Ear FC22 (Bangladeshi Bangla + Banglish)",
                    ENGINE_TYPE_SHOBDO_EAR,
                    24_653_639L,
                    SHOBDO_V2_BASE + "shobdo-ear-fc22-int8.onnx",
                    "67e1f130f4417a85f4e35056cafd88909cab18a5b91abfa2322c40dbc92c08ca",
                    Arrays.asList("shobdo-ear-fc22-int8.onnx", "shobdo-ear-meta.json", "shobdo-ear-kn3-lm.json.gz"),
                    Arrays.asList(
                            new RamblerDirectAsrModelManager.PackFileSpec(
                                    "shobdo-ear-fc22-int8.onnx",
                                    23_306_086L,
                                    SHOBDO_V2_BASE + "shobdo-ear-fc22-int8.onnx",
                                    "67e1f130f4417a85f4e35056cafd88909cab18a5b91abfa2322c40dbc92c08ca"),
                            new RamblerDirectAsrModelManager.PackFileSpec(
                                    "shobdo-ear-meta.json",
                                    25_652L,
                                    SHOBDO_V2_BASE + "shobdo-ear-meta.json",
                                    "a3f263d3f0618f6073ac6d27fc8e0cc236534129a4aae90cf858f6cd1350d1a9"),
                            new RamblerDirectAsrModelManager.PackFileSpec(
                                    "shobdo-ear-kn3-lm.json.gz",
                                    1_321_901L,
                                    SHOBDO_V2_BASE + "shobdo-ear-kn3-lm.json.gz",
                                    "d0853b0999dcc066e7d334859eb04a239d149f3fe04ea8bf7460aa07407a0255")),
                    1000,
                    65,
                    "Recommended default: 24.7 MB Bangladeshi Bangla + Banglish ASR with KN3-LM (~65 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_ZIPFORMER_BN =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_ZIPFORMER_BN,
                    "Zipformer Bangla Streaming (Vosk INT8)",
                    ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER,
                    87_289_525L,
                    SHERPA_ASR_BASE + "sherpa-onnx-streaming-zipformer-bn-vosk-2026-02-09.tar.bz2",
                    "1bc89d81ee33ba7ddef8454736aeeb55e3cc1593274272485c6da342202b4b18",
                    Arrays.asList("encoder.onnx", "decoder.onnx", "joiner.onnx", "tokens.txt"),
                    null,
                    1500,
                    190,
                    "Streaming Bengali Zipformer transducer model (~190 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_PARAKEET_FAST =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_PARAKEET_FAST,
                    "Parakeet TDT-CTC 110M (Fast English INT8)",
                    ENGINE_TYPE_SHERPA_NEMO_CTC,
                    104_337_827L,
                    SHERPA_ASR_BASE + "sherpa-onnx-nemo-parakeet_tdt_ctc_110m-en-36000-int8.tar.bz2",
                    "17f945007b52ccd8b7200ffc7c5652e9e8e961dfdf479cefcabd06cf5703630b",
                    Arrays.asList("model.int8.onnx", "tokens.txt"),
                    null,
                    1500,
                    220,
                    "Ultra-fast NVIDIA Parakeet 110M English INT8 CTC pack (~220 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_HEX_WHISPER_TINY =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_HEX_WHISPER_TINY,
                    "Hex Whisper Tiny Q5_1 (99 Languages)",
                    ENGINE_TYPE_HEX_WHISPER,
                    32_152_673L,
                    HEX_WHISPER_BASE + "ggml-tiny-q5_1.bin",
                    "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7",
                    Collections.singletonList("ggml-tiny-q5_1.bin"),
                    null,
                    1000,
                    110,
                    "32 MB GGML Q5_1 multilingual whisper.cpp model with custom vocab prompts (~110 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_HEX_WHISPER_BASE =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_HEX_WHISPER_BASE,
                    "Hex Whisper Base Q5_1 (99 Languages)",
                    ENGINE_TYPE_HEX_WHISPER,
                    59_707_625L,
                    HEX_WHISPER_BASE + "ggml-base-q5_1.bin",
                    "422f1ae452adef6f30a004d7e5c6a43195e4433bc370bf23fac9cc591f01a898",
                    Collections.singletonList("ggml-base-q5_1.bin"),
                    null,
                    1500,
                    190,
                    "60 MB balanced GGML Q5_1 multilingual whisper.cpp model (~190 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_HEX_WHISPER_SMALL =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_HEX_WHISPER_SMALL,
                    "Hex Whisper Small Q5_1 (High Accuracy, 99 Langs)",
                    ENGINE_TYPE_HEX_WHISPER,
                    190_085_487L,
                    HEX_WHISPER_BASE + "ggml-small-q5_1.bin",
                    "ae85e4a935d7a567bd102fe55afc16bb595bdb618e11b2fc7591bc08120411bb",
                    Collections.singletonList("ggml-small-q5_1.bin"),
                    null,
                    2500,
                    450,
                    "190 MB high-accuracy GGML Q5_1 multilingual whisper.cpp model (~450 MB RAM).");

    private static final RamblerDirectAsrModelManager.ModelPackDescriptor PACK_DESC_WHISPER_TINY =
            new RamblerDirectAsrModelManager.ModelPackDescriptor(
                    PACK_WHISPER_TINY,
                    "Whisper Tiny INT8 (Sherpa Legacy, 99 Languages)",
                    ENGINE_TYPE_SHERPA_WHISPER,
                    116_204_861L,
                    SHERPA_ASR_BASE + "sherpa-onnx-whisper-tiny.tar.bz2",
                    "c46116994e539aa165266d96b325252728429c12535eb9d8b6a2b10f129e66b1",
                    Arrays.asList("tiny-encoder.int8.onnx", "tiny-decoder.int8.onnx", "tiny-tokens.txt"),
                    null,
                    1200,
                    180,
                    "Legacy Sherpa-ONNX INT8 Whisper pack retained for compatibility (~180 MB RAM).");

    private static final List<RamblerDirectAsrModelManager.ModelPackDescriptor> VISIBLE_VOICE_PACKS =
            Collections.unmodifiableList(Arrays.asList(
                    PACK_DESC_SHOBDO_EAR,
                    PACK_DESC_ZIPFORMER_BN,
                    PACK_DESC_PARAKEET_FAST,
                    PACK_DESC_HEX_WHISPER_TINY,
                    PACK_DESC_HEX_WHISPER_BASE,
                    PACK_DESC_HEX_WHISPER_SMALL));

    private static final List<RamblerDirectAsrModelManager.ModelPackDescriptor> OFFLINE_PACKS =
            Collections.unmodifiableList(Arrays.asList(
                    PACK_DESC_SILERO_VAD,
                    PACK_DESC_SHOBDO_EAR,
                    PACK_DESC_ZIPFORMER_BN,
                    PACK_DESC_PARAKEET_FAST,
                    PACK_DESC_HEX_WHISPER_TINY,
                    PACK_DESC_HEX_WHISPER_BASE,
                    PACK_DESC_HEX_WHISPER_SMALL,
                    PACK_DESC_WHISPER_TINY));

    private static final List<RamblerDirectAsrModelManager.ModelPackDescriptor> OFFLINE_TRANSLATE_PACKS =
            Collections.unmodifiableList(Arrays.asList(
                    new RamblerDirectAsrModelManager.ModelPackDescriptor(
                            PACK_NMT_BN_EN,
                            "Offline NMT: Bangla -> English (INT8)",
                            ENGINE_TYPE_ONNX_NMT,
                            176_610_900L,
                            NMT_V1_BASE + "rambler-nmt-bn-en-int8.zip",
                            "57046637ba004c0ec927aef843ec2c170524ed683c16625032f7cd38f06160f4",
                            Arrays.asList("encoder_int8.onnx", "decoder_int8.onnx", "tokenizer.json", "meta.json"),
                            null,
                            1500,
                            160,
                            "Apache-2.0 Helsinki-NLP OPUS-MT INT8 ONNX model translating Bangla -> English offline."),
                    new RamblerDirectAsrModelManager.ModelPackDescriptor(
                            PACK_NMT_EN_BN,
                            "Offline NMT: English -> Bangla (INT8)",
                            ENGINE_TYPE_ONNX_NMT,
                            172_396_005L,
                            NMT_V1_BASE + "rambler-nmt-en-bn-int8.zip",
                            "7b27424f753e56f45c953dad8d9fc7acfcee4232a456d768ce017ad7798faef2",
                            Arrays.asList("encoder_int8.onnx", "decoder_int8.onnx", "tokenizer.json", "meta.json"),
                            null,
                            1500,
                            160,
                            "Apache-2.0 OPUS-MT INT8 ONNX model translating English -> natural Bangla offline."),
                    new RamblerDirectAsrModelManager.ModelPackDescriptor(
                            PACK_NMT_MUL_EN,
                            "Offline NMT: Multilingual -> English (INT8)",
                            ENGINE_TYPE_ONNX_NMT,
                            168_593_566L,
                            NMT_V1_BASE + "rambler-nmt-mul-en-int8.zip",
                            "3d289751f9e58e35d5f55521107dd5232a29bc3ec63a51e8693a894f3518519c",
                            Arrays.asList("encoder_int8.onnx", "decoder_int8.onnx", "tokenizer.json", "meta.json"),
                            null,
                            1500,
                            160,
                            "Apache-2.0 Helsinki-NLP mul->en INT8 ONNX pack (ES, FR, DE, AR, HI, BN, JA, ZH + more -> EN)."),
                    new RamblerDirectAsrModelManager.ModelPackDescriptor(
                            PACK_NMT_EN_MUL,
                            "Offline NMT: English -> 38 Languages (INT8)",
                            ENGINE_TYPE_ONNX_NMT,
                            169_177_288L,
                            NMT_V1_BASE + "rambler-nmt-en-mul-int8.zip",
                            "96ec5bb845cb874ca90ca1a68ff22b6a88acc67726bdb810b7990800459a8af2",
                            Arrays.asList("encoder_int8.onnx", "decoder_int8.onnx", "tokenizer.json", "meta.json"),
                            null,
                            1500,
                            160,
                            "Apache-2.0 Helsinki-NLP en->mul INT8 ONNX pack covering 38 target languages + English pivot.")));

    private RamblerOfflineModelCatalog() {}

    public static List<RamblerDirectAsrModelManager.ModelPackDescriptor> getOfflineVoicePacks() {
        return OFFLINE_PACKS;
    }

    public static List<RamblerDirectAsrModelManager.ModelPackDescriptor> getVisibleOfflineVoicePacks() {
        return VISIBLE_VOICE_PACKS;
    }

    public static boolean isAutoManagedPack(String packId) {
        return packId != null && PACK_SILERO_VAD.equals(packId.trim());
    }

    public static List<RamblerDirectAsrModelManager.ModelPackDescriptor> getOfflineTranslatePacks() {
        return OFFLINE_TRANSLATE_PACKS;
    }

    public static List<RamblerDirectAsrModelManager.ModelPackDescriptor> getAllOfflinePacks() {
        java.util.ArrayList<RamblerDirectAsrModelManager.ModelPackDescriptor> all =
                new java.util.ArrayList<>(OFFLINE_PACKS.size() + OFFLINE_TRANSLATE_PACKS.size());
        all.addAll(OFFLINE_PACKS);
        all.addAll(OFFLINE_TRANSLATE_PACKS);
        return Collections.unmodifiableList(all);
    }

    public static RamblerDirectAsrModelManager.ModelPackDescriptor findPack(String id) {
        if (id == null) return null;
        String needle = id.trim();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : OFFLINE_PACKS) {
            if (p.id.equals(needle)) return p;
        }
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : OFFLINE_TRANSLATE_PACKS) {
            if (p.id.equals(needle)) return p;
        }
        return null;
    }

    public static long queryDeviceTotalRamMb(Context ctx) {
        if (ctx == null) return 0L;
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return 0L;
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return mi.totalMem > 0L ? (mi.totalMem / (1024L * 1024L)) : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static boolean fitsDeviceRam(RamblerDirectAsrModelManager.ModelPackDescriptor pack, long totalRamMb) {
        if (pack == null) return false;
        return totalRamMb <= 0L || pack.minRamMb <= 0 || totalRamMb >= pack.minRamMb;
    }

    /** Resolves which installed pack to run for {@code (engineId, languageCode)}, or {@code null} if none installed. */
    public static RamblerDirectAsrModelManager.ModelPackDescriptor resolveInstalledPackFor(
            Context ctx, String engineId, String languageCode) {
        if (ctx == null) return null;
        String rawEng = engineId == null ? "" : engineId.trim().toLowerCase(Locale.US);
        RamblerDirectAsrModelManager.ModelPackDescriptor directPack = findPack(rawEng);
        if (directPack != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, directPack)) {
            return directPack;
        }
        if ("zipformer_bn".equals(rawEng) || PACK_ZIPFORMER_BN.equals(rawEng)) {
            return firstInstalled(ctx, PACK_ZIPFORMER_BN, PACK_SHOBDO_EAR);
        }
        if (HexOfflineSettings.ENGINE_PARAKEET_TDT.equals(rawEng)
                || "parakeet_fast".equals(rawEng)
                || PACK_PARAKEET_FAST.equals(rawEng)) {
            return firstInstalled(ctx, PACK_PARAKEET_FAST, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY);
        }
        if ("hex_whisper_small".equals(rawEng) || PACK_HEX_WHISPER_SMALL.equals(rawEng)) {
            return firstInstalled(ctx, PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY);
        }
        if (HexOfflineSettings.ENGINE_WHISPER_BASE.equals(rawEng)
                || "hex_whisper_base".equals(rawEng)
                || PACK_HEX_WHISPER_BASE.equals(rawEng)) {
            return firstInstalled(ctx, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_SMALL);
        }
        if ("hex_whisper_tiny".equals(rawEng) || PACK_HEX_WHISPER_TINY.equals(rawEng)) {
            return firstInstalled(ctx, PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_BASE, PACK_WHISPER_TINY);
        }

        String eng = HexOfflineSettings.normalizeEngine(engineId);
        String lang = HexOfflineSettings.normalizeLanguage(languageCode);

        if (HexOfflineSettings.ENGINE_SHOBDO_BANGLA.equals(eng)) {
            return firstInstalled(ctx,
                    PACK_SHOBDO_EAR, PACK_ZIPFORMER_BN,
                    PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY);
        }
        if (HexOfflineSettings.ENGINE_WHISPER_TINY.equals(eng)) {
            return firstInstalled(ctx,
                    PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_SMALL, PACK_WHISPER_TINY);
        }

        // ENGINE_AUTO smart routing based on dictation language
        if ("bn".equals(lang) || lang.startsWith("bn-") || "auto".equals(lang)) {
            return firstInstalled(ctx,
                    PACK_SHOBDO_EAR, PACK_ZIPFORMER_BN,
                    PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY,
                    PACK_WHISPER_TINY, PACK_PARAKEET_FAST);
        }
        if ("en".equals(lang) || lang.startsWith("en-")) {
            return firstInstalled(ctx,
                    PACK_PARAKEET_FAST,
                    PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY,
                    PACK_WHISPER_TINY, PACK_SHOBDO_EAR, PACK_ZIPFORMER_BN);
        }
        return firstInstalled(ctx,
                PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY,
                PACK_WHISPER_TINY, PACK_PARAKEET_FAST, PACK_SHOBDO_EAR, PACK_ZIPFORMER_BN);
    }

    public static RamblerDirectAsrModelManager.ModelPackDescriptor recommendedPackFor(
            String engineId, String languageCode) {
        String rawEng = engineId == null ? "" : engineId.trim().toLowerCase(Locale.US);
        RamblerDirectAsrModelManager.ModelPackDescriptor direct = findPack(rawEng);
        if (direct != null) return direct;
        if ("zipformer_bn".equals(rawEng)) return findPack(PACK_ZIPFORMER_BN);
        if (HexOfflineSettings.ENGINE_PARAKEET_TDT.equals(rawEng) || "parakeet_fast".equals(rawEng)) {
            return findPack(PACK_PARAKEET_FAST);
        }
        if ("hex_whisper_small".equals(rawEng)) return findPack(PACK_HEX_WHISPER_SMALL);
        if (HexOfflineSettings.ENGINE_WHISPER_BASE.equals(rawEng) || "hex_whisper_base".equals(rawEng)) {
            return findPack(PACK_HEX_WHISPER_BASE);
        }

        String eng = HexOfflineSettings.normalizeEngine(engineId);
        String lang = HexOfflineSettings.normalizeLanguage(languageCode);
        if (HexOfflineSettings.ENGINE_SHOBDO_BANGLA.equals(eng)) {
            return findPack(PACK_SHOBDO_EAR);
        }
        if (HexOfflineSettings.ENGINE_WHISPER_TINY.equals(eng)) {
            return findPack(PACK_HEX_WHISPER_TINY);
        }
        if ("bn".equals(lang) || lang.startsWith("bn-")) {
            return findPack(PACK_SHOBDO_EAR);
        }
        if ("en".equals(lang) || lang.startsWith("en-")) {
            return findPack(PACK_PARAKEET_FAST);
        }
        return findPack(PACK_HEX_WHISPER_TINY);
    }

    private static RamblerDirectAsrModelManager.ModelPackDescriptor firstInstalled(Context ctx, String... ids) {
        for (String id : ids) {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = findPack(id);
            if (pack != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, pack)) {
                return pack;
            }
        }
        return null;
    }

    /**
     * Resolves a 1-hop direct or 2-hop English-pivot offline NMT execution plan using installed
     * packs, or an empty list if required packs are absent or target language is unsupported.
     */
    public static List<TranslationHop> resolveTranslationPlan(
            Context ctx, String sourceLang, String targetLang, String sampleText) {
        if (ctx == null) return Collections.emptyList();
        java.util.Set<String> installed = new java.util.HashSet<>();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : OFFLINE_TRANSLATE_PACKS) {
            if (RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) {
                installed.add(p.id);
            }
        }
        return resolveTranslationPlanFromInstalled(installed, sourceLang, targetLang, sampleText);
    }

    static List<TranslationHop> resolveTranslationPlanFromInstalled(
            java.util.Set<String> installedIds, String sourceLang, String targetLang, String sampleText) {
        if (installedIds == null || installedIds.isEmpty()) return Collections.emptyList();
        String src = RamblerVoiceTranslateSettings.normalizeSourceCode(sourceLang);
        String dst = RamblerVoiceTranslateSettings.normalizeTargetCode(targetLang);
        if (src.equals(dst)) return Collections.emptyList();

        if ("auto".equals(src) && sampleText != null && !sampleText.trim().isEmpty()) {
            String detected = RamblerVoiceTranslateEngine.detectScriptHeuristic(sampleText);
            if (detected != null) {
                if (detected.equals(dst)) return Collections.emptyList();
                src = detected;
            }
        }

        if ("en".equals(dst)) {
            String toEnPack = resolveSourceToEnPack(installedIds, src);
            if (toEnPack == null) return Collections.emptyList();
            return Collections.singletonList(new TranslationHop(toEnPack, src, "en"));
        }

        if ("en".equals(src)) {
            String fromEnPack = resolveEnToTargetPack(installedIds, dst);
            if (fromEnPack == null) return Collections.emptyList();
            return Collections.singletonList(new TranslationHop(fromEnPack, "en", dst));
        }

        if ("auto".equals(src)) {
            // Auto without explicit text (e.g. readiness pre-check) or undetected Latin script:
            // allow if direct en->dst exists (for spoken English) or 2-hop mul->en->dst exists.
            String fromEnPack = resolveEnToTargetPack(installedIds, dst);
            if (fromEnPack == null) return Collections.emptyList();
            if (sampleText == null || sampleText.trim().isEmpty()) {
                return Collections.singletonList(new TranslationHop(fromEnPack, "en", dst));
            }
            if (installedIds.contains(PACK_NMT_MUL_EN)) {
                return Arrays.asList(
                        new TranslationHop(PACK_NMT_MUL_EN, "auto", "en"),
                        new TranslationHop(fromEnPack, "en", dst));
            }
            return Collections.singletonList(new TranslationHop(fromEnPack, "en", dst));
        }

        // 2-hop English pivot: src -> en -> dst
        String hop1 = resolveSourceToEnPack(installedIds, src);
        String hop2 = resolveEnToTargetPack(installedIds, dst);
        if (hop1 == null || hop2 == null) return Collections.emptyList();
        return Arrays.asList(
                new TranslationHop(hop1, src, "en"),
                new TranslationHop(hop2, "en", dst));
    }

    public static List<RamblerDirectAsrModelManager.ModelPackDescriptor> recommendedTranslatePacksFor(
            String sourceLang, String targetLang) {
        String src = RamblerVoiceTranslateSettings.normalizeSourceCode(sourceLang);
        String dst = RamblerVoiceTranslateSettings.normalizeTargetCode(targetLang);
        if (src.equals(dst)) return Collections.emptyList();
        java.util.ArrayList<RamblerDirectAsrModelManager.ModelPackDescriptor> out = new java.util.ArrayList<>(2);
        if ("en".equals(dst)) {
            RamblerDirectAsrModelManager.ModelPackDescriptor p =
                    findPack("bn".equals(src) ? PACK_NMT_BN_EN : PACK_NMT_MUL_EN);
            if (p != null) out.add(p);
            return out;
        }
        if ("en".equals(src) || "auto".equals(src)) {
            if (!"en".equals(src) && !"bn".equals(dst)) {
                RamblerDirectAsrModelManager.ModelPackDescriptor p1 = findPack(PACK_NMT_MUL_EN);
                if (p1 != null) out.add(p1);
            }
            if ("bn".equals(dst)) {
                RamblerDirectAsrModelManager.ModelPackDescriptor p = findPack(PACK_NMT_EN_BN);
                if (p != null) out.add(p);
            } else if (EN_MUL_SUPPORTED_TARGETS.contains(dst)) {
                RamblerDirectAsrModelManager.ModelPackDescriptor p = findPack(PACK_NMT_EN_MUL);
                if (p != null) out.add(p);
            }
            return out;
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor hop1 =
                findPack("bn".equals(src) ? PACK_NMT_BN_EN : PACK_NMT_MUL_EN);
        RamblerDirectAsrModelManager.ModelPackDescriptor hop2 =
                "bn".equals(dst) ? findPack(PACK_NMT_EN_BN)
                        : (EN_MUL_SUPPORTED_TARGETS.contains(dst) ? findPack(PACK_NMT_EN_MUL) : null);
        if (hop1 != null && hop2 != null) {
            out.add(hop1);
            out.add(hop2);
        }
        return out;
    }

    private static String resolveSourceToEnPack(java.util.Set<String> installedIds, String src) {
        if ("bn".equals(src)) {
            if (installedIds.contains(PACK_NMT_BN_EN)) return PACK_NMT_BN_EN;
            return installedIds.contains(PACK_NMT_MUL_EN) ? PACK_NMT_MUL_EN : null;
        }
        if ("auto".equals(src)) {
            if (installedIds.contains(PACK_NMT_MUL_EN)) return PACK_NMT_MUL_EN;
            return installedIds.contains(PACK_NMT_BN_EN) ? PACK_NMT_BN_EN : null;
        }
        return installedIds.contains(PACK_NMT_MUL_EN) ? PACK_NMT_MUL_EN : null;
    }

    private static String resolveEnToTargetPack(java.util.Set<String> installedIds, String dst) {
        if ("bn".equals(dst)) {
            if (installedIds.contains(PACK_NMT_EN_BN)) return PACK_NMT_EN_BN;
            return installedIds.contains(PACK_NMT_EN_MUL) ? PACK_NMT_EN_MUL : null;
        }
        if (EN_MUL_SUPPORTED_TARGETS.contains(dst) && installedIds.contains(PACK_NMT_EN_MUL)) {
            return PACK_NMT_EN_MUL;
        }
        return null;
    }
}
