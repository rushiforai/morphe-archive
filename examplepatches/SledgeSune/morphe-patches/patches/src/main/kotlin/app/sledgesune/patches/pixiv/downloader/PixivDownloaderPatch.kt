// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.downloader

import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val pixivDownloaderPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv Downloader",
    description = "Adds a save button to the illustration and manga detail screen that writes the " +
        "original artwork to Pictures/Pixiv, named after the work id, title and author; multi-page " +
        "works let you choose the pages. Animated works save Pixiv's frame archive as a zip into " +
        "Download/Pixiv. Android 9 and older save into the app's private folder.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)
    extendWith("extensions/pixiv.mpe")

    execute {
        val bottomBarClass = mutableClassDefBy("Ljp/pxv/android/feature/component/androidview/DetailBottomBarView;")
        val setWorkMethod = bottomBarClass.methods.first { it.name == "setWork" }
        setWorkMethod.addInstructions(
            1,
            "invoke-static/range {p0 .. p1}, Lapp/sledgesune/extension/pixiv/downloader/DownloaderHelper;->onDetailBottomBarBound(Landroid/view/View;Ljava/lang/Object;)V"
        )

        val clientClass = mutableClassDefBy("Lokhttp3/OkHttpClient;")
        val constructor = clientClass.methods.first {
            it.name == "<init>" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Lokhttp3/OkHttpClient\$Builder;"
        }
        val instructions = constructor.implementation?.instructions
            ?: error("OkHttpClient.<init>(Builder) has no body")
        val superCallIndex = instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference
                .let { it is MethodReference && it.name == "<init>" && it.definingClass == "Ljava/lang/Object;" }
        }
        check(superCallIndex >= 0) { "OkHttpClient.<init>(Builder): super() call not found" }
        constructor.addInstructions(
            superCallIndex + 1,
            "invoke-static {p1}, Lapp/sledgesune/extension/pixiv/downloader/DownloaderHelper;->install(Lokhttp3/OkHttpClient\$Builder;)V"
        )
    }
}
