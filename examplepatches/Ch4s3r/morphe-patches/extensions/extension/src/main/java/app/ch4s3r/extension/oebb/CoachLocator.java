package app.ch4s3r.extension.oebb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CoachLocator {
    private CoachLocator() {
    }

    public static CoachLocation locate(TrainFormation formation, int coachNumber) {
        PlatformLayout platform = formation.platformLayout;
        List<Coach> coachesFromPlatformStart = new ArrayList<>(formation.coaches);
        if (platform != null && !platform.departsTowardsFront) {
            Collections.reverse(coachesFromPlatformStart);
        }

        double trainStartInMeters = platform == null ? 0 : trainStartOnPlatform(platform, totalLength(coachesFromPlatformStart));
        double coachStartInMeters = trainStartInMeters;
        int passengerCoachPosition = 0;
        int passengerCoachCount = 0;
        int reservedCoachPosition = 0;
        double reservedCoachMiddleInMeters = 0;

        for (Coach coach : coachesFromPlatformStart) {
            if (!coach.isLocomotive) {
                passengerCoachCount++;
                if (coach.number == coachNumber && reservedCoachPosition == 0) {
                    reservedCoachPosition = passengerCoachCount;
                    reservedCoachMiddleInMeters = coachStartInMeters + coach.lengthInMeters / 2;
                }
            }
            coachStartInMeters += coach.lengthInMeters;
        }

        if (reservedCoachPosition == 0) {
            return null;
        }

        String sectorName = platform == null ? null : sectorAt(platform.sectors, reservedCoachMiddleInMeters);
        String firstSectorName = platform == null || platform.sectors.isEmpty() ? null : platform.sectors.get(0).name;
        return new CoachLocation(formation.platformName, sectorName, firstSectorName, reservedCoachPosition, passengerCoachCount);
    }

    private static double totalLength(List<Coach> coaches) {
        double length = 0;
        for (Coach coach : coaches) {
            length += coach.lengthInMeters;
        }
        return length;
    }

    static double trainStartOnPlatform(PlatformLayout platform, double trainLengthInMeters) {
        double distance = platform.stoppingPointDistanceInMeters;
        switch (platform.stoppingPointPosition) {
            case TOP:
                return platform.departsTowardsFront ? distance : distance - trainLengthInMeters;
            case MIDDLE:
                return distance - trainLengthInMeters / 2;
            default:
                return platform.departsTowardsFront ? distance - trainLengthInMeters : distance;
        }
    }

    private static String sectorAt(List<PlatformSector> sectors, double positionInMeters) {
        if (sectors.isEmpty()) {
            return null;
        }
        double sectorEndInMeters = 0;
        for (PlatformSector sector : sectors) {
            sectorEndInMeters += sector.lengthInMeters;
            if (positionInMeters < sectorEndInMeters) {
                return sector.name;
            }
        }
        return sectors.get(sectors.size() - 1).name;
    }
}
