// patches/src/main/kotlin/app/zaxor/patches/capcut/system/CapCutSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 System, Diagnostics & Coexistence Patches (2 Eligible Upstream + 7 Original)

package app.zaxor.patches.capcut.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SYSTEM
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.HOOKS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.SIGNATURE_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.applyCapCutDefault
import app.zaxor.patches.capcut.shared.capcutFieldRef
import app.zaxor.patches.capcut.shared.capcutInvokeArgs
import app.zaxor.patches.capcut.shared.capcutLocalRegisterCount
import app.zaxor.patches.capcut.shared.capcutMethodRef
import app.zaxor.patches.capcut.shared.capcutStringRef
import app.zaxor.patches.capcut.shared.ensureCapCutStartActivityWrapped
import app.zaxor.patches.capcut.shared.getCapCutOriginalVersionCode
import app.zaxor.patches.capcut.shared.hookCapCutEarlyReturnFalse
import app.zaxor.patches.capcut.shared.hookCapCutEarlyReturnVoid
import app.zaxor.patches.capcut.shared.isCapCutSubtypeOf
import app.zaxor.patches.capcut.shared.isPatchableBytecode
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import app.zaxor.patches.capcut.shared.setCapCutOriginalVersionCode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val PACKAGE_INFO_DESC = "Landroid/content/pm/PackageInfo;"
private const val DEFAULT_CLONE_PKG = "com.lemon.lvoverseas.x0r"
private const val DEFAULT_APP_LABEL = "CapCut X0R"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

// ---------------------------------------------------------------------------
// 0. Scope Clone Deep Links (Prevents side-by-side 'Open with: CapCut X0R / CapCut' chooser loop)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutScopeCloneDeeplinksPatch = patch(
    name = "Scope internal deep links to own package",
    description = "Scopes unpackaged internal capcut:// Activity intents to this app's package ID so side-by-side CapCut X0R never pops Android's 'Open with' resolver.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.SCOPE_CLONE_DEEPLINKS)
        if (ensureCapCutStartActivityWrapped() == 0) {
            throw PatchException("CapCut: Could not locate Context.startActivity or Activity.startActivityForResult call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 1. Suppress Forced Update Popups (Chiggi — dynamic VersionUpdateService lookup, zero hardcoded "a")
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutSuppressForcedUpdatePopupsPatch = patch(
    name = "Suppress forced update popups",
    description = "Prevents server-driven forced update dialogs inside VersionUpdateService from interrupting editing sessions (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.SUPPRESS_FORCED_UPDATE_POPUPS)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.endsWith("/VersionUpdateService;")) {
                val mut = mutableClassDefBy(cls.type)
                for (m in mut.methods) {
                    if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.isPatchableBytecode()) {
                        if (hookCapCutEarlyReturnFalse(m, "shouldSuppressForcedUpdate")) hooked++
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("CapCut: Could not locate VersionUpdateService boolean update gate.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2, 3, 4. Floating Pill + CrashGuard + Draft Crash Recovery Notice
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutFloatingSettingsPillPatch = patch(
    name = "Floating X0R quick-access pill",
    description = "Displays a draggable Cyan-Obsidian X0R pill with saved position and edge-snap (zero overlay permission, auto-hides inside Editor/Export).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.FLOATING_SETTINGS_PILL) }
}

@Suppress("unused")
val capcutCrashHandlerLogsPatch = patch(
    name = "Global crash handler & redacted logs",
    description = "Installs non-root CrashGuard UncaughtExceptionHandler + API 30+ ApplicationExitInfo recovery with automatic Safe Mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CRASH_HANDLER_LOGS) }
}

@Suppress("unused")
val capcutDraftCrashRecoveryNoticePatch = patch(
    name = "Draft crash recovery notice",
    description = "Tracks active editing sessions and displays an immediate recovery banner after an abnormal termination.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DRAFT_CRASH_RECOVERY_NOTICE) }
}

// ---------------------------------------------------------------------------
// 5. Disable Play Store Auto-Updates (Opt-In OFF — Int.MAX_VALUE + real PackageInfo restoration)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutDisablePlayAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest versionCode to Int.MAX_VALUE so Google Play does not overwrite CapCut X0R, while restoring the real versionCode on in-app PackageInfo queries.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        val originalVc = document("AndroidManifest.xml").use { manifest ->
            val raw = manifest.documentElement?.getAttribute("android:versionCode").orEmpty()
            raw.toIntOrNull()
                ?: throw PatchException("CapCut: Invalid android:versionCode '$raw' in AndroidManifest.xml.")
        }
        setCapCutOriginalVersionCode(originalVc)
        applyCapCutDefault("capcut_real_version_code", originalVc.toString())
    }

    finalize {
        val originalVersionCode = getCapCutOriginalVersionCode()
        if (originalVersionCode <= 0) {
            throw PatchException("CapCut: Original versionCode was not captured.")
        }
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                    when (insn.opcode) {
                        Opcode.IGET -> {
                            val f = insn.capcutFieldRef()
                            f?.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I"
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val r = insn.capcutMethodRef()
                            r?.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                                r.parameterTypes.isEmpty() && r.returnType == "J"
                        }
                        else -> false
                    }
                } == true
            }
            if (hit) targetTypes += cls.type
        }

        for (type in targetTypes) {
            val cls = mutableClassDefBy(type)
            for (m in cls.methods) {
                if (!m.isPatchableBytecode()) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode == Opcode.IGET) {
                        val f = insn.capcutFieldRef() ?: continue
                        if (f.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I") {
                            val two = insn as? TwoRegisterInstruction ?: continue
                            if (two.registerA <= 255) {
                                m.addInstruction(idx + 1, "move-result v${two.registerA}")
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v${two.registerB} .. v${two.registerB} }, $PRIVACY_BRIDGE_CLASS->getSpoofedVersionCode($PACKAGE_INFO_DESC)I",
                                )
                            }
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val r = insn.capcutMethodRef() ?: continue
                        if (r.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                            r.parameterTypes.isEmpty() && r.returnType == "J" &&
                            insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
                        ) {
                            val objReg = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> continue
                            }
                            m.replaceInstruction(
                                idx,
                                "invoke-static/range { v$objReg .. v$objReg }, $PRIVACY_BRIDGE_CLASS->getSpoofedLongVersionCode($PACKAGE_INFO_DESC)J",
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Custom Launcher App Name (Opt-In OFF)
// ---------------------------------------------------------------------------
private val capcutCustomAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    values = mapOf("CapCut X0R (Default)" to DEFAULT_APP_LABEL),
    title = "Launcher app name",
    description = "Custom display label shown in Android launcher.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val capcutCustomLauncherAppNamePatch = patch(
    name = "Custom launcher app name",
    description = "Renames CapCut's launcher display label (e.g. 'CapCut X0R').",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    capcutCustomAppNameOption()

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_LAUNCHER_APP_NAME)
        val label = capcutCustomAppNameOption.value?.trim().orEmpty()
        if (label.isEmpty()) throw PatchException("CapCut: Custom app name must not be blank.")
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("CapCut: AndroidManifest.xml missing <application>.")
            val oldLabel = app.getAttribute("android:label")
            app.setAttribute("android:label", label)
            if (oldLabel.isNotEmpty()) {
                for (tag in listOf("activity", "activity-alias")) {
                    val nodes = app.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        if (el.getAttribute("android:label") == oldLabel) {
                            el.setAttribute("android:label", label)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Change Package Name — Side-by-Side Coexistence Clone (Opt-In OFF, runs in finalize)
// ---------------------------------------------------------------------------
private val capcutClonePkgOption = stringOption(
    key = "packageName",
    default = DEFAULT_CLONE_PKG,
    values = mapOf("CapCut X0R (Default)" to DEFAULT_CLONE_PKG),
    title = "Package name",
    description = "Target Android package ID so CapCut X0R installs side-by-side next to stock CapCut.",
    required = true,
) {
    it != null && it.length <= 150 && PKG_REGEX.matches(it) &&
        !it.startsWith("android.") &&
        !it.startsWith("com.android.") &&
        !it.startsWith("com.google.android.")
}

private val capcutCloneAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    values = mapOf("CapCut X0R (Default)" to DEFAULT_APP_LABEL),
    title = "App name",
    description = "Launcher display label for the side-by-side CapCut clone.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val capcutChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side install)",
    description = "Renames CapCut's package ID, custom permissions, and ContentProvider authorities so CapCut X0R installs cleanly alongside stock CapCut (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SYSTEM)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    capcutClonePkgOption()
    capcutCloneAppNameOption()

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CHANGE_PACKAGE_NAME)
    }

    finalize {
        val newPkg = capcutClonePkgOption.value?.trim().orEmpty()
        val appName = capcutCloneAppNameOption.value?.trim().orEmpty()
        if (!PKG_REGEX.matches(newPkg)) {
            throw PatchException("CapCut: Invalid package name '$newPkg'.")
        }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("CapCut: AndroidManifest.xml missing <manifest> root.")
            val oldPkg = root.getAttribute("package")
            if (oldPkg.isBlank() || oldPkg == newPkg) {
                throw PatchException("CapCut: New package name must differ from '$oldPkg'.")
            }

            fun renamed(value: String): String = when {
                value == oldPkg -> newPkg
                value.startsWith("$oldPkg.") -> newPkg + value.removePrefix(oldPkg)
                value.startsWith("$oldPkg:") -> newPkg + value.removePrefix(oldPkg)
                else -> value
            }

            fun renamedAuthority(raw: String): String {
                val value = raw.trim()
                return when {
                    value.isEmpty() -> value
                    value == oldPkg || value.startsWith("$oldPkg.") -> renamed(value)
                    else -> "$newPkg.$value"
                }
            }

            fun expandRelativeClass(value: String): String = when {
                value.isEmpty() -> value
                value.startsWith(".") -> oldPkg + value
                !value.contains('.') -> "$oldPkg.$value"
                else -> value
            }

            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("CapCut: AndroidManifest.xml missing <application>.")

            // Expand relative class names before renaming package
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val clsName = el.getAttribute("android:name")
                    if (clsName.isNotEmpty() && (clsName.startsWith(".") || !clsName.contains('.'))) {
                        el.setAttribute("android:name", expandRelativeClass(clsName))
                    }
                    if (tag == "activity-alias") {
                        val tgt = el.getAttribute("android:targetActivity")
                        if (tgt.isNotEmpty() && (tgt.startsWith(".") || !tgt.contains('.'))) {
                            el.setAttribute("android:targetActivity", expandRelativeClass(tgt))
                        }
                    }
                }
            }

            root.setAttribute("package", newPkg)

            val declaredPerms = mutableSetOf<String>()
            for (tag in listOf("permission", "permission-group", "permission-tree")) {
                val permNodes = manifest.getElementsByTagName(tag)
                for (i in 0 until permNodes.length) {
                    val pName = (permNodes.item(i) as? Element)?.getAttribute("android:name").orEmpty()
                    if (pName.isNotEmpty() && !pName.startsWith("android.permission.")) {
                        declaredPerms += pName
                    }
                }
            }

            val authorityStrings = mutableSetOf<String>()
            val providers = application.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as? Element ?: continue
                val authorities = provider.getAttribute("android:authorities")
                when {
                    authorities.isEmpty() -> Unit
                    authorities.startsWith("@string/") -> authorityStrings += authorities.removePrefix("@string/")
                    else -> provider.setAttribute(
                        "android:authorities",
                        authorities.split(';').joinToString(";") { renamedAuthority(it) },
                    )
                }
            }

            if (authorityStrings.isNotEmpty()) {
                document("res/values/strings.xml").use { strings ->
                    val stringNodes = strings.getElementsByTagName("string")
                    for (i in 0 until stringNodes.length) {
                        val el = stringNodes.item(i) as? Element ?: continue
                        if (el.getAttribute("name") in authorityStrings) {
                            el.textContent = el.textContent.split(';').joinToString(";") { renamedAuthority(it) }
                        }
                    }
                }
            }

            val permAttrs = listOf(
                "android:name", "android:permission", "android:permissionGroup",
                "android:readPermission", "android:writePermission",
            )
            val pkgAttrs = listOf("android:taskAffinity", "android:targetPackage", "android:process")
            val allEls = manifest.getElementsByTagName("*")
            for (i in 0 until allEls.length) {
                val el = allEls.item(i) as? Element ?: continue
                for (attr in permAttrs) {
                    val v = el.getAttribute(attr)
                    val isUsesPerm = (el.tagName == "uses-permission" || el.tagName == "uses-permission-sdk-23") && attr == "android:name"
                    if (v in declaredPerms || (isUsesPerm && v.startsWith("$oldPkg."))) {
                        el.setAttribute(attr, renamedAuthority(v))
                    }
                }
                for (attr in pkgAttrs) {
                    val v = el.getAttribute(attr)
                    if (v == oldPkg || v.startsWith("$oldPkg.") || v.startsWith("$oldPkg:")) {
                        el.setAttribute(attr, renamed(v))
                    }
                }
                val targetProcs = el.getAttribute("android:targetProcesses")
                if (targetProcs.isNotEmpty() && targetProcs.contains(oldPkg)) {
                    val rewrittenProcs = targetProcs.split(',').joinToString(",") { tok -> renamed(tok.trim()) }
                    if (rewrittenProcs != targetProcs) {
                        el.setAttribute("android:targetProcesses", rewrittenProcs)
                    }
                }
                if (el.tagName == "action") {
                    val act = el.getAttribute("android:name")
                    if (act.startsWith("$oldPkg.")) {
                        el.setAttribute("android:name", renamed(act))
                    }
                }
                if (el.tagName == "category") {
                    val cat = el.getAttribute("android:name")
                    if (cat == oldPkg || cat.startsWith("$oldPkg.")) {
                        el.setAttribute("android:name", renamed(cat))
                    }
                }
                if (el.tagName == "data") {
                    val scheme = el.getAttribute("android:scheme")
                    if (scheme == oldPkg) {
                        el.setAttribute("android:scheme", newPkg)
                    }
                    val host = el.getAttribute("android:host")
                    if (host == "cct.$oldPkg") {
                        el.setAttribute("android:host", "cct.$newPkg")
                    }
                }
            }

            if (appName.isNotEmpty()) {
                val oldLabel = application.getAttribute("android:label")
                if (oldLabel.isEmpty() || oldLabel.startsWith("@string/") || oldLabel == "CapCut") {
                    application.setAttribute("android:label", appName)
                    if (oldLabel.isNotEmpty()) {
                        for (tag in listOf("activity", "activity-alias")) {
                            val comps = application.getElementsByTagName(tag)
                            for (i in 0 until comps.length) {
                                val comp = comps.item(i) as? Element ?: continue
                                if (comp.getAttribute("android:label") == oldLabel) {
                                    comp.setAttribute("android:label", appName)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
