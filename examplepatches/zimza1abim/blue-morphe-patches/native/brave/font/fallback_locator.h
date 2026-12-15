#ifndef BRAVE_FONT_FALLBACK_LOCATOR_H
#define BRAVE_FONT_FALLBACK_LOCATOR_H

#include <stddef.h>
#include <stdint.h>
#include <string.h>

/* Chromium 158 and earlier emit three consecutive ascending stage compares.
 * Chromium 159 (Brave Nightly 1.103) compares kSystemFonts, kFirstCandidate
 * and kOutOfLuck as separate pairs and still stores those three values into
 * the same word field. Both shapes derive the field from the instructions. */
static int validate_brave_fallback_consecutive(const uint32_t *code, size_t bytes,
                                               size_t *stage_offset, int *system_stage) {
    size_t words = bytes / 4;
    if (words < 80 || code[0] != 0xd503233f ||
        (code[1] & 0xffc003ffu) != 0xd10003ffu) return 0;
    unsigned iterator = 31, hints = 31;
    for (size_t i = 2; i < 24; ++i) {
        if ((code[i] & 0xffffffe0u) == 0xaa0003e0u &&
            (code[i] & 31) >= 19 && (code[i] & 31) <= 28)
            iterator = code[i] & 31;
        if ((code[i] & 0xffffffe0u) == 0xaa0103e0u &&
            (code[i] & 31) >= 19 && (code[i] & 31) <= 28)
            hints = code[i] & 31;
    }
    if (iterator == 31 || hints == 31 || iterator == hints) return 0;
    unsigned matches = 0;
    size_t result_offset = 0;
    int result_stage = 0;
    for (size_t load = 2; load < 48; ++load) {
        uint32_t ins = code[load];
        if ((ins & 0xffc00000u) != 0xb9400000u ||
            ((ins >> 5) & 31) != iterator) continue;
        unsigned reg = ins & 31;
        size_t offset = ((ins >> 10) & 4095) * 4;
        if (!offset || offset > 256) continue;
        for (size_t cmp = load + 1; cmp + 5 < load + 16; ++cmp) {
            unsigned values[3];
            size_t targets[3];
            int valid = 1;
            for (unsigned j = 0; j < 3; ++j) {
                size_t at = cmp + j * 2;
                uint32_t compare = code[at], branch = code[at + 1];
                if ((compare & 0xffc003ffu) != (0x7100001fu | (reg << 5)) ||
                    (branch & 0xff00001fu) != 0x54000000u) { valid = 0; break; }
                values[j] = (compare >> 10) & 4095;
                int32_t delta = (int32_t)(branch << 8) >> 13;
                ptrdiff_t target = (ptrdiff_t)at + 1 + delta;
                if (target < 0 || (size_t)target + 32 >= words ||
                    target > 2048) { valid = 0; break; }
                targets[j] = (size_t)target;
            }
            if (!valid || values[0] < 2 || values[0] > 16 ||
                values[1] != values[0] + 1 || values[2] != values[1] + 1 ||
                targets[0] == targets[1] || targets[1] == targets[2]) continue;
            int hint_read = 0, exhausted_store = 0;
            for (size_t i = targets[0]; i < targets[0] + 8; ++i)
                if ((code[i] & 0xffc00000u) == 0xb9400000u &&
                    ((code[i] >> 5) & 31) == hints &&
                    ((code[i] >> 10) & 4095) > 0 &&
                    ((code[i] >> 10) & 4095) <= 16) hint_read = 1;
            for (size_t i = targets[1]; i + 1 < targets[1] + 32; ++i) {
                uint32_t move = code[i], store = code[i + 1];
                if ((move & 0xffe00000u) == 0x52800000u &&
                    ((move >> 5) & 65535) == values[2] &&
                    (store & 0xffc00000u) == 0xb9000000u &&
                    (store & 31) == (move & 31) &&
                    ((store >> 5) & 31) == iterator &&
                    ((store >> 10) & 4095) * 4 == offset) exhausted_store = 1;
            }
            if (!hint_read || !exhausted_store) continue;
            result_offset = offset;
            result_stage = (int)values[0];
            ++matches;
        }
    }
    if (matches != 1) return 0;
    *stage_offset = result_offset;
    *system_stage = result_stage;
    return 1;
}

/* kSystemFonts, kFirstCandidateForNotdefGlyph, kOutOfLuck. The recognizer
 * accepts a function only when the loaded word is compared with all three
 * and each is stored back to that same field. */
static int validate_brave_fallback_split_stage(const uint32_t *code, size_t words,
                                               size_t *stage_offset, int *system_stage) {
    if (words < 80 || code[0] != 0xd503233f ||
        (code[1] & 0xffc003ffu) != 0xd10003ffu) return 0;
    unsigned iterator = 31, hints = 31;
    for (size_t i = 2; i < 24; ++i) {
        if ((code[i] & 0xffffffe0u) == 0xaa0003e0u &&
            (code[i] & 31) >= 19 && (code[i] & 31) <= 28)
            iterator = code[i] & 31;
        if ((code[i] & 0xffffffe0u) == 0xaa0103e0u &&
            (code[i] & 31) >= 19 && (code[i] & 31) <= 28)
            hints = code[i] & 31;
    }
    if (iterator == 31 || hints == 31 || iterator == hints) return 0;
    size_t load = 0;
    unsigned reg = 31;
    size_t offset = 0;
    int found = 0;
    for (size_t i = 2; i < 40; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffc00000u) != 0xb9400000u ||
            ((ins >> 5) & 31) != iterator) continue;
        size_t off = ((size_t)((ins >> 10) & 4095)) * 4;
        if (off < 4 || off > 128) continue;
        load = i;
        reg = ins & 31;
        offset = off;
        found = 1;
        break;
    }
    if (!found || load + 16 > words) return 0;
    int saw4 = 0, saw5 = 0, saw6 = 0;
    for (size_t i = load + 1; i < load + 16; ++i) {
        uint32_t ins = code[i];
        if ((ins & 0xffc003ffu) != (0x7100001fu | (reg << 5))) continue;
        unsigned imm = (ins >> 10) & 4095;
        if (imm == 4) saw4 = 1;
        else if (imm == 5) saw5 = 1;
        else if (imm == 6) saw6 = 1;
    }
    if (!saw4 || !saw5 || !saw6) return 0;
    int stored4 = 0, stored5 = 0, stored6 = 0;
    size_t end = words < 3000 ? words : 3000;
    for (size_t i = load; i + 1 < end; ++i) {
        if (i > 8 && code[i] == 0xd503233f &&
            (code[i + 1] & 0xffc003ffu) == 0xd10003ffu) break;
        uint32_t ins = code[i];
        if ((ins & 0xffe00000u) != 0x52800000u) continue;
        unsigned imm = (ins >> 5) & 65535;
        if (imm < 4 || imm > 6) continue;
        unsigned rd = ins & 31;
        for (unsigned k = 1; k < 4 && i + k < end; ++k) {
            uint32_t store = code[i + k];
            if ((store & 0xffc00000u) != 0xb9000000u || (store & 31) != rd) continue;
            if (((store >> 5) & 31) != iterator) continue;
            if (((size_t)((store >> 10) & 4095)) * 4 != offset) continue;
            if (imm == 4) stored4 = 1;
            else if (imm == 5) stored5 = 1;
            else stored6 = 1;
            break;
        }
    }
    if (!stored4 || !stored5 || !stored6) return 0;
    *stage_offset = offset;
    *system_stage = 4;
    return 1;
}

static int validate_brave_fallback(const uint32_t *code, size_t bytes,
                                   size_t *stage_offset, int *system_stage) {
    if (validate_brave_fallback_consecutive(code, bytes, stage_offset, system_stage))
        return 1;
    return validate_brave_fallback_split_stage(code, bytes / 4, stage_offset, system_stage);
}
#endif
