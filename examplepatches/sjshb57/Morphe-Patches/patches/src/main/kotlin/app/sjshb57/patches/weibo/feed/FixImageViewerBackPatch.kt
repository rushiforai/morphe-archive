package app.sjshb57.patches.weibo.feed

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

@Suppress("unused")
val fixImageViewerBackPatch = patch(
    name = "Fix Image Viewer Back",
    description = "Finishes the transparent image viewer activity when its dialog is canceled by the system.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Feed")

    execute {
        val owner = "Lcom/newimagelib/ImageShow;"
        val parameter = "Landroid/content/DialogInterface;"
        val clazz = mutableClassDefBy(owner)
        check(clazz.superclass == "Landroidx/fragment/app/DialogFragment;")
        check(clazz.methods.none { it.name == "onCancel" && it.parameterTypes.map { p -> p.toString() } == listOf(parameter) })
        check(clazz.fields.any { it.name == "listener" && it.type == "Lcom/newimagelib/ImageShow\$DialogCancelListener;" })
        check(clazz.fields.any { it.name == "build" && it.type == "Lcom/newimagelib/ImageBaseBuild;" })

        // 系统已取消 Dialog，只补齐专用 Activity 的退出回调。
        val instructions = InlineSmaliCompiler.compile(
            """
                invoke-super {p0, p1}, Landroidx/fragment/app/DialogFragment;->onCancel(Landroid/content/DialogInterface;)V
                invoke-virtual {p0}, Lcom/newimagelib/ImageShow;->getActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v0
                instance-of v1, v0, Lcom/newimagelib/ImageDetailActivity;
                if-eqz v1, :done
                iget-object v1, p0, Lcom/newimagelib/ImageShow;->listener:Lcom/newimagelib/ImageShow${'$'}DialogCancelListener;
                if-eqz v1, :finish
                iget-object v2, p0, Lcom/newimagelib/ImageShow;->build:Lcom/newimagelib/ImageBaseBuild;
                if-nez v2, :has_build
                const/4 v2, 0x0
                goto :notify
                :has_build
                iget-object v2, v2, Lcom/newimagelib/ImageBaseBuild;->cancelIntent:Landroid/content/Intent;
                :notify
                invoke-interface {v1, v2}, Lcom/newimagelib/ImageShow${'$'}DialogCancelListener;->cancel(Landroid/content/Intent;)V
                return-void
                :finish
                invoke-virtual {v0}, Landroid/app/Activity;->finish()V
                :done
                return-void
            """.trimIndent(),
            parameter,
            5,
            false
        )
        check(clazz.methods.add(MutableMethod(ImmutableMethod(
            owner, "onCancel", listOf(ImmutableMethodParameter(parameter, emptySet(), null)), "V",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(5, instructions, emptyList(), emptyList())
        ))))
    }
}
