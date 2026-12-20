#include <jni.h>
#include <android/log.h>
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>
#include <memory>
#include <mutex>
#include <string>
#include <unordered_map>
#include <vector>
#include "transcribe.h"
#include "transcribe/vad.h"

#define LOG_TAG "ViolaTV-ASR"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

struct EngineHandle {
    transcribe_session * session = nullptr;
    std::atomic<bool> abort_flag{false};
    std::atomic<bool> closing{false};
    std::mutex run_mutex;

    ~EngineHandle() {
        if (session != nullptr) {
            transcribe_session_free(session);
            session = nullptr;
        }
    }
};

struct VadHandle {
    transcribe_model * model = nullptr;
    transcribe_vad_session * session = nullptr;
    std::mutex mutex;

    ~VadHandle() {
        if (session != nullptr) {
            transcribe_vad_session_free(session);
            session = nullptr;
        }
        if (model != nullptr) {
            transcribe_model_free(model);
            model = nullptr;
        }
    }
};

std::mutex g_registry_mutex;
jlong g_next_id = 1;
std::unordered_map<jlong, std::shared_ptr<EngineHandle>> g_engines;
std::unordered_map<jlong, std::shared_ptr<VadHandle>> g_vads;

jlong next_handle_id_locked() {
    jlong id = g_next_id++;
    if (id <= 0) {
        g_next_id = 1;
        id = g_next_id++;
    }
    return id;
}

jlong register_engine(std::shared_ptr<EngineHandle> handle) {
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    jlong id = next_handle_id_locked();
    g_engines[id] = std::move(handle);
    return id;
}

std::shared_ptr<EngineHandle> find_engine(jlong id) {
    if (id <= 0) return nullptr;
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    auto it = g_engines.find(id);
    return it != g_engines.end() ? it->second : nullptr;
}

std::shared_ptr<EngineHandle> take_engine(jlong id) {
    if (id <= 0) return nullptr;
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    auto it = g_engines.find(id);
    if (it == g_engines.end()) return nullptr;
    auto handle = std::move(it->second);
    g_engines.erase(it);
    return handle;
}

jlong register_vad(std::shared_ptr<VadHandle> handle) {
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    jlong id = next_handle_id_locked();
    g_vads[id] = std::move(handle);
    return id;
}

std::shared_ptr<VadHandle> find_vad(jlong id) {
    if (id <= 0) return nullptr;
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    auto it = g_vads.find(id);
    return it != g_vads.end() ? it->second : nullptr;
}

std::shared_ptr<VadHandle> take_vad(jlong id) {
    if (id <= 0) return nullptr;
    std::lock_guard<std::mutex> lock(g_registry_mutex);
    auto it = g_vads.find(id);
    if (it == g_vads.end()) return nullptr;
    auto handle = std::move(it->second);
    g_vads.erase(it);
    return handle;
}

bool on_abort(void * user_data) {
    auto * flag = static_cast<std::atomic<bool> *>(user_data);
    return flag != nullptr && flag->load(std::memory_order_relaxed);
}

void on_log(transcribe_log_level level, const char * msg, void *) {
    if (!msg) return;
    switch (level) {
        case TRANSCRIBE_LOG_LEVEL_ERROR:
            LOGE("%s", msg);
            break;
        case TRANSCRIBE_LOG_LEVEL_WARN:
            LOGW("%s", msg);
            break;
        case TRANSCRIBE_LOG_LEVEL_INFO:
            LOGI("%s", msg);
            break;
        default:
            break;
    }
}

std::once_flag g_log_once;

void init_logging_once() {
    std::call_once(g_log_once, []() {
        transcribe_log_set(on_log, nullptr);
    });
}

void sanitize_pcm(float * data, size_t count) {
    for (size_t i = 0; i < count; ++i) {
        if (!std::isfinite(data[i])) {
            data[i] = 0.0f;
        }
    }
}

/**
 * Converts standard NUL-terminated UTF-8 into UTF-16 (replacing any malformed or truncated sequence
 * with U+FFFD) so JNI NewString never trips Android CheckJNI on 4-byte supplementary code points or
 * partial UTF-8 bytes.
 */
std::u16string utf8_to_utf16(const char * src) {
    std::u16string out;
    if (src == nullptr) return out;
    const auto * bytes = reinterpret_cast<const uint8_t *>(src);
    size_t i = 0;
    while (bytes[i] != 0) {
        uint8_t b0 = bytes[i];
        if (b0 < 0x80) {
            out.push_back(static_cast<char16_t>(b0));
            i += 1;
        } else if (b0 >= 0xC2 && b0 <= 0xDF) {
            uint8_t b1 = bytes[i + 1];
            if ((b1 & 0xC0) == 0x80) {
                uint32_t cp = ((static_cast<uint32_t>(b0 & 0x1F)) << 6) | (b1 & 0x3F);
                out.push_back(static_cast<char16_t>(cp));
                i += 2;
            } else {
                out.push_back(u'\uFFFD');
                i += 1;
            }
        } else if (b0 >= 0xE0 && b0 <= 0xEF) {
            uint8_t b1 = bytes[i + 1];
            uint8_t lo = (b0 == 0xE0) ? 0xA0 : 0x80;
            uint8_t hi = (b0 == 0xED) ? 0x9F : 0xBF;
            if (b1 < lo || b1 > hi) {
                out.push_back(u'\uFFFD');
                i += 1;
            } else {
                uint8_t b2 = bytes[i + 2];
                if ((b2 & 0xC0) != 0x80) {
                    out.push_back(u'\uFFFD');
                    i += 2;
                } else {
                    uint32_t cp = ((static_cast<uint32_t>(b0 & 0x0F)) << 12)
                                | ((static_cast<uint32_t>(b1 & 0x3F)) << 6)
                                | (b2 & 0x3F);
                    out.push_back(static_cast<char16_t>(cp));
                    i += 3;
                }
            }
        } else if (b0 >= 0xF0 && b0 <= 0xF4) {
            uint8_t b1 = bytes[i + 1];
            uint8_t lo = (b0 == 0xF0) ? 0x90 : 0x80;
            uint8_t hi = (b0 == 0xF4) ? 0x8F : 0xBF;
            if (b1 < lo || b1 > hi) {
                out.push_back(u'\uFFFD');
                i += 1;
            } else {
                uint8_t b2 = bytes[i + 2];
                if ((b2 & 0xC0) != 0x80) {
                    out.push_back(u'\uFFFD');
                    i += 2;
                } else {
                    uint8_t b3 = bytes[i + 3];
                    if ((b3 & 0xC0) != 0x80) {
                        out.push_back(u'\uFFFD');
                        i += 3;
                    } else {
                        uint32_t cp = ((static_cast<uint32_t>(b0 & 0x07)) << 18)
                                    | ((static_cast<uint32_t>(b1 & 0x3F)) << 12)
                                    | ((static_cast<uint32_t>(b2 & 0x3F)) << 6)
                                    | (b3 & 0x3F);
                        cp -= 0x10000;
                        out.push_back(static_cast<char16_t>(0xD800 | (cp >> 10)));
                        out.push_back(static_cast<char16_t>(0xDC00 | (cp & 0x3FF)));
                        i += 4;
                    }
                }
            }
        } else {
            out.push_back(u'\uFFFD');
            i += 1;
        }
    }
    return out;
}

jstring new_jstring_utf8(JNIEnv * env, const char * utf8) {
    std::u16string u16 = utf8_to_utf16(utf8);
    const jchar * chars = u16.empty()
        ? reinterpret_cast<const jchar *>(u"")
        : reinterpret_cast<const jchar *>(u16.data());
    return env->NewString(chars, static_cast<jsize>(u16.size()));
}

} // namespace

extern "C" {

JNIEXPORT jlong JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeOpen(
        JNIEnv * env,
        jclass,
        jstring jModelPath,
        jint nThreads) {
    init_logging_once();

    if (jModelPath == nullptr) return 0;
    const char * path = env->GetStringUTFChars(jModelPath, nullptr);
    if (!path) return 0;

    transcribe_model_load_params lp;
    transcribe_model_load_params_init(&lp);
    lp.backend = TRANSCRIBE_BACKEND_CPU;
    lp.no_mmap = false;

    transcribe_session_params sp;
    transcribe_session_params_init(&sp);
    sp.n_threads = nThreads > 0 ? static_cast<int>(nThreads) : 4;
    sp.kv_type = TRANSCRIBE_KV_TYPE_F16;

    transcribe_session * session = nullptr;
    transcribe_status st = transcribe_open(path, &lp, &sp, &session);
    env->ReleaseStringUTFChars(jModelPath, path);

    if (st != TRANSCRIBE_OK || session == nullptr) {
        LOGE("transcribe_open failed: %d (%s)", st, transcribe_status_string(st));
        return 0;
    }

    auto handle = std::make_shared<EngineHandle>();
    handle->session = session;
    transcribe_set_abort_callback(session, on_abort, &handle->abort_flag);

    const transcribe_model * model = transcribe_get_model(session);
    LOGI("Opened model variant=%s backend=%s threads=%d",
         model ? transcribe_model_variant_string(model) : "unknown",
         model ? transcribe_model_backend(model) : "unknown",
         sp.n_threads);

    return register_engine(std::move(handle));
}

JNIEXPORT void JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeRequestAbort(
        JNIEnv *,
        jclass,
        jlong id) {
    auto handle = find_engine(id);
    if (!handle) return;
    handle->abort_flag.store(true, std::memory_order_relaxed);
}

JNIEXPORT jstring JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeTranscribe(
        JNIEnv * env,
        jclass,
        jlong id,
        jfloatArray jPcm,
        jstring jLanguage,
        jboolean cleanStyle) {
    if (id <= 0 || jPcm == nullptr) return new_jstring_utf8(env, "");
    auto handle = find_engine(id);
    if (!handle) return new_jstring_utf8(env, "");

    jsize len = env->GetArrayLength(jPcm);
    if (len < 320) return new_jstring_utf8(env, ""); // < 20ms

    std::vector<float> pcm(static_cast<size_t>(len));
    env->GetFloatArrayRegion(jPcm, 0, len, pcm.data());
    if (env->ExceptionCheck()) {
        env->ExceptionClear();
        return nullptr;
    }
    sanitize_pcm(pcm.data(), pcm.size());

    std::string langStr;
    const char * langPtr = nullptr;
    if (jLanguage != nullptr) {
        const char * raw = env->GetStringUTFChars(jLanguage, nullptr);
        if (raw == nullptr) return nullptr;
        if (raw[0] != '\0') {
            langStr = raw;
            langPtr = langStr.c_str();
        }
        env->ReleaseStringUTFChars(jLanguage, raw);
    }

    std::lock_guard<std::mutex> lock(handle->run_mutex);
    if (handle->session == nullptr || handle->closing.load(std::memory_order_acquire)) {
        return nullptr;
    }
    handle->abort_flag.store(false, std::memory_order_relaxed);

    transcribe_run_params rp;
    transcribe_run_params_init(&rp);
    rp.task = TRANSCRIBE_TASK_TRANSCRIBE;
    rp.timestamps = TRANSCRIBE_TIMESTAMPS_NONE;
    rp.language = langPtr;
    rp.transcript_style = cleanStyle
        ? TRANSCRIBE_TRANSCRIPT_STYLE_CLEAN
        : TRANSCRIBE_TRANSCRIPT_STYLE_VERBATIM;

    transcribe_status st = transcribe_run(handle->session, pcm.data(), static_cast<int>(len), &rp);
    if (st == TRANSCRIBE_ERR_ABORTED) {
        LOGI("transcribe_run aborted");
        return new_jstring_utf8(env, "");
    }
    if (st != TRANSCRIBE_OK && st != TRANSCRIBE_ERR_OUTPUT_TRUNCATED && st != TRANSCRIBE_ERR_OUTPUT_REPETITION) {
        LOGE("transcribe_run failed: %d (%s)", st, transcribe_status_string(st));
        return nullptr;
    }

    const char * text = transcribe_full_text(handle->session);
    return new_jstring_utf8(env, text ? text : "");
}

JNIEXPORT void JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeClose(
        JNIEnv *,
        jclass,
        jlong id) {
    auto handle = take_engine(id);
    if (!handle) return;
    handle->closing.store(true, std::memory_order_release);
    handle->abort_flag.store(true, std::memory_order_relaxed);
    std::lock_guard<std::mutex> lock(handle->run_mutex);
    if (handle->session != nullptr) {
        transcribe_session_free(handle->session);
        handle->session = nullptr;
    }
}

JNIEXPORT jstring JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeVersion(
        JNIEnv * env,
        jclass) {
    return new_jstring_utf8(env, transcribe_version());
}

JNIEXPORT jlong JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeVadOpen(
        JNIEnv * env,
        jclass,
        jstring jModelPath) {
    init_logging_once();

    if (jModelPath == nullptr) return 0;
    const char * path = env->GetStringUTFChars(jModelPath, nullptr);
    if (!path) return 0;

    transcribe_model_load_params lp;
    transcribe_model_load_params_init(&lp);
    lp.backend = TRANSCRIBE_BACKEND_CPU;
    lp.no_mmap = false;

    transcribe_model * model = nullptr;
    transcribe_status st = transcribe_model_load_file(path, &lp, &model);
    env->ReleaseStringUTFChars(jModelPath, path);

    if (st != TRANSCRIBE_OK || model == nullptr) {
        LOGE("VAD model load failed: %d (%s)", st, transcribe_status_string(st));
        return 0;
    }

    if ((transcribe_model_roles(model) & TRANSCRIBE_ROLE_VAD) == 0) {
        LOGE("Model does not support TRANSCRIBE_ROLE_VAD");
        transcribe_model_free(model);
        return 0;
    }

    transcribe_vad_session_params vp;
    transcribe_vad_session_params_init(&vp);
    vp.n_threads = 1;

    transcribe_vad_session * session = nullptr;
    st = transcribe_vad_session_init(model, &vp, &session);
    if (st != TRANSCRIBE_OK || session == nullptr) {
        LOGE("transcribe_vad_session_init failed: %d (%s)", st, transcribe_status_string(st));
        transcribe_model_free(model);
        return 0;
    }

    auto handle = std::make_shared<VadHandle>();
    handle->model = model;
    handle->session = session;
    LOGI("Opened Silero VAD variant=%s", transcribe_model_variant_string(model));
    return register_vad(std::move(handle));
}

JNIEXPORT jfloat JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeVadFeed(
        JNIEnv * env,
        jclass,
        jlong id,
        jfloatArray jPcm,
        jint offset,
        jint length) {
    if (id <= 0 || jPcm == nullptr || offset < 0 || length < 0) return -2.0f;
    auto handle = find_vad(id);
    if (!handle) return -2.0f;
    jsize arrLen = env->GetArrayLength(jPcm);
    if (offset > arrLen || length > arrLen - offset) return -2.0f;
    if (length == 0) return -1.0f;

    float stackBuf[1024];
    std::vector<float> heapBuf;
    float * pcmPtr = stackBuf;
    if (length > 1024) {
        heapBuf.resize(static_cast<size_t>(length));
        pcmPtr = heapBuf.data();
    }

    env->GetFloatArrayRegion(jPcm, offset, length, pcmPtr);
    if (env->ExceptionCheck()) {
        env->ExceptionClear();
        return -2.0f;
    }
    sanitize_pcm(pcmPtr, static_cast<size_t>(length));

    std::lock_guard<std::mutex> lock(handle->mutex);
    if (handle->session == nullptr) return -2.0f;

    transcribe_status st = transcribe_vad_stream_feed(handle->session, pcmPtr, static_cast<int>(length));
    if (st != TRANSCRIBE_OK) {
        LOGW("transcribe_vad_stream_feed failed: %d (%s)", st, transcribe_status_string(st));
        return -2.0f;
    }

    transcribe_vad_result res;
    transcribe_vad_result_init(&res);
    if (transcribe_vad_get_result(handle->session, &res) != TRANSCRIBE_OK) {
        return -2.0f;
    }
    if (res.n_probs <= 0) {
        return -1.0f;
    }

    const float * probs = transcribe_vad_probs(handle->session);
    if (probs == nullptr) {
        return -2.0f;
    }

    float maxProb = 0.0f;
    for (int32_t i = 0; i < res.n_probs; ++i) {
        float p = probs[i];
        if (std::isfinite(p)) {
            maxProb = std::max(maxProb, std::min(1.0f, std::max(0.0f, p)));
        }
    }
    return maxProb;
}

JNIEXPORT void JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeVadReset(
        JNIEnv *,
        jclass,
        jlong id) {
    auto handle = find_vad(id);
    if (!handle) return;
    std::lock_guard<std::mutex> lock(handle->mutex);
    if (handle->session != nullptr) {
        transcribe_vad_stream_reset(handle->session);
    }
}

JNIEXPORT void JNICALL
Java_io_github_sabopura_violatv_playback_LocalAsrEngine_nativeVadClose(
        JNIEnv *,
        jclass,
        jlong id) {
    auto handle = take_vad(id);
    if (!handle) return;
    std::lock_guard<std::mutex> lock(handle->mutex);
    if (handle->session != nullptr) {
        transcribe_vad_session_free(handle->session);
        handle->session = nullptr;
    }
    if (handle->model != nullptr) {
        transcribe_model_free(handle->model);
        handle->model = nullptr;
    }
}

} // extern "C"
