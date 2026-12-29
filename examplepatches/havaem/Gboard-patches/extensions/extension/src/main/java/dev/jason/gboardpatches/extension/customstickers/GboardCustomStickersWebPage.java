package dev.jason.gboardpatches.extension.customstickers;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds and downloads the images of a web page the user links to. */
final class GboardCustomStickersWebPage {
    private static final String TAG = "GboardPatches";
    private static final String DIRECTORY = "patches_sticker_web";
    private static final Pattern LINK = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);
    static final int MAX_IMAGES = 200;
    // Smaller images are icons and tracking pixels.
    private static final int MIN_EDGE_PX = 48;
    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 10_000;
    private static final int POLL_MS = 1_000;
    private static final int MAX_POLLS = 20;
    // Pages often fill their image list after loading; wait until it stops growing.
    private static final int STABLE_POLLS = 3;

    private static final String COLLECT_IMAGES = "(function(){var seen={},images=[];"
            + "function add(u){if(!u)return;try{u=new URL(u,document.baseURI).href}catch(e){return}"
            + "if(/^https?:/.test(u)&&!seen[u]){seen[u]=1;images.push(u)}}"
            + "document.querySelectorAll('img').forEach(function(i){"
            + "add(i.getAttribute('data-src')||i.getAttribute('data-original')"
            + "||i.currentSrc||i.src)});"
            + "Array.prototype.slice.call(document.querySelectorAll('body *'),0,5000)"
            + ".forEach(function(e){"
            + "var m=/url\\([\"']?(.*?)[\"']?\\)/.exec(getComputedStyle(e).backgroundImage);"
            + "if(m)add(m[1])});"
            + "return JSON.stringify({title:document.title,images:images})})()";

    final String title;
    final List<String> images;

    private GboardCustomStickersWebPage(String title, List<String> images) {
        this.title = title;
        this.images = images;
    }

    /** The https link in what the user typed or pasted, or null. */
    static String linkIn(String input) {
        String text = input == null ? "" : input.trim();
        Matcher matcher = LINK.matcher(text);
        String link = matcher.find() ? matcher.group()
                : text.contains("://") ? "" : "https://" + text;
        try {
            URI uri = new URI(link);
            String host = uri.getHost();
            return host == null || !host.contains(".") ? null : secure(link);
        } catch (java.net.URISyntaxException invalid) {
            return null;
        }
    }

    /** Android blocks plain http for Gboard, and most sites answer on https too. */
    private static String secure(String link) {
        return link.replaceFirst("(?i)^https?://", "https://");
    }

    /** Reads what evaluateJavascript returned for {@link #COLLECT_IMAGES}. */
    static GboardCustomStickersWebPage parse(String result) {
        try {
            Object text = new JSONTokener(result == null ? "" : result).nextValue();
            if (text instanceof String) {
                JSONObject page = new JSONObject((String) text);
                JSONArray found = page.getJSONArray("images");
                Set<String> images = new LinkedHashSet<>();
                for (int i = 0; i < found.length() && images.size() < MAX_IMAGES; i++) {
                    images.add(secure(found.getString(i)));
                }
                return new GboardCustomStickersWebPage(
                        page.optString("title").trim(), new ArrayList<>(images));
            }
        } catch (JSONException unreadable) {
            // Treated as a page without images.
        }
        return new GboardCustomStickersWebPage("", new ArrayList<>());
    }

    /**
     * Runs the page in an offscreen browser, because many sites add their images with scripts.
     * Call on the main thread; {@code done} runs there once.
     */
    @SuppressLint("SetJavaScriptEnabled")
    static void open(Context context, String link, Consumer<GboardCustomStickersWebPage> done) {
        WebView view = new WebView(context);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        // Only the addresses are needed here; the images are downloaded separately.
        settings.setBlockNetworkImage(true);
        // Without a size, pages that load content on scroll find nothing in view.
        view.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(8000, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 1080, 8000);

        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] loaded = new boolean[1];
        boolean[] closed = new boolean[1];
        Consumer<GboardCustomStickersWebPage> finish = page -> {
            if (closed[0]) return;
            closed[0] = true;
            handler.removeCallbacksAndMessages(null);
            view.destroy();
            done.accept(page);
        };
        view.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView web, WebResourceRequest request) {
                return !"https".equalsIgnoreCase(request.getUrl().getScheme());
            }

            @Override
            public void onPageFinished(WebView web, String url) {
                loaded[0] = true;
            }

            @Override
            public boolean onRenderProcessGone(WebView web, RenderProcessGoneDetail detail) {
                // Unhandled, a crashing page would take the keyboard down with it.
                finish.accept(parse(null));
                return true;
            }
        });
        handler.postDelayed(new Runnable() {
            private int polls;
            private int stable;
            private int lastCount;

            @Override
            public void run() {
                // A hung page never answers the script, so the limit is checked without it.
                if (++polls > MAX_POLLS) {
                    finish.accept(parse(null));
                    return;
                }
                handler.postDelayed(this, POLL_MS);
                view.evaluateJavascript(COLLECT_IMAGES, result -> {
                    if (closed[0]) return;
                    GboardCustomStickersWebPage page = parse(result);
                    int count = page.images.size();
                    stable = loaded[0] && count > 0 && count == lastCount ? stable + 1 : 0;
                    lastCount = count;
                    if (stable >= STABLE_POLLS || polls == MAX_POLLS) finish.accept(page);
                });
            }
        }, POLL_MS);
        view.loadUrl(link);
    }

    /**
     * Downloads the images into the cache, replacing the previous page's. Images that fail, are
     * too small or cannot be decoded are left out. Blocking.
     */
    static List<File> download(Context context, List<String> links, Runnable progress)
            throws IOException {
        File directory = new File(context.getCacheDir(), DIRECTORY);
        clear(directory);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Image folder could not be created");
        }
        List<File> files = new ArrayList<>();
        long total = 0;
        for (String link : links) {
            try {
                byte[] data = fetch(link);
                total += data.length;
                if (total > GboardCustomStickersStore.MAX_ARCHIVE_BYTES) break;
                if (isUsable(data)) {
                    File file = File.createTempFile("image", null, directory);
                    try (FileOutputStream output = new FileOutputStream(file)) {
                        output.write(data);
                    }
                    files.add(file);
                }
            } catch (IOException | RuntimeException failure) {
                Log.w(TAG, "Failed to download a web page image", failure);
            }
            progress.run();
        }
        return files;
    }

    static void clear(Context context) {
        clear(new File(context.getCacheDir(), DIRECTORY));
    }

    private static void clear(File directory) {
        File[] old = directory.listFiles();
        if (old == null) return;
        for (File file : old) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    static boolean isUsable(byte[] data) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
        return Math.min(bounds.outWidth, bounds.outHeight) >= MIN_EDGE_PX;
    }

    private static byte[] fetch(String link) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(link).openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "image/webp,image/png,image/*;q=0.8");
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Image HTTP " + connection.getResponseCode());
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    if (output.size() + read > GboardCustomStickersStore.MAX_IMPORT_BYTES) {
                        throw new IOException("Image is too large");
                    }
                    output.write(buffer, 0, read);
                }
                return output.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }
}
