package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * spec/automix/apple-cases.json against AppleAnalysis (apple-analysis.md rules 4 and 5), built the
 * way the extension's scripts/apple_analysis_tests.mjs builds them; then rule 3's envelope on clicks.
 */
@SuppressWarnings("unchecked")
public class AppleAnalysisTest {

    private static Map<String, Object> cases() throws Exception {
        File f = new File(specDir(), "automix/apple-cases.json");
        return (Map<String, Object>) Json.parse(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
    }

    private static double[] beatList(Map<String, Object> b) {
        int count = (int) Json.num(b, "count");
        double start = Json.num(b, "startMs"), step = Json.num(b, "stepMs");
        // (then: the tempo moves after count beats, to then.stepMs for then.count more)
        Map<String, Object> then = b.get("then") instanceof Map ? (Map<String, Object>) b.get("then") : null;
        int more = then == null ? 0 : (int) Json.num(then, "count");
        double[] out = new double[count + more];
        for (int i = 0; i < count; i++) out[i] = start + i * step;
        for (int i = 1; i <= more; i++) out[count - 1 + i] = out[count - 1] + i * Json.num(then, "stepMs");
        return out;
    }

    private static double[] barList(double[] beats, Map<String, Object> bars) {
        int every = (int) Json.num(bars, "every"), from = (int) Json.num(bars, "fromBeat");
        double plus = Json.num(bars, "plusMs");
        List<Double> out = new ArrayList<>();
        for (int i = 0; i < beats.length; i++) if (i >= from && (i - from) % every == 0) out.add(beats[i] + plus);
        double[] a = new double[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    private static AppleAnalysis.Envelope envelope(double[] beatsMs, List<Object> pulses, double durationSec) {
        float[] values = new float[(int) Math.round(durationSec / 0.01)];
        for (Object o : pulses) {
            Map<String, Object> p = (Map<String, Object>) o;
            double from = Json.num(p, "from"), to = Json.num(p, "to"), lag = Json.num(p, "lagMs") / 1000, value = Json.num(p, "value");
            for (double ms : beatsMs) {
                double t = ms / 1000;
                if (t < from || t >= to) continue;
                long i = Math.round((t + lag) / 0.01);
                if (i >= 0 && i < values.length && value > values[(int) i]) values[(int) i] = (float) value;
            }
        }
        AppleAnalysis.Envelope e = new AppleAnalysis.Envelope();
        e.start = 0;
        e.step = 0.01;
        e.values = values;
        return e;
    }

    private static boolean near(Double got, Double want, double tol) {
        if (got == null || want == null) return got == want;
        return Math.abs(got - want) <= tol;
    }

    @Test
    public void offsetCases() throws Exception {
        List<String> fails = new ArrayList<>();
        int n = 0;
        for (Object o : (List<Object>) cases().get("offset")) {
            Map<String, Object> c = (Map<String, Object>) o, e = (Map<String, Object>) c.get("expect");
            String name = (String) c.get("name");
            double[] beats = beatList((Map<String, Object>) c.get("beats"));
            AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
            attrs.beatsMs = beats;
            double dur = Json.num(c, "durationSec");
            AppleAnalysis.Check r = AppleAnalysis.checkOffset(attrs, envelope(beats, (List<Object>) c.get("pulses"), dur), dur, Json.num(c, "appleDurationSec"));
            if (r.ok != Boolean.TRUE.equals(e.get("ok"))) fails.add(name + ": ok " + r.ok + " (" + r.why + ")");
            if (e.containsKey("why") && !e.get("why").equals(r.why)) fails.add(name + ": why '" + r.why + "', expected '" + e.get("why") + "'");
            if (e.containsKey("whyStartsWith") && (r.why == null || !r.why.startsWith((String) e.get("whyStartsWith"))))
                fails.add(name + ": why '" + r.why + "'");
            if (e.containsKey("offsetSec") && !near(r.offsetSec, Json.num(e, "offsetSec"), 0.006))
                fails.add(name + ": offset " + r.offsetSec + ", expected " + e.get("offsetSec"));
            n++;
        }
        assertEquals(7, n);
        assertTrue(String.join("\n", fails), fails.isEmpty());
    }

    @Test
    public void mapCases() throws Exception {
        List<String> fails = new ArrayList<>();
        int n = 0;
        for (Object o : (List<Object>) cases().get("map")) {
            Map<String, Object> c = (Map<String, Object>) o, e = (Map<String, Object>) c.get("expect");
            String name = (String) c.get("name");
            double[] beats = beatList((Map<String, Object>) c.get("beats"));
            AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
            attrs.beatsMs = beats;
            attrs.barsMs = barList(beats, (Map<String, Object>) c.get("bars"));
            Map<String, Object> key = (Map<String, Object>) c.get("key");
            attrs.tonic = (String) key.get("tonic");
            attrs.mode = (String) key.get("mode");
            Analysis a = new Analysis();
            assertTrue(name, AppleAnalysis.into(a, attrs, Json.num(c, "offsetSec"), Json.num(c, "durationSec"), Collections.emptyList()));
            for (Map.Entry<String, Object> x : e.entrySet()) {
                Object got = field(a, x.getKey());
                Object want = x.getValue();
                boolean ok = want instanceof Number
                        ? got instanceof Number && near(((Number) got).doubleValue(), ((Number) want).doubleValue(), 1e-6 * Math.max(1, Math.abs(((Number) want).doubleValue())) + 1e-9)
                        : want == null ? got == null : want.equals(got);
                if (!ok) fails.add(name + ": " + x.getKey() + " " + got + ", expected " + want);
            }
            n++;
        }
        assertEquals(6, n);
        assertTrue(String.join("\n", fails), fails.isEmpty());
    }

    /** A merge case's made-up analysis (rule 5.8): only the fields the cases name. */
    private static Analysis mergeSide(Map<String, Object> m) {
        Analysis a = new Analysis();
        a.bpm = Json.num(m, "bpm");
        a.keyName = (String) m.get("keyName");
        if (m.get("camelot") instanceof Map) {
            Map<String, Object> c = (Map<String, Object>) m.get("camelot");
            a.camelotNum = (int) Json.num(c, "num");
            a.camelotLetter = ((String) c.get("letter")).charAt(0);
        }
        if (m.get("keyConfidence") instanceof Number) a.keyConfidence = Json.num(m, "keyConfidence");
        if (m.get("headBeats") instanceof Map) {
            a.headBeats = new Analysis.BeatSide();
            a.headBeats.bpm = Json.num((Map<String, Object>) m.get("headBeats"), "bpm");
        }
        if (m.get("tailBeats") instanceof Map) {
            a.tailBeats = new Analysis.BeatSide();
            a.tailBeats.bpm = Json.num((Map<String, Object>) m.get("tailBeats"), "bpm");
        }
        if (m.get("tailGrid") instanceof Map) {
            a.tailGrid = new Analysis.LocalGrid();
            a.tailGrid.bpm = Json.num((Map<String, Object>) m.get("tailGrid"), "bpm");
        } else a.tailGrid = null;
        // no vocal activity from Apple: no vocal windows (rule 5.5)
        a.vocals = new ArrayList<>();
        if (m.get("vocals") instanceof List)
            for (Object o : (List<Object>) m.get("vocals")) {
                Map<String, Object> v = (Map<String, Object>) o;
                Analysis.VocalWindow w = new Analysis.VocalWindow();
                w.startSec = Json.num(v, "startSec");
                w.fps = Json.num(v, "fps");
                double[] curve = Json.nums(v.get("curve"));
                w.curve = new float[curve.length];
                for (int i = 0; i < curve.length; i++) w.curve[i] = (float) curve[i];
                a.vocals.add(w);
            }
        return a;
    }

    /** Rule 5.8: which models still run, and Apple's fields over ours (apple-cases.json "merge"). */
    @Test
    public void mergeCases() throws Exception {
        Map<String, Object> all = cases();
        List<String> fails = new ArrayList<>();
        int n = 0;
        for (Object o : (List<Object>) all.get("merge")) {
            Map<String, Object> c = (Map<String, Object>) o, e = (Map<String, Object>) c.get("expect");
            String name = (String) c.get("name");
            Analysis ours = mergeSide((Map<String, Object>) all.get("ours-short".equals(c.get("ours")) ? "mergeOursShort" : "mergeOurs"));
            // production's shape for a song of 59 s or less: its end beat track is its opening's (audit of 15fd97f)
            if ("ours-short".equals(c.get("ours"))) ours.tailBeats = ours.headBeats;
            Analysis apple = mergeSide((Map<String, Object>) c.get("apple"));
            boolean[] miss = AppleAnalysis.missing(apple, Json.num(c, "durationSec"));
            Map<String, Object> want = (Map<String, Object>) e.get("missing");
            if (miss[0] != Boolean.TRUE.equals(want.get("beats")) || miss[1] != Boolean.TRUE.equals(want.get("vocals")))
                fails.add(name + ": models that run beats " + miss[0] + ", vocals " + miss[1]);
            AppleAnalysis.merge(ours, apple, Json.num(c, "durationSec"));
            for (Map.Entry<String, Object> x : ((Map<String, Object>) e.get("fields")).entrySet()) {
                Object got;
                switch (x.getKey()) {
                    case "bpm": got = apple.bpm; break;
                    case "keyName": got = apple.keyName; break;
                    case "camelot": got = apple.camelotNum > 0 ? apple.camelotNum + String.valueOf(apple.camelotLetter) : null; break;
                    case "keyConfidence": got = apple.keyName == null ? null : apple.keyConfidence; break;
                    case "tailBeatsBpm": got = apple.tailBeats == null ? null : apple.tailBeats.bpm; break;
                    case "vocal0": got = apple.vocals.isEmpty() ? null : (double) apple.vocals.get(0).curve[0]; break;
                    default: throw new AssertionError("no field " + x.getKey());
                }
                Object w = x.getValue();
                boolean ok = w instanceof Number ? got instanceof Number && near(((Number) got).doubleValue(), ((Number) w).doubleValue(), 1e-6)
                        : w == null ? got == null : w.equals(got);
                if (!ok) fails.add(name + ": " + x.getKey() + " " + got + ", expected " + w);
            }
            n++;
        }
        assertEquals(5, n);
        assertTrue(String.join("\n", fails), fails.isEmpty());
    }

    /** The case's field names on our analysis; no key reads as null (the schema's null). */
    private static Object field(Analysis a, String k) {
        switch (k) {
            // no grid (rule 5.1's 0.6 floor): bpm NaN, the grid's fields none
            case "bpm": return Double.isNaN(a.bpm) ? null : a.bpm;
            case "beatIntervalSec": return Double.isNaN(a.bpm) ? null : a.beatIntervalSec;
            case "firstDownbeatSec": return Double.isNaN(a.bpm) ? null : a.firstDownbeatSec;
            case "gridConfidence": return Double.isNaN(a.bpm) ? null : a.gridConfidence;
            case "tailGridBpm": return a.tailGrid == null ? null : a.tailGrid.bpm;
            case "headBeatsFirst": return a.headBeats == null || a.headBeats.beats.length == 0 ? null : a.headBeats.beats[0];
            case "headBeatsDownbeatsFirst": return a.headBeats == null || a.headBeats.downbeats.length == 0 ? null : a.headBeats.downbeats[0];
            case "headBeatsConfidence": return a.headBeats == null ? null : a.headBeats.confidence;
            case "tailBeats": return a.tailBeats != null;
            case "keyName": return a.keyName;
            case "camelot": return a.camelotNum > 0 ? a.camelotNum + String.valueOf(a.camelotLetter) : null;
            case "keyConfidence": return a.keyName == null ? null : a.keyConfidence;
            default: throw new AssertionError("no field " + k);
        }
    }

    @Test
    public void vocalCases() throws Exception {
        int n = 0;
        for (Object o : (List<Object>) cases().get("vocals")) {
            Map<String, Object> c = (Map<String, Object>) o, e = (Map<String, Object>) c.get("expect"), w = (Map<String, Object>) c.get("window");
            String name = (String) c.get("name");
            AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
            attrs.vocals = new ArrayList<>();
            for (Object s : (List<Object>) c.get("spans")) {
                Map<String, Object> m = (Map<String, Object>) s;
                AppleAnalysis.Span sp = new AppleAnalysis.Span();
                sp.startMs = Json.num(m, "startInMilliseconds");
                sp.endMs = Json.num(m, "endInMilliseconds");
                sp.strength = (String) m.get("strength");
                attrs.vocals.add(sp);
            }
            double start = Json.num(w, "startSec");
            List<Analysis.VocalWindow> got = AppleAnalysis.vocals(attrs, Json.num(c, "offsetSec"),
                    Collections.singletonList(new double[]{start, Json.num(w, "lengthSec")}));
            assertEquals(name, 1, got.size());
            Analysis.VocalWindow v = got.get(0);
            assertEquals(name + ": fps", Json.num(e, "fps"), v.fps, 0);
            assertEquals(name + ": length", (int) Json.num(e, "length"), v.curve.length);
            for (Object p : (List<Object>) e.get("at")) {
                double[] at = Json.nums(p);
                assertEquals(name + ": at " + at[0] + " s", at[1], v.curve[(int) Math.round((at[0] - start) * v.fps)], 1e-6);
            }
            n++;
        }
        assertEquals(1, n);
    }

    /** Rule 3 on a click every half second: Apple's times on it as they are, and found again moved by 150 ms. */
    @Test
    public void envelopeOnClicks() {
        int sr = AppleAnalysis.ENV_RATE;
        double dur = 120;
        double[] beatsMs = new double[240];
        for (int i = 0; i < beatsMs.length; i++) beatsMs[i] = 250 + i * 500;
        AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
        attrs.beatsMs = beatsMs;
        for (double shift : new double[]{0, 0.15}) {
            float[] mono = new float[(int) (dur * sr)];
            for (double ms : beatsMs) {
                int at = (int) Math.round((ms / 1000 + shift) * sr);
                for (int k = 0; k < 40 && at + k < mono.length; k++) mono[at + k] = (float) (0.8 * Math.exp(-k / 8.0));
            }
            AppleAnalysis.Envelope env = AppleAnalysis.onsetEnvelope(mono, mono.length, sr);
            AppleAnalysis.Check c = AppleAnalysis.checkOffset(attrs, env, dur, dur);
            assertTrue("shift " + shift + ": " + c.why, c.ok);
            assertEquals("shift " + shift + ": " + c.why, shift, c.offsetSec, 0.02);
            assertEquals(shift == 0 ? "on Apple's times" : "moved", c.why);
        }
    }

    /** Rule 6: an +apple2 analysis is kept when both its grids are 0.6 or more, else redone (+apple3). */
    @Test
    public void anApple2AnalysisIsKeptOnlyWithBothGridsAtTheFloor() {
        Analysis a = new Analysis();
        a.analysisVersion = "ayham.4+apple2";
        a.gridConfidence = 0.9;
        a.tailGrid = new Analysis.LocalGrid();
        a.tailGrid.gridConfidence = 0.8;
        assertTrue(AppleAnalysis.keptApple2(a));
        a.tailGrid = null;
        assertTrue(AppleAnalysis.keptApple2(a));
        a.gridConfidence = 0.14;   // I Like To Move It's whole-song grid
        assertFalse(AppleAnalysis.keptApple2(a));
        a.gridConfidence = 0.9;
        a.tailGrid = new Analysis.LocalGrid();
        a.tailGrid.gridConfidence = 0.5;
        assertFalse(AppleAnalysis.keptApple2(a));
        a.tailGrid.gridConfidence = 0.8;
        a.analysisVersion = "ayham.4+apple1";
        assertFalse(AppleAnalysis.keptApple2(a));
    }

    @Test
    public void appleRecordRoundTrips() {
        Analysis a = new Analysis();
        a.fileKey = "abc";
        a.durationSec = 200;
        a.analysisVersion = AppleAnalysis.VERSION;
        a.appleAnalysis = new Analysis.AppleRef();
        a.appleAnalysis.id = "1433976958";
        a.appleAnalysis.offsetSec = 0.12;
        a.appleAnalysis.why = "moved";
        Analysis b = Analysis.fromJson((Map<String, Object>) Json.parse(Json.write(a.toJson())));
        assertNotNull(b.appleAnalysis);
        assertEquals("1433976958", b.appleAnalysis.id);
        assertEquals(0.12, b.appleAnalysis.offsetSec, 1e-12);
        assertEquals("moved", b.appleAnalysis.why);
        assertEquals("ayham.4+apple3", b.analysisVersion);   // (stays ayham.4: analysis-cases.md "A beat window kept" rule 3)
        Analysis ours = new Analysis();
        ours.fileKey = "x";
        assertFalse(Json.write(ours.toJson()).contains("appleAnalysis"));
        assertNull(Analysis.fromJson((Map<String, Object>) Json.parse(Json.write(ours.toJson()))).appleAnalysis);
    }

    /** Rule 7's log line never carries a link. */
    @Test
    public void reasonsCarryNoLinks() {
        assertEquals("status 404", AppleAnalysis.reason(new IllegalStateException("http 404 for https://example.invalid/v1/x")));
        String r = AppleAnalysis.reason(new java.io.IOException("Unable to resolve host \"amp-api.music.apple.com\" via https://x"));
        assertFalse(r.contains("http") || r.contains("://"));
        assertEquals("no web player token", AppleAnalysis.reason(new IllegalStateException("no web player token")));
    }

    /** Rule 2's attributes as amp-api's audio-analysis gives them. */
    @Test
    public void attrsReadAppleShapedJson() {
        Map<String, Object> m = (Map<String, Object>) Json.parse("{\"beats\":{\"beatsInMilliseconds\":[480.5,980,1480],"
                + "\"barsInMilliseconds\":[480.5]},\"key\":{\"main\":{\"tonic\":\"F#\",\"mode\":\"minor\"},\"alternatives\":[]},"
                + "\"vocalActivity\":[{\"startInMilliseconds\":1000,\"endInMilliseconds\":5000,\"strength\":\"high\"},"
                + "{\"startInMilliseconds\":7000,\"endInMilliseconds\":9000}],\"bpm\":{\"main\":122.1}}");
        AppleAnalysis.Attrs a = AppleAnalysis.Attrs.of(m);
        assertEquals(3, a.beatsMs.length);
        assertEquals(480.5, a.beatsMs[0], 1e-9);
        assertEquals(1, a.barsMs.length);
        assertEquals("F#", a.tonic);
        assertEquals("minor", a.mode);
        assertEquals(2, a.vocals.size());
        assertEquals(1000, a.vocals.get(0).startMs, 0);
        assertEquals(5000, a.vocals.get(0).endMs, 0);
        assertEquals("high", a.vocals.get(0).strength);
        assertNull(a.vocals.get(1).strength);
        assertTrue(a.raw.containsKey("bpm"));
        AppleAnalysis.Attrs none = AppleAnalysis.Attrs.of((Map<String, Object>) Json.parse("{}"));
        assertEquals(0, none.beatsMs.length);
        assertNull(none.tonic);
        assertNull(none.vocals);
    }

    /** A silent copy scores 0 at every lag: refused, not "moved" by half a beat. */
    @Test
    public void silentCopyIsRefused() {
        double[] beatsMs = new double[240];
        for (int i = 0; i < beatsMs.length; i++) beatsMs[i] = 250 + i * 500;
        AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
        attrs.beatsMs = beatsMs;
        AppleAnalysis.Envelope env = new AppleAnalysis.Envelope();
        env.start = 0;
        env.step = 0.01;
        env.values = new float[12000];
        AppleAnalysis.Check c = AppleAnalysis.checkOffset(attrs, env, 120, 120);
        assertFalse(c.ok);
        assertEquals("our copy has no onsets", c.why);
    }

    /** Rule 5.2: a bar just outside the window is not moved onto its edge beat (audit 2026-11-28). */
    @Test
    public void barOutsideTheWindowIsNoDownbeat() {
        double[] beats = new double[40];
        for (int i = 0; i < beats.length; i++) beats[i] = i * 0.5;
        // the window ends at 10.2 s: its last beat is 10.0, the bar at 10.4 is 0.4 s (over half a beat) from it
        Analysis.BeatSide s = AppleAnalysis.track(beats, new double[]{0, 2, 4, 6, 8, 10.4}, 0, 10.2);
        assertNotNull(s);
        assertEquals("[0.0, 2.0, 4.0, 6.0, 8.0]", java.util.Arrays.toString(s.downbeats));
        // within half a beat it still moves onto the beat
        s = AppleAnalysis.track(beats, new double[]{0, 2.2, 10.1}, 0, 10.2);
        assertEquals("[0.0, 2.0, 10.0]", java.util.Arrays.toString(s.downbeats));
    }

    /** No length from Apple: the length rule is left out, not failed on a length of 0. */
    @Test
    public void unknownAppleLengthSkipsTheLengthRule() throws Exception {
        Fake f = fake();
        f.search = "{\"results\":{\"songs\":{\"data\":[" + row("11", "Blue Song", -1) + "]}}}";
        AppleAnalysis.Answer ans = AppleAnalysis.lookup("vNaN", "Blue Song", "Some Band", null, null);
        assertNotNull(ans.why, ans.song);
        assertTrue(Double.isNaN(ans.song.durationSec));
        double[] beatsMs = new double[240];
        for (int i = 0; i < beatsMs.length; i++) beatsMs[i] = 250 + i * 500;
        AppleAnalysis.Attrs attrs = new AppleAnalysis.Attrs();
        attrs.beatsMs = beatsMs;
        AppleAnalysis.Envelope env = new AppleAnalysis.Envelope();
        env.start = 0;
        env.step = 0.01;
        env.values = new float[12000];
        for (double ms : beatsMs) env.values[(int) Math.round(ms / 10)] = 5;
        AppleAnalysis.Check c = AppleAnalysis.checkOffset(attrs, env, 120, ans.song.durationSec);
        assertTrue(c.why, c.ok);
    }

    /** Rule 2's answers kept: a song with no title, or a network failure, is asked again next time. */
    @Test
    public void lookupKeepsOnlyDefiniteAnswers() throws Exception {
        Fake f = fake();
        AppleAnalysis.Answer a = AppleAnalysis.lookup("v1", null, null, null, null);
        assertNull(a.song);
        assertEquals("no title to look for", a.why);
        assertEquals(0, f.calls);
        f.search = "{\"results\":{\"songs\":{\"data\":[" + row("21", "Blue Song", 200000) + "]}}}";
        assertNotNull(AppleAnalysis.lookup("v1", "Blue Song", "Some Band", null, null).song);

        f.fail = true;
        AppleAnalysis.Answer b = AppleAnalysis.lookup("v2", "Blue Song", "Some Band", null, null);
        assertNull(b.song);
        assertTrue(b.why, b.why.startsWith("Apple lookup failed"));
        f.fail = false;
        assertNotNull(AppleAnalysis.lookup("v2", "Blue Song", "Some Band", null, null).song);

        // an error status (catalogText throws on 4xx/5xx) is a failure too, not "not on Apple Music"
        f.status = 503;
        AppleAnalysis.Answer c = AppleAnalysis.lookup("v6", "Blue Song", "Some Band", null, null);
        assertNull(c.song);
        assertEquals("Apple lookup failed: status 503", c.why);
        f.status = 0;
        assertNotNull(AppleAnalysis.lookup("v6", "Blue Song", "Some Band", null, null).song);

        // a definite miss is kept: not asked again
        f.search = "{\"results\":{}}";
        assertEquals("not on Apple Music", AppleAnalysis.lookup("v3", "Nothing", "Nobody", null, null).why);
        int calls = f.calls;
        f.search = "{\"results\":{\"songs\":{\"data\":[" + row("21", "Nothing", 200000) + "]}}}";
        assertEquals("not on Apple Music", AppleAnalysis.lookup("v3", "Nothing", "Nobody", null, null).why);
        assertEquals(calls, f.calls);
    }

    /** ISRC first: of several rows, the closest in length (one with no length last). */
    @Test
    public void isrcPicksTheClosestLength() throws Exception {
        Fake f = fake();
        f.isrc = "{\"data\":[" + row("31", "Blue Song", -1) + "," + row("32", "Blue Song", 230000) + "," + row("33", "Blue Song", 199000) + "]}";
        AppleAnalysis.Answer a = AppleAnalysis.lookup("v4", "Blue Song", "Some Band", 200.0, " usabc1234567 ");
        assertNotNull(a.why, a.song);
        assertEquals("33", a.song.id);
        assertTrue(f.paths.get(0).contains("filter%5Bisrc%5D=USABC1234567"));
        assertFalse(String.join(" ", f.paths).contains("search"));
    }

    /** Looked up with no length, the wrong cut picked: chosen again with our copy's length. */
    @Test
    public void anotherLengthChoosesAgain() throws Exception {
        Fake f = fake();
        f.search = "{\"results\":{\"songs\":{\"data\":[" + row("41", "Blue Song", 200000) + "," + row("42", "Blue Song", 260000) + "]}}}";
        AppleAnalysis.Song s = AppleAnalysis.lookup("v5", "Blue Song", "Some Band", null, null).song;
        assertNotNull(s);
        String otherId = s.id.equals("41") ? "42" : "41";
        double ours = s.id.equals("41") ? 260.5 : 200.5;
        AppleAnalysis.Song o = AppleAnalysis.otherLength(s, ours);
        assertNotNull(o);
        assertEquals(otherId, o.id);
        assertEquals(otherId, AppleAnalysis.lookup("v5", "Blue Song", "Some Band", null, null).song.id);
        // no row near our length: the refusal stands
        assertNull(AppleAnalysis.otherLength(o, 400));
    }

    /** Apple's catalog, answered here: the search, the ISRC rows, the analysis of any id asked for. */
    private static final class Fake implements AppleAnalysis.Catalog {
        String search = "{\"results\":{}}", isrc = "{\"data\":[]}";
        boolean fail;
        int status, calls;
        List<String> paths = new ArrayList<>();

        @Override
        public String text(String path) throws Exception {
            calls++;
            paths.add(path);
            if (fail) throw new java.io.IOException("Unable to resolve host");
            if (status > 0) throw new IllegalStateException("http " + status + " for /v1/catalog");
            if (path.contains("/search?")) return search;
            if (path.contains("/songs?")) return isrc;
            String id = path.substring(path.indexOf("ids=") + 4);
            return "{\"data\":[{\"id\":\"" + id + "\",\"attributes\":{\"beats\":{\"beatsInMilliseconds\":[500,1000]}}}]}";
        }
    }

    private static Fake fake() {
        AppleAnalysis.forget();
        Fake f = new Fake();
        AppleAnalysis.catalogSource = f;
        return f;
    }

    @org.junit.After
    public void realCatalog() {
        AppleAnalysis.forget();
        AppleAnalysis.catalogSource = path -> app.ayham.extension.music.features.AppleCanvas.catalogText(path);
    }

    /** A song row; ms < 0: no length. */
    private static String row(String id, String name, long ms) {
        return "{\"id\":\"" + id + "\",\"attributes\":{\"name\":\"" + name + "\",\"artistName\":\"Some Band\",\"albumName\":\"" + name
                + "\"" + (ms >= 0 ? ",\"durationInMillis\":" + ms : "") + "}}";
    }

    private static File specDir() {
        for (File d = new File("").getAbsoluteFile(); d != null; d = d.getParentFile()) {
            File s = new File(d, "spec/automix");
            if (s.isDirectory()) return s.getParentFile();
        }
        throw new AssertionError("spec/ not found above " + new File("").getAbsolutePath());
    }
}
