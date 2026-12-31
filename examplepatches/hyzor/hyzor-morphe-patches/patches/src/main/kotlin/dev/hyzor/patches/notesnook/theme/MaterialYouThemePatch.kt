/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from the Notesnook "Material You theme" patch in hxreborn/morphe-patches (GPLv3),
 * re-resolved for 3.4.18 and unchanged in 3.4.19.
 *
 * Deliberately different from upstream: the injected code runs *after* the nativeInstall
 * call (so MMKV is already initialised) and the scratch register is computed from the
 * method's own register space instead of being written as a literal, because smali only
 * accepts v/p registers and upstream's `t0` never assembles.
 */

package dev.hyzor.patches.notesnook.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.hyzor.patches.notesnook.misc.extension.notesnookExtensionPatch
import dev.hyzor.patches.notesnook.shared.Constants.MATERIAL_YOU_THEME
import dev.hyzor.patches.notesnook.shared.Constants.NOTESNOOK

/**
 * Notesnook's themes live in MMKV (`default` instance, `appSettings` key) as two
 * `lighTheme`/`darkTheme` objects with `id`s `default-light`/`default-dark`. Each theme's
 * `scopes` tree repeats the accent colour (`#008837` for the stock green) in many roles.
 *
 * The extension walks that tree for the two default themes, replaces the current accent
 * and the stock green with the system's `system_accent1` colour, and writes the settings
 * back through the same reflective MMKV API the app itself uses. Installed community themes
 * (different `id`s) and non-accent colours are left alone, so re-running on every launch is
 * idempotent and follows wallpaper changes.
 *
 * The hook sits in `RNMMKVModule.install()` because that is the first point where MMKV is
 * usable (its `migrate()` step ran `MMKV.initialize` just before) and the module's context
 * is available. Colours are therefore picked up from the second launch on; the extension
 * swallows everything that goes wrong (pre-Android 12, MMKV not ready, parse errors) and
 * logs a warning instead of crashing the module.
 */
@Suppress("unused")
val materialYouThemePatch = patch(
    name = "Material You theme",
    description = "Applies the system accent colours to the default light and dark themes. " +
        "Colours refresh when the app restarts, and start from the second launch. " +
        "Requires Android 12 or later.",
    default = false,
) {
    compatibleWith(NOTESNOOK)
    dependsOn(notesnookExtensionPatch)

    execute {
        val installs = MmkvInstallFingerprint.instructionMatches
        if (installs.size != 1) {
            throw PatchException(
                "Notesnook: expected exactly one RNMMKVModule.install()Z whose body calls " +
                    "nativeInstall(J, String) but found ${installs.size}. Re-derive the MMKV " +
                    "module anchor.",
            )
        }
        val nativeInstall = installs.single()
        val method = MmkvInstallFingerprint.method
        val implementation = method.implementation
            ?: throw PatchException("Notesnook: RNMMKVModule.install has no implementation.")

        if (method.accessFlags and AccessFlags.STATIC.value != 0) {
            throw PatchException("Notesnook: RNMMKVModule.install is unexpectedly static.")
        }
        // Parameter registers occupy the highest registers; `this` sits right below them.
        val receiver = implementation.registerCount - method.parameterTypes.size - 1
        if (receiver < 1) {
            throw PatchException(
                "Notesnook: RNMMKVModule.install has no local registers " +
                    "(registerCount ${implementation.registerCount}); no scratch register to use.",
            )
        }

        // Inject after nativeInstall, so MMKV is initialised when the extension reads the
        // settings. Every local register is dead at a void call's return point only if it
        // is not referenced later, so pick the lowest local register the remaining
        // instructions never touch. In 3.4.19 the remaining body is `const/4 v0, 1; return`
        // and the scratch register resolves to v1.
        val injectionIndex = nativeInstall.index + 1
        val referenced = method.instructions
            .drop(injectionIndex)
            .flatMapTo(mutableSetOf()) { referencedRegisters(it) }
        val scratch = (0 until receiver).firstOrNull { it !in referenced }
            ?: throw PatchException(
                "Notesnook: no scratch register free in RNMMKVModule.install after the " +
                    "nativeInstall call; re-check the method's register allocation.",
            )

        method.addInstructions(
            injectionIndex,
            "invoke-virtual { v$receiver }, " +
                "Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->" +
                "getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;\n" +
                "move-result-object v$scratch\n" +
                "invoke-static { v$scratch }, $MATERIAL_YOU_THEME->" +
                "recolorDefaultThemes(Landroid/content/Context;)V",
        )
    }
}

/**
 * Every register an instruction names, with wide pairs expanded: `move-result-wide v2`
 * also occupies v3, `cmp-long v2, v2, v4` reads the pairs v2-v3 and v4-v5. Invokes list
 * both halves of a wide argument separately, so they need no expansion. The heuristic
 * (`wide`/`long`/`double` in the opcode name) over-expands a few instructions' operands,
 * which only ever rejects a usable register — never accepts an unsafe one.
 */
private fun referencedRegisters(instruction: Instruction): Set<Int> {
    val registers = mutableSetOf<Int>()
    when (instruction) {
        is RegisterRangeInstruction ->
            registers.addAll(instruction.startRegister until instruction.startRegister + instruction.registerCount)
        is FiveRegisterInstruction ->
            registers.addAll(instruction.registerC until instruction.registerC + instruction.registerCount)
        is ThreeRegisterInstruction -> {
            registers.add(instruction.registerA)
            registers.add(instruction.registerB)
            registers.add(instruction.registerC)
        }
        is TwoRegisterInstruction -> {
            registers.add(instruction.registerA)
            registers.add(instruction.registerB)
        }
        is OneRegisterInstruction -> registers.add(instruction.registerA)
    }
    val opcodeName = instruction.opcode.name
    if ("wide" in opcodeName || "-long" in opcodeName || "-double" in opcodeName) {
        registers.addAll(registers.map { it + 1 })
    }
    return registers
}
