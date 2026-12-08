package app.lostprc.patches.qq.translate

import app.lostprc.patches.shared.Constants.COMPATIBILITY_QQ_ENGLISH
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val COMPONENT = "Lcom/tencent/mobileqq/aio/msglist/holder/component/text/AIOTextContentComponent;"
private const val ITEM = "Lcom/tencent/qqnt/aio/menu/bd;"
private const val MESSAGE = "Lcom/tencent/mobileqq/aio/msg/AIOMsgItem;"
private const val CONTENT = "Lcom/tencent/mobileqq/aio/msg/TextMsgContent;"
private const val FLAG = "$ITEM->lostprcGoogleTranslate:Z"
private const val OPEN = "Lapp/lostprc/extension/GoogleTranslate;->open(Landroid/content/Context;Ljava/lang/String;)V"

private fun MutableMethod.anchor(reference: String): Int {
    val code = implementation!!.instructions
    return code.indices.single { (code[it] as? ReferenceInstruction)?.reference?.toString() == reference }
}

@Suppress("unused")
val googleTranslatePatch = bytecodePatch(
    name = "Google Translate",
    description = "Adds Google Translate alongside QQ's Translate action in the text message menu.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QQ_ENGLISH) // Only the inspected QQ 9.3.95 layout.
    extendWith("extensions/extension.mpe")

    execute {
        val item = mutableClassDefBy(ITEM)
        val flag = MutableField(ImmutableField(ITEM, "lostprcGoogleTranslate", "Z", AccessFlags.PUBLIC.value,
            null, emptySet(), emptySet()))
        check(item.fields.add(flag)) { "Google Translate item flag already present" }
        item.instanceFields.add(flag)

        // classes3.dex: the ordinary text menu copies a 12-item array into v0. Stock bd is
        // entry 7. The chatType=8 branch returns earlier and does not offer Translate.
        val menu = mutableClassDefBy(COMPONENT).methods.single { it.name == "f2" && it.returnType == "Ljava/util/List;" }
        val constructor = "$ITEM-><init>(Landroid/content/Context;$MESSAGE)V"
        val bind = "$ITEM->l(Lmt3/c;)V"
        val append = menu.anchor("Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z")
        check(menu.implementation!!.registerCount == 16 && menu.anchor(constructor) < menu.anchor(bind) && menu.anchor(bind) < append)
        menu.addInstructions(append + 1, """
            new-instance v1, $ITEM
            invoke-virtual {p0}, Lcom/tencent/mvi/mvvm/framework/FrameworkVB;->getMContext()Landroid/content/Context;
            move-result-object v2
            invoke-virtual {p0}, Lcom/tencent/mobileqq/aio/msglist/holder/component/BaseContentComponent;->e2()$MESSAGE
            move-result-object v3
            invoke-direct {v1, v2, v3}, $constructor
            invoke-virtual {p0}, $COMPONENT->C2()$CONTENT
            move-result-object v2
            invoke-virtual {v2}, $CONTENT->h()Lcom/tencent/qqnt/aio/widget/SelectableLinearLayout;
            move-result-object v2
            invoke-virtual {v1, v2}, $bind
            const/4 v2, 0x1
            iput-boolean v2, v1, $FLAG
            const/16 v2, 0x8
            invoke-virtual {v0, v2, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
        """)

        fun overrideForGoogle(name: String, body: String) {
            val method = item.methods.single { it.name == name }
            method.addInstructionsWithLabels(0, "iget-boolean v0, p0, $FLAG\nif-eqz v0, :stock\n$body",
                ExternalLabel("stock", method.implementation!!.instructions.first()))
        }
        overrideForGoogle("c", "const v0, 0x00f04754\nreturn v0") // Distinct non-resource view ID.
        overrideForGoogle("g", "const-string/jumbo v0, \"GoogleTranslateMenuItem\"\nreturn-object v0")
        overrideForGoogle("h", "const-string/jumbo v0, \"Google Translate\"\nreturn-object v0")

        // classes7.dex: bd.k takes IAIOMsgItemApi.getTranslateText for the whole bubble,
        // mt3/c.f for a partial selection, then normalizes QQText and rejects blank text.
        // At the stock launch v0 is its Activity and v1 is the resulting String.
        val click = item.methods.single { it.name == "k" }
        val stock = click.anchor("Lcom/tencent/qqnt/aio/translate/api/IAIOTranslateApi;->openTranslatePage(Landroid/app/Activity;Ljava/lang/String;)V")
        check(click.anchor("Lmt3/c;->f()Ljava/lang/CharSequence;") < stock && click.implementation!!.registerCount == 12)
        click.addInstructionsWithLabels(stock, """
            iget-boolean v3, p0, $FLAG
            if-eqz v3, :stock
            invoke-static {v0, v1}, $OPEN
            return-void
        """, ExternalLabel("stock", click.implementation!!.instructions[stock]))
    }
}
