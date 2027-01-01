package app.voidhack.extension.applemusic.lyrics;

import android.content.Context;
import app.voidhack.extension.applemusic.shared.JapaneseTokenizerBridge;
import java.io.IOException;
import java.util.List;

final class KuromojiDictionary {
    private KuromojiDictionary() {}
    static boolean isInstalled(Context context) {
        JapaneseTokenizerBridge.Provider provider = JapaneseTokenizerBridge.provider(context);
        return provider != null && provider.isInstalled(context);
    }

    static synchronized void install(Context context) throws IOException {
        JapaneseTokenizerBridge.Provider provider = JapaneseTokenizerBridge.provider(context);
        if (provider == null) throw new IOException("Could not load the Japanese lyric dictionary provider");
        provider.install(context);
    }

    static List<JapaneseTokenizerBridge.TokenData> tokenize(Context context, String text) {
        return JapaneseTokenizerBridge.tokenize(context, text);
    }
}
