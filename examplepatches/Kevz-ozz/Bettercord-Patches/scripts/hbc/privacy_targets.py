"""Print the HbcPrivacy target lists for the pinned bundle (functions located by name and module)."""
import sys, os, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle

# Each tuple is (module_path_or_None, function_id_in_357_17, function_name, promise)
# When porting to a new Discord build, pass --locate to resolve functions by (module_path, function_name)
# automatically instead of hardcoded function IDs.
G = {
    'analytics': [
        ('MonitoringAgent.tsx', 38880, 'increment', False),
        ('MonitoringAgent.tsx', 38881, 'distribution', False),
        ('MonitoringAgent.tsx', 38882, '_flush', False),
        ('utils/AnalyticsUtils.tsx', 26195, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsUtils.tsx', 82785, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 82789, 'drainEventsQueue', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 82790, 'submitEventsImmediately', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 82791, 'flushQueuedEvents', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 82792, 'sendTelemetryEvent', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 82788, 'scheduleDrain', False),
        ('utils/AnalyticsUtils.tsx', 26198, 'startRecordingAnalyticsEvents', False),
        ('utils/AnalyticsUtils.tsx', 26130, 'addBreadcrumb', False),
        ('utils/AnalyticsUtils.tsx', 26131, 'expandEventProperties', False),
        ('utils/AnalyticsUtils.tsx', 26132, 'debugLogEvent', False),
        ('utils/AnalyticsUtils.tsx', 26203, 'trackNetworkAction', False),
        ('ImpressionStore.tsx', 26206, 'setCurrentImpression', False),
        ('ImpressionStore.tsx', 26207, 'cleanupImpression', False),
        ('ImpressionStore.tsx', 26208, 'setDebugTrackedData', False),
        ('ImpressionStore.tsx', 26209, 'getLocation', False),
        ('SessionHeartbeatScheduler.tsx', 39416, '_trackHeartbeat', False),
        ('Clickstream.tsx', 45537, 'isClickstreamEnabled', False),
        ('ClickstreamExperiment.tsx', 45540, 'clickstreamExperimentEnabled', False),
        ('useTrackImpression.tsx', 37284, 'trackImpression', False),
        ('useTrackImpression.tsx', 37285, 'useTrackImpression', False),
        ('modules/search/native/tracking/Tracking.tsx', 59622, 'trackSearchOpened', False),
        ('modules/search/native/tracking/Tracking.tsx', 59623, 'trackSearchStarted', False),
        ('modules/search/native/tracking/Tracking.tsx', 59624, 'trackSearchResultClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59625, 'trackSearchResultReturned', False),
        ('modules/search/native/tracking/Tracking.tsx', 59626, 'trackSearchEmptyResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 59627, 'trackSearchEmptyMessageResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 59628, 'trackSearchClosed', False),
        ('modules/search/native/tracking/Tracking.tsx', 59629, 'trackSearchIndexing', False),
        ('modules/search/native/tracking/Tracking.tsx', 59630, 'trackSearchHistoryClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59631, 'trackSuggestedSearchClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59632, 'trackSearchFilterAdd', False),
        ('modules/search/native/tracking/Tracking.tsx', 59633, 'trackSearchFilterRemove', False),
        ('modules/search/native/tracking/Tracking.tsx', 59634, 'trackSearchTabSelected', False),
        ('GatewaySocketAnalytics.tsx', 65216, 'logReadyPayloadReceived', False),
        ('GatewaySocketAnalytics.tsx', 65218, 'getReadyPayloadByteSizeAnalytics', False),
        ('GatewaySocketAnalytics.tsx', 65219, 'logGatewayConnected', False),
        ('GatewaySocketAnalytics.tsx', 65221, 'logResumeAnalytics', False),
        ('AutoAnalytics.tsx', 75717, 'componentDidMount', False),
        ('AutoAnalytics.tsx', 75718, 'componentDidUpdate', False),
        ('AutoAnalytics.tsx', 75720, '_trackWithMetadata', False),
        ('AppAnalyticsManager.tsx', 77032, '_initialize', False),
        ('AppAnalyticsManager.tsx', 77034, '_trackStartSpeaking', False),
        ('AppAnalyticsManager.tsx', 77035, '_trackStartListening', False),
        ('modules/quests/native/PlayableAnalytics.tsx', 70096, 'trackPlayableEvent', False),
        ('modules/checkpoint/native/useCheckpointStartedAnalytics.tsx', 58514, 'useCheckpointStartedAnalytics', False),
        ('modules/checkpoint/native/useCheckpointScreenshotAnalytics.tsx', 58520, 'useCheckpointScreenshotAnalytics', False),
    ],
    'telemetry': [
        ('libdiscoreExperiments.tsx', 33363, 'shouldCollectMetrics', False),
        ('websocketTelemetryHook.android.tsx', 79028, 'installWebsocketTelemetryHook', False),
        ('BaseTelemetryChannel.tsx', 28290, 'append', False),
        ('TelemetryRingNative.android.tsx', 28293, 'append', False),
        ('AppStartPerformance.tsx', 21072, 'isTracing', False),
        ('TelemetryRingLifecycle.tsx', 26047, '_initialize', False),
        ('ZoomedInTelemetry.tsx', 28268, 'shouldRun', False),
        ('ZoomedInAnalyticsExperiment.tsx', 28273, 'isZoomedExperimentEnabled', False),
        ('BaseTelemetryExportChannel.tsx', 28279, 'start', False),
        ('BaseTelemetryExportChannel.tsx', 28285, '_kick', True),
        ('TTIAnalyticsUtils.tsx', 51139, '_trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 51143, 'trackAppOpened', False),
        ('TTIAnalyticsUtils.tsx', 51144, 'trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 51146, 'trackAppLaunchCompleted', False),
        ('timeRequire.native.tsx', 51288, 'timeRequire', False),
        ('PerformanceAnalyticsActionCreators.tsx', 51875, 'ttiRecorded', False),
        ('ArtProfileAnalytics.android.tsx', 51879, 'trackAndroidArtProfileSnapshot', False),
        ('TouchEventAnalyticsManager.android.tsx', 68597, '_initialize', False),
        ('isJankScreenReportingEnabled.tsx', 72646, 'isJankScreenReportingEnabled', False),
        ('navigationTTIEnabled.tsx', 74146, 'isNavigationTTIEnabled', False),
        ('NavigationSpanTracker.tsx', 57488, 'beginNavigation', False),
        ('NavigationSpanTracker.tsx', 57489, 'recordComponentSpan', False),
        ('NavigationSpanTracker.tsx', 57497, 'recordLateComponentLayout', False),
        ('NavigationSpanTracker.tsx', 57501, 'flush', False),
        ('trackHttpRequest.tsx', 76833, 'trackHttpRequest', False),
        ('JankSessionManager.android.tsx', 77318, '_initialize', False),
        ('JankSessionManager.android.tsx', 77321, 'deliverPendingSessions', False),
        ('JankNavigationReporter.native.tsx', 77323, 'attach', False),
        ('JankNavigationReporter.native.tsx', 77324, 'handleDispatch', False),
        ('JankNavigationReporter.native.tsx', 77325, 'handleStateSettled', False),
        ('JankStatsManager.android.tsx', 77331, 'handleAppStateUpdate', False),
        ('JankStatsManager.android.tsx', 77332, 'handleConnectionOpenSupplemental', False),
        ('JankStatsManager.android.tsx', 77333, 'scheduleReport', False),
        ('JankStatsManager.android.tsx', 77334, 'sendReport', False),
        ('NavigationTTIDispatcherManager.tsx', 78939, 'handleChannelSelect', False),
        ('modules/libdiscore/timerUtils.tsx', 79068, 'flushDelayLogs', False),
        ('modules/libdiscore/timerUtils.tsx', 79069, 'onTimersDelayCallback', False),
        ('modules/libdiscore/timerUtils.tsx', 79070, 'setupLibdiscoreTimersMonitor', False),
        ('modules/media/native/ImageLoadMetricsManager.native.tsx', 77314, 'trackImageLoadMetric', False),
        ('modules/media/native/ImageLoadMetricsManager.native.tsx', 121208, 'handleImageLoadMetricsBatch', False),
    ],
    'crash': [
        (None, 81299, 'send', True),
        ('SentryInitUtils.tsx', 26044, 'initSentry', False),
        ('addSentryBreadcrumb.native.tsx', 23174, 'addSentryBreadcrumb', False),
        ('SentryUtils.native.tsx', 26024, 'setUser', False),
        ('SentryUtils.native.tsx', 26025, 'clearUser', False),
        ('SentryUtils.native.tsx', 26026, 'setTags', False),
        ('SentryUtils.native.tsx', 26027, 'setExtra', False),
        ('SentryUtils.native.tsx', 26028, 'captureException', False),
        ('SentryUtils.native.tsx', 26029, 'captureCrash', False),
        ('SentryUtils.native.tsx', 26030, 'captureMessage', False),
        ('SentryUtils.native.tsx', 26031, 'addFeatureFlag', False),
        ('SentryUtils.native.tsx', 26032, 'addBreadcrumb', False),
        ('SentryUtils.native.tsx', 26038, 'getLastCrashReport', True),
        ('SentryInitUtils.tsx', 26043, 'trackCrash', False),
        ('AppCrashedFatalReport.android.tsx', 79071, 'init', False),
    ],
}

def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    locate = '--locate' in sys.argv[1:]
    B = Bundle(args[0] if args else 'work/new/assets/index.android.bundle')
    h = B.h
    b = h.b
    path_to_mid = {}
    for mid, p in B.paths().items():
        path_to_mid[p] = mid
        path_to_mid[os.path.basename(p)] = mid

    # Hermes deduplicates identical bytecode; a stub on a shared body also replaces the other functions (#93).
    owners = {}
    for fid in range(h.h['functionCount']):
        owners[h.func(fid)['offset']] = owners.get(h.func(fid)['offset'], 0) + 1

    for g, ts in G.items():
        print(f"    val {g} = listOf(")
        for mod, i, n, p in ts:
            if locate and mod and (i >= h.h['functionCount'] or h.fname(i) != n or (h.func(i)['flags'] & 0xc8 != 0)):
                mid = path_to_mid.get(mod) or path_to_mid.get(os.path.basename(mod))
                if mid is not None:
                    matches = [f for f in B.tree(mid) if h.fname(f) == n and (h.func(f)['flags'] & 0xc8 == 0)]
                    exp_m = [f for f in matches if h.func(f)['expanded']]
                    chosen = exp_m if exp_m else matches
                    if len(chosen) == 1:
                        i = chosen[0]
            f = h.func(i)
            assert h.fname(i) == n, (i, n, h.fname(i))
            assert f['flags'] & 0xc8 == 0, f"#{i} ({n}) has exception handler or non-normal flags: 0x{f['flags']:02x}"
            assert owners[f['offset']] == 1, f"#{i} ({n}) shares its body with {owners[f['offset']] - 1} other function(s)"
            body = hashlib.sha256(b[f['offset']:f['offset'] + f['size']]).hexdigest()
            exp = hashlib.sha256(b[f['header']:f['header'] + 40]).hexdigest() if f['expanded'] else ''
            print(f'        Target({i}, "{n}", {f["offset"]}, {f["size"]}, "{b[128+i*12:140+i*12].hex()}", "{body}", {"true" if p else "false"}, "{exp}"),')
        print("    )")


if __name__ == '__main__':
    main()
