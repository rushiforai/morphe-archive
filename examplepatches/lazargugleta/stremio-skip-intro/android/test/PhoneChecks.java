package io.github.osamudazai666.skipintro;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Random;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

/** Run with assertions enabled. No Android device or network is needed. */
public final class PhoneChecks {
    public static void main(String[] args) throws Exception {
        Lookup.Times times = new Lookup.Times();
        times.durationMs = 200000;
        assert times.target(times.typeAt(12000, 200000)) == -1;

        times.introStartMs = 10000;
        times.introEndMs = 40000;
        times.outroStartMs = 160000;
        times.outroEndMs = 190000;
        assert times.target(times.typeAt(9999, 200000)) == -1;
        assert times.target(times.typeAt(10000, 200000)) == 40000;
        assert times.target(times.typeAt(39500, 200000)) == -1;
        assert times.target(times.typeAt(170000, 200000)) == 190000; // Leave the scene after the credits.
        assert times.target(times.typeAt(190001, 200000)) == -1;
        assert times.target(times.typeAt(12000, 0)) == -1;
        assert times.target(times.typeAt(12000, 204000)) == -1;
        times.outroEndMs = 201000;
        assert times.target(times.typeAt(170000, 200000)) == -1;

        // An opening without an end stops at the next chapter. Never guess the end of a lone intro.
        String header = "1a45dfa38018538067ff1043a770ff45b9ff";
        String opening = "b68c91810080878585496e74726f";
        String story = "b687918504a817c800"; // 20 s
        String credits = "b692918510c388d0008089858743726564697473"; // 72 s
        HexFormat hex = HexFormat.of();
        Chapters parsed = Chapters.parse(hex.parseHex(header + opening + story + credits));
        assert parsed.starts().equals(List.of(0.0, 20.0, 72.0));
        List<Lookup.Segment> named = parsed.named(90);
        assert named.size() == 2;
        assert named.get(0).type.equals("intro") && named.get(0).end == 20;
        assert named.get(1).type.equals("outro") && named.get(1).start == 72 && named.get(1).end == 90;
        assert Chapters.parse(hex.parseHex(header + opening)).named(90).isEmpty();
        assert Chapters.parse(hex.parseHex(header + "45b9ff".repeat(10000) + opening)).starts().isEmpty();
        assert Chapters.parse(hex.parseHex(header + "b68c9100")).starts().isEmpty();

        for (String row : Files.readAllLines(Path.of("../test/chapter-names.tsv"))) {
            String[] fields = row.split("\t");
            assert "intro".equals(Chapters.typeOf(fields[1])) : row;
            assert "recap".equals(Chapters.typeOf(fields[2])) : row;
            assert "outro".equals(Chapters.typeOf(fields[3])) : row;
            assert "preview".equals(Chapters.typeOf(fields[4])) : row;
        }
        assert Chapters.typeOf("Opening the door") == null;
        List<Lookup.Segment> segments = List.of(
            new Lookup.Segment("recap", 0, 15, "Chapter", 1),
            new Lookup.Segment("intro", 32, 60, "Chapter", 1),
            new Lookup.Segment("outro", 140, 195, "Chapter", 1),
            new Lookup.Segment("preview", 170, 185, "Chapter", 1));
        Lookup.Times cues = Lookup.toTimes(Lookup.merge(List.of(segments), 200), 200000);
        assert cues.target(cues.typeAt(10000, 200000)) == 15000;
        assert "Skip Recap".equals(SegmentActions.label(cues.typeAt(10000, 200000)));
        assert cues.target(cues.typeAt(40000, 200000)) == 60000;
        assert cues.target(cues.typeAt(160000, 200000)) == 170000;
        assert cues.target(cues.typeAt(172000, 200000)) == 185000;
        assert "Skip Preview".equals(SegmentActions.label(cues.typeAt(172000, 200000)));
        checkMisfiledIntro();
        checkPauses();
        checkComparison();
        checkActions(cues);
    }

    /** House of Cards S4E12: the opening is filed as credits, next to an intro of another release. */
    private static void checkMisfiledIntro() {
        List<Double> chapters = List.of(0.0, 98.307, 435.268, 1174.965, 1656.238, 2356.938, 2627.5);
        for (int votes : new int[] {1, 2}) {
            var intro = Lookup.merge(List.of(Chapters.align(List.of(
                new Lookup.Segment("intro", 62.3, 159.5, "TheIntroDB", votes),
                new Lookup.Segment("outro", 0, 102.019, "TheIntroDB", 1),
                new Lookup.Segment("outro", 2633.543, 2768.566, "TheIntroDB", 11)), chapters, 2768.566)), 2768.566).get("intro");
            assert intro.start == (votes == 1 ? 0 : 62.3) && intro.end == (votes == 1 ? 98.307 : 159.5);
        }
    }

    private static void checkActions(Lookup.Times cues) {
        SegmentActions actions = new SegmentActions();
        int intro = cues.typeAt(40000, 200000);
        int credits = cues.typeAt(160000, 200000);
        Lookup.Times inferred = new Lookup.Times(cues);
        inferred.matchedIntro = inferred.matchedCredits = true;
        assert !actions.automatic(intro, inferred, 200000) && SegmentActions.enabled(intro);
        List<Lookup.Segment> adjacent = List.of(
            new Lookup.Segment("recap", 0, 15, "Chapter", 1),
            new Lookup.Segment("intro", 15, 60, "Chapter", 1));
        var segments = Lookup.merge(List.of(adjacent), 200);
        assert Lookup.toTimes(segments, 200000).introStartMs == 0;
        SegmentActions.configure("Auto,Off,Auto,Button");
        Lookup.Times split = Lookup.toTimes(segments, 200000);
        assert split.introStartMs == 15000 && split.recapEndMs == 15000;
        assert !SegmentActions.enabled(split.typeAt(12000, 200000));
        assert actions.automatic(split.typeAt(16000, 200000), split, 200000);
        assert !actions.automatic(cues.typeAt(172000, 200000), cues, 200000);
        assert actions.automatic(intro, new Lookup.Times(inferred), 200000);
        assert actions.automatic(credits, inferred, 200000);
        inferred.outroEndMs = 195000;
        assert actions.automatic(credits, inferred, 200000);
        assert !actions.automatic(credits, inferred, 199999);
        actions.skipped(intro, 34500, 60000, 200000, 1000);
        assert actions.undoAt(60000, 1000) == 34500;
        actions.clearUndo();
        assert !actions.automatic(intro, inferred, 200000);
        assert actions.automatic(credits, inferred, 200000);
        actions.skipped(intro, 34500, 60000, 200000, 1000);
        assert actions.undoAt(69500, 5999) == 34500;
        assert actions.undoAt(69500, 6000) == -1;
        actions.skipped(intro, 35000, 60000, 200000, 10000);
        assert actions.undoAt(160000, 11000) == -1;
        assert actions.undoAt(61000, 11500) == -1;
        actions.skipped(intro, 35000, 60000, 200000, 12000);
        actions.clearUndo();
        assert actions.undoAt(60100, 12100) == -1;
        SegmentActions atEnd = new SegmentActions();
        atEnd.skipped(credits, 170000, 200000, 200000, 17000);
        assert atEnd.undoAt(200000, 17200) == -1;
        assert !actions.automatic(intro, cues, 200000);
        assert actions.automatic(credits, cues, 200000);
        assert new SegmentActions().automatic(intro, inferred, 200000);
        SegmentActions.configure("Off,Off,Off,Off");
        assert SegmentActions.allOff();
        assert !new SegmentActions().automatic(intro, inferred, 200000);
        SegmentActions.configure("invalid,Auto,Button,Button");
        assert SegmentActions.allOff();
        SegmentActions.configure("Button,Button,Button,Button");
    }

    private static void checkPauses() {
        AudioMatch.Window window = new AudioMatch.Window(7500, 3100, false);
        short[] pcm = new short[3100 * 8];
        Arrays.fill(pcm, (short) 4000);
        Arrays.fill(pcm, 1600 * 8, 1940 * 8, (short) 0);
        window.add(pcm, pcm.length, 7500000, 8000, 1);
        assert window.quietEnd(10000) == 9320; // 120 ms before the speech resumes.
        AudioMatch.Window shortGap = new AudioMatch.Window(7500, 3100, false);
        pcm[1600 * 8] = 4000;
        shortGap.add(pcm, pcm.length, 7500000, 8000, 1);
        assert shortGap.quietEnd(10000) == 10000;

        AudioMatch.Window missing = new AudioMatch.Window(7500, 3100, false);
        missing.add(pcm, pcm.length, Long.MIN_VALUE, 8000, 1);
        missing.add(pcm, 1400 * 8, 7500000, 8000, 1);
        missing.add(pcm, 1100 * 8, 9500000, 8000, 1);
        assert missing.quietEnd(10000) == 10000; // Missing packets are not silence.

        for (int channels : new int[] {2, 6}) {
            short[] multi = new short[pcm.length * channels];
            for (int i = 0; i < multi.length; i += channels) {
                if (channels == 2) {
                    multi[i] = -4000;
                    multi[i + 1] = 4000;
                } else multi[i + 2] = 4000;
            }
            AudioMatch.Window speech = new AudioMatch.Window(7500, 3100, false);
            speech.add(multi, multi.length, 7500000, 8000, channels);
            assert speech.quietEnd(10000) == 10000;
        }
    }

    // Non-musical test signal with changing frequency and amplitude.
    private static byte[] print(int offset, int seed) {
        int ms = offset + 17000;
        short[] pcm = new short[16000 * 8];
        Random random = new Random(seed);
        for (int i = 0; i < pcm.length; i += 800) {
            int run = 1 + random.nextInt(10);
            int level = 500 + random.nextInt(12000);
            for (int j = 0; j < 800; j++) pcm[i + j] = (short) (j / run % 2 == 0 ? level : -level);
        }
        AudioMatch.Window window = new AudioMatch.Window(0, ms, true);
        window.add(pcm, pcm.length, offset * 1000L, 8000, 1);
        return window.fingerprint();
    }

    private static AudioHistory history(Path cache, String id) {
        PlayerInfo player = new PlayerInfo();
        player.videoId = id;
        return AudioHistory.forVideo(cache.toFile(), VideoId.parse(player));
    }

    private static void checkComparison() throws Exception {
        byte[] first = print(0, 1), second = print(3000, 1);
        AudioMatch match = AudioMatch.compare(second, first);
        assert match != null && match.startMs == 3000 && match.endMs == 19000;
        assert AudioMatch.compare(second, Arrays.copyOf(first, first.length - 3)) == null;
        assert AudioMatch.compare(second, Arrays.copyOf(first, first.length - 1)) == null;
        assert AudioMatch.compare(second, print(3000, 9)) == null;
        byte[] tone = new byte[first.length];
        assert AudioMatch.compare(tone, tone) == null;
        Arrays.fill(tone, (byte) 40);
        assert AudioMatch.compare(tone, tone) == null;
        // The nearer pause starts at the real match boundary, after the 200 ms safety margin.
        AudioMatch.Window end = new AudioMatch.Window(0, 19600, false);
        short[] pcm = new short[3100 * 8];
        Arrays.fill(pcm, (short) 4200);
        Arrays.fill(pcm, 700 * 8, 1200 * 8, (short) 0);
        Arrays.fill(pcm, 2500 * 8, pcm.length, (short) 0);
        end.add(pcm, pcm.length, 16500000, 8000, 1);
        assert match.target(end, true) == 18800;
        assert match.target(end, false) == 18800;

        Path cache = Files.createTempDirectory("skip-intro-test");
        Path folder = cache.resolve("skip-intro-fingerprints-v1");
        try {
            assert history(cache, "tt1234567") == null;
            assert history(cache, "tt1234567:0:1") == null;
            assert history(cache, "local") == null;
            AudioHistory a = history(cache, "tt1234567:1:1");
            assert a.remember(true, first) == null;
            assert a.remember(true, first) == null; // Replaying the same episode is not evidence.
            assert history(cache, "tt1234567:2:2").remember(true, second) == null;
            assert history(cache, "tt9999999:1:2").remember(true, second) == null;
            AudioHistory b = history(cache, "tt1234567:1:2");
            assert b.remember(false, second) == null; // Keep opening and ending separate.
            AudioMatch single = b.remember(true, second);
            assert single.endMs == 19000 && !single.confirmed;
            assert !b.remember(true, second).confirmed; // A replay does not confirm it.
            AudioMatch pair = history(cache, "tt1234567:1:3").remember(true, first);
            assert pair.confirmed && pair.startMs == 0 && pair.endMs == 16000;
            try (var records = Files.list(folder)) {
                for (Path record : records.toList()) {
                    assert !record.toString().contains("tt1234567");
                    Files.setLastModifiedTime(record, FileTime.fromMillis(1));
                }
            }
            assert b.remember(true, second) == null;
            Files.write(folder.resolve("bad"), new byte[5410]);
            for (int i = 0; i < 35; i++) history(cache, "tmdb:" + (i + 1) + ":1:1").remember(true, first);
            assert !Files.exists(folder.resolve("bad"));
            try (var records = Files.list(folder)) {
                assert records.count() == 32;
            }
            Thread.currentThread().interrupt();
            try {
                AudioMatch.compare(second, first);
                throw new AssertionError("Missed cancellation");
            } catch (InterruptedException expected) {
                Thread.interrupted();
            }
        } finally {
            if (Files.isDirectory(folder)) {
                try (var records = Files.list(folder)) {
                    for (Path record : records.toList()) Files.delete(record);
                }
                Files.delete(folder);
            }
            Files.delete(cache);
        }
    }
}
