package com.akshaykadam.pixelboard.extension.rambler;

/**
 * Sorted lowercase ASCII English lexicon (20020 entries) moved from inline
 * {@code GZIP_BASE64_CHUNKS} into {@code assets/rambler_ml/english_words.bin.gz}.
 */
public final class GboardRamblerEnglishWords {
    static final int WORD_COUNT = 20020;
    static final int PACKED_BYTES = 135501;
    static final String ASSET_NAME = "english_words.bin.gz";
    static final String ASSET_SHA256 =
            "88731eac06157f6fe26e03fa7b31dc8e2bdd08a3fa83f8a8388b583d2b47b520";

    private GboardRamblerEnglishWords() {}

    static String assetName() {
        return ASSET_NAME;
    }
}
