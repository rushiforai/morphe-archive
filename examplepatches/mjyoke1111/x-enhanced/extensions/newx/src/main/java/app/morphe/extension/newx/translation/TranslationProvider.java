package app.morphe.extension.newx.translation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public interface TranslationProvider {
    String id();

    String displayName();

    /** False for providers that can only translate a whole post by id (FxTwitter). */
    boolean supportsText();

    /** True when this provider sends multiple texts in a single native batch request. */
    default boolean supportsNativeBatch() {
        return false;
    }

    /** True when {@link #translateBatch} accurately auto-detects mixed source languages with {@code sourceHint=null}. */
    default boolean supportsMixedLanguageBatch() {
        return false;
    }

    /** sourceHint may be null (auto-detect); targetLanguage is a BCP-47 tag like "en" or "pt-BR". */
    TranslationResult translateText(String text, String sourceHint, String targetLanguage) throws IOException;

    /** Translates multiple strings in order; providers without native batching translate sequentially. */
    default List<TranslationResult> translateBatch(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        if (texts == null || texts.isEmpty()) return Collections.emptyList();
        List<TranslationResult> results = new ArrayList<>(texts.size());
        for (String text : texts) {
            results.add(translateText(text, sourceHint, targetLanguage));
        }
        return results;
    }

    /** postId may be null. Text providers just call translateText(postText, null, targetLanguage). */
    TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException;
}
