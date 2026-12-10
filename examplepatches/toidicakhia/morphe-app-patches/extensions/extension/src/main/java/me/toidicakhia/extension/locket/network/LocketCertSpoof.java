package me.toidicakhia.extension.locket.network;

/**
 * Supplies the original Locket signing-certificate SHA-1 digest (as raw bytes)
 * after Morphe re-signs the APK. The Spoof Firebase signing certificate patch
 * installs this at the single digest producer every Firebase SDK reads.
 */
@SuppressWarnings("unused")
public final class LocketCertSpoof {

    private LocketCertSpoof() {
    }

    /** Decodes a 40-character hex SHA-1 string into its 20 digest bytes. */
    public static byte[] sha1FromHex(String hex) {
        byte[] digest = new byte[20];
        for (int i = 0; i < digest.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            digest[i] = (byte) ((high << 4) | low);
        }
        return digest;
    }
}
