package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val ROW_LAYOUT = "Lapp/template/extension/zalo/messages/ConversationRowLayout;"

@Suppress("unused")
val conversationRowLayoutPatch = bytecodePatch(
    name = "Bố cục danh sách tin nhắn mới",
    description = "Chuyển huy hiệu số tin nhắn chưa đọc lên góc trên bên phải avatar và đưa thời gian gửi xuống dòng thứ 3.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))
    extendWith("extensions/extension.mpe")

    execute {
        val bindParams = listOf("Lxeq;", "I")

        fun wrapBind(classType: String, hookMethod: String) {
            val classDef = mutableClassDefBy(classType)
            val target = classDef.methods.single {
                it.name == "N" && it.parameterTypes.map(CharSequence::toString) == bindParams && it.returnType == "V"
            }
            val origImpl = checkNotNull(target.implementation) { "Missing impl for $classType->N" }
            val helperName = "zenOrigN"
            check(classDef.methods.none { it.name == helperName && it.parameterTypes.map(CharSequence::toString) == bindParams })

            // Move the R8-compiled body to a private helper because R8 reuses p0 (v1/v13)
            // for local fields (hs7 / Lsde;) before return-void, which triggers ART VerifyError
            // if p0 is passed to View-typed hooks at return sites.
            val origHelper = MutableMethod(
                ImmutableMethod(
                    classType,
                    helperName,
                    target.parameters,
                    target.returnType,
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    origImpl,
                ),
            )
            classDef.methods.add(origHelper)

            val wrapper = MutableMethod(
                ImmutableMethod(
                    classType,
                    "N",
                    target.parameters,
                    target.returnType,
                    target.accessFlags,
                    target.annotations,
                    target.hiddenApiRestrictions,
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
                ),
            )
            wrapper.addInstructions(
                0,
                """
                    invoke-direct {p0, p1, p2}, $classType->$helperName(Lxeq;I)V
                    invoke-static {p0}, $ROW_LAYOUT->$hookMethod(Landroid/view/View;)V
                    return-void
                """.trimIndent(),
            )
            classDef.methods.remove(target)
            classDef.methods.add(wrapper)
        }

        // ConversationRowLayout.afterBind initializes rows lazily via afterInit on first bind,
        // avoiding hooking <init> where R8 likewise overwrites p0 with vv4 before return-void.
        wrapBind("Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;", "afterBind")
        wrapBind("Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;", "afterNormalBind")
    }
}
