// patches/src/main/kotlin/app/zaxor/patches/discord/system/DiscordSystemAndClonePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Display, Security, Bundle Pinning, Passkey & Clone Patches

package app.zaxor.patches.discord.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SYSTEM
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.HOOKS_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.PACKAGE_NAME
import app.zaxor.patches.discord.shared.DiscordConstants.SECURITY_KEY_MODULE_DESC
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.currentDiscordState
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.discordMethodRef
import app.zaxor.patches.discord.shared.discordParamWords
import app.zaxor.patches.discord.shared.discordStringRef
import app.zaxor.patches.discord.shared.ensureDiscordBiometricPermission
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private val DISCORD_PKG_RE = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
private val DISCORD_HEX_RE = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")
private const val REACT_INSTANCE_DESC = "Lcom/facebook/react/runtime/ReactInstance;"

private val discordClonePkgOption = stringOption(
    key = "clonePackageName",
    default = "com.discord.x0r",
    title = "Clone package name",
    description = "Target package ID so Discord X0R installs side-by-side alongside official Play Store Discord.",
    required = true,
) { it != null && it != PACKAGE_NAME && DISCORD_PKG_RE.matches(it) }

private val discordCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Discord X0R",
    title = "Custom app name",
    description = "Launcher display name for the patched Discord app.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 48 }

private val discordNotifAccentOption = stringOption(
    key = "notificationAccentColor",
    default = "#5865F2",
    title = "Notification accent color",
    description = "Hex color (#RRGGBB) applied to Discord notification accent color.",
    required = false,
) { it.isNullOrBlank() || DISCORD_HEX_RE.matches(it.trim()) }

// 1. AMOLED pure black dark theme
private val discordAmoledColorsResourcePatch = resourcePatch {
    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = get("res")
        val darkColorHints = setOf(
            "background_primary", "background_secondary", "background_tertiary",
            "background_floating", "background_mobile_primary", "background_mobile_secondary",
            "primary_dark_600", "primary_dark_630", "primary_dark_660", "primary_dark_700",
            "primary_dark_800", "primary_dark_900", "dark_grey", "brand_dark",
            "splash_background", "status_bar_color", "navigation_bar_color",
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
                    val matchesName = lower in darkColorHints ||
                        (isNightDir && (lower.contains("background") || lower.contains("surface"))) ||
                        (lower.contains("dark") && (lower.contains("bg") || lower.contains("background") || lower.contains("surface") || lower.contains("primary_dark")))
                    if (matchesName && raw.startsWith("#") && (raw.length == 7 || raw.length == 9)) {
                        val rgb = if (raw.length == 9) raw.substring(3) else raw.substring(1)
                        val r = rgb.substring(0, 2).toIntOrNull(16) ?: continue
                        val g = rgb.substring(2, 4).toIntOrNull(16) ?: continue
                        val b = rgb.substring(4, 6).toIntOrNull(16) ?: continue
                        // Only crush already-dark surfaces (luminance <= 75) so accent colors stay vibrant.
                        if (r <= 75 && g <= 75 && b <= 75 && (r + g + b) > 0) {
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
val discordAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "Rewrites dark-mode native surface & background colors in res/values*/colors.xml to pure #000000 OLED black while preserving Light Mode intact.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch, discordAmoledColorsResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.AMOLED_DARK_THEME, jsDefaultOn = true)
    }
}

// 2. OLED night comfort dimmer
@Suppress("unused")
val discordOledNightDimmerPatch = patch(
    name = "OLED night comfort dimmer",
    description = "Adds an in-window warm/dim OLED comfort filter with intensity slider and dusk-to-dawn schedule (zero overlay permission needed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OLED_NIGHT_DIMMER, jsDefaultOn = true) }
}

// 3. Biometric & PIN app lock
@Suppress("unused")
val discordBiometricAppLockPatch = patch(
    name = "Biometric & PIN app lock",
    description = "Protects Discord with Android BiometricPrompt (BIOMETRIC_STRONG) and PBKDF2-100k custom PIN with reboot-resilient brute-force lockout.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BIOMETRIC_APP_LOCK, jsDefaultOn = false)
        ensureDiscordBiometricPermission()
    }
}

// 4. Privacy recents shield
@Suppress("unused")
val discordPrivacyRecentsShieldPatch = patch(
    name = "Privacy recents shield",
    description = "Applies an extension-owned FLAG_SECURE window shield to black out Discord chat previews in Android Recents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PRIVACY_RECENTS_SHIELD, jsDefaultOn = false) }
}

// 5. Double-back exit guard
@Suppress("unused")
val discordDoubleBackExitPatch = patch(
    name = "Double-back exit guard",
    description = "Requires pressing Back twice on MainActivity to prevent accidental app exits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDiscordFeatureApplied(DiscordFeatureId.DOUBLE_BACK_EXIT, jsDefaultOn = true)
        var cursor: String? = "Lcom/discord/main/MainActivity;"
        var hops = 0
        while (cursor != null && !cursor.startsWith("Landroid/") && hops++ < 8) {
            val cls = classDefByOrNull(cursor) ?: break
            val onBack = mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onBack != null && onBack.discordLocalRegisterCount() >= 1) {
                val orig = onBack.getInstruction(0)
                onBack.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, Lapp/zaxor/extension/discord/DiscordWindowController;->shouldInterceptBackPress(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :zaxor_back_orig
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_back_orig", orig),
                )
                break
            }
            cursor = cls.superclass
        }
    }
}

// 6. Floating X0R quick-access pill
@Suppress("unused")
val discordFloatingSettingsPillPatch = patch(
    name = "Floating X0R quick-access pill",
    description = "Shows a draggable frosted 'X0R' pill inside Discord to open the Aurora X0R v2 Hub anytime (zero overlay permission).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FLOATING_SETTINGS_PILL, jsDefaultOn = true) }
}

// 7. Pin built-in Hermes bundle (disable OTA overwrites) — 100% structural zero-R8-name discovery!
@Suppress("unused")
val discordPinBuiltinBundlePatch = patch(
    name = "Pin built-in Hermes bundle (disable OTA)",
    description = "Forces ReactInstance.loadJSBundle to always load the patched APK assets://index.android.bundle and suppresses background OTA bundle update checks that would silently overwrite patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.PIN_BUILTIN_BUNDLE, jsDefaultOn = true)

        // A) Locate structural BundleLoader: logs "ReactInstance.loadJSBundle" & calls JSBundleLoader.loadScript
        var loaderHit: Pair<String, String>? = null
        classDefForEach { cls ->
            if (loaderHit != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                var hasLog = false
                var hasLoad = false
                for (ins in insns) {
                    if (ins.discordStringRef() == "ReactInstance.loadJSBundle") hasLog = true
                    val r = ins.discordMethodRef()
                    if (r != null && r.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;" && r.name == "loadScript") {
                        hasLoad = true
                    }
                }
                if (hasLog && hasLoad) {
                    loaderHit = cls.type to m.name
                    break
                }
            }
        }
        val (loaderClass, loaderMethodName) = loaderHit
            ?: throw PatchException("Discord: Structural BundleLoader (ReactInstance.loadJSBundle + JSBundleLoader.loadScript) not found.")

        val loaderMethod = mutableClassDefBy(loaderClass).methods.first { it.name == loaderMethodName && it.implementation != null }
        val code = loaderMethod.implementation!!.instructions.toList()
        val loadAt = code.indexOfFirst { ins ->
            val r = ins.discordMethodRef()
            r != null && r.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;" && r.name == "loadScript"
        }
        if (loadAt < 0) throw PatchException("Discord: JSBundleLoader.loadScript missing in $loaderClass")
        val loadInsn = code[loadAt] as? FiveRegisterInstruction
            ?: throw PatchException("Discord: Unexpected loadScript instruction form in $loaderClass")
        val loaderReg = loadInsn.registerC

        val instanceNew = code.subList(0, loadAt).indexOfLast { ins ->
            ins.opcode == Opcode.NEW_INSTANCE &&
                (ins as? ReferenceInstruction)?.reference?.toString() == REACT_INSTANCE_DESC
        }
        if (instanceNew < 0) throw PatchException("Discord: ReactInstance creation missing in $loaderClass")
        var createdReg = (code[instanceNew] as OneRegisterInstruction).registerA
        var initAt = -1
        for (i in instanceNew + 1 until loadAt) {
            val ins = code[i]
            if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
            val r = ins.discordMethodRef() ?: continue
            if (r.definingClass == REACT_INSTANCE_DESC && r.name == "<init>") {
                initAt = i
                break
            }
        }
        if (initAt < 0) throw PatchException("Discord: ReactInstance.<init> missing in $loaderClass")
        for (i in instanceNew + 1 until initAt) {
            val ins = code[i]
            if ((ins.opcode == Opcode.MOVE_OBJECT || ins.opcode == Opcode.MOVE_OBJECT_FROM16 || ins.opcode == Opcode.MOVE_OBJECT_16)
                && (ins as TwoRegisterInstruction).registerB == createdReg
            ) {
                createdReg = ins.registerA
            }
        }
        val initInsn = code[initAt]
        val (receiverReg, ctxReg) = when (initInsn) {
            is FiveRegisterInstruction -> initInsn.registerC to initInsn.registerD
            is RegisterRangeInstruction -> initInsn.startRegister to (initInsn.startRegister + 1)
            else -> throw PatchException("Discord: Unexpected ReactInstance.<init> shape in $loaderClass")
        }
        if (receiverReg != createdReg || loaderReg > 15 || ctxReg > 15) {
            throw PatchException("Discord: Register constraints mismatch in BundleLoader ($loaderClass)")
        }
        val usedAfter = mutableSetOf(loaderReg, ctxReg)
        // Collect all registers referenced at or after loadAt so flagReg never clobbers a live register (like loadScript's delegate!).
        for (ins in code.subList(loadAt, code.size)) {
            when (ins) {
                is FiveRegisterInstruction -> {
                    val cnt = ins.registerCount
                    if (cnt >= 1) usedAfter += ins.registerC
                    if (cnt >= 2) usedAfter += ins.registerD
                    if (cnt >= 3) usedAfter += ins.registerE
                    if (cnt >= 4) usedAfter += ins.registerF
                    if (cnt >= 5) usedAfter += ins.registerG
                }
                is RegisterRangeInstruction -> {
                    for (r in ins.startRegister until (ins.startRegister + ins.registerCount)) usedAfter += r
                }
                is ThreeRegisterInstruction -> {
                    usedAfter += ins.registerA
                    usedAfter += ins.registerB
                    usedAfter += ins.registerC
                }
                is TwoRegisterInstruction -> {
                    usedAfter += ins.registerA
                    usedAfter += ins.registerB
                }
                is OneRegisterInstruction -> usedAfter += ins.registerA
            }
        }
        val maxReg = minOf(15, (loaderMethod.implementation?.registerCount ?: 16) - 1)
        val flagReg = (0..maxReg).firstOrNull { it !in usedAfter }
            ?: throw PatchException("Discord: No spare dead low register for asset loader flag in $loaderClass")

        val loadOrig = loaderMethod.getInstruction(loadAt)
        loaderMethod.addInstructionsWithLabels(
            loadAt,
            """
                invoke-static {}, $HOOKS_CLASS->shouldPinBuiltInBundle()Z
                move-result v$flagReg
                if-eqz v$flagReg, :zaxor_pin_bundle_orig
                const-string v$loaderReg, "assets://index.android.bundle"
                const/4 v$flagReg, 0x0
                invoke-static {v$ctxReg, v$loaderReg, v$flagReg}, Lcom/facebook/react/bridge/JSBundleLoader;->createAssetLoader(Landroid/content/Context;Ljava/lang/String;Z)Lcom/facebook/react/bridge/JSBundleLoader;
                move-result-object v$loaderReg
            """.trimIndent(),
            ExternalLabel("zaxor_pin_bundle_orig", loadOrig),
        )

        // B) Suppress launch OTA update checks (unique structural self-typed first param + Object callback + ExecutorService.submit -> Future)
        val otaHits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Ljava/util/concurrent/Future;") continue
                val params = m.parameterTypes.map { it.toString() }
                if (params.size < 2 || params.firstOrNull() != cls.type) continue
                if (params.last().startsWith("L").not()) continue
                val insns = m.implementation?.instructions ?: continue
                val submits = insns.any { ins ->
                    val r = ins.discordMethodRef()
                    r != null && r.definingClass == "Ljava/util/concurrent/ExecutorService;" && r.name == "submit"
                }
                if (submits) {
                    otaHits.add(cls.type to m.name)
                }
            }
        }
        val otaHit = otaHits.singleOrNull()
        otaHit?.let { (otaCls, otaMethodName) ->
            val otaMethod = mutableClassDefBy(otaCls).methods.firstOrNull {
                it.name == otaMethodName && it.returnType == "Ljava/util/concurrent/Future;" && it.implementation != null
            }
            if (otaMethod != null) {
                val impl = otaMethod.implementation!!
                val cbReg = impl.registerCount - 1
                val paramWords = otaMethod.discordParamWords()
                val scratch = (0 until (impl.registerCount - paramWords)).firstOrNull { it != cbReg && it < 16 }
                if (cbReg in 0..15 && scratch != null) {
                    val orig = otaMethod.getInstruction(0)
                    otaMethod.addInstructionsWithLabels(
                        0,
                        """
                            if-nez v$cbReg, :zaxor_ota_orig
                            invoke-static {}, $HOOKS_CLASS->shouldPinBuiltInBundle()Z
                            move-result v$scratch
                            if-eqz v$scratch, :zaxor_ota_orig
                            const/4 v$scratch, 0x0
                            return-object v$scratch
                        """.trimIndent(),
                        ExternalLabel("zaxor_ota_orig", orig),
                    )
                }
            }
        }
    }
}

// 8. Passkey re-sign compatibility hint
@Suppress("unused")
val discordPasskeyResignHintPatch = patch(
    name = "Passkey re-sign compatibility hint",
    description = "Replaces Google Play Services 50152 'RP ID cannot be validated' errors on re-signed builds with clear TOTP/SMS/backup-code login instructions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.PASSKEY_RESIGN_HINT, jsDefaultOn = true)
        val cls = classDefByOrNull(SECURITY_KEY_MODULE_DESC)
            ?: throw PatchException("Discord: SecurityKeyManagerModule ($SECURITY_KEY_MODULE_DESC) not found.")
        val reject = mutableClassDefBy(cls.type).methods.firstOrNull { m ->
            m.name == "reject" &&
                !com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/Throwable;",
                )
        } ?: throw PatchException("Discord: SecurityKeyManagerModule.reject(String,String,Throwable)V not found.")

        if (reject.discordLocalRegisterCount() < 1) {
            throw PatchException("Discord: SecurityKeyManagerModule.reject lacks 1 scratch register.")
        }
        reject.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p3 }, $HOOKS_CLASS->rewritePasskeyError(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/lang/String;
                move-result-object v0
                move-object/from16 p2, v0
            """.trimIndent(),
        )
    }
}

// 9. Install beside stock Discord (Clone)
@Suppress("unused")
val discordChangePackageNamePatch = patch(
    name = "Install beside stock Discord (Clone)",
    description = "Renames package ID (default com.discord.x0r), custom permissions, all com.discord.* ContentProvider authorities, taskAffinities, and metadata so Discord X0R installs side-by-side alongside Play Store Discord.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    discordClonePkgOption()

    execute {
        val targetPkg = discordClonePkgOption.value?.trim() ?: "com.discord.x0r"
        currentDiscordState().cloneTargetPkg = targetPkg
        markDiscordFeatureApplied(DiscordFeatureId.CHANGE_PACKAGE_NAME, jsDefaultOn = false)
    }

    finalize {
        val targetPkg = currentDiscordState().cloneTargetPkg
        if (targetPkg == PACKAGE_NAME) return@finalize

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").ifEmpty { PACKAGE_NAME }
            root.setAttribute("package", targetPkg)
            val prefix = "$origPkg."

            fun renamePrefixed(value: String): String =
                if (value.startsWith(prefix)) targetPkg + value.substring(origPkg.length) else value

            fun each(tag: String, block: (Element) -> Unit) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    (nodes.item(i) as? Element)?.let(block)
                }
            }

            // Expand shorthand component names (".foo" or "Foo") before changing package so Android resolves classes properly.
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                each(tag) { el ->
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(".")) {
                        el.setAttribute("android:name", origPkg + name)
                    } else if (name.isNotEmpty() && !name.contains(".")) {
                        el.setAttribute("android:name", "$origPkg.$name")
                    }
                    if (tag == "activity-alias") {
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) {
                            el.setAttribute("android:targetActivity", origPkg + ta)
                        } else if (ta.isNotEmpty() && !ta.contains(".")) {
                            el.setAttribute("android:targetActivity", "$origPkg.$ta")
                        }
                    }
                }
            }

            for (tag in listOf("permission", "permission-group", "permission-tree", "uses-permission", "uses-permission-sdk-23")) {
                each(tag) { el ->
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(prefix)) el.setAttribute("android:name", renamePrefixed(name))
                    val grp = el.getAttribute("android:permissionGroup")
                    if (grp.startsWith(prefix)) el.setAttribute("android:permissionGroup", renamePrefixed(grp))
                }
            }

            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider", "path-permission")) {
                each(tag) { el ->
                    for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val v = el.getAttribute(attr)
                        if (v.startsWith(prefix)) el.setAttribute(attr, renamePrefixed(v))
                    }
                }
            }

            for (tag in listOf("action", "category")) {
                each(tag) { el ->
                    val n = el.getAttribute("android:name")
                    if (n == origPkg) el.setAttribute("android:name", targetPkg)
                    else if (n.startsWith(prefix)) el.setAttribute("android:name", renamePrefixed(n))
                }
            }

            each("provider") { el ->
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    el.setAttribute(
                        "android:authorities",
                        auth.split(";").joinToString(";") { part ->
                            when {
                                part == origPkg -> targetPkg
                                part.startsWith(prefix) -> renamePrefixed(part)
                                part.startsWith("@") -> part
                                else -> "$targetPkg.$part"
                            }
                        },
                    )
                }
            }

            for (tag in listOf("activity", "activity-alias")) {
                each(tag) { el ->
                    val aff = el.getAttribute("android:taskAffinity")
                    if (aff == origPkg) el.setAttribute("android:taskAffinity", targetPkg)
                    else if (aff.startsWith(prefix)) el.setAttribute("android:taskAffinity", renamePrefixed(aff))
                }
            }

            each("meta-data") { el ->
                val v = el.getAttribute("android:value")
                if (v == origPkg) el.setAttribute("android:value", targetPkg)
                else if (v.startsWith(prefix)) el.setAttribute("android:value", renamePrefixed(v))
            }
            each("package") { el ->
                if (el.getAttribute("android:name") == origPkg) el.setAttribute("android:name", targetPkg)
            }
        }
    }
}

// 10. Custom app name & notification accent
private val discordCustomBrandingColorsResourcePatch = resourcePatch {
    execute {
        val accent = discordNotifAccentOption.value?.trim()?.takeIf { DISCORD_HEX_RE.matches(it) } ?: return@execute
        decode("res/values/colors.xml")
        val colorsFile = get("res/values/colors.xml")
        if (colorsFile.isFile) {
            document("res/values/colors.xml").use { doc ->
                val colors = doc.getElementsByTagName("color")
                for (i in 0 until colors.length) {
                    val c = colors.item(i) as? Element ?: continue
                    val cn = c.getAttribute("name")
                    if (cn.contains("brand_500") || (cn.contains("notification") && cn.contains("color"))) {
                        c.textContent = accent.uppercase()
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val discordCustomBrandingPatch = patch(
    name = "Custom app name & notification accent",
    description = "Customizes Discord's launcher display label (default Discord X0R) and notification accent color.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch, discordCustomBrandingColorsResourcePatch)
    extendWith(EXTENSION_FILE)
    discordCustomAppNameOption()
    discordNotifAccentOption()

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_BRANDING, jsDefaultOn = false)
        val label = discordCustomAppNameOption.value?.trim()?.takeIf { it.isNotEmpty() } ?: "Discord X0R"

        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Discord: AndroidManifest.xml missing <application>.")
            appEl.setAttribute("android:label", label)
            for (tag in listOf("activity", "activity-alias")) {
                val nodes = appEl.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val act = nodes.item(i) as? Element ?: continue
                    val n = act.getAttribute("android:name")
                    if (tag == "activity-alias" || n == "com.discord.main.MainActivity" || n == ".main.MainActivity") {
                        if (act.hasAttribute("android:label")) act.setAttribute("android:label", label)
                    }
                }
            }
        }
    }
}

// 11. CrashGuard & storage cache cleaner
@Suppress("unused")
val discordCrashGuardCleanerPatch = patch(
    name = "CrashGuard & storage cache cleaner",
    description = "Enables CrashGuard Safe Mode protection, token-redacted diagnostic logs, and symlink-safe NIO storage cache cleaning.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CRASH_GUARD_CLEANER, jsDefaultOn = true) }
}
