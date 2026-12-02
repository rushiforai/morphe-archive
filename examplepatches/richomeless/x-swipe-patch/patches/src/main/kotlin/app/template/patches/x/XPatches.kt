package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/template/extension/xswipe/SwipeFullscreenPatch"
private const val AMBIENT_CLASS = "Lapp/template/extension/xswipe/AmbientGlow"
private const val ORIENTATION_CLASS = "Lapp/template/extension/xswipe/OrientationFollow"

internal val COMPATIBILITY_X = Compatibility(
    name = "X",
    packageName = "com.twitter.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x000000,
    targets = listOf(
        AppTarget(version = "12.46.1-prod.01")
    )
)

/**
 * Event handler lambda of the X video viewer (androidx.compose.runtime.p2 after R8 merging).
 * The only constructor of that class with these 9 captured parameters. X 12.46.1-prod.01 only.
 * (12.43.0 used androidx.compose.material3.m3 with m1/k/t1/n; the names change every release.)
 */
private object ViewerHandlerConstructorFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/runtime/p2;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/runtime/n1;",
        "Lcom/x/video/tab/m;",
        "Lkotlin/jvm/functions/Function1;",
        "Landroidx/compose/runtime/n1;",
        "Landroidx/compose/runtime/n1;",
        "Landroidx/compose/runtime/u1;",
        "Lkotlinx/coroutines/channels/m;",
        "Landroidx/compose/runtime/n1;",
        "Landroidx/compose/runtime/n1;",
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
private val xExtensionPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
}

@Suppress("unused")
val swipeFullscreenPatch = patch(
    name = "Swipe to fullscreen",
    description = "In the video viewer, swipe up to enter fullscreen landscape and swipe down to return to portrait.",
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

        // 2) Capture the viewer event handler and the "fullscreen clicked" event (m7.a).
        //    Insert-only before return-void, reusing the existing local register v0.
        val constructor = ViewerHandlerConstructorFingerprint.method
        val returnIndex = constructor.implementation!!.instructions.count() - 1
        constructor.addInstructions(
            returnIndex,
            """
                invoke-static {p0}, $EXTENSION_CLASS;->register(Ljava/lang/Object;)V
                sget-object v0, Lcom/x/video/tab/m7;->a:Lcom/x/video/tab/m7;
                invoke-static {v0}, $EXTENSION_CLASS;->setEvent(Ljava/lang/Object;)V
            """
        )
    }
}

@Suppress("unused")
val ambientModePatch = patch(
    name = "Ambient mode",
    description = "Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch.",
    default = false
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $AMBIENT_CLASS;->install(Landroid/app/Application;)V"
        )
    }
}

@Suppress("unused")
val followRotationPatch = patch(
    name = "Follow device rotation",
    description = "Fullscreen landscape follows how the phone is held: with the right side of the phone down the video enters reverse landscape, and flipping the phone 180 degrees in fullscreen flips the video with it, both ways. Works together with \"Swipe to fullscreen\".",
    default = false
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
