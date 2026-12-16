/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private const val PACKAGE_INFO_TYPE = "Landroid/content/pm/PackageInfo;"

/**
 * Synchronized session state passed between the manifest resource patch
 * (`execute` / `finalize`) and the bytecode patch (`execute`).
 *
 * Morphe runs each patch job in its own JVM process while coroutine resumption
 * can hop dispatcher threads between `execute` and `finalize`, so state is
 * synchronized under [lock] with `@Volatile` backing fields rather than
 * `ThreadLocal`.
 */
internal class PlayStoreUpdatesSession {
    private val lock = Any()

    @Volatile
    private var _originalVersionCode: Int = 0

    @Volatile
    private var _bytecodeSucceeded: Boolean = false

    var originalVersionCode: Int
        get() = synchronized(lock) { _originalVersionCode }
        set(value) = synchronized(lock) { _originalVersionCode = value }

    var bytecodeSucceeded: Boolean
        get() = synchronized(lock) { _bytecodeSucceeded }
        set(value) = synchronized(lock) { _bytecodeSucceeded = value }

    fun reset() = synchronized(lock) {
        _originalVersionCode = 0
        _bytecodeSucceeded = false
    }
}

internal fun buildSpoofVersionCodeSmali(packageName: String, versionCodeHex: String): String =
    """
        if-nez p0, :not_null
        const/4 v0, 0x0
        return v0

        :not_null
        iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
        const-string v1, "$packageName"
        invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :real_code
        const v0, $versionCodeHex
        return v0

        :real_code
        iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
        return v0
    """.trimIndent()

internal fun buildSpoofVersionCodeLongSmali(packageName: String, versionCodeHex: String): String =
    """
        if-nez p0, :not_null
        const-wide/16 v0, 0x0
        return-wide v0

        :not_null
        iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
        const-string v1, "$packageName"
        invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :real_code
        const v0, $versionCodeHex
        int-to-long v0, v0
        return-wide v0

        :real_code
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1c
        if-lt v0, v1, :legacy_code
        invoke-virtual {p0}, Landroid/content/pm/PackageInfo;->getLongVersionCode()J
        move-result-wide v0
        return-wide v0

        :legacy_code
        iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
        int-to-long v0, v0
        return-wide v0
    """.trimIndent()

internal fun injectVersionSpoofHelperIfAbsent(
    mainActivityClass: MutableClass,
    name: String,
    returnType: String,
    smali: String,
) {
    val exists = mainActivityClass.methods.any { m ->
        m.name == name &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == PACKAGE_INFO_TYPE &&
            m.returnType == returnType
    }
    if (exists) return

    val helperMethod = ImmutableMethod(
        mainActivityClass.type,
        name,
        listOf(ImmutableMethodParameter(PACKAGE_INFO_TYPE, null, null)),
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()

    helperMethod.addInstructions(0, smali)
    mainActivityClass.methods.add(helperMethod)
}

internal fun applyMaxVersionCode(root: Element, guardPackageName: String? = null) {
    // Cloned packages have no Play Store listing and must keep their own version code.
    if (guardPackageName == null || root.getAttribute("package") == guardPackageName) {
        root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
    }
}

internal fun disablePlayStoreUpdatesResourcePatch(
    session: PlayStoreUpdatesSession,
    guardPackageName: String? = null,
): ResourcePatch =
    resourcePatch {
        execute {
            session.reset()

            document("AndroidManifest.xml").use { manifest ->
                val root = manifest.documentElement
                    ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
                val raw = root.getAttribute("android:versionCode")
                val parsed = raw.toIntOrNull()
                    ?: throw PatchException("Invalid android:versionCode '$raw' in AndroidManifest.xml.")
                if (parsed <= 0) {
                    throw PatchException("Expected positive android:versionCode in AndroidManifest.xml, found $parsed.")
                }
                session.originalVersionCode = parsed
            }
        }

        finalize {
            try {
                if (!session.bytecodeSucceeded) return@finalize

                document("AndroidManifest.xml").use { manifest ->
                    val root = manifest.documentElement
                        ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
                    applyMaxVersionCode(root, guardPackageName)
                }
            } finally {
                session.reset()
            }
        }
    }

internal fun BytecodePatchContext.applyDisablePlayStoreUpdatesBytecode(
    session: PlayStoreUpdatesSession,
    packageName: String,
    mainActivityType: String,
    helperMethodPrefix: String,
) {
    val capturedVersionCode = session.originalVersionCode
    if (capturedVersionCode <= 0) {
        throw PatchException("Original android:versionCode was not captured.")
    }

    val spoofVersionCodeMethod = "${helperMethodPrefix}SpoofVersionCode"
    val spoofVersionCodeLongMethod = "${helperMethodPrefix}SpoofVersionCodeLong"
    fun isSpoofHelper(classType: String, methodName: String): Boolean =
        classType == mainActivityType &&
            (methodName == spoofVersionCodeMethod || methodName == spoofVersionCodeLongMethod)

    val versionCodeHex = "0x%x".format(capturedVersionCode)
    val mainActivityClass = mutableClassDefBy(mainActivityType)
    injectVersionSpoofHelperIfAbsent(
        mainActivityClass = mainActivityClass,
        name = spoofVersionCodeMethod,
        returnType = "I",
        smali = buildSpoofVersionCodeSmali(packageName, versionCodeHex),
    )
    injectVersionSpoofHelperIfAbsent(
        mainActivityClass = mainActivityClass,
        name = spoofVersionCodeLongMethod,
        returnType = "J",
        smali = buildSpoofVersionCodeLongSmali(packageName, versionCodeHex),
    )

    val targetTypes = ArrayList<String>()
    classDefForEach { classDef ->
        val hasHit = classDef.methods.any { m ->
            if (isSpoofHelper(classDef.type, m.name)) return@any false
            val impl = m.implementation ?: return@any false
            impl.instructions.any { ins ->
                when (ins.opcode) {
                    Opcode.IGET -> {
                        val f = (ins as? ReferenceInstruction)?.reference as? FieldReference
                        f != null && f.definingClass == PACKAGE_INFO_TYPE &&
                            f.name == "versionCode" && f.type == "I"
                    }
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                        val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        mr != null && mr.definingClass == PACKAGE_INFO_TYPE &&
                            mr.name == "getLongVersionCode" &&
                            mr.parameterTypes.isEmpty() && mr.returnType == "J"
                    }
                    else -> false
                }
            }
        }
        if (hasHit) {
            targetTypes.add(classDef.type)
        }
    }

    var rewrittenSites = 0
    for (type in targetTypes) {
        val mutCls = mutableClassDefBy(type)
        for (method in mutCls.methods) {
            if (isSpoofHelper(mutCls.type, method.name)) continue
            val impl = method.implementation ?: continue
            val insns = impl.instructions
            // Patch bottom-up so instruction indices remain stable across replacements.
            for (idx in insns.size - 1 downTo 0) {
                val ins = insns[idx]
                if (ins.opcode == Opcode.IGET) {
                    val f = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (f.definingClass == PACKAGE_INFO_TYPE && f.name == "versionCode" && f.type == "I") {
                        val twoReg = ins as? TwoRegisterInstruction ?: continue
                        val dstReg = twoReg.registerA
                        val objReg = twoReg.registerB
                        if (dstReg > 255) {
                            throw PatchException(
                                "Cannot spoof PackageInfo.versionCode into high register v$dstReg in ${mutCls.type}->${method.name}.",
                            )
                        }
                        method.addInstruction(idx + 1, "move-result v$dstReg")
                        method.replaceInstruction(
                            idx,
                            "invoke-static/range {v$objReg .. v$objReg}, " +
                                "$mainActivityType->$spoofVersionCodeMethod($PACKAGE_INFO_TYPE)I",
                        )
                        rewrittenSites++
                    }
                } else if (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mr.definingClass == PACKAGE_INFO_TYPE &&
                        mr.name == "getLongVersionCode" &&
                        mr.parameterTypes.isEmpty() &&
                        mr.returnType == "J"
                    ) {
                        if (idx + 1 < insns.size && insns[idx + 1].opcode == Opcode.MOVE_RESULT_WIDE) {
                            val objReg = when (ins) {
                                is FiveRegisterInstruction -> ins.registerC
                                is RegisterRangeInstruction -> ins.startRegister
                                else -> continue
                            }
                            method.replaceInstruction(
                                idx,
                                "invoke-static/range {v$objReg .. v$objReg}, " +
                                    "$mainActivityType->$spoofVersionCodeLongMethod($PACKAGE_INFO_TYPE)J",
                            )
                            rewrittenSites++
                        }
                    }
                }
            }
        }
    }

    if (rewrittenSites == 0) {
        throw PatchException("No PackageInfo.versionCode or PackageInfo.getLongVersionCode() sites found to spoof.")
    }

    session.bytecodeSucceeded = true
}

internal fun disablePlayStoreUpdatesPatch(
    name: String,
    description: String,
    default: Boolean,
    compatibilities: List<Compatibility>,
    packageName: String,
    mainActivityType: String,
    helperMethodPrefix: String,
    category: String? = null,
    extraDependencies: List<Patch<*>> = emptyList(),
    onlyWhenPackageMatches: Boolean = false,
): BytecodePatch {
    val session = PlayStoreUpdatesSession()
    val resourceDependency = disablePlayStoreUpdatesResourcePatch(
        session = session,
        guardPackageName = if (onlyWhenPackageMatches) packageName else null,
    )

    return bytecodePatch(
        name = name,
        description = description,
        default = default,
    ) {
        compatibleWith(*compatibilities.toTypedArray())
        if (category != null) {
            category(category)
        }
        dependsOn(*(extraDependencies + resourceDependency).toTypedArray())

        execute {
            applyDisablePlayStoreUpdatesBytecode(
                session = session,
                packageName = packageName,
                mainActivityType = mainActivityType,
                helperMethodPrefix = helperMethodPrefix,
            )
        }
    }
}
