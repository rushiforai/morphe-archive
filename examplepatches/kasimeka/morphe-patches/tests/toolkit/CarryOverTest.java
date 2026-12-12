import app.morphe.extension.shared.patches.toolkit.AlbumKey;
import app.morphe.extension.shared.patches.toolkit.CarryPart;
import app.morphe.extension.shared.patches.toolkit.LibraryStateKt;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.State;
import app.morphe.extension.shared.patches.toolkit.LedgerStorage;
import app.morphe.extension.shared.patches.toolkit.LibraryReading;
import app.morphe.extension.shared.patches.toolkit.LibraryState;
import app.morphe.extension.shared.patches.toolkit.LibraryStates;
import app.morphe.extension.shared.patches.toolkit.OriginalPresence;
import app.morphe.extension.shared.patches.toolkit.Presence;
import app.morphe.extension.shared.patches.toolkit.PublishedCopy;
import app.morphe.extension.shared.patches.toolkit.QueueRowStatus;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.EntrySnapshot;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.TargetObservation;
import org.json.JSONObject;

import java.io.File;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public final class CarryOverTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static Set<AlbumKey> albums(String... keys) {
        Set<AlbumKey> out = new HashSet<>();
        for (String k : keys) out.add(new AlbumKey(k));
        return out;
    }

    private static Entry carrying(LibraryState original, LibraryState copy) {
        MediaItem item = new MediaItem("orig", "mk", "F.jpg", 1000L, 1000L, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        Entry e = new Entry(item, "orig");
        e.start();
        e.published(new PublishedCopy.Original("copy"), 1000L, new File("F.jpg"));
        e.awaitReupload();
        e.reuploadConfirmed();
        e.observed(new TargetObservation(OriginalPresence.PRESENT, Presence.PRESENT, Presence.PRESENT,
                new LibraryReading(original, copy)));
        return e;
    }

    private static Entry roundTrip(Entry e) throws Exception {
        JSONObject saved = new JSONObject(LedgerStorage.INSTANCE.entryToJson(e).toString());
        return LedgerStorage.INSTANCE.entryFrom(saved);
    }

    public static void main(String[] args) throws Exception {
        LibraryState full = new LibraryState(true, true, albums("a", "b"));
        check(LibraryStateKt.only(full, EnumSet.allOf(CarryPart.class)).equals(full), "Every part on keeps the whole state");
        check(LibraryStateKt.only(full, EnumSet.noneOf(CarryPart.class)).isEmpty(), "Every part off carries nothing");
        LibraryState albumsOnly = LibraryStateKt.only(full, EnumSet.of(CarryPart.ALBUMS));
        check(!albumsOnly.getFavourite() && !albumsOnly.getArchived() && albumsOnly.getAlbums().equals(albums("a", "b")),
                "Only the chosen part is carried: " + albumsOnly);
        LibraryReading masked = LibraryStateKt.only(new LibraryReading(full, LibraryState.NONE), EnumSet.of(CarryPart.FAVOURITE));
        check(LibraryStates.missing(masked.getOriginal(), masked.getCopy()).equals(new LibraryState(true, false, albums())),
                "A part switched off never holds the trash back: " + masked);

        LibraryState original = new LibraryState(true, true, albums("a1", "a2", "a3"));
        LibraryState none = LibraryState.NONE;
        check(LibraryStates.missing(original, none).equals(original), "A bare copy needs everything");
        check(LibraryStates.missing(original, original).isEmpty(), "A copy with it all needs nothing");
        check(LibraryStates.missing(original, new LibraryState(true, false, albums("a2", "other")))
                        .equals(new LibraryState(false, true, albums("a1", "a3"))),
                "Only what the copy lacks: the archive and the two albums it is not in");
        check(LibraryStates.missing(none, new LibraryState(true, true, albums("x"))).isEmpty(),
                "A copy with more than the original needs nothing taken away");
        check(LibraryStates.describe(original).equals("favourite, archive and 3 albums")
                        && LibraryStates.describe(new LibraryState(true, false, albums("a"))).equals("favourite and 1 album")
                        && LibraryStates.describe(new LibraryState(false, true, albums())).equals("archive"),
                "Queue rows name what is carried: " + LibraryStates.describe(original));

        Entry e = carrying(original, none);
        e.carryTried(3);
        check(e.state() instanceof State.CarryingOver && ((State.CarryingOver) e.state()).getAttempts() == 1
                        && ((State.CarryingOver) e.state()).getMissing().equals(original),
                "An item carrying over has tried once: " + e.state());
        JSONObject json = LedgerStorage.INSTANCE.entryToJson(e);
        check(json.optBoolean("verifying", false) && !json.optBoolean("isTrashed", true)
                        && "CARRYING".equals(json.optString("outcome", "")),
                "Older builds read a carrying item as one still verifying, never as trashed: " + json);
        Entry back = roundTrip(e);
        check(back.state().equals(e.state()), "Carrying over survives a restart with its tries: " + back.state());
        check(QueueRowStatus.describe(new EntrySnapshot(back)).getText()
                        .equals("Uploaded • restoring favourite, archive and 3 albums"),
                QueueRowStatus.describe(new EntrySnapshot(back)).getText());

        Entry kept = carrying(new LibraryState(true, false, albums()), none);
        for (int i = 0; i <= 3; i++) kept.carryTried(3);
        check(kept.kind() == Kind.NOT_CARRIED, "Past the limit the item settles: " + kept.state());
        JSONObject keptJson = LedgerStorage.INSTANCE.entryToJson(kept);
        check(!keptJson.optBoolean("verifying", true) && !keptJson.optBoolean("isTrashed", true),
                "Older builds read a kept original as a plain saved copy: " + keptJson);
        Entry keptBack = roundTrip(kept);
        check(keptBack.state().equals(kept.state()), "A kept original stays kept after a restart: " + keptBack.state());
        check(QueueRowStatus.describe(new EntrySnapshot(keptBack)).getText()
                        .equals("Copy saved • original kept (couldn't restore favourite)"),
                QueueRowStatus.describe(new EntrySnapshot(keptBack)).getText());

        JSONObject older = new JSONObject(keptJson.toString());
        older.remove("carryFavourite");
        older.remove("carryArchived");
        older.remove("carryAlbums");
        check(LedgerStorage.INSTANCE.entryFrom(older).kind() == Kind.NOT_CARRIED,
                "A kept original without its details still reads as kept");

        Entry carried = carrying(original, original);
        check(carried.kind() == Kind.CLEARED && roundTrip(carried).kind() == Kind.VERIFYING,
                "A cleared item resumes from its re-upload, as before");

        System.out.println("Passed " + checks + " carry over checks.");
    }
}
