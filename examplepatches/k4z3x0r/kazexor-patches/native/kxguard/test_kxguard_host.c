/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/* native/kxguard/test_kxguard_host.c — Host-side unit tests for KazeXorGuard policy & AArch64 relocator */

#include <stdio.h>
#include <stdlib.h>

#include "kx_policy.h"
#include "kx_a64_reloc.h"

static int g_failures = 0;

#define EXPECT_EQ(a, b, msg)                                                           \
    do {                                                                               \
        uint64_t _va = (uint64_t)(a);                                                  \
        uint64_t _vb = (uint64_t)(b);                                                  \
        if (_va != _vb) {                                                              \
            fprintf(stderr, "FAIL: %s (got=0x%llx expected=0x%llx)\n",                 \
                    (msg), (unsigned long long)_va, (unsigned long long)_vb);          \
            ++g_failures;                                                              \
        }                                                                              \
    } while (0)

static void test_signal_policy(void) {
    const int blocked[] = { 3, 6, 7, 9, 11, 15 };
    for (size_t i = 0; i < sizeof(blocked) / sizeof(blocked[0]); ++i) {
        EXPECT_EQ(kx_is_blocked_signal(blocked[i]), 1, "fatal signal must be blocked");
    }
    const int allowed[] = { -1, 0, 1, 2, 10, 12, 14, 17, 18, 19, 28, 32, 64 };
    for (size_t i = 0; i < sizeof(allowed) / sizeof(allowed[0]); ++i) {
        EXPECT_EQ(kx_is_blocked_signal(allowed[i]), 0, "benign/non-target signal must pass");
    }
}

static void test_syscall_policy(void) {
    EXPECT_EQ(kx_is_blocked_syscall(93), 1, "SYS_exit blocked");
    EXPECT_EQ(kx_is_blocked_syscall(94), 1, "SYS_exit_group blocked");
    EXPECT_EQ(kx_is_blocked_syscall(129), 1, "SYS_kill blocked");
    EXPECT_EQ(kx_is_blocked_syscall(130), 1, "SYS_tkill blocked");
    EXPECT_EQ(kx_is_blocked_syscall(131), 1, "SYS_tgkill blocked");
    EXPECT_EQ(kx_is_blocked_syscall(172), 0, "SYS_getpid allowed");
    EXPECT_EQ(kx_is_blocked_syscall(178), 0, "SYS_gettid allowed");
    EXPECT_EQ(kx_is_blocked_syscall(63), 0, "SYS_read allowed");
}

static void test_dns_policy(void) {
    EXPECT_EQ(kx_is_blocked_telemetry_host("notify.bugsnag.com"), 1, "bugsnag blocked");
    EXPECT_EQ(kx_is_blocked_telemetry_host("API.BUGSNAG.COM"), 1, "uppercase bugsnag blocked");
    EXPECT_EQ(kx_is_blocked_telemetry_host("logs.netflix.com"), 1, "logs.netflix.com blocked");
    EXPECT_EQ(kx_is_blocked_telemetry_host("android.prod.cloud.netflix.com"), 0, "streaming API allowed");
    EXPECT_EQ(kx_is_blocked_telemetry_host("127.0.0.1"), 0, "loopback allowed");
    EXPECT_EQ(kx_is_blocked_telemetry_host(NULL), 0, "NULL host safe");
    EXPECT_EQ(kx_is_blocked_telemetry_host(""), 0, "empty host safe");
}

static void test_reloc_killpg_tbnz_near(void) {
    /* Real Android 15 killpg+4: 0x37f80060 => tbnz w0, #31, +12 (0x6ae90 -> 0x6ae9c) */
    uint32_t out[32] = {0};
    const uint64_t orig_pc = 0x700006ae90ull;
    const uint64_t tramp_va = 0x7001000020ull; /* ~16 MiB away: within +-128 MiB */

    kx_a64_emitter_t em;
    kx_emit_init(&em, out, tramp_va, 32u);
    EXPECT_EQ(kx_relocate_insn(&em, 0x37f80060u, orig_pc), 1, "relocate tbnz");
    /* First emitted insn must be inverted TBZ w0, #31, +8 (skipping 1 direct B insn -> imm14=2). */
    EXPECT_EQ(out[0], 0x36f80040u, "inverted tbz skips 2 insns");
    /* Second emitted insn must be direct PC-relative B to 0x700006ae9c. */
    EXPECT_EQ((out[1] & 0xfc000000u), 0x14000000u, "direct B emitted for near target");
    const int64_t disp = kx_sign_extend(out[1] & 0x03ffffffu, 26u) << 2;
    EXPECT_EQ((uint64_t)((int64_t)(tramp_va + 4u) + disp), orig_pc + 12u, "B lands exactly on 0x6ae9c");
}

static void test_reloc_b_bl_adrp_cbz_ldr(void) {
    uint32_t out[64] = {0};
    const uint64_t orig_pc = 0x7000080000ull;
    const uint64_t tramp_va = 0x7000100020ull;

    kx_a64_emitter_t em;
    kx_emit_init(&em, out, tramp_va, 64u);

    /* ADRP x1, +0x10000 -> must emit literal load into x1 for 0x7000090000 */
    EXPECT_EQ(kx_relocate_insn(&em, 0x90000081u, orig_pc), 1, "relocate adrp");
    /* CBZ x0, +0x20 */
    EXPECT_EQ(kx_relocate_insn(&em, 0xb4000100u, orig_pc + 4u), 1, "relocate cbz");
    /* B.hi +0x8c */
    EXPECT_EQ(kx_relocate_insn(&em, 0x54000468u, orig_pc + 8u), 1, "relocate b.hi");
    /* BL +0x400 */
    EXPECT_EQ(kx_relocate_insn(&em, 0x94000100u, orig_pc + 12u), 1, "relocate bl");
    /* LDR x2, [pc, #0x40] */
    EXPECT_EQ(kx_relocate_insn(&em, 0x58000202u, orig_pc + 16u), 1, "relocate ldr literal");
    /* PACIASP verbatim */
    EXPECT_EQ(kx_relocate_insn(&em, KX_A64_PACIASP, orig_pc + 20u), 1, "relocate paciasp");
    EXPECT_EQ(out[em.count - 1u], KX_A64_PACIASP, "paciasp preserved verbatim");
    EXPECT_EQ(em.overflow, 0, "no emitter overflow");
}

static void test_bridge_alignment(void) {
    uint32_t out[16] = {0};
    kx_a64_emitter_t em;
    kx_emit_init(&em, out, 0x7000100000ull, 16u);
    kx_emit_bridge(&em, 0x7123456789abcdefull);
    EXPECT_EQ(out[0], KX_A64_BTI_C, "bridge starts with BTI c");
    EXPECT_EQ(out[1], 0x58000070u, "bridge LDR x16, #12");
    EXPECT_EQ(out[2], KX_A64_BR_X16, "bridge BR x16");
    EXPECT_EQ(out[3], KX_A64_NOP, "bridge alignment NOP");
    EXPECT_EQ(out[4], 0x89abcdefu, "bridge low32");
    EXPECT_EQ(out[5], 0x71234567u, "bridge high32");
}

int main(void) {
    test_signal_policy();
    test_syscall_policy();
    test_dns_policy();
    test_reloc_killpg_tbnz_near();
    test_reloc_b_bl_adrp_cbz_ldr();
    test_bridge_alignment();
    if (g_failures != 0) {
        fprintf(stderr, "KXGUARD HOST TESTS FAILED: %d failure(s)\n", g_failures);
        return 1;
    }
    printf("[kxguard_host_test] ALL 6 TEST SUITES PASSED (0 failures)\n");
    return 0;
}
