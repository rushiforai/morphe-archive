/*
 * Copyright 2026 lavin33.
 * Licensed under GPLv3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.ByteString;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.SignatureException;
import java.util.HexFormat;

import org.junit.BeforeClass;
import org.junit.Test;

import app.morphe.extension.shared.cast.CastChannel.AuthError;
import app.morphe.extension.shared.cast.CastChannel.AuthResponse;
import app.morphe.extension.shared.cast.CastChannel.CastMessage;
import app.morphe.extension.shared.cast.CastChannel.DeviceAuthMessage;

public class CastDeviceAuthTest {
    private static final String SENDER = "sender-0";
    private static final String RECEIVER = "receiver-0";
    private static final ByteString NONCE = ByteString.copyFromUtf8("0000000000000001");
    private static final ByteString OTHER_NONCE = ByteString.copyFromUtf8("0000000000000002");
    private static final byte[] TLS_LEAF = {0x30, 0x03, 0x02, 0x01, 0x11};
    private static final byte[] OTHER_TLS_LEAF = {0x30, 0x03, 0x02, 0x01, 0x12};
    private static KeyPair deviceKey;

    @BeforeClass
    public static void generateDeviceKey() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        deviceKey = generator.generateKeyPair();
    }

    @Test
    public void challengeUsesPublishedBinaryWireFields() {
        CastMessage challenge = CastDeviceAuth.challenge(NONCE, SENDER, RECEIVER);
        // DeviceAuthMessage.challenge, AuthChallenge.sender_nonce (16 bytes), AuthChallenge.hash_algorithm (SHA256).
        byte[] payload = HexFormat.of().parseHex("0a141210303030303030303030303030303030311801");
        assertEquals(ByteString.copyFrom(payload), challenge.getPayloadBinary());
        assertEquals(1, challenge.getPayloadType());
        assertEquals("urn:x-cast:com.google.cast.tp.deviceauth", challenge.getNamespace());
    }

    @Test
    public void rejectsUnrelatedAndMalformedEnvelopes() {
        CastMessage reply = envelope(auth(response().build()));
        assertRejected(reply.toBuilder().setNamespace("urn:x-cast:not-deviceauth").build());
        assertRejected(reply.toBuilder().setSourceId(SENDER).build());
        assertRejected(reply.toBuilder().setDestinationId(RECEIVER).build());
        assertRejected(reply.toBuilder().setPayloadType(0).build());
        assertRejected(reply.toBuilder().setPayloadUtf8("{}\n").build());
        assertRejected(reply.toBuilder().clearPayloadBinary().build());
        assertRejected(reply.toBuilder().setPayloadBinary(ByteString.copyFrom(new byte[]{0x12, 0x02})).build());
    }

    @Test
    public void rejectsErrorsEvenWhenResponseIsPresent() {
        DeviceAuthMessage reply = auth(response().build()).toBuilder()
                .setError(AuthError.newBuilder().setErrorType(2))
                .build();
        assertRejected(envelope(reply));
    }

    @Test
    public void rejectsMissingCredentialsAndAbsentOrReplayedNonce() {
        assertRejected(envelope(auth(response().clearSignature().build())));
        assertRejected(envelope(auth(response().clearClientAuthCertificate().build())));
        assertRejected(envelope(auth(response().clearSenderNonce().build())));
        assertRejected(envelope(auth(response().setSenderNonce(OTHER_NONCE).build())));
    }

    @Test
    public void signatureMustBindBothNonceAndTlsLeaf() throws GeneralSecurityException {
        AuthResponse signed = response().setSignatureAlgorithm(1).setHashAlgorithm(1)
                .setSignature(sign("SHA256withRSA", NONCE)).build();
        verify(signed, NONCE, TLS_LEAF);

        assertThrows(SignatureException.class, () -> verify(signed, OTHER_NONCE, TLS_LEAF));
        assertThrows(SignatureException.class, () -> verify(signed, NONCE, OTHER_TLS_LEAF));
        AuthResponse certOnly = signed.toBuilder().setSignature(sign("SHA256withRSA", ByteString.EMPTY)).build();
        assertThrows(SignatureException.class, () -> verify(certOnly, NONCE, TLS_LEAF));
    }

    @Test
    public void legacyDefaultIsSupportedButAlgorithmMismatchIsNotRetried() throws GeneralSecurityException {
        AuthResponse legacy = response().setSignature(sign("SHA1withRSA", NONCE)).build();
        verify(legacy, NONCE, TLS_LEAF);
        verify(legacy.toBuilder().setHashAlgorithm(0).build(), NONCE, TLS_LEAF);

        assertThrows(SignatureException.class,
                () -> verify(legacy.toBuilder().setHashAlgorithm(1).build(), NONCE, TLS_LEAF));
        assertThrows(SignatureException.class,
                () -> verify(legacy.toBuilder().setHashAlgorithm(9).build(), NONCE, TLS_LEAF));
        assertThrows(SignatureException.class,
                () -> verify(legacy.toBuilder().setSignatureAlgorithm(2).build(), NONCE, TLS_LEAF));
    }

    private static AuthResponse.Builder response() {
        return AuthResponse.newBuilder()
                .setSenderNonce(NONCE)
                .setSignature(ByteString.copyFromUtf8("signature"))
                .setClientAuthCertificate(ByteString.copyFromUtf8("device certificate"));
    }

    private static DeviceAuthMessage auth(AuthResponse response) {
        return DeviceAuthMessage.newBuilder().setResponse(response).build();
    }

    private static CastMessage envelope(DeviceAuthMessage auth) {
        return CastMessage.newBuilder()
                .setNamespace("urn:x-cast:com.google.cast.tp.deviceauth")
                .setProtocolVersion(0)
                .setSourceId(RECEIVER)
                .setDestinationId(SENDER)
                .setPayloadType(1)
                .setPayloadBinary(auth.toByteString())
                .build();
    }

    private static void assertRejected(CastMessage message) {
        assertThrows(IOException.class, () -> CastDeviceAuth.parseReply(message, NONCE, SENDER, RECEIVER));
    }

    private static ByteString sign(String algorithm, ByteString nonce) throws GeneralSecurityException {
        Signature signer = Signature.getInstance(algorithm);
        signer.initSign(deviceKey.getPrivate());
        signer.update(nonce.toByteArray());
        signer.update(TLS_LEAF);
        return ByteString.copyFrom(signer.sign());
    }

    private static void verify(AuthResponse response, ByteString nonce, byte[] tlsLeaf)
            throws GeneralSecurityException {
        CastDeviceAuth.verifySignature(response, nonce, tlsLeaf, deviceKey.getPublic());
    }
}
