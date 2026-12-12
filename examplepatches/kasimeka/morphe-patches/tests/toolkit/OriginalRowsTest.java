import app.morphe.extension.shared.patches.toolkit.CloudOriginal;
import app.morphe.extension.shared.patches.toolkit.OriginalRow;
import app.morphe.extension.shared.patches.toolkit.OriginalRows;
import app.morphe.extension.shared.patches.toolkit.RemoteRow;
import app.morphe.extension.shared.patches.toolkit.RowPlace;
import app.morphe.extension.shared.patches.toolkit.RowStanding;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public final class OriginalRowsTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static RemoteRow row(String key, String dedupKey, RowStanding standing) {
        return new RemoteRow(new HashSet<>(Collections.singletonList(key)), dedupKey, standing, RowPlace.LIBRARY);
    }

    private static RemoteRow albumRow(String key, String dedupKey, RowStanding standing) {
        return new RemoteRow(new HashSet<>(Collections.singletonList(key)), dedupKey, standing, RowPlace.ALBUM);
    }

    public static void main(String[] args) {
        OriginalRow sent = new OriginalRow.Server("orig");
        OriginalRow byDedup = OriginalRow.ByDedupKey.INSTANCE;

        List<RemoteRow> duplicateTrashed = Arrays.asList(
                row("dup", "d", RowStanding.TRASHED), row("orig", "d", RowStanding.ACTIVE));
        check(OriginalRows.classify("d", sent, duplicateTrashed) == CloudOriginal.ACTIVE
                        && OriginalRows.classify("d", byDedup, duplicateTrashed) == CloudOriginal.ACTIVE,
                "A trashed duplicate with the same dedup key does not trash an active original");

        List<RemoteRow> onlyOwn = Arrays.asList(row("orig", "d", RowStanding.TRASHED));
        check(OriginalRows.classify("d", sent, onlyOwn) == CloudOriginal.TRASHED,
                "The original's own row trashed, nothing active: trashed");

        List<RemoteRow> otherTrashed = Arrays.asList(
                row("dup", "d", RowStanding.TRASHED), row("orig", "d", RowStanding.OTHER));
        check(OriginalRows.classify("d", sent, otherTrashed) == CloudOriginal.ABSENT,
                "Another row trashed is not the original's trash");
        check(OriginalRows.classify("d", byDedup, otherTrashed) == CloudOriginal.TRASHED,
                "With no row sent yet, a trashed row with the dedup key counts");

        List<RemoteRow> activeElsewhere = Arrays.asList(
                row("orig", "d", RowStanding.TRASHED), row("other", "d", RowStanding.ACTIVE));
        check(OriginalRows.classify("d", sent, activeElsewhere) == CloudOriginal.ACTIVE,
                "An active library row with the dedup key keeps the original in the library");

        List<RemoteRow> albumOutlivesTrash = Arrays.asList(
                row("orig", "d", RowStanding.TRASHED), albumRow("album", "d", RowStanding.ACTIVE));
        check(OriginalRows.classify("d", sent, albumOutlivesTrash) == CloudOriginal.TRASHED,
                "A trashed library original stays trashed beside an active album row, so it is not re-trashed");
        check(OriginalRows.classify("d", byDedup, albumOutlivesTrash) == CloudOriginal.TRASHED,
                "The same holds for an original found by its dedup key");
        check(OriginalRows.classify("d", byDedup, Arrays.asList(albumRow("album", "d", RowStanding.TRASHED)))
                        == CloudOriginal.ABSENT,
                "By dedup key, only a library row is the original");
        check(OriginalRows.classify("d", sent, Collections.emptyList()) == CloudOriginal.ABSENT,
                "No rows: absent");

        check(RowStanding.fromRow(0, 0L) == RowStanding.ACTIVE
                        && RowStanding.fromRow(2, 0L) == RowStanding.TRASHED
                        && RowStanding.fromRow(0, 1_700_000_000_000L) == RowStanding.TRASHED
                        && RowStanding.fromRow(1, 0L) == RowStanding.OTHER,
                "A row is trashed by its state or its trash timestamp, active only in state 0 with none");

        System.out.println("Passed " + checks + " original row checks.");
    }
}
