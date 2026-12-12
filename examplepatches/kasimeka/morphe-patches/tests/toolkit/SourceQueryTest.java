import app.morphe.extension.shared.patches.DeviceFolder;
import app.morphe.extension.shared.patches.toolkit.SqlQuery;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.source.PhoneFolder;
import app.morphe.extension.shared.patches.toolkit.source.PhotosAlbum;
import app.morphe.extension.shared.patches.toolkit.source.Purpose;
import app.morphe.extension.shared.patches.toolkit.source.Source;
import app.morphe.extension.shared.patches.toolkit.source.SourceQuery;
import app.morphe.extension.shared.patches.toolkit.source.TableShape;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SourceQueryTest {
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static final TableShape REMOTE = new TableShape(new HashSet<>(Arrays.asList(
            "dedup_key", "media_key", "remote_media_key", "filename", "size_bytes", "quota_charged_bytes",
            "capture_timestamp", "remote_url", "width", "height", "duration", "is_favorite", "mime_type",
            "type", "state", "trash_timestamp", "collection_id")));

    private static final Source.Folder CAMERA = new Source.Folder(
            new PhoneFolder("-1739773001", "Camera", new File("/storage/emulated/0/DCIM/Camera"), 3));
    private static final Source.Album TRIP = new Source.Album(new PhotosAlbum("album-key", "Trip", 9));

    private static SqlQuery library(Source source, Purpose purpose) {
        return SourceQuery.INSTANCE.library(source, purpose, REMOTE, true);
    }

    private static MediaItem item(String key, long size) {
        return new MediaItem(key, "m-" + key, key + ".jpg", size, size, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    private static String keys(List<MediaItem> items) {
        StringBuilder b = new StringBuilder();
        for (MediaItem i : items) b.append(i.dedupKey).append(',');
        return b.toString();
    }

    public static void main(String[] args) {
        for (Purpose purpose : Purpose.values()) {
            for (Source source : Arrays.asList(Source.Everything.INSTANCE, TRIP, CAMERA)) {
                SqlQuery q = library(source, purpose);
                check(q.getSql().contains("FROM remote_media")
                                && q.getSql().contains("ORDER BY size_bytes DESC LIMIT " + SourceQuery.LIMIT)
                                && q.getSql().contains("trash_timestamp = 0") && q.getSql().contains("state != 2"),
                        "Every source reads the library's live rows, largest first: " + q.getSql());
            }
        }

        SqlQuery everything = library(Source.Everything.INSTANCE, Purpose.OFFLOAD);
        check(everything.getSql().contains("quota_charged_bytes > 0") && everything.getArgs().isEmpty()
                        && !everything.getSql().contains("mime_type LIKE"),
                "Offloading everything takes every item that uses storage, of any kind: " + everything);
        SqlQuery photos = library(Source.Everything.INSTANCE, Purpose.DEDUP);
        check(photos.getSql().contains("(mime_type LIKE 'image/%' OR type = 1)")
                        && !photos.getSql().contains("quota_charged_bytes > 0"),
                "Finding duplicates compares every photo, whether or not it uses storage: " + photos);

        SqlQuery album = library(TRIP, Purpose.OFFLOAD);
        check(album.getSql().contains("collection_id = ?") && album.getArgs().equals(Collections.singletonList("album-key"))
                        && album.getSql().contains("quota_charged_bytes > 0"),
                "An album takes only its own items that use storage: " + album);
        SqlQuery folder = library(CAMERA, Purpose.DEDUP);
        check(folder.getSql().contains("SELECT dedup_key FROM local_media WHERE bucket_id = ?")
                        && folder.getArgs().equals(Collections.singletonList("-1739773001")),
                "A phone folder takes the library items whose files sit in it: " + folder);
        check(SourceQuery.INSTANCE.library(CAMERA, Purpose.DEDUP, REMOTE, false) == null,
                "Without local_media no folder can be told apart");

        Set<String> noQuota = new HashSet<>(Arrays.asList("dedup_key", "filename", "size_bytes", "mime_type"));
        check(SourceQuery.INSTANCE.library(Source.Everything.INSTANCE, Purpose.OFFLOAD, new TableShape(noQuota), true) == null,
                "A build without quota columns has nothing to offload");
        SqlQuery bare = SourceQuery.INSTANCE.library(Source.Everything.INSTANCE, Purpose.DEDUP, new TableShape(noQuota), true);
        check(bare != null && bare.getSql().contains(", 0, capture_timestamp") && !bare.getSql().contains("WHERE  AND")
                        && bare.getSql().contains("WHERE mime_type LIKE 'image/%' GROUP BY"),
                "Missing columns read as zero and add no clauses: " + bare);

        SqlQuery shared = SourceQuery.INSTANCE.sharedAlbum(TRIP.getAlbum(), Purpose.OFFLOAD, REMOTE);
        check(shared.getSql().contains("FROM shared_media") && shared.getSql().contains("collection_id = ? AND quota_charged_bytes > 0")
                        && shared.getArgs().equals(Collections.singletonList("album-key")),
                "A shared album's own rows obey the same purpose: " + shared);

        SqlQuery present = SourceQuery.INSTANCE.present(Arrays.asList("a", "b"), REMOTE);
        check(present.getSql().contains("dedup_key IN (?,?)") && present.getSql().contains("trash_timestamp = 0")
                        && present.getArgs().equals(Arrays.asList("a", "b")),
                "Presence asks only about live library rows: " + present);

        List<MediaItem> merged = SourceQuery.INSTANCE.ordered(Arrays.asList(
                item("small", 10L), item("big", 30L), item("mid", 20L), item("big", 30L)));
        check(keys(merged).equals("big,mid,small,"), "Merged rows come once each, largest first: " + keys(merged));
        List<MediaItem> many = new ArrayList<>();
        for (int i = 0; i <= SourceQuery.LIMIT; i++) many.add(item("k" + i, i));
        check(SourceQuery.INSTANCE.ordered(many).size() == SourceQuery.LIMIT
                        && SourceQuery.INSTANCE.ordered(many).get(0).sizeBytes == SourceQuery.LIMIT,
                "A source yields at most LIMIT items, the largest kept");

        File root = new File("/storage/emulated/0");
        PhoneFolder camera = PhoneFolder.Companion.from(new DeviceFolder("b1", "Camera", "DCIM/Camera", 4, true), root);
        check(camera != null && camera.getDir().equals(new File(root, "DCIM/Camera")) && camera.getBucketId().equals("b1"),
                "A primary-volume folder resolves under the volume root");
        PhoneFolder outside = PhoneFolder.Companion.from(new DeviceFolder("b2", "Odd", "/mnt/odd", 1, false), root);
        check(outside != null && outside.getDir().equals(new File("/mnt/odd")), "An absolute path stays as it is");
        check(PhoneFolder.Companion.from(new DeviceFolder("b3", "Card", "[SD Card] DCIM", 1, false), root) == null
                        && PhoneFolder.Companion.from(new DeviceFolder("b4", "None", "", 1, false), root) == null,
                "SD card folders and pathless buckets cannot be offloaded");

        System.out.println("Passed " + checks + " source query checks.");
    }
}
