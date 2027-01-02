package app.dutchpharaoh.extension.maps;

/**
 * The camera of Google Maps, over a ball with radius 1 around the origin. The z axis goes through the
 * north pole and the x axis through 0 degrees east. No Android in here, so it can be tested anywhere.
 */
final class GlobeCamera {
    /** Maps' own vertical field of view. */
    private static final double HALF_VIEW = Math.toRadians(15);

    final float[] matrix = new float[16];
    final double[] eye = new double[3], forward = new double[3], right = new double[3], up = new double[3];
    /** Half of the view's width and height at distance 1. */
    final double halfWidth, halfHeight = Math.tan(HALF_VIEW);
    /** The ball's radius in pixels, straight below the camera. */
    final double radius;
    private final double horizon, eyeDistance, distance;
    private final double[][] sides = new double[4][3];

    GlobeCamera(double latitude, double longitude, double bearing, double tilt, double zoom,
                double width, double height, double density) {
        double lat = Math.toRadians(latitude), lng = Math.toRadians(longitude);
        double turn = Math.toRadians(bearing), lean = Math.toRadians(tilt);

        radius = 256 * Math.pow(2, zoom) / (2 * Math.PI) * stretch(latitude, zoom) * density;
        distance = height / 2 / halfHeight / radius;

        double[] centre = {Math.cos(lat) * Math.cos(lng), Math.cos(lat) * Math.sin(lng), Math.sin(lat)};
        double[] east = {-Math.sin(lng), Math.cos(lng), 0};
        double[] north = {-Math.sin(lat) * Math.cos(lng), -Math.sin(lat) * Math.sin(lng), Math.cos(lat)};
        for (int i = 0; i < 3; i++) {
            double ahead = north[i] * Math.cos(turn) + east[i] * Math.sin(turn);
            right[i] = east[i] * Math.cos(turn) - north[i] * Math.sin(turn);
            forward[i] = ahead * Math.sin(lean) - centre[i] * Math.cos(lean);
            up[i] = ahead * Math.cos(lean) + centre[i] * Math.sin(lean);
            eye[i] = centre[i] - forward[i] * distance;
        }
        halfWidth = halfHeight * width / height;
        eyeDistance = Math.sqrt(dot(eye, eye));
        horizon = Math.acos(1 / Math.max(eyeDistance, 1.0000001));

        double near = Math.max((eyeDistance - 1) * 0.5, 1e-4), far = eyeDistance + 1.5;
        double depth = (far + near) / (near - far), depthShift = 2 * far * near / (near - far);
        for (int column = 0; column < 4; column++) {
            double x = column < 3 ? right[column] : -dot(right, eye);
            double y = column < 3 ? up[column] : -dot(up, eye);
            double z = column < 3 ? -forward[column] : dot(forward, eye);
            matrix[column * 4] = (float) (x / halfWidth);
            matrix[column * 4 + 1] = (float) (y / halfHeight);
            matrix[column * 4 + 2] = (float) (z * depth + (column == 3 ? depthShift : 0));
            matrix[column * 4 + 3] = (float) -z;
        }
        side(0, right, halfWidth, 1);
        side(1, right, halfWidth, -1);
        side(2, up, halfHeight, 1);
        side(3, up, halfHeight, -1);
    }

    /**
     * A flat map is stretched away from the equator. Follow that near the switch to the flat map,
     * so that places keep their size, and let go of it further out, so that the ball keeps its own.
     */
    static double stretch(double latitude, double zoom) {
        double t = Math.max(0, Math.min(1, (zoom - 2.5) / 1.5));
        t = t * t * (3 - 2 * t);
        return 1 + t * (1 / Math.cos(Math.toRadians(Math.min(Math.abs(latitude), 80))) - 1);
    }

    /** What to add to the zoom for Maps' own globe, to make it as large as this one. */
    static double forMaps(double latitude, double zoom) {
        return Math.log(stretch(latitude, zoom)) / Math.log(2);
    }

    /** Points to the inside of one side of the view. */
    private void side(int index, double[] axis, double half, int sign) {
        double length = Math.sqrt(1 + half * half);
        for (int i = 0; i < 3; i++) sides[index][i] = (forward[i] * half + axis[i] * sign) / length;
    }

    /** Whether a tile of 256 pixels is about as sharp as the screen, at the place where it is. */
    boolean sharp(int level, int x, int y) {
        if (level < 2) return false;
        double n = 1 << level;
        // Its side nearest to the equator is its longest.
        double lat = latitudeOf((y < n / 2 ? y + 1 : y) / n);
        double[] middle = point(latitudeOf((y + 0.5) / n), (x + 0.5) / n * 2 * Math.PI - Math.PI);
        double away = 0;
        for (int i = 0; i < 3; i++) away += (middle[i] - eye[i]) * (middle[i] - eye[i]);
        double reach = Math.PI / n * Math.cos(lat);
        double across = 2 * reach * radius * distance / Math.max(Math.sqrt(away) - reach, distance * 0.7);
        return across <= 256 * 1.25;
    }

    /** Whether any of a tile may be in view. Errs on the side of yes. */
    boolean sees(int level, int x, int y) {
        if (level < 2) return true;
        double n = 1 << level;
        double top = y == 0 ? Math.PI / 2 : latitudeOf(y / n), bottom = y == n - 1 ? -Math.PI / 2 : latitudeOf((y + 1) / n);
        double middle = (top + bottom) / 2, lng = (x + 0.5) / n * 2 * Math.PI - Math.PI;
        double[] centre = point(middle, lng);
        double reach = 0;
        for (double lat : new double[] {top, middle, bottom}) {
            reach = Math.max(reach, Math.acos(clamp(dot(centre, point(lat, lng + Math.PI / n)))));
        }
        if (Math.acos(clamp(dot(centre, eye) / eyeDistance)) > horizon + reach) return false;
        double size = 2 * Math.sin(Math.min(reach, Math.PI / 2) / 2) + 1e-6;
        for (double[] side : sides) {
            if (dot(centre, side) - dot(eye, side) < -size) return false;
        }
        return true;
    }

    /** Whether a point on the ball is on this side of the horizon, with a margin to stay clear of the edge. */
    boolean faces(double[] point, double margin) {
        return dot(point, eye) > 1 + margin * (eyeDistance - 1);
    }

    /** Where a point is on the screen: -1 to 1, right and up. */
    double[] project(double[] p) {
        double[] out = new double[4];
        for (int row = 0; row < 4; row++) out[row] = matrix[row] * p[0] + matrix[4 + row] * p[1] + matrix[8 + row] * p[2] + matrix[12 + row];
        return new double[] {out[0] / out[3], out[1] / out[3]};
    }

    static double[] place(double latitude, double longitude) {
        return point(Math.toRadians(latitude), Math.toRadians(longitude));
    }

    /** Latitude of a height on the square world map: 0 at the top, 1 at the bottom. */
    static double latitudeOf(double y) {
        return Math.atan(Math.sinh(Math.PI * (1 - 2 * y)));
    }

    private static double[] point(double lat, double lng) {
        return new double[] {Math.cos(lat) * Math.cos(lng), Math.cos(lat) * Math.sin(lng), Math.sin(lat)};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static double clamp(double v) {
        return Math.max(-1, Math.min(1, v));
    }
}
