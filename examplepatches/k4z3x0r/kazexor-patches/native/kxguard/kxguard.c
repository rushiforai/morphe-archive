/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * native/kxguard/kxguard.c
 * Independent KazeXor Guard Engine (libkxguard.so) for Android API 26+ (AArch64 / 16 KB ELF).
 *
 * Keeps non-root re-signed host builds alive without touching DRM/Widevine L1:
 * - Zero third-party inline hooking libraries.
 * - Strict W^X trampoline slab (mapped RW -> populated -> flipped RX; zero RWX pages retained).
 * - ARMv8.5-A BTI + PAC aware near-range patching (4-8 bytes touched in libc.so, direct B return).
 */

#include <stddef.h>
#include <stdint.h>

#include "kx_policy.h"
#include "kx_a64_reloc.h"

#define KX_LOG_TAG         "KazeXorGuard"
#define KX_ANDROID_LOG_INF 4
#define KX_ANDROID_LOG_WRN 5
#define KX_JNI_VERSION_1_6 0x00010006
#define KX_EAI_NONAME      8
#define KX_PROT_READ       1
#define KX_PROT_WRITE      2
#define KX_PROT_EXEC       4
#define KX_MAP_PRIVATE     0x02
#define KX_MAP_ANONYMOUS   0x20
#define KX_MAP_FAILED      ((void *)(intptr_t)-1)
#define KX_O_RDONLY        0
#define KX_SC_PAGESIZE     39
#define KX_MAX_HOOKS       8
#define KX_SLOT_BYTES      256u
#define KX_SLAB_BYTES      16384u

typedef struct {
    const char *dli_fname;
    void       *dli_fbase;
    const char *dli_sname;
    void       *dli_saddr;
} kx_dl_info_t;

/* Minimal Bionic / libdl / liblog ABI declarations (no NDK headers required). */
extern void *dlsym(void *handle, const char *symbol);
extern int   dladdr(const void *addr, kx_dl_info_t *info);
extern int   mprotect(void *addr, size_t len, int prot);
extern void *mmap(void *addr, size_t length, int prot, int flags, int fd, int64_t offset);
extern int   munmap(void *addr, size_t length);
extern long  sysconf(int name);
extern int   open(const char *pathname, int flags, ...);
extern long  read(int fd, void *buf, size_t count);
extern int   close(int fd);
extern int   pause(void);
extern int   __android_log_print(int prio, const char *tag, const char *fmt, ...);

/* Standard Android API 26 ELF note (.note.android.ident). */
typedef struct {
    uint32_t namesz;
    uint32_t descsz;
    uint32_t type;
    char     name[8];
    uint32_t api_level;
} kx_android_note_t;

__attribute__((section(".note.android.ident"), aligned(4), used))
static const kx_android_note_t g_kx_android_ident = {
    8u,
    4u,
    1u,
    { 'A', 'n', 'd', 'r', 'o', 'i', 'd', '\0' },
    26u
};

/* Original trampolines (populated before slab flips to RX). */
typedef int  (*fn_kill_t)(int, int);
typedef int  (*fn_killpg_t)(int, int);
typedef int  (*fn_raise_t)(int);
typedef int  (*fn_pthread_kill_t)(unsigned long, int);
typedef void (*fn_abort_t)(void);
typedef long (*fn_syscall_t)(long, long, long, long, long, long, long);
typedef int  (*fn_getaddrinfo_t)(const char *, const char *, const void *, void **);
typedef int  (*fn_android_gai_t)(const char *, const char *, const void *, unsigned, unsigned, void **);

static fn_kill_t         g_orig_kill;
static fn_killpg_t       g_orig_killpg;
static fn_raise_t        g_orig_raise;
static fn_pthread_kill_t g_orig_pthread_kill;
static fn_abort_t        g_orig_abort;
static fn_syscall_t      g_orig_syscall;
static fn_getaddrinfo_t  g_orig_getaddrinfo;
static fn_android_gai_t  g_orig_android_gai;

static int      g_armed;
static uint64_t g_stat_hooked;
static uint64_t g_stat_blocked_sig;
static uint64_t g_stat_blocked_sys;
static uint64_t g_stat_blocked_dns;
static uint64_t g_stat_blocked_abort;
static uint64_t g_stat_near_hooks;

static const char *kx_caller_name(const void *ret_addr) {
    kx_dl_info_t info;
    info.dli_fname = NULL;
    info.dli_fbase = NULL;
    info.dli_sname = NULL;
    info.dli_saddr = NULL;
    if (dladdr(ret_addr, &info) != 0 && info.dli_fname != NULL) {
        return info.dli_fname;
    }
    return "?";
}

/* ------------------------------------------------------------------ Interceptors */

static int kx_hook_kill(int pid, int sig) {
    if (kx_is_blocked_signal(sig)) {
        __atomic_fetch_add(&g_stat_blocked_sig, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked kill(pid=%d, sig=%d) <- %s",
            pid, sig, kx_caller_name(__builtin_return_address(0))
        );
        return 0;
    }
    return g_orig_kill(pid, sig);
}

static int kx_hook_killpg(int pgrp, int sig) {
    if (kx_is_blocked_signal(sig)) {
        __atomic_fetch_add(&g_stat_blocked_sig, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked killpg(pgrp=%d, sig=%d) <- %s",
            pgrp, sig, kx_caller_name(__builtin_return_address(0))
        );
        return 0;
    }
    return g_orig_killpg(pgrp, sig);
}

static int kx_hook_raise(int sig) {
    if (kx_is_blocked_signal(sig)) {
        __atomic_fetch_add(&g_stat_blocked_sig, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked raise(sig=%d) <- %s",
            sig, kx_caller_name(__builtin_return_address(0))
        );
        return 0;
    }
    return g_orig_raise(sig);
}

static int kx_hook_pthread_kill(unsigned long tid, int sig) {
    if (kx_is_blocked_signal(sig)) {
        __atomic_fetch_add(&g_stat_blocked_sig, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked pthread_kill(sig=%d) <- %s",
            sig, kx_caller_name(__builtin_return_address(0))
        );
        return 0;
    }
    return g_orig_pthread_kill(tid, sig);
}

static void kx_hook_abort(void) {
    __atomic_fetch_add(&g_stat_blocked_abort, 1u, __ATOMIC_RELAXED);
    __android_log_print(
        KX_ANDROID_LOG_WRN, KX_LOG_TAG,
        "parked abort() <- %s",
        kx_caller_name(__builtin_return_address(0))
    );
    for (;;) {
        (void)pause();
    }
}

static long kx_hook_syscall(long nr, long a1, long a2, long a3, long a4, long a5, long a6) {
    if (kx_is_blocked_syscall(nr)) {
        __atomic_fetch_add(&g_stat_blocked_sys, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked syscall(nr=%ld, a1=%ld, a2=%ld) <- %s",
            nr, a1, a2, kx_caller_name(__builtin_return_address(0))
        );
        return 0;
    }
    return g_orig_syscall(nr, a1, a2, a3, a4, a5, a6);
}

static int kx_hook_getaddrinfo(const char *node, const char *service, const void *hints, void **res) {
    if (kx_is_blocked_telemetry_host(node)) {
        __atomic_fetch_add(&g_stat_blocked_dns, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked telemetry DNS: %s", node
        );
        return KX_EAI_NONAME;
    }
    return g_orig_getaddrinfo(node, service, hints, res);
}

static int kx_hook_android_gai(
    const char *node,
    const char *service,
    const void *hints,
    unsigned netid,
    unsigned mark,
    void **res
) {
    if (kx_is_blocked_telemetry_host(node)) {
        __atomic_fetch_add(&g_stat_blocked_dns, 1u, __ATOMIC_RELAXED);
        __android_log_print(
            KX_ANDROID_LOG_INF, KX_LOG_TAG,
            "blocked telemetry DNS: %s", node
        );
        return KX_EAI_NONAME;
    }
    return g_orig_android_gai(node, service, hints, netid, mark, res);
}

/* ------------------------------------------------------------------ AArch64 W^X Patcher */

static void kx_flush_icache(void *start, size_t len) {
    uint64_t ctr = 0;
    __asm__ volatile("mrs %0, ctr_el0" : "=r"(ctr));
    const size_t dline = (size_t)4u << ((ctr >> 16u) & 0xfu);
    const size_t iline = (size_t)4u << (ctr & 0xfu);
    const uintptr_t begin = (uintptr_t)start;
    const uintptr_t end = begin + len;
    for (uintptr_t p = begin & ~(dline - 1u); p < end; p += dline) {
        __asm__ volatile("dc cvau, %0" :: "r"(p) : "memory");
    }
    __asm__ volatile("dsb ish" ::: "memory");
    for (uintptr_t p = begin & ~(iline - 1u); p < end; p += iline) {
        __asm__ volatile("ic ivau, %0" :: "r"(p) : "memory");
    }
    __asm__ volatile("dsb ish\nisb" ::: "memory");
}

static size_t kx_page_size(void) {
    long ps = sysconf(KX_SC_PAGESIZE);
    return (ps >= 4096L) ? (size_t)ps : 4096u;
}

static int kx_hex_digit(char c) {
    if (c >= '0' && c <= '9') return c - '0';
    if (c >= 'a' && c <= 'f') return 10 + (c - 'a');
    if (c >= 'A' && c <= 'F') return 10 + (c - 'A');
    return -1;
}

/* Parses /proc/self/maps to find an unmapped gap within +-112 MiB of `anchor`. */
static uint64_t kx_find_near_va_gap(uint64_t anchor, size_t slab_size) {
    const uint64_t max_dist = 112ull * 1024ull * 1024ull;
    const uint64_t win_lo = (anchor > max_dist) ? ((anchor - max_dist) & ~0xffffull) : 0x100000ull;
    const uint64_t win_hi = (anchor + max_dist) & ~0xffffull;

    int fd = open("/proc/self/maps", KX_O_RDONLY);
    if (fd < 0) {
        return 0;
    }

    char buf[4096];
    uint64_t prev_end = 0;
    uint64_t best_cand = 0;
    uint64_t best_dist = ~0ull;

    uint64_t cur_lo = 0, cur_hi = 0;
    int state = 0; /* 0=lo, 1=hi, 2=skip_line */
    long n;
    while ((n = read(fd, buf, sizeof(buf))) > 0) {
        for (long i = 0; i < n; ++i) {
            char c = buf[i];
            if (c == '\n') {
                if (state == 2 && cur_hi > cur_lo) {
                    if (prev_end > 0 && cur_lo > prev_end) {
                        uint64_t gap_lo = (prev_end + 0xffffull) & ~0xffffull;
                        uint64_t gap_hi = cur_lo & ~0xffffull;
                        if (gap_lo < win_lo) gap_lo = win_lo;
                        if (gap_hi > win_hi) gap_hi = win_hi;
                        if (gap_hi >= gap_lo + slab_size) {
                            /* Pick endpoint closest to anchor inside the free gap. */
                            uint64_t cand = (anchor <= gap_lo)
                                ? gap_lo
                                : ((anchor >= gap_hi - slab_size) ? (gap_hi - slab_size)
                                                                  : (anchor & ~0xffffull));
                            uint64_t dist = (cand >= anchor) ? (cand - anchor) : (anchor - cand);
                            if (dist < best_dist) {
                                best_dist = dist;
                                best_cand = cand;
                            }
                        }
                    }
                    prev_end = cur_hi;
                }
                cur_lo = 0;
                cur_hi = 0;
                state = 0;
                continue;
            }
            if (state == 0) {
                if (c == '-') {
                    state = 1;
                } else {
                    int d = kx_hex_digit(c);
                    if (d >= 0) cur_lo = (cur_lo << 4u) | (uint64_t)d;
                    else state = 2;
                }
            } else if (state == 1) {
                if (c == ' ') {
                    state = 2;
                } else {
                    int d = kx_hex_digit(c);
                    if (d >= 0) cur_hi = (cur_hi << 4u) | (uint64_t)d;
                    else state = 2;
                }
            }
        }
    }
    close(fd);
    return best_cand;
}

static uint8_t *kx_alloc_wx_slab(uint64_t anchor, size_t slab_size) {
    uint64_t hint = kx_find_near_va_gap(anchor, slab_size);
    if (hint != 0) {
        void *p = mmap((void *)(uintptr_t)hint, slab_size,
                       KX_PROT_READ | KX_PROT_WRITE,
                       KX_MAP_PRIVATE | KX_MAP_ANONYMOUS, -1, 0);
        if (p != KX_MAP_FAILED) {
            if (kx_fits_b26(anchor, (uint64_t)(uintptr_t)p)) {
                return (uint8_t *)p;
            }
            (void)munmap(p, slab_size);
        }
    }
    /* Fallback: step outwards +-16..112 MiB around anchor with non-fixed hint. */
    for (uint64_t step = 16ull; step <= 112ull; step += 16ull) {
        const uint64_t delta = step * 1024ull * 1024ull;
        uint64_t tries[2] = {
            (anchor + delta) & ~0xffffull,
            (anchor > delta) ? ((anchor - delta) & ~0xffffull) : 0ull
        };
        for (int t = 0; t < 2; ++t) {
            if (tries[t] == 0) continue;
            void *p = mmap((void *)(uintptr_t)tries[t], slab_size,
                           KX_PROT_READ | KX_PROT_WRITE,
                           KX_MAP_PRIVATE | KX_MAP_ANONYMOUS, -1, 0);
            if (p != KX_MAP_FAILED) {
                if (kx_fits_b26(anchor, (uint64_t)(uintptr_t)p)) {
                    return (uint8_t *)p;
                }
                (void)munmap(p, slab_size);
            }
        }
    }
    /* Last resort: arbitrary RW anonymous slab (far 16-byte detour path). */
    void *p = mmap(NULL, slab_size,
                   KX_PROT_READ | KX_PROT_WRITE,
                   KX_MAP_PRIVATE | KX_MAP_ANONYMOUS, -1, 0);
    return (p == KX_MAP_FAILED) ? NULL : (uint8_t *)p;
}

typedef struct {
    const char *symbol;
    void       *handler;
    void      **orig_out;
    void       *target;
    uint32_t    patch_insns[4];
    size_t      patch_count;
    int         is_near;
} kx_hook_job_t;

static int kx_ensure_target_readable(const void *addr, size_t len, size_t page_sz) {
    const uintptr_t start = (uintptr_t)addr;
    const uintptr_t page_start = start & ~(page_sz - 1u);
    const uintptr_t page_end = (start + len + page_sz - 1u) & ~(page_sz - 1u);
    const size_t span = page_end - page_start;
    return mprotect((void *)page_start, span, KX_PROT_READ | KX_PROT_EXEC) == 0;
}

static int kx_prepare_hook_slot(kx_hook_job_t *job, uint8_t *slot_ptr, size_t page_sz) {
    uint32_t *target = (uint32_t *)job->target;
    const uint64_t target_va = (uint64_t)(uintptr_t)target;
    const uint64_t bridge_va = (uint64_t)(uintptr_t)slot_ptr;
    const uint64_t tramp_va  = bridge_va + 0x20u;

    /* 0. Android 10 (API 29) maps libc .text as Execute-Only Memory (XOM).
     * Ensure target prologue bytes are readable (RX) before inspecting them. */
    if (!kx_ensure_target_readable(job->target, 16u, page_sz)) {
        return 0;
    }

    /* 1. Build incoming bridge at slot+0x00 (BTI c -> LDR x16 -> BR x16 -> handler). */
    kx_a64_emitter_t br;
    kx_emit_init(&br, (uint32_t *)slot_ptr, bridge_va, 8u);
    kx_emit_bridge(&br, (uint64_t)(uintptr_t)job->handler);
    if (br.overflow) {
        return 0;
    }

    /* 2. Choose minimal BTI-safe detour sequence for libc target. */
    const uint32_t first = target[0];
    const int can_near = kx_fits_b26(target_va + 4u, bridge_va) &&
                         kx_fits_b26(target_va, bridge_va);
    size_t reloc_start = 0;
    size_t reloc_end = 0;

    if (can_near) {
        job->is_near = 1;
        if (kx_is_bti_landing(first)) {
            /* +0x00 is already BTI c/jc: preserve it, overwrite ONLY +0x04 (4 bytes). */
            job->patch_insns[0] = first;
            job->patch_insns[1] = kx_encode_b(target_va + 4u, bridge_va, 0);
            job->patch_count = 2u;
            reloc_start = 1u;
            reloc_end = 2u;
        } else if (kx_is_pac_or_bti_entry(first)) {
            /* +0x00 is PACIASP/BTI: install BTI c at +0x00 + B bridge at +0x04 (8 bytes). */
            job->patch_insns[0] = KX_A64_BTI_C;
            job->patch_insns[1] = kx_encode_b(target_va + 4u, bridge_va, 0);
            job->patch_count = 2u;
            reloc_start = 0u;
            reloc_end = 2u;
        } else {
            /* Pre-BTI prologue: overwrite ONLY +0x00 with direct B bridge (4 bytes). */
            job->patch_insns[0] = kx_encode_b(target_va, bridge_va, 0);
            job->patch_count = 1u;
            reloc_start = 0u;
            reloc_end = 1u;
        }
    } else {
        /* Far fallback (16 bytes): LDR x16, #8; BR x16; .quad handler. */
        job->is_near = 0;
        const uint64_t dst = (uint64_t)(uintptr_t)job->handler;
        job->patch_insns[0] = kx_encode_ldr_x_lit(16u, 8);
        job->patch_insns[1] = KX_A64_BR_X16;
        job->patch_insns[2] = (uint32_t)(dst & 0xffffffffu);
        job->patch_insns[3] = (uint32_t)(dst >> 32u);
        job->patch_count = 4u;
        reloc_start = 0u;
        reloc_end = 4u;
    }

    /* 3. Build BTI-safe relocated original trampoline at slot+0x20. */
    kx_a64_emitter_t tr;
    kx_emit_init(&tr, (uint32_t *)(slot_ptr + 0x20u), tramp_va, (KX_SLOT_BYTES - 0x20u) / 4u);
    kx_emit_u32(&tr, KX_A64_BTI_C);
    for (size_t i = reloc_start; i < reloc_end; ++i) {
        if (!kx_relocate_insn(&tr, target[i], target_va + (uint64_t)(i * 4u))) {
            return 0;
        }
    }
    kx_emit_jump(&tr, target_va + (uint64_t)(reloc_end * 4u));
    if (tr.overflow) {
        return 0;
    }

    *job->orig_out = (void *)(uintptr_t)tramp_va;
    return 1;
}

static int kx_commit_target_patch(const kx_hook_job_t *job, size_t page_sz) {
    const uintptr_t addr = (uintptr_t)job->target;
    const size_t patch_bytes = job->patch_count * 4u;
    const uintptr_t page_start = addr & ~(page_sz - 1u);
    const uintptr_t page_end = (addr + patch_bytes + page_sz - 1u) & ~(page_sz - 1u);
    const size_t span = page_end - page_start;

    if (mprotect((void *)page_start, span, KX_PROT_READ | KX_PROT_WRITE | KX_PROT_EXEC) != 0) {
        return 0;
    }

    volatile uint32_t *dst = (volatile uint32_t *)job->target;
    for (size_t i = 0; i < job->patch_count; ++i) {
        __atomic_store_n(&dst[i], job->patch_insns[i], __ATOMIC_RELEASE);
    }
    kx_flush_icache(job->target, patch_bytes);

    /* Immediately restore target code page to strict RX (zero lingering RWX). */
    (void)mprotect((void *)page_start, span, KX_PROT_READ | KX_PROT_EXEC);
    return 1;
}

__attribute__((visibility("default")))
int JNI_OnLoad(void *vm, void *reserved) {
    (void)vm;
    (void)reserved;

    if (__atomic_exchange_n(&g_armed, 1, __ATOMIC_ACQ_REL) != 0) {
        return KX_JNI_VERSION_1_6;
    }

    kx_hook_job_t jobs[KX_MAX_HOOKS] = {
        { "kill",                      (void *)kx_hook_kill,         (void **)&g_orig_kill,         NULL, {0}, 0, 0 },
        { "killpg",                    (void *)kx_hook_killpg,       (void **)&g_orig_killpg,       NULL, {0}, 0, 0 },
        { "raise",                     (void *)kx_hook_raise,        (void **)&g_orig_raise,        NULL, {0}, 0, 0 },
        { "pthread_kill",              (void *)kx_hook_pthread_kill, (void **)&g_orig_pthread_kill, NULL, {0}, 0, 0 },
        { "abort",                     (void *)kx_hook_abort,        (void **)&g_orig_abort,        NULL, {0}, 0, 0 },
        { "syscall",                   (void *)kx_hook_syscall,      (void **)&g_orig_syscall,      NULL, {0}, 0, 0 },
        { "getaddrinfo",               (void *)kx_hook_getaddrinfo,  (void **)&g_orig_getaddrinfo,  NULL, {0}, 0, 0 },
        { "android_getaddrinfofornet", (void *)kx_hook_android_gai,  (void **)&g_orig_android_gai,  NULL, {0}, 0, 0 },
    };

    uint64_t anchor = 0;
    for (size_t i = 0; i < KX_MAX_HOOKS; ++i) {
        jobs[i].target = dlsym(NULL, jobs[i].symbol);
        if (jobs[i].target != NULL && anchor == 0) {
            anchor = (uint64_t)(uintptr_t)jobs[i].target;
        }
    }

    if (anchor == 0) {
        __android_log_print(KX_ANDROID_LOG_WRN, KX_LOG_TAG, "no libc symbols resolved");
        return KX_JNI_VERSION_1_6;
    }

    const size_t page_sz = kx_page_size();
    const size_t slab_sz = (KX_SLAB_BYTES >= page_sz) ? KX_SLAB_BYTES : page_sz;
    uint8_t *slab = kx_alloc_wx_slab(anchor, slab_sz);
    if (slab == NULL) {
        __android_log_print(KX_ANDROID_LOG_WRN, KX_LOG_TAG, "failed to allocate W^X trampoline slab");
        return KX_JNI_VERSION_1_6;
    }

    int prepared[KX_MAX_HOOKS] = {0};
    for (size_t i = 0; i < KX_MAX_HOOKS; ++i) {
        if (jobs[i].target == NULL) {
            continue;
        }
        prepared[i] = kx_prepare_hook_slot(&jobs[i], slab + (i * KX_SLOT_BYTES), page_sz);
    }

    /* Strictly flip trampoline slab RW -> RX BEFORE any libc detour becomes live. */
    kx_flush_icache(slab, slab_sz);
    if (mprotect(slab, slab_sz, KX_PROT_READ | KX_PROT_EXEC) != 0) {
        __android_log_print(KX_ANDROID_LOG_WRN, KX_LOG_TAG, "failed to seal W^X slab RX");
        (void)munmap(slab, slab_sz);
        return KX_JNI_VERSION_1_6;
    }

    uint64_t hooked = 0;
    uint64_t near_cnt = 0;
    for (size_t i = 0; i < KX_MAX_HOOKS; ++i) {
        if (!prepared[i]) {
            continue;
        }
        if (kx_commit_target_patch(&jobs[i], page_sz)) {
            ++hooked;
            if (jobs[i].is_near) {
                ++near_cnt;
            }
        }
    }

    __atomic_store_n(&g_stat_hooked, hooked, __ATOMIC_RELEASE);
    __atomic_store_n(&g_stat_near_hooks, near_cnt, __ATOMIC_RELEASE);
    __android_log_print(
        KX_ANDROID_LOG_INF, KX_LOG_TAG,
        "KazeXorGuard armed (%llu/%u hooks, near=%llu, W^X=RX-only)",
        (unsigned long long)hooked, (unsigned)KX_MAX_HOOKS, (unsigned long long)near_cnt
    );
    return KX_JNI_VERSION_1_6;
}

__attribute__((visibility("default")))
uint64_t kxguard_get_stats(uint32_t which) {
    switch (which) {
        case 0: return __atomic_load_n(&g_stat_hooked, __ATOMIC_ACQUIRE);
        case 1: return __atomic_load_n(&g_stat_blocked_sig, __ATOMIC_RELAXED);
        case 2: return __atomic_load_n(&g_stat_blocked_sys, __ATOMIC_RELAXED);
        case 3: return __atomic_load_n(&g_stat_blocked_dns, __ATOMIC_RELAXED);
        case 4: return __atomic_load_n(&g_stat_blocked_abort, __ATOMIC_RELAXED);
        case 5: return __atomic_load_n(&g_stat_near_hooks, __ATOMIC_ACQUIRE);
        default: return 0;
    }
}
