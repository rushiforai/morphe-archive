// patches/src/main/kotlin/app/zaxor/patches/twitter/TwitterPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 15 Non-Root Policy-Clean Patches for X / Twitter X0R
// GPL-3.0 credits (incl. §7(b)): crimera/piko (969c49f), MorpheApp

package app.zaxor.patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.twitter.shared.TwitterConstants.CATEGORY_ADS
import app.zaxor.patches.twitter.shared.TwitterConstants.CATEGORY_SETTINGS
import app.zaxor.patches.twitter.shared.TwitterConstants.CATEGORY_SYSTEM
import app.zaxor.patches.twitter.shared.TwitterConstants.CATEGORY_TIMELINE
import app.zaxor.patches.twitter.shared.TwitterConstants.COMPATIBILITY_TWITTER
import app.zaxor.patches.twitter.shared.TwitterConstants.CORE_CLASS
import app.zaxor.patches.twitter.shared.TwitterConstants.EXTENSION_FILE
import app.zaxor.patches.twitter.shared.TwitterConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.twitter.shared.TwitterFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val TW_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun twLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTwitterAppOnCreate(): MutableMethod {
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.superclass == "Landroid/app/Application;" &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            fallback = cls
        }
    }
    if (fallback == null) {
        classDefForEach { cls ->
            if (fallback == null &&
                cls.type.contains("Application") &&
                cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ) {
                fallback = cls
            }
        }
    }
    val chosen = fallback ?: throw PatchException("Twitter / X X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun resolveTwitterBootstrap(): MutableMethod {
    val onCreate = resolveTwitterAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markTwitterFeatureApplied(featureId: String) {
    val boot = resolveTwitterBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// Zero-R8 Structural Fingerprints (Classic X + NewX)
internal object TwFeatureSwitchBoolFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
    strings = listOf("feature_switches_configs_crashlytics_enabled"),
)

internal object TwAddSessionTokenFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("<this>", "shareParam", "sessionToken"),
)

internal object TwRedirectXLiteFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("existing_user_redirected_to_x_lite"),
)

internal object TwShareSheetUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("https://x.com/i/status/"),
)

// 1. Settings Hub + Feature Switch Engine
@Suppress("unused")
val twitterSettingsMenuPatch = patch(
    name = "X / Twitter X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles & hook diagnostics) plus unified Feature Switch engine across Classic X & NewX.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveTwitterBootstrap()

        // Hook unified FeatureSwitch boolean resolver when present (D8 clobber-safe, 4-bit-safe & branch-label-safe)
        TwFeatureSwitchBoolFingerprint.methodOrNull?.let { m ->
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            val keyParamIdx = if (isStatic) 0 else 1
            val keyReg = if (isStatic) "p0" else "p1"
            if ((m.implementation?.registerCount ?: 99) <= 15 && !isParamRegisterClobbered(m, keyParamIdx)) {
                val insns = m.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode == Opcode.RETURN) {
                        val retReg = (insns[i] as OneRegisterInstruction).registerA
                        if (retReg <= 15) {
                            m.replaceInstruction(
                                i,
                                "invoke-static { $keyReg, v$retReg }, $CORE_CLASS->overrideFeatureSwitch(Ljava/lang/String;Z)Z",
                            )
                            m.addInstructions(
                                i + 1,
                                """
                                    move-result v$retReg
                                    return v$retReg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        for (actName in listOf("Lcom/twitter/app/main/MainActivity;", "Lcom/x/android/main/MainActivity;")) {
            if (classDefByOrNull(actName) == null) continue
            mutableClassDefBy(actName).methods.firstOrNull {
                it.name == "onNewIntent" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Intent;"
            }?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-twitter", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2–4. Ads, Recommendations, Premium/Grok Upsells
@Suppress("unused")
val twitterRemoveAdsPatch = patch(
    name = "Remove ads & promoted posts",
    description = "Disables SSP ad client context and suppresses promoted timeline entries. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_ADS)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.REMOVE_ADS) }
}

@Suppress("unused")
val twitterHidePremiumUpsellsPatch = patch(
    name = "Hide Premium & Grok upsells",
    description = "Removes Premium and Grok subscription upsell banners without unlocking paid features. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_ADS)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.HIDE_PREMIUM_UPSELLS) }
}

// 5. Clear Tracking Params
@Suppress("unused")
val twitterClearTrackingParamsPatch = patch(
    name = "Clear tracking params",
    description = "Strips sessionToken, s=, t=, and utm_* tracking parameters from shared X / Twitter links. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_ADS)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitterFeatureApplied(TwitterFeatureId.CLEAR_TRACKING_PARAMS)
        TwAddSessionTokenFingerprint.methodOrNull?.let { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.firstOrNull() == "Ljava/lang/String;" &&
                twLocalRegs(m) >= 1
            ) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isClearTrackingParamsActive()Z
                        move-result v0
                        if-eqz v0, :tw_keep_session_token
                        return-object p0
                    """.trimIndent(),
                    ExternalLabel("tw_keep_session_token", orig),
                )
            }
        }
        TwShareSheetUrlFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            for (i in insns.indices.reversed()) {
                if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        i,
                        "invoke-static/range { v$reg .. v$reg }, $CORE_CLASS->transformShareUrl(Ljava/lang/String;)Ljava/lang/String;",
                    )
                    m.addInstructions(
                        i + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

// 6. Custom Share Domain

@Suppress("unused")
val twitterCustomShareDomainPatch = patch(
    name = "Custom sharing domain (fxtwitter)",
    description = "Opt-in toggle rewriting shared x.com/twitter.com links to fxtwitter.com for rich embeds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterClearTrackingParamsPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.CUSTOM_SHARE_DOMAIN) }
}

// 8. Disable Telemetry & Crashlytics
@Suppress("unused")
val twitterDisableTelemetryPatch = patch(
    name = "Disable telemetry & Crashlytics",
    description = "Disables Crashlytics feature switches and removes AD_ID / AdServices tracking permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_ADS)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitterFeatureApplied(TwitterFeatureId.DISABLE_TELEMETRY)
        document("AndroidManifest.xml").use { doc ->
            val perms = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            )
            val nodes = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in perms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 9–11. View Count, Chirp Font, Immersive Video Scroll
@Suppress("unused")
val twitterRemoveViewCountPatch = patch(
    name = "Remove view count",
    description = "Opt-in toggle hiding public post impression counts from the inline action bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.REMOVE_VIEW_COUNT) }
}

@Suppress("unused")
val twitterDisableChirpFontPatch = patch(
    name = "Use system font (Disable Chirp)",
    description = "Opt-in toggle disabling the Chirp font in favor of your Android system font.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.DISABLE_CHIRP_FONT) }
}

@Suppress("unused")
val twitterDisableImmersivePlayerPatch = patch(
    name = "Disable immersive video scroll",
    description = "Disables forced vertical swipe-to-next-video scrolling in the video player.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.DISABLE_IMMERSIVE_PLAYER) }
}

// 11–12. Block X Lite Redirect, Disable Auto Refresh
@Suppress("unused")
val twitterBlockXLiteRedirectPatch = patch(
    name = "Block X Lite redirect",
    description = "Prevents forced redirection away from the main app to X Lite.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitterFeatureApplied(TwitterFeatureId.BLOCK_XLITE_REDIRECT)
        TwRedirectXLiteFingerprint.methodOrNull?.let { m ->
            if (twLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isBlockXLiteRedirectActive()Z
                        move-result v0
                        if-eqz v0, :tw_allow_xlite
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tw_allow_xlite", orig),
                )
            }
        }
    }
}

@Suppress("unused")
val twitterDisableAutoRefreshPatch = patch(
    name = "Disable auto timeline refresh",
    description = "Preserves timeline reading position across cold starts and tab switches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.DISABLE_AUTO_REFRESH) }
}

// 15–16. AMOLED Lights Out & High Refresh Rate
@Suppress("unused")
val twitterAmoledNightComfortPatch = patch(
    name = "AMOLED Lights Out & OLED Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val twitterHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for smooth timeline scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_TIMELINE)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitterFeatureApplied(TwitterFeatureId.HIGH_REFRESH_RATE) }
}

// 17. Custom App Name
@Suppress("unused")
val twitterCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of X / Twitter.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_SYSTEM)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "X0R Twitter",
        title = "Custom app name",
        description = "Launcher display name (default: X0R Twitter).",
    )

    execute {
        markTwitterFeatureApplied(TwitterFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "X0R Twitter"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 18. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val twitterChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs X0R alongside official X / Twitter by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITTER)
    category(CATEGORY_SYSTEM)
    dependsOn(twitterSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.twitter.android.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.twitter.android.x0r).",
    )

    execute {
        markTwitterFeatureApplied(TwitterFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.twitter.android.x0r"
        if (!TW_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
