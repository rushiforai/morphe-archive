package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef

internal fun BytecodePatchContext.patchVideoViewerGestures() {
    val layouts = mutableListOf<ClassDef>()
    boundClassForEach("VideoViewerPatch:1") { cls ->
        if (cls.superclass == "Landroid/widget/LinearLayout;" && cls.methods.any {
            it.name == "setOnGestureListener"
        }) layouts.add(cls)
    }
    check(layouts.size == 1) { "Video gesture layout changed (${layouts.size})" }
    val fields = layouts.single().fields.map { it.type }.toSet()
    val recognizers = mutableListOf<ClassDef>()
    boundClassForEach("VideoViewerPatch:2") { cls ->
        if (cls.type in fields && cls.methods.any {
            it.parameterTypes == listOf("Landroid/view/MotionEvent;") && it.returnType == "Z"
        } && cls.methods.any {
            it.name == "<init>" && it.parameterTypes.size == 2
                && it.parameterTypes[0] == "Landroid/content/Context;"
        }) recognizers.add(cls)
    }
    check(recognizers.size == 1) { "Video gesture recognizer changed (${recognizers.size})" }
    val name = recognizers.single().type.removePrefix("L").removeSuffix(";").replace('/', '.')
    val bridge = mutableClassDefBy("Lapp/morphe/extension/chmate/VideoViewerGestures;")
        .methods.single { it.name == "recognizerClassName" }
    bridge.replaceInstruction(0, "const-string v0, \"$name\"")
}
