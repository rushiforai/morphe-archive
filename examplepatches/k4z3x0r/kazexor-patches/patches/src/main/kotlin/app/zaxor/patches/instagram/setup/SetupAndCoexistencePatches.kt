// patches/src/main/kotlin/app/zaxor/patches/instagram/setup/SetupAndCoexistencePatches.kt
// Kotlin / Morphe Patcher 2.7 / 7 Setup, Integrity, Coexistence & Clone patches for Instagram X0R

package app.zaxor.patches.instagram.setup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETUP
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.FRAGMENT_ACTIVITY
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.PACKAGE_NAME
import app.zaxor.patches.instagram.shared.InstagramConstants.SIGNATURE_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igEnsureMetaData
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igManifestApplication
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// ── 1. Install Beside Meta Apps ──────────────────────────────────────────────

private val META_SIG_PERMS = mapOf(
    "com.facebook.permission.prod.FB_APP_COMMUNICATION" to "app.zaxor.ig.permission.FB_APP_COMMUNICATION",
    "com.facebook.receiver.permission.ACCESS" to "app.zaxor.ig.permission.RECEIVER_ACCESS",
    ".permission.RECEIVE_ADM_MESSAGE" to "app.zaxor.ig.permission.RECEIVE_ADM_MESSAGE",
    "com.instagram.android.permission.RECEIVE_ADM_MESSAGE" to "app.zaxor.ig.permission.RECEIVE_ADM_MESSAGE",
)

private val installBesideMetaManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement ?: return@use
            for (tag in listOf("permission", "uses-permission")) {
                val nodes = root.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val mapped = META_SIG_PERMS[el.getAttribute("android:name")]
                    if (mapped != null) el.setAttribute("android:name", mapped)
                }
            }
            val app = doc.igManifestApplication()
            for (tag in listOf("activity", "service", "receiver", "provider")) {
                val nodes = app.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val mapped = META_SIG_PERMS[el.getAttribute("android:permission")]
                    if (mapped != null) el.setAttribute("android:permission", mapped)
                }
            }
        }
    }
}

@Suppress("unused")
val installBesideMetaAppsPatch = bytecodePatch(
    name = "Install beside Meta apps",
    description = "Namespaces shared Meta signature permissions so patched Instagram installs cleanly alongside Messenger, Facebook, and Threads. [Build-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(installBesideMetaManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.INSTALL_BESIDE_META_APPS)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        it.igStringRef() in META_SIG_PERMS
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val mapped = ins.igStringRef()?.let(META_SIG_PERMS::get) ?: return@forEachIndexed
                        val reg = (ins as OneRegisterInstruction).registerA
                        val op = if (ins.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                        m.replaceInstruction(idx, "$op v$reg, \"$mapped\"")
                    }
                }
            }
        }
    }
}

// ── 2. Restore Trust on Re-Signed Builds (Own-Cert-Only Hardened) ────────────

@Suppress("unused")
val restoreTrustPatch = bytecodePatch(
    name = "Restore trust on re-signed builds",
    description = "Lets Instagram's internal signing checks and deep links pass strictly for this APK's own signing certificate without trusting third-party apps. [Build-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(installBesideMetaAppsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.RESTORE_TRUST)
        ensureWaitingForStringsLabelSafe()

        val keyHashClassFp = Fingerprint(
            name = "<init>",
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(string("Invalid SHA256 key hash", StringComparisonType.CONTAINS)),
        )
        val keyHashType = keyHashClassFp.classDefOrNull?.type
            ?: throw PatchException("Restore trust: KeyHash class anchor not found")

        // 1) Allowlist membership check: static boolean(KeyHash)
        val allowlistCheck = Fingerprint(
            returnType = "Z",
            parameters = listOf(keyHashType),
            custom = { m, _ -> AccessFlags.STATIC.isSet(m.accessFlags) },
        ).method
        if (allowlistCheck.igLocalCount() >= 1) {
            val reg = allowlistCheck.igParamVReg(0)
            allowlistCheck.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$reg
                    invoke-static { v0 }, $SIGNATURE_CLASS->isOwnCertificate(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :ig_orig_allow
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("ig_orig_allow", allowlistCheck.getInstruction(0)),
            )
        }

        // 2) Family-app scope trust check (446+ instance (CallerIdentity, Z) or legacy static (KeyHash, KeyHash, Z))
        val legacyScope = Fingerprint(
            returnType = "Z",
            parameters = listOf(keyHashType, keyHashType, "Z"),
            custom = { m, _ -> AccessFlags.STATIC.isSet(m.accessFlags) },
        ).methodOrNull

        if (legacyScope != null && legacyScope.igLocalCount() >= 2) {
            val reg0 = legacyScope.igParamVReg(0)
            val reg1 = legacyScope.igParamVReg(1)
            legacyScope.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$reg0
                    move-object/from16 v1, v$reg1
                    invoke-static { v0, v1 }, $SIGNATURE_CLASS->areBothOwnCertificate(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :ig_orig_scope
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("ig_orig_scope", legacyScope.getInstruction(0)),
            )
        } else {
            val modernScope = Fingerprint(
                returnType = "Z",
                custom = { m, _ ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[1].toString() == "Z" &&
                        m.implementation?.instructions?.any {
                            val r = it.igMethodRef()
                            r != null && r.parameterTypes.isEmpty() &&
                                r.returnType == keyHashType && r.definingClass == m.parameterTypes[0].toString()
                        } == true
                },
            ).methodOrNull
            if (modernScope != null && modernScope.igLocalCount() >= 1) {
                val getterInsn = modernScope.instructions.first {
                    val r = it.igMethodRef()
                    r != null && r.parameterTypes.isEmpty() &&
                        r.returnType == keyHashType && r.definingClass == modernScope.parameterTypes[0].toString()
                }
                val getter = getterInsn.igMethodRef()!!
                val invokeOp = if (getterInsn.opcode == Opcode.INVOKE_INTERFACE || getterInsn.opcode == Opcode.INVOKE_INTERFACE_RANGE) {
                    "invoke-interface"
                } else {
                    "invoke-virtual"
                }
                val callerVReg = modernScope.igParamVReg(0)
                modernScope.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, v$callerVReg
                        if-eqz v0, :ig_orig_scope
                        $invokeOp { v0 }, $getter
                        move-result-object v0
                        invoke-static { v0 }, $SIGNATURE_CLASS->isOwnCertificate(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_scope
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_scope", modernScope.getInstruction(0)),
                )
            }
        }
    }
}

// ── 3. Remove Build Expired Popup ────────────────────────────────────────────

@Suppress("unused")
val removeBuildExpiredPopupPatch = bytecodePatch(
    name = "Remove build expired popup",
    description = "Suppresses build-age lockout dialogs and expiration warnings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REMOVE_BUILD_EXPIRED_POPUP)
        app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook()

        // Verified IG 457 build-expired lockout dialog handler: (FragmentActivity, L*)V loading "lockout_active"
        val lockoutFp = Fingerprint(
            returnType = "V",
            parameters = listOf(FRAGMENT_ACTIVITY, "L"),
            custom = { m, _ -> m.igLoadsString("lockout_active") },
        )
        lockoutFp.methodOrNull?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldBypassBuildExpiry")

        // Fallback snooze manager constructor (supports pooled strings on 457+)
        val snoozeFp = Fingerprint(
            name = "<init>",
            custom = { m, _ ->
                m.parameterTypes.size >= 10 && m.parameterTypes[9].toString() == "I" &&
                    m.igLoadsString("snooze_expiration_lockout_manager")
            },
        )
        snoozeFp.methodOrNull?.apply {
            if (igLocalCount() >= 1) {
                val ageParamP = igParamPReg(9)
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $NETWORK_FEED_CLASS->shouldBypassBuildExpiry()Z
                        move-result v0
                        if-eqz v0, :ig_orig_age
                        const/4 v0, 0x1
                        move/16 p$ageParamP, v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_age", getInstruction(0)),
                )
            }
        }
    }
}

// ── 4. Disable Play Store Auto-Updates (Opt-In) ──────────────────────────────

private val bumpVersionCodeManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement?.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

@Suppress("unused")
val disablePlayAutoUpdatesPatch = bytecodePatch(
    name = "Disable Play Store auto-updates",
    description = "Raises manifest versionCode to Int.MAX_VALUE while spoofing internal PackageInfo version reads back to the original code so Play Store never overwrites your patched build. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch, bumpVersionCodeManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        val origCode = packageMetadata.versionCode
        // Bake originalVersionCode directly into InstagramSignature.getOriginalVersionCode()J stub
        // (zero register clobbering inside InstagramAppShell.onCreate)
        mutableClassDefByOrNull(SIGNATURE_CLASS)?.methods
            ?.firstOrNull { it.name == "getOriginalVersionCode" && it.parameterTypes.isEmpty() && it.returnType == "J" }
            ?.addInstructions(
                0,
                """
                    const-wide v0, ${origCode}L
                    return-wide v0
                """.trimIndent(),
            )
        // Redirect PackageInfo.versionCode IGET reads & getLongVersionCode() calls safely
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.IGET && ins.igFieldRef()?.let {
                        it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "versionCode"
                    } == true) ||
                        ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && ins.igMethodRef()?.let {
                            it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "getLongVersionCode"
                        } == true)
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                for (i in code.indices.reversed()) {
                    val ins = code[i]
                    if (ins.opcode == Opcode.IGET && ins.igFieldRef()?.let {
                            it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "versionCode"
                        } == true
                    ) {
                        val tr = ins as TwoRegisterInstruction
                        m.replaceInstruction(
                            i,
                            "invoke-static/range { v${tr.registerB} .. v${tr.registerB} }, $SIGNATURE_CLASS->spoofVersionCodeIfSelf(Landroid/content/pm/PackageInfo;)I",
                        )
                        m.addInstructions(i + 1, "move-result v${tr.registerA}")
                    } else if ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && ins.igMethodRef()?.let {
                            it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "getLongVersionCode"
                        } == true
                    ) {
                        val range = ins.opcode.name.endsWith("_RANGE")
                        val reg = when (ins) {
                            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> ins.registerC
                            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> ins.startRegister
                            else -> continue
                        }
                        m.replaceInstruction(
                            i,
                            "invoke-static${if (range) "/range" else ""} { v$reg${if (range) " .. v$reg" else ""} }, $SIGNATURE_CLASS->spoofLongVersionCodeIfSelf(Landroid/content/pm/PackageInfo;)J",
                        )
                    }
                }
            }
        }
    }
}

// ── 5. Clone Instagram (Side-by-Side Install, Opt-In) ────────────────────────

private val clonePackageOption = stringOption(
    key = "clonePackageName",
    default = "com.instagram.x0r",
    title = "Clone package name",
    description = "Package name for side-by-side Instagram installation.",
    required = true,
) { it != null && it.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")) && it != PACKAGE_NAME }

private fun igIsValidAppName(name: String?): Boolean {
    val t = name?.trim() ?: return false
    return t.isNotEmpty() && t.length <= 60 && t[0] != '@' && t[0] != '?'
}

private fun igEscapeAndroidXmlString(raw: String): String {
    val sb = StringBuilder(raw.length + 8)
    for (i in raw.indices) {
        when (val ch = raw[i]) {
            '\\' -> sb.append("\\\\")
            '"' -> sb.append("\\\"")
            '\'' -> sb.append("\\'")
            '\n' -> sb.append("\\n")
            '\t' -> sb.append("\\t")
            '@', '?' -> {
                if (i == 0) sb.append('\\')
                sb.append(ch)
            }
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private val cloneAppNameOption = stringOption(
    key = "cloneAppName",
    default = "Instagram X0R",
    title = "Clone app label",
    description = "Launcher display name for the cloned Instagram app.",
    required = true,
) { igIsValidAppName(it) }

private const val X0R_APP_NAME_RES = "@string/x0r_app_name"

/**
 * Writes or updates {@code <string name="x0r_app_name" formatted="false">} in {@code res/values/strings.xml} so
 * {@code android:label="@string/x0r_app_name"} keeps {@code ApplicationInfo.labelRes != 0}.
 * Fixes GitHub Issue #15 ({@code Resources$NotFoundException} in {@code WaitingForStringsActivity.onCreate}
 * when a literal string label zeroes {@code labelRes}).
 */
private fun igUpsertAppNameString(label: String) {
    val escaped = igEscapeAndroidXmlString(label.trim())
    document("res/values/strings.xml").use { strings ->
        val resources = strings.getElementsByTagName("resources").item(0) as? Element ?: return@use
        val existing = strings.getElementsByTagName("string")
        for (i in 0 until existing.length) {
            val el = existing.item(i) as? Element ?: continue
            if (el.getAttribute("name") == "x0r_app_name") {
                el.setAttribute("formatted", "false")
                el.textContent = escaped
                return@use
            }
        }
        val el = strings.createElement("string")
        el.setAttribute("name", "x0r_app_name")
        el.setAttribute("formatted", "false")
        el.textContent = escaped
        resources.appendChild(el)
    }
}

/**
 * Belt-and-suspenders bytecode guard for {@code WaitingForStringsActivity.onCreate}:
 * redirects {@code getBaseContext().getString(appInfo.labelRes)} to {@code safeGetAppLabel(Context, int)}
 * so a zero or missing {@code labelRes} can never throw {@code Resources$NotFoundException} on non-English devices.
 */
private fun ensureWaitingForStringsLabelSafe() {
    val waitingCls = mutableClassDefByOrNull(
        "Lcom/instagram/common/resources/downloadable/impl/WaitingForStringsActivity;",
    ) ?: return
    val onCreate = waitingCls.methods.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.map(Any::toString) == listOf("Landroid/os/Bundle;") &&
            it.implementation != null
    } ?: return
    val code = onCreate.instructions.toList()
    for (i in code.indices) {
        val f = code[i].igFieldRef()
        if (code[i].opcode == Opcode.IGET && f?.name == "labelRes" && f.type == "I") {
            val resReg = (code[i] as TwoRegisterInstruction).registerA
            val callIdx = (i + 1 until minOf(code.size, i + 5)).firstOrNull { j ->
                val mr = code[j].igMethodRef()
                (code[j].opcode == Opcode.INVOKE_VIRTUAL || code[j].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    mr?.definingClass == "Landroid/content/Context;" &&
                    mr.name == "getString" &&
                    mr.parameterTypes.map(Any::toString) == listOf("I") &&
                    mr.returnType == "Ljava/lang/String;" &&
                    code[j].igArgRegs().let { args -> args.size == 2 && args[1] == resReg }
            }
            if (callIdx != null) {
                val args = code[callIdx].igArgRegs()
                val ctxReg = args[0]
                if (ctxReg < 16 && resReg < 16) {
                    onCreate.replaceInstruction(
                        callIdx,
                        "invoke-static { v$ctxReg, v$resReg }, $APPEARANCE_CLASS->safeGetAppLabel(Landroid/content/Context;I)Ljava/lang/String;",
                    )
                }
                break
            }
        }
    }
}

private val cloneManifestResourcePatch = resourcePatch {
    execute {
        val newPkg = clonePackageOption.value ?: "com.instagram.x0r"
        val newLabel = cloneAppNameOption.value ?: "Instagram X0R"
        igUpsertAppNameString(newLabel)
        fun remapPerm(name: String): String {
            val base = META_SIG_PERMS[name] ?: name
            return when {
                base.startsWith(PACKAGE_NAME) -> newPkg + base.removePrefix(PACKAGE_NAME)
                base.startsWith("app.zaxor.ig.permission.") -> "$newPkg.permission." + base.removePrefix("app.zaxor.ig.permission.")
                else -> base
            }
        }
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement ?: return@use
            val app = doc.igManifestApplication()
            // Expand all relative .Component names to fully qualified com.instagram.android.* BEFORE changing package
            for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = app.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val compName = el.getAttribute("android:name")
                    if (compName.startsWith(".")) {
                        el.setAttribute("android:name", PACKAGE_NAME + compName)
                    }
                    val targetAct = el.getAttribute("android:targetActivity")
                    if (targetAct.startsWith(".")) {
                        el.setAttribute("android:targetActivity", PACKAGE_NAME + targetAct)
                    }
                    val perm = el.getAttribute("android:permission")
                    val mappedPerm = remapPerm(perm)
                    if (mappedPerm != perm) {
                        el.setAttribute("android:permission", mappedPerm)
                    }
                }
            }
            val appClass = app.getAttribute("android:name")
            if (appClass.startsWith(".")) {
                app.setAttribute("android:name", PACKAGE_NAME + appClass)
            }
            root.setAttribute("package", newPkg)
            for (tag in listOf("permission", "uses-permission")) {
                val nodes = root.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val n = el.getAttribute("android:name")
                    val mapped = remapPerm(n)
                    if (mapped != n) {
                        el.setAttribute("android:name", mapped)
                    }
                }
            }
            app.setAttribute("android:label", X0R_APP_NAME_RES)
            val providers = app.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val el = providers.item(i) as? Element ?: continue
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        when {
                            seg.contains(PACKAGE_NAME) -> seg.replace(PACKAGE_NAME, newPkg)
                            seg.startsWith("$newPkg.") -> seg
                            else -> "$newPkg.clone.$seg"
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
            }
        }
    }
}

@Suppress("unused")
val cloneInstagramPatch = bytecodePatch(
    name = "Clone Instagram side-by-side",
    description = "Renames package, all provider authorities, permissions, and safe package literals so Instagram X0R installs independently alongside stock Instagram. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch, cloneManifestResourcePatch)
    extendWith(EXTENSION_FILE)
    clonePackageOption()
    cloneAppNameOption()

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CLONE_INSTAGRAM)
    }

    finalize {
        val newPkg = clonePackageOption.value ?: "com.instagram.x0r"
        fun rewriteCloneLiteral(s: String): String? = when {
            s == PACKAGE_NAME ||
                s.startsWith("$PACKAGE_NAME.permission.") ||
                s.startsWith("$PACKAGE_NAME.DYNAMIC_RECEIVER_") ||
                s.startsWith("$PACKAGE_NAME.fileprovider") ||
                s.startsWith("$PACKAGE_NAME.provider") ||
                s.startsWith("$PACKAGE_NAME.contentprovider") -> newPkg + s.removePrefix(PACKAGE_NAME)
            s.startsWith("app.zaxor.ig.permission.") -> "$newPkg.permission." + s.removePrefix("app.zaxor.ig.permission.")
            s == "com.instagram.fileprovider" -> "$newPkg.clone.$s"
            else -> null
        }

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        it.igStringRef()?.let(::rewriteCloneLiteral) != null
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val updated = ins.igStringRef()?.let(::rewriteCloneLiteral) ?: return@forEachIndexed
                        val reg = (ins as OneRegisterInstruction).registerA
                        val op = if (ins.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                        m.replaceInstruction(idx, "$op v$reg, \"$updated\"")
                    }
                }
            }
        }
    }
}

// ── 6. microG / GmsCore Support (Opt-In) ─────────────────────────────────────

private val gmscoreManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.igEnsureMetaData("SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
            doc.igEnsureMetaData("SPOOFED_PACKAGE_SIGNATURE", "c56fb7d591ba6704df047fd98f535372fea00211")
            val root = doc.documentElement ?: return@use
            val nodes = root.getElementsByTagName("uses-permission")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val n = el.getAttribute("android:name")
                if (n.startsWith("com.google.android.c2dm.")) {
                    el.setAttribute("android:name", n.replace("com.google.android.c2dm.", "app.revanced.android.c2dm."))
                }
            }
        }
    }
}

@Suppress("unused")
val gmscoreSupportPatch = bytecodePatch(
    name = "microG and GmsCore support",
    description = "Rewrites Google Play Services and cloud messaging namespaces to microG/GmsCore for de-Googled Android devices. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch, gmscoreManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GMSCORE_SUPPORT)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        it.igStringRef()?.let { s ->
                            s == "com.google.android.gms" || s.startsWith("com.google.android.c2dm.")
                        } == true
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val s = ins.igStringRef() ?: return@forEachIndexed
                        val replacement = when {
                            s == "com.google.android.gms" -> "app.revanced.android.gms"
                            s.startsWith("com.google.android.c2dm.") -> s.replace("com.google.android.c2dm.", "app.revanced.android.c2dm.")
                            else -> null
                        } ?: return@forEachIndexed
                        val reg = (ins as OneRegisterInstruction).registerA
                        val op = if (ins.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                        m.replaceInstruction(idx, "$op v$reg, \"$replacement\"")
                    }
                }
            }
        }
    }
}

// ── 7. Custom Launcher App Name (Opt-In) ─────────────────────────────────────

private val customAppNameOption = stringOption(
    key = "appName",
    default = "Instagram X0R",
    title = "Custom app name",
    description = "Launcher display name for Instagram.",
    required = true,
) { igIsValidAppName(it) }

private val customAppNameResourcePatch = resourcePatch {
    finalize {
        val label = customAppNameOption.value ?: "Instagram X0R"
        igUpsertAppNameString(label)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.igManifestApplication()
            app.setAttribute("android:label", X0R_APP_NAME_RES)
            for (tag in listOf("activity", "activity-alias")) {
                val nodes = app.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? org.w3c.dom.Element ?: continue
                    val filters = el.getElementsByTagName("intent-filter")
                    var isLauncher = false
                    for (j in 0 until filters.length) {
                        val f = filters.item(j) as? org.w3c.dom.Element ?: continue
                        val cats = f.getElementsByTagName("category")
                        for (k in 0 until cats.length) {
                            val c = cats.item(k) as? org.w3c.dom.Element ?: continue
                            if (c.getAttribute("android:name") == "android.intent.category.LAUNCHER") {
                                isLauncher = true
                            }
                        }
                    }
                    if (isLauncher && el.hasAttribute("android:label")) {
                        el.setAttribute("android:label", X0R_APP_NAME_RES)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val customAppNamePatch = bytecodePatch(
    name = "Custom app name",
    description = "Sets a custom launcher display label for Instagram during patching. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch, customAppNameResourcePatch)
    extendWith(EXTENSION_FILE)
    customAppNameOption()

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_APP_NAME)
    }
}

// ── 8. Start on x86 Devices (Wave 4 — Translated ARM-on-x86 mprotectExecCode Guard) ──

private const val IG_MPROTECT_EXEC_CODE = "Lcom/facebook/common/dextricks/RuntimeInternals;->mprotectExecCode()V"

@Suppress("unused")
val translatedStartX86Patch = bytecodePatch(
    name = "Start on x86 devices",
    description = "Skips RuntimeInternals.mprotectExecCode() when ARM64 Instagram runs translated on x86 hosts (Chromebooks, emulators) while leaving native ARM phones and native x86 builds untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(restoreTrustPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.TRANSLATED_START_X86)
        val targets = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val hasCall = m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == IG_MPROTECT_EXEC_CODE
                } == true
                if (hasCall) targets += m
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Start on x86 devices: No callers of $IG_MPROTECT_EXEC_CODE found.")
        }

        var totalSites = 0
        var guarded = 0
        for (stock in targets) {
            val sig = stock.parameterTypes.map(Any::toString)
            val mut = mutableClassDefBy(stock.definingClass).methods.single {
                it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
            }
            val code = mut.instructions.toList()
            val callSites = code.indices.filter { idx ->
                val ins = code[idx]
                (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ins.igMethodRef()?.toString() == IG_MPROTECT_EXEC_CODE
            }.reversed()
            totalSites += callSites.size
            for (callIdx in callSites) {
                val afterIdx = callIdx + 1
                if (afterIdx >= mut.instructions.size) {
                    throw PatchException("Start on x86 devices: ${mut.definingClass}->${mut.name} ends directly on mprotectExecCode.")
                }
                val liveness = try {
                    RegisterLiveness.of(mut)
                } catch (t: Throwable) {
                    throw PatchException("Start on x86 devices: RegisterLiveness failed on ${mut.definingClass}->${mut.name}: ${t.message}")
                }
                val live = liveness.liveInto(callIdx) + liveness.liveInto(afterIdx)
                val freeLocal = (0 until minOf(256, mut.igLocalCount())).firstOrNull { it !in live }
                val answerReg = freeLocal ?: run {
                    if (mut.name == "<init>") return@run null
                    var reg = mut.igLocalCount()
                    val narrowParams = mutableListOf<Int>()
                    if (!AccessFlags.STATIC.isSet(mut.accessFlags)) narrowParams += reg++
                    for (t in mut.parameterTypes.map(Any::toString)) {
                        val wide = t == "J" || t == "D"
                        if (!wide) narrowParams += reg
                        reg += if (wide) 2 else 1
                    }
                    narrowParams.firstOrNull { it !in live && it <= 255 }
                } ?: throw PatchException("Start on x86 devices: No free register at ${mut.definingClass}->${mut.name}@$callIdx.")

                mut.igAddInstructionsAtControlFlowLabel(
                    callIdx,
                    """
                        invoke-static { }, $APPEARANCE_CLASS->shouldProtectCode()I
                        move-result v$answerReg
                        if-eqz v$answerReg, :ig_x86_skip_mprotect
                    """.trimIndent(),
                    ExternalLabel("ig_x86_skip_mprotect", mut.getInstruction(afterIdx)),
                )
                guarded++
            }
        }
        if (totalSites == 0 || guarded != totalSites) {
            throw PatchException("Start on x86 devices: Guarded $guarded/$totalSites mprotectExecCode site(s).")
        }
    }
}
