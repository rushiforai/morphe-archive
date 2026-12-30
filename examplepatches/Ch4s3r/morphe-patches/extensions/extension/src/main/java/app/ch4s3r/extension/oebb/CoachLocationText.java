package app.ch4s3r.extension.oebb;

public final class CoachLocationText {
    private CoachLocationText() {
    }

    public static String describe(CoachLocation location, boolean german) {
        StringBuilder text = new StringBuilder();
        if (location.platformName != null && !location.platformName.isEmpty()) {
            text.append(german ? "Bahnsteig " : "Platform ").append(location.platformName).append(" · ");
        }
        if (location.sectorName != null) {
            text.append(german ? "Sektor " : "Sector ").append(location.sectorName).append(" · ");
        }
        if (german) {
            text.append(location.position).append(". von ").append(location.coachCount).append(" Wagen");
        } else {
            text.append(englishOrdinal(location.position)).append(" of ").append(location.coachCount).append(" coaches");
        }
        if (location.firstSectorName != null) {
            text.append(german ? " ab Sektor " : " from sector ").append(location.firstSectorName);
        }
        return text.toString();
    }

    public static String sectorTitle(FormationDiagram diagram, boolean german) {
        String sector = diagram.reservedCoachSector();
        if (sector == null) {
            return null;
        }
        return german ? "Zu Sektor " + sector + " gehen" : "Go to sector " + sector;
    }

    public static String platformLabel(String platformName, boolean german) {
        if (platformName == null || platformName.isEmpty()) {
            return null;
        }
        return (german ? "Bahnsteig " : "Platform ") + platformName;
    }

    public static String seatLine(String reservationDescription, boolean german) {
        return reservationDescription
                .replace("accomm. no.", german ? "Platz" : "seat")
                .replace("accomm.", german ? "Platz" : "seat")
                .replaceFirst(",\\s*", " · ");
    }

    public static String boardingHint(FormationDiagram diagram, boolean german) {
        Double doorMeters = diagram.nearestDoorInMeters;
        FormationDiagram.CoachBox coach = doorMeters == null ? null : diagram.coachAt(doorMeters);
        if (coach == null) {
            return null;
        }
        boolean doorAtLowerEnd = doorMeters < coach.startInMeters + coach.lengthInMeters / 2;
        if (diagram.sectors.isEmpty()) {
            return german
                    ? "Nächste Tür zum Platz: " + (doorAtLowerEnd ? "linkes" : "rechtes") + " Wagenende (Pin)"
                    : "Door nearest your seat: " + (doorAtLowerEnd ? "left" : "right") + " end of the coach (pin)";
        }
        String towardsSector = doorAtLowerEnd
                ? diagram.sectors.get(0).name
                : diagram.sectors.get(diagram.sectors.size() - 1).name;
        return german
                ? "Nächste Tür zum Platz: Richtung Sektor " + towardsSector
                : "Door nearest your seat: towards sector " + towardsSector;
    }

    public static String coachMissing(boolean german) {
        return german ? "Wagenposition noch nicht verfügbar" : "Coach position not available yet";
    }

    private static String englishOrdinal(int number) {
        int lastTwoDigits = number % 100;
        if (lastTwoDigits >= 11 && lastTwoDigits <= 13) {
            return number + "th";
        }
        switch (number % 10) {
            case 1:
                return number + "st";
            case 2:
                return number + "nd";
            case 3:
                return number + "rd";
            default:
                return number + "th";
        }
    }
}
