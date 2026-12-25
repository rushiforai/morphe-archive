package app.template.patches.falconcast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FALCONCAST
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable

@Suppress("unused")
val removeAdsAndRestrictionsFalconCastPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Removes FalconCast ad and promo surfaces, with optional notification, update, environment-check, and native/telemetry controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FALCONCAST)
    dependsOn(falconCastManifestAndDebloatPatch)

    val hidePromoMarquee by hideFalconCastPromoOption()
    val removePushNotifications by removeFalconCastPushOption()
    val bypassUpdateGate by bypassFalconCastUpdateOption()
    val bypassEnvironmentChecks by bypassFalconCastEnvironmentOption()
    val stripNativeAndTelemetryBloat by stripFalconCastBloatOption()

    execute {
        check(
            packageMetadata.packageName == "com.falconnew.live" &&
                packageMetadata.versionName == "4.3.4" &&
                packageMetadata.versionCode == "14",
        ) { "This patch is pinned to FalconCast 4.3.4 (14); refusing a different build." }

        // Positively identify prior application and reject a differently configured re-patch.
        val parserClass = ParseAppConfigFingerprint.classDef
        val markerName = "ginFalconCastOptions" + listOf(
            hidePromoMarquee,
            removePushNotifications,
            bypassUpdateGate,
            bypassEnvironmentChecks,
            stripNativeAndTelemetryBloat,
        ).joinToString("") { if (it == true) "1" else "0" }
        val existing = parserClass.methods.filter { it.name.startsWith("ginFalconCastOptions") }.map { it.name }
        if (existing.isNotEmpty()) {
            check(existing == listOf(markerName)) {
                "This FalconCast APK already has different options applied; start from the verified stock APK."
            }
            return@execute
        }

        // 1. Keep event/config responses working after APK re-signing.
        // The stock JNI path derives its AES key from the stock signer and enforces native
        // environment checks. A patched/re-signed APK cannot use that signer-derived native path.
        // This narrowly ports the verified response transform; it does not alter HTTP endpoints,
        // event parsers, or playback routing. The built-in native self-check becomes a success
        // stub so Application.onCreate can continue. The native library can then be optionally
        // removed by the companion resource patch.
        run {
            val dashClass = DashClassInitializerFingerprint.classDef
            DashClassInitializerFingerprint.method.replaceWithCleanBody(
                owner = dashClass,
                registerCount = 0,
                smaliBody = "return-void",
            )
            val decoder = DashNativeDecodeFingerprint.method.replaceWithCleanBody(
                owner = dashClass,
                registerCount = 8,
                clearFlags = AccessFlags.NATIVE.value,
                smaliBody = falconDashDecodeSmali(),
            )
            val decoderImpl = decoder.implementation!!
            val failIdx = decoderImpl.instructions.size - 2
            check(decoderImpl.instructions[failIdx].opcode == Opcode.CONST_4) {
                "Unexpected fallback label in FalconCast nativeDashStr decoder bridge."
            }
            decoderImpl.addCatch(
                "Ljava/lang/Throwable;",
                decoderImpl.newLabelForIndex(0),
                decoderImpl.newLabelForIndex(failIdx),
                decoderImpl.newLabelForIndex(failIdx),
            )
            DashNativeSelfCheckFingerprint.method.replaceWithCleanBody(
                owner = dashClass,
                registerCount = 1,
                clearFlags = AccessFlags.NATIVE.value,
                smaliBody = """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }

        // 2. Sanitize only ad-bearing parsed fields and ad flags; retain app version,
        // event-list data, blocked-package settings, API host, support URLs, and playback config.
        run {
            val parser = ParseAppConfigFingerprint.method
            val insns = parser.instructions
            val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIdx < 0) throw PatchException("w7.g.h(JSONObject) return-object not found")
            val retReg = (insns[returnIdx] as OneRegisterInstruction).registerA
            check(retReg == 7) { "Unexpected FalconCast config return register v$retReg" }

            val body = buildString {
                appendLine("const-string v0, \"\"")
                for (field in listOf("m", "n", "o", "p")) {
                    appendLine("iput-object v0, p1, Lq7/a;->$field:Ljava/lang/String;")
                }
                if (hidePromoMarquee == true) {
                    appendLine("iput-object v0, p1, Lq7/a;->e:Ljava/lang/String;")
                    appendLine("iput-object v0, p1, Lq7/a;->f:Ljava/lang/String;")
                }
                appendLine("const/4 v0, 0x0")
                appendLine("iput-boolean v0, p1, Lq7/a;->v:Z")
                appendLine("iput-boolean v0, p1, Lq7/a;->w:Z")
                // FalconCast's support wait is explicitly the ad/sponsor countdown value.
                appendLine("iput v0, p1, Lq7/a;->r:I")
                appendLine("sget-object v1, Lcom/falconnew/live/app/ProApplication;->u:Lcom/falconnew/live/app/ProApplication;")
                appendLine("invoke-static {v1}, Lw7/g;->d(Landroid/content/Context;)Landroid/content/SharedPreferences;")
                appendLine("move-result-object v1")
                appendLine("invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;")
                appendLine("move-result-object v1")
                appendLine("const-string v2, \"tv_external_ad_enabled\"")
                appendLine("invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;")
                appendLine("const-string v2, \"external_ad_enabled\"")
                appendLine("invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;")
                appendLine("invoke-interface {v1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V")
            }
            parser.addInstructions(returnIdx, body)
        }

        // The start-ad overlay is an isolated method. Config sanitation above remains the main
        // defense; making this renderer inert prevents stale/cached start_ads from reopening it.
        MainActivityStartAdFingerprint.method.replaceWithCleanBody(
            owner = MainActivityStartAdFingerprint.classDef,
            registerCount = MainActivityStartAdFingerprint.method.implementation!!.registerCount,
            smaliBody = "return-void",
        )

        if (hidePromoMarquee == true) {
            hideBoundMessageCard(
                PlayerPromoCardFingerprint.method,
                expectedCardRegister = 16,
                scratchRegister = 2,
            )
            hideBoundMessageCard(
                EventFeedPromoCardFingerprint.method,
                expectedCardRegister = 1,
                scratchRegister = 10,
            )
        }

        if (removePushNotifications == true) {
            val pushClass = PushMessageFingerprint.classDef
            PushMessageFingerprint.method.replaceWithCleanBody(
                owner = pushClass,
                registerCount = PushMessageFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )
            PushTokenFingerprint.method.replaceWithCleanBody(
                owner = pushClass,
                registerCount = PushTokenFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )
            skipNotificationPrompt(MainActivityNotificationPromptFingerprint.method)
            skipNotificationPrompt(SplashNotificationPromptFingerprint.method)
        }

        if (bypassUpdateGate == true) {
            val updateMethod = SplashUpdateGateFingerprint.method
            val insns = updateMethod.instructions
            val configVersionIdx = insns.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET &&
                    ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == "Lq7/a;" && it.name == "u" && it.type == "I"
                    } == true
            }
            check(configVersionIdx >= 0) { "Server app_version read not found in SplashActivity.F" }
            val branchIdx = (configVersionIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_LE }
                ?: throw PatchException("Update gate IF_LE after q7.a.u was not found")
            val proceedTarget = (insns[branchIdx] as BuilderOffsetInstruction).target
            updateMethod.replaceInstruction(branchIdx, BuilderInstruction30t(Opcode.GOTO_32, proceedTarget))
        }

        if (bypassEnvironmentChecks == true) {
            // Skip only the explicit RootBeer branch while retaining jb.b.N's separate blocked-
            // package behavior. The native signer/tamper guard is already replaced as part of
            // the decoder bridge; this toggle controls the additional Java request gate.
            val rootGate = RootRequestWrapperFingerprint.method
            val insns = rootGate.instructions
            val rootBranchIdx = insns.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IF_EQZ && (instruction as? OneRegisterInstruction)?.registerA == 7
            }
            check(rootBranchIdx >= 0) { "Root-request enable branch (p4) not found" }
            val rootTarget = (insns[rootBranchIdx] as BuilderOffsetInstruction).target
            rootGate.replaceInstruction(rootBranchIdx, BuilderInstruction30t(Opcode.GOTO_32, rootTarget))
        }

        // Patch marker: records the exact option set to make same-option re-patching a no-op.
        val marker = ImmutableMethod(
            parserClass.type,
            markerName,
            emptyList(),
            "V",
            0x9,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(0),
        ).toMutable()
        marker.addInstructions(0, "return-void")
        check(parserClass.methods.add(marker))
    }
}

private fun skipNotificationPrompt(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val insns = method.instructions
    val permissionIdx = insns.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "android.permission.POST_NOTIFICATIONS"
    }
    check(permissionIdx > 0) { "POST_NOTIFICATIONS request not found in ${method.definingClass}->${method.name}" }
    val branchIdx = (permissionIdx - 1 downTo 0).firstOrNull { insns[it].opcode == Opcode.IF_LT }
        ?: throw PatchException("SDK-version branch before notification permission not found")
    check(permissionIdx - branchIdx <= 4) { "Unexpected POST_NOTIFICATIONS check layout" }
    val skipTarget = (insns[branchIdx] as BuilderOffsetInstruction).target
    method.replaceInstruction(branchIdx, BuilderInstruction30t(Opcode.GOTO_32, skipTarget))
}

private fun hideBoundMessageCard(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    expectedCardRegister: Int,
    scratchRegister: Int,
) {
    val insns = method.instructions
    val fieldIdx = insns.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SGET &&
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == "message_card"
    }
    check(fieldIdx >= 0) { "message_card resource lookup not found in ${method.definingClass}->${method.name}" }
    val castIdx = (fieldIdx + 1 until insns.size).firstOrNull { index ->
        insns[index].opcode == Opcode.CHECK_CAST &&
            (insns[index] as? ReferenceInstruction)?.reference?.toString() ==
            "Lcom/google/android/material/card/MaterialCardView;"
    } ?: throw PatchException("MaterialCardView cast after message_card not found")
    val cardReg = (insns[castIdx] as OneRegisterInstruction).registerA
    check(cardReg == expectedCardRegister) { "Unexpected message_card register v$cardReg" }
    val branchIdx = (castIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
        ?: throw PatchException("message_card null check not found")
    check(branchIdx - castIdx <= 3) { "Unexpected message_card null-check layout" }
    check(scratchRegister in 0..15) { "Visibility scratch register must be encodable in invoke-virtual" }
    val viewReg = if (cardReg <= 15) {
        cardReg
    } else {
        // PlayerActivity has the bound card in v16 and its original low-register alias in v6.
        check(method.definingClass == "Lcom/falconnew/live/activities/PlayerActivity;" && cardReg == 16)
        6
    }
    when (method.definingClass) {
        "Lcom/falconnew/live/activities/PlayerActivity;" -> check(scratchRegister == 2)
        "Lm7/q;" -> check(scratchRegister == 10)
        else -> throw PatchException("Unexpected message-card host ${method.definingClass}")
    }
    // m7.q keeps its no-event LinearLayout in v2 until constructing the binding; do not clobber it.
    // v10 is free at the insertion point and is assigned its later integer value before use.
    val visibilityCode = """
        const/16 v$scratchRegister, 0x8
        invoke-virtual {v$viewReg, v$scratchRegister}, Landroid/view/View;->setVisibility(I)V
    """.trimIndent()
    method.addInstructions(branchIdx + 1, visibilityCode)
}

/** Pure-Java implementation of the verified FalconCast nativeDashStr transform. */
private fun falconDashDecodeSmali(): String = """
    if-eqz p1, :fail
    const/4 v0, 0x0
    invoke-static {p1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
    move-result-object v0
    if-eqz v0, :fail
    const/4 v1, 0x0
    :swap_pairs
    add-int/lit8 v2, v1, 0x1
    array-length v3, v0
    if-ge v2, v3, :swap_done
    aget-byte v3, v0, v1
    aget-byte v4, v0, v2
    aput-byte v4, v0, v1
    aput-byte v3, v0, v2
    add-int/lit8 v1, v1, 0x2
    goto :swap_pairs
    :swap_done
    const/4 v1, 0x0
    array-length v2, v0
    add-int/lit8 v2, v2, -0x1
    :reverse_bytes
    if-ge v1, v2, :reverse_done
    aget-byte v3, v0, v1
    aget-byte v4, v0, v2
    aput-byte v4, v0, v1
    aput-byte v3, v0, v2
    add-int/lit8 v1, v1, 0x1
    add-int/lit8 v2, v2, -0x1
    goto :reverse_bytes
    :reverse_done
    new-instance v1, Ljava/lang/String;
    sget-object v2, Ljava/nio/charset/StandardCharsets;->ISO_8859_1:Ljava/nio/charset/Charset;
    invoke-direct {v1, v0, v2}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    const/4 v0, 0x0
    invoke-static {v1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
    move-result-object v0
    if-eqz v0, :fail
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
    const-string v2, "dz00QVhsNmZZU0Fw"
    invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
    move-result-object v2
    new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
    const-string v4, "AES"
    invoke-direct {v3, v2, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V
    const-string v2, "k5K4nN7oU8hL6l19"
    invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
    move-result-object v1
    new-instance v2, Ljavax/crypto/spec/IvParameterSpec;
    invoke-direct {v2, v1}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V
    const-string v1, "AES/CBC/PKCS5Padding"
    invoke-static {v1}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;
    move-result-object v1
    const/4 v4, 0x2
    invoke-virtual {v1, v4, v3, v2}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V
    invoke-virtual {v1, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B
    move-result-object v0
    if-eqz v0, :fail
    return-object v0
    :fail
    const/4 v0, 0x0
    return-object v0
"""
