package app.markpaul099.extension.gifsextended;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs an animated Google Images search in a hidden WebView (Google Search needs JavaScript)
 * and extracts the GIF results from the page.
 * <p>
 * Page parsing follows GifBoard (https://github.com/gifboard/gifboard, GPLv3).
 */
final class GoogleImagesGifSearch {
    private static final String TAG = "GifsExtended";
    private static final String LOG_PREFIX = "[gif-search] ";

    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/137.0.0.0 Mobile Safari/537.36";

    // [id, "...", ["thumbnail", h, w], ["full", h, w]]
    private static final Pattern GIF_DATA = Pattern.compile(
            "\\[\\d+,\\s*\"[^\"]*\",\\s*\\[\"([^\"]+)\",\\s*\\d+,\\s*\\d+[^\\]]*\\],\\s*\\[\"([^\"]+)\",\\s*(\\d+),\\s*(\\d+)[^\\]]*\\]");
    private static final Pattern NO_RESULTS = Pattern.compile(
            "(?i)(\"About 0 results\"|id=\"botstuff\".*?It looks like there aren['’‘]t any|did not match any image results)");
    private static final Pattern UNICODE_ESCAPE = Pattern.compile("\\\\u([0-9a-fA-F]{4})");

    private static final long SEARCH_TIMEOUT_MS = 12_000;
    private static final long POLL_INTERVAL_MS = 300;
    private static final int MAX_RESULTS = 500;
    private static final int MAX_EMPTY_PAGES = 3;

    private static final Object searchLock = new Object();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static String activeSearchKey;
    private static final Set<String> seenResults = new HashSet<>();
    private static final List<Gif> pendingResults = new ArrayList<>();
    private static int nextGoogleStart;
    private static int deliveredResults;
    private static boolean searchExhausted;

    @SuppressLint("StaticFieldLeak")
    private static WebView webView;

    /** One GIF result: preview image, GIF url and size. */
    static final class Gif {
        final String previewUrl;
        final String url;
        final int width;
        final int height;

        Gif(String previewUrl, String url, int width, int height) {
            this.previewUrl = previewUrl;
            this.url = url;
            this.width = width;
            this.height = height;
        }
    }

    private GoogleImagesGifSearch() {
    }

    /**
     * Blocks until results are found, Google reports none, or the search times out.
     * Must not be called on the main thread.
     */
    static List<Gif> search(
            Context context, String query, int start, boolean safeSearch, int pageSize)
            throws InterruptedException {
        synchronized (searchLock) {
            String searchKey = query + "\n" + safeSearch;
            if (start == 0 || !searchKey.equals(activeSearchKey)) {
                activeSearchKey = searchKey;
                seenResults.clear();
                pendingResults.clear();
                nextGoogleStart = 0;
                deliveredResults = 0;
                searchExhausted = false;
            }

            if (start != deliveredResults) {
                Log.w(TAG, LOG_PREFIX + "unexpected result cursor: requested=" + start
                        + ", delivered=" + deliveredResults);
                return new ArrayList<>();
            }

            int noProgressPages = 0;
            while (pendingResults.size() < pageSize
                    && deliveredResults + pendingResults.size() < MAX_RESULTS
                    && !searchExhausted) {
                int pageStart = nextGoogleStart;
                List<Gif> page = fetchPage(context, query, pageStart, safeSearch);
                if (page.isEmpty()) {
                    searchExhausted = true;
                    Log.d(TAG, LOG_PREFIX + "Google Images exhausted at start=" + pageStart);
                    break;
                }

                int added = 0;
                for (Gif gif : page) {
                    if (deliveredResults + pendingResults.size() >= MAX_RESULTS) {
                        searchExhausted = true;
                        break;
                    }
                    if (seenResults.add(gif.url)) {
                        pendingResults.add(gif);
                        added++;
                    }
                }
                Log.d(TAG, LOG_PREFIX + "Google page start=" + pageStart
                        + ", parsed=" + page.size() + ", queued=" + added
                        + ", buffered=" + pendingResults.size());
                nextGoogleStart += pageSize;
                noProgressPages = added == 0 ? noProgressPages + 1 : 0;
                if (noProgressPages >= MAX_EMPTY_PAGES) {
                    searchExhausted = true;
                    Log.d(TAG, LOG_PREFIX + "stopping after " + noProgressPages
                            + " Google pages without new GIF URLs");
                }
            }

            int count = Math.min(pageSize, pendingResults.size());
            List<Gif> results = new ArrayList<>(pendingResults.subList(0, count));
            pendingResults.subList(0, count).clear();
            deliveredResults += count;
            return results;
        }
    }

    static boolean hasMore(String query, boolean safeSearch) {
        synchronized (searchLock) {
            String searchKey = query + "\n" + safeSearch;
            return searchKey.equals(activeSearchKey)
                    && deliveredResults + pendingResults.size() < MAX_RESULTS
                    && (!pendingResults.isEmpty() || !searchExhausted);
        }
    }

    private static List<Gif> fetchPage(Context context, String query, int start, boolean safeSearch)
            throws InterruptedException {
        Uri.Builder builder = Uri.parse("https://www.google.com/search").buildUpon()
                .appendQueryParameter("q", query + " gif")
                .appendQueryParameter("udm", "2")
                .appendQueryParameter("tbs", "itp:animated")
                .appendQueryParameter("safe", safeSearch ? "active" : "off")
                .appendQueryParameter("hl", "en");
        if (start > 0) {
            builder.appendQueryParameter("start", String.valueOf(start));
        }
        String url = builder.build().toString();

        final String[] html = {null};
        final CountDownLatch done = new CountDownLatch(1);
        final long deadline = System.currentTimeMillis() + SEARCH_TIMEOUT_MS;

        mainHandler.post(() -> {
            try {
                WebView view = webView(context);
                Runnable poll = new Runnable() {
                    @Override
                    public void run() {
                        if (done.getCount() == 0) {
                            return;
                        }
                        view.evaluateJavascript("document.documentElement.innerHTML", value -> {
                            String page = decodeJsString(value);
                            if (GIF_DATA.matcher(page).find() || NO_RESULTS.matcher(page).find()) {
                                Log.d(TAG, LOG_PREFIX + "results page ready, " + page.length() + " chars");
                                html[0] = page;
                                done.countDown();
                            } else if (System.currentTimeMillis() < deadline) {
                                mainHandler.postDelayed(this, POLL_INTERVAL_MS);
                            } else {
                                Log.d(TAG, LOG_PREFIX + "no results found in page, title="
                                        + titleOf(page));
                                done.countDown();
                            }
                        });
                    }
                };
                view.setWebViewClient(new WebViewClient() {
                    @Override
                    public void onPageFinished(WebView finishedView, String finishedUrl) {
                        Log.d(TAG, LOG_PREFIX + "page finished: " + hostAndPath(finishedUrl));
                        if (finishedUrl != null && finishedUrl.contains("google.com/search")) {
                            mainHandler.removeCallbacks(poll);
                            mainHandler.post(poll);
                        }
                    }
                });
                view.loadUrl(url);
            } catch (Throwable failure) {
                Log.w(TAG, LOG_PREFIX + "could not start the WebView search", failure);
                done.countDown();
            }
        });

        if (!done.await(SEARCH_TIMEOUT_MS + 1_000, TimeUnit.MILLISECONDS)) {
            Log.w(TAG, LOG_PREFIX + "Google Images search timed out");
        }
        mainHandler.post(() -> {
            if (webView != null) {
                webView.stopLoading();
            }
        });

        return html[0] == null ? new ArrayList<>() : parse(html[0]);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private static WebView webView(Context context) {
        if (webView == null) {
            WebView view = new WebView(context.getApplicationContext());
            WebSettings settings = view.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setUserAgentString(USER_AGENT);
            settings.setBlockNetworkImage(true);
            webView = view;
        }
        return webView;
    }

    private static String hostAndPath(String url) {
        if (url == null) {
            return "null";
        }
        Uri uri = Uri.parse(url);
        return uri.getHost() + uri.getPath();
    }

    private static String titleOf(String page) {
        Matcher matcher = Pattern.compile("(?is)<title>(.*?)</title>").matcher(page);
        return matcher.find() ? matcher.group(1).trim() : "(none)";
    }

    private static String decodeJsString(String value) {
        try {
            Object decoded = new JSONTokener(value).nextValue();
            return decoded instanceof String ? (String) decoded : value;
        } catch (Exception ignored) {
            return value;
        }
    }

    static List<Gif> parse(String html) {
        List<Gif> gifs = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int nonGifPathCount = 0;
        int invalidDimensionsCount = 0;
        int duplicateUrlCount = 0;
        Matcher matcher = GIF_DATA.matcher(html);
        while (matcher.find()) {
            String previewUrl = unescapeUnicode(matcher.group(1));
            String url = unescapeUnicode(matcher.group(2));
            int height = parseInt(matcher.group(3));
            int width = parseInt(matcher.group(4));
            String path = Uri.parse(url).getPath();
            if (path == null || !path.toLowerCase(Locale.US).endsWith(".gif")) {
                nonGifPathCount++;
                continue;
            }
            if (width <= 0 || height <= 0) {
                invalidDimensionsCount++;
                continue;
            }
            if (!seen.add(url)) {
                duplicateUrlCount++;
                continue;
            }
            gifs.add(new Gif(previewUrl, url, width, height));
        }
        if (nonGifPathCount > 0 || invalidDimensionsCount > 0 || duplicateUrlCount > 0) {
            Log.d(TAG, LOG_PREFIX + "filtered page entries: nonGifPath=" + nonGifPathCount
                    + ", invalidDimensions=" + invalidDimensionsCount
                    + ", duplicateUrl=" + duplicateUrlCount);
        }
        return gifs;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String unescapeUnicode(String value) {
        Matcher matcher = UNICODE_ESCAPE.matcher(value);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            char c = (char) Integer.parseInt(matcher.group(1), 16);
            matcher.appendReplacement(out, Matcher.quoteReplacement(String.valueOf(c)));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
