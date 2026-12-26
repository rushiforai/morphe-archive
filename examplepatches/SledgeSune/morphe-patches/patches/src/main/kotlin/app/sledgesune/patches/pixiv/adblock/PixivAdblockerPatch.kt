// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.adblock

import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV
import app.sledgesune.patches.pixiv.shared.adGateFingerprint
import app.sledgesune.patches.pixiv.shared.bannerBinderConstructorFingerprint
import app.sledgesune.patches.pixiv.shared.bannerShowFingerprint

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val pixivAdblockerPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv Adblocker",
    description = "Removes the bottom banner frame on every screen, blocks AppLovin interstitials, " +
        "suppresses rate-this-app dialogs, and keeps sponsored works out of feeds and off the " +
        "illustration detail screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)
    extendWith("extensions/pixiv.mpe")

    execute {
        // Two classes answer "may this account be shown ads" for two different parts of the app:
        // both read the isPremium flag and negate it, and both are obfuscated single-method twins,
        // so every match is patched. False is the state Pixiv already ships for premium accounts;
        // saying no keeps the ad cells out of the list itself, so the grid closes up around them,
        // where hiding their views left an empty slot in every row they occupied.
        val adGates = adGateFingerprint.matchAllOrNull().orEmpty()
        check(adGates.isNotEmpty()) { "Pixiv ad gate not found" }
        adGates.forEach { match ->
            match.method.addInstructions(
                0,
                """
                const/4 p0, 0x0
                return p0
                """.trimIndent()
            )
        }

        // The frame is sized from feature_advertisement_ad_frame_overlay_height (50dp) plus 8dp top
        // and bottom margin and keeps its own opaque background, so hiding only the ad views inside
        // it would leave that strip on screen. The binder's class name is obfuscated, so the
        // fingerprint finds it by the ad view classes it builds.
        val bannerBinderCtor = bannerBinderConstructorFingerprint.method
        val ctorInstructions = bannerBinderCtor.implementation?.instructions
            ?: error("banner binder constructor has no body")
        val addFrameIndex = ctorInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Landroid/view/ViewGroup;" &&
                reference.name == "addView" &&
                reference.parameterTypes.size == 1
        }
        check(addFrameIndex >= 0) { "banner binder constructor: addView() call not found" }
        // addView(View) reads the parent and then the view, so the frame is the second slot of the
        // call. An invoke always carries five slots whatever the real count is, and the unused ones
        // read as zero — hooking one of those verifies as an int where a View is required.
        val addFrameCall = ctorInstructions[addFrameIndex] as? FiveRegisterInstruction
            ?: error("banner binder constructor: addView() call is not a register call")
        val frameRegister = registerName(bannerBinderCtor, addFrameCall.registerD)
        bannerBinderCtor.addInstructions(
            addFrameIndex + 1,
            "invoke-static {$frameRegister}, Lapp/sledgesune/extension/pixiv/adblock/AdblockHelper;->collapseOverlayFrame(Landroid/view/View;)V"
        )

        // The show callback only sets the frame to VISIBLE. Returning early keeps it collapsed for
        // the whole screen lifetime; the hider callback stays untouched. Newer releases guard the
        // callback with the ad gate instead, which this patch already answers false.
        bannerShowFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            match.method.addInstructions(0, "return-void")
        }

        // The frame is collapsed at construction above; hiding these views as they are built also
        // covers a screen that builds one outside that frame.
        val bannerOverlayClasses = listOf(
            "Ljp/pxv/android/feature/advertisement/view/OverlayAppLovinView;",
            "Ljp/pxv/android/feature/advertisement/view/OverlayADGAutoRotationView;",
            "Ljp/pxv/android/feature/advertisement/view/OverlayAdgTamView;",
            "Ljp/pxv/android/feature/advertisement/view/YufulightOverlayAdView;"
        )

        for (overlayClassName in bannerOverlayClasses) {
            val overlayClass = mutableClassDefByOrNull(overlayClassName) ?: continue
            val constructors = overlayClass.methods.filter { it.name == "<init>" }
            for (ctor in constructors) {
                val instructions = ctor.implementation?.instructions
                val superInitIndex = instructions?.indexOfFirst {
                    it is ReferenceInstruction &&
                        (it.reference as? MethodReference)?.name == "<init>"
                } ?: -1

                val insertIndex = if (superInitIndex != -1) superInitIndex + 1 else 1
                ctor.addInstructions(
                    insertIndex,
                    "invoke-static/range {p0 .. p0}, Lapp/sledgesune/extension/pixiv/adblock/AdblockHelper;->hideBanner(Landroid/view/View;)V"
                )
            }
        }

        // The interstitial is shut at the SDK boundary: com.applovin keeps its class and method names
        // in every release, while Pixiv's own loader is folded into a merged lambda class whose
        // run() also serves unrelated callbacks and cannot be returned from. Loading never starts, so
        // nothing can be ready, and showing is blocked as well in case a cached ad survives.
        val interstitialClass =
            mutableClassDefByOrNull("Lcom/applovin/mediation/ads/MaxInterstitialAd;")
        interstitialClass?.methods
            ?.filter { it.name == "loadAd" || it.name == "showAd" }
            ?.forEach { it.addInstructions(0, "return-void") }

        // RectangleAdViewHolder.show() is a bare return-void stub, so it is not listed here; injecting
        // into it would only append dead instructions after that return.
        val sponsoredClasses = listOf(
            "Ljp/pxv/android/feature/commonlist/recyclerview/baserecycler/SelfServeItemViewHolder;",
            "Ljp/pxv/android/feature/illustviewer/detail/IllustDetailAdvertisementSolidItem;"
        )

        for (cardClassName in sponsoredClasses) {
            val cardClass = mutableClassDefByOrNull(cardClassName) ?: continue
            val showMethod = cardClass.methods.firstOrNull { it.name == "show" } ?: continue
            showMethod.addInstructions(
                0,
                """
                invoke-static/range {p0 .. p0}, Lapp/sledgesune/extension/pixiv/adblock/AdblockHelper;->hideSponsoredItem(Ljava/lang/Object;)V
                return-void
                """.trimIndent()
            )
        }
    }
}

private fun registerName(method: Method, absolute: Int): String {
    val implementation = method.implementation ?: return "v$absolute"
    val parameterRegisters =
        method.parameterTypes.size + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val firstParameter = implementation.registerCount - parameterRegisters
    return if (absolute >= firstParameter) "p${absolute - firstParameter}" else "v$absolute"
}