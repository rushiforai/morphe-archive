package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode

private object ListsCreated62 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/hj;",
    name = "onViewCreated",
)
private object ListsDestroyed62 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/hj;",
    name = "onDestroyView",
)
private object ListsCard62 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/g42;",
    name = "i",
)
private const val LISTS62 = "Lapp/template/extension/ListsOverview;"

@Suppress("unused")
val listsOverviewPatch = patch(
    name = "Account lists overview for landscape tablets",
    description = "Shows native favorites, watch later and watched lists in horizontal poster previews with original View All destinations.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        val created = ListsCreated62.method
        val returns = created.implementation!!.instructions.toList()
            .mapIndexedNotNull { i, ins -> if (ins.opcode == Opcode.RETURN_VOID) i else null }
        if (returns.size != 1) throw PatchException("Native list fragment lifecycle changed")
        created.addInstruction(returns.single(),
            "invoke-static/range { p0 .. p0 }, $LISTS62->install(Ljava/lang/Object;)V")
        ListsDestroyed62.method.addInstruction(0,
            "invoke-static/range { p0 .. p0 }, $LISTS62->destroy(Ljava/lang/Object;)V")
        val bind = ListsCard62.method
        val bindReturns = bind.implementation!!.instructions.toList()
            .mapIndexedNotNull { i, ins -> if (ins.opcode == Opcode.RETURN_VOID) i else null }
        if (bindReturns.size != 1) throw PatchException("Native horizontal card binding changed")
        bind.addInstruction(bindReturns.single(),
            "invoke-static/range { p0 .. p0 }, $LISTS62->onCardBound(Ljava/lang/Object;)V")
    }
}
