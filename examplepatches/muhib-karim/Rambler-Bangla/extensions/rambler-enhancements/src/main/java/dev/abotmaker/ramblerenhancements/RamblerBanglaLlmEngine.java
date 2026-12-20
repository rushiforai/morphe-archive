/*
 * Lifecycle-managed on-device Bangla LLM engine wrapping RamblerHexLlmNative (libhexllm.so).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.regex.Pattern;

/** Thread-safe ChatML wrapper around {@link RamblerHexLlmNative} for isolated {@code :offline_voice} execution. */
public final class RamblerBanglaLlmEngine implements Closeable {
    static final int DEFAULT_N_CTX = 2048;
    private static final int MAX_GEN_TOKENS = 512;
    private static final String[] STOP_SEQUENCES = new String[] {
        "<|im_end|>", "<|endoftext|>", "<|im_start|>"
    };

    private static final Pattern THINK_BLOCK_RE = Pattern.compile("(?is)<think>.*?</think>");
    private static final Pattern THINK_UNCLOSED_RE = Pattern.compile("(?is)<think>.*$");
    private static final Pattern SPECIAL_MARKER_RE = Pattern.compile("<\\|[^|>]{1,48}\\|>");
    private static final Pattern LEADING_ROLE_RE = Pattern.compile("(?i)^assistant\\s*(?:\\n|:)\\s*");
    private static final Pattern LEADING_OUTPUT_PREFIX_RE = Pattern.compile("^(?:আউটপুট|উত্তর)\\s*:\\s*");
    private static final Pattern TRAILING_COMMENTARY_RE = Pattern.compile(
            "(?is)\\n[ \\t]*\\n(?:\\*{2}\\s*ব্যাখ্যা|ব্যাখ্যা\\s*:|\\*{2}\\s*বাংলা|note\\s*:|explanation\\s*:).*$");

    private final Object engineLock = new Object();
    private final Object abortLock = new Object();
    private final String packId;
    private volatile long handle;
    private volatile boolean closed;

    private RamblerBanglaLlmEngine(String packId, long handle) {
        this.packId = packId;
        this.handle = handle;
    }

    String getPackId() { return packId; }

    static RamblerBanglaLlmEngine open(Context ctx, File packDir,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, int nThreads) throws IOException {
        if (ctx == null || pack == null || packDir == null || !packDir.isDirectory()) {
            throw new IOException("LLM model pack directory is unavailable.");
        }
        if (!RamblerOfflineNativeLoader.ensureHexLlmLoaded(ctx)) {
            throw new IOException("HexLLM native runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        }
        File modelFile = resolveModelFile(pack, packDir);
        int clampedThreads = Math.max(1, Math.min(4, nThreads));
        long handle = RamblerHexLlmNative.nativeOpen(modelFile.getAbsolutePath(), DEFAULT_N_CTX, clampedThreads);
        if (handle == 0L) {
            throw new IOException("Failed to open GGUF LLM model: " + modelFile.getName());
        }
        return new RamblerBanglaLlmEngine(pack.id, handle);
    }

    private static File resolveModelFile(RamblerDirectAsrModelManager.ModelPackDescriptor pack, File packDir)
            throws IOException {
        String rootCanonical = packDir.getCanonicalPath() + File.separator;
        if (pack.requiredFiles != null) {
            for (String rel : pack.requiredFiles) {
                if (rel == null || rel.trim().isEmpty()) continue;
                String lower = rel.trim().toLowerCase(Locale.US);
                if (!lower.endsWith(".gguf")) continue;
                File cand = new File(packDir, rel.trim());
                if (cand.isFile() && cand.length() > 0L && cand.getCanonicalPath().startsWith(rootCanonical)) {
                    return cand;
                }
            }
            for (String rel : pack.requiredFiles) {
                if (rel == null || rel.trim().isEmpty()) continue;
                File cand = new File(packDir, rel.trim());
                if (cand.isFile() && cand.length() > 0L && cand.getCanonicalPath().startsWith(rootCanonical)) {
                    return cand;
                }
            }
        }
        File[] files = packDir.listFiles();
        if (files != null) {
            Arrays.sort(files, Comparator.comparing(File::getName));
            for (File f : files) {
                if (f != null && f.isFile() && f.length() > 0L
                        && f.getName().toLowerCase(Locale.US).endsWith(".gguf")
                        && f.getCanonicalPath().startsWith(rootCanonical)) {
                    return f;
                }
            }
        }
        throw new IOException("No GGUF model file found in LLM pack directory: " + pack.id);
    }

    String generate(String systemPrompt, String userPrompt, int maxTokens, float temperature) {
        if (closed || userPrompt == null || userPrompt.trim().isEmpty()) return "";
        String prompt = buildChatMlPrompt(systemPrompt, userPrompt, isQwen3Pack(packId));
        int clampedMax = Math.max(1, Math.min(MAX_GEN_TOKENS, maxTokens));
        float clampedTemp = Float.isFinite(temperature) ? Math.max(0.0f, Math.min(2.0f, temperature)) : 0.0f;
        synchronized (engineLock) {
            long h = handle;
            if (closed || h == 0L) return "";
            long t0 = SystemClock.uptimeMillis();
            String raw = RamblerHexLlmNative.nativeGenerate(h, prompt, clampedMax, clampedTemp, STOP_SEQUENCES);
            String out = sanitizeOutput(raw);
            Log.i("RamblerBanglaLlm", "generate pack=" + packId + " rawLen=" + (raw == null ? -1 : raw.length())
                    + " outLen=" + out.length() + " ms=" + (SystemClock.uptimeMillis() - t0));
            return out;
        }
    }

    void abortActive() {
        synchronized (abortLock) {
            long h = handle;
            if (h != 0L && RamblerOfflineNativeLoader.isHexLlmLoaded()) {
                try { RamblerHexLlmNative.nativeAbort(h); } catch (Throwable ignored) {}
            }
        }
    }

    @Override public void close() {
        closed = true;
        abortActive();
        synchronized (engineLock) {
            long h;
            synchronized (abortLock) {
                h = handle;
                handle = 0L;
            }
            if (h != 0L && RamblerOfflineNativeLoader.isHexLlmLoaded()) {
                try { RamblerHexLlmNative.nativeClose(h); } catch (Throwable ignored) {}
            }
        }
    }

    static boolean isQwen3Pack(String packId) {
        return packId != null && packId.toLowerCase(Locale.US).contains("qwen3");
    }

    static String buildChatMlPrompt(String systemPrompt, String userPrompt) {
        return buildChatMlPrompt(systemPrompt, userPrompt, false);
    }

    static String buildChatMlPrompt(String systemPrompt, String userPrompt, boolean qwen3NoThink) {
        String cleanSys = stripChatMarkers(systemPrompt);
        if (qwen3NoThink) {
            cleanSys = cleanSys.isEmpty() ? "/no_think" : (cleanSys + "\n/no_think");
        }
        String cleanUser = stripChatMarkers(userPrompt);
        StringBuilder sb = new StringBuilder(cleanSys.length() + cleanUser.length() + 128);
        if (!cleanSys.isEmpty()) {
            sb.append("<|im_start|>system\n").append(cleanSys).append("<|im_end|>\n");
        }
        sb.append("<|im_start|>user\n").append(cleanUser).append("<|im_end|>\n<|im_start|>assistant\n");
        if (qwen3NoThink) {
            sb.append("<think>\n\n</think>\n\n");
        }
        return sb.toString();
    }

    static String sanitizeOutput(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC);
        s = s.replace("\r\n", "\n").replace('\r', '\n').replace("\uFFFD", "");
        s = THINK_BLOCK_RE.matcher(s).replaceAll("");
        s = THINK_UNCLOSED_RE.matcher(s).replaceAll("");
        s = SPECIAL_MARKER_RE.matcher(s).replaceAll("");
        s = s.trim();
        s = LEADING_ROLE_RE.matcher(s).replaceFirst("").trim();
        s = LEADING_OUTPUT_PREFIX_RE.matcher(s).replaceFirst("").trim();
        s = TRAILING_COMMENTARY_RE.matcher(s).replaceFirst("");
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFC);
    }

    private static String stripChatMarkers(String text) {
        if (text == null || text.isEmpty()) return "";
        String s = Normalizer.normalize(text, Normalizer.Form.NFC);
        s = SPECIAL_MARKER_RE.matcher(s).replaceAll("");
        return s.trim();
    }
}
