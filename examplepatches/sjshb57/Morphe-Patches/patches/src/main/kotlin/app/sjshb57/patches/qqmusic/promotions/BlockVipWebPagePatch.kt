package app.sjshb57.patches.qqmusic.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

private object VipWebPageFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiccommon/hybrid/HybridViewActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

@Suppress("unused")
val blockVipWebPagePatch = patch(
    name = "Block Membership Web Pages",
    description = "Closes hybrid web pages whose home URL contains vip, including non-promotional membership pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Promotions")

    execute {
        val method = VipWebPageFingerprint.method
        val implementation = method.implementation!!
        val returnIndex = implementation.instructions.indexOfLast {
            it.opcode == Opcode.RETURN_VOID
        }
        check(returnIndex >= 0) { "Missing onCreate return" }
        val originalLabels = implementation.instructions[returnIndex].location.labels.toList()
        method.addInstructions(
            returnIndex,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, Lcom/tencent/qqmusiccommon/hybrid/HybridViewActivity;->entryWR:Ljava/lang/ref/WeakReference;
                if-eqz t0, :skip_vip_web_page
                invoke-virtual { t0 }, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
                move-result-object t0
                check-cast t0, Lcom/tencent/qqmusiccommon/hybrid/HybridViewEntry;
                if-eqz t0, :skip_vip_web_page
                invoke-virtual { t0 }, Lcom/tencent/qqmusiccommon/hybrid/HybridViewEntry;->getHomePageUrl()Ljava/lang/String;
                move-result-object t0
                if-eqz t0, :skip_vip_web_page
                const-string t1, "vip"
                invoke-virtual { t0, t1 }, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result t0
                if-eqz t0, :skip_vip_web_page
                invoke-virtual/range { p0 .. p0 }, Lcom/tencent/qqmusiccommon/hybrid/HybridViewActivity;->finish()V
                :skip_vip_web_page
            """
        )

        // 将原有返回分支重定向到新增判断，保留新增的退出标签。
        val entry = implementation.instructions[returnIndex].location
        originalLabels.forEach { label ->
            label.location.labels.remove(label)
            entry.labels.add(label)
        }
    }
}
