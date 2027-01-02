package app.dutchpharaoh.extension.maps;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Which names are on the globe and where, and the border lines. No Android in here. */
final class Labels {
    static final class Label {
        final String text;
        /** The zoom it first shows at. */
        final double from;
        final boolean sea;
        final double[] place;
        /** Set by whoever makes the picture. */
        int texture, width, height;
        /** Middle on the screen, in pixels from the left and top. */
        float x, y;

        Label(String text, double from, boolean sea, double latitude, double longitude) {
            this.text = text;
            this.from = from;
            this.sea = sea;
            place = GlobeCamera.place(latitude, longitude);
        }
    }

    interface Measure {
        /** Fills in width and height. */
        void size(Label label);
    }

    private final List<Label> labels = new ArrayList<>();

    Labels(Locale locale) {
        boolean dutch = "nl".equals(locale.getLanguage());
        for (String line : World.SEAS.split(";")) {
            String[] part = line.split(",");
            labels.add(new Label(part[dutch ? 1 : 2], Double.parseDouble(part[0]), true,
                    Double.parseDouble(part[3]), Double.parseDouble(part[4])));
        }
        for (String line : World.COUNTRIES.split(";")) {
            String[] part = line.split(",");
            String name = new Locale("", part[1]).getDisplayCountry(locale);
            if (name.isEmpty() || name.equals(part[1])) continue;
            // Your own country is always worth naming.
            double from = part[1].equals(locale.getCountry()) ? 0 : Double.parseDouble(part[0]);
            labels.add(new Label(name, from, false,
                    Double.parseDouble(part[2]), Double.parseDouble(part[3])));
        }
        // First come, first served, so that the most important names get their place. This keeps the
        // order of names that show at the same zoom.
        Collections.sort(labels, (a, b) -> Double.compare(a.from, b.from));
    }

    /** The names to draw now, without any two on top of each other. "dot" may be null. */
    List<Label> choose(GlobeCamera view, double zoom, float width, float height, float space, Label dot, Measure measure) {
        List<Label> chosen = new ArrayList<>();
        for (Label label : labels) {
            if (label.from > zoom + 0.6) break;
            if (!view.faces(label.place, 0.12)) continue;
            double[] at = view.project(label.place);
            if (Math.abs(at[0]) > 1.1 || Math.abs(at[1]) > 1.1) continue;
            measure.size(label);
            label.x = (float) (at[0] + 1) / 2 * width;
            label.y = (float) (1 - at[1]) / 2 * height;
            // Beside the dot for where you are, not under it; right below it when they share their place.
            if (dot != null && touch(label, dot, 0)) {
                float aside = label.x - dot.x;
                if (Math.abs(aside) < dot.width) label.y = dot.y + (label.height + dot.height) / 2f;
                else label.x = dot.x + Math.signum(aside) * (label.width + dot.width) / 2f;
            }
            // Taken? Then a little lower or higher will do as well.
            float y = label.y;
            for (int shift : new int[] {0, 1, -1}) {
                label.y = y + shift * (label.height + space / 2);
                if (free(label, chosen, dot, space)) {
                    chosen.add(label);
                    break;
                }
            }
        }
        return chosen;
    }

    private static boolean free(Label label, List<Label> chosen, Label dot, float space) {
        if (dot != null && touch(label, dot, -1)) return false;
        for (Label other : chosen) if (touch(label, other, space)) return false;
        return true;
    }

    static boolean touch(Label a, Label b, float space) {
        return Math.abs(a.x - b.x) < (a.width + b.width) / 2f + space
                && Math.abs(a.y - b.y) < (a.height + b.height) / 2f + space / 2;
    }

    /** Pairs of points on the ball, three numbers each. */
    static float[] borders() {
        StringBuilder text = new StringBuilder();
        for (String part : World.BORDERS) text.append(part);
        byte[] data = Base64.getDecoder().decode(text.toString());
        int[] at = {0};
        float[] out = new float[4096];
        int size = 0;
        while (at[0] < data.length) {
            int count = number(data, at), longitude = 0, latitude = 0;
            double[] before = null;
            for (int i = 0; i < count; i++) {
                longitude += step(data, at);
                latitude += step(data, at);
                double[] now = GlobeCamera.place(latitude / 100.0, longitude / 100.0);
                if (before != null) {
                    if (size + 6 > out.length) out = java.util.Arrays.copyOf(out, out.length * 2);
                    for (int k = 0; k < 3; k++) {
                        out[size + k] = (float) before[k];
                        out[size + 3 + k] = (float) now[k];
                    }
                    size += 6;
                }
                before = now;
            }
        }
        return java.util.Arrays.copyOf(out, size);
    }

    private static int number(byte[] data, int[] at) {
        int value = 0;
        for (int shift = 0; ; shift += 7) {
            byte next = data[at[0]++];
            value |= (next & 0x7f) << shift;
            if (next >= 0) return value;
        }
    }

    private static int step(byte[] data, int[] at) {
        int value = number(data, at);
        return value >>> 1 ^ -(value & 1);
    }
}
