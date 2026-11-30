"""Print the HbcPrivacy target lists for the pinned bundle (functions located by name and module)."""
import sys, os, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle

# Each tuple is (module_path_or_None, function_id_in_351_11, function_name, promise)
# When porting to a new Discord build, pass --locate to resolve functions by (module_path, function_name)
# automatically instead of hardcoded function IDs.
G = {
    'analytics': [
        ('MonitoringAgent.tsx', 37559, 'increment', False),
        ('MonitoringAgent.tsx', 37560, 'distribution', False),
        ('MonitoringAgent.tsx', 37561, '_flush', False),
        ('utils/AnalyticsUtils.tsx', 24981, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsUtils.tsx', 88411, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 88415, 'drainEventsQueue', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 88416, 'submitEventsImmediately', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 88417, 'flushQueuedEvents', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 88418, 'sendTelemetryEvent', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 88414, 'scheduleDrain', False),
        ('utils/AnalyticsUtils.tsx', 24984, 'startRecordingAnalyticsEvents', False),
        ('utils/AnalyticsUtils.tsx', 24916, 'addBreadcrumb', False),
        ('utils/AnalyticsUtils.tsx', 24917, 'expandEventProperties', False),
        ('utils/AnalyticsUtils.tsx', 24918, 'debugLogEvent', False),
        ('utils/AnalyticsUtils.tsx', 24989, 'trackNetworkAction', False),
        ('ImpressionStore.tsx', 24992, 'setCurrentImpression', False),
        ('ImpressionStore.tsx', 24993, 'cleanupImpression', False),
        ('ImpressionStore.tsx', 24994, 'setDebugTrackedData', False),
        ('ImpressionStore.tsx', 24995, 'getLocation', False),
        ('SessionHeartbeatScheduler.tsx', 43121, '_trackHeartbeat', False),
        ('Clickstream.tsx', 43141, 'isClickstreamEnabled', False),
        ('ClickstreamExperiment.tsx', 43144, 'clickstreamExperimentEnabled', False),
        ('useTrackImpression.tsx', 50693, 'trackImpression', False),
        ('useTrackImpression.tsx', 50694, 'useTrackImpression', False),
        ('useTrackImpression.tsx', 50695, 'useTrackImpression', False),
        ('modules/search/native/tracking/Tracking.tsx', 64411, 'trackSearchOpened', False),
        ('modules/search/native/tracking/Tracking.tsx', 64412, 'trackSearchStarted', False),
        ('modules/search/native/tracking/Tracking.tsx', 64413, 'trackSearchResultClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 64414, 'trackSearchResultReturned', False),
        ('modules/search/native/tracking/Tracking.tsx', 64415, 'trackSearchEmptyResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 64416, 'trackSearchEmptyMessageResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 64417, 'trackSearchClosed', False),
        ('modules/search/native/tracking/Tracking.tsx', 64418, 'trackSearchIndexing', False),
        ('modules/search/native/tracking/Tracking.tsx', 64419, 'trackSearchHistoryClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 64420, 'trackSuggestedSearchClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 64421, 'trackSearchFilterAdd', False),
        ('modules/search/native/tracking/Tracking.tsx', 64422, 'trackSearchFilterRemove', False),
        ('modules/search/native/tracking/Tracking.tsx', 64423, 'trackSearchTabSelected', False),
        ('GatewaySocketAnalytics.tsx', 69330, 'logReadyPayloadReceived', False),
        ('GatewaySocketAnalytics.tsx', 69332, 'getReadyPayloadByteSizeAnalytics', False),
        ('GatewaySocketAnalytics.tsx', 69333, 'logGatewayConnected', False),
        ('GatewaySocketAnalytics.tsx', 69335, 'logResumeAnalytics', False),
        ('AutoAnalytics.tsx', 80149, 'componentDidMount', False),
        ('AutoAnalytics.tsx', 80150, 'componentDidUpdate', False),
        ('AutoAnalytics.tsx', 80152, '_trackWithMetadata', False),
        ('AppAnalyticsManager.tsx', 82069, '_initialize', False),
        ('AppAnalyticsManager.tsx', 82071, '_trackStartSpeaking', False),
        ('AppAnalyticsManager.tsx', 82072, '_trackStartListening', False),
    ],
    'telemetry': [
        ('libdiscoreExperiments.tsx', 21365, 'shouldCollectMetrics', False),
        ('websocketTelemetryHook.android.tsx', 84266, 'installWebsocketTelemetryHook', False),
        ('BaseTelemetryChannel.tsx', 26961, 'append', False),
        ('TelemetryRingNative.android.tsx', 26964, 'append', False),
        ('AppStartPerformance.tsx', 19668, 'isTracing', False),
        ('TelemetryRingLifecycle.tsx', 24862, '_initialize', False),
        ('ZoomedInTelemetry.tsx', 26939, 'shouldRun', False),
        ('ZoomedInAnalyticsExperiment.tsx', 26944, 'isZoomedExperimentEnabled', False),
        ('BaseTelemetryExportChannel.tsx', 26950, 'start', False),
        ('BaseTelemetryExportChannel.tsx', 26956, '_kick', True),
        ('TTIAnalyticsUtils.tsx', 43160, '_trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 43164, 'trackAppOpened', False),
        ('TTIAnalyticsUtils.tsx', 43165, 'trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 43167, 'trackAppLaunchCompleted', False),
        ('timeRequire.native.tsx', 43309, 'timeRequire', False),
        ('PerformanceAnalyticsActionCreators.tsx', 44557, 'ttiRecorded', False),
        ('ArtProfileAnalytics.android.tsx', 44561, 'trackAndroidArtProfileSnapshot', False),
        ('TouchEventAnalyticsManager.android.tsx', 72371, '_initialize', False),
        ('isJankScreenReportingEnabled.tsx', 77580, 'isJankScreenReportingEnabled', False),
        ('navigationTTIEnabled.tsx', 79388, 'isNavigationTTIEnabled', False),
        ('NavigationSpanTracker.tsx', 62856, 'beginNavigation', False),
        ('NavigationSpanTracker.tsx', 62857, 'recordComponentSpan', False),
        ('NavigationSpanTracker.tsx', 62865, 'recordLateComponentLayout', False),
        ('NavigationSpanTracker.tsx', 62869, 'flush', False),
        ('trackHttpRequest.tsx', 81866, 'trackHttpRequest', False),
        ('JankSessionManager.android.tsx', 82370, '_initialize', False),
        ('JankSessionManager.android.tsx', 82373, 'deliverPendingSessions', False),
        ('JankNavigationReporter.native.tsx', 82375, 'attach', False),
        ('JankNavigationReporter.native.tsx', 82376, 'handleDispatch', False),
        ('JankNavigationReporter.native.tsx', 82377, 'handleStateSettled', False),
        ('JankStatsManager.android.tsx', 82384, 'handleAppStateUpdate', False),
        ('JankStatsManager.android.tsx', 82385, 'handleConnectionOpenSupplemental', False),
        ('JankStatsManager.android.tsx', 82386, 'scheduleReport', False),
        ('JankStatsManager.android.tsx', 82387, 'sendReport', False),
        ('NavigationTTIDispatcherManager.tsx', 84145, 'handleChannelSelect', False),
        ('modules/libdiscore/timerUtils.tsx', 84306, 'flushDelayLogs', False),
        ('modules/libdiscore/timerUtils.tsx', 84307, 'onTimersDelayCallback', False),
        ('modules/libdiscore/timerUtils.tsx', 84308, 'setupLibdiscoreTimersMonitor', False),
    ],
    'crash': [
        (None, 86542, 'send', True),
        (None, 115545, 'send', True),
        ('SentryInitUtils.tsx', 24859, 'initSentry', False),
        ('addSentryBreadcrumb.native.tsx', 21828, 'addSentryBreadcrumb', False),
        ('SentryUtils.native.tsx', 24840, 'setUser', False),
        ('SentryUtils.native.tsx', 24841, 'clearUser', False),
        ('SentryUtils.native.tsx', 24842, 'setTags', False),
        ('SentryUtils.native.tsx', 24843, 'setExtra', False),
        ('SentryUtils.native.tsx', 24844, 'captureException', False),
        ('SentryUtils.native.tsx', 24845, 'captureCrash', False),
        ('SentryUtils.native.tsx', 24846, 'captureMessage', False),
        ('SentryUtils.native.tsx', 24847, 'addFeatureFlag', False),
        ('SentryUtils.native.tsx', 24848, 'addBreadcrumb', False),
        ('SentryUtils.native.tsx', 24853, 'getLastCrashReport', True),
        ('SentryInitUtils.tsx', 24858, 'trackCrash', False),
        ('AppCrashedFatalReport.android.tsx', 84309, 'init', False),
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
            if locate and mod and (i >= h.h['functionCount'] or h.fname(i) != n or not h.func(i)['expanded'] or (h.func(i)['flags'] & 0xc8 != 0)):
                mid = path_to_mid.get(mod) or path_to_mid.get(os.path.basename(mod))
                if mid is not None:
                    matches = [f for f in B.tree(mid) if h.fname(f) == n and h.func(f)['expanded'] and (h.func(f)['flags'] & 0xc8 == 0)]
                    if len(matches) == 1:
                        i = matches[0]
            f = h.func(i)
            assert h.fname(i) == n and f['expanded'], (i, n, h.fname(i))
            assert f['flags'] & 0xc8 == 0, f"#{i} ({n}) has exception handler or non-normal flags: 0x{f['flags']:02x}"
            assert owners[f['offset']] == 1, f"#{i} ({n}) shares its body with {owners[f['offset']] - 1} other function(s)"
            body = hashlib.sha256(b[f['offset']:f['offset'] + f['size']]).hexdigest()
            exp = hashlib.sha256(b[f['header']:f['header'] + 40]).hexdigest()
            print(f'        Target({i}, "{n}", {f["offset"]}, {f["size"]}, "{b[128+i*12:140+i*12].hex()}", "{body}", {"true" if p else "false"}, "{exp}"),')
        print("    )")


if __name__ == '__main__':
    main()
