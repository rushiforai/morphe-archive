package app.jofslash.patches.app1dm.ads

import app.jofslash.patches.app1dm.shared.Constants.COMPATIBILITY_ONE_DM
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

/** The app's own banners: "Install 1DM+ for an Ad free experience" and the older one. */
private val BANNER_VIEWS = listOf(
    "Lidm/internet/download/manager/manager/NewBannerView;",
    "Lacr/browser/lightning/view/BannerView;",
)

/** The footers (main screen, browser) that hold the banners and keep 60dp for them. */
private val FOOTER_LAYOUTS = listOf(
    "res/layout/app_bar_main.xml",
    "res/layout/activity_main_bottom.xml",
)
private const val BANNER_LAYOUT = "@layout/default_banner_new"

private val shrinkBannerFootersPatch = resourcePatch {
    execute {
        for (path in FOOTER_LAYOUTS) {
            document(path).use { document ->
                val includes = document.getElementsByTagName("include")
                val footers = (0 until includes.length)
                    .map { includes.item(it) as Element }
                    .filter { it.getAttribute("layout") == BANNER_LAYOUT }
                    .map { it.parentNode as Element }
                if (footers.isEmpty()) throw PatchException("Couldn't find the banner footer in $path")
                // Without the banner the footer has nothing to show, so it takes no room.
                footers.forEach { it.setAttribute("android:minHeight", "0dp") }
            }
        }
    }
}

@Suppress("unused")
val hideUpgradeBannerPatch = bytecodePatch(
    name = "Hide 1DM+ banner",
    description = "Hides the app's own banner at the bottom that asks you to install 1DM+, and the room kept for it.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_ONE_DM)
    dependsOn(shrinkBannerFootersPatch)

    execute {
        // The app shows a banner by making its view visible; the views now stay gone.
        for (type in BANNER_VIEWS) {
            val classDef = mutableClassDefBy(type)
            if (classDef.methods.any { it.name == "setVisibility" && it.parameterTypes == listOf("I") }) {
                throw PatchException("$type already has setVisibility")
            }
            classDef.methods.add(
                ImmutableMethod(
                    type,
                    "setVisibility",
                    listOf(ImmutableMethodParameter("I", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    // One local register, then this and the visibility.
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            const/16 v0, 0x8
                            invoke-super { p0, v0 }, ${classDef.superclass}->setVisibility(I)V
                            return-void
                        """
                    )
                }
            )
        }
    }
}
