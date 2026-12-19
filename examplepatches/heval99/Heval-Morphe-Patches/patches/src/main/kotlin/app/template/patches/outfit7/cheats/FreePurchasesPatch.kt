package app.template.patches.outfit7.cheats

import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MY_TALKING_TOM

/**
 * The two adjacent non-generic CurrencyAccount methods in `libil2cpp.so` (arm64) that every coin,
 * diamond and ticket purchase goes through (only the generic currency code calls them; Debit has
 * two direct callers, the spend function and the signed adjust, which calls Debit(-amount) for a
 * negative amount, so a negative adjustment such as a backend correction is skipped too):
 *  - Debit (`balance -= x1; cumDebit += x1`): the first instruction becomes `ret`, so a purchase
 *    subtracts nothing.
 *  - CanDebit (`x1 == 0 ? true : balance >= x1`), which directly follows it: the leading
 *    `cbz x1, +0x14` becomes `b +0x14`, the existing `mov w0, #1; ret` tail, so the answer is
 *    always "can pay".
 * Both sites search the same 14-instruction window (both whole bodies, every bit compared), which
 * must occur exactly once. 26.6.2.9859: Debit at file offset 0x22cecc8 (RVA 0x22d2cc8), CanDebit at
 * 0x22cece4 (RVA 0x22d2ce4), names confirmed from the IL2CPP metadata. Only the local balance object
 * is touched; in-app purchase receipts, Play billing and reward videos are not. Verified by
 * disassembly only, runtime NOT_RUN.
 */
private val CURRENCY_ACCOUNT_DEBIT_WINDOW = listOf(
    // Debit
    insn("080840f9"), // ldr x8, [x0, #0x10]
    insn("091040f9"), // ldr x9, [x0, #0x20]
    insn("080101cb"), // sub x8, x8, x1
    insn("2901018b"), // add x9, x9, x1
    insn("080800f9"), // str x8, [x0, #0x10]
    insn("091000f9"), // str x9, [x0, #0x20]
    insn("c0035fd6"), // ret
    // CanDebit
    insn("a10000b4"), // cbz x1, +0x14
    insn("080840f9"), // ldr x8, [x0, #0x10]
    insn("1f0101eb"), // cmp x8, x1
    insn("e0b79f1a"), // cset w0, ge
    insn("c0035fd6"), // ret
    insn("20008052"), // mov w0, #1
    insn("c0035fd6"), // ret
)

internal val FREE_PURCHASE_SITES = listOf(
    arm64Site(
        label = "CurrencyAccount.Debit",
        insns = CURRENCY_ACCOUNT_DEBIT_WINDOW,
        patchInsn = 0,
        replacementHex = "c0035fd6", // ret
    ),
    arm64Site(
        label = "CurrencyAccount.CanDebit",
        insns = CURRENCY_ACCOUNT_DEBIT_WINDOW,
        patchInsn = 7,
        replacementHex = "05000014", // b +0x14
    ),
)

@Suppress("unused")
val freePurchasesPatch = rawResourcePatch(
    name = "Free purchases",
    description = "Makes everything you buy with coins, diamonds and tickets free.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MY_TALKING_TOM)

    execute {
        patchLibil2cpp(get(LIBIL2CPP_ARM64), FREE_PURCHASE_SITES)
    }
}
