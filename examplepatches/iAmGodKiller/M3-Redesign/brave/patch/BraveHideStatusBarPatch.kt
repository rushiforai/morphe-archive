package app.morphe.patches.brave.layout.hidestatusbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/brave/patches/hidestatusbar/BraveHideStatusBarHelper;"

private const val STRING_TYPE = "Ljava/lang/String;"
private const val ON_APPLY_WINDOW_INSETS_LISTENER_TYPE =
    "Landroid/view/View\$OnApplyWindowInsetsListener;"

// Non-obfuscated AndroidManifest-declared entry classes across Chromium/Brave builds.
private val BRAVE_APPLICATION_CANDIDATES = listOf(
    "Lorg/chromium/chrome/browser/base/SplitChromeApplication;",
    "Lorg/chromium/chrome/browser/ChromeApplication;",
    "Lorg/chromium/chrome/browser/base/SplitCompatApplication;",
)

private val BRAVE_ACTIVITY_CANDIDATES = listOf(
    "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    "Lorg/chromium/chrome/browser/app/BraveActivity;",
    "Lorg/chromium/chrome/browser/app/ChromeActivity;",
)

private val BRAVE_SHORTCUT_ACTIVITY_CANDIDATES = listOf(
    "Lorg/chromium/chrome/browser/webapps/WebappActivity;",
    "Lorg/chromium/chrome/browser/webapps/WebappLauncherActivity;",
    "Lorg/chromium/chrome/browser/customtabs/BaseCustomTabActivity;",
)

private val FEATURE_TOGGLE_VALUES = mapOf(
    "Enabled" to "true",
    "Disabled" to "false",
)

private val CUTOUT_MODE_VALUES = mapOf(
    "Always extend into cutout (Recommended)" to "always",
    "Short edges only" to "short_edges",
    "Keep system cutout behavior" to "default",
)

private val COMPATIBILITY_BRAVE_ANY = Compatibility(
    name = "Brave",
    packageName = "com.brave.browser",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFB542B,
    signatures = null,
    targets = listOf(
        AppTarget(
            version = null,
            minSdk = 28,
        ),
    ),
)

private object DefaultEnabledFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object CutoutModeFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "cutoutMode",
    returnType = STRING_TYPE,
    parameters = listOf(),
)

private object ReclaimTopSpaceFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "reclaimTopSpace",
    returnType = "Z",
    parameters = listOf(),
)

private object HideInCustomTabsFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hideInCustomTabs",
    returnType = "Z",
    parameters = listOf(),
)

private object HideInSettingsFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hideInSettings",
    returnType = "Z",
    parameters = listOf(),
)

private object HideShortcutTopBarFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hideShortcutTopBar",
    returnType = "Z",
    parameters = listOf(),
)

// Home screen shortcut / Webapp Intent display-mode factory (WebappIntentDataProviderFactory.create).
private object WebappIntentDataProviderCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        string("org.chromium.chrome.browser.webapp_display_mode"),
    ),
)

// WebAPK manifest display-mode parser (WebApkIntentDataProviderFactory.displayModeFromString).
private object WebApkDisplayModeFromStringFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf(STRING_TYPE),
    filters = listOf(
        string("fullscreen"),
        string("standalone"),
        string("minimal-ui"),
        string("browser"),
    ),
)

// Version-independent Android framework call-site fingerprints for Chromium Edge-to-Edge and
// tablet top-bar inset removal (zero reliance on obfuscated Chromium internals).
private object BraveWindowSetDecorFitsSystemWindowsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setDecorFitsSystemWindows(Z)V"),
    ),
)

private object BraveWindowSetAttributesFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setAttributes(Landroid/view/WindowManager\$LayoutParams;)V"),
    ),
)

private object BraveWindowSetStatusBarColorFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarColor(I)V"),
    ),
)

private object BraveWindowSetStatusBarContrastEnforcedFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarContrastEnforced(Z)V"),
    ),
)

private object BraveWindowInsetsControllerShowFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/WindowInsetsController;->show(I)V"),
    ),
)

private object BraveViewSetSystemUiVisibilityFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "setSystemUiVisibility",
            returnType = "V",
            parameters = listOf("I"),
        ),
    ),
)

private object BraveViewSetOnApplyWindowInsetsListenerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "setOnApplyWindowInsetsListener",
            returnType = "V",
            parameters = listOf(ON_APPLY_WINDOW_INSETS_LISTENER_TYPE),
        ),
    ),
)

private object BraveViewGetRootWindowInsetsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "getRootWindowInsets",
            returnType = "Landroid/view/WindowInsets;",
            parameters = listOf(),
        ),
    ),
)

private object BraveWindowMetricsGetWindowInsetsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/WindowMetrics;->getWindowInsets()Landroid/view/WindowInsets;"),
    ),
)

@Suppress("unused")
val braveHideStatusBarPatch = patch(
    name = "Hide status bar",
    description = "Hides the Android status bar in Brave Browser on phones and tablets (portrait and landscape) while keeping the navigation bar visible, stripping top status-bar/cutout/caption insets so Brave's tab strip, toolbar, and web pages extend all the way to the top edge with zero black bar or gap, and hides the minimal-ui top bar on Brave Home Screen shortcuts. Swipe down from the top edge anytime to temporarily reveal the status bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAVE_ANY)
    extendWith("extensions/bravehidestatusbar.mpe")

    val hideStatusBarEnabled by stringOption(
        key = "hideStatusBarEnabled",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Hide status bar",
        description = "Hides the Android status bar across Brave Browser. Set to Disabled to leave status bar visibility unmodified.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    val displayCutoutMode by stringOption(
        key = "displayCutoutMode",
        default = "always",
        values = CUTOUT_MODE_VALUES,
        title = "Display cutout mode",
        description = "Controls how Brave extends into the top edge and display cutout on phones and tablets (Always is recommended for tablets in landscape).",
    ) {
        it == null || CUTOUT_MODE_VALUES.containsValue(it)
    }

    val reclaimTopSpace by stringOption(
        key = "reclaimTopSpace",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Reclaim top status bar space",
        description = "Strips top status-bar, cutout, and tablet caption insets from Chromium's Edge-to-Edge layout and root containers so zero black bar or blank gap remains at the top.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    val hideShortcutTopBar by stringOption(
        key = "hideShortcutTopBar",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Hide top bar on shortcuts",
        description = "Hides the top title/URL/Shields bar on Brave Home Screen shortcuts (web apps) by launching them in true standalone mode with zero top gap.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    val hideInCustomTabs by stringOption(
        key = "hideInCustomTabs",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Hide in Custom Tabs",
        description = "Also hides the status bar when opening links inside Brave Custom Tabs.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    val hideInSettings by stringOption(
        key = "hideInSettings",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Hide in Brave Settings",
        description = "Also hides the status bar inside Brave Settings screens to avoid layout jumps when switching back to tabs.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    finalize {
        val enabled = hideStatusBarEnabled != "false"
        val cutout = displayCutoutMode ?: "always"
        val reclaim = reclaimTopSpace != "false"
        val shortcutTopBar = hideShortcutTopBar != "false"
        val customTabs = hideInCustomTabs != "false"
        val settings = hideInSettings != "false"

        DefaultEnabledFingerprint.clearMatch()
        DefaultEnabledFingerprint.method.returnEarly(enabled)

        CutoutModeFingerprint.clearMatch()
        CutoutModeFingerprint.method.returnEarly(cutout)

        ReclaimTopSpaceFingerprint.clearMatch()
        ReclaimTopSpaceFingerprint.method.returnEarly(reclaim)

        HideInCustomTabsFingerprint.clearMatch()
        HideInCustomTabsFingerprint.method.returnEarly(customTabs)

        HideInSettingsFingerprint.clearMatch()
        HideInSettingsFingerprint.method.returnEarly(settings)

        HideShortcutTopBarFingerprint.clearMatch()
        HideShortcutTopBarFingerprint.method.returnEarly(shortcutTopBar)

        // When all features are disabled via patch options, perform zero modifications to Brave classes.
        if (!enabled && !shortcutTopBar) {
            return@finalize
        }

        val appHooked = BRAVE_APPLICATION_CANDIDATES.any { appClass ->
            hookBeforeReturnVoidInHierarchy(
                startClassType = appClass,
                methodName = "onCreate",
                parameters = listOf(),
                instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->install(Landroid/content/Context;)V",
            )
        }

        val activityHooked = BRAVE_ACTIVITY_CANDIDATES.any { activityClass ->
            hookBeforeReturnVoidInHierarchy(
                startClassType = activityClass,
                methodName = "onCreate",
                parameters = listOf("Landroid/os/Bundle;"),
                instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onActivityReady(Landroid/app/Activity;)V",
            )
        }

        if (!appHooked && !activityHooked) {
            throw PatchException(
                "Hide status bar: could not find onCreate() in Brave Application or Activity classes",
            )
        }

        if (shortcutTopBar) {
            hookShortcutStandaloneMode()
        }

        if (!enabled) {
            return@finalize
        }

        // Redirect Android Window, WindowInsetsController, View, and WindowMetrics calls so
        // Chromium's InsetObserver, EdgeToEdgeLayoutCoordinator, and tablet tab strip never
        // reserve a blank/black top bar or re-show the status bar.
        redirectBraveVirtualOneArgCall(
            fingerprint = BraveWindowSetDecorFitsSystemWindowsFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setDecorFitsSystemWindows",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setDecorFitsSystemWindows",
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveWindowSetAttributesFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setAttributes",
            targetParamType = "Landroid/view/WindowManager\$LayoutParams;",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setWindowAttributes",
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveWindowSetStatusBarColorFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarColor",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarColor",
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveWindowSetStatusBarContrastEnforcedFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarContrastEnforced",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarContrastEnforced",
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveWindowInsetsControllerShowFingerprint,
            targetDefiningClass = "Landroid/view/WindowInsetsController;",
            targetMethodName = "show",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/WindowInsetsController;",
            replacementMethodName = "showWindowInsets",
            allowInterface = true,
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveViewSetSystemUiVisibilityFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setSystemUiVisibility",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setSystemUiVisibility",
            requireViewSubclass = true,
            optional = true,
        )

        redirectBraveVirtualOneArgCall(
            fingerprint = BraveViewSetOnApplyWindowInsetsListenerFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setOnApplyWindowInsetsListener",
            targetParamType = ON_APPLY_WINDOW_INSETS_LISTENER_TYPE,
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setOnApplyWindowInsetsListener",
            requireViewSubclass = true,
            optional = true,
        )

        redirectBraveZeroArgReturnCall(
            fingerprint = BraveViewGetRootWindowInsetsFingerprint,
            targetDefiningClass = null,
            targetMethodName = "getRootWindowInsets",
            targetReturnType = "Landroid/view/WindowInsets;",
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "getRootWindowInsets",
            requireViewSubclass = true,
            optional = true,
        )

        redirectBraveZeroArgReturnCall(
            fingerprint = BraveWindowMetricsGetWindowInsetsFingerprint,
            targetDefiningClass = "Landroid/view/WindowMetrics;",
            targetMethodName = "getWindowInsets",
            targetReturnType = "Landroid/view/WindowInsets;",
            replacementReceiverType = "Landroid/view/WindowMetrics;",
            replacementMethodName = "getWindowMetricsInsets",
            optional = true,
        )
    }
}

private fun isFrameworkType(type: String): Boolean =
    type.startsWith("Landroid/") ||
        type.startsWith("Ljava/") ||
        type.startsWith("Ljavax/") ||
        type.startsWith("Ldalvik/") ||
        type.startsWith("Lcom/android/") ||
        type.startsWith("Lkotlin/") ||
        type.startsWith("Lkotlinx/")

private fun isKnownFrameworkViewClass(type: String): Boolean =
    type == "Landroid/view/View;" ||
        type == "Landroid/view/ViewGroup;" ||
        type == "Landroid/view/SurfaceView;" ||
        type == "Landroid/view/TextureView;" ||
        type.startsWith("Landroid/widget/") ||
        type.startsWith("Landroid/webkit/")

private fun isViewSubclass(definingClass: String, cache: HashMap<String, Boolean>): Boolean {
    cache[definingClass]?.let { return it }
    var current: String? = definingClass
    var hops = 0
    var result = false
    while (current != null && hops < 16) {
        cache[current]?.let {
            result = it
            break
        }
        if (isKnownFrameworkViewClass(current)) {
            result = true
            break
        }
        if (current == "Ljava/lang/Object;" || isFrameworkType(current)) {
            result = false
            break
        }
        val classDef = runCatching { classDefBy(current) }.getOrNull() ?: break
        current = classDef.superclass
        hops++
    }
    cache[definingClass] = result
    return result
}

private fun redirectBraveVirtualOneArgCall(
    fingerprint: Fingerprint,
    targetDefiningClass: String?,
    targetMethodName: String,
    targetParamType: String,
    replacementReceiverType: String,
    replacementMethodName: String,
    requireViewSubclass: Boolean = false,
    allowInterface: Boolean = false,
    optional: Boolean = false,
) {
    fingerprint.clearMatch()
    val matches = try {
        fingerprint.matchAll()
    } catch (ex: PatchException) {
        if (optional) return
        throw ex
    }
    val visited = HashSet<String>(matches.size * 2)
    val viewSubclassCache = HashMap<String, Boolean>(64)

    for (match in matches) {
        if (match.originalClassDef.type.startsWith("Lapp/morphe/")) continue
        val method = match.method
        val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        if (!visited.add(key)) continue

        val instrs = method.implementation?.instructions?.toList() ?: continue
        for (i in instrs.indices.reversed()) {
            val insn = instrs[i]
            val isDirect = insn.opcode == Opcode.INVOKE_VIRTUAL ||
                (allowInterface && insn.opcode == Opcode.INVOKE_INTERFACE)
            val isRange = insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                (allowInterface && insn.opcode == Opcode.INVOKE_INTERFACE_RANGE)
            if (!isDirect && !isRange) {
                continue
            }
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            if (targetDefiningClass != null && ref.definingClass != targetDefiningClass) continue
            if (requireViewSubclass && !isViewSubclass(ref.definingClass, viewSubclassCache)) continue
            if (ref.name != targetMethodName || ref.returnType != "V") continue
            if (ref.parameterTypes.size != 1 || ref.parameterTypes[0].toString() != targetParamType) continue

            val replacementSig =
                "$EXTENSION_CLASS->$replacementMethodName($replacementReceiverType$targetParamType)V"

            when {
                isDirect && insn is FiveRegisterInstruction && insn.registerCount == 2 -> {
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${insn.registerC}, v${insn.registerD} }, $replacementSig",
                    )
                }

                isRange && insn is RegisterRangeInstruction && insn.registerCount == 2 -> {
                    val start = insn.startRegister
                    method.replaceInstruction(
                        i,
                        "invoke-static/range { v$start .. v${start + 1} }, $replacementSig",
                    )
                }
            }
        }
    }
}

private fun redirectBraveZeroArgReturnCall(
    fingerprint: Fingerprint,
    targetDefiningClass: String?,
    targetMethodName: String,
    targetReturnType: String,
    replacementReceiverType: String,
    replacementMethodName: String,
    requireViewSubclass: Boolean = false,
    optional: Boolean = false,
) {
    fingerprint.clearMatch()
    val matches = try {
        fingerprint.matchAll()
    } catch (ex: PatchException) {
        if (optional) return
        throw ex
    }
    val visited = HashSet<String>(matches.size * 2)
    val viewSubclassCache = HashMap<String, Boolean>(64)

    for (match in matches) {
        if (match.originalClassDef.type.startsWith("Lapp/morphe/")) continue
        val method = match.method
        val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        if (!visited.add(key)) continue

        val instrs = method.implementation?.instructions?.toList() ?: continue
        for (i in instrs.indices.reversed()) {
            val insn = instrs[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                continue
            }
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            if (targetDefiningClass != null && ref.definingClass != targetDefiningClass) continue
            if (requireViewSubclass && !isViewSubclass(ref.definingClass, viewSubclassCache)) continue
            if (ref.name != targetMethodName || ref.returnType != targetReturnType) continue
            if (ref.parameterTypes.isNotEmpty()) continue

            val replacementSig =
                "$EXTENSION_CLASS->$replacementMethodName($replacementReceiverType)$targetReturnType"

            when {
                insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 1 -> {
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${insn.registerC} }, $replacementSig",
                    )
                }

                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 1 -> {
                    val start = insn.startRegister
                    method.replaceInstruction(
                        i,
                        "invoke-static/range { v$start .. v$start }, $replacementSig",
                    )
                }
            }
        }
    }
}

private fun hookShortcutStandaloneMode() {
    // 1. Normalize Intent displayMode at entry to WebappIntentDataProviderFactory.create(Intent).
    WebappIntentDataProviderCreateFingerprint.clearMatch()
    val factoryMatches = runCatching { WebappIntentDataProviderCreateFingerprint.matchAll() }
        .getOrElse { emptyList() }
    val hookedMethods = HashSet<String>()
    for (match in factoryMatches) {
        if (match.originalClassDef.type.startsWith("Lapp/morphe/")) continue
        val method = match.method
        val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        if (!hookedMethods.add(key)) continue
        method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->prepareShortcutIntent(Landroid/content/Intent;)V",
        )
    }

    // 2. Normalize WebAPK manifest display modes (minimal-ui / browser -> standalone).
    WebApkDisplayModeFromStringFingerprint.clearMatch()
    val webApkMatches = runCatching { WebApkDisplayModeFromStringFingerprint.matchAll() }
        .getOrElse { emptyList() }
    for (match in webApkMatches) {
        if (match.originalClassDef.type.startsWith("Lapp/morphe/")) continue
        val method = match.method
        val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        if (!hookedMethods.add(key)) continue
        val instrs = method.implementation?.instructions?.toList() ?: continue
        for (i in instrs.indices.reversed()) {
            val insn = instrs[i]
            if (insn.opcode == Opcode.RETURN && insn is OneRegisterInstruction) {
                val retReg = insn.registerA
                method.replaceInstruction(
                    i,
                    "invoke-static/range { v$retReg .. v$retReg }, $EXTENSION_CLASS->normalizeWebappDisplayMode(I)I",
                )
                method.addInstructions(
                    i + 1,
                    """
                        move-result v$retReg
                        return v$retReg
                    """.trimIndent(),
                )
            }
        }
    }

    // 3. Belt-and-suspenders: normalize shortcut Intent at index 0 of WebappActivity /
    // WebappLauncherActivity onCreate(Bundle) and onNewIntent(Intent) (covers API 28 as well).
    val hookedLifecycle = HashSet<String>()
    for (candidate in BRAVE_SHORTCUT_ACTIVITY_CANDIDATES) {
        hookAtEntryInHierarchy(
            startClassType = candidate,
            methodName = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onActivityBeforeCreate(Landroid/app/Activity;)V",
            hookedKeys = hookedLifecycle,
        )
        hookAtEntryInHierarchy(
            startClassType = candidate,
            methodName = "onNewIntent",
            parameters = listOf("Landroid/content/Intent;"),
            instruction = "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            hookedKeys = hookedLifecycle,
        )
    }
}

private fun hookAtEntryInHierarchy(
    startClassType: String,
    methodName: String,
    parameters: List<String>,
    instruction: String,
    hookedKeys: MutableSet<String>,
): Boolean {
    var currentType: String? = startClassType
    val visited = HashSet<String>()
    while (currentType != null && visited.add(currentType)) {
        val fp = Fingerprint(
            definingClass = currentType,
            name = methodName,
            returnType = "V",
            parameters = parameters,
        )
        val match = fp.matchOrNull()
        if (match != null) {
            val method = match.method
            val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
            if (hookedKeys.add(key)) {
                method.addInstruction(0, instruction)
            }
            return true
        }
        val classDef = runCatching { classDefBy(currentType) }.getOrNull() ?: break
        currentType = classDef.superclass
    }
    return false
}

private fun hookBeforeReturnVoidInHierarchy(
    startClassType: String,
    methodName: String,
    parameters: List<String>,
    instruction: String,
): Boolean {
    var currentType: String? = startClassType
    val visited = HashSet<String>()
    while (currentType != null && visited.add(currentType)) {
        val fp = Fingerprint(
            definingClass = currentType,
            name = methodName,
            returnType = "V",
            parameters = parameters,
        )
        val match = fp.matchOrNull()
        if (match != null) {
            val method = match.method
            val impl = method.implementation
            val instructions = impl?.instructions?.toList()
            if (instructions != null) {
                // Instance method: p0 is registerCount - (1 + parameters.size).
                val p0Reg = impl.registerCount - (1 + parameters.size)
                val p0Untouched = p0Reg >= 0 && instructions.none { insn ->
                    insn.opcode.setsRegister() &&
                        (insn as? OneRegisterInstruction)?.registerA == p0Reg
                }
                if (p0Untouched) {
                    var inserted = false
                    for (i in instructions.indices.reversed()) {
                        if (instructions[i].opcode == Opcode.RETURN_VOID) {
                            method.replaceInstruction(i, instruction)
                            method.addInstruction(i + 1, "return-void")
                            inserted = true
                        }
                    }
                    if (inserted) return true
                } else {
                    method.addInstruction(0, instruction)
                    return true
                }
            }
        }
        val classDef = runCatching { classDefBy(currentType) }.getOrNull() ?: break
        currentType = classDef.superclass
    }
    return false
}
