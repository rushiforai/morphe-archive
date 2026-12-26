// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.aiflag

import app.sledgesune.patches.pixiv.shared.installInterceptor
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val UI = "Lapp/sledgesune/extension/pixiv/aiflag/AiUiHelper;"

private object IllustToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("PixivIllust(id=", ", illustAiType="),
)

val pixivAiFlaggerPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv AI Work Flagger",
    description = "Flags AI-generated works by Pixiv's own AI label, their tags and a list of AI artists: dims " +
        "their thumbnails with an AI badge or hides them, and marks them on the work's page. Tap the badge or " +
        "long-press the title to see why and to flag or trust the artist. Adjustable in the Pixiv-Patched page.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)
    extendWith("extensions/pixiv.mpe")

    execute {
        // The extension reads the label out of the work's toString(). Fail here if a release drops it, instead of
        // silently flagging nothing.
        IllustToStringFingerprint.method

        val thumbnailClass = mutableClassDefBy("Ljp/pxv/android/feature/commonlist/view/ThumbnailView;")
        val dMethod = thumbnailClass.methods.first {
            it.name == "d" && it.parameterTypes.size == 3
        }
        dMethod.addInstructions(
            1,
            "invoke-static/range {p0 .. p1}, $UI->onThumbnailBound(Landroid/view/ViewGroup;Ljava/lang/Object;)V"
        )

        val bottomBarClass = mutableClassDefBy("Ljp/pxv/android/feature/component/androidview/DetailBottomBarView;")
        val setWorkMethod = bottomBarClass.methods.first { it.name == "setWork" }
        setWorkMethod.addInstructions(
            1,
            "invoke-static/range {p0 .. p1}, $UI->onDetailBottomBarBound(Landroid/view/View;Ljava/lang/Object;)V"
        )

        val detailImageHolderClass = mutableClassDefBy("Ljp/pxv/android/feature/illustviewer/detail/DetailImageViewHolder;")
        val bind = detailImageHolderClass.methods.first { it.name == "bind" && it.parameterTypes.size == 1 }
        // bind() reads the work and its page index from the list item right away; take both from there.
        val instructions = bind.implementation!!.instructions.toList()
        val pageRead = instructions.indexOfFirst { it.opcode == Opcode.IGET }
        val workRead = instructions.take(pageRead).indexOfLast { it.opcode == Opcode.IGET_OBJECT }
        check(workRead >= 0) { "DetailImageViewHolder.bind: work and page index not found" }
        val work = (instructions[workRead] as TwoRegisterInstruction).registerA
        val page = (instructions[pageRead] as TwoRegisterInstruction).registerA
        bind.addInstructions(
            pageRead + 1,
            "invoke-static { v$work, v$page, p0 }, $UI->onDetailImageBound(Ljava/lang/Object;ILjava/lang/Object;)V"
        )

        installInterceptor("Lapp/sledgesune/extension/pixiv/aiflag/AiHomeFilter;")

        mutableClassDefBy("Ljp/pxv/android/Pixiv;").methods.first { it.name == "onCreate" }.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/sledgesune/extension/pixiv/aiflag/AiFilterConfig;->install(Landroid/content/Context;)V"
        )
    }
}
