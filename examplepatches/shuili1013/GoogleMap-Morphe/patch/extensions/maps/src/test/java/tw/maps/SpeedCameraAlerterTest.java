package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import tw.maps.SpeedCameraAlerter.Sound;

public class SpeedCameraAlerterTest {
    /** A real row: National Highway 5, heading for Taipei. */
    private static final String FREEWAY = "國道五號,,國道五號北向34.9公里,國道公路警察局,第九公路警察大隊,121.78095,24.791565,往北,90\r\n";
    private static final double LAT = 24.791565, LNG = 121.78095;

    private static final class Heard {
        final Sound sound;
        /** Metres still to go to the end of the drive's first leg. */
        final double left;
        Heard(Sound sound, double left) { this.sound = sound; this.left = left; }
    }

    private SpeedCameraAlerter alerter = new SpeedCameraAlerter();
    private long now = 1_000_000;

    /** Drives straight past [lat],[lng], from [from] m before it to [to] m after it and [aside] m beside it. */
    /** What is switched on besides the speed cameras given. */
    private SpeedCameraData tech;

    private List<Heard> drive(SpeedCameraData data, double lat, double lng, double heading, double kmh,
                              double from, double to, double aside, Random noise) {
        List<Heard> heard = new ArrayList<>();
        double sin = Math.sin(Math.toRadians(heading)), cos = Math.cos(Math.toRadians(heading)), v = kmh / 3.6;
        for (double s = -from; s <= to; s += v, now += 1000) {
            double gx = noise == null ? 0 : noise.nextGaussian() * 5, gy = noise == null ? 0 : noise.nextGaussian() * 5;
            double x = s * sin + aside * cos + gx, y = s * cos - aside * sin + gy;
            Sound sound = alerter.at(data, tech, lat + y / 110750, lng + x / (111320 * Math.cos(Math.toRadians(lat))), v,
                    heading + (noise == null ? 0 : noise.nextGaussian() * 2), now);
            if (sound != Sound.NONE) heard.add(new Heard(sound, -s));
        }
        return heard;
    }

    private List<Heard> drive(String row, double heading, double kmh, double aside) {
        return drive(SpeedCameraDataTest.parse(row), LAT, LNG, heading, kmh, 1500, 500, aside, null);
    }

    @Test public void soundsOnceTwentySecondsAhead() {
        List<Heard> heard = drive(FREEWAY, 0, 90, 0);
        assertEquals(1, heard.size());
        assertEquals(Sound.AHEAD, heard.get(0).sound);
        assertEquals(500, heard.get(0).left, 50);
    }

    @Test public void distanceIsBounded() {
        assertEquals(250, drive(FREEWAY.replace(",90", ",40"), 0, 30, 0).get(0).left, 20);
        alerter = new SpeedCameraAlerter();
        assertEquals(1000, drive(FREEWAY, 0, 200, 0).get(0).left, 115);
    }

    @Test public void soundsAgainWhenClearlyTooFast() {
        List<Heard> heard = drive(FREEWAY, 0, 100, 0);
        assertEquals(2, heard.size());
        assertEquals(Sound.AHEAD, heard.get(0).sound);
        assertEquals(Sound.TOO_FAST, heard.get(1).sound);
        assertTrue(heard.get(1).left > 400 && heard.get(1).left < heard.get(0).left);
        alerter = new SpeedCameraAlerter();
        assertEquals("4 km/h over is not clearly", 1, drive(FREEWAY, 0, 94, 0).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("limit unknown", 1, drive(FREEWAY.replace(",90", ","), 0, 130, 0).size());
    }

    @Test public void ignoresTheOppositeDirection() {
        assertEquals(0, drive(FREEWAY, 180, 90, 0).size());
        assertEquals("even where the freeway runs back a little", 1, drive(FREEWAY, 130, 90, 0).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("a bend is not the opposite direction", 1, drive(FREEWAY, 75, 90, 0).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("both ways", 1, drive(FREEWAY.replace("往北", "南北雙向"), 180, 90, 0).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("unknown", 1, drive(FREEWAY.replace("往北", "往大溪方向"), 180, 90, 0).size());
    }

    @Test public void ignoresWhatIsBehindOrBeside() {
        SpeedCameraData data = SpeedCameraDataTest.parse(FREEWAY);
        assertEquals("starts just past it", 0, drive(data, LAT, LNG, 0, 90, -10, 2000, 0, null).size());
        assertEquals("a parallel road", 0, drive(FREEWAY, 0, 90, 80).size());
        assertEquals("standing", 0, drive(data, LAT, LNG, 0, 10, 300, 0, 0, null).size());
        assertEquals("no heading", Sound.NONE, alerter.at(data, null, LAT - 0.002, LNG, 25, Double.NaN, now));
    }

    @Test public void waitsBeforeSoundingAgain() {
        assertEquals(1, drive(FREEWAY, 0, 90, 0).size());
        assertEquals("same camera, right away", 0, drive(FREEWAY, 0, 90, 0).size());
        now += SpeedCameraAlerter.COOLDOWN_MS;
        assertEquals("another lap", 1, drive(FREEWAY, 0, 90, 0).size());
    }

    @Test public void aPairAtOnePlaceSoundsOnce() {
        assertEquals(1, drive(FREEWAY + FREEWAY.replace("24.791565", "24.791865"), 0, 90, 0).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("200 m apart", 2, drive(FREEWAY + FREEWAY.replace("24.791565", "24.793365"), 0, 90, 0).size());
    }

    @Test public void oneStrayFixIsNotEnough() {
        SpeedCameraData data = SpeedCameraDataTest.parse(FREEWAY);
        assertEquals(Sound.NONE, alerter.at(data, null, LAT - 0.002, LNG, 25, 0, 1000));
        assertEquals(Sound.NONE, alerter.at(data, null, LAT - 0.002, LNG, 25, 90, 2000));
        assertEquals(Sound.NONE, alerter.at(data, null, LAT - 0.002, LNG, 25, 0, 3000));
        assertEquals(Sound.AHEAD, alerter.at(data, null, LAT - 0.0018, LNG, 25, 0, 4000));
    }

    // ---- technology enforcement ------------------------------------------------------------

    /** Real rows: a junction in Taipei, one on the freeway, and Kaohsiung's list, which has each approach. */
    private static final String TAIPEI = "121.508167,25.050497,-1,0,,red pedestrian turn lane,臺北市,135957,鄭州路與西寧北路口\n",
            APPROACHES = "120.296823,22.621469,135,90,,pedestrian,高雄市,176555,前金區五福三路/自強三路\n"
                    + "120.297024,22.621864,45,90,,pedestrian,高雄市,176555,前金區五福三路/自強三路\n";

    private List<Heard> driveTech(SpeedCameraData cameras, String rows, double lat, double lng, double heading, double kmh) {
        tech = SpeedCameraDataTest.parseTech(rows);
        alerter = new SpeedCameraAlerter();
        return drive(cameras, lat, lng, heading, kmh, 1500, 500, 5, null);
    }

    @Test public void enforcementSoundsTenSecondsAhead() {
        List<Heard> heard = driveTech(null, TAIPEI, 25.050497, 121.508167, 90, 50);
        assertEquals(1, heard.size());
        assertEquals(Sound.ENFORCEMENT, heard.get(0).sound);
        assertEquals(139, heard.get(0).left, 28);
        assertEquals("at least", 100, driveTech(null, TAIPEI, 25.050497, 121.508167, 90, 20).get(0).left, 12);
        assertEquals("at most", 400, driveTech(null, TAIPEI, 25.050497, 121.508167, 90, 160).get(0).left, 90);
    }

    @Test public void aJunctionSoundsOnce() {
        assertEquals(1, driveTech(null, APPROACHES, 22.621469, 120.296823, 90, 50).size());
        String next = TAIPEI + TAIPEI.replace("25.050497", "25.052297");
        assertEquals("200 m apart", 2, driveTech(null, next, 25.050497, 121.508167, 0, 50).size());
        assertEquals("80 m apart", 1, driveTech(null, next.replace("25.052297", "25.051217"), 25.050497, 121.508167, 0, 50).size());
    }

    @Test public void enforcementFollowsDirectionAndCooldown() {
        String oneWay = TAIPEI.replace("-1,0", "90,90");
        assertEquals(0, driveTech(null, oneWay, 25.050497, 121.508167, 270, 50).size());
        assertEquals(1, driveTech(null, oneWay, 25.050497, 121.508167, 90, 50).size());
        assertEquals("right away", 0, drive(null, 25.050497, 121.508167, 90, 50, 1500, 500, 0, null).size());
        now += SpeedCameraAlerter.COOLDOWN_MS;
        assertEquals("later", 1, drive(null, 25.050497, 121.508167, 90, 50, 1500, 500, 0, null).size());
    }

    /** The speed camera's sounds cover the enforcement at the same place, which sounds when they are off. */
    @Test public void onePlaceOneAlert() {
        SpeedCameraData camera = SpeedCameraDataTest.parse(FREEWAY);
        String here = "121.780950,24.791965,0,90,,lane,國道,100855,國道5號北向34.9公里\n";
        List<Heard> heard = driveTech(camera, here, LAT, LNG, 0, 90);
        assertEquals(1, heard.size());
        assertEquals(Sound.AHEAD, heard.get(0).sound);
        assertEquals(Sound.ENFORCEMENT, driveTech(null, here, LAT, LNG, 0, 90).get(0).sound);
        String on = here.replace("24.791965", "24.793565");
        assertEquals("200 m on", 2, driveTech(camera, on, LAT, LNG, 0, 90).size());
        String junction = here.replace("24.791965", "24.792441");
        assertEquals("the next junction, 97 m on", 2, driveTech(camera, junction, LAT, LNG, 0, 50).size());
        assertEquals("the same camera in the other list", 1, driveTech(camera, junction.replace("lane", "red speed"), LAT, LNG, 0, 50).size());
        alerter = new SpeedCameraAlerter();
        assertEquals("a camera of the other direction covers nothing", Sound.ENFORCEMENT,
                driveTech(SpeedCameraDataTest.parse(FREEWAY.replace("往北", "往南")), here, LAT, LNG, 0, 90).get(0).sound);
    }

    @Test public void nothingOfTheRoadBeneath() {
        tech = SpeedCameraDataTest.parseTech(TAIPEI);
        String id = tech.near(25.050497, 121.508167).get(0).id;
        alerter.elsewhere = id::equals;
        assertEquals(0, drive(null, 25.050497, 121.508167, 90, 50, 1500, 500, 5, null).size());
        alerter.elsewhere = other -> false;
        assertEquals(1, drive(null, 25.050497, 121.508167, 90, 50, 1500, 500, 5, null).size());
    }

    @Test public void neverTwoSoundsAtOnce() {
        StringBuilder many = new StringBuilder(), cameras = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            many.append(TAIPEI.replace("25.050497", "" + (25.05 + i * 0.0011)));
            cameras.append(FREEWAY.replace("24.791565", "" + (25.0505 + i * 0.0013)).replace("121.78095", "121.508167"));
        }
        tech = SpeedCameraDataTest.parseTech(many.toString());
        SpeedCameraData data = SpeedCameraDataTest.parse(cameras.toString());
        long last = 0;
        int sounds = 0;
        for (double lat = 25.03; lat < 25.07; lat += 30 / 110750.0, now += 1000) {
            if (alerter.at(data, tech, lat, 121.508167, 30, 0, now) == Sound.NONE) continue;
            assertTrue("after " + (now - last), now - last >= SpeedCameraAlerter.BETWEEN_MS);
            last = now;
            sounds++;
        }
        assertTrue("" + sounds, sounds >= 12);
    }

    @Test public void skipsWhatMapsShowsItself() {
        SpeedCameraData camera = SpeedCameraDataTest.parse(FREEWAY);
        String here = "121.780950,24.791965,0,90,,lane,國道,100855,國道5號北向34.9公里\n";
        tech = SpeedCameraDataTest.parseTech(here);
        alerter.shownNatively = java.util.Collections.singleton(camera.cameras.get(0).id);
        assertEquals("nor its place, nor too fast", 0, drive(camera, LAT, LNG, 0, 120, 1500, 500, 0, null).size());
        alerter = new SpeedCameraAlerter();
        alerter.shownNatively = java.util.Collections.singleton(tech.cameras.get(0).id);
        assertEquals(0, drive(null, LAT, LNG, 0, 90, 1500, 500, 0, null).size());
    }

    /** Every technology enforcement point, driven past with 5 m and 2 degrees of GPS noise. */
    @Test public void drivesPastEveryEnforcementPoint() throws Exception {
        SpeedCameraData all = SpeedCameraData.parse(SpeedCameraDataTest.bundledTech());
        Random noise = new Random(1);
        int missed = 0, late = 0, opposite = 0, oneWay = 0;
        for (SpeedCameraData.Camera c : all.cameras) {
            double heading = c.heading < 0 ? noise.nextInt(360) : c.heading, kmh = c.limit > 0 ? c.limit : 50;
            tech = all;
            // Only this place: whatever else is near has its own turn.
            alerter = new SpeedCameraAlerter();
            java.util.Set<String> others = new java.util.HashSet<>();
            for (SpeedCameraData.Camera o : all.near(c.lat, c.lng)) if (o != c) others.add(o.id);
            alerter.shownNatively = others;
            List<Heard> heard = drive(null, c.lat, c.lng, heading, kmh, 600, 100, 10, noise);
            if (heard.isEmpty()) missed++;
            else if (heard.get(0).left < 60) late++;
            if (c.heading < 0) continue;
            oneWay++;
            alerter = new SpeedCameraAlerter();
            alerter.shownNatively = others;
            opposite += drive(null, c.lat, c.lng, heading + 180, kmh, 600, 100, 10, noise).size();
        }
        System.out.println("enforcement " + all.cameras.size() + ", missed " + missed + ", late " + late
                + ", opposite " + opposite + " of " + oneWay);
        assertEquals(0, missed);
        assertEquals(0, late);
        assertEquals(0, opposite);
    }

    /** Every camera of the bundled file, driven past at its limit, with 5 m and 2 degrees of GPS noise. */
    @Test public void drivesPastEveryCamera() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(SpeedCameraDataTest.bundled());
        Random noise = new Random(7320);
        int missed = 0, late = 0, opposite = 0, oneWay = 0, besideHeard = 0;
        for (SpeedCameraData.Camera c : data.cameras) {
            SpeedCameraData only = one(c);
            double heading = c.heading < 0 ? noise.nextInt(360) : c.heading;
            alerter = new SpeedCameraAlerter();
            List<Heard> heard = drive(only, c.lat, c.lng, heading, c.limit, 1300, 200, 10, noise);
            if (heard.isEmpty() || heard.get(0).sound != Sound.AHEAD) missed++;
            else if (heard.get(0).left < 0.6 * Math.max(250, c.limit / 3.6 * 20)) late++;
            alerter = new SpeedCameraAlerter();
            besideHeard += drive(only, c.lat, c.lng, heading, c.limit, 1300, 200, 100, noise).size();
            if (c.heading < 0) continue;
            oneWay++;
            alerter = new SpeedCameraAlerter();
            opposite += drive(only, c.lat, c.lng, heading + 180, c.limit, 1300, 200, 10, noise).size();
        }
        System.out.println("cameras " + data.cameras.size() + ", missed " + missed + ", late " + late + ", opposite " + opposite
                + " of " + oneWay + ", heard on a road 100 m beside " + besideHeard);
        assertEquals(0, missed);
        assertEquals(0, late);
        assertEquals(0, opposite);
        assertTrue("" + besideHeard, besideHeard <= data.cameras.size() / 50);
    }

    private static SpeedCameraData one(SpeedCameraData.Camera c) {
        String direct = c.heading < 0 ? "雙向" : new String[] {"往北", "往東北", "往東", "往東南", "往南", "往西南", "往西", "往西北"}[c.heading / 45];
        return SpeedCameraDataTest.parse("a,b,c,d,e," + c.lng + "," + c.lat + "," + direct + "," + c.limit + "\r\n");
    }
}
