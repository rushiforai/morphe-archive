// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraLogicalCameraPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/morphe/extension/pixelcamera/LogicalCamera;"
private const val NOT_FOUND = "Physical camera with matching ID not found: "

private fun Method.notFoundString(): Int? = implementation?.instructions?.indexOfFirst {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NOT_FOUND
}?.takeIf { it >= 0 }

@Suppress("unused")
val pixelCameraLogicalCameraPatch = patch(
    description = "Il OnePlus riporta i risultati degli scatti con l'ID della fotocamera logica (0) invece di quello " +
        "dell'obiettivo fisico usato. La fotocamera usa i dati dell'obiettivo che sta scattando (o, se non è indicato, " +
        "quello principale), " +
        "così HDR+ riceve i dati di calibrazione di un obiettivo vero e può elaborare e salvare le foto.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        var owner: String? = null
        classDefForEach { classDef ->
            if (owner == null && classDef.methods.any { it.notFoundString() != null }) owner = classDef.type
        }
        val type = owner ?: throw IllegalStateException("Ricerca dell'obiettivo fisico non trovata in questa versione.")

        mutableClassDefBy(type).methods.filter { it.notFoundString() != null }.forEach { method ->
            check(method.accessFlags and AccessFlags.STATIC.value != 0) { "Metodo inatteso (non statico)." }
            check(method.returnType == method.parameterTypes.first().toString()) { "Metodo inatteso (tipo di ritorno)." }
            val instructions = method.implementation!!.instructions.toList()
            val start = method.notFoundString()!!
            val throwIndex = (start until instructions.size).first { instructions[it].opcode == Opcode.THROW }
            val reg = (instructions[throwIndex] as OneRegisterInstruction).registerA
            val type0 = method.parameterTypes.first().toString()

            // throw -> restituisce le caratteristiche della fotocamera logica salvate all'inizio del metodo.
            // L'istruzione throw viene sostituita (non spostata), così i salti che portano lì restano validi.
            method.replaceInstruction(throwIndex, "invoke-static { }, $EXTENSION->recall()Ljava/lang/Object;")
            method.addInstructions(
                throwIndex + 1,
                """
                move-result-object v$reg
                check-cast v$reg, $type0
                return-object v$reg
                """,
            )
            // L'ID della fotocamera dei risultati (vpd.b()) passa da LogicalCamera.physicalId: se è la fotocamera
            // logica diventa il suo obiettivo principale, così la ricerca trova un obiettivo fisico.
            val resultType = method.parameterTypes[2].toString()
            method.implementation!!.instructions.toList().withIndex()
                .filter { (i, ins) ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == resultType && ref.returnType == "Ljava/lang/String;" &&
                        ref.parameterTypes.isEmpty() &&
                        method.implementation!!.instructions.elementAtOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                }
                .map { it.index }
                .reversed()
                .forEach { i ->
                    val call = method.implementation!!.instructions.elementAt(i)
                    val r = (method.implementation!!.instructions.elementAt(i + 1) as OneRegisterInstruction).registerA
                    // Registro che contiene ancora il risultato dello scatto (se non è stato sovrascritto).
                    val src = (call as? FiveRegisterInstruction)?.takeIf { it.registerCount == 1 }?.registerC
                    val smali = if (src != null && src != r && src <= 15 && r <= 15) {
                        "invoke-static { v$src, v$r }, $EXTENSION->physicalId(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"
                    } else {
                        "invoke-static/range { v$r .. v$r }, $EXTENSION->physicalId(Ljava/lang/String;)Ljava/lang/String;"
                    }
                    method.addInstructions(
                        i + 2,
                        """
                        $smali
                        move-result-object v$r
                        """,
                    )
                }

            // Il registro del primo parametro può essere riusato più avanti: lo salviamo subito.
            method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $EXTENSION->remember(Ljava/lang/Object;)V")
        }

        // Ritaglio per HDR+ nelle coordinate dell'obiettivo fisico attivo (tele): evita lo zoom applicato due volte.
        mutableClassDefBy(type).methods.filter { m ->
            m.returnType == "Landroid/graphics/Rect;" && m.parameterTypes.size == 1 &&
                m.accessFlags and AccessFlags.STATIC.value == 0 &&
                m.implementation?.instructions?.any {
                    val f = (it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
                    f?.definingClass == "Landroid/hardware/camera2/CaptureResult;" && f.name == "SCALER_CROP_REGION"
                } == true
        }.forEach { method ->
            val impl = method.implementation!!
            val returns = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
            returns.reversed().forEach { (i, r) ->
                check(r <= 15) { "Ritaglio HDR+: registro inatteso." }
                method.addInstructions(
                    i,
                    """
                    invoke-static { v$r }, $EXTENSION->physicalCrop(Landroid/graphics/Rect;)Landroid/graphics/Rect;
                    move-result-object v$r
                    """,
                )
            }
            // Il risultato (p1) può essere sovrascritto più avanti: lo ricordiamo subito.
            method.addInstruction(0, "invoke-static/range { p1 .. p1 }, $EXTENSION->rememberResult(Ljava/lang/Object;)V")
        }
    }
}
