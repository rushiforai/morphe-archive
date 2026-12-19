package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SECTION_EXTENSION = "Lapp/template/extension/DetailsSections;"

private object CastBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/t05;",
    name = "i",
)
private object RelatedBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/b35;",
    name = "i",
)
private object RelatedLimitFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/fo3;",
    name = "a",
)
private object ActorItemBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/t52;",
    name = "i",
)

@Suppress("unused")
val detailsSectionsPatch = patch(
    name = "Details cast and related rows for tablets",
    description = "In tablet landscape, shows the cast and related titles as scrollable rows, " +
        "with improved actor pictures and compact credits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")

    execute {
        CastBindFingerprint.method.addInstructions(
            0, "invoke-static/range { p0 .. p0 }, $SECTION_EXTENSION->onCastBind(Ljava/lang/Object;)V",
        )
        RelatedBindFingerprint.method.addInstructions(
            0, "invoke-static/range { p0 .. p0 }, $SECTION_EXTENSION->onRelatedBind(Ljava/lang/Object;)V",
        )
        // Only the related recycler gets a null display limit; the original app's list and button are unchanged.
        RelatedLimitFingerprint.method.addInstructions(
            0, """
                invoke-static { p0, p1, p2 }, $SECTION_EXTENSION->relatedLimit(Landroid/view/View;Ljava/util/List;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p2
            """.trimIndent(),
        )
        // Actor binding t52 reads the thumbnail into v5 from ob4 model v4; p0 is v11.
        // Find the actual field read instead of relying on an instruction offset.
        val actor = ActorItemBindFingerprint.method
        val instructions = actor.implementation!!.instructions.toList()
        val matches = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as ReferenceInstruction).reference.let {
                    it is FieldReference && it.definingClass == "Lcom/shabakaty/downloader/ob4;" &&
                        it.name == "v" && it.type == "Ljava/lang/String;"
                }
        }
        if (matches.size != 1 || actor.implementation!!.registerCount != 12)
            throw PatchException("Cinemana actor thumbnail read changed")
        val read = matches.single()
        val registers = read.value as TwoRegisterInstruction
        actor.addInstructions(
            read.index + 1, """
                invoke-static { v${registers.registerB}, v${registers.registerA}, p0 }, $SECTION_EXTENSION->actorImage(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v${registers.registerA}
            """.trimIndent(),
        )
    }
}
