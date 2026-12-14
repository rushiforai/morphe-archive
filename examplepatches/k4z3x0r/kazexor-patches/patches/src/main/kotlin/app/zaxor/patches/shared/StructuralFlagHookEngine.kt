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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Shared, ART-VerifyError-safe structural bytecode hooker for in-memory feature flag engines:
 * - Meta MobileConfig (`(J)Z`, `(JZ)Z`, `(J)J`, `(JJ)J`, `(J)String`, `(J,String)String`, `(String,Z/I/J/String)`)
 * - Google Phenotype / GServices / Mendel (`(ContentResolver, String, Z/I/J/String)`, `(String, Z/I/J/String)`)
 * - Spotify RemoteConfiguration / Properties / ProductState (`(String, Z/I/J/String)`, `()Z`, `()I` getters)
 * - Netflix FastProperty / AB Config (Widevine-L1-safe, strictly excluding DRM/Widevine/MSL/Crypto classes)
 *
 * All hooks verify:
 * 1. Zero hardcoded obfuscated identifiers (matches through R8/Redex via interfaces, superclasses, and DEX string anchors).
 * 2. Parameter registers are strictly intact via [MutableMethod.isParamIntact] (preventing ART VerifyError).
 * 3. All referenced registers (including wide pairs) are `< 16` for 4-bit `invoke-static` safety.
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

    /**
     * Returns true when [cls] implements any interface or extends a superclass whose descriptor
     * contains any lowercase token in [tokens]. Penetrates R8/Redex obfuscation (e.g., `LX/xxx;`
     * implementing `Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;`).
     */
    fun matchesInterfaceOrSuper(cls: ClassDef, tokens: List<String>): Boolean {
        val sup = cls.superclass?.lowercase()
        if (sup != null && tokens.any { sup.contains(it) }) return true
        for (iface in cls.interfaces) {
            val low = iface.lowercase()
            if (tokens.any { low.contains(it) }) return true
        }
        return false
    }

    /**
     * Returns true when any method in [cls] references any string literal containing one of
     * [needles] (case-sensitive for exact URI/authority anchors, e.g. GServices/Phenotype URIs).
     */
    fun hasAnyStringConstant(cls: ClassDef, needles: List<String>): Boolean {
        for (m in cls.methods) {
            val insns = m.implementation?.instructions ?: continue
            for (ins in insns) {
                if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                val str = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                if (needles.any { str.contains(it) }) return true
            }
        }
        return false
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
     * Hooks all `RETURN` sites of an `int`-returning method whose parameter at [keyParamSlot]
     * is `Ljava/lang/String;`.
     */
    fun hookNamedIntReturn(
        method: MutableMethod,
        keyParamSlot: Int,
        labClass: String,
        labMethod: String = "onNamedIntFlag",
    ): Boolean {
        if (method.returnType != "I") return false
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
                    invoke-static { p$keyParamSlot, v$retReg }, $labClass->$labMethod(Ljava/lang/String;I)I
                    move-result v$retReg
                """.trimIndent(),
            )
        }
        return true
    }

    /**
     * Hooks all `RETURN_WIDE` sites of a `long`-returning method whose parameter at [keyParamSlot]
     * is `Ljava/lang/String;`.
     */
    fun hookNamedLongReturn(
        method: MutableMethod,
        keyParamSlot: Int,
        labClass: String,
        labMethod: String = "onNamedLongFlag",
    ): Boolean {
        if (method.returnType != "J") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(keyParamSlot)) return false

        val paramRegs = computeParamRegs(method)
        val keyAbsReg = impl.registerCount - paramRegs + keyParamSlot
        if (keyAbsReg < 0 || keyAbsReg >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_WIDE }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second + 1 >= 16 }) return false

        for ((idx, retReg) in returnSites.asReversed()) {
            val retHi = retReg + 1
            method.addInstructions(
                idx,
                """
                    invoke-static { p$keyParamSlot, v$retReg, v$retHi }, $labClass->$labMethod(Ljava/lang/String;J)J
                    move-result-wide v$retReg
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
     * Hooks all `RETURN_WIDE` sites of a `long`-returning Meta MobileConfig method whose 64-bit
     * `long` parameter ID starts at [longParamSlot].
     */
    fun hookLongIdLongReturn(
        method: MutableMethod,
        longParamSlot: Int,
        labClass: String,
        labMethod: String = "onLongIdLongFlag",
    ): Boolean {
        if (method.returnType != "J") return false
        val impl = method.implementation ?: return false
        if (!method.isParamIntact(longParamSlot) || !method.isParamIntact(longParamSlot + 1)) return false

        val paramRegs = computeParamRegs(method)
        val lowAbsReg = impl.registerCount - paramRegs + longParamSlot
        if (lowAbsReg < 0 || lowAbsReg + 1 >= 16) return false

        val returnSites = impl.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_WIDE }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returnSites.isEmpty() || returnSites.any { it.second + 1 >= 16 }) return false

        val hiSlot = longParamSlot + 1
        for ((idx, retReg) in returnSites.asReversed()) {
            val retHi = retReg + 1
            method.addInstructions(
                idx,
                """
                    invoke-static { p$longParamSlot, p$hiSlot, v$retReg, v$retHi }, $labClass->$labMethod(JJ)J
                    move-result-wide v$retReg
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

    /**
     * Zero-extra-register hook for instance `()I` property getters (e.g., Spotify Properties or
     * Netflix FastProperty integer limits/tiers): passes `(this, originalReturn)` to `onObjectIntFlag(Object, int)`.
     */
    fun hookInstanceIntProperty(
        method: MutableMethod,
        labClass: String,
        labMethod: String = "onObjectIntFlag",
    ): Boolean {
        if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
        if (method.returnType != "I" || method.parameterTypes.isNotEmpty()) return false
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
                    invoke-static { p0, v$retReg }, $labClass->$labMethod(Ljava/lang/Object;I)I
                    move-result v$retReg
                """.trimIndent(),
            )
        }
        return true
    }
}
