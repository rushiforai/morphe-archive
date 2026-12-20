package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import java.util.*;
import org.json.*;

/** Value types returned by GboardDataBackupManager, with a JSON form for transports. */
public final class GboardDataBackupResults {
    public static final String ERROR_NEWER_GBOARD = "backup_from_newer_gboard";
    public enum Status { RESTORED, PARTIAL, FAILED, UNSUPPORTED }
    private GboardDataBackupResults() { }

    public static final class Provider {
        private final String id, category;
        public Provider(String id, String category) { this.id = id; this.category = category == null ? "" : category; }
        public String getId() { return id; } public String getCategory() { return category; }
    }

    public static final class Inspection {
        private final String gboardVersionName; private final long gboardVersionCode; private final List<Provider> providers;
        public Inspection(String vn, long vc, List<Provider> p) { gboardVersionName = vn == null ? "" : vn; gboardVersionCode = vc; providers = Collections.unmodifiableList(new ArrayList<>(p)); }
        public String getGboardVersionName() { return gboardVersionName; } public long getGboardVersionCode() { return gboardVersionCode; } public List<Provider> getProviders() { return providers; }

        public String toJson() throws JSONException {
            JSONArray array = new JSONArray();
            for (Provider p : providers) array.put(new JSONObject().put("id", p.getId()).put("category", p.getCategory()));
            return new JSONObject().put("versionName", gboardVersionName).put("versionCode", Long.toString(gboardVersionCode)).put("providers", array).toString();
        }

        public static Inspection fromJson(String json) throws JSONException {
            JSONObject root = new JSONObject(json); JSONArray array = root.getJSONArray("providers"); List<Provider> providers = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) { JSONObject item = array.getJSONObject(i); providers.add(new Provider(item.getString("id"), item.optString("category"))); }
            return new Inspection(root.optString("versionName"), Long.parseLong(root.optString("versionCode", "0")), providers);
        }
    }

    public static final class Export {
        private final GboardDataBackupArchive.Manifest manifest; private final List<String> failures;
        public Export(GboardDataBackupArchive.Manifest m, List<String> f) { manifest = m; failures = Collections.unmodifiableList(new ArrayList<>(f)); }
        public GboardDataBackupArchive.Manifest getManifest() { return manifest; } public List<String> getFailures() { return failures; }
        public int getEntryCount() { int n = manifest.hasSettings() ? 1 : 0; for (GboardDataBackupArchive.ProviderEntry p : manifest.getProviders()) n += p.getKeys().size(); return n; }
        public String toJson() throws JSONException { return new JSONObject().put("entries", getEntryCount()).put("failures", new JSONArray(failures)).toString(); }
    }

    public static final class Outcome {
        private final String id, category, error; private final Status status; private final List<String> restoredKeys, failedKeys;
        Outcome(String id, String cat, Status st, List<String> rk, List<String> fk, String err) {
            this.id = id; category = cat == null ? "" : cat; status = st;
            restoredKeys = Collections.unmodifiableList(new ArrayList<>(rk)); failedKeys = Collections.unmodifiableList(new ArrayList<>(fk)); error = err;
        }
        static Outcome of(String id, String cat, List<String> restored, List<String> failed, String error) {
            return new Outcome(id, cat, failed.isEmpty() && !restored.isEmpty() ? Status.RESTORED : (restored.isEmpty() ? Status.FAILED : Status.PARTIAL), restored, failed, error);
        }
        static Outcome unsupported(String id, String cat, List<String> keys) { return new Outcome(id, cat, Status.UNSUPPORTED, Collections.emptyList(), keys, null); }
        public String getId() { return id; } public String getCategory() { return category; } public Status getStatus() { return status; }
        public List<String> getRestoredKeys() { return restoredKeys; } public List<String> getFailedKeys() { return failedKeys; } public String getError() { return error; }
    }

    public static final class Restore {
        private final String backupVersionName; private final List<Outcome> outcomes;
        public Restore(String bvn, List<Outcome> o) { backupVersionName = bvn == null ? "" : bvn; outcomes = Collections.unmodifiableList(new ArrayList<>(o)); }
        public String getBackupVersionName() { return backupVersionName; } public List<Outcome> getOutcomes() { return outcomes; }
        public boolean isCompleteSuccess() { for (Outcome o : outcomes) if (o.getStatus() != Status.RESTORED) return false; return !outcomes.isEmpty(); }

        public String toJson() throws JSONException {
            JSONArray array = new JSONArray();
            for (Outcome o : outcomes) {
                array.put(new JSONObject().put("id", o.getId()).put("category", o.getCategory()).put("status", o.getStatus().name())
                        .put("restored", new JSONArray(o.getRestoredKeys())).put("failed", new JSONArray(o.getFailedKeys())).put("error", o.getError() == null ? JSONObject.NULL : o.getError()));
            }
            return new JSONObject().put("backupVersionName", backupVersionName).put("outcomes", array).toString();
        }

        public static Restore fromJson(String json) throws JSONException {
            JSONObject root = new JSONObject(json); JSONArray array = root.getJSONArray("outcomes"); List<Outcome> outcomes = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                outcomes.add(new Outcome(item.getString("id"), item.optString("category"), Status.valueOf(item.getString("status")),
                        strings(item.optJSONArray("restored")), strings(item.optJSONArray("failed")), item.isNull("error") ? null : item.optString("error")));
            }
            return new Restore(root.optString("backupVersionName"), outcomes);
        }

        private static List<String> strings(JSONArray array) throws JSONException {
            List<String> values = new ArrayList<>(); for (int i = 0; array != null && i < array.length(); i++) values.add(array.getString(i)); return values;
        }
    }
}
