package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A dictation that was just inserted, with its recording, so it can be written down again in another
 * of the user's languages. It lives as long as the bar that offers this and is never saved or sent.
 */
final class RamblerTinyAsrTake {
    /** Stands for the text that was inserted first, whatever language that was. */
    static final String FIRST = "";

    final List<RamblerTinyAsrAudio> recording;
    /** The languages the user speaks. */
    final List<String> languages;
    /** What it was written in, or null if the user switched while dictating. */
    final String firstLanguage;
    final String biasingWords;
    /** The language of the text that is in the text box now, or {@link #FIRST}. */
    String shown = FIRST;
    /** Another of the user's languages that it sounds like. */
    String suggested;
    private final Map<String, String> texts = new HashMap<String, String>();
    /** The same texts before snippets were filled in, which is what the stats count. */
    private final Map<String, String> spoken = new HashMap<String, String>();
    /** How many words the snippets in each text put in on top of what was said. */
    private final Map<String, Integer> snippetWords = new HashMap<String, Integer>();
    private volatile boolean released;

    RamblerTinyAsrTake(
            List<RamblerTinyAsrAudio> recording,
            List<String> languages,
            String firstLanguage,
            String biasingWords) {
        this.recording = new ArrayList<RamblerTinyAsrAudio>(recording);
        this.languages = new ArrayList<String>(languages);
        this.firstLanguage = firstLanguage;
        this.biasingWords = biasingWords;
    }

    /** The languages it can be written in instead, the one it sounds like first. */
    List<String> otherLanguages() {
        List<String> others = new ArrayList<String>(languages);
        others.remove(firstLanguage);
        if (others.remove(suggested)) {
            others.add(0, suggested);
        }
        return others;
    }

    /** The text in a language it was already written in, or null. */
    String text(String language) {
        return texts.get(language);
    }

    void setText(String language, String text) {
        texts.put(language, text);
    }

    /** What was said in that language, without the text of any snippet, or null. */
    String spoken(String language) {
        String words = spoken.get(language);
        return words == null ? text(language) : words;
    }

    int snippetWords(String language) {
        Integer words = snippetWords.get(language);
        return words == null ? 0 : words.intValue();
    }

    void setSpoken(String language, RamblerTextPipeline.ProcessedCommit result) {
        spoken.put(language, result.textBeforeSnippets);
        snippetWords.put(language, Integer.valueOf(result.snippetWords));
    }

    boolean isReleased() {
        return released;
    }

    void release() {
        released = true;
        for (RamblerTinyAsrAudio audio : recording) {
            audio.clear();
        }
    }
}
