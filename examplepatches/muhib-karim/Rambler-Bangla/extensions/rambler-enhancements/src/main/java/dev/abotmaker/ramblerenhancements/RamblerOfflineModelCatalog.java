/*
 * Pinned catalog of verified on-device ASR, VAD & repair model packs (Apache-2.0 / MIT / CC-BY-4.0).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.ActivityManager;
import android.content.Context;
import dev.abotmaker.ramblerenhancements.RamblerDirectAsrModelManager.*;
import java.util.*;

/** Curated offline speech & NMT model catalog. */
public final class RamblerOfflineModelCatalog {
    public static final String PACK_SILERO_VAD = "silero-vad-int8",
            PACK_TINYASR_VAD = "tinyasr-silero-vad-fp32",
            PACK_TINYASR_BN = "tinyasr-bn-int4",
            PACK_SHOBDO_EAR = "shobdo-ear-fc22-int8",
            PACK_SHOBDO_SENSE = "shobdo-sense-v2-int8", PACK_ZIPFORMER_BN = "zipformer-bn-vosk-int8",
            PACK_ZIPFORMER_BN_V2 = "zipformer-bn-v2-int8",
            PACK_PARAKEET_FAST = "parakeet-tdt-ctc-110m-en-int8", PACK_PARAKEET_BEST = "parakeet-tdt-0.6b-v2-en-int8",
            PACK_PARAKEET_MULTI = "parakeet-tdt-0.6b-v3-multi-int8", PACK_SENSEVOICE = "sensevoice-multi-int8",
            PACK_WHISPER_TINY = "whisper-tiny-multi-int8", PACK_WHISPER_BASE = "whisper-base-multi-int8",
            PACK_HEX_WHISPER_TINY = "hex-whisper-tiny-q5_1", PACK_HEX_WHISPER_BASE = "hex-whisper-base-q5_1",
            PACK_HEX_WHISPER_SMALL = "hex-whisper-small-q5_1",
            PACK_LLM_QWEN3_06B = "bangla-llm-qwen3-0.6b-q4km",
            PACK_LLM_QWEN3_17B = "bangla-llm-qwen3-1.7b-q4km",
            PACK_NMT_BN_EN = "nmt-bn-en-int8", PACK_NMT_EN_BN = "nmt-en-bn-int8",
            PACK_NMT_MUL_EN = "nmt-mul-en-int8", PACK_NMT_EN_MUL = "nmt-en-mul-int8",
            ENGINE_TYPE_VAD = "silero_vad_onnx", ENGINE_TYPE_TINYASR = "tinyasr_tzf", ENGINE_TYPE_SHOBDO_EAR = "shobdo_ear_ort",
            ENGINE_TYPE_SHOBDO_SENSE = "shobdo_sense_ort", ENGINE_TYPE_SHERPA_NEMO_CTC = "sherpa_nemo_ctc",
            ENGINE_TYPE_SHERPA_NEMO_TRANSDUCER = "sherpa_nemo_transducer",
            ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER = "sherpa_offline_transducer",
            ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER = "sherpa_online_transducer",
            ENGINE_TYPE_SHERPA_SENSEVOICE = "sherpa_sensevoice", ENGINE_TYPE_SHERPA_WHISPER = "sherpa_whisper",
            ENGINE_TYPE_HEX_WHISPER = "hex_whisper_cpp", ENGINE_TYPE_HEX_LLM = "hex_llama_cpp",
            ENGINE_TYPE_ONNX_NMT = "onnx_nmt_translate";

    private static final String SHOBDO_V2_BASE = "https://github.com/muhib-karim/shobdo/releases/download/v2.0.0/",
            TINYASR_HF_BASE = "https://huggingface.co/TelegramMessenger/TinyASR/resolve/0b8ad96c026b90e3d47e20fa2b3d7b0c87a68239/",
            SHERPA_ASR_BASE = "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/",
            SAYEDSHAUN_ZIPFORMER_BASE = "https://huggingface.co/SayedShaun/bangla-zipformer-onnx/resolve/d3698b7410692c27d99592235fca2bfa824d0940/",
            HEX_WHISPER_BASE = "https://huggingface.co/ggerganov/whisper.cpp/resolve/5359861c739e955e79d9a303bcbc70fb988958b1/",
            NMT_V1_BASE = "https://github.com/muhib-karim/Rambler-Bangla/releases/download/offline-nmt-models-v1/";

    /** Verified target ISO-639-1 codes supported directly by {@link #PACK_NMT_EN_MUL} via {@code >>iso3<<} prefix tokens. */
    public static final Set<String> EN_MUL_SUPPORTED_TARGETS = Set.of(
            "af,ar,bn,ca,cs,da,de,el,es,fa,fi,fr,gu,he,hi,hu,id,it,ja,mr,ms,nl,no,pa,pl,pt,ro,ru,si,sv,ta,te,th,tr,uk,ur,vi,zh".split(","));

    public static final class TranslationHop {
        public final String packId, sourceLang, targetLang;
        public TranslationHop(String p, String s, String t) { packId = p; sourceLang = s; targetLang = t; }
    }

    private static ModelPackDescriptor pack(String id, String name, String et, long sz, String url, String sha,
            String filesCsv, List<PackFileSpec> specs, int srOrMs, int minRam, String desc) {
        return new ModelPackDescriptor(id, name, et, sz, url, sha, Arrays.asList(filesCsv.split(",")), specs, srOrMs, minRam, desc);
    }
    private static ModelPackDescriptor nmt(String id, String name, long sz, String zip, String sha, String desc) {
        return pack(id, name, ENGINE_TYPE_ONNX_NMT, sz, NMT_V1_BASE + zip, sha, "encoder_int8.onnx,decoder_int8.onnx,tokenizer.json,meta.json", null, 1500, 160, desc);
    }

    private static final ModelPackDescriptor PACK_DESC_SILERO_VAD = pack(PACK_SILERO_VAD, "Silero VAD (INT8, Humming Pause Detector)", ENGINE_TYPE_VAD, 212_860L,
            SHERPA_ASR_BASE + "silero_vad.int8.onnx", "c36d490aff5ab924ca6c7aeec4d8f6bd3d22db6fa17611b9c5b17eae58ac3a20",
            "silero_vad.int8.onnx", null, 512, 16, "213 KB auto-managed Silero VAD ONNX model powering pause segmentation.");
    private static final ModelPackDescriptor PACK_DESC_TINYASR_VAD = pack(PACK_TINYASR_VAD, "Silero VAD (TinyASR v5/v6)", ENGINE_TYPE_VAD, 1_936_861L,
            TINYASR_HF_BASE + "models/silero_vad.onnx.gz", "4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13",
            "silero_vad.onnx", null, 512, 16, "1.9 MB auto-managed Silero VAD v5/v6 model powering TinyASR speech segmentation.");
    private static final ModelPackDescriptor PACK_DESC_TINYASR_BN = pack(PACK_TINYASR_BN, "TinyASR Bangla", ENGINE_TYPE_TINYASR, 35_834_382L,
            TINYASR_HF_BASE + "models/bn.tzf.gz", "acf676cdf33b97072f83224a5af7af105f1a4d86d7e448b6a4afc5d387cba791",
            "bn.tzf", null, 1000, 160, "Recommended \u00B7 Fast, accurate Bangla + English Mix in one 34 MB INT4 model (~120 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_SHOBDO_EAR = pack(PACK_SHOBDO_EAR, "Shobdo Ear FC22 (Bangladeshi Bangla + Banglish)", ENGINE_TYPE_SHOBDO_EAR,
            24_653_639L, SHOBDO_V2_BASE + "shobdo-ear-fc22-int8.onnx", "67e1f130f4417a85f4e35056cafd88909cab18a5b91abfa2322c40dbc92c08ca",
            "shobdo-ear-fc22-int8.onnx,shobdo-ear-meta.json,shobdo-ear-kn3-lm.json.gz", Arrays.asList(
                    new PackFileSpec("shobdo-ear-fc22-int8.onnx", 23_306_086L, SHOBDO_V2_BASE + "shobdo-ear-fc22-int8.onnx", "67e1f130f4417a85f4e35056cafd88909cab18a5b91abfa2322c40dbc92c08ca"),
                    new PackFileSpec("shobdo-ear-meta.json", 25_652L, SHOBDO_V2_BASE + "shobdo-ear-meta.json", "a3f263d3f0618f6073ac6d27fc8e0cc236534129a4aae90cf858f6cd1350d1a9"),
                    new PackFileSpec("shobdo-ear-kn3-lm.json.gz", 1_321_901L, SHOBDO_V2_BASE + "shobdo-ear-kn3-lm.json.gz", "d0853b0999dcc066e7d334859eb04a239d149f3fe04ea8bf7460aa07407a0255")),
            1000, 65, "Recommended default: 24.7 MB Bangladeshi Bangla + Banglish ASR with KN3-LM (~65 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_ZIPFORMER_BN_V2 = pack(PACK_ZIPFORMER_BN_V2, "Zipformer Bangla", ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER,
            73_635_073L, SAYEDSHAUN_ZIPFORMER_BASE + "int8/encoder.onnx", "43d5bdfc8e956c8137b8652fca347a4deb8ae6742cc0a2840db47c02a5c4cd4a",
            "encoder.onnx,decoder.onnx,joiner.onnx,tokens.txt", Arrays.asList(
                    new PackFileSpec("encoder.onnx", 72_828_389L, SAYEDSHAUN_ZIPFORMER_BASE + "int8/encoder.onnx", "43d5bdfc8e956c8137b8652fca347a4deb8ae6742cc0a2840db47c02a5c4cd4a"),
                    new PackFileSpec("decoder.onnx", 540_689L, SAYEDSHAUN_ZIPFORMER_BASE + "int8/decoder.onnx", "a183a765346a050c8577dc947cb96e69beecb8a83a73ebef48ad0cdd387e18df"),
                    new PackFileSpec("joiner.onnx", 259_417L, SAYEDSHAUN_ZIPFORMER_BASE + "int8/joiner.onnx", "bd9d5b3a02b0550fc09e55f222dce6ac72d38396b5c5087c462d67d0cb840fb4"),
                    new PackFileSpec("tokens.txt", 6_578L, SAYEDSHAUN_ZIPFORMER_BASE + "tokens.txt", "8edb5b3ef2587207c86cc3966f3f729ec3845250d3b040e5ba916ce935fcae2b")),
            1200, 320, "Best for Bangla \u00B7 1,200h HD non-streaming Bangla ASR with automatic punctuation (~310 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_ZIPFORMER_BN = pack(PACK_ZIPFORMER_BN, "Zipformer Bangla (Legacy Streaming)", ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER,
            87_289_525L, SHERPA_ASR_BASE + "sherpa-onnx-streaming-zipformer-bn-vosk-2026-02-09.tar.bz2", "1bc89d81ee33ba7ddef8454736aeeb55e3cc1593274272485c6da342202b4b18",
            "encoder.onnx,decoder.onnx,joiner.onnx,tokens.txt", null, 1500, 190, "Legacy streaming Bengali speech pack retained for v42 compatibility (~190 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_PARAKEET_FAST = pack(PACK_PARAKEET_FAST, "Parakeet English", ENGINE_TYPE_SHERPA_NEMO_CTC,
            104_337_827L, SHERPA_ASR_BASE + "sherpa-onnx-nemo-parakeet_tdt_ctc_110m-en-36000-int8.tar.bz2", "17f945007b52ccd8b7200ffc7c5652e9e8e961dfdf479cefcabd06cf5703630b",
            "model.int8.onnx,tokens.txt", null, 1500, 220, "Best for English \u00B7 Fast, accurate NVIDIA NeMo (~220 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_HEX_WHISPER_TINY = pack(PACK_HEX_WHISPER_TINY, "Hex Whisper Tiny Q5_1 (99 Languages)", ENGINE_TYPE_HEX_WHISPER,
            32_152_673L, HEX_WHISPER_BASE + "ggml-tiny-q5_1.bin", "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7",
            "ggml-tiny-q5_1.bin", null, 1000, 110, "32 MB GGML Q5_1 multilingual whisper.cpp model with custom vocab prompts (~110 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_HEX_WHISPER_BASE = pack(PACK_HEX_WHISPER_BASE, "Hex Whisper Base Q5_1 (99 Languages)", ENGINE_TYPE_HEX_WHISPER,
            59_707_625L, HEX_WHISPER_BASE + "ggml-base-q5_1.bin", "422f1ae452adef6f30a004d7e5c6a43195e4433bc370bf23fac9cc591f01a898",
            "ggml-base-q5_1.bin", null, 1500, 190, "60 MB balanced GGML Q5_1 multilingual whisper.cpp model (~190 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_HEX_WHISPER_SMALL = pack(PACK_HEX_WHISPER_SMALL, "Whisper Small (99 Languages)", ENGINE_TYPE_HEX_WHISPER,
            190_085_487L, HEX_WHISPER_BASE + "ggml-small-q5_1.bin", "ae85e4a935d7a567bd102fe55afc16bb595bdb618e11b2fc7591bc08120411bb",
            "ggml-small-q5_1.bin", null, 2500, 450, "Global languages \u00B7 English, Spanish, Arabic, Hindi, French & 90+ more (~450 MB RAM).");
    private static final ModelPackDescriptor PACK_DESC_WHISPER_TINY = pack(PACK_WHISPER_TINY, "Whisper Tiny INT8 (Sherpa Legacy, 99 Languages)", ENGINE_TYPE_SHERPA_WHISPER,
            116_204_861L, SHERPA_ASR_BASE + "sherpa-onnx-whisper-tiny.tar.bz2", "c46116994e539aa165266d96b325252728429c12535eb9d8b6a2b10f129e66b1",
            "tiny-encoder.int8.onnx,tiny-decoder.int8.onnx,tiny-tokens.txt", null, 1200, 180, "Legacy Sherpa-ONNX INT8 Whisper pack retained for compatibility (~180 MB RAM).");

    private static final ModelPackDescriptor PACK_DESC_LLM_QWEN3_06B = pack(PACK_LLM_QWEN3_06B, "Qwen3 0.6B Bangla Mini (Fast \u00B7 378 MB)", ENGINE_TYPE_HEX_LLM,
            396_705_472L, "https://huggingface.co/unsloth/Qwen3-0.6B-GGUF/resolve/50968a4468ef4233ed78cd7c3de230dd1d61a56b/Qwen3-0.6B-Q4_K_M.gguf",
            "ac2d97712095a558e31573f62f466a3f9d93990898b0ec79d7c974c1780d524a",
            "Qwen3-0.6B-Q4_K_M.gguf", null, 2048, 900,
            "Fast opt-in Apache-2.0 Q4_K_M neural Bangla LLM for rewrite, summarize & replies (~900 MB runtime RAM).");
    private static final ModelPackDescriptor PACK_DESC_LLM_QWEN3_17B = pack(PACK_LLM_QWEN3_17B, "Qwen3 1.7B Bangla Plus (Best \u00B7 1.03 GB)", ENGINE_TYPE_HEX_LLM,
            1_107_409_472L, "https://huggingface.co/unsloth/Qwen3-1.7B-GGUF/resolve/d7f544eead698dbd1f15126ef60b45a1e1933222/Qwen3-1.7B-Q4_K_M.gguf",
            "b139949c5bd74937ad8ed8c8cf3d9ffb1e99c866c823204dc42c0d91fa181897",
            "Qwen3-1.7B-Q4_K_M.gguf", null, 4096, 2000,
            "Higher-fluency opt-in Apache-2.0 Q4_K_M neural Bangla LLM (~2.0 GB runtime RAM).");

    private static final List<ModelPackDescriptor> VISIBLE_VOICE_PACKS = List.of(
            PACK_DESC_TINYASR_BN, PACK_DESC_PARAKEET_FAST, PACK_DESC_HEX_WHISPER_SMALL);
    private static final List<ModelPackDescriptor> OFFLINE_PACKS = List.of(
            PACK_DESC_SILERO_VAD, PACK_DESC_TINYASR_VAD, PACK_DESC_TINYASR_BN, PACK_DESC_SHOBDO_EAR, PACK_DESC_ZIPFORMER_BN_V2, PACK_DESC_ZIPFORMER_BN, PACK_DESC_PARAKEET_FAST,
            PACK_DESC_HEX_WHISPER_TINY, PACK_DESC_HEX_WHISPER_BASE, PACK_DESC_HEX_WHISPER_SMALL, PACK_DESC_WHISPER_TINY);
    private static final List<ModelPackDescriptor> OFFLINE_LLM_PACKS = List.of(
            PACK_DESC_LLM_QWEN3_06B, PACK_DESC_LLM_QWEN3_17B);
    private static final List<ModelPackDescriptor> OFFLINE_TRANSLATE_PACKS = List.of(
            nmt(PACK_NMT_BN_EN, "Offline NMT: Bangla -> English (INT8)", 176_610_900L, "rambler-nmt-bn-en-int8.zip",
                    "57046637ba004c0ec927aef843ec2c170524ed683c16625032f7cd38f06160f4", "Apache-2.0 Helsinki-NLP OPUS-MT INT8 ONNX model translating Bangla -> English offline."),
            nmt(PACK_NMT_EN_BN, "Offline NMT: English -> Bangla (INT8)", 172_396_005L, "rambler-nmt-en-bn-int8.zip",
                    "7b27424f753e56f45c953dad8d9fc7acfcee4232a456d768ce017ad7798faef2", "Apache-2.0 OPUS-MT INT8 ONNX model translating English -> natural Bangla offline."),
            nmt(PACK_NMT_MUL_EN, "Offline NMT: Multilingual -> English (INT8)", 168_593_566L, "rambler-nmt-mul-en-int8.zip",
                    "3d289751f9e58e35d5f55521107dd5232a29bc3ec63a51e8693a894f3518519c", "Apache-2.0 Helsinki-NLP mul->en INT8 ONNX pack (ES, FR, DE, AR, HI, BN, JA, ZH + more -> EN)."),
            nmt(PACK_NMT_EN_MUL, "Offline NMT: English -> 38 Languages (INT8)", 169_177_288L, "rambler-nmt-en-mul-int8.zip",
                    "96ec5bb845cb874ca90ca1a68ff22b6a88acc67726bdb810b7990800459a8af2", "Apache-2.0 Helsinki-NLP en->mul INT8 ONNX pack covering 38 target languages + English pivot."));

    private RamblerOfflineModelCatalog() {}

    public static List<ModelPackDescriptor> getOfflineVoicePacks() { return OFFLINE_PACKS; }
    public static List<ModelPackDescriptor> getVisibleOfflineVoicePacks() { return VISIBLE_VOICE_PACKS; }
    public static List<ModelPackDescriptor> getOfflineTranslatePacks() { return OFFLINE_TRANSLATE_PACKS; }
    public static List<ModelPackDescriptor> getOfflineLlmPacks() { return OFFLINE_LLM_PACKS; }
    public static boolean isAutoManagedPack(String id) {
        if (id == null) return false;
        String t = id.trim();
        return PACK_SILERO_VAD.equals(t) || PACK_TINYASR_VAD.equals(t);
    }

    public static List<ModelPackDescriptor> getAllOfflinePacks() {
        ArrayList<ModelPackDescriptor> all = new ArrayList<>(OFFLINE_PACKS.size() + OFFLINE_TRANSLATE_PACKS.size() + OFFLINE_LLM_PACKS.size());
        all.addAll(OFFLINE_PACKS); all.addAll(OFFLINE_TRANSLATE_PACKS); all.addAll(OFFLINE_LLM_PACKS);
        return Collections.unmodifiableList(all);
    }

    public static ModelPackDescriptor findPack(String id) {
        if (id == null) return null; String needle = id.trim();
        for (ModelPackDescriptor p : OFFLINE_PACKS) if (p.id.equals(needle)) return p;
        for (ModelPackDescriptor p : OFFLINE_TRANSLATE_PACKS) if (p.id.equals(needle)) return p;
        for (ModelPackDescriptor p : OFFLINE_LLM_PACKS) if (p.id.equals(needle)) return p;
        return null;
    }

    /** Resolves an installed opt-in GGUF LLM pack (preferredId, then 1.7B, then 0.6B), or {@code null}. */
    public static ModelPackDescriptor resolveInstalledLlmPack(Context ctx, String preferredId) {
        if (ctx == null) return null;
        for (String id : new String[]{preferredId, PACK_LLM_QWEN3_17B, PACK_LLM_QWEN3_06B}) {
            if (id == null || id.trim().isEmpty()) continue;
            ModelPackDescriptor p = findPack(id);
            if (p != null && ENGINE_TYPE_HEX_LLM.equals(p.engineType) && RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) return p;
        }
        return null;
    }

    public static long queryDeviceTotalRamMb(Context ctx) {
        if (ctx == null) return 0L;
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE); if (am == null) return 0L;
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
            return mi.totalMem > 0L ? (mi.totalMem / (1024L * 1024L)) : 0L;
        } catch (Throwable ignored) { return 0L; }
    }

    public static boolean fitsDeviceRam(ModelPackDescriptor p, long totalRamMb) {
        return p != null && (totalRamMb <= 0L || p.minRamMb <= 0 || totalRamMb >= p.minRamMb);
    }

    public static boolean supportsStreamingPartials(ModelPackDescriptor pack) {
        if (pack == null) return false;
        return ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER.equals(pack.engineType)
                || ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER.equals(pack.engineType)
                || ENGINE_TYPE_SHERPA_NEMO_CTC.equals(pack.engineType)
                || ENGINE_TYPE_SHOBDO_EAR.equals(pack.engineType)
                || ENGINE_TYPE_TINYASR.equals(pack.engineType);
    }

    private static String[] packCandidates(String engineId, String langCode, boolean autoPrefersBn) {
        String rawEng = engineId == null ? "" : engineId.trim().toLowerCase(Locale.US);
        if (HexOfflineSettings.ENGINE_TINYASR_BN.equals(rawEng) || "tinyasr".equals(rawEng) || PACK_TINYASR_BN.equals(rawEng))
            return new String[] {PACK_TINYASR_BN, PACK_ZIPFORMER_BN_V2, PACK_ZIPFORMER_BN, PACK_SHOBDO_EAR};
        if ("zipformer_bn".equals(rawEng) || PACK_ZIPFORMER_BN_V2.equals(rawEng)) return new String[] {PACK_ZIPFORMER_BN_V2, PACK_TINYASR_BN, PACK_ZIPFORMER_BN, PACK_SHOBDO_EAR};
        if (PACK_ZIPFORMER_BN.equals(rawEng)) return new String[] {PACK_ZIPFORMER_BN, PACK_ZIPFORMER_BN_V2, PACK_TINYASR_BN, PACK_SHOBDO_EAR};
        if (HexOfflineSettings.ENGINE_PARAKEET_TDT.equals(rawEng) || "parakeet_fast".equals(rawEng) || PACK_PARAKEET_FAST.equals(rawEng))
            return new String[] {PACK_PARAKEET_FAST, PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY};
        if ("hex_whisper_small".equals(rawEng) || PACK_HEX_WHISPER_SMALL.equals(rawEng)) return new String[] {PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY};
        if (HexOfflineSettings.ENGINE_WHISPER_BASE.equals(rawEng) || "hex_whisper_base".equals(rawEng) || PACK_HEX_WHISPER_BASE.equals(rawEng))
            return new String[] {PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_SMALL};
        if ("hex_whisper_tiny".equals(rawEng) || PACK_HEX_WHISPER_TINY.equals(rawEng)) return new String[] {PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_BASE, PACK_WHISPER_TINY};
        String eng = HexOfflineSettings.normalizeEngine(engineId), lang = HexOfflineSettings.normalizeLanguage(langCode);
        if (HexOfflineSettings.ENGINE_SHOBDO_BANGLA.equals(eng))
            return new String[] {PACK_SHOBDO_EAR, PACK_TINYASR_BN, PACK_ZIPFORMER_BN_V2, PACK_ZIPFORMER_BN, PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY};
        if (HexOfflineSettings.ENGINE_HEX_WHISPER_TINY.equals(eng) || HexOfflineSettings.ENGINE_WHISPER_TINY.equals(eng))
            return new String[] {PACK_HEX_WHISPER_TINY, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_SMALL, PACK_WHISPER_TINY};
        if ("bn".equals(lang) || lang.startsWith("bn-"))
            return new String[] {PACK_TINYASR_BN, PACK_ZIPFORMER_BN_V2, PACK_ZIPFORMER_BN, PACK_SHOBDO_EAR, PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY};
        if ("en".equals(lang) || lang.startsWith("en-"))
            return new String[] {PACK_PARAKEET_FAST, PACK_TINYASR_BN, PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY};
        if ("auto".equals(lang))
            return new String[] {PACK_TINYASR_BN, PACK_ZIPFORMER_BN_V2, PACK_PARAKEET_FAST, PACK_HEX_WHISPER_SMALL, PACK_ZIPFORMER_BN, PACK_SHOBDO_EAR, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY};
        return new String[] {PACK_HEX_WHISPER_SMALL, PACK_HEX_WHISPER_BASE, PACK_HEX_WHISPER_TINY, PACK_WHISPER_TINY};
    }

    /** Resolves which installed pack to run for {@code (engineId, languageCode)}, or {@code null} if none installed. */
    public static ModelPackDescriptor resolveInstalledPackFor(Context ctx, String engineId, String langCode) {
        if (ctx == null) return null;
        String raw = engineId == null ? "" : engineId.trim().toLowerCase(Locale.US);
        ModelPackDescriptor direct = findPack(raw);
        if (direct != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, direct)) return direct;
        for (String id : packCandidates(engineId, langCode, true)) {
            ModelPackDescriptor p = findPack(id);
            if (p != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) return p;
        }
        return null;
    }

    public static ModelPackDescriptor recommendedPackFor(String engineId, String langCode) {
        String rawEng = engineId == null ? "" : engineId.trim().toLowerCase(Locale.US);
        ModelPackDescriptor direct = findPack(rawEng);
        if (direct != null) return direct;
        if (HexOfflineSettings.ENGINE_AUTO.equals(HexOfflineSettings.normalizeEngine(engineId))
                && "auto".equals(HexOfflineSettings.normalizeLanguage(langCode))) return findPack(PACK_HEX_WHISPER_SMALL);
        return findPack(packCandidates(engineId, langCode, false)[0]);
    }

    /** Resolves a 1-hop direct or 2-hop English-pivot offline NMT plan using installed packs. */
    public static List<TranslationHop> resolveTranslationPlan(Context ctx, String src, String dst, String sample) {
        if (ctx == null) return Collections.emptyList();
        Set<String> inst = new HashSet<>();
        for (ModelPackDescriptor p : OFFLINE_TRANSLATE_PACKS) if (RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) inst.add(p.id);
        return resolveTranslationPlanFromInstalled(inst, src, dst, sample);
    }

    static List<TranslationHop> resolveTranslationPlanFromInstalled(Set<String> inst, String srcLang, String dstLang, String sample) {
        if (inst == null || inst.isEmpty()) return Collections.emptyList();
        String src = RamblerVoiceTranslateSettings.normalizeSourceCode(srcLang), dst = RamblerVoiceTranslateSettings.normalizeTargetCode(dstLang);
        if (src.equals(dst)) return Collections.emptyList();
        if ("auto".equals(src) && sample != null && !sample.trim().isEmpty()) {
            String det = RamblerVoiceTranslateEngine.detectScriptHeuristic(sample);
            if (det != null) { if (det.equals(dst)) return Collections.emptyList(); src = det; }
        }
        if ("en".equals(dst)) {
            String p = pickFirst(inst, "bn".equals(src) ? PACK_NMT_BN_EN : PACK_NMT_MUL_EN, "bn".equals(src) ? PACK_NMT_MUL_EN : ("auto".equals(src) ? PACK_NMT_BN_EN : null));
            return p == null ? Collections.emptyList() : Collections.singletonList(new TranslationHop(p, src, "en"));
        }
        if ("en".equals(src)) {
            String p = resolveEnToTarget(inst, dst);
            return p == null ? Collections.emptyList() : Collections.singletonList(new TranslationHop(p, "en", dst));
        }
        if ("auto".equals(src)) {
            String fromEn = resolveEnToTarget(inst, dst);
            if (fromEn == null) return Collections.emptyList();
            return (sample != null && !sample.trim().isEmpty() && inst.contains(PACK_NMT_MUL_EN))
                    ? Arrays.asList(new TranslationHop(PACK_NMT_MUL_EN, "auto", "en"), new TranslationHop(fromEn, "en", dst))
                    : Collections.singletonList(new TranslationHop(fromEn, "en", dst));
        }
        String h1 = pickFirst(inst, "bn".equals(src) ? PACK_NMT_BN_EN : PACK_NMT_MUL_EN, "bn".equals(src) ? PACK_NMT_MUL_EN : null), h2 = resolveEnToTarget(inst, dst);
        return (h1 == null || h2 == null) ? Collections.emptyList() : Arrays.asList(new TranslationHop(h1, src, "en"), new TranslationHop(h2, "en", dst));
    }

    public static List<ModelPackDescriptor> recommendedTranslatePacksFor(String srcLang, String dstLang) {
        String src = RamblerVoiceTranslateSettings.normalizeSourceCode(srcLang), dst = RamblerVoiceTranslateSettings.normalizeTargetCode(dstLang);
        if (src.equals(dst)) return Collections.emptyList();
        String id1 = ("en".equals(dst) || (!"en".equals(src) && !"auto".equals(src))) ? ("bn".equals(src) ? PACK_NMT_BN_EN : PACK_NMT_MUL_EN)
                : ("auto".equals(src) && !"bn".equals(dst) ? PACK_NMT_MUL_EN : null);
        String id2 = "en".equals(dst) ? null : ("bn".equals(dst) ? PACK_NMT_EN_BN : (EN_MUL_SUPPORTED_TARGETS.contains(dst) ? PACK_NMT_EN_MUL : null));
        if (!"en".equals(src) && !"auto".equals(src) && !"en".equals(dst) && (id1 == null || id2 == null)) return Collections.emptyList();
        ArrayList<ModelPackDescriptor> out = new ArrayList<>(2);
        for (String id : new String[] {id1, id2}) { ModelPackDescriptor p = findPack(id); if (p != null) out.add(p); }
        return out;
    }

    private static String pickFirst(Set<String> inst, String a, String b) { return (a != null && inst.contains(a)) ? a : ((b != null && inst.contains(b)) ? b : null); }
    private static String resolveEnToTarget(Set<String> inst, String dst) {
        return "bn".equals(dst) ? pickFirst(inst, PACK_NMT_EN_BN, PACK_NMT_EN_MUL)
                : ((EN_MUL_SUPPORTED_TARGETS.contains(dst) && inst.contains(PACK_NMT_EN_MUL)) ? PACK_NMT_EN_MUL : null);
    }
}
