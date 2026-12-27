package tw.maps;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Prints what the app makes of the lists, for test_camera_points.py to compare with. Not part of the app. */
final class AppReads {
    public static void main(String[] files) throws Exception {
        byte[] cameras = Files.readAllBytes(Path.of(files[0])), directions = Files.readAllBytes(Path.of(files[1])),
                points = Files.readAllBytes(Path.of(files[2]));
        StringBuilder out = new StringBuilder();
        for (SpeedCameraData list : new SpeedCameraData[] {SpeedCameraData.parse(cameras, directions), SpeedCameraData.parse(points)}) {
            for (SpeedCameraData.Camera c : list.cameras) {
                out.append(String.format(Locale.ROOT, "camera\t%s\t%s\t%.6f\t%.6f\t%d\t%d\t%d\t%s\t%s\n", c.id, c.type, c.lat, c.lng,
                        c.heading, c.width, c.limit, c.road, String.join(" ", c.kinds)));
            }
        }
        for (SpeedZone z : SpeedZones.parse(cameras, points).zones) {
            out.append(String.format(Locale.ROOT, "zone\t%s\t%s\t%.1f\t%d\t%d\t%.6f\t%.6f\t%.1f\t%.6f\t%.6f\t%.1f\t%b\n", z.id, z.road, z.length, z.limit,
                    z.heading, z.lat, z.lng, z.at, z.farLat, z.farLng, z.farAt, z.checked));
        }
        Files.writeString(Path.of(files[3]), out);
    }
}
