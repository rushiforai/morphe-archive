import app.morphe.extension.shared.patches.toolkit.OffloadAction;
import app.morphe.extension.shared.patches.toolkit.Reserve;
import app.morphe.extension.shared.patches.toolkit.SmartBatch;
import app.morphe.extension.shared.patches.toolkit.SmartBatchResult;
import app.morphe.extension.shared.patches.toolkit.StoragePlan;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.source.PhoneFolder;
import app.morphe.extension.shared.patches.toolkit.source.PhotosAlbum;
import app.morphe.extension.shared.patches.toolkit.source.Source;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class StoragePlanTest {
    private static final long MB = 1024L * 1024L;
    private static final long GB = 1024L * MB;
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static MediaItem item(String key, long size) {
        return new MediaItem("dk-" + key, key, key + ".jpg", size, size, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    private static StoragePlan plan(long total, long free) {
        return StoragePlan.Companion.forDownload(total, free);
    }

    public static void main(String[] args) {
        check(plan(1000 * MB, 1550 * MB) == StoragePlan.Fits.INSTANCE, "Size plus 5% plus 500 MB fits");
        check(plan(0L, 0L) == StoragePlan.Fits.INSTANCE, "An unsized download fits");
        StoragePlan short1 = plan(1000 * MB, 1549 * MB);
        check(short1 instanceof StoragePlan.TooBig
                        && ((StoragePlan.TooBig) short1).getNeededBytes() == 1550 * MB
                        && ((StoragePlan.TooBig) short1).getFreeBytes() == 1549 * MB,
                "Just under it is too big, saying what is needed and what is free: " + short1);

        check(Reserve.DEFAULT.getGigabytes() == 5, "Five gigabytes stay free by default");
        Reserve two = Reserve.parse(" 2 ");
        check(two != null && two.getBytes() == 2 * GB, "Whole gigabytes, spaces ignored");
        check(Reserve.parse("1") == null && Reserve.parse("") == null && Reserve.parse("2.5") == null
                        && Reserve.parse("lots") == null,
                "Less than " + Reserve.MIN_GB + " GB, fractions and words are no reserve");
        check(Reserve.DEFAULT.budgetOf(30 * GB) == 25 * GB && Reserve.DEFAULT.budgetOf(3 * GB) == 0L,
                "The budget is free space minus the reserve, never negative");

        List<MediaItem> largestFirst = Arrays.asList(
                item("a", 20 * GB), item("b", 8 * GB), item("c", 4 * GB), item("d", 2 * GB));
        SmartBatchResult fit = SmartBatch.select(largestFirst, Reserve.DEFAULT.budgetOf(30 * GB),
                Collections.singleton("dk-d"));
        check(fit.items.equals(Arrays.asList(largestFirst.get(0), largestFirst.get(2)))
                        && fit.totalBytes == 24 * GB && fit.skippedAlreadyDone == 1,
                "Fitting keeps the order, packs the largest that fit and skips what the ledger has: " + fit);
        check(SmartBatch.select(largestFirst, 0L, Collections.emptySet()).items.isEmpty(), "No budget picks nothing");

        Source album = new Source.Album(new PhotosAlbum("k", "Trip", 3));
        Source folder = new Source.Folder(new PhoneFolder("b", "Camera", new File("/x"), 3));
        check(OffloadAction.forSource(Source.Everything.INSTANCE).equals(
                        Arrays.asList(OffloadAction.FREE_UP, OffloadAction.SAVE_COPIES))
                        && OffloadAction.forSource(album).equals(Arrays.asList(OffloadAction.FREE_UP, OffloadAction.SAVE_COPIES)),
                "The library and an album can be freed up or copied");
        check(OffloadAction.forSource(folder).equals(Collections.singletonList(OffloadAction.FREE_UP)),
                "A phone folder's files are already here: only Free up storage");
        check(!OffloadAction.FREE_UP.summary(folder).equals(OffloadAction.FREE_UP.summary(album)),
                "Free up storage says what it does to a folder's files");
        check(OffloadAction.found(Collections.emptyList()).equals("Nothing here uses storage")
                        && OffloadAction.found(largestFirst).equals("4 items, 34.0 GB, largest first"),
                OffloadAction.found(largestFirst));

        System.out.println("Passed " + checks + " storage plan checks.");
    }
}
