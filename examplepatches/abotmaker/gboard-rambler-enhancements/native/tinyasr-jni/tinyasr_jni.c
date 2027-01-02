#define _GNU_SOURCE
#include <jni.h>
#include <malloc.h>
#include <sched.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "guard.h"

static void write_err_out(JNIEnv *env, jobjectArray err_out, const char *msg) {
    if (err_out == NULL || msg == NULL) {
        return;
    }
    if ((*env)->GetArrayLength(env, err_out) > 0) {
        jstring s = (*env)->NewStringUTF(env, msg);
        if (s != NULL) {
            (*env)->SetObjectArrayElement(env, err_out, 0, s);
            (*env)->DeleteLocalRef(env, s);
        }
    }
}

/* After a guarded call: turns a panic in it into a Java exception. */
static int throw_if_panicked(JNIEnv *env) {
    if (!guard_take_panic()) {
        return 0;
    }
    jclass type = (*env)->FindClass(env, "java/lang/IllegalStateException");
    if (type != NULL) {
        (*env)->ThrowNew(env, type, "TinyASR ran into an internal error");
        (*env)->DeleteLocalRef(env, type);
    }
    return 1;
}

/* Freeing happens in finally blocks, where an exception would skip what comes next. */
static void ignore_panic(void) {
    (void)guard_take_panic();
}

/* Official big-core pinning helper from tinyasr.h. */
static int pin_to_big_cores(void) {
    int cap[CPU_SETSIZE];
    int n = 0;
    int max_cap = 0;
    int big = 0;
    for (; n < CPU_SETSIZE; n++) {
        char path[64];
        snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d/cpu_capacity", n);
        FILE *f = fopen(path, "r");
        if (f == NULL) {
            break;
        }
        if (fscanf(f, "%d", &cap[n]) != 1) {
            cap[n] = 0;
        }
        fclose(f);
        if (cap[n] > max_cap) {
            max_cap = cap[n];
        }
    }
    cpu_set_t set;
    CPU_ZERO(&set);
    for (int i = 0; i < n; i++) {
        if (max_cap > 0 && cap[i] * 10 >= max_cap * 9) {
            CPU_SET(i, &set);
            big++;
        }
    }
    if (big > 0) {
        sched_setaffinity(0, sizeof(set), &set);
    }
    return big;
}

JNIEXPORT jint JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeVersion(
    JNIEnv *env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)tinyasr_version();
}

JNIEXPORT jint JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativePinToBigCores(
    JNIEnv *env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)pin_to_big_cores();
}

JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeLoadModels(
    JNIEnv *env, jclass clazz, jstring j_asr_path, jstring j_vad_path, jobjectArray err_out) {
    (void)clazz;
    if (j_asr_path == NULL || j_vad_path == NULL) {
        write_err_out(env, err_out, "asrPath and vadPath must not be null");
        return 0;
    }
    const char *asr_path = (*env)->GetStringUTFChars(env, j_asr_path, NULL);
    const char *vad_path = (*env)->GetStringUTFChars(env, j_vad_path, NULL);
    if (asr_path == NULL || vad_path == NULL) {
        if (asr_path != NULL) (*env)->ReleaseStringUTFChars(env, j_asr_path, asr_path);
        if (vad_path != NULL) (*env)->ReleaseStringUTFChars(env, j_vad_path, vad_path);
        write_err_out(env, err_out, "failed to read UTF path strings");
        return 0;
    }

    char err[512];
    err[0] = '\0';
    tinyasr_models *models = guarded_tinyasr_load_file(asr_path, vad_path, err, sizeof(err));

    (*env)->ReleaseStringUTFChars(env, j_asr_path, asr_path);
    (*env)->ReleaseStringUTFChars(env, j_vad_path, vad_path);

    if (models == NULL) {
        write_err_out(env, err_out, guard_take_panic() ? "tinyasr_load_file panicked"
                : err[0] != '\0' ? err : "tinyasr_load_file failed");
        return 0;
    }
    return (jlong)(uintptr_t)models;
}

JNIEXPORT jboolean JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSetParagraphs(
    JNIEnv *env, jclass clazz, jlong models_handle, jstring j_path, jobjectArray err_out) {
    (void)clazz;
    if (models_handle == 0) {
        return JNI_FALSE;
    }
    const char *path = j_path != NULL ? (*env)->GetStringUTFChars(env, j_path, NULL) : NULL;
    if (j_path != NULL && path == NULL) {
        write_err_out(env, err_out, "failed to read path string");
        return JNI_FALSE;
    }
    char err[512];
    err[0] = '\0';
    int ok = guarded_tinyasr_set_para_file(
        (tinyasr_models *)(uintptr_t)models_handle, path, err, sizeof(err));
    if (path != NULL) {
        (*env)->ReleaseStringUTFChars(env, j_path, path);
    }
    int panicked = guard_take_panic();
    if (ok != 1) {
        write_err_out(env, err_out, panicked ? "tinyasr_set_para_file panicked"
                : err[0] != '\0' ? err : "tinyasr_set_para_file failed");
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFreeModels(
    JNIEnv *env, jclass clazz, jlong models_handle) {
    (void)env;
    (void)clazz;
    if (models_handle != 0) {
        guarded_tinyasr_free((tinyasr_models *)(uintptr_t)models_handle);
        ignore_panic();
#ifdef M_PURGE
        mallopt(M_PURGE, 0);
#endif
    }
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSetThreads(
    JNIEnv *env, jclass clazz, jlong models_handle, jint threads) {
    (void)env;
    (void)clazz;
    if (models_handle != 0 && threads > 0) {
        guarded_tinyasr_set_threads((tinyasr_models *)(uintptr_t)models_handle, (uint32_t)threads);
        throw_if_panicked(env);
    }
}

JNIEXPORT jobjectArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeModelLanguages(
    JNIEnv *env, jclass clazz, jlong models_handle) {
    (void)clazz;
    jclass str_cls = (*env)->FindClass(env, "java/lang/String");
    if (str_cls == NULL) {
        return NULL;
    }
    if (models_handle == 0) {
        return (*env)->NewObjectArray(env, 0, str_cls, NULL);
    }
    const tinyasr_models *models = (const tinyasr_models *)(uintptr_t)models_handle;
    uint32_t count = tinyasr_lang_count(models);
    jobjectArray result = (*env)->NewObjectArray(env, (jsize)count, str_cls, NULL);
    if (result == NULL) {
        return NULL;
    }
    for (uint32_t i = 0; i < count; i++) {
        const char *code = tinyasr_lang(models, i);
        if (code != NULL) {
            jstring s = (*env)->NewStringUTF(env, code);
            if (s != NULL) {
                (*env)->SetObjectArrayElement(env, result, (jsize)i, s);
                (*env)->DeleteLocalRef(env, s);
            }
        }
    }
    return result;
}

JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSessionNew(
    JNIEnv *env,
    jclass clazz,
    jlong models_handle,
    jstring j_lang,
    jint beam,
    jboolean low_cpu,
    jobjectArray err_out) {
    (void)clazz;
    if (models_handle == 0 || j_lang == NULL) {
        write_err_out(env, err_out, "modelsHandle and lang must be valid");
        return 0;
    }
    const char *lang = (*env)->GetStringUTFChars(env, j_lang, NULL);
    if (lang == NULL) {
        write_err_out(env, err_out, "failed to read lang string");
        return 0;
    }
    char err[512];
    err[0] = '\0';
    tinyasr_session *session = guarded_tinyasr_session_new(
        (const tinyasr_models *)(uintptr_t)models_handle,
        lang,
        NULL,
        beam >= 0 ? (uint32_t)beam : 0,
        low_cpu ? 1 : 0,
        err,
        sizeof(err));
    (*env)->ReleaseStringUTFChars(env, j_lang, lang);
    if (session == NULL) {
        write_err_out(env, err_out, guard_take_panic() ? "tinyasr_session_new panicked"
                : err[0] != '\0' ? err : "tinyasr_session_new failed");
        return 0;
    }
    return (jlong)(uintptr_t)session;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSessionSetContext(
    JNIEnv *env,
    jclass clazz,
    jlong session_handle,
    jstring j_title,
    jstring j_desc,
    jstring j_caption,
    jfloat score) {
    (void)clazz;
    if (session_handle == 0) {
        return;
    }
    const char *title = j_title != NULL ? (*env)->GetStringUTFChars(env, j_title, NULL) : NULL;
    const char *desc = j_desc != NULL ? (*env)->GetStringUTFChars(env, j_desc, NULL) : NULL;
    const char *caption = j_caption != NULL ? (*env)->GetStringUTFChars(env, j_caption, NULL) : NULL;
    guarded_tinyasr_session_set_context(
        (tinyasr_session *)(uintptr_t)session_handle, title, desc, caption, (float)score);
    if (title != NULL) (*env)->ReleaseStringUTFChars(env, j_title, title);
    if (desc != NULL) (*env)->ReleaseStringUTFChars(env, j_desc, desc);
    if (caption != NULL) (*env)->ReleaseStringUTFChars(env, j_caption, caption);
    throw_if_panicked(env);
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSessionPush(
    JNIEnv *env, jclass clazz, jlong session_handle, jfloatArray j_pcm, jint offset, jint length) {
    (void)clazz;
    if (session_handle == 0 || j_pcm == NULL || offset < 0 || length <= 0) {
        return NULL;
    }
    jsize total = (*env)->GetArrayLength(env, j_pcm);
    if (offset > total || length > total - offset) {
        return NULL;
    }
    jfloat *buf = (*env)->GetFloatArrayElements(env, j_pcm, NULL);
    if (buf == NULL) {
        return NULL;
    }
    const char *json = guarded_tinyasr_session_push(
        (tinyasr_session *)(uintptr_t)session_handle, buf + offset, (size_t)length);
    (*env)->ReleaseFloatArrayElements(env, j_pcm, buf, JNI_ABORT);
    if (throw_if_panicked(env)) {
        return NULL;
    }
    return json != NULL ? (*env)->NewStringUTF(env, json) : NULL;
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSessionFinish(
    JNIEnv *env, jclass clazz, jlong session_handle) {
    (void)clazz;
    if (session_handle == 0) {
        return NULL;
    }
    const char *json = guarded_tinyasr_session_finish((tinyasr_session *)(uintptr_t)session_handle);
    if (throw_if_panicked(env)) {
        return NULL;
    }
    return json != NULL ? (*env)->NewStringUTF(env, json) : NULL;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeSessionFree(
    JNIEnv *env, jclass clazz, jlong session_handle) {
    (void)env;
    (void)clazz;
    if (session_handle != 0) {
        guarded_tinyasr_session_free((tinyasr_session *)(uintptr_t)session_handle);
        ignore_panic();
    }
}

/* A finished recording, read again as a whole: far faster than live, for the same quality. */
JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFileNew(
    JNIEnv *env, jclass clazz, jlong models_handle, jstring j_lang, jint beam, jobjectArray err_out) {
    (void)clazz;
    if (models_handle == 0 || j_lang == NULL) {
        write_err_out(env, err_out, "modelsHandle and lang must be valid");
        return 0;
    }
    const char *lang = (*env)->GetStringUTFChars(env, j_lang, NULL);
    if (lang == NULL) {
        write_err_out(env, err_out, "failed to read lang string");
        return 0;
    }
    char err[512];
    err[0] = '\0';
    tinyasr_file *file = guarded_tinyasr_file_new(
        (const tinyasr_models *)(uintptr_t)models_handle,
        lang,
        beam >= 0 ? (uint32_t)beam : 0,
        err,
        sizeof(err));
    (*env)->ReleaseStringUTFChars(env, j_lang, lang);
    if (file == NULL) {
        write_err_out(env, err_out, guard_take_panic() ? "tinyasr_file_new panicked"
                : err[0] != '\0' ? err : "tinyasr_file_new failed");
        return 0;
    }
    return (jlong)(uintptr_t)file;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFileSetContext(
    JNIEnv *env, jclass clazz, jlong file_handle, jstring j_words, jfloat score) {
    (void)clazz;
    if (file_handle == 0 || j_words == NULL) {
        return;
    }
    const char *words = (*env)->GetStringUTFChars(env, j_words, NULL);
    if (words != NULL) {
        guarded_tinyasr_file_set_context(
            (tinyasr_file *)(uintptr_t)file_handle, NULL, words, NULL, (float)score);
        (*env)->ReleaseStringUTFChars(env, j_words, words);
        throw_if_panicked(env);
    }
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFilePush(
    JNIEnv *env, jclass clazz, jlong file_handle, jfloatArray j_pcm) {
    (void)clazz;
    if (file_handle == 0 || j_pcm == NULL) {
        return;
    }
    jsize length = (*env)->GetArrayLength(env, j_pcm);
    jfloat *buf = (*env)->GetFloatArrayElements(env, j_pcm, NULL);
    if (buf != NULL) {
        guarded_tinyasr_file_push((tinyasr_file *)(uintptr_t)file_handle, buf, (size_t)length);
        (*env)->ReleaseFloatArrayElements(env, j_pcm, buf, JNI_ABORT);
        throw_if_panicked(env);
    }
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFileFinish(
    JNIEnv *env, jclass clazz, jlong file_handle) {
    (void)env;
    (void)clazz;
    if (file_handle != 0) {
        guarded_tinyasr_file_finish((tinyasr_file *)(uintptr_t)file_handle);
        throw_if_panicked(env);
    }
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFileNext(
    JNIEnv *env, jclass clazz, jlong file_handle) {
    (void)clazz;
    if (file_handle == 0) {
        return NULL;
    }
    const char *json = guarded_tinyasr_file_next((tinyasr_file *)(uintptr_t)file_handle);
    if (throw_if_panicked(env)) {
        return NULL;
    }
    return json != NULL ? (*env)->NewStringUTF(env, json) : NULL;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeFileFree(
    JNIEnv *env, jclass clazz, jlong file_handle) {
    (void)env;
    (void)clazz;
    if (file_handle != 0) {
        guarded_tinyasr_file_free((tinyasr_file *)(uintptr_t)file_handle);
        ignore_panic();
    }
}

static uint8_t *read_file(JNIEnv *env, jstring j_path, size_t *len_out) {
    const char *path = j_path != NULL ? (*env)->GetStringUTFChars(env, j_path, NULL) : NULL;
    if (path == NULL) {
        return NULL;
    }
    FILE *f = fopen(path, "rb");
    (*env)->ReleaseStringUTFChars(env, j_path, path);
    if (f == NULL) {
        return NULL;
    }
    uint8_t *data = NULL;
    long len = fseek(f, 0, SEEK_END) == 0 ? ftell(f) : -1;
    if (len > 0 && fseek(f, 0, SEEK_SET) == 0) {
        data = malloc((size_t)len);
        if (data != NULL && fread(data, 1, (size_t)len, f) != (size_t)len) {
            free(data);
            data = NULL;
        }
    }
    fclose(f);
    *len_out = data != NULL ? (size_t)len : 0;
    return data;
}

static TinylidModel *load_lid(JNIEnv *env, jstring j_lid_path, jstring j_vad_path) {
    TinylidModel *lid = NULL;
    size_t len = 0;
    uint8_t *data = read_file(env, j_lid_path, &len);
    if (data != NULL) {
        lid = guarded_tinylid_load(data, len);
        free(data);
    }
    if (lid == NULL) {
        return NULL;
    }
    data = read_file(env, j_vad_path, &len);
    int ready = data != NULL && guarded_tinylid_set_vad(lid, data, len) == 0;
    free(data);
    if (!ready) {
        guarded_tinylid_free(lid);
        return NULL;
    }
    return lid;
}

/*
 * How likely each of `langs` is spoken in 16 kHz mono audio, from its first max_speech samples of
 * speech; 0 for a language the model doesn't know. NULL when the files can't be used or there is
 * less than min_speech samples of speech. The model is only in memory during the call.
 */
JNIEXPORT jfloatArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative_nativeLanguageScores(
    JNIEnv *env,
    jclass clazz,
    jstring j_lid_path,
    jstring j_vad_path,
    jfloatArray j_pcm,
    jint min_speech,
    jint max_speech,
    jobjectArray j_langs) {
    (void)clazz;
    if (j_pcm == NULL || j_langs == NULL || min_speech <= 0 || max_speech < min_speech) {
        return NULL;
    }
    TinylidModel *lid = load_lid(env, j_lid_path, j_vad_path);
    if (lid == NULL) {
        throw_if_panicked(env);
        return NULL;
    }
    jfloatArray result = NULL;
    jsize length = (*env)->GetArrayLength(env, j_pcm);
    uint32_t known = tinylid_num_languages(lid);
    float *speech = length > 0 ? malloc((size_t)length * sizeof(float)) : NULL;
    float *probs = malloc((known > 0 ? known : 1) * sizeof(float));
    int64_t heard = -1;
    if (speech != NULL && probs != NULL) {
        jfloat *pcm = (*env)->GetFloatArrayElements(env, j_pcm, NULL);
        if (pcm != NULL) {
            heard = guarded_tinylid_speech(lid, pcm, (size_t)length, speech);
            (*env)->ReleaseFloatArrayElements(env, j_pcm, pcm, JNI_ABORT);
        }
    }
    if (heard > max_speech) {
        heard = max_speech;
    }
    if (heard >= min_speech
            && guarded_tinylid_predict(lid, speech, (size_t)heard, 16000, 0, probs) == 0) {
        jsize count = (*env)->GetArrayLength(env, j_langs);
        result = (*env)->NewFloatArray(env, count);
        for (jsize i = 0; result != NULL && i < count; i++) {
            jstring j_lang = (jstring)(*env)->GetObjectArrayElement(env, j_langs, i);
            const char *lang =
                j_lang != NULL ? (*env)->GetStringUTFChars(env, j_lang, NULL) : NULL;
            jfloat score = 0.0f;
            for (uint32_t k = 0; lang != NULL && k < known; k++) {
                const char *code = tinylid_language(lid, k);
                if (code != NULL && strcmp(code, lang) == 0) {
                    score = probs[k];
                }
            }
            (*env)->SetFloatArrayRegion(env, result, i, 1, &score);
            if (lang != NULL) {
                (*env)->ReleaseStringUTFChars(env, j_lang, lang);
            }
            if (j_lang != NULL) {
                (*env)->DeleteLocalRef(env, j_lang);
            }
        }
    }
    free(speech);
    free(probs);
    int panicked = throw_if_panicked(env);
    guarded_tinylid_free(lid);
    ignore_panic();
    return panicked ? NULL : result;
}
