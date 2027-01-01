package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.patch.document
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/template/extension/xswipe/SwipeFullscreenPatch"
private const val AMBIENT_CLASS = "Lapp/template/extension/xswipe/AmbientGlow"
private const val ORIENTATION_CLASS = "Lapp/template/extension/xswipe/OrientationFollow"
private const val AUDIO_BYPASS_CLASS = "Lapp/template/extension/xswipe/AudioFocusBypass;"
private const val AUDIO_DUCK_CLASS = "Lapp/template/extension/xswipe/AudioDuck;"
private const val DUCK_SPACES_CLASS = "Lapp/template/extension/xswipe/DuckSpaces;"
private const val AUDIO_MANAGER = "Landroid/media/AudioManager;"
private const val SETTINGS_CLASS = "Lapp/template/extension/xswipe/SwipeSettings;"
private const val PIKO_SETTINGS_REGISTRY = "Lapp/morphe/extension/crimera/settings/SettingsRegistry;"

// Named "Twitter", not "X": Piko declares the same package as "Twitter", and Morphe Manager
// keeps the first display name it sees for a package, then matches changelog scopes against it.
// With "X" here and `fix(X):` scopes, Morphe never matched our releases to the app and X never
// flagged for re-patch. "Twitter" also matches the distinctive package segment, so
// `fix(Twitter):` scopes count whichever bundle's name Morphe kept.
internal val COMPATIBILITY_X = Compatibility(
    name = "Twitter",
    packageName = "com.twitter.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x000000,
    targets = listOf(
        AppTarget(version = "12.54.3-prod.01"),
        AppTarget(version = "12.53.0-prod.01")
    )
)

/**
 * Event handler of the X video viewer, X 12.53.0-prod.01. R8 now merges many lambdas into one class
 * (ai.x.grok.bots.rendercards.a4); a byte tag picks which lambda an instance is, and the viewer's
 * handler is tag 7 (it is the default branch of g3.invoke, the one that compares with w8).
 * The class has one constructor: 9 captured objects and the tag.
 * (Names change every release; 12.48.1 used androidx.compose.runtime.p2 with 9 typed parameters.)
 */
private object ViewerHandlerConstructorFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/g3;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "B",
    ),
)

private object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Merges the extension (Java code) into the app once, for whichever of the patches below is
 * selected. Not selectable on its own (no name).
 */
internal val xExtensionPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
}


/**
 * Compose VerticalPager implementation (merged into a repackaged holder whose name moves
 * between releases), matched by its stable parameter roles and Orientation.Vertical,
 * following Piko's "Disable video player scrolling" approach.
 */
private object VerticalPagerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/foundation/pager/",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/foundation/layout/",
        "Landroidx/compose/foundation/pager/",
        "I",
        "Landroidx/compose/ui/",
        "Landroidx/compose/foundation/gestures/snapping/",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "Landroidx/compose/foundation/gestures/snapping/",
        "Landroidx/compose/foundation/",
        "Landroidx/compose/foundation/pager/",
        "Lkotlin/jvm/functions/Function4;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
        "I",
    ),
    filters = listOf(
        fieldAccess(
            opcode = com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT,
            definingClass = "Landroidx/compose/foundation/gestures/",
            name = "Vertical"
        )
    ),
    custom = { method, _ ->
        method.parameterTypes[9].startsWith("Landroidx/compose/ui/input/nestedscroll/") ||
            method.parameterTypes[9].startsWith("Landroidx/compose/foundation/pager/")
    },
)

private object ViewerHandlerInvokeFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/g3;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

/** Force userScrollEnabled=false on the video VerticalPager. Silent, part of the swipe patch. */
private fun disableVideoPlayerScrolling() {
    val method = VerticalPagerFingerprint.method
    val paramSlots = method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val p0 = method.implementation!!.registerCount - paramSlots
    val boolIndex = method.parameterTypes.indexOfFirst { it == "Z" }
    val scrollRegister = p0 + boolIndex
    val maskRegister = p0 + method.parameterTypes.lastIndex
    method.addInstructions(
        0,
        """
            const/4 v$scrollRegister, 0x0
            const v0, -0x101
            and-int v$maskRegister, v$maskRegister, v0
        """
    )
}

/* Disabled 2026-12-20: X 12.53 added native swipe to dismiss; kept for possible revival.
@Suppress("unused")
val swipeFullscreenPatch = patch(
    name = "Swipe to fullscreen",
    description = "In the video viewer, swipe up to enter fullscreen landscape, swipe down to return to portrait, and swipe down in portrait to dismiss the viewer.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // 1) Install the touch interceptor when the app starts.
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS;->install(Landroid/app/Application;)V"
        )

        // 2) Capture the viewer event handler, the "orientation toggled" event (w8.a) and the
        //    "close clicked" event (q8.a, verified in X 12.53.0: the same handler turns it into
        //    FeedDismissed(Back) plus the close callback, so dismiss needs no Back press).
        //    Insert-only before return-void. This constructor has no local registers, so the
        //    parameter registers (already stored in fields by then) are reused: p0 = the lambda,
        //    p10 = its tag. The extension keeps only the viewer's tag; p1 carries the event.
        val constructor = ViewerHandlerConstructorFingerprint.method
        val returnIndex = constructor.implementation!!.instructions.count() - 1
        constructor.addInstructions(
            returnIndex,
            """
                invoke-static {p0, p10}, $EXTENSION_CLASS;->register(Ljava/lang/Object;I)V
                sget-object p1, Lcom/x/video/tab/w8;->a:Lcom/x/video/tab/w8;
                invoke-static {p1}, $EXTENSION_CLASS;->setEvent(Ljava/lang/Object;)V
                sget-object p1, Lcom/x/video/tab/q8;->a:Lcom/x/video/tab/q8;
                invoke-static {p1}, $EXTENSION_CLASS;->setCloseEvent(Ljava/lang/Object;)V
            """
        )

        // 2b) Watch the viewer's own events so the swipe only runs while the viewer
        //     is actually open (not on the post page / timeline).
        ViewerHandlerInvokeFingerprint.method.addInstructions(
            0,
            "invoke-static {p0, p1}, $EXTENSION_CLASS;->onViewerEvent(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // 3) Disable vertical video-player scrolling (no next-video swipe in the viewer).
        disableVideoPlayerScrolling()
    }
}
*/

// Back on 2026-12-20 (issue #7): it only needs XApplication.onCreate, so it works on X 12.53 without the
// retired swipe patch. Reach and blur are set in Piko settings > Swipe Patches > Video viewer.
@Suppress("unused")
val ambientModePatch = patch(
    name = "Ambient mode",
    description = "Soft glow around the video in the X video viewer, using the video's own colours. Works on its own, without the swipe patch. Switch it on or off, and set how far it reaches and how soft it is, in Piko settings > Swipe Patches > Video viewer.",
    default = false
) {
    category("Xperimental")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $AMBIENT_CLASS;->install(Landroid/app/Application;)V"
        )
    }
}

/* Disabled 2026-12-20: X 12.53 added native swipe to dismiss; kept for possible revival.
@Suppress("unused")
val followRotationPatch = patch(
    name = "Follow device rotation",
    description = "Fullscreen landscape follows how the phone is held: with the right side of the phone down the video enters reverse landscape, and flipping the phone 180 degrees in fullscreen flips the video with it, both ways. Works together with \"Swipe to fullscreen\".",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $ORIENTATION_CLASS;->install(Landroid/app/Application;)V"
        )
    }
}
*/

/** One AudioManager audio-focus call that is redirected to AudioFocusBypass. */
private class AudioFocusCall(
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val staticSignature: String,
)

private val AUDIO_FOCUS_CALLS = listOf(
    AudioFocusCall(
        name = "requestAudioFocus",
        parameters = listOf("Landroid/media/AudioManager\$OnAudioFocusChangeListener;", "I", "I"),
        returnType = "I",
        staticSignature = "requestAudioFocus(Landroid/media/AudioManager;Landroid/media/AudioManager\$OnAudioFocusChangeListener;II)I",
    ),
    AudioFocusCall(
        name = "requestAudioFocus",
        parameters = listOf("Landroid/media/AudioFocusRequest;"),
        returnType = "I",
        staticSignature = "requestAudioFocus(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I",
    ),
    AudioFocusCall(
        name = "abandonAudioFocus",
        parameters = listOf("Landroid/media/AudioManager\$OnAudioFocusChangeListener;"),
        returnType = "I",
        staticSignature = "abandonAudioFocus(Landroid/media/AudioManager;Landroid/media/AudioManager\$OnAudioFocusChangeListener;)I",
    ),
    AudioFocusCall(
        name = "abandonAudioFocusRequest",
        parameters = listOf("Landroid/media/AudioFocusRequest;"),
        returnType = "I",
        staticSignature = "abandonAudioFocusRequest(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I",
    ),
)

/** The audio-focus call an instruction makes on AudioManager, or null if it is not one. */
private fun audioFocusCallOf(instruction: Any): AudioFocusCall? {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (reference.definingClass != AUDIO_MANAGER) return null
    val parameters = reference.parameterTypes.map { it.toString() }
    return AUDIO_FOCUS_CALLS.firstOrNull { it.name == reference.name && it.parameters == parameters }
}

/* Disabled 2026-12-21 at user request: removed from Morphe list; kept for possible revival.
@Suppress("unused")
val keepAudioPlayingPatch = patch(
    name = "Keep audio playing",
    description = "X videos no longer take audio focus from other apps and no longer stop when another app plays audio, so X can play together with music, other players or MixedAudio. Enabling it together with Duck other audio breaks ducking completely.",
    default = false
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // Every call to AudioManager.requestAudioFocus / abandonAudioFocus in the whole app is
        // redirected to AudioFocusBypass (matched by the framework call, never obfuscated), so no
        // player, ad or library path can still ask the system for focus. Each call is replaced in
        // place by an invoke-static with the same registers (the receiver becomes the first
        // argument), so the code after it is untouched.
        var replaced = 0

        classDefForEach { classDef ->
            // AudioFocusBypass makes the real calls itself when its switch is off; never rewrite those.
            if (classDef.type == AUDIO_BYPASS_CLASS || classDef.type == AUDIO_DUCK_CLASS) return@classDefForEach
            val hasCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { audioFocusCallOf(it) != null } == true
            }
            if (!hasCall) return@classDefForEach

            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val call = audioFocusCallOf(instruction) ?: continue
                    val target = "$AUDIO_BYPASS_CLASS->${call.staticSignature}"
                    val replacement = when (instruction) {
                        is FiveRegisterInstruction -> {
                            val registers = listOf(
                                instruction.registerC, instruction.registerD, instruction.registerE,
                                instruction.registerF, instruction.registerG,
                            ).take(instruction.registerCount)
                            "invoke-static { ${registers.joinToString(", ") { "v$it" }} }, $target"
                        }
                        is RegisterRangeInstruction -> {
                            val first = instruction.startRegister
                            val last = first + instruction.registerCount - 1
                            "invoke-static/range { v$first .. v$last }, $target"
                        }
                        else -> continue
                    }
                    method.replaceInstruction(index, replacement)
                    replaced++
                }
            }
        }

        // Fail loudly instead of producing an APK where nothing changed.
        check(replaced > 0) { "Keep audio playing: no AudioManager audio-focus call found in this X version" }
    }
}

*/

private object AppIconMonitorFingerprint : Fingerprint(
    definingClass = "Lcom/x/appicon/impl/i;",
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
)

@Suppress("unused")
val unlockAppIconsPatch = patch(
    name = "Unlock app icons",
    description = "Use the X Premium custom app icons without a subscription. The chosen icon is no longer reset to default for non-subscribers, and no analytics event is sent when you change it. Pick the icon in Piko settings > Swipe Patches > Video viewer > App icon (needs the Patch settings patch).",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    execute {
        // The monitor that resets the icon for non-subscribers: return Unit at once.
        AppIconMonitorFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
            """
        )

        // Silence the APP_ICON_UPDATED analytics event in the apply method.
        var silenced = 0
        classDefForEach { classDef ->
            if (classDef.type != "Lcom/x/appicon/impl/f;") return@classDefForEach
            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Lcom/x/scribing/analytics/d;" && ref.name == "c") {
                        method.replaceInstruction(index, "nop")
                        silenced++
                    }
                }
            }
        }
        check(silenced > 0) { "Unlock app icons: analytics call not found in this X version" }
    }
}

private object LeaseAcquireFingerprint : Fingerprint(
    definingClass = "Lcom/x/audiofocus/e;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Lkotlin/jvm/functions/Function1;"),
)

private object LeaseReleaseFingerprint : Fingerprint(
    definingClass = "Lcom/x/audiofocus/e;",
    name = "a",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val duckOtherAudioPatch = patch(
    name = "Background audio fades",
    description = "When an X video plays, audio from other apps (YouTube, Spotify) fades down instead of stopping. Needs those apps set to ignore \"audio focus\"; without that, Android stops them completely when the video starts.",
    default = false
) {
    category("Xperimental")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // Every call to AudioManager.requestAudioFocus / abandonAudioFocus in the whole app is
        // redirected to AudioDuck, which re-issues them as ducking requests (matched by the framework call, never obfuscated), so no
        // player, ad or library path can still ask the system for focus. Each call is replaced in
        // place by an invoke-static with the same registers (the receiver becomes the first
        // argument), so the code after it is untouched.
        var replaced = 0

        classDefForEach { classDef ->
            // AudioFocusBypass makes the real calls itself when its switch is off; never rewrite those.
            // Only the central lease manager: Spaces fallback, voice notes and Grok
            // keep their own untouched focus calls.
            if (classDef.type != "Lcom/x/audiofocus/e;" && classDef.type != "Lcom/x/audiofocus/f;") return@classDefForEach
            val hasCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { audioFocusCallOf(it) != null } == true
            }
            if (!hasCall) return@classDefForEach

            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val call = audioFocusCallOf(instruction) ?: continue
                    val target = "$AUDIO_DUCK_CLASS->${call.staticSignature}"
                    val replacement = when (instruction) {
                        is FiveRegisterInstruction -> {
                            val registers = listOf(
                                instruction.registerC, instruction.registerD, instruction.registerE,
                                instruction.registerF, instruction.registerG,
                            ).take(instruction.registerCount)
                            "invoke-static { ${registers.joinToString(", ") { "v$it" }} }, $target"
                        }
                        is RegisterRangeInstruction -> {
                            val first = instruction.startRegister
                            val last = first + instruction.registerCount - 1
                            "invoke-static/range { v$first .. v$last }, $target"
                        }
                        else -> continue
                    }
                    method.replaceInstruction(index, replacement)
                    replaced++
                }
            }
        }

        // Fail loudly instead of producing an APK where nothing changed.
        // Tell the extension which surface holds a lease, so it ducks only for
        // video alone and leaves Spaces completely alone.
        LeaseAcquireFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $AUDIO_DUCK_CLASS->onLeaseAcquire(Ljava/lang/Object;)V
            """
        )
        LeaseReleaseFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $AUDIO_DUCK_CLASS->onLeaseRelease(Ljava/lang/Object;)V
            """
        )

        check(replaced > 0) { "Duck other audio: no AudioManager audio-focus call found in this X version" }
    }
}

/** Strings of the "Swipe Patches" section. Piko reads them by resource name. */
private val SETTINGS_STRINGS = linkedMapOf(
    "swipepatches_category_title" to "Extras",
    "swipepatches_group_timeline_title" to "Timeline",
    "swipepatches_group_timeline_summary" to "How the post time looks",
    "swipepatches_pin_time_title" to "Time at the right edge",
    "swipepatches_pin_time_summary" to "Keep the post time at the top right of the post",
    "swipepatches_second_unit_title" to "Minutes and hours",
    "swipepatches_second_unit_summary" to "Show 13h 32m and 1d 23h instead of 13h and 1d",
    "swipepatches_category_summary" to "Timeline, ambient mode, app icon, login token",
    "swipepatches_group_video_title" to "Video viewer",
    "swipepatches_group_video_summary" to "Ambient glow around the video",
    "swipepatches_group_audio_title" to "Audio",
    "swipepatches_group_audio_summary" to "How X video sound behaves with other apps",
    "swipepatches_swipe_title" to "Swipe to fullscreen",
    "swipepatches_swipe_summary" to "Swipe up on a video for fullscreen landscape, swipe down to go back",
    "swipepatches_haptic_title" to "Haptic feedback",
    "swipepatches_haptic_summary" to "Vibrate while swiping",
    "swipepatches_ambient_title" to "Ambient mode",
    "swipepatches_ambient_summary" to "Soft glow around the video, using its own colours",
    "swipepatches_ambient_reach_title" to "Ambient reach",
    "swipepatches_ambient_reach_summary" to "How far the glow spreads around the video",
    "swipepatches_ambient_blur_title" to "Ambient blur",
    "swipepatches_ambient_blur_summary" to "How soft the glow is",
    "swipepatches_reach_short" to "Short",
    "swipepatches_reach_medium" to "Medium",
    "swipepatches_reach_long" to "Long",
    "swipepatches_reach_xlong" to "Extra long",
    "swipepatches_blur_low" to "Low",
    "swipepatches_blur_medium" to "Medium",
    "swipepatches_blur_high" to "High",
    "swipepatches_rotation_title" to "Follow device rotation",
    "swipepatches_rotation_summary" to "Fullscreen landscape follows how the phone is held",
    "swipepatches_audio_title" to "Keep audio playing",
    "swipepatches_audio_summary" to "Do not take audio focus from other apps or stop when they play audio",
    "swipepatches_app_icon_title" to "App icon",
    "swipepatches_app_icon_summary" to "Change the X app icon (Premium icons included)",
    "swipepatches_group_account_title" to "Account",
    "swipepatches_group_account_summary" to "Move your signed-in account between profiles or devices",
    "swipepatches_export_token_title" to "Export login token",
    "swipepatches_export_token_summary" to "Copy the signed-in account as JSON",
    "swipepatches_import_token_title" to "Import login token",
    "swipepatches_import_token_summary" to "Add an account from exported JSON",
)

/** Adds the strings above to res/values/strings.xml. Not selectable on its own. */
private val swipeSettingsStringsPatch = resourcePatch {
    finalize {
        val file = this["res/values/strings.xml"]
        val text = file.readText()
        val missing = SETTINGS_STRINGS.filter { (name, _) -> !text.contains("name=\"$name\"") }
        if (missing.isNotEmpty()) {
            val block = missing.entries.joinToString("\n") { (name, value) ->
                "    <string name=\"$name\">$value</string>"
            }
            val end = text.lastIndexOf("</resources>")
            check(end >= 0) { "Swipe Patches settings: res/values/strings.xml has no </resources>" }
            file.writeText(text.substring(0, end) + block + "\n" + text.substring(end))
        }
    }
}

private val EXTRAS_ICONS = linkedMapOf(
    "xs_ic_clock" to listOf("M12,3a9,9 0,1 0,0.01 0z", "M12,7v5l3.5,2"),
    "xs_ic_video" to listOf("M5,5h14a2,2 0,0 1,2 2v10a2,2 0,0 1,-2 2H5a2,2 0,0 1,-2 -2V7a2,2 0,0 1,2 -2z", "M10,9l5,3l-5,3z"),
    "xs_ic_account" to listOf("M9,4a3.5,3.5 0,1 0,0.01 0z", "M3,20v-1c0,-3.5 3,-5.5 6,-5.5c1,0 2,0.2 2.8,0.6", "M13,16h8M18.5,13.5L21,16l-2.5,2.5", "M21,20h-8M15.500,17.5L13,20l2.500,2.500"),
    "xs_ic_app_icon" to listOf("M4,4h6v6H4z", "M14,4h6v6h-6z", "M4,14h6v6H4z", "M17,14a3,3 0,1 0,0.01 0z"),
    "xs_ic_glow" to listOf("M9,8h6a2,2 0,0 1,2 2v4a2,2 0,0 1,-2 2H9a2,2 0,0 1,-2 -2v-4a2,2 0,0 1,2 -2z", "M12,2v2.500M12,19.500V22M2,12h2.500M19.500,12H22M4.500,4.500L6.500,6.500M17.500,6.500l2,-2M4.500,19.500l2,-2M17.500,17.500l2,2"),
)

/** 24dp line icons on X's stroke grid, for the Extras drawer row and its screen. */
private val extrasIconsPatch = resourcePatch {
    finalize {
        EXTRAS_ICONS.forEach { (name, paths) ->
            val body = paths.joinToString("") { data ->
                "  <path android:pathData=\"$data\" android:strokeColor=\"#FF000000\" android:strokeWidth=\"2\" " +
                    "android:strokeLineCap=\"round\" android:strokeLineJoin=\"round\" />\n"
            }
            val file = this["res/drawable/$name.xml"]
            file.parentFile?.mkdirs()
            file.writeText(
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"24dp\" " +
                    "android:height=\"24dp\" android:viewportWidth=\"24\" android:viewportHeight=\"24\">\n" +
                    body + "</vector>\n"
            )
        }
    }
}

private const val EXTRAS_CLASS = "Lapp/template/extension/xswipe/ExtrasEntry;"

/** One drawer row composable: a title, an icon, a click and a Composer among its parameters. */
private data class ExtrasRow(val owner: String, val name: String, val params: List<String>) {
    val signature get() = params.joinToString("")
}

/**
 * Adds the Extras row above Settings in the side drawer. Every row call is preceded by a call to our
 * helper with the same registers, and the helper draws Extras only for the Settings row.
 *
 * The helper has to run before the row, not after it: Piko adds its own row right after Settings and
 * refuses to do so if anything there still reads the row's registers.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.addExtrasDrawerRow() {
    val function0 = "Lkotlin/jvm/functions/Function0;"
    val composer = "Landroidx/compose/runtime/Composer;"
    val rows = mutableListOf<ExtrasRow>()
    val drawerClasses = mutableListOf<String>()
    val iconsWithId = mutableSetOf<String>()

    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lcom/x/icons/")) {
            // An abstract icon class could not be created at runtime.
            if (!AccessFlags.ABSTRACT.isSet(classDef.accessFlags) && classDef.methods.any { m ->
                    m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("I")
                }
            ) iconsWithId.add(classDef.type)
        }
        if (!classDef.type.startsWith("Lcom/x/main/drawer/")) return@classDefForEach
        drawerClasses.add(classDef.type)
        for (method in classDef.methods) {
            val params = method.parameterTypes.map { it.toString() }
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                params.count { it == "Ljava/lang/String;" } == 1 &&
                params.count { it.startsWith("Lcom/x/icons/") } == 1 &&
                params.count { it == function0 } == 1 &&
                params.count { it == composer } == 1 &&
                params.none { it == "J" || it == "D" } && params.size <= 15
            ) rows.add(ExtrasRow(classDef.type, method.name, params))
        }
    }
    if (rows.isEmpty()) return println("Extras: drawer row method not found, no drawer entry")

    val hooked = mutableSetOf<ExtrasRow>()
    drawerClasses.forEach { type ->
        mutableClassDefBy(type).methods.toList().forEach methods@{ method ->
            // A row that delegates to another row would otherwise draw Extras twice.
            val own = method.parameterTypes.joinToString("") { it.toString() }
            if (rows.any { it.owner == type && it.name == method.name && it.signature == own }) return@methods
            val code = method.implementation?.instructions?.toList() ?: return@methods
            code.indices.reversed().forEach { i ->
                val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                val range = code[i] as? RegisterRangeInstruction ?: return@forEach
                val refSignature = ref.parameterTypes.joinToString("") { it.toString() }
                val row = rows.firstOrNull {
                    it.owner == ref.definingClass && it.name == ref.name && it.signature == refSignature
                } ?: return@forEach
                if (row.params.first { it.startsWith("Lcom/x/icons/") } !in iconsWithId) return@forEach
                val window = "{ v${range.startRegister} .. v${range.startRegister + row.params.size - 1} }"
                // Replace and re-add, so jumps that target the row call also run the helper.
                method.replaceInstruction(
                    i,
                    "invoke-static/range $window, ${row.owner}->xsRow_${row.name}(${row.signature})V"
                )
                method.addInstructions(
                    i + 1,
                    "invoke-static/range $window, ${row.owner}->${row.name}(${row.signature})V"
                )
                hooked.add(row)
            }
        }
    }
    if (hooked.isEmpty()) return println("Extras: no drawer row call found, no drawer entry")

    hooked.forEach { row ->
        val count = row.params.size
        val icon = row.params.first { it.startsWith("Lcom/x/icons/") }
        val iconSlot = row.params.indexOf(icon)
        // The first int after the Composer is the "changed" mask; zero makes Compose compare again.
        val changedSlot = (row.params.indexOf(composer) + 1 until count).firstOrNull { row.params[it] == "I" }

        // v0..v(count-1) are the row's arguments, v(count) is scratch, the parameters follow.
        val helper = ImmutableMethod(
            row.owner, "xsRow_${row.name}", row.params.map { ImmutableMethodParameter(it, null, null) }, "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            ImmutableMethodImplementation(count * 2 + 1, emptyList(), emptyList(), emptyList())
        ).toMutable()

        val body = StringBuilder()
        body.appendLine("move-object/from16 v0, v${count + 1 + iconSlot}")
        body.appendLine("invoke-static { v0 }, $EXTRAS_CLASS->isSettingsRow(Ljava/lang/Object;)Z")
        body.appendLine("move-result v0")
        body.appendLine("if-eqz v0, :done")
        row.params.forEachIndexed { slot, type ->
            val source = "v${count + 1 + slot}"
            when {
                type == "Ljava/lang/String;" -> {
                    body.appendLine("invoke-static {}, $EXTRAS_CLASS->title()Ljava/lang/String;")
                    body.appendLine("move-result-object v$slot")
                }
                slot == iconSlot -> {
                    body.appendLine("invoke-static {}, $EXTRAS_CLASS->iconId()I")
                    body.appendLine("move-result v$count")
                    body.appendLine("new-instance v$slot, $icon")
                    body.appendLine("invoke-direct { v$slot, v$count }, $icon-><init>(I)V")
                }
                type == function0 -> {
                    body.appendLine("invoke-static {}, $EXTRAS_CLASS->click()Ljava/lang/Object;")
                    body.appendLine("move-result-object v$slot")
                    body.appendLine("check-cast v$slot, $function0")
                }
                slot == changedSlot -> body.appendLine("const/16 v$slot, 0")
                type.startsWith("L") || type.startsWith("[") ->
                    body.appendLine("move-object/from16 v$slot, $source")
                else -> body.appendLine("move/from16 v$slot, $source")
            }
        }
        body.appendLine("invoke-static/range { v0 .. v${count - 1} }, ${row.owner}->${row.name}(${row.signature})V")
        body.appendLine(":done")
        body.appendLine("return-void")

        helper.addInstructions(0, body.toString())
        mutableClassDefBy(row.owner).methods.add(helper)
    }
}

/** A bytecode patch of its own: only its blocks have the BytecodePatchContext the drawer code needs. */
private val extrasDrawerPatch = bytecodePatch {
    dependsOn(xExtensionPatch)
    finalize {
        addExtrasDrawerRow()
        writeExtrasVersion()
    }
}

/** Puts this bundle's version, read from the patches file manifest, into the extension. */
private fun app.morphe.patcher.patch.BytecodePatchContext.writeExtrasVersion() {
    val manifests = object {}.javaClass.classLoader?.getResources("META-INF/MANIFEST.MF") ?: return
    var version: String? = null
    for (url in manifests) {
        val attributes = url.openStream().use { java.util.jar.Manifest(it) }.mainAttributes
        if (attributes.getValue("Name") == "X Swipe Patches") version = attributes.getValue("Version")
    }
    val found = version ?: return println("Extras: bundle version not found")
    mutableClassDefBy(EXTRAS_CLASS).methods.first { it.name == "version" }.addInstructions(
        0,
        """
            const-string v0, "$found"
            return-object v0
        """
    )
}

@Suppress("unused")
val swipePatchesSettingsPatch = patch(
    name = "Patch settings",
    description = "Mission accomplished: X 12.53 added native swipe to dismiss, so our swipe patches retired. Adds a settings section to Piko's settings (Piko NewX) with the Ambient mode switch (plus its reach and blur), the app icon row and the login token export/import rows. Needs the Piko NewX settings patch in the same build.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch, swipeSettingsStringsPatch, extrasIconsPatch, extrasDrawerPatch)

    // finalize runs after every patch has executed, so Piko's settings classes are in the app by then
    // whatever order the patches are applied in.
    finalize {
        val registry = try {
            mutableClassDefBy(PIKO_SETTINGS_REGISTRY)
        } catch (e: Exception) {
            error("Swipe Patches settings needs Piko's NewX settings patch in the same build (SettingsRegistry was not found).")
        }
        val load = registry.methods.singleOrNull { method ->
            method.name == "load" && method.parameterTypes.isEmpty() && method.returnType == "V"
        } ?: error("Swipe Patches settings: SettingsRegistry.load() was not found")

        load.addInstructions(0, "invoke-static {}, $SETTINGS_CLASS->register()V")
    }
}


// ---------------------------------------------------------------------------------------------
// Translate in text selection (X 12.53.0-prod.01)
// Paste this block at the very END of XPatches.kt. Imports are already in the file.
// ---------------------------------------------------------------------------------------------

private const val TRANSLATE_CLASS = "Lapp/template/extension/xswipe/TranslateSelection;"
private const val SELECTION_CALLBACK = "Lcom/x/urt/items/post/textselection/a;"
private const val SELECTION_TOOLBAR = "Lcom/x/urt/items/post/textselection/b;"

/** X's own text-selection menu (ActionMode.Callback2): builds Copy / Select all / Ask Grok / Mute. */
private object SelectionMenuCreateFingerprint : Fingerprint(
    definingClass = SELECTION_CALLBACK,
    name = "onCreateActionMode",
    returnType = "Z",
    parameters = listOf("Landroid/view/ActionMode;", "Landroid/view/Menu;"),
)

/** Click handler of the same menu. */
private object SelectionMenuClickFingerprint : Fingerprint(
    definingClass = SELECTION_CALLBACK,
    name = "onActionItemClicked",
    returnType = "Z",
    parameters = listOf("Landroid/view/ActionMode;", "Landroid/view/MenuItem;"),
)

@Suppress("unused")
val translateSelectionPatch = patch(
    name = "Translate in text selection",
    description = "Adds a Translate button to the text-selection menu of posts (next to Copy and Ask Grok). It opens the selected text in Google Translate.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // 1) Add the menu item, right before the method returns.
        //    Registers: v0 = 0 (group), p2 = the Menu; v2, v3, v4 are free at this point.
        val create = SelectionMenuCreateFingerprint.method
        val returnIndex = create.implementation!!.instructions.count() - 1
        create.addInstructions(
            returnIndex,
            """
                const v2, 0x7fff0003
                const/4 v3, 0x2
                invoke-static {}, $TRANSLATE_CLASS->label()Ljava/lang/CharSequence;
                move-result-object v4
                invoke-interface {p2, v0, v2, v3, v4}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;
            """
        )

        // 2) Handle the click. X's own items copy the selection to the clipboard and then pass the
        //    text to a Function1 stored in the toolbar (b.f); we do the same with our own Function1.
        //    Inserted right after "move-result v3" (the item id), before X's own switch.
        val click = SelectionMenuClickFingerprint.method
        val getItemIdIndex = click.implementation!!.instructions.toList().indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.definingClass == "Landroid/view/MenuItem;" && reference.name == "getItemId"
        }
        check(getItemIdIndex >= 0) { "Translate in text selection: MenuItem.getItemId() call not found" }

        click.addInstructions(
            getItemIdIndex + 2,
            """
                const v0, 0x7fff0003
                if-ne v3, v0, :xs_not_translate
                iget-object v0, p0, $SELECTION_CALLBACK->c:$SELECTION_TOOLBAR
                iget-object v3, v0, $SELECTION_TOOLBAR->a:Landroid/view/View;
                invoke-static {v3}, $TRANSLATE_CLASS->create(Landroid/view/View;)Ljava/lang/Object;
                move-result-object v3
                check-cast v3, Lkotlin/jvm/functions/Function1;
                iput-object v3, v0, $SELECTION_TOOLBAR->f:Lkotlin/jvm/functions/Function1;
                iget-object v3, v0, $SELECTION_TOOLBAR->e:Lkotlin/jvm/functions/Function0;
                if-eqz v3, :xs_copied
                invoke-interface {v3}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
                :xs_copied
                invoke-virtual {p1}, Landroid/view/ActionMode;->finish()V
                const/4 v0, 0x1
                return v0
                :xs_not_translate
                nop
            """
        )
    }
}

/**
 * The composable that builds the PiP params for the video viewer, X 12.53.0-prod.01
 * (com.x.media.playback.ui.c.d). It only returns params when all of these hold: the caller
 * allows PiP for this media (p2, which short videos do not get; long ones do), the
 * background-playback state flow (p3) reads true, the video is not muted (p0) and it is
 * playing (inside y0). Names change every release.
 */
private object PipParamsFingerprint : Fingerprint(
    definingClass = "Lcom/x/media/playback/ui/c;",
    name = "d",
    returnType = "Lcom/x/media/playback/pip/r;",
    parameters = listOf(
        "Z",
        "Lcom/x/media/playback/ui/y0;",
        "Z",
        "Lkotlinx/coroutines/flow/e3;",
        "Ljava/lang/Float;",
        "Landroidx/compose/ui/unit/k;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)

/* Disabled 2026-12-20: X 12.53 added native swipe to dismiss; kept for possible revival.
@Suppress("unused")
val pipShortVideosPatch = patch(
    name = "PiP for short videos",
    description = "Short videos also go picture-in-picture when you leave X while they play, the same way long videos already do. It still has to be playing and unmuted.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // Allow PiP for this media and feed the gate a background state that always reads true
        // (h3.c is MutableStateFlow(Boolean.TRUE); coroutines names are obfuscated in X).
        // The muted and playing checks inside stay, so paused or muted videos and off-screen
        // pages still do not register PiP.
        PipParamsFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x1
                invoke-static {}, $EXTENSION_CLASS;->pipFlow()Ljava/lang/Object;
                move-result-object p3
                check-cast p3, Lkotlinx/coroutines/flow/e3;
                invoke-static {p4}, $EXTENSION_CLASS;->pipAspect(Ljava/lang/Float;)Ljava/lang/Float;
                move-result-object p4
                invoke-static {p5}, $EXTENSION_CLASS;->pipSize(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p5
                check-cast p5, Landroidx/compose/ui/unit/k;
            """
        )
    }
}
*/

/** Adds the LoginTokenActivity launcher entry. Not selectable on its own. */
private val loginTokenManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity").apply {
                setAttribute("android:name", "app.template.extension.xswipe.LoginTokenActivity")
                setAttribute("android:label", "X Login Token")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                setAttribute("android:taskAffinity", "app.template.xswipe.logintoken")
                setAttribute("android:launchMode", "singleTask")
                setAttribute("android:excludeFromRecents", "true")
            }
            application.appendChild(activity)
        }
    }
}

private const val SWIPE_DISMISS_CLASS = "Lapp/template/extension/xswipe/SwipeVideoDismiss;"
private const val FEATURE_SWITCHES_IMPL = "Lcom/x/featureswitches/FeatureSwitchesRepositoryImpl;"

/**
 * Boolean feature-switch reads, X 12.53.0-prod.01. The interface
 * (Lcom/x/featureswitches/FeatureSwitchesRepository;) is not obfuscated and its
 * implementation keeps the same method names, so both reads are matched by name.
 */
private object FeatureSwitchGetBooleanFingerprint : Fingerprint(
    definingClass = FEATURE_SWITCHES_IMPL,
    name = "getBoolean",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

private object FeatureSwitchPeekBooleanFingerprint : Fingerprint(
    definingClass = FEATURE_SWITCHES_IMPL,
    name = "peekBoolean",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

@Suppress("unused")
val swipeVideoToDismissPatch = patch(
    name = "Swipe video to dismiss",
    description = "Enables the any-direction swipe-to-dismiss video gesture (lean flights: grab the video, throw it any way, it follows your finger) on accounts where X has not enabled it yet. It forces X's shared-element transition feature switches on; every other feature switch is left untouched.",
    default = false
) {
    category("Video & audio")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // At the very start of both boolean switch reads: if the key (p1) is one of
        // the shared-element switches, return true before X looks at the server
        // value. v0 is a free local in both methods (4 registers, 3 ins).
        val forceTrue = """
            invoke-static {p1}, $SWIPE_DISMISS_CLASS->isForced(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :xs_switch_not_forced
            const/4 v0, 0x1
            return v0
            :xs_switch_not_forced
            nop
        """
        FeatureSwitchGetBooleanFingerprint.method.addInstructions(0, forceTrue)
        FeatureSwitchPeekBooleanFingerprint.method.addInstructions(0, forceTrue)
    }
}

@Suppress("unused")
val loginTokenPatch = patch(
    name = "Import/Export login token",
    description = "Exports the signed-in account as JSON from Piko settings and imports it from the sign-in screen in another profile or device, for when the Play Integrity login check blocks signing in. The exported text is a full credential.",
    default = true
) {
    category("Account & access")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch, loginTokenManifestPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, Lapp/template/extension/xswipe/LoginTokenHooks;->install(Landroid/app/Application;)V"
        )
    }
}

/**
 * One row of participant avatars in a Space. In 12.53 it lives in
 * com.x.spaces.ui.room.b with a flow/j parameter; in 12.54.3 R8 moved it to
 * mlkit_vision_common.o6 with flow/k, so it is matched by shape.
 */
private fun MutableMethod.isSmoothSpacesRowMethod(): Boolean {
    val parameters = parameterTypes.map { it.toString() }
    return returnType == "V" && parameters.size == 13 &&
        parameters[0] == "Ljava/util/List;" && parameters[1] == "I" &&
        parameters[2] == "Z" && parameters[3] == "Z" &&
        parameters[4] == "Ljava/lang/Long;" && parameters[5] == "Z" &&
        parameters[6] == "Lkotlin/jvm/functions/Function1;" &&
        parameters[7].startsWith("Lkotlinx/coroutines/flow/") &&
        parameters[8] == "Ljava/lang/String;" &&
        parameters[9] == "Landroidx/compose/ui/Modifier;" &&
        parameters[10] == "Landroidx/compose/runtime/Composer;" &&
        parameters[11] == "I" && parameters[12] == "I"
}

private const val SPACE_SLIDE_CLASS = "Lapp/template/extension/xswipe/SpaceSlide;"

@Suppress("unused")
val smoothSpacesPatch = patch(
    name = "Smooth Spaces movement",
    description = "Avatars in a Space slide to their new place instead of jumping.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        val oldRoom = mutableClassDefBy("Lcom/x/spaces/ui/room/b;")
        val is1253 = oldRoom.methods.any { it.isSmoothSpacesRowMethod() }
        val room = if (is1253) oldRoom else mutableClassDefBy(
            "Lcom/google/android/gms/internal/mlkit_vision_common/o6;"
        )
        val method = room.methods.first { it.isSmoothSpacesRowMethod() }
        val instructions = method.implementation!!.instructions.toList()
        // The call that draws one cell: its first parameter is the participant, its seventh
        // the cell's Modifier.
        val index = instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            reference?.parameterTypes?.firstOrNull()?.toString() == "Lcom/x/spaces/model/u;"
        }
        require(index >= 0) { "Spaces participant cell not found" }
        val user = (instructions[index] as RegisterRangeInstruction).startRegister
        val modifier = user + 6

        method.addInstructions(
            index,
            """
                invoke-static/range {v$user .. v$user}, $SPACE_SLIDE_CLASS->user(Ljava/lang/Object;)V
                invoke-static/range {v$modifier .. v$modifier}, $SPACE_SLIDE_CLASS->wrap(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$modifier
                check-cast v$modifier, Landroidx/compose/ui/Modifier;
            """
        )
    }
}

private const val SPACE_ORDER_CLASS = "Lapp/template/extension/xswipe/SpaceOrder;"

@Suppress("unused")
val speakerOrderPatch = patch(
    name = "Open mics first",
    description = "In a Space, speakers with an open mic are listed before muted speakers, after the host and co-hosts.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        var hooked = 0
        // The room and its sheet split the participant list into rows with chunked().
        // 12.53: both calls in room/b. 12.54.3: o6 (sheet grid) and e6 (room).
        val oldRoom = mutableClassDefBy("Lcom/x/spaces/ui/room/b;")
        val is1253 = oldRoom.methods.any { it.isSmoothSpacesRowMethod() }
        val gridClasses = if (is1253) {
            listOf(oldRoom)
        } else {
            listOf(
                mutableClassDefBy("Lcom/google/android/gms/internal/mlkit_vision_common/o6;"),
                mutableClassDefBy("Lcom/google/android/gms/internal/mlkit_vision_common/e6;"),
            )
        }
        for (gridClass in gridClasses) for (method in gridClass.methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for (index in instructions.indices.reversed()) {
                val instruction = instructions[index]
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (reference.name != "chunked") continue
                val list = when (instruction) {
                    is FiveRegisterInstruction -> instruction.registerC
                    is RegisterRangeInstruction -> instruction.startRegister
                    else -> continue
                }
                method.addInstructions(
                    index,
                    """
                        invoke-static/range {v$list .. v$list}, $SPACE_ORDER_CLASS->sort(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$list
                        check-cast v$list, Ljava/util/List;
                    """
                )
                hooked++
            }
        }
        check(hooked == 2) { "Open mics first: participant list not found" }
    }
}

private const val GLASS_SPACES_CLASS = "Lapp/template/extension/xswipe/GlassSpaces;"

/**
 * Frosted-glass Spaces, X 12.53.0-prod.01.
 *
 * The minimized Spaces bar is already a glass surface in X's own code: it is
 * a content slot inside the glass bottom-bar container, rendered with the
 * dedicated "Dock" glass style (16dp backdrop blur, stronger tint than the
 * nav pill), and that container only exists when
 * android_x_lite_glass_bottom_nav_enabled is on. That switch rolls out per
 * account, so on accounts without it the dock falls back to the legacy bar.
 * Forcing the glass switches on (same technique as Swipe video to dismiss)
 * gives the dock - and the header band / floating app bar - X's own glass.
 *
 * The expanded Spaces room has no glass modifier or switch in 12.53, so it
 * is not changed by this patch.
 */
@Suppress("unused")
val frostedGlassSpacesPatch = patch(
    name = "Floating frosted glass navigation bar",
    description = "Turns on X's frosted glass navigation bar (floating, like the iOS 27 navigation bar) and header, with the minimized Spaces bar glassed too, for accounts where X has not enabled them yet.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // Same injection point as Swipe video to dismiss; unique label so
        // both patches can be enabled together.
        val forceTrue = """
            invoke-static {p1}, $GLASS_SPACES_CLASS->isForced(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :xs_glass_not_forced
            const/4 v0, 0x1
            return v0
            :xs_glass_not_forced
            nop
        """
        FeatureSwitchGetBooleanFingerprint.method.addInstructions(0, forceTrue)
        FeatureSwitchPeekBooleanFingerprint.method.addInstructions(0, forceTrue)
    }
}

private const val FORCE_BLUR_CLASS = "Lapp/template/extension/xswipe/ForceBlur;"

/**
 * Blur-level decision, X 12.53.0-prod.01.
 *
 * DeviceCapabilitiesProvider.resolveSupportedBlurLevel delegates to this
 * static: fewer than 6 cores returns NONE, fewer than 8 cores skips blur
 * entirely, and the visible RAM must clear the server-tuned
 * progressive_blur / progressive_alpha thresholds (defaults 6GB / 4GB,
 * and visible RAM is below the marketed size, so a 6GB phone lands in
 * the reduced alpha tier and many mid-range SoCs on the low-end list
 * get no blur at all). It is the only caller path that produces the
 * level, so returning PROGRESSIVE_BLUR here covers every consumer.
 * The separate suppression gates downstream (power save, reduce
 * transparency, thermal) are deliberately left untouched.
 */
private object BlurLevelFingerprint : Fingerprint(
    definingClass = "Lcom/x/main/largescreen/t;",
    name = "j",
    returnType = "Lcom/x/device/clustering/c;",
    parameters = listOf("I", "F", "Lcom/x/android/utils/webview/c;"),
    filters = listOf(
        fieldAccess(
            opcode = com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT,
            definingClass = "Lcom/x/device/clustering/c;",
            name = "PROGRESSIVE_BLUR"
        ),
        fieldAccess(
            opcode = com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT,
            definingClass = "Lcom/x/device/clustering/c;",
            name = "NONE"
        )
    ),
)

/* Nearly horizontal swipe switches home timelines.
   Disabled 2026-12-24 at user request; hidden from Morphe list, kept for possible revival.
@Suppress("unused")
val forceProgressiveBlurPatch = patch(
    name = "Force progressive blur",
    description = "For low-end phones where X disables blur by default: enable this to force the full progressive blur effect. May affect performance and battery on weak devices.",
    default = false
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // v0 is a free local in the decision method (4 registers, 3 ins).
        BlurLevelFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/x/device/clustering/c;->PROGRESSIVE_BLUR:Lcom/x/device/clustering/c;
                return-object v0
            """
        )

        // The Haze renderer itself is behind x_lite_infra_haze_blur_enabled;
        // force that one switch on too so a server-side opt-out cannot drop
        // the glass back to opaque. Same injection point as the glass patch,
        // unique label so all of them can be enabled together.
        val forceTrue = """
            invoke-static {p1}, $FORCE_BLUR_CLASS->isForced(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :xs_force_blur_not_forced
            const/4 v0, 0x1
            return v0
            :xs_force_blur_not_forced
            nop
        """
        FeatureSwitchGetBooleanFingerprint.method.addInstructions(0, forceTrue)
        FeatureSwitchPeekBooleanFingerprint.method.addInstructions(0, forceTrue)
    }
}
*/


// Spaces listener playback is HLS through a dedicated ExoPlayer handed to
// com.x.spaces.audio.c (classes13); video audibility flips go through
// com.x.media.playback.audiofocus.j (classes2). Names are X 12.53 obfuscation.
private object SpacesPlayerCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/x/spaces/audio/c;",
    name = "h",
    returnType = "V",
    parameters = listOf("Landroidx/media3/exoplayer/j0;"),
)

private object SpacesPlayerReleasedFingerprint : Fingerprint(
    definingClass = "Lcom/x/spaces/audio/c;",
    name = "d",
    returnType = "V",
    parameters = listOf("Landroidx/media3/exoplayer/j0;"),
)

private object VideoAudibleFingerprint : Fingerprint(
    definingClass = "Lcom/x/media/playback/audiofocus/j;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lcom/x/media/playback/audiofocus/d;", "Z"),
)

private object VideoTrackerGoneFingerprint : Fingerprint(
    definingClass = "Lcom/x/media/playback/audiofocus/j;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lcom/x/media/playback/audiofocus/d;"),
)

// Persistent video-settings component. Its class name moved between
// releases (settings/persistent/c in 12.53, .../d in 12.54.3, and the first
// parameter's holder playback/b -> playback/a), so it is matched by
// constructor shape plus the muted-preference string, not by class name.
private object PersistentVideoSettingsFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/x/media/playback/",
        "Lcom/arkivanov/decompose/e;",
        "Lcom/x/common/api/q;",
        "Lcom/x/media/playback/fs/a;",
        "Lcom/x/media/playback/settings/persistent/j;",
        "Ljava/lang/Boolean;",
    ),
    filters = listOf(
        app.morphe.patcher.string("persistent_video_settings_muted")
    ),
)

@Suppress("unused")
val duckSpacesForVideoPatch = patch(
    name = "Quiet Space, video unmuted",
    description = "While you listen to a Space, a video opens unmuted and the Space lowers to 10% volume so the video is clear. Muting or closing the video brings the Space back to full volume.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        SpacesPlayerCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $DUCK_SPACES_CLASS->registerSpacesPlayer(Ljava/lang/Object;)V"
        )
        SpacesPlayerReleasedFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $DUCK_SPACES_CLASS->unregisterSpacesPlayer(Ljava/lang/Object;)V"
        )
        VideoAudibleFingerprint.method.addInstructions(
            0,
            "invoke-static {p1, p2}, $DUCK_SPACES_CLASS->onVideoAudible(Ljava/lang/Object;Z)V"
        )
        VideoTrackerGoneFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $DUCK_SPACES_CLASS->onVideoTrackerGone(Ljava/lang/Object;)V"
        )

        // Auto-unmute in a Space: the settings component seeds its initial
        // muted state with `if (isInSpace) muted = true else ...`, ignoring
        // the saved/explicit value. Flip that one constant to false so the
        // video opens unmuted; the audible flip above then ducks the Space.
        // Verified identical in 12.53 and 12.54.3 (26 registers, 7 ins):
        //   iget-object v12, v1, playback/<holder>;.f:flow/<...>;
        //   ... getValue/Boolean.booleanValue -> v12
        //   if-eqz v12, +4 ; const/4 v13, 1 ; goto <seed state>
        // The register is read back from the instruction, not assumed.
        val settings = PersistentVideoSettingsFingerprint.method
        val instructions = settings.implementation!!.instructions.toList()
        val mutedTrue = instructions.indices.filter { index ->
            index in 8 until instructions.lastIndex &&
                instructions[index - 1].opcode ==
                    com.android.tools.smali.dexlib2.Opcode.IF_EQZ &&
                instructions[index].opcode ==
                    com.android.tools.smali.dexlib2.Opcode.CONST_4 &&
                (instructions[index] as?
                    com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)
                    ?.narrowLiteral == 1 &&
                instructions[index + 1].opcode ==
                    com.android.tools.smali.dexlib2.Opcode.GOTO &&
                (index - 8 until index).any { j ->
                    val field = (instructions[j] as? ReferenceInstruction)?.reference as?
                        com.android.tools.smali.dexlib2.iface.reference.FieldReference
                    field?.name == "f" &&
                        field.definingClass.startsWith("Lcom/x/media/playback/") &&
                        field.type.startsWith("Lkotlinx/coroutines/flow/")
                }
        }
        check(mutedTrue.size == 1) {
            "Quiet Space, video unmuted: isInSpace muted=true branch " +
                "not found exactly once in this X version"
        }
        val mutedRegister = (instructions[mutedTrue.single()] as
            com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        settings.replaceInstruction(mutedTrue.single(), "const/4 v$mutedRegister, 0x0")
    }
}

private const val CLEAN_SHARE_CLASS = "Lapp/template/extension/xswipe/CleanShareLinks;"

/**
 * The function that appends the share-source code ("s=" plus the
 * destination code: 19 for copy, 08 for WhatsApp, and so on) to a copied
 * or externally shared link. It is a static helper merged into an
 * obfuscated holder class whose name and method name move between
 * releases (mlkit_vision_text_common/e0.i in 12.53,
 * mlkit_vision_barcode/pf.q in 12.54.3), so it is matched by its stable
 * signature - the destination enum keeps its real package - plus the
 * "s=" string, which occurs in exactly this one method in both versions.
 * Both the copy-link path and the external-share path call it.
 */
private object ShareSourceAppendFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/x/share/impl/attribution/k;",
    ),
    filters = listOf(
        app.morphe.patcher.string("s=")
    ),
)

@Suppress("unused")
val cleanShareLinksPatch = patch(
    name = "Clean share links",
    description = "Copied and shared post links carry no tracking: X does not create an attributed share link that identifies you as the sharer, and no s= source code is added to the link.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // Force the share-attribution switch off at the same injection
        // point as the glass patch, but reversed: X then takes its own
        // attribution-off path and never asks the server for a tracked
        // link. Unique label so all switch patches can be enabled together.
        val forceFalse = """
            invoke-static {p1}, $CLEAN_SHARE_CLASS->isDisabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :xs_clean_share_not_disabled
            const/4 v0, 0x0
            return v0
            :xs_clean_share_not_disabled
            nop
        """
        FeatureSwitchGetBooleanFingerprint.method.addInstructions(0, forceFalse)
        FeatureSwitchPeekBooleanFingerprint.method.addInstructions(0, forceFalse)

        // The source-code append must not gain an early return: Piko's
        // NewX custom-sharing-domain patch fingerprints this same method
        // (getCode, "s=", concat, return) and requires exactly one
        // return-object, so a second return fails its patching outright.
        // Instead the four-part concat call right after the "s=" string
        // is swapped in place for our helper with the identical
        // signature, which returns only the link. The method's shape -
        // instruction sequence and single return - is unchanged, so
        // Piko's fingerprint still matches whichever bundle runs first,
        // and its domain rewrite then applies to the cleaned link.
        val append = ShareSourceAppendFingerprint.method
        val instructions = append.implementation!!.instructions.toList()
        val sourceKeyIndices = instructions.mapIndexedNotNull { index, instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as?
                com.android.tools.smali.dexlib2.iface.reference.StringReference
            index.takeIf { reference?.string == "s=" }
        }
        check(sourceKeyIndices.size == 1) {
            "Clean share links: \"s=\" not found exactly once in the " +
                "share-source append method in this X version"
        }
        val concatIndex = sourceKeyIndices.single() + 1
        val concat = instructions.getOrNull(concatIndex)
        val concatReference = (concat as? ReferenceInstruction)?.reference as? MethodReference
        check(
            concatReference != null &&
                concatReference.returnType == "Ljava/lang/String;" &&
                concatReference.parameterTypes.map { it.toString() } ==
                List(4) { "Ljava/lang/String;" }
        ) {
            "Clean share links: four-part concat after \"s=\" not found " +
                "in this X version"
        }
        val target = "$CLEAN_SHARE_CLASS->withoutSourceCode(" +
            "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;" +
            "Ljava/lang/String;)Ljava/lang/String;"
        val replacement = when (concat) {
            is FiveRegisterInstruction -> {
                val registers = listOf(
                    concat.registerC, concat.registerD, concat.registerE,
                    concat.registerF, concat.registerG,
                ).take(concat.registerCount)
                check(registers.size == 4) {
                    "Clean share links: concat register count is not 4"
                }
                "invoke-static { ${registers.joinToString(", ") { "v$it" }} }, $target"
            }
            is RegisterRangeInstruction -> {
                check(concat.registerCount == 4) {
                    "Clean share links: concat register count is not 4"
                }
                val first = concat.startRegister
                val last = first + concat.registerCount - 1
                "invoke-static/range { v$first .. v$last }, $target"
            }
            else -> error("Clean share links: concat is not an invoke in this X version")
        }
        append.replaceInstruction(concatIndex, replacement)
    }
}
