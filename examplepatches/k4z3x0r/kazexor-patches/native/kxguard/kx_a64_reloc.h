/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
/*
 * native/kxguard/kx_a64_reloc.h
 * Clean-room KazeXor ARMv8-A / ARMv8.5-A AArch64 instruction encoder & relocator.
 *
 * Design principles:
 * - Zero third-party hooking library code.
 * - Direct PC-relative B (PSTATE.BTYPE = 00) whenever target is within +-128 MiB so jumping
 *   back into guarded BTI libc.so instructions never triggers SIGILL on ARMv8.5+/v9 SoCs.
 * - Preserves/emits BTI c landing pads at entry points and 8-byte aligns every 64-bit literal.
 */

#ifndef KAZEXOR_KX_A64_RELOC_H
#define KAZEXOR_KX_A64_RELOC_H

#include <stddef.h>
#include <stdint.h>

enum {
    KX_A64_NOP     = 0xd503201fu,
    KX_A64_PACIASP = 0xd503233fu,
    KX_A64_BTI_C   = 0xd503245fu,
    KX_A64_BTI_J   = 0xd503249fu,
    KX_A64_BTI_JC  = 0xd50324dfu,
    KX_A64_BR_X16  = 0xd61f0200u,
    KX_A64_BLR_X16 = 0xd63f0200u
};

typedef struct {
    uint32_t *buf;
    uint64_t  base_va;
    size_t    count;
    size_t    cap;
    int       overflow;
} kx_a64_emitter_t;

static inline void kx_emit_init(kx_a64_emitter_t *e, uint32_t *buf, uint64_t base_va, size_t cap) {
    e->buf = buf;
    e->base_va = base_va;
    e->count = 0;
    e->cap = cap;
    e->overflow = 0;
}

static inline uint64_t kx_emit_pc(const kx_a64_emitter_t *e) {
    return e->base_va + (uint64_t)(e->count * 4u);
}

static inline void kx_emit_u32(kx_a64_emitter_t *e, uint32_t insn) {
    if (e->count < e->cap) {
        e->buf[e->count++] = insn;
    } else {
        e->overflow = 1;
    }
}

static inline void kx_emit_u64(kx_a64_emitter_t *e, uint64_t val) {
    kx_emit_u32(e, (uint32_t)(val & 0xffffffffu));
    kx_emit_u32(e, (uint32_t)(val >> 32u));
}

static inline int64_t kx_sign_extend(uint64_t val, unsigned bits) {
    const uint64_t sign_bit = 1ull << (bits - 1u);
    const uint64_t mask = (1ull << bits) - 1ull;
    const uint64_t v = val & mask;
    return (int64_t)((v ^ sign_bit) - sign_bit);
}

static inline int kx_fits_b26(uint64_t from_pc, uint64_t to_va) {
    const int64_t diff = (int64_t)(to_va - from_pc);
    return ((diff & 3) == 0) && (diff >= -(128ll * 1024ll * 1024ll)) &&
           (diff <= (128ll * 1024ll * 1024ll - 4ll));
}

static inline uint32_t kx_encode_b(uint64_t from_pc, uint64_t to_va, int is_link) {
    const int64_t imm26 = (int64_t)(to_va - from_pc) >> 2;
    const uint32_t op = is_link ? 0x94000000u : 0x14000000u;
    return op | ((uint32_t)imm26 & 0x03ffffffu);
}

static inline uint32_t kx_encode_ldr_x_lit(unsigned rt, int32_t byte_offset) {
    const int32_t imm19 = byte_offset >> 2;
    return 0x58000000u | (((uint32_t)imm19 & 0x7ffffu) << 5u) | (rt & 31u);
}

/* Emits a 64-bit absolute load into x16/rt from an 8-byte aligned literal + branch/skip. */
static inline void kx_emit_load_abs64(kx_a64_emitter_t *e, unsigned rt, uint64_t addr) {
    /*
     * Layout:
     *   ldr rt, #12 (or #8 if aligned)
     *   b   after_literal
     *   [optional nop for 8-byte alignment]
     *   .quad addr
     */
    const int need_pad = (((kx_emit_pc(e) + 8u) & 7u) != 0u);
    const int32_t lit_off = need_pad ? 12 : 8;
    const int32_t skip_insns = need_pad ? 4 : 3;
    kx_emit_u32(e, kx_encode_ldr_x_lit(rt, lit_off));
    kx_emit_u32(e, 0x14000000u | (uint32_t)skip_insns);
    if (need_pad) {
        kx_emit_u32(e, KX_A64_NOP);
    }
    kx_emit_u64(e, addr);
}

/* Emits either direct PC-relative B (preferred: BTI-neutral) or 8-byte aligned LDR+BR x16. */
static inline void kx_emit_jump(kx_a64_emitter_t *e, uint64_t target_va) {
    const uint64_t pc = kx_emit_pc(e);
    if (kx_fits_b26(pc, target_va)) {
        kx_emit_u32(e, kx_encode_b(pc, target_va, 0));
        return;
    }
    const int need_pad = (((pc + 8u) & 7u) != 0u);
    const int32_t lit_off = need_pad ? 12 : 8;
    kx_emit_u32(e, kx_encode_ldr_x_lit(16u, lit_off));
    kx_emit_u32(e, KX_A64_BR_X16);
    if (need_pad) {
        kx_emit_u32(e, KX_A64_NOP);
    }
    kx_emit_u64(e, target_va);
}

/* Emits either direct BL or 8-byte aligned LDR x16 + BLR x16. */
static inline void kx_emit_call(kx_a64_emitter_t *e, uint64_t target_va) {
    const uint64_t pc = kx_emit_pc(e);
    if (kx_fits_b26(pc, target_va)) {
        kx_emit_u32(e, kx_encode_b(pc, target_va, 1));
        return;
    }
    const int need_pad = (((pc + 12u) & 7u) != 0u);
    const int32_t lit_off = need_pad ? 16 : 12;
    const int32_t skip_insns = need_pad ? 4 : 3;
    kx_emit_u32(e, kx_encode_ldr_x_lit(16u, lit_off));
    kx_emit_u32(e, KX_A64_BLR_X16);
    kx_emit_u32(e, 0x14000000u | (uint32_t)skip_insns);
    if (need_pad) {
        kx_emit_u32(e, KX_A64_NOP);
    }
    kx_emit_u64(e, target_va);
}

/* Emits a BTI-safe incoming bridge: BTI c; LDR x16, #12; BR x16; NOP; .quad dst. */
static inline void kx_emit_bridge(kx_a64_emitter_t *e, uint64_t handler_va) {
    kx_emit_u32(e, KX_A64_BTI_C);
    const int need_pad = (((kx_emit_pc(e) + 8u) & 7u) != 0u);
    const int32_t lit_off = need_pad ? 12 : 8;
    kx_emit_u32(e, kx_encode_ldr_x_lit(16u, lit_off));
    kx_emit_u32(e, KX_A64_BR_X16);
    if (need_pad) {
        kx_emit_u32(e, KX_A64_NOP);
    }
    kx_emit_u64(e, handler_va);
}

/*
 * Relocates a single AArch64 instruction originally at `orig_pc` into `e`.
 * Returns 1 on success, 0 if unsupported or emitter overflowed.
 */
static inline int kx_relocate_insn(kx_a64_emitter_t *e, uint32_t insn, uint64_t orig_pc) {
    /* 1. B / BL: [31]=op (0=B, 1=BL), [30:26]=00101, [25:0]=imm26 */
    if ((insn & 0x7c000000u) == 0x14000000u) {
        const int is_link = (int)((insn >> 31u) & 1u);
        const int64_t off = kx_sign_extend(insn & 0x03ffffffu, 26u) << 2;
        const uint64_t target = (uint64_t)((int64_t)orig_pc + off);
        if (is_link) {
            kx_emit_call(e, target);
        } else {
            kx_emit_jump(e, target);
        }
        return !e->overflow;
    }

    /* 2. ADR / ADRP: [31]=op (0=ADR, 1=ADRP), [28:24]=10000 */
    if ((insn & 0x1f000000u) == 0x10000000u) {
        const unsigned rd = insn & 31u;
        const uint64_t immhi = (insn >> 5u) & 0x7ffffu;
        const uint64_t immlo = (insn >> 29u) & 3u;
        const int64_t imm21 = kx_sign_extend((immhi << 2u) | immlo, 21u);
        const int is_adrp = (int)((insn >> 31u) & 1u);
        const uint64_t target = is_adrp
            ? (uint64_t)((int64_t)(orig_pc & ~0xfffu) + (imm21 << 12))
            : (uint64_t)((int64_t)orig_pc + imm21);
        kx_emit_load_abs64(e, rd, target);
        return !e->overflow;
    }

    /* 3. B.cond: [31:24]=01010100, [4]=0, [23:5]=imm19, [3:0]=cond */
    if ((insn & 0xff000010u) == 0x54000000u) {
        const int64_t off = kx_sign_extend((insn >> 5u) & 0x7ffffu, 19u) << 2;
        const uint64_t target = (uint64_t)((int64_t)orig_pc + off);
        const uint32_t inv_cond = (insn & 0xfu) ^ 1u;
        const size_t branch_idx = e->count;
        kx_emit_u32(e, 0x54000000u | inv_cond); /* placeholder inverted B.!cond */
        kx_emit_jump(e, target);
        const int32_t skip_insns = (int32_t)(e->count - branch_idx);
        e->buf[branch_idx] = 0x54000000u | (((uint32_t)skip_insns & 0x7ffffu) << 5u) | inv_cond;
        return !e->overflow;
    }

    /* 4. CBZ / CBNZ: [30:25]=011010, [24]=op, [23:5]=imm19, [4:0]=Rt */
    if ((insn & 0x7e000000u) == 0x34000000u) {
        const int64_t off = kx_sign_extend((insn >> 5u) & 0x7ffffu, 19u) << 2;
        const uint64_t target = (uint64_t)((int64_t)orig_pc + off);
        const uint32_t inv_header = (insn & 0xff00001fu) ^ 0x01000000u; /* flip CBZ <-> CBNZ */
        const size_t branch_idx = e->count;
        kx_emit_u32(e, inv_header);
        kx_emit_jump(e, target);
        const int32_t skip_insns = (int32_t)(e->count - branch_idx);
        e->buf[branch_idx] = inv_header | (((uint32_t)skip_insns & 0x7ffffu) << 5u);
        return !e->overflow;
    }

    /* 5. TBZ / TBNZ: [30:25]=011011, [24]=op, [18:5]=imm14 */
    if ((insn & 0x7e000000u) == 0x36000000u) {
        const int64_t off = kx_sign_extend((insn >> 5u) & 0x3fffu, 14u) << 2;
        const uint64_t target = (uint64_t)((int64_t)orig_pc + off);
        const uint32_t inv_header = (insn & 0xfff8001fu) ^ 0x01000000u; /* flip TBZ <-> TBNZ */
        const size_t branch_idx = e->count;
        kx_emit_u32(e, inv_header);
        kx_emit_jump(e, target);
        const int32_t skip_insns = (int32_t)(e->count - branch_idx);
        e->buf[branch_idx] = inv_header | (((uint32_t)skip_insns & 0x3fffu) << 5u);
        return !e->overflow;
    }

    /* 6. LDR (literal) GPR 32/64/SW: [29:24]=011000, [26]=0 */
    if ((insn & 0x3b000000u) == 0x18000000u) {
        const unsigned opc = (insn >> 30u) & 3u;
        const unsigned rt = insn & 31u;
        const int64_t off = kx_sign_extend((insn >> 5u) & 0x7ffffu, 19u) << 2;
        const uint64_t lit_addr = (uint64_t)((int64_t)orig_pc + off);
        if (opc == 3u) {
            /* PRFM literal — safe no-op hint */
            kx_emit_u32(e, KX_A64_NOP);
            return !e->overflow;
        }
        kx_emit_load_abs64(e, 16u, lit_addr);
        if (opc == 0u) {
            /* LDR Wt, [x16] */
            kx_emit_u32(e, 0xb9400200u | rt);
        } else if (opc == 1u) {
            /* LDR Xt, [x16] */
            kx_emit_u32(e, 0xf9400200u | rt);
        } else {
            /* LDRSW Xt, [x16] */
            kx_emit_u32(e, 0xb9800200u | rt);
        }
        return !e->overflow;
    }

    /* 7. LDR (literal) SIMD&FP S/D/Q: [29:24]=011100, [26]=1 */
    if ((insn & 0x3f000000u) == 0x1c000000u) {
        const unsigned opc = (insn >> 30u) & 3u;
        const unsigned rt = insn & 31u;
        const int64_t off = kx_sign_extend((insn >> 5u) & 0x7ffffu, 19u) << 2;
        const uint64_t lit_addr = (uint64_t)((int64_t)orig_pc + off);
        if (opc == 3u) {
            return 0;
        }
        kx_emit_load_abs64(e, 16u, lit_addr);
        if (opc == 0u) {
            kx_emit_u32(e, 0xbd400200u | rt); /* LDR St, [x16] */
        } else if (opc == 1u) {
            kx_emit_u32(e, 0xfd400200u | rt); /* LDR Dt, [x16] */
        } else {
            kx_emit_u32(e, 0x3dc00200u | rt); /* LDR Qt, [x16] */
        }
        return !e->overflow;
    }

    /* 8. Non-PC-relative instruction: copy verbatim. */
    kx_emit_u32(e, insn);
    return !e->overflow;
}

static inline int kx_is_bti_landing(uint32_t insn) {
    return insn == KX_A64_BTI_C || insn == KX_A64_BTI_JC;
}

static inline int kx_is_pac_or_bti_entry(uint32_t insn) {
    return insn == KX_A64_PACIASP || insn == KX_A64_BTI_C ||
           insn == KX_A64_BTI_J   || insn == KX_A64_BTI_JC;
}

#endif /* KAZEXOR_KX_A64_RELOC_H */
