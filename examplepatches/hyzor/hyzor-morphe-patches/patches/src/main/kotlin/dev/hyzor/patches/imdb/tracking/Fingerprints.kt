/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.tracking

import app.morphe.patcher.Fingerprint
import dev.hyzor.patches.imdb.shared.Constants.BRANCH_INJECTABLE
import dev.hyzor.patches.imdb.shared.Constants.CLICKSTREAM_BUFFER
import dev.hyzor.patches.imdb.shared.Constants.CLICKSTREAM_TIMER
import dev.hyzor.patches.imdb.shared.Constants.CLICK_STREAM_INFO
import dev.hyzor.patches.imdb.shared.Constants.COMSCORE
import dev.hyzor.patches.imdb.shared.Constants.CONTINUATION
import dev.hyzor.patches.imdb.shared.Constants.COROUTINE_SCOPE
import dev.hyzor.patches.imdb.shared.Constants.INSTALL_REFERRER_RETRIEVER
import dev.hyzor.patches.imdb.shared.Constants.JAVA_OBJECT
import dev.hyzor.patches.imdb.shared.Constants.PINPOINT_COORDINATOR
import dev.hyzor.patches.imdb.shared.Constants.PINPOINT_EVENT_COORDINATOR
import dev.hyzor.patches.imdb.shared.Constants.PINPOINT_MANAGER

/**
 * `Comscore.notifyStart()V` — builds the comScore `PublisherConfiguration` and calls
 * `Analytics.start(context)`.
 */
internal object ComscoreNotifyStartFingerprint : Fingerprint(
    definingClass = COMSCORE,
    name = "notifyStart",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `BranchInjectable.initSessionWhenSafe(CoroutineScope, Continuation)Object` — the suspend
 * entry that starts the Branch session. Returning `Unit` finishes the coroutine at once,
 * so no Branch session starts.
 */
internal object BranchInitSessionFingerprint : Fingerprint(
    definingClass = BRANCH_INJECTABLE,
    name = "initSessionWhenSafe",
    returnType = JAVA_OBJECT,
    parameters = listOf(
        COROUTINE_SCOPE,
        CONTINUATION,
    ),
)

/**
 * `PinpointCoordinator.isActive()Z` — `!featureRolloutsManager.isPinpointDisabled()`. The
 * constructor coroutine only calls `awsMobileClient.get()` (which builds `AWSMobileClient`
 * and `PinpointManager`) and `updatePinpointUserId` when this is true, and every public
 * Pinpoint method is behind the same guard. Forcing it false is the app's own "disabled" switch.
 */
internal object PinpointIsActiveFingerprint : Fingerprint(
    definingClass = PINPOINT_COORDINATOR,
    name = "isActive",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `PinpointCoordinator.getPinpointManager()PinpointManager` — returns the lazily built AWS
 * Pinpoint manager. `getDeviceToken()` and `getEndpointId()` are not behind `isActive()`;
 * returning null here stops those paths from building the SDK too, and every internal caller
 * already null-checks it.
 */
internal object PinpointManagerFingerprint : Fingerprint(
    definingClass = PINPOINT_COORDINATOR,
    name = "getPinpointManager",
    returnType = PINPOINT_MANAGER,
    parameters = emptyList(),
)

/** `PinpointEventCoordinator.firstLaunch()V` — the first-launch analytics event. */
internal object PinpointFirstLaunchFingerprint : Fingerprint(
    definingClass = PINPOINT_EVENT_COORDINATOR,
    name = "firstLaunch",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `PinpointCoordinator.reportSubscriptionMetrics()V` — an Amazon Pmet report independent of
 * the Pinpoint SDK, so it gets its own hook.
 */
internal object PinpointReportMetricsFingerprint : Fingerprint(
    definingClass = PINPOINT_COORDINATOR,
    name = "reportSubscriptionMetrics",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `ClickStreamBufferImpl.add(ClickStreamInfo)V` — every page view and event is added to the
 * clickstream buffer. Returning early keeps the buffer from growing while the periodic send
 * never starts.
 */
internal object ClickStreamAddFingerprint : Fingerprint(
    definingClass = CLICKSTREAM_BUFFER,
    name = "add",
    returnType = "V",
    parameters = listOf(CLICK_STREAM_INFO),
)

/** `ClickstreamTimer.start()V` — starts the periodic `Timer` that sends the buffer. */
internal object ClickstreamTimerStartFingerprint : Fingerprint(
    definingClass = CLICKSTREAM_TIMER,
    name = "start",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `InstallReferrerRetriever.retrieve()V` — connects to the Play install-referrer service and
 * sends the referrer to the clickstream.
 */
internal object InstallReferrerFingerprint : Fingerprint(
    definingClass = INSTALL_REFERRER_RETRIEVER,
    name = "retrieve",
    returnType = "V",
    parameters = emptyList(),
)
