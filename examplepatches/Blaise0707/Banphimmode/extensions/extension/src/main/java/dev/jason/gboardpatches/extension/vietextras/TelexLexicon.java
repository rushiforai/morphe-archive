package dev.jason.gboardpatches.extension.vietextras;

import java.util.ArrayList;
import java.util.List;

/** Unpacks {@link TelexLexiconData}. Takes a moment, so call it off the main thread. */
final class TelexLexicon {
    private static volatile TelexDecoder decoder;
    private static volatile boolean broken;

    private TelexLexicon() {
    }

    /** Null until {@link #load()} has finished. */
    static TelexDecoder loaded() {
        return decoder;
    }

    static boolean isBroken() {
        return broken;
    }

    /** For a thread of its own. */
    static void tryLoad() {
        try {
            TelexDecoder loaded = load();
            KeyboardHost.MAIN.post(TypingMemory::decoderReady);
            // The first swipe should not have to wait until the phone has compiled the decoder.
            Thread.currentThread().setPriority(Thread.MIN_PRIORITY);
            loaded.warmUp();
        } catch (Throwable t) {
            broken = true;
            KeyboardHost.MAIN.post(() -> Diagnostics.error("word list", t));
        }
    }

    static synchronized TelexDecoder load() {
        if (decoder != null) return decoder;
        List<String> words = new ArrayList<>();
        List<Float> costs = new ArrayList<>();
        read(TelexLexiconData.VIETNAMESE, words, costs);
        int vietnamese = words.size();
        read(TelexLexiconData.ENGLISH, words, costs);

        String pairs = String.join("", TelexLexiconData.PAIRS);
        // After each word, and last at the start of a sentence.
        int[][] followers = new int[vietnamese + 1][];
        byte[][] gains = new byte[vietnamese + 1][];
        int position = 0;
        for (int i = 0; i <= vietnamese; i++) {
            int count = pairs.charAt(position++) - 0x100;
            followers[i] = new int[count];
            gains[i] = new byte[count];
            for (int j = 0; j < count; j++) {
                followers[i][j] = pairs.charAt(position++) - 0x100;
                gains[i][j] = (byte) (pairs.charAt(position++) - 33);
            }
        }
        float[] priors = new float[costs.size()];
        for (int i = 0; i < priors.length; i++) priors[i] = costs.get(i);
        decoder = new TelexDecoder(words.toArray(new String[0]), priors, vietnamese,
                followers, gains);
        return decoder;
    }

    /** Entries are "word", a space, then one character holding the cost. */
    private static void read(String[] chunks, List<String> words, List<Float> costs) {
        String text = String.join("", chunks);
        int start = 0;
        while (start < text.length()) {
            int space = text.indexOf(' ', start);
            words.add(text.substring(start, space));
            costs.add((text.charAt(space + 1) - 33) / 5f);
            start = space + 2;
        }
    }
}
