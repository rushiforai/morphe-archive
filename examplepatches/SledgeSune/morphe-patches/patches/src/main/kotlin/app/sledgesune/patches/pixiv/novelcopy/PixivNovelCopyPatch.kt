// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.novelcopy

import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV
import app.sledgesune.patches.pixiv.shared.novelReaderPageFinishedFingerprint

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch

private const val HELPER = "Lapp/sledgesune/extension/pixiv/novelcopy/NovelCopyHelper;"

val pixivNovelCopyPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv Novel Text Copy",
    description = "Re-enables text handling on the novel reader: long-press selection in the body, caption and series description, and a reader menu with copy title, copy author and download-full-text (title, caption, link and body saved as a .txt in Downloads).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)
    extendWith("extensions/pixiv.mpe")

    execute {
        val readerClass = mutableClassDefBy("Ljp/pxv/android/feature/novelviewer/noveltext/NovelTextActivity;")

        // p0 sits above the 4-bit range of a plain invoke here, so the call has to be /range.
        readerClass.methods.first { it.name == "onCreate" && it.parameterTypes.size == 1 }
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $HELPER->onScreenCreated(Landroid/app/Activity;)V")

        readerClass.methods.first { it.name == "onCreateOptionsMenu" && it.returnType == "Z" }
            .addInstructions(0, "invoke-static {p1}, $HELPER->onCreateOptionsMenu(Landroid/view/Menu;)V")

        // The toolbar click lands in onOptionsItemSelected; handling it first is enough because
        // super is only reached when the reader's own handler declines the item.
        readerClass.methods.first { it.name == "onOptionsItemSelected" && it.parameterTypes.size == 1 && it.returnType == "Z" }
            .addInstructions(0, "invoke-static {p0, p1}, $HELPER->onMenuItemClicked(Landroid/app/Activity;Landroid/view/MenuItem;)V")

        // Novels and illustrations share this caption view. b(String) installs
        // LinkMovementMethod and only then sets the text, silently dropping the
        // textIsSelectable="true" the layout declares. The hook has to run after that call,
        // so it goes right before the method returns.
        val captionMethod = mutableClassDefBy("Ljp/pxv/android/feature/component/androidview/DetailCaptionAndTagsView;")
            .methods.first { it.name == "b" && it.parameterTypes.size == 1 && it.returnType == "V" }
        val captionReturnIndex = captionMethod.implementation?.instructions?.indexOfLast {
            it.opcode.name.startsWith("return")
        } ?: -1
        if (captionReturnIndex >= 0) {
            captionMethod.addInstructions(
                captionReturnIndex,
                "invoke-static {p0}, $HELPER->onCaptionBound(Landroid/view/View;)V"
            )
        }

        // Pixiv's in-app web views share one compiled client whose name changes with every release,
        // so the fingerprint picks the page-finished handler that knows the novel reader screen.
        novelReaderPageFinishedFingerprint.method
            .addInstructions(0, "invoke-static {p1}, $HELPER->onPageFinished(Landroid/webkit/WebView;)V")

        mutableClassDefBy("Ljp/pxv/android/feature/novelseriesdetail/NovelSeriesDetailActivity;")
            .methods.first { it.name == "onCreate" && it.parameterTypes.size == 1 }
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $HELPER->onScreenCreated(Landroid/app/Activity;)V")
    }
}
