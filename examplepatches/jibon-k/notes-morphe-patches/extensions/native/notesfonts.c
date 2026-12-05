// Registers a font file with the S Pen text engine (libSPenText) of this process only, so text spans can
// name it. The engine has no Java API for this, so FontManager::AddFont is called through its C++ symbol.
// Built by tools/build-native.sh into patches/src/main/resources/notes/native/<abi>/libnotesfonts.so.
#include <jni.h>
#include <dlfcn.h>
#include <android/log.h>

#define LOG(...) __android_log_print(ANDROID_LOG_INFO, "NotesFonts", __VA_ARGS__)

JNIEXPORT jboolean JNICALL Java_samsungcompat_NoteFonts_nativeAddFont(JNIEnv *env, jclass cls, jstring jpath) {
    void *text = dlopen("libSPenText.so", RTLD_NOW);
    void *base = dlopen("libSPenBase.so", RTLD_NOW);
    if (!text || !base) { LOG("dlopen: %s", dlerror()); return JNI_FALSE; }
    void *(*getInstance)(void) = dlsym(text, "_ZN4SPen11FontManager11GetInstanceEv");
    int (*addFont)(void *, void *) = dlsym(text, "_ZN4SPen11FontManager7AddFontERKNS_6StringE");
    void (*strInit)(void *) = dlsym(base, "_ZN4SPen6StringC1Ev");
    int (*strConstruct)(void *, const char *) = dlsym(base, "_ZN4SPen6String9ConstructEPKc");
    void (*strFree)(void *) = dlsym(base, "_ZN4SPen6StringD1Ev");
    if (!getInstance || !addFont || !strInit || !strConstruct || !strFree) { LOG("missing SPen symbols"); return JNI_FALSE; }
    void *manager = getInstance();
    if (!manager) return JNI_FALSE;
    // SPen::String is a vtable pointer + data pointer; the buffer leaves room to spare.
    __attribute__((aligned(16))) char str[64] = {0};
    const char *path = (*env)->GetStringUTFChars(env, jpath, NULL);
    if (!path) return JNI_FALSE;
    strInit(str);
    strConstruct(str, path);
    int ok = addFont(manager, str);
    strFree(str);
    LOG("AddFont(%s) = %d", path, ok);
    (*env)->ReleaseStringUTFChars(env, jpath, path);
    return ok ? JNI_TRUE : JNI_FALSE;
}
