package app.voidhack.extension.applemusic.shared;

import android.content.Context;
import java.util.Collections;
import java.util.List;

public final class JapaneseTokenizerBridge {
    public interface TokenData {
        String surface();
        String pronunciation();
        int start();
        int end();
        boolean joinsPreviousWord();
    }
    public interface Provider { boolean isInstalled(Context context); void install(Context context) throws java.io.IOException; List<TokenData> tokenize(Context context, String text); }
    private JapaneseTokenizerBridge() {}
    public static Provider provider(Context context) {
        try { return (Provider) MusicReflection.create("app.voidhack.extension.applemusic.kuromoji.KuromojiTokenizerProvider"); }
        catch (ReflectiveOperationException | RuntimeException ignored) { return null; }
    }
    public static List<TokenData> tokenize(Context context, String text) {
        Provider provider = provider(context); return provider == null ? Collections.emptyList() : provider.tokenize(context, text);
    }
}
