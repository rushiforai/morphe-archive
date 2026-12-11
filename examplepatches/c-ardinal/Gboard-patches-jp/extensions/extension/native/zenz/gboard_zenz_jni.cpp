// JNI bridge between GboardZenzNative (Java) and the zenz scorer over llama.cpp.
// Text crosses the boundary as UTF-8 byte arrays, so characters outside the BMP survive intact.
#include <jni.h>

#include <string>
#include <vector>

#include "zenz_core.h"

using gboardpatches::zenz::Engine;

#define ZENZ_JNI(name) \
    Java_dev_jason_gboardpatches_extension_japaneseconversion_GboardZenzNative_##name

namespace {

std::string ToString(JNIEnv* env, jbyteArray bytes) {
    if (bytes == nullptr) return std::string();
    const jsize length = env->GetArrayLength(bytes);
    std::string text(static_cast<size_t>(length), '\0');
    if (length > 0) env->GetByteArrayRegion(bytes, 0, length, reinterpret_cast<jbyte*>(&text[0]));
    return text;
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL ZENZ_JNI(nativeCreate)(JNIEnv* env, jclass, jstring modelPath, jint threads) {
    if (modelPath == nullptr) return 0;
    const char* path = env->GetStringUTFChars(modelPath, nullptr);
    std::string error;
    Engine* engine = Engine::Create(path, threads > 0 ? threads : 2, &error);
    env->ReleaseStringUTFChars(modelPath, path);
    return reinterpret_cast<jlong>(engine);
}

JNIEXPORT void JNICALL ZENZ_JNI(nativeDestroy)(JNIEnv*, jclass, jlong handle) {
    delete reinterpret_cast<Engine*>(handle);
}

JNIEXPORT jfloatArray JNICALL ZENZ_JNI(nativeScore)(
        JNIEnv* env, jclass, jlong handle, jbyteArray prompt, jobjectArray candidates) {
    auto* engine = reinterpret_cast<Engine*>(handle);
    if (engine == nullptr || prompt == nullptr || candidates == nullptr) return nullptr;
    const jsize count = env->GetArrayLength(candidates);
    std::vector<std::string> texts;
    texts.reserve(static_cast<size_t>(count));
    for (jsize i = 0; i < count; ++i) {
        auto item = static_cast<jbyteArray>(env->GetObjectArrayElement(candidates, i));
        texts.push_back(ToString(env, item));
        env->DeleteLocalRef(item);
    }
    const std::vector<float> scores = engine->Score(ToString(env, prompt), texts);
    jfloatArray result = env->NewFloatArray(count);
    if (result != nullptr && count > 0) env->SetFloatArrayRegion(result, 0, count, scores.data());
    return result;
}

JNIEXPORT jbyteArray JNICALL ZENZ_JNI(nativeGenerate)(
        JNIEnv* env, jclass, jlong handle, jbyteArray prompt, jint maxTokens) {
    auto* engine = reinterpret_cast<Engine*>(handle);
    if (engine == nullptr || prompt == nullptr) return nullptr;
    const std::string output = engine->Generate(ToString(env, prompt), maxTokens);
    jbyteArray result = env->NewByteArray(static_cast<jsize>(output.size()));
    if (result != nullptr && !output.empty()) {
        env->SetByteArrayRegion(result, 0, static_cast<jsize>(output.size()),
                                reinterpret_cast<const jbyte*>(output.data()));
    }
    return result;
}

}  // extern "C"
