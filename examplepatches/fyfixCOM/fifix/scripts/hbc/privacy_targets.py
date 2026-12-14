"""Print the HbcPrivacy target lists for the pinned bundle (functions located by name and module)."""
import sys, os, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle

# Each tuple is (module_path_or_None, function_id_in_355_10, function_name, promise)
# When porting to a new Discord build, pass --locate to resolve functions by (module_path, function_name)
# automatically instead of hardcoded function IDs.
G = {
    'analytics': [
        ('modules/monitoring/MonitoringAgent.tsx', 39097, 'increment', False),
        ('modules/monitoring/MonitoringAgent.tsx', 39098, 'distribution', False),
        ('modules/monitoring/MonitoringAgent.tsx', 39099, '_flush', False),
        ('../discord_common/js/packages/analytics-utils/AnalyticsUtils.tsx', 84401, 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 84405, 'drainEventsQueue', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 84406, 'submitEventsImmediately', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 84407, 'flushQueuedEvents', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 84408, 'sendTelemetryEvent', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingStore.tsx', 84404, 'scheduleDrain', False),
        ('utils/AnalyticsUtils.tsx', 26353, 'startRecordingAnalyticsEvents', False),
        ('utils/AnalyticsUtils.tsx', 26285, 'addBreadcrumb', False),
        ('utils/AnalyticsUtils.tsx', 26286, 'expandEventProperties', False),
        ('utils/AnalyticsUtils.tsx', 26287, 'debugLogEvent', False),
        ('utils/AnalyticsUtils.tsx', 26358, 'trackNetworkAction', False),
        ('modules/app_analytics/ImpressionStore.tsx', 26361, 'setCurrentImpression', False),
        ('modules/app_analytics/ImpressionStore.tsx', 26362, 'cleanupImpression', False),
        ('modules/app_analytics/ImpressionStore.tsx', 26363, 'setDebugTrackedData', False),
        ('modules/app_analytics/ImpressionStore.tsx', 26364, 'getLocation', False),
        ('../discord_common/js/packages/analytics-utils/AnalyticsTrackingActionCreators.tsx', 84507, 'track', True),
        ('modules/analytics_sessions/SessionHeartbeatScheduler.tsx', 47262, '_trackHeartbeat', False),
        ('modules/app_analytics/clickstream/Clickstream.tsx', 47282, 'isClickstreamEnabled', False),
        ('modules/app_analytics/clickstream/ClickstreamExperiment.tsx', 47285, 'clickstreamExperimentEnabled', False),
        ('modules/app_analytics/useTrackImpression.tsx', 38559, 'trackImpression', False),
        ('modules/app_analytics/useTrackImpression.tsx', 38560, 'useTrackImpression', False),
        ('modules/search/native/tracking/Tracking.tsx', 65296, 'trackSearchOpened', False),
        ('modules/search/native/tracking/Tracking.tsx', 65297, 'trackSearchStarted', False),
        ('modules/search/native/tracking/Tracking.tsx', 65298, 'trackSearchResultClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 65299, 'trackSearchResultReturned', False),
        ('modules/search/native/tracking/Tracking.tsx', 65300, 'trackSearchEmptyResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 65301, 'trackSearchEmptyMessageResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 65302, 'trackSearchClosed', False),
        ('modules/search/native/tracking/Tracking.tsx', 65303, 'trackSearchIndexing', False),
        ('modules/search/native/tracking/Tracking.tsx', 65304, 'trackSearchHistoryClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 65305, 'trackSuggestedSearchClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 65306, 'trackSearchFilterAdd', False),
        ('modules/search/native/tracking/Tracking.tsx', 65307, 'trackSearchFilterRemove', False),
        ('modules/search/native/tracking/Tracking.tsx', 65308, 'trackSearchTabSelected', False),
        ('modules/gateway/GatewaySocketAnalytics.tsx', 68203, 'logReadyPayloadReceived', False),
        ('modules/gateway/GatewaySocketAnalytics.tsx', 68205, 'getReadyPayloadByteSizeAnalytics', False),
        ('modules/gateway/GatewaySocketAnalytics.tsx', 68206, 'logGatewayConnected', False),
        ('modules/gateway/GatewaySocketAnalytics.tsx', 68208, 'logResumeAnalytics', False),
        ('components_native/AutoAnalytics.tsx', 77117, 'componentDidMount', False),
        ('components_native/AutoAnalytics.tsx', 77118, 'componentDidUpdate', False),
        ('components_native/AutoAnalytics.tsx', 77120, '_trackWithMetadata', False),
        ('modules/app_analytics/AppAnalyticsManager.tsx', 78445, '_initialize', False),
        ('modules/app_analytics/AppAnalyticsManager.tsx', 78447, '_trackStartSpeaking', False),
        ('modules/app_analytics/AppAnalyticsManager.tsx', 78448, '_trackStartListening', False),
    ],
    'telemetry': [
        ('modules/libdiscore/libdiscoreExperiments.tsx', 34019, 'shouldCollectMetrics', False),
        ('lib/websocketTelemetryHook.android.tsx', 80269, 'installWebsocketTelemetryHook', False),
        ('modules/telemetry_ring/native/channels/BaseTelemetryChannel.tsx', 28432, 'append', False),
        ('modules/telemetry_ring/native/TelemetryRingNative.android.tsx', 28435, 'append', False),
        ('../discord_common/js/packages/app-start-performance/AppStartPerformance.tsx', 21077, 'isTracing', False),
        ('modules/telemetry_ring/native/TelemetryRingLifecycle.tsx', 26206, '_initialize', False),
        ('modules/telemetry_ring/native/TelemetryRingLifecycle.tsx', 26205, '_updateZoomedInExport', False),
        ('modules/telemetry_ring/native/channels/ZoomedInTelemetry.tsx', 28410, 'shouldRun', False),
        ('modules/telemetry_ring/native/ZoomedInAnalyticsExperiment.tsx', 28415, 'isZoomedExperimentEnabled', False),
        ('modules/telemetry_ring/native/channels/BaseTelemetryExportChannel.tsx', 28427, '_kick', True),
        ('modules/tti_analytics/native/TTIAnalyticsUtils.tsx', 47303, '_trackAppUIViewed', False),
        ('modules/tti_analytics/native/TTIAnalyticsUtils.tsx', 47307, 'trackAppOpened', False),
        ('modules/tti_analytics/native/TTIAnalyticsUtils.tsx', 47308, 'trackAppUIViewed', False),
        ('modules/tti_analytics/native/TTIAnalyticsUtils.tsx', 47310, 'trackAppLaunchCompleted', False),
        ('../discord_common/js/shared/timeRequire.native.tsx', 47452, 'timeRequire', False),
        ('modules/tti_analytics/native/PerformanceAnalyticsActionCreators.tsx', 48344, 'ttiRecorded', False),
        ('modules/tti_analytics/native/ArtProfileAnalytics.android.tsx', 48348, 'trackAndroidArtProfileSnapshot', False),
        ('modules/touch_analytics/TouchEventAnalyticsManager.android.tsx', 71325, '_initialize', False),
        ('modules/jank_stats/native/isJankScreenReportingEnabled.tsx', 75240, 'isJankScreenReportingEnabled', False),
        ('modules/tti_analytics/native/navigation/navigationTTIEnabled.tsx', 76675, 'isNavigationTTIEnabled', False),
        ('modules/tti_analytics/native/navigation/NavigationSpanTracker.tsx', 64335, 'beginNavigation', False),
        ('modules/tti_analytics/native/navigation/NavigationSpanTracker.tsx', 64336, 'recordComponentSpan', False),
        ('modules/tti_analytics/native/navigation/NavigationSpanTracker.tsx', 64344, 'recordLateComponentLayout', False),
        ('modules/tti_analytics/native/navigation/NavigationSpanTracker.tsx', 64348, 'flush', False),
        ('modules/telemetry_ring/trackHttpRequest.tsx', 78251, 'trackHttpRequest', False),
        ('modules/jank_stats/native/JankSessionManager.android.tsx', 78748, '_initialize', False),
        ('modules/jank_stats/native/JankSessionManager.android.tsx', 78751, 'deliverPendingSessions', False),
        ('modules/jank_stats/native/JankNavigationReporter.native.tsx', 78753, 'attach', False),
        ('modules/jank_stats/native/JankNavigationReporter.native.tsx', 78754, 'handleDispatch', False),
        ('modules/jank_stats/native/JankNavigationReporter.native.tsx', 78755, 'handleStateSettled', False),
        ('modules/jank_stats/native/JankStatsManager.android.tsx', 78761, 'handleAppStateUpdate', False),
        ('modules/jank_stats/native/JankStatsManager.android.tsx', 78762, 'handleConnectionOpenSupplemental', False),
        ('modules/jank_stats/native/JankStatsManager.android.tsx', 78763, 'scheduleReport', False),
        ('modules/jank_stats/native/JankStatsManager.android.tsx', 78764, 'sendReport', False),
        ('modules/tti_analytics/native/navigation/NavigationTTIDispatcherManager.tsx', 80178, 'handleChannelSelect', False),
        ('modules/libdiscore/timerUtils.tsx', 80309, 'flushDelayLogs', False),
        ('modules/libdiscore/timerUtils.tsx', 80310, 'onTimersDelayCallback', False),
        ('modules/libdiscore/timerUtils.tsx', 80311, 'setupLibdiscoreTimersMonitor', False),
    ],
    'crash': [
        ('modules/errors/native/SentryInitUtils.tsx', 26203, 'initSentry', False),
        ('modules/sentry/addSentryBreadcrumb.native.tsx', 23177, 'addSentryBreadcrumb', False),
        ('utils/SentryUtils.native.tsx', 26184, 'setUser', False),
        ('utils/SentryUtils.native.tsx', 26185, 'clearUser', False),
        ('utils/SentryUtils.native.tsx', 26186, 'setTags', False),
        ('utils/SentryUtils.native.tsx', 26187, 'setExtra', False),
        ('utils/SentryUtils.native.tsx', 26188, 'captureException', False),
        ('utils/SentryUtils.native.tsx', 26189, 'captureCrash', False),
        ('utils/SentryUtils.native.tsx', 26190, 'captureMessage', False),
        ('utils/SentryUtils.native.tsx', 26191, 'addFeatureFlag', False),
        ('utils/SentryUtils.native.tsx', 26192, 'addBreadcrumb', False),
        ('utils/SentryUtils.native.tsx', 26197, 'getLastCrashReport', True),
        ('modules/errors/native/SentryInitUtils.tsx', 26202, 'trackCrash', False),
        ('modules/errors/native/SentryInitUtils.tsx', 125884, 'shouldCreateSpanForRequest', False),
        ('modules/debug/native/AppCrashedFatalReport.android.tsx', 80312, 'init', False),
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
