package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.BytecodePatchContext
import app.template.patches.strava.shared.*

/**
 * Performance Predictions has two surfaces:
 * - the native composable preview card;
 * - the live server-driven banner backed by RaceBannerRepositoryImpl.
 *
 * The repository gate parks the coroutine on the app's own suspension marker,
 * so the flow never emits and the UI keeps its normal empty state.
 */
internal fun BytecodePatchContext.applyStravaPredictionsGates() {
    mutableStravaMethod(
        resolveStravaMethod("Strava performance-predictions renderer", StravaTargets.predictionsRenderer),
    ).apply {
        addVoidReturnPrefGate("morphe.hide.performance-predictions-banner")
    }

    val raceTarget = resolveStravaMethod("Strava RaceBannerRepository", StravaTargets.raceRepository)
    val coroutineMarker = resolveStravaStaticSelfFieldWithLiteral(
        label = "Strava coroutine marker",
        classTypes = StravaTargets.coroutineMarkerClasses,
        literal = "COROUTINE_SUSPENDED",
    )

    val raceClass = mutableClassDefBy(raceTarget.classDef)
    val raceRepository = raceClass.methods.first {
        it.name == raceTarget.method.name &&
            it.returnType == raceTarget.method.returnType &&
            it.parameterTypes == raceTarget.method.parameterTypes
    }

    val raceRepositoryClone = raceTarget.method.cloneRaceBannerWithGate(
        markerClassType = coroutineMarker.classDef.type,
        markerFieldName = coroutineMarker.field.name,
        markerFieldType = coroutineMarker.field.type,
    )

    raceClass.methods.remove(raceRepository)
    raceClass.methods.add(raceRepositoryClone)

    patchLog("Morphe settings: performance-predictions and RaceBanner gates wired")
}
