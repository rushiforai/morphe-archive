package dev.cliplink.extension.core;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.SecureRandom;
import java.security.Signature;

/**
 * Writes a self-signed X.509 v3 certificate with its own small DER writer.
 *
 * <p>The certificate has an ECDSA P-256 key, the signature algorithm ecdsa-with-SHA256,
 * key usage digitalSignature, extended key usage serverAuth and clientAuth, and the
 * subject alternative name DNS "clink.local". The validity is 2000-01-01 to 2100-01-01.
 * The validity is not used for trust. Trust is by fingerprint only.
 *
 * <p>This code is written from the X.509 and DER rules (RFC 5280, ITU-T X.690). It has no
 * shared code with other projects.
 */
public final class X509Builder {
    private static final int TAG_INTEGER = 0x02;
    private static final int TAG_BIT_STRING = 0x03;
    private static final int TAG_OCTET_STRING = 0x04;
    private static final int TAG_OID = 0x06;
    private static final int TAG_UTF8_STRING = 0x0c;
    private static final int TAG_UTC_TIME = 0x17;
    private static final int TAG_GENERALIZED_TIME = 0x18;
    private static final int TAG_SEQUENCE = 0x30;
    private static final int TAG_SET = 0x31;
    private static final int TAG_BOOLEAN = 0x01;
    private static final int TAG_CONTEXT_0 = 0xa0;
    private static final int TAG_CONTEXT_3 = 0xa3;
    private static final int TAG_DNS_NAME = 0x82;

    private static final String OID_ECDSA_SHA256 = "1.2.840.10045.4.3.2";
    private static final String OID_COMMON_NAME = "2.5.4.3";
    private static final String OID_KEY_USAGE = "2.5.29.15";
    private static final String OID_EXT_KEY_USAGE = "2.5.29.37";
    private static final String OID_SUBJECT_ALT_NAME = "2.5.29.17";
    private static final String OID_BASIC_CONSTRAINTS = "2.5.29.19";
    private static final String OID_SERVER_AUTH = "1.3.6.1.5.5.7.3.1";
    private static final String OID_CLIENT_AUTH = "1.3.6.1.5.5.7.3.2";

    public static final String DNS_NAME = "clink.local";

    private X509Builder() {
    }

    /**
     * Builds the certificate for {@code keyPair} and signs it with the private key.
     *
     * @param keyPair an EC P-256 key pair
     * @param commonName the subject and issuer common name
     * @return the DER bytes of the certificate
     */
    public static byte[] selfSigned(KeyPair keyPair, String commonName, SecureRandom random)
            throws GeneralSecurityException {
        byte[] serial = new byte[16];
        random.nextBytes(serial);
        // The first byte is non-zero and its top bit is clear. So the integer is positive and minimal.
        serial[0] = (byte) ((serial[0] & 0x3f) | 0x40);

        byte[] signatureAlgorithm = sequence(oid(OID_ECDSA_SHA256));
        byte[] name = sequence(set(sequence(oid(OID_COMMON_NAME),
                tlv(TAG_UTF8_STRING, commonName.getBytes(StandardCharsets.UTF_8)))));
        byte[] validity = sequence(
                tlv(TAG_UTC_TIME, ascii("000101000000Z")),
                tlv(TAG_GENERALIZED_TIME, ascii("21000101000000Z")));
        byte[] publicKeyInfo = keyPair.getPublic().getEncoded();

        byte[] extensions = tlv(TAG_CONTEXT_3, sequence(
                extension(OID_BASIC_CONSTRAINTS, false, sequence()),
                extension(OID_KEY_USAGE, true, tlv(TAG_BIT_STRING, new byte[] {0x07, (byte) 0x80})),
                extension(OID_EXT_KEY_USAGE, false, sequence(oid(OID_SERVER_AUTH), oid(OID_CLIENT_AUTH))),
                extension(OID_SUBJECT_ALT_NAME, false,
                        sequence(tlv(TAG_DNS_NAME, ascii(DNS_NAME))))));

        byte[] tbs = sequence(
                tlv(TAG_CONTEXT_0, tlv(TAG_INTEGER, new byte[] {0x02})), // version 3
                tlv(TAG_INTEGER, serial),
                signatureAlgorithm,
                name,
                validity,
                name,
                publicKeyInfo,
                extensions);

        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(keyPair.getPrivate(), random);
        signer.update(tbs);
        byte[] signature = signer.sign();

        byte[] signatureBits = new byte[signature.length + 1];
        System.arraycopy(signature, 0, signatureBits, 1, signature.length); // 0 unused bits
        return sequence(tbs, signatureAlgorithm, tlv(TAG_BIT_STRING, signatureBits));
    }

    // ---------------------------------------------------------------------------------------
    // DER helpers
    // ---------------------------------------------------------------------------------------

    private static byte[] extension(String oid, boolean critical, byte[] value) {
        if (critical) {
            return sequence(oid(oid), tlv(TAG_BOOLEAN, new byte[] {(byte) 0xff}),
                    tlv(TAG_OCTET_STRING, value));
        }
        return sequence(oid(oid), tlv(TAG_OCTET_STRING, value));
    }

    private static byte[] sequence(byte[]... parts) {
        return tlv(TAG_SEQUENCE, concat(parts));
    }

    private static byte[] set(byte[]... parts) {
        return tlv(TAG_SET, concat(parts));
    }

    private static byte[] oid(String dotted) {
        String[] parts = dotted.split("\\.");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(Integer.parseInt(parts[0]) * 40 + Integer.parseInt(parts[1]));
        for (int i = 2; i < parts.length; i++) {
            long value = Long.parseLong(parts[i]);
            int groups = 1;
            while ((value >> (7 * groups)) != 0) {
                groups++;
            }
            for (int g = groups - 1; g >= 0; g--) {
                int bits = (int) ((value >> (7 * g)) & 0x7f);
                out.write(g == 0 ? bits : (bits | 0x80));
            }
        }
        return tlv(TAG_OID, out.toByteArray());
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    static byte[] tlv(int tag, byte[] content) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(content.length + 6);
        out.write(tag);
        int length = content.length;
        if (length < 0x80) {
            out.write(length);
        } else if (length <= 0xff) {
            out.write(0x81);
            out.write(length);
        } else if (length <= 0xffff) {
            out.write(0x82);
            out.write(length >> 8);
            out.write(length & 0xff);
        } else {
            throw new IllegalArgumentException("DER value is too long for this writer");
        }
        out.write(content, 0, content.length);
        return out.toByteArray();
    }

    private static byte[] concat(byte[][] parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.write(part, 0, part.length);
        }
        return out.toByteArray();
    }
}
