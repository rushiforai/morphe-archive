package app.template.patches.opera.settings

import app.template.patches.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.opera.OPERA_MINI_DIRECT_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.*

import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.opera.SNAPSHOT_STABLE
import app.template.patches.opera.SNAPSHOT_BETA
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s

private fun Instruction.text() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun unsupported(what: String): Nothing = throw PatchException("Unrecognized $what layout")

@Suppress("unused")
val miniNoWallet = patch(
    name = "Mini without MiniPay and mobile missions",
    description = "For new installs without a wallet only. Disable MiniPay initialization and mobile missions. Do not use if you need wallet access.",
    default = false,
) {
    compatibleWith(OPERA_MINI_DIRECT_COMPATIBILITY)
    execute {
        val targets = setOf("Lq7p;", "Lcom/opera/android/minipay/f;", "Llkp;")
        val seen = mutableSetOf<String>()
        classDefForEach { cls ->
            if (cls.type !in targets) return@classDefForEach
            val name = when (cls.type) {
                "Lq7p;" -> "c"
                "Llkp;" -> "isEnabled"
                else -> "g"
            }
            val m = mutableClassDefBy(cls).methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
                ?: unsupported(cls.type)
            val code = m.implementation?.instructions?.toList() ?: unsupported(name)
            when (name) {
                "g" -> {
                    // The existing absent-provider path keeps the integration field null.
                    if (m.returnType != "V" || code.first().opcode != Opcode.MONITOR_ENTER ||
                        code.none { it.text() == "com.opera.android.minipay.MiniPayIntegrationImpl\$Provider" } ||
                        code.none { it.fieldRef()?.type == "Lmsl;" }) unsupported(name)
                    m.addInstructions(0, "return-void")
                }
                "isEnabled" -> {
                    if (m.returnType != "Z" || code.none { it.text() == "mobile_missions_enabled" }) unsupported(name)
                    m.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                }
                else -> {
                    val result = code.indices.filter { code[it].opcode == Opcode.MOVE_RESULT &&
                        code[it-1].methodRef()?.definingClass == "Lu3x;" && code[it-1].methodRef()?.returnType == "Z" }
                    if (result.size != 2 || code.mapNotNull { it.fieldRef() }.filter { it.type == "Lu3x\$a;" }.map { it.name } != listOf("f","g"))
                        unsupported(name)
                    for (index in result) {
                        if ((code[index] as OneRegisterInstruction).registerA != 0) unsupported(name)
                        m.replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, 0, 0))
                    }
                }
            }
            seen += cls.type
        }
        if (seen != targets) unsupported("MiniPay")
        patchLog.info("MiniPay provider, availability and missions disabled")
    }
}

@Suppress("unused")
val quietPro = patch(
    name = "Hide VPN Pro banners",
    description = "Suppress the Pro menu banner subscription and collapse the dedicated VPN Pro banner view. Leaves VPN connections and safety dialogs alone.",
    default = false,
) {
    compatibleWith(SNAPSHOT_STABLE, SNAPSHOT_BETA)
    execute {
        var hooks = 0
        classDefForEach { cls ->
            when (cls.type) {
                "Lfdd;", "Lsed;" -> {
                    val m = mutableClassDefBy(cls).methods.singleOrNull { it.name == "onCreate" &&
                        it.implementation?.instructions?.any { op ->
                            op.text() == "updateBannerView(Lcom/opera/android/mainmenu/MainMenuVpnProBannerState;)V"
                        } == true } ?: return@classDefForEach
                    val code = m.implementation!!.instructions
                    if (m.returnType != "V" || code.last().opcode != Opcode.RETURN_VOID ||
                        code.size != 17 || code[code.size-2].methodRef()?.returnType != "V") unsupported("menu banner")
                    m.addInstructions(0, "return-void")
                    hooks++
                }
                "Lcom/opera/android/custom_views/VpnProBanner;" -> {
                    val m = mutableClassDefBy(cls).methods.singleOrNull { it.name == "s" &&
                        it.parameterTypes.map { t -> t.toString() } == listOf("Ljava/lang/String;") } ?: unsupported("Pro banner")
                    if (m.returnType != "V" || m.implementation?.instructions?.first()?.fieldRef()?.definingClass != cls.type)
                        unsupported("Pro banner")
                    m.addInstructions(0, "const/16 p1, 0x8\ninvoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V\nreturn-void")
                    hooks++
                }
            }
        }
        if (hooks != 2) unsupported("Pro UI")
        patchLog.info("Found both VPN Pro banner hooks")
    }
}

@Suppress("unused")
val localAppearance = patch(
    name = "Local appearance without daily check-ins",
    description = "Use bundled wallpaper and icon choices without waiting for points. Leaves account balances and purchase records alone.",
    default = false,
) {
    compatibleWith(SNAPSHOT_STABLE, SNAPSHOT_BETA)
    execute {
        val wallpaper = setOf("Lj44;", "Ljx1;", "Lv0n;", "Lwtn;", "Lfxn;", "Lqx1;", "Ls44;", "Lzsn;")
        val found = mutableSetOf<String>()
        var icons = 0
        classDefForEach { cls ->
            if (cls.type !in wallpaper && cls.type !in setOf("Lrr1;", "Lzr1;")) return@classDefForEach
            for (m in mutableClassDefBy(cls).methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (cls.type in wallpaper) {
                    for ((i, op) in code.withIndex()) {
                        val ref = op.methodRef() ?: continue
                        if (ref.definingClass !in setOf("Lw25;", "Lj35;") || ref.name != "a" ||
                            ref.parameterTypes.isNotEmpty() || ref.returnType != "Z") continue
                        val result = code[i + 1] as? OneRegisterInstruction ?: unsupported("wallpaper")
                        if (result.opcode != Opcode.MOVE_RESULT || result.registerA > 15 || !found.add(cls.type))
                            unsupported("wallpaper")
                        m.replaceInstruction(i+1, BuilderInstruction11n(Opcode.CONST_4, result.registerA, 1))
                    }
                } else if (code.any { it.text() == "rewards.claimed_app_icons" }) {
                    // Only the two locked flags passed to the local icon row model.
                    val byPc = mutableMapOf<Int,Int>()
                    var pc = 0
                    for ((i, op) in code.withIndex()) { byPc[pc] = i; pc += op.codeUnits }
                    fun at(offset: Int) = code[byPc.getValue(offset)]
                    if (at(159).fieldRef()?.definingClass !in setOf("Lx25;", "Lk35;") ||
                        at(159).fieldRef()?.name != "b" || at(264).methodRef()?.name != "contains" ||
                        at(169).methodRef()?.definingClass != at(283).methodRef()?.definingClass ||
                        at(283).methodRef()?.name != "<init>") unsupported("icon list")
                    for ((offset, reg) in listOf(163 to 14, 270 to 21)) {
                        val op = at(offset)
                        if ((op as? NarrowLiteralInstruction)?.narrowLiteral != 1 ||
                            (op as OneRegisterInstruction).registerA != reg) unsupported("icon lock")
                        m.replaceInstruction(byPc.getValue(offset), BuilderInstruction21s(Opcode.CONST_16, reg, 0))
                    }
                    icons++
                }
            }
        }
        if (found.size != 4 || icons != 1) unsupported("appearance")
        patchLog.info("Local appearance: four wallpaper checks and two icon flags")
    }
}
