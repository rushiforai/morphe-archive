package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode

private object Downloads65Page : Fingerprint(definingClass = "Lcom/shabakaty/downloader/pz0;", name = "onViewCreated")
private object Downloads65Items : Fingerprint(definingClass = "Lcom/shabakaty/downloader/bx0;", name = "onViewCreated")
private object Downloads65Groups : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ew0;", name = "onViewCreated")
private object Downloads65ItemBind : Fingerprint(definingClass = "Lcom/shabakaty/downloader/o42;", name = "i")
private object Downloads65GroupBind : Fingerprint(definingClass = "Lcom/shabakaty/downloader/q42;", name = "i")
private object Downloads65Open : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ew0;", name = "w1")
private object Downloads65MovieMenu : Fingerprint(definingClass = "Lcom/shabakaty/downloader/bx0;", name = "D0")
private object Downloads66GroupMenu : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ew0;", name = "s")
private object Downloads67bPausedMenu : Fingerprint(definingClass = "Lcom/shabakaty/downloader/gx0;", name = "t")
private object Downloads65Capture : Fingerprint(definingClass = "Lcom/shabakaty/downloader/qx0;", name = "h")
private const val D65 = "Lapp/template/extension/Downloads65;"

@Suppress("unused")
val downloads65Patch = patch(
    name = "Downloads redesign for landscape tablets",
    description = "Compact native download rows, artwork, floating tabs, collection management and the live season queue.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        val hooks = listOf(
            Downloads65Page.method to "page",
            Downloads65Items.method to "listPage",
            Downloads65Groups.method to "listPage",
            Downloads65ItemBind.method to "bindItem",
            Downloads65GroupBind.method to "bindGroup",
        )
        for ((method, hook) in hooks) {
            val returns = method.implementation!!.instructions.toList()
                .mapIndexedNotNull { i, ins -> if (ins.opcode == Opcode.RETURN_VOID) i else null }
            if (returns.size != 1) throw PatchException("Downloads65 native return changed: " + hook)
            method.addInstruction(returns.single(), "invoke-static/range { p0 .. p0 }, $D65->$hook(Ljava/lang/Object;)V")
        }
        Downloads65Open.method.addInstructions(0, """
            invoke-static { p0, p1 }, $D65->openGroup(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :downloads65_native
            return-void
            :downloads65_native
            nop
        """.trimIndent())
        Downloads65MovieMenu.method.addInstructions(0, """
            invoke-static { p0, p1, p2, p3 }, $D65->movieMenu(Ljava/lang/Object;Ljava/lang/Object;Landroid/view/View;Landroid/view/View;)Z
            move-result v0
            if-eqz v0, :downloads65_native
            return-void
            :downloads65_native
            nop
        """.trimIndent())
        Downloads66GroupMenu.method.addInstructions(0, """
            invoke-static { p0, p1 }, $D65->groupMenu(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :downloads66_native
            return-void
            :downloads66_native
            nop
        """.trimIndent())
        Downloads67bPausedMenu.method.addInstructions(0, """
            invoke-static { p0 }, $D65->pausedMenu(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :downloads67b_native
            sget-object v0, Lcom/shabakaty/downloader/qv4;->a:Lcom/shabakaty/downloader/qv4;
            return-object v0
            :downloads67b_native
            nop
        """.trimIndent())
        Downloads65Capture.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, Lapp/template/extension/DownloadArtwork65;->capture(Ljava/lang/Object;Ljava/lang/Object;)V")
    }
}
