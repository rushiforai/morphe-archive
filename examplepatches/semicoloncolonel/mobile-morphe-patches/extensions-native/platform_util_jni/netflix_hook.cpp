/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// netflix_hook.cpp — kill-interceptor using And64InlineHook (no linker parsing).
// Resolves libc kill primitives by dlsym and inline-hooks them by address and
// blocks the fatal signals, so a re-signed build survives its native guard.
//
// Logging is compiled out by default and controlled by PUJ_DEBUG. A release
// build (PUJ_DEBUG unset or 0) carries no log strings and makes no log calls,
// so nothing identifies the library at runtime. Build with -DPUJ_DEBUG=1 to
// trace which module calls each primitive and which signals are blocked.

#include <jni.h>
#include <dlfcn.h>
#include <signal.h>
#include <unistd.h>
#include <pthread.h>
#include <netdb.h>
#include "And64InlineHook.hpp"

#ifndef PUJ_DEBUG
#define PUJ_DEBUG 0
#endif

#if PUJ_DEBUG
#include <android/log.h>
#define TAG "Media"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
static const char* caller_mod() {
    void* ra = __builtin_return_address(0);
    Dl_info info;
    if (dladdr(ra, &info) && info.dli_fname) return info.dli_fname;
    return "?";
}
#else
#define LOGI(...) ((void)0)
#endif

static bool is_fatal(int sig) {
    return sig == SIGKILL || sig == SIGABRT || sig == SIGSEGV ||
           sig == SIGTERM || sig == SIGBUS || sig == SIGQUIT;
}

using kill_t = int (*)(pid_t, int);         static kill_t o_kill;
static int my_kill(pid_t pid, int sig) {
    LOGI("kill(pid=%d, sig=%d) <- %s", pid, sig, caller_mod());
    if (is_fatal(sig)) { LOGI(">>> dropped kill sig=%d", sig); return 0; }
    return o_kill(pid, sig);
}
using killpg_t = int (*)(int, int);         static killpg_t o_killpg;
static int my_killpg(int pg, int sig) {
    LOGI("killpg(pg=%d, sig=%d) <- %s", pg, sig, caller_mod());
    if (is_fatal(sig)) { LOGI(">>> dropped killpg sig=%d", sig); return 0; }
    return o_killpg(pg, sig);
}
using raise_t = int (*)(int);               static raise_t o_raise;
static int my_raise(int sig) {
    LOGI("raise(sig=%d) <- %s", sig, caller_mod());
    if (is_fatal(sig)) { LOGI(">>> dropped raise sig=%d", sig); return 0; }
    return o_raise(sig);
}
using pthread_kill_t = int (*)(pthread_t, int); static pthread_kill_t o_pthread_kill;
static int my_pthread_kill(pthread_t t, int sig) {
    LOGI("pthread_kill(sig=%d) <- %s", sig, caller_mod());
    if (is_fatal(sig)) { LOGI(">>> dropped pthread_kill sig=%d", sig); return 0; }
    return o_pthread_kill(t, sig);
}
using abort_t = void (*)(void);             static abort_t o_abort;
static void my_abort(void) {
    LOGI("abort() <- %s  >>> parking", caller_mod());
    while (true) pause();
}
// syscall: catches tgkill/tkill/kill/exit routed through libc's syscall wrapper
using syscall_t = long (*)(long, long, long, long, long, long, long);
static syscall_t o_syscall;
static long my_syscall(long n, long a1, long a2, long a3, long a4, long a5, long a6) {
    if (n == 129 || n == 130 || n == 131 || n == 93 || n == 94) {
        int sig = (n == 131) ? (int)a3 : (int)a2;
        LOGI("syscall(n=%ld a1=%ld a2=%ld) sig~=%d <- %s  >>> dropped",
             n, a1, a2, sig, caller_mod());
        return 0;
    }
    return o_syscall(n, a1, a2, a3, a4, a5, a6);
}

// ---- Telemetry/analytics host blocklist. Matched as a substring. Core API,
// content CDNs, push, auth and images are never listed. ----
#include <cstring>
static bool is_telemetry(const char* host) {
    if (!host) return false;
    static const char* B[] = {
        "bugsnag.com",          // Bugsnag crash/error telemetry
        "logs.netflix.com",     // Netflix event logging
    };
    for (auto h : B) if (std::strstr(host, h)) return true;
    return false;
}
using gai_t = int (*)(const char*, const char*, const struct addrinfo*, struct addrinfo**);
static gai_t o_gai;
static int my_gai(const char* node, const char* svc, const struct addrinfo* h, struct addrinfo** r) {
    if (is_telemetry(node)) { LOGI(">>> dropped telemetry DNS: %s", node); return EAI_NONAME; }
    return o_gai(node, svc, h, r);
}
using gai_net_t = int (*)(const char*, const char*, const struct addrinfo*, unsigned, unsigned, struct addrinfo**);
static gai_net_t o_gai_net;
static int my_gai_net(const char* node, const char* svc, const struct addrinfo* h, unsigned net, unsigned mark, struct addrinfo** r) {
    if (is_telemetry(node)) { LOGI(">>> dropped telemetry DNS: %s", node); return EAI_NONAME; }
    return o_gai_net(node, svc, h, net, mark, r);
}

static void hook(const char* name, void* repl, void** orig) {
    void* sym = dlsym(RTLD_DEFAULT, name);
    if (!sym) { LOGI("dlsym %s = NULL (skip)", name); return; }
    A64HookFunction(sym, repl, orig);
    LOGI("hooked %s @ %p -> trampoline %p", name, sym, *orig);
}

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM*, void*) {
    LOGI("JNI_OnLoad: arming interceptor via And64InlineHook");
    hook("kill",        (void*)my_kill,        (void**)&o_kill);
    hook("killpg",      (void*)my_killpg,      (void**)&o_killpg);
    hook("raise",       (void*)my_raise,       (void**)&o_raise);
    hook("pthread_kill",(void*)my_pthread_kill,(void**)&o_pthread_kill);
    hook("abort",       (void*)my_abort,       (void**)&o_abort);
    hook("syscall",     (void*)my_syscall,     (void**)&o_syscall);
    hook("getaddrinfo", (void*)my_gai,         (void**)&o_gai);
    hook("android_getaddrinfofornet", (void*)my_gai_net, (void**)&o_gai_net);
    LOGI("interceptor + DNS filter armed");
    return JNI_VERSION_1_6;
}
