package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun BytecodePatchContext.patchDatTerminalUrl(version: String) {
    if (version != "0.8.10.242 dev") return
    val owner = mutableClassDefBy("Lo/showSkipButton;")
    val types = listOf("[C", "I", "I", "[Ljava/lang/String;", "[Ljava/lang/Object;", "[I", "I")
    val signature = types.joinToString("")
    val native = "Ljp/syoboi/utils/NativeUtils;->parseDatLine(${signature})I"
    val bridge = "${owner.type}->haiagaruParseDatLine(${signature})I"
    var sites = 0
    owner.methods.forEach { method ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.indices.reversed().forEach { index ->
            val insn = code[index]
            if ((insn as? ReferenceInstruction)?.reference?.toString() != native) return@forEach
            val range = insn as RegisterRangeInstruction
            check(range.registerCount == types.size)
            method.replaceInstruction(index,
                "invoke-static/range {v${range.startRegister} .. v${range.startRegister + 6}}, $bridge")
            sites++
        }
    }
    check(sites == 3) { "242 DAT parser call sites changed: $sites" }
    val method = MutableMethod(ImmutableMethod(owner.type, "haiagaruParseDatLine",
        types.map { ImmutableMethodParameter(it, emptySet(), null) }, "I",
        0x9, emptySet(), emptySet(),
        ImmutableMethodImplementation(9, emptyList(), emptyList(), emptyList())))
    method.addInstructions(0, """
        invoke-static {p0, p1, p2, p6}, Lapp/morphe/extension/chmate/DatTerminalUrl;->protect([CIII)[C
        move-result-object v0
        if-eq v0, p0, :parse
        move-object p0, v0
        const/4 p1, 0x0
        array-length p2, p0
        :parse
        invoke-static/range {p0 .. p6}, $native
        move-result v0
        return v0
    """.trimIndent())
    owner.methods.add(method)
}
