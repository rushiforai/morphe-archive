/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/system/MapsDynamiteCertificatesFix.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room GoogleCertificates & DynamiteModule Crash Guard (Issue #112)

package app.zaxor.patches.maps.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_PREFIX
import app.zaxor.patches.maps.shared.mapsFieldRef
import app.zaxor.patches.maps.shared.mapsIntLiteral
import app.zaxor.patches.maps.shared.mapsLocalRegisterCount
import app.zaxor.patches.maps.shared.mapsMethodRef
import app.zaxor.patches.maps.shared.mapsStringRef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import java.util.WeakHashMap

/**
 * Clean-room, zero-R8-hardcoding guard against `java.lang.IllegalStateException: Missing DynamiteApplicationContext.`
 * thrown by system GMS `GoogleCertificatesImpl.<init>()` inside `DynamiteModule.instantiate(String)` on
 * re-signed / Clone / MicroG-RE Google Maps builds (GitHub Issue #112).
 *
 * Defense-in-depth across two structurally resolved layers:
 * 1. Short-circuits every `GoogleCertificates` / `GoogleSignatureVerifier` caller that invokes
 *    `ensureInitialized()` (`"com.google.android.gms.googlecertificates"` +
 *    `"com.google.android.gms.common.GoogleCertificatesImpl"`) and returns the `GoogleCertificatesResponse`
 *    valid singleton (`new Response(true)`).
 * 2. Extends `DynamiteModule.instantiate(String): IBinder`'s existing `ClassNotFoundException` catch block
 *    with a `Ljava/lang/RuntimeException;` handler pointing to the identical `LoadingException` wrapper label
 *    so unchecked `IllegalStateException` from system GMS Dynamite modules degrades cleanly instead of crashing.
 */
internal object MapsDynamiteCertificatesFix {

    private const val DYNAMITE_GOOGLE_CERTS_MODULE = "com.google.android.gms.googlecertificates"
    private const val DYNAMITE_GOOGLE_CERTS_IMPL = "com.google.android.gms.common.GoogleCertificatesImpl"
    private const val DYNAMITE_INSTANTIATE_ERROR = "Failed to instantiate module class: "
    private const val RUNTIME_EXCEPTION_TYPE = "Ljava/lang/RuntimeException;"
    private const val CLASS_NOT_FOUND_TYPE = "Ljava/lang/ClassNotFoundException;"

    private val appliedRuns = WeakHashMap<Any, Boolean>()

    data class GuardResult(
        val certsShortCircuited: Int,
        val dynamiteCatchGuarded: Int,
    )

    internal fun isGoogleCertificatesEnsureInitStrings(strings: Set<String>): Boolean =
        DYNAMITE_GOOGLE_CERTS_MODULE in strings && DYNAMITE_GOOGLE_CERTS_IMPL in strings

    internal fun isDynamiteInstantiateSignature(
        parameterTypes: List<String>,
        returnType: String,
        strings: Set<String>,
        callsClassNewInstance: Boolean,
    ): Boolean =
        parameterTypes == listOf("Ljava/lang/String;") &&
            returnType == "Landroid/os/IBinder;" &&
            DYNAMITE_INSTANTIATE_ERROR in strings &&
            callsClassNewInstance

    internal fun shouldAddRuntimeCatch(caughtTypes: Set<String>): Boolean =
        CLASS_NOT_FOUND_TYPE in caughtTypes && RUNTIME_EXCEPTION_TYPE !in caughtTypes

    internal fun resolveValidSingletonFieldFromClinit(
        responseClassType: String,
        instructions: List<Instruction>,
    ): String? {
        var sawTrueConst = false
        var sawBooleanCtor = false
        for (insn in instructions) {
            if (insn.mapsIntLiteral() == 1) {
                sawTrueConst = true
            }
            if (insn.opcode == Opcode.INVOKE_DIRECT) {
                val ref = insn.mapsMethodRef()
                if (ref != null && ref.definingClass == responseClassType &&
                    ref.name == "<init>" && ref.parameterTypes.map(CharSequence::toString) == listOf("Z")
                ) {
                    sawBooleanCtor = true
                }
            }
            if (insn.opcode == Opcode.SPUT_OBJECT && sawTrueConst && sawBooleanCtor) {
                val fRef = insn.mapsFieldRef()
                if (fRef != null && fRef.definingClass == responseClassType && fRef.type == responseClassType) {
                    return fRef.name
                }
            }
        }
        return null
    }

    /**
     * Installs both GoogleCertificates short-circuiting and DynamiteModule RuntimeException catch-wrapping
     * once per Morphe patcher run.
     */
    fun ensureGoogleCertificatesDynamiteCrashGuarded(): GuardResult {
        synchronized(appliedRuns) {
            if (appliedRuns[packageMetadata] == true) return GuardResult(0, 0)
            appliedRuns[packageMetadata] = true
        }

        var certsClassType: String? = null
        var ensureInitName: String? = null
        var dynamiteClassType: String? = null
        var dynamiteInstantiateName: String? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                if (certsClassType == null && m.parameterTypes.isEmpty() && m.returnType == "V") {
                    val strings = insns.mapNotNull { it.mapsStringRef() }.toSet()
                    if (isGoogleCertificatesEnsureInitStrings(strings)) {
                        certsClassType = cls.type
                        ensureInitName = m.name
                    }
                }
                if (dynamiteClassType == null && m.returnType == "Landroid/os/IBinder;" &&
                    m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "Ljava/lang/String;"
                ) {
                    val strings = insns.mapNotNull { it.mapsStringRef() }.toSet()
                    val callsNewInstance = insns.any { insn ->
                        val ref = insn.mapsMethodRef()
                        ref != null && ref.definingClass == "Ljava/lang/Class;" &&
                            ref.name == "newInstance" && ref.parameterTypes.isEmpty()
                    }
                    if (isDynamiteInstantiateSignature(
                            m.parameterTypes.map(CharSequence::toString),
                            m.returnType,
                            strings,
                            callsNewInstance,
                        )
                    ) {
                        dynamiteClassType = cls.type
                        dynamiteInstantiateName = m.name
                    }
                }
            }
        }

        var certsShortCircuited = 0
        val resolvedCertsCls = certsClassType
        val resolvedInitName = ensureInitName
        if (resolvedCertsCls != null && resolvedInitName != null) {
            val certsDef = classDefByOrNull(resolvedCertsCls)
            val respType = certsDef?.methods?.firstNotNullOfOrNull { m ->
                val ret = m.returnType
                if (!ret.startsWith("L") || ret.startsWith("Ljava/") || ret.startsWith("Landroid/")) {
                    return@firstNotNullOfOrNull null
                }
                val callsInit = m.implementation?.instructions?.any { insn ->
                    val ref = insn.mapsMethodRef()
                    ref != null && ref.definingClass == resolvedCertsCls &&
                        ref.name == resolvedInitName && ref.parameterTypes.isEmpty() && ref.returnType == "V"
                } == true
                if (callsInit) ret else null
            }

            val validFieldName = respType?.let { rt ->
                val respDef = classDefByOrNull(rt)
                val clinit = respDef?.methods?.firstOrNull { it.name == "<clinit>" && it.implementation != null }
                clinit?.implementation?.instructions?.toList()?.let { insns ->
                    resolveValidSingletonFieldFromClinit(rt, insns)
                }
            }

            if (respType != null && validFieldName != null) {
                val targetCallers = mutableListOf<Triple<String, String, List<String>>>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    for (m in cls.methods) {
                        if (m.returnType != respType) continue
                        val insns = m.implementation?.instructions ?: continue
                        val callsInit = insns.any { insn ->
                            val ref = insn.mapsMethodRef()
                            ref != null && ref.definingClass == resolvedCertsCls &&
                                ref.name == resolvedInitName && ref.parameterTypes.isEmpty() && ref.returnType == "V"
                        }
                        if (callsInit && m.mapsLocalRegisterCount() >= 1) {
                            targetCallers += Triple(cls.type, m.name, m.parameterTypes.map(CharSequence::toString))
                        }
                    }
                }

                for ((callerCls, callerName, paramTypes) in targetCallers) {
                    val mutCls = mutableClassDefBy(callerCls)
                    val mutMethod = mutCls.methods.firstOrNull { m ->
                        m.name == callerName && m.returnType == respType &&
                            m.parameterTypes.map(CharSequence::toString) == paramTypes &&
                            m.implementation != null
                    } ?: continue
                    mutMethod.addInstructions(
                        0,
                        """
                            sget-object v0, $respType->$validFieldName:$respType
                            return-object v0
                        """.trimIndent(),
                    )
                    certsShortCircuited++
                }
            }
        }

        var dynamiteCatchGuarded = 0
        val resolvedDynCls = dynamiteClassType
        val resolvedDynMethod = dynamiteInstantiateName
        if (resolvedDynCls != null && resolvedDynMethod != null) {
            val mutCls = mutableClassDefBy(resolvedDynCls)
            val mutMethod = mutCls.methods.firstOrNull { m ->
                m.name == resolvedDynMethod && m.returnType == "Landroid/os/IBinder;" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            val impl = mutMethod?.implementation as? MutableMethodImplementation
            if (impl != null) {
                val tryBlocks = impl.tryBlocks.toList()
                val groupedBySpan = tryBlocks.groupBy { it.start to it.end }
                for ((span, blocks) in groupedBySpan) {
                    val caughtTypes = blocks.mapNotNull { it.exceptionHandler.exceptionType }.toSet()
                    if (!shouldAddRuntimeCatch(caughtTypes)) continue
                    val cnfBlock = blocks.firstOrNull {
                        it.exceptionHandler.exceptionType == CLASS_NOT_FOUND_TYPE
                    } ?: continue
                    impl.addCatch(RUNTIME_EXCEPTION_TYPE, span.first, span.second, cnfBlock.exceptionHandler.handler)
                    dynamiteCatchGuarded++
                    break
                }
            }
        }

        return GuardResult(certsShortCircuited, dynamiteCatchGuarded)
    }
}
