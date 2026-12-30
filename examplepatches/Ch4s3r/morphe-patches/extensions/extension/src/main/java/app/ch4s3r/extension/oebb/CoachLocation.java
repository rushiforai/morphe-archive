package app.ch4s3r.extension.oebb;

public final class CoachLocation {
    public final String platformName;
    public final String sectorName;
    public final String firstSectorName;
    public final int position;
    public final int coachCount;

    public CoachLocation(String platformName, String sectorName, String firstSectorName, int position, int coachCount) {
        this.platformName = platformName;
        this.sectorName = sectorName;
        this.firstSectorName = firstSectorName;
        this.position = position;
        this.coachCount = coachCount;
    }
}
