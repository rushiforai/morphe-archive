/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License, version 3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import com.google.protobuf.ByteString;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.cast.CastRevocation.Crl;
import app.morphe.extension.shared.cast.CastRevocation.CrlBundle;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class CastCertificateChainTest {
    private static final Pattern PEM_CERTIFICATE =
            Pattern.compile("-----BEGIN CERTIFICATE-----\\s*([A-Za-z0-9+/=\\r\\n]+)-----END CERTIFICATE-----");
    private static final Date CRL_ISSUANCE_WINDOW = Date.from(Instant.parse("2023-08-06T00:00:00Z"));
    private static final Date OFFLINE_FALLBACK_WINDOW = fallbackDaysAfterSnapshot(1);

    @Test
    public void genuineEurekaDeviceCanUseCurrentSignedCrlOrOfflineFallback() throws Exception {
        List<byte[]> device = readChain("chromecast_gen1.pem");
        byte[] publishedCrl = Base64.getDecoder().decode(CastTrustData.FALLBACK_CRL);
        assertFalse(verify(device, publishedCrl, CRL_ISSUANCE_WINDOW).audioOnly());
        assertFalse(verify(device, null, OFFLINE_FALLBACK_WINDOW).audioOnly());
        assertFalse(verify(device, publishedCrl, OFFLINE_FALLBACK_WINDOW).audioOnly());
    }

    @Test
    public void officialLegacyGraceRetainsUnrestrictedAndAudioOnlyCapabilities() throws Exception {
        assertFalse(verify(readChain("chromecast_gen2.pem"), null, OFFLINE_FALLBACK_WINDOW).audioOnly());
        assertTrue(verify(readChain("chromecast_audio.pem"), null, OFFLINE_FALLBACK_WINDOW).audioOnly());
    }

    @Test
    public void expiredShortLivedDeviceDoesNotQualifyForLegacyGrace() throws Exception {
        List<byte[]> expired = readChain("vizio.pem");
        assertThrows(GeneralSecurityException.class, () -> verify(expired, null, OFFLINE_FALLBACK_WINDOW));
    }

    @Test
    public void rejectsUntrustedIssuerAndSubstitutedIntermediate() throws Exception {
        List<byte[]> untrusted = readChain("unchained.pem");
        assertThrows(GeneralSecurityException.class, () -> verify(untrusted, null, OFFLINE_FALLBACK_WINDOW));

        List<byte[]> genuine = readChain("chromecast_gen1.pem");
        List<byte[]> wrongIssuer = List.of(genuine.get(0), readChain("chromecast_gen2.pem").get(1));
        assertThrows(GeneralSecurityException.class, () -> verify(wrongIssuer, null, OFFLINE_FALLBACK_WINDOW));
    }

    @Test
    public void rejectsDeviceWithTamperedCertificateSignature() throws Exception {
        List<byte[]> certificates = readChain("chromecast_gen1.pem");
        byte[] leaf = certificates.get(0);
        byte[] tamperedLeaf = Arrays.copyOf(leaf, leaf.length);
        tamperedLeaf[tamperedLeaf.length - 1] ^= 1;

        List<byte[]> tampered = List.of(tamperedLeaf, certificates.get(1));
        assertThrows(GeneralSecurityException.class, () -> verify(tampered, null, OFFLINE_FALLBACK_WINDOW));
    }

    @Test
    public void rejectsUnsignedUpdatesToTheRevocationListWithoutAFallback() throws Exception {
        List<byte[]> device = readChain("chromecast_gen1.pem");
        CrlBundle original = CrlBundle.parseFrom(Base64.getDecoder().decode(CastTrustData.FALLBACK_CRL));
        Crl entry = original.getCrls(0);
        byte[] signature = entry.getSignature().toByteArray();
        signature[signature.length - 1] ^= 1;
        Crl tampered = entry.toBuilder().setSignature(ByteString.copyFrom(signature)).build();
        byte[] bundle = original.toBuilder().setCrls(0, tampered).build().toByteArray();

        assertThrows(GeneralSecurityException.class, () -> verify(device, bundle, CRL_ISSUANCE_WINDOW));
    }

    @Test
    public void rejectsMissingOrStaleCrlAfterOfflineFallbackExpires() throws Exception {
        List<byte[]> device = readChain("chromecast_gen1.pem");
        byte[] stale = Base64.getDecoder().decode(CastTrustData.FALLBACK_CRL);
        Date afterExpiry = fallbackDaysAfterSnapshot(20 * 7 + 1);

        assertThrows(GeneralSecurityException.class, () -> verify(device, null, afterExpiry));
        assertThrows(GeneralSecurityException.class, () -> verify(device, stale, afterExpiry));
    }

    private static CastCertificateChain.VerifiedReceiver verify(List<byte[]> chain, byte[] crl, Date date)
            throws GeneralSecurityException {
        return CastCertificateChain.verifyAt(chain.get(0), chain.subList(1, chain.size()), crl, date);
    }

    private static List<byte[]> readChain(String file) throws IOException {
        try (InputStream input = CastCertificateChainTest.class.getResourceAsStream("/cast-certificates/" + file)) {
            if (input == null) {
                throw new IOException("Missing Cast certificate fixture: " + file);
            }

            String pem = new String(input.readAllBytes(), StandardCharsets.US_ASCII);
            Matcher blocks = PEM_CERTIFICATE.matcher(pem);
            List<byte[]> certificates = new ArrayList<>();
            while (blocks.find()) {
                certificates.add(Base64.getMimeDecoder().decode(blocks.group(1)));
            }
            if (certificates.isEmpty()) {
                throw new IOException("No PEM certificates in Cast fixture: " + file);
            }
            return certificates;
        }
    }

    private static Date fallbackDaysAfterSnapshot(int days) {
        long seconds = CastTrustData.FALLBACK_SNAPSHOT_SECONDS + TimeUnit.DAYS.toSeconds(days);
        return new Date(TimeUnit.SECONDS.toMillis(seconds));
    }
}
