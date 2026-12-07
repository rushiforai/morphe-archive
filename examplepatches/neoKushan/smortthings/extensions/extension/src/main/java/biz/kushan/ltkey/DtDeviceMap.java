package biz.kushan.ltkey;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Resolves the OCF {@code di} of the device shown on the Edit screen from its SmartThings cloud
 * {@code deviceId}, so a harvested OwnerPSK can be matched to a device whose cloud {@code deviceId}
 * differs from its OCF {@code di} (e.g. {@code sct:1} TVs and soundbars).
 *
 * <p>SmartThings does not persist the local OCF {@code di} in any of its SQLite tables for these
 * devices — post-onboarding control goes via cloud REST / VD using the cloud {@code deviceId}.
 * Instead, this bridges the two authoritatively via the device itself on the local Wi-Fi LAN:
 * <ol>
 *   <li>Read SmartThings device metadata ({@code datalayer.DeviceDomain},
 *       {@code mediaoutput.DeviceDomain}, {@code BackgroundDeviceDomain}, {@code DeviceItem}, and
 *       {@code NearbyDeviceItem}) read-only across {@code databases/}.</li>
 *   <li>Bind a CoAP UDP socket to the active Wi-Fi {@link android.net.Network}, acquire a
 *       {@link android.net.wifi.WifiManager.MulticastLock}, and probe the LAN via multicast
 *       {@code GET /oic/d}, unicast hint IPs, and a directed local-/24 subnet-sweep fallback,
 *       strictly filtering responders to {@code di}s we hold a harvested OwnerPSK for.</li>
 *   <li>Match via {@link DtDeviceMatcher} (Tier 1 unique UUID/MAC/corroborated-IP, or Tier 2
 *       multi-attribute hardware/name match with a two-sided uniqueness guard).</li>
 * </ol>
 *
 * <p>Must ONLY be called from a background thread (performs UDP/TCP LAN I/O). All reads are
 * read-only and fully guarded; no secrets are read or logged.
 */
final class DtDeviceMap {

    private DtDeviceMap() {}

    /**
     * @return the OCF {@code di} (one of {@code candidateDis}, original stored form) authoritatively
     * linked to {@code cloudDeviceId}, or null if no unambiguous match is found.
     */
    static String resolveDi(Context ctx, String cloudDeviceId, List<String> candidateDis) {
        if (cloudDeviceId == null || cloudDeviceId.isEmpty()
                || candidateDis == null || candidateDis.isEmpty()) {
            return null;
        }
        try {
            Map<String, String> normToOriginalDi = new HashMap<>();
            for (String di : candidateDis) {
                String nd = DtDeviceMatcher.normUuid(di);
                if (nd != null) normToOriginalDi.put(nd, di);
            }
            if (normToOriginalDi.isEmpty()) return null;

            // 1. Assemble CloudProfiles + best-effort NearbyDeviceItem hint IPs from SQLite DBs.
            Set<String> hintIps = new LinkedHashSet<>();
            Map<String, DtDeviceMatcher.CloudProfile> profiles = readCloudProfiles(ctx, hintIps);
            DtDeviceMatcher.CloudProfile target = findProfile(profiles, cloudDeviceId);
            if (target == null) {
                DtLog.i("resolveDi: no CloudProfile in DBs for " + cloudDeviceId);
                return null;
            }
            if (target.deviceIp != null) hintIps.add(target.deviceIp);

            // 2. Bind to active Wi-Fi Network, acquire MulticastLock, and probe LAN.
            DtWifiNet wifi = DtWifiNet.detect(ctx);
            wifi.acquireMulticastLock(ctx);
            List<DtCoap.OcfDeviceInfo> lanCandidates;
            try {
                lanCandidates = DtCoap.probeLan(
                        normToOriginalDi.keySet(),
                        hintIps,
                        wifi.localIpv4,
                        wifi.prefixLength,
                        wifi.socketBinder());
            } finally {
                wifi.releaseMulticastLock();
            }

            if (lanCandidates.isEmpty()) {
                DtLog.i("resolveDi: 0 LAN OCF responders matched stored dis=" + candidateDis.size()
                        + " (wifiIp=" + wifi.localIpv4 + ", hints=" + hintIps.size()
                        + ", deviceType=" + target.ocfDeviceType + ", model=" + target.modelNumber + ")");
                return null;
            }

            // 3. Authoritative two-tier match with two-sided uniqueness guard.
            List<DtDeviceMatcher.CloudProfile> allProfiles = new ArrayList<>(profiles.values());
            DtDeviceMatcher.MatchResult res = DtDeviceMatcher.match(target, allProfiles, lanCandidates);
            if (res.di == null) {
                DtLog.i("resolveDi: no match (" + res.reason + "); lanHits=" + lanCandidates.size()
                        + " cloudProfiles=" + allProfiles.size());
                return null;
            }

            String normMatched = DtDeviceMatcher.normUuid(res.di);
            String originalDi = normMatched != null ? normToOriginalDi.get(normMatched) : null;
            DtLog.i("resolveDi: MATCH " + cloudDeviceId + " -> " + originalDi
                    + " (" + res.reason + ", lanHits=" + lanCandidates.size() + ")");
            return originalDi;
        } catch (Throwable t) {
            DtLog.w("resolveDi", t);
            return null;
        }
    }

    private static DtDeviceMatcher.CloudProfile findProfile(
            Map<String, DtDeviceMatcher.CloudProfile> profiles, String cloudDeviceId) {
        DtDeviceMatcher.CloudProfile direct = profiles.get(cloudDeviceId);
        if (direct != null) return direct;
        String norm = DtDeviceMatcher.normUuid(cloudDeviceId);
        if (norm == null) return null;
        for (DtDeviceMatcher.CloudProfile p : profiles.values()) {
            if (norm.equals(DtDeviceMatcher.normUuid(p.cloudDeviceId))) return p;
        }
        return null;
    }

    /**
     * Scan SmartThings's {@code databases/} directory read-only and merge rows from
     * {@code DeviceDomain} (both datalayer & mediaoutput), {@code BackgroundDeviceDomain},
     * {@code DeviceItem}, and {@code NearbyDeviceItem} into {@link DtDeviceMatcher.CloudProfile}s.
     */
    private static Map<String, DtDeviceMatcher.CloudProfile> readCloudProfiles(
            Context ctx, Set<String> outHintIps) {
        Map<String, DtDeviceMatcher.CloudProfile> profiles = new LinkedHashMap<>();
        List<DtDeviceMatcher.NearbyRow> nearbyRows = new ArrayList<>();

        File dbDir = ctx.getDatabasePath("x").getParentFile();
        if (dbDir == null || !dbDir.isDirectory()) return profiles;
        File[] files = dbDir.listFiles();
        if (files == null) return profiles;

        for (File f : files) {
            if (f == null || !f.isFile() || isSidecar(f.getName())) continue;
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(f.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                if (hasTable(db, "DeviceDomain")) readDeviceDomain(db, "DeviceDomain", profiles);
                if (hasTable(db, "BackgroundDeviceDomain")) readDeviceDomain(db, "BackgroundDeviceDomain", profiles);
                if (hasTable(db, "DeviceItem")) readDeviceItem(db, profiles);
                if (hasTable(db, "NearbyDeviceItem")) readNearbyDeviceItem(db, nearbyRows);
            } catch (Throwable ignored) {
                // locked / non-sqlite / unreadable — skip
            } finally {
                if (db != null) { try { db.close(); } catch (Throwable ignored) {} }
            }
        }

        // Join NearbyDeviceItem rows AFTER all DeviceDomain/DeviceItem profiles are loaded
        // so MAC/upnpUUID joins see the full set of CloudProfiles.
        DtDeviceMatcher.joinNearbyRows(nearbyRows, profiles, outHintIps);
        return profiles;
    }

    private static boolean isSidecar(String n) {
        return n.endsWith("-wal") || n.endsWith("-shm") || n.endsWith("-journal") || n.endsWith(".lock");
    }

    private static boolean hasTable(SQLiteDatabase db, String table) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
                    new String[]{ table });
            return c.moveToFirst();
        } catch (Throwable t) {
            return false;
        } finally {
            if (c != null) c.close();
        }
    }

    private static void readDeviceDomain(SQLiteDatabase db, String table,
                                         Map<String, DtDeviceMatcher.CloudProfile> profiles) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM \"" + table + "\" LIMIT 500", null);
            CursorRow row = new CursorRow(c);
            while (c.moveToNext()) {
                DtDeviceMatcher.mergeDeviceDomainRow(row, profiles);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
    }

    private static void readDeviceItem(SQLiteDatabase db,
                                       Map<String, DtDeviceMatcher.CloudProfile> profiles) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM \"DeviceItem\" LIMIT 500", null);
            CursorRow row = new CursorRow(c);
            while (c.moveToNext()) {
                DtDeviceMatcher.mergeDeviceItemRow(row, profiles);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
    }

    private static void readNearbyDeviceItem(SQLiteDatabase db,
                                             List<DtDeviceMatcher.NearbyRow> out) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM \"NearbyDeviceItem\" LIMIT 500", null);
            CursorRow row = new CursorRow(c);
            while (c.moveToNext()) {
                DtDeviceMatcher.NearbyRow nr = DtDeviceMatcher.readNearbyRow(row);
                if (nr != null) out.add(nr);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
    }

    /** Caches column indices once per Cursor so per-row lookups are O(1) and never throw. */
    private static final class CursorRow implements DtDeviceMatcher.RowAccessor {
        private final Cursor c;
        private final Map<String, Integer> cols = new HashMap<>();

        CursorRow(Cursor c) {
            this.c = c;
            String[] names = c.getColumnNames();
            if (names != null) {
                for (int i = 0; i < names.length; i++) cols.put(names[i], i);
            }
        }

        @Override public String getString(String column) {
            Integer idx = cols.get(column);
            if (idx == null || idx < 0) return null;
            try {
                String v = c.getString(idx);
                if (v == null) return null;
                String t = v.trim();
                return t.isEmpty() ? null : t;
            } catch (Throwable t) {
                return null;
            }
        }
    }
}
