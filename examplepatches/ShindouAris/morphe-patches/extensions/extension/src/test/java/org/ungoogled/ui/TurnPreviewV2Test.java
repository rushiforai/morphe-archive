package org.ungoogled.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * JUnit 4 regression tests for TurnPreview V2 maneuver coverage (M_MERGE, SIDE_UNSPECIFIED,
 * M_STRAIGHT), chaining/prefetch rules, and dominant approach-axis bearing calculation.
 */
public final class TurnPreviewV2Test {
    private static final double UPM = 26.8;
    // GMM Mercator approximate center for (10.802, 106.663)
    private static final int ORIGIN_X = 317972000;
    private static final int ORIGIN_Y = 32578000;

    enum ManeuverType {
        MANEUVER_UNKNOWN,
        DEPART,
        NAME_CHANGE,
        STRAIGHT,
        LANE_CHANGE,
        TURN,
        COUNTED_TURN,
        UTURN,
        ON_RAMP,
        OFF_RAMP,
        FORK,
        MERGE,
        FERRY,
        FERRY_TRAIN,
        ROUNDABOUT_ENTER,
        ROUNDABOUT_EXIT,
        ROUNDABOUT_ENTER_AND_EXIT,
        DESTINATION
    }

    enum TurnSide {
        SIDE_LEFT,
        SIDE_RIGHT,
        SIDE_UNSPECIFIED
    }

    enum TurnShape {
        TURN_UNKNOWN,
        TURN_SLIGHT,
        TURN_NORMAL,
        TURN_SHARP,
        TURN_KEEP,
        TURN_UTURN,
        TURN_STRAIGHT,
        TURN_MERGE,
        TURN_FORK
    }

    enum DrivingSide {
        RIGHT,
        LEFT
    }

    static final class FakeCue {
        final String shortName;
        final String fullName;

        FakeCue(String shortName, String fullName) {
            this.shortName = shortName;
            this.fullName = fullName;
        }

        String f() {
            return shortName;
        }

        String e() {
            return fullName;
        }
    }

    static final class FakePoint {
        final int a;
        final int b;

        FakePoint(int x, int y) {
            this.a = x;
            this.b = y;
        }

        double f() {
            return UPM;
        }
    }

    static final class FakePolyView {
        final FakePoint[] pts;

        FakePolyView(FakePoint[] pts) {
            this.pts = pts;
        }

        int a() {
            return pts.length;
        }

        FakePoint b(int idx) {
            return pts[idx];
        }
    }

    static final class FakeStep {
        ManeuverType c;
        TurnSide d;
        TurnShape e;
        int f; // roundaboutTurnAngle
        int g; // roundaboutTurnNumber
        int h; // stepNumber
        int j; // polylineVertexOffset
        int k; // distanceFromPrevStepMeters
        float n = -1f; // incomingBearing
        float o = -1f; // outgoingBearing
        FakeCue v;
        DrivingSide I = DrivingSide.RIGHT;

        FakeStep(ManeuverType c, TurnSide d, TurnShape e, int stepNumber, int vertexOffset, int distFromPrev) {
            this.c = c;
            this.d = d;
            this.e = e;
            this.h = stepNumber;
            this.j = vertexOffset;
            this.k = distFromPrev;
        }
    }

    static final class FakeRoute {
        final FakeStep[] j;
        final double[] D;
        final FakePolyView polyView;

        FakeRoute(FakeStep[] steps, FakePoint[] pts) {
            this.j = steps;
            this.polyView = new FakePolyView(pts);
            this.D = new double[pts.length];
            for (int i = 1; i < pts.length; i++) {
                double dx = ((long) pts[i].a - (long) pts[i - 1].a) / UPM;
                double dy = ((long) pts[i].b - (long) pts[i - 1].b) / UPM;
                this.D[i] = this.D[i - 1] + Math.hypot(dx, dy);
            }
        }

        FakePolyView D() {
            return polyView;
        }
    }

    static final class FakeProjection {
        FakePoint a;

        FakeProjection(FakePoint a) {
            this.a = a;
        }
    }

    static final class FakeProgress {
        FakeRoute b;
        FakeStep d;
        int i; // metersToNextStep
        double l; // metersFromStart
        int m; // metersRemaining
        boolean s; // routeCompleted
        FakeProjection u;

        FakeProgress(FakeRoute route, FakeStep curStep, int metersToNext, double metersFromStart, int metersRemaining) {
            this.b = route;
            this.d = curStep;
            this.i = metersToNext;
            this.l = metersFromStart;
            this.m = metersRemaining;
            this.s = false;
            this.u = new FakeProjection(route.polyView.pts[0]);
        }
    }

    static final class FakeGuidedRoute {
        final FakeProgress progress;
        boolean g; // rerouting
        boolean h; // newRouteRequested
        boolean i; // nextDestinationReached

        FakeGuidedRoute(FakeProgress progress) {
            this.progress = progress;
        }

        FakeProgress e() {
            return progress;
        }
    }

    static final class PolyBuilder {
        final List<FakePoint> pts = new ArrayList<>();
        double curX = 0.0; // meters East from ORIGIN
        double curY = 0.0; // meters North from ORIGIN

        PolyBuilder() {
            pts.add(toPoint(0.0, 0.0));
        }

        int lastIndex() {
            return pts.size() - 1;
        }

        PolyBuilder addLeg(double lengthM, double travelBearingDeg, double stepM) {
            int n = Math.max(1, (int) Math.round(lengthM / stepM));
            double ds = lengthM / n;
            double rad = Math.toRadians(travelBearingDeg);
            double dx = Math.sin(rad) * ds;
            double dy = Math.cos(rad) * ds;
            for (int i = 0; i < n; i++) {
                curX += dx;
                curY += dy;
                pts.add(toPoint(curX, curY));
            }
            return this;
        }

        PolyBuilder addRawLeg(double lengthM, double travelBearingDeg) {
            double rad = Math.toRadians(travelBearingDeg);
            curX += Math.sin(rad) * lengthM;
            curY += Math.cos(rad) * lengthM;
            pts.add(toPoint(curX, curY));
            return this;
        }

        PolyBuilder addCurve(double lengthM, double startBearingDeg, double endBearingDeg, double stepM) {
            int n = Math.max(1, (int) Math.round(lengthM / stepM));
            double ds = lengthM / n;
            double dB = wrap180(endBearingDeg - startBearingDeg);
            for (int i = 0; i < n; i++) {
                double t = (i + 0.5) / n;
                double rad = Math.toRadians(startBearingDeg + dB * t);
                curX += Math.sin(rad) * ds;
                curY += Math.cos(rad) * ds;
                pts.add(toPoint(curX, curY));
            }
            return this;
        }

        FakePoint[] build() {
            return pts.toArray(new FakePoint[0]);
        }

        private static FakePoint toPoint(double eastM, double northM) {
            return new FakePoint(
                    ORIGIN_X + (int) Math.round(eastM * UPM),
                    ORIGIN_Y + (int) Math.round(northM * UPM));
        }
    }

    private static double wrap180(double deg) {
        double d = deg;
        while (d > 180.0) d -= 360.0;
        while (d <= -180.0) d += 360.0;
        return d;
    }

    private static void clearCache() {
        TurnPreviewData.read(null, TurnPreviewData.UNIT_METRIC, true);
    }

    private static TurnPreviewData.Snapshot readRoute(FakeRoute route, int curStepIdx) {
        clearCache();
        FakeStep curStep = route.j[curStepIdx];
        double totalM = route.D[route.D.length - 1];
        double curStart = route.D[curStep.j];
        int metersToNext = Math.max(10, (int) Math.round(curStart));
        FakeProgress prog = new FakeProgress(route, curStep, metersToNext, 0.0, Math.max(metersToNext, (int) Math.round(totalM)));
        return TurnPreviewData.read(new FakeGuidedRoute(prog), TurnPreviewData.UNIT_METRIC, true);
    }

    private static FakeRoute singleManeuverRoute(ManeuverType type, TurnSide side, TurnShape shape,
            DrivingSide drivingSide, PolyBuilder pb, int anchorIdx) {
        FakePoint[] pts = pb.build();
        FakeStep s0 = new FakeStep(type, side, shape, 0, anchorIdx, anchorIdx);
        s0.I = drivingSide;
        FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN,
                1, pts.length - 1, 100);
        dest.I = drivingSide;
        return new FakeRoute(new FakeStep[] {s0, dest}, pts);
    }

    private static void assertAngle(String msg, double got, double expected, double tolDeg) {
        double err = wrap180(got - expected);
        assertTrue(String.format("%s: got=%.2f expected=%.2f err=%+.2f (tol=%.2f)",
                msg, got, expected, err, tolDeg), Math.abs(err) <= tolDeg);
    }

    @Test
    public void testMergeSideUnspecified() {
        PolyBuilder pb = new PolyBuilder();
        pb.addLeg(80, 0, 5);
        int anchor = pb.lastIndex();
        pb.addLeg(80, 0, 5);
        FakeRoute route = singleManeuverRoute(ManeuverType.MERGE, TurnSide.SIDE_UNSPECIFIED,
                TurnShape.TURN_MERGE, DrivingSide.RIGHT, pb, anchor);
        TurnPreviewData.Snapshot snap = readRoute(route, 0);
        assertNotNull(snap.data);
        assertNotNull(snap.data.mapPreview);
        assertEquals(TurnPreviewData.M_MERGE, snap.data.steps[0].maneuver);
    }

    @Test
    public void testOtherSideUnspecified() {
        // TURN + TURN_MERGE + SIDE_UNSPECIFIED
        {
            PolyBuilder pb = new PolyBuilder().addLeg(80, 0, 5);
            int a = pb.lastIndex();
            pb.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_MERGE, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertEquals(TurnPreviewData.M_MERGE, snap.data.steps[0].maneuver);
        }

        // ON_RAMP + TURN_MERGE + SIDE_UNSPECIFIED
        {
            PolyBuilder pb = new PolyBuilder().addLeg(80, 0, 5);
            int a = pb.lastIndex();
            pb.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.ON_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_MERGE, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertEquals(TurnPreviewData.M_MERGE, snap.data.steps[0].maneuver);
        }

        // TURN + TURN_UTURN + SIDE_UNSPECIFIED (RHT -> LEFT, LHT -> RIGHT)
        {
            PolyBuilder pb = new PolyBuilder().addLeg(80, 0, 5);
            int a = pb.lastIndex();
            pb.addLeg(80, 180, 5);
            TurnPreviewData.Snapshot rht = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UTURN, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(rht.data);
            assertNotNull(rht.data.mapPreview);
            assertEquals(TurnPreviewData.M_UTURN_LEFT, rht.data.steps[0].maneuver);

            TurnPreviewData.Snapshot lht = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UTURN, DrivingSide.LEFT, pb, a), 0);
            assertNotNull(lht.data);
            assertNotNull(lht.data.mapPreview);
            assertEquals(TurnPreviewData.M_UTURN_RIGHT, lht.data.steps[0].maneuver);
        }

        // FORK + SIDE_UNSPECIFIED (left, right, straight)
        {
            PolyBuilder pbL = new PolyBuilder().addLeg(80, 0, 5);
            int aL = pbL.lastIndex();
            pbL.addLeg(80, 330, 5);
            TurnPreviewData.Snapshot sL = readRoute(
                    singleManeuverRoute(ManeuverType.FORK, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_FORK, DrivingSide.RIGHT, pbL, aL), 0);
            assertNotNull(sL.data);
            assertNotNull(sL.data.mapPreview);
            assertEquals(TurnPreviewData.M_FORK_LEFT, sL.data.steps[0].maneuver);

            PolyBuilder pbR = new PolyBuilder().addLeg(80, 0, 5);
            int aR = pbR.lastIndex();
            pbR.addLeg(80, 30, 5);
            TurnPreviewData.Snapshot sR = readRoute(
                    singleManeuverRoute(ManeuverType.FORK, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_FORK, DrivingSide.RIGHT, pbR, aR), 0);
            assertNotNull(sR.data);
            assertNotNull(sR.data.mapPreview);
            assertEquals(TurnPreviewData.M_FORK_RIGHT, sR.data.steps[0].maneuver);

            PolyBuilder pbS = new PolyBuilder().addLeg(80, 0, 5);
            int aS = pbS.lastIndex();
            pbS.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot sS = readRoute(
                    singleManeuverRoute(ManeuverType.FORK, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_FORK, DrivingSide.RIGHT, pbS, aS), 0);
            assertNotNull(sS.data);
            assertNotNull(sS.data.mapPreview);
            assertEquals(TurnPreviewData.M_STRAIGHT, sS.data.steps[0].maneuver);
        }

        // OFF_RAMP + SIDE_UNSPECIFIED (right bend, straight, TURN_SHARP)
        {
            PolyBuilder pbR = new PolyBuilder().addLeg(80, 0, 5);
            int aR = pbR.lastIndex();
            pbR.addLeg(80, 35, 5);
            TurnPreviewData.Snapshot sR = readRoute(
                    singleManeuverRoute(ManeuverType.OFF_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_SLIGHT, DrivingSide.RIGHT, pbR, aR), 0);
            assertNotNull(sR.data);
            assertNotNull(sR.data.mapPreview);
            assertEquals(TurnPreviewData.M_OFF_RAMP_RIGHT, sR.data.steps[0].maneuver);

            PolyBuilder pbS = new PolyBuilder().addLeg(80, 0, 5);
            int aS = pbS.lastIndex();
            pbS.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot sS = readRoute(
                    singleManeuverRoute(ManeuverType.OFF_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pbS, aS), 0);
            assertNotNull(sS.data);
            assertNotNull(sS.data.mapPreview);
            assertEquals(TurnPreviewData.M_STRAIGHT, sS.data.steps[0].maneuver);

            PolyBuilder pbSh = new PolyBuilder().addLeg(80, 0, 5);
            int aSh = pbSh.lastIndex();
            pbSh.addLeg(80, 120, 5);
            TurnPreviewData.Snapshot sSh = readRoute(
                    singleManeuverRoute(ManeuverType.OFF_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_SHARP, DrivingSide.RIGHT, pbSh, aSh), 0);
            assertNotNull(sSh.data);
            assertNotNull(sSh.data.mapPreview);
            assertEquals(TurnPreviewData.M_SHARP_RIGHT, sSh.data.steps[0].maneuver);
        }

        // ON_RAMP + SIDE_UNSPECIFIED (left bend -> M_LEFT, straight -> M_STRAIGHT)
        {
            PolyBuilder pbL = new PolyBuilder().addLeg(80, 0, 5);
            int aL = pbL.lastIndex();
            pbL.addLeg(80, 290, 5);
            TurnPreviewData.Snapshot sL = readRoute(
                    singleManeuverRoute(ManeuverType.ON_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pbL, aL), 0);
            assertNotNull(sL.data);
            assertNotNull(sL.data.mapPreview);
            assertEquals(TurnPreviewData.M_LEFT, sL.data.steps[0].maneuver);

            PolyBuilder pbS = new PolyBuilder().addLeg(80, 0, 5);
            int aS = pbS.lastIndex();
            pbS.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot sS = readRoute(
                    singleManeuverRoute(ManeuverType.ON_RAMP, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pbS, aS), 0);
            assertNotNull(sS.data);
            assertNotNull(sS.data.mapPreview);
            assertEquals(TurnPreviewData.M_STRAIGHT, sS.data.steps[0].maneuver);
        }

        // FERRY and MANEUVER_UNKNOWN remain HIDDEN
        {
            PolyBuilder pb = new PolyBuilder().addLeg(80, 0, 5);
            int a = pb.lastIndex();
            pb.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot ferry = readRoute(
                    singleManeuverRoute(ManeuverType.FERRY, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, DrivingSide.RIGHT, pb, a), 0);
            assertNull(ferry.data);

            FakePoint[] pts = pb.build();
            FakeStep dep = new FakeStep(ManeuverType.DEPART, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 0, 0, 0);
            FakeStep unkStep = new FakeStep(ManeuverType.MANEUVER_UNKNOWN, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 1, a, 80);
            FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 80);
            FakeRoute unkRoute = new FakeRoute(new FakeStep[] {dep, unkStep, dest}, pts);
            TurnPreviewData.Snapshot unk = readRoute(unkRoute, 1);
            assertNull(unk.data);
        }

        // DEPART (single-step route) keeps mapPreview == null
        {
            PolyBuilder pb = new PolyBuilder().addLeg(120, 0, 5);
            FakePoint[] pts = pb.build();
            FakeStep dep = new FakeStep(ManeuverType.DEPART, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 0, 0, 0);
            FakeRoute route = new FakeRoute(new FakeStep[] {dep}, pts);
            TurnPreviewData.Snapshot snap = readRoute(route, 0);
            assertNotNull(snap.data);
            assertEquals(TurnPreviewData.M_DEPART, snap.data.steps[0].maneuver);
            assertNull(snap.data.mapPreview);
        }
    }

    @Test
    public void sharpExitRequiresAnExplicitSideOrClearBend() {
        for (boolean leftHand : new boolean[] {false, true}) {
            for (double angle : new double[] {Double.NaN, -2.0, 0.0, 2.0}) {
                assertEquals(TurnPreviewData.M_UNSUPPORTED, TurnPreviewData.maneuver(
                        "OFF_RAMP", "SIDE_UNSPECIFIED", "TURN_SHARP", leftHand, angle));
            }
            assertEquals(TurnPreviewData.M_SHARP_LEFT, TurnPreviewData.maneuver(
                    "OFF_RAMP", "SIDE_UNSPECIFIED", "TURN_SHARP", leftHand, -45.0));
            assertEquals(TurnPreviewData.M_SHARP_RIGHT, TurnPreviewData.maneuver(
                    "OFF_RAMP", "SIDE_UNSPECIFIED", "TURN_SHARP", leftHand, 45.0));
            assertEquals(TurnPreviewData.M_SHARP_LEFT, TurnPreviewData.maneuver(
                    "OFF_RAMP", "SIDE_LEFT", "TURN_SHARP", leftHand, 45.0));
            assertEquals(TurnPreviewData.M_SHARP_RIGHT, TurnPreviewData.maneuver(
                    "OFF_RAMP", "SIDE_RIGHT", "TURN_SHARP", leftHand, Double.NaN));
        }
    }

    @Test
    public void testStraightInV2() {
        PolyBuilder pb = new PolyBuilder().addLeg(80, 90, 5);
        int a = pb.lastIndex();
        pb.addLeg(80, 90, 5);

        TurnPreviewData.Snapshot straight = readRoute(
                singleManeuverRoute(ManeuverType.STRAIGHT, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, DrivingSide.RIGHT, pb, a), 0);
        assertNotNull(straight.data);
        assertNotNull(straight.data.mapPreview);
        assertEquals(TurnPreviewData.M_STRAIGHT, straight.data.steps[0].maneuver);

        TurnPreviewData.Snapshot nameChange = readRoute(
                singleManeuverRoute(ManeuverType.NAME_CHANGE, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, DrivingSide.RIGHT, pb, a), 0);
        assertNotNull(nameChange.data);
        assertNull(nameChange.data.mapPreview);
        assertEquals(TurnPreviewData.M_STRAIGHT, nameChange.data.steps[0].maneuver);

        TurnPreviewData.Snapshot offStraight = readRoute(
                singleManeuverRoute(ManeuverType.OFF_RAMP, TurnSide.SIDE_RIGHT, TurnShape.TURN_STRAIGHT, DrivingSide.RIGHT, pb, a), 0);
        assertNotNull(offStraight.data);
        assertNotNull(offStraight.data.mapPreview);
        assertEquals(TurnPreviewData.M_STRAIGHT, offStraight.data.steps[0].maneuver);
    }

    @Test
    public void testImage2SBendJog() {
        // Straight West (270 deg) for 60 m -> 12 m sideways jog North (0 deg) -> turn West (270 deg)
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 270, 5)
                    .addLeg(12, 0, 4);
            int a = pb.lastIndex();
            pb.addLeg(80, 270, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Image2 12m jog aligns to 270 deg", snap.data.mapPreview.bearingDeg, 270.0, 2.0);
        }

        // 18 m diagonal jog (315 deg) after 60 m West (270 deg)
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 270, 5)
                    .addLeg(18, 315, 4.5);
            int a = pb.lastIndex();
            pb.addLeg(80, 270, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Image2b 18m diag jog aligns to 270 deg", snap.data.mapPreview.bearingDeg, 270.0, 2.0);
        }

        // 2-step S-jog: 50m W -> 12m N -> 5m W -> turn
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(50, 270, 5)
                    .addLeg(12, 0, 4)
                    .addLeg(5, 270, 2.5);
            int a = pb.lastIndex();
            pb.addLeg(80, 270, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Image2c 2-step S-jog aligns to 270 deg", snap.data.mapPreview.bearingDeg, 270.0, 2.0);
        }
    }

    private static FakeRoute buildRoundaboutRoute(PolyBuilder pb, int enterIdx, DrivingSide drivingSide, boolean pairExit) {
        // Add a CCW (RHT) or CW (LHT) ring arc from entryIdx
        double sign = drivingSide == DrivingSide.LEFT ? 1.0 : -1.0;
        double startB = drivingSide == DrivingSide.LEFT ? 325.0 : 35.0;
        pb.addCurve(45, startB, startB + sign * 180.0, 5);
        int exitIdx = pb.lastIndex();
        pb.addLeg(80, 0, 5);
        FakePoint[] pts = pb.build();

        if (pairExit) {
            FakeStep enter = new FakeStep(ManeuverType.ROUNDABOUT_ENTER, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 0, enterIdx, enterIdx);
            enter.g = 2;
            enter.I = drivingSide;
            FakeStep exit = new FakeStep(ManeuverType.ROUNDABOUT_EXIT, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 1, exitIdx, 45);
            exit.g = 2;
            exit.I = drivingSide;
            FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 80);
            dest.I = drivingSide;
            return new FakeRoute(new FakeStep[] {enter, exit, dest}, pts);
        }
        FakeStep enterExit = new FakeStep(ManeuverType.ROUNDABOUT_ENTER_AND_EXIT, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 0, enterIdx, enterIdx);
        enterExit.g = 2;
        enterExit.I = drivingSide;
        FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 1, pts.length - 1, 125);
        dest.I = drivingSide;
        return new FakeRoute(new FakeStep[] {enterExit, dest}, pts);
    }

    @Test
    public void testImage3RoundaboutFlare() {
        // RHT roundabout: 60 m straight North + 30 m smooth rightward flare (0 -> +35)
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 0, 5)
                    .addCurve(30, 0, 35, 3);
            int enterIdx = pb.lastIndex();
            FakeRoute route = buildRoundaboutRoute(pb, enterIdx, DrivingSide.RIGHT, true);
            TurnPreviewData.Snapshot enterSnap = readRoute(route, 0);
            TurnPreviewData.Snapshot exitSnap = readRoute(route, 1);
            assertNotNull(enterSnap.data);
            assertNotNull(enterSnap.data.mapPreview);
            assertAngle("Image3 RB RHT smooth 30m flare aligns to 0 deg", enterSnap.data.mapPreview.bearingDeg, 0.0, 3.0);
            assertNotNull(exitSnap.data);
            assertNotNull(exitSnap.data.mapPreview);
            assertAngle("Image3 paired ROUNDABOUT_ENTER & EXIT share identical bearing",
                    exitSnap.data.mapPreview.bearingDeg, enterSnap.data.mapPreview.bearingDeg, 0.01);
        }

        // RHT roundabout: 55 m straight North + 10 m curve + 25 m multi-vertex straight ramp at +35
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(55, 0, 5)
                    .addCurve(10, 0, 35, 3)
                    .addLeg(25, 35, 5);
            int enterIdx = pb.lastIndex();
            FakeRoute route = buildRoundaboutRoute(pb, enterIdx, DrivingSide.RIGHT, false);
            TurnPreviewData.Snapshot snap = readRoute(route, 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Image3b RB RHT 25m multi-vtx ramp aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 3.0);
        }

        // LHT roundabout: 60 m straight North + 30 m smooth leftward flare (0 -> 325)
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 0, 5)
                    .addCurve(30, 0, 325, 3);
            int enterIdx = pb.lastIndex();
            FakeRoute route = buildRoundaboutRoute(pb, enterIdx, DrivingSide.LEFT, false);
            TurnPreviewData.Snapshot snap = readRoute(route, 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Image3c RB LHT smooth 30m flare aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 3.0);
        }

        // Short roundabout leg clamped at prevStep: 45 m total (20 m straight N + 25 m smooth rightward flare)
        {
            PolyBuilder pb = new PolyBuilder().addLeg(50, 270, 5);
            int prevIdx = pb.lastIndex();
            pb.addLeg(20, 0, 5).addCurve(25, 0, 35, 3);
            int enterIdx = pb.lastIndex();
            pb.addCurve(45, 35, 215, 5).addLeg(80, 0, 5);
            FakePoint[] pts = pb.build();
            FakeStep prev = new FakeStep(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, 0, prevIdx, 50);
            FakeStep rb = new FakeStep(ManeuverType.ROUNDABOUT_ENTER_AND_EXIT, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 1, enterIdx, 45);
            rb.g = 2;
            FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 125);
            FakeRoute route = new FakeRoute(new FakeStep[] {prev, rb, dest}, pts);
            TurnPreviewData.Snapshot snap = readRoute(route, 1);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("RB short 45m leg (20m N + 25m flare) aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 3.0);
        }
    }

    @Test
    public void testEdgeCasesAndV1Preservation() {
        // Unannounced 90 deg bend trap: 50 m West -> 28 m North -> turn
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(50, 270, 5)
                    .addLeg(28, 0, 4);
            int a = pb.lastIndex();
            pb.addLeg(80, 90, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Trap1 90deg bend after 28m N aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 2.0);
        }

        // Fillet + straight + bend trap: 50 m W -> 24 m N -> 8 m +30 deg -> turn
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(50, 270, 5)
                    .addLeg(24, 0, 4)
                    .addLeg(8, 30, 4);
            int a = pb.lastIndex();
            pb.addLeg(80, 90, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Trap2 fillet+24m N+90deg bend aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 2.0);
        }

        // Short leg clamped at previous step: 50 m W -> prevStep -> 18 m at 120 deg -> turn
        {
            PolyBuilder pb = new PolyBuilder().addLeg(50, 270, 5);
            int prevIdx = pb.lastIndex();
            pb.addLeg(18, 120, 4.5);
            int a = pb.lastIndex();
            pb.addLeg(80, 30, 5);
            FakePoint[] pts = pb.build();
            FakeStep prev = new FakeStep(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 0, prevIdx, 50);
            FakeStep cur = new FakeStep(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 1, a, 18);
            FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 80);
            FakeRoute route = new FakeRoute(new FakeStep[] {prev, cur, dest}, pts);
            TurnPreviewData.Snapshot snap = readRoute(route, 1);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Short 18m leg clamped at prevStep aligns to 120 deg", snap.data.mapPreview.bearingDeg, 120.0, 2.0);
        }

        // Gentle continuous curve: 0 -> +30 over 60 m -> balanced [10, 20]
        {
            PolyBuilder pb = new PolyBuilder().addCurve(60, 0, 30, 3);
            int a = pb.lastIndex();
            pb.addLeg(80, 120, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Gentle 30deg curve balances to ~15 deg", snap.data.mapPreview.bearingDeg, 15.0, 5.0);
        }

        // U-turn with 10 m left pocket flare (335 deg) after 60 m straight N
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 0, 5)
                    .addLeg(10, 335, 5);
            int a = pb.lastIndex();
            pb.addLeg(12, 270, 4).addLeg(60, 180, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.UTURN, TurnSide.SIDE_LEFT, TurnShape.TURN_UTURN, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("U-turn 10m left pocket aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 2.0);
        }

        // North wrap-around jitter (359/1) + 12 m 90 deg jog
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(15, 359, 5)
                    .addLeg(15, 1, 5)
                    .addLeg(15, 359, 5)
                    .addLeg(15, 1, 5)
                    .addLeg(12, 90, 4);
            int a = pb.lastIndex();
            pb.addLeg(80, 0, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("North wrap jitter + 12m jog aligns to 0 deg", snap.data.mapPreview.bearingDeg, 0.0, 2.0);
        }

        // Single long 250 m segment
        {
            PolyBuilder pb = new PolyBuilder().addRawLeg(250, 215);
            int a = pb.lastIndex();
            pb.addRawLeg(120, 305);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            assertAngle("Single 250m segment aligns to 215 deg", snap.data.mapPreview.bearingDeg, 215.0, 1.0);
        }

        // V1 turnDeg preservation: 15m samplePolylineBearing stays untouched on curved approach
        {
            PolyBuilder pb = new PolyBuilder()
                    .addLeg(60, 0, 5)
                    .addCurve(15, 0, 30, 3);
            int a = pb.lastIndex();
            pb.addLeg(80, 90, 5);
            TurnPreviewData.Snapshot snap = readRoute(
                    singleManeuverRoute(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, DrivingSide.RIGHT, pb, a), 0);
            assertNotNull(snap.data);
            assertNotNull(snap.data.mapPreview);
            float turnDeg = snap.data.steps[0].turnDeg;
            assertTrue("V1 turnDeg preserves 15m chord (~70-78 deg), got " + turnDeg,
                    turnDeg >= 65f && turnDeg <= 80f);
            assertAngle("V2 mapPreview bearing aligns to dominant North (0 deg)",
                    snap.data.mapPreview.bearingDeg, 0.0, 3.0);
        }
    }

    @Test
    public void testChainRulesRejectMergeAndStraightStep0() {
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_MERGE));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_LEFT, false, true, TurnPreviewData.M_MERGE, 50, -90f, 0f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_MERGE, false, true, TurnPreviewData.M_RIGHT, 50, 0f, 90f));
        assertFalse(TurnPreviewData.isChainedTurn(
                TurnPreviewData.M_STRAIGHT, false, true, TurnPreviewData.M_LEFT, 50, 0f, -90f));
    }

    @Test
    public void testPrefetchIncludesStraightAndSkipsNameChange() {
        PolyBuilder pb = new PolyBuilder().addLeg(60, 0, 5);
        int a0 = pb.lastIndex();
        pb.addLeg(50, 90, 5);
        int a1Name = pb.lastIndex();
        pb.addLeg(50, 90, 5);
        int a2Straight = pb.lastIndex();
        pb.addLeg(50, 90, 5);
        int a3Turn = pb.lastIndex();
        pb.addLeg(60, 0, 5);
        FakePoint[] pts = pb.build();

        FakeStep s0 = new FakeStep(ManeuverType.TURN, TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, 0, a0, 60);
        FakeStep s1Name = new FakeStep(ManeuverType.NAME_CHANGE, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 1, a1Name, 50);
        FakeStep s2Straight = new FakeStep(ManeuverType.STRAIGHT, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_STRAIGHT, 2, a2Straight, 50);
        FakeStep s3Turn = new FakeStep(ManeuverType.TURN, TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 3, a3Turn, 50);
        FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED, TurnShape.TURN_UNKNOWN, 4, pts.length - 1, 60);

        TurnPreviewData.Snapshot snap = readRoute(
                new FakeRoute(new FakeStep[] {s0, s1Name, s2Straight, s3Turn, dest}, pts), 0);
        assertNotNull(snap.data);
        assertNotNull(snap.data.upcomingMapPreviews);
        assertEquals(3, snap.data.upcomingMapPreviews.length);
        assertEquals(TurnPreviewData.M_STRAIGHT, snap.data.upcomingMapPreviews[0].maneuver);
        assertEquals(a2Straight, snap.data.upcomingMapPreviews[0].entryVertex);
        assertEquals(TurnPreviewData.M_LEFT, snap.data.upcomingMapPreviews[1].maneuver);
        assertEquals(TurnPreviewData.M_DESTINATION, snap.data.upcomingMapPreviews[2].maneuver);
        assertArrayEquals(new int[] {2, 3, 4},
                TurnPreviewData.selectPrefetchStepIndices(
                        new int[] {TurnPreviewData.M_RIGHT, TurnPreviewData.M_STRAIGHT, TurnPreviewData.M_STRAIGHT, TurnPreviewData.M_LEFT, TurnPreviewData.M_DESTINATION},
                        new String[] {"TURN", "NAME_CHANGE", "STRAIGHT", "TURN", "DESTINATION"},
                        0, 3));
    }

    @Test
    public void testApproachBearingLongStraightSegmentBeforeBend() {
        // Points walk backwards from entryV: 28m single straight segment South (approach was North)
        // followed by 50m segment East (unannounced 90 deg bend before the 28m leg).
        double[] xs = {0.0, 0.0, -50.0};
        double[] ys = {0.0, -28.0, -28.0};
        double deg = TurnPreviewData.computeMapApproachBearing(xs, ys, 3, 60.0, false, false);
        assertAngle("Single 28m straight segment before 90deg bend aligns to 0 deg", deg, 0.0, 2.0);
    }

    private static void addArcPoints(PolyBuilder pb, double cx, double cy, double r,
            double startDeg, double endDeg, double stepDeg) {
        int n = Math.max(2, (int) Math.round(Math.abs(endDeg - startDeg) / stepDeg));
        for (int i = 0; i <= n; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * i / n);
            pb.curX = cx + r * Math.cos(rad);
            pb.curY = cy + r * Math.sin(rad);
            pb.pts.add(PolyBuilder.toPoint(pb.curX, pb.curY));
        }
    }

    @Test
    public void testRoundaboutExit3FlaredCentering() {
        // RHT Exit 3 (~250 deg CCW, R = 11.4m) with straight North approach and CW exit flare.
        {
            PolyBuilder pb = new PolyBuilder().addLeg(70, 0, 5);
            double centerX = pb.curX;
            double centerY = pb.curY + 11.4;
            int enterIdx = pb.lastIndex();
            addArcPoints(pb, centerX, centerY, 11.4, -80.0, 170.0, 25.0);
            // Exit flare (~18m past rim before Maps places ROUNDABOUT_EXIT) + WNW exit leg
            pb.addCurve(18, 260, 282, 4.5);
            int pairExitIdx = pb.lastIndex();
            pb.addLeg(70, 282, 5);
            FakePoint[] pts = pb.build();

            // Case 1: ROUNDABOUT_ENTER_AND_EXIT
            FakeStep enterExit = new FakeStep(ManeuverType.ROUNDABOUT_ENTER_AND_EXIT,
                    TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 0, enterIdx, enterIdx);
            enterExit.g = 3;
            FakeStep dest1 = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED,
                    TurnShape.TURN_UNKNOWN, 1, pts.length - 1, 150);
            TurnPreviewData.Snapshot s1 = readRoute(new FakeRoute(new FakeStep[] {enterExit, dest1}, pts), 0);
            assertNotNull(s1.data);
            assertNotNull(s1.data.mapPreview);
            assertTrue(s1.data.mapPreview.isRoundabout);
            assertTrue(s1.data.mapPreview.roundaboutCenterResolved);
            assertEquals("3", s1.data.mapPreview.roundaboutExit);
            assertEquals(140f, s1.data.mapPreview.spanMeters, 0.01f);
            double focusErr1 = Math.hypot(
                    ((long) s1.data.mapPreview.focusX - (ORIGIN_X + centerX * UPM)) / UPM,
                    ((long) s1.data.mapPreview.focusY - (ORIGIN_Y + centerY * UPM)) / UPM);
            assertTrue("ENTER_AND_EXIT Exit 3 focus off-center by " + focusErr1 + "m", focusErr1 < 2.5);

            // Case 2: ROUNDABOUT_ENTER + ROUNDABOUT_EXIT pair with exit vertex ~18m past rim
            FakeStep enter = new FakeStep(ManeuverType.ROUNDABOUT_ENTER,
                    TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 0, enterIdx, enterIdx);
            enter.g = 3;
            FakeStep exit = new FakeStep(ManeuverType.ROUNDABOUT_EXIT,
                    TurnSide.SIDE_LEFT, TurnShape.TURN_NORMAL, 1, pairExitIdx, 68);
            exit.g = 3;
            FakeStep dest2 = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED,
                    TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 70);
            TurnPreviewData.Snapshot s2 = readRoute(new FakeRoute(new FakeStep[] {enter, exit, dest2}, pts), 0);
            assertNotNull(s2.data);
            assertNotNull(s2.data.mapPreview);
            assertTrue(s2.data.mapPreview.isRoundabout);
            assertTrue(s2.data.mapPreview.roundaboutCenterResolved);
            assertEquals("3", s2.data.mapPreview.roundaboutExit);
            assertEquals(140f, s2.data.mapPreview.spanMeters, 0.01f);
            double focusErr2 = Math.hypot(
                    ((long) s2.data.mapPreview.focusX - (ORIGIN_X + centerX * UPM)) / UPM,
                    ((long) s2.data.mapPreview.focusY - (ORIGIN_Y + centerY * UPM)) / UPM);
            assertTrue("ENTER+EXIT pair Exit 3 focus off-center by " + focusErr2 + "m", focusErr2 < 2.5);
        }

        // LHT mirror (~250 deg CW, R = 11.4m)
        {
            PolyBuilder pb = new PolyBuilder().addLeg(70, 0, 5);
            double centerX = pb.curX;
            double centerY = pb.curY + 11.4;
            int enterIdx = pb.lastIndex();
            addArcPoints(pb, centerX, centerY, 11.4, 260.0, 10.0, 25.0);
            pb.addCurve(18, 100, 78, 4.5);
            int pairExitIdx = pb.lastIndex();
            pb.addLeg(70, 78, 5);
            FakePoint[] pts = pb.build();

            FakeStep enter = new FakeStep(ManeuverType.ROUNDABOUT_ENTER,
                    TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, 0, enterIdx, enterIdx);
            enter.g = 3;
            enter.I = DrivingSide.LEFT;
            FakeStep exit = new FakeStep(ManeuverType.ROUNDABOUT_EXIT,
                    TurnSide.SIDE_RIGHT, TurnShape.TURN_NORMAL, 1, pairExitIdx, 68);
            exit.g = 3;
            exit.I = DrivingSide.LEFT;
            FakeStep dest = new FakeStep(ManeuverType.DESTINATION, TurnSide.SIDE_UNSPECIFIED,
                    TurnShape.TURN_UNKNOWN, 2, pts.length - 1, 70);
            dest.I = DrivingSide.LEFT;
            TurnPreviewData.Snapshot sLht = readRoute(new FakeRoute(new FakeStep[] {enter, exit, dest}, pts), 0);
            assertNotNull(sLht.data);
            assertNotNull(sLht.data.mapPreview);
            assertTrue(sLht.data.mapPreview.isRoundabout);
            assertTrue(sLht.data.mapPreview.roundaboutCenterResolved);
            assertEquals("3", sLht.data.mapPreview.roundaboutExit);
            double focusErrLht = Math.hypot(
                    ((long) sLht.data.mapPreview.focusX - (ORIGIN_X + centerX * UPM)) / UPM,
                    ((long) sLht.data.mapPreview.focusY - (ORIGIN_Y + centerY * UPM)) / UPM);
            assertTrue("LHT Exit 3 focus off-center by " + focusErrLht + "m", focusErrLht < 2.5);
        }
    }
}
