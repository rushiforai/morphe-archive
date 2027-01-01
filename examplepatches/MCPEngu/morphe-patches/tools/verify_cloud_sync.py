#!/usr/bin/env python3
"""Exercise the Java sync loop and status updates offline with JDK 21.

Run from the repo root with python3 tools/verify_cloud_sync.py.
The fixture substitutes Android callbacks, preferences and the service response.
"""
from pathlib import Path
import subprocess
import tempfile


def block(source, start, end="\n    }"):
    pos = source.index(start)
    return source[pos:source.index(end, pos) + len(end)]


def main():
    src = Path("extensions/extension/src/main/java/app/mcpengu/extension/sbraccount")
    client = (src / "SamsungCloudDataClient.java").read_text()
    engine = (src / "SamsungCloudRecordSyncEngine.java").read_text()
    bridge = (src / "SamsungCloudRpcBridge.java").read_text()
    loop = block(engine, "Set<String> deduped")
    denial = block(engine, "if (isPermissionDeniedFailure(t))", "\n            }")
    code = """
import java.util.*;
import java.lang.reflect.Method;

class SamsungCloudRecordSyncEngine {
    static final String TAG = "";
    static class Log { static void i(String a, String b) {} static void w(String a, String b) {} }
    static class TextUtils { static boolean isEmpty(String s) { return s == null || s.isEmpty(); } }
    static class SamsungAccountBridge {
        static boolean internalMode = false;
        static boolean shouldUseInternalAccount() { return internalMode; }
        static class AccountAuthInfo {}
    }
    static class SamsungCloudDataClient {
        static final Set<String> sV2PermissionDeniedTables = new HashSet<>();
        static void clearV3Unsupported(String tableName) {}
        %s
    }
    static void notifyCategorySyncStarted(String id) {}
    static void notifyCategorySyncCompleted(Object ctx, String id) {}
    static void sendSyncStateMessage(int code, Object arg) {}
    record SyncSpec(String contentId, String tableName, boolean isStreamSync) {}
    %s
    static final Map<String, Object> LOCKS = Map.of();
    static final Map<String, SyncSpec> SPECS = new HashMap<>();
    static final Set<String> denied = new HashSet<>();
    static final List<String> attempts = new ArrayList<>();
    %s
    %s
    static SyncOutcome syncSingleSpec(Object ctx, SyncSpec spec, Object... args) {
        attempts.add(spec.contentId);
        if (denied.contains(spec.contentId)) {
            %s
        }
        return SyncOutcome.SUCCESS;
    }
    static boolean sync(List<String> cids, boolean isManual) {
        Context appCtx = new Context();
        SamsungAccountBridge.AccountAuthInfo auth = null;
        attempts.clear();
        %s

    static class Context { boolean success = true; long time = 1; }
    static final String CID_OPEN_TABS = "open_tabs";
    static final String CID_BOOKMARKS = "bookmarks";
    static final String CID_SAVED_PAGES = "saved_pages";
    static final String CID_QUICK_ACCESS = "quick_access";
    static final String CID_HISTORY = "history";
    static final List<String> ALL_CIDS = List.of(
            CID_OPEN_TABS, CID_BOOKMARKS, CID_SAVED_PAGES, CID_QUICK_ACCESS, CID_HISTORY);
    %s
    static final Set<String> enabledPrefs = new HashSet<>(ALL_CIDS);
    static boolean isCategoryEnabled(Context c, String id) {
        return isSupportedInCurrentMode(id) && enabledPrefs.contains(id);
    }
    static class SamsungCloudRpcBridge {}
    static Method sUpdateBoolPref, sUpdateLongPref;
    public static void setOk(Context c, String key, boolean ok) { c.success = ok; }
    public static void setTime(Context c, String key, long value) { c.time = value; }
    %s

    public static void main(String[] args) throws Exception {
        SPECS.put(CID_OPEN_TABS, new SyncSpec(CID_OPEN_TABS, "kvs.sbrowsertabs", false));
        SPECS.put(CID_BOOKMARKS, new SyncSpec(CID_BOOKMARKS, "kvs.bookmark", false));
        SPECS.put(CID_SAVED_PAGES, new SyncSpec(CID_SAVED_PAGES, "com.samsung.sbrowser.saved_page", true));
        SPECS.put(CID_QUICK_ACCESS, new SyncSpec(CID_QUICK_ACCESS, "com.samsung.sbrowser.quickaccess2", false));
        SPECS.put(CID_HISTORY, new SyncSpec(CID_HISTORY, "com.samsung.sbrowser.history", true));

        Class<?> cls = SamsungCloudRecordSyncEngine.class;
        sUpdateBoolPref = cls.getMethod("setOk", Context.class, String.class, boolean.class);
        sUpdateLongPref = cls.getMethod("setTime", Context.class, String.class, long.class);
        Context ctx = new Context();

        // 1. ALL modes participate in every category (legacy SCloud-driven path restored):
        // stream_sync tables are no longer mode-gated, and internalMode must not change activeCids.
        for (boolean internal : new boolean[] {true, false}) {
            SamsungAccountBridge.internalMode = internal;
            assert activeCids().equals(ALL_CIDS) : "activeCids ignores mode";

            denied.clear();
            assert sync(ALL_CIDS, true) && attempts.equals(ALL_CIDS) : "manual sync all";
            assert sync(ALL_CIDS, false) && attempts.equals(ALL_CIDS) : "auto sync all";
            assert sync(List.of(CID_SAVED_PAGES, CID_HISTORY), true)
                    && attempts.equals(List.of(CID_SAVED_PAGES, CID_HISTORY)) : "stream sync runs";

            // A 403 denial is recorded, blocks background retries, surfaces failure, and
            // clears on the next manual success.
            denied.add(CID_HISTORY);
            assert !sync(ALL_CIDS, true) && attempts.equals(ALL_CIDS) : "denied run fails";
            updateSyncStatusPrefs(ctx, false, true);
            assert !ctx.success && isPermissionDenied(CID_HISTORY) : "denied status recorded";
            assert !sync(ALL_CIDS, false) && attempts.equals(sub(ALL_CIDS, CID_HISTORY)) : "background skip";
            denied.remove(CID_HISTORY);
            assert sync(ALL_CIDS, true) && attempts.equals(ALL_CIDS) : "manual recovery";
            updateSyncStatusPrefs(ctx, true, true);
            assert ctx.success && !isPermissionDenied(CID_HISTORY) : "denial cleared";

            // A disabled category is skipped and does not block overall success.
            enabledPrefs.remove(CID_SAVED_PAGES);
            List<String> enabledActive = new ArrayList<>();
            for (String id : activeCids()) {
                if (isCategoryEnabled(ctx, id)) enabledActive.add(id);
            }
            updateSyncStatusPrefs(ctx, sync(enabledActive, false), false);
            assert ctx.success : "disabled category success";
            enabledPrefs.add(CID_SAVED_PAGES);
        }
        System.out.println("PASS  Samsung Cloud all-mode participation, denial, partial refresh and recovery");
    }

    static List<String> sub(List<String> all, String drop) {
        List<String> out = new ArrayList<>(all);
        out.remove(drop);
        return out;
    }
}
""" % (
        client[client.index("public static boolean isV2PermissionDenied"):
               client.index("static boolean isPermissionDeniedResponse")],
        block(engine, "private enum SyncOutcome"),
        block(engine, "static boolean isSupportedInCurrentMode(String cid)"),
        block(engine, "static boolean isPermissionDenied(String cid)"),
        denial.split("{", 1)[1].rsplit("}", 1)[0],
        loop,
        bridge[bridge.index("private static List<String> activeCids()"):
               bridge.index("}", bridge.index("private static List<String> activeCids()")) + 1],
        block(bridge, "private static void updateSyncStatusPrefs"),
    )
    with tempfile.TemporaryDirectory() as directory:
        java = Path(directory) / "SamsungCloudRecordSyncEngine.java"
        java.write_text(code)
        subprocess.run(["java", "-ea", str(java)], check=True)


if __name__ == "__main__":
    main()
