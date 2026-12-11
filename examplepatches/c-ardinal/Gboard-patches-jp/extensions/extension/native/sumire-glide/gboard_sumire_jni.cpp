// JNI bridge between GboardSumireGlideNative (Java) and the vendored sumire-glide runtime.
#include <jni.h>

#include <string>
#include <vector>

#include "sumire_glide.hpp"

using sumire::glide::GlideEngine;
using sumire::glide::KanaCandidate;
using sumire::glide::LayoutGeometry;
using sumire::glide::TouchPoint;
using sumire::glide::kNumKeys;

#define SUMIRE_JNI(name) \
    Java_dev_jason_gboardpatches_extension_japaneseqwertyglide_GboardSumireGlideNative_##name

extern "C" {

JNIEXPORT jlong JNICALL SUMIRE_JNI(nativeCreate)(
        JNIEnv* env, jclass, jbyteArray sgmBytes, jbyteArray slmBytes) {
    if (sgmBytes == nullptr || slmBytes == nullptr) return 0;
    auto* engine = new GlideEngine();
    jbyte* sgm = env->GetByteArrayElements(sgmBytes, nullptr);
    jbyte* slm = env->GetByteArrayElements(slmBytes, nullptr);
    bool ok = engine->load_models_from_memory(
            reinterpret_cast<const uint8_t*>(sgm), static_cast<size_t>(env->GetArrayLength(sgmBytes)),
            reinterpret_cast<const uint8_t*>(slm), static_cast<size_t>(env->GetArrayLength(slmBytes)));
    env->ReleaseByteArrayElements(sgmBytes, sgm, JNI_ABORT);
    env->ReleaseByteArrayElements(slmBytes, slm, JNI_ABORT);
    if (!ok) {
        delete engine;
        return 0;
    }
    return reinterpret_cast<jlong>(engine);
}

JNIEXPORT void JNICALL SUMIRE_JNI(nativeDestroy)(JNIEnv*, jclass, jlong handle) {
    delete reinterpret_cast<GlideEngine*>(handle);
}

// coords: [27 * 2] normalized key centers ('a'..'z', '-'); mask: [27] 1 when the key exists.
JNIEXPORT void JNICALL SUMIRE_JNI(nativeSetLayout)(
        JNIEnv* env, jclass, jlong handle, jfloatArray coords, jbyteArray mask) {
    auto* engine = reinterpret_cast<GlideEngine*>(handle);
    if (engine == nullptr || coords == nullptr || mask == nullptr) return;
    LayoutGeometry geometry;
    jsize coordCount = env->GetArrayLength(coords);
    jsize maskCount = env->GetArrayLength(mask);
    jfloat* c = env->GetFloatArrayElements(coords, nullptr);
    jbyte* m = env->GetByteArrayElements(mask, nullptr);
    for (int i = 0; i < kNumKeys * 2 && i < coordCount; ++i) geometry.coords[i] = c[i];
    for (int i = 0; i < kNumKeys && i < maskCount; ++i) geometry.mask[i] = m[i] ? 1 : 0;
    env->ReleaseFloatArrayElements(coords, c, JNI_ABORT);
    env->ReleaseByteArrayElements(mask, m, JNI_ABORT);
    engine->set_layout(geometry);
}

// points: [x0, y0, dt0, x1, y1, dt1, ...] normalized to the letter bounds, dt in ms.
// Returns "hiragana\ttotalScore" rows, best first.
JNIEXPORT jobjectArray JNICALL SUMIRE_JNI(nativeDecode)(
        JNIEnv* env, jclass, jlong handle, jfloatArray packed, jint topK) {
    jclass stringClass = env->FindClass("java/lang/String");
    auto* engine = reinterpret_cast<GlideEngine*>(handle);
    if (engine == nullptr || packed == nullptr) return env->NewObjectArray(0, stringClass, nullptr);
    jsize length = env->GetArrayLength(packed);
    int count = length / 3;
    std::vector<TouchPoint> points(static_cast<size_t>(count));
    jfloat* p = env->GetFloatArrayElements(packed, nullptr);
    for (int i = 0; i < count; ++i) {
        points[i].x = p[i * 3];
        points[i].y = p[i * 3 + 1];
        points[i].dt_ms = p[i * 3 + 2];
    }
    env->ReleaseFloatArrayElements(packed, p, JNI_ABORT);
    std::vector<KanaCandidate> candidates = engine->decode_swipe(points.data(), count, topK);
    jobjectArray result = env->NewObjectArray(static_cast<jsize>(candidates.size()), stringClass, nullptr);
    for (size_t i = 0; i < candidates.size(); ++i) {
        std::string row = candidates[i].hiragana + "\t" + std::to_string(candidates[i].total_score);
        jstring value = env->NewStringUTF(row.c_str());
        env->SetObjectArrayElement(result, static_cast<jsize>(i), value);
        env->DeleteLocalRef(value);
    }
    return result;
}

}  // extern "C"
