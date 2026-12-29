package app.template.patches.way2news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_WAY2NEWS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HOLDER = "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/viewholders/NewsNormalViewHolder;"
private const val MODEL = "Lsun/way2sms/hyd/com/way2news/pojo/NewspaperModel;"
private const val TEXT = "Landroid/widget/TextView;"
private const val VIEW = "Landroid/view/View;"
private const val LISTENER = "Landroid/view/View\$OnLongClickListener;"
private val normalBind = Fingerprint(definingClass = HOLDER, name = "bind", returnType = "V", parameters = listOf(MODEL))

@Suppress("unused")
val copyWay2NewsTextPatch = bytecodePatch(
    name = "Copy news text",
    description = "Long-press a normal news headline or description to copy both together.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAY2NEWS)
    execute {
        val owner = normalBind.classDef
        val source = normalBind.method
        val bind = owner.methods.singleOrNull { it.name == "bind" && it.parameterTypes == source.parameterTypes && it.returnType == "V" }
            ?: throw PatchException("Way2News: normal news binding changed")
        if (bind.implementation == null || !AccessFlags.PUBLIC.isSet(bind.accessFlags) || AccessFlags.STATIC.isSet(bind.accessFlags))
            throw PatchException("Way2News: unexpected normal news binding")
        val fields = listOf("textView1", "text_main", "textView2", "text_sub")
        if (fields.any { f -> owner.instanceFields.none { it.name == f && it.type == TEXT } })
            throw PatchException("Way2News: news text fields changed")
        if (owner.interfaces.contains(LISTENER) || owner.methods.any { it.name in setOf("onLongClick", "ginOriginalCopyBind", "ginVisibleNewsText") })
            throw PatchException("Way2News: copy hook already present; start from stock")
        owner.interfaces.add(LISTENER)

        // The holder is recycled; read the currently displayed views only when held.
        val visible = ImmutableMethod(HOLDER, "ginVisibleNewsText",
            listOf(ImmutableMethodParameter(TEXT, emptySet(), null), ImmutableMethodParameter(TEXT, emptySet(), null)),
            "Ljava/lang/String;", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(), MutableMethodImplementation(4)).toMutable()
        visible.addInstructions(0, """
            if-eqz p0, :second
            invoke-virtual {p0}, $VIEW->isShown()Z
            move-result v0
            if-eqz v0, :second
            invoke-virtual {p0}, $TEXT->getText()Ljava/lang/CharSequence;
            move-result-object v0
            if-eqz v0, :second
            invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :second
            return-object v0
            :second
            if-eqz p1, :empty
            invoke-virtual {p1}, $VIEW->isShown()Z
            move-result v0
            if-eqz v0, :empty
            invoke-virtual {p1}, $TEXT->getText()Ljava/lang/CharSequence;
            move-result-object v0
            if-eqz v0, :empty
            invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
            move-result-object v0
            return-object v0
            :empty
            const-string v0, ""
            return-object v0
        """.trimIndent())
        owner.methods.add(visible)

        val onLongClick = ImmutableMethod(HOLDER, "onLongClick",
            listOf(ImmutableMethodParameter(VIEW, emptySet(), null)), "Z", AccessFlags.PUBLIC.value,
            emptySet(), emptySet(), MutableMethodImplementation(7)).toMutable()
        onLongClick.addInstructions(0, """
            iget-object v0, p0, $HOLDER->textView1:$TEXT
            iget-object v1, p0, $HOLDER->text_main:$TEXT
            invoke-static {v0, v1}, $HOLDER->ginVisibleNewsText($TEXT$TEXT)Ljava/lang/String;
            move-result-object v0
            iget-object v1, p0, $HOLDER->textView2:$TEXT
            iget-object v2, p0, $HOLDER->text_sub:$TEXT
            invoke-static {v1, v2}, $HOLDER->ginVisibleNewsText($TEXT$TEXT)Ljava/lang/String;
            move-result-object v1
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v2
            if-eqz v2, :has_title
            move-object v0, v1
            goto :combined
            :has_title
            invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z
            move-result v2
            if-nez v2, :combined
            new-instance v2, Ljava/lang/StringBuilder;
            invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
            invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v3, "\n\n"
            invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v0
            :combined
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :failed
            invoke-virtual {p1}, $VIEW->getContext()Landroid/content/Context;
            move-result-object v1
            const-string v2, "clipboard"
            invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v2
            instance-of v3, v2, Landroid/content/ClipboardManager;
            if-eqz v3, :failed
            check-cast v2, Landroid/content/ClipboardManager;
            const-string v3, "News"
            invoke-static {v3, v0}, Landroid/content/ClipData;->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;
            move-result-object v0
            invoke-virtual {v2, v0}, Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V
            const-string v0, "Copied"
            const/4 v2, 0x0
            invoke-static {v1, v0, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
            move-result-object v0
            invoke-virtual {v0}, Landroid/widget/Toast;->show()V
            const/4 v0, 0x1
            return v0
            :failed
            const/4 v0, 0x0
            return v0
        """.trimIndent())
        owner.methods.add(onLongClick)

        val privateFlags = (bind.accessFlags and AccessFlags.PUBLIC.value.inv() and AccessFlags.PROTECTED.value.inv()) or AccessFlags.PRIVATE.value
        val original = ImmutableMethod(HOLDER, "ginOriginalCopyBind", bind.parameters, "V", privateFlags,
            emptySet(), bind.hiddenApiRestrictions, bind.implementation).toMutable()
        val wrapper = ImmutableMethod(HOLDER, bind.name, bind.parameters, "V", bind.accessFlags,
            bind.annotations, bind.hiddenApiRestrictions, MutableMethodImplementation(3)).toMutable()
        val install = fields.joinToString("\n") { field -> """
            iget-object v0, p0, $HOLDER->$field:$TEXT
            if-eqz v0, :skip_$field
            invoke-virtual {v0, p0}, $VIEW->setOnLongClickListener($LISTENER)V
            :skip_$field
        """.trimIndent() }
        wrapper.addInstructions(0, """
            invoke-direct {p0, p1}, $HOLDER->ginOriginalCopyBind($MODEL)V
            $install
            return-void
        """.trimIndent())
        owner.methods.remove(bind)
        owner.methods.add(original)
        owner.methods.add(wrapper)
        println("Way2News: enabled long-press copying for normal news cards.")
    }
}
