package semicoloncolonel.mobilestream.patches.mgm.ads

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.mgm.shared.Constants

// MGM+ phone 240.0.2026240000. The app plays through Amazon's AIV player (the
// same stack Prime Video's phone app uses: the native libAIV*.so libraries and
// the com.amazon.avod.* Java layer, both unobfuscated here).
//
// PrepareAdPlan, a step of every playback session, asks for the title's AdPlan
// (the ad breaks and their clips). Amazon ships its own EmptyAdPlan.INSTANCE,
// the plan a session uses when it has no ads. This patch has getAdPlan() return
// that, so no ad break is ever scheduled. The playback request itself is left
// alone.
internal object PrepareAdPlanGetAdPlanFingerprint : Fingerprint(
    returnType = "Lcom/amazon/avod/media/ads/AdPlan;",
    custom = { method, classDef ->
        method.name == "getAdPlan" &&
            classDef.type == "Lcom/amazon/avod/playback/session/workflow/tasks/PrepareAdPlan;"
    },
)

@Suppress("unused")
val skipAdsPatch: BytecodePatch = bytecodePatch(
    name = "Skip ads",
    description = "Gives every title an empty ad plan, so no ad break is scheduled. MGM+ 240 only.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(skipPrerollPromoPatch)

    booleanOption(
        key = "prerollPromo",
        default = false,
        title = "Skip pre-roll promo",
        description = "Skips the MGM+ promo that plays before a title. Experimental.",
    )

    execute {
        // 243 plays through Amazon's newer XP player, which schedules ads in
        // its own JavaScript and has no PrepareAdPlan. There the patch leaves
        // the app as it is rather than failing the whole patching run.
        val getAdPlan = PrepareAdPlanGetAdPlanFingerprint.methodOrNull ?: return@execute
        // getAdPlan has .registers 18, so v0 is free.
        getAdPlan.addInstructions(
            0,
            """
                sget-object v0, Lcom/amazon/avod/media/ads/internal/EmptyAdPlan;->INSTANCE:Lcom/amazon/avod/media/ads/internal/EmptyAdPlan;
                return-object v0
            """.trimIndent(),
        )
    }
}
