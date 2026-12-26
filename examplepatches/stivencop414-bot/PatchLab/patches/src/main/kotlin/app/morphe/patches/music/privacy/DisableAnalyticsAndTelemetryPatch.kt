package app.morphe.patches.music.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FIREBASE_ANALYTICS_DESCRIPTOR = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val MUSIC_LOG_SAMPLER_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/logging/sampling/LogSamplerImpl;"
private val AD_TELEMETRY_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

internal object MusicFirebaseCollectionToggleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("country_code"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Integer;", name = "intValue"),
        methodCall(
            definingClass = FIREBASE_ANALYTICS_DESCRIPTOR,
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

internal object MusicLogSamplerEnabledFingerprint : Fingerprint(
    definingClass = MUSIC_LOG_SAMPLER_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object MusicLogSamplerTriggerFingerprint : Fingerprint(
    definingClass = MUSIC_LOG_SAMPLER_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = MUSIC_LOG_SAMPLER_DESCRIPTOR,
            name = "nativeTriggerCoordination",
        ),
    ),
)

internal object MusicCopyLinkClipboardFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("clipboard", "text/plain"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
    ),
)

internal object MusicElementsCopyClipboardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newHtmlText"),
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
        methodCall(definingClass = "Landroid/content/ClipboardManager;", name = "setPrimaryClip"),
    ),
)

internal object MusicShareImageTextIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf(
        "android.intent.action.SEND",
        "android.intent.extra.STREAM",
        "android.intent.extra.TEXT",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Intent;", name = "createChooser"),
    ),
)

internal object MusicShareSubjectIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/Intent;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/net/Uri;",
    ),
    strings = listOf("android.intent.extra.SUBJECT", "android.intent.extra.TEXT"),
)

internal object MusicShareUriHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/net/Uri;"),
    strings = listOf("android.intent.extra.TEXT"),
)

private fun MutableMethod.sanitizeArgBeforeCall(
    invokeIdx: Int,
    argIndex: Int,
    helperMethod: String,
    valueType: String,
) {
    val invokeInsn = instructions[invokeIdx]
    val reg = when (invokeInsn) {
        is RegisterRangeInstruction -> invokeInsn.startRegister + argIndex
        is FiveRegisterInstruction -> {
            val regs = listOf(
                invokeInsn.registerC,
                invokeInsn.registerD,
                invokeInsn.registerE,
                invokeInsn.registerF,
                invokeInsn.registerG,
            ).take(invokeInsn.registerCount)
            regs.getOrNull(argIndex)
                ?: throw PatchException("Missing arg $argIndex in $definingClass->$name")
        }
        else -> throw PatchException("Unexpected invoke format at $invokeIdx in $definingClass->$name")
    }
    addInstructions(
        invokeIdx,
        """
            invoke-static/range { v$reg .. v$reg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->$helperMethod($valueType)$valueType
            move-result-object v$reg
        """.trimIndent(),
    )
}

private fun MutableMethod.sanitizeExtraTextPutExtra() {
    val extraTextIdx = indexOfFirstStringInstructionOrThrow("android.intent.extra.TEXT")
    val putIdx = indexOfFirstInstructionOrThrow(extraTextIdx + 1) {
        getReference<MethodReference>()?.let {
            it.definingClass == "Landroid/content/Intent;" &&
                it.name == "putExtra" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Ljava/lang/String;"
        } == true
    }
    val valueType = instructions[putIdx].getReference<MethodReference>()!!.parameterTypes[1].toString()
    val helperName = if (valueType == "Ljava/lang/CharSequence;") "sanitizeCharSequence" else "sanitizeShareText"
    sanitizeArgBeforeCall(putIdx, 2, helperName, valueType)
}

@Suppress("unused")
val disableMusicAnalyticsAndTelemetryPatch = patch(
    name = "Disable analytics and telemetry",
    description = "Prevents YouTube Music from enabling Firebase Analytics collection and SIM country " +
        "reporting, disables LogSamplerImpl coordinated sampling, strips Advertising ID permissions from " +
        "AndroidManifest.xml, and removes tracking query parameters (si, pp, feature, utm_*) from shared links.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        // 1. Disable Firebase Analytics collection & SIM country tracking when toggle is enabled.
        MusicFirebaseCollectionToggleFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isDisableTelemetry()Z
                    move-result v0
                    if-eqz v0, :patchlab_fa_continue
                    return-void
                    :patchlab_fa_continue
                    nop
                """.trimIndent(),
            )
        }

        // 2. Disable LogSamplerImpl sampling state & coordinated telemetry triggers when toggle is enabled.
        // Hook right before `return vX` so 0-local getter methods (where p0 is reused for the return value)
        // need zero extra registers.
        MusicLogSamplerEnabledFingerprint.methodOrNull?.apply {
            val insns = instructions.toList()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN }
            if (retIdx >= 0) {
                val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                addInstructionsWithLabels(
                    retIdx,
                    """
                        if-eqz v$retReg, :patchlab_ls_en_done
                        invoke-static { }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isDisableTelemetry()Z
                        move-result v$retReg
                        xor-int/lit8 v$retReg, v$retReg, 0x1
                        :patchlab_ls_en_done
                        nop
                    """.trimIndent(),
                )
            }
        }

        MusicLogSamplerTriggerFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isDisableTelemetry()Z
                    move-result v0
                    if-eqz v0, :patchlab_ls_continue
                    return-void
                    :patchlab_ls_continue
                    nop
                """.trimIndent(),
            )
        }

        // 3. Sanitize copied and shared YouTube Music links.
        MusicCopyLinkClipboardFingerprint.let { match ->
            val idx = match.instructionMatches.first().index
            match.method.sanitizeArgBeforeCall(idx, 1, "sanitizeCharSequence", "Ljava/lang/CharSequence;")
        }
        MusicElementsCopyClipboardFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            val edits = insns.indices.mapNotNull { idx ->
                val ref = insns[idx].getReference<MethodReference>() ?: return@mapNotNull null
                if (ref.definingClass != "Landroid/content/ClipData;") return@mapNotNull null
                when (ref.name) {
                    "newPlainText" -> idx to {
                        m.sanitizeArgBeforeCall(idx, 1, "sanitizeCharSequence", "Ljava/lang/CharSequence;")
                    }
                    "newHtmlText" -> idx to {
                        val invokeInsn = m.instructions[idx]
                        fun argReg(argIndex: Int): Int = when (invokeInsn) {
                            is RegisterRangeInstruction -> invokeInsn.startRegister + argIndex
                            is FiveRegisterInstruction -> listOf(
                                invokeInsn.registerC,
                                invokeInsn.registerD,
                                invokeInsn.registerE,
                                invokeInsn.registerF,
                                invokeInsn.registerG,
                            ).take(invokeInsn.registerCount).getOrNull(argIndex)
                                ?: throw PatchException("Missing arg $argIndex in ${m.definingClass}->${m.name}")
                            else -> throw PatchException("Unexpected invoke format at $idx in ${m.definingClass}->${m.name}")
                        }
                        val textReg = argReg(1)
                        val htmlReg = argReg(2)
                        m.addInstructions(
                            idx,
                            """
                                invoke-static/range { v$textReg .. v$textReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->sanitizeCharSequence(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                move-result-object v$textReg
                                invoke-static/range { v$htmlReg .. v$htmlReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
                                move-result-object v$htmlReg
                            """.trimIndent(),
                        )
                    }
                    else -> null
                }
            }.sortedByDescending { it.first }
            for ((_, apply) in edits) apply()
        }
        MusicShareSubjectIntentFingerprint.method.sanitizeExtraTextPutExtra()
        MusicShareUriHelperFingerprint.methodOrNull?.sanitizeExtraTextPutExtra()
        MusicShareImageTextIntentFingerprint.methodOrNull?.sanitizeExtraTextPutExtra()

        // 4. Strip Advertising ID permissions & deactivate Firebase Analytics collection via binary resourceXml.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList().forEach { elem ->
                if (elem.attribute("android:name") in AD_TELEMETRY_PERMISSIONS) {
                    elem.remove()
                }
            }

            manifest.elements("meta-data").forEach { meta ->
                if (meta.attribute("android:name") == "android.net.http.EnableTelemetry") {
                    meta.setAttribute("android:value", "false")
                }
            }

            val application = manifest.elements("application").firstOrNull()
            if (application != null) {
                val metaFlags = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "firebase_data_collection_default_enabled" to "false",
                    "google_analytics_adid_collection_enabled" to "false",
                    "google_analytics_ssaid_collection_enabled" to "false",
                    "google_analytics_automatic_screen_reporting_enabled" to "false",
                    "google_analytics_default_allow_ad_personalization_signals" to "false",
                    "google_analytics_default_allow_ad_storage" to "false",
                    "google_analytics_default_allow_ad_user_data" to "false",
                    "google_analytics_default_allow_analytics_storage" to "false",
                    "google_analytics_deferred_deep_link_enabled" to "false",
                    "google_analytics_sgtm_upload_enabled" to "false",
                    "google_analytics_tcf_data_enabled" to "false",
                )
                val existing = application.children("meta-data")
                    .mapNotNull { m -> m.attribute("android:name")?.let { it to m } }
                    .toMap()
                for ((k, v) in metaFlags) {
                    val node = existing[k]
                    if (node != null) {
                        node.setAttribute("android:value", v)
                    } else {
                        application.appendChild("meta-data") {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        }
                    }
                }
            }
        }
    }
}
