package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Imports an archived HTML thread into ChMate's own DAT cache. */
final class ArchivedThreadImporter {
    private static final String LOG_TAG = "HaiagaruArchive";
    private static final Charset MS932 = Charset.forName("MS932");
    private static final int MAX_RESPONSE_BYTES = 16 * 1024 * 1024;
    private static final Pattern THREAD_URL = Pattern.compile(
            "^https?://([a-z0-9_-]+)\\.([a-z0-9.-]+)/test/read\\.(?:cgi|php)/"
                    + "([a-zA-Z0-9_-]+)/(\\d{9,10})(?:/.*)?$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern IMPORT_POST_ID = Pattern.compile("[1-9][0-9]*");
    private static final Pattern TALK_THREAD_URL = Pattern.compile(
            "^https?://(?:(?:www\\.)?talk\\.jp|(?:classic\\.)?talk-platform\\.com)/"
                    + "(?:(?:boards|test/read\\.cgi)/)?"
                    + "([a-zA-Z0-9_-]+)/(?:dat/)?(\\d{9,10})(?:\\.dat)?(?:/.*)?$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern TITLE = Pattern.compile(
            "<h1[^>]*id=[\"']threadtitle[\"'][^>]*>(.*?)</h1>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern POST = Pattern.compile(
            "<div[^>]*id=[\"'](\\d+)[\"'][^>]*class=[\"'][^\"']*\\bpost\\b[^\"']*[\"'][^>]*>"
                    + ".*?<span[^>]*class=[\"']postusername[\"'][^>]*><b>"
                    + "(.*?)</b>.*?<span[^>]*class=[\"']date[\"'][^>]*>(.*?)</span>"
                    + "(?:<span[^>]*class=[\"']uid[\"'][^>]*>(.*?)</span>)?.*?"
                    + "</details>\\s*<section[^>]*class=[\"']post-content[\"'][^>]*>"
                    + "(.*?)</section>\\s*</div>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern LEGACY_POST_CONTENT = Pattern.compile(
            "<section\\b[^>]*\\bclass=[\"']post-content[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern TAG = Pattern.compile("<[^>]+>", Pattern.DOTALL);
    private static final Pattern BREAK = Pattern.compile("(?i)<br\\b[^>]*>");
    private static final Pattern BLOCK_BREAK = Pattern.compile(
            "(?i)</?(?:p|div|li|blockquote|pre|section|article|h[1-6])\\b[^>]*>"
    );
    /* A private-use marker survives Html.fromHtml whitespace normalization. */
    private static final String LINE_BREAK_MARKER = "\uE000";
    private static final Pattern IMAGE = Pattern.compile(
            "(?i)<img[^>]+src=[\"'](?:https?:)?//([^\"']+)[\"'][^>]*>"
    );
    private static final Pattern SCRIPT = Pattern.compile(
            "(?is)<(?:script|style)[^>]*>.*?</(?:script|style)>"
    );
    private static final Set<String> IN_FLIGHT =
            Collections.synchronizedSet(new HashSet<>());
    private static final long TABLET_FAILURE_SUPPRESSION_MILLIS = 60_000L;
    private static final Map<String, Long> RECENT_FAILURES =
            Collections.synchronizedMap(new HashMap<>());
    private static final SecureRandom RANDOM = new SecureRandom();

    private ArchivedThreadImporter() {
    }

    static boolean importIfNeeded(Activity activity, String originalUrl, String browserFallback) {
        ThreadInfo info = ThreadInfo.parse(originalUrl);
        if (info == null || !supportsImport(info, originalUrl)) return false;

        File directory = activity.getExternalFilesDir("2chMate/dat");
        if (directory == null) return false;
        final String cacheBoard;
        try { cacheBoard = info.cacheBoardId(); }
        catch (IOException error) {
            Log.w(LOG_TAG, "Unable to resolve native archive board identity", error);
            return false;
        }
        File datFile = new File(directory, cacheBoard + "_" + info.thread + ".dat");
        if (datFile.isFile() && datFile.length() > 0) {
            EdgeArchiveLocalSearch.remember(activity, datFile, originalUrl, "");
            Log.i(LOG_TAG, "Using existing cached DAT " + datFile.getName()
                    + " (" + datFile.length() + " bytes)");
            // Let ChMate continue normally when the imported DAT is already
            // available. Returning false avoids restarting the Activity and
            // prevents a second retrieval attempt. This is also required for
            // Talk in tablet mode: the retry marker is not retained when
            // ResListActivity forwards the request into TabletHomeActivity,
            // so ignoring an existing Talk DAT would create a reopen loop.
            return false;
        }

        String importKey = info.host + "/" + info.board + ":" + info.thread;
        if (isTabletActivity(activity) && consumeRecentFailure(importKey)) {
            // ResListActivity's retry extra is not copied into TabletHomeActivity's
            // in-process navigation bundle. Without this one-shot guard, a failed
            // import re-enters the same asynchronous request and displays its
            // failure toast forever. Consume the guard here so a later user retry
            // can still start a fresh import normally.
            Log.i(LOG_TAG, "Skipping repeated tablet import after failure: " + importKey);
            return false;
        }
        if (!IN_FLIGHT.add(importKey)) return true;

        new Thread(() -> {
            try {
                if (info.talk) {
                    byte[] dat = fetchTalkDat(info);
                    if (dat == null) {
                        Log.i(LOG_TAG, "Talk thread is live; continuing with ChMate network handling: "
                                + importKey);
                        reopen(activity, originalUrl, null);
                        return;
                    }
                    publishDat(directory, datFile, info, dat);
                    EdgeArchiveLocalSearch.remember(activity, datFile, originalUrl, "");
                    Log.i(LOG_TAG, "Imported " + dat.length + " Talk DAT bytes for " + importKey);
                    reopen(activity, originalUrl, null);
                    return;
                }
                byte[] liveDat = fetchLiveDatIfAvailable(info);
                if (liveDat != null) {
                    Log.i(LOG_TAG, "Live DAT is available; continuing with ChMate network handling: "
                            + importKey);
                    reopen(activity, browserFallback, null);
                    return;
                }
                byte[] dat = fetchArchivedDat(activity, info);
                publishDat(directory, datFile, info, dat);
                EdgeArchiveLocalSearch.remember(activity, datFile, originalUrl, "");
                Log.i(LOG_TAG, "Imported " + dat.length + " DAT bytes for " + importKey);
                reopen(activity, originalUrl, "過去ログを取得しました");
            } catch (Throwable error) {
                Log.e(LOG_TAG, "Unable to import archived thread " + importKey, error);
                RECENT_FAILURES.put(importKey, System.currentTimeMillis());
                reopen(activity, browserFallback, "過去ログを自動取得できませんでした");
            } finally {
                IN_FLIGHT.remove(importKey);
            }
        }, "Haiagaru-archive-import").start();
        return true;
    }

    /**
     * The configured archive routes below are 5ch/2ch.sc routes. In particular,
     * Eddi archive results point back to bbs.eddibb.cc and must continue through
     * ChMate's external-board handling instead of probing a fabricated
     * "bbs.5ch.io" host and then every unrelated mirror.
     */
    static boolean supportsImportUrl(String url) {
        ThreadInfo info = ThreadInfo.parse(url);
        return info != null && supportsImport(info, url);
    }

    private static boolean supportsImport(ThreadInfo info, String url) {
        return info.talk || info.vip || ArchiveThreadLinks.is5chThread(url);
    }

    private static boolean isTabletActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.endsWith(".TabletHomeActivity")
                || name.endsWith(".Hilt_TabletHomeActivity");
    }

    private static boolean consumeRecentFailure(String importKey) {
        Long failedAt;
        synchronized (RECENT_FAILURES) {
            failedAt = RECENT_FAILURES.remove(importKey);
        }
        return failedAt != null
                && System.currentTimeMillis() - failedAt <= TABLET_FAILURE_SUPPRESSION_MILLIS;
    }

    static boolean isTalkThreadUrl(String url) {
        ThreadInfo info = ThreadInfo.parse(url);
        return info != null && info.talk;
    }

    /** Called by ChMate's background downloader while its native DAT lock is held. */
    static boolean loadInitial5chDat(Context context, String url, File destination) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
                || !ArchiveThreadLinks.is5chThread(url) || destination == null
                || destination.getParentFile() == null
                || (destination.isFile() && destination.length() > 0)) return false;
        ThreadInfo info = ThreadInfo.parse(url);
        if (info == null || info.talk || info.vip) return false;
        try {
            byte[] dat = fetchLiveDatIfAvailable(info);
            if (dat == null) dat = fetchArchivedDat(context, info);
            // Consume the successful first download. Returning true makes the
            // native loader parse this DAT without another request or Activity.
            publishDat(destination.getParentFile(), destination, info, dat, false);
            return true;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Initial DAT import unavailable; keeping native download", error);
            return false;
        }
    }

    /** Called by ChMate's background downloader while its native DAT lock is held. */
    static boolean loadLiveTalkDat(String url, File destination) throws IOException {
        if (!isTalkThreadUrl(url)) return false;
        ThreadInfo info = ThreadInfo.parse(url);
        if (info == null || destination == null || destination.getParentFile() == null) {
            throw new IOException("Unable to resolve Talk DAT destination");
        }
        try {
            byte[] dat = fetchTalkDat(info);
            updateLiveTalkDat(destination, info, dat);
            return true;
        } catch (IOException error) {
            throw error;
        } catch (Exception error) {
            throw new IOException("Unable to load Talk thread", error);
        }
    }

    /**
     * Updates a live Talk DAT without invalidating ChMate's IDX. The IDX stores
     * per-response state such as the user's own-post mark; deleting it after a
     * refresh makes that mark disappear even though postDataList.json still
     * lists the thread. Existing lines therefore remain byte-for-byte stable and
     * only response lines that are not present locally are appended.
     *
     * ChMate also appends a successful post before the Talk read API catches up.
     * Keeping an equal-or-longer local DAT prevents that fresh response from
     * being replaced with the preceding server revision.
     */
    private static void updateLiveTalkDat(
            File destination,
            ThreadInfo info,
            byte[] downloaded
    ) throws IOException {
        if (destination == null || !destination.isFile() || destination.length() <= 0
                || destination.length() > MAX_RESPONSE_BYTES) {
            publishDat(destination.getParentFile(), destination, info, downloaded);
            Log.i(LOG_TAG, "Loaded initial live Talk DAT: " + info.board + ":" + info.thread
                    + " (" + downloaded.length + " bytes)");
            return;
        }
        try {
            byte[] existing = readFile(destination);
            validateDat(existing);
            int existingLines = datLineCount(existing);
            int downloadedLines = datLineCount(downloaded);
            if (existingLines >= downloadedLines) {
                Log.i(LOG_TAG, "Keeping local Talk DAT/IDX while the API catches up: "
                        + info.board + ":" + info.thread + " (local=" + existingLines
                        + ", api=" + downloadedLines + ")");
                return;
            }

            byte[] merged = appendMissingDatLines(existing, downloaded, existingLines);
            publishDat(destination.getParentFile(), destination, info, merged, false);
            Log.i(LOG_TAG, "Appended " + (downloadedLines - existingLines)
                    + " live Talk responses while preserving IDX: "
                    + info.board + ":" + info.thread);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to merge the local Talk DAT; rebuilding it", error);
            publishDat(destination.getParentFile(), destination, info, downloaded);
            Log.i(LOG_TAG, "Rebuilt live Talk DAT: " + info.board + ":" + info.thread
                    + " (" + downloaded.length + " bytes)");
        }
    }

    private static byte[] appendMissingDatLines(
            byte[] existing,
            byte[] downloaded,
            int existingLines
    ) throws IOException {
        int line = 0;
        int offset = 0;
        while (offset < downloaded.length && line < existingLines) {
            if (downloaded[offset++] == '\n') line++;
        }
        if (line != existingLines || offset >= downloaded.length) {
            throw new IOException("Unable to locate new Talk DAT lines");
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream(
                Math.min(MAX_RESPONSE_BYTES, existing.length + downloaded.length - offset + 1));
        output.write(existing);
        if (existing.length > 0 && existing[existing.length - 1] != '\n') output.write('\n');
        output.write(downloaded, offset, downloaded.length - offset);
        byte[] merged = output.toByteArray();
        if (merged.length > MAX_RESPONSE_BYTES) throw new IOException("DAT was too large");
        return validateDat(merged);
    }

    private static byte[] readFile(File file) throws IOException {
        try (BufferedInputStream input = new BufferedInputStream(
                new java.io.FileInputStream(file));
             ByteArrayOutputStream output = new ByteArrayOutputStream(
                     (int) Math.min(file.length(), 64 * 1024L))) {
            byte[] buffer = new byte[16 * 1024];
            int total = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_RESPONSE_BYTES) throw new IOException("DAT was too large");
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        }
    }

    private static int datLineCount(byte[] dat) {
        int lines = 0;
        for (byte value : dat) if (value == '\n') lines++;
        return lines + (dat.length > 0 && dat[dat.length - 1] != '\n' ? 1 : 0);
    }

    private static void publishDat(
            File directory,
            File datFile,
            ThreadInfo info,
            byte[] dat
    ) throws IOException {
        publishDat(directory, datFile, info, dat, true);
    }

    private static void publishDat(
            File directory,
            File datFile,
            ThreadInfo info,
            byte[] dat,
            boolean invalidateIndex
    ) throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Unable to create ChMate DAT directory");
        }
        File temporary = new File(directory, datFile.getName() + ".haiagaru.tmp");
        try (FileOutputStream output = new FileOutputStream(temporary, false)) {
            output.write(dat);
            output.getFD().sync();
        }
        if (datFile.exists() && !datFile.delete()) {
            throw new IOException("Unable to replace existing ChMate DAT");
        }
        if (!temporary.renameTo(datFile)) {
            throw new IOException("Unable to publish imported ChMate DAT");
        }
        if (invalidateIndex) {
            File index = new File(directory, info.cacheBoardId() + "_" + info.thread + ".idx");
            if (index.exists() && !index.delete()) {
                Log.w(LOG_TAG, "Unable to remove stale index " + index.getName());
            }
        }
    }

    private static void reopen(Activity activity, String url, String message) {
        activity.runOnUiThread(() -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
            }

            // TabletHomeActivity owns all panes in one task.  Starting a new
            // ResListActivity here makes its tablet forwarding path recreate
            // TabletHomeActivity, which reloads every open tab and loses search
            // state, scroll positions, and unread markers.  Feed the completed
            // DAT back through the existing tablet navigation method instead.
            if (isTabletActivity(activity)) {
                Bundle retry = new Bundle();
                retry.putString("_data", url);
                retry.putBoolean("haiagaru.archive.retry", true);
                if (openTabletThreadInPlace(activity, retry)) return;
                Log.w(LOG_TAG, "Unable to reopen imported thread in the existing tablet panes");
            }

            Intent retry = new Intent(activity.getIntent());
            // TabletHomeActivity normally keeps thread navigation in-process.
            // Re-enter through ResListActivity after the asynchronous import so
            // ChMate can rebuild the standard thread bundle and then forward it
            // back into the tablet panes with the retry marker intact.
            retry.setClassName(
                    activity.getPackageName(),
                    "jp.syoboi.a2chMate.activity.ResListActivity"
            );
            retry.setData(Uri.parse(url));
            retry.putExtra("haiagaru.archive.retry", true);
            activity.startActivity(retry);
            activity.finish();
        });
    }

    /**
     * Invokes TabletHomeActivity's existing in-process thread router.  The
     * method is obfuscated differently in supported generations (191: Sq_,
     * 226: d, 243: c), so the signature is validated before invocation.
     */
    private static boolean openTabletThreadInPlace(Activity activity, Bundle bundle) {
        String[] candidates = {"Sq_", "d", "c"};
        Class<?> type = activity.getClass();
        while (type != null) {
            for (Method method : type.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(method.getModifiers())
                        || method.getReturnType() != void.class
                        || method.getParameterTypes().length != 3
                        || method.getParameterTypes()[1] != int.class
                        || method.getParameterTypes()[2] != Bundle.class) {
                    continue;
                }
                boolean nameMatches = false;
                for (String candidate : candidates) {
                    if (candidate.equals(method.getName())) {
                        nameMatches = true;
                        break;
                    }
                }
                if (!nameMatches) continue;
                try {
                    method.setAccessible(true);
                    method.invoke(activity, null, 0, bundle);
                    Log.i(LOG_TAG, "Reopened imported thread in existing tablet panes via "
                            + method.getName());
                    return true;
                } catch (Throwable error) {
                    Log.w(LOG_TAG, "Tablet in-place thread navigation failed via "
                            + method.getName(), error);
                }
            }
            type = type.getSuperclass();
        }
        return false;
    }

    /**
     * Current 5ch.io threads must follow ChMate's normal network path. The
     * archive importer is only needed after the live DAT endpoint has failed.
     */
    private static byte[] fetchLiveDatIfAvailable(ThreadInfo info) {
        try {
            String url = "https://" + (info.vip ? info.host : info.server + ".5ch.io") + "/"
                    + encode(info.board) + "/dat/" + encode(info.thread) + ".dat";
            byte[] response = requestBytes(url);
            return validateDat(response);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] fetchTalkDat(ThreadInfo info) throws Exception {
        String url = "https://talk.jp/api/boards/" + encode(info.board)
                + "/threads/" + encode(info.thread);
        String body = new String(requestBytes(url), StandardCharsets.UTF_8);
        return convertTalkJson(info, body);
    }

    private static byte[] fetchArchivedDat(Context activity, ThreadInfo info) throws Exception {
        // Never send an external board's identity to the default 5ch/mirror routes.
        if (info.vip) return validateDat(requestBytes(new ArchiveRoute(RouteFormat.DAT,
                ArchiveRouteVariables.VIP_TEMPLATE).resolve(info)));
        List<ArchiveRoute> routes = parseRoutes(Haiagaru.archiveRouteTemplates(activity));
        Throwable firstFailure = null;
        Throwable lastFailure = null;
        for (int index = 0; index < routes.size(); index++) {
            ArchiveRoute route = routes.get(index);
            String url = route.template;
            try {
                url = route.resolve(info);
                byte[] response = requestBytes(url);
                byte[] dat = convertRouteResponse(route.format, info, response);
                Log.i(LOG_TAG, "Archive route " + (index + 1) + " succeeded: " + url);
                return dat;
            } catch (Throwable error) {
                if (firstFailure == null) firstFailure = error;
                lastFailure = error;
                Log.w(LOG_TAG, "Archive route " + (index + 1) + " failed: " + url, error);
            }
        }

        if (lastFailure == null) {
            throw new IOException("No valid archive routes were configured");
        }
        if (firstFailure != null && firstFailure != lastFailure) {
            lastFailure.addSuppressed(firstFailure);
        }
        if (lastFailure instanceof Exception) throw (Exception) lastFailure;
        throw new IOException("All archive routes failed", lastFailure);
    }

    private static List<ArchiveRoute> parseRoutes(String configured) {
        List<ArchiveRoute> routes = parseRouteLines(configured);
        if (!routes.isEmpty()) return routes;
        Log.w(LOG_TAG, "Configured archive routes were invalid; using defaults");
        return parseRouteLines(Haiagaru.archiveRouteTemplates(null));
    }

    private static List<ArchiveRoute> parseRouteLines(String configured) {
        List<ArchiveRoute> routes = new ArrayList<>();
        if (configured == null) return routes;
        for (String rawLine : configured.replace('\r', '\n').split("\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.length() > 2_048 || routes.size() >= 32) {
                Log.w(LOG_TAG, "Skipping oversized or excess archive route");
                continue;
            }

            RouteFormat format = RouteFormat.AUTO;
            String template = line;
            int separator = line.indexOf('|');
            if (separator > 0) {
                RouteFormat parsed = RouteFormat.parse(line.substring(0, separator));
                if (parsed != null) {
                    format = parsed;
                    template = line.substring(separator + 1).trim();
                }
            }
            if (!template.startsWith("https://")
                    || !ArchiveRouteVariables.containsVariable(template, "bbs")
                    || !ArchiveRouteVariables.containsVariable(template, "key")) {
                Log.w(LOG_TAG, "Skipping invalid archive route template: " + line);
                continue;
            }
            routes.add(new ArchiveRoute(format, template));
        }
        return routes;
    }

    private static byte[] convertRouteResponse(
            RouteFormat format,
            ThreadInfo info,
            byte[] response
    ) throws Exception {
        switch (format) {
            case DAT:
                return validateDat(response);
            case KAKO:
                return convertKakoHtml(info, ArchiveHtmlEncoding.decode(response));
            case ITEST:
                return convertItestJson(new String(response, StandardCharsets.UTF_8));
            case AUTO:
            default:
                String utf8 = new String(response, StandardCharsets.UTF_8).trim();
                if (utf8.startsWith("{") && utf8.contains("\"comments\"")) {
                    return convertItestJson(utf8);
                }
                String html = ArchiveHtmlEncoding.decode(response);
                if (html.toLowerCase(Locale.ROOT).contains("threadtitle")
                        && html.toLowerCase(Locale.ROOT).contains("post-content")) {
                    return convertKakoHtml(info, html);
                }
                return validateDat(response);
        }
    }

    private static byte[] validateDat(byte[] response) throws IOException {
        if (response == null || response.length < 16) {
            throw new IOException("Archive route returned an empty DAT");
        }
        String sample = new String(
                response,
                0,
                Math.min(response.length, 8 * 1024),
                MS932
        );
        String normalized = sample.trim().toLowerCase(Locale.ROOT);
        if (!sample.contains("<>")
                || normalized.startsWith("<!doctype")
                || normalized.startsWith("<html")) {
            throw new IOException("Archive route did not return DAT content");
        }
        return response;
    }

    private static byte[] convertKakoHtml(ThreadInfo info, String html) throws IOException {
        Matcher titleMatcher = TITLE.matcher(html);
        if (!titleMatcher.find()) throw new IOException("Archive title was not found");
        String title = plainText(titleMatcher.group(1));

        StringBuilder dat = new StringBuilder(Math.max(16 * 1024, html.length() / 2));
        Matcher posts = POST.matcher(html);
        int count = 0;
        // Do not retry the old details/section matcher across every response
        // of a modern div-based page, where it cannot produce a match.
        boolean legacyContent = LEGACY_POST_CONTENT.matcher(html).find();
        while (legacyContent && posts.find()) {
            String name = plainText(posts.group(2));
            String date = plainText(posts.group(3));
            String uid = plainText(posts.group(4));
            String message = datMessage(posts.group(5));
            dat.append(sanitizeField(name)).append("<>")
                    .append("<>")
                    .append(sanitizeField(date));
            if (!uid.isEmpty()) dat.append(' ').append(sanitizeField(uid));
            dat.append("<>").append(message).append("<>");
            if (count == 0) dat.append(sanitizeField(title));
            dat.append('\n');
            count++;
        }
        if (count == 0) {
            // Current 5ch uses div.post-header/div.post-content, unlike the older
            // details/section archive layout above. Parse structural children so
            // nested links/images do not truncate a response or include site chrome.
            org.jsoup.nodes.Document document = org.jsoup.Jsoup.parse(html);
            for (org.jsoup.nodes.Element post : document.select("div.post[id]")) {
                if (!IMPORT_POST_ID.matcher(post.id()).matches()) continue;
                org.jsoup.nodes.Element name = post.selectFirst(".postusername"),
                        date = post.selectFirst(".date"), body = post.selectFirst(".post-content"),
                        uid = post.selectFirst(".uid");
                if (name == null || date == null || body == null) continue;
                dat.append(sanitizeField(plainText(name.html()))).append("<><>")
                        .append(sanitizeField(plainText(date.html())));
                if (uid != null) {
                    String id = sanitizeField(plainText(uid.html()));
                    if (!id.isEmpty()) dat.append(' ').append(id);
                }
                dat.append("<>").append(datMessage(compactHtml(body))).append("<>");
                if (count == 0) dat.append(sanitizeField(title));
                dat.append('\n'); count++;
            }
        }
        if (count == 0) throw new IOException("Archive posts were not found");
        Log.i(LOG_TAG, "Converted " + count + " posts from kako for "
                + info.board + ":" + info.thread);
        return TalkDatEncoding.encode(dat.toString());
    }

    private static byte[] convertItestJson(String body) throws Exception {
        if (body == null || body.trim().isEmpty()) {
            throw new IOException("itest returned an empty response");
        }
        JSONObject root = new JSONObject(body);
        JSONArray thread = root.getJSONArray("thread");
        JSONArray comments = root.getJSONArray("comments");
        String title = thread.optString(5, "");
        StringBuilder dat = new StringBuilder(comments.length() * 128);
        for (int index = 0; index < comments.length(); index++) {
            JSONArray comment = comments.getJSONArray(index);
            dat.append(sanitizeField(comment.optString(1, ""))).append("<>")
                    .append(sanitizeField(comment.optString(2, ""))).append("<>")
                    .append(sanitizeField(archiveDate(comment.optString(3, ""))));
            String uid = comment.optString(4, "");
            if (!uid.isEmpty()) dat.append(uid.contains("ID:") ? " " : " ID:").append(uid);
            String be = comment.optString(5, "");
            if (!be.isEmpty()) dat.append(" BE:").append(be);
            dat.append("<>").append(datMessage(comment.optString(6, ""))).append("<>");
            if (index == 0) dat.append(sanitizeField(title));
            dat.append('\n');
        }
        if (comments.length() == 0) throw new IOException("itest returned no posts");
        return TalkDatEncoding.encode(dat.toString());
    }

    private static String archiveDate(String value){
        if(value==null||!value.matches("[0-9]{10}|[0-9]{13}"))return value;
        try{
            long time=Long.parseLong(value);if(value.length()==10)time*=1000L;
            SimpleDateFormat format=new SimpleDateFormat("yyyy/MM/dd(E) HH:mm:ss.SSS",Locale.JAPAN);
            format.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Tokyo"));
            return format.format(new Date(time));
        }catch(RuntimeException invalid){return value;}
    }

    private static byte[] convertTalkJson(ThreadInfo info, String body) throws Exception {
        if (body == null || body.trim().isEmpty()) {
            throw new IOException("Talk returned an empty response");
        }
        JSONObject root = new JSONObject(body);
        JSONObject data = root.optJSONObject("data");
        if (data == null) throw new IOException("Talk response did not contain thread data");
        JSONArray comments = data.optJSONArray("comments");
        if (comments == null || comments.length() == 0) {
            throw new IOException("Talk returned no posts");
        }

        String title = data.optString("title", "");
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy/MM/dd(E) HH:mm:ss.SSS",
                Locale.JAPAN
        );
        StringBuilder dat = new StringBuilder(comments.length() * 160);
        for (int index = 0; index < comments.length(); index++) {
            JSONObject comment = comments.getJSONObject(index);
            JSONObject writer = comment.optJSONObject("writer");
            String name = writer == null ? "" : writer.optString("name", "");
            if (name.isEmpty()) name = "名無しさん";
            String trip = writer == null ? "" : writer.optString("trip", "");
            if (!trip.isEmpty() && !"null".equalsIgnoreCase(trip)) {
                name += " ◆" + trip;
            }
            String slip = writer == null ? "" : writer.optString("slip", "");
            if (!slip.isEmpty() && !"null".equalsIgnoreCase(slip)) {
                name += " (" + slip + ")";
            }

            long timestamp = comment.optLong("timestamp", 0L);
            String date = timestamp > 0L
                    ? dateFormat.format(new Date(timestamp * 1_000L))
                    : "";
            String id = writer == null ? "" : writer.optString("id", "");
            if (!id.isEmpty() && !"null".equalsIgnoreCase(id)) {
                date += " ID:" + id;
            }

            dat.append(sanitizeField(name)).append("<>")
                    .append("<>")
                    .append(sanitizeField(date)).append("<>")
                    .append(datMessage(comment.optString("body", ""), true)).append("<>");
            if (index == 0) dat.append(sanitizeField(title));
            dat.append('\n');
        }
        Log.i(LOG_TAG, "Converted " + comments.length() + " Talk posts for "
                + info.board + ":" + info.thread);
        return TalkDatEncoding.encode(dat.toString());
    }

    private static String request(String url, Charset charset) throws IOException {
        return new String(requestBytes(url), charset);
    }

    private static byte[] requestBytes(String url) throws IOException {
        return ArchiveHttpRead.read(url, MAX_RESPONSE_BYTES);
    }

    private static String compactHtml(org.jsoup.nodes.Element body) {
        org.jsoup.nodes.Element copy = body.clone();
        org.jsoup.nodes.Document document = new org.jsoup.nodes.Document("");
        document.outputSettings().prettyPrint(false);
        document.appendChild(copy);
        return copy.html();
    }

    private static String datMessage(String html) {
        return datMessage(html, false);
    }

    private static String datMessage(String html, boolean keepSourceLineBreaks) {
        String value = SCRIPT.matcher(html).replaceAll("");
        // Talk JSON stores intentional line breaks in body; archive HTML may contain source wrapping.
        if (!keepSourceLineBreaks) {
            value = value.replace("\r\n", " ").replace('\r', ' ').replace('\n', ' ');
        }
        value = IMAGE.matcher(value).replaceAll("sssp://$1");
        if (!keepSourceLineBreaks) value = value.replaceAll("(?i)(<br\\b[^>]*>)[ \\t]+", "$1");
        value = BREAK.matcher(value).replaceAll(LINE_BREAK_MARKER);
        value = plainText(value);
        return value.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\n", "<br>")
                .trim();
    }

    @SuppressWarnings("deprecation")
    private static String plainText(String html) {
        if (html == null || html.isEmpty()) return "";
        String protectedHtml = html.replace("\r\n", "\n").replace('\r', '\n')
                .replace("\n", LINE_BREAK_MARKER);
        protectedHtml = BLOCK_BREAK.matcher(protectedHtml).replaceAll(LINE_BREAK_MARKER);
        protectedHtml = TAG.matcher(protectedHtml).replaceAll("");
        String value = Html.fromHtml(protectedHtml).toString()
                .replace(LINE_BREAK_MARKER, "\n");
        // HTML parsers may add a terminal line break for block elements. Keep
        // intentional interior breaks while removing only surrounding padding.
        return trimText(value);
    }

    private static String trimText(String value) {
        if (value == null || value.isEmpty()) return "";
        int start = 0;
        int end = value.length();
        while (start < end && Character.isWhitespace(value.charAt(start))) start++;
        while (end > start && Character.isWhitespace(value.charAt(end - 1))) end--;
        return value.substring(start, end);
    }

    private static String sanitizeField(String value) {
        return value == null ? "" : value.replace("<>", "＜＞")
                .replace('\r', ' ')
                .replace('\n', ' ')
                .trim();
    }

    private static String encode(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8");
    }

    private static String randomToken() {
        final char[] alphabet =
                "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz0123456789".toCharArray();
        StringBuilder token = new StringBuilder(10);
        for (int index = 0; index < 10; index++) {
            token.append(alphabet[RANDOM.nextInt(alphabet.length)]);
        }
        return token.toString();
    }

    private enum RouteFormat {
        AUTO,
        DAT,
        KAKO,
        ITEST;

        static RouteFormat parse(String value) {
            if (value == null) return null;
            try {
                return valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
    }

    private static final class ArchiveRoute {
        final RouteFormat format;
        final String template;

        ArchiveRoute(RouteFormat format, String template) {
            this.format = format;
            this.template = template;
        }

        String resolve(ThreadInfo info) throws IOException {
            return ArchiveRouteVariables.resolve(template, info.server, info.host, info.board, info.thread, randomToken());
        }
    }

    private static final class ThreadInfo {
        final String server;
        final String board;
        final String thread;
        final boolean talk;
        final String host;
        final boolean vip;

        ThreadInfo(String server, String board, String thread, boolean talk, String host, boolean vip) {
            this.server = server;
            this.board = board;
            this.thread = thread;
            this.talk = talk;
            this.host = host;
            this.vip = vip;
        }

        static ThreadInfo parse(String url) {
            Matcher matcher = TALK_THREAD_URL.matcher(url == null ? "" : url);
            if (matcher.matches()) {
                return new ThreadInfo("talk", matcher.group(1), matcher.group(2), true, "talk.jp", false);
            }
            matcher = THREAD_URL.matcher(url == null ? "" : url);
            if (!matcher.matches()) return null;
            return new ThreadInfo(matcher.group(1), matcher.group(3), matcher.group(4), false,
                    (matcher.group(1) + "." + matcher.group(2)).toLowerCase(Locale.ROOT),
                    ArchiveRouteVariables.isVipThread(url));
        }

        String cacheBoardId() throws IOException {
            if (vip) {
                // Use each ChMate generation's own external-board ID, not a guessed filename.
                try {
                    Class<?> type = Class.forName("jp.syoboi.a2chMate.client.BBSUrlInfo");
                    for (Method parser : type.getDeclaredMethods()) {
                        if (!java.lang.reflect.Modifier.isStatic(parser.getModifiers()) || parser.getReturnType() != type
                                || !java.util.Arrays.equals(parser.getParameterTypes(), new Class<?>[]{String.class})) continue;
                        parser.setAccessible(true);
                        Object model = parser.invoke(null, "https://" + host + "/test/read.cgi/" + board + "/" + thread + "/");
                        if (model == null) continue;
                        for (Method method : type.getDeclaredMethods()) {
                            if (!method.getReturnType().getName().endsWith("BoardID")) continue;
                            boolean isStatic = java.lang.reflect.Modifier.isStatic(method.getModifiers());
                            if ((!isStatic && method.getParameterTypes().length == 0)
                                    || (isStatic && java.util.Arrays.equals(method.getParameterTypes(), new Class<?>[]{type}))) {
                                method.setAccessible(true);
                                Object id = isStatic ? method.invoke(null, model) : method.invoke(model);
                                String name = id == null ? "" : id.toString();
                                if (!name.isEmpty() && !name.contains("/") && !name.contains("\\") && !name.contains("..")) return name;
                            }
                        }
                    }
                } catch (ReflectiveOperationException error) { throw new IOException("Cannot resolve native board ID", error); }
                throw new IOException("Native board ID not found");
            }
            // BBSUrlInfo.BoardID.toString() percent-encodes the separator.
            // Talk threads therefore use "talk.jp%2F<board>" as the DAT stem.
            return talk ? "talk.jp%2F" + board : board;
        }
    }
}
