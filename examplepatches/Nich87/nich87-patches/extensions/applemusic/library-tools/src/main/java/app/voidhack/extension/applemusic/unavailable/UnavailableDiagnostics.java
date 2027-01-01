package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.CatalogRateLimit;
import app.voidhack.extension.applemusic.shared.LibraryDiagnostics;

import java.util.List;

final class UnavailableDiagnostics {
    private UnavailableDiagnostics() {}

    static String formatLogReport(String timestampUtc, String appInfo, String androidInfo, String locale,
                                  String action, UnavailableRepairService service, UnavailableModels.ScanResult scan,
                                  List<String> events, String diagnostic, Throwable error) {
        StringBuilder out = new StringBuilder("Nich87 Patches - Unavailable Track Repair Diagnostic Log\n");
        out.append("timestamp=").append(timestampUtc).append('\n');
        out.append("app=").append(appInfo).append('\n');
        out.append("android=").append(androidInfo).append('\n');
        out.append("locale=").append(locale).append('\n');
        out.append("action=").append(action).append('\n');
        if (error != null && "scan".equals(action) && scan != null && scan.checkpoint != null) {
            scan = service.assemble(scan.checkpoint, scan.pauseReason);
        }
        int raw = scan == null ? service.lastLibrarySongs() : scan.totalLibrarySongs;
        int unavailable = scan == null ? service.lastUnavailableSongs() : scan.unavailableCount();
        if (raw >= 0) out.append("tracks_raw=").append(raw).append('\n');
        if (unavailable >= 0) out.append("tracks_unavailable=").append(unavailable).append('\n');
        if (scan != null) {
            out.append("tracks_matched=").append(scan.matchedCount).append('\n');
            out.append("tracks_unmatched=").append(scan.unmatchedCount).append('\n');
            out.append("tracks_pending=").append(scan.pendingCount).append('\n');
        }
        CatalogRateLimit limits = service.limits();
        out.append("rate_limit_retries=").append(limits.retries()).append('\n');
        out.append("rate_limit_wait_ms=").append(limits.waitedMs()).append('\n');
        out.append("cooldown_remaining_ms=").append(limits.remainingMs()).append('\n');
        if (limits.lastLimit() != null) out.append("last_rate_limit=").append(limits.lastLimit().getMessage()).append('\n');
        out.append("diagnostic=").append(diagnostic.replace('\r', ' ').replace('\n', ' ')).append('\n');
        out.append("\n[timeline]\n");
        for (String event : events) out.append(event).append('\n');
        String stack = LibraryDiagnostics.stackSummary(error);
        if (!stack.isEmpty()) out.append("\n[stack]\n").append(stack).append('\n');
        return out.toString();
    }
}
