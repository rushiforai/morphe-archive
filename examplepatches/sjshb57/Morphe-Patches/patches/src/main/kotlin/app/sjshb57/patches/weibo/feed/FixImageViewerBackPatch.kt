package app.sjshb57.patches.weibo.feed

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities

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
        check(clazz.fields.any { it.name == "listener" && it.type == "Lcom/newimagelib/ImageShow\$DialogCancelListener;" })
        check(clazz.fields.any { it.name == "build" && it.type == "Lcom/newimagelib/ImageBaseBuild;" })

        clazz.addMethod(
            name = "onCancel",
            parameters = listOf(parameter),
            smali = """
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
            """.trimIndent()
        )
    }
}
