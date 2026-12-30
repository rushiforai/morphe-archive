package app.ch4s3r.extension.oebb;

import java.util.List;

public final class PlatformLayout {
    public enum StoppingPointPosition { TOP, MIDDLE, BACK }

    public final List<PlatformSector> sectors;
    public final double stoppingPointDistanceInMeters;
    public final StoppingPointPosition stoppingPointPosition;
    public final boolean departsTowardsFront;

    public PlatformLayout(
            List<PlatformSector> sectors,
            double stoppingPointDistanceInMeters,
            StoppingPointPosition stoppingPointPosition,
            boolean departsTowardsFront
    ) {
        this.sectors = sectors;
        this.stoppingPointDistanceInMeters = stoppingPointDistanceInMeters;
        this.stoppingPointPosition = stoppingPointPosition;
        this.departsTowardsFront = departsTowardsFront;
    }
}
