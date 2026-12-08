/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.misc.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.MAIN_ACTIVITY
import app.zaxor.patches.threads.misc.settings.MAIN_ACTIVITY_NAME
import app.zaxor.patches.threads.misc.settings.declaredInHierarchy
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val WINDOW_SECURITY = "$EXTENSION_PACKAGE/system/WindowSecurityHook;"
private const val HDR_CLAMP = "$EXTENSION_PACKAGE/system/HdrClampHook;"
private const val HAPTIC_BLOCKER = "$EXTENSION_PACKAGE/system/HapticBlocker;"
private const val FONT_SCALE = "$EXTENSION_PACKAGE/system/FontScaleController;"
private const val DOUBLE_BACK = "$EXTENSION_PACKAGE/system/DoubleBackExit;"

private val appLockManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until perms.length).any { i ->
                (perms.item(i) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!exists) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.appendChild(perm)
            }
        }
    }
}

@Suppress("unused")
val appLockPatch = bytecodePatch(
    name = "App lock (Biometric & PIN)",
    description = "Protects Threads with Android BiometricPrompt and a local PBKDF2-SHA256 PIN (4-8 digits) with " +
        "configurable background lock timeout. 100% non-root. Starts off in Threads X0R settings > Security.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(appLockManifestPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("appLock")
        enableStatus("appLock")
    }
}

@Suppress("unused")
val recentsPrivacyShieldPatch = bytecodePatch(
    name = "Recents & screenshot privacy shield",
    description = "Applies FLAG_SECURE and Android 13+ setRecentsScreenshotEnabled(false) across Threads windows so " +
        "app switcher previews and screen captures stay blank. Starts off in Threads X0R settings > Security.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("recentsPrivacyShield")
        enableStatus("recentsPrivacyShield")
    }
}

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots everywhere",
    description = "Intercepts Window.setFlags/addFlags and SurfaceView.setSecure to allow screenshots on protected Threads screens. " +
        "Automatically yields when App lock or Recents privacy shield is enabled. Starts off in Threads X0R settings > Security.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("allowScreenshots")
        val rewrittenWindows = rerouteVirtualCalls(
            targetClass = "Landroid/view/Window;",
            knownSubclasses = KNOWN_WINDOW_SUBCLASSES,
            replacements = mapOf(
                "setFlags(II)V" to "$WINDOW_SECURITY->setFlags(Landroid/view/Window;II)V",
                "addFlags(I)V" to "$WINDOW_SECURITY->addFlags(Landroid/view/Window;I)V",
            ),
        )
        val rewrittenSurfaces = rerouteVirtualCalls(
            targetClass = "Landroid/view/SurfaceView;",
            knownSubclasses = KNOWN_SURFACE_VIEW_SUBCLASSES,
            replacements = mapOf(
                "setSecure(Z)V" to "$WINDOW_SECURITY->setSurfaceSecure(Landroid/view/SurfaceView;Z)V",
            ),
        )
        if (rewrittenWindows + rewrittenSurfaces == 0) {
            throw PatchException("Allow screenshots everywhere: no Window.setFlags/addFlags or SurfaceView.setSecure call sites found")
        }
        enableStatus("allowScreenshots")
    }
}

@Suppress("unused")
val perAppProxyPatch = bytecodePatch(
    name = "Per-app HTTP proxy",
    description = "Configures an app-scoped HTTP/HTTPS or SOCKS5 proxy (host, port, optional auth, and live TCP connection test) " +
        "strictly for Threads (honored by Meta's native Tigon stack and JVM ProxySelector). Credentials are never exported or logged. " +
        "Starts off in Threads X0R settings > Security.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("perAppProxy")
        enableStatus("perAppProxy")
    }
}

@Suppress("unused")
val highRefreshRatePatch = bytecodePatch(
    name = "High refresh rate (120Hz / 90Hz)",
    description = "Locks Threads windows to your chosen display refresh rate (Max / 120Hz / 90Hz / 60Hz) for buttery " +
        "scrolling. Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("highRefreshRate")
        enableStatus("highRefreshRate")
    }
}

@Suppress("unused")
val disableHdrBoostPatch = bytecodePatch(
    name = "Disable HDR brightness boost",
    description = "Forces Threads windows and media surfaces to SDR by intercepting Window.setColorMode, " +
        "Window/SurfaceView.setDesiredHdrHeadroom, and SurfaceControl.Transaction HDR APIs (Android 14+) so bright HDR " +
        "photos and videos stop blinding your eyes. Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("disableHdrBoost")
        val winHdr = rerouteVirtualCalls(
            targetClass = "Landroid/view/Window;",
            knownSubclasses = KNOWN_WINDOW_SUBCLASSES,
            replacements = mapOf(
                "setColorMode(I)V" to "$HDR_CLAMP->setColorMode(Landroid/view/Window;I)V",
                "setDesiredHdrHeadroom(F)V" to "$HDR_CLAMP->setWindowDesiredHdrHeadroom(Landroid/view/Window;F)V",
            ),
        )
        val surfHdr = rerouteVirtualCalls(
            targetClass = "Landroid/view/SurfaceView;",
            knownSubclasses = KNOWN_SURFACE_VIEW_SUBCLASSES,
            replacements = mapOf(
                "setDesiredHdrHeadroom(F)V" to "$HDR_CLAMP->setSurfaceDesiredHdrHeadroom(Landroid/view/SurfaceView;F)V",
            ),
        )
        val txHdr = rerouteVirtualCalls(
            targetClass = "Landroid/view/SurfaceControl\$Transaction;",
            knownSubclasses = setOf("Landroid/view/SurfaceControl\$Transaction;"),
            replacements = mapOf(
                "setDesiredHdrHeadroom(Landroid/view/SurfaceControl;F)Landroid/view/SurfaceControl\$Transaction;" to
                    "$HDR_CLAMP->setTransactionDesiredHdrHeadroom(Landroid/view/SurfaceControl\$Transaction;Landroid/view/SurfaceControl;F)Landroid/view/SurfaceControl\$Transaction;",
                "setExtendedRangeBrightness(Landroid/view/SurfaceControl;FF)Landroid/view/SurfaceControl\$Transaction;" to
                    "$HDR_CLAMP->setTransactionExtendedRangeBrightness(Landroid/view/SurfaceControl\$Transaction;Landroid/view/SurfaceControl;FF)Landroid/view/SurfaceControl\$Transaction;",
            ),
        )
        if (winHdr + surfHdr + txHdr == 0) {
            throw PatchException("Disable HDR brightness boost: no Window/SurfaceView/SurfaceControl HDR call sites found")
        }
        enableStatus("disableHdrBoost")
    }
}

@Suppress("unused")
val oledNightDimmerPatch = bytecodePatch(
    name = "OLED night dimmer & warm filter",
    description = "Adds a touch-transparent dimming (0-75%) and warm amber filter (0-65%) overlay across Threads " +
        "for comfortable late-night OLED reading. Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("oledNightDimmer")
        enableStatus("oledNightDimmer")
    }
}

@Suppress("unused")
val customUiFontScalePatch = bytecodePatch(
    name = "Custom UI font scale",
    description = "Applies an independent UI font scale (80% to 135%) inside Threads without altering Android system " +
        "font size. Starts off in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("customUiFontScale")
        val attach = declaredInHierarchy(MAIN_ACTIVITY, "attachBaseContext", "Landroid/content/Context;")
        val regNum = attach.parameterRegisterNumber(0)
        if (regNum > 255) {
            throw PatchException("Custom UI font scale: attachBaseContext p1 (v$regNum) exceeds 8-bit move-result-object bound")
        }
        attach.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $FONT_SCALE->wrapContext(Landroid/content/Context;)Landroid/content/Context;
                move-result-object p1
            """,
        )
        enableStatus("customUiFontScale")
    }
}

@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Keeps the display awake while Threads is in the foreground. Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("keepScreenAwake")
        enableStatus("keepScreenAwake")
    }
}

@Suppress("unused")
val disableHapticFeedbackPatch = bytecodePatch(
    name = "Disable haptic feedback",
    description = "Silences both View.performHapticFeedback and Vibrator.vibrate pulses across Compose, Views, likes, " +
        "reactions, and long-press actions in Threads. Starts off in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("disableHapticFeedback")
        val rewrittenViews = rerouteVirtualCalls(
            targetClass = "Landroid/view/View;",
            knownSubclasses = KNOWN_VIEW_SUBCLASSES,
            replacements = mapOf(
                "performHapticFeedback(I)Z" to "$HAPTIC_BLOCKER->perform(Landroid/view/View;I)Z",
                "performHapticFeedback(II)Z" to "$HAPTIC_BLOCKER->perform(Landroid/view/View;II)Z",
            ),
        )
        val rewrittenVibrators = rerouteVirtualCalls(
            targetClass = "Landroid/os/Vibrator;",
            knownSubclasses = setOf("Landroid/os/Vibrator;", "Landroid/os/SystemVibrator;"),
            replacements = mapOf(
                "vibrate(J)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;J)V",
                "vibrate(JLandroid/media/AudioAttributes;)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;JLandroid/media/AudioAttributes;)V",
                "vibrate([JI)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;[JI)V",
                "vibrate([JILandroid/media/AudioAttributes;)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;[JILandroid/media/AudioAttributes;)V",
                "vibrate(Landroid/os/VibrationEffect;)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V",
                "vibrate(Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V",
                "vibrate(Landroid/os/VibrationEffect;Landroid/os/VibrationAttributes;)V" to "$HAPTIC_BLOCKER->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/os/VibrationAttributes;)V",
            ),
        )
        if (rewrittenViews + rewrittenVibrators == 0) {
            throw PatchException("Disable haptic feedback: no View.performHapticFeedback or Vibrator.vibrate call sites found")
        }
        enableStatus("disableHapticFeedback")
    }
}

private val LANDSCAPE_RELAXED_ACTIVITIES = setOf(
    MAIN_ACTIVITY_NAME,
    "com.instagram.barcelona.url.BarcelonaUrlHandlerActivity",
    "com.instagram.barcelona.handleractivity.BarcelonaShareHandlerActivity",
    "com.instagram.modal.ModalActivity",
    "com.instagram.simplewebview.SimpleWebViewActivity",
    "com.instagram.settings.activity.NotificationSettingsHandlerActivity",
    "com.instagram.nux.activity.SignedOutFragmentActivity",
    "com.instagram.nux.activity.SessionlessNuxActivity",
    "com.instagram.nux.activity.BloksSignedOutFragmentActivity",
    "com.instagram.challenge.activity.ChallengeActivity",
    "com.instagram.nux.cal.activity.CalActivity",
    "com.instagram.hatch.IgHatchActivity",
    "com.instagram.barcelona.hatch.BcnMuseActivity",
    "com.instagram.barcelona.hatch.BcnMuseEntryActivity",
    "com.instagram.barcelona.hatch.BcnMuseSetupActivity",
    "com.instagram.barcelona.hatch.BcnMusePlacementActivity",
)

private val allowLandscapeManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:resizeableActivity", "true")
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as Element
                if (el.getAttribute("android:name") in LANDSCAPE_RELAXED_ACTIVITIES) {
                    el.setAttribute("android:resizeableActivity", "true")
                    // Relax manifest portrait lock across browsing/modal/webview/handler activities so
                    // tablets & split-screen don't letterbox; ThreadsWindowController preserves portrait while OFF.
                    el.setAttribute("android:screenOrientation", "unspecified")
                }
            }
        }
    }
}

@Suppress("unused")
val allowLandscapeSplitScreenPatch = bytecodePatch(
    name = "Allow landscape & split-screen",
    description = "Enables split-screen resizing in the manifest and unlocks full landscape rotation at runtime. " +
        "Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(allowLandscapeManifestPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("allowLandscapeSplitScreen")
        enableStatus("allowLandscapeSplitScreen")
    }
}

@Suppress("unused")
val doubleBackToExitPatch = bytecodePatch(
    name = "Double-back to exit",
    description = "Requires pressing Back twice within two seconds on the root screen (preserving normal single-press " +
        "back navigation on nested screens). Starts off in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("doubleBackToExit")
        val onBack = declaredInHierarchy(MAIN_ACTIVITY, "onBackPressed")
        onBack.requireLocals("Double-back to exit", 1)
        onBack.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $DOUBLE_BACK->consumeBackPress(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
            """,
            ExternalLabel("proceed", onBack.getInstruction(0)),
        )
        enableStatus("doubleBackToExit")
    }
}

private val INVASIVE_PERMISSIONS = setOf(
    "android.permission.DETECT_SCREEN_CAPTURE",
    "android.permission.DETECT_SCREEN_RECORDING",
    "android.permission.READ_CONTACTS",
    "android.permission.READ_PHONE_STATE",
    "android.permission.CALL_PHONE",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_MEDIA_LOCATION",
)

private val removeInvasivePermissionsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in INVASIVE_PERMISSIONS) {
                    toRemove += el
                }
            }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

@Suppress("unused")
val removeInvasivePermissionsPatch = bytecodePatch(
    name = "Remove invasive permissions",
    description = "Strips contacts, phone state, call phone, fine/coarse/media location, and Android 14+ OS screenshot/" +
        "screen-recording detection permissions from the manifest at patch time. Opt-in (off by default).",
    default = false,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(removeInvasivePermissionsManifestPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("removeInvasivePermissions")
        enableStatus("removeInvasivePermissions")
    }
}

@Suppress("unused")
val consciousUsageGatePatch = bytecodePatch(
    name = "Conscious usage gate & daily timer",
    description = "Tracks your daily active time in Threads locally (zero background battery drain) and shows a " +
        "mindful break prompt with a 15-minute snooze when your configured daily limit (15-120 min) is reached. " +
        "Starts off in Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("consciousUsageGate")
        enableStatus("consciousUsageGate")
    }
}

@Suppress("unused")
val grayscaleReadingModePatch = bytecodePatch(
    name = "Grayscale monochrome reading mode",
    description = "Applies a hardware-accelerated monochrome / low-saturation filter (40%, 70%, or 100% e-ink " +
        "grayscale) across Threads windows for calmer reading and reduced doomscrolling. Starts off in " +
        "Threads X0R settings > Display.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("grayscaleReadingMode")
        enableStatus("grayscaleReadingMode")
    }
}

@Suppress("unused")
val localNotesVaultPatch = bytecodePatch(
    name = "Local draft & thread notes vault",
    description = "Stores up to 64 offline thread drafts, quotes, and reading notes locally with a 500-character " +
        "post counter, instant search, and 1-tap clipboard copy. Starts off in Threads X0R settings > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("localNotesVault")
        enableStatus("localNotesVault")
    }
}

private val KNOWN_WINDOW_SUBCLASSES = setOf(
    "Landroid/view/Window;",
    "Lcom/android/internal/policy/PhoneWindow;",
)

private val KNOWN_SURFACE_VIEW_SUBCLASSES = setOf(
    "Landroid/view/SurfaceView;",
    "Landroid/opengl/GLSurfaceView;",
    "Landroid/widget/VideoView;",
)

private val KNOWN_VIEW_SUBCLASSES = setOf(
    "Landroid/view/View;",
    "Landroid/view/ViewGroup;",
    "Landroid/view/SurfaceView;",
    "Landroid/view/TextureView;",
    "Landroid/widget/FrameLayout;",
    "Landroid/widget/LinearLayout;",
    "Landroid/widget/RelativeLayout;",
    "Landroid/widget/ScrollView;",
    "Landroid/widget/HorizontalScrollView;",
    "Landroid/widget/ListView;",
    "Landroid/widget/GridView;",
    "Landroid/widget/TextView;",
    "Landroid/widget/EditText;",
    "Landroid/widget/Button;",
    "Landroid/widget/ImageView;",
    "Landroid/widget/ImageButton;",
    "Landroid/widget/CompoundButton;",
    "Landroid/widget/CheckBox;",
    "Landroid/widget/Switch;",
    "Landroid/widget/SeekBar;",
    "Landroid/webkit/WebView;",
)

/**
 * Rewrites all `invoke-virtual` / `invoke-virtual/range` calls targeting [targetClass] or any
 * DEX/framework subclass of it whose `name(params)ret` matches a key in [replacements] outside
 * the extension package.
 */
internal fun BytecodePatchContext.rerouteVirtualCalls(
    targetClass: String,
    knownSubclasses: Set<String>,
    replacements: Map<String, String>,
): Int {
    val subtypeCache = HashMap<String, Boolean>(128)
    knownSubclasses.forEach { subtypeCache[it] = true }
    subtypeCache[targetClass] = true

    fun isTargetSubtype(type: String): Boolean {
        subtypeCache[type]?.let { return it }
        var cur: String? = type
        val chain = mutableListOf<String>()
        var matched = false
        var steps = 0
        while (cur != null && steps++ < 32) {
            val cached = subtypeCache[cur]
            if (cached != null) {
                matched = cached
                break
            }
            chain += cur
            val def = classDefByOrNull(cur) ?: break
            cur = def.superclass
        }
        chain.forEach { subtypeCache[it] = matched }
        return matched
    }

    var count = 0
    val matches = mutableListOf<Triple<String, com.android.tools.smali.dexlib2.iface.Method, List<Pair<Int, String>>>>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (m in cd.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val hits = mutableListOf<Pair<Int, String>>()
            for (idx in insns.indices) {
                val ins = insns[idx]
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = ins.getReference<MethodReference>() ?: continue
                val sig = "${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                val replacement = replacements[sig] ?: continue
                if (!isTargetSubtype(ref.definingClass)) continue
                hits += idx to formatStaticCall(ins, replacement)
            }
            if (hits.isNotEmpty()) {
                matches += Triple(cd.type, m, hits)
            }
        }
    }
    for ((classType, method, hits) in matches) {
        val mutable = mutableClassDefBy(classType).findMutableMethodOf(method)
        for ((idx, smali) in hits) {
            mutable.replaceInstruction(idx, smali)
            count++
        }
    }
    return count
}

private fun formatStaticCall(ins: Instruction, targetDescriptor: String): String = when (ins) {
    is FiveRegisterInstruction -> {
        val regs = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
            .take(ins.registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static { $regs }, $targetDescriptor"
    }
    is RegisterRangeInstruction -> {
        val end = ins.startRegister + ins.registerCount - 1
        "invoke-static/range { v${ins.startRegister} .. v$end }, $targetDescriptor"
    }
    else -> throw IllegalStateException("Unexpected invoke format: ${ins.opcode}")
}
