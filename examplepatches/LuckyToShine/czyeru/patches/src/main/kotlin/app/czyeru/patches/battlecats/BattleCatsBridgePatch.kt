package app.czyeru.patches.battlecats

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/BattleCatsBridge;"
internal const val MY_ACTIVITY = "Ljp/co/ponos/battlecats/MyActivity;"

/** MyActivity is named by the native code (JNI), so its class and method names are stable. */
internal object MyActivityOnCreateFingerprint : Fingerprint(
    definingClass = MY_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

private fun lifecycle(name: String) = Fingerprint(
    definingClass = MY_ACTIVITY,
    name = name,
    returnType = "V",
    parameters = emptyList()
)

private object OnActivityResultFingerprint : Fingerprint(
    definingClass = MY_ACTIVITY,
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;")
)

private object BreadcrumbFingerprint : Fingerprint(
    definingClass = MY_ACTIVITY,
    name = "firebaseCrashlyticsLeaveBreadcrumb",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

/** The renderer class name comes from R8, so it is found by the native draw call. */
private object DrawFrameFingerprint : Fingerprint(
    name = "onDrawFrame",
    returnType = "V",
    parameters = listOf("Ljavax/microedition/khronos/opengles/GL10;"),
    filters = listOf(methodCall(definingClass = MY_ACTIVITY, name = "appUpdateDraw"))
)

/**
 * The game's GLSurfaceView. The only place real touches enter: macro taps call appTouch directly
 * on the GL thread and never pass through here.
 */
private object TouchEventFingerprint : Fingerprint(
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/MotionEvent;", name = "getActionMasked"),
        methodCall(definingClass = "Landroid/opengl/GLSurfaceView;", name = "queueEvent")
    ),
    custom = { _, classDef -> classDef.superclass == "Landroid/opengl/GLSurfaceView;" }
)

private fun newBitmap(parameter: String) = Fingerprint(
    definingClass = MY_ACTIVITY,
    name = "newBitmap",
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf(parameter)
)

/**
 * Not shown in the patch list. Passes the game's lifecycle, scene markers, frames, touches and
 * decoded images to the extension. Does nothing until a feature registers a listener.
 */
val battleCatsBridgePatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        MyActivityOnCreateFingerprint.method.addInstructions(
            0, "invoke-static { p0 }, $EXTENSION_CLASS->onCreate(Landroid/app/Activity;)V"
        )
        listOf("onResume", "onPause", "onDestroy").forEach { name ->
            lifecycle(name).method.addInstructions(
                0, "invoke-static { p0 }, $EXTENSION_CLASS->$name(Landroid/app/Activity;)V"
            )
        }

        // onActivityResult has 3 locals, so v0 is free at the start.
        OnActivityResultFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1, p2, p3 }, $EXTENSION_CLASS->onActivityResult(IILandroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        // These methods may have no locals, so only parameters are used, before they are reused.
        BreadcrumbFingerprint.method.addInstructions(
            0, "invoke-static { p1 }, $EXTENSION_CLASS->onBreadcrumb(Ljava/lang/String;)V"
        )
        DrawFrameFingerprint.method.addInstructions(
            0, "invoke-static { }, $EXTENSION_CLASS->onFrame()V"
        )
        TouchEventFingerprint.method.addInstructions(
            0, "invoke-static { p1 }, $EXTENSION_CLASS->onUserTouch(Landroid/view/MotionEvent;)V"
        )

        listOf("Ljava/nio/ByteBuffer;", "Ljava/lang/String;").forEach { parameter ->
            newBitmap(parameter).method.apply {
                val returns = instructions.indices.filter {
                    getInstruction(it).opcode == Opcode.RETURN_OBJECT
                }
                if (returns.isEmpty()) throw PatchException("newBitmap($parameter) has no return")
                // Last first, so that earlier indices stay valid. The returned register is reused.
                returns.asReversed().forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS->onBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                            move-result-object v$register
                        """
                    )
                }
            }
        }
    }
}
