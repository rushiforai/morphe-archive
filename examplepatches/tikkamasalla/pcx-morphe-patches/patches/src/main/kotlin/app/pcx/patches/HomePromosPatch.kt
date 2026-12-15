package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val FILTER = "Lapp/pcx/ext/PcxFilter;"

/**
 * Every SDUI page (Home, Search, Browse, My Shop, ...) builds its zones in sduipage.provider.d (c = from the server
 * layout, d = append/refresh, a = per-zone dedup). The three ArrayList.add calls there are swapped for PcxFilter.pageAdd,
 * which drops ad slots on every page and, on the Home page only, everything except the My Shop carousel.
 * The Home view model marks its own provider instance (PcxFilter.markHome(provider)); pageAdd decides from the provider it is given
 * (d.d passes `this`; the static d.a, which only runs inside c, reads the provider c parked on the thread). No global flags.
 */
@Suppress("unused")
val hideHomePromosPatch = bytecodePatch(
    name = "Hide home promos",
    description = "Home keeps only the Pickup/Delivery header, the My Shop section and account-data blocks (order status, points, time slot, alerts, lists); ad slots (media*) are removed on every page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/extension.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        fun redirectAdd(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, providerReg: Int?) {
            val ins = method.instructionList()
            val idx = ins.indexOfFirst { it.methodRef()?.let { r -> r.name == "add" && r.definingClass == "Ljava/util/ArrayList;" } == true }
            if (idx < 0) throw PatchException("no ArrayList.add in ${method.definingClass}->${method.name}")
            val call = ins[idx] as FiveRegisterInstruction
            if (providerReg == null) {
                // static d.a(List): no provider in scope, pageAdd(c, o) reads the one c parked on this thread
                method.replaceInstruction(idx, "invoke-static { v${call.registerC}, v${call.registerD} }, $FILTER->pageAdd(Ljava/util/Collection;Ljava/lang/Object;)Z")
            } else {
                method.replaceInstruction(idx, "invoke-static { v${call.registerC}, v${call.registerD}, v$providerReg }, $FILTER->pageAdd(Ljava/util/Collection;Ljava/lang/Object;Ljava/lang/Object;)Z")
            }
        }
        // the cart adds its own ad slot (UiComponent SHOPPABLE_DISPLAY "NEXT_GEN_ON_CART") to its item list: skip that add
        val cart = CartNextGenAdFingerprint.method
        val cins = cart.instructionList()
        val strIdx = cins.indexOfFirst { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference.let { r -> r is com.android.tools.smali.dexlib2.iface.reference.StringReference && r.string == "NEXT_GEN_ON_CART" } }
        val addIdx = (strIdx until cins.size).first { cins[it].methodRef()?.let { r -> r.name == "add" && r.definingClass == "Ljava/util/ArrayList;" } == true }
        val addCall = cins[addIdx] as FiveRegisterInstruction
        cart.replaceInstruction(addIdx, "invoke-static { v${addCall.registerC}, v${addCall.registerD} }, $FILTER->skip(Ljava/util/Collection;Ljava/lang/Object;)Z")
        // Home view model: tell the filter WHICH provider instance serves Home (the receiver register of its provider.c call)
        val home = HomeExecutePageRequestFingerprint.method
        val homeIns = home.instructionList()
        val callIdx = homeIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == PAGE_PROVIDER && r.name == "c" } == true }
        if (callIdx < 0) throw PatchException("Home view model: provider.c call not found")
        val providerReg = (homeIns[callIdx] as FiveRegisterInstruction).registerC
        home.addInstructionsAtLabel(callIdx, "invoke-static/range { v$providerReg .. v$providerReg }, $FILTER->markHome(Ljava/lang/Object;)V")
        // c: remember the provider on this thread for the static dedup d.a (which only ever runs inside c), and clear it on every exit
        val build = PageProviderBuildFingerprint.method
        build.addInstructions(0, "invoke-static/range { p0 .. p2 }, $FILTER->beginPage(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V")
        val returns = build.instructionList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.isEmpty()) throw PatchException("provider.c has no return-void")
        for (i in returns.reversed()) build.addInstructionsAtLabel(i, "invoke-static { }, $FILTER->endPage()V")
        // d(List): the add loop gets the provider (this). d copies p0 into a low register first (move-object/from16 vN, p0); vN stays this.
        val append = PageProviderAppendFingerprint.method
        val first = append.instructionList().first()
        val p0Reg = append.implementation!!.registerCount - 2
        if (first.opcode != Opcode.MOVE_OBJECT_FROM16 || (first as TwoRegisterInstruction).registerB != p0Reg)
            throw PatchException("provider.d: expected move-object/from16 vN, p0 as the first instruction")
        val thisReg = (first as TwoRegisterInstruction).registerA
        if (append.instructionList().drop(1).any { it is OneRegisterInstruction && it.opcode.setsRegister() && it.registerA == thisReg })
            throw PatchException("provider.d: v$thisReg (this) is overwritten")
        redirectAdd(append, thisReg)
        redirectAdd(PageProviderDedupFingerprint.method, null)
    }
}
