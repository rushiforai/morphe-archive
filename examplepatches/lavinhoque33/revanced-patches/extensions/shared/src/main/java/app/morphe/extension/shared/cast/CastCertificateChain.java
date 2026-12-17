/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License, version 3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.cert.CertPathBuilder;
import java.security.cert.CertPathBuilderException;
import java.security.cert.CertStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.CollectionCertStoreParameters;
import java.security.cert.PKIXBuilderParameters;
import java.security.cert.PKIXCertPathBuilderResult;
import java.security.cert.TrustAnchor;
import java.security.cert.X509CertSelector;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Validates device identity, not the temporary certificate from the TLS handshake. */
final class CastCertificateChain {
    private static final String CLIENT_AUTH = "1.3.6.1.5.5.7.3.2";
    private static final String ANY_EXTENDED_KEY_USAGE = "2.5.29.37.0";
    private static final String RSA_PSS = "1.2.840.113549.1.1.10";
    // Chromium permits SHA-1 for legacy Cast-issued certificates (not arbitrary TLS certificates).
    private static final Set<String> CAST_SIGNATURE_ALGORITHMS = Set.of(
            "1.2.840.113549.1.1.5", "1.2.840.113549.1.1.11", // RSA/SHA-1, RSA/SHA-256.
            "1.2.840.113549.1.1.12", "1.2.840.113549.1.1.13", // RSA/SHA-384, RSA/SHA-512.
            "1.2.840.10045.4.1", "1.2.840.10045.4.3.2", // ECDSA/SHA-1, ECDSA/SHA-256.
            "1.2.840.10045.4.3.3", "1.2.840.10045.4.3.4"); // ECDSA/SHA-384, ECDSA/SHA-512.

    record VerifiedReceiver(X509Certificate certificate, boolean audioOnly) {
    }

    private CastCertificateChain() {
    }

    static VerifiedReceiver verify(byte[] leafDer, List<byte[]> intermediatesDer, byte[] crlDer)
            throws GeneralSecurityException {
        return verifyAt(leafDer, intermediatesDer, crlDer, new Date());
    }

    static VerifiedReceiver verifyAt(byte[] leafDer, List<byte[]> intermediatesDer, byte[] crlDer, Date now)
            throws GeneralSecurityException {
        CertificateFactory factory = CertificateFactory.getInstance("X.509");
        X509Certificate leaf = parse(factory, leafDer);
        requireRsaKey(leaf);
        boolean[] usage = leaf.getKeyUsage();
        if (leaf.getBasicConstraints() >= 0 || usage == null || usage.length == 0 || !usage[0]) {
            throw new CertificateException("Cast device certificate must permit end-entity signatures");
        }

        List<X509Certificate> candidates = new ArrayList<>(intermediatesDer.size() + 1);
        candidates.add(leaf);
        for (byte[] der : intermediatesDer) {
            candidates.add(parse(factory, der));
        }

        Set<TrustAnchor> roots = Set.of(anchor(factory, CastTrustData.CAST_ROOT),
                anchor(factory, CastTrustData.EUREKA_ROOT));
        List<X509Certificate> path = findDevicePath(leaf, candidates, roots, now);
        boolean audioOnly = false;
        for (X509Certificate certificate : path) {
            List<String> extendedUsage = certificate.getExtendedKeyUsage();
            if (extendedUsage != null && !extendedUsage.contains(CLIENT_AUTH)
                    && !extendedUsage.contains(ANY_EXTENDED_KEY_USAGE)) {
                throw new CertificateException("Cast device certificate path does not permit client authentication");
            }
            audioOnly |= CastCertificateDer.isAudioOnly(certificate);
        }

        CastCertificateRevocation.check(factory, path, crlDer, now);
        return new VerifiedReceiver(leaf, audioOnly);
    }

    private static List<X509Certificate> findDevicePath(X509Certificate leaf, List<X509Certificate> candidates,
                                                        Set<TrustAnchor> roots, Date now)
            throws GeneralSecurityException {
        try {
            return buildPath(leaf, candidates, roots, now);
        } catch (CertPathBuilderException expiredOrInvalid) {
            List<X509Certificate> suppliedPath = new ArrayList<>(candidates);
            suppliedPath.removeIf(certificate -> isAnchor(certificate, roots));
            Date graceDate = longTermGraceDate(suppliedPath, now);
            if (graceDate == null) {
                throw expiredOrInvalid;
            }

            List<X509Certificate> verified = buildPath(leaf, candidates, roots, graceDate);
            // An unrelated certificate supplied by the peer must not change which path qualifies for grace.
            if (!graceDate.equals(longTermGraceDate(verified.subList(0, verified.size() - 1), now))) {
                throw expiredOrInvalid;
            }
            return verified;
        }
    }

    private static Date longTermGraceDate(List<X509Certificate> certificates, Date now) {
        // Open Screen cast_cert_validator.cc: bounded grace for legacy devices with non-rotatable identities.
        long earliestExpiry = Long.MAX_VALUE;
        for (X509Certificate certificate : certificates) {
            long expiry = certificate.getNotAfter().getTime();
            if (expiry - certificate.getNotBefore().getTime() <= TimeUnit.DAYS.toMillis(5 * 365)) {
                return null;
            }
            earliestExpiry = Math.min(earliestExpiry, expiry);
        }
        if (certificates.isEmpty() || now.getTime() < earliestExpiry
                || now.getTime() - certificates.get(0).getNotAfter().getTime() > TimeUnit.DAYS.toMillis(15 * 365)) {
            return null;
        }
        return new Date(earliestExpiry - TimeUnit.DAYS.toMillis(7));
    }

    static List<X509Certificate> buildPath(X509Certificate leaf, List<X509Certificate> candidates,
                                           Set<TrustAnchor> roots, Date date) throws GeneralSecurityException {
        X509CertSelector target = new X509CertSelector();
        target.setCertificate(leaf);
        PKIXBuilderParameters settings = new PKIXBuilderParameters(roots, target);
        settings.setDate(date);
        settings.setMaxPathLength(-1); // CA path constraints, including the pinned anchor limit below, apply.
        settings.setRevocationEnabled(false); // The Cast CRL is distinct from Web PKI revocation.
        settings.addCertStore(CertStore.getInstance("Collection", new CollectionCertStoreParameters(candidates)));
        PKIXCertPathBuilderResult result = (PKIXCertPathBuilderResult) CertPathBuilder.getInstance("PKIX")
                .build(settings);
        List<? extends Certificate> verified = result.getCertPath().getCertificates();
        if (verified.isEmpty()) {
            throw new CertificateException("Cast root cannot authenticate as an end entity");
        }

        List<X509Certificate> path = new ArrayList<>(verified.size() + 1);
        int intermediates = 0;
        for (Certificate entry : verified) {
            X509Certificate certificate = (X509Certificate) entry;
            requireSupportedKey(certificate);
            requireSupportedSignature(certificate);
            if (!certificate.equals(leaf)
                    && !certificate.getIssuerX500Principal().equals(certificate.getSubjectX500Principal())) {
                intermediates++;
            }
            path.add(certificate);
        }

        // The Java PKIX validator does not process extensions of the trust anchor itself.
        // The pinned Google roots have no name constraints, and only the Cast roots have path length limits.
        X509Certificate root = result.getTrustAnchor().getTrustedCert();
        boolean[] usage = root.getKeyUsage();
        if (intermediates > root.getBasicConstraints() || (usage != null && (usage.length <= 5 || !usage[5]))) {
            throw new CertificateException("Cast root CA path constraints were not met");
        }
        requireSupportedKey(root);
        path.add(root);
        return path;
    }

    static TrustAnchor anchor(CertificateFactory factory, String encoded) throws CertificateException {
        return new TrustAnchor(parse(factory, Base64.getDecoder().decode(encoded)), null);
    }

    private static boolean isAnchor(X509Certificate certificate, Set<TrustAnchor> roots) {
        for (TrustAnchor root : roots) {
            if (root.getTrustedCert().equals(certificate)) {
                return true;
            }
        }
        return false;
    }

    static X509Certificate parse(CertificateFactory factory, byte[] der) throws CertificateException {
        ByteArrayInputStream input = new ByteArrayInputStream(der);
        X509Certificate parsed = (X509Certificate) factory.generateCertificate(input);
        if (input.available() != 0 || !Arrays.equals(parsed.getEncoded(), der)) {
            throw new CertificateException("Expected a single DER Cast certificate");
        }
        return parsed;
    }

    static void requireRsaKey(X509Certificate certificate) throws CertificateException {
        if (!(certificate.getPublicKey() instanceof RSAPublicKey key) || key.getModulus().bitLength() < 2048) {
            throw new CertificateException("Cast certificate requires an RSA key of at least 2048 bits");
        }
    }

    private static void requireSupportedSignature(X509Certificate certificate) throws GeneralSecurityException {
        String algorithm = certificate.getSigAlgOID();
        if (!RSA_PSS.equals(algorithm)) {
            if (!CAST_SIGNATURE_ALGORITHMS.contains(algorithm)) {
                throw new CertificateException("Unsupported Cast certificate signature algorithm");
            }
            return;
        }

        byte[] encoded = certificate.getSigAlgParams();
        if (encoded == null) {
            throw new CertificateException("Missing Cast RSA-PSS parameters");
        }
        AlgorithmParameters parameters = AlgorithmParameters.getInstance(RSA_PSS);
        try {
            parameters.init(encoded);
        } catch (IOException malformed) {
            throw new CertificateException("Malformed Cast RSA-PSS parameters", malformed);
        }
        PSSParameterSpec pss = parameters.getParameterSpec(PSSParameterSpec.class);
        String digest = pss.getDigestAlgorithm();
        int saltLength = switch (digest) {
            case "SHA-256" -> 32;
            case "SHA-384" -> 48;
            case "SHA-512" -> 64;
            default -> throw new CertificateException("Unsupported Cast RSA-PSS digest");
        };
        if (!"MGF1".equalsIgnoreCase(pss.getMGFAlgorithm())
                || !(pss.getMGFParameters() instanceof MGF1ParameterSpec mask)
                || !digest.equals(mask.getDigestAlgorithm())
                || pss.getSaltLength() != saltLength || pss.getTrailerField() != PSSParameterSpec.TRAILER_FIELD_BC) {
            throw new CertificateException("Unsupported Cast RSA-PSS parameters");
        }
    }

    private static void requireSupportedKey(X509Certificate certificate) throws GeneralSecurityException {
        PublicKey key = certificate.getPublicKey();
        if (key instanceof ECPublicKey ec) {
            ECParameterSpec actual = ec.getParams();
            String curve = switch (actual.getCurve().getField().getFieldSize()) {
                case 256 -> "secp256r1";
                case 384 -> "secp384r1";
                case 521 -> "secp521r1";
                default -> throw new CertificateException("Unsupported Cast certificate EC curve");
            };
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
            parameters.init(new ECGenParameterSpec(curve));
            ECParameterSpec expected = parameters.getParameterSpec(ECParameterSpec.class);
            if (!expected.getCurve().equals(actual.getCurve()) || !expected.getGenerator().equals(actual.getGenerator())
                    || !expected.getOrder().equals(actual.getOrder())
                    || expected.getCofactor() != actual.getCofactor()) {
                throw new CertificateException("Unsupported Cast certificate EC curve");
            }
        } else {
            requireRsaKey(certificate);
        }
    }
}
