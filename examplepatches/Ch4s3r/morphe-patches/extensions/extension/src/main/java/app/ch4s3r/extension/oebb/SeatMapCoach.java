package app.ch4s3r.extension.oebb;

import java.util.List;
import java.util.Map;

public final class SeatMapCoach {
    public static final class SeatPlace {
        public final String number;
        public final double x;
        public final double y;
        public final double width;
        public final double height;

        public SeatPlace(String number, double x, double y, double width, double height) {
            this.number = number;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public double centerX() {
            return x + width / 2;
        }
    }

    public enum FeatureKind { TABLE, WALL, WINDOW, LUGGAGE }

    public static final class Feature {
        public final FeatureKind kind;
        public final double x;
        public final double y;
        public final double width;
        public final double height;

        public Feature(FeatureKind kind, double x, double y, double width, double height) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    public final int number;
    public final double lengthInLayoutUnits;
    public final double widthInLayoutUnits;
    public final boolean turnedAround;
    public final Map<String, SeatPlace> seats;
    public final List<Double> doorPositions;
    public final List<Feature> features;
    public String layoutId = "";
    public java.util.Set<String> classes = new java.util.TreeSet<>();

    public SeatMapCoach(int number, double lengthInLayoutUnits, double widthInLayoutUnits, boolean turnedAround,
                        Map<String, SeatPlace> seats, List<Double> doorPositions, List<Feature> features) {
        this.features = features;
        this.number = number;
        this.lengthInLayoutUnits = lengthInLayoutUnits;
        this.widthInLayoutUnits = widthInLayoutUnits;
        this.turnedAround = turnedAround;
        this.seats = seats;
        this.doorPositions = doorPositions;
    }
}
