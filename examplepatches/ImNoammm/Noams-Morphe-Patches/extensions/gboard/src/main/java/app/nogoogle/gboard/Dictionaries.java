package app.nogoogle.gboard;

import android.Manifest;
import android.app.job.JobInfo;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import app.nogoogle.gboard.extras.PortedFeatures;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The dictionaries, handwriting models and themes from Google (No-Google settings → Downloads, all off by
 * default). Only English's dictionary comes with Gboard: the other languages' dictionaries
 * (word suggestions, autocorrect, emoji search, typing in Chinese, Japanese and Korean) are downloaded from
 * Google when a language is used, and so are the bigger dictionary the original has for US English, the models of
 * Smart Compose and Grammar check, the ones that find emojis for a sentence, the models that read handwriting
 * (writing with a stylus) and most themes. With a switch on, Gboard's own downloader gets those files through the
 * network helper app, which for this reaches only those Google folders. With it off, what is missing for a language,
 * a feature that is on or stylus writing shows as a hint.
 */
public final class Dictionaries {
    private static final String TAG = "NoGoogleDict";
    private static final String KEYBOARD = "https://www.gstatic.com/android/keyboard/";
    private static final String CHINESE_KOREAN = KEYBOARD + "hmmpack/";
    private static final String JAPANESE = "https://dl.google.com/dl/edgedl/japanese-ime/dictionary/";
    private static final String NEXT_WORDS = KEYBOARD + "next_word_predictor/";
    private static final String GRAMMAR = KEYBOARD + "spell_checker/";
    /** What Google's servers send for lm_redirect_rule: a dictionary of 53 MB for US English, not the 9 MB one. */
    private static final String BIG_ENGLISH = "en-US|en-840";
    // FetchProvider in gifproxy has the same list.
    private static final String[] FOLDERS = {
            KEYBOARD + "dictionarypack/",
            CHINESE_KOREAN, JAPANESE,
            KEYBOARD + "modelpack/emoji/", KEYBOARD + "emoji/", // emoji search: the languages, then their words
            KEYBOARD + "emoticon_content_desc/", // what TalkBack calls the emoticons
            NEXT_WORDS, GRAMMAR,
            KEYBOARD + "langid/", // which of two languages a sentence is in
            KEYBOARD + "kc_triggering_model/", // which key a tap near the edge of one was meant for
            KEYBOARD + "modelpack/transformer_expression/", KEYBOARD + "modelpack/transformer_concept/", // which emojis fit a sentence
            KEYBOARD + "modelpack/expressive_concepts_triggering/", // and when to offer them
            "https://edgedl.me.gvt1.com/edgedl/gboard/klp/dict/", // BIG_ENGLISH
    };
    private static final String HANDWRITING_FOLDER = "https://dl.google.com/handwriting/models/";
    private static final String THEME_LISTS = KEYBOARD + "modelpack/theme_indices/";
    private static final String THEMES = KEYBOARD + "theme/";
    // A language's manifest, fetched before its dictionary: <metadata url>-perlang/<language tag>.json?v=...
    private static final String PER_LANGUAGE = "-perlang/";
    private static final Map<String, Boolean> BUNDLED = new ConcurrentHashMap<>(); // language tag: comes with Gboard
    private static final Set<String> HINTED = ConcurrentHashMap.newKeySet();

    private Dictionaries() {
    }

    /** Patched in after Gboard looks up the version of a language's bundled dictionary (0: none). */
    public static void bundled(Object locale, int version) {
        if (locale instanceof Locale) BUNDLED.put(((Locale) locale).toLanguageTag(), version > 0);
    }

    /** Patched over the result of the downloader's INTERNET permission check (0: granted). */
    public static int permission(int granted, String url) {
        String setting = setting(url);
        if (granted == PackageManager.PERMISSION_GRANTED || setting == null) return granted;
        if (NoGoogleSettings.bool(setting)) return PackageManager.PERMISSION_GRANTED;
        String tag = language(url);
        if (tag != null && Boolean.FALSE.equals(BUNDLED.get(tag))) {
            hint(tag, "Word suggestions and emoji search in " + Locale.forLanguageTag(tag).getDisplayName()
                    + " need Google's dictionary");
        } else if (url.startsWith(CHINESE_KOREAN)) {
            hint(CHINESE_KOREAN, "Typing Chinese or Korean needs Google's dictionary");
        } else if (url.startsWith(JAPANESE)) {
            hint(JAPANESE, "Kanji need Google's Japanese dictionary");
        } else if (url.startsWith(NEXT_WORDS) && PortedFeatures.smartCompose()) {
            hint(NEXT_WORDS, "Smart Compose needs Google's English model");
        } else if (url.startsWith(GRAMMAR) && NoGoogleSettings.bool(NoGoogleSettings.GRAMMAR_HINT)) {
            NoGoogleSettings.put(NoGoogleSettings.GRAMMAR_HINT, false); // only once ever: Grammar check starts on
            hint(GRAMMAR, "Grammar check needs a model from Google");
        }
        return granted;
    }

    /**
     * Patched in after the downloader creates its connection (not yet connected): dictionaries and
     * handwriting models come through the helper.
     */
    public static HttpURLConnection connection(HttpURLConnection stock) {
        Context c = NoGoogleSettings.context();
        String setting = stock == null ? null : setting(stock.getURL().toString());
        if (setting == null || c == null
                || c.checkSelfPermission(Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED
                || !NoGoogleSettings.bool(setting)) {
            return stock;
        }
        Log.i(TAG, "downloading " + stock.getURL());
        return new HelperConnection(stock.getURL());
    }

    /**
     * Patched over the network a download job asks for (JobInfo.NETWORK_TYPE_...): none while there is one that will do,
     * as the job starts at once then anyway. Without one it still waits for it, instead of running with nothing to do.
     */
    public static int jobNetwork(int wanted) {
        Context c = NoGoogleSettings.context();
        if (c == null) return wanted;
        ConnectivityManager networks = c.getSystemService(ConnectivityManager.class);
        NetworkInfo now = networks.getActiveNetworkInfo(); // what the downloader asks too
        boolean there = now != null && now.isConnected()
                && (wanted != JobInfo.NETWORK_TYPE_UNMETERED || !networks.isActiveNetworkMetered());
        return there ? JobInfo.NETWORK_TYPE_NONE : wanted;
    }

    /** Called with every flag Gboard reads: the bigger English dictionary, once it can be downloaded. */
    static Object apply(String flag, Object value) {
        return "lm_redirect_rule".equals(flag) && NoGoogleSettings.bool(NoGoogleSettings.DICTIONARY_DOWNLOADS) ? BIG_ENGLISH : value;
    }

    /** The switch that lets Gboard download this file from Google, or null for any other file. */
    private static String setting(String url) {
        if (url == null) return null;
        for (String folder : FOLDERS) {
            if (url.startsWith(folder)) return NoGoogleSettings.DICTIONARY_DOWNLOADS;
        }
        if (url.startsWith(HANDWRITING_FOLDER)) return NoGoogleSettings.HANDWRITING_DOWNLOADS;
        if (url.startsWith(THEME_LISTS) || url.startsWith(THEMES)) return NoGoogleSettings.THEME_DOWNLOADS;
        return null;
    }

    /** A theme or its preview, which Gboard doesn't get through its downloader but like a GIF: GifBridge asks this. */
    public static boolean theme(String url) {
        return url.startsWith(THEMES) && NoGoogleSettings.bool(NoGoogleSettings.THEME_DOWNLOADS);
    }

    /**
     * Patched in where Gboard logs that stylus writing couldn't start: without the language's
     * handwriting model (status NOT_DOWNLOADED), a hint names the switch that downloads it.
     */
    public static void stylusFailed(Object status) {
        if ("NOT_DOWNLOADED".equals(String.valueOf(status))
                && !NoGoogleSettings.bool(NoGoogleSettings.HANDWRITING_DOWNLOADS)) {
            hint("handwriting", "Writing with a stylus needs Google's handwriting model");
        }
    }

    /** The language of a manifest URL, as Locale tags it, or null for any other file. */
    private static String language(String url) {
        int at = url.indexOf(PER_LANGUAGE);
        int end = url.indexOf(".json", at + 1);
        if (at < 0 || end <= at + PER_LANGUAGE.length()) return null;
        return Locale.forLanguageTag(url.substring(at + PER_LANGUAGE.length(), end)).toLanguageTag();
    }

    /** A note on the keyboard, once per key while it runs. */
    private static void hint(String key, String message) {
        if (HINTED.add(key)) KeyboardNote.show(message, ModMenuActivity.SECTION_DOWNLOADS);
    }

    /**
     * Gboard's downloader reads a dictionary through this as through its own connection: the network
     * helper's download stream (status, file size, then the body from the requested offset).
     */
    private static final class HelperConnection extends HttpURLConnection {
        private final Object lock = new Object(); // guards these three
        private ParcelFileDescriptor pfd;
        private IOException failure;
        private boolean disconnected;
        private InputStream body;
        private int code = -1;
        private long length = -1; // of the body, -1 if unknown

        HelperConnection(URL url) {
            super(url);
        }

        @Override
        public void connect() throws IOException {
            if (connected) return;
            long from = 0;
            String range = getRequestProperty("Range"); // "bytes=<offset>-" when resuming
            if (range != null && range.startsWith("bytes=") && range.endsWith("-")) {
                try {
                    from = Long.parseLong(range.substring(6, range.length() - 1));
                } catch (NumberFormatException ignored) {
                }
            }
            ParcelFileDescriptor p;
            try {
                p = open(from);
            } catch (IOException e) {
                // No helper, one that doesn't serve this keyboard, or one too old for this folder.
                String m = String.valueOf(e.getMessage());
                String fix = m.startsWith("blocked") ? "update" : m.startsWith("reinstall") ? "reinstall"
                        : m.startsWith("install") ? "install" : null;
                String setting = setting(url.toString());
                String what = NoGoogleSettings.HANDWRITING_DOWNLOADS.equals(setting) ? "handwriting models"
                        : NoGoogleSettings.THEME_DOWNLOADS.equals(setting) ? "themes" : "dictionaries";
                if (fix != null) hint("helper", "To download " + what + ", " + fix + " the network helper app");
                throw e;
            }
            try {
                DataInputStream in = new DataInputStream(new FileInputStream(p.getFileDescriptor()));
                code = in.readInt();
                long total = in.readLong();
                length = code == 200 ? total : code == 206 && total > 0 ? total - from : -1;
                body = new Body(in, this);
            } catch (IOException e) {
                disconnect();
                throw e; // the site couldn't be reached: Gboard tries again later
            }
            connected = true;
        }

        /**
         * Waits for the helper in a way that disconnect() ends at once: the helper can take half a second to start, and while a
         * download that Gboard cancelled is still there, its downloader refuses the same file.
         */
        private ParcelFileDescriptor open(long from) throws IOException {
            Thread opening = new Thread(() -> {
                ParcelFileDescriptor p = null;
                IOException e = null;
                try {
                    p = ModelDownloads.open(url.toString(), from);
                } catch (Throwable t) {
                    e = t instanceof IOException ? (IOException) t : new IOException(t);
                }
                synchronized (lock) {
                    pfd = p;
                    failure = e;
                    lock.notifyAll();
                    if (!disconnected) return;
                }
                disconnect(); // closes what came too late
            }, TAG);
            synchronized (lock) {
                if (!disconnected) opening.start();
                try {
                    while (pfd == null && failure == null && !disconnected) lock.wait();
                } catch (InterruptedException e) {
                    disconnected = true;
                }
                if (disconnected) throw new IOException("cancelled");
                if (failure != null) throw failure;
                return pfd;
            }
        }

        @Override
        public int getResponseCode() throws IOException {
            connect();
            return code;
        }

        @Override
        public String getHeaderField(String name) {
            return connected && length >= 0 && "Content-Length".equalsIgnoreCase(name) ? String.valueOf(length) : null;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            connect();
            if (code >= 400) throw new FileNotFoundException(url.toString());
            return body;
        }

        @Override
        public void disconnect() {
            ParcelFileDescriptor p;
            synchronized (lock) {
                p = pfd;
                pfd = null;
                disconnected = true;
                lock.notifyAll();
            }
            if (p == null) return;
            try {
                ModelDownloads.close(p);
            } catch (IOException ignored) {
            }
        }

        @Override
        public boolean usingProxy() {
            return false;
        }

        private void checkError() throws IOException {
            ParcelFileDescriptor p;
            synchronized (lock) {
                p = pfd;
            }
            if (p != null) p.checkError();
        }
    }

    /** A dictionary's body; its end reports a transfer the helper broke off. */
    private static final class Body extends FilterInputStream {
        private final HelperConnection connection;

        Body(InputStream in, HelperConnection connection) {
            super(in);
            this.connection = connection;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b < 0) connection.checkError();
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n < 0) connection.checkError();
            return n;
        }

        @Override
        public void close() {
            connection.disconnect();
        }
    }
}
