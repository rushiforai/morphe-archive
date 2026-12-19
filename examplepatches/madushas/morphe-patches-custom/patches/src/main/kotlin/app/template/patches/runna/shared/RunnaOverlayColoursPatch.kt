package app.template.patches.runna.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.runna.RunnaKeys
import app.template.patches.runna.settings.markRunnaStatus
import app.template.patches.runna.settings.runnaSettingsPatch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val PLATFORM_CONTEXT = "Lcom/shopify/reactnative/skia/PlatformContext;"
private const val OVERLAY_RUNTIME = "Lapp/template/extension/runna/RunnaOverlayRuntime;"
// Raw-string smali templates cannot escape $, so the renamed name lives here.
private const val RENAMED = "getJniStreamFromSource\$morphe"

/**
 * Runtime overlay colours for the 54 bundled {@code .skiasvg} overlays.
 *
 * <p>{@code com.shopify.reactnative.skia.PlatformContext.getJniStreamFromSource(String)}
 * is the single funnel that hands raw asset bytes for every bundled overlay to
 * {@code librnskia.so} — the method is renamed to {@code getJniStreamFromSource$morphe}
 * and a same-name wrapper post-processes the bytes it returns, so the native side
 * (which looks the method up by name, so the name and signature must not change)
 * reaches our wrapper, and the wrapper returns recoloured bytes or falls through
 * to the renamed original.</p>
 *
 * <p>The colours in the assets are literal hex attributes ({@code fill},
 * {@code stop-color}, {@code stroke}) with no CSS variables and no JS colour
 * hook, and — unlike the Hermes bundle — they are not length-constrained, so any
 * token may become any other token. Colour values are picked in Morphe settings
 * → Appearance → Overlay colours: a global palette plus per-overlay overrides.
 * Every failure inside the extension helper fails open (null → the stock bytes).</p>
 */
@Suppress("unused")
val runnaOverlayColoursPatch = patch(
    name = "Runtime overlay colours (Morphe settings)",
    description = "Recolours Runna's share gradients, personal-best badges and other " +
        "Skia SVG overlays from a Morphe settings table: pick a palette preset (or match " +
        "the app theme) and optionally override colours per overlay, in Morphe settings " +
        "→ Appearance. Overlays stay stock when nothing is configured.",
    default = true,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)
    dependsOn(runnaSettingsPatch)

    execute {
        val platformContext = mutableClassDefBy(PLATFORM_CONTEXT)

        val original = platformContext.methods.singleOrNull {
            it.name == "getJniStreamFromSource" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == "[B"
        } ?: throw PatchException(
            "Skia PlatformContext.getJniStreamFromSource(String) moved — re-audit the overlay seam",
        )

        if (platformContext.methods.none { it.name == RENAMED }) {
            original.name = RENAMED
            // Frame: p0 receiver, p1 resource name, v0 stock bytes, v1 recoloured
            // bytes → 4 registers. The original runs FIRST and its bytes are handed
            // to the extension, which returns recoloured bytes or null (fail open):
            // null must never reach this method's caller, so the stock bytes are
            // returned in that case.
            val wrapper = ImmutableMethod(
                original.definingClass, "getJniStreamFromSource", original.parameters,
                original.returnType, original.accessFlags, emptySet(), emptySet(),
                ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-virtual { p0, p1 }, $PLATFORM_CONTEXT->$RENAMED(Ljava/lang/String;)[B
                move-result-object v0
                invoke-static { p1, v0 }, $OVERLAY_RUNTIME->recolour(Ljava/lang/String;[B)[B
                move-result-object v1
                if-nez v1, :morphe_overlay_recoloured
                return-object v0
                :morphe_overlay_recoloured
                return-object v1
                """.trimIndent(),
            )
            platformContext.methods.add(wrapper)
        }

        markRunnaStatus(RunnaKeys.OVERLAY_COLORS)
    }
}