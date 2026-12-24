/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// hooks.cpp — in-process inflate hook for Hulu Android TV ad-strip.
//
// Hulu TV's manifest arrives gzip'd, so the plaintext DASH only exists after
// inflate (SSL_read sees compressed bytes; it is also on the media hot-path and
// panicked the kernel — see git history). This hooks inflate in
// libwkf_support.so (a cool path: gzip'd bodies only, not mp4 segments). When a
// decompressed body carries a complete <MPD>…</MPD>, we strip the stitched ad
// Periods and PAD the result back to the same byte length (hulu::rewriteMpdInPlace),
// so total_out is unchanged and the native DASH parser just sees a shorter,
// ad-free timeline. Any surprise leaves the bytes untouched (fail-open).
//
// EXPERIMENTAL: the strip is host-tested but unverified against a real Hulu ad
// break (test account is ad-free). Conservative: only EXPLICIT ad markers are
// removed, so the worst case is leaving ads in, never removing content.
//
// Methodology + scaffolding from ajstrick81's native-adstrip-toolkit (GPL-3.0).

#include <jni.h>
#include <android/log.h>

#include <cstring>
#include <string>

#include "shadowhook.h"
#include "hulu_inplace.h"

#define TAG "HuluNativeHook"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static const char* TARGET_SONAME = "libwkf_support.so";

// 32-bit zlib z_stream head (ILP32): next_out at offset 12.
struct ZStreamHead {
    unsigned char* next_in;
    unsigned int   avail_in;
    unsigned long  total_in;
    unsigned char* next_out;
    unsigned int   avail_out;
    unsigned long  total_out;
};

using inflate_t = int (*)(void*, int);
static inflate_t real_inflate = nullptr;
static void* inflate_stub = nullptr;

static int proxy_inflate(void* strm, int flush) {
    ZStreamHead* z = static_cast<ZStreamHead*>(strm);
    unsigned char* out_before = z ? z->next_out : nullptr;

    int ret = real_inflate(strm, flush);

    if (!z || !out_before || z->next_out <= out_before) return ret;
    size_t produced = static_cast<size_t>(z->next_out - out_before);
    // Bounds guard against an unexpected struct layout.
    if (produced == 0 || produced >= (16u * 1024u * 1024u)) return ret;
    // Fast reject: only manifests carry "<MPD"; segments never reach the parse.
    if (produced < 4 || memmem(out_before, produced, "<MPD", 4) == nullptr) return ret;

    try {
        std::string body(reinterpret_cast<const char*>(out_before), produced);
        if (hulu::rewriteMpdInPlace(body) && body.size() == produced) {
            // rewriteMpdInPlace replaces the MPD region with a same-length,
            // padded, ad-stripped copy, so writing `produced` bytes back is safe.
            std::memcpy(out_before, body.data(), produced);
            LOGI("stripped ad periods from manifest (%zu bytes, same-length)", produced);
        }
    } catch (...) {
        // fail-open: leave the decompressed bytes exactly as inflate produced them
    }
    return ret;
}

static void install() {
    inflate_stub = shadowhook_hook_sym_name(
        TARGET_SONAME, "inflate", reinterpret_cast<void*>(proxy_inflate),
        reinterpret_cast<void**>(&real_inflate));
    if (inflate_stub == nullptr) {
        int err = shadowhook_get_errno();
        LOGE("hook inflate failed: %d (%s)", err, shadowhook_to_errmsg(err));
        return;
    }
    LOGI("hooked inflate in %s", TARGET_SONAME);
}

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* /*vm*/, void* /*reserved*/) {
    LOGI("JNI_OnLoad: libhuluhook loaded, arming inflate ad-strip");
    int rc = shadowhook_init(SHADOWHOOK_MODE_UNIQUE, false);
    if (rc != 0) {
        LOGE("shadowhook_init failed: %d", rc);
        return JNI_VERSION_1_6;  // fail-open: app runs, ads unblocked
    }
    install();
    return JNI_VERSION_1_6;
}
