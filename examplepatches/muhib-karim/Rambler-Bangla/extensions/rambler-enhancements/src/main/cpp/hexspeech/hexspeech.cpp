/*
 * Copyright (c) 2026 Anomaly (anomalyco/hex)
 * Adapted for Rambler Bangla (dev.abotmaker.ramblerenhancements).
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

#include <android/asset_manager_jni.h>
#include <dlfcn.h>
#include <jni.h>
#ifndef NDEBUG
#include <android/log.h>
#endif
#include <ggml-cpu.h>
#include <whisper.h>

#include <sched.h>
#include <unistd.h>

#include <algorithm>
#include <atomic>
#include <cctype>
#include <chrono>
#include <cmath>
#include <cstring>
#include <iterator>
#include <memory>
#include <mutex>
#include <string>
#include <unordered_map>
#include <vector>

// The model stays loaded between dictations so a dictation pays only for its own audio.
// Load, decode, threadPool and free are called under a single runtime lock.

// A model's thread pool (RamblerHexWhisperNative.threadPool): ggml worker threads created once
// and reused for every graph. A pool lives with its model and is freed with it.
struct Pool { ggml_threadpool *threads; int count; jlong mask; };
static std::mutex pools_lock;
static std::unordered_map<whisper_context *, Pool> pools;

static void drop_pool(whisper_context *ctx) {
    std::lock_guard<std::mutex> hold(pools_lock);
    auto found = pools.find(ctx);
    if (found == pools.end()) return;
    ggml_threadpool_free(found->second.threads);
    pools.erase(found);
}

extern "C" JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_load(JNIEnv *env, jclass, jobject assets, jstring file) {
    try {
#ifdef NDEBUG
        // whisper.cpp also installs this callback for ggml. Set it before either engine starts.
        static const bool quiet = [] {
            whisper_log_set([](ggml_log_level, const char *, void *) {}, nullptr);
            return true;
        }();
        (void)quiet;
#endif
        auto options = whisper_context_default_params();
        options.use_gpu = false;
        whisper_context *ctx = nullptr;
        if (file) {
            const char *path = env->GetStringUTFChars(file, nullptr);
            if (!path) return 0;
            try {
                ctx = whisper_init_from_file_with_params(path, options);
            } catch (...) {
                env->ReleaseStringUTFChars(file, path);
                return 0;
            }
            env->ReleaseStringUTFChars(file, path);
        } else {
            if (!assets) return 0;
            auto manager = AAssetManager_fromJava(env, assets);
            if (!manager) return 0;
            std::unique_ptr<AAsset, decltype(&AAsset_close)> model(
                AAssetManager_open(manager, "whisper-tiny.bin", AASSET_MODE_BUFFER), AAsset_close);
            if (!model) return 0;
            auto data = const_cast<void *>(AAsset_getBuffer(model.get()));
            if (!data) return 0;
            // The weights are copied into the context, so the asset can close afterwards.
            ctx = whisper_init_from_buffer_with_params(data, AAsset_getLength(model.get()), options);
        }
#ifndef NDEBUG
        __android_log_print(ANDROID_LOG_DEBUG, "HexSpeech", "%s model %s", file ? "small" : "tiny", ctx ? "loaded" : "failed");
#endif
        return reinterpret_cast<jlong>(ctx);
    } catch (...) {
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_free(JNIEnv *, jclass, jlong ctx) {
    try {
        auto *wctx = reinterpret_cast<whisper_context *>(ctx);
        if (!wctx) return;
        drop_pool(wctx);
        whisper_free(wctx);
#ifndef NDEBUG
        __android_log_print(ANDROID_LOG_DEBUG, "HexSpeech", "model freed");
#endif
    } catch (...) {}
}

// The dictation the caller discarded, tracked by job number. whisper.cpp polls after each encoder
// pass and each decoded token. Set from any thread outside the model lock.
static std::atomic<jlong> abandoned{0};

extern "C" JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_abort(JNIEnv *, jclass, jlong job) {
    abandoned.store(job);
}

// A bit per core in [set].
static jlong core_bits(const cpu_set_t &set) {
    jlong bits = 0;
    for (int core = 0; core < 64; ++core) if (CPU_ISSET(core, &set)) bits |= static_cast<jlong>(1) << core;
    return bits;
}

// [fast]'s cores, or 0 when they are fewer than the pool has threads or the kernel refuses pinning.
static jlong pool_mask(jlong fast, int threads) {
    if (fast == 0) return 0;
    cpu_set_t allowed;
    if (sched_getaffinity(0, sizeof(allowed), &allowed) != 0) return 0;
    jlong usable = 0;
    int cores = 0;
    cpu_set_t wanted;
    CPU_ZERO(&wanted);
    for (int core = 0; core < GGML_MAX_N_THREADS && core < 64; ++core) {
        const jlong bit = static_cast<jlong>(1) << core;
        if (fast & bit) { usable |= bit; ++cores; CPU_SET(core, &wanted); }
    }
    if (cores < threads) return 0;
    // Never mutate the Android UI/main thread's CPU affinity.
    if (gettid() == getpid()) return (core_bits(allowed) & usable) == usable ? usable : 0;
    bool pinned = sched_setaffinity(0, sizeof(wanted), &wanted) == 0;
    cpu_set_t got;
    if (pinned) pinned = sched_getaffinity(0, sizeof(got), &got) == 0 && core_bits(got) == usable;
    sched_setaffinity(0, sizeof(allowed), &allowed);
    return pinned ? usable : 0;
}

static int unpinned_threads(int threads) {
    cpu_set_t mine;
    if (sched_getaffinity(0, sizeof(mine), &mine) != 0) return threads;
    const int cores = CPU_COUNT(&mine);
    return cores > 0 ? std::min(threads, cores) : threads;
}

extern "C" JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_usableCores(JNIEnv *, jclass, jlong fast, jint threads) {
    try { return pool_mask(fast, threads); } catch (...) { return 0; }
}

// The cores the model's pool is kept on: -1 for no pool, 0 for any core.
extern "C" JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_poolCores(JNIEnv *, jclass, jlong handle) {
    try {
        std::lock_guard<std::mutex> hold(pools_lock);
        auto found = pools.find(reinterpret_cast<whisper_context *>(handle));
        return found == pools.end() ? -1 : found->second.mask;
    } catch (...) {
        return -1;
    }
}

// Keeps a pool of [threads] worker threads with the model for its decodes, or none (0).
extern "C" JNIEXPORT jboolean JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_threadPool(JNIEnv *, jclass, jlong handle, jint threads, jlong fast) {
    try {
        auto ctx = reinterpret_cast<whisper_context *>(handle);
        if (!ctx || gettid() == getpid()) return false;
        const jlong mask = threads > 0 ? pool_mask(fast, threads) : 0;
        if (threads > 0 && mask == 0) threads = unpinned_threads(threads);
        {
            std::lock_guard<std::mutex> hold(pools_lock);
            auto found = pools.find(ctx);
            if (found != pools.end() && found->second.count == threads && found->second.mask == mask) return true;
        }
        drop_pool(ctx);
        if (threads <= 0) return true;
        auto params = ggml_threadpool_params_default(threads);
        params.paused = true;
        for (int core = 0; core < GGML_MAX_N_THREADS && core < 64; ++core)
            if (mask & (static_cast<jlong>(1) << core)) params.cpumask[core] = true;
        auto pool = ggml_threadpool_new(&params);
        if (!pool) return false;
        std::lock_guard<std::mutex> hold(pools_lock);
        pools[ctx] = {pool, threads, mask};
        return true;
    } catch (...) {
        return false;
    }
}

static jlong last[10];

extern "C" JNIEXPORT jlongArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_timings(JNIEnv *env, jclass) {
    try {
        auto result = env->NewLongArray(10);
        if (result) env->SetLongArrayRegion(result, 0, 10, last);
        return result;
    } catch (...) {
        return nullptr;
    }
}

static bool repeated(whisper_context *ctx, whisper_state *state, float entropy_thold) {
    std::vector<whisper_token> tokens;
    for (int i = 0; i < whisper_full_n_segments_from_state(state); ++i)
        for (int j = 0; j < whisper_full_n_tokens_from_state(state, i); ++j)
            tokens.push_back(whisper_full_get_token_id_from_state(state, i, j));
    if (tokens.size() <= 32 || tokens.back() == whisper_token_eot(ctx)) return false;
    std::vector<whisper_token> tail(tokens.end() - 32, tokens.end());
    std::sort(tail.begin(), tail.end());
    double entropy = 0;
    for (size_t i = 0; i < tail.size();) {
        size_t j = i;
        while (j < tail.size() && tail[j] == tail[i]) ++j;
        const double p = static_cast<double>(j - i) / tail.size();
        entropy -= p * std::log(p);
        i = j;
    }
    return entropy < entropy_thold;
}

static std::string spoken(const std::string &text) {
    std::string words;
    bool gap = false;
    for (const unsigned char c : text) {
        if (c < 0x80 && !std::isalnum(c)) { gap = true; continue; }
        if (gap && !words.empty()) words += ' ';
        gap = false;
        words += static_cast<char>(c < 0x80 ? std::tolower(c) : c);
    }
    return words;
}

static bool onePhraseAgain(const std::string &words, int *count) {
    std::vector<std::string> w;
    for (size_t at = 0; at < words.size();) {
        const size_t end = std::min(words.find(' ', at), words.size());
        w.push_back(words.substr(at, end - at));
        at = end + 1;
    }
    *count = static_cast<int>(w.size());
    for (size_t p = 3; p * 2 <= w.size(); ++p) {
        if (w.size() % p) continue;
        bool same = true;
        for (size_t i = p; same && i < w.size(); ++i) same = w[i] == w[i - p];
        if (same) return true;
    }
    return false;
}

static jlong againWhy(whisper_context *ctx, whisper_state *state, const std::string &prompt, float entropy_thold, int count) {
    if (repeated(ctx, state, entropy_thold)) return 1;
    std::string text;
    for (int i = 0; i < whisper_full_n_segments_from_state(state); ++i) text += whisper_full_get_segment_text_from_state(state, i);
    const std::string words = spoken(text);
    if (words.empty()) return 2;
    if (prompt.find(',') != std::string::npos && words == spoken(prompt)) return 3;
    int n = 0;
    if (onePhraseAgain(words, &n) && n * 16000 > 4 * count) return 4;
    return 0;
}

extern "C" JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_library(JNIEnv *env, jclass) {
    try {
        Dl_info info{};
        if (!dladdr(reinterpret_cast<void *>(&Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_library), &info) ||
            !info.dli_fname) {
            return nullptr;
        }
        const char *name = std::strrchr(info.dli_fname, '/');
        return env->NewStringUTF(name ? name + 1 : info.dli_fname);
    } catch (...) {
        return nullptr;
    }
}

static jlong chosen[5] = {-1, 0, -1, -1, -1};

extern "C" JNIEXPORT jlongArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_language(JNIEnv *env, jclass) {
    try {
        auto result = env->NewLongArray(5);
        if (result) env->SetLongArrayRegion(result, 0, 5, chosen);
        return result;
    } catch (...) {
        return nullptr;
    }
}

static std::string normalize_lang_token(const std::string &raw) {
    size_t start = 0;
    while (start < raw.size() && std::isspace(static_cast<unsigned char>(raw[start]))) ++start;
    size_t end = raw.size();
    while (end > start && std::isspace(static_cast<unsigned char>(raw[end - 1]))) --end;
    std::string out;
    out.reserve(end - start);
    for (size_t i = start; i < end; ++i) {
        const unsigned char ch = static_cast<unsigned char>(raw[i]);
        out.push_back(ch < 0x80 ? static_cast<char>(std::tolower(ch)) : static_cast<char>(ch));
    }
    return out;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerHexWhisperNative_decode(
        JNIEnv *env, jclass, jlong handle, jboolean small, jshortArray samples,
        jint count, jint threads, jstring language, jboolean translate, jstring prompt, jlong job) {
    try {
        auto ctx = reinterpret_cast<whisper_context *>(handle);
        if (!ctx || !samples || count < 1 || count > env->GetArrayLength(samples)) return nullptr;
        std::vector<float> pcm(count);
        jshort page[2048];
        for (int i = 0; i < count; i += 2048) {
            const int n = std::min(2048, count - i);
            env->GetShortArrayRegion(samples, i, n, page);
            if (env->ExceptionCheck()) return nullptr;
            for (int j = 0; j < n; ++j) pcm[i + j] = page[j] / 32768.0f;
        }
        auto params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
        params.n_threads = std::clamp<int>(threads, 1, 8);

        // Validate every comma-separated language token before calling into whisper.cpp so an
        // unsupported or malformed code can never trigger an internal abort or invalid lookup.
        std::string codes;
        if (language) {
            const char *code = env->GetStringUTFChars(language, nullptr);
            if (!code) return nullptr;
            codes = code;
            env->ReleaseStringUTFChars(language, code);
        }
        std::vector<std::string> languages;
        for (size_t at = 0; languages.size() < 3;) {
            const size_t comma = std::min(codes.find(',', at), codes.size());
            const std::string tok = normalize_lang_token(codes.substr(at, comma - at));
            if (!tok.empty() && tok != "auto" && whisper_lang_id(tok.c_str()) >= 0) {
                if (std::find(languages.begin(), languages.end(), tok) == languages.end()) {
                    languages.push_back(tok);
                }
            }
            if (comma == codes.size()) break;
            at = comma + 1;
        }
        params.language = languages.empty() ? "auto" : languages[0].c_str();
        params.translate = translate;

        std::string hint;
        if (prompt) {
            const char *chars = env->GetStringUTFChars(prompt, nullptr);
            if (!chars) return nullptr;
            hint = chars;
            env->ReleaseStringUTFChars(prompt, chars);
        }
        if (!hint.empty()) params.initial_prompt = hint.c_str();

        if (small) {
            const int speech = static_cast<int>(std::ceil(count * 50.0 / 16000));
            const int frames = count <= 8 * 16000 ? std::min(512, (speech + 192 + 63) / 64 * 64) : (speech + 640 + 63) / 64 * 64;
            if (frames < 1500) params.audio_ctx = frames;
        }
        params.max_tokens = std::min(220, static_cast<int>(std::ceil(std::min(count, 30 * 16000) * 15.0 / 16000)) + 16);
        params.greedy.best_of = 1;
        params.temperature = -0.8f;
        params.temperature_inc = 1.0f;
        params.abort_callback = [](void *mine) { return abandoned.load() == *static_cast<const jlong *>(mine); };
        params.abort_callback_user_data = &job;
        params.no_context = true;
        params.no_timestamps = count <= 30 * 16000;
        params.print_progress = params.print_realtime = params.print_timestamps = params.print_special = false;
        params.suppress_nst = true;

        std::unique_ptr<whisper_state, decltype(&whisper_free_state)> state(whisper_init_state(ctx), whisper_free_state);
        if (!state) return nullptr;

        std::vector<int> ids, of;
        for (size_t i = 0; languages.size() > 1 && i < languages.size(); ++i) {
            for (const char *alias : {languages[i].c_str(), languages[i] == "no" ? "nn" : nullptr}) {
                const int id = alias ? whisper_lang_id(alias) : -1;
                if (id >= 0) { ids.push_back(id); of.push_back(static_cast<int>(i)); }
            }
        }
        const int translate_from_id = translate ? whisper_lang_id("es") : -1;
        const auto listen = [&](whisper_state *s) {
            if (!ids.empty()) {
                hex_whisper_state_set_languages(
                    s, ids.data(), of.data(), static_cast<int>(ids.size()),
                    count < 4 * 16000 ? 0.99f : 0.95f, translate_from_id);
            }
        };
        listen(state.get());

        ggml_threadpool *pool = nullptr;
        jlong mask = 0;
        {
            std::lock_guard<std::mutex> hold(pools_lock);
            auto found = pools.find(ctx);
            if (found != pools.end()) {
                pool = found->second.threads;
                mask = found->second.mask;
                params.n_threads = std::min(params.n_threads, found->second.count);
            }
        }
        cpu_set_t mine;
        const bool main_thread = gettid() == getpid();
        const bool attach = pool && !main_thread && (!mask || sched_getaffinity(0, sizeof(mine), &mine) == 0);
        struct PoolRestore {
            ggml_threadpool *pool;
            jlong mask;
            cpu_set_t *mine;
            bool active;
            ~PoolRestore() {
                if (!active) return;
                ggml_threadpool_pause(pool);
                if (mask) sched_setaffinity(0, sizeof(*mine), mine);
            }
        } restore{pool, mask, &mine, attach};
        if (attach) hex_whisper_state_set_threadpool(state.get(), pool);
#ifndef NDEBUG
        const auto started = std::chrono::steady_clock::now();
#endif
        int status = whisper_full_with_state(ctx, state.get(), params, pcm.data(), count);
        whisper_timings spent{};
        hex_whisper_state_timings(state.get(), &spent);
        jlong again_us = 0;
        const jlong why = status == 0 && params.initial_prompt && params.no_timestamps
            ? againWhy(ctx, state.get(), hint, params.entropy_thold, count) : 0;
        if (why != 0) {
            state.reset();
            state.reset(whisper_init_state(ctx));
            if (!state) return nullptr;
            if (attach) hex_whisper_state_set_threadpool(state.get(), pool);
            listen(state.get());
            params.initial_prompt = nullptr;
            const auto from = std::chrono::steady_clock::now();
            status = whisper_full_with_state(ctx, state.get(), params, pcm.data(), count);
            again_us = std::max<jlong>(1, std::chrono::duration_cast<std::chrono::microseconds>(
                std::chrono::steady_clock::now() - from).count());
            whisper_timings more{};
            hex_whisper_state_timings(state.get(), &more);
            spent.sample_ms += more.sample_ms; spent.encode_ms += more.encode_ms; spent.decode_ms += more.decode_ms;
            spent.batchd_ms += more.batchd_ms; spent.prompt_ms += more.prompt_ms;
        }
        jlong kept = attach ? 0 : -1;
        if (attach) {
            ggml_threadpool_pause(pool);
            if (mask) {
                cpu_set_t now_on;
                if (sched_getaffinity(0, sizeof(now_on), &now_on) == 0) {
                    jlong on = 0;
                    for (int core = 0; core < 64; ++core) if (CPU_ISSET(core, &now_on)) on |= static_cast<jlong>(1) << core;
                    if (on != 0 && (on & ~mask) == 0) kept = on;
                }
                sched_setaffinity(0, sizeof(mine), &mine);
            }
            restore.active = false;
        }
        const jlong now[10] = {
            static_cast<jlong>(spent.sample_ms * 1000), static_cast<jlong>(spent.encode_ms * 1000),
            static_cast<jlong>(spent.decode_ms * 1000), static_cast<jlong>(spent.batchd_ms * 1000),
            static_cast<jlong>(spent.prompt_ms * 1000), params.audio_ctx, params.n_threads, kept, again_us, why};
        std::copy(std::begin(now), std::end(now), std::begin(last));
#ifndef NDEBUG
        const auto ms = std::chrono::duration_cast<std::chrono::milliseconds>(
            std::chrono::steady_clock::now() - started).count();
        __android_log_print(
            ANDROID_LOG_DEBUG, "HexSpeech", "%s %s %s in %lld ms, %d samples, %d threads, window %d, max %d tokens%s",
            small ? "small" : "tiny", translate ? "translate" : "transcribe",
            status == 0 ? "complete" : abandoned.load() == job ? "abandoned" : "failed",
            static_cast<long long>(ms), count, params.n_threads, params.audio_ctx, params.max_tokens,
            why != 0 ? ", again without the prompt" : "");
#endif
        {
            float p[3] = {-1, -1, -1};
            int64_t us = 0;
            const int which = languages.size() > 1 ? hex_whisper_state_language(state.get(), p, 3, &us) : -1;
            chosen[0] = which;
            chosen[1] = us;
            for (int i = 0; i < 3; ++i) {
                chosen[2 + i] = which >= 0 && i < static_cast<int>(languages.size()) ? std::lround(p[i] * 1e6) : -1;
            }
        }
        if (status != 0) return nullptr;
        std::string text;
        for (int i = 0; i < whisper_full_n_segments_from_state(state.get()); ++i)
            text += whisper_full_get_segment_text_from_state(state.get(), i);
        // JNI's modified UTF-8 is not standard UTF-8 (notably for supplementary code points).
        auto result = env->NewByteArray(static_cast<jsize>(text.size()));
        if (result) {
            env->SetByteArrayRegion(result, 0, static_cast<jsize>(text.size()),
                                    reinterpret_cast<const jbyte *>(text.data()));
        }
        return result;
    } catch (...) {
        return nullptr;
    }
}
