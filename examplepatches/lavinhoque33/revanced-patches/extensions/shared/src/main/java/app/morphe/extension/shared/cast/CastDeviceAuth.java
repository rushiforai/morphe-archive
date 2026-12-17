/*
 * Copyright 2026 lavin33.
 * Licensed under GPLv3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import com.google.protobuf.ByteString;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.cast.CastChannel.AuthChallenge;
import app.morphe.extension.shared.cast.CastChannel.AuthResponse;
import app.morphe.extension.shared.cast.CastChannel.CastMessage;
import app.morphe.extension.shared.cast.CastChannel.DeviceAuthMessage;

/** Cast device credentials authenticate the TLS leaf, not the discovery address or device name. */
final class CastDeviceAuth {
    // Wire values: https://chromium.googlesource.com/openscreen/+/HEAD/cast/common/channel/proto/cast_channel.proto
    static final String NAMESPACE = "urn:x-cast:com.google.cast.tp.deviceauth";
    private static final int PROTOCOL_VERSION = 0;
    private static final int BINARY = 1;
    private static final int RSA_PKCS1_V15 = 1;
    private static final int SHA1 = 0;
    private static final int SHA256 = 1;
    private static final int NONCE_BYTES = 16;
    private static final long MAX_TLS_REMAINING_MILLIS = TimeUnit.DAYS.toMillis(4);
    private static final SecureRandom RANDOM = new SecureRandom();

    private CastDeviceAuth() {
    }

    static ByteString newNonce() {
        byte[] nonce = new byte[NONCE_BYTES];
        RANDOM.nextBytes(nonce);
        return ByteString.copyFrom(nonce);
    }

    static CastMessage challenge(ByteString nonce, String senderId, String receiverId) {
        DeviceAuthMessage auth = DeviceAuthMessage.newBuilder()
                .setChallenge(AuthChallenge.newBuilder().setSenderNonce(nonce).setHashAlgorithm(SHA256))
                .build();

        return CastMessage.newBuilder()
                .setProtocolVersion(PROTOCOL_VERSION)
                .setSourceId(senderId)
                .setDestinationId(receiverId)
                .setNamespace(NAMESPACE)
                .setPayloadType(BINARY)
                .setPayloadBinary(auth.toByteString())
                .build();
    }

    static void verifyTlsValidity(X509Certificate certificate, Date now) throws CertificateException {
        certificate.checkValidity(now);
        if (certificate.getNotAfter().getTime() - now.getTime() > MAX_TLS_REMAINING_MILLIS) {
            throw new CertificateException("Cast TLS certificate remaining lifetime exceeds four days");
        }
    }

    static boolean verifyReply(CastMessage message, ByteString nonce, byte[] tlsCertificate,
                               String senderId, String receiverId) throws IOException, GeneralSecurityException {
        AuthResponse response = parseReply(message, nonce, senderId, receiverId);
        List<byte[]> intermediates = new ArrayList<>(response.getIntermediateCertificateCount());
        for (ByteString der : response.getIntermediateCertificateList()) {
            intermediates.add(der.toByteArray());
        }

        CastCertificateChain.VerifiedReceiver receiver = CastCertificateChain.verify(
                response.getClientAuthCertificate().toByteArray(), intermediates,
                response.hasCrl() ? response.getCrl().toByteArray() : null);
        verifySignature(response, nonce, tlsCertificate, receiver.certificate().getPublicKey());
        return receiver.audioOnly();
    }

    static AuthResponse parseReply(CastMessage message, ByteString nonce, String senderId, String receiverId)
            throws IOException {
        if (!message.hasProtocolVersion() || message.getProtocolVersion() != PROTOCOL_VERSION
                || !NAMESPACE.equals(message.getNamespace()) || !receiverId.equals(message.getSourceId())
                || !senderId.equals(message.getDestinationId()) || message.getPayloadType() != BINARY
                || !message.hasPayloadBinary() || message.hasPayloadUtf8()) {
            throw new IOException("Unexpected Cast device authentication envelope");
        }

        DeviceAuthMessage auth = DeviceAuthMessage.parseFrom(message.getPayloadBinary());
        if (auth.hasError() || auth.hasChallenge() || !auth.hasResponse()) {
            throw new IOException("Cast receiver did not provide an authentication response");
        }

        AuthResponse response = auth.getResponse();
        if (response.getSignature().isEmpty() || response.getClientAuthCertificate().isEmpty()) {
            throw new IOException("Cast authentication response is missing credentials");
        }
        if (!nonce.equals(response.getSenderNonce())) {
            throw new IOException("Cast authentication response nonce mismatch");
        }
        return response;
    }

    static void verifySignature(AuthResponse response, ByteString nonce, byte[] tlsCertificate, PublicKey deviceKey)
            throws GeneralSecurityException {
        if (response.hasSignatureAlgorithm() && response.getSignatureAlgorithm() != RSA_PKCS1_V15) {
            throw new SignatureException("Unsupported Cast signature algorithm");
        }

        // Some receivers use the legacy protocol default (SHA-1), even when SHA-256 was requested.
        // Verify exactly the advertised hash; never retry with another algorithm or omit the nonce.
        String algorithm = switch (response.getHashAlgorithm()) {
            case SHA1 -> "SHA1withRSA";
            case SHA256 -> "SHA256withRSA";
            default -> throw new SignatureException("Unsupported Cast signature hash");
        };

        Signature verifier = Signature.getInstance(algorithm);
        verifier.initVerify(deviceKey);
        verifier.update(nonce.asReadOnlyByteBuffer());
        verifier.update(tlsCertificate);
        if (!verifier.verify(response.getSignature().toByteArray())) {
            throw new SignatureException("Cast receiver signature does not authenticate the TLS connection");
        }
    }
}
