/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
/* native/kxguard/kx_policy.h — Pure, zero-allocation self-termination & crash-DNS policy rules */

#ifndef KAZEXOR_KX_POLICY_H
#define KAZEXOR_KX_POLICY_H

#include <stddef.h>
#include <stdint.h>

/* Linux AArch64 syscall numbers (asm-generic/unistd.h). */
enum {
    KX_SYS_EXIT       = 93,
    KX_SYS_EXIT_GROUP = 94,
    KX_SYS_KILL       = 129,
    KX_SYS_TKILL      = 130,
    KX_SYS_TGKILL     = 131
};

/* POSIX fatal self-termination signals intercepted to keep re-signed builds alive. */
enum {
    KX_SIGQUIT = 3,
    KX_SIGABRT = 6,
    KX_SIGBUS  = 7,
    KX_SIGKILL = 9,
    KX_SIGSEGV = 11,
    KX_SIGTERM = 15
};

static inline int kx_is_blocked_signal(int sig) {
    if (sig < 0 || sig > 31) {
        return 0;
    }
    const uint32_t mask = (1u << KX_SIGQUIT) |
                          (1u << KX_SIGABRT) |
                          (1u << KX_SIGBUS)  |
                          (1u << KX_SIGKILL) |
                          (1u << KX_SIGSEGV) |
                          (1u << KX_SIGTERM);
    return (int)((mask >> (uint32_t)sig) & 1u);
}

static inline int kx_is_blocked_syscall(long nr) {
    return (nr == KX_SYS_EXIT)       ||
           (nr == KX_SYS_EXIT_GROUP) ||
           (nr == KX_SYS_KILL)       ||
           (nr == KX_SYS_TKILL)      ||
           (nr == KX_SYS_TGKILL);
}

static inline unsigned char kx_ascii_lower(unsigned char c) {
    return (c >= 'A' && c <= 'Z') ? (unsigned char)(c + ('a' - 'A')) : c;
}

static inline int kx_ascii_contains_ci(const char *haystack, const char *needle) {
    if (haystack == NULL || needle == NULL || needle[0] == '\0') {
        return 0;
    }
    for (size_t i = 0; haystack[i] != '\0'; ++i) {
        size_t j = 0;
        while (needle[j] != '\0' && haystack[i + j] != '\0' &&
               kx_ascii_lower((unsigned char)haystack[i + j]) ==
                   kx_ascii_lower((unsigned char)needle[j])) {
            ++j;
        }
        if (needle[j] == '\0') {
            return 1;
        }
    }
    return 0;
}

/* Blocks crash-telemetry DNS lookups emitted by tamper-watchdogs without touching media CDNs. */
static inline int kx_is_blocked_telemetry_host(const char *host) {
    if (host == NULL || host[0] == '\0') {
        return 0;
    }
    return kx_ascii_contains_ci(host, "bugsnag.com") ||
           kx_ascii_contains_ci(host, "logs.netflix.com");
}

#endif /* KAZEXOR_KX_POLICY_H */
