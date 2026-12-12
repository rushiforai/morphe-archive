import android.content.Context;
import app.morphe.extension.shared.patches.toolkit.BackupFolderEnforcer;
import app.morphe.extension.shared.patches.toolkit.EngineOffloadGateway;
import app.morphe.extension.shared.patches.toolkit.ExportMode;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind;
import app.morphe.extension.shared.patches.toolkit.AlbumKey;
import app.morphe.extension.shared.patches.toolkit.LibraryReading;
import app.morphe.extension.shared.patches.toolkit.LibraryState;
import app.morphe.extension.shared.patches.toolkit.LibraryStates;
import app.morphe.extension.shared.patches.toolkit.OffloadGateway;
import app.morphe.extension.shared.patches.toolkit.OriginalPresence;
import app.morphe.extension.shared.patches.toolkit.OriginalRow;
import app.morphe.extension.shared.patches.toolkit.Presence;
import app.morphe.extension.shared.patches.toolkit.PublishedCopy;
import app.morphe.extension.shared.patches.toolkit.SafeOffloadPolicy;
import app.morphe.extension.shared.patches.toolkit.SafeOffloadVerifier;
import app.morphe.extension.shared.patches.toolkit.SessionPhase;
import app.morphe.extension.shared.patches.toolkit.StorageScanner;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.OffloadTarget;
import app.morphe.extension.shared.patches.toolkit.TargetObservation;
import app.morphe.extension.shared.patches.toolkit.UploadState;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class SafeOffloadVerifierTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static final class FakeGateway implements OffloadGateway {
        final List<Entry> entries = new ArrayList<>();
        final Set<String> verified = Collections.synchronizedSet(new HashSet<>());
        final Map<String, UploadState> states = new HashMap<>();
        final List<String> started = new ArrayList<>();
        final List<String> withdrawn = new ArrayList<>();
        final List<List<MediaItem>> trashBatches = Collections.synchronizedList(new ArrayList<>());
        volatile boolean trashAccepts = true;
        volatile boolean serverIgnoresTrash;
        /** The media keys Photos' database shows trashed, and their dedup keys. */
        final Set<String> serverTrashed = Collections.synchronizedSet(new HashSet<>());
        final Set<String> trashedDedupKeys = Collections.synchronizedSet(new HashSet<>());
        /** Originals back in the library after their trash. */
        final Set<String> restored = Collections.synchronizedSet(new HashSet<>());
        volatile boolean stop;
        final AtomicInteger ledgerChanges = new AtomicInteger();
        final AtomicInteger rescans = new AtomicInteger();
        /** Keys the user deleted by hand, from the cloud and the device. */
        final Set<String> deleted = Collections.synchronizedSet(new HashSet<>());
        volatile boolean unreadable;
        /** Favourite, archive and albums by dedup key; a key not here has none. */
        final Map<String, LibraryState> library = Collections.synchronizedMap(new HashMap<>());
        /** Each carry request: the copy's key and what it was asked to get. */
        final List<String> carried = Collections.synchronizedList(new ArrayList<>());
        /** Whether Photos' database shows what a carry request asked for. */
        volatile boolean carryApplies = true;

        private LibraryState lib(String key) {
            return library.getOrDefault(key, LibraryState.NONE);
        }

        @Override public void carryOver(OffloadTarget target, LibraryState missing) {
            carried.add(target.getCopy() + ": " + LibraryStates.describe(missing));
            if (!carryApplies) return;
            LibraryState copy = lib(target.getCopy());
            Set<AlbumKey> albums = new HashSet<>(copy.getAlbums());
            albums.addAll(missing.getAlbums());
            library.put(target.getCopy(), new LibraryState(copy.getFavourite() || missing.getFavourite(),
                    copy.getArchived() || missing.getArchived(), albums));
        }
        final AtomicInteger largestObserve = new AtomicInteger();

        @Override public List<Entry> entries() { return new ArrayList<>(entries); }

        @Override public Map<String, UploadState> uploadStates(Collection<String> keys) {
            Map<String, UploadState> out = new HashMap<>();
            for (String k : keys) out.put(k, states.getOrDefault(k, UploadState.NOT_QUEUED));
            return out;
        }

        @Override public Set<String> verifiedWithoutQuota(Collection<String> keys) {
            Set<String> out = new HashSet<>(keys);
            out.retainAll(verified);
            return out;
        }

        @Override public void startUploads(Collection<String> keys) {
            started.addAll(keys);
            for (String k : keys) states.put(k, UploadState.REQUESTED);
        }

        @Override public void withdrawUploads(Collection<String> keys) {
            withdrawn.addAll(keys);
            for (String k : keys) states.put(k, UploadState.NOT_QUEUED);
        }

        int requested() {
            int n = 0;
            for (UploadState s : states.values()) if (s == UploadState.REQUESTED) n++;
            return n;
        }

        @Override public void rescanFolder() { rescans.incrementAndGet(); }

        @Override public Map<String, OriginalRow> trash(List<? extends MediaItem> items) {
            Map<String, OriginalRow> accepted = new HashMap<>();
            if (!trashAccepts) return accepted;
            trashBatches.add(new ArrayList<>(items));
            for (MediaItem i : items) {
                accepted.put(i.dedupKey, new OriginalRow.Server(i.mediaKey));
                if (!serverIgnoresTrash) {
                    serverTrashed.add(i.mediaKey);
                    trashedDedupKeys.add(i.dedupKey);
                }
                restored.remove(i.dedupKey);
            }
            return accepted;
        }

        @Override public void syncNow() {}

        private OriginalPresence original(OffloadTarget t) {
            if (deleted.contains(t.getOriginal())) return OriginalPresence.GONE;
            if (restored.contains(t.getOriginal())) return OriginalPresence.PRESENT;
            boolean trashed = t.getRow() instanceof OriginalRow.Server
                    ? serverTrashed.contains(((OriginalRow.Server) t.getRow()).getKey())
                    : trashedDedupKeys.contains(t.getOriginal());
            return trashed ? OriginalPresence.TRASHED : OriginalPresence.PRESENT;
        }

        private static Presence of(boolean present) {
            return present ? Presence.PRESENT : Presence.GONE;
        }

        @Override public Map<OffloadTarget, TargetObservation> observe(Collection<OffloadTarget> targets) {
            Map<OffloadTarget, TargetObservation> out = new HashMap<>();
            largestObserve.accumulateAndGet(targets.size(), Math::max);
            if (unreadable) return out;
            for (OffloadTarget t : targets) {
                boolean copyHere = !deleted.contains(t.getCopy());
                out.put(t, new TargetObservation(original(t), of(copyHere && verified.contains(t.getCopy())), of(copyHere),
                        new LibraryReading(lib(t.getOriginal()), lib(t.getCopy()))));
            }
            return out;
        }

        @Override public void ledgerChanged() { ledgerChanges.incrementAndGet(); }

        @Override public boolean stopRequested() { return stop; }

        volatile SessionPhase phase = SessionPhase.Running.INSTANCE;
        final AtomicInteger scheduled = new AtomicInteger();
        final AtomicInteger cancelled = new AtomicInteger();
        volatile long lastDelayMs;
        volatile long lastDeadlineMs;

        @Override public SessionPhase phase() { return phase; }

        @Override public void scheduleRecheck(long delayMs, long deadlineMs) {
            scheduled.incrementAndGet();
            lastDelayMs = delayMs;
            lastDeadlineMs = deadlineMs;
        }

        @Override public void cancelRecheck() {
            cancelled.incrementAndGet();
        }
    }

    private static Entry saved(int i) {
        MediaItem item = new MediaItem("orig" + i, "mk" + i, "F" + i + ".jpg", 1000L, 1000L, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        Entry e = new Entry(item, "orig" + i);
        e.start();
        e.published(new PublishedCopy.Original("copy" + i), 1000L, new File("F" + i + ".jpg"));
        return e;
    }

    private static int trashed(FakeGateway g) {
        int n = 0;
        synchronized (g.trashBatches) {
            for (List<MediaItem> b : g.trashBatches) n += b.size();
        }
        return n;
    }

    public static void main(String[] args) throws Exception {
        FakeGateway g = new FakeGateway();
        SafeOffloadVerifier v = new SafeOffloadVerifier(g);

        Entry one = saved(1);
        check(!v.enqueue(one) && one.kind() == Kind.VERIFYING && v.waitingCount() == 1,
                "A saved copy starts verifying and waits");
        v.tick();
        check(one.kind() == Kind.VERIFYING && g.trashBatches.isEmpty() && g.rescans.get() == 1,
                "An unconfirmed copy keeps its original, and Photos is asked to re-read the folder");

        g.verified.add("copy1");
        v.tick();
        check(one.kind() == Kind.TRASHED && trashed(g) == 1 && g.trashBatches.get(0).get(0).dedupKey.equals("orig1"),
                "A confirmed copy has its original trashed");
        check(v.waitingCount() == 0 && g.ledgerChanges.get() == 1, "The ledger is saved after the trash");

        g.trashBatches.clear();
        List<Entry> many = new ArrayList<>();
        for (int i = 10; i < 130; i++) {
            Entry e = saved(i);
            many.add(e);
            g.verified.add("copy" + i);
            e.awaitReupload();
        }
        v.resume(many);
        v.tick();
        boolean allTrashed = many.stream().allMatch(e -> e.kind() == Kind.TRASHED);
        int biggest = g.trashBatches.stream().mapToInt(List::size).max().orElse(0);
        check(allTrashed && trashed(g) == 120 && biggest == SafeOffloadVerifier.BATCH_SIZE && g.trashBatches.size() == 3,
                "120 confirmed items go out in batches of at most 50: " + g.trashBatches.size() + " max " + biggest);

        g.trashBatches.clear();
        List<Entry> filling = new ArrayList<>();
        boolean sawFull = false;
        for (int i = 200; i < 200 + SafeOffloadVerifier.BATCH_SIZE; i++) {
            Entry e = saved(i);
            filling.add(e);
            g.verified.add("copy" + i);
            sawFull = v.enqueue(e);
        }
        check(sawFull && trashed(g) == SafeOffloadVerifier.BATCH_SIZE,
                "Enqueueing the 50th waiting copy confirms and trashes the batch at once");

        FakeGateway f = new FakeGateway();
        SafeOffloadVerifier fv = new SafeOffloadVerifier(f);
        Entry a = saved(300);
        Entry b = saved(301);
        f.verified.add("copy300");
        f.verified.add("copy301");
        f.trashAccepts = false;
        fv.enqueue(a);
        fv.enqueue(b);
        fv.tick();
        check(a.kind() == Kind.CONFIRMED && b.kind() == Kind.CONFIRMED && f.trashBatches.isEmpty(),
                "A rejected trash leaves the copies confirmed, with nothing trashed");
        f.trashAccepts = true;
        fv.tick();
        check(a.kind() == Kind.TRASHED && b.kind() == Kind.TRASHED && trashed(f) == 2,
                "The next pass retries the rejected batch");

        FakeGateway ig = new FakeGateway();
        SafeOffloadVerifier iv = new SafeOffloadVerifier(ig, 80L, 10L);
        Entry unapplied = saved(700);
        ig.verified.add("copy700");
        ig.serverIgnoresTrash = true;
        iv.enqueue(unapplied);
        iv.tick();
        check(unapplied.kind() == Kind.CONFIRMED && ig.trashBatches.size() == 1,
                "A trash Photos accepts but never applies leaves the item confirmed, to be observed again: "
                        + unapplied.state());
        ig.serverIgnoresTrash = false;
        iv.tick();
        check(unapplied.kind() == Kind.TRASHED && unapplied.getNote() == null && ig.trashBatches.size() == 2,
                "The next pass asks again and confirms once Photos shows the original trashed: " + unapplied.state());

        FakeGateway s = new FakeGateway();
        SafeOffloadVerifier sv = new SafeOffloadVerifier(s);
        Entry stuck = saved(400);
        sv.enqueue(stuck);
        s.stop = true;
        long started = System.currentTimeMillis();
        sv.finish();
        check(System.currentTimeMillis() - started < 5_000 && stuck.kind() == Kind.VERIFYING && s.trashBatches.isEmpty(),
                "A stop ends the final wait at once and trashes nothing unconfirmed");

        FakeGateway done = new FakeGateway();
        SafeOffloadVerifier dv = new SafeOffloadVerifier(done);
        Entry landed = saved(500);
        done.verified.add("copy500");
        dv.enqueue(landed);
        long t0 = System.currentTimeMillis();
        dv.finish();
        check(System.currentTimeMillis() - t0 < 5_000 && landed.kind() == Kind.TRASHED,
                "The final pass returns as soon as nothing is left to wait for");

        FakeGateway w = new FakeGateway();
        SafeOffloadVerifier wv = new SafeOffloadVerifier(w);
        for (int i = 0; i < 300; i++) {
            Entry e = saved(600 + i);
            e.awaitReupload();
            w.entries.add(e);
        }
        wv.refresh();
        check(w.started.size() == SafeOffloadVerifier.UPLOAD_WINDOW && w.withdrawn.isEmpty() && wv.waitingCount() == 300,
                "Refresh asks Photos for one window of uploads and watches every waiting copy: started "
                        + w.started.size());
        for (int i = 0; i < 300; i++) w.states.put("copy" + (600 + i), UploadState.REQUESTED);
        w.started.clear();
        wv.refresh();
        check(w.started.isEmpty() && w.withdrawn.size() == 100,
                "Requests above the window are withdrawn: " + w.withdrawn.size());

        FakeGateway c = new FakeGateway();
        SafeOffloadVerifier cv = new SafeOffloadVerifier(c);
        List<Entry> shared = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Entry e = saved(1000 + i);
            c.verified.add("copy" + (1000 + i));
            e.awaitReupload();
            shared.add(e);
        }
        cv.resume(shared);
        CountDownLatch go = new CountDownLatch(1);
        Thread[] threads = new Thread[4];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try {
                    go.await();
                } catch (InterruptedException ignored) {
                }
                cv.tick();
            });
            threads[i].start();
        }
        go.countDown();
        for (Thread t : threads) t.join();
        check(trashed(c) == 100 && shared.stream().allMatch(e -> e.kind() == Kind.TRASHED),
                "Workers ticking together trash each original exactly once: " + trashed(c));

        FakeGateway gone = new FakeGateway();
        SafeOffloadVerifier gv = new SafeOffloadVerifier(gone);
        Entry copyDeleted = saved(800);
        Entry originalGone = saved(801);
        Entry bothGone = saved(802);
        Entry kept = saved(803);
        gone.trashAccepts = false;
        for (Entry e : new Entry[]{copyDeleted, originalGone, bothGone, kept}) {
            gone.verified.add(e.reuploadKey());
            gv.enqueue(e);
        }
        gv.tick();
        check(copyDeleted.kind() == Kind.CONFIRMED && kept.kind() == Kind.CONFIRMED && gone.trashBatches.isEmpty(),
                "Confirmed items wait for the trash while Photos rejects it");
        gone.deleted.add("copy800");
        gone.deleted.add("orig801");
        gone.deleted.add("orig802");
        gone.deleted.add("copy802");
        gone.trashAccepts = true;
        int changes = gone.ledgerChanges.get();
        gv.tick();
        check(copyDeleted.kind() == Kind.COPY_DELETED && originalGone.kind() == Kind.ORIGINAL_GONE
                        && bothGone.kind() == Kind.BOTH_GONE && kept.kind() == Kind.TRASHED,
                "Each item settles by what Photos' database shows right before the trash");
        check(trashed(gone) == 1 && gone.trashBatches.get(0).get(0).dedupKey.equals("orig803"),
                "Only the original whose copy and self are both still there is trashed");
        check(gone.ledgerChanges.get() > changes, "The settled items are saved");
        gone.trashBatches.clear();
        gv.tick();
        check(gone.trashBatches.isEmpty() && copyDeleted.kind() == Kind.COPY_DELETED,
                "Gone items leave the queue: a later pass neither trashes nor retries them");

        FakeGateway early = new FakeGateway();
        SafeOffloadVerifier ev = new SafeOffloadVerifier(early);
        Entry deletedCopy = saved(900);
        Entry deletedOriginal = saved(901);
        Entry notUploaded = saved(902);
        ev.enqueue(deletedCopy);
        ev.enqueue(deletedOriginal);
        ev.enqueue(notUploaded);
        early.deleted.add("copy900");
        early.deleted.add("orig901");
        ev.tick();
        check(deletedCopy.kind() == Kind.COPY_DELETED && deletedOriginal.kind() == Kind.ORIGINAL_GONE
                        && notUploaded.kind() == Kind.VERIFYING && ev.waitingCount() == 1,
                "Verifying items whose copy or original is gone settle at once; a copy still on the device waits");
        early.verified.add("copy901");
        early.deleted.add("orig901");
        ev.tick();
        check(early.trashBatches.isEmpty(), "A settled item is never trashed later");

        FakeGateway blind = new FakeGateway();
        SafeOffloadVerifier bv = new SafeOffloadVerifier(blind);
        Entry unseen = saved(950);
        blind.verified.add("copy950");
        blind.trashAccepts = false;
        bv.enqueue(unseen);
        bv.tick();
        blind.trashAccepts = true;
        blind.unreadable = true;
        bv.tick();
        check(unseen.kind() == Kind.CONFIRMED && blind.trashBatches.isEmpty(),
                "Nothing is trashed while Photos' database cannot be read");
        blind.unreadable = false;
        bv.tick();
        check(unseen.kind() == Kind.TRASHED && trashed(blind) == 1, "The item is trashed once the database reads again");

        recheckTrashed();
        recheckSchedule();
        pauseAndResume();
        cancelDropsPendingTrash();
        uploadWindowTopsUp();
        freshCopyNotYetIndexed();
        localOriginalsByFile();

        check(g.carried.isEmpty(), "An original with no favourite, archive or album needs nothing carried");

        Set<AlbumKey> twoAlbums = new HashSet<>(Arrays.asList(new AlbumKey("a1"), new AlbumKey("a2")));
        LibraryState everything = new LibraryState(true, true, twoAlbums);

        FakeGateway cg = new FakeGateway();
        SafeOffloadVerifier carrier = new SafeOffloadVerifier(cg);
        Entry carriedOver = saved(800);
        cg.library.put("orig800", everything);
        cg.verified.add("copy800");
        carrier.enqueue(carriedOver);
        carrier.tick();
        check(cg.carried.equals(Collections.singletonList("copy800: favourite, archive and 2 albums"))
                        && carriedOver.kind() == Kind.TRASHED && trashed(cg) == 1,
                "The copy is given the favourite, archive and albums, read back, then the original trashed: "
                        + cg.carried + " " + carriedOver.state());

        FakeGateway pg = new FakeGateway();
        SafeOffloadVerifier pv = new SafeOffloadVerifier(pg);
        Entry partial = saved(801);
        pg.library.put("orig801", everything);
        pg.library.put("copy801", new LibraryState(true, false, Collections.singleton(new AlbumKey("a1"))));
        pg.verified.add("copy801");
        pv.enqueue(partial);
        pv.tick();
        check(pg.carried.equals(Collections.singletonList("copy801: archive and 1 album")) && partial.kind() == Kind.TRASHED,
                "Only what the copy lacks is asked for: " + pg.carried);

        FakeGateway ng = new FakeGateway();
        SafeOffloadVerifier nv = new SafeOffloadVerifier(ng);
        Entry stubborn = saved(802);
        ng.library.put("orig802", everything);
        ng.verified.add("copy802");
        ng.carryApplies = false;
        nv.enqueue(stubborn);
        nv.tick();
        check(stubborn.kind() == Kind.CARRYING && ng.trashBatches.isEmpty() && ng.carried.size() == 1,
                "A copy that does not show its original's state yet keeps the original: " + stubborn.state());
        ng.phase = new SessionPhase.Paused("test");
        nv.tick();
        check(ng.carried.size() == 1 && stubborn.kind() == Kind.CARRYING, "A paused queue holds the carry step");
        ng.phase = SessionPhase.Running.INSTANCE;
        for (int pass = 0; pass < SafeOffloadVerifier.CARRY_ATTEMPTS; pass++) nv.tick();
        check(stubborn.kind() == Kind.NOT_CARRIED && ng.carried.size() == SafeOffloadVerifier.CARRY_ATTEMPTS
                        && ng.trashBatches.isEmpty(),
                "After " + SafeOffloadVerifier.CARRY_ATTEMPTS + " tries the original is kept for good, never trashed: "
                        + stubborn.state() + " " + ng.carried.size());
        ng.carryApplies = true;
        nv.tick();
        check(stubborn.kind() == Kind.NOT_CARRIED && ng.trashBatches.isEmpty(), "A kept original stays kept");

        System.out.println("Passed " + checks + " safe offload verifier checks.");
    }

    // The real gateway: Photos' database (the shim) has never heard of the copy, which is only a
    // file in the export folder so far.
    private static void freshCopyNotYetIndexed() throws Exception {
        Path tmp = Files.createTempDirectory("morphe-fresh-copy");
        Context ctx = new Context(tmp.toFile(), tmp.toFile());
        ExportSessionLedger ledger = new ExportSessionLedger(ctx);
        MediaItem item = new MediaItem("fresh_orig", "mk_fresh", "FRESH.jpg", 1000L, 1000L, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        ledger.resetNewSession(new AccountInfo(1, "user@example.com", "/tmp/gphotos2.db", "gaia"),
                Collections.singletonList(item), ExportMode.SAFE_OFFLOAD);
        File copy = new File(tmp.toFile(), "FRESH_x.jpg");
        Files.write(copy.toPath(), new byte[]{1, 2, 3});
        Entry fresh = ledger.getAllEntriesCopy().get(0);
        fresh.start();
        fresh.published(new PublishedCopy.Original("fresh_copy"), 3L, copy);
        SafeOffloadVerifier verifier = new SafeOffloadVerifier(new EngineOffloadGateway(ctx, ledger, () -> false));
        verifier.enqueue(fresh);
        verifier.tick();
        check(fresh.kind() == Kind.VERIFYING && verifier.waitingCount() == 1,
                "A fresh copy Photos has not indexed is read from the export folder and still awaits upload: "
                        + fresh.kind());
        Files.delete(copy.toPath());
        verifier.tick();
        check(fresh.kind() == Kind.COPY_DELETED && verifier.waitingCount() == 0,
                "A copy deleted from the export folder before upload settles, keeping its original");
    }

    // Originals with no cloud row, which Photos' database places by a local path its index may
    // keep after the file is gone. Their copies are only files in the export folder.
    private static void localOriginalsByFile() throws Exception {
        Path tmp = Files.createTempDirectory("morphe-local-original");
        Context ctx = new Context(tmp.toFile(), tmp.toFile());
        ExportSessionLedger ledger = new ExportSessionLedger(ctx);
        List<MediaItem> items = new ArrayList<>();
        for (String key : new String[]{"kept", "stale", "both", "copyUp"}) {
            items.add(new MediaItem(key, "local:" + key, key + ".jpg", 1000L, 1000L, 0L, "", 0L, 0, 0, 0L,
                    false, false, false, "image/jpeg", 0.0, 0.0, ""));
        }
        ledger.resetNewSession(new AccountInfo(1, "user@example.com", "/tmp/gphotos2.db", "gaia"), items,
                ExportMode.SAFE_OFFLOAD);
        Map<String, Entry> byKey = new HashMap<>();
        for (Entry e : ledger.getAllEntriesCopy()) {
            File original = new File(tmp.toFile(), e.itemKey + "_original.jpg");
            File copy = new File(tmp.toFile(), e.itemKey + "_copy.jpg");
            Files.write(original.toPath(), new byte[]{1});
            Files.write(copy.toPath(), new byte[]{2});
            BackupFolderEnforcer.localOriginals.put(e.itemKey, original.getPath());
            e.start();
            e.published(new PublishedCopy.Original(e.itemKey + "_copy"), 1L, copy);
            e.awaitReupload();
            byKey.put(e.itemKey, e);
        }
        EngineOffloadGateway gateway = new EngineOffloadGateway(ctx, ledger, () -> false);
        Files.delete(new File(tmp.toFile(), "stale_original.jpg").toPath());
        TargetObservation kept = gateway.observe(Collections.singletonList(byKey.get("kept").target()))
                .get(byKey.get("kept").target());
        TargetObservation stale = gateway.observe(Collections.singletonList(byKey.get("stale").target()))
                .get(byKey.get("stale").target());
        check(kept != null && kept.getOriginal() == OriginalPresence.PRESENT,
                "A local original whose file is on disk is present: " + kept);
        check(stale != null && stale.getOriginal() == OriginalPresence.GONE,
                "A local original whose row outlived its file is gone: " + stale);

        Files.delete(new File(tmp.toFile(), "both_original.jpg").toPath());
        Files.delete(new File(tmp.toFile(), "both_copy.jpg").toPath());
        Files.delete(new File(tmp.toFile(), "copyUp_original.jpg").toPath());
        BackupFolderEnforcer.verifyAll = true;
        try {
            SafeOffloadVerifier verifier = new SafeOffloadVerifier(gateway);
            verifier.resume(Arrays.asList(byKey.get("both"), byKey.get("copyUp")));
            BackupFolderEnforcer.deleted.add("both_copy");
            verifier.tick();
        } finally {
            BackupFolderEnforcer.verifyAll = false;
            BackupFolderEnforcer.deleted.clear();
            BackupFolderEnforcer.localOriginals.clear();
        }
        check(byKey.get("both").kind() == Kind.BOTH_GONE,
                "Original file and copy both deleted by hand settle as deleted outside Morphe: "
                        + byKey.get("both").kind());
        check(byKey.get("copyUp").kind() == Kind.ORIGINAL_GONE
                        && StorageScanner.trashedItems.stream().noneMatch(i -> i.dedupKey.equals("both") || i.dedupKey.equals("copyUp")),
                "An original file deleted by hand with its copy in the cloud is gone, and nothing is trashed: "
                        + byKey.get("copyUp").kind());
    }

    // A paused queue reads nothing, requests nothing and trashes nothing, the background loop
    // included; Resume lets every pass go again.
    private static void pauseAndResume() {
        FakeGateway g = new FakeGateway();
        Entry back = saved(3100);
        g.verified.add("copy3100");
        back.awaitReupload();
        SafeOffloadVerifier first = new SafeOffloadVerifier(g);
        first.resume(Collections.singletonList(back));
        first.tick();
        check(back.kind() == Kind.TRASHED, "The original is trashed before the pause");
        g.entries.add(back);
        g.restored.add("orig3100");

        List<Entry> waiting = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Entry e = saved(3000 + i);
            g.verified.add("copy" + (3000 + i));
            e.awaitReupload();
            waiting.add(e);
            g.entries.add(e);
        }
        g.trashBatches.clear();
        g.largestObserve.set(0);
        g.phase = new SessionPhase.Paused("Paused by user");
        SafeOffloadVerifier v = new SafeOffloadVerifier(g);
        v.resume(waiting);
        v.tick();
        v.finish();
        v.refresh();
        for (int i = 0; i < SafeOffloadVerifier.BATCH_SIZE; i++) v.enqueue(saved(3200 + i));
        check(g.trashBatches.isEmpty() && g.largestObserve.get() == 0 && g.started.isEmpty(),
                "A paused queue checks, requests and trashes nothing: batches=" + g.trashBatches.size()
                        + " observed=" + g.largestObserve.get() + " started=" + g.started.size());
        check(waiting.stream().allMatch(e -> e.kind() == Kind.VERIFYING) && back.kind() == Kind.TRASHED,
                "Paused items keep their states");

        g.phase = SessionPhase.Running.INSTANCE;
        v.refresh();
        check(waiting.stream().allMatch(e -> e.kind() == Kind.TRASHED),
                "Resume confirms and trashes what landed during the pause");
        check(g.trashBatches.stream().anyMatch(b -> b.stream().anyMatch(i -> i.dedupKey.equals("orig3100"))),
                "Resume re-checks trashed originals again: " + g.trashBatches);
    }

    // Each saved, confirmed or trashed copy tops the upload requests back up to the window.
    private static void uploadWindowTopsUp() {
        int window = SafeOffloadVerifier.UPLOAD_WINDOW;
        FakeGateway g = new FakeGateway();
        SafeOffloadVerifier v = new SafeOffloadVerifier(g, 80L, 10L);
        for (int i = 0; i < window / 2; i++) {
            Entry e = saved(5000 + i);
            g.entries.add(e);
            v.enqueue(e);
            check(g.requested() == i + 1, "Each saved copy is requested at once: " + g.requested());
        }
        for (int i = window / 2; i < window + 50; i++) {
            Entry e = saved(5000 + i);
            g.entries.add(e);
            v.enqueue(e);
        }
        check(g.requested() == window && g.started.size() == window,
                "Saved copies beyond the window wait: requested " + g.requested());

        for (int i = 0; i < 10; i++) {
            g.verified.add("copy" + (5000 + i));
            g.states.put("copy" + (5000 + i), UploadState.UPLOADED);
        }
        v.tick();
        check(g.trashBatches.size() == 1 && g.requested() == window && g.started.size() == window + 10,
                "Ten confirmed and trashed copies make room for ten more: requested " + g.requested()
                        + " started " + g.started.size());

        g.phase = new SessionPhase.Paused("Paused by user");
        for (int i = 10; i < 20; i++) {
            g.verified.add("copy" + (5000 + i));
            g.states.put("copy" + (5000 + i), UploadState.UPLOADED);
        }
        Entry late = saved(5999);
        g.entries.add(late);
        v.enqueue(late);
        v.tick();
        check(g.started.size() == window + 10, "Nothing is requested while paused: " + g.started.size());

        g.phase = SessionPhase.Running.INSTANCE;
        v.tick();
        check(g.requested() == window && g.started.size() == window + 20,
                "Resume tops the window up again: requested " + g.requested() + " started " + g.started.size());
    }

    // Cancel drops the items queued for the trash; nothing is sent for them afterwards.
    private static void cancelDropsPendingTrash() {
        FakeGateway g = new FakeGateway();
        SafeOffloadVerifier v = new SafeOffloadVerifier(g);
        List<Entry> confirmed = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Entry e = saved(3500 + i);
            g.verified.add("copy" + (3500 + i));
            e.awaitReupload();
            confirmed.add(e);
        }
        g.trashAccepts = false;
        v.resume(confirmed);
        v.tick();
        check(g.trashBatches.isEmpty() && confirmed.stream().noneMatch(e -> e.kind() == Kind.TRASHED),
                "Photos refused the trash, so the items wait for the next batch");
        g.phase = SessionPhase.Cancelled.INSTANCE;
        v.forget();
        g.trashAccepts = true;
        v.tick();
        g.phase = SessionPhase.Running.INSTANCE;
        v.tick();
        check(g.trashBatches.isEmpty() && v.waitingCount() == 0,
                "A cancelled queue sends none of the trash it was holding: " + g.trashBatches.size());
        check(confirmed.stream().noneMatch(e -> e.kind() == Kind.TRASHED),
                "Cancelled items keep their states");
    }

    // Items an earlier run counted trashed, re-checked when a later run starts.
    private static void recheckTrashed() {
        FakeGateway g = new FakeGateway();
        SafeOffloadVerifier earlier = new SafeOffloadVerifier(g);
        List<Entry> done = new ArrayList<>();
        for (int i = 0; i <= SafeOffloadVerifier.RECHECK_BATCH; i++) {
            Entry e = saved(2000 + i);
            g.verified.add("copy" + (2000 + i));
            e.awaitReupload();
            done.add(e);
        }
        earlier.resume(done);
        earlier.tick();
        check(done.stream().allMatch(e -> e.kind() == Kind.TRASHED), "Every original is trashed first");

        g.entries.addAll(done);
        g.trashBatches.clear();
        g.largestObserve.set(0);
        g.restored.add("orig2000");
        g.restored.add("orig2001");
        g.deleted.add("copy2001");
        new SafeOffloadVerifier(g).refresh();
        check(g.trashBatches.size() == 1 && g.trashBatches.get(0).size() == 1
                        && g.trashBatches.get(0).get(0).dedupKey.equals("orig2000")
                        && done.get(0).kind() == Kind.TRASHED,
                "An original counted trashed but still active is requeued and trashed again: " + g.trashBatches);
        check(done.get(1).kind() == Kind.COPY_DELETED,
                "An original back in the library whose copy is gone is kept, never trashed: " + done.get(1).kind());
        check(done.subList(2, done.size()).stream().allMatch(e -> e.kind() == Kind.TRASHED),
                "Originals still trashed stay trashed");
        check(g.largestObserve.get() <= SafeOffloadVerifier.RECHECK_BATCH,
                "The re-check reads Photos' database in bounded batches: " + g.largestObserve.get());
    }

    private static void recheckSchedule() {
        long interval = 120_000L;
        long max = 24L * 60 * 60 * 1000;
        SafeOffloadPolicy.RecheckSchedule active = SafeOffloadPolicy.recheckSchedule(
                SessionPhase.Running.INSTANCE, 3, 0L, max, interval);
        check(active instanceof SafeOffloadPolicy.RecheckSchedule.After
                        && ((SafeOffloadPolicy.RecheckSchedule.After) active).getDelayMs() == interval
                        && ((SafeOffloadPolicy.RecheckSchedule.After) active).getDeadlineMs() == interval * 2,
                "Running with pending items schedules a bounded JobScheduler window: " + active);
        check(SafeOffloadPolicy.recheckSchedule(SessionPhase.Running.INSTANCE, 0, 0L, max, interval)
                        == SafeOffloadPolicy.RecheckSchedule.Stop.INSTANCE,
                "Zero pending items stops scheduling");
        check(SafeOffloadPolicy.recheckSchedule(new SessionPhase.Paused("paused"), 3, 0L, max, interval)
                        == SafeOffloadPolicy.RecheckSchedule.Stop.INSTANCE,
                "Paused session stops scheduling");
        check(SafeOffloadPolicy.recheckSchedule(SessionPhase.Cancelled.INSTANCE, 3, 0L, max, interval)
                        == SafeOffloadPolicy.RecheckSchedule.Stop.INSTANCE,
                "Cancelled session stops scheduling");
        check(SafeOffloadPolicy.recheckSchedule(SessionPhase.Running.INSTANCE, 3, max, max, interval)
                        == SafeOffloadPolicy.RecheckSchedule.Stop.INSTANCE,
                "Past 24h budget stops scheduling");

        FakeGateway g = new FakeGateway();
        Entry waiting = saved(4000);
        waiting.awaitReupload();
        g.entries.add(waiting);
        SafeOffloadVerifier v = new SafeOffloadVerifier(g);
        v.refresh();
        check(g.scheduled.get() == 1 && g.lastDelayMs == 120_000L && g.lastDeadlineMs == 240_000L,
                "refresh() schedules a 2m-4m job when uploads are still waiting: " + g.scheduled.get());

        v.stopSchedule();
        check(g.cancelled.get() == 1, "stopSchedule() cancels the pending job");

        g.verified.add("copy4000");
        v.refresh();
        check(waiting.kind() == Kind.TRASHED && g.cancelled.get() == 2,
                "Once all items settle, refresh() cancels scheduling so no idle wakeups remain");
    }
}
