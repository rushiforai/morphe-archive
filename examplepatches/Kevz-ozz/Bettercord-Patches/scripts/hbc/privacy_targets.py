"""Print the HbcPrivacy target lists for the pinned bundle (functions located by name and module)."""
import sys, os, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle

# Each tuple is (module_path_or_None, function_id_in_357_17, function_name, promise)
# When porting to a new Discord build, pass --locate to resolve functions by (module_path, function_name)
# automatically instead of hardcoded function IDs.
G = {
    'analytics': [
        ('MonitoringAgent.tsx', 36181, 'increment', False),
        ('MonitoringAgent.tsx', 36182, 'distribution', False),
        ('MonitoringAgent.tsx', 36183, '_flush', False),
        ('utils/AnalyticsUtils.tsx', 25804, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsUtils.tsx', 81771, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 81775, 'drainEventsQueue', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 81776, 'submitEventsImmediately', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 81777, 'flushQueuedEvents', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 81778, 'sendTelemetryEvent', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 81774, 'scheduleDrain', False),
        ('utils/AnalyticsUtils.tsx', 25807, 'startRecordingAnalyticsEvents', False),
        ('utils/AnalyticsUtils.tsx', 25739, 'addBreadcrumb', False),
        ('utils/AnalyticsUtils.tsx', 25740, 'expandEventProperties', False),
        ('utils/AnalyticsUtils.tsx', 25741, 'debugLogEvent', False),
        ('utils/AnalyticsUtils.tsx', 25812, 'trackNetworkAction', False),
        ('ImpressionStore.tsx', 25815, 'setCurrentImpression', False),
        ('ImpressionStore.tsx', 25816, 'cleanupImpression', False),
        ('ImpressionStore.tsx', 25817, 'setDebugTrackedData', False),
        ('ImpressionStore.tsx', 25818, 'getLocation', False),
        ('SessionHeartbeatScheduler.tsx', 39253, '_trackHeartbeat', False),
        ('Clickstream.tsx', 45343, 'isClickstreamEnabled', False),
        ('ClickstreamExperiment.tsx', 45346, 'clickstreamExperimentEnabled', False),
        ('useTrackImpression.tsx', 37989, 'trackImpression', False),
        ('useTrackImpression.tsx', 37990, 'useTrackImpression', False),
        ('modules/search/native/tracking/Tracking.tsx', 59870, 'trackSearchOpened', False),
        ('modules/search/native/tracking/Tracking.tsx', 59871, 'trackSearchStarted', False),
        ('modules/search/native/tracking/Tracking.tsx', 59872, 'trackSearchResultClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59873, 'trackSearchResultReturned', False),
        ('modules/search/native/tracking/Tracking.tsx', 59874, 'trackSearchEmptyResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 59875, 'trackSearchEmptyMessageResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 59876, 'trackSearchClosed', False),
        ('modules/search/native/tracking/Tracking.tsx', 59877, 'trackSearchIndexing', False),
        ('modules/search/native/tracking/Tracking.tsx', 59878, 'trackSearchHistoryClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59879, 'trackSuggestedSearchClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 59880, 'trackSearchFilterAdd', False),
        ('modules/search/native/tracking/Tracking.tsx', 59881, 'trackSearchFilterRemove', False),
        ('modules/search/native/tracking/Tracking.tsx', 59882, 'trackSearchTabSelected', False),
        ('GatewaySocketAnalytics.tsx', 64544, 'logReadyPayloadReceived', False),
        ('GatewaySocketAnalytics.tsx', 64546, 'getReadyPayloadByteSizeAnalytics', False),
        ('GatewaySocketAnalytics.tsx', 64547, 'logGatewayConnected', False),
        ('GatewaySocketAnalytics.tsx', 64549, 'logResumeAnalytics', False),
        ('AutoAnalytics.tsx', 74723, 'componentDidMount', False),
        ('AutoAnalytics.tsx', 74724, 'componentDidUpdate', False),
        ('AutoAnalytics.tsx', 74726, '_trackWithMetadata', False),
        ('AppAnalyticsManager.tsx', 76021, '_initialize', False),
        ('AppAnalyticsManager.tsx', 76023, '_trackStartSpeaking', False),
        ('AppAnalyticsManager.tsx', 76024, '_trackStartListening', False),
        ('modules/quests/native/PlayableAnalytics.tsx', 69145, 'trackPlayableEvent', False),
        ('modules/checkpoint/native/useCheckpointStartedAnalytics.tsx', 58792, 'useCheckpointStartedAnalytics', False),
        ('modules/checkpoint/native/useCheckpointScreenshotAnalytics.tsx', 58798, 'useCheckpointScreenshotAnalytics', False),
    ],
    'telemetry': [
        ('libdiscoreExperiments.tsx', 32817, 'shouldCollectMetrics', False),
        ('websocketTelemetryHook.android.tsx', 78018, 'installWebsocketTelemetryHook', False),
        ('BaseTelemetryChannel.tsx', 27891, 'append', False),
        ('TelemetryRingNative.android.tsx', 27894, 'append', False),
        ('AppStartPerformance.tsx', 20687, 'isTracing', False),
        ('TelemetryRingLifecycle.tsx', 25656, '_initialize', False),
        ('ZoomedInTelemetry.tsx', 27869, 'shouldRun', False),
        ('ZoomedInAnalyticsExperiment.tsx', 27874, 'isZoomedExperimentEnabled', False),
        ('BaseTelemetryExportChannel.tsx', 27880, 'start', False),
        ('BaseTelemetryExportChannel.tsx', 27886, '_kick', True),
        ('TTIAnalyticsUtils.tsx', 45872, '_trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 45876, 'trackAppOpened', False),
        ('TTIAnalyticsUtils.tsx', 45877, 'trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 45879, 'trackAppLaunchCompleted', False),
        ('timeRequire.native.tsx', 46021, 'timeRequire', False),
        ('PerformanceAnalyticsActionCreators.tsx', 46760, 'ttiRecorded', False),
        ('ArtProfileAnalytics.android.tsx', 46764, 'trackAndroidArtProfileSnapshot', False),
        ('TouchEventAnalyticsManager.android.tsx', 67685, '_initialize', False),
        ('isJankScreenReportingEnabled.tsx', 71700, 'isJankScreenReportingEnabled', False),
        ('navigationTTIEnabled.tsx', 73149, 'isNavigationTTIEnabled', False),
        ('NavigationSpanTracker.tsx', 58591, 'beginNavigation', False),
        ('NavigationSpanTracker.tsx', 58592, 'recordComponentSpan', False),
        ('NavigationSpanTracker.tsx', 58600, 'recordLateComponentLayout', False),
        ('NavigationSpanTracker.tsx', 58604, 'flush', False),
        ('trackHttpRequest.tsx', 75826, 'trackHttpRequest', False),
        ('JankSessionManager.android.tsx', 76305, '_initialize', False),
        ('JankSessionManager.android.tsx', 76308, 'deliverPendingSessions', False),
        ('JankNavigationReporter.native.tsx', 76310, 'attach', False),
        ('JankNavigationReporter.native.tsx', 76311, 'handleDispatch', False),
        ('JankNavigationReporter.native.tsx', 76312, 'handleStateSettled', False),
        ('JankStatsManager.android.tsx', 76318, 'handleAppStateUpdate', False),
        ('JankStatsManager.android.tsx', 76319, 'handleConnectionOpenSupplemental', False),
        ('JankStatsManager.android.tsx', 76320, 'scheduleReport', False),
        ('JankStatsManager.android.tsx', 76321, 'sendReport', False),
        ('NavigationTTIDispatcherManager.tsx', 77929, 'handleChannelSelect', False),
        ('modules/libdiscore/timerUtils.tsx', 78058, 'flushDelayLogs', False),
        ('modules/libdiscore/timerUtils.tsx', 78059, 'onTimersDelayCallback', False),
        ('modules/libdiscore/timerUtils.tsx', 78060, 'setupLibdiscoreTimersMonitor', False),
        ('modules/media/native/ImageLoadMetricsManager.native.tsx', 76301, 'trackImageLoadMetric', False),
        ('modules/media/native/ImageLoadMetricsManager.native.tsx', 119548, 'handleImageLoadMetricsBatch', False),
    ],
    'crash': [
        (None, 80288, 'send', True),
        ('SentryInitUtils.tsx', 25653, 'initSentry', False),
        ('addSentryBreadcrumb.native.tsx', 22789, 'addSentryBreadcrumb', False),
        ('SentryUtils.native.tsx', 25633, 'setUser', False),
        ('SentryUtils.native.tsx', 25634, 'clearUser', False),
        ('SentryUtils.native.tsx', 25635, 'setTags', False),
        ('SentryUtils.native.tsx', 25636, 'setExtra', False),
        ('SentryUtils.native.tsx', 25637, 'captureException', False),
        ('SentryUtils.native.tsx', 25638, 'captureCrash', False),
        ('SentryUtils.native.tsx', 25639, 'captureMessage', False),
        ('SentryUtils.native.tsx', 25640, 'addFeatureFlag', False),
        ('SentryUtils.native.tsx', 25641, 'addBreadcrumb', False),
        ('SentryUtils.native.tsx', 25647, 'getLastCrashReport', True),
        ('SentryInitUtils.tsx', 25652, 'trackCrash', False),
        ('AppCrashedFatalReport.android.tsx', 78061, 'init', False),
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
