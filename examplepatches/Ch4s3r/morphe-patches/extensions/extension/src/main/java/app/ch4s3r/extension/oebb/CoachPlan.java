package app.ch4s3r.extension.oebb;

import app.ch4s3r.extension.oebb.storage.CoachPlanEntry;
import app.ch4s3r.extension.oebb.storage.FeatureEntry;
import app.ch4s3r.extension.oebb.storage.FeatureKind;
import app.ch4s3r.extension.oebb.storage.SeatEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class CoachPlan {
    public final int coachNumber;
    public final int neighbourCoachNumber;
    public final boolean highXTowardsNeighbour;
    public final double length;
    public final double width;
    public final List<SeatMapCoach.SeatPlace> seats;
    public final List<Double> doorPositions;
    public final List<String> reservedSeats;
    public final List<SeatMapCoach.Feature> features;

    CoachPlan(int coachNumber, int neighbourCoachNumber, boolean highXTowardsNeighbour, double length, double width,
              List<SeatMapCoach.SeatPlace> seats, List<Double> doorPositions, List<String> reservedSeats,
              List<SeatMapCoach.Feature> features) {
        this.features = features;
        this.coachNumber = coachNumber;
        this.neighbourCoachNumber = neighbourCoachNumber;
        this.highXTowardsNeighbour = highXTowardsNeighbour;
        this.length = length;
        this.width = width;
        this.seats = seats;
        this.doorPositions = doorPositions;
        this.reservedSeats = reservedSeats;
    }

    public static CoachPlan of(List<SeatMapCoach> coachesInTrainOrder, int coachNumber, List<String> seatNumbers) {
        for (int index = 0; index < coachesInTrainOrder.size(); index++) {
            SeatMapCoach coach = coachesInTrainOrder.get(index);
            if (coach.number != coachNumber) {
                continue;
            }
            boolean hasNextCoach = index + 1 < coachesInTrainOrder.size();
            if (!hasNextCoach && index == 0) {
                return null;
            }
            int neighbour = hasNextCoach ? coachesInTrainOrder.get(index + 1).number : coachesInTrainOrder.get(index - 1).number;
            boolean highXTowardsNextCoach = !coach.turnedAround;
            boolean highXTowardsNeighbour = hasNextCoach == highXTowardsNextCoach;
            List<String> reserved = new ArrayList<>();
            for (String seatNumber : seatNumbers) {
                if (coach.seats.containsKey(seatNumber)) {
                    reserved.add(seatNumber);
                }
            }
            if (reserved.isEmpty()) {
                return null;
            }
            return new CoachPlan(coachNumber, neighbour, highXTowardsNeighbour, coach.lengthInLayoutUnits,
                    coach.widthInLayoutUnits, new ArrayList<>(coach.seats.values()), coach.doorPositions, reserved, coach.features);
        }
        return null;
    }

    public static CoachPlan layoutOf(List<SeatMapCoach> coachesInTrainOrder, int coachNumber) {
        for (int index = 0; index < coachesInTrainOrder.size(); index++) {
            SeatMapCoach coach = coachesInTrainOrder.get(index);
            if (coach.number != coachNumber) {
                continue;
            }
            boolean hasNextCoach = index + 1 < coachesInTrainOrder.size();
            if (!hasNextCoach && index == 0) {
                return null;
            }
            int neighbour = hasNextCoach ? coachesInTrainOrder.get(index + 1).number : coachesInTrainOrder.get(index - 1).number;
            boolean highXTowardsNeighbour = hasNextCoach == !coach.turnedAround;
            return new CoachPlan(coachNumber, neighbour, highXTowardsNeighbour, coach.lengthInLayoutUnits,
                    coach.widthInLayoutUnits, new ArrayList<>(coach.seats.values()), coach.doorPositions,
                    new ArrayList<>(), coach.features);
        }
        return null;
    }

    public CoachPlan forCoach(int otherCoachNumber) {
        int neighbourOffset = neighbourCoachNumber - coachNumber;
        return new CoachPlan(otherCoachNumber, otherCoachNumber + neighbourOffset, highXTowardsNeighbour, length, width,
                seats, doorPositions, reservedSeats, features);
    }

    public CoachPlan withReservedSeats(List<String> seatNumbers) {
        List<String> reserved = new ArrayList<>();
        for (SeatMapCoach.SeatPlace seat : seats) {
            if (seatNumbers.contains(seat.number) && !reserved.contains(seat.number)) {
                reserved.add(seat.number);
            }
        }
        if (reserved.isEmpty()) {
            return this;
        }
        reserved.sort((first, second) -> Integer.compare(seatNumbers.indexOf(first), seatNumbers.indexOf(second)));
        return new CoachPlan(coachNumber, neighbourCoachNumber, highXTowardsNeighbour, length, width, seats, doorPositions, reserved, features);
    }

    public SeatMapCoach.SeatPlace firstReservedSeat() {
        for (SeatMapCoach.SeatPlace seat : seats) {
            if (seat.number.equals(reservedSeats.get(0))) {
                return seat;
            }
        }
        return null;
    }

    public boolean isReserved(SeatMapCoach.SeatPlace seat) {
        return reservedSeats.contains(seat.number);
    }

    public double fractionTowardsNeighbour(double layoutX) {
        double fraction = layoutX / length;
        return highXTowardsNeighbour ? fraction : 1 - fraction;
    }

    public CoachPlanEntry toEntry() {
        CoachPlanEntry.Builder entry = CoachPlanEntry.newBuilder()
                .setCoachNumber(coachNumber)
                .setNeighbourCoachNumber(neighbourCoachNumber)
                .setHighXTowardsNeighbour(highXTowardsNeighbour)
                .setLength(length)
                .setWidth(width)
                .addAllDoorPositions(doorPositions)
                .addAllReservedSeats(reservedSeats);
        for (SeatMapCoach.SeatPlace seat : seats) {
            entry.addSeats(SeatEntry.newBuilder().setNumber(seat.number).setX(seat.x).setY(seat.y)
                    .setWidth(seat.width).setHeight(seat.height));
        }
        for (SeatMapCoach.Feature feature : features) {
            entry.addFeatures(FeatureEntry.newBuilder().setKind(featureKindEntry(feature.kind)).setX(feature.x)
                    .setY(feature.y).setWidth(feature.width).setHeight(feature.height));
        }
        return entry.build();
    }

    public static CoachPlan fromEntry(CoachPlanEntry entry) {
        List<SeatMapCoach.SeatPlace> seats = new ArrayList<>();
        for (SeatEntry seat : entry.getSeatsList()) {
            seats.add(new SeatMapCoach.SeatPlace(seat.getNumber(), seat.getX(), seat.getY(), seat.getWidth(), seat.getHeight()));
        }
        List<SeatMapCoach.Feature> features = new ArrayList<>();
        for (FeatureEntry feature : entry.getFeaturesList()) {
            SeatMapCoach.FeatureKind kind = featureKind(feature.getKind());
            if (kind != null) {
                features.add(new SeatMapCoach.Feature(kind, feature.getX(), feature.getY(), feature.getWidth(), feature.getHeight()));
            }
        }
        return new CoachPlan(entry.getCoachNumber(), entry.getNeighbourCoachNumber(), entry.getHighXTowardsNeighbour(),
                entry.getLength(), entry.getWidth(), seats, new ArrayList<>(entry.getDoorPositionsList()),
                new ArrayList<>(entry.getReservedSeatsList()), features);
    }

    private static FeatureKind featureKindEntry(SeatMapCoach.FeatureKind kind) {
        switch (kind) {
            case TABLE:
                return FeatureKind.FEATURE_KIND_TABLE;
            case WALL:
                return FeatureKind.FEATURE_KIND_WALL;
            case LUGGAGE:
                return FeatureKind.FEATURE_KIND_LUGGAGE;
            default:
                return FeatureKind.FEATURE_KIND_WINDOW;
        }
    }

    private static SeatMapCoach.FeatureKind featureKind(FeatureKind kind) {
        switch (kind) {
            case FEATURE_KIND_TABLE:
                return SeatMapCoach.FeatureKind.TABLE;
            case FEATURE_KIND_WALL:
                return SeatMapCoach.FeatureKind.WALL;
            case FEATURE_KIND_WINDOW:
                return SeatMapCoach.FeatureKind.WINDOW;
            case FEATURE_KIND_LUGGAGE:
                return SeatMapCoach.FeatureKind.LUGGAGE;
            default:
                return null;
        }
    }

    public static CoachPlan fromLegacyJson(String text) {
        if (text == null) {
            return null;
        }
        try {
            JSONObject plan = new JSONObject(text);
            List<SeatMapCoach.SeatPlace> seats = new ArrayList<>();
            JSONArray seatsJson = plan.getJSONArray("seats");
            for (int index = 0; index < seatsJson.length(); index++) {
                JSONArray seat = seatsJson.getJSONArray(index);
                seats.add(new SeatMapCoach.SeatPlace(seat.getString(0), seat.getDouble(1), seat.getDouble(2),
                        seat.getDouble(3), seat.getDouble(4)));
            }
            List<Double> doors = new ArrayList<>();
            JSONArray doorsJson = plan.getJSONArray("doors");
            for (int index = 0; index < doorsJson.length(); index++) {
                doors.add(doorsJson.getDouble(index));
            }
            List<String> reserved = new ArrayList<>();
            JSONArray reservedJson = plan.getJSONArray("reserved");
            for (int index = 0; index < reservedJson.length(); index++) {
                reserved.add(reservedJson.getString(index));
            }
            List<SeatMapCoach.Feature> features = new ArrayList<>();
            JSONArray featuresJson = plan.optJSONArray("features");
            for (int index = 0; featuresJson != null && index < featuresJson.length(); index++) {
                JSONArray feature = featuresJson.getJSONArray(index);
                features.add(new SeatMapCoach.Feature(SeatMapCoach.FeatureKind.valueOf(feature.getString(0)),
                        feature.getDouble(1), feature.getDouble(2), feature.getDouble(3), feature.getDouble(4)));
            }
            return new CoachPlan(plan.getInt("coach"), plan.getInt("neighbour"), plan.getBoolean("highXTowardsNeighbour"),
                    plan.getDouble("length"), plan.getDouble("width"), seats, doors, reserved, features);
        } catch (JSONException | IllegalArgumentException corrupted) {
            return null;
        }
    }
}
