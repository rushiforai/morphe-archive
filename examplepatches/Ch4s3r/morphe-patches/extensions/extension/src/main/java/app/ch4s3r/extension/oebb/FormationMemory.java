package app.ch4s3r.extension.oebb;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FormationMemory {
    private final Map<String, TrainFormation> lastKnownSeating = new ConcurrentHashMap<>();

    public TrainFormation keepLastKnownSeating(String trainKey, TrainFormation freshlyLoaded) {
        if (hasSeating(freshlyLoaded)) {
            lastKnownSeating.put(trainKey, freshlyLoaded);
            return freshlyLoaded;
        }
        return lastKnownSeating.get(trainKey);
    }

    public TrainFormation recall(String trainKey) {
        return lastKnownSeating.get(trainKey);
    }

    static boolean hasSeating(TrainFormation formation) {
        return formation != null && formation.coaches != null && !formation.coaches.isEmpty();
    }
}
