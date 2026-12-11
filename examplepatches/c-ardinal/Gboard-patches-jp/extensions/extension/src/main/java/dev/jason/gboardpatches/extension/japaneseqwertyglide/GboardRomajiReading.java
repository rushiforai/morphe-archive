package dev.jason.gboardpatches.extension.japaneseqwertyglide;

/** One hiragana reading of a glide stroke with its decoder score (higher is better). */
final class GboardRomajiReading {
    final String text;
    final double score;

    GboardRomajiReading(String text, double score) {
        this.text = text;
        this.score = score;
    }

    @Override
    public String toString() {
        return text + "(" + score + ")";
    }
}
