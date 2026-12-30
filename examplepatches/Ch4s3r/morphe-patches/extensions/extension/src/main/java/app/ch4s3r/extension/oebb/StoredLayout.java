package app.ch4s3r.extension.oebb;

import app.ch4s3r.extension.oebb.storage.LayoutEntry;

import java.util.Set;
import java.util.TreeSet;

public final class StoredLayout {
    public final String layoutId;
    public final int seatCount;
    public final Set<String> classes;
    public final int positionInSet;
    public final String learnedFrom;
    public final CoachPlan plan;

    public StoredLayout(String layoutId, int seatCount, Set<String> classes, int positionInSet, String learnedFrom, CoachPlan plan) {
        this.layoutId = layoutId;
        this.seatCount = seatCount;
        this.classes = classes;
        this.positionInSet = positionInSet;
        this.learnedFrom = learnedFrom;
        this.plan = plan;
    }

    public static StoredLayout learnedFrom(SeatMapCoach coach, CoachPlan layoutPlan, String trainAndDate) {
        return new StoredLayout(coach.layoutId, coach.seats.size(), coach.classes, coach.number % 10, trainAndDate, layoutPlan);
    }

    public LayoutEntry toEntry() {
        return LayoutEntry.newBuilder()
                .setLayoutId(layoutId)
                .setSeatCount(seatCount)
                .addAllSeatClasses(classes)
                .setPositionInSet(positionInSet)
                .setLearnedFrom(learnedFrom)
                .setPlan(plan.toEntry())
                .build();
    }

    public static StoredLayout fromEntry(LayoutEntry entry) {
        return new StoredLayout(entry.getLayoutId(), entry.getSeatCount(), new TreeSet<>(entry.getSeatClassesList()),
                entry.getPositionInSet(), entry.getLearnedFrom(), CoachPlan.fromEntry(entry.getPlan()));
    }
}
