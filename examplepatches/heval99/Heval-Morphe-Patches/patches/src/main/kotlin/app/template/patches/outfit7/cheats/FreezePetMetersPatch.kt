package app.template.patches.outfit7.cheats

import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MY_TALKING_TOM

/**
 * MainGameLogic.RecalculateMeters in `libil2cpp.so` (arm64), the bool method that applies the
 * elapsed time to the pet's meters (26.6.2.9859: file offset 0x24ab09c, RVA 0x24af09c, name
 * confirmed from the IL2CPP metadata). Its early exits already return false (`mov w0, wzr`), so
 * the first two instructions (`str d8, [sp, #-0x30]!; str x30, [sp, #8]`, before any stack use)
 * become `mov w0, wzr; ret`: the meters are frozen. Its four tail callees are only called from it,
 * and they also do the time-based recovery and the automatic waking, so the freeze covers those
 * too: no recovery over time while asleep or on the toilet, Tom does not wake by himself, away
 * time is ignored and the must-eat/must-sleep events never fire (what the player sees is
 * INFERRED; the meter names food/fun/sleep/toilet are inferred from the four meter fields
 * 0xac/0xb0/0xb4/0xb8, the structure is verified). SetLastTimeCalculation is never advanced, so a
 * later unpatched build applies the whole frozen gap at once.
 *
 * The 16-byte prologue is shared by 134 functions and one sibling shares the first 14
 * instructions, so the window runs from the prologue through the two class-init calls, the
 * static-field load and the elapsed-time call up to `fmov d8, d0` (33 instructions). Page-relative
 * `adrp`, load/store offsets and branch distances are masked (they move with every build);
 * registers and opcodes are compared, and the window must match exactly once. Verified by
 * disassembly only, runtime NOT_RUN.
 */
internal val PET_METERS_SITE = arm64Site(
    label = "MainGameLogic.RecalculateMeters",
    insns = listOf(
        insn("e80f1dfc"), // str d8, [sp, #-0x30]!
        insn("fe0700f9"), // str x30, [sp, #8]
        insn("f65701a9"), // stp x22, x21, [sp, #0x10]
        insn("f44f02a9"), // stp x20, x19, [sp, #0x20]
        insn("f65b00b0", MASK_ADRP), // adrp x22, <class statics page>
        insn("554d00d0", MASK_ADRP), // adrp x21, <metadata page>
        insn("f303012a"), // mov w19, w1
        insn("c8165c39", MASK_LDST_UIMM), // ldrb w8, [x22, #<init flag>]
        insn("b51a43f9", MASK_LDST_UIMM), // ldr x21, [x21, #<metadata slot>]
        insn("f40300aa"), // mov x20, x0
        insn("28010037", MASK_TBNZ), // tbnz w8, #0, <already initialised>
        insn("404d00d0", MASK_ADRP), // adrp x0, <metadata page>
        insn("001843f9", MASK_LDST_UIMM), // ldr x0, [x0, #<metadata slot>]
        insn("4aa8b997", MASK_BL), // bl <class-init helper>
        insn("404d00b0", MASK_ADRP), // adrp x0, <metadata page> (`mov w8, #1` in the sibling)
        insn("001c40f9", MASK_LDST_UIMM), // ldr x0, [x0, #<metadata slot>]
        insn("47a8b997", MASK_BL), // bl <class-init helper>
        insn("28008052"), // mov w8, #1
        insn("c8161c39", MASK_LDST_UIMM), // strb w8, [x22, #<init flag>]
        insn("a00240f9"), // ldr x0, [x21]
        insn("564d00b0", MASK_ADRP), // adrp x22, <metadata page>
        insn("08e440b9", MASK_LDST_UIMM), // ldr w8, [x0, #<cctor finished>]
        insn("d61e40f9", MASK_LDST_UIMM), // ldr x22, [x22, #<metadata slot>]
        insn("48000035"), // cbnz w8, +8
        insn("91a8b997", MASK_BL), // bl <run class constructor>
        insn("e0031faa"), // mov x0, xzr
        insn("660f1b94", MASK_BL), // bl <static getter>
        insn("f50300aa"), // mov x21, x0
        insn("e00314aa"), // mov x0, x20
        insn("e10315aa"), // mov x1, x21
        insn("cc020094", MASK_BL), // bl <elapsed time, returns a double>
        insn("c00240f9"), // ldr x0, [x22]
        insn("0840601e"), // fmov d8, d0
    ),
    patchInsn = 0,
    replacementHex = "e0031f2ac0035fd6", // mov w0, wzr; ret
)

@Suppress("unused")
val freezePetMetersPatch = rawResourcePatch(
    name = "Freeze pet meters",
    description = "Keeps the pet's food, fun, sleep and toilet meters where they are.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MY_TALKING_TOM)

    execute {
        patchLibil2cpp(get(LIBIL2CPP_ARM64), listOf(PET_METERS_SITE))
    }
}
