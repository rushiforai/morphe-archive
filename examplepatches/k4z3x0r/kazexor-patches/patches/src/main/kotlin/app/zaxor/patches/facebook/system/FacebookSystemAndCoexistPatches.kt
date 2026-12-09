// patches/src/main/kotlin/app/zaxor/patches/facebook/system/FacebookSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Verified Zero-Stub Display, Security, Coexistence, Trust & Clone patches for Facebook X0R

@file:Suppress("DEPRECATION")

package app.zaxor.patches.facebook.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SYSTEM
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.MAIN_TAB_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.ORIG_META_PREFIX
import app.zaxor.patches.facebook.shared.FacebookConstants.PACKAGE_NAME
import app.zaxor.patches.facebook.shared.FacebookConstants.PERM_APP_COMM
import app.zaxor.patches.facebook.shared.FacebookConstants.PERM_APP_COMM_FMT
import app.zaxor.patches.facebook.shared.FacebookConstants.PERM_RECEIVER_ACCESS
import app.zaxor.patches.facebook.shared.FacebookConstants.RENAMED_META_PREFIX
import app.zaxor.patches.facebook.shared.FacebookConstants.TRUSTED_SELF_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.currentFacebookState
import app.zaxor.patches.facebook.shared.ensureFacebookX86TranslatedStartHooked
import app.zaxor.patches.facebook.shared.facebookEl
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbStringRef
import app.zaxor.patches.facebook.shared.findLifecycleMethodInHierarchy
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import app.zaxor.patches.facebook.shared.setFacebookBuildDefault
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val CLONE_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val RESERVED_META_PACKAGES = setOf(
    PACKAGE_NAME,
    "com.facebook.orca",
    "com.facebook.lite",
    "com.facebook.mlite",
    "com.facebook.wakizashi",
    "com.instagram.android",
    "com.instagram.barcelona",
    "com.whatsapp",
    "com.whatsapp.w4b",
)

private val SHARED_META_PERMISSIONS = setOf(PERM_APP_COMM, PERM_RECEIVER_ACCESS)
private val SHARED_META_LITERALS = setOf(PERM_APP_COMM, PERM_RECEIVER_ACCESS, PERM_APP_COMM_FMT)

private val facebookClonePackageOption = stringOption(
    key = "packageName",
    default = "com.facebook.katana.x0r",
    title = "Clone package name",
    description = "Target Android package name for side-by-side install beside stock Facebook.",
    required = true,
) { name ->
    !name.isNullOrBlank() &&
        name.length <= 150 &&
        CLONE_PKG_REGEX.matches(name.trim()) &&
        RESERVED_META_PACKAGES.none { it.equals(name.trim(), ignoreCase = true) }
}

private val facebookCloneAppNameOption = stringOption(
    key = "cloneAppName",
    default = "Facebook X0R",
    title = "Clone app label",
    description = "Launcher display name for the cloned Facebook X0R install.",
    required = true,
) { !it.isNullOrBlank() && it.trim().length <= 40 }

// 1. AMOLED pure black dark theme (build-time colors.xml)
private val facebookAmoledColorsResourcePatch = resourcePatch {
    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = get("res")
        val darkTokens = setOf(
            "fds_dark_surface_background", "fds_dark_wash", "fds_dark_card_background",
            "fds_dark_nav_bar_background", "fds_black", "black", "background_dark",
            "dark_background", "surface_background_dark", "splash_background_dark",
        )
        resDir.listFiles()?.filter { it.isDirectory && it.name.startsWith("values") }?.forEach { dir ->
            val colorsXml = dir.resolve("colors.xml")
            if (!colorsXml.isFile) return@forEach
            val rel = "res/${dir.name}/colors.xml"
            val isNightDir = dir.name.contains("night")
            document(rel).use { doc ->
                val nodes = doc.getElementsByTagName("color")
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("name")
                    val raw = el.textContent?.trim() ?: continue
                    val lower = name.lowercase()
                    val matches = lower in darkTokens ||
                        (isNightDir && (lower.contains("background") || lower.contains("surface") || lower.contains("wash"))) ||
                        (lower.contains("dark") && (lower.contains("background") || lower.contains("surface")))
                    if (matches && raw.startsWith("#") && (raw.length == 7 || raw.length == 9)) {
                        val rgb = if (raw.length == 9) raw.substring(3) else raw.substring(1)
                        val r = rgb.substring(0, 2).toIntOrNull(16) ?: continue
                        val g = rgb.substring(2, 4).toIntOrNull(16) ?: continue
                        val b = rgb.substring(4, 6).toIntOrNull(16) ?: continue
                        if (r <= 64 && g <= 64 && b <= 64 && (r + g + b) > 0) {
                            val alpha = if (raw.length == 9) raw.substring(1, 3) else "FF"
                            el.textContent = "#${alpha}000000"
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val facebookAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "Maps Facebook dark gray surfaces in res/values*/colors.xml to pure #000000 OLED black at patch time while preserving Light Mode.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch, facebookAmoledColorsResourcePatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        markFacebookFeatureApplied(FacebookFeatureId.AMOLED_DARK_THEME)
    }
}

// 2. OLED night dimmer & 120Hz refresh
@Suppress("unused")
val facebookOledDimmer120HzPatch = patch(
    name = "OLED night dimmer & 120Hz refresh",
    description = "Adds an in-window warm/dim OLED comfort filter (with optional dusk-to-dawn auto-night, zero overlay permission) plus 120Hz display refresh selection.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        markFacebookFeatureApplied(FacebookFeatureId.OLED_DIMMER_120HZ)
    }
}

// 3. Biometric/PIN lock & Recents shield
@Suppress("unused")
val facebookBiometricAppLockPatch = patch(
    name = "Biometric/PIN lock & Recents shield",
    description = "Protects Facebook with BIOMETRIC_STRONG + PBKDF2-100k PIN lock (BOOT_COUNT tamper-proof lockout) and FLAG_SECURE Recents Shield (opt-in).",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = doc.getElementsByTagName("uses-permission")
            var hasBiometric = false
            for (i in 0 until perms.length) {
                val p = perms.item(i) as? Element ?: continue
                if (p.getAttribute("android:name") == "android.permission.USE_BIOMETRIC") {
                    hasBiometric = true
                    break
                }
            }
            if (!hasBiometric) {
                manifest.appendChild(
                    doc.facebookEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC"),
                )
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.BIOMETRIC_APP_LOCK)
    }
}

// 4. Floating X0R pill & double-back guard
@Suppress("unused")
val facebookFloatingPillBackGuardPatch = patch(
    name = "Floating X0R pill & double-back guard",
    description = "Adds a draggable in-window frosted 'X0R' quick-access pill (zero overlay permission) plus a root-only double-Back exit guard on FbMainTabActivity.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val onBack = findLifecycleMethodInHierarchy(MAIN_TAB_ACTIVITY_DESC, "onBackPressed", emptyList(), "V")
            ?: throw PatchException("Facebook Floating Pill & Back Guard: onBackPressed()V not found on FbMainTabActivity hierarchy.")
        if (onBack.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Floating Pill & Back Guard: onBackPressed()V lacks 1 local register.")
        }
        val first = onBack.getInstruction(0)
        onBack.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->interceptBackPress(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_fb_orig_back
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_fb_orig_back", first),
        )
        markFacebookFeatureApplied(FacebookFeatureId.FLOATING_PILL_BACK_GUARD)
    }
}

// 5. Coexist with Meta apps & restore trust (+ FBNS & x86 translated start fix!)
@Suppress("unused")
val facebookCoexistMetaRestoreTrustPatch = patch(
    name = "Coexist with Meta apps & restore trust",
    description = "Renames shared Meta permissions (FB_APP_COMMUNICATION & ACCESS) so Messenger/Lite stay installable, restores re-signed own-UID self-trust (PackageSigners + FBNS), and skips MprotectCode/InitCrashLoopMitigation on x86 translated hosts.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        // 1. Rename shared Meta permissions across AndroidManifest.xml
        var renamedManifestAttrs = 0
        document("AndroidManifest.xml").use { doc ->
            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val el = all.item(i) as? Element ?: continue
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as? Attr ?: continue
                    val value = attr.value
                    if (value in SHARED_META_PERMISSIONS) {
                        attr.value = RENAMED_META_PREFIX + value.removePrefix(ORIG_META_PREFIX)
                        renamedManifestAttrs++
                    }
                }
            }
        }
        if (renamedManifestAttrs == 0) {
            throw PatchException("Facebook Coexist: Expected shared Meta permissions in AndroidManifest.xml, found 0.")
        }

        // 2. Rewrite DEX const-string loads of shared Meta permission literals through FacebookHooks.renameSharedPermission
        val permOwners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m -> m.implementation?.instructions?.any { it.fbStringRef() in SHARED_META_LITERALS } == true }) {
                permOwners += cd.type
            }
        }
        var rewrittenPermSites = 0
        for (ownerType in permOwners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().filter { (_, insn) -> insn.fbStringRef() in SHARED_META_LITERALS }
                for ((idx, insn) in sites.asReversed()) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.addInstructions(
                        idx + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->renameSharedPermission(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    rewrittenPermSites++
                }
            }
        }
        if (rewrittenPermSites == 0) {
            throw PatchException("Facebook Coexist: No shared Meta permission string literals matched in DEX.")
        }

        // 3. Restore internal self-trust on re-signed builds (PackageSignersFingerprint — fail-fast!)
        val signerMethods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.parameterTypes.isNotEmpty() || m.implementation == null) continue
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                var hasApkSigners = false
                var hasCertHistory = false
                var hasLegacySigs = false
                for (insn in m.implementation!!.instructions) {
                    val mref = insn.fbMethodRef()
                    if (mref != null && mref.definingClass == "Landroid/content/pm/SigningInfo;") {
                        if (mref.name == "getApkContentsSigners") hasApkSigners = true
                        if (mref.name == "getSigningCertificateHistory") hasCertHistory = true
                    }
                    val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fref != null && fref.definingClass == "Landroid/content/pm/PackageInfo;" && fref.name == "signatures") {
                        hasLegacySigs = true
                    }
                }
                if (hasApkSigners && hasCertHistory && hasLegacySigs) signerMethods += m
            }
        }
        val stockSigners = signerMethods.singleOrNull()
            ?: throw PatchException("Facebook Coexist: Expected 1 instance PackageSigners method, found ${signerMethods.size}.")
        val owner = mutableClassDefBy(stockSigners.definingClass)
        val pkgInfoFields = owner.fields.filter { it.type == "Landroid/content/pm/PackageInfo;" }
        val returnDesc = stockSigners.returnType
        val retCtor = if (returnDesc.startsWith("L")) {
            mutableClassDefBy(returnDesc).methods.singleOrNull {
                it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;", "Z", "Z")
            }
        } else null
        val mutSigners = findMutableFbMethod(stockSigners)
        if (pkgInfoFields.size != 1 || retCtor == null || mutSigners.fbLocalRegisterCount() < 3) {
            throw PatchException("Facebook Coexist: PackageSigners layout changed (pkgInfoFields=${pkgInfoFields.size}, retCtor=${retCtor != null}, locals=${mutSigners.fbLocalRegisterCount()}).")
        }
        val pkgInfoField = pkgInfoFields.single().name
        val firstSigners = mutSigners.getInstruction(0)
        mutSigners.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${mutSigners.definingClass}->$pkgInfoField:Landroid/content/pm/PackageInfo;
                invoke-static { v0 }, $HOOKS_CLASS->originalSignersIfOwn(Landroid/content/pm/PackageInfo;)Ljava/util/List;
                move-result-object v1
                if-eqz v1, :zaxor_orig_signers
                new-instance v0, $returnDesc
                const/4 v2, 0x0
                invoke-direct { v0, v1, v2, v2 }, $returnDesc-><init>(Ljava/util/List;ZZ)V
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_orig_signers", firstSigners),
        )

        // 4. Secondary FBNS PackageInfoUtil self-trust hook (fail-closed own-UID only via fbnsSignersOf)
        val fbnsOwnerClasses = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m ->
                    m.implementation != null &&
                        methodContainsString(m, "PackageInfoUtil") &&
                        methodContainsString(m, "Failed to create SHA-256 hash")
                }
            ) {
                fbnsOwnerClasses += cd.type
            }
        }
        for (fbnsType in fbnsOwnerClasses) {
            val mutFbns = mutableClassDefBy(fbnsType)
            for (m in mutFbns.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sigReads = insns.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        ((insn as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                            f.definingClass == "Landroid/content/pm/PackageInfo;" &&
                                f.name == "signatures" &&
                                f.type == "[Landroid/content/pm/Signature;"
                        } == true
                }
                for ((idx, insn) in sigReads.asReversed()) {
                    val read = insn as TwoRegisterInstruction
                    m.replaceInstruction(
                        idx,
                        "invoke-static { v${read.registerB} }, $HOOKS_CLASS->fbnsSignersOf(Landroid/content/pm/PackageInfo;)[Landroid/content/pm/Signature;",
                    )
                    m.addInstruction(idx + 1, "move-result-object v${read.registerA}")
                }
            }
        }

        // 5. Translated x86+arm start fix via shared idempotent engine (zero collision with standalone x86_translated_start patch)
        ensureFacebookX86TranslatedStartHooked()

        markFacebookFeatureApplied(FacebookFeatureId.COEXIST_META_RESTORE_TRUST)
    }
}

// 5b. Fix internal links after re-signing (TrustedApp own-UID family trust — GPL-3.0: Just-a-lurker/facebook-morphe-patches@603ab8d5)
@Suppress("unused")
val facebookFixInternalLinksPatch = patch(
    name = "Fix internal links after re-signing",
    description = "Lets Meta's TrustedApp family checks accept this re-signed app itself (strictly Process.myUid()), fixing internal Bloks deep links such as saved Marketplace listings (GPL-3.0 upstream credit: Just-a-lurker/facebook-morphe-patches).",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val wildcard = "*|all_packages|*"
        val callerUidKey = "caller_uid"
        val setDesc = "Ljava/util/Set;"
        val mapDesc = "Ljava/util/Map;"
        val listDesc = "Ljava/util/List;"

        fun singleReadField(
            insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
            opcode: Opcode,
            contract: String,
            predicate: (FieldReference) -> Boolean,
        ): FieldReference {
            val matches = insns
                .filter { it.opcode == opcode }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .filter(predicate)
                .distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
            return matches.singleOrNull()
                ?: throw PatchException("Facebook Fix internal links: expected 1 $contract, found ${matches.size}.")
        }

        val wildcardOwners = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m -> m.implementation != null && methodContainsString(m, wildcard) }) {
                wildcardOwners += cd
            }
        }

        val trustedMethod = wildcardOwners
            .flatMap { it.methods }
            .filter { method ->
                method.name == "isAppIdentityTrusted" &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString().startsWith("L") &&
                    method.parameterTypes[1].toString() == "Z" &&
                    method.implementation != null
            }
            .singleOrNull()
            ?: throw PatchException("Facebook Fix internal links: could not uniquely locate isAppIdentityTrusted on class holding \"$wildcard\".")

        val trustedAppType = trustedMethod.definingClass
        val appIdentityType = trustedMethod.parameterTypes[0].toString()
        val trustedInsns = trustedMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Facebook Fix internal links: $trustedAppType->isAppIdentityTrusted has no body.")

        val allPkgCertsField = singleReadField(
            trustedInsns,
            Opcode.IGET_OBJECT,
            "Set field on $trustedAppType",
        ) { it.definingClass == trustedAppType && it.type == setDesc }

        val perPkgCertsField = singleReadField(
            trustedInsns,
            Opcode.IGET_OBJECT,
            "Map field on $trustedAppType",
        ) { it.definingClass == trustedAppType && it.type == mapDesc }

        val pkgNamesField = singleReadField(
            trustedInsns,
            Opcode.IGET_OBJECT,
            "List field on $appIdentityType",
        ) { it.definingClass == appIdentityType && it.type == listDesc }

        val appIdentityClass = classDefByOrNull(appIdentityType)
            ?: throw PatchException("Facebook Fix internal links: missing AppIdentity class $appIdentityType.")
        val callerUidMethod = appIdentityClass.methods
            .filter { it.implementation != null && methodContainsString(it, callerUidKey) }
            .singleOrNull()
            ?: throw PatchException("Facebook Fix internal links: could not locate \"$callerUidKey\" method on $appIdentityType.")
        val uidField = singleReadField(
            callerUidMethod.implementation!!.instructions.toList(),
            Opcode.IGET,
            "int uid field on $appIdentityType",
        ) { it.definingClass == appIdentityType && it.type == "I" }

        val familyFactory = wildcardOwners
            .flatMap { it.methods }
            .filter { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == trustedAppType &&
                    method.implementation != null &&
                    methodContainsString(method, wildcard)
            }
            .singleOrNull()
            ?: throw PatchException("Facebook Fix internal links: could not locate static family TrustedApp factory returning $trustedAppType.")
        val familyCertsField = singleReadField(
            familyFactory.implementation!!.instructions.toList(),
            Opcode.SGET_OBJECT,
            "static Set field in ${familyFactory.definingClass}->${familyFactory.name}",
        ) { it.type == setDesc }

        // Widen uidField and familyCertsField visibility to PUBLIC so cross-class/cross-package iget/sget-object
        // inside TrustedApp.isAppIdentityTrusted never throws IllegalAccessError / ART VerifyError.
        fun widenFieldToPublic(ref: FieldReference) {
            val mutCls = mutableClassDefBy(ref.definingClass)
            val mutField = mutCls.fields.firstOrNull { it.name == ref.name && it.type == ref.type }
                ?: return
            val clearMask = AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value
            mutField.accessFlags = (mutField.accessFlags and clearMask.inv()) or AccessFlags.PUBLIC.value
        }
        widenFieldToPublic(uidField)
        widenFieldToPublic(familyCertsField)

        val mutTrusted = findMutableFbMethod(trustedMethod)
        if (mutTrusted.fbLocalRegisterCount() < 5) {
            throw PatchException("Facebook Fix internal links: $trustedAppType->isAppIdentityTrusted lacks 5 local registers (has ${mutTrusted.fbLocalRegisterCount()}).")
        }
        val origFirst = mutTrusted.getInstruction(0)
        mutTrusted.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v4, p1
                if-eqz v4, :zaxor_fb_orig_trusted
                iget v0, v4, ${uidField.definingClass}->${uidField.name}:${uidField.type}
                invoke-static {}, Landroid/os/Process;->myUid()I
                move-result v1
                if-ne v0, v1, :zaxor_fb_orig_trusted
                move-object/from16 v3, p0
                iget-object v0, v3, ${allPkgCertsField.definingClass}->${allPkgCertsField.name}:${allPkgCertsField.type}
                iget-object v1, v3, ${perPkgCertsField.definingClass}->${perPkgCertsField.name}:${perPkgCertsField.type}
                iget-object v2, v4, ${pkgNamesField.definingClass}->${pkgNamesField.name}:${pkgNamesField.type}
                sget-object v3, ${familyCertsField.definingClass}->${familyCertsField.name}:${familyCertsField.type}
                invoke-static { v0, v1, v2, v3 }, $TRUSTED_SELF_CLASS->isTrustedSelf($setDesc$mapDesc$listDesc$setDesc)Z
                move-result v0
                if-eqz v0, :zaxor_fb_orig_trusted
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_fb_orig_trusted", origFirst),
        )

        markFacebookFeatureApplied(FacebookFeatureId.FIX_INTERNAL_LINKS)
    }
}

// 6. Install beside stock Facebook (Clone)
@Suppress("unused")
val facebookChangePackageNamePatch = patch(
    name = "Install beside stock Facebook (Clone)",
    description = "Renames package (default com.facebook.katana.x0r), all Facebook-owned permissions, all 31 provider authorities, task affinities, push categories, launcher label, and DEX authority literals for side-by-side coexistence with preinstalled stock Facebook.",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch, facebookCoexistMetaRestoreTrustPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    val packageNameOpt by facebookClonePackageOption()
    val appLabelOpt by facebookCloneAppNameOption()

    execute {
        val targetPkg = packageNameOpt?.trim()
            ?: throw PatchException("Facebook Clone: Missing target packageName.")
        val targetLabel = appLabelOpt?.trim()
            ?: throw PatchException("Facebook Clone: Missing cloneAppName.")
        if (targetPkg == PACKAGE_NAME) {
            throw PatchException("Facebook Clone: Clone package cannot equal $PACKAGE_NAME.")
        }

        val state = currentFacebookState()
        state.cloneTargetPkg = targetPkg
        // Record clone package in build defaults so remapOwnAuthority works even in <clinit> / ContentProvider startup!
        setFacebookBuildDefault("clone_package", targetPkg)

        fun remapName(value: String): String? = when {
            value == PACKAGE_NAME -> targetPkg
            value.startsWith("$PACKAGE_NAME.") -> targetPkg + value.removePrefix(PACKAGE_NAME)
            value.startsWith(RENAMED_META_PREFIX) -> "app.zaxor.$targetPkg." + value.removePrefix(RENAMED_META_PREFIX)
            else -> null
        }

        val stockAuthorities = linkedSetOf<String>()

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val currentPkg = manifest.getAttribute("package")
            if (currentPkg != PACKAGE_NAME) {
                throw PatchException("Facebook Clone: Manifest package is already '$currentPkg'.")
            }
            val appEl = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Facebook Clone: Missing <application> element.")

            // 0. Expand any relative component names (".Foo" or unqualified "Foo") BEFORE changing manifest package!
            val compTags = listOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            for (tag in compTags) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    for (attrName in listOf("android:name", "android:targetActivity", "android:backupAgent", "android:appComponentFactory")) {
                        val v = el.getAttribute(attrName)
                        if (v.isEmpty()) continue
                        if (v.startsWith(".")) {
                            el.setAttribute(attrName, PACKAGE_NAME + v)
                        } else if (!v.contains(".")) {
                            el.setAttribute(attrName, "$PACKAGE_NAME.$v")
                        }
                    }
                }
            }

            // 1. Collect & rename all declared Facebook-owned permissions
            val permMap = linkedMapOf<String, String>()
            val permNodes = doc.getElementsByTagName("permission")
            for (i in 0 until permNodes.length) {
                val p = permNodes.item(i) as? Element ?: continue
                val orig = p.getAttribute("android:name")
                val moved = remapName(orig) ?: continue
                permMap[orig] = moved
            }

            // 2. Collect & rename all <provider> authorities under <application>
            val providers = appEl.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val prov = providers.item(i) as? Element ?: continue
                val rawAuth = prov.getAttribute("android:authorities")
                if (rawAuth.isBlank()) continue
                val movedList = rawAuth.split(';').map { entry ->
                    val trimmed = entry.trim()
                    if (trimmed.startsWith("$PACKAGE_NAME.")) {
                        stockAuthorities += trimmed
                        targetPkg + trimmed.removePrefix(PACKAGE_NAME)
                    } else trimmed
                }
                prov.setAttribute("android:authorities", movedList.joinToString(";"))
            }

            // 3. Apply permission renames, taskAffinity, push categories, and meta-data across manifest
            val permAttrs = listOf("android:permission", "android:readPermission", "android:writePermission")
            val permTags = setOf("permission", "uses-permission", "uses-permission-sdk-23")
            val allNodes = doc.getElementsByTagName("*")
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                val checkAttrs = if (el.tagName in permTags) permAttrs + "android:name" else permAttrs
                for (a in checkAttrs) {
                    val cur = el.getAttribute(a)
                    permMap[cur]?.let { el.setAttribute(a, it) }
                }
                if (el.hasAttribute("android:taskAffinity")) {
                    val aff = el.getAttribute("android:taskAffinity")
                    if (aff.isNotEmpty() && !aff.startsWith(":")) {
                        el.setAttribute("android:taskAffinity", remapName(aff) ?: "$targetPkg.$aff")
                    }
                }
                if (el.tagName == "category" && el.getAttribute("android:name") == PACKAGE_NAME) {
                    el.setAttribute("android:name", targetPkg)
                }
                if (el.tagName == "meta-data" && el.getAttribute("android:value") == PACKAGE_NAME) {
                    el.setAttribute("android:value", targetPkg)
                }
            }

            // 4. Rename manifest package & launcher labels
            manifest.setAttribute("package", targetPkg)
            appEl.setAttribute("android:label", targetLabel)
            for (tag in listOf("activity", "activity-alias")) {
                val items = doc.getElementsByTagName(tag)
                for (i in 0 until items.length) {
                    val el = items.item(i) as? Element ?: continue
                    val cats = el.getElementsByTagName("category")
                    var isLauncher = false
                    for (c in 0 until cats.length) {
                        if ((cats.item(c) as? Element)?.getAttribute("android:name") == "android.intent.category.LAUNCHER") {
                            isLauncher = true
                            break
                        }
                    }
                    if (isLauncher && el.hasAttribute("android:label")) {
                        el.setAttribute("android:label", targetLabel)
                    }
                }
            }
        }

        if (stockAuthorities.isEmpty()) {
            throw PatchException("Facebook Clone: No com.facebook.katana.* provider authorities found in manifest.")
        }
        state.stockProviderAuthorities.addAll(stockAuthorities)

        // 5. Rewrite DEX string literals referencing Facebook's own provider authorities so clone never hits stock providers!
        fun matchesOwnAuthority(literal: String?): Boolean {
            if (literal == null) return false
            if (literal in stockAuthorities) return true
            if (literal.startsWith("content://$PACKAGE_NAME.")) {
                val auth = literal.removePrefix("content://").takeWhile { it != '/' && it != '?' && it != '#' }
                return auth in stockAuthorities
            }
            return false
        }

        val authOwners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m -> m.implementation?.instructions?.any { matchesOwnAuthority(it.fbStringRef()) } == true }) {
                authOwners += cd.type
            }
        }
        var rewrittenAuthSites = 0
        for (ownerType in authOwners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().filter { (_, insn) -> matchesOwnAuthority(insn.fbStringRef()) }
                for ((idx, insn) in sites.asReversed()) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.addInstructions(
                        idx + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->remapOwnAuthority(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    rewrittenAuthSites++
                }
            }
        }
        if (rewrittenAuthSites == 0) {
            throw PatchException("Facebook Clone: No DEX provider authority literals matched for remapping.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.CHANGE_PACKAGE_NAME)
    }
}
