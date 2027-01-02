package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.LocaleList;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipException;

/**
 * Catalog, storage manager, and cancellable Hugging Face downloader for Telegram's
 * quantized INT4 TinyASR language packs ({@code .tzf}) and bundled Silero VAD
 * ({@code silero_vad.onnx}).
 *
 * <p>Models live strictly inside the app's private storage ({@code filesDir/tinyasr/}) and are
 * never bundled in the APK or Morphe patch bundle.</p>
 */
public final class RamblerTinyAsrModels {
    private static final String TAG = "RamblerTinyAsr";
    /**
     * One fixed version of Telegram's files, as the checksums below only fit that one. For newer
     * models change both.
     */
    static final String BASE_DOWNLOAD_URL =
            "https://huggingface.co/TelegramMessenger/TinyASR/resolve/"
                    + "0b8ad96c026b90e3d47e20fa2b3d7b0c87a68239/models/";
    static final String MODELS_DIR_NAME = "tinyasr";
    static final String VAD_FILE_NAME = "silero_vad.onnx";
    static final String VAD_REMOTE_NAME = "silero_vad.onnx.gz";
    static final long VAD_DOWNLOAD_BYTES = 1936861L;
    static final String VAD_SHA256 =
            "4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13";
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;

    public static final class ModelPack {
        public final String id;
        public final List<String> languages;
        public final int approxDownloadMb;
        /** Size and SHA-256 of the file as it is downloaded, still compressed. */
        final long downloadBytes;
        final String sha256;
        private final String fileType;

        ModelPack(String id, long downloadBytes, String sha256, String... languages) {
            this(id, ".tzf", downloadBytes, sha256, languages);
        }

        private ModelPack(
                String id, String fileType, long downloadBytes, String sha256,
                String... languages) {
            this.id = id;
            this.fileType = fileType;
            this.downloadBytes = downloadBytes;
            this.sha256 = sha256;
            this.approxDownloadMb = Math.round(downloadBytes / 1048576f);
            this.languages = Collections.unmodifiableList(Arrays.asList(languages));
        }

        public String localFileName() {
            return id + fileType;
        }

        public String remoteFileName() {
            return localFileName() + ".gz";
        }

        public String downloadUrl() {
            return BASE_DOWNLOAD_URL + remoteFileName();
        }

        public String findMatchingLanguageCode(String languageTag) {
            return matchLanguage(languages, languageTag);
        }
    }

    /** Which of {@code languages} a language tag such as "en-US" stands for, or null. */
    static String matchLanguage(List<String> languages, String languageTag) {
        if (languageTag == null || languageTag.trim().isEmpty()) {
            return null;
        }
        String norm = languageTag.trim().replace('_', '-').toLowerCase(Locale.ROOT);
        for (String code : languages) {
            if (code.equalsIgnoreCase(norm)) {
                return code;
            }
        }
        int dash = norm.indexOf('-');
        String base = dash > 0 ? norm.substring(0, dash) : norm;
        // Canonicalize legacy Android language codes.
        if ("iw".equals(base)) {
            base = "he";
        } else if ("in".equals(base)) {
            base = "id";
        } else if ("nb".equals(base) || "nn".equals(base)) {
            base = "no";
        }
        for (String code : languages) {
            int codeDash = code.indexOf('-');
            String codeBase = (codeDash > 0 ? code.substring(0, codeDash) : code)
                    .toLowerCase(Locale.ROOT);
            if (codeBase.equals(base)) {
                return code;
            }
        }
        return null;
    }

    public static final class ResolvedModel {
        public final ModelPack pack;
        public final File asrFile;
        public final File vadFile;
        /** Null to write everything down as one paragraph. */
        public final File paragraphsFile;
        public final String languageCode;

        public ResolvedModel(
                ModelPack pack, File asrFile, File vadFile, File paragraphsFile,
                String languageCode) {
            this.pack = pack;
            this.asrFile = asrFile;
            this.vadFile = vadFile;
            this.paragraphsFile = paragraphsFile;
            this.languageCode = languageCode;
        }
    }

    enum DownloadError {
        NO_CONNECTION,
        NO_SPACE,
        OTHER
    }

    /** Called on the main thread. */
    public interface DownloadListener {
        /** @param startedOrEnded false if only the percentage moved on */
        void onDownloadChanged(ModelPack pack, boolean startedOrEnded);
    }

    static final int NOT_DOWNLOADING = -1;
    static final int WAITING = -2;
    private static final long MIN_FREE_BYTES = 20L * 1024L * 1024L;

    /** Tells which language is spoken, for the optional suggestion. Not a language to dictate in. */
    static final ModelPack LANGUAGE_CHECK = new ModelPack("tinylid", ".bin", 3877996L,
            "40237963d6012b31ac8a62a3efe887f0a1a1a07ed6dd99bf0b3e48b739029876");
    /** Divides long dictations into paragraphs. Comes with the first language. */
    static final ModelPack PARAGRAPHS = new ModelPack("tinypar", ".tpar", 714826L,
            "cc84c450dd4e4fd84932e09f1e4154cced22ce2026a2e949d26ceeca072a4d50");
    /** More buttons don't fit next to each other. */
    static final int MAX_SPOKEN_LANGUAGES = 4;

    public static final List<ModelPack> CATALOG;

    static {
        List<ModelPack> list = new ArrayList<ModelPack>();
        list.add(new ModelPack("en-es-it-pt", 32201841L,
                "7f2dcfcf16abd076769291aff538afa48ae08697c1ec69b90c7b9896f28b2e20",
                "en", "es", "it", "pt"));
        list.add(new ModelPack("en-ru-uk", 33400935L,
                "5215d4e6c90b9c119f1267862d83833ba5b6ea9c28c5df4ebefe4265e26f2f53",
                "en", "ru", "uk"));
        list.add(new ModelPack("fr-de", 32274593L,
                "bad824503ae2250abab9004e36e863746e540209e01200a2294314e185a6b226",
                "fr", "de"));
        list.add(new ModelPack("nl-sv-no-da-is-af", 38278216L,
                "f3953e13b986071c11fc333ae6d9ca973fc0a67e9364fb5203e4ac7082e8d234",
                "nl", "sv", "no", "da", "is", "af"));
        list.add(new ModelPack("pl-cs-sk", 31813763L,
                "66ecf9a7b787e9dc77e8b1eb56357e38f309101ea8c531825b34961f8da891fd",
                "pl", "cs", "sk"));
        list.add(new ModelPack("hi-mr-ur", 31845582L,
                "e3e961db0dfb0fc7508b70015280a1e7aae97d5a458840ca08b7d475e59a94ed",
                "hi", "mr", "ur"));
        list.add(new ModelPack("zh", 37248428L,
                "533cd1ccf30fc6f4e0308dfa81f80f0323bacc51a927c1850a24e7a8e176bb59",
                "zh"));
        list.add(new ModelPack("ja", 38764152L,
                "a45ae9ceefd835f445129186d305162ee40a2c7603b2c8bd762e4a51cbb303d7",
                "ja"));
        list.add(new ModelPack("ko", 37771646L,
                "90628502ceb88b0d06f7d47a0d01f2a2c5be7ff5df940050c8a58837396a24f0",
                "ko"));
        list.add(new ModelPack("ar", 31288180L,
                "ab77dcb6a17fd2b4b0d0ecf1534f6b1147ab28dbabcd6e5a4c4340bdd5eeb4e3",
                "ar"));
        list.add(new ModelPack("tr-az", 31313496L,
                "8c24de3262e4615cb0734a32be7ebf9e48eaddf60d9a9bfd4f95d16bb0691a78",
                "tr", "az"));
        list.add(new ModelPack("vi", 36794068L,
                "57435cb0ccc03aabd571b15fe550dcb5474f7abc75d4e7f541aaa7d5cf6d25fe",
                "vi"));
        list.add(new ModelPack("id-ms", 31307736L,
                "5f4dc3a9a59b4ffbac3dfcef3cbd487c1859cb3967f38c1400e7a85230ae7eac",
                "id", "ms"));
        list.add(new ModelPack("he", 37799563L,
                "dcda824d137c690816796803af6dfccaab82beb3a1d9387e446803b12aa2d365",
                "he"));
        list.add(new ModelPack("el", 35845004L,
                "d3f8672c1908d2bcc34c92ee33b32ea89deea0c0e94559b923d5b4a7f3cc2361",
                "el"));
        list.add(new ModelPack("ro-sq", 36809390L,
                "3ded1e7a2330cf38ebabbf1521d90f91ab6f3c32fbf01be009910fc190546d91",
                "ro", "sq"));
        list.add(new ModelPack("hu-fi-et", 37774766L,
                "1a9748a89206e1dd0d34111d36e9c26e6ce81118da9258287601adcaaebca353",
                "hu", "fi", "et"));
        list.add(new ModelPack("bg-sr-hr-bs-sl-mk", 36792910L,
                "5a0818f88129b4ca15a6e5684901329a056661d9b8b8025d69ac8bb242d9d189",
                "bg", "sr", "hr", "bs", "sl", "mk"));
        list.add(new ModelPack("ta-te-kn-ml", 38749394L,
                "650a602c38c3472f0edc7aed79419fa059dc1b8887dc2e49e2333503add04853",
                "ta", "te", "kn", "ml"));
        list.add(new ModelPack("gu-bn-pa-si-or-as", 38290793L,
                "5199fb8981ed019731d7baa1b078043607814b9c10ee76f0ef741a4583d9c83d",
                "gu", "bn", "pa", "si", "or", "as"));
        list.add(new ModelPack("bn", 35834382L,
                "acf676cdf33b97072f83224a5af7af105f1a4d86d7e448b6a4afc5d387cba791",
                "bn"));
        list.add(new ModelPack("fa", 35815690L,
                "88dce8f9af55e337f325834222808017fe5764a35e5a8ac52375b4779808e71f",
                "fa"));
        list.add(new ModelPack("th-lo", 36804870L,
                "0293cfe94a3a344c308365e348570427d6436f7bcc737da961d69eedc4c2b7d8",
                "th", "lo"));
        list.add(new ModelPack("uz", 34192838L,
                "28593eb4d94907077162a508c3953913e25ee1ae7e1c49888812e86e4a955546",
                "uz"));
        list.add(new ModelPack("kk-ky", 37766858L,
                "9af0bc3bb49824d7c5e02a9f81118b19d5d8984af75479a8ab18e8e0ccc7bd12",
                "kk", "ky"));
        list.add(new ModelPack("ka-hy", 36813389L,
                "28977ea8f4dae34968e1bc8f717dc8c34773fdbad97e5991c4fa369e22e5d73b",
                "ka", "hy"));
        list.add(new ModelPack("lt-lv", 36807639L,
                "908d833e27a77289c20ff114b9567e45836d33eb7b79af037df649906b7d6991",
                "lt", "lv"));
        list.add(new ModelPack("be", 36771925L,
                "550c75a2e67f7d9a8f9a294a30d174ea3d4e6823035ce7905581f034c406f744",
                "be"));
        list.add(new ModelPack("yue", 39728127L,
                "8e7cce5aed5c546930259bb7f0eb5073b72194c2a403775b5b30e00c32fec29e",
                "yue"));
        list.add(new ModelPack("am", 36730123L,
                "51a75b6df8bdc1b1d220015c5a9849499dfe63b8e1c59b7e9d4fa5777f6bb827",
                "am"));
        list.add(new ModelPack("en-fa", 30111631L,
                "026ec5da9f9eede7619f2c18e1fe2766a389dd6368f998572d2edc7cb9e36411",
                "en", "fa"));
        list.add(new ModelPack("en-km", 30127841L,
                "3c967ecf85208ef859f8610084df306b844f01a82f072aeda1413f960774d590",
                "en", "km"));
        list.add(new ModelPack("tg", 36742394L,
                "362f72d70df36b7c7dfeb78b440165d2c3035468dcb39eed0997aa371ebe2f69",
                "tg"));
        list.add(new ModelPack("tk", 36778359L,
                "17c8a03f92f6a80f3d20536fea81b685b8fe801f7b2226c767cf0f27fb27c967",
                "tk"));
        list.add(new ModelPack("tt-ba", 37754681L,
                "3417ec872ce7cd9fff0935534a01d788d05b66d5c3e1b6c84f2b46d020442052",
                "tt", "ba"));
        list.add(new ModelPack("mn", 36715471L,
                "4ad0c074a4996f2e7de27a96504b5967fb53dc218b1c701c7c7b34d87f50f295",
                "mn"));
        list.add(new ModelPack("my", 35838550L,
                "d0deec7b8c745e5f66424c3b98e745d300b0c5f881372a040216dfcbdffda7ce",
                "my"));
        list.add(new ModelPack("ku", 36787158L,
                "142e1985f19571e75761fecd7d40d27d67f6c21090e4245cdebbb28205b08ae8",
                "ku-Kurmanji", "ku-Sorani"));
        CATALOG = Collections.unmodifiableList(list);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArrayList<DownloadListener> LISTENERS =
            new CopyOnWriteArrayList<DownloadListener>();
    /** Running or waiting, by pack id. */
    private static final Map<String, Job> JOBS = new ConcurrentHashMap<String, Job>();
    private static final Map<String, DownloadError> ERRORS =
            new ConcurrentHashMap<String, DownloadError>();
    private static final ExecutorService DOWNLOADER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "TinyAsrModelDownload");
        t.setDaemon(true);
        return t;
    });

    private RamblerTinyAsrModels() {
    }

    public static File modelsDir(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        return new File(app.getFilesDir(), MODELS_DIR_NAME);
    }

    public static File vadFile(Context context) {
        File dir = modelsDir(context);
        return dir == null ? null : new File(dir, VAD_FILE_NAME);
    }

    public static File packFile(Context context, ModelPack pack) {
        File dir = modelsDir(context);
        return (dir == null || pack == null) ? null : new File(dir, pack.localFileName());
    }

    public static ModelPack findPackById(String id) {
        if (id == null) {
            return null;
        }
        for (ModelPack pack : CATALOG) {
            if (pack.id.equals(id)) {
                return pack;
            }
        }
        return null;
    }

    public static boolean isVadInstalled(Context context) {
        File f = vadFile(context);
        return f != null && f.isFile() && f.length() > 100_000L;
    }

    public static boolean isPackInstalled(Context context, ModelPack pack) {
        File f = packFile(context, pack);
        // The paragraphs are the only ones below 1 MB.
        return f != null && f.isFile()
                && f.length() > Math.min(1_000_000L, pack.downloadBytes);
    }

    public static List<ModelPack> installedPacks(Context context) {
        List<ModelPack> installed = new ArrayList<ModelPack>();
        if (context == null) {
            return installed;
        }
        for (ModelPack pack : CATALOG) {
            if (isPackInstalled(context, pack)) {
                installed.add(pack);
            }
        }
        return installed;
    }

    public static boolean hasAnyReadyModel(Context context) {
        return isVadInstalled(context) && !installedPacks(context).isEmpty();
    }

    public static List<String> installedLanguageCodes(Context context) {
        LinkedHashSet<String> codes = new LinkedHashSet<String>();
        for (ModelPack pack : installedPacks(context)) {
            codes.addAll(pack.languages);
        }
        return new ArrayList<String>(codes);
    }

    public static long totalInstalledBytes(Context context) {
        long total = 0L;
        File dir = modelsDir(context);
        if (dir == null || !dir.isDirectory()) {
            return 0L;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return 0L;
        }
        for (File f : files) {
            if (f.isFile() && (f.getName().endsWith(".tzf")
                    || VAD_FILE_NAME.equals(f.getName())
                    || LANGUAGE_CHECK.localFileName().equals(f.getName())
                    || PARAGRAPHS.localFileName().equals(f.getName()))) {
                total += f.length();
            }
        }
        return total;
    }

    /**
     * The installed pack for the chosen language, or for {@code activeLocaleTag} when none was
     * chosen. Null when it isn't downloaded: another language would only write down nonsense.
     */
    public static ResolvedModel resolveReadyModel(
            Context context, String chosenLanguage, String activeLocaleTag) {
        if (context == null || !isVadInstalled(context)) {
            return null;
        }
        String wanted = wantedLanguage(chosenLanguage, activeLocaleTag);
        List<String> spoken = spokenLanguages(context);
        ModelPack best = null;
        int bestShared = -1;
        for (ModelPack pack : installedPacks(context)) {
            if (pack.findMatchingLanguageCode(wanted) == null) {
                continue;
            }
            // Switching is instant when the same pack has the user's other languages too.
            List<String> shared = new ArrayList<String>(spoken);
            shared.retainAll(pack.languages);
            if (shared.size() > bestShared) {
                best = pack;
                bestShared = shared.size();
            }
        }
        return best == null ? null : new ResolvedModel(
                best, packFile(context, best), vadFile(context),
                RamblerEnhancementsSettings.readLocalAsrParagraphs(context)
                        && isPackInstalled(context, PARAGRAPHS) ? packFile(context, PARAGRAPHS) : null,
                best.findMatchingLanguageCode(wanted));
    }

    /** The languages the user switches between, or none if they only speak one offline. */
    static List<String> spokenLanguages(Context context) {
        List<String> spoken = RamblerEnhancementsSettings.readLocalAsrLanguages(context);
        if (!spoken.isEmpty()) {
            spoken.retainAll(installedLanguageCodes(context));
        }
        return spoken.size() < 2
                ? Collections.<String>emptyList()
                : spoken.subList(0, Math.min(spoken.size(), MAX_SPOKEN_LANGUAGES));
    }

    /**
     * What to dictate in now. With several languages that is the last one used, until the user
     * changes the keyboard to another of them.
     */
    static String languageToUse(Context context, String keyboardTag) {
        String current = RamblerEnhancementsSettings.readLocalAsrLanguage(context);
        List<String> spoken = spokenLanguages(context);
        if (spoken.isEmpty()) {
            return current;
        }
        String keyboard = matchLanguage(spoken, keyboardTag);
        boolean keyboardChanged = !String.valueOf(keyboardTag).equals(
                RamblerEnhancementsSettings.readLocalAsrLanguageKeyboard(context));
        if (keyboard != null && (keyboardChanged || !spoken.contains(current))) {
            current = keyboard;
        } else if (!spoken.contains(current)) {
            current = spoken.get(0);
        }
        useLanguage(context, current, keyboardTag);
        return current;
    }

    /** Remembers the language for the next dictation. */
    static void useLanguage(Context context, String code, String keyboardTag) {
        if (!code.equals(RamblerEnhancementsSettings.readLocalAsrLanguage(context))) {
            RamblerEnhancementsSettings.writeLocalAsrLanguage(context, code);
        }
        if (!String.valueOf(keyboardTag).equals(
                RamblerEnhancementsSettings.readLocalAsrLanguageKeyboard(context))) {
            RamblerEnhancementsSettings.writeLocalAsrLanguageKeyboard(context, keyboardTag);
        }
    }

    static String nextLanguage(List<String> spoken, String current) {
        return spoken.get((spoken.indexOf(current) + 1) % spoken.size());
    }

    /** What the user picked in the settings: nothing, one language, or several to switch between. */
    static boolean pickLanguages(Context context, List<String> codes) {
        String keyboardTag = RamblerTinyAsrRuntime.resolveActiveLocaleTag(context);
        String current = RamblerEnhancementsSettings.readLocalAsrLanguage(context);
        if (codes.isEmpty()) {
            current = RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO;
        } else if (!codes.contains(current)) {
            String keyboard = matchLanguage(codes, keyboardTag);
            current = keyboard != null ? keyboard : codes.get(0);
        }
        return RamblerEnhancementsSettings.writeLocalAsrLanguages(
                        context, codes.size() < 2 ? Collections.<String>emptyList() : codes)
                && RamblerEnhancementsSettings.writeLocalAsrLanguage(context, current)
                && RamblerEnhancementsSettings.writeLocalAsrLanguageKeyboard(context, keyboardTag);
    }

    /** Whether the phone says so when a dictation sounds like another of the user's languages. */
    static boolean suggestsLanguage(Context context) {
        return RamblerEnhancementsSettings.readLocalAsrSuggestLanguage(context)
                && isPackInstalled(context, LANGUAGE_CHECK)
                && isVadInstalled(context);
    }

    /** @return false if the choice couldn't be saved */
    static boolean setSuggestsLanguage(Context context, boolean on) {
        if (!RamblerEnhancementsSettings.writeLocalAsrSuggestLanguage(context, on)) {
            return false;
        }
        downloadOrDelete(context, LANGUAGE_CHECK, on);
        return true;
    }

    /** @return false if the choice couldn't be saved */
    static boolean setParagraphs(Context context, boolean on) {
        if (!RamblerEnhancementsSettings.writeLocalAsrParagraphs(context, on)) {
            return false;
        }
        downloadOrDelete(context, PARAGRAPHS, on);
        return true;
    }

    private static void downloadOrDelete(Context context, ModelPack extra, boolean on) {
        if (!on) {
            cancelDownload(extra);
            deleteFile(packFile(context, extra));
        } else if (!isPackInstalled(context, extra)) {
            startDownload(context, extra);
        }
    }

    /**
     * Gets what is turned on but not here: with the first language, after a backup was restored, or
     * because it is newer than the languages. Not again after an error, until it is turned on again.
     */
    static void downloadMissingExtras(Context context) {
        if (RamblerEnhancementsSettings.readLocalAsrParagraphs(context)
                && !isPackInstalled(context, PARAGRAPHS)
                && downloadError(PARAGRAPHS) == null) {
            startDownload(context, PARAGRAPHS);
        }
        if (RamblerEnhancementsSettings.readLocalAsrSuggestLanguage(context)
                && !isPackInstalled(context, LANGUAGE_CHECK)
                && downloadError(LANGUAGE_CHECK) == null) {
            startDownload(context, LANGUAGE_CHECK);
        }
    }

    private static void deleteFile(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** A short sign for a language, such as EN. */
    static String languageSign(String code) {
        if ("ku-Kurmanji".equals(code)) {
            return "KMR";
        }
        return "ku-Sorani".equals(code) ? "CKB" : code.toUpperCase(Locale.ROOT);
    }

    static String wantedLanguage(String chosenLanguage, String activeLocaleTag) {
        return chosenLanguage == null
                || chosenLanguage.isEmpty()
                || RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO.equalsIgnoreCase(chosenLanguage)
                ? activeLocaleTag
                : chosenLanguage;
    }

    /** Why nothing can be dictated right now, naming the language that is missing. */
    static String missingLanguageMessage(Context context, String activeLocaleTag) {
        String wanted = wantedLanguage(
                RamblerEnhancementsSettings.readLocalAsrLanguage(context), activeLocaleTag);
        ModelPack pack = packToDownload(wanted, Collections.<String>emptyList());
        if (pack == null) {
            return RamblerText.format(context, R.string.rambler_local_asr_toast_unsupported,
                    languageDisplayName(context, wanted));
        }
        String language = languageDisplayName(context, pack.findMatchingLanguageCode(wanted));
        for (ModelPack candidate : CATALOG) {
            if (candidate.findMatchingLanguageCode(wanted) != null
                    && downloadPercent(candidate) != NOT_DOWNLOADING) {
                return RamblerText.format(
                        context, R.string.rambler_local_asr_toast_downloading, language);
            }
        }
        return RamblerText.format(context, R.string.rambler_local_asr_toast_no_pack, language);
    }

    /**
     * The languages the user types in: the active keyboard's, the other enabled ones, then the
     * phone's.
     */
    static List<String> keyboardLanguageTags(Context context) {
        LinkedHashSet<String> tags = new LinkedHashSet<String>();
        tags.add(RamblerTinyAsrRuntime.resolveActiveLocaleTag(context));
        try {
            InputMethodManager imm =
                    (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            for (InputMethodInfo info : imm.getEnabledInputMethodList()) {
                if (!context.getPackageName().equals(info.getPackageName())) {
                    continue;
                }
                for (InputMethodSubtype subtype : imm.getEnabledInputMethodSubtypeList(info, true)) {
                    String tag = RamblerTinyAsrRuntime.localeTag(subtype);
                    if (tag != null) {
                        tags.add(tag);
                    }
                }
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Could not read the keyboard languages", err);
        }
        LocaleList phone = LocaleList.getDefault();
        for (int i = 0; i < phone.size(); i++) {
            tags.add(phone.get(i).toLanguageTag());
        }
        return new ArrayList<String>(tags);
    }

    /**
     * The pack to download for a language. Several can have the same one, so the pack that also
     * covers most of the user's other languages wins, then a pack made only for this language.
     */
    static ModelPack packToDownload(String languageTag, List<String> userLanguageTags) {
        ModelPack best = null;
        int bestScore = -1;
        for (ModelPack pack : CATALOG) {
            if (pack.findMatchingLanguageCode(languageTag) == null) {
                continue;
            }
            Set<String> covered = new HashSet<String>();
            for (String tag : userLanguageTags) {
                covered.add(pack.findMatchingLanguageCode(tag));
            }
            covered.remove(null);
            int score = covered.size() * 2 + (pack.languages.size() == 1 ? 1 : 0);
            if (score > bestScore) {
                best = pack;
                bestScore = score;
            }
        }
        return best;
    }

    /** Packs worth offering for the user's languages, leaving out languages already installed. */
    static List<ModelPack> suggestedPacks(Context context, List<String> userLanguageTags) {
        LinkedHashSet<ModelPack> suggested = new LinkedHashSet<ModelPack>();
        List<ModelPack> covering = installedPacks(context);
        for (String tag : userLanguageTags) {
            boolean covered = false;
            for (ModelPack pack : covering) {
                covered |= pack.findMatchingLanguageCode(tag) != null;
            }
            ModelPack pack = covered ? null : packToDownload(tag, userLanguageTags);
            if (pack != null) {
                suggested.add(pack);
                covering.add(pack);
            }
        }
        return new ArrayList<ModelPack>(suggested);
    }

    /** Every language that isn't installed yet, in catalog order. */
    static List<String> downloadableLanguageCodes(Context context) {
        LinkedHashSet<String> codes = new LinkedHashSet<String>();
        for (ModelPack pack : CATALOG) {
            codes.addAll(pack.languages);
        }
        codes.removeAll(installedLanguageCodes(context));
        return new ArrayList<String>(codes);
    }

    /** The name of a language, in the language the settings are shown in. */
    static String languageDisplayName(Context context, String code) {
        Locale ui = Locale.forLanguageTag(RamblerText.resolveLanguageTag(context));
        String name = languageNameInSentence(context, code);
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(ui) + name.substring(1);
    }

    /** Many languages don't write their names with a capital letter. */
    static String languageNameInSentence(Context context, String code) {
        if (code == null || code.isEmpty()) {
            return "";
        }
        Locale ui = Locale.forLanguageTag(RamblerText.resolveLanguageTag(context));
        int dialect = code.toLowerCase(Locale.ROOT).startsWith("ku-") ? 3 : 0;
        String name = Locale.forLanguageTag(dialect > 0 ? "ku" : code).getDisplayLanguage(ui);
        if (name.isEmpty()) {
            return code;
        }
        return dialect > 0 ? name + " (" + code.substring(dialect) + ")" : name;
    }

    public static boolean deletePack(Context context, ModelPack pack) {
        if (context == null || pack == null) {
            return false;
        }
        RamblerTinyAsrRuntime.unloadModelsAsync();
        File f = packFile(context, pack);
        boolean deleted = f == null || !f.exists() || f.delete();
        List<ModelPack> left = installedPacks(context);
        // Nothing is left to use it, so storage goes back to 0 MB.
        if (left.isEmpty() && JOBS.isEmpty()) {
            deleteFile(vadFile(context));
            deleteFile(packFile(context, LANGUAGE_CHECK));
            deleteFile(packFile(context, PARAGRAPHS));
        }
        if (deleted) {
            List<String> installed = installedLanguageCodes(context);
            List<String> spoken = RamblerEnhancementsSettings.readLocalAsrLanguages(context);
            if (spoken.removeIf(code -> pack.languages.contains(code) && !installed.contains(code))) {
                RamblerEnhancementsSettings.writeLocalAsrLanguages(
                        context, spoken.size() < 2 ? Collections.<String>emptyList() : spoken);
            }
            if (!installed.contains(RamblerEnhancementsSettings.readLocalAsrLanguage(context))) {
                // A restored backup can name languages that were never downloaded here.
                spoken.retainAll(installed);
                RamblerEnhancementsSettings.writeLocalAsrLanguage(context, spoken.isEmpty()
                        ? RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO : spoken.get(0));
            }
        }
        return deleted;
    }

    public static void addDownloadListener(DownloadListener listener) {
        if (listener != null) {
            LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeDownloadListener(DownloadListener listener) {
        if (listener != null) {
            LISTENERS.remove(listener);
        }
    }

    /** 0 to 100, {@link #WAITING} behind another download, or {@link #NOT_DOWNLOADING}. */
    static int downloadPercent(ModelPack pack) {
        Job job = JOBS.get(pack.id);
        return job == null ? NOT_DOWNLOADING : job.percent;
    }

    /** What went wrong the last time, until it is tried again. */
    static DownloadError downloadError(ModelPack pack) {
        return ERRORS.get(pack.id);
    }

    static void cancelDownload(ModelPack pack) {
        Job job = JOBS.remove(pack.id);
        if (job != null) {
            job.cancelled = true;
            notifyListeners(pack, true);
        }
    }

    /** Downloads one after the other, in the order they were asked for. */
    static void startDownload(Context context, ModelPack pack) {
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        Job job = new Job(pack);
        if (JOBS.putIfAbsent(pack.id, job) != null) {
            return;
        }
        ERRORS.remove(pack.id);
        DOWNLOADER.execute(() -> runDownload(app, job));
        notifyListeners(pack, true);
    }

    private static void runDownload(Context app, Job job) {
        if (job.cancelled) {
            return;
        }
        ModelPack pack = job.pack;
        DownloadError error = null;
        try {
            publishPercent(job, 0);
            File dir = modelsDir(app);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                throw new NoSpaceException();
            }
            boolean needVad = !isVadInstalled(app);
            if (needVad) {
                download(BASE_DOWNLOAD_URL + VAD_REMOTE_NAME, VAD_DOWNLOAD_BYTES, VAD_SHA256,
                        vadFile(app), job, 0, 6);
            }
            download(pack.downloadUrl(), pack.downloadBytes, pack.sha256,
                    packFile(app, pack), job, needVad ? 6 : 0, 100);
            RamblerLog.i(TAG, "downloaded pack=" + pack.id);
        } catch (CancelledException cancelled) {
            RamblerLog.i(TAG, "download cancelled pack=" + pack.id);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "download failed pack=" + pack.id, err);
            error = errorKind(app, err);
        }
        // Not when it was cancelled, as the same pack may be waiting again by now.
        if (JOBS.remove(pack.id, job)) {
            if (error != null) {
                ERRORS.put(pack.id, error);
            }
            notifyListeners(pack, true);
            if (error == null && CATALOG.contains(pack)) {
                ERRORS.remove(PARAGRAPHS.id);
                ERRORS.remove(LANGUAGE_CHECK.id);
                downloadMissingExtras(app);
            }
        }
    }

    static DownloadError errorKind(Context context, Throwable err) {
        File files = context.getFilesDir();
        if (err instanceof NoSpaceException || files.getUsableSpace() < MIN_FREE_BYTES) {
            return DownloadError.NO_SPACE;
        }
        return err instanceof UnexpectedAnswerException
                ? DownloadError.OTHER
                : DownloadError.NO_CONNECTION;
    }

    private static final class Job {
        final ModelPack pack;
        volatile int percent = WAITING;
        volatile boolean cancelled;

        Job(ModelPack pack) {
            this.pack = pack;
        }
    }

    private static final class CancelledException extends IOException {
    }

    static final class NoSpaceException extends IOException {
    }

    /** The server answered, but not with the file. */
    static final class UnexpectedAnswerException extends IOException {
        UnexpectedAnswerException(String message) {
            super(message);
        }
    }

    private static void download(
            String urlStr,
            long bytes,
            String sha256,
            File destination,
            Job job,
            int pctStart,
            int pctEnd) throws IOException {
        // The unpacked file is larger, by an amount only known at the end.
        if (destination.getParentFile().getUsableSpace() < bytes * 2 + MIN_FREE_BYTES) {
            throw new NoSpaceException();
        }
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = open(url);
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == 307
                    || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) {
                    throw new UnexpectedAnswerException("Empty redirect location");
                }
                conn = open(new URL(url, loc));
                code = conn.getResponseCode();
            }
            if (code < 200 || code >= 300) {
                throw new UnexpectedAnswerException("HTTP " + code);
            }
            int[] lastPct = {pctStart};
            unpackVerified(conn.getInputStream(), bytes, sha256, destination, bytesRead -> {
                if (job.cancelled) {
                    throw new CancelledException();
                }
                int pct = pctStart + (int) (bytesRead * (pctEnd - pctStart) / bytes);
                if (pct > lastPct[0]) {
                    lastPct[0] = pct;
                    publishPercent(job, pct);
                }
            });
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static HttpURLConnection open(URL url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "GboardRamblerEnhancements");
        // Or Android may unpack the file itself, and the checksum is of the packed one.
        conn.setRequestProperty("Accept-Encoding", "identity");
        return conn;
    }

    interface Progress {
        /** Can throw to stop. */
        void onBytesRead(long bytesRead) throws IOException;
    }

    /**
     * Unpacks a .gz file. {@code destination} only changes once the whole file arrived and is
     * exactly the expected one.
     */
    static void unpackVerified(
            InputStream in, long bytes, String sha256, File destination, Progress progress)
            throws IOException {
        File tmp = new File(destination.getParentFile(), destination.getName() + ".tmp");
        try {
            CheckedInputStream checked = new CheckedInputStream(in, bytes);
            byte[] buf = new byte[32 * 1024];
            try (FileOutputStream out = new FileOutputStream(tmp);
                    GZIPInputStream gzip = new GZIPInputStream(checked, 32 * 1024)) {
                for (int n; (n = gzip.read(buf)) >= 0; ) {
                    out.write(buf, 0, n);
                    progress.onBytesRead(checked.bytesRead);
                }
                // Whatever comes after the packed data counts for the checksum too.
                while (checked.read(buf, 0, buf.length) >= 0) {
                    progress.onBytesRead(checked.bytesRead);
                }
            } catch (ZipException notPacked) {
                throw new UnexpectedAnswerException("Damaged file: " + notPacked.getMessage());
            }
            if (checked.bytesRead != bytes || !sha256.equals(checked.sha256())) {
                throw new UnexpectedAnswerException("Not the expected file");
            }
            progress.onBytesRead(bytes);
            if (!tmp.renameTo(destination)) {
                throw new IOException("Could not finalize downloaded model file");
            }
        } finally {
            deleteFile(tmp);
        }
    }

    private static void publishPercent(Job job, int percent) {
        job.percent = percent;
        if (!job.cancelled) {
            notifyListeners(job.pack, false);
        }
    }

    private static void notifyListeners(ModelPack pack, boolean startedOrEnded) {
        MAIN.post(() -> {
            for (DownloadListener listener : LISTENERS) {
                listener.onDownloadChanged(pack, startedOrEnded);
            }
        });
    }

    /** Counts and checksums what is read, and stops when it is more than expected. */
    private static final class CheckedInputStream extends InputStream {
        private final InputStream delegate;
        private final long maxBytes;
        private final MessageDigest digest;
        long bytesRead;

        CheckedInputStream(InputStream delegate, long maxBytes) {
            this.delegate = delegate;
            this.maxBytes = maxBytes;
            try {
                digest = MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException impossible) {
                throw new IllegalStateException(impossible);
            }
        }

        String sha256() {
            StringBuilder hex = new StringBuilder();
            for (byte b : digest.digest()) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16))
                        .append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        }

        @Override
        public int read() throws IOException {
            byte[] one = new byte[1];
            return read(one, 0, 1) < 0 ? -1 : one[0] & 0xFF;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = delegate.read(b, off, len);
            if (n > 0) {
                bytesRead += n;
                if (bytesRead > maxBytes) {
                    throw new UnexpectedAnswerException("Larger than the expected file");
                }
                digest.update(b, off, n);
            }
            return n;
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }
    }
}
