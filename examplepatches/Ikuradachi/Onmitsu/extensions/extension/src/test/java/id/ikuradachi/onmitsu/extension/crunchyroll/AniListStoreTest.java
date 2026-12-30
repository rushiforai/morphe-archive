package id.ikuradachi.onmitsu.extension.crunchyroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AniListStoreTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private AniListStore newStore(File file, AtomicInteger writes, AtomicLong clock) {
        return new AniListStore(
                () -> file,
                task -> {
                    writes.incrementAndGet();
                    task.run();
                },
                clock::get,
                (msg, err) -> {});
    }

    @Test
    public void loadFailureDoesNotClobberExistingFile() throws Exception {
        File file = tmp.newFile("onmitsu_anilist.properties");
        byte[] original = "token=secret\nuser=alice\n".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(original);
        }

        AtomicInteger calls = new AtomicInteger();
        AniListStore store = new AniListStore(
                () -> {
                    if (calls.incrementAndGet() == 1) throw new IOException("transient read error");
                    return file;
                },
                Runnable::run,
                () -> 1_000L,
                (msg, err) -> {});

        assertNull(store.user());
        store.put(AniListStore.LOGIN_STARTED, "123");
        String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertTrue(content.contains("token=secret"));
        assertTrue(content.contains("user=alice"));
        assertTrue(content.contains("login_started=123"));
    }

    @Test
    public void dubToOriginalVisibilityAndOfflineOffTarget() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AtomicInteger writes = new AtomicInteger();
        AtomicLong clock = new AtomicLong(1_000L);
        AniListStore store = newStore(file, writes, clock);
        store.connect("tok", "alice");

        Map<String, String> setup = new HashMap<>();
        setup.put(AniListStore.ORIGINAL + "dubS1", "subS1");
        setup.put(AniListStore.TITLE + "100", "Spy x Family");
        setup.put(AniListStore.SUMMARY + "subS1", "100:12:12");
        store.record(setup);

        assertTrue(store.isDecided("dubS1"));
        assertTrue(store.isDecided("subS1"));
        assertTrue(store.describe("subS1").contains("Spy x Family"));
        assertEquals(Collections.singleton(100), store.currentEntries("subS1"));
        assertEquals("subS1", store.offlineOffTarget("dubS1"));
        assertEquals("subS1", store.offlineOffTarget("subS1"));
        assertNull(store.offlineOffTarget("unknownSeason"));

        store.record(Collections.singletonMap(AniListStore.CHOICE + "subS1", AniListStore.OFF));
        assertTrue(store.isOff("dubS1"));
        assertTrue(store.isOff("subS1"));
        assertEquals("AniList: sync off for this season", store.describe("subS1"));
    }

    @Test
    public void accountSwitchClearsDoneAndPendingButSameAccountKeepsThem() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AniListStore store = newStore(file, new AtomicInteger(), new AtomicLong(1_000L));
        store.connect("tok1", "alice");
        Map<String, String> data = new HashMap<>();
        data.put(AniListStore.DONE + "ep1", "s1");
        data.put(AniListStore.PENDING + "ep2", "");
        data.put(AniListStore.MARK + "ep3", "1000");
        store.record(data);

        store.connect("tok2", "alice");
        assertEquals(Collections.singletonList("ep3"), store.marks());
        assertEquals("s1", store.get(AniListStore.DONE + "ep1"));
        assertEquals("", store.get(AniListStore.PENDING + "ep2"));

        store.connect("tok3", "bob");
        assertTrue(store.marks().isEmpty());
        assertNull(store.get(AniListStore.DONE + "ep1"));
        assertNull(store.get(AniListStore.PENDING + "ep2"));
        assertEquals("bob", store.user());
    }

    @Test
    public void replaceSeasonMatchesPreservesDoneAndExpiresUnmatchedAfter24h() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AtomicLong clock = new AtomicLong(10_000L);
        AniListStore store = newStore(file, new AtomicInteger(), clock);
        store.connect("tok", "alice");
        Map<String, String> initial = new HashMap<>();
        initial.put(AniListStore.DONE + "ep1", "s1");
        initial.put(AniListStore.MATCH + "ep1", "100:1:s1");
        store.record(initial);

        store.replaceSeasonMatches("s1", Collections.emptyMap());
        assertEquals("s1", store.get(AniListStore.DONE + "ep1"));
        assertNull(store.get(AniListStore.MATCH + "ep1"));
        assertTrue(store.isUnmatchedSeason("s1"));
        assertTrue(store.isDecided("s1"));

        clock.addAndGet(TimeUnit.HOURS.toMillis(24));
        assertFalse(store.isUnmatchedSeason("s1"));
        assertFalse(store.isDecided("s1"));
    }

    @Test
    public void finishSyncedAndDropPendingAreAtomicAndNoOpRecordSkipsWrite() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AtomicInteger writes = new AtomicInteger();
        AniListStore store = newStore(file, writes, new AtomicLong(1_000L));
        store.connect("tok", "alice");

        Map<String, String> pend = new HashMap<>();
        pend.put(AniListStore.PENDING + "ep1", "");
        pend.put(AniListStore.PENDING + "ep2", "");
        pend.put(AniListStore.PENDING + "ep3", "");
        store.record(pend);
        int afterRecord = writes.get();

        // Identical write must skip disk flush.
        store.record(pend);
        assertEquals(afterRecord, writes.get());

        Map<String, String> done = new LinkedHashMap<>();
        done.put("ep1", "s1");
        done.put("ep2", "s1");
        store.finishSynced(done);
        assertNull(store.get(AniListStore.PENDING + "ep1"));
        assertNull(store.get(AniListStore.PENDING + "ep2"));
        assertEquals("s1", store.get(AniListStore.DONE + "ep1"));
        assertEquals("s1", store.get(AniListStore.DONE + "ep2"));
        assertEquals("", store.get(AniListStore.PENDING + "ep3"));

        store.dropPending(Arrays.asList("ep3"));
        assertTrue(store.pending().isEmpty());
    }

    @Test
    public void deleteAllRemovesFileAndClearsUserCache() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AniListStore store = newStore(file, new AtomicInteger(), new AtomicLong(1_000L));
        store.connect("tok", "alice");
        assertTrue(file.exists());
        assertEquals("alice", store.user());

        store.deleteAll();
        assertNull(store.user());
        assertFalse(file.exists());
    }

    @Test
    public void oauthFragmentAndWindowValidation() {
        assertEquals("abc+123", AniListStore.extractAccessToken("token_type=Bearer&access_token=abc%2B123&expires_in=3600"));
        assertNull(AniListStore.extractAccessToken("access_token=&token_type=Bearer"));
        assertNull(AniListStore.extractAccessToken(null));
        assertNull(AniListStore.extractAccessToken("error=access_denied"));

        long now = 1_000_000L;
        assertTrue(AniListStore.isLoginWindowValid(Long.toString(now - 5_000L), now));
        assertTrue(AniListStore.isLoginWindowValid(Long.toString(now - AniListStore.LOGIN_WINDOW_MS), now));
        assertFalse(AniListStore.isLoginWindowValid(Long.toString(now - AniListStore.LOGIN_WINDOW_MS - 1), now));
        assertFalse(AniListStore.isLoginWindowValid(Long.toString(now + 1), now));
        assertFalse(AniListStore.isLoginWindowValid("not-a-number", now));
        assertFalse(AniListStore.isLoginWindowValid(null, now));
    }

    @Test
    public void corruptFileResetsAndAllowsReconnect() throws Exception {
        File file = tmp.newFile("onmitsu_anilist.properties");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write("token=\\uZZZZ\nuser=alice\n".getBytes(StandardCharsets.UTF_8));
        }

        AniListStore store = newStore(file, new AtomicInteger(), new AtomicLong(1_000L));
        assertNull(store.user());

        store.put(AniListStore.LOGIN_STARTED, "500");
        store.connect("tok", "alice");
        assertEquals("alice", store.user());
        assertEquals("tok", store.get(AniListStore.TOKEN));

        AniListStore reloaded = newStore(file, new AtomicInteger(), new AtomicLong(2_000L));
        assertEquals("alice", reloaded.user());
        assertEquals("tok", reloaded.get(AniListStore.TOKEN));
    }

    @Test
    public void forgetMatchesAndDisconnectPreserveExpectedState() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AniListStore store = newStore(file, new AtomicInteger(), new AtomicLong(1_000L));
        store.connect("tok", "alice");

        Map<String, String> data = new HashMap<>();
        data.put(AniListStore.SUMMARY + "s1", "100:12:12");
        data.put(AniListStore.MATCH + "ep1", "100:1:s1");
        data.put(AniListStore.DONE + "ep1", "s1");
        data.put(AniListStore.PENDING + "ep_pending", "");
        data.put(AniListStore.SUMMARY + "s2", "200:12:12");
        data.put(AniListStore.MATCH + "ep2", "200:1:s2");
        data.put(AniListStore.DONE + "ep2", "s2");
        store.record(data);

        store.forgetMatches("s1");
        assertNull(store.get(AniListStore.SUMMARY + "s1"));
        assertNull(store.get(AniListStore.MATCH + "ep1"));
        assertNull(store.get(AniListStore.DONE + "ep1"));
        assertEquals("200:12:12", store.get(AniListStore.SUMMARY + "s2"));
        assertEquals("200:1:s2", store.get(AniListStore.MATCH + "ep2"));
        assertEquals("s2", store.get(AniListStore.DONE + "ep2"));

        store.disconnect();
        assertNull(store.get(AniListStore.TOKEN));
        assertNull(store.user());
        assertEquals("", store.get(AniListStore.PENDING + "ep_pending"));
        assertEquals("s2", store.get(AniListStore.DONE + "ep2"));

        // Mutations must be no-ops when disconnected.
        store.record(Collections.singletonMap(AniListStore.TITLE + "999", "Ignored"));
        assertNull(store.get(AniListStore.TITLE + "999"));
        store.finishSynced(Collections.singletonMap("ep_pending", "s2"));
        assertEquals("", store.get(AniListStore.PENDING + "ep_pending"));
        assertNull(store.get(AniListStore.DONE + "ep_pending"));
        store.replaceSeasonMatches("s2", Collections.singletonMap(AniListStore.SUMMARY + "s2", "300:1:1"));
        assertEquals("200:12:12", store.get(AniListStore.SUMMARY + "s2"));
        store.forgetMatches("s2");
        assertEquals("200:12:12", store.get(AniListStore.SUMMARY + "s2"));
        assertEquals("200:1:s2", store.get(AniListStore.MATCH + "ep2"));
        assertEquals("s2", store.get(AniListStore.DONE + "ep2"));

        store.markUnmatched("u1");
        assertTrue(store.isUnmatched("u1"));
        assertFalse(store.isUnmatched("u2"));
        store.markUnmatchedAll(Arrays.asList("u2", "u3"));
        assertTrue(store.isUnmatched("u2"));
        assertTrue(store.isUnmatched("u3"));
    }

    @Test
    public void describeAndCurrentEntriesHandleMultiIdSummary() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AniListStore store = newStore(file, new AtomicInteger(), new AtomicLong(1_000L));
        store.connect("tok", "alice");

        Map<String, String> setup = new HashMap<>();
        setup.put(AniListStore.TITLE + "100", "Part 1");
        setup.put(AniListStore.TITLE + "200", "Part 2");
        setup.put(AniListStore.SUMMARY + "s1", "100,200:12:12");
        store.record(setup);

        assertEquals("AniList: Part 1 + Part 2 \u00b7 12 of 12 episodes", store.describe("s1"));
        assertEquals(new LinkedHashSet<>(Arrays.asList(100, 200)), store.currentEntries("s1"));
    }

    @Test
    public void recordOriginalMigratesOfflineOffFromDubToCanonical() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        AtomicInteger writes = new AtomicInteger();
        AniListStore store = newStore(file, writes, new AtomicLong(1_000L));
        store.connect("tok", "alice");

        Map<String, String> setup = new HashMap<>();
        setup.put(AniListStore.CHOICE + "dubS1", AniListStore.OFF);
        setup.put(AniListStore.SUMMARY + "subS1", "100:12:12");
        setup.put(AniListStore.MATCH + "subEp1", "100:1:subS1");
        store.record(setup);

        store.recordOriginal("dubS1", "subS1");
        assertTrue(store.isOff("dubS1"));
        assertTrue(store.isOff("subS1"));
        assertEquals(AniListStore.OFF, store.get(AniListStore.CHOICE + "subS1"));
        assertNull(store.get(AniListStore.CHOICE + "dubS1"));
        assertNull(store.get(AniListStore.SUMMARY + "subS1"));
        assertNull(store.get(AniListStore.MATCH + "subEp1"));

        int afterFirst = writes.get();
        store.recordOriginal("dubS1", "subS1");
        assertEquals(afterFirst, writes.get());
    }
}
