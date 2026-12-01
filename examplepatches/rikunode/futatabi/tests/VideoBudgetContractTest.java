import dev.rikunode.futatabi.video.VideoBudget;

public final class VideoBudgetContractTest {
    private static int count;
    private static void check(boolean result) {
        if (!result) throw new AssertionError("case " + count);
        count++;
    }
    private static void rejected(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { count++; return; }
        throw new AssertionError("Expected rejection");
    }
    public static void main(String[] args) {
        check(VideoBudget.hardLimit(VideoBudget.IMG_LIMIT) == 3_000_000);
        check(VideoBudget.hardLimit(VideoBudget.MAY_LIMIT) == 3_000_000);
        check(VideoBudget.hardLimit(0) == 3_000_000);
        check(VideoBudget.hardLimit(1_000_000) == 1_000_000);
        check(VideoBudget.target(VideoBudget.IMG_LIMIT) == 2_850_000);
        check(!VideoBudget.needsCompression(3_000_000, VideoBudget.IMG_LIMIT));
        check(VideoBudget.needsCompression(3_000_001, VideoBudget.IMG_LIMIT));
        check(VideoBudget.accepts(3_000_000, VideoBudget.IMG_LIMIT));
        check(!VideoBudget.accepts(3_000_001, VideoBudget.IMG_LIMIT));
        check(!VideoBudget.accepts(0, VideoBudget.IMG_LIMIT));
        rejected(() -> VideoBudget.needsCompression(-1, 0));
        VideoBudget.Plan a = VideoBudget.plan(3840, 2160, 11_000_000, 180_000, VideoBudget.IMG_LIMIT, 0);
        VideoBudget.Plan b = VideoBudget.plan(3840, 2160, 11_000_000, 180_000, VideoBudget.IMG_LIMIT, 1);
        VideoBudget.Plan c = VideoBudget.plan(3840, 2160, 11_000_000, 180_000, VideoBudget.IMG_LIMIT, 2);
        check(a.width == 1280 && a.height == 720);
        check(b.width == 852 && b.height == 480);
        check(c.width == 640 && c.height == 360);
        check(a.bitrate > b.bitrate && b.bitrate > c.bitrate);
        check(a.bitrate * 11L / 8 + 180_000 < 2_850_000);
        VideoBudget.Plan portrait = VideoBudget.plan(2160, 3840, 11_000_000, 0, 0, 0);
        check(portrait.width == 720 && portrait.height == 1280);
        VideoBudget.Plan small = VideoBudget.plan(320, 240, 11_000_000, 0, 0, 0);
        check(small.width == 320 && small.height == 240);
        rejected(() -> VideoBudget.plan(1920, 1080, 11_000_000, 3_000_000, 0, 0));
        rejected(() -> VideoBudget.plan(1920, 1080, 1_000_000_000L, 0, 0, 0));
        rejected(() -> VideoBudget.plan(1920, 1080, 0, 0, 0, 0));
        rejected(() -> VideoBudget.plan(1920, 1080, 11_000_000, 0, 0, 3));
        System.out.println("PASS " + count + " video budget assertions");
    }
}
