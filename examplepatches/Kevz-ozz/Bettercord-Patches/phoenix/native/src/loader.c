#include "qjs_host.h"

#include <dlfcn.h>
#include <jni.h>
#include <link.h>
#include <stdio.h>
#include <string.h>

static int find_lib_cb(struct dl_phdr_info *info, size_t size, void *data) {
    (void)size;
    const char *needle = (const char *)data;
    if (info && info->dlpi_name && needle && strstr(info->dlpi_name, needle)) {
        return 1;
    }
    return 0;
}

static int is_lib_loaded(const char *needle) {
    return dl_iterate_phdr(find_lib_cb, (void *)needle) != 0;
}

JNIEXPORT jint JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeInit(
    JNIEnv *env, jclass clazz, jstring filesDir, jstring appVersion, jstring abi, jint sdkInt
) {
    (void)clazz;
    const char *fdir = filesDir ? (*env)->GetStringUTFChars(env, filesDir, NULL) : "";
    const char *aver = appVersion ? (*env)->GetStringUTFChars(env, appVersion, NULL) : "unknown";
    const char *nabi = abi ? (*env)->GetStringUTFChars(env, abi, NULL) : "unknown";

    int rc = bc_host_init(fdir, aver, nabi, (int)sdkInt);

    if (filesDir && fdir)   (*env)->ReleaseStringUTFChars(env, filesDir, fdir);
    if (appVersion && aver) (*env)->ReleaseStringUTFChars(env, appVersion, aver);
    if (abi && nabi)        (*env)->ReleaseStringUTFChars(env, abi, nabi);
    return (jint)rc;
}

JNIEXPORT jstring JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeEvalPlugin(
    JNIEnv *env, jclass clazz, jstring pluginId, jstring source
) {
    (void)clazz;
    const char *pid = pluginId ? (*env)->GetStringUTFChars(env, pluginId, NULL) : "plugin";
    const char *src = source ? (*env)->GetStringUTFChars(env, source, NULL) : "";
    char err[512];
    int rc = bc_host_eval_plugin(pid, src, err, sizeof(err));
    if (pluginId && pid) (*env)->ReleaseStringUTFChars(env, pluginId, pid);
    if (source && src)   (*env)->ReleaseStringUTFChars(env, source, src);
    return (*env)->NewStringUTF(env, rc == 0 ? "" : (err[0] ? err : "eval failed"));
}

JNIEXPORT jstring JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeRunHookBefore(
    JNIEnv *env, jclass clazz, jstring target, jstring input
) {
    (void)clazz;
    const char *tgt = target ? (*env)->GetStringUTFChars(env, target, NULL) : "";
    const char *inp = input ? (*env)->GetStringUTFChars(env, input, NULL) : "";
    char out[4096];
    bc_host_run_hook_before(tgt, inp, out, sizeof(out));
    if (target && tgt) (*env)->ReleaseStringUTFChars(env, target, tgt);
    if (input && inp)  (*env)->ReleaseStringUTFChars(env, input, inp);
    return (*env)->NewStringUTF(env, out);
}

JNIEXPORT jint JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeDispatchEvent(
    JNIEnv *env, jclass clazz, jstring eventName, jstring jsonPayload
) {
    (void)clazz;
    const char *ev = eventName ? (*env)->GetStringUTFChars(env, eventName, NULL) : "";
    const char *pl = jsonPayload ? (*env)->GetStringUTFChars(env, jsonPayload, NULL) : "null";
    int count = bc_host_dispatch_event(ev, pl);
    if (eventName && ev)   (*env)->ReleaseStringUTFChars(env, eventName, ev);
    if (jsonPayload && pl) (*env)->ReleaseStringUTFChars(env, jsonPayload, pl);
    return (jint)count;
}

JNIEXPORT jstring JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeRunCommand(
    JNIEnv *env, jclass clazz, jstring name, jstring argsJson
) {
    (void)clazz;
    const char *nm = name ? (*env)->GetStringUTFChars(env, name, NULL) : "";
    const char *ag = argsJson ? (*env)->GetStringUTFChars(env, argsJson, NULL) : "{}";
    char out[1024];
    bc_host_run_command(nm, ag, out, sizeof(out));
    if (name && nm)     (*env)->ReleaseStringUTFChars(env, name, nm);
    if (argsJson && ag) (*env)->ReleaseStringUTFChars(env, argsJson, ag);
    return (*env)->NewStringUTF(env, out);
}

JNIEXPORT jstring JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeProbeLibs(
    JNIEnv *env, jclass clazz
) {
    (void)clazz;
    char buf[512];
    snprintf(buf, sizeof(buf),
        "libapp.so=%s\nlibdiscord_markdown_jni.so=%s\nliblibdiscord_wasm_host.so=%s\nlibappmodules.so=%s\nliblibdiscore-rn-jsi-module.so=%s",
        is_lib_loaded("libapp.so") ? "loaded" : "not-loaded",
        is_lib_loaded("libdiscord_markdown_jni.so") ? "loaded" : "not-loaded",
        is_lib_loaded("liblibdiscord_wasm_host.so") ? "loaded" : "not-loaded",
        is_lib_loaded("libappmodules.so") ? "loaded" : "not-loaded",
        is_lib_loaded("liblibdiscore-rn-jsi-module.so") ? "loaded" : "not-loaded"
    );
    return (*env)->NewStringUTF(env, buf);
}

JNIEXPORT jstring JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeDumpLogs(
    JNIEnv *env, jclass clazz
) {
    (void)clazz;
    char buf[16384];
    bc_host_dump_logs(buf, sizeof(buf));
    return (*env)->NewStringUTF(env, buf);
}

JNIEXPORT jintArray JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeStats(
    JNIEnv *env, jclass clazz
) {
    (void)clazz;
    int loaded = 0, failed = 0;
    bc_host_stats(&loaded, &failed);
    jint out[2] = { (jint)loaded, (jint)failed };
    jintArray arr = (*env)->NewIntArray(env, 2);
    if (arr) (*env)->SetIntArrayRegion(env, arr, 0, 2, out);
    return arr;
}

JNIEXPORT void JNICALL
Java_app_bettercord_phoenix_BettercordPhoenixBridge_nativeShutdown(
    JNIEnv *env, jclass clazz
) {
    (void)env; (void)clazz;
    bc_host_shutdown();
}
