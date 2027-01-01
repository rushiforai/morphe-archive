package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FilePairedStoreTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private static final String ID_A = "mfrggzdfmztwq2lknnwg23tpoa";
    private static final String ID_B = "gezdgnbvgy3tqojqgezdgnbvgy";
    private static final String FP_A = Hex.sha256HexOfText("a");
    private static final String FP_B = Hex.sha256HexOfText("b");

    private static void write(File file, String text) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } finally {
            out.close();
        }
    }

    @Test
    public void newStoreIsEmptyAndDoesNotCreateAFile() throws Exception {
        File file = new File(temp.getRoot(), "paired.json");
        FilePairedStore store = new FilePairedStore(file);
        assertTrue(store.list().isEmpty());
        assertFalse(file.exists());
    }

    @Test
    public void addsPersistsAndReloads() throws Exception {
        File file = new File(temp.getRoot(), "sub/paired.json");
        FilePairedStore store = new FilePairedStore(file);
        PairedDesktop a = new PairedDesktop(ID_A, "My PC \u00fc \"quoted\"", FP_A, 1234567890123L);
        PairedDesktop b = new PairedDesktop(ID_B, "Laptop", FP_B, 5L);
        store.add(a);
        store.add(b);
        List<PairedDesktop> loaded = new FilePairedStore(file).list();
        assertEquals(2, loaded.size());
        assertEquals(a, loaded.get(0));
        assertEquals(b, loaded.get(1));
    }

    @Test
    public void addWithTheSameIdReplacesTheEntry() throws Exception {
        File file = new File(temp.getRoot(), "paired.json");
        FilePairedStore store = new FilePairedStore(file);
        store.add(new PairedDesktop(ID_A, "old", FP_A, 1));
        store.add(new PairedDesktop(ID_A, "new", FP_B, 2));
        assertEquals(1, store.list().size());
        assertEquals("new", new FilePairedStore(file).list().get(0).name);
        assertEquals(FP_B, new FilePairedStore(file).list().get(0).fingerprint);
    }

    @Test
    public void removeDeletesAndPersists() throws Exception {
        File file = new File(temp.getRoot(), "paired.json");
        FilePairedStore store = new FilePairedStore(file);
        store.add(new PairedDesktop(ID_A, "a", FP_A, 1));
        store.add(new PairedDesktop(ID_B, "b", FP_B, 2));
        assertTrue(store.remove(ID_A));
        assertFalse(store.remove(ID_A));
        assertEquals(1, new FilePairedStore(file).list().size());
        assertEquals(ID_B, new FilePairedStore(file).list().get(0).desktopId);
    }

    @Test
    public void listIsASnapshot() throws Exception {
        FilePairedStore store = new FilePairedStore(new File(temp.getRoot(), "paired.json"));
        List<PairedDesktop> before = store.list();
        store.add(new PairedDesktop(ID_A, "a", FP_A, 1));
        assertTrue(before.isEmpty());
        assertEquals(1, store.list().size());
    }

    @Test
    public void noTemporaryFileStaysAfterAWrite() throws Exception {
        File file = new File(temp.getRoot(), "paired.json");
        new FilePairedStore(file).add(new PairedDesktop(ID_A, "a", FP_A, 1));
        assertFalse(new File(temp.getRoot(), "paired.json.tmp").exists());
    }

    private void assertDamaged(String content) throws Exception {
        File file = temp.newFile();
        write(file, content);
        try {
            new FilePairedStore(file);
            fail("accepted: " + content);
        } catch (IOException expected) {
            // ok
        }
    }

    @Test
    public void strictReaderRefusesDamagedFiles() throws Exception {
        assertDamaged("");
        assertDamaged("not json");
        assertDamaged("{}");
        assertDamaged("{\"v\":2,\"count\":0}");
        assertDamaged("{\"v\":1}");
        assertDamaged("{\"v\":1,\"count\":\"0\"}");
        assertDamaged("{\"v\":1,\"count\":-1}");
        assertDamaged("{\"v\":1,\"count\":33}");
        assertDamaged("{\"v\":1,\"count\":0,\"extra\":1}");
        assertDamaged("{\"v\":1,\"count\":1}");
        assertDamaged("{\"v\":1,\"count\":1,\"d0.id\":\"" + ID_A + "\",\"d0.name\":\"a\",\"d0.fp\":\"" + FP_A
                + "\",\"d0.at\":\"1\"}");
        assertDamaged("{\"v\":1,\"count\":1,\"d0.id\":\"bad\",\"d0.name\":\"a\",\"d0.fp\":\"" + FP_A
                + "\",\"d0.at\":1}");
        assertDamaged("{\"v\":1,\"count\":1,\"d0.id\":\"" + ID_A + "\",\"d0.name\":\"a\",\"d0.fp\":\"xyz\",\"d0.at\":1}");
        assertDamaged("{\"v\":1,\"count\":2,\"d0.id\":\"" + ID_A + "\",\"d0.name\":\"a\",\"d0.fp\":\"" + FP_A
                + "\",\"d0.at\":1,\"d1.id\":\"" + ID_A + "\",\"d1.name\":\"a\",\"d1.fp\":\"" + FP_A + "\",\"d1.at\":1}");
        assertDamaged("{\"v\":1,\"count\":0,\"count\":0}");
    }

    @Test
    public void aDamagedFileIsNeverOverwrittenByTheConstructor() throws Exception {
        File file = temp.newFile();
        write(file, "garbage");
        try {
            new FilePairedStore(file);
            fail();
        } catch (IOException expected) {
            // ok
        }
        assertEquals("garbage", new String(Identity.readAll(file), StandardCharsets.UTF_8));
    }

    @Test
    public void conditionalNameUpdateNeverReinsertsRemovedOrMismatchedEntry() throws Exception {
        File file = new File(temp.getRoot(), "paired.json");
        FilePairedStore store = new FilePairedStore(file);
        store.add(new PairedDesktop(ID_A, "old", FP_A, 10L));

        PairedDesktop updated = store.updateNameIfPresent(ID_A, FP_A, "Actual PC");
        assertEquals("Actual PC", updated.name);
        assertEquals(10L, updated.pairedAtMs);
        assertEquals("Actual PC", new FilePairedStore(file).list().get(0).name);

        // Mismatched fingerprint does not overwrite or return an entry.
        assertEquals(null, store.updateNameIfPresent(ID_A, FP_B, "Wrong"));
        assertEquals("Actual PC", new FilePairedStore(file).list().get(0).name);

        // Removed (revoked) entry is never reinserted.
        assertTrue(store.remove(ID_A));
        assertEquals(null, store.updateNameIfPresent(ID_A, FP_A, "Resurrected"));
        assertTrue(new FilePairedStore(file).list().isEmpty());
    }
}
