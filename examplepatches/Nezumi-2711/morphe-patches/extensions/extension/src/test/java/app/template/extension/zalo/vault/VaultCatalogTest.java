package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import org.junit.Test;

public class VaultCatalogTest {
    private static String parse(String xml, List<S3Listing.Listed> out) throws IOException {
        return S3Listing.parse(new ByteArrayInputStream(xml.getBytes()), out);
    }

    @Test
    public void readsListingPages() throws Exception {
        List<S3Listing.Listed> out = new ArrayList<>();
        String object = "<Contents><Key>a&amp;b</Key><LastModified>1970-01-02T00:00:01.500Z</LastModified><ETag>\"x\"</ETag>"
            + "<Size>5368709120</Size><Owner><ID>o</ID></Owner></Contents>";
        assertEquals("t/1=", parse("<?xml version=\"1.0\"?><ListBucketResult xmlns=\"http://s3.amazonaws.com/doc/2006-03-01/\">"
            + "<IsTruncated>true</IsTruncated>" + object + "<NextContinuationToken>t/1=</NextContinuationToken></ListBucketResult>", out));
        assertNull(parse("<ListBucketResult><IsTruncated>false</IsTruncated></ListBucketResult>", out));
        assertEquals(1, out.size());
        assertEquals("a&b", out.get(0).key);
        assertEquals(5368709120L, out.get(0).size);
        assertEquals(86_401_000L, out.get(0).modified);
    }

    /** Half a listing must not look like a small bucket. */
    @Test
    public void refusesBrokenListings() {
        for (String xml : new String[] { "<html></html>", "<ListBucketResult><Contents>", "",
                "<ListBucketResult><IsTruncated>true</IsTruncated></ListBucketResult>" }) {
            try {
                parse(xml, new ArrayList<>());
                fail(xml);
            } catch (IOException expected) {
                // As it should.
            }
        }
    }

    @Test
    public void onlyHashedNamesAreObjects() {
        assertTrue(VaultCatalog.isObjectName(VaultKeys.objectKey(new byte[16], "1", "2", 0)));
        assertFalse(VaultCatalog.isObjectName(VaultKeys.SALT_OBJECT));
        assertFalse(VaultCatalog.isObjectName(VaultKeys.LEGACY_SALT_OBJECT));
        assertFalse(VaultCatalog.isObjectName("z" + VaultKeys.objectKey(new byte[16], "1", "2", 0).substring(1)));
    }

    private static VaultEntry entry(int type, long size, String owner, int monthsAgo, long now) {
        VaultEntry entry = new VaultEntry();
        entry.type = type;
        entry.size = size;
        entry.owner = owner;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(now);
        calendar.add(Calendar.MONTH, -monthsAgo);
        entry.uploadedAt = calendar.getTimeInMillis();
        return entry;
    }

    @Test
    public void totalsKeepMessagesAndHiddenChatsApart() {
        Calendar january = Calendar.getInstance();
        january.set(2026, Calendar.JANUARY, 15);
        long now = january.getTimeInMillis();
        VaultEntry hidden = entry(VaultContent.VIDEO, 100, "secret", 1, now);
        hidden.hidden = true;
        VaultTotals totals = VaultTotals.of(Arrays.asList(entry(4, 5, "a", 0, now), entry(3, 7, "a", 1, now),
            entry(VaultContent.MESSAGES, 1000, null, 0, now), entry(VaultContent.UNKNOWN, 9, null, 7, now), hidden), now);
        assertEquals(1121, totals.bytes);
        assertEquals(4, totals.files);
        assertEquals(12, totals.kinds[VaultEntry.Kind.PHOTO.ordinal()]);
        assertEquals(5, VaultTotals.sum(totals.months[5]));
        assertEquals(107, VaultTotals.sum(totals.months[4]));
        assertEquals(1, totals.chats.size());
        assertEquals(12, VaultTotals.sum(totals.chats.get("a")));
        assertEquals(100, totals.largest.get(0).size);
    }

    /** The sender chooses a document's name, and it becomes a file name in Downloads. */
    @Test
    public void fileNamesAreSafe() {
        VaultEntry entry = new VaultEntry();
        entry.type = VaultContent.FILE;
        entry.title = "../../b\u202Etxt/Báo cáo.pdf";
        assertEquals("_.._b_txt_Báo cáo.pdf", entry.fileName("bin"));
        entry.title = " ";
        entry.path = "/x/y/a.docx";
        assertEquals("a.docx", entry.fileName("bin"));
        entry.hidden = true;
        assertTrue(entry.fileName(null).matches("zalo-\\d{8}-\\d{6}\\.docx"));
        entry.hidden = false;
        entry.type = VaultContent.PHOTO;
        entry.path = "/x/f7096.jpg";
        assertTrue(entry.fileName(null).matches("zalo-\\d{8}-\\d{6}\\.jpg"));
        entry.path = null;
        assertTrue(entry.fileName(null).matches("zalo-\\d{8}-\\d{6}"));
    }
}
