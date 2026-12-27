import app.morphe.extension.chmate.LegacyAutoReloadTiming;

public final class VerifyLegacyAutoReloadTiming {
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        LegacyAutoReloadTiming timing = new LegacyAutoReloadTiming(10_000);
        timing.start(100_000, 95_000);
        timing.reading();
        check(!timing.due(104_999) && timing.due(105_000), "Deadline follows last load, even while reading");
        timing.loading();
        check(!timing.due(999_999), "No duplicate request while loading");
        timing.completed(true, 125_000);
        check(timing.intervalMillis() == 10_000, "First completion resets the adaptive sample");
        timing.loading(); timing.completed(true, 155_000);
        check(timing.intervalMillis() == 10_000, "Native signed delta clamps to minimum");
        check(!timing.due(164_999) && timing.due(165_000), "Deadline follows completion");
        timing.loading(); timing.completed(false, 176_000);
        check(timing.intervalMillis() == 10_000, "First empty result keeps interval");
        timing.loading(); timing.completed(false, 197_000);
        check(timing.intervalMillis() == 13_000, "Repeated empty result grows by 30 percent");
        timing.correctLastCompletion();
        check(timing.intervalMillis() == 10_000, "Late result does not count as empty");
        for (int i = 0; i < 100; i++) timing.completed(false, 200_000 + i);
        check(timing.intervalMillis() == 1_800_000, "Backoff is capped");
        LegacyAutoReloadTiming bottom = new LegacyAutoReloadTiming(10_000, true);
        bottom.start(100_000, 95_000);
        check(!bottom.due(200_000), "241 retains bottom-only behavior");
        bottom.bottom(200_000);
        check(!bottom.due(209_999) && bottom.due(210_000), "241 bottom wait");
        bottom.reading();
        check(!bottom.due(210_000), "241 reading cancels bottom wait");
        check(new LegacyAutoReloadTiming(1).intervalMillis() == 10_000, "Minimum ten seconds");
        check(new LegacyAutoReloadTiming(Long.MAX_VALUE).intervalMillis() == 1_800_000, "Maximum thirty minutes");
        check(LegacyAutoReloadTiming.durationMillis(10_000_000_000L << 1) == 10_000, "Decode nanoseconds");
        check(LegacyAutoReloadTiming.durationMillis((25_000L << 1) | 1) == 25_000, "Decode milliseconds");
        System.out.println("Legacy auto-reload timing: all checks passed");
    }
}
