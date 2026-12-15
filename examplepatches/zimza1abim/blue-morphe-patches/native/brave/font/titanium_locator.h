#ifndef BRAVE_FONT_TITANIUM_LOCATOR_H
#define BRAVE_FONT_TITANIUM_LOCATOR_H

#include <stddef.h>
#include <stdint.h>
#include <string.h>

/* Chromium 159's Titanium build of FontFallbackIterator::Next no longer
 * matches the fixed 2.3.3 prologue. The stack canary load is no longer the
 * instruction after `mov xN, x0`: that slot is `str xTLS, [sp, #imm]`, and
 * `movz wN, #kSystemFonts` follows an adrp. The `movz #kOutOfLuck; str` is
 * also past the 128-word window of validate_fallback_state_machine. The
 * stage test is `cmp #6; b.eq; cbz; cmp #5; b.eq; cmp #4; b.eq`, not three
 * consecutive ascending cmp/b pairs, so fallback_locator.h misses it too.
 *
 * Accept a function whose prologue saves the iterator (x0) and hint list
 * (x1), hoists kSystemFonts, and both stores and compares 4, 5 and 6 against
 * one word field of the iterator. That field is fallback_stage_. The same
 * shape still describes Titanium 158, whose kSystemFonts immediate is 4. */
static int validate_titanium_stage_dispatch(const uint32_t *code, size_t bytes,
                                            size_t *stage_offset, int *system_stage) {
    size_t words = bytes / 4;
    if (words < 80 || code[0] != 0xd503233f ||
        (code[1] & 0xffc003ffu) != 0xd10003ffu)
        return 0;

    unsigned iterator = 31, hints = 31, tls = 31;
    int saw_fp = 0, saw_canary = 0, hoisted_system = 0;
    size_t prologue = words < 24 ? words : 24;
    for (size_t i = 2; i < prologue; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffc003ffu) == 0x910003fd) saw_fp = 1;
        if ((ins & 0xffffffe0u) == 0xd53bd040) tls = ins & 31;
        if ((ins & 0xffffffe0u) == 0xaa0103e0) {
            unsigned rd = ins & 31;
            if (rd >= 19 && rd <= 28) hints = rd;
        }
        if ((ins & 0xffffffe0u) == 0xaa0003e0) {
            unsigned rd = ins & 31;
            if (rd >= 19 && rd <= 28) iterator = rd;
        }
        if ((ins & 0xffe00000u) == 0x52800000u && ((ins >> 5) & 0xffff) == 4)
            hoisted_system = 4;
    }
    if (!saw_fp || tls == 31 || iterator == 31 || hints == 31 || iterator == hints)
        return 0;
    /* ldr xN, [xTLS, #40]: bionic's stack canary. */
    for (size_t i = 2; i < prologue; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffc00000u) == 0xf9400000u &&
            ((ins >> 5) & 31) == tls &&
            ((ins >> 10) & 4095) == 5) {
            saw_canary = 1;
            break;
        }
    }
    if (!saw_canary || hoisted_system == 0) return 0;

    size_t limit = words < 1024 ? words : 1024;
    for (size_t i = 8; i + 1 < limit; ++i) {
        if (code[i] == 0xd503233f &&
            (code[i + 1] & 0xffc003ffu) == 0xd10003ffu) {
            limit = i;
            break;
        }
    }
    if (limit < 40) return 0;

    /* Bit (1 << imm) for each of 4, 5, 6 stored to that byte offset.
     * Titanium 158 schedules `add` between `movz #5` and the store, so the
     * store may be up to three instructions after the movz. */
    unsigned stored_mask[33];
    memset(stored_mask, 0, sizeof(stored_mask));
    for (size_t i = 2; i + 1 < limit; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffe00000u) != 0x52800000u) continue;
        unsigned imm = (ins >> 5) & 0xffff;
        if (imm < 4 || imm > 6) continue;
        unsigned rd = ins & 31;
        for (unsigned gap = 1; gap <= 3 && i + gap < limit; ++gap) {
            uint32_t store = code[i + gap];
            if ((store & 0xffc00000u) != 0xb9000000u || (store & 31) != rd) continue;
            if (((store >> 5) & 31) != iterator) continue;
            size_t off = (size_t)((store >> 10) & 4095) * 4;
            if (off < 16 || off > 128 || (off & 3)) break;
            stored_mask[off / 4] |= 1u << imm;
            break;
        }
    }
    int found_off = -1;
    for (unsigned slot = 4; slot <= 32; ++slot) {
        if ((stored_mask[slot] & 0x70) != 0x70) continue;
        if (found_off >= 0) return 0;
        found_off = (int)(slot * 4);
    }
    if (found_off < 0) return 0;

    int compared = 0;
    for (size_t i = 2; i < limit; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffc00000u) != 0xb9400000u) continue;
        if (((ins >> 5) & 31) != iterator) continue;
        if ((int)(((ins >> 10) & 4095) * 4) != found_off) continue;
        unsigned reg = ins & 31;
        size_t begin = i > 48 ? i - 48 : 2;
        size_t end = i + 48 < limit ? i + 48 : limit;
        int saw = 0;
        for (size_t j = begin; j + 1 < end; ++j) {
            uint32_t compare = code[j];
            if ((compare & 0xffc003ffu) != (0x7100001fu | (reg << 5))) continue;
            unsigned imm = (compare >> 10) & 4095;
            if (imm < 4 || imm > 6) continue;
            /* 158 places cmp #5/#6 before the loop-head load, and one of the
             * cmp #4 results is consumed by csel rather than b.cond. */
            int branched = (code[j + 1] & 0xff000010u) == 0x54000000u;
            if (!branched && j + 2 < end &&
                (code[j + 2] & 0xff000010u) == 0x54000000u)
                branched = 1;
            if (!branched) continue;
            saw |= 1 << imm;
        }
        compared |= saw;
    }
    if (compared != 0x70) return 0;

    int hint_read = 0;
    for (size_t i = 2; i < limit; ++i) {
        uint32_t ins = code[i];
        /* ldr wN, [hints, #12]: WTF::Vector::size(), the hint-list length. */
        if ((ins & 0xffc00000u) == 0xb9400000u &&
            ((ins >> 5) & 31) == hints &&
            ((ins >> 10) & 4095) == 3) {
            hint_read = 1;
            break;
        }
    }
    if (!hint_read) return 0;
    *stage_offset = (size_t)found_off;
    *system_stage = hoisted_system;
    return 1;
}
#endif
