/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License, version 3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;

import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.TrustAnchor;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.cast.CastRevocation.Crl;
import app.morphe.extension.shared.cast.CastRevocation.CrlBundle;
import app.morphe.extension.shared.cast.CastRevocation.SerialNumberRange;
import app.morphe.extension.shared.cast.CastRevocation.TbsCrl;

/** Chromium's required Cast CRL policy with an offline fallback. */
final class CastCertificateRevocation {
    private static final long FALLBACK_VALIDITY_SECONDS = TimeUnit.DAYS.toSeconds(20 * 7);
    private static final int SHA_256_BYTES = 32;

    private CastCertificateRevocation() {
    }

    static void check(CertificateFactory factory, List<X509Certificate> path, byte[] receiverBundle, Date now)
            throws GeneralSecurityException {
        Set<TrustAnchor> roots = Set.of(CastCertificateChain.anchor(factory, CastTrustData.CRL_ROOT));
        long nowSeconds = TimeUnit.MILLISECONDS.toSeconds(now.getTime());
        TbsCrl fallback = null;
        if (nowSeconds >= CastTrustData.FALLBACK_SNAPSHOT_SECONDS
                && nowSeconds - CastTrustData.FALLBACK_SNAPSHOT_SECONDS <= FALLBACK_VALIDITY_SECONDS) {
            Date fallbackSignerDate = new Date(TimeUnit.SECONDS.toMillis(CastTrustData.FALLBACK_SIGNER_VERIFY_SECONDS));
            // The signature and issuer are still verified. Only this pinned bundle has a snapshot-based lifetime.
            fallback = verifyBundle(factory, roots, Base64.getDecoder().decode(CastTrustData.FALLBACK_CRL),
                    fallbackSignerDate, true);
        }

        TbsCrl receiver = null;
        if (receiverBundle != null && receiverBundle.length != 0) {
            try {
                receiver = verifyBundle(factory, roots, receiverBundle, now, false);
            } catch (CertificateException invalidReceiverCrl) {
                if (fallback == null) {
                    throw invalidReceiverCrl;
                }
            }
        }
        if (receiver == null && fallback == null) {
            throw new CertificateException("Cast device must provide a current signed revocation list");
        }

        // Check both when available; a valid receiver list may not override a fallback revocation.
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        ByteString[] spkiHashes = new ByteString[path.size()];
        for (int index = 0; index < spkiHashes.length; index++) {
            byte[] hash = CastCertificateDer.hashSubjectPublicKeyInfo(path.get(index), digest);
            spkiHashes[index] = ByteString.copyFrom(hash);
        }
        if (fallback != null) {
            checkRevocation(fallback, path, spkiHashes);
        }
        if (receiver != null) {
            checkRevocation(receiver, path, spkiHashes);
        }
    }

    private static TbsCrl verifyBundle(CertificateFactory factory, Set<TrustAnchor> roots, byte[] bundle, Date date,
                                       boolean fallback)
            throws GeneralSecurityException {
        try {
            for (Crl entry : CrlBundle.parseFrom(bundle).getCrlsList()) {
                TbsCrl data = TbsCrl.parseFrom(entry.getTbsCrl());
                if (data.getVersion() == 0) {
                    verifyCrl(factory, roots, entry, data, date, fallback);
                    return data;
                }
            }
        } catch (InvalidProtocolBufferException malformed) {
            throw new CertificateException("Malformed Cast revocation list", malformed);
        } catch (GeneralSecurityException untrusted) {
            throw new CertificateException("Untrusted or expired Cast revocation list", untrusted);
        }
        throw new CertificateException("Unsupported Cast revocation list version");
    }

    private static void verifyCrl(CertificateFactory factory, Set<TrustAnchor> roots, Crl entry, TbsCrl data, Date date,
                                  boolean fallback) throws GeneralSecurityException {
        long seconds = TimeUnit.MILLISECONDS.toSeconds(date.getTime());
        if (!data.hasNotBeforeSeconds() || !data.hasNotAfterSeconds() || data.getNotBeforeSeconds() < 0
                || data.getNotAfterSeconds() < data.getNotBeforeSeconds()
                || (!fallback && (seconds < data.getNotBeforeSeconds() || seconds > data.getNotAfterSeconds()))) {
            throw new CertificateException("Cast revocation list is outside its validity period");
        }

        X509Certificate signer = CastCertificateChain.parse(factory, entry.getSignerCert().toByteArray());
        CastCertificateChain.requireRsaKey(signer);
        CastCertificateChain.buildPath(signer, List.of(signer), roots, date);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(signer.getPublicKey());
        signature.update(entry.getTbsCrl().asReadOnlyByteBuffer());
        if (!signature.verify(entry.getSignature().toByteArray())) {
            throw new CertificateException("Invalid Cast revocation list signature");
        }
        for (ByteString hash : data.getRevokedPublicKeyHashesList()) {
            if (hash.size() != SHA_256_BYTES) {
                throw new CertificateException("Invalid Cast revocation key hash");
            }
        }
        for (SerialNumberRange range : data.getRevokedSerialNumberRangesList()) {
            if (range.getIssuerPublicKeyHash().size() != SHA_256_BYTES || !range.hasFirstSerialNumber()
                    || !range.hasLastSerialNumber()
                    || Long.compareUnsigned(range.getFirstSerialNumber(), range.getLastSerialNumber()) > 0) {
                throw new CertificateException("Invalid Cast revocation serial range");
            }
        }
    }

    private static void checkRevocation(TbsCrl data, List<X509Certificate> path, ByteString[] spkiHashes)
            throws CertificateException {
        Set<ByteString> revokedKeys = new HashSet<>(data.getRevokedPublicKeyHashesList());
        for (int index = 0; index < path.size(); index++) {
            ByteString keyHash = spkiHashes[index];
            if (revokedKeys.contains(keyHash)) {
                throw new CertificateException("Cast certificate key has been revoked");
            }
            if (index == 0 || data.getRevokedSerialNumberRangesCount() == 0) {
                continue;
            }

            BigInteger serial = path.get(index - 1).getSerialNumber();
            if (serial.signum() <= 0 || serial.bitLength() > Long.SIZE) {
                continue;
            }
            long value = serial.longValue();
            for (SerialNumberRange range : data.getRevokedSerialNumberRangesList()) {
                if (keyHash.equals(range.getIssuerPublicKeyHash())
                        && Long.compareUnsigned(value, range.getFirstSerialNumber()) >= 0
                        && Long.compareUnsigned(value, range.getLastSerialNumber()) <= 0) {
                    throw new CertificateException("Cast certificate serial number has been revoked");
                }
            }
        }
    }
}
