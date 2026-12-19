package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/template/extension/HomeLayout;"

/** androidx LinearSnapHelper in 5.3.3: one swipe can fly over many banner pages. */
private const val LINEAR_SNAP_CLASS = "Landroidx/recyclerview/widget/r;"

/** androidx PagerSnapHelper in 5.3.3: one swipe moves one page. */
private const val PAGER_SNAP_CLASS = "Landroidx/recyclerview/widget/y;"

/** The banner list creates its snap helper in its constructor. */
private object HomeSliderInitFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/home_fragment/SliderView;",
    name = "<init>",
)

private object HomeSliderFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/home_fragment/SliderView;",
    name = "setSliderItem",
)

/** The home list calls this method of a row every time it fills the row, so this is where the row is resized. */
private object HomeBannerBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/m52;",
    name = "i",
)

private object HomeRowFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/home_fragment/HorizontalScrollVideosView;",
    name = "u",
)

private object Continue83Save : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/q10;",
    name = "v",
    parameters = listOf("Lcom/shabakaty/cinemana/domain/models/local/VideoModel;", "J"),
)
private object Continue83HomeAttach : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/yt1;",
    name = "onViewAttachedToWindow",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$b0;"),
)
private object Continue83HomeResume : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/vt1;",
    name = "onResume",
)

@Suppress("unused")
val homeLayoutPatch = patch(
    name = "Home page layout for tablets",
    description = "On tablets, makes the home banner taller, hides the top bar and makes the poster cards bigger, " +
        "in both portrait and landscape.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    extendWith("extensions/extension.mpe")

    execute {
        // Read-only notification; original progress save and all player code run unchanged.
        Continue83Save.method.addInstruction(0,
            "invoke-static/range { p0 .. p3 }, Lapp/template/extension/ContinueWatching83;->progress(Ljava/lang/Object;Ljava/lang/Object;J)V")
        Continue83HomeAttach.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, Lapp/template/extension/ContinueWatching83;->homeAttached(Ljava/lang/Object;Ljava/lang/Object;)V")
        Continue83HomeResume.method.addInstruction(0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/ContinueWatching83;->homeResume(Ljava/lang/Object;)V")

        val constructor = HomeSliderInitFingerprint.method
        val instructions = constructor.implementation!!.instructions.toList()
        val createIndex = instructions.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE &&
                ((it as ReferenceInstruction).reference as TypeReference).type == LINEAR_SNAP_CLASS
        }
        val initIndex = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_DIRECT &&
                ((it as ReferenceInstruction).reference as MethodReference).definingClass == LINEAR_SNAP_CLASS
        }
        if (createIndex < 0 || initIndex < 0) throw PatchException("Banner snap helper not found")
        val register = (instructions[createIndex] as OneRegisterInstruction).registerA
        constructor.replaceInstruction(createIndex, "new-instance v$register, $PAGER_SNAP_CLASS")
        constructor.replaceInstruction(initIndex, "invoke-direct { v$register }, $PAGER_SNAP_CLASS-><init>()V")

        HomeBannerBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/BannerActions;->onBind(Ljava/lang/Object;)V"
        )
        HomeSliderFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->onSlider(Landroid/view/View;)V"
        )
        HomeRowFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->onRow(Landroid/view/View;)V"
        )
    }
}
