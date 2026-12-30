package app.ch4s3r.extension.oebb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FormationDiagram {
    public enum CoachKind { LOCOMOTIVE, COACH, RESERVED_COACH }

    public static final class CoachBox {
        public final double startInMeters;
        public final double lengthInMeters;
        public final int number;
        public final CoachKind kind;

        CoachBox(double startInMeters, double lengthInMeters, int number, CoachKind kind) {
            this.startInMeters = startInMeters;
            this.lengthInMeters = lengthInMeters;
            this.number = number;
            this.kind = kind;
        }
    }

    public static final class SectorBox {
        public final double startInMeters;
        public final double lengthInMeters;
        public final String name;

        SectorBox(double startInMeters, double lengthInMeters, String name) {
            this.startInMeters = startInMeters;
            this.lengthInMeters = lengthInMeters;
            this.name = name;
        }
    }

    public final List<SectorBox> sectors;
    public final List<CoachBox> coaches;
    public final double firstMeter;
    public final double lastMeter;
    public final Double nearestDoorInMeters;
    public final Double reservedSeatInMeters;
    public final CoachPlan coachPlan;
    public final boolean coachPlanHighXOnRight;
    public final Boolean departsTowardsStart;

    private FormationDiagram(List<SectorBox> sectors, List<CoachBox> coaches, double firstMeter, double lastMeter,
                             CoachPlan coachPlan, Boolean departsTowardsStart) {
        this.departsTowardsStart = departsTowardsStart;
        this.coachPlan = coachPlan;
        CoachBox planCoach = coachPlan == null ? null : coachBoxOf(coaches, coachPlan.coachNumber);
        CoachBox neighbourCoach = coachPlan == null ? null : coachBoxOf(coaches, coachPlan.neighbourCoachNumber);
        boolean placeable = planCoach != null && neighbourCoach != null;
        boolean neighbourOnRight = placeable && neighbourCoach.startInMeters > planCoach.startInMeters;
        this.coachPlanHighXOnRight = placeable && neighbourOnRight == coachPlan.highXTowardsNeighbour;
        this.nearestDoorInMeters = placeable ? metersAlong(planCoach, neighbourOnRight, coachPlan, nearestDoorX(coachPlan)) : null;
        SeatMapCoach.SeatPlace seat = placeable ? coachPlan.firstReservedSeat() : null;
        this.reservedSeatInMeters = seat == null ? null : metersAlong(planCoach, neighbourOnRight, coachPlan, seat.centerX());
        this.sectors = sectors;
        this.coaches = coaches;
        this.firstMeter = firstMeter;
        this.lastMeter = lastMeter;
    }

    public static FormationDiagram of(TrainFormation formation, Integer reservedCoachNumber) {
        return of(formation, reservedCoachNumber, null);
    }

    public static FormationDiagram of(TrainFormation formation, Integer reservedCoachNumber, CoachPlan coachPlan) {
        return of(formation, reservedCoachNumber, java.util.Collections.emptySet(), coachPlan);
    }

    public static FormationDiagram of(TrainFormation formation, Integer reservedCoachNumber,
                                      java.util.Set<Integer> otherReservedCoachNumbers, CoachPlan coachPlan) {
        PlatformLayout platform = formation.platformLayout;
        List<Coach> coachesFromPlatformStart = new ArrayList<>(formation.coaches);
        if (platform != null && !platform.departsTowardsFront) {
            Collections.reverse(coachesFromPlatformStart);
        }

        double trainLength = 0;
        for (Coach coach : coachesFromPlatformStart) {
            trainLength += coach.lengthInMeters;
        }
        double coachStart = platform == null ? 0 : CoachLocator.trainStartOnPlatform(platform, trainLength);
        List<CoachBox> coaches = new ArrayList<>();
        for (Coach coach : coachesFromPlatformStart) {
            CoachKind kind = kindOf(coach, reservedCoachNumber);
            if (kind == CoachKind.COACH && otherReservedCoachNumbers.contains(coach.number)) {
                kind = CoachKind.RESERVED_COACH;
            }
            coaches.add(new CoachBox(coachStart, coach.lengthInMeters, coach.number, kind));
            coachStart += coach.lengthInMeters;
        }

        double trainStart = coaches.isEmpty() ? 0 : coaches.get(0).startInMeters;
        double trainEnd = coachStart;
        List<SectorBox> sectors = new ArrayList<>();
        double sectorStart = 0;
        if (platform != null) {
            for (PlatformSector sector : platform.sectors) {
                double sectorEnd = sectorStart + sector.lengthInMeters;
                double visibleStart = Math.max(sectorStart, trainStart);
                double visibleEnd = Math.min(sectorEnd, trainEnd);
                if (visibleEnd > visibleStart) {
                    sectors.add(new SectorBox(visibleStart, visibleEnd - visibleStart, sector.name));
                }
                sectorStart = sectorEnd;
            }
        }

        double firstMeter = trainStart;
        double lastMeter = trainEnd;
        return new FormationDiagram(sectors, coaches, firstMeter, lastMeter, coachPlan,
                platform == null ? null : platform.departsTowardsFront);
    }

    private static CoachBox coachBoxOf(List<CoachBox> coaches, int coachNumber) {
        for (CoachBox coach : coaches) {
            if (coach.kind != CoachKind.LOCOMOTIVE && coach.number == coachNumber) {
                return coach;
            }
        }
        return null;
    }

    private static Double nearestDoorX(CoachPlan plan) {
        SeatMapCoach.SeatPlace seat = plan.firstReservedSeat();
        if (seat == null || plan.doorPositions.isEmpty()) {
            return null;
        }
        double nearest = plan.doorPositions.get(0);
        for (double doorX : plan.doorPositions) {
            if (Math.abs(doorX - seat.centerX()) < Math.abs(nearest - seat.centerX())) {
                nearest = doorX;
            }
        }
        return nearest;
    }

    private static Double metersAlong(CoachBox coach, boolean neighbourOnRight, CoachPlan plan, Double layoutX) {
        if (layoutX == null) {
            return null;
        }
        double fractionTowardsNeighbour = plan.fractionTowardsNeighbour(layoutX);
        double fractionAlongPlatform = neighbourOnRight ? fractionTowardsNeighbour : 1 - fractionTowardsNeighbour;
        return coach.startInMeters + fractionAlongPlatform * coach.lengthInMeters;
    }

    public String sectorAt(double meters) {
        if (sectors.isEmpty()) {
            return null;
        }
        for (SectorBox sector : sectors) {
            if (meters < sector.startInMeters + sector.lengthInMeters) {
                return sector.name;
            }
        }
        return sectors.get(sectors.size() - 1).name;
    }

    public String reservedCoachSector() {
        CoachBox primary = coachPlan == null ? null : coachBoxOf(coaches, coachPlan.coachNumber);
        if (primary != null) {
            return sectorAt(primary.startInMeters + primary.lengthInMeters / 2);
        }
        for (CoachBox coach : coaches) {
            if (coach.kind == CoachKind.RESERVED_COACH) {
                return sectorAt(coach.startInMeters + coach.lengthInMeters / 2);
            }
        }
        return null;
    }

    public CoachBox coachAt(double meters) {
        for (CoachBox coach : coaches) {
            if (meters >= coach.startInMeters && meters <= coach.startInMeters + coach.lengthInMeters) {
                return coach;
            }
        }
        return null;
    }

    private static CoachKind kindOf(Coach coach, Integer reservedCoachNumber) {
        if (coach.isLocomotive) {
            return CoachKind.LOCOMOTIVE;
        }
        if (reservedCoachNumber != null && coach.number == reservedCoachNumber) {
            return CoachKind.RESERVED_COACH;
        }
        return CoachKind.COACH;
    }
}
