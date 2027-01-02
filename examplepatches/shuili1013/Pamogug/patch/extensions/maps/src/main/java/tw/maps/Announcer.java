package tw.maps;

import java.util.LinkedList;

import tw.maps.SpeedCameraAlerter.Sound;

/**
 * The tones and sentences to be heard, one after the other: each once nobody speaks, or not at all when that takes too
 * long. A sentence is made only when its turn has come, and anew when it is no longer right by the time it could be
 * spoken; where it cannot be, its tone sounds instead. No Android and nothing of Maps in here. Not for several threads.
 */
final class Announcer {
    /** So long a tone waits, and a sentence, which also has to wait for the next turn to be spoken. */
    static final long TONE_WAIT_MS = 4000, VOICE_WAIT_MS = 10_000;
    /** A sentence that has not been made, not begun or not ended after this never will. */
    static final long MAKE_MS = 4000, BEGIN_MS = 3000, END_MS = 5000;
    private static final long AGAIN_MS = 200;
    /** How long one takes before that is known. */
    private static final long LENGTH_MS = 4500;
    private static final int TRIES = 3;

    /** What there is to say, asked for right before. */
    abstract static class Sentence {
        /** Null when there is nothing to say any more. */
        abstract String text(long now);

        /** The text last given is being made into a sentence. */
        void taken() {}

        /** Whether what was taken is still about the same as the text last given. */
        boolean right() { return true; }

        /** Whether it is as right later on, so that its tone waits as long as the sentence itself. */
        boolean lasts() { return false; }

        /** Whether anything else is said first. */
        boolean waits() { return false; }

        /** Whether there is no time left for a sentence. */
        boolean late(long now) { return false; }

        /** Its first sound, the tone or the voice, is to be heard now, or there will be none: what is read of it comes up. */
        void heard() {}
    }

    /** A sentence that has been made. */
    static final class Made {
        final Object sound;
        final long ms;

        Made(Object sound, long ms) {
            this.sound = sound; this.ms = ms;
        }
    }

    interface Out {
        long now();
        /** Whether anybody gives directions now. */
        boolean speaking();
        /** Whether Maps can say something, and may: not when muted. */
        boolean voice();
        /** Whether there are so many ms for it, with nothing of Maps' waiting. */
        boolean free(long ms);
        /** Sounds it to its end. */
        void tone(Sound sound);
        /** Has made() called. */
        void make(Item item, String text);
        /** Has begun() and ended() called. */
        void say(Item item, Made made);
        /** It is not needed any more, and is not to be heard if it was not yet. */
        void forget(Made made);
        void log(String what);
    }

    static final class Item {
        /** Null for none. */
        final Sound sound;
        private final Sentence sentence;
        /** Whether the tone sounds before the sentence, not only instead of it. */
        private final boolean both;
        private long since;
        private boolean toned, mute, asked, saying, begun, heard;
        private int tries;
        private long until, askedAt, length = LENGTH_MS;
        private Made made;

        Item(Sound sound, Sentence sentence, boolean both, long since) {
            this.sound = sound; this.sentence = sentence; this.both = both; this.since = since;
            mute = sentence == null;
            toned = sound == null;
        }

        private boolean waits() { return sentence != null && sentence.waits(); }

        private void hear() {
            if (sentence == null || heard) return;
            heard = true;
            sentence.heard();
        }

        private boolean begun() { return asked || saying || made != null || toned && sound != null; }
    }

    private final Out out;
    private final LinkedList<Item> items = new LinkedList<>();
    /** When the last sentence ended. */
    long spoken = Long.MIN_VALUE / 2;
    /** How long it takes to make a sentence, by the last ones. */
    long making = 300;

    Announcer(Out out) { this.out = out; }

    boolean isEmpty() { return items.isEmpty(); }

    /** After all others but those that can wait. */
    void add(Item item) {
        int at = items.size();
        while (at > 0 && !item.waits() && items.get(at - 1).waits() && !items.get(at - 1).begun()) at--;
        items.add(at, item);
    }

    /** Those that wait to say that something has been left or passed, when it is said that something begins. */
    void drop(Sound sound) { items.removeIf(i -> i.sound == sound && !i.mute && !i.begun()); }

    /** Goes on as far as possible. Returns after how many ms to do so again, or -1 when there is nothing left. */
    long step() {
        while (true) {
            Item i = items.peek();
            if (i == null) return -1;
            long now = out.now();
            if (i.asked || i.saying) {
                if (now < i.until) return i.until - now;
                if (i.saying && i.begun) next(i); else fail(i, "nothing came of it");
                continue;
            }
            String text = i.sentence == null ? "" : i.sentence.text(now);
            boolean waited = now - i.since > (i.mute || i.both && !i.toned && !i.sentence.lasts() ? TONE_WAIT_MS : VOICE_WAIT_MS);
            if (text == null || waited && (i.mute || i.both)) {
                if (text == null) i.heard = true;
                next(i);
                continue;
            }
            if (!i.toned && (i.mute || i.both)) {
                if (out.speaking()) return AGAIN_MS;
                i.hear();
                out.tone(i.sound);
                i.toned = true;
                continue;
            }
            if (i.mute) {
                next(i);
                continue;
            }
            if (!out.voice()) {
                fail(i, "no voice");
                continue;
            }
            if (waited || i.sentence.late(now)) {
                fail(i, "no time");
                continue;
            }
            if (i.made != null && !i.sentence.right()) {
                out.forget(i.made);
                i.made = null;
            }
            if (out.speaking() || !out.free(i.length)) return AGAIN_MS;
            if (i.made != null) {
                i.saying = true;
                i.until = now + BEGIN_MS;
                out.say(i, i.made);
            } else if (++i.tries > TRIES) {
                fail(i, "never right");
            } else {
                i.sentence.taken();
                i.asked = true;
                i.askedAt = now;
                i.until = now + MAKE_MS;
                out.make(i, text);
            }
        }
    }

    /** [made] is null when it could not be. */
    void made(Item i, Made made) {
        if (i != items.peek() || !i.asked) {
            if (made != null) out.forget(made);
            return;
        }
        i.asked = false;
        i.made = made;
        if (made != null) making = (making + Math.min(2000, out.now() - i.askedAt)) / 2;
        if (made == null) fail(i, "not made"); else i.length = made.ms;
    }

    /** It is to be heard now, for [ms]. */
    void begun(Item i, long ms) {
        if (i != items.peek() || !i.saying) return;
        i.begun = true;
        i.hear();
        i.until = out.now() + Math.max(0, ms) + END_MS;
    }

    /** It is over, or was never heard. */
    void ended(Item i) {
        if (i != items.peek() || !i.saying) return;
        if (i.begun) next(i); else fail(i, "not said");
    }

    /** Its tone sounds instead, if it has not yet. */
    private void fail(Item i, String why) {
        out.log(why + (i.toned ? "" : ", so " + i.sound + " sounds"));
        i.asked = i.saying = false;
        if (i.made != null) out.forget(i.made);
        i.made = null;
        i.mute = true;
        i.since = out.now();
    }

    private void next(Item i) {
        if (i.begun) spoken = out.now();
        i.hear();
        if (i.made != null) out.forget(i.made);
        items.remove(i);
    }

    /** Nothing more is to be heard. */
    void clear() {
        for (Item i : items) if (i.made != null) out.forget(i.made);
        items.clear();
    }
}
