// patches/src/main/kotlin/app/zaxor/patches/facebook/system/FacebookWaveOAppearanceSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Wave O Appearance, Typography, Telemetry, Upsells, Transitions & GC Patches (589.0.0.103.55)
// Adapted from SysAdminDoc/HushFacebook v0.27.0 & DeVanced OptimizeFacebookPatch (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.AUDIENCE_NETWORK_SETUP_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SYSTEM
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_PLAYER_NAV_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.WORDMARK_NAVIGATION_BAR_DESC
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookDarkModeHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPluginSocketHooked
import app.zaxor.patches.facebook.shared.ensureFacebookShareSheetHooked
import app.zaxor.patches.facebook.shared.ensureFacebookThemeResolversHooked
import app.zaxor.patches.facebook.shared.ensureFacebookX86TranslatedStartHooked
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookIntReturns
import app.zaxor.patches.facebook.shared.fbHookObjectReturns
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbPrependBooleanFalseGate
import app.zaxor.patches.facebook.shared.fbPrependNullGate
import app.zaxor.patches.facebook.shared.fbPrependVoidGate
import app.zaxor.patches.facebook.shared.findLifecycleMethodInHierarchy
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.formatStaticInvokeCall
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// ==================== 75. Force Dark Mode (Tablet & Fold Fix) ====================

@Suppress("unused")
val facebookForceDarkModePatch = patch(
    name = "Force dark mode (tablet & fold fix)",
    description = "Forces Facebook's fb.e2e.enable_dark_mode controller ON so tablets and foldables never get stuck in light mode.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDarkModeHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FORCE_DARK_MODE)
    }
}

// ==================== 76. Custom Accent Color ====================

@Suppress("unused")
val facebookCustomAccentColorPatch = patch(
    name = "Custom accent color",
    description = "Replaces default Facebook blue across FDS and Mig color resolvers with your chosen accent hex color.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookThemeResolversHooked()
        markFacebookFeatureApplied(FacebookFeatureId.CUSTOM_ACCENT_COLOR)
    }
}

// ==================== 77. Material You Dynamic Theme ====================

@Suppress("unused")
val facebookMaterialYouThemePatch = patch(
    name = "Material You dynamic theme",
    description = "Maps Android 12+ wallpaper Material You system_accent1 tonal colors onto FDS and Mig theme resolvers.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookThemeResolversHooked()
        markFacebookFeatureApplied(FacebookFeatureId.MATERIAL_YOU_THEME)
    }
}

// ==================== 78. Custom Badge, Logo & Active Tab Colors ====================

@Suppress("unused")
val facebookBadgeLogoTabColorsPatch = patch(
    name = "Custom badge, logo & active tab colors",
    description = "Recolors notification badges, Home wordmark logo, and active tab icons via FDS theme token resolution.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookThemeResolversHooked()
        markFacebookFeatureApplied(FacebookFeatureId.BADGE_LOGO_TAB_COLORS)
    }
}

// ==================== 79. Use System Font ====================

@Suppress("unused")
val facebookUseSystemFontPatch = patch(
    name = "Use system font",
    description = "Redirects Facebook's bundled custom Typeface loaders to your phone's native system font while preserving weights.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val typefaceDesc = "Landroid/graphics/Typeface;"
        val hookSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->resolveSystemFont(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;"
        var hooked = 0

        val apiUtils = "Lcom/meta/foa/typefacebuilder/ApiUtils;"
        classDefByOrNull(apiUtils)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == typefaceDesc && m.implementation != null) {
                    if (fbHookObjectReturns(m, hookSig) > 0) hooked++
                }
            }
        }
        val loaders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType != typefaceDesc || m.implementation == null) continue
                if (methodContainsString(m, "Unable to create roboto typeface: %s") ||
                    methodContainsString(m, "Invalid fontVariationSettings: ") ||
                    methodContainsString(m, "The requested font, %s, does not have a backing source.")
                ) {
                    loaders += m
                }
            }
        }
        for (m in loaders) {
            if (fbHookObjectReturns(findMutableFbMethod(m), hookSig) > 0) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Use System Font: Neither ApiUtils nor Typeface asset loaders matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.USE_SYSTEM_FONT)
    }
}

// ==================== 80. Custom Home Header Text ====================

@Suppress("unused")
val facebookHomeHeaderTextPatch = patch(
    name = "Custom Home header text",
    description = "Replaces the top-left 'facebook' wordmark on Home (WordmarkNavigationBar) with your own custom text or hides it.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val bar = classDefByOrNull(WORDMARK_NAVIGATION_BAR_DESC)
            ?: throw PatchException("Facebook Home Header Text: $WORDMARK_NAVIGATION_BAR_DESC not found.")
        val mutBar = mutableClassDefBy(bar.type)
        val builder = mutBar.methods.singleOrNull { methodContainsString(it, "WordmarkNavigationBar#createWordmarkView") }
            ?: throw PatchException("Facebook Home Header Text: Expected 1 createWordmarkView method on $WORDMARK_NAVIGATION_BAR_DESC.")
        val barReg = if (!AccessFlags.STATIC.isSet(builder.accessFlags)) {
            "p0"
        } else {
            val idx = builder.parameterTypes.indexOfFirst { it.toString() == WORDMARK_NAVIGATION_BAR_DESC }
            if (idx < 0) throw PatchException("Facebook Home Header Text: Static createWordmarkView lacks WordmarkNavigationBar param.")
            builder.fbParamRegisterName(idx)
        }
        val rets = builder.instructions.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_VOID }
        if (rets.isEmpty()) {
            throw PatchException("Facebook Home Header Text: createWordmarkView has no return-void.")
        }
        for ((idx, _) in rets.asReversed()) {
            builder.replaceInstruction(
                idx,
                "invoke-static/range { $barReg .. $barReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->dressHomeHeaderWordmark(Landroid/view/View;)V",
            )
            builder.addInstruction(idx + 1, "return-void")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HOME_HEADER_TEXT)
    }
}

// ==================== 81. Custom Launcher App Icon ====================

private val customLauncherIconManifestPatch = resourcePatch {
    execute {
        val fbAlias = "com.facebook.katana.LoginActivity"
        val customSuffixes = listOf("zaxor_dark", "zaxor_mono", "zaxor_classic")
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val owner = root.getAttribute("package")
            val aliasNodes = doc.getElementsByTagName("activity-alias")
            val aliases = (0 until aliasNodes.length).mapNotNull { aliasNodes.item(it) as? Element }
            val existingNames = aliases.map { el ->
                val n = el.getAttribute("android:name")
                if (n.startsWith(".")) owner + n else n
            }
            val mainAlias = aliases.filterIndexed { i, _ -> existingNames[i] == fbAlias }.singleOrNull()
                ?: throw PatchException("Facebook Custom Launcher Icon: Expected 1 $fbAlias activity-alias in AndroidManifest.xml.")
            var after: Element = mainAlias
            for (suffix in customSuffixes) {
                val targetName = "$fbAlias.$suffix"
                if (targetName in existingNames) continue
                val cloned = mainAlias.cloneNode(true) as Element
                cloned.setAttribute("android:name", targetName)
                cloned.setAttribute("android:enabled", "false")
                val metas = cloned.getElementsByTagName("meta-data")
                var foundDefaultState = false
                for (m in 0 until metas.length) {
                    val meta = metas.item(m) as? Element ?: continue
                    if (meta.getAttribute("android:name") == "default-state") {
                        meta.setAttribute("android:value", "false")
                        foundDefaultState = true
                    }
                }
                if (!foundDefaultState) {
                    val meta = doc.createElement("meta-data")
                    meta.setAttribute("android:name", "default-state")
                    meta.setAttribute("android:value", "false")
                    cloned.insertBefore(meta, cloned.firstChild)
                }
                after.parentNode.insertBefore(cloned, after.nextSibling)
                after = cloned
            }
        }
    }
}

@Suppress("unused")
val facebookCustomLauncherIconPatch = patch(
    name = "Custom launcher app icon",
    description = "Adds toggleable launcher icon aliases in AndroidManifest.xml and guards PackageManager.setComponentEnabledSetting so Facebook never resets your chosen icon.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(facebookSettingsMenuPatch, customLauncherIconManifestPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val setCompSig = "Landroid/content/pm/PackageManager;->setComponentEnabledSetting(Landroid/content/ComponentName;II)V"
        val hookSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->guardLauncherIconComponentState(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;II)V"
        val classesToRewrite = mutableListOf<String>()
        classDefForEach { cd ->
            // Strictly skip Zaxor extensions AND AudienceNetworkRemoteAPIsSetup (owned by facebookDisableAudienceNetworkPatch!)
            if (isClassDefFromZaxor(cd) || cd.type == AUDIENCE_NETWORK_SETUP_DESC) return@classDefForEach
            val usesCall = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        (insn as ReferenceInstruction).reference.toString() == setCompSig
                } == true
            }
            if (usesCall) classesToRewrite += cd.type
        }
        var rewritten = 0
        for (cls in classesToRewrite) {
            for (m in mutableClassDefBy(cls).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().filter { (_, insn) ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        (insn as ReferenceInstruction).reference.toString() == setCompSig
                }
                for ((idx, insn) in sites.asReversed()) {
                    val rep = formatStaticInvokeCall(insn, hookSig) ?: continue
                    m.replaceInstruction(idx, rep)
                    rewritten++
                }
            }
        }
        if (rewritten == 0) {
            throw PatchException("Facebook Custom Launcher Icon: No PackageManager.setComponentEnabledSetting sites found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.CUSTOM_LAUNCHER_ICON)
    }
}

// ==================== 82. Hold Back Analytics, Papaya ML & Sensor Uploads ====================

@Suppress("unused")
val facebookHoldAnalyticsSensorUploadsPatch = patch(
    name = "Hold back analytics, Papaya ML & sensor uploads",
    description = "Holds back FBPapayaJobService federated ML jobs, XAnalytics uploads, CameraRoll cloud processing, and always-on motion sensor listeners.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val gate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->holdAnalyticsUpload()Z"
        var hooked = 0

        // 1. Papaya federated ML JobService
        findLifecycleMethodInHierarchy(
            "Lcom/facebook/papaya/fb/client/services/FBPapayaJobService;",
            "onStartJob",
            listOf("Landroid/app/job/JobParameters;"),
            "Z",
        )?.let { m ->
            if (fbPrependBooleanFalseGate(m, gate)) hooked++
        }

        // 2. XAnalytics & CameraRoll cloud processing jobs
        val targets = listOf(
            "Lcom/facebook/xanalytics/provider/NativeXAnalyticsAppJobHandler;",
            "Lcom/facebook/xanalytics/provider/NativeXAnalyticsLowPriorityInit;",
            "Lcom/facebook/camerarollprocessor/appjob/MediaCountUploadAppJob;",
            "Lcom/facebook/camerarollprocessor/advancedpro/appjob/AdvancedProAppJob;",
        )
        for (desc in targets) {
            val cd = classDefByOrNull(desc) ?: continue
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "V" && fbPrependVoidGate(m, gate)) hooked++
            }
        }

        // 3. Motion sensor listener registration guard
        val regSig = "Landroid/hardware/SensorManager;->registerListener(Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;I)Z"
        val hookReg = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->registerMotionSensor(Landroid/hardware/SensorManager;Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;I)Z"
        val sensorClasses = mutableListOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            (insn as ReferenceInstruction).reference.toString() == regSig
                    } == true
                }
            ) {
                sensorClasses += cd.type
            }
        }
        for (cls in sensorClasses) {
            for (m in mutableClassDefBy(cls).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().filter { (_, insn) ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        (insn as ReferenceInstruction).reference.toString() == regSig
                }
                for ((idx, insn) in sites.asReversed()) {
                    val rep = formatStaticInvokeCall(insn, hookReg) ?: continue
                    m.replaceInstruction(idx, rep)
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Facebook Hold Analytics Uploads: None of Papaya, XAnalytics, CameraRoll, or SensorManager matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HOLD_ANALYTICS_SENSOR_UPLOADS)
    }
}

// ==================== 83. Hide Meta Upsells & Cross-App Nags ====================

@Suppress("unused")
val facebookHideMetaUpsellsPatch = patch(
    name = "Hide Meta upsells & cross-app nags",
    description = "Suppresses Threads, Edits, Meta Verified after-post sheets, Forum interstitials, and Imagine Me cross-app promos.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookShareSheetHooked()
        val boolSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideMetaUpsell(Z)Z"
        val voidSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideMetaUpsellVoid()Z"
        var hooked = 0

        if (ensureFacebookPluginSocketHooked(
                "FeedStoryCtaSelectorSocket",
                "com.facebook.feed.plugins.calltoaction.impl.imagineme.ImagineMePlugin",
            )
        ) hooked++

        val upsellClasses = listOf(
            "Lcom/facebook/nme/fbafterpostupsell/impl/MetaVerifiedFbAfterPostUpsellBottomSheetHandlerImpl;",
            "Lcom/facebook/feed/plugins/header/subtitle/impl/metaverifiedlabel/MetaVerifiedLabelPlugin;",
            "Lcom/facebook/groups/ember/interstitial/ForumInterstitialFragment;",
        )
        for (desc in upsellClasses) {
            val cd = classDefByOrNull(desc) ?: continue
            val isFragment = desc.endsWith("Fragment;")
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (isFragment && (m.name.startsWith("on") || m.name == "dismiss" || m.name == "finish" ||
                        m.name == "toString" || m.name == "equals" || m.name == "hashCode")
                ) {
                    continue
                }
                when {
                    m.returnType == "Z" && fbHookBooleanReturns(m, boolSig) > 0 -> hooked++
                    m.returnType == "V" && !isFragment && fbPrependVoidGate(m, voidSig) -> hooked++
                    m.returnType.startsWith("L") && !isFragment && fbPrependNullGate(m, voidSig) -> hooked++
                }
            }
        }
        val extraNeedles = listOf(
            "ComposerThreadsCrossPostOnboardingCapability",
            "fetch_edits_app_deep_dive_pill",
            "MetaVerifiedFbAfterPostUpsellEligibilityQuery",
        )
        val extra = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (extraNeedles.any { methodContainsString(m, it) }) extra += m
            }
        }
        for (m in extra) {
            val mut = findMutableFbMethod(m)
            when {
                m.returnType == "Z" && fbHookBooleanReturns(mut, boolSig) > 0 -> hooked++
                m.returnType == "V" && fbPrependVoidGate(mut, voidSig) -> hooked++
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_META_UPSELLS)
    }
}

// ==================== 84. Turn Off Screen Transitions ====================

@Suppress("unused")
val facebookDisableScreenTransitionsPatch = patch(
    name = "Turn off screen transitions",
    description = "Zeroes tab, sliding-panel, Activity, and photo-viewer transition animations for instant screen switching.",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val panelTargets = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "Can't find a panel view with id ") &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
                ) {
                    panelTargets += m
                }
            }
        }
        for (m in panelTargets) {
            val mut = findMutableFbMethod(m)
            val animReg = mut.fbParamRegisterName(2)
            mut.addInstructions(
                0,
                """
                    invoke-static/range { $animReg .. $animReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->keepPanelSlideAnimation(Z)Z
                    move-result $animReg
                """.trimIndent(),
            )
            hooked++
        }
        // Hook PhotoAnimationDialogFragment / SutroPhotoAnimationDialogFragment / MinutiaeTabbedPickerActivity duration int getters
        val animClasses = listOf(
            "Lcom/facebook/photos/dialog/PhotoAnimationDialogFragment;",
            "Lcom/facebook/photos/dialog/SutroPhotoAnimationDialogFragment;",
            "Lcom/facebook/composer/minutiae/activity/MinutiaeTabbedPickerActivity;",
        )
        for (desc in animClasses) {
            val cd = classDefByOrNull(desc) ?: continue
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "I" && m.name.contains("Duration")) {
                    if (fbHookIntReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterTransitionDuration(I)I") > 0) hooked++
                }
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_SCREEN_TRANSITIONS)
    }
}

// ==================== 85. Start on x86 Emulators & Chromebooks ====================

@Suppress("unused")
val facebookX86TranslatedStartPatch = patch(
    name = "Start on x86 emulators & Chromebooks",
    description = "Skips ARM-only MprotectCode and InitCrashLoopMitigation startup tasks on x86_64 Houdini/NDK translated hosts.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookX86TranslatedStartHooked()
        markFacebookFeatureApplied(FacebookFeatureId.X86_TRANSLATED_START)
    }
}

// ==================== 86. Suppress Explicit GC Stalls (Optimize Facebook) ====================

@Suppress("unused")
val facebookOptimizeSuppressGcStallsPatch = patch(
    name = "Suppress explicit GC stalls (Optimize Facebook)",
    description = "Throttles explicit System.gc() and Runtime.gc() calls in Facebook DEX to eliminate forced stop-the-world scroll stutters.",
    default = true,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sysGcHook = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->requestExplicitGc()V"
        val rtGcHook = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->requestExplicitRuntimeGc(Ljava/lang/Runtime;)V"
        val targetClasses = mutableListOf<String>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hasGc = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.name == "gc" && ref.parameterTypes.isEmpty() && ref.returnType == "V" &&
                        (ref.definingClass == "Ljava/lang/System;" || ref.definingClass == "Ljava/lang/Runtime;")
                } == true
            }
            if (hasGc) targetClasses += cd.type
        }

        var guarded = 0
        for (cls in targetClasses) {
            for (m in mutableClassDefBy(cls).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val gcSites = insns.withIndex().filter { (_, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    ref.name == "gc" && ref.parameterTypes.isEmpty() && ref.returnType == "V" &&
                        (ref.definingClass == "Ljava/lang/System;" || ref.definingClass == "Ljava/lang/Runtime;")
                }
                for ((idx, insn) in gcSites.asReversed()) {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    val replacement = if (ref.definingClass == "Ljava/lang/System;") {
                        "invoke-static { }, $sysGcHook"
                    } else {
                        formatStaticInvokeCall(insn, rtGcHook) ?: "invoke-static { }, $sysGcHook"
                    }
                    m.replaceInstruction(idx, replacement)
                    guarded++
                }
            }
        }
        if (guarded == 0) {
            throw PatchException("Facebook Optimize GC Stalls: Expected explicit System.gc()/Runtime.gc() sites, found 0.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.OPTIMIZE_SUPPRESS_GC_STALLS)
    }
}
