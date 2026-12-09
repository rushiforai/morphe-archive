// patches/src/main/kotlin/app/zaxor/patches/gboard/privacy/GboardPrivacyAndOfflinePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Gboard Privacy, Telemetry, Brella & Offline patches (6 patches)

package app.zaxor.patches.gboard.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gboard.settings.gboardSettingsMenuPatch
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_PRIVACY
import app.zaxor.patches.gboard.shared.GboardConstants.COMPATIBILITY_GBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_PREFIX
import app.zaxor.patches.gboard.shared.GboardConstants.HOOKS_CLASS
import app.zaxor.patches.gboard.shared.GboardFeatureId
import app.zaxor.patches.gboard.shared.gbFieldRef
import app.zaxor.patches.gboard.shared.gbIntLiteral
import app.zaxor.patches.gboard.shared.gbLocalRegisterCount
import app.zaxor.patches.gboard.shared.gbStringRef
import app.zaxor.patches.gboard.shared.hookGboardEarlyReturnVoid
import app.zaxor.patches.gboard.shared.markGboardFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val IME_FLAG_NO_PERSONALIZED_LEARNING = 0x1000000

private val BACKUP_ATTRS = listOf("backupAgent", "fullBackupContent", "dataExtractionRules", "backupInForeground")

private const val WEB_DEBUG_BRIDGE_PROVIDER =
    "com.google.android.libraries.inputmethod.webdebugbridge.WebDebugBridgeContentProvider"

private val BRELLA_COMPONENTS = setOf(
    "com.google.android.apps.inputmethod.libs.trainingcache.examplestoreservice.ExampleStoreServiceMultiplexer",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.precomputedfeature.speech.examplestoreservice.SpeechPrecomputedFeatureExampleStoreService",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.sanitycheckeval.nwpp13n.examplestoreservice.NWPSanityCheckEvalExampleStoreService",
    "com.google.android.libraries.inputmethod.trainingcache.localcomputation.LocalComputationResultHandlingService",
    "com.google.android.libraries.inputmethod.trainingcache.trainer.dynamictrainer.FederatedResultHandlingService",
    "com.google.android.gms.learning.internal.training.InAppTrainingService",
    "com.google.android.libraries.phenotype.registration.PhenotypeMetadataHolderService",
    "com.google.android.libraries.inputmethod.pixelbundle.PixelBundleBroadcastReceiver",
    "com.google.android.libraries.inputmethod.accounts.checker.AccountsCapabilitiesChangedReceiver",
)

private val TELEMETRY_INITIALIZERS = setOf(
    "com.google.android.libraries.inputmethod.appdoctor.initializer.AppDoctorInitializer",
    "com.google.android.libraries.inputmethod.appstart.initializer.AppStartTrackerInitializer",
    "com.google.android.libraries.inputmethod.metrics.initializer.MetricsManagerInitializer",
    "com.google.android.libraries.inputmethod.flogger.initializer.FloggerInitializer",
)

// 1. Force Incognito Mode (zero hardcoded R8 names: structurally resolves EditorInfo.imeOptions & 0x1000000!)
@Suppress("unused")
val gboardForceIncognitoPatch = patch(
    name = "Force incognito mode",
    description = "Forces Gboard into incognito mode across all apps to disable typing history and word learning (runtime toggleable, opt-in; GPL-3.0 credit: kveld9, ImNoammm, assc0d3r/GLYPHCHEMY).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.FORCE_INCOGNITO)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.directMethods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "Z" ||
                    m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/view/inputmethod/EditorInfo;")
                ) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val readsImeOptions = insns.any { insn ->
                    val f = insn.gbFieldRef()
                    f?.definingClass == "Landroid/view/inputmethod/EditorInfo;" && f.name == "imeOptions"
                }
                val testsNoLearning = insns.any { it.gbIntLiteral() == IME_FLAG_NO_PERSONALIZED_LEARNING }
                if (!readsImeOptions || !testsNoLearning) continue

                val mutable = mutableClassDefBy(cls.type).methods.single {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == "Z"
                }
                if (mutable.gbLocalRegisterCount() >= 1) {
                    val orig = mutable.getInstruction(0)
                    mutable.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $HOOKS_CLASS->isForceIncognitoActive()Z
                            move-result v0
                            if-eqz v0, :gb_skip_force_incognito
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                        ExternalLabel("gb_skip_force_incognito", orig),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Gboard: Could not structurally resolve EditorInfo.imeOptions incognito check.")
        }
    }
}

// 2. Block Telemetry & Diagnostics (zero hardcoded R8 names)
@Suppress("unused")
val gboardBlockTelemetryPatch = patch(
    name = "Block telemetry and diagnostics",
    description = "Runtime-toggleable neutralization of Google Primes LifeboatReceiver, NativeCrashHandlerImpl, AppDoctorReceiver, and adwords.google.com / reportingwidget.google.com literals (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.BLOCK_TELEMETRY)
        var hooked = 0

        val receiverTargets = listOf(
            "Lcom/google/android/libraries/performance/primes/transmitter/LifeboatReceiver;",
            "Lcom/google/android/libraries/appdoctor/AppDoctorReceiver;",
        )
        for (desc in receiverTargets) {
            val def = classDefByOrNull(desc) ?: continue
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "onReceive" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                    it.returnType == "V" &&
                    it.gbLocalRegisterCount() >= 1
            }?.let { m ->
                hookGboardEarlyReturnVoid(m, "isTelemetryBlocked")
                hooked++
            }
        }

        // Neutralize NativeCrashHandlerImpl single-arg void registrar(s)
        classDefByOrNull("Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.filter {
                !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes.size == 1 &&
                    it.gbLocalRegisterCount() >= 1
            }.forEach { m ->
                hookGboardEarlyReturnVoid(m, "isTelemetryBlocked")
                hooked++
            }
        }

        // Rewrite adwords.google.com & reportingwidget.google.com host literals -> 0.0.0.0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val s = insn.gbStringRef()
                    s != null && (s.contains("adwords.google.com", ignoreCase = true) ||
                        s.contains("reportingwidget.google.com", ignoreCase = true))
                } == true
            }
            if (!hasHit) return@classDefForEach
            val mut = mutableClassDefBy(cls.type)
            for (m in mut.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val edits = mutableListOf<Triple<Int, Int, String>>()
                for ((idx, insn) in insns.withIndex()) {
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val orig = insn.gbStringRef() ?: continue
                    if (!orig.contains("adwords.google.com", ignoreCase = true) &&
                        !orig.contains("reportingwidget.google.com", ignoreCase = true)
                    ) continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val repl = orig
                        .replace("adwords.google.com", "0.0.0.0", ignoreCase = true)
                        .replace("reportingwidget.google.com", "0.0.0.0", ignoreCase = true)
                    edits += Triple(idx, reg, repl)
                }
                for ((idx, reg, repl) in edits.asReversed()) {
                    val op = if (reg > 255) "const-string/jumbo" else "const-string"
                    val esc = repl.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r")
                    m.replaceInstruction(idx, "$op v$reg, \"$esc\"")
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Gboard: Could not locate telemetry or diagnostics targets.")
        }
    }
}

// 3. Disable Remote Phenotype Sync
@Suppress("unused")
val gboardDisablePhenotypeSyncPatch = patch(
    name = "Disable remote Phenotype sync",
    description = "Blocks PhenotypeUpdateBackgroundBroadcastReceiver and AccountRemovedBroadcastReceiver from remotely overriding local Gboard flags (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.DISABLE_PHENOTYPE_SYNC)
        var hooked = 0
        for (desc in listOf(
            "Lcom/google/android/libraries/phenotype/client/stable/PhenotypeUpdateBackgroundBroadcastReceiver;",
            "Lcom/google/android/libraries/phenotype/client/stable/AccountRemovedBroadcastReceiver;",
        )) {
            val def = classDefByOrNull(desc) ?: continue
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "onReceive" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                    it.returnType == "V" &&
                    it.gbLocalRegisterCount() >= 1
            }?.let { m ->
                hookGboardEarlyReturnVoid(m, "isPhenotypeSyncBlocked")
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Gboard: Could not locate Phenotype sync broadcast receivers.")
        }
    }
}

// 4. Disable Cloud Backup
@Suppress("unused")
val gboardDisableCloudBackupPatch = patch(
    name = "Disable cloud backup",
    description = "Sets android:allowBackup=false and strips backupAgent / fullBackupContent / dataExtractionRules so typing data never syncs to Google Drive (GPL-3.0 credit: assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.DISABLE_CLOUD_BACKUP)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            if (app.getAttributeNodeNS(ANDROID_NS, "allowBackup") != null) {
                app.setAttributeNS(ANDROID_NS, "android:allowBackup", "false")
            } else {
                app.setAttribute("android:allowBackup", "false")
            }
            for (attr in BACKUP_ATTRS) {
                val node = app.getAttributeNodeNS(ANDROID_NS, attr) ?: app.getAttributeNode("android:$attr")
                if (node != null) app.removeAttributeNode(node)
            }
        }
    }
}

// 5. Harden Exported Components & Strip Brella Federated Learning
@Suppress("unused")
val gboardHardenComponentsBrellaPatch = patch(
    name = "Harden components and strip Brella",
    description = "Removes exported WebDebugBridgeContentProvider, Brella federated-learning training services, telemetry startup initializers, and declares android.net.http.EnableTelemetry=false (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, kveld9).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.HARDEN_COMPONENTS_BRELLA)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use

            // Strip exported WebDebugBridgeContentProvider & Brella federated training components
            for (tag in listOf("provider", "service", "receiver")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in nodes.length - 1 downTo 0) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name == WEB_DEBUG_BRIDGE_PROVIDER || name in BRELLA_COMPONENTS) {
                        el.parentNode?.removeChild(el)
                    }
                }
            }

            // Strip telemetry AppStartup initializers from InitializationProvider
            val providers = app.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val prov = providers.item(i) as? Element ?: continue
                val metas = prov.getElementsByTagName("meta-data")
                for (j in metas.length - 1 downTo 0) {
                    val meta = metas.item(j) as? Element ?: continue
                    if (meta.getAttribute("android:name") in TELEMETRY_INITIALIZERS) {
                        meta.parentNode?.removeChild(meta)
                    }
                }
            }

            // Declarative Cronet telemetry opt-out
            val existingMetas = app.getElementsByTagName("meta-data")
            var cronetMeta: Element? = null
            for (i in 0 until existingMetas.length) {
                val m = existingMetas.item(i) as? Element ?: continue
                if (m.parentNode == app && m.getAttribute("android:name") == "android.net.http.EnableTelemetry") {
                    cronetMeta = m
                    break
                }
            }
            if (cronetMeta != null) {
                cronetMeta.setAttribute("android:value", "false")
            } else {
                val meta = doc.createElement("meta-data")
                meta.setAttribute("android:name", "android.net.http.EnableTelemetry")
                meta.setAttribute("android:value", "false")
                app.appendChild(meta)
            }
        }
    }
}

// 6. Strip Unneeded Permissions & Offline Mode (Opt-In)
private val stripContactsOpt = booleanOption(
    key = "stripContacts",
    default = true,
    title = "Remove Contacts permission",
    description = "Strips READ_CONTACTS (disables contact-name suggestions).",
    required = false,
)
private val stripAudioOpt = booleanOption(
    key = "stripAudio",
    default = false,
    title = "Remove Microphone permission",
    description = "Strips RECORD_AUDIO (disables voice dictation).",
    required = false,
)
private val stripMediaOpt = booleanOption(
    key = "stripMedia",
    default = false,
    title = "Remove Photos/Media permission",
    description = "Strips READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE.",
    required = false,
)
private val stripInternetOpt = booleanOption(
    key = "stripInternetOffline",
    default = false,
    title = "Full Offline Mode (strip INTERNET)",
    description = "Removes INTERNET, ACCESS_WIFI_STATE, GET_ACCOUNTS, READ_GSERVICES and blocks cleartext traffic. Download language packs first!",
    required = false,
)

@Suppress("unused")
val gboardStripPermissionsOfflinePatch = patch(
    name = "Strip permissions and offline mode",
    description = "Opt-in manifest hardening patch removing selected privacy-sensitive permissions (Contacts, Mic, Media) or stripping INTERNET entirely for a 100% offline keyboard (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, kveld9).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)
    stripContactsOpt()
    stripAudioOpt()
    stripMediaOpt()
    stripInternetOpt()

    execute {
        markGboardFeatureApplied(GboardFeatureId.STRIP_PERMISSIONS_OFFLINE)
        val blocked = mutableSetOf<String>()
        if (stripContactsOpt.value == true) blocked += "android.permission.READ_CONTACTS"
        if (stripAudioOpt.value == true) blocked += "android.permission.RECORD_AUDIO"
        if (stripMediaOpt.value == true) {
            blocked += listOf(
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
                "android.permission.READ_EXTERNAL_STORAGE",
            )
        }
        if (stripInternetOpt.value == true) {
            blocked += listOf(
                "android.permission.INTERNET",
                "android.permission.ACCESS_WIFI_STATE",
                "android.permission.GET_ACCOUNTS",
                "com.google.android.providers.gsf.permission.READ_GSERVICES",
            )
        }
        if (blocked.isEmpty()) return@execute

        document("AndroidManifest.xml").use { doc ->
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in nodes.length - 1 downTo 0) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") in blocked) {
                        el.parentNode?.removeChild(el)
                    }
                }
            }
            if (stripInternetOpt.value == true) {
                val app = doc.getElementsByTagName("application").item(0) as? Element
                app?.setAttribute("android:usesCleartextTraffic", "false")
            }
        }
    }
}
