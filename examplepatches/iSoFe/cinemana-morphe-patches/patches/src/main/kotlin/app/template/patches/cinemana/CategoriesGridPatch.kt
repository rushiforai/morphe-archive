package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object CategoryWorksLifecycle59 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/ux;",
    name = "onViewCreated",
)
private object CategoryWorksBinding59 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/b35;",
    name = "i",
)
private object CategoriesGridBindingFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/ni1;",
    name = "i",
)

@Suppress("unused")
val categoriesGridPatch = patch(
    name = "Categories grid for landscape tablets",
    description = "Shows four category cards per row and two full rows in landscape on tablets; original categories and actions are retained.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        // FragmentCategoriesBindingImpl.i uses fo3.c(recycler, Integer(2)).
        // Only change the span argument at this call site; leave the shared helper untouched.
        val method = CategoriesGridBindingFingerprint.method
        val calls = method.implementation!!.instructions.toList().withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                (insn as ReferenceInstruction).reference.let {
                    it is MethodReference && it.definingClass == "Lcom/shabakaty/downloader/fo3;" &&
                        it.name == "c" && it.parameterTypes.size == 2
                }
        }
        if (calls.size != 1) throw PatchException("Native categories grid binding changed")
        val call = calls.single()
        val registers = call.value as FiveRegisterInstruction
        method.addInstructions(
            call.index, """
                invoke-static { v${registers.registerC}, v${registers.registerD} }, Lapp/template/extension/CategoriesGrid;->configure(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object v${registers.registerD}
            """.trimIndent()
        )
        // Only mark the category movies / TV fragment; the shared VideosLayout
        // binding remains native for every other recycler.
        val works = CategoryWorksLifecycle59.method
        val body = works.implementation!!.instructions.toList()
        if (body.last().opcode != Opcode.RETURN_VOID)
            throw PatchException("Native category works lifecycle changed")
        works.addInstructions(body.lastIndex,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/CategoriesGrid;->markWorks(Ljava/lang/Object;)V")

        val worksBinding = CategoryWorksBinding59.method
        val worksCalls = worksBinding.implementation!!.instructions.toList().withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                (insn as ReferenceInstruction).reference.let {
                    it is MethodReference && it.definingClass == "Lcom/shabakaty/downloader/fo3;" &&
                        it.name == "c" && it.parameterTypes.size == 2
                }
        }
        if (worksCalls.size != 1) throw PatchException("Native works span binding changed")
        val worksCall = worksCalls.single()
        val wr = worksCall.value as FiveRegisterInstruction
        worksBinding.addInstructions(worksCall.index, """
            invoke-static { v${wr.registerC}, v${wr.registerD} }, Lapp/template/extension/CategoriesGrid;->worksSpan(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object v${wr.registerD}
        """.trimIndent())
    }
}
