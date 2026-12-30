#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "tinyasr.h"

static void throw_illegal_state(JNIEnv *env, const char *msg) {
    jclass cls = (*env)->FindClass(env, "java/lang/IllegalStateException");
    if (cls != NULL) {
        (*env)->ThrowNew(env, cls, msg != NULL ? msg : "TinyASR native error");
    }
}

static double monotonic_seconds(void) {
    struct timespec ts;
    if (clock_gettime(CLOCK_MONOTONIC, &ts) != 0) {
        return 0.0;
    }
    return (double)ts.tv_sec + (double)ts.tv_nsec * 1e-9;
}

typedef struct {
    char *data;
    size_t len;
    size_t cap;
} str_buf;

static int str_buf_append(str_buf *b, const char *s, size_t n) {
    if (b->len + n + 1 > b->cap) {
        size_t new_cap = b->cap == 0 ? 1024 : b->cap * 2;
        while (new_cap < b->len + n + 1) {
            new_cap *= 2;
        }
        char *next = (char *)realloc(b->data, new_cap);
        if (next == NULL) {
            return 0;
        }
        b->data = next;
        b->cap = new_cap;
    }
    memcpy(b->data + b->len, s, n);
    b->len += n;
    b->data[b->len] = '\0';
    return 1;
}

JNIEXPORT jlong JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeOpen(
        JNIEnv *env, jclass cls, jstring jAsrPath, jstring jVadPath, jint threads) {
    (void)cls;
    if (jAsrPath == NULL || jVadPath == NULL) {
        throw_illegal_state(env, "TinyASR model or VAD path is null");
        return 0L;
    }
    const char *asrPath = (*env)->GetStringUTFChars(env, jAsrPath, NULL);
    const char *vadPath = (*env)->GetStringUTFChars(env, jVadPath, NULL);
    if (asrPath == NULL || vadPath == NULL) {
        if (asrPath != NULL) (*env)->ReleaseStringUTFChars(env, jAsrPath, asrPath);
        if (vadPath != NULL) (*env)->ReleaseStringUTFChars(env, jVadPath, vadPath);
        throw_illegal_state(env, "Out of memory reading TinyASR paths");
        return 0L;
    }

    char err[512];
    err[0] = '\0';
    tinyasr_models *models = tinyasr_load_file(asrPath, vadPath, err, sizeof(err));

    (*env)->ReleaseStringUTFChars(env, jAsrPath, asrPath);
    (*env)->ReleaseStringUTFChars(env, jVadPath, vadPath);

    if (models == NULL) {
        throw_illegal_state(env, err[0] != '\0' ? err : "Failed to load TinyASR model");
        return 0L;
    }

    uint32_t eff_threads = threads > 0 ? (uint32_t)threads : 1u;
    tinyasr_set_threads(models, eff_threads);
    return (jlong)(intptr_t)models;
}

JNIEXPORT void JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeClose(
        JNIEnv *env, jclass cls, jlong handle) {
    (void)env;
    (void)cls;
    if (handle != 0L) {
        tinyasr_models *models = (tinyasr_models *)(intptr_t)handle;
        tinyasr_free(models);
    }
}

JNIEXPORT jobjectArray JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeGetLanguages(
        JNIEnv *env, jclass cls, jlong handle) {
    (void)cls;
    jclass strCls = (*env)->FindClass(env, "java/lang/String");
    if (strCls == NULL) return NULL;
    if (handle == 0L) {
        return (*env)->NewObjectArray(env, 0, strCls, NULL);
    }
    tinyasr_models *models = (tinyasr_models *)(intptr_t)handle;
    uint32_t count = tinyasr_lang_count(models);
    jobjectArray arr = (*env)->NewObjectArray(env, (jsize)count, strCls, NULL);
    if (arr == NULL) return NULL;
    for (uint32_t i = 0; i < count; i++) {
        const char *code = tinyasr_lang(models, i);
        jstring s = (*env)->NewStringUTF(env, code != NULL ? code : "");
        (*env)->SetObjectArrayElement(env, arr, (jsize)i, s);
        (*env)->DeleteLocalRef(env, s);
    }
    return arr;
}

JNIEXPORT jstring JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeTranscribeFile(
        JNIEnv *env, jclass cls, jlong handle, jfloatArray jPcm, jstring jLang, jint beam) {
    (void)cls;
    if (handle == 0L || jPcm == NULL || jLang == NULL) {
        throw_illegal_state(env, "Invalid arguments to TinyASR transcribe");
        return NULL;
    }
    tinyasr_models *models = (tinyasr_models *)(intptr_t)handle;
    const char *lang = (*env)->GetStringUTFChars(env, jLang, NULL);
    if (lang == NULL) {
        throw_illegal_state(env, "Out of memory reading language");
        return NULL;
    }

    char err[512];
    err[0] = '\0';
    uint32_t eff_beam = beam >= 0 ? (uint32_t)beam : 0u;
    tinyasr_file *f = tinyasr_file_new(models, lang, eff_beam, err, sizeof(err));
    (*env)->ReleaseStringUTFChars(env, jLang, lang);
    if (f == NULL) {
        throw_illegal_state(env, err[0] != '\0' ? err : "Failed to create TinyASR file recognizer");
        return NULL;
    }

    jsize total = (*env)->GetArrayLength(env, jPcm);
    jfloat *pcm = (*env)->GetFloatArrayElements(env, jPcm, NULL);
    if (pcm == NULL) {
        tinyasr_file_free(f);
        throw_illegal_state(env, "Failed to access PCM array");
        return NULL;
    }

    str_buf out = {0};
    if (!str_buf_append(&out, "[", 1)) {
        (*env)->ReleaseFloatArrayElements(env, jPcm, pcm, JNI_ABORT);
        tinyasr_file_free(f);
        throw_illegal_state(env, "Out of memory");
        return NULL;
    }

    int first_chunk = 1;
    const size_t chunk_samples = 16000 * 4;
    size_t offset = 0;
    while (offset < (size_t)total) {
        size_t n = (size_t)total - offset;
        if (n > chunk_samples) n = chunk_samples;
        tinyasr_file_push(f, pcm + offset, n);
        offset += n;
        const char *piece;
        while ((piece = tinyasr_file_next(f)) != NULL) {
            if (!first_chunk) {
                if (!str_buf_append(&out, ",", 1)) break;
            }
            first_chunk = 0;
            if (!str_buf_append(&out, piece, strlen(piece))) break;
        }
    }

    (*env)->ReleaseFloatArrayElements(env, jPcm, pcm, JNI_ABORT);

    tinyasr_file_finish(f);
    const char *piece;
    while ((piece = tinyasr_file_next(f)) != NULL) {
        if (!first_chunk) {
            if (!str_buf_append(&out, ",", 1)) break;
        }
        first_chunk = 0;
        if (!str_buf_append(&out, piece, strlen(piece))) break;
    }
    tinyasr_file_free(f);

    str_buf_append(&out, "]", 1);
    jstring result = (*env)->NewStringUTF(env, out.data != NULL ? out.data : "[]");
    free(out.data);
    return result;
}

JNIEXPORT jlong JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeSessionOpen(
        JNIEnv *env, jclass cls, jlong handle, jstring jLang, jint beam, jboolean lowCpu) {
    (void)cls;
    if (handle == 0L || jLang == NULL) {
        throw_illegal_state(env, "Invalid arguments to TinyASR session");
        return 0L;
    }
    tinyasr_models *models = (tinyasr_models *)(intptr_t)handle;
    const char *lang = (*env)->GetStringUTFChars(env, jLang, NULL);
    if (lang == NULL) {
        throw_illegal_state(env, "Out of memory reading language");
        return 0L;
    }
    char err[512];
    err[0] = '\0';
    uint32_t eff_beam = beam >= 0 ? (uint32_t)beam : 0u;
    tinyasr_session *session = tinyasr_session_new(
            models, lang, monotonic_seconds, eff_beam, lowCpu ? 1 : 0, err, sizeof(err));
    (*env)->ReleaseStringUTFChars(env, jLang, lang);
    if (session == NULL) {
        throw_illegal_state(env, err[0] != '\0' ? err : "Failed to start TinyASR session");
        return 0L;
    }
    return (jlong)(intptr_t)session;
}

JNIEXPORT jstring JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeSessionPush(
        JNIEnv *env, jclass cls, jlong sessionHandle, jfloatArray jPcm, jint offset, jint length) {
    (void)cls;
    if (sessionHandle == 0L || jPcm == NULL || length <= 0) {
        return (*env)->NewStringUTF(env, "[]");
    }
    jsize total = (*env)->GetArrayLength(env, jPcm);
    if (offset < 0 || offset + length > total) {
        throw_illegal_state(env, "PCM slice out of bounds");
        return NULL;
    }
    jfloat *pcm = (*env)->GetFloatArrayElements(env, jPcm, NULL);
    if (pcm == NULL) {
        throw_illegal_state(env, "Failed to access PCM array");
        return NULL;
    }
    tinyasr_session *session = (tinyasr_session *)(intptr_t)sessionHandle;
    const char *events = tinyasr_session_push(session, pcm + offset, (size_t)length);
    (*env)->ReleaseFloatArrayElements(env, jPcm, pcm, JNI_ABORT);
    return (*env)->NewStringUTF(env, events != NULL ? events : "[]");
}

JNIEXPORT jstring JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeSessionFinish(
        JNIEnv *env, jclass cls, jlong sessionHandle) {
    (void)cls;
    if (sessionHandle == 0L) {
        return (*env)->NewStringUTF(env, "[]");
    }
    tinyasr_session *session = (tinyasr_session *)(intptr_t)sessionHandle;
    const char *events = tinyasr_session_finish(session);
    return (*env)->NewStringUTF(env, events != NULL ? events : "[]");
}

JNIEXPORT void JNICALL
Java_dev_electroundead_gboardvoice_TinyAsrNative_nativeSessionClose(
        JNIEnv *env, jclass cls, jlong sessionHandle) {
    (void)env;
    (void)cls;
    if (sessionHandle != 0L) {
        tinyasr_session *session = (tinyasr_session *)(intptr_t)sessionHandle;
        tinyasr_session_free(session);
    }
}
