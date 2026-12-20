/*
 * Pure-C11 ONNX Runtime JNI shim dynamically resolved against libonnxruntime.so.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */

#include <android/log.h>
#include <dlfcn.h>
#include <jni.h>
#include <limits.h>
#include <pthread.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "include/rambler_ort_abi.h"

#ifndef RTLD_NOLOAD
#define RTLD_NOLOAD 0
#endif

#define LOG_TAG "RamblerOrtJni"
#define MAX_TENSORS 32
#define MAX_TENSOR_RANK 16

_Static_assert(sizeof(jlong) == sizeof(int64_t), "jlong must match int64_t");
_Static_assert(sizeof(jint) == sizeof(int32_t), "jint must match int32_t");
_Static_assert(sizeof(jfloat) == sizeof(float), "jfloat must match float");
_Static_assert(sizeof(jboolean) == sizeof(uint8_t), "jboolean must match uint8_t");

typedef const OrtApiBase* (*OrtGetApiBaseFn)(void);

typedef struct RamblerOrtSession {
    OrtSession* session;
} RamblerOrtSession;

typedef struct InputPin {
    int type_idx;
    jarray j_arr;
    void* c_ptr;
    const char* name;
    int64_t shape[MAX_TENSOR_RANK];
    jsize shape_len;
    OrtValue* tensor;
} InputPin;

enum {
    TIDX_FLOAT = 0,
    TIDX_INT64 = 1,
    TIDX_INT32 = 2,
    TIDX_BOOL = 3,
    TIDX_COUNT = 4
};

static const ONNXTensorElementDataType kOrtTypes[TIDX_COUNT] = {
    ONNX_TENSOR_ELEMENT_DATA_TYPE_FLOAT,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT64,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT32,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_BOOL
};
static const size_t kElemSizes[TIDX_COUNT] = {
    sizeof(float), sizeof(int64_t), sizeof(int32_t), sizeof(uint8_t)
};
static const char* const kArrSigs[TIDX_COUNT] = {"[F", "[J", "[I", "[Z"};

static pthread_mutex_t g_init_mutex = PTHREAD_MUTEX_INITIALIZER;
static char g_ort_lib_path[512] = {0};
static const OrtApiBase* g_api_base = NULL;
static const OrtApi* g_api = NULL;
static OrtEnv* g_env = NULL;
static OrtMemoryInfo* g_cpu_mem = NULL;
static OrtAllocator* g_alloc = NULL;

static jclass g_cls_runtime = NULL;
static jclass g_cls_object = NULL;
static jclass g_cls_arr[TIDX_COUNT] = {NULL, NULL, NULL, NULL};

static int cache_global_cls(JNIEnv* env, const char* name, jclass* out) {
    jclass local = (*env)->FindClass(env, name);
    if (local == NULL || (*env)->ExceptionCheck(env)) {
        if (local != NULL) (*env)->DeleteLocalRef(env, local);
        return -1;
    }
    jclass global = (jclass)(*env)->NewGlobalRef(env, local);
    (*env)->DeleteLocalRef(env, local);
    if (global == NULL) return -1;
    *out = global;
    return 0;
}

static void release_cached_classes(JNIEnv* env) {
    if (env == NULL) return;
    if (g_cls_runtime != NULL) { (*env)->DeleteGlobalRef(env, g_cls_runtime); g_cls_runtime = NULL; }
    if (g_cls_object != NULL) { (*env)->DeleteGlobalRef(env, g_cls_object); g_cls_object = NULL; }
    for (int i = 0; i < TIDX_COUNT; i++) {
        if (g_cls_arr[i] != NULL) { (*env)->DeleteGlobalRef(env, g_cls_arr[i]); g_cls_arr[i] = NULL; }
    }
}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved) {
    (void)reserved;
    JNIEnv* env = NULL;
    if (vm == NULL || (*vm)->GetEnv(vm, (void**)&env, JNI_VERSION_1_6) != JNI_OK || env == NULL) {
        return JNI_ERR;
    }
    if (cache_global_cls(env, "java/lang/RuntimeException", &g_cls_runtime) != 0
            || cache_global_cls(env, "java/lang/Object", &g_cls_object) != 0) {
        release_cached_classes(env);
        return JNI_ERR;
    }
    for (int i = 0; i < TIDX_COUNT; i++) {
        if (cache_global_cls(env, kArrSigs[i], &g_cls_arr[i]) != 0) {
            release_cached_classes(env);
            return JNI_ERR;
        }
    }
    return JNI_VERSION_1_6;
}

JNIEXPORT void JNICALL JNI_OnUnload(JavaVM* vm, void* reserved) {
    (void)reserved;
    JNIEnv* env = NULL;
    if (vm != NULL && (*vm)->GetEnv(vm, (void**)&env, JNI_VERSION_1_6) == JNI_OK && env != NULL) {
        release_cached_classes(env);
    }
}

static void throw_runtime(JNIEnv* env, const char* msg) {
    if (env == NULL || (*env)->ExceptionCheck(env)) return;
    const char* text = msg != NULL ? msg : "ONNX Runtime error";
    if (g_cls_runtime != NULL) {
        (*env)->ThrowNew(env, g_cls_runtime, text);
        return;
    }
    jclass cls = (*env)->FindClass(env, "java/lang/RuntimeException");
    if (cls != NULL) {
        (*env)->ThrowNew(env, cls, text);
        (*env)->DeleteLocalRef(env, cls);
    }
}

static int check_ort_status(JNIEnv* env, const OrtApi* api, OrtStatus* status, const char* ctx) {
    if (status == NULL) return 0;
    const char* ort_msg = (api != NULL && api->GetErrorMessage != NULL)
            ? api->GetErrorMessage(status) : "unknown ORT status";
    char buf[512];
    snprintf(buf, sizeof(buf), "%s: %s", ctx != NULL ? ctx : "ORT", ort_msg != NULL ? ort_msg : "");
    if (api != NULL && api->ReleaseStatus != NULL) api->ReleaseStatus(status);
    throw_runtime(env, buf);
    return -1;
}

static void* lookup_ort_symbol(const char* path) {
    if (path == NULL || path[0] == '\0') return NULL;
    void* handle = dlopen(path, RTLD_NOW | RTLD_NOLOAD);
    if (handle == NULL) handle = dlopen(path, RTLD_NOW | RTLD_LOCAL);
    return handle != NULL ? dlsym(handle, "OrtGetApiBase") : NULL;
}

static int ensure_ort_initialized(JNIEnv* env) {
    if (env == NULL) return -1;
    pthread_mutex_lock(&g_init_mutex);
    if (g_api_base != NULL && g_api != NULL && g_env != NULL && g_cpu_mem != NULL && g_alloc != NULL) {
        pthread_mutex_unlock(&g_init_mutex);
        return 0;
    }
    if (g_api_base == NULL) {
        void* sym = lookup_ort_symbol(g_ort_lib_path);
        if (sym == NULL) sym = lookup_ort_symbol("libonnxruntime.so");
        if (sym == NULL) sym = dlsym(RTLD_DEFAULT, "OrtGetApiBase");
        if (sym == NULL) {
            pthread_mutex_unlock(&g_init_mutex);
            throw_runtime(env, "OrtGetApiBase symbol unavailable; load libonnxruntime.so first");
            return -1;
        }
        g_api_base = ((OrtGetApiBaseFn)sym)();
        if (g_api_base == NULL || g_api_base->GetApi == NULL) {
            g_api_base = NULL;
            pthread_mutex_unlock(&g_init_mutex);
            throw_runtime(env, "OrtGetApiBase returned NULL table");
            return -1;
        }
    }
    if (g_api == NULL) {
        static const uint32_t versions[] = {ORT_API_VERSION, 24u, 23u, 22u, 21u, 17u};
        for (size_t i = 0; i < sizeof(versions) / sizeof(versions[0]); i++) {
            g_api = g_api_base->GetApi(versions[i]);
            if (g_api != NULL) break;
        }
        if (g_api == NULL) {
            pthread_mutex_unlock(&g_init_mutex);
            throw_runtime(env, "Failed to resolve compatible OrtApi table");
            return -1;
        }
    }
    if (g_env == NULL && check_ort_status(env, g_api,
            g_api->CreateEnv(ORT_LOGGING_LEVEL_WARNING, "RamblerOrt", &g_env), "CreateEnv") != 0) {
        pthread_mutex_unlock(&g_init_mutex);
        return -1;
    }
    if (g_cpu_mem == NULL && check_ort_status(env, g_api,
            g_api->CreateCpuMemoryInfo(OrtArenaAllocator, OrtMemTypeDefault, &g_cpu_mem),
            "CreateCpuMemoryInfo") != 0) {
        pthread_mutex_unlock(&g_init_mutex);
        return -1;
    }
    if (g_alloc == NULL && check_ort_status(env, g_api,
            g_api->GetAllocatorWithDefaultOptions(&g_alloc),
            "GetAllocatorWithDefaultOptions") != 0) {
        pthread_mutex_unlock(&g_init_mutex);
        return -1;
    }
    pthread_mutex_unlock(&g_init_mutex);
    return 0;
}

static int type_idx_for_ort(int ort_type) {
    switch (ort_type) {
        case ONNX_TENSOR_ELEMENT_DATA_TYPE_FLOAT: return TIDX_FLOAT;
        case ONNX_TENSOR_ELEMENT_DATA_TYPE_INT64: return TIDX_INT64;
        case ONNX_TENSOR_ELEMENT_DATA_TYPE_INT32: return TIDX_INT32;
        case ONNX_TENSOR_ELEMENT_DATA_TYPE_BOOL:  return TIDX_BOOL;
        default: return -1;
    }
}

static int check_jarray_type(JNIEnv* env, jobject arr, int tidx) {
    if (env == NULL || arr == NULL || tidx < 0 || tidx >= TIDX_COUNT) return 0;
    jclass cached = g_cls_arr[tidx];
    if (cached != NULL) {
        jboolean ok = (*env)->IsInstanceOf(env, arr, cached);
        return (ok == JNI_TRUE && !(*env)->ExceptionCheck(env)) ? 1 : 0;
    }
    jclass local = (*env)->FindClass(env, kArrSigs[tidx]);
    if (local == NULL || (*env)->ExceptionCheck(env)) {
        if (local != NULL) (*env)->DeleteLocalRef(env, local);
        return 0;
    }
    jboolean ok = (*env)->IsInstanceOf(env, arr, local);
    (*env)->DeleteLocalRef(env, local);
    return (ok == JNI_TRUE && !(*env)->ExceptionCheck(env)) ? 1 : 0;
}

static void* pin_input_array(JNIEnv* env, int tidx, jarray jbuf) {
    switch (tidx) {
        case TIDX_FLOAT: return (*env)->GetFloatArrayElements(env, (jfloatArray)jbuf, NULL);
        case TIDX_INT64: return (*env)->GetLongArrayElements(env, (jlongArray)jbuf, NULL);
        case TIDX_INT32: return (*env)->GetIntArrayElements(env, (jintArray)jbuf, NULL);
        case TIDX_BOOL:  return (*env)->GetBooleanArrayElements(env, (jbooleanArray)jbuf, NULL);
        default: return NULL;
    }
}

static void unpin_input_array(JNIEnv* env, int tidx, jarray jbuf, void* c_ptr) {
    switch (tidx) {
        case TIDX_FLOAT: (*env)->ReleaseFloatArrayElements(env, (jfloatArray)jbuf, (jfloat*)c_ptr, JNI_ABORT); break;
        case TIDX_INT64: (*env)->ReleaseLongArrayElements(env, (jlongArray)jbuf, (jlong*)c_ptr, JNI_ABORT); break;
        case TIDX_INT32: (*env)->ReleaseIntArrayElements(env, (jintArray)jbuf, (jint*)c_ptr, JNI_ABORT); break;
        case TIDX_BOOL:  (*env)->ReleaseBooleanArrayElements(env, (jbooleanArray)jbuf, (jboolean*)c_ptr, JNI_ABORT); break;
        default: break;
    }
}

static jarray make_output_array(JNIEnv* env, ONNXTensorElementDataType out_type, const void* raw, jsize n) {
    int tidx = type_idx_for_ort((int)out_type);
    if (tidx < 0) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "Unhandled output type=%d", (int)out_type);
        return NULL;
    }
    jarray arr = NULL;
    switch (tidx) {
        case TIDX_FLOAT: arr = (*env)->NewFloatArray(env, n); break;
        case TIDX_INT64: arr = (*env)->NewLongArray(env, n); break;
        case TIDX_INT32: arr = (*env)->NewIntArray(env, n); break;
        case TIDX_BOOL:  arr = (*env)->NewBooleanArray(env, n); break;
        default: return NULL;
    }
    if (arr == NULL || (*env)->ExceptionCheck(env)) {
        if (arr != NULL) (*env)->DeleteLocalRef(env, arr);
        return NULL;
    }
    if (n > 0) {
        switch (tidx) {
            case TIDX_FLOAT: (*env)->SetFloatArrayRegion(env, (jfloatArray)arr, 0, n, (const jfloat*)raw); break;
            case TIDX_INT64: (*env)->SetLongArrayRegion(env, (jlongArray)arr, 0, n, (const jlong*)raw); break;
            case TIDX_INT32: (*env)->SetIntArrayRegion(env, (jintArray)arr, 0, n, (const jint*)raw); break;
            case TIDX_BOOL:  (*env)->SetBooleanArrayRegion(env, (jbooleanArray)arr, 0, n, (const jboolean*)raw); break;
            default: break;
        }
        if ((*env)->ExceptionCheck(env)) {
            (*env)->DeleteLocalRef(env, arr);
            return NULL;
        }
    }
    return arr;
}

static int compute_elem_count(const int64_t* dims, jsize rank, size_t* out_count) {
    if (out_count == NULL) return -1;
    size_t count = 1u;
    for (jsize i = 0; i < rank; i++) {
        if (dims[i] < 0) return -1;
        size_t d = (size_t)dims[i];
        if (d == 0u) { count = 0u; continue; }
        if (count > SIZE_MAX / d) return -1;
        count *= d;
    }
    if (count > (size_t)INT32_MAX) return -1;
    *out_count = count;
    return 0;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerOrtBridge_nativeSetOrtLibraryPath(
        JNIEnv* env, jclass clazz, jstring j_path) {
    (void)clazz;
    if (env == NULL || j_path == NULL) return;
    const char* utf = (*env)->GetStringUTFChars(env, j_path, NULL);
    if (utf == NULL || (*env)->ExceptionCheck(env)) {
        if (utf != NULL) (*env)->ReleaseStringUTFChars(env, j_path, utf);
        return;
    }
    pthread_mutex_lock(&g_init_mutex);
    snprintf(g_ort_lib_path, sizeof(g_ort_lib_path), "%s", utf);
    pthread_mutex_unlock(&g_init_mutex);
    (*env)->ReleaseStringUTFChars(env, j_path, utf);
}

JNIEXPORT jstring JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerOrtBridge_nativeGetOrtVersion(
        JNIEnv* env, jclass clazz) {
    (void)clazz;
    if (ensure_ort_initialized(env) != 0) return NULL;
    const char* ver = (g_api_base != NULL && g_api_base->GetVersionString != NULL)
            ? g_api_base->GetVersionString() : "unknown";
    return (*env)->NewStringUTF(env, ver != NULL ? ver : "unknown");
}

JNIEXPORT jlong JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerOrtBridge_nativeCreateSession(
        JNIEnv* env, jclass clazz, jstring j_path, jint threads) {
    (void)clazz;
    if (env == NULL || j_path == NULL) {
        throw_runtime(env, "Model path is null");
        return 0;
    }
    if (ensure_ort_initialized(env) != 0) return 0;
    const char* model_path = (*env)->GetStringUTFChars(env, j_path, NULL);
    if (model_path == NULL || (*env)->ExceptionCheck(env)) {
        if (model_path != NULL) (*env)->ReleaseStringUTFChars(env, j_path, model_path);
        throw_runtime(env, "OutOfMemory reading model path");
        return 0;
    }

    OrtSessionOptions* opts = NULL;
    OrtSession* sess = NULL;
    int t = (int)threads < 1 ? 1 : ((int)threads > 4 ? 4 : (int)threads);
    if (check_ort_status(env, g_api, g_api->CreateSessionOptions(&opts), "CreateSessionOptions") != 0
            || opts == NULL) {
        (*env)->ReleaseStringUTFChars(env, j_path, model_path);
        return 0;
    }
    if (check_ort_status(env, g_api, g_api->SetIntraOpNumThreads(opts, t), "SetIntraOpNumThreads") != 0
            || check_ort_status(env, g_api, g_api->SetInterOpNumThreads(opts, 1), "SetInterOpNumThreads") != 0
            || check_ort_status(env, g_api,
                g_api->SetSessionGraphOptimizationLevel(opts, ORT_ENABLE_ALL),
                "SetSessionGraphOptimizationLevel") != 0) {
        g_api->ReleaseSessionOptions(opts);
        (*env)->ReleaseStringUTFChars(env, j_path, model_path);
        return 0;
    }
    OrtStatus* st = g_api->CreateSession(g_env, model_path, opts, &sess);
    g_api->ReleaseSessionOptions(opts);
    (*env)->ReleaseStringUTFChars(env, j_path, model_path);
    if (check_ort_status(env, g_api, st, "CreateSession") != 0 || sess == NULL) return 0;

    RamblerOrtSession* wrapper = (RamblerOrtSession*)calloc(1, sizeof(RamblerOrtSession));
    if (wrapper == NULL) {
        g_api->ReleaseSession(sess);
        throw_runtime(env, "OutOfMemory allocating session wrapper");
        return 0;
    }
    wrapper->session = sess;
    return (jlong)(uintptr_t)wrapper;
}

JNIEXPORT void JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerOrtBridge_nativeReleaseSession(
        JNIEnv* env, jclass clazz, jlong ptr) {
    (void)env;
    (void)clazz;
    if (ptr == 0) return;
    RamblerOrtSession* wrapper = (RamblerOrtSession*)(uintptr_t)ptr;
    if (wrapper->session != NULL && g_api != NULL) {
        g_api->ReleaseSession(wrapper->session);
        wrapper->session = NULL;
    }
    free(wrapper);
}

JNIEXPORT jobjectArray JNICALL
Java_dev_abotmaker_ramblerenhancements_RamblerOrtBridge_nativeRun(
        JNIEnv* env, jclass clazz, jlong ptr,
        jobjectArray in_names, jintArray in_types, jobjectArray in_buffers, jobjectArray in_shapes,
        jobjectArray out_names, jintArray out_types_out, jobjectArray out_shapes_out) {
    (void)clazz;
    if (ptr == 0) { throw_runtime(env, "ORT session already released"); return NULL; }
    if (ensure_ort_initialized(env) != 0) return NULL;
    if (in_names == NULL || in_types == NULL || in_buffers == NULL || in_shapes == NULL || out_names == NULL) {
        throw_runtime(env, "Null tensor arguments passed to RamblerOrtBridge.nativeRun");
        return NULL;
    }
    RamblerOrtSession* wrapper = (RamblerOrtSession*)(uintptr_t)ptr;
    if (wrapper->session == NULL) { throw_runtime(env, "ORT session handle is null"); return NULL; }

    jsize n_in = (*env)->GetArrayLength(env, in_names);
    jsize n_out = (*env)->GetArrayLength(env, out_names);
    if (n_in < 0 || n_in > MAX_TENSORS || n_out <= 0 || n_out > MAX_TENSORS) {
        throw_runtime(env, "Invalid input/output tensor count");
        return NULL;
    }
    if ((*env)->GetArrayLength(env, in_types) != n_in
            || (*env)->GetArrayLength(env, in_buffers) != n_in
            || (*env)->GetArrayLength(env, in_shapes) != n_in) {
        throw_runtime(env, "Mismatched input metadata array lengths");
        return NULL;
    }

    jint raw_in_types[MAX_TENSORS];
    if (n_in > 0) {
        (*env)->GetIntArrayRegion(env, in_types, 0, n_in, raw_in_types);
        if ((*env)->ExceptionCheck(env)) {
            throw_runtime(env, "OutOfMemory reading input types");
            return NULL;
        }
    }

    InputPin pins[MAX_TENSORS] = {{0}};
    jstring j_in_refs[MAX_TENSORS] = {NULL};
    const char* c_in_names[MAX_TENSORS] = {NULL};
    const OrtValue* c_in_vals[MAX_TENSORS] = {NULL};
    jstring j_out_refs[MAX_TENSORS] = {NULL};
    const char* c_out_names[MAX_TENSORS] = {NULL};
    OrtValue* c_out_vals[MAX_TENSORS] = {NULL};

    jobjectArray result = NULL;
    jsize out_types_len = out_types_out != NULL ? (*env)->GetArrayLength(env, out_types_out) : 0;
    jsize out_shapes_len = out_shapes_out != NULL ? (*env)->GetArrayLength(env, out_shapes_out) : 0;

    for (jsize i = 0; i < n_in; i++) {
        jobject jname_obj = (*env)->GetObjectArrayElement(env, in_names, i);
        jobject jbuf_obj = (*env)->ExceptionCheck(env) ? NULL : (*env)->GetObjectArrayElement(env, in_buffers, i);
        jobject jshape_obj = (*env)->ExceptionCheck(env) ? NULL : (*env)->GetObjectArrayElement(env, in_shapes, i);
        if ((*env)->ExceptionCheck(env) || jname_obj == NULL || jbuf_obj == NULL || jshape_obj == NULL) {
            if (jname_obj != NULL) (*env)->DeleteLocalRef(env, jname_obj);
            if (jbuf_obj != NULL) (*env)->DeleteLocalRef(env, jbuf_obj);
            if (jshape_obj != NULL) (*env)->DeleteLocalRef(env, jshape_obj);
            if (!(*env)->ExceptionCheck(env)) throw_runtime(env, "Null input tensor name, buffer, or shape");
            goto cleanup;
        }

        j_in_refs[i] = (jstring)jname_obj;
        pins[i].name = (*env)->GetStringUTFChars(env, j_in_refs[i], NULL);
        if (pins[i].name == NULL || (*env)->ExceptionCheck(env)) {
            (*env)->DeleteLocalRef(env, jshape_obj);
            (*env)->DeleteLocalRef(env, jbuf_obj);
            throw_runtime(env, "OutOfMemory reading input tensor name");
            goto cleanup;
        }
        c_in_names[i] = pins[i].name;

        jlongArray jshape = (jlongArray)jshape_obj;
        pins[i].shape_len = (*env)->GetArrayLength(env, jshape);
        if (pins[i].shape_len < 0 || pins[i].shape_len > MAX_TENSOR_RANK) {
            (*env)->DeleteLocalRef(env, jshape);
            (*env)->DeleteLocalRef(env, jbuf_obj);
            throw_runtime(env, "Input tensor rank out of bounds");
            goto cleanup;
        }
        if (pins[i].shape_len > 0) {
            (*env)->GetLongArrayRegion(env, jshape, 0, pins[i].shape_len, (jlong*)pins[i].shape);
            if ((*env)->ExceptionCheck(env)) {
                (*env)->DeleteLocalRef(env, jshape);
                (*env)->DeleteLocalRef(env, jbuf_obj);
                throw_runtime(env, "Failed reading input shape");
                goto cleanup;
            }
        }
        (*env)->DeleteLocalRef(env, jshape);

        size_t expected_elems = 0u;
        if (compute_elem_count(pins[i].shape, pins[i].shape_len, &expected_elems) != 0) {
            (*env)->DeleteLocalRef(env, jbuf_obj);
            throw_runtime(env, "Invalid negative or overflowing input tensor shape");
            goto cleanup;
        }

        int tidx = type_idx_for_ort((int)raw_in_types[i]);
        if (tidx < 0) {
            (*env)->DeleteLocalRef(env, jbuf_obj);
            throw_runtime(env, "Unsupported input tensor element type");
            goto cleanup;
        }
        pins[i].type_idx = tidx;

        jarray jbuf = (jarray)jbuf_obj;
        if (!check_jarray_type(env, jbuf, tidx)) {
            (*env)->DeleteLocalRef(env, jbuf);
            throw_runtime(env, "Input buffer array type does not match declared tensor type");
            goto cleanup;
        }
        jsize actual_elems = (*env)->GetArrayLength(env, jbuf);
        if (actual_elems < 0 || (size_t)actual_elems < expected_elems) {
            (*env)->DeleteLocalRef(env, jbuf);
            throw_runtime(env, "Input buffer shorter than declared tensor shape");
            goto cleanup;
        }
        size_t elem_size = kElemSizes[tidx];
        if (elem_size > 0u && expected_elems > SIZE_MAX / elem_size) {
            (*env)->DeleteLocalRef(env, jbuf);
            throw_runtime(env, "Input tensor byte size overflow");
            goto cleanup;
        }
        pins[i].j_arr = jbuf;
        pins[i].c_ptr = pin_input_array(env, tidx, jbuf);
        if ((*env)->ExceptionCheck(env) || (pins[i].c_ptr == NULL && expected_elems > 0u)) {
            throw_runtime(env, "Failed to pin input array elements");
            goto cleanup;
        }

        OrtStatus* st = g_api->CreateTensorWithDataAsOrtValue(
                g_cpu_mem, pins[i].c_ptr, expected_elems * elem_size,
                pins[i].shape, (size_t)pins[i].shape_len, kOrtTypes[tidx], &pins[i].tensor);
        if (check_ort_status(env, g_api, st, "CreateTensorWithDataAsOrtValue") != 0 || pins[i].tensor == NULL) {
            goto cleanup;
        }
        c_in_vals[i] = pins[i].tensor;
    }

    for (jsize o = 0; o < n_out; o++) {
        jobject jon = (*env)->GetObjectArrayElement(env, out_names, o);
        if ((*env)->ExceptionCheck(env)) goto cleanup;
        if (jon == NULL) { throw_runtime(env, "Null output tensor name"); goto cleanup; }
        j_out_refs[o] = (jstring)jon;
        c_out_names[o] = (*env)->GetStringUTFChars(env, j_out_refs[o], NULL);
        if (c_out_names[o] == NULL || (*env)->ExceptionCheck(env)) {
            throw_runtime(env, "OutOfMemory reading output tensor name");
            goto cleanup;
        }
    }

    if (check_ort_status(env, g_api, g_api->Run(
            wrapper->session, NULL, c_in_names, c_in_vals, (size_t)n_in,
            c_out_names, (size_t)n_out, c_out_vals), "OrtRun") != 0) {
        goto cleanup;
    }

    jclass obj_cls = g_cls_object != NULL ? g_cls_object : (*env)->FindClass(env, "java/lang/Object");
    if (obj_cls == NULL || (*env)->ExceptionCheck(env)) goto cleanup;
    result = (*env)->NewObjectArray(env, n_out, obj_cls, NULL);
    if (g_cls_object == NULL) (*env)->DeleteLocalRef(env, obj_cls);
    if (result == NULL || (*env)->ExceptionCheck(env)) { result = NULL; goto cleanup; }

    for (jsize o = 0; o < n_out; o++) {
        if (c_out_vals[o] == NULL) {
            result = NULL;
            throw_runtime(env, "ORT returned null output tensor");
            goto cleanup;
        }
        OrtTensorTypeAndShapeInfo* info = NULL;
        if (check_ort_status(env, g_api, g_api->GetTensorTypeAndShape(c_out_vals[o], &info),
                "GetTensorTypeAndShape") != 0 || info == NULL) {
            result = NULL;
            goto cleanup;
        }
        ONNXTensorElementDataType out_type = ONNX_TENSOR_ELEMENT_DATA_TYPE_UNDEFINED;
        size_t ndims = 0u, elem_count = 0u;
        int64_t dims[MAX_TENSOR_RANK];
        int meta_err = check_ort_status(env, g_api, g_api->GetTensorElementType(info, &out_type), "GetTensorElementType")
                || check_ort_status(env, g_api, g_api->GetDimensionsCount(info, &ndims), "GetDimensionsCount")
                || check_ort_status(env, g_api, g_api->GetTensorShapeElementCount(info, &elem_count), "GetTensorShapeElementCount");
        if (!meta_err && elem_count > (size_t)INT32_MAX) {
            throw_runtime(env, "Output tensor exceeds max JNI array length");
            meta_err = -1;
        }
        if (!meta_err && ndims > 0u && ndims <= MAX_TENSOR_RANK && out_shapes_out != NULL && out_shapes_len > o) {
            meta_err = check_ort_status(env, g_api, g_api->GetDimensions(info, dims, ndims), "GetDimensions");
        }
        g_api->ReleaseTensorTypeAndShapeInfo(info);
        if (meta_err) { result = NULL; goto cleanup; }

        if (out_types_out != NULL && out_types_len > o) {
            jint t_val = (jint)out_type;
            (*env)->SetIntArrayRegion(env, out_types_out, o, 1, &t_val);
            if ((*env)->ExceptionCheck(env)) { result = NULL; goto cleanup; }
        }
        if (ndims > 0u && ndims <= MAX_TENSOR_RANK && out_shapes_out != NULL && out_shapes_len > o) {
            jlongArray jdims = (*env)->NewLongArray(env, (jsize)ndims);
            if (jdims == NULL || (*env)->ExceptionCheck(env)) {
                if (jdims != NULL) (*env)->DeleteLocalRef(env, jdims);
                result = NULL; goto cleanup;
            }
            (*env)->SetLongArrayRegion(env, jdims, 0, (jsize)ndims, (const jlong*)dims);
            if (!(*env)->ExceptionCheck(env)) (*env)->SetObjectArrayElement(env, out_shapes_out, o, jdims);
            (*env)->DeleteLocalRef(env, jdims);
            if ((*env)->ExceptionCheck(env)) { result = NULL; goto cleanup; }
        }

        void* raw_out = NULL;
        if (check_ort_status(env, g_api, g_api->GetTensorMutableData(c_out_vals[o], &raw_out),
                "GetTensorMutableData") != 0) {
            result = NULL; goto cleanup;
        }
        if (elem_count > 0u && raw_out == NULL) {
            result = NULL;
            throw_runtime(env, "ORT returned null output data buffer");
            goto cleanup;
        }
        jarray arr = make_output_array(env, out_type, raw_out, (jsize)elem_count);
        if (arr == NULL && (*env)->ExceptionCheck(env)) { result = NULL; goto cleanup; }
        if (arr != NULL) {
            (*env)->SetObjectArrayElement(env, result, o, arr);
            (*env)->DeleteLocalRef(env, arr);
            if ((*env)->ExceptionCheck(env)) { result = NULL; goto cleanup; }
        }
    }

cleanup:
    for (jsize o = 0; o < n_out; o++) {
        if (c_out_vals[o] != NULL && g_api != NULL) g_api->ReleaseValue(c_out_vals[o]);
        if (j_out_refs[o] != NULL && c_out_names[o] != NULL) (*env)->ReleaseStringUTFChars(env, j_out_refs[o], c_out_names[o]);
        if (j_out_refs[o] != NULL) (*env)->DeleteLocalRef(env, j_out_refs[o]);
    }
    for (jsize i = 0; i < n_in; i++) {
        if (pins[i].tensor != NULL && g_api != NULL) g_api->ReleaseValue(pins[i].tensor);
        if (pins[i].c_ptr != NULL && pins[i].j_arr != NULL) unpin_input_array(env, pins[i].type_idx, pins[i].j_arr, pins[i].c_ptr);
        if (pins[i].j_arr != NULL) (*env)->DeleteLocalRef(env, pins[i].j_arr);
        if (j_in_refs[i] != NULL && pins[i].name != NULL) (*env)->ReleaseStringUTFChars(env, j_in_refs[i], pins[i].name);
        if (j_in_refs[i] != NULL) (*env)->DeleteLocalRef(env, j_in_refs[i]);
    }
    return result;
}
