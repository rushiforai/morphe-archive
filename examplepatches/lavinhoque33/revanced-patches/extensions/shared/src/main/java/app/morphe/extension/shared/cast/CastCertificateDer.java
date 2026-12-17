/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License, version 3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

/** Extracts values for Cast checks that are not exposed by X509Certificate. */
final class CastCertificateDer {
    private static final int INTEGER = 0x02;
    private static final int OCTET_STRING = 0x04;
    private static final int OBJECT_IDENTIFIER = 0x06;
    private static final int SEQUENCE = 0x30;
    private static final int VERSION = 0xa0;
    private static final String CERTIFICATE_POLICIES = "2.5.29.32";
    private static final byte[] AUDIO_ONLY_POLICY = {
            0x2b, 0x06, 0x01, 0x04, 0x01, (byte) 0xd6, 0x79, 0x02, 0x05, 0x02
    };

    private CastCertificateDer() {
    }

    static boolean isAudioOnly(X509Certificate certificate) throws CertificateException {
        byte[] extension = certificate.getExtensionValue(CERTIFICATE_POLICIES);
        if (extension == null) {
            return false;
        }

        ByteBuffer octets = readValue(ByteBuffer.wrap(extension), OCTET_STRING);
        ByteBuffer policies = readValue(octets, SEQUENCE);
        while (policies.hasRemaining()) {
            ByteBuffer policy = readValue(policies, SEQUENCE);
            ByteBuffer oid = readValue(policy, OBJECT_IDENTIFIER);
            if (oid.equals(ByteBuffer.wrap(AUDIO_ONLY_POLICY))) {
                return true;
            }
        }
        return false;
    }

    static byte[] hashSubjectPublicKeyInfo(X509Certificate certificate, MessageDigest digest)
            throws CertificateException {
        // Hash the original SPKI TLV; a provider may re-encode PublicKey.getEncoded() differently.
        ByteBuffer signedCertificate = readValue(ByteBuffer.wrap(certificate.getEncoded()), SEQUENCE);
        ByteBuffer tbs = readValue(signedCertificate, SEQUENCE);
        if (tbs.hasRemaining() && (tbs.get(tbs.position()) & 0xff) == VERSION) {
            skipValue(tbs, VERSION);
        }
        skipValue(tbs, INTEGER); // serial number
        skipValue(tbs, SEQUENCE); // signature algorithm
        skipValue(tbs, SEQUENCE); // issuer
        skipValue(tbs, SEQUENCE); // validity
        skipValue(tbs, SEQUENCE); // subject

        int start = tbs.position();
        skipValue(tbs, SEQUENCE);
        digest.update(tbs.array(), tbs.arrayOffset() + start, tbs.position() - start);
        return digest.digest();
    }

    private static ByteBuffer readValue(ByteBuffer source, int tag) throws CertificateException {
        int length = readLength(source, tag);
        ByteBuffer value = source.slice();
        value.limit(length);
        source.position(source.position() + length);
        return value;
    }

    private static void skipValue(ByteBuffer source, int tag) throws CertificateException {
        int length = readLength(source, tag);
        source.position(source.position() + length);
    }

    private static int readLength(ByteBuffer source, int tag) throws CertificateException {
        if (source.remaining() < 2 || (source.get() & 0xff) != tag) {
            throw new CertificateException("Malformed Cast certificate DER tag");
        }
        long length = source.get() & 0xff;
        if (length >= 128) {
            int lengthBytes = (int) length & 0x7f;
            if (lengthBytes == 0 || lengthBytes > Integer.BYTES || lengthBytes > source.remaining()
                    || source.get(source.position()) == 0) {
                throw new CertificateException("Malformed Cast certificate DER length");
            }
            length = 0;
            for (int i = 0; i < lengthBytes; i++) {
                length = (length << 8) | (source.get() & 0xff);
            }
            if (length < 128) {
                throw new CertificateException("Non-minimal Cast certificate DER length");
            }
        }
        if (length > source.remaining()) {
            throw new CertificateException("Truncated Cast certificate DER value");
        }
        return (int) length;
    }
}
