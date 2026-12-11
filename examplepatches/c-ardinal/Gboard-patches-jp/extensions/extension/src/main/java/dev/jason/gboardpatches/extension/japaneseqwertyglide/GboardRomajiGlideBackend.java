package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import java.util.List;

/** Romaji glide decoder: normalized geometry in, hiragana readings (best first) out. */
interface GboardRomajiGlideBackend {
    /** coords: 27 x (x, y) for 'a'..'z' and '-', normalized to the letter bounds; mask: 1 when present. */
    void setLayout(float[] coords, byte[] mask);

    /** packedPoints: (x, y, dtMs) per point, x and y normalized to the letter bounds. */
    List<GboardRomajiReading> decode(float[] packedPoints);
}
