package io.github.forsigh.waze.extension.audioapps.radars;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;

import io.github.forsigh.waze.extension.audioapps.drive.Speedo;

/** What Forsigh's alerts and map need to know about the added cameras. Called from the lines apply.py changes. */
final class RadarExtras {
    /** Field 4 of a row says where it comes from. Radarbot's are 0 or 1 (how precise the position is). */
    static final int LUFOP = 2, BLITZER = 3;

    /** The row of the last alert, when its limit is the road's and not its own. */
    private static int[] lent;

    private RadarExtras() {
    }

    static String name(int[] cam) {
        return cam[4] == LUFOP ? "Lufop" : cam[4] == BLITZER ? "Blitzer.de" : Radars.isWazeOnly(cam) ? "Waze" : "Radarbot";
    }

    /** A source line of Forsigh's ("Radarbot · ..."), with the right name. */
    static String source(int[] cam, String line) {
        return line.replace("Radarbot", name(cam));
    }

    // --- alerts ---

    /** The camera to alert for. One without a limit of its own gets the road's, or it could never beep for speed. */
    static int[] withLimit(int[] cam) {
        int road = cam[2] > 0 ? 0 : Speedo.limitKmh();
        if (road <= 0) return cam;
        lent = cam.clone();
        lent[2] = road;
        return lent;
    }

    /** The limit a title may speak of: a red-light camera on a 50 road is not a speed camera. */
    static int ownLimit(int[] cam) {
        return cam == lent ? 0 : cam[2];
    }

    /** True when the sun is down there: Waze's theme and the phone's may both say otherwise. Right to about 20 minutes. */
    static boolean night(double lat, double lon, long time) {
        double days = time / 86_400_000d; // since 1970
        double tilt = Math.toRadians(-23.44) * Math.cos(2 * Math.PI * (days + 10) / 365.25);
        double hour = 2 * Math.PI * (days % 1 + lon / 360 - 0.5), at = Math.toRadians(lat); // 0 at noon
        return Math.sin(at) * Math.sin(tilt) + Math.cos(at) * Math.cos(tilt) * Math.cos(hour) < 0;
    }

    // --- map ---

    /** Added to a sign's limit when the camera watches a red light. */
    static final int LIGHT = 1000;

    static int sign(int[] cam) {
        return cam[2] + ("S".equals(Radars.typeOf(cam)) ? LIGHT : 0);
    }

    /** A small traffic light over the sign's lower right corner; the limit stays readable. */
    static void drawLight(Bitmap sign) {
        Canvas c = new Canvas(sign);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float s = sign.getWidth(), right = s, left = s * 0.72f, top = s * 0.36f, bottom = s;
        p.setColor(Color.WHITE);
        c.drawRoundRect(left, top, right, bottom, s * 0.09f, s * 0.09f, p);
        float edge = s * 0.03f, x = (left + right) / 2, step = (bottom - top - 2 * edge) / 3;
        p.setColor(Color.BLACK);
        c.drawRoundRect(left + edge, top + edge, right - edge, bottom - edge, s * 0.07f, s * 0.07f, p);
        int[] colors = {0xFFFF3B30, 0xFFFFC107, 0xFF34C759};
        for (int i = 0; i < 3; i++) {
            p.setColor(colors[i]);
            c.drawCircle(x, top + edge + step * (i + 0.5f), s * 0.075f, p);
        }
    }

    /** Forsigh hides the cameras Waze already has, country by country. A live one is never among them. */
    static boolean onMap(int[] cam) {
        return cam[4] == BLITZER || WazeCameras.missingInWaze(cam);
    }

    /** The live cameras before the others, so a Lufop zone never takes the place of one on the map. */
    static List<int[]> liveFirst(List<int[]> cams) {
        List<int[]> out = new ArrayList<>();
        for (int[] c : cams) if (c[4] == BLITZER) out.add(c);
        for (int[] c : cams) if (c[4] != BLITZER) out.add(c);
        return out;
    }

    /** True when a sign already on the map is closer to {@code cam} than {@code metres}. */
    static boolean crowded(int[] cam, List<int[]> shown, double metres) {
        double cos = Math.cos(Math.toRadians(cam[0] / 1e6));
        for (int[] s : shown) {
            double north = (s[0] - cam[0]) * 0.11132, east = (s[1] - cam[1]) * 0.11132 * cos;
            if (north * north + east * east < metres * metres) return true;
        }
        return false;
    }
}
