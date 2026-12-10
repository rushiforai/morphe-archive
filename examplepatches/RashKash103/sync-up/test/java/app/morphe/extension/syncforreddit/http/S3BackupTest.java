package app.morphe.extension.syncforreddit.http;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.SortedMap;
import java.util.TreeMap;

import app.morphe.extension.syncforreddit.settings.S3Crypt;
import app.morphe.extension.syncforreddit.settings.S3Signer;

/**
 * Offline checks for backing up to S3: the request signing and the encryption.
 *
 * <p>The signing is checked against the worked examples AWS publishes for Signature Version 4
 * with S3, using its documented example key. A signature that is wrong in any one byte is
 * refused by every server as {@code SignatureDoesNotMatch}, which says nothing about where, so it
 * is pinned here rather than found on a device.
 */
public final class S3BackupTest {
    private static int checks;

    private static final String ACCESS = "AKIAIOSFODNN7EXAMPLE";
    private static final String SECRET = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    public static void main(String[] args) throws Exception {
        signsAGetObject();
        signsAListing();
        encodesAsS3Insists();
        sealsAndOpens();
        refusesTheWrongPassphrase();
        tellsPlainFromSealed();
        System.out.println("S3BackupTest: " + checks + " checks passed");
    }

    /** AWS's "GET Object" example, which signs a Range header beside the three ours always do. */
    private static void signsAGetObject() {
        SortedMap<String, String> headers = new TreeMap<>();
        headers.put("host", "examplebucket.s3.amazonaws.com");
        headers.put("range", "bytes=0-9");
        headers.put("x-amz-content-sha256", S3Signer.EMPTY_PAYLOAD);
        headers.put("x-amz-date", "20130524T000000Z");
        String signed = S3Signer.authorization("GET", "/test.txt", new TreeMap<>(), headers,
                S3Signer.EMPTY_PAYLOAD, "20130524T000000Z", "us-east-1", ACCESS, SECRET);
        check(signed.endsWith(
                "Signature=f0e8bdb87c964420e857bd35b5d6ed310bd44f0170aba48dd91039c6036bdb41"),
                "GET Object signature: " + signed);
        check(signed.contains("SignedHeaders=host;range;x-amz-content-sha256;x-amz-date"),
                "signed headers: " + signed);
        check(signed.startsWith("AWS4-HMAC-SHA256 Credential=" + ACCESS
                + "/20130524/us-east-1/s3/aws4_request"), "credential: " + signed);
    }

    /** AWS's "GET Bucket (List Objects)" example, which is what finding the backups is. */
    private static void signsAListing() {
        SortedMap<String, String> query = new TreeMap<>();
        query.put("max-keys", "2");
        query.put("prefix", "J");
        SortedMap<String, String> headers = new TreeMap<>();
        headers.put("host", "examplebucket.s3.amazonaws.com");
        headers.put("x-amz-content-sha256", S3Signer.EMPTY_PAYLOAD);
        headers.put("x-amz-date", "20130524T000000Z");
        String signed = S3Signer.authorization("GET", "/", query, headers,
                S3Signer.EMPTY_PAYLOAD, "20130524T000000Z", "us-east-1", ACCESS, SECRET);
        check(signed.endsWith(
                "Signature=34b48302e7b5fa45bde8084f4b7868a86f0a534bc59db6670ed5711ef69dc6f7"),
                "List Objects signature: " + signed);
    }

    private static void encodesAsS3Insists() {
        check(S3Signer.encode("sync-up/a b/x~y.txt", true).equals("sync-up/a%20b/x~y.txt"),
                "a path keeps its slashes and writes a space as %20");
        check(S3Signer.encode("sync-up/", false).equals("sync-up%2F"),
                "a query value encodes its slash");
        check(S3Signer.encode("é", false).equals("%C3%A9"), "UTF-8, in upper case hex");
    }

    private static void sealsAndOpens() throws Exception {
        byte[] plain = "{\n    \"ui_mode_new\": 5\n}".getBytes(StandardCharsets.UTF_8);
        byte[] sealed = S3Crypt.encrypt(plain, "correct horse battery staple ");
        check(!Arrays.equals(sealed, plain), "the sealed form is not the plain one");
        check(Arrays.equals(S3Crypt.decrypt(sealed, "correct horse battery staple "), plain),
                "opens with the same passphrase, trailing space and all");
        byte[] again = S3Crypt.encrypt(plain, "correct horse battery staple ");
        check(!Arrays.equals(sealed, again), "every backup has its own salt and nonce");
    }

    private static void refusesTheWrongPassphrase() throws Exception {
        byte[] sealed = S3Crypt.encrypt("{}".getBytes(StandardCharsets.UTF_8), "one");
        try {
            S3Crypt.decrypt(sealed, "two");
            check(false, "a wrong passphrase must not open it");
        } catch (S3Crypt.WrongPassphrase expected) {
            check(true, "");
        }
        sealed[sealed.length - 1] ^= 1;
        try {
            S3Crypt.decrypt(sealed, "one");
            check(false, "a damaged backup must not open");
        } catch (S3Crypt.WrongPassphrase expected) {
            check(true, "");
        }
    }

    private static void tellsPlainFromSealed() throws Exception {
        check(!S3Crypt.isEncrypted("{\"a\":1}".getBytes(StandardCharsets.UTF_8)),
                "Sync's JSON is plain");
        check(S3Crypt.isEncrypted(S3Crypt.encrypt(new byte[0], "x")), "ours is sealed");
    }

    private static void check(boolean holds, String what) {
        if (!holds) {
            throw new AssertionError(what);
        }
        checks++;
    }
}
