package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import tw.maps.SpeedCameraAlerter.Sound;

/** What is heard, and when: "1000 AHEAD" is a tone after a second, "1000 text" the beginning of a sentence. */
public class AnnouncerTest {
    private static final long TONE = 700;

    private final class Phone implements Announcer.Out {
        long time;
        /** Until when somebody else speaks, and from when. */
        long speaksFrom = -1, speaksTo = -1;
        boolean muted, broken, silent;
        long next = Long.MAX_VALUE, makes = 500, lasts = 3000;
        final List<String> heard = new ArrayList<>();
        final List<Object> open = new ArrayList<>();
        private final List<Object[]> later = new ArrayList<>();

        private void in(long ms, Runnable what) { later.add(new Object[] {time + ms, what}); }

        @Override public long now() { return time; }
        @Override public boolean speaking() { return time >= speaksFrom && time < speaksTo; }
        @Override public boolean voice() { return !muted; }
        @Override public boolean free(long ms) { return !(next >= time && next - time < ms); }
        @Override public void tone(Sound sound) {
            assertTrue("a tone over a voice", !speaking());
            heard.add(time + " " + sound);
            time += TONE;
        }
        @Override public void make(Announcer.Item item, String text) {
            Announcer.Made made = broken ? null : new Announcer.Made(text, lasts);
            in(makes, () -> {
                if (made != null) open.add(made);
                announcer.made(item, made);
            });
        }
        @Override public void say(Announcer.Item item, Announcer.Made made) {
            if (silent) return;
            assertTrue("over another voice", !speaking());
            heard.add(time + " " + made.sound);
            announcer.begun(item, lasts);
            in(lasts, () -> announcer.ended(item));
        }
        @Override public void forget(Announcer.Made made) { assertTrue(open.remove(made)); }
        @Override public void log(String what) {}

        void run(long until) {
            while (time < until) {
                for (Object[] each : new ArrayList<>(later)) {
                    if ((long) each[0] > time) continue;
                    later.remove(each);
                    ((Runnable) each[1]).run();
                }
                announcer.step();
                time += 50;
            }
            assertTrue("something is left open", !announcer.isEmpty() || open.isEmpty());
        }
    }

    /** A camera so many metres ahead, at so many a second. */
    private class Camera extends Announcer.Sentence {
        final double from, speed;
        private double metres, taken;

        Camera(double from, double speed) {
            this.from = from; this.speed = speed;
        }

        @Override String text(long now) {
            metres = from - speed * now / 1000;
            return metres <= 0 ? null : Math.round(metres) + " m";
        }
        @Override void taken() { taken = metres; }
        @Override boolean right() { return taken - metres <= 30; }
        @Override boolean late(long now) { return metres < 40; }
        @Override void heard() { cards.add(phone.time + " " + Math.round(from)); }
    }

    /** When the card for each came up, and for which. */
    private final List<String> cards = new ArrayList<>();

    private final Phone phone = new Phone();
    private final Announcer announcer = new Announcer(phone);

    private void add(Sound sound, Announcer.Sentence sentence, boolean both) { announcer.add(new Announcer.Item(sound, sentence, both, phone.time)); }

    private void heard(long until, String... what) {
        phone.run(until);
        assertEquals(Arrays.asList(what), phone.heard);
        assertTrue(announcer.isEmpty());
    }

    @Test public void aSentence() {
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(10_000, "500 300 m");
        assertEquals(3500, announcer.spoken);
    }

    @Test public void aToneAndThenTheSentence() {
        add(Sound.AHEAD, new Camera(300, 15), true);
        heard(10_000, "0 AHEAD", "1200 290 m");
    }

    @Test public void onlyATone() {
        add(Sound.PASSED, null, false);
        add(Sound.ENTERED, null, true);
        heard(10_000, "0 PASSED", "700 ENTERED");
    }

    @Test public void onlyASentence() {
        phone.muted = true;
        add(null, new Camera(300, 15), true);
        heard(10_000);
    }

    @Test public void waitsForWhoeverSpeaks() {
        phone.speaksFrom = 0;
        phone.speaksTo = 3000;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "3500 255 m");
    }

    @Test public void isMadeAnewWhenItIsWrongByThen() {
        // Somebody begins while it is being made.
        phone.speaksFrom = 100;
        phone.speaksTo = 4000;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "4500 240 m");
    }

    @Test public void leavesRoomForTheNextTurn() {
        phone.next = 4000;
        phone.speaksFrom = 4000;
        phone.speaksTo = 7000;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "7500 195 m");
    }

    @Test public void aToneWhenThereIsNoRoomForASentence() {
        phone.next = 11_000;
        phone.lasts = 12_000;
        add(Sound.AHEAD, new Camera(300, 15), false);
        phone.run(12_000);
        assertEquals("the tone is short enough", "10050 AHEAD", phone.heard.get(0));
        assertEquals(1, phone.heard.size());
    }

    @Test public void nothingOnceItIsPassed() {
        phone.speaksFrom = 0;
        phone.speaksTo = 6000;
        add(Sound.AHEAD, new Camera(80, 15), false);
        heard(15_000);
    }

    @Test public void aToneWhenItIsTooCloseForASentence() {
        add(Sound.AHEAD, new Camera(39, 15), false);
        heard(5000, "0 AHEAD");
    }

    @Test public void aToneWithoutAVoice() {
        phone.muted = true;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(5000, "0 AHEAD");
    }

    @Test public void aToneWhenTheSentenceCannotBeMade() {
        phone.broken = true;
        add(Sound.ENFORCEMENT, new Camera(300, 15), false);
        heard(5000, "500 ENFORCEMENT");
    }

    @Test public void aToneWhenNothingComesOfIt() {
        phone.makes = 60_000;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(10_000, "4000 AHEAD");
        // It comes when nobody waits for it any more.
        phone.run(61_000);
        assertEquals(1, phone.heard.size());
    }

    @Test public void aToneWhenMapsNeverBegins() {
        phone.silent = true;
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(10_000, "3500 AHEAD");
    }

    @Test public void noSecondToneWithBoth() {
        phone.muted = true;
        add(Sound.AHEAD, new Camera(300, 15), true);
        heard(5000, "0 AHEAD");
    }

    @Test public void oneAfterTheOther() {
        add(Sound.PASSED, new Camera(3000, 0), false);
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "500 3000 m", "4000 248 m");
    }

    /** Maps has sounded its own tone, and somebody speaks for longer than a tone would wait. */
    @Test public void theSecondOfTwoCloseTogetherIsNotLost() {
        phone.lasts = 4500;
        add(Sound.ENFORCEMENT, new Camera(300, 15), true);
        add(Sound.AHEAD, new Camera(330, 15) { @Override boolean lasts() { return true; } }, true);
        heard(20_000, "0 ENFORCEMENT", "1200 290 m", "5700 AHEAD", "6900 234 m");
    }

    @Test public void theCardComesWithTheFirstSound() {
        phone.lasts = 4500;
        add(Sound.ENFORCEMENT, new Camera(300, 15), true);
        add(Sound.AHEAD, new Camera(330, 15) { @Override boolean lasts() { return true; } }, true);
        phone.run(20_000);
        assertEquals("not while the one before is spoken of", Arrays.asList("0 300", "5700 330"), cards);
    }

    @Test public void theCardComesWithTheVoiceAlone() {
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "500 300 m");
        assertEquals(Arrays.asList("500 300"), cards);
    }

    @Test public void itIsKnownHowLongASentenceTakes() {
        phone.makes = 900;
        add(Sound.AHEAD, new Camera(300, 15), false);
        add(Sound.AHEAD, new Camera(600, 15), false);
        phone.run(20_000);
        assertEquals(750, announcer.making, 30);
    }

    @Test public void aSentenceWithoutAToneWaitsAsLong() {
        phone.speaksFrom = 0;
        phone.speaksTo = 6000;
        add(null, new Camera(300, 15), true);
        heard(15_000, "6500 210 m");
    }

    @Test public void aReminderWaitsForWhatIsAhead() {
        phone.speaksFrom = 0;
        phone.speaksTo = 1000;
        add(null, new Camera(3000, 0) { @Override boolean waits() { return true; } }, false);
        phone.run(500);
        add(Sound.AHEAD, new Camera(300, 15), false);
        heard(15_000, "1500 285 m", "5000 3000 m");
    }

    @Test public void theNextZoneSaysItAll() {
        phone.speaksFrom = 0;
        phone.speaksTo = 1000;
        add(Sound.PASSED, new Camera(3000, 0), false);
        phone.run(500);
        announcer.drop(Sound.PASSED);
        add(Sound.ENTERED, new Camera(2000, 0), false);
        heard(15_000, "1500 2000 m");
    }

    @Test public void clearedMeansNothingMore() {
        add(Sound.AHEAD, new Camera(300, 15), false);
        add(Sound.AHEAD, new Camera(600, 15), false);
        phone.run(800);
        announcer.clear();
        assertTrue(announcer.isEmpty());
        assertTrue(phone.open.isEmpty());
        phone.run(10_000);
        assertEquals(1, phone.heard.size());
    }
}
