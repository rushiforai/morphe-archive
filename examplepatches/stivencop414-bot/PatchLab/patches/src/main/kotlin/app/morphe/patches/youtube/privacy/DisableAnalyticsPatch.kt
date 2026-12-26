package app.morphe.patches.youtube.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.misc.FirebaseCollectionToggleFingerprint
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val AD_ID_PERMISSION = "com.google.android.gms.permission.AD_ID"
private const val AD_ID_NOTIFICATION_PERMISSION = "com.google.android.gms.permission.AD_ID_NOTIFICATION"
private const val ADSERVICES_AD_ID_PERMISSION = "android.permission.ACCESS_ADSERVICES_AD_ID"
private const val ADSERVICES_ATTRIBUTION_PERMISSION = "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"

private const val LOG_SAMPLER_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/logging/sampling/LogSamplerImpl;"

private val YOUTUBE_TELEMETRY_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
)

internal object LogSamplerEnabledFingerprint : Fingerprint(
    definingClass = LOG_SAMPLER_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object YouTubeLogSamplerTriggerFingerprint : Fingerprint(
    definingClass = LOG_SAMPLER_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = LOG_SAMPLER_DESCRIPTOR,
            name = "nativeTriggerCoordination",
        ),
    ),
)

internal object CopyLinkCommandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf(
        "sectionListController",
        "com.google.android.libraries.youtube.innertube.endpoint.tag",
        "clipboard",
        "text/plain",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
    ),
)

internal object ThumbnailShareCopyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "V",
    strings = listOf("GeneratedThumbnailsSelectorFragment", "clipboard"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
    ),
)

// In YouTube 21.51.370+, R8 merges the copy-text command handler into a synthetic 2-arg CommandResolver
// distinct from CopyLinkCommandFingerprint (which references "sectionListController").
internal object CopyTextCommandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "V",
    strings = listOf("clipboard"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
        methodCall(definingClass = "Landroid/content/ClipboardManager;", name = "setPrimaryClip"),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.implementation?.instructions?.none { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string ==
                        "sectionListController"
            } == true
    },
)

// Modern Elements CopyToClipboardCommand copies rich text via newHtmlText and plain text via newPlainText.
internal object ElementsCopyClipboardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newHtmlText"),
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newPlainText"),
        methodCall(definingClass = "Landroid/content/ClipboardManager;", name = "setPrimaryClip"),
    ),
)

internal object ShareImageIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "V",
    strings = listOf(
        "YTShare_Logging_Share_Intent_Endpoint_Byte_Array",
        "android.intent.action.SEND",
        "android.intent.extra.TEXT",
    ),
)

internal object ShareSubjectTextIntentFingerprint : Fingerprint(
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
            invoke-static/range { v$reg .. v$reg }, $SHARE_PRIVACY_HELPER_DESCRIPTOR->$helperMethod($valueType)$valueType
            move-result-object v$reg
        """.trimIndent(),
    )
}

private fun Fingerprint.sanitizeClipboardNewPlainText() {
    val match = this
    val idx = match.instructionMatches.first().index
    match.method.sanitizeArgBeforeCall(idx, 1, "sanitizeCharSequence", "Ljava/lang/CharSequence;")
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
    val insns = instructions.toList()

    val valueType = insns[putIdx].getReference<MethodReference>()!!.parameterTypes[1].toString()
    val helperName = if (valueType == "Ljava/lang/CharSequence;") {
        "sanitizeCharSequence"
    } else {
        "sanitizeShareText"
    }
    sanitizeArgBeforeCall(putIdx, 2, helperName, valueType)
}

private object ExternalUriRedirectStaticFingerprint : Fingerprint(
    accessFlags = listOf(com.android.tools.smali.dexlib2.AccessFlags.PUBLIC, com.android.tools.smali.dexlib2.AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Landroid/net/Uri;"),
    strings = listOf("android.intent.action.VIEW", "android.intent.category.BROWSABLE"),
)

private object ExternalUriRedirectInstanceFingerprint : Fingerprint(
    accessFlags = listOf(com.android.tools.smali.dexlib2.AccessFlags.PUBLIC, com.android.tools.smali.dexlib2.AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/net/Uri;"),
    strings = listOf("android.intent.action.VIEW", "android.intent.category.BROWSABLE"),
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics and telemetry",
    description = "Stops YouTube from enabling Firebase Analytics collection, disables server-configured " +
        "native log sampling and coordinated telemetry triggers, disables AppMeasurement/Primes/Phenotype " +
        "background receivers and HTTP telemetry metadata, strips Advertising ID permissions from " +
        "`AndroidManifest.xml`, removes tracking parameters (`si`, `pp`, `feature`, `utm_*`) from shared links, " +
        "and bypasses `youtube.com/redirect` warnings.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)
    extendWith(::sharePrivacyHelperDex)

    execute {
        FirebaseCollectionToggleFingerprint.method.returnEarly()
        LogSamplerEnabledFingerprint.method.returnEarly(false)
        YouTubeLogSamplerTriggerFingerprint.methodOrNull?.returnEarly()

        val sanitizedClipboardMethods = mutableSetOf<String>()
        fun sanitizePlainTextOnce(fp: Fingerprint) {
            val m = fp.methodOrNull ?: return
            val sig = "${m.definingClass}->${m.name}${m.parameterTypes}"
            if (!sanitizedClipboardMethods.add(sig)) return
            val idx = fp.instructionMatches.first().index
            m.sanitizeArgBeforeCall(idx, 1, "sanitizeCharSequence", "Ljava/lang/CharSequence;")
        }

        CopyLinkCommandFingerprint.sanitizeClipboardNewPlainText()
        sanitizedClipboardMethods += "${CopyLinkCommandFingerprint.method.definingClass}->${CopyLinkCommandFingerprint.method.name}${CopyLinkCommandFingerprint.method.parameterTypes}"
        sanitizePlainTextOnce(ThumbnailShareCopyFingerprint)
        sanitizePlainTextOnce(CopyTextCommandFingerprint)
        ElementsCopyClipboardFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            val plainIdx = insns.indexOfFirst {
                it.getReference<MethodReference>()?.let { mr ->
                    mr.definingClass == "Landroid/content/ClipData;" && mr.name == "newPlainText"
                } == true
            }
            val htmlIdx = insns.indexOfFirst {
                it.getReference<MethodReference>()?.let { mr ->
                    mr.definingClass == "Landroid/content/ClipData;" && mr.name == "newHtmlText"
                } == true
            }
            // Apply edits in descending instruction index order so earlier indices stay valid.
            val edits = listOfNotNull(
                plainIdx.takeIf { it >= 0 }?.let { idx ->
                    idx to { m.sanitizeArgBeforeCall(idx, 1, "sanitizeCharSequence", "Ljava/lang/CharSequence;") }
                },
                htmlIdx.takeIf { it >= 0 }?.let { idx ->
                    idx to {
                        // Sanitize plain text (arg 1) and htmlText (arg 2) before ClipData.newHtmlText(label, text, htmlText).
                        // Sanitize in a single insertion block so instruction indices never shift under the second edit.
                        val invokeInsn = insns[idx]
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
                                invoke-static/range { v$textReg .. v$textReg }, $SHARE_PRIVACY_HELPER_DESCRIPTOR->sanitizeCharSequence(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                move-result-object v$textReg
                                invoke-static/range { v$htmlReg .. v$htmlReg }, $SHARE_PRIVACY_HELPER_DESCRIPTOR->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
                                move-result-object v$htmlReg
                            """.trimIndent(),
                        )
                    }
                },
            ).sortedByDescending { it.first }
            for ((_, apply) in edits) apply()
        }
        ShareImageIntentFingerprint.method.sanitizeExtraTextPutExtra()
        ShareSubjectTextIntentFingerprint.method.sanitizeExtraTextPutExtra()

        ExternalUriRedirectStaticFingerprint.methodOrNull?.requireLocalRegisters(1)
        ExternalUriRedirectStaticFingerprint.methodOrNull?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $REDIRECT_UNWRAP_HELPER_DESCRIPTOR->unwrapRedirectUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object v0
                move-object/from16 p1, v0
            """.trimIndent(),
        )
        ExternalUriRedirectInstanceFingerprint.methodOrNull?.requireLocalRegisters(1)
        ExternalUriRedirectInstanceFingerprint.methodOrNull?.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $REDIRECT_UNWRAP_HELPER_DESCRIPTOR->unwrapRedirectUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object v0
                move-object/from16 p2, v0
            """.trimIndent(),
        )

        document("AndroidManifest.xml").use { xml ->
            val manifest = xml.documentElement
            val permissions = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val elem = permissions.item(i) as? Element ?: continue
                if (elem.getAttribute("android:name") in setOf(
                        AD_ID_PERMISSION,
                        AD_ID_NOTIFICATION_PERMISSION,
                        ADSERVICES_AD_ID_PERMISSION,
                        ADSERVICES_ATTRIBUTION_PERMISSION,
                    )
                ) {
                    toRemove += elem
                }
            }
            toRemove.forEach { manifest.removeChild(it) }

            // Disable background AppMeasurement, Phenotype, and Primes telemetry receivers/services.
            for (tag in listOf("service", "receiver")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val elem = nodes.item(i) as? Element ?: continue
                    if (elem.getAttribute("android:name") in YOUTUBE_TELEMETRY_COMPONENTS) {
                        elem.setAttribute("android:enabled", "false")
                    }
                }
            }

            // Disable Cronet/HTTP telemetry & Firebase/Google Analytics manifest flags.
            val allMeta = manifest.getElementsByTagName("meta-data")
            for (i in 0 until allMeta.length) {
                val elem = allMeta.item(i) as? Element ?: continue
                if (elem.getAttribute("android:name") == "android.net.http.EnableTelemetry") {
                    elem.setAttribute("android:value", "false")
                }
            }

            val appElem = manifest.getElementsByTagName("application").item(0) as? Element
            if (appElem != null) {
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
                val existingMeta = mutableMapOf<String, Element>()
                val appMeta = appElem.getElementsByTagName("meta-data")
                for (i in 0 until appMeta.length) {
                    val m = appMeta.item(i) as? Element ?: continue
                    if (m.parentNode == appElem) {
                        val name = m.getAttribute("android:name")
                        if (name.isNotEmpty()) existingMeta[name] = m
                    }
                }
                for ((k, v) in metaFlags) {
                    val existing = existingMeta[k]
                    if (existing != null) {
                        existing.setAttribute("android:value", v)
                    } else {
                        val created = xml.createElement("meta-data")
                        created.setAttribute("android:name", k)
                        created.setAttribute("android:value", v)
                        appElem.appendChild(created)
                    }
                }
            }
        }
    }
}
