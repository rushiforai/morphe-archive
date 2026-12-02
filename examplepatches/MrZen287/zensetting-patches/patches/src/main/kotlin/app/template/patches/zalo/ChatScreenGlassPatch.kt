package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ChatGlassScreen : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    name = "n5",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

private object FocusedSearchGlassScreen : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/searchglobal/SearchGlobalView;",
    name = "n5",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

private object FocusedSearchV3GlassScreen : Fingerprint(
    definingClass = "Lcom/zing/zalo/globalsearch/view/GlobalSearchViewV3;",
    name = "n5",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

@Suppress("unused")
val chatScreenGlassPatch = bytecodePatch(
    name = "Màn chat kính lỏng",
    description = "Áp dụng kính lỏng cho thanh đầu cuộc trò chuyện và thanh soạn tin và màn tìm kiếm, dùng chung thông số với dock trong Zen Setting.",
    default = true,
) {
    compatibleWith(Compatibility(name = "Zalo", packageName = "com.zing.zalo",
        targets = listOf(AppTarget(version = "26.11.01"))))
    dependsOn(liquidGlassNavigationBarPatch)
    extendWith("extensions/extension.mpe")

    execute {
        for ((fingerprint, extension) in listOf(
            ChatGlassScreen to "ChatScreenGlass",
            FocusedSearchGlassScreen to "SearchScreenGlass",
            FocusedSearchV3GlassScreen to "SearchScreenGlass",
        )) {
            val method = fingerprint.matchAll(1..1).single().method
            val code = checkNotNull(method.implementation).instructions.toList()
            val exits = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
            check(exits.isNotEmpty()) { "No view return in ${method.definingClass}" }
            for (index in exits.asReversed()) {
                val root = (code[index] as OneRegisterInstruction).registerA
                val attach = if (fingerprint == ChatGlassScreen) {
                    "invoke-static/range {p0 .. p0}, Lapp/template/extension/zalo/navigation/ChatScreenGlass;->attachOwner(Ljava/lang/Object;)V"
                } else {
                    "invoke-static/range {v$root .. v$root}, Lapp/template/extension/zalo/navigation/$extension;->attach(Landroid/view/View;)V"
                }
                method.replaceInstruction(index, attach)
                method.addInstructions(index + 1, "return-object v$root")
            }
        }
    }
}
