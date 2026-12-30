package app.morphe.extension.newx.updates;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pure-Java parser, SemVer comparator, and artifact matcher for X Enhanced update feeds
 * (Cloudflare R2 {@code update.json} schema v1 and GitHub Releases API fallback).
 */
public final class UpdateManifest {
    public enum MatchStatus {
        READY_IN_PLACE,
        CERT_MISMATCH,
        VERSION_DOWNGRADE,
        NO_DIRECT_APK
    }

    public static final class Artifact {
        public final String id;
        public final String flavor;
        public final String packageName;
        public final String abi;
        public final long versionCode;
        public final String certSha256;
        public final String apkUrl;
        public final String sha256;
        public final long sizeBytes;

        public Artifact(
                String id,
                String flavor,
                String packageName,
                String abi,
                long versionCode,
                String certSha256,
                String apkUrl,
                String sha256,
                long sizeBytes
        ) {
            this.id = safeTrim(id);
            this.flavor = safeTrim(flavor);
            this.packageName = safeTrim(packageName);
            String normalizedAbi = safeTrim(abi);
            this.abi = normalizedAbi.isEmpty() ? "universal" : normalizedAbi;
            this.versionCode = Math.max(0L, versionCode);
            this.certSha256 = normalizeSha256Hex(certSha256);
            this.apkUrl = sanitizeHttpsUrl(apkUrl);
            this.sha256 = normalizeSha256Hex(sha256);
            this.sizeBytes = Math.max(0L, sizeBytes);
        }
    }

    public static final class ArtifactMatch {
        public final MatchStatus status;
        @Nullable
        public final Artifact artifact;

        public ArtifactMatch(MatchStatus status, @Nullable Artifact artifact) {
            this.status = status;
            this.artifact = artifact;
        }
    }

    public final String patchVersion;
    public final String appVersion;
    public final String publishedAt;
    public final String changelog;
    public final String releaseUrl;
    public final List<Artifact> artifacts;

    public UpdateManifest(
            String patchVersion,
            String appVersion,
            String publishedAt,
            String changelog,
            String releaseUrl,
            List<Artifact> artifacts
    ) {
        this.patchVersion = stripVersionPrefix(patchVersion);
        this.appVersion = safeTrim(appVersion);
        this.publishedAt = safeTrim(publishedAt);
        this.changelog = changelog == null ? "" : changelog.trim();
        this.releaseUrl = sanitizeHttpsUrl(releaseUrl);
        this.artifacts = artifacts == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(artifacts));
    }

    public static UpdateManifest parse(String json) throws JSONException {
        if (json == null || json.trim().isEmpty()) {
            throw new JSONException("Empty update manifest");
        }
        JSONObject obj = new JSONObject(json);
        if (obj.has("schemaVersion") || obj.has("artifacts") || obj.has("patchVersion")) {
            return parseFeedManifest(obj);
        }
        if (obj.has("tag_name")) {
            return parseGitHubRelease(obj);
        }
        throw new JSONException("Unrecognized update manifest format");
    }

    private static UpdateManifest parseFeedManifest(JSONObject obj) throws JSONException {
        String patchVersion = stripVersionPrefix(obj.optString("patchVersion", ""));
        if (patchVersion.isEmpty()) {
            throw new JSONException("Missing patchVersion in update manifest");
        }
        String appVersion = safeTrim(obj.optString("appVersion", ""));
        String publishedAt = safeTrim(obj.optString("publishedAt", ""));
        String changelog = obj.optString("changelog", "");
        String releaseUrl = sanitizeHttpsUrl(obj.optString("releaseUrl", ""));

        List<Artifact> artifacts = new ArrayList<>();
        JSONArray array = obj.optJSONArray("artifacts");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String packageName = safeTrim(item.optString("packageName", ""));
                String apkUrl = sanitizeHttpsUrl(item.optString("apkUrl", ""));
                if (packageName.isEmpty() || apkUrl.isEmpty()) continue;

                artifacts.add(new Artifact(
                        item.optString("id", ""),
                        item.optString("flavor", ""),
                        packageName,
                        item.optString("abi", "universal"),
                        item.optLong("versionCode", 0L),
                        item.optString("certSha256", ""),
                        apkUrl,
                        item.optString("sha256", ""),
                        item.optLong("sizeBytes", 0L)
                ));
            }
        }
        return new UpdateManifest(
                patchVersion,
                appVersion,
                publishedAt,
                changelog,
                releaseUrl,
                artifacts
        );
    }

    private static UpdateManifest parseGitHubRelease(JSONObject obj) throws JSONException {
        String patchVersion = stripVersionPrefix(obj.optString("tag_name", ""));
        if (patchVersion.isEmpty()) {
            throw new JSONException("Missing tag_name in GitHub release response");
        }
        return new UpdateManifest(
                patchVersion,
                "",
                safeTrim(obj.optString("published_at", "")),
                obj.optString("body", ""),
                sanitizeHttpsUrl(obj.optString("html_url", "")),
                Collections.emptyList()
        );
    }

    public boolean isUpdateAvailable(
            @Nullable String installedPatchVersion,
            @Nullable String installedAppVersion
    ) {
        if (patchVersion.isEmpty()) return false;
        int patchCmp = compareVersions(patchVersion, installedPatchVersion);
        if (patchCmp > 0) return true;
        if (patchCmp < 0) return false;

        String safeInstalledApp = safeTrim(installedAppVersion);
        if (!appVersion.isEmpty() && !safeInstalledApp.isEmpty()) {
            return compareVersions(appVersion, safeInstalledApp) > 0;
        }
        return false;
    }

    public ArtifactMatch selectArtifact(
            @Nullable String packageName,
            @Nullable List<String> supportedAbis,
            @Nullable String installedCertSha256,
            long installedVersionCode
    ) {
        String targetPackage = safeTrim(packageName);
        if (targetPackage.isEmpty() || artifacts.isEmpty()) {
            return new ArtifactMatch(MatchStatus.NO_DIRECT_APK, null);
        }

        Artifact matched = null;
        if (supportedAbis != null) {
            for (String abi : supportedAbis) {
                String safeAbi = safeTrim(abi);
                if (safeAbi.isEmpty()) continue;
                matched = findArtifact(targetPackage, safeAbi);
                if (matched != null) break;
            }
        }
        if (matched == null) {
            matched = findArtifact(targetPackage, "universal");
        }
        if (matched == null) {
            return new ArtifactMatch(MatchStatus.NO_DIRECT_APK, null);
        }

        String installedCert = normalizeSha256Hex(installedCertSha256);
        if (!matched.certSha256.isEmpty()
                && !installedCert.isEmpty()
                && !matched.certSha256.equals(installedCert)) {
            return new ArtifactMatch(MatchStatus.CERT_MISMATCH, matched);
        }

        if (matched.versionCode > 0 && installedVersionCode > 0 && matched.versionCode < installedVersionCode) {
            return new ArtifactMatch(MatchStatus.VERSION_DOWNGRADE, matched);
        }

        return new ArtifactMatch(MatchStatus.READY_IN_PLACE, matched);
    }

    @Nullable
    private Artifact findArtifact(String packageName, String abi) {
        for (Artifact artifact : artifacts) {
            if (packageName.equals(artifact.packageName) && abi.equalsIgnoreCase(artifact.abi)) {
                return artifact;
            }
        }
        return null;
    }

    public String notificationKey() {
        return patchVersion + "|" + appVersion;
    }

    public static int compareVersions(@Nullable String left, @Nullable String right) {
        ParsedVersion a = ParsedVersion.parse(left);
        ParsedVersion b = ParsedVersion.parse(right);
        int maxLen = Math.max(a.numbers.size(), b.numbers.size());
        for (int i = 0; i < maxLen; i++) {
            long av = i < a.numbers.size() ? a.numbers.get(i) : 0L;
            long bv = i < b.numbers.size() ? b.numbers.get(i) : 0L;
            int cmp = Long.compare(av, bv);
            if (cmp != 0) return cmp;
        }
        return compareQualifiers(a.qualifier, b.qualifier);
    }

    private static int compareQualifiers(String left, String right) {
        if (left.equalsIgnoreCase(right)) return 0;
        int leftRank = qualifierRank(left);
        int rightRank = qualifierRank(right);
        if (leftRank != rightRank) return Integer.compare(leftRank, rightRank);

        String[] leftParts = left.split("[.-]");
        String[] rightParts = right.split("[.-]");
        int len = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < len; i++) {
            String lp = i < leftParts.length ? leftParts[i] : "";
            String rp = i < rightParts.length ? rightParts[i] : "";
            Long ln = parseDigitsOrNull(lp);
            Long rn = parseDigitsOrNull(rp);
            int cmp = (ln != null && rn != null)
                    ? Long.compare(ln, rn)
                    : lp.compareToIgnoreCase(rp);
            if (cmp != 0) return cmp;
        }
        return 0;
    }

    private static int qualifierRank(String qualifier) {
        if (qualifier.isEmpty()) return 0;
        String lower = qualifier.toLowerCase(Locale.ROOT);
        if (lower.startsWith("dev")
                || lower.startsWith("alpha")
                || lower.startsWith("beta")
                || lower.startsWith("rc")
                || lower.startsWith("pre")
                || lower.startsWith("snapshot")) {
            return -1;
        }
        return 1;
    }

    @Nullable
    private static Long parseDigitsOrNull(String value) {
        if (value.isEmpty()) return null;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static String stripVersionPrefix(@Nullable String version) {
        String trimmed = safeTrim(version);
        if (trimmed.length() >= 2 && (trimmed.charAt(0) == 'v' || trimmed.charAt(0) == 'V')
                && Character.isDigit(trimmed.charAt(1))) {
            return trimmed.substring(1);
        }
        return trimmed;
    }

    public static String sanitizeHttpsUrl(@Nullable String raw) {
        String trimmed = safeTrim(raw);
        if (trimmed.isEmpty()) return "";
        try {
            URI uri = URI.create(trimmed);
            if ("https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && !uri.getHost().isEmpty()) {
                return trimmed;
            }
        } catch (IllegalArgumentException ignored) {
        }
        return "";
    }

    public static String normalizeSha256Hex(@Nullable String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(64);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ':' || Character.isWhitespace(c)) continue;
            char lower = Character.toLowerCase(c);
            boolean hex = (lower >= '0' && lower <= '9') || (lower >= 'a' && lower <= 'f');
            if (!hex) return "";
            sb.append(lower);
        }
        return sb.length() == 64 ? sb.toString() : "";
    }

    private static String safeTrim(@Nullable String value) {
        return value == null ? "" : value.trim();
    }

    private static final class ParsedVersion {
        final List<Long> numbers;
        final String qualifier;

        private ParsedVersion(List<Long> numbers, String qualifier) {
            this.numbers = numbers;
            this.qualifier = qualifier;
        }

        static ParsedVersion parse(@Nullable String raw) {
            String clean = stripVersionPrefix(raw);
            int plusIdx = clean.indexOf('+');
            if (plusIdx >= 0) {
                clean = clean.substring(0, plusIdx);
            }
            int dashIdx = clean.indexOf('-');
            String core = dashIdx >= 0 ? clean.substring(0, dashIdx) : clean;
            String qualifier = dashIdx >= 0 ? clean.substring(dashIdx + 1).trim() : "";

            List<Long> numbers = new ArrayList<>();
            if (!core.isEmpty()) {
                for (String part : core.split("\\.")) {
                    Long parsed = parseDigitsOrNull(part.trim());
                    numbers.add(parsed != null ? parsed : 0L);
                }
            }
            return new ParsedVersion(numbers, qualifier);
        }
    }
}
