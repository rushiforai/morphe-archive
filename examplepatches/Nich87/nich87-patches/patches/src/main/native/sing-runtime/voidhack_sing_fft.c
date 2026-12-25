#include <jni.h>
#include <sys/resource.h>

// Change only the calling worker's Linux nice value. Android's background task
// profile can also restrict it to efficiency cores, even when faster cores are idle.
JNIEXPORT jboolean JNICALL
Java_app_voidhack_extension_applemusic_sing_SingPlayback_lowerWorkerPriority(
        JNIEnv *env, jclass type) {
    (void)env;
    (void)type;
    return setpriority(PRIO_PROCESS, 0, 15) == 0;
}

enum { RADIX = 2048, SIZE = 3 * RADIX };

// Preserve the Java butterfly order. The stage-local roots let clang vectorize
// adjacent butterflies without gathers or floating-point contraction.
static void transform(float *restrict real, float *restrict imag, const float *restrict roots) {
    for (int half = 1; half < RADIX; half *= 2) {
        const float *cosine = roots + half;
        const float *sine = roots + RADIX + half;
        for (int block = 0; block < SIZE; block += 2 * half) {
            for (int k = 0; k < half; ++k) {
                const int lo = block + k, hi = lo + half;
                const float x = real[hi] * cosine[k] - imag[hi] * sine[k];
                const float y = real[hi] * sine[k] + imag[hi] * cosine[k];
                real[hi] = real[lo] - x;
                imag[hi] = imag[lo] - y;
                real[lo] += x;
                imag[lo] += y;
            }
        }
    }
}

JNIEXPORT jboolean JNICALL
Java_app_voidhack_extension_applemusic_sing_MdxSpectrum_transformRadixTwo(
        JNIEnv *env, jclass type, jfloatArray re, jfloatArray im, jfloatArray table) {
    (void)type;
    if ((*env)->GetArrayLength(env, re) != SIZE || (*env)->GetArrayLength(env, im) != SIZE
            || (*env)->GetArrayLength(env, table) != 2 * RADIX) return JNI_FALSE;

    // The low-priority worker can be preempted mid-FFT. Keep ART free to collect
    // while it waits by using bounded scratch instead of pinning the Java arrays.
    float real[SIZE], imag[SIZE], roots[2 * RADIX];
    (*env)->GetFloatArrayRegion(env, re, 0, SIZE, real);
    (*env)->GetFloatArrayRegion(env, im, 0, SIZE, imag);
    (*env)->GetFloatArrayRegion(env, table, 0, 2 * RADIX, roots);
    transform(real, imag, roots);
    (*env)->SetFloatArrayRegion(env, re, 0, SIZE, real);
    (*env)->SetFloatArrayRegion(env, im, 0, SIZE, imag);
    return JNI_TRUE;
}
