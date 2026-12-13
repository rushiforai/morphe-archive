/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/StructuralFlagHookEngine.kt
// Kotlin / Morphe Patcher / Zero-hardcoded-obfuscation, ART-VerifyError-safe in-memory flag hooker

package app.zaxor.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Shared, ART-VerifyError-safe structural bytecode hooker for in-memory feature flag engines:
 * - Meta MobileConfig (`(J)Z`, `(JZ)Z`, `(J)Ljava/lang/String;`, `(Ljava/lang/String;Z)Z`)
 * - Google Phenotype / GServices (`(ContentResolver, String, boolean)Z`, `(String, boolean)Z`, `(String, String)String`)
 * - Spotify RemoteConfiguration / Properties (`(String, boolean)Z`, `()Z` instance property getters)
 * - Netflix FastProperty / AB Config (Widevine-L1-safe, strictly excluding DRM/Widevine/MSL/Crypto classes)
 *
 * All hooks verify:
 * 1. Zero hardcoded obfuscated identifiers.
 * 2. Parameter registers are strictly intact via [MutableMethod.isParamIntact] (preventing ART VerifyError).
 * 3. All referenced registers are `< 16` for 4-bit `invoke-static` safety (zero D8/dexlib2 range overflow).
 */
internal object StructuralFlagHookEngine {

    private val EXCLUDED_PREFIXES = listOf(
        "Lapp/zaxor/",
        "Landroid/",
        "Landroidx/",
        "Ljava/",
        "Ljavax/",
        "Lkotlin/",
        "Lkotlinx/",
        "Ldalvik/",
    )

    private val NETFLIX_DRM_DENYLIST = listOf(
        "widevine", "drm", "crypto", "msl", "cadmium", "esn", "license", "mediadrm", "security",
    )

    fun isFrameworkOrExtensionClass(descriptor: String): Boolean =
        EXCLUDED_PREFIXES.any { descriptor.startsWith(it) }

    fun isNetflixDrmSensitiveClass(descriptor: String): Boolean {
        val lower = descriptor.lowercase()
        return NETFLIX_DRM_DENYLIST.any { lower.contains(it) }
    }

    private fun computeParamRegs(method: MutableMethod): Int {
        var regs = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        for (t in method.parameterTypes) {
            regs += if (t == "J" || t == "D") 2 else 1
        }
        return regs
    }

    /**
     * Hooks all `RETURN` sites of a `boolean`-returning method whose parameter at [keyParamSlot]
     * is `Ljava/lang/String;`.
     */
    fun hookNamedBooleanReturn(
        method: MutableMethod,
        keyParamSlot: Int,
        labClass: String,
        labMethod: String = "onNamedBooleanFlag",
    ): Boolean {
        if (method.returnType != "Z") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(keyParamSlot)) return false

        val paramRegs = computeParamRegs(method)
        val keyAbsReg = impl.registerCount - paramRegs + keyParamSlot
        if (keyAbsReg < 0 || keyAbsReg >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second >= 16 }) return false

        for ((idx, retReg) in returnSites.asReversed()) {
            method.addInstructions(
                idx,
                """
                    invoke-static { p$keyParamSlot, v$retReg }, $labClass->$labMethod(Ljava/lang/String;Z)Z
                    move-result v$retReg
                """.trimIndent(),
            )
        }
        return true
    }

    /**
     * Hooks all `RETURN_OBJECT` sites of a `String`-returning method whose parameter at
     * [keyParamSlot] is `Ljava/lang/String;`.
     */
    fun hookNamedStringReturn(
        method: MutableMethod,
        keyParamSlot: Int,
        labClass: String,
        labMethod: String = "onNamedStringFlag",
    ): Boolean {
        if (method.returnType != "Ljava/lang/String;") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(keyParamSlot)) return false

        val paramRegs = computeParamRegs(method)
        val keyAbsReg = impl.registerCount - paramRegs + keyParamSlot
        if (keyAbsReg < 0 || keyAbsReg >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second >= 16 }) return false

        for ((idx, retReg) in returnSites.asReversed()) {
            method.addInstructions(
                idx,
                """
                    invoke-static { p$keyParamSlot, v$retReg }, $labClass->$labMethod(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }
        return true
    }

    /**
     * Hooks all `RETURN` sites of a `boolean`-returning Meta MobileConfig method whose 64-bit
     * `long` parameter ID starts at [longParamSlot] (occupying `p<slot>` and `p<slot+1>`).
     */
    fun hookLongIdBooleanReturn(
        method: MutableMethod,
        longParamSlot: Int,
        labClass: String,
        labMethod: String = "onLongIdBooleanFlag",
    ): Boolean {
        if (method.returnType != "Z") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(longParamSlot) || !method.isParamIntact(longParamSlot + 1)) return false

        val paramRegs = computeParamRegs(method)
        val lowAbsReg = impl.registerCount - paramRegs + longParamSlot
        if (lowAbsReg < 0 || lowAbsReg + 1 >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second >= 16 }) return false

        val hiSlot = longParamSlot + 1
        for ((idx, retReg) in returnSites.asReversed()) {
            method.addInstructions(
                idx,
                """
                    invoke-static { p$longParamSlot, p$hiSlot, v$retReg }, $labClass->$labMethod(JZ)Z
                    move-result v$retReg
                """.trimIndent(),
            )
        }
        return true
    }

    /**
     * Hooks all `RETURN_OBJECT` sites of a `String`-returning Meta MobileConfig method whose
     * 64-bit `long` parameter ID starts at [longParamSlot].
     */
    fun hookLongIdStringReturn(
        method: MutableMethod,
        longParamSlot: Int,
        labClass: String,
        labMethod: String = "onLongIdStringFlag",
    ): Boolean {
        if (method.returnType != "Ljava/lang/String;") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(longParamSlot) || !method.isParamIntact(longParamSlot + 1)) return false

        val paramRegs = computeParamRegs(method)
        val lowAbsReg = impl.registerCount - paramRegs + longParamSlot
        if (lowAbsReg < 0 || lowAbsReg + 1 >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second >= 16 }) return false

        val hiSlot = longParamSlot + 1
        for ((idx, retReg) in returnSites.asReversed()) {
            method.addInstructions(
                idx,
                """
                    invoke-static { p$longParamSlot, p$hiSlot, v$retReg }, $labClass->$labMethod(JLjava/lang/String;)Ljava/lang/String;
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }
        return true
    }

    /**
     * Zero-extra-register hook for instance `()Z` property getters (e.g., Spotify Properties or
     * Netflix FastProperty): passes `(this, originalReturn)` to `onObjectBooleanFlag(Object, boolean)`.
     */
    fun hookInstanceBooleanProperty(
        method: MutableMethod,
        labClass: String,
        labMethod: String = "onObjectBooleanFlag",
    ): Boolean {
        if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
        if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(0)) return false

        val p0AbsReg = impl.registerCount - 1
        if (p0AbsReg < 0 || p0AbsReg >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second >= 16 }) return false

        for ((idx, retReg) in returnSites.asReversed()) {
            method.addInstructions(
                idx,
                """
                    invoke-static { p0, v$retReg }, $labClass->$labMethod(Ljava/lang/Object;Z)Z
                    move-result v$retReg
                """.trimIndent(),
            )
        }
        return true
    }
}
