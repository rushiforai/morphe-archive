/*
 * Minimal JNI bridge to statically linked llama.cpp (b13510, MIT) for on-device Bangla LLM inference.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */

#include <jni.h>
#ifndef NDEBUG
#include <android/log.h>
#endif

#include <ggml-backend.h>
#include <llama.h>

#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>
#include <cstring>
#include <memory>
#include <mutex>
#include <string>
#include <vector>

// Replace ggml's fork/exec backtrace and dynamic backend loader with no-ops so --gc-sections drops
// fork, execlp, prctl and dlopen from libhexllm.so (verified by check-imports.cmake).
extern "C" {
void __wrap_ggml_print_backtrace(void) {}
void __wrap_ggml_backend_load_all(void) {}
void __wrap_ggml_backend_load_all_from_path(const char *) {}
ggml_backend_reg_t __wrap_ggml_backend_load(const char *) { return nullptr; }
}

namespace {

struct HexLlmHandle {
    llama_model * model = nullptr;
    llama_context * ctx = nullptr;
    const llama_vocab * vocab = nullptr;
    int32_t n_ctx = 1024;
    int32_t n_threads = 2;
    std::atomic<bool> abort_flag{false};
    std::mutex op_mutex;

    ~HexLlmHandle() {
        if (ctx) {
            llama_free(ctx);
            ctx = nullptr;
        }
        if (model) {
            llama_model_free(model);
            model = nullptr;
        }
    }
};

struct BatchDeleter {
    void operator()(llama_batch_ext * b) const {
        if (b) llama_batch_ext_free(b);
    }
};

struct SamplerDeleter {
    void operator()(llama_sampler * s) const {
        if (s) llama_sampler_free(s);
    }
};

static bool abort_callback(void * data) {
    auto * flag = static_cast<std::atomic<bool> *>(data);
    return flag != nullptr && flag->load(std::memory_order_acquire);
}

static void ensure_backend_initialized() {
    static std::once_flag once;
    std::call_once(once, [] {
#ifdef NDEBUG
        llama_log_set([](ggml_log_level, const char *, void *) {}, nullptr);
#endif
        llama_backend_init();
    });
}

// Convert Java UTF-16 string directly to standard UTF-8 (handles Bengali BMP + 4-byte emoji without CESU-8).
static std::string jstring_to_utf8(JNIEnv * env, jstring str) {
    if (!env || !str) return {};
    const jsize len = env->GetStringLength(str);
    if (len <= 0) return {};
    const jchar * chars = env->GetStringChars(str, nullptr);
    if (!chars) return {};
    std::string out;
    out.reserve(static_cast<size_t>(len) * 2);
    for (jsize i = 0; i < len; ++i) {
        uint32_t cp = chars[i];
        if (cp >= 0xD800 && cp <= 0xDBFF && i + 1 < len) {
            const uint32_t low = chars[i + 1];
            if (low >= 0xDC00 && low <= 0xDFFF) {
                cp = 0x10000 + (((cp - 0xD800) << 10) | (low - 0xDC00));
                ++i;
            } else {
                cp = 0xFFFD;
            }
        } else if (cp >= 0xDC00 && cp <= 0xDFFF) {
            cp = 0xFFFD;
        }
        if (cp <= 0x7F) {
            out.push_back(static_cast<char>(cp));
        } else if (cp <= 0x7FF) {
            out.push_back(static_cast<char>(0xC0 | (cp >> 6)));
            out.push_back(static_cast<char>(0x80 | (cp & 0x3F)));
        } else if (cp <= 0xFFFF) {
            out.push_back(static_cast<char>(0xE0 | (cp >> 12)));
            out.push_back(static_cast<char>(0x80 | ((cp >> 6) & 0x3F)));
            out.push_back(static_cast<char>(0x80 | (cp & 0x3F)));
        } else {
            out.push_back(static_cast<char>(0xF0 | (cp >> 18)));
            out.push_back(static_cast<char>(0x80 | ((cp >> 12) & 0x3F)));
            out.push_back(static_cast<char>(0x80 | ((cp >> 6) & 0x3F)));
            out.push_back(static_cast<char>(0x80 | (cp & 0x3F)));
        }
    }
    env->ReleaseStringChars(str, chars);
    return out;
}

// Convert standard UTF-8 (including supplementary code points) to Java UTF-16 jstring safely under CheckJNI.
static jstring utf8_to_jstring(JNIEnv * env, const std::string & utf8) {
    if (!env) return nullptr;
    if (utf8.empty()) return env->NewStringUTF("");
    std::vector<jchar> u16;
    u16.reserve(utf8.size());
    const auto * bytes = reinterpret_cast<const uint8_t *>(utf8.data());
    const size_t n = utf8.size();
    size_t i = 0;
    while (i < n) {
        const uint8_t b0 = bytes[i];
        uint32_t cp = 0;
        if (b0 < 0x80) {
            cp = b0;
            i += 1;
        } else if ((b0 & 0xE0) == 0xC0 && i + 1 < n && (bytes[i + 1] & 0xC0) == 0x80) {
            cp = ((b0 & 0x1F) << 6) | (bytes[i + 1] & 0x3F);
            if (cp < 0x80) cp = 0xFFFD;
            i += 2;
        } else if ((b0 & 0xF0) == 0xE0 && i + 2 < n &&
                   (bytes[i + 1] & 0xC0) == 0x80 && (bytes[i + 2] & 0xC0) == 0x80) {
            cp = ((b0 & 0x0F) << 12) | ((bytes[i + 1] & 0x3F) << 6) | (bytes[i + 2] & 0x3F);
            if (cp < 0x800 || (cp >= 0xD800 && cp <= 0xDFFF)) cp = 0xFFFD;
            i += 3;
        } else if ((b0 & 0xF8) == 0xF0 && i + 3 < n &&
                   (bytes[i + 1] & 0xC0) == 0x80 && (bytes[i + 2] & 0xC0) == 0x80 &&
                   (bytes[i + 3] & 0xC0) == 0x80) {
            cp = ((b0 & 0x07) << 18) | ((bytes[i + 1] & 0x3F) << 12) |
                 ((bytes[i + 2] & 0x3F) << 6) | (bytes[i + 3] & 0x3F);
            if (cp < 0x10000 || cp > 0x10FFFF) cp = 0xFFFD;
            i += 4;
        } else {
            // Stop cleanly on truncated trailing multi-byte sequence; replace interior invalid bytes.
            const size_t expected = (b0 & 0xE0) == 0xC0 ? 2 : ((b0 & 0xF0) == 0xE0 ? 3 : ((b0 & 0xF8) == 0xF0 ? 4 : 1));
            if (expected > 1 && i + expected > n) break;
            cp = 0xFFFD;
            i += 1;
        }
        if (cp <= 0xFFFF) {
            u16.push_back(static_cast<jchar>(cp));
        } else {
            cp -= 0x10000;
            u16.push_back(static_cast<jchar>(0xD800 | (cp >> 10)));
            u16.push_back(static_cast<jchar>(0xDC00 | (cp & 0x3FF)));
        }
    }
    return env->NewString(u16.data(), static_cast<jsize>(u16.size()));
}

static std::vector<llama_token> tokenize_prompt(const llama_vocab * vocab, const std::string & prompt) {
    if (!vocab || prompt.empty()) return {};
    const int32_t textLen = static_cast<int32_t>(prompt.size());
    int32_t needed = llama_tokenize(vocab, prompt.data(), textLen, nullptr, 0, true, true);
    if (needed == 0 || needed == INT32_MIN) return {};
    if (needed < 0) needed = -needed;
    std::vector<llama_token> tokens(static_cast<size_t>(needed));
    const int32_t count = llama_tokenize(vocab, prompt.data(), textLen, tokens.data(), needed, true, true);
    if (count <= 0) return {};
    tokens.resize(static_cast<size_t>(count));
    return tokens;
}

static bool append_token_piece(const llama_vocab * vocab, llama_token token, std::string & out) {
    char stackBuf[256];
    int32_t n = llama_token_to_piece(vocab, token, stackBuf, static_cast<int32_t>(sizeof(stackBuf)), 0, true);
    if (n >= 0) {
        if (n > 0) out.append(stackBuf, static_cast<size_t>(n));
        return true;
    }
    if (n == INT32_MIN) return false;
    std::vector<char> heapBuf(static_cast<size_t>(-n));
    n = llama_token_to_piece(vocab, token, heapBuf.data(), static_cast<int32_t>(heapBuf.size()), 0, true);
    if (n > 0) out.append(heapBuf.data(), static_cast<size_t>(n));
    return n >= 0;
}

}  // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexLlmNative_nativeOpen(
        JNIEnv * env, jclass, jstring modelPath, jint nCtx, jint nThreads) {
    try {
        if (!env || !modelPath) return 0;
        const std::string path = jstring_to_utf8(env, modelPath);
        if (path.empty()) return 0;

        ensure_backend_initialized();

        const int32_t clampedCtx = std::clamp<int32_t>(nCtx, 128, 4096);
        const int32_t clampedThreads = std::clamp<int32_t>(nThreads, 1, 8);
        const int32_t batchSize = std::min<int32_t>(clampedCtx, 256);

        auto handle = std::make_unique<HexLlmHandle>();
        handle->n_ctx = clampedCtx;
        handle->n_threads = clampedThreads;

        llama_model_params mparams = llama_model_default_params();
        mparams.n_gpu_layers = 0;
        mparams.load_mode = LLAMA_LOAD_MODE_MMAP;
        mparams.check_tensors = false;

        handle->model = llama_model_load_from_file(path.c_str(), mparams);
        if (!handle->model) {
#ifndef NDEBUG
            __android_log_print(ANDROID_LOG_WARN, "HexLlm", "Failed to load GGUF model: %s", path.c_str());
#endif
            return 0;
        }
        handle->vocab = llama_model_get_vocab(handle->model);
        if (!handle->vocab) return 0;

        llama_context_params cparams = llama_context_default_params();
        cparams.n_ctx = static_cast<uint32_t>(clampedCtx);
        cparams.n_batch = static_cast<uint32_t>(batchSize);
        cparams.n_ubatch = static_cast<uint32_t>(batchSize);
        cparams.n_seq_max = 1;
        cparams.n_threads = clampedThreads;
        cparams.n_threads_batch = std::clamp<int32_t>(clampedThreads * 2, clampedThreads, 6);
        cparams.no_perf = true;
        cparams.offload_kqv = false;
        cparams.op_offload = false;

        handle->ctx = llama_init_from_model(handle->model, cparams);
        if (!handle->ctx) {
#ifndef NDEBUG
            __android_log_print(ANDROID_LOG_WARN, "HexLlm", "Failed to create llama context (n_ctx=%d)", clampedCtx);
#endif
            return 0;
        }
        llama_set_abort_callback(handle->ctx, abort_callback, &handle->abort_flag);

        return reinterpret_cast<jlong>(handle.release());
    } catch (...) {
        return 0;
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexLlmNative_nativeGenerate(
        JNIEnv * env, jclass, jlong rawHandle, jstring promptStr, jint maxTokens, jfloat temperature, jobjectArray stopSeqs) {
    try {
        if (!env) return nullptr;
        auto * handle = reinterpret_cast<HexLlmHandle *>(rawHandle);
        if (!handle || !promptStr) return env->NewStringUTF("");

        const std::string prompt = jstring_to_utf8(env, promptStr);
        if (prompt.empty()) return env->NewStringUTF("");

        std::vector<std::string> stops;
        if (stopSeqs) {
            const jsize stopCount = env->GetArrayLength(stopSeqs);
            for (jsize i = 0; i < stopCount; ++i) {
                auto * elem = static_cast<jstring>(env->GetObjectArrayElement(stopSeqs, i));
                if (!elem) continue;
                std::string s = jstring_to_utf8(env, elem);
                env->DeleteLocalRef(elem);
                if (!s.empty()) stops.push_back(std::move(s));
            }
        }

        std::lock_guard<std::mutex> lock(handle->op_mutex);
        if (!handle->ctx || !handle->vocab) return env->NewStringUTF("");

        handle->abort_flag.store(false, std::memory_order_release);

        llama_memory_t mem = llama_get_memory(handle->ctx);
        if (mem) llama_memory_clear(mem, true);

        std::vector<llama_token> promptTokens = tokenize_prompt(handle->vocab, prompt);
        if (promptTokens.empty()) return env->NewStringUTF("");

        const int32_t maxTok = std::clamp<int32_t>(maxTokens, 1, std::max<int32_t>(1, handle->n_ctx - 32));
        const int32_t maxPromptTokens = std::max<int32_t>(1, handle->n_ctx - maxTok - 16);
        if (static_cast<int32_t>(promptTokens.size()) > maxPromptTokens) {
            // Preserve system prompt prefix and trailing user turn + assistant header.
            const int32_t keepHead = maxPromptTokens > 96 ? std::min<int32_t>(64, maxPromptTokens / 4) : 0;
            const int32_t keepTail = maxPromptTokens - keepHead;
            std::vector<llama_token> trimmed;
            trimmed.reserve(static_cast<size_t>(maxPromptTokens));
            trimmed.insert(trimmed.end(), promptTokens.begin(), promptTokens.begin() + keepHead);
            trimmed.insert(trimmed.end(), promptTokens.end() - keepTail, promptTokens.end());
            promptTokens.swap(trimmed);
        }

        std::unique_ptr<llama_batch_ext, BatchDeleter> batch(llama_batch_ext_init(handle->ctx));
        if (!batch) return env->NewStringUTF("");

        const int32_t nBatch = std::max<int32_t>(1, std::min<int32_t>(static_cast<int32_t>(llama_n_batch(handle->ctx)), 256));
        const int32_t totalPrompt = static_cast<int32_t>(promptTokens.size());
        for (int32_t pos = 0; pos < totalPrompt; pos += nBatch) {
            if (handle->abort_flag.load(std::memory_order_acquire)) return env->NewStringUTF("");
            const int32_t chunkLen = std::min<int32_t>(nBatch, totalPrompt - pos);
            llama_batch_ext_clear(batch.get());
            int32_t lastIdx = -1;
            for (int32_t j = 0; j < chunkLen; ++j) {
                const int32_t idx = llama_batch_ext_add_token(batch.get(), 0, promptTokens[static_cast<size_t>(pos + j)]);
                if (idx < 0) return env->NewStringUTF("");
                const llama_pos tokPos = static_cast<llama_pos>(pos + j);
                if (!llama_batch_ext_set_pos(batch.get(), idx, &tokPos)) return env->NewStringUTF("");
                lastIdx = idx;
            }
            if (pos + chunkLen == totalPrompt && lastIdx >= 0) {
                llama_batch_ext_set_output_logits(batch.get(), lastIdx, true);
            }
            const int32_t rc = llama_process(handle->ctx, LLAMA_PROCESS_TYPE_DECODE, batch.get());
            if (rc != 0 || handle->abort_flag.load(std::memory_order_acquire)) {
                return env->NewStringUTF("");
            }
        }

        const auto sparams = llama_sampler_chain_default_params();
        std::unique_ptr<llama_sampler, SamplerDeleter> sampler(llama_sampler_chain_init(sparams));
        if (!sampler) return env->NewStringUTF("");

        const int32_t nVocab = llama_vocab_n_tokens(handle->vocab);
        const float temp = std::isfinite(temperature) ? std::clamp<float>(temperature, 0.0f, 2.0f) : 0.0f;
        if (temp <= 0.01f) {
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_penalties(nVocab, 64, 1.12f, 0.0f, 0.0f));
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_greedy());
        } else {
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_top_k(40));
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_top_p(0.9f, 1));
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_penalties(nVocab, 64, 1.12f, 0.0f, 0.0f));
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_temp(temp));
            llama_sampler_chain_add(sampler.get(), llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
        }

        std::string output;
        output.reserve(static_cast<size_t>(maxTok) * 4);
        int32_t nPast = totalPrompt;
        for (int32_t step = 0; step < maxTok && nPast < handle->n_ctx - 1; ++step) {
            if (handle->abort_flag.load(std::memory_order_acquire)) return env->NewStringUTF("");

            const llama_token nextTok = llama_sampler_sample(sampler.get(), handle->ctx, -1);
            if (llama_vocab_is_eog(handle->vocab, nextTok)) break;

            if (!append_token_piece(handle->vocab, nextTok, output)) break;

            bool stopped = false;
            for (const std::string & seq : stops) {
                const size_t hit = output.find(seq);
                if (hit != std::string::npos) {
                    output.erase(hit);
                    stopped = true;
                    break;
                }
            }
            if (stopped) break;

            if (step + 1 >= maxTok || nPast + 1 >= handle->n_ctx - 1) break;
            if (handle->abort_flag.load(std::memory_order_acquire)) return env->NewStringUTF("");

            llama_batch_ext_clear(batch.get());
            const int32_t idx = llama_batch_ext_add_token(batch.get(), 0, nextTok);
            if (idx < 0) break;
            const llama_pos tokPos = static_cast<llama_pos>(nPast);
            if (!llama_batch_ext_set_pos(batch.get(), idx, &tokPos)) break;
            llama_batch_ext_set_output_logits(batch.get(), idx, true);
            const int32_t rc = llama_process(handle->ctx, LLAMA_PROCESS_TYPE_DECODE, batch.get());
            if (rc != 0 || handle->abort_flag.load(std::memory_order_acquire)) {
                return env->NewStringUTF("");
            }
            ++nPast;
        }

        return utf8_to_jstring(env, output);
    } catch (...) {
        return env ? env->NewStringUTF("") : nullptr;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexLlmNative_nativeAbort(JNIEnv *, jclass, jlong rawHandle) {
    try {
        auto * handle = reinterpret_cast<HexLlmHandle *>(rawHandle);
        if (handle) handle->abort_flag.store(true, std::memory_order_release);
    } catch (...) {}
}

extern "C" JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexLlmNative_nativeClose(JNIEnv *, jclass, jlong rawHandle) {
    try {
        auto * handle = reinterpret_cast<HexLlmHandle *>(rawHandle);
        if (!handle) return;
        handle->abort_flag.store(true, std::memory_order_release);
        delete handle;
    } catch (...) {}
}
