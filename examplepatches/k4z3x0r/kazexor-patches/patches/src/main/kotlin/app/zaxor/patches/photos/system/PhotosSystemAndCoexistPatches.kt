// patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 7 Coexistence, MicroG-RE, Account Persistence & System patches

package app.zaxor.patches.photos.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.GOOGLE_PHOTOS_LEGACY_SHA1
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.currentPhotosState
import app.zaxor.patches.photos.shared.isPhotosSubtypeOf
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosEl
import app.zaxor.patches.photos.shared.photosFieldRef
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import app.zaxor.patches.photos.shared.photosStringRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DEFAULT_CLONE_PKG = "com.google.android.apps.photos.x0r"
private const val DEFAULT_APP_LABEL = "Photos X0R"
private const val MICROG_VENDOR = "app.revanced"
private const val MICROG_PACKAGE = "$MICROG_VENDOR.android.gms"
private const val MICROG_C2DM = "$MICROG_VENDOR.android.c2dm"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val MICROG_PERMISSION_ROUTES = mapOf(
    "com.google.android.c2dm.permission.RECEIVE" to "$MICROG_C2DM.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND" to "$MICROG_C2DM.permission.SEND",
    "com.google.android.providers.gsf.permission.READ_GSERVICES" to "$MICROG_VENDOR.android.providers.gsf.permission.READ_GSERVICES",
)

private val MICROG_PUSH_ACTION_ROUTES = mapOf(
    "com.google.android.c2dm.intent.REGISTER" to "$MICROG_C2DM.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION" to "$MICROG_C2DM.intent.REGISTRATION",
    "com.google.android.c2dm.intent.RECEIVE" to "$MICROG_C2DM.intent.RECEIVE",
    "com.google.iid.TOKEN_REQUEST" to "$MICROG_VENDOR.iid.TOKEN_REQUEST",
)

private val MICROG_STRING_ROUTES = MICROG_PERMISSION_ROUTES + MICROG_PUSH_ACTION_ROUTES + mapOf(
    "com.google" to MICROG_VENDOR,
    "subscribedfeeds" to "$MICROG_VENDOR.subscribedfeeds",
    "com.google.android.gms" to MICROG_PACKAGE,
    "com.google.android.gms.auth.accounts" to "$MICROG_PACKAGE.auth.accounts",
    "com.google.android.gms.chimera" to "$MICROG_PACKAGE.chimera",
    "com.google.android.gms.fonts" to "$MICROG_PACKAGE.fonts",
    "com.google.android.gms.phenotype" to "$MICROG_PACKAGE.phenotype",
)

private val MICROG_URI_ROUTES = listOf(
    "content://com.google.android.gms.phenotype" to "content://$MICROG_PACKAGE.phenotype",
    "content://com.google.android.gsf.gservices" to "content://$MICROG_VENDOR.android.gsf.gservices",
    "content://com.google.settings" to "content://$MICROG_VENDOR.settings",
    "content://subscribedfeeds" to "content://$MICROG_VENDOR.subscribedfeeds",
)

private fun escapeSmaliString(raw: String): String = raw
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\n", "\\n")
    .replace("\r", "\\r")

private fun routePlayServicesString(value: String): String? {
    MICROG_STRING_ROUTES[value]?.let { return it }
    for ((from, to) in MICROG_URI_ROUTES) {
        if (value.startsWith(from)) return to + value.substring(from.length)
    }
    return null
}

private fun Document.allElements(tag: String): List<Element> {
    val nl = getElementsByTagName(tag)
    return (0 until nl.length).mapNotNull { nl.item(it) as? Element }
}

private fun moveOwnIdentifier(name: String, newPkg: String): String = when {
    name == PACKAGE_NAME -> newPkg
    name.startsWith("$PACKAGE_NAME.") -> newPkg + name.substring(PACKAGE_NAME.length)
    name.startsWith("com.google.android.") -> "$newPkg." + name.removePrefix("com.google.android.")
    else -> "$newPkg.$name"
}

// ---------------------------------------------------------------------------
// 1. Floating X0R Quick-Access Pill
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFloatingSettingsPillPatch = patch(
    name = "Floating X0R quick-access pill",
    description = "Shows a draggable frosted 'X0R' quick-access pill inside Google Photos with persisted coordinates (zero overlay permission).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_SETTINGS_PILL)
    }
}

// ---------------------------------------------------------------------------
// 2. Fix Selected Account Persistence (De-Vanced / ReVanced GPL-3.0 + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFixSelectedAccountPatch = patch(
    name = "Fix selected account persistence",
    description = "Prevents Google Photos from clearing the selected Google account after cold start when running under MicroG-RE (toggleable live in Photos X0R; adapted from ReVanced/De-Vanced GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FIX_SELECTED_ACCOUNT)

        // 2a. AccountValidityMonitor onResume CheckAccountTask suppressor
        var monitorHooked = false
        classDefForEach { cls ->
            if (monitorHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("AccountValidityMonitor") ||
                !cls.photosHasString("com.google.android.apps.photos.login.AccountValidityMonitor.CheckAccountTask")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) continue
                val insns = m.implementation?.instructions ?: continue
                val hasIntField = insns.any { it.photosFieldRef()?.type == "I" }
                val refsCheckTask = insns.any { insn ->
                    val s = insn.photosStringRef()
                    val r = insn.photosMethodRef()
                    (s != null && s.contains("CheckAccountTask")) ||
                        (r != null && r.definingClass.contains("CheckAccountTask"))
                }
                val callsObjVoid = insns.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.size == 1 && r.parameterTypes[0].startsWith("L")
                }
                if (hasIntField && callsObjVoid && refsCheckTask) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
                    if (mut.photosLocalRegisterCount() >= 1) {
                        val orig = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, $HOOKS_CLASS->shouldFixSelectedAccount()Z
                                move-result v0
                                if-eqz v0, :zaxor_photos_allow_acct_check
                                return-void
                            """.trimIndent(),
                            ExternalLabel("zaxor_photos_allow_acct_check", orig),
                        )
                        monitorHooked = true
                        break
                    }
                }
            }
        }

        // 2b. Frictionless eligibility fallback guard (never wipe selected account when MicroG returns unavailable)
        var frctHooked = false
        classDefForEach { cls ->
            if (frctHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("checkPlayServices") || !cls.photosHasString("ProvideFrctAccountTask")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                if (!m.photosContainsIntLiteral(-1)) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val clearIdx = insns.indexOfFirst { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("I")
                }
                if (clearIdx >= 0) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                    }
                    if (mut.photosLocalRegisterCount() >= 1) {
                        val orig = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, $HOOKS_CLASS->shouldFixSelectedAccount()Z
                                move-result v0
                                if-eqz v0, :zaxor_photos_stock_frct
                                const/4 v0, 0x1
                                return v0
                            """.trimIndent(),
                            ExternalLabel("zaxor_photos_stock_frct", orig),
                        )
                        frctHooked = true
                        break
                    }
                }
            }
        }

        if (!monitorHooked && !frctHooked) {
            throw PatchException("Photos: Could not locate AccountValidityMonitor or FrictionlessEligibility hooks.")
        }
    }
}

// ---------------------------------------------------------------------------
// 3. GmsCore / MicroG-RE Support (Opt-In for non-root Google sign-in via MicroG-RE)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosGmsCoreSupportPatch = patch(
    name = "GmsCore / MicroG-RE support",
    description = "Routes Google Play Services bindings, permissions, push actions, and certificate verification through MicroG-RE (app.revanced.android.gms) for non-root installs (adapted from bearinmindcat & ReVanced GPL-3.0).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch, photosFixSelectedAccountPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.GMSCORE_SUPPORT)

        // 3a. Manifest: MicroG-RE permissions, push actions, <queries>, and spoofed package/cert meta-data
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val app = manifest.allElements("application").single()

            for (el in manifest.allElements("*")) {
                val attrs = when (el.tagName) {
                    "permission", "uses-permission" -> listOf("android:name")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attr in attrs) {
                    val v = el.getAttribute(attr)
                    val routed = MICROG_PERMISSION_ROUTES[v] ?: continue
                    el.setAttribute(attr, routed)
                }
            }
            for (act in manifest.allElements("action")) {
                val routed = MICROG_PUSH_ACTION_ROUTES[act.getAttribute("android:name")] ?: continue
                act.setAttribute("android:name", routed)
            }

            val queries = manifest.allElements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(manifest.photosEl("package", "android:name" to MICROG_PACKAGE))
            queries.appendChild(manifest.photosEl("package", "android:name" to "app.morphe.android.gms"))

            fun putMeta(name: String, value: String) {
                val existing = manifest.allElements("meta-data").firstOrNull { it.getAttribute("android:name") == name }
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    app.appendChild(manifest.photosEl("meta-data", "android:name" to name, "android:value" to value))
                }
            }
            putMeta("$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
            putMeta("$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", GOOGLE_PHOTOS_LEGACY_SHA1)
            putMeta("$MICROG_VENDOR.MICROG_PACKAGE_NAME", MICROG_PACKAGE)
            putMeta("$MICROG_PACKAGE.MICROG_PACKAGE_NAME", MICROG_PACKAGE)
        }

        // 3b. Play Services client signature & availability checks
        val anchors = photosMethodsUsing(setOf("Unable to obtain package certificate history.", "com.google.android.gms.version"))
        val sigCheck = anchors["Unable to obtain package certificate history."]?.singleOrNull()
        if (sigCheck != null && sigCheck.method.returnType == "Z" &&
            sigCheck.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageInfo;", "Z")
        ) {
            val mut = photosMutable(sigCheck)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x1\nreturn v0")
            }
        }
        val availCheck = anchors["com.google.android.gms.version"].orEmpty().singleOrNull {
            it.method.returnType == "I" &&
                it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }
        if (availCheck != null) {
            val mut = photosMutable(availCheck)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }

    finalize {
        val holders = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.photosStringRef()?.let(::routePlayServicesString) != null
                } == true
            }
            if (hit) holders += cls.type
        }
        var rewritten = 0
        for (type in holders) {
            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val value = insn.photosStringRef() ?: continue
                    val routed = routePlayServicesString(value) ?: continue
                    val op = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "$op v$reg, \"${escapeSmaliString(routed)}\"")
                    rewritten++
                }
            }
        }
        if (rewritten < 30) {
            throw PatchException("Photos: MicroG-RE rewrote only $rewritten Play Services strings (expected >= 30).")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Install beside stock Google Photos (Side-by-Side Clone, Opt-In)
// ---------------------------------------------------------------------------
private val photosClonePackageOption = stringOption(
    key = "clonePackageName",
    default = DEFAULT_CLONE_PKG,
    title = "Clone package name",
    description = "Target Android package name for side-by-side install alongside preinstalled stock Google Photos.",
    required = true,
) { it != null && it != PACKAGE_NAME && PKG_REGEX.matches(it) }

@Suppress("unused")
val photosChangePackageNamePatch = patch(
    name = "Install beside stock Photos (Clone)",
    description = "Renames package name, all provider authorities (including Samsung media-sync and Locked Folder), permissions, task affinities, and internal DEX literals so Photos X0R installs side-by-side with system Google Photos.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosClonePackageOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CHANGE_PACKAGE_NAME)
        val runState = currentPhotosState()
        val targetPkg = (photosClonePackageOption.value ?: DEFAULT_CLONE_PKG).trim()
        if (targetPkg == PACKAGE_NAME || !PKG_REGEX.matches(targetPkg)) {
            throw PatchException("Photos: Invalid clone package name '$targetPkg'.")
        }
        runState.cloneTargetPkg = targetPkg
        val renamedMap = runState.cloneRenamedMap
        renamedMap.clear()
        renamedMap[PACKAGE_NAME] = targetPkg

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("package", targetPkg)

            // Collect and rename ALL declared permissions / permission-groups / permission-trees dynamically.
            val declaredPerms = (manifest.allElements("permission") +
                manifest.allElements("permission-group") +
                manifest.allElements("permission-tree")).mapNotNull { el ->
                el.getAttribute("android:name").takeIf { it.isNotEmpty() }
            }.toSet()
            for (p in declaredPerms) {
                renamedMap[p] = moveOwnIdentifier(p, targetPkg)
            }

            val compTags = setOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            for (el in manifest.allElements("*")) {
                val attrs = when (el.tagName) {
                    "permission", "permission-group", "permission-tree", "uses-permission", "uses-permission-sdk-23" ->
                        listOf("android:name", "android:permissionGroup")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attr in attrs) {
                    val v = el.getAttribute(attr)
                    val mapped = renamedMap[v] ?: continue
                    el.setAttribute(attr, mapped)
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity.startsWith("com.google.android.")) {
                    el.setAttribute("android:taskAffinity", moveOwnIdentifier(affinity, targetPkg))
                }
                // Qualify relative/unqualified component names before package change breaks resolution.
                val cname = el.getAttribute("android:name")
                if (el.tagName in compTags && cname.isNotEmpty()) {
                    if (cname.startsWith(".")) {
                        el.setAttribute("android:name", "$PACKAGE_NAME$cname")
                    } else if (!cname.contains('.')) {
                        el.setAttribute("android:name", "$PACKAGE_NAME.$cname")
                    }
                }
                val targetAct = el.getAttribute("android:targetActivity")
                if (targetAct.isNotEmpty()) {
                    if (targetAct.startsWith(".")) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME$targetAct")
                    } else if (!targetAct.contains('.')) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME.$targetAct")
                    }
                }
            }

            // Rename EVERY declared provider authority cleanly (trimming whitespace and preserving @string/ refs).
            val application = manifest.allElements("application").single()
            for (provider in manifest.allElements("provider").filter { it.parentNode == application }) {
                val rawAuths = provider.getAttribute("android:authorities")
                if (rawAuths.isEmpty()) continue
                val parts = rawAuths.split(';')
                val updated = parts.map { raw ->
                    val auth = raw.trim()
                    if (auth.isEmpty() || auth.startsWith("@")) {
                        auth
                    } else {
                        val moved = moveOwnIdentifier(auth, targetPkg)
                        renamedMap[auth] = moved
                        moved
                    }
                }
                provider.setAttribute("android:authorities", updated.joinToString(";"))
            }
        }
    }

    finalize {
        val runState = currentPhotosState()
        val renamedMap = runState.cloneRenamedMap
        val targetPkg = runState.cloneTargetPkg
        fun rewriteOwnString(value: String): String? {
            renamedMap[value]?.let { return it }
            if (value.startsWith("content://")) {
                val rest = value.removePrefix("content://")
                val auth = rest.substringBefore('/')
                renamedMap[auth]?.let { moved ->
                    return "content://$moved" + rest.substring(auth.length)
                }
                if (auth == PACKAGE_NAME || auth.startsWith("$PACKAGE_NAME.")) {
                    return "content://" + moveOwnIdentifier(auth, targetPkg) + rest.substring(auth.length)
                }
            }
            return null
        }

        val holders = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.photosStringRef()?.let(::rewriteOwnString) != null
                } == true
            }
            if (hit) holders += cls.type
        }
        for (type in holders) {
            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val value = insn.photosStringRef() ?: continue
                    val mapped = rewriteOwnString(value) ?: continue
                    val op = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "$op v$reg, \"${escapeSmaliString(mapped)}\"")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Custom App Name & Branding Style (Opt-In)
// ---------------------------------------------------------------------------
private val photosAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    title = "Custom application label",
    description = "Display name shown on the launcher and Android Recents.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

private val photosBrandingStyleOption = stringOption(
    key = "brandingStyle",
    default = "stock",
    values = mapOf(
        "Stock Pinwheel" to "stock",
        "Violet Pinwheel" to "violet",
        "Teal Pinwheel" to "teal",
        "Indigo Pinwheel" to "indigo",
        "Slate Pinwheel" to "slate",
        "Hand-Drawn Style" to "hand_drawn",
    ),
    title = "Custom branding style",
    description = "Optional custom branding style (violet / teal / indigo / slate pinwheel, hand-drawn style).",
    required = true,
) { it in setOf("stock", "violet", "teal", "indigo", "slate", "hand_drawn") }

@Suppress("unused")
val photosCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Customizes Google Photos' launcher display label (default: Photos X0R) and optional branding style (violet / teal / indigo / slate / hand-drawn).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosAppNameOption()
    photosBrandingStyleOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CUSTOM_APP_NAME)
        applyPhotosDefault("photos_branding_style", photosBrandingStyleOption.value ?: "stock")
        val label = (photosAppNameOption.value ?: DEFAULT_APP_LABEL).trim()
        val stockLabels = setOf("@string/photos_launchericon_label", "@string/photos_theme_google_photos")
        document("AndroidManifest.xml").use { manifest ->
            for (el in manifest.allElements("*")) {
                if (el.getAttribute("android:label") in stockLabels) {
                    el.setAttribute("android:label", label)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Disable Play Store Auto-Updates (Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisablePlayAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Suppresses Google Play in-app update checks and version upgrade nags on patched Photos X0R builds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        // Set manifest android:versionCode to Int.MAX_VALUE so Google Play never silently overwrites
        // a stock-package patched build (without blindly mutating unrelated Play Core ()Z methods).
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

// ---------------------------------------------------------------------------
// 7. CrashGuard & Redacted Diagnostic Logs
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCrashHandlerLogsPatch = patch(
    name = "CrashGuard & redacted logs",
    description = "Installs CrashGuard Safe Mode and PII-redacted diagnostic logging (automatically stripping OAuth tokens, emails, and cookies) inside Photos X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CRASH_HANDLER_LOGS)
    }
}

// ---------------------------------------------------------------------------
// 8. Google Photos Toolkit (Native Media Toolkit, WebView Bridge & Batch Export Queue)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosToolkitPatch = patch(
    name = "Google Photos toolkit",
    description = "Enables the Native Media Toolkit, local WebView Toolkit bridge, and resumable Batch Export Queue inside Photos X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_TOOLKIT)
    }
}

// ---------------------------------------------------------------------------
// 9. Phenotype Flag Manager (Curated Presets & Startup Flag Overrides)
// ---------------------------------------------------------------------------
private val photosPhenotypePresetOption = stringOption(
    key = "phenotypePreset",
    default = "none",
    values = mapOf(
        "None (Manual)" to "none",
        "Ultra Pixel (HDR & RAW)" to "ultra_pixel",
        "Modern UI (Floating Bar & Carousel)" to "modern_ui",
        "Pro Editor (Tone & Depth)" to "editor",
    ),
    title = "Initial Phenotype preset",
    description = "Curated feature flag preset applied automatically on startup (also switchable live in Photos X0R).",
    required = true,
) { it in setOf("none", "ultra_pixel", "modern_ui", "editor") }

@Suppress("unused")
val photosPhenotypeFlagManagerPatch = patch(
    name = "Phenotype flag manager",
    description = "Enables the in-app Phenotype Flag Manager, curated feature flag presets (Ultra Pixel, Modern UI, Editor), and automatic curated flag overrides on startup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosPhenotypePresetOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHENOTYPE_FLAG_MANAGER)
        applyPhotosDefault("photos_phenotype_preset", photosPhenotypePresetOption.value ?: "none")

        // Hook PhenotypeFlag.get() / boolean flag accessors when present in target APK.
        val flagAnchors = photosMethodsUsing(setOf("PhenotypeFlag"))
        val boolGetters = flagAnchors["PhenotypeFlag"].orEmpty()
            .filter {
                it.method.returnType == "Z" &&
                    it.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
            }
            .distinctBy { it.type to it.method.name }
        for (hit in boolGetters.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val isStatic = AccessFlags.STATIC.isSet(mut.accessFlags)
            val keyReg = if (isStatic) "p0" else "p1"
            val defReg = if (isStatic) "p1" else "p2"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { $keyReg, $defReg }, $HOOKS_CLASS->filterPhenotypeBool(Ljava/lang/String;Z)Z
                    move-result $defReg
                """.trimIndent(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 10. Spoof features (Pixel XL / Pixel 5 / Pixel 9 Pro XL / Auto)
// ---------------------------------------------------------------------------
private val photosSpoofProfileOption = stringOption(
    key = "spoofProfile",
    default = "auto",
    values = mapOf(
        "Auto (Pixel XL Unlimited Original)" to "auto",
        "Pixel XL (Unlimited Original Quality)" to "pixel_xl",
        "Pixel 5 (Unlimited Storage Saver)" to "pixel_5",
        "Pixel 9 Pro XL (Latest Pixel Features)" to "pixel_9_pro_xl",
    ),
    title = "Pixel spoof profile",
    description = "Device profile spoofed for Google Photos backup & Pixel features (also switchable live in Photos X0R).",
    required = true,
) { it in setOf("auto", "pixel_xl", "pixel_5", "pixel_9_pro_xl") }

private val SPOOFED_BUILD_FIELD_HELPERS = mapOf(
    "MANUFACTURER" to "spoofBuildManufacturer",
    "BRAND" to "spoofBuildBrand",
    "MODEL" to "spoofBuildModel",
    "DEVICE" to "spoofBuildDevice",
    "PRODUCT" to "spoofBuildProduct",
    "FINGERPRINT" to "spoofBuildFingerprint",
)

@Suppress("unused")
val photosSpoofFeaturesPatch = patch(
    name = "Spoof features",
    description = "Spoofs a Pixel XL / Pixel 5 / Auto device identity and system features for unlimited Google Photos backup, working standalone with Auto profile selection.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosSpoofProfileOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SPOOF_FEATURES)
        applyPhotosDefault("photos_spoof_profile", photosSpoofProfileOption.value ?: "auto")

        // 10a. Hook PackageManager.hasSystemFeature(String) & (String, int)
        val pmClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.photosMethodRef() ?: return@any false
                    r.name == "hasSystemFeature" && r.returnType == "Z" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/content/pm/PackageManager;")
                } == true
            }
            if (hit) pmClasses += cls.type
        }
        for (clsType in pmClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.photosMethodRef() ?: continue
                    if (r.name != "hasSystemFeature" || r.returnType != "Z") continue
                    if (!isPhotosSubtypeOf(r.definingClass, "Landroid/content/pm/PackageManager;")) continue
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val sig = when (params) {
                        listOf("Ljava/lang/String;") ->
                            "$HOOKS_CLASS->filterHasSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z"
                        listOf("Ljava/lang/String;", "I") ->
                            "$HOOKS_CLASS->filterHasSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Z"
                        else -> null
                    } ?: continue
                    val op = if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) "invoke-static/range" else "invoke-static"
                    val regs = when (insn) {
                        is FiveRegisterInstruction -> {
                            val list = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                                .take(insn.registerCount)
                            "{ ${list.joinToString(", ") { "v$it" }} }"
                        }
                        is RegisterRangeInstruction -> {
                            val start = insn.startRegister
                            "{ v$start .. v${start + insn.registerCount - 1} }"
                        }
                        else -> continue
                    }
                    m.replaceInstruction(i, "$op $regs, $sig")
                }
            }
        }

        // 10b. Hook android.os.Build field reads (MANUFACTURER, BRAND, MODEL, DEVICE, PRODUCT, FINGERPRINT)
        val buildClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.SGET_OBJECT) return@any false
                    val f = insn.photosFieldRef() ?: return@any false
                    f.definingClass == "Landroid/os/Build;" && f.name in SPOOFED_BUILD_FIELD_HELPERS
                } == true
            }
            if (hit) buildClasses += cls.type
        }
        for (clsType in buildClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.SGET_OBJECT) continue
                    val f = insn.photosFieldRef() ?: continue
                    if (f.definingClass != "Landroid/os/Build;") continue
                    val helper = SPOOFED_BUILD_FIELD_HELPERS[f.name] ?: continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    // Zero-scratch 1-arg call: never clobbers live local registers (fixes ART VerifyError in aab.r / bxiy.a)
                    m.addInstructions(
                        i + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$helper(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 11-13. Wave P Headphone Auto-Pause, Metered Backup Reminder & Thermal Governor
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHeadphoneAutopausePatch = patch(
    name = "Headphone disconnect auto-pause",
    description = "Listens for ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses video playback cleanly when headphones disconnect.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HEADPHONE_AUTOPAUSE)
    }
}

@Suppress("unused")
val photosMeteredBackupReminderPatch = patch(
    name = "Metered cellular backup reminder",
    description = "Detects active metered cellular connections on startup and surfaces a once-per-session reminder so large video backups never unexpectedly burn mobile data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.METERED_BACKUP_REMINDER)
    }
}

@Suppress("unused")
val photosThermalBatteryGovernorPatch = patch(
    name = "Thermal & low-battery refresh governor",
    description = "Automatically steps down 120Hz display negotiation to system default when thermal status reaches moderate+ (API 29+) or unplugged battery drops to 15%.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.THERMAL_BATTERY_GOVERNOR)
    }
}
