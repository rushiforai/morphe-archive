package app.template.extension.phaseai.accounts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccountSwitcherTest {
    private File dir;
    private FakeCipher cipher;
    private FakeHost host;
    private AccountStore store;
    private PendingStore pending;
    private AccountSwitcher switcher;

    @Before
    public void setUp() throws IOException {
        dir = Files.createTempDirectory("phase-ai-accounts").toFile();
        cipher = new FakeCipher();
        host = new FakeHost();
        store = new AccountStore(dir, cipher);
        pending = new PendingStore(dir);
        switcher = new AccountSwitcher(host, store, pending);
    }

    @After
    public void tearDown() {
        delete(dir);
    }

    @Test
    public void addAccountClearsLiveSessionAndCapturesTheNewLoginOnNextStart() {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        assertEquals("a", store.load("a").id());

        assertTrue(switcher.prepareAdd());
        assertEquals("ADD", pending.read());
        // Nothing changes in the live app until the restart runs the pending action.
        assertEquals("a", host.live.id());

        assertTrue(switcher.applyPending());
        assertNull(host.live);
        assertNull(pending.read());

        // User signs in to the second account after restart; next startup saves it.
        host.live = session("b", "bob-account", "token-b");
        assertFalse(switcher.onAppStart());
        assertEquals("b", host.live.id());
        assertEquals(2, store.list().size());
        assertEquals("bob-account", store.load("b").label());
    }

    @Test
    public void switchSavesCurrentThenRestoresChosenSnapshot() {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        host.live = session("b", "bob-account", "token-b");
        assertTrue(switcher.prepareSwitch("a"));
        assertTrue(pending.read().startsWith("SWITCH:a"));
        assertEquals("b", host.live.id());

        assertTrue(switcher.applyPending());
        assertEquals("a", host.live.id());
        assertEquals("{\"id\":\"a\",\"token\":\"token-a\"}", host.live.payload());
        assertNull(pending.read());
        assertEquals(2, store.list().size());
        assertEquals("bob-account", store.load("b").label());
    }

    @Test
    public void switchToCurrentOrUnknownAccountIsRejectedWithoutStaging() {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        assertFalse(switcher.prepareSwitch("a"));
        assertFalse(switcher.prepareSwitch("missing"));
        assertFalse(switcher.prepareSwitch("../escape"));
        assertNull(pending.read());
    }

    @Test
    public void corruptedSnapshotFailsClosedAndLeavesLiveSessionUntouched() throws IOException {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        File file = new File(dir, "a");
        assertTrue(file.isFile());
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write("corrupt".getBytes(StandardCharsets.UTF_8));
        }
        assertNull(store.load("a"));
        assertFalse(switcher.prepareSwitch("a"));

        assertTrue(pending.write("SWITCH:a"));
        assertFalse(switcher.applyPending());
        assertEquals("a", host.live.id());
        assertNull(pending.read());
    }

    @Test
    public void cipherFailureDoesNotCreateFileOrThrow() {
        cipher.failEncrypt = true;
        host.live = session("a", "alice-account", "token-a");
        assertFalse(switcher.captureCurrent());
        assertFalse(new File(dir, "a").exists());
        assertFalse(switcher.prepareAdd());
        assertNull(pending.read());
        assertEquals("a", host.live.id());
    }

    @Test
    public void removeDeletesOnlySavedSnapshotAndNeverCurrent() {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        host.live = session("b", "bob-account", "token-b");
        assertTrue(switcher.captureCurrent());

        assertFalse(switcher.remove("b"));
        assertTrue(switcher.remove("a"));
        assertNull(store.load("a"));
        assertEquals("b", host.live.id());
        assertEquals(Collections.singletonList("a"), host.forgotten);
        assertEquals(1, store.list().size());
    }

    @Test
    public void savedLabelsRefreshFromHostWithoutTouchingEncryptedSnapshot() {
        host.live = session("a", "old-account", "token-a");
        assertTrue(switcher.captureCurrent());
        host.live = session("b", "bob-account", "token-b");
        host.refresh = "fresh-account";
        List<AccountStore.StoredEntry> others = switcher.others();
        assertEquals(1, others.size());
        assertEquals("fresh-account", others.get(0).label());
        assertEquals("old-account", store.load("a").label());
    }

    @Test
    public void wrongCiphertextForAnotherAccountIsRejected() throws IOException {
        host.live = session("a", "alice-account", "token-a");
        assertTrue(switcher.captureCurrent());
        byte[] raw = Files.readAllBytes(new File(dir, "a").toPath());
        Files.write(new File(dir, "b").toPath(), raw);
        assertNull(store.load("b"));
    }

    private static AccountSession session(String id, String label, String token) {
        return new AccountSession(id, label, "{\"id\":\"" + id + "\",\"token\":\"" + token + "\"}");
    }

    private static void delete(File file) {
        if (file == null) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private static final class FakeCipher implements SessionCipher {
        boolean failEncrypt;

        @Override
        public byte[] encrypt(String accountId, String payload) throws IOException {
            if (failEncrypt) throw new IOException("key unavailable");
            byte[] data = payload.getBytes(StandardCharsets.UTF_8);
            byte[] out = new byte[data.length];
            for (int i = 0; i < data.length; i++) out[i] = (byte) (data[i] ^ 0x5A);
            return out;
        }

        @Override
        public String decrypt(String accountId, byte[] stored) throws IOException {
            if (stored == null || stored.length == 0) throw new IOException("truncated");
            byte[] out = new byte[stored.length];
            for (int i = 0; i < stored.length; i++) out[i] = (byte) (stored[i] ^ 0x5A);
            String json = new String(out, StandardCharsets.UTF_8);
            if (!json.startsWith("{") || !json.contains("\"id\":\"" + accountId + "\"")) {
                throw new IOException("bad record");
            }
            return json;
        }
    }

    private static final class FakeHost implements AccountHost {
        AccountSession live;
        String refresh;
        final List<String> forgotten = new ArrayList<>();

        @Override public String namespace() { return "fake"; }
        @Override public AccountSession readCurrent() { return live; }
        @Override public boolean restoreSession(AccountSession account) {
            live = account;
            return true;
        }
        @Override public boolean clearLiveSession() {
            live = null;
            return true;
        }
        @Override public boolean forgetSavedSession(String accountId) {
            forgotten.add(accountId);
            return true;
        }
        @Override public String refreshLabel(String accountId, String fallback) {
            return refresh == null ? fallback : refresh;
        }
    }
}
