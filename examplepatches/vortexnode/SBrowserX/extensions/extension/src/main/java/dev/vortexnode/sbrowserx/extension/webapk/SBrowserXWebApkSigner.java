package dev.vortexnode.sbrowserx.extension.webapk;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.Deflater;

public final class SBrowserXWebApkSigner {
    private static final int APK_SIG_BLOCK_V2_ID = 0x7109871a;
    private static final int SIG_ALG_RSA_PKCS1_V15_SHA256 = 0x0103;
    private static final long CHUNK_SIZE = 1024 * 1024; // 1 MB

    public static final class ZipEntryData {
        public final String name;
        public final byte[] data;
        public final boolean stored;

        public ZipEntryData(String name, byte[] data, boolean stored) {
            this.name = name;
            this.data = data;
            this.stored = stored;
        }
    }

    private SBrowserXWebApkSigner() {}

    public static byte[] buildAndSignApk(List<ZipEntryData> entries) throws Exception {
        // 1. Build ZIP (Section 1: Local File Headers + Data, Section 3: Central Directory, Section 4: EOCD)
        ByteArrayOutputStream sec1 = new ByteArrayOutputStream();
        ByteArrayOutputStream sec3 = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        for (ZipEntryData e : entries) {
            byte[] nameBytes = e.name.getBytes(StandardCharsets.UTF_8);
            CRC32 crc = new CRC32();
            crc.update(e.data);
            int crc32 = (int) crc.getValue();

            byte[] compData;
            int method;
            if (e.stored) {
                compData = e.data;
                method = 0;
            } else {
                compData = deflateRaw(e.data);
                if (compData.length >= e.data.length) {
                    compData = e.data;
                    method = 0;
                } else {
                    method = 8;
                }
            }

            // Align resources.arsc data to 4-byte boundary (required on Android 11+)
            int extraLen = 0;
            if ("resources.arsc".equals(e.name)) {
                int dataStart = sec1.size() + 30 + nameBytes.length;
                int mod = dataStart % 4;
                if (mod != 0) {
                    extraLen = 4 - mod;
                }
            }

            int localOffset = sec1.size();
            offsets.add(localOffset);

            ByteBuffer lfh = ByteBuffer.allocate(30 + nameBytes.length + extraLen).order(ByteOrder.LITTLE_ENDIAN);
            lfh.putInt(0x04034b50); // Local file header signature
            lfh.putShort((short) 20); // version needed
            lfh.putShort((short) 0x0800); // UTF-8 flag
            lfh.putShort((short) method);
            lfh.putShort((short) 0); // mod time
            lfh.putShort((short) 0x5421); // mod date
            lfh.putInt(crc32);
            lfh.putInt(compData.length);
            lfh.putInt(e.data.length);
            lfh.putShort((short) nameBytes.length);
            lfh.putShort((short) extraLen);
            lfh.put(nameBytes);
            for (int i = 0; i < extraLen; i++) {
                lfh.put((byte) 0);
            }
            sec1.write(lfh.array());
            sec1.write(compData);

            ByteBuffer cdh = ByteBuffer.allocate(46 + nameBytes.length).order(ByteOrder.LITTLE_ENDIAN);
            cdh.putInt(0x02014b50); // Central directory header signature
            cdh.putShort((short) 20); // version made by
            cdh.putShort((short) 20); // version needed
            cdh.putShort((short) 0x0800); // UTF-8 flag
            cdh.putShort((short) method);
            cdh.putShort((short) 0);
            cdh.putShort((short) 0x5421);
            cdh.putInt(crc32);
            cdh.putInt(compData.length);
            cdh.putInt(e.data.length);
            cdh.putShort((short) nameBytes.length);
            cdh.putShort((short) 0); // extra len
            cdh.putShort((short) 0); // comment len
            cdh.putShort((short) 0); // disk number
            cdh.putShort((short) 0); // internal attrs
            cdh.putInt(0); // external attrs
            cdh.putInt(localOffset);
            cdh.put(nameBytes);
            sec3.write(cdh.array());
        }

        byte[] s1Bytes = sec1.toByteArray();
        byte[] s3Bytes = sec3.toByteArray();

        // 2. Build APK Signing Block (v2)
        // First compute EOCD with placeholder cdOffset (we know sigBlock size after building it,
        // or we note that v2 digest uses EOCD with updated cdOffset! So we compute sigBlock size first
        // or compute EOCD after? Wait: the signature inside sigBlock covers the digest of EOCD, which
        // contains cdOffset = s1Bytes.length + sigBlock.length!
        // Since RSA-2048 signature size is fixed (256 bytes), sigBlock.length is deterministic!)
        byte[] certDer = SBrowserXWebApkTemplate.getCertDer();
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey privKey = kf.generatePrivate(new PKCS8EncodedKeySpec(SBrowserXWebApkTemplate.getPrivateKeyPkcs8()));
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate cert = (X509Certificate) cf.generateCertificate(new java.io.ByteArrayInputStream(certDer));
        byte[] pubKeyBytes = cert.getPublicKey().getEncoded();

        // Compute exact sigBlock size first with dummy 256-byte signature, or build SignedData first:
        // Wait: SignedData does NOT depend on EOCD? YES IT DOES (digest of EOCD is inside SignedData!).
        // And SignedData length is fixed because SHA-256 digest is 32 bytes!
        // Let's compute exact sigBlock length using a dummy 32-byte digest and 256-byte sig,
        // then we know exact cdOffset = s1Bytes.length + sigBlockLen!
        byte[] dummyDigest = new byte[32];
        byte[] dummySignedData = buildSignedData(dummyDigest, certDer);
        byte[] dummySig = new byte[256];
        byte[] dummySigner = buildSigner(dummySignedData, dummySig, pubKeyBytes);
        byte[] dummySigBlock = buildApkSigningBlock(dummySigner);
        int sigBlockLen = dummySigBlock.length;

        // Now build real EOCD with cdOffset = s1Bytes.length + sigBlockLen
        int cdOffset = s1Bytes.length + sigBlockLen;
        byte[] eocdBytes = buildEocd(entries.size(), s3Bytes.length, cdOffset);

        // Compute v2 SHA-256 digest over s1Bytes, s3Bytes, and EOCD with cdOffset set to s1Bytes.length
        byte[] eocdForDigest = buildEocd(entries.size(), s3Bytes.length, s1Bytes.length);
        byte[] contentDigest = computeApkV2Sha256(s1Bytes, s3Bytes, eocdForDigest);
        byte[] signedData = buildSignedData(contentDigest, certDer);

        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(privKey);
        signer.update(signedData);
        byte[] sigBytes = signer.sign();

        byte[] realSigner = buildSigner(signedData, sigBytes, pubKeyBytes);
        byte[] realSigBlock = buildApkSigningBlock(realSigner);
        if (realSigBlock.length != sigBlockLen) {
            throw new IllegalStateException("APK Signing Block length mismatch");
        }

        ByteArrayOutputStream finalApk = new ByteArrayOutputStream(
                s1Bytes.length + realSigBlock.length + s3Bytes.length + eocdBytes.length);
        finalApk.write(s1Bytes);
        finalApk.write(realSigBlock);
        finalApk.write(s3Bytes);
        finalApk.write(eocdBytes);
        return finalApk.toByteArray();
    }

    private static byte[] deflateRaw(byte[] input) throws IOException {
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(input);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream(input.length);
        byte[] buf = new byte[8192];
        while (!deflater.finished()) {
            int n = deflater.deflate(buf);
            if (n > 0) out.write(buf, 0, n);
        }
        deflater.end();
        return out.toByteArray();
    }

    private static byte[] buildEocd(int entryCount, int cdSize, int cdOffset) {
        ByteBuffer b = ByteBuffer.allocate(22).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(0x06054b50); // EOCD signature
        b.putShort((short) 0); // disk
        b.putShort((short) 0); // cd disk
        b.putShort((short) entryCount);
        b.putShort((short) entryCount);
        b.putInt(cdSize);
        b.putInt(cdOffset);
        b.putShort((short) 0); // comment length
        return b.array();
    }

    private static byte[] computeApkV2Sha256(byte[] s1, byte[] s3, byte[] s4) throws Exception {
        long c1 = ((long) s1.length + CHUNK_SIZE - 1) / CHUNK_SIZE;
        long c3 = ((long) s3.length + CHUNK_SIZE - 1) / CHUNK_SIZE;
        long c4 = ((long) s4.length + CHUNK_SIZE - 1) / CHUNK_SIZE;
        int totalChunks = (int) (c1 + c3 + c4);

        MessageDigest topMd = MessageDigest.getInstance("SHA-256");
        ByteBuffer topHeader = ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN);
        topHeader.put((byte) 0x5a);
        topHeader.putInt(totalChunks);
        topMd.update(topHeader.array());

        MessageDigest chunkMd = MessageDigest.getInstance("SHA-256");
        hashSectionChunks(s1, chunkMd, topMd);
        hashSectionChunks(s3, chunkMd, topMd);
        hashSectionChunks(s4, chunkMd, topMd);

        return topMd.digest();
    }

    private static void hashSectionChunks(byte[] data, MessageDigest chunkMd, MessageDigest topMd) {
        int offset = 0;
        while (offset < data.length) {
            int len = (int) Math.min(CHUNK_SIZE, data.length - offset);
            chunkMd.reset();
            ByteBuffer hdr = ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN);
            hdr.put((byte) 0xa5);
            hdr.putInt(len);
            chunkMd.update(hdr.array());
            chunkMd.update(data, offset, len);
            topMd.update(chunkMd.digest());
            offset += len;
        }
    }

    private static byte[] buildSignedData(byte[] digest, byte[] certDer) {
        // digests: len-prefixed sequence of (len-prefixed (uint32 sigAlgId, len-prefixed digest))
        int digestItemLen = 4 + 4 + digest.length;
        int digestsSeqLen = 4 + digestItemLen;

        // certificates: len-prefixed sequence of (len-prefixed certDer)
        int certsSeqLen = 4 + certDer.length;

        // additional attributes: empty (0 bytes)
        int totalLen = 4 + digestsSeqLen + 4 + certsSeqLen + 4;
        ByteBuffer b = ByteBuffer.allocate(totalLen).order(ByteOrder.LITTLE_ENDIAN);
        // digests
        b.putInt(digestsSeqLen);
        b.putInt(digestItemLen);
        b.putInt(SIG_ALG_RSA_PKCS1_V15_SHA256);
        b.putInt(digest.length);
        b.put(digest);
        // certificates
        b.putInt(certsSeqLen);
        b.putInt(certDer.length);
        b.put(certDer);
        // additional attributes
        b.putInt(0);
        return b.array();
    }

    private static byte[] buildSigner(byte[] signedData, byte[] sigBytes, byte[] pubKeyBytes) {
        int sigItemLen = 4 + 4 + sigBytes.length;
        int sigsSeqLen = 4 + sigItemLen;

        int signerLen = 4 + signedData.length + 4 + sigsSeqLen + 4 + pubKeyBytes.length;
        int signersSeqLen = 4 + signerLen;

        ByteBuffer b = ByteBuffer.allocate(4 + signersSeqLen).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(signersSeqLen);
        b.putInt(signerLen);
        // signedData
        b.putInt(signedData.length);
        b.put(signedData);
        // signatures
        b.putInt(sigsSeqLen);
        b.putInt(sigItemLen);
        b.putInt(SIG_ALG_RSA_PKCS1_V15_SHA256);
        b.putInt(sigBytes.length);
        b.put(sigBytes);
        // publicKey
        b.putInt(pubKeyBytes.length);
        b.put(pubKeyBytes);
        return b.array();
    }

    private static byte[] buildApkSigningBlock(byte[] v2Value) {
        // Pair: uint64 len (4 + v2Value.length), uint32 id, bytes v2Value
        long pairContentLen = 4L + v2Value.length;
        int pairTotalLen = 8 + 4 + v2Value.length;
        // Total block size after first uint64: pairTotalLen + 8 (second uint64) + 16 (magic)
        // Wait: APK Signing Block format:
        // uint64 size_of_block (excluding this 8-byte field)
        // pairs...
        // uint64 size_of_block (same value)
        // 16-byte magic: "APK Sig Block 42"
        long blockSize = pairTotalLen + 8L + 16L;
        // Must be padded to 4096-byte boundary? No, not strictly required, optional in spec.
        ByteBuffer b = ByteBuffer.allocate(8 + (int) blockSize).order(ByteOrder.LITTLE_ENDIAN);
        b.putLong(blockSize);
        b.putLong(pairContentLen);
        b.putInt(APK_SIG_BLOCK_V2_ID);
        b.put(v2Value);
        b.putLong(blockSize);
        b.put("APK Sig Block 42".getBytes(StandardCharsets.US_ASCII));
        return b.array();
    }
}
