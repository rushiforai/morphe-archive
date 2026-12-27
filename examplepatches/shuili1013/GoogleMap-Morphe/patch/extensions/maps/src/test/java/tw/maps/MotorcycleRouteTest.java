package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

/** The classes below have the field names and has-bits of Maps 26.49's messages. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MotorcycleRouteTest {
    private static final int DRIVE = 0, WALK = 2, MIXED = 6, TWO_WHEELER = 9, STRICT = 3, BLENDED = 4;
    private static final int UPDATE = 1 << 21, REROUTE = 1 << 22;

    public abstract static class Message implements Cloneable {
        boolean frozen, failBuild;
        int resets;
        public int b;
        Message copy() {
            try { return (Message) clone(); } catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }
        public Builder toBuilder() { return new Builder(this); }
        final void clearMemoizedSerializedSize() { resets++; }
        final void clearMemoizedHashCode() {}
    }

    public static class Builder {
        public Message instance;
        Builder(Message from) { instance = from; }
        public void copyOnWrite() {
            instance = instance.copy();
        }
        public Message build() {
            if (instance.failBuild) throw new IllegalStateException("uninitialized");
            return instance;
        }
    }

    public static class Travel extends Message { public int c = MIXED, d = 1; }
    public static class Avoid extends Message { public static final Avoid a = new Avoid(); public boolean c, d; }
    public static class Token extends Message { public Object c; }
    public static class Options extends Message { public Travel f; public Avoid h; public Token x, z; }
    public static class Directions extends Message { public Options i; }
    public static class Request extends Message { public Directions c; }
    public static class Envelope extends Message { public int c; public Object d; }
    public static class Call { public final Object a; Call(Object a) { this.a = a; } }

    public static class Mode extends Message {
        public static final Mode a = new Mode();
        public int c;
        static Mode of(int mode) { Mode m = new Mode(); m.c = mode; m.b = 1; return m; }
    }
    public static class Step extends Message { public Mode d; }
    public static class Group extends Message { public Mode d; public List<Step> e = new ArrayList<>(); }
    public static class Leg extends Message { public Mode c; public List<Group> e = new ArrayList<>(); }
    public static class Trip extends Message {
        public Mode h; public int f = 4; public Object y = "", z = ""; public List<Leg> i = new ArrayList<>();
    }
    public static class Result extends Message {
        public int d; public List<Trip> e = new ArrayList<>(); public List<Mode> z = new ArrayList<>();
    }
    public static class Holder extends Message { public Result c; }
    public static class Response extends Message { public Holder c; }
    public static class Parsed { public final Object a; Parsed(Object a) { this.a = a; } }

    private final BooleanSupplier real = MotorcycleRoute.large;

    @Before public void rideLarge() { MotorcycleRoute.large = () -> true; }
    @After public void restore() { MotorcycleRoute.large = real; }

    private static Request request(int mode, int filtering) {
        Request r = new Request();
        r.c = new Directions();
        r.c.i = new Options();
        r.c.i.f = new Travel();
        r.c.i.f.c = mode;
        r.c.i.f.d = filtering;
        return r;
    }

    private static Trip trip(int mode, String token) {
        Trip t = new Trip();
        t.h = Mode.of(mode);
        t.y = token;
        t.z = token + "/reroute";
        t.b = 1 << 4 | UPDATE | REROUTE;
        Leg leg = new Leg();
        leg.c = Mode.of(mode);
        Group drive = new Group(), walk = new Group();
        drive.d = Mode.of(mode);
        walk.d = Mode.of(WALK);
        Step step = new Step();
        step.d = Mode.of(mode);
        drive.e.add(step);
        drive.e.add(new Step());
        leg.e.addAll(Arrays.asList(drive, walk));
        t.i.add(leg);
        return t;
    }

    private static Response response(int mode, Trip... trips) {
        Response r = new Response();
        r.c = new Holder();
        r.c.c = new Result();
        r.c.c.d = mode;
        r.c.c.z.add(Mode.of(mode));
        r.c.c.e.addAll(Arrays.asList(trips));
        return r;
    }

    private static void unchanged(Request r) {
        int mode = r.c.i.f.c;
        assertSame(r, MotorcycleRoute.request(r));
        assertEquals(mode, r.c.i.f.c);
        assertNull(r.c.i.h);
    }

    @Test public void largeMotorcycleGoesAsCarAvoidingHighways() {
        Request asked = request(TWO_WHEELER, STRICT), sent = (Request) MotorcycleRoute.request(asked);
        assertNotSame(asked, sent);
        assertEquals(DRIVE, sent.c.i.f.c);
        assertEquals(STRICT, sent.c.i.f.d);
        assertTrue(sent.c.i.h.c);
        assertEquals(1, sent.c.i.h.b & 1);
        assertEquals(5, sent.c.i.b & 5);
        assertEquals(TWO_WHEELER, asked.c.i.f.c);
        assertNull(asked.c.i.h);
        assertFalse(Avoid.a.c);
    }

    @Test public void otherRouteOptionsStay() {
        Request asked = request(TWO_WHEELER, STRICT);
        asked.c.i.h = new Avoid();
        asked.c.i.h.d = true;
        assertTrue(((Request) MotorcycleRoute.request(asked)).c.i.h.d);
        assertFalse(asked.c.i.h.c);
    }

    @Test public void ordinaryUnknownOrFailingSettingChangesNothing() {
        MotorcycleRoute.large = () -> false;
        unchanged(request(TWO_WHEELER, STRICT));
        MotorcycleRoute.large = () -> { throw new IllegalStateException("no manager"); };
        unchanged(request(TWO_WHEELER, STRICT));
        MotorcycleRoute.large = real; // The real reader, with no manager installed.
        unchanged(request(TWO_WHEELER, STRICT));
    }

    @Test public void otherModesAreNeverChanged() {
        for (int mode : new int[] {DRIVE, 1, WALK, 3, 4, MIXED, 8, 10, 11}) {
            unchanged(request(mode, STRICT));
            unchanged(request(mode, BLENDED));
        }
        unchanged(request(TWO_WHEELER, BLENDED)); // Also asks for the car tab.
        assertNull(MotorcycleRoute.request(null));
        assertEquals("not a request", MotorcycleRoute.request("not a request"));
    }

    @Test public void bothChangesOrNone() {
        Request noTravel = request(TWO_WHEELER, STRICT);
        noTravel.c.i.f = null;
        assertSame(noTravel, MotorcycleRoute.request(noTravel));
        Request refused = request(TWO_WHEELER, STRICT);
        refused.c.i.h = new Avoid();
        refused.c.i.h.failBuild = true;
        assertSame(refused, MotorcycleRoute.request(refused));
        assertEquals(TWO_WHEELER, refused.c.i.f.c);
        assertFalse(refused.c.i.h.c);
    }

    @Test public void answerIsTwoWheelerAgainAndTheRequestTheRidersOwn() {
        Request asked = request(TWO_WHEELER, STRICT);
        Call call = new Call(MotorcycleRoute.request(asked));
        Trip unlabelled = new Trip(), shared = trip(DRIVE, "s");
        shared.i.get(0).c = Mode.a;
        Response answer = response(DRIVE, trip(DRIVE, "t"), unlabelled, shared);
        MotorcycleRoute.response(call, answer);
        assertSame(asked, call.a);
        Result r = answer.c.c;
        assertEquals(TWO_WHEELER, r.d);
        assertEquals(TWO_WHEELER, r.z.get(0).c);
        Leg leg = r.e.get(0).i.get(0);
        assertEquals(TWO_WHEELER, r.e.get(0).h.c);
        assertEquals(TWO_WHEELER, leg.c.c);
        assertEquals(TWO_WHEELER, leg.e.get(0).d.c);
        assertEquals(TWO_WHEELER, leg.e.get(0).e.get(0).d.c);
        assertNull(leg.e.get(0).e.get(1).d);
        assertEquals(WALK, leg.e.get(1).d.c);
        assertEquals(TWO_WHEELER, unlabelled.h.c);
        assertEquals(1 << 4, unlabelled.b);
        assertEquals(DRIVE, Mode.a.c);
        assertEquals(4, r.e.get(0).f);
        assertTrue(answer.resets > 0 && leg.resets > 0);
    }

    @Test public void failedCallGetsItsRequestBack() {
        Request asked = request(TWO_WHEELER, STRICT);
        Call call = new Call(MotorcycleRoute.request(asked));
        MotorcycleRoute.response(call, null);
        assertSame(asked, call.a);
    }

    @Test public void unreadableAnswerIsLeftWhole() {
        Call call = new Call(MotorcycleRoute.request(request(TWO_WHEELER, STRICT)));
        Response answer = response(DRIVE, trip(DRIVE, "t"));
        answer.c.c.e.get(0).i = null;
        MotorcycleRoute.response(call, answer);
        assertEquals(DRIVE, answer.c.c.d);
        assertEquals(DRIVE, answer.c.c.e.get(0).h.c);
    }

    @Test public void carAnswerStaysCar() {
        Request car = request(DRIVE, STRICT);
        Call call = new Call(MotorcycleRoute.request(car));
        Response answer = response(DRIVE, trip(DRIVE, "t"), trip(TWO_WHEELER, "alternative"));
        MotorcycleRoute.response(call, answer);
        MotorcycleRoute.streamed(car, new Parsed(answer));
        assertSame(car, call.a);
        assertEquals(DRIVE, answer.c.c.d);
        assertEquals(DRIVE, answer.c.c.e.get(0).h.c);
        assertEquals(4, answer.c.c.e.get(1).f);
        assertEquals(0, answer.resets);
    }

    @Test public void allTabsAnswerAsksForTwoWheelerTripsAgain() {
        Trip car = trip(DRIVE, "c"), two = trip(TWO_WHEELER, "2"), noToken = trip(TWO_WHEELER, "n");
        noToken.b &= ~UPDATE;
        Response answer = response(MIXED, car, two, noToken);
        Call call = new Call(MotorcycleRoute.request(request(MIXED, BLENDED)));
        MotorcycleRoute.response(call, answer);
        assertEquals(1, two.f);
        assertEquals(4, car.f);
        assertEquals(DRIVE, car.h.c);
        assertEquals(4, noToken.f);
        assertEquals(TWO_WHEELER, two.h.c);

        Response again = response(MIXED, trip(TWO_WHEELER, "3"));
        MotorcycleRoute.large = () -> false;
        MotorcycleRoute.response(call, again);
        MotorcycleRoute.delivered(new Parsed(again));
        assertEquals(4, again.c.c.e.get(0).f);
        MotorcycleRoute.large = () -> true;
        MotorcycleRoute.delivered(new Parsed(again));
        MotorcycleRoute.delivered(null);
        assertEquals(1, again.c.c.e.get(0).f);
    }

    @Test public void onlyTokensOfChangedTripsAreQuoted() {
        Call call = new Call(MotorcycleRoute.request(request(TWO_WHEELER, STRICT)));
        MotorcycleRoute.response(call, response(DRIVE, trip(DRIVE, "own")));
        for (String token : new String[] {"own", "ordinary"}) {
            Request asked = request(TWO_WHEELER, STRICT);
            asked.c.i.x = new Token();
            asked.c.i.x.c = token;
            asked.c.i.z = new Token();
            asked.c.i.z.c = token + "/reroute";
            asked.c.i.b = 1 << 23 | 1 << 25;
            Options sent = ((Request) MotorcycleRoute.request(asked)).c.i;
            boolean own = token.equals("own");
            assertEquals(own, sent.x != null);
            assertEquals(own, sent.z != null);
            assertEquals(own ? 1 << 23 | 1 << 25 : 0, sent.b & (1 << 23 | 1 << 25));
            assertEquals(token, asked.c.i.x.c);
        }
    }

    @Test public void streamingCarriesTheChangeAndLabelsEveryPart() {
        Request asked = request(TWO_WHEELER, STRICT);
        Envelope envelope = new Envelope();
        envelope.c = 5;
        envelope.d = asked;
        Envelope sent = (Envelope) MotorcycleRoute.envelope(envelope);
        assertEquals(DRIVE, ((Request) sent.d).c.i.f.c);
        assertSame(asked, envelope.d);
        for (int part = 0; part < 2; part++) {
            Response answer = response(DRIVE, trip(DRIVE, "p" + part));
            MotorcycleRoute.streamed(asked, new Parsed(answer));
            assertEquals(TWO_WHEELER, answer.c.c.e.get(0).h.c);
        }
        envelope.d = request(DRIVE, STRICT);
        assertSame(envelope, MotorcycleRoute.envelope(envelope));
        envelope.c = 6;
        envelope.d = "something else";
        assertSame(envelope, MotorcycleRoute.envelope(envelope));
        MotorcycleRoute.streamed(null, new Parsed(null));
    }

    @Test public void settingTakesEffectWithoutRestart() {
        Request asked = request(TWO_WHEELER, STRICT);
        assertNotSame(asked, MotorcycleRoute.request(asked));
        MotorcycleRoute.large = () -> false;
        assertSame(asked, MotorcycleRoute.request(asked));
        Response answer = response(TWO_WHEELER, trip(DRIVE, "x"));
        MotorcycleRoute.streamed(asked, new Parsed(answer));
        assertEquals(DRIVE, answer.c.c.e.get(0).h.c);
    }
}
