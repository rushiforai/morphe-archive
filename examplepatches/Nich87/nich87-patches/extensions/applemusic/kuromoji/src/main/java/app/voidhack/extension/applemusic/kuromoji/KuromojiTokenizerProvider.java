package app.voidhack.extension.applemusic.kuromoji;

import android.content.Context;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.JapaneseTokenizerBridge;
import com.atilika.kuromoji.dict.CharacterDefinitions;
import com.atilika.kuromoji.dict.ConnectionCosts;
import com.atilika.kuromoji.dict.InsertedDictionary;
import com.atilika.kuromoji.dict.TokenInfoDictionary;
import com.atilika.kuromoji.dict.UnknownDictionary;
import com.atilika.kuromoji.ipadic.Token;
import com.atilika.kuromoji.ipadic.Tokenizer;
import com.atilika.kuromoji.trie.DoubleArrayTrie;
import com.atilika.kuromoji.util.ResourceResolver;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.net.ssl.HttpsURLConnection;

public final class KuromojiTokenizerProvider implements JapaneseTokenizerBridge.Provider {
    private static final String TAG = "AppleMusicLrclib";
    private static final String ARCHIVE_URL = "https://repo.maven.apache.org/maven2/com/atilika/kuromoji/"
            + "kuromoji-ipadic/0.9.0/kuromoji-ipadic-0.9.0.jar";
    private static final int ARCHIVE_BYTES = 13_343_016;
    private static final String ARCHIVE_SHA256 = "24909fd751c0b439f7af5131b080eb65bc85062f0c4977ca4a71c76abe74e0b6";
    private static final String ENTRY_PREFIX = "com/atilika/kuromoji/ipadic/";
    private static final Object CACHE_LOCK = new Object();
    private static volatile Tokenizer tokenizer;

    @Override public boolean isInstalled(Context context) {
        return tokenizer != null || (context != null && archive(context).length() == ARCHIVE_BYTES);
    }

    @Override public void install(Context context) throws IOException {
        if (context == null || get(context) != null) return;
        File installed = archive(context);
        File temporary = File.createTempFile("voidhack-ipadic-", ".download", installed.getParentFile());
        try {
            download(temporary);
            Tokenizer downloaded = load(temporary);
            synchronized (CACHE_LOCK) {
                if (!temporary.renameTo(installed)) {
                    throw new IOException("Could not install the Japanese lyric dictionary");
                }
                tokenizer = downloaded;
            }
        } finally {
            removeFile(temporary);
        }
    }

    @Override public List<JapaneseTokenizerBridge.TokenData> tokenize(Context context, String text) {
        if (context == null || text == null || text.isEmpty()) return Collections.emptyList();
        Tokenizer current = get(context);
        if (current == null) return Collections.emptyList();
        List<Token> tokens;
        try {
            tokens = current.tokenize(text);
        } catch (RuntimeException error) {
            PatchLog.w(TAG, "Could not tokenize Japanese lyrics", error);
            return Collections.emptyList();
        }
        List<JapaneseTokenizerBridge.TokenData> result = new ArrayList<>(tokens.size());
        Map<Integer, String> readings = contextualVerbReadings(current, text, tokens);
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            String surface = token.getSurface();
            int start = token.getPosition();
            result.add(new Data(surface, readings.getOrDefault(i, token.getPronunciation()),
                    start, start + surface.length(), joinsPreviousWord(token)));
        }
        return result;
    }

    private static Map<Integer, String> contextualVerbReadings(
            Tokenizer tokenizer, String text, List<Token> tokens) {
        StringBuilder expanded = null;
        Map<Integer, Integer> stemsByPosition = new HashMap<>();
        for (int i = 1; i < tokens.size(); i++) {
            Token suffix = tokens.get(i);
            Token stem = tokens.get(i - 1);
            String base = suffix.getBaseForm();
            int suffixStart = suffix.getPosition();
            if (!("てる".equals(base) || "でる".equals(base))
                    || !suffix.getPartOfSpeechLevel2().equals("非自立")
                    || suffix.getSurface().charAt(0) != base.charAt(0)
                    || !stem.getPartOfSpeechLevel1().equals("動詞")
                    || !stem.isKnown()
                    || stem.getPosition() + stem.getSurface().length() != suffixStart) {
                continue;
            }
            // Restoring the elided い lets IPADIC score the preceding verb against ている/でいる.
            if (expanded == null) expanded = new StringBuilder(text);
            int shift = stemsByPosition.size();
            stemsByPosition.put(stem.getPosition() + shift, i - 1);
            expanded.insert(suffixStart + shift + 1, 'い');
        }
        if (expanded == null) return Collections.emptyMap();

        Map<Integer, String> readings = new HashMap<>();
        for (Token candidate : tokenizer.tokenize(expanded.toString())) {
            Integer originalIndex = stemsByPosition.get(candidate.getPosition());
            if (originalIndex != null
                    && candidate.getSurface().equals(tokens.get(originalIndex).getSurface())
                    && candidate.getPartOfSpeechLevel1().equals("動詞")
                    && !candidate.getPronunciation().equals("*")) {
                readings.put(originalIndex, candidate.getPronunciation());
            }
        }
        return readings;
    }

    private static boolean joinsPreviousWord(Token token) {
        String partOfSpeech = token.getPartOfSpeechLevel1();
        String subtype = token.getPartOfSpeechLevel2();
        return partOfSpeech.equals("助動詞")
                || subtype.equals("接続助詞")
                || subtype.equals("接尾")
                || (partOfSpeech.equals("動詞") && subtype.equals("非自立"));
    }

    private static Tokenizer get(Context context) {
        Tokenizer current = tokenizer;
        if (current != null || context == null) return current;
        File cached = archive(context);
        if (!cached.isFile()) return null;
        synchronized (CACHE_LOCK) {
            if (tokenizer != null || !cached.isFile()) return tokenizer;
            try {
                try (InputStream input = new FileInputStream(cached)) {
                    verifyArchive(input, null);
                }
                tokenizer = load(cached);
            } catch (IOException error) {
                PatchLog.w(TAG, "Could not load the cached Japanese lyric dictionary", error);
                removeFile(cached);
            }
            return tokenizer;
        }
    }

    private static File archive(Context context) {
        return new File(context.getNoBackupFilesDir(), "voidhack-ipadic-0.9.0.zip");
    }

    private static void download(File destination) throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ARCHIVE_URL).openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(30_000);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept-Encoding", "identity");
        try {
            int status = connection.getResponseCode();
            if (status != HttpsURLConnection.HTTP_OK) {
                throw new IOException("Japanese lyric dictionary download failed with HTTP " + status);
            }
            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = new FileOutputStream(destination)) {
                verifyArchive(input, output);
                output.getFD().sync();
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void verifyArchive(InputStream input, FileOutputStream copy) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException error) {
            throw new IOException("SHA-256 is unavailable", error);
        }
        byte[] buffer = new byte[64 * 1024];
        int bytes = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            bytes += count;
            if (bytes > ARCHIVE_BYTES) throw new IOException("Japanese lyric dictionary is larger than expected");
            digest.update(buffer, 0, count);
            if (copy != null) copy.write(buffer, 0, count);
        }
        StringBuilder hex = new StringBuilder(64);
        for (byte value : digest.digest()) {
            hex.append(Character.forDigit((value & 0xff) >>> 4, 16));
            hex.append(Character.forDigit(value & 0x0f, 16));
        }
        if (bytes != ARCHIVE_BYTES || !ARCHIVE_SHA256.contentEquals(hex)) {
            throw new IOException("Japanese lyric dictionary failed size or SHA-256 verification");
        }
    }

    private static Tokenizer load(File archive) throws IOException {
        try (ZipFile zip = new ZipFile(archive)) {
            ExternalBuilder builder = new ExternalBuilder(name -> {
                ZipEntry entry = name.endsWith(".bin") ? zip.getEntry(ENTRY_PREFIX + name) : null;
                if (entry == null) throw new IOException("Missing Japanese dictionary entry: " + name);
                return zip.getInputStream(entry);
            });
            return builder.build();
        } catch (RuntimeException error) {
            throw new IOException("Could not initialize the Japanese lyric dictionary", error);
        }
    }

    private static void removeFile(File file) {
        if (file.exists() && !file.delete()) PatchLog.w(TAG, "Could not remove unused Japanese dictionary data");
    }

    @SuppressWarnings("unchecked")
    private static final class ExternalBuilder extends Tokenizer.Builder {
        ExternalBuilder(ResourceResolver resourceResolver) {
            resolver = resourceResolver;
        }

        @Override protected void loadDictionaries() {
            penalties = Arrays.asList(2, 3000, 7, 1700);
            try {
                doubleArrayTrie = DoubleArrayTrie.newInstance(resolver);
                connectionCosts = ConnectionCosts.newInstance(resolver);
                tokenInfoDictionary = TokenInfoDictionary.newInstance(resolver);
                characterDefinitions = CharacterDefinitions.newInstance(resolver);
                unknownDictionary = UnknownDictionary.newInstance(resolver, characterDefinitions, totalFeatures);
                insertedDictionary = new InsertedDictionary(totalFeatures);
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
        }
    }

    private static final class Data implements JapaneseTokenizerBridge.TokenData {
        private final String surface;
        private final String pronunciation;
        private final int start;
        private final int end;
        private final boolean joinsPreviousWord;

        Data(String surface, String pronunciation, int start, int end, boolean joinsPreviousWord) {
            this.surface = surface;
            this.pronunciation = pronunciation;
            this.start = start;
            this.end = end;
            this.joinsPreviousWord = joinsPreviousWord;
        }

        @Override public String surface() { return surface; }
        @Override public String pronunciation() { return pronunciation; }
        @Override public int start() { return start; }
        @Override public int end() { return end; }
        @Override public boolean joinsPreviousWord() { return joinsPreviousWord; }
    }
}
