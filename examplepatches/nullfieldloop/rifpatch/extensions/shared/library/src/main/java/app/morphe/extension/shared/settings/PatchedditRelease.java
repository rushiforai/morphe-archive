/*
 * Copyright 2026 wchill.
 *
 * See the included NOTICE file for GPLv3 section 7 terms.
 */

package app.morphe.extension.shared.settings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.requests.Requester;

final class PatchedditRelease {
    private static final String RELEASES =
            "https://api.github.com/repos/nullfieldloop/rifpatch/releases?per_page=30";
    private static final Pattern VERSION = Pattern.compile(
            "^v?(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)"
                    + "(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?"
                    + "(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?$");

    private PatchedditRelease() {}

    static String latest(String installed) throws IOException {
        return latest(new URL(RELEASES), isPreRelease(installed));
    }

    /**
     * Returns the highest published release tag. Pre-releases are only considered
     * when the installed bundle is itself a pre-release.
     */
    static String latest(URL url, boolean includePreReleases) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "rifpatch");
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("GitHub release check returned HTTP " + status);
            }
            return select(Requester.parseJSONArray(connection), includePreReleases);
        } catch (JSONException failure) {
            throw new IOException("Invalid GitHub release response", failure);
        } finally {
            connection.disconnect();
        }
    }

    static String select(JSONArray releases, boolean includePreReleases) throws JSONException, IOException {
        String latest = null;
        for (int index = 0; index < releases.length(); index++) {
            JSONObject release = releases.getJSONObject(index);
            if (release.optBoolean("draft", false)) continue;
            String tag = release.getString("tag_name");
            boolean pre;
            try {
                pre = isPreRelease(tag);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            if (pre && !includePreReleases) continue;
            if (latest == null || compare(tag, latest) > 0) latest = tag;
        }
        if (latest == null) throw new IOException("No published GitHub release was found");
        return latest.startsWith("v") ? latest.substring(1) : latest;
    }

    static boolean isPreRelease(String version) {
        return parsed(version).group(4) != null;
    }

    static int compare(String first, String second) {
        Matcher left = parsed(first);
        Matcher right = parsed(second);
        for (int group = 1; group <= 3; group++) {
            int result = number(left.group(group)).compareTo(number(right.group(group)));
            if (result != 0) return result;
        }
        String leftPre = left.group(4);
        String rightPre = right.group(4);
        if (leftPre == null || rightPre == null) {
            return leftPre == rightPre ? 0 : leftPre == null ? 1 : -1;
        }
        String[] leftParts = leftPre.split("\\.");
        String[] rightParts = rightPre.split("\\.");
        for (int index = 0; index < Math.min(leftParts.length, rightParts.length); index++) {
            String a = leftParts[index];
            String b = rightParts[index];
            boolean aNumeric = a.matches("[0-9]+");
            boolean bNumeric = b.matches("[0-9]+");
            int result = aNumeric && bNumeric ? number(a).compareTo(number(b))
                    : aNumeric != bNumeric ? (aNumeric ? -1 : 1) : a.compareTo(b);
            if (result != 0) return result;
        }
        return Integer.compare(leftParts.length, rightParts.length);
    }

    private static Matcher parsed(String version) {
        Matcher result = VERSION.matcher(version);
        if (!result.matches()) throw new IllegalArgumentException("Invalid patch version: " + version);
        String pre = result.group(4);
        if (pre != null) {
            for (String part : pre.split("\\.")) {
                if (part.matches("0[0-9]+")) {
                    throw new IllegalArgumentException("Invalid numeric prerelease identifier: " + version);
                }
            }
        }
        return result;
    }

    private static BigInteger number(String value) {
        return new BigInteger(value);
    }
}
