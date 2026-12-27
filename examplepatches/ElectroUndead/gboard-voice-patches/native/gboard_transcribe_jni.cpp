#include <jni.h>
#include <android/log.h>
#include <cstdint>
#include <mutex>
#include <string>
#include <vector>
#include "transcribe.h"

#define LOG_TAG "GboardTranscribeJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

struct SessionHolder {
    std::mutex mutex;
    struct transcribe_session * session = nullptr;
};

static void jni_log_callback(transcribe_log_level level, const char * text, void *) {
    if (!text) return;
    if (level == TRANSCRIBE_LOG_LEVEL_ERROR) {
        LOGE("%s", text);
    } else if (level == TRANSCRIBE_LOG_LEVEL_WARN) {
        LOGI("[W] %s", text);
    }
}

static std::once_flag g_log_once;

extern "C" {

JNIEXPORT jlong JNICALL
Java_dev_electroundead_gboardvoice_TranscribeNative_nativeOpen(
        JNIEnv * env,
        jclass,
        jstring jModelPath,
        jint threads) {
    std::call_once(g_log_once, []() {
        transcribe_log_set(jni_log_callback, nullptr);
    });
    if (!jModelPath) return 0;
    const char * path = env->GetStringUTFChars(jModelPath, nullptr);
    if (!path) return 0;

    struct transcribe_model_load_params loadParams;
    transcribe_model_load_params_init(&loadParams);
    loadParams.no_mmap = false;

    struct transcribe_session_params sessParams;
    transcribe_session_params_init(&sessParams);
    sessParams.n_threads = threads > 0 ? static_cast<int>(threads) : 4;

    struct transcribe_session * session = nullptr;
    transcribe_status st = transcribe_open(path, &loadParams, &sessParams, &session);
    env->ReleaseStringUTFChars(jModelPath, path);

    if (st != TRANSCRIBE_OK || !session) {
        LOGE("transcribe_open failed: %d (%s)", (int) st, transcribe_status_string((int) st));
        return 0;
    }
    auto * holder = new SessionHolder();
    holder->session = session;
    LOGI("transcribe_open ok, version=%s, threads=%d", transcribe_version(), sessParams.n_threads);
    return reinterpret_cast<jlong>(holder);
}

JNIEXPORT jstring JNICALL
Java_dev_electroundead_gboardvoice_TranscribeNative_nativeTranscribe(
        JNIEnv * env,
        jclass,
        jlong handle,
        jfloatArray jPcm,
        jstring jLang) {
    if (handle == 0 || !jPcm) return env->NewStringUTF("");
    auto * holder = reinterpret_cast<SessionHolder *>(handle);
    jsize len = env->GetArrayLength(jPcm);
    if (len <= 0) return env->NewStringUTF("");

    std::vector<float> pcm(static_cast<size_t>(len));
    env->GetFloatArrayRegion(jPcm, 0, len, pcm.data());

    std::string lang;
    if (jLang) {
        const char * cLang = env->GetStringUTFChars(jLang, nullptr);
        if (cLang) {
            lang.assign(cLang);
            env->ReleaseStringUTFChars(jLang, cLang);
        }
    }

    std::lock_guard<std::mutex> lock(holder->mutex);
    if (!holder->session) return env->NewStringUTF("");

    struct transcribe_run_params runParams;
    transcribe_run_params_init(&runParams);
    if (!lang.empty()) {
        runParams.language = lang.c_str();
    }

    transcribe_status st = transcribe_run(holder->session, pcm.data(), static_cast<int>(len), &runParams);
    if (st != TRANSCRIBE_OK &&
        st != TRANSCRIBE_ERR_OUTPUT_TRUNCATED &&
        st != TRANSCRIBE_ERR_OUTPUT_REPETITION) {
        LOGE("transcribe_run failed: %d (%s)", (int) st, transcribe_status_string((int) st));
        return env->NewStringUTF("");
    }
    const char * text = transcribe_full_text(holder->session);
    return env->NewStringUTF(text ? text : "");
}

JNIEXPORT void JNICALL
Java_dev_electroundead_gboardvoice_TranscribeNative_nativeClose(
        JNIEnv *,
        jclass,
        jlong handle) {
    if (handle == 0) return;
    auto * holder = reinterpret_cast<SessionHolder *>(handle);
    {
        std::lock_guard<std::mutex> lock(holder->mutex);
        if (holder->session) {
            transcribe_session_free(holder->session);
            holder->session = nullptr;
        }
    }
    delete holder;
}

}