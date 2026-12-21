package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.cloneMutable
import app.template.patches.strava.shared.*

/**
 * Server-driven modular upsell gating.
 *
 * One dispatcher gate handles every module whose type is upsell-shaped or
 * explicitly known. Converter-level gates cover the home feed's modular
 * components that bypass the subscriptions dispatcher. The maps data-peek
 * renderer is a separate client-rendered surface.
 */

internal fun BytecodePatchContext.applyStravaModularUpsellGates() {
    val dispatcherTarget = resolveStravaMethod(
        "Strava modular upsell dispatcher",
        StravaTargets.dispatcher,
    )
    val dispatcherClass = mutableClassDefBy(dispatcherTarget.classDef)
    val dispatcher = dispatcherClass.methods.first {
        it.name == dispatcherTarget.method.name &&
            it.returnType == dispatcherTarget.method.returnType &&
            it.parameterTypes == dispatcherTarget.method.parameterTypes
    }

    // The gate needs two scratch locals the dispatcher's frame does not have.
    // Cloning with two extra registers keeps the untouched dispatcher body
    // valid: the clone prologue restores the original p0/p1 aliases (v5/v6)
    // before the original body runs.
    val gatedDispatcher = dispatcher.cloneMutable(additionalRegisters = 2)
    gatedDispatcher.addInstructionsWithLabels(
        0,
        buildModularUpsellGateSmali(),
        ExternalLabel("morphe_show", gatedDispatcher.getInstruction(0)),
    )

    dispatcherClass.methods.remove(dispatcher)
    dispatcherClass.methods.add(gatedDispatcher)

    mutableStravaMethod(
        resolveStravaMethod("Strava maps data-peek renderer", StravaTargets.mapsRenderer),
    ).apply {
        addVoidReturnPrefGate("morphe.hide.maps-data-peek")
    }

    for ((convClass, convKey) in listOf(
        "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/ActivityReplayUpsellCardConverter;" to "activity-replay-upsell-card",
        "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/SubPreviewBannerLargeConverter;" to "sub-preview-banner-large",
        "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/SubPreviewBannerSmallConverter;" to "sub-preview-banner-small",
        "Lcom/strava/modularcomponentsconverters/SubscriberFeatureHeaderConverter;" to "subscriber-feature-header",
    )) {
        val converter = mutableClassDefBy(convClass).methods.firstOrNull {
            it.name == "createModule" &&
                it.returnType == "Lcom/strava/modularframework/data/Module;" &&
                it.parameters.size == 3
        } ?: throw PatchException("Missing createModule on $convClass")

        converter.addNullReturnPrefGate("morphe.hide.$convKey")
    }

    patchLog("Morphe settings: modular upsell gates wired (4 converters)")
}
