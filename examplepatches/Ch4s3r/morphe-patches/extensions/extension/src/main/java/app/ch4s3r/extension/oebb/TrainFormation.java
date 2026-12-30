package app.ch4s3r.extension.oebb;

import java.util.List;

public final class TrainFormation {
    public final String platformName;
    public final List<Coach> coaches;
    public final PlatformLayout platformLayout;

    public TrainFormation(String platformName, List<Coach> coaches, PlatformLayout platformLayout) {
        this.platformName = platformName;
        this.coaches = coaches;
        this.platformLayout = platformLayout;
    }
}
