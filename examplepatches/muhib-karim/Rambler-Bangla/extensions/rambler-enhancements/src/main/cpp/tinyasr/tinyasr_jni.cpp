/*
 * Thin JNI bridge to libtinyasr.a (dkaraush/tinyasr, Apache-2.0 License).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
#include <jni.h>
#include <android/log.h>
#include <atomic>
#include <cerrno>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>

#include "tinyasr.h"

#define LOG_TAG "RamblerTinyAsrJni"

// Rust std references prctl() for optional thread/VMA naming; stub it out so
// libtinyasr_jni.so has zero prctl imports and passes check-imports.cmake strictly.
extern "C" int __wrap_prctl(int /*option*/, ...) {
    errno = ENOSYS;
    return -1;
}

namespace {

std::atomic<int64_t> g_abort_epoch{0};
std::mutex g_err_mutex;
std::string g_last_error;

void set_last_error(const char *msg) {
    std::lock_guard<std::mutex> lock(g_err_mutex);
    g_last_error = msg ? msg : "";
}

std::string jstring_to_utf8(JNIEnv *env, jstring jstr) {
    if (!jstr) return "";
    const char *chars = env->GetStringUTFChars(jstr, nullptr);
    if (!chars) return "";
    std::string out(chars);
    env->ReleaseStringUTFChars(jstr, chars);
    return out;
}

jstring utf8_to_jstring(JNIEnv *env, const char *s) {
    return env->NewStringUTF(s ? s : "");
}

struct TinyAsrHolder {
    tinyasr_models *models = nullptr;
    std::mutex mu;
};

} // namespace

extern "C" {

JNIEXPORT jint JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeVersion(JNIEnv *, jclass) {
    return static_cast<jint>(tinyasr_version());
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeGetLastError(JNIEnv *env, jclass) {
    std::lock_guard<std::mutex> lock(g_err_mutex);
    return utf8_to_jstring(env, g_last_error.c_str());
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeAbort(JNIEnv *, jclass) {
    g_abort_epoch.fetch_add(1, std::memory_order_release);
}

JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeCurrentAbortEpoch(JNIEnv *, jclass) {
    return static_cast<jlong>(g_abort_epoch.load(std::memory_order_acquire));
}

JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeLoadFile(
        JNIEnv *env, jclass, jstring jAsrPath, jstring jVadPath, jint threads) {
    std::string asrPath = jstring_to_utf8(env, jAsrPath);
    std::string vadPath = jstring_to_utf8(env, jVadPath);
    if (asrPath.empty() || vadPath.empty()) {
        set_last_error("TinyASR model or VAD path is empty");
        return 0;
    }
    char err[512];
    std::memset(err, 0, sizeof(err));
    tinyasr_models *m = tinyasr_load_file(asrPath.c_str(), vadPath.c_str(), err, sizeof(err));
    if (!m) {
        set_last_error(err[0] ? err : "tinyasr_load_file returned null");
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "tinyasr_load_file failed: %s", err);
        return 0;
    }
    if (threads > 0) {
        tinyasr_set_threads(m, static_cast<uint32_t>(threads));
    }
    set_last_error("");
    auto *holder = new TinyAsrHolder();
    holder->models = m;
    return reinterpret_cast<jlong>(holder);
}

JNIEXPORT jobjectArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeGetLanguages(
        JNIEnv *env, jclass, jlong handle) {
    auto *holder = reinterpret_cast<TinyAsrHolder *>(handle);
    if (!holder || !holder->models) return nullptr;
    std::lock_guard<std::mutex> lock(holder->mu);
    uint32_t count = tinyasr_lang_count(holder->models);
    jclass strCls = env->FindClass("java/lang/String");
    if (!strCls) return nullptr;
    jobjectArray arr = env->NewObjectArray(static_cast<jsize>(count), strCls, nullptr);
    if (!arr) return nullptr;
    for (uint32_t i = 0; i < count; ++i) {
        const char *code = tinyasr_lang(holder->models, i);
        jstring s = utf8_to_jstring(env, code ? code : "");
        env->SetObjectArrayElement(arr, static_cast<jsize>(i), s);
        env->DeleteLocalRef(s);
    }
    return arr;
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeTranscribeFileJson(
        JNIEnv *env, jclass, jlong handle, jstring jLang, jfloatArray jPcm,
        jint sampleCount, jint beam, jstring jContextTitle, jstring jContextDesc,
        jlong expectedAbortEpoch) {
    auto *holder = reinterpret_cast<TinyAsrHolder *>(handle);
    if (!holder || !holder->models || !jPcm || sampleCount <= 0) {
        return utf8_to_jstring(env, "[]");
    }
    jsize arrLen = env->GetArrayLength(jPcm);
    jint n = sampleCount < arrLen ? sampleCount : arrLen;
    if (n <= 0) return utf8_to_jstring(env, "[]");

    std::string lang = jstring_to_utf8(env, jLang);
    if (lang.empty()) lang = "bn";
    std::string ctxTitle = jstring_to_utf8(env, jContextTitle);
    std::string ctxDesc = jstring_to_utf8(env, jContextDesc);

    std::vector<float> pcm(static_cast<size_t>(n));
    env->GetFloatArrayRegion(jPcm, 0, n, pcm.data());

    std::lock_guard<std::mutex> lock(holder->mu);
    auto is_aborted = [&]() {
        return g_abort_epoch.load(std::memory_order_acquire) != static_cast<int64_t>(expectedAbortEpoch);
    };
    if (is_aborted()) {
        return utf8_to_jstring(env, "[]");
    }
    char err[512];
    std::memset(err, 0, sizeof(err));
    uint32_t effBeam = beam > 0 ? static_cast<uint32_t>(beam) : 4u;
    tinyasr_file *f = tinyasr_file_new(holder->models, lang.c_str(), effBeam, err, sizeof(err));
    if (!f) {
        set_last_error(err[0] ? err : "tinyasr_file_new failed");
        return utf8_to_jstring(env, "[]");
    }
    if (!ctxTitle.empty() || !ctxDesc.empty()) {
        tinyasr_file_set_context(f,
                ctxTitle.empty() ? nullptr : ctxTitle.c_str(),
                ctxDesc.empty() ? nullptr : ctxDesc.c_str(),
                nullptr, 1.5f);
    }
    // Feed in 1-second chunks so abort takes effect promptly on long audio.
    constexpr size_t CHUNK_SAMPLES = 16000;
    std::string piecesJson = "[";
    bool firstPiece = true;
    auto drain = [&]() {
        while (!is_aborted()) {
            const char *chunkJson = tinyasr_file_next(f);
            if (!chunkJson) break;
            if (chunkJson[0] == '\0') continue;
            if (!firstPiece) piecesJson.push_back(',');
            piecesJson.append(chunkJson);
            firstPiece = false;
        }
    };
    size_t offset = 0;
    while (offset < pcm.size()) {
        if (is_aborted()) {
            tinyasr_file_free(f);
            return utf8_to_jstring(env, "[]");
        }
        size_t take = pcm.size() - offset;
        if (take > CHUNK_SAMPLES) take = CHUNK_SAMPLES;
        tinyasr_file_push(f, pcm.data() + offset, take);
        drain();
        offset += take;
    }
    if (!is_aborted()) {
        tinyasr_file_finish(f);
        drain();
    }
    tinyasr_file_free(f);
    if (is_aborted()) {
        return utf8_to_jstring(env, "[]");
    }
    piecesJson.push_back(']');
    set_last_error("");
    return utf8_to_jstring(env, piecesJson.c_str());
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFree(
        JNIEnv *, jclass, jlong handle) {
    auto *holder = reinterpret_cast<TinyAsrHolder *>(handle);
    if (!holder) return;
    {
        std::lock_guard<std::mutex> lock(holder->mu);
        if (holder->models) {
            tinyasr_free(holder->models);
            holder->models = nullptr;
        }
    }
    delete holder;
}

} // extern "C"
