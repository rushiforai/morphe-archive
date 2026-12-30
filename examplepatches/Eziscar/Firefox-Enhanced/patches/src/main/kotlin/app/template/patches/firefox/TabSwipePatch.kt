package app.template.patches.firefox

import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val HANDLER =
    "Lorg/mozilla/fenix/components/toolbar/gestures/ToolbarHorizontalGesturesHandler;"

@Suppress("unused")
val tabSwipePatch = patch(
    name = "Smoother tab swipe",
    description = "A thinner gap, softer motion and matching bars when swiping between tabs.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    dependsOn(browserStatePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val onCreate = mutableClassDefBy("Lorg/mozilla/fenix/HomeActivity;").methods
            .firstOrNull {
                it.name == "onCreate" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
            } ?: throw PatchException("HomeActivity.onCreate not found.")
        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/TabSwipe;->install(Landroid/app/Activity;)V",
        )

        // Firefox's thumbnail taker, so the tab tray's previews can be refreshed at once.
        var taker = ""
        var request = ""
        classDefForEach { classDef ->
            if (classDef.fields.none { it.type == "Lmozilla/components/concept/engine/EngineView;" }) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                    method.instructionsOrNull?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "capture_attempted"
                    } == true
                ) {
                    taker = classDef.type
                    request = method.name
                }
            }
        }
        if (taker.isEmpty()) throw PatchException("Thumbnail taker not found.")
        mutableClassDefBy(taker).methods.filter { it.name == "<init>" }.forEach { init ->
            val made = init.instructionsOrNull!!.toList().indexOfFirst {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.name == "<init>" && call.definingClass == "Ljava/lang/Object;"
            }
            if (made >= 0) {
                init.addInstructions(
                    made + 1,
                    "invoke-static/range { p0 .. p0 }, Lapp/template/extension/Snapshots;->thumbnails(Ljava/lang/Object;)V",
                )
            }
        }
        mutableClassDefBy("Lapp/template/extension/Snapshots;").methods.first { it.name == "requestName" }
            .addInstructions(0, "const-string v0, \"$request\"\nreturn-object v0")

        // The gap between the two pages.
        document("res/values/dimens.xml").use { xml ->
            val dimens = xml.getElementsByTagName("dimen")
            val gap = (0 until dimens.length).map { dimens.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "browser_fragment_gesture_preview_offset" }
                ?: throw PatchException("Tab swipe gap not found.")
            gap.textContent = "14dp"
        }

        val animator = mutableClassDefBy(HANDLER).methods.firstOrNull { it.name == "getAnimator" }
            ?: throw PatchException("Tab swipe animation not found.")
        val code = animator.instructionsOrNull!!.toList()
        val end = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val register = (code[end] as OneRegisterInstruction).registerA
        animator.addInstructions(
            end,
            "invoke-static/range { v$register .. v$register }, " +
                "Lapp/template/extension/TabSwipe;->glide(Landroid/animation/ValueAnimator;)V",
        )
    }
}
