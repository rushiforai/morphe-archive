package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.indexOfFirstInstructionOrThrow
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
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY

// ---------------------------------------------------------------------------
// Bypass forced updates
// ---------------------------------------------------------------------------

/**
 * The Dart side compares PackageInfo.version / buildNumber (from the
 * package_info_plus plugin) against the server-supplied minVersion and shows
 * a blocking ForceUpdateDialog when this build is too old. Overwriting the
 * "version" and "buildNumber" entries of the plugin result map right before
 * Result.success(map) makes the check pass for any future minimum.
 */
@Suppress("unused")
val vtvgoBypassForcedUpdatesPatch = bytecodePatch(
    name = "Bypass forced updates",
    description = "Spoofs the app version reported to VTVGo's force-update check " +
        "(shows as 99.99.99) so the mandatory-update screen never blocks this build.",
    default = false
) {
    compatibleWith(VTVGO_COMPATIBILITY)

    execute {
        val method = PackageInfoPluginOnMethodCallFingerprint.matchSingle().method
        val successIndex = method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.let { reference ->
                    reference.name == "success" &&
                        reference.parameterTypes.size == 1 &&
                        reference.parameterTypes[0].toString() == "Ljava/lang/Object;"
                } == true
        }

        // At the success() call, v3 holds the result HashMap and v9/v10 are
        // dead (last used to stringify the buildNumber), so they are safe
        // scratch registers for the key/value strings.
        method.addInstructions(
            successIndex,
            """
                const-string v9, "version"
                const-string v10, "99.99.99"
                invoke-virtual {v3, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v9, "buildNumber"
                const-string v10, "2147483647"
                invoke-virtual {v3, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent()
        )
    }
}

// ---------------------------------------------------------------------------
// Disable Play Store auto-updates
// ---------------------------------------------------------------------------

private const val MAIN_ACTIVITY_TYPE = "Lvn/vtv/vtvgo/MainFlutterActivity;"
private const val PACKAGE_INFO_TYPE = "Landroid/content/pm/PackageInfo;"
private const val VTVGO_PACKAGE_NAME = "vn.vtv.vtvgo"
private const val SPOOF_VERSION_CODE_METHOD = "vtvgoSpoofVersionCode"
private const val SPOOF_VERSION_CODE_LONG_METHOD = "vtvgoSpoofVersionCodeLong"

private fun isSpoofHelper(classType: String, methodName: String): Boolean =
    classType == MAIN_ACTIVITY_TYPE &&
        (methodName == SPOOF_VERSION_CODE_METHOD || methodName == SPOOF_VERSION_CODE_LONG_METHOD)

private fun buildSpoofVersionCodeSmali(versionCodeHex: String): String =
    """
        if-nez p0, :not_null
        const/4 v0, 0x0
        return v0

        :not_null
        iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
        const-string v1, "$VTVGO_PACKAGE_NAME"
        invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :real_code
        const v0, $versionCodeHex
        return v0

        :real_code
        iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
        return v0
    """.trimIndent()

private fun buildSpoofVersionCodeLongSmali(versionCodeHex: String): String =
    """
        if-nez p0, :not_null
        const-wide/16 v0, 0x0
        return-wide v0

        :not_null
        iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
        const-string v1, "$VTVGO_PACKAGE_NAME"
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

private fun injectVersionSpoofHelperIfAbsent(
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

private object VtvgoVersionCodeSession {
    @Volatile
    var originalVersionCode: Int = 0

    @Volatile
    var bytecodeSucceeded: Boolean = false

    fun reset() {
        originalVersionCode = 0
        bytecodeSucceeded = false
    }
}

private val vtvgoDisablePlayStoreUpdatesResourcePatch = resourcePatch {
    execute {
        VtvgoVersionCodeSession.reset()

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
            val raw = root.getAttribute("android:versionCode")
            val parsed = raw.toIntOrNull()
                ?: throw PatchException("Invalid android:versionCode '$raw' in AndroidManifest.xml.")
            if (parsed <= 0) {
                throw PatchException("Expected positive android:versionCode in AndroidManifest.xml, found $parsed.")
            }
            VtvgoVersionCodeSession.originalVersionCode = parsed
        }
    }

    finalize {
        try {
            if (!VtvgoVersionCodeSession.bytecodeSucceeded) return@finalize

            document("AndroidManifest.xml").use { manifest ->
                val root = manifest.documentElement
                    ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
                root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
            }
        } finally {
            VtvgoVersionCodeSession.reset()
        }
    }
}

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites the patched VTVGo with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine code.
 * Build-time only (not toggleable at runtime), opt-in.
 *
 * Adapted from the Locket/W3Schools variants of this patch in this repository.
 * When combined with "Bypass forced updates", that patch overwrites the
 * package_info_plus result map afterwards, so the two compose correctly.
 */
@Suppress("unused")
val vtvgoDisablePlayStoreAutoUpdatesPatch = bytecodePatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched VTVGo, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false
) {
    compatibleWith(VTVGO_COMPATIBILITY)
    dependsOn(vtvgoDisablePlayStoreUpdatesResourcePatch)

    execute {
        val capturedVersionCode = VtvgoVersionCodeSession.originalVersionCode
        if (capturedVersionCode <= 0) {
            throw PatchException("Original android:versionCode was not captured.")
        }

        val versionCodeHex = "0x%x".format(capturedVersionCode)
        val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_TYPE)
        injectVersionSpoofHelperIfAbsent(
            mainActivityClass = mainActivityClass,
            name = SPOOF_VERSION_CODE_METHOD,
            returnType = "I",
            smali = buildSpoofVersionCodeSmali(versionCodeHex),
        )
        injectVersionSpoofHelperIfAbsent(
            mainActivityClass = mainActivityClass,
            name = SPOOF_VERSION_CODE_LONG_METHOD,
            returnType = "J",
            smali = buildSpoofVersionCodeLongSmali(versionCodeHex),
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
                                    "$MAIN_ACTIVITY_TYPE->$SPOOF_VERSION_CODE_METHOD($PACKAGE_INFO_TYPE)I",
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
                                        "$MAIN_ACTIVITY_TYPE->$SPOOF_VERSION_CODE_LONG_METHOD($PACKAGE_INFO_TYPE)J",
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

        VtvgoVersionCodeSession.bytecodeSucceeded = true
    }
}
