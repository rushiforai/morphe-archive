package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public final class GboardJapaneseRomajiGlideTest {
    private static final String[] ROWS = {"qwertyuiop", "asdfghjkl-", "zxcvbnm"};

    @Before
    public void reset() {
        GboardJapaneseRomajiGlide.resetForTest();
    }

    @Test
    public void cornerDecodeKeepsStartTurnsAndEnd() throws Exception {
        List<GboardJapaneseRomajiGlide.KeyCenter> keys =
                GboardJapaneseRomajiGlide.keyCenters(layout(), false);
        List<GboardJapaneseRomajiGlide.Point> points = new ArrayList<GboardJapaneseRomajiGlide.Point>();
        line(points, center('k'), center('a'), 30);
        line(points, center('a'), center('q'), 10);
        Assert.assertEquals("kjhgfdsaq", GboardJapaneseRomajiGlide.path(points, keys));
        Assert.assertEquals("kaq", GboardJapaneseRomajiGlide.corners(points, keys));
    }

    @Test
    public void originPlusHalfSizeGeometryDecodesAStraightStroke() throws Exception {
        FakeLayout layout = new FakeLayout();
        for (int row = 0; row < ROWS.length; row++) {
            for (int column = 0; column < ROWS[row].length(); column++) {
                char letter = ROWS[row].charAt(column);
                float[] c = center(letter);
                layout.g.add(new FakeKey(letter, c[0] - 5, c[1] - 10, 10, 20));
            }
        }
        Assert.assertEquals("no", GboardJapaneseRomajiGlide.decode(layout, stroke('n', 'o')));
    }

    @Test
    public void aKeyEventOrSessionChangeAfterTheStrokeMakesItsDeliveryStale() {
        Object manager = new Object();
        final List<GboardJapaneseRomajiGlide.Stroke> sent = new ArrayList<GboardJapaneseRomajiGlide.Stroke>();
        GboardJapaneseRomajiGlide.Sender sender = new GboardJapaneseRomajiGlide.Sender() {
            @Override
            public void send(GboardJapaneseRomajiGlide.Stroke stroke) {
                sent.add(stroke);
            }

            @Override
            public void preview(Object manager, List<String> readings) {
            }

            @Override
            public void clearPreview(Object manager) {
            }
        };
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10044, layout()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, stroke('s', 'u')), sender);
        Assert.assertTrue(GboardJapaneseRomajiGlide.isCurrent(sent.get(0)));
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent('a', null), sender);
        Assert.assertFalse(GboardJapaneseRomajiGlide.isCurrent(sent.get(0)));

        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, stroke('s', 'u')), sender);
        Assert.assertTrue(GboardJapaneseRomajiGlide.isCurrent(sent.get(1)));
        GboardJapaneseRomajiGlide.resetSession(null, null);
        Assert.assertFalse(GboardJapaneseRomajiGlide.isCurrent(sent.get(1)));
        Assert.assertFalse(GboardJapaneseRomajiGlide.isGliding());
    }

    @Test
    public void parallelFloatListsAreReadAsPoints() throws Exception {
        FakeParallelTouch touch = new FakeParallelTouch();
        touch.a = Arrays.asList(1f, 2f, 3f);
        touch.b = Arrays.asList(4f, 5f, 6f);
        List<GboardJapaneseRomajiGlide.Point> points = GboardJapaneseRomajiGlide.extractPoints(touch);
        Assert.assertEquals(3, points.size());
        Assert.assertEquals(3f, points.get(2).x, 0f);
        Assert.assertEquals(6f, points.get(2).y, 0f);
    }

    @Test
    public void lettersAndLongVowelKeyMapToRomajiCharacters() {
        Assert.assertEquals('a', GboardJapaneseRomajiGlide.letter('A'));
        Assert.assertEquals('z', GboardJapaneseRomajiGlide.letter('z'));
        Assert.assertEquals('-', GboardJapaneseRomajiGlide.letter(0x30FC));
        Assert.assertEquals(0, GboardJapaneseRomajiGlide.letter(-5));
    }

    @Test
    public void finalStrokeIsConsumedAndSentWhileOtherEventsPassThrough() {
        Object manager = new Object();
        final List<String> sent = new ArrayList<String>();
        GboardJapaneseRomajiGlide.Sender sender = new GboardJapaneseRomajiGlide.Sender() {
            @Override
            public void send(GboardJapaneseRomajiGlide.Stroke stroke) {
                if (!stroke.readings.isEmpty()) sent.add(texts(stroke.readings));
            }

            @Override
            public void preview(Object manager, List<String> readings) {
            }

            @Override
            public void clearPreview(Object manager) {
            }
        };
        Assert.assertFalse(GboardJapaneseRomajiGlide.handle(null, manager,
                new FakeEvent(-10044, layout()), sender));
        Assert.assertTrue(GboardJapaneseRomajiGlide.handle(null, manager,
                new FakeEvent(-10028, null), sender));
        Assert.assertTrue(GboardJapaneseRomajiGlide.handle(null, manager,
                new FakeEvent(-10029, stroke('s', 'u')), sender));
        Assert.assertEquals(Arrays.asList("す"), sent);
        Assert.assertFalse(GboardJapaneseRomajiGlide.handle(null, manager,
                new FakeEvent('a', null), sender));
    }

    @Test
    public void loadedBackendDecodesWithNormalizedPointsAndAppliesTheLayoutOnce() {
        final List<float[]> layouts = new ArrayList<float[]>();
        final List<float[]> strokes = new ArrayList<float[]>();
        GboardJapaneseRomajiGlide.setBackendForTest(new GboardRomajiGlideBackend() {
            @Override
            public void setLayout(float[] coords, byte[] mask) {
                layouts.add(coords);
            }

            @Override
            public List<GboardRomajiReading> decode(float[] packedPoints) {
                strokes.add(packedPoints);
                return Arrays.asList(new GboardRomajiReading("あした", -1.5), new GboardRomajiReading("あいた", -3));
            }
        });
        Object manager = new Object();
        final List<String> sent = new ArrayList<String>();
        GboardJapaneseRomajiGlide.Sender sender = new GboardJapaneseRomajiGlide.Sender() {
            @Override
            public void send(GboardJapaneseRomajiGlide.Stroke stroke) {
                if (!stroke.readings.isEmpty()) sent.add(texts(stroke.readings));
            }

            @Override
            public void preview(Object manager, List<String> readings) {
            }

            @Override
            public void clearPreview(Object manager) {
            }
        };
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10044, sizedLayout()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, timedStroke()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, timedStroke()), sender);
        Assert.assertEquals(Arrays.asList("あした,あいた", "あした,あいた"), sent);
        Assert.assertEquals(1, layouts.size());
        Assert.assertEquals(2, strokes.size());
        float[] packed = strokes.get(0);
        Assert.assertEquals(9, packed.length);
        Assert.assertEquals(14f, packed[5], 0f);
        Assert.assertTrue(packed[0] >= 0f && packed[0] <= 1f);
    }

    @Test
    public void inProgressStrokesPreviewThrottledReadingsAndTheFinalStrokeClearsThem() {
        java.util.concurrent.Executor direct = new java.util.concurrent.Executor() {
            @Override
            public void execute(Runnable task) {
                task.run();
            }
        };
        GboardJapaneseRomajiGlide.setPreviewExecutorsForTest(direct, direct);
        GboardJapaneseRomajiGlide.setBackendForTest(new GboardRomajiGlideBackend() {
            @Override
            public void setLayout(float[] coords, byte[] mask) {
            }

            @Override
            public List<GboardRomajiReading> decode(float[] packedPoints) {
                return Arrays.asList(new GboardRomajiReading("あした", -1), new GboardRomajiReading("あいた", -2),
                        new GboardRomajiReading("あしだ", -3), new GboardRomajiReading("あさ", -4));
            }
        });
        final List<String> events = new ArrayList<String>();
        GboardJapaneseRomajiGlide.Sender sender = new GboardJapaneseRomajiGlide.Sender() {
            @Override
            public void send(GboardJapaneseRomajiGlide.Stroke stroke) {
                events.add("send:" + texts(stroke.readings));
            }

            @Override
            public void preview(Object manager, List<String> readings) {
                events.add("preview:" + readings);
            }

            @Override
            public void clearPreview(Object manager) {
                events.add("clear");
            }
        };
        Object manager = new Object();
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10044, sizedLayout()), sender);
        Assert.assertTrue(GboardJapaneseRomajiGlide.handle(null, manager,
                new FakeEvent(-10028, timedStroke()), sender));
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10028, timedStroke()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, timedStroke()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent('a', null), sender);
        Assert.assertEquals(Arrays.asList("preview:[あした, あいた, あしだ]", "clear",
                "send:あした,あいた,あしだ,あさ"), events);
    }

    @Test
    public void endpointKeysAreTheLettersNearestToTheFirstAndLastPoint() {
        String[] endpoints = GboardJapaneseRomajiGlide.endpointKeys(layout(), stroke('s', 'u'));
        Assert.assertEquals('s', endpoints[0].charAt(0));
        Assert.assertEquals('u', endpoints[1].charAt(0));
        Assert.assertEquals(GboardJapaneseRomajiGlide.ENDPOINT_KEYS, endpoints[0].length());
        Assert.assertArrayEquals(new String[] {"", ""}, GboardJapaneseRomajiGlide.endpointKeys(null, null));
    }

    @Test
    public void backendWithoutReadingsFallsBackToTheNaiveDecoder() {
        GboardJapaneseRomajiGlide.setBackendForTest(new GboardRomajiGlideBackend() {
            @Override
            public void setLayout(float[] coords, byte[] mask) {
            }

            @Override
            public List<GboardRomajiReading> decode(float[] packedPoints) {
                return new ArrayList<GboardRomajiReading>();
            }
        });
        Object manager = new Object();
        final List<String> sent = new ArrayList<String>();
        GboardJapaneseRomajiGlide.Sender sender = new GboardJapaneseRomajiGlide.Sender() {
            @Override
            public void send(GboardJapaneseRomajiGlide.Stroke stroke) {
                if (!stroke.readings.isEmpty()) sent.add(texts(stroke.readings));
            }

            @Override
            public void preview(Object manager, List<String> readings) {
            }

            @Override
            public void clearPreview(Object manager) {
            }
        };
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10044, sizedLayout()), sender);
        GboardJapaneseRomajiGlide.handle(null, manager, new FakeEvent(-10029, stroke('s', 'u')), sender);
        Assert.assertEquals(Arrays.asList("す"), sent);
    }

    private static FakeLayout sizedLayout() {
        FakeLayout layout = new FakeLayout();
        for (String row : ROWS) {
            for (char letter : row.toCharArray()) {
                float[] c = center(letter);
                layout.g.add(new FakeKey(letter == '-' ? 0x30FC : letter, c[0], c[1], 100, 100));
            }
        }
        return layout;
    }

    private static FakeTouch timedStroke() {
        FakeTouch touch = new FakeTouch();
        float[] a = center('a');
        float[] s = center('s');
        float[] i = center('i');
        touch.a.add(new FakeTouchPoint(a[0], a[1], 0));
        touch.a.add(new FakeTouchPoint(s[0], s[1], 14));
        touch.a.add(new FakeTouchPoint(i[0], i[1], 30));
        return touch;
    }

    private static FakeTouch stroke(char from, char to) {
        List<GboardJapaneseRomajiGlide.Point> points = new ArrayList<GboardJapaneseRomajiGlide.Point>();
        line(points, center(from), center(to), 20);
        FakeTouch touch = new FakeTouch();
        for (GboardJapaneseRomajiGlide.Point point : points) {
            touch.a.add(new FakeTouchPoint(point.x, point.y));
        }
        return touch;
    }

    private static FakeLayout layout() {
        FakeLayout layout = new FakeLayout();
        for (String row : ROWS) {
            for (char letter : row.toCharArray()) {
                float[] c = center(letter);
                layout.g.add(new FakeKey(letter == '-' ? 0x30FC : letter, c[0], c[1]));
            }
        }
        layout.g.add(new FakeKey(-5, 950, 250));
        return layout;
    }

    private static float[] center(char letter) {
        for (int row = 0; row < ROWS.length; row++) {
            int column = ROWS[row].indexOf(letter);
            if (column >= 0) {
                return new float[] {50 + column * 100 + row * 30, 50 + row * 100};
            }
        }
        throw new IllegalArgumentException(String.valueOf(letter));
    }

    private static void line(List<GboardJapaneseRomajiGlide.Point> points, float[] from, float[] to, int steps) {
        for (int step = 0; step <= steps; step++) {
            float t = step / (float) steps;
            points.add(new GboardJapaneseRomajiGlide.Point(
                    from[0] + (to[0] - from[0]) * t, from[1] + (to[1] - from[1]) * t));
        }
    }

    public static final class FakeManager {
        public android.content.Context a;
    }

    public static final class FakeLayout {
        public float e = 1000;
        public float f = 300;
        public List<FakeKey> g = new ArrayList<FakeKey>();
    }

    public static final class FakeKey {
        public int d;
        public float a;
        public float b;
        public float c;
        public float h;

        FakeKey(int code, float x, float y) {
            this(code, x, y, 0, 0);
        }

        FakeKey(int code, float x, float y, float width, float height) {
            d = code;
            a = x;
            b = y;
            c = width;
            h = height;
        }
    }

    public static final class FakeTouch {
        public boolean d = true;
        public List<FakeTouchPoint> a = new ArrayList<FakeTouchPoint>();
    }

    public static final class FakeTouchPoint {
        public float a;
        public float b;
        public long c;

        FakeTouchPoint(float x, float y) {
            a = x;
            b = y;
        }

        FakeTouchPoint(float x, float y, long time) {
            a = x;
            b = y;
            c = time;
        }
    }

    public static final class FakeParallelTouch {
        public List<Float> a;
        public List<Float> b;
    }

    public static final class FakeEvent {
        public Object[] b;

        FakeEvent(int code, Object data) {
            b = new Object[] {new FakeAction(code, data)};
        }
    }

    public static final class FakeAction {
        public int c;
        public Object e;

        FakeAction(int code, Object data) {
            c = code;
            e = data;
        }
    }

    private static String texts(List<GboardRomajiReading> readings) {
        StringBuilder joined = new StringBuilder();
        for (GboardRomajiReading reading : readings) {
            if (joined.length() > 0) {
                joined.append(',');
            }
            joined.append(reading.text);
        }
        return joined.toString();
    }
}
