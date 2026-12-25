// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// Framework methods turned into native methods that answer for every caller in the process
// (ProcessSigningChecks.kt). A target art::ArtMethod takes the JNI function and the entry point of a
// donor: a native method of the same shape whose JNI function this library registered.

// ReSharper disable CppUnusedIncludeDirective
#include <jni.h>

#include <array>
#include <cstddef>
#include <optional>

#include "logging.h"
// ReSharper restore CppUnusedIncludeDirective

namespace {
    // art::ArtMethod starts with two 32-bit fields on every supported release: the declaring class
    // and the access flags. Its pointer-sized fields, the JNI function (data_) and then the quick
    // entry point, follow at an offset that depends on the release, so it is found in a donor.
    constexpr size_t access_flags_offset = 4;
    constexpr size_t art_method_head_size = 8;

    constexpr uint32_t java_access_flags = 0xffff;
    constexpr uint32_t acc_native = 0x0100;
    // The modifiers Method.getModifiers() reports as they are stored: public, private, protected
    // and static.
    constexpr uint32_t visibility_flags = 0x000f;
    // How far into art::ArtMethod its pointer-sized fields may end.
    constexpr size_t art_method_scan_end = 64;
    // The JNI function and the quick entry point.
    constexpr size_t pointer_fields_size = 2 * sizeof(void *);

    jclass answers = nullptr;
    jmethodID package_answer = nullptr;
    jmethodID uid_answer = nullptr;

    // PackageManager.hasSigningCertificate(String, byte[], int).
    jboolean has_signing_certificate(JNIEnv *const env, const jobject manager, const jstring package_name,
                                     const jbyteArray certificate, const jint type) {
        return env->CallStaticBooleanMethod(answers, package_answer, manager, package_name, certificate, type);
    }

    // PackageManager.hasSigningCertificate(int, byte[], int).
    jboolean has_uid_signing_certificate(JNIEnv *const env, const jobject manager, const jint uid,
                                         const jbyteArray certificate, const jint type) {
        return env->CallStaticBooleanMethod(answers, uid_answer, manager, uid, certificate, type);
    }

    jclass object_answers = nullptr;
    jmethodID object_answer = nullptr;

    // An instance method taking one object and returning one, answered by a static method that
    // takes the receiver and the argument (ProcessSigningChecks.answerObjectMethod).
    jobject object_method(JNIEnv *const env, const jobject receiver, const jobject argument) {
        return env->CallStaticObjectMethod(object_answers, object_answer, receiver, argument);
    }

    const std::array answer_functions = {
        reinterpret_cast<const void *>(&has_signing_certificate),
        reinterpret_cast<const void *>(&has_uid_signing_certificate),
        reinterpret_cast<const void *>(&object_method),
    };

    uint32_t &access_flags(std::byte *const method) {
        return *reinterpret_cast<uint32_t *>(method + access_flags_offset);
    }

    uint32_t access_flags(const std::byte *const method) {
        return *reinterpret_cast<const uint32_t *>(method + access_flags_offset);
    }

    // Whether [donor] is native and [target] is not, and [target]'s visibility matches the
    // [modifiers] Java reports for it, which confirms where the access flags are.
    bool has_expected_flags(const std::byte *const target, const std::byte *const donor, const uint32_t modifiers) {
        const uint32_t flags = access_flags(target);
        return (access_flags(donor) & acc_native) != 0 && (flags & acc_native) == 0 &&
               (flags & visibility_flags) == (modifiers & visibility_flags);
    }

    // The pointer-sized fields are pointer-aligned, as they are in art::ArtMethod itself.
    void *pointer_at(const std::byte *const method, const size_t offset) {
        return *reinterpret_cast<void *const *>(method + offset);
    }

    void set_pointer_at(std::byte *const method, const size_t offset, void *const value) {
        *reinterpret_cast<void **>(method + offset) = value;
    }

    // The offset of art::ArtMethod::data_ in [donor]: the field that holds one of this library's
    // registered JNI functions.
    std::optional<size_t> jni_function_offset(const std::byte *const donor) {
        for (size_t offset = art_method_head_size; offset + pointer_fields_size <= art_method_scan_end;
             offset += sizeof(void *)) {
            const void *const value = pointer_at(donor, offset);
            for (const void *const function : answer_functions)
                if (value == function) return offset;
        }
        return std::nullopt;
    }
} // namespace

extern "C" {

// Registers the answers' JNI functions on [shapes]' donor methods and remembers the declaring
// class's static answer methods. Returns whether every method was found.
JNIEXPORT jboolean JNICALL Java_top_madkarma_universal_signature_ProcessSigningChecks_registerAnswers(
    JNIEnv *const env, const jclass declaring_class, const jclass shapes) {
    package_answer = env->GetStaticMethodID(declaring_class, "answerPackageCheck",
                                            "(Landroid/content/pm/PackageManager;Ljava/lang/String;[BI)Z");
    uid_answer = env->GetStaticMethodID(declaring_class, "answerUidCheck",
                                        "(Landroid/content/pm/PackageManager;I[BI)Z");
    if (package_answer == nullptr || uid_answer == nullptr) return JNI_FALSE;
    answers = static_cast<jclass>(env->NewGlobalRef(declaring_class));

    const std::array natives = {
        JNINativeMethod{
            .name = "packageCheck",
            .signature = "(Ljava/lang/String;[BI)Z",
            .fnPtr = reinterpret_cast<void *>(&has_signing_certificate),
        },
        JNINativeMethod{
            .name = "uidCheck",
            .signature = "(I[BI)Z",
            .fnPtr = reinterpret_cast<void *>(&has_uid_signing_certificate),
        },
    };
    return env->RegisterNatives(shapes, natives.data(), natives.size()) == JNI_OK ? JNI_TRUE : JNI_FALSE;
}

// Registers object_method on [shapes]' objectMethod donor and remembers [answer_class]' static
// [answer_name](Object, Object): Object. Returns whether both were found.
JNIEXPORT jboolean JNICALL Java_top_madkarma_universal_signature_ProcessSigningChecks_registerObjectAnswer(
    JNIEnv *const env, jclass /*declaring_class*/, const jclass shapes, const jclass answer_class,
    const jstring answer_name) {
    const char *const name = env->GetStringUTFChars(answer_name, nullptr);
    if (name == nullptr) return JNI_FALSE;

    object_answer =
        env->GetStaticMethodID(answer_class, name, "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
    env->ReleaseStringUTFChars(answer_name, name);

    if (object_answer == nullptr) {
        env->ExceptionClear();
        return JNI_FALSE;
    }
    object_answers = static_cast<jclass>(env->NewGlobalRef(answer_class));

    const JNINativeMethod native{
        .name = "objectMethod",
        .signature = "(Ljava/lang/Object;)Ljava/lang/Object;",
        .fnPtr = reinterpret_cast<void *>(&object_method),
    };
    return env->RegisterNatives(shapes, &native, 1) == JNI_OK ? JNI_TRUE : JNI_FALSE;
}

// Makes [target_method] a native method running [donor_method]'s JNI function, entered through
// the donor's entry point. Both are art::ArtMethod pointers; [target_modifiers] are the target's
// Method.getModifiers(), which confirm where its access flags are. Returns false, changing
// nothing, when either method does not look as expected.
JNIEXPORT jboolean JNICALL Java_top_madkarma_universal_signature_ProcessSigningChecks_makeNativeMethod(
    JNIEnv * /*env*/, jclass /*declaring_class*/, const jlong target_method, const jlong donor_method,
    const jint target_modifiers) {
    auto *const target = reinterpret_cast<std::byte *>(target_method);
    const auto *const donor = reinterpret_cast<const std::byte *>(donor_method);

    if (!has_expected_flags(target, donor, static_cast<uint32_t>(target_modifiers))) {
        LOG_ERROR("Unexpected art::ArtMethod access flags: target 0x%x, donor 0x%x", access_flags(target),
                  access_flags(donor));
        return JNI_FALSE;
    }

    const auto data = jni_function_offset(donor);
    if (!data) {
        LOG_ERROR("The donor's art::ArtMethod holds no registered JNI function");
        return JNI_FALSE;
    }

    const size_t entry_point = *data + sizeof(void *);

    set_pointer_at(target, *data, pointer_at(donor, *data));
    set_pointer_at(target, entry_point, pointer_at(donor, entry_point));
    // Only the Java access flags are kept: ART's own flags describe the method's former code.
    access_flags(target) = (access_flags(target) & java_access_flags) | acc_native;

    LOG_INFO("art::ArtMethod at %p is native (JNI function at +%zu)", static_cast<void *>(target), *data);
    return JNI_TRUE;
}
}
