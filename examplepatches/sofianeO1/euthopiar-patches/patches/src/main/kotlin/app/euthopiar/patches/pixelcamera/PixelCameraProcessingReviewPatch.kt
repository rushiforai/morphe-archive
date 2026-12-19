package app.euthopiar.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIEWER = "Lcom/google/android/patch/cameralooks/TomtePhotoViewer;"
private const val WAIT = "Lapp/euthopiar/extension/pixelcamera/ProcessingWait;"

private fun Method.callsPrepareReview() = implementation?.instructions?.any {
    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
    ref?.definingClass == VIEWER && ref.name == "prepareReview"
} == true

@Suppress("unused")
val pixelCameraProcessingReviewPatch = patch(
    name = "Processing animation",
    description = "Toccando l'anteprima mentre la foto è ancora in elaborazione (HDR+ o AI), apre la foto in stile " +
        "Google Foto con un luccichio e la scritta \"Elaborazione…\"; quando è pronta compare la versione finale con " +
        "una dissolvenza. Sostituisce il toast \"Elaborazione in corso\". " +
        "Richiede l'APK già patchato con le patch Pixel Camera di Akshayykadam.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        var viewerFound = false
        val callers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type == VIEWER) viewerFound = true
            if (classDef.methods.any { it.callsPrepareReview() }) callers += classDef.type
        }
        check(viewerFound) { "Visualizzatore foto (TomtePhotoViewer) non trovato: serve l'APK con le patch di Akshayykadam." }
        check(callers.isNotEmpty()) { "Apertura dell'anteprima non trovata." }

        // 1. Toast -> anello animato e apertura automatica (prepareReview(Activity p0, Intent p1, boolean p2)).
        val prepare = mutableClassDefBy(VIEWER).methods.single { it.name == "prepareReview" }
        val instructions = prepare.implementation!!.instructions.toList()
        val showIndex = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/widget/Toast;" && ref.name == "show"
        }
        check(showIndex >= 0) { "Toast di elaborazione non trovato." }
        check(instructions[showIndex + 1].opcode == Opcode.RETURN) { "Istruzione dopo il toast inattesa." }
        prepare.replaceInstruction(
            showIndex,
            "invoke-static { p0, p1 }, $WAIT->start(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        // 1b. Ogni "return true" finale (const/4 vX, 1 / return vX): chiede a ProcessingWait se aprire subito.
        val list = prepare.implementation!!.instructions.toList()
        val trueReturns = list.indices.filter { i ->
            val c = list[i]
            c.opcode == Opcode.CONST_4 && (c as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 1 &&
                list.getOrNull(i + 1)?.opcode == Opcode.RETURN &&
                (list[i + 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA ==
                (c as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        }
        trueReturns.reversed().forEach { i ->
            val r = (list[i] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            prepare.replaceInstruction(
                i,
                "invoke-static { p0, p1 }, $WAIT->allowOpen(Landroid/app/Activity;Landroid/content/Intent;)Z",
            )
            prepare.addInstruction(i + 1, "move-result v$r")
        }

        // 1c. Apertura di Google Foto senza la transizione condivisa (sui telefoni non Pixel "rimbalza"):
        //     il controllo della versione di Foto ("6.12") diventa falso e si usa la dissolvenza semplice.
        callers.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.callsPrepareReview() }.forEach { method ->
                val ins = method.implementation!!.instructions.toList()
                val constIdx = ins.indexOfFirst {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference).string == "6.12"
                }
                if (constIdx < 0) return@forEach
                val moveIdx = (constIdx + 1 until minOf(ins.size, constIdx + 4)).firstOrNull { ins[it].opcode == Opcode.MOVE_RESULT }
                    ?: return@forEach
                val r = (ins[moveIdx] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                method.addInstruction(moveIdx + 1, if (r <= 15) "const/4 v$r, 0x0" else "const/16 v$r, 0x0")
            }
        }

        // 1d. L'animazione propria della fotocamera (FilmstripTransitionLayout) diventa invisibile:
        //     altrimenti si vedono due animazioni insieme alla nostra.
        callers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val ins = method.implementation?.instructions?.toList() ?: return@forEach
                ins.withIndex().filter { (_, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.name == "setVisibility" && ref.definingClass.endsWith("/FilmstripTransitionLayout;")
                }.map { it.index }.reversed().forEach { i ->
                    val r = (ins[i] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
                    method.addInstruction(i + 1, "invoke-static { v$r }, $WAIT->muteTransition(Landroid/view/View;)V")
                }
            }
        }

        // 2. All'apertura dell'anteprima ricordiamo la vista della miniatura (parametro View).
        callers.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.callsPrepareReview() }.forEach { method ->
                val base = if (method.accessFlags and 0x8 != 0) 0 else 1
                val bitmapIndex = method.parameterTypes.indexOfFirst { it.toString() == "Landroid/graphics/Bitmap;" }
                if (bitmapIndex >= 0) {
                    val b = bitmapIndex + base
                    method.addInstruction(0, "invoke-static/range { p$b .. p$b }, $WAIT->setPreview(Landroid/graphics/Bitmap;)V")
                }
                val viewIndex = method.parameterTypes.indexOfFirst { it.toString() == "Landroid/view/View;" }
                if (viewIndex < 0) return@forEach
                val p = viewIndex + base
                method.addInstruction(0, "invoke-static/range { p$p .. p$p }, $WAIT->setThumbnail(Landroid/view/View;)V")
            }
        }
    }
}
