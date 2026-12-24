/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// hooks_track.cpp — in-process analytics/tracking blocker for Hulu Android TV.
//
// A separate native library from the ad-strip (libhuluhook.so) so the two toggle
// independently. Hooks curl_easy_setopt in libwkf_support.so and, when a request
// URL points at a pure-telemetry host, redirects it to a dead local address so
// nothing is sent. Telemetry is fire-and-forget, so the app ignores the failure.
//
// Conservative: only hosts confirmed as telemetry on the live TV app are
// matched (Hulu doppler/vortex, Conviva, Adobe demdex). Content, auth, manifest,
// media, discover and view-progress hosts are never matched. Observed on-device
// to actually stop these requests, with no effect on playback.
//
// Uses ShadowHook (MIT) as the ARM inline-hook engine. Approach follows
// ajstrick81's native-adstrip-toolkit (GPL-3.0). See the NOTICE file.

#include <jni.h>
#include <android/log.h>

#include <cstdint>
#include <cstring>

#include "shadowhook.h"

#define TAG "HuluTrackHook"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static const char* TARGET_SONAME = "libwkf_support.so";

// int curl_easy_setopt(CURL*, CURLoption, ...); the single vararg may be a long,
// a pointer, or a 64-bit curl_off_t. We capture and forward it as a full 64-bit
// value so a 64-bit option (range/size/speed) is never truncated — a plain void*
// proxy would drop the high half on arm32 and corrupt such options. For
// CURLOPT_URL the char* is in the low bits.
#define CURLOPT_URL 10002
using setopt_t = int (*)(void*, int, uint64_t);
static setopt_t real_setopt = nullptr;
static void* setopt_stub = nullptr;

// Pure-telemetry hosts (doppler/vortex = Hulu analytics, conviva/demdex =
// third-party tracking). Matched loosely by substring; no functional Hulu host
// contains these tokens.
static bool isTracker(const char* url) {
    return std::strstr(url, "doppler.hulu.com") != nullptr ||
           std::strstr(url, "vortex") != nullptr ||
           std::strstr(url, "conviva") != nullptr ||
           std::strstr(url, "demdex") != nullptr;
}

static int proxy_setopt(void* handle, int option, uint64_t param) {
    if (option == CURLOPT_URL) {
        const char* url = reinterpret_cast<const char*>(static_cast<uintptr_t>(param));
        if (url && isTracker(url)) {
            static const char* BLACKHOLE = "http://127.0.0.1:1/";
            return real_setopt(handle, option,
                               static_cast<uint64_t>(reinterpret_cast<uintptr_t>(BLACKHOLE)));
        }
    }
    return real_setopt(handle, option, param);
}

static void install() {
    setopt_stub = shadowhook_hook_sym_name(
        TARGET_SONAME, "curl_easy_setopt", reinterpret_cast<void*>(proxy_setopt),
        reinterpret_cast<void**>(&real_setopt));
    if (setopt_stub == nullptr) {
        int err = shadowhook_get_errno();
        LOGE("hook curl_easy_setopt failed: %d (%s)", err, shadowhook_to_errmsg(err));
        return;
    }
    LOGI("hooked curl_easy_setopt in %s (tracker blocker)", TARGET_SONAME);
}

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* /*vm*/, void* /*reserved*/) {
    LOGI("JNI_OnLoad: libhulutrack loaded, arming analytics blocker");
    // shadowhook_init is idempotent and returns 0 on repeat calls, so it is safe
    // for this library and the ad-strip library to both initialize it.
    int rc = shadowhook_init(SHADOWHOOK_MODE_UNIQUE, false);
    if (rc != 0) {
        LOGE("shadowhook_init failed: %d", rc);
        return JNI_VERSION_1_6;  // fail-open
    }
    install();
    return JNI_VERSION_1_6;
}
