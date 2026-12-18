package me.toidicakhia.extension.shared;

/**
 * Supplies an app's original signing-certificate SHA-1 digest (as raw bytes)
 * after Morphe re-signs the APK, used by Spoof Firebase signing certificate patches.
 */
@SuppressWarnings("unused")
public final class CertSpoof {

    private CertSpoof() {
    }

    /**
     * Decodes a 40-character hex SHA-1 string into its 20 digest bytes.
     */
    public static byte[] sha1FromHex(String hex) {
        if (hex == null || hex.length() != 40) {
            throw new IllegalArgumentException("Expected 40-character hex SHA-1 string");
        }
        byte[] digest = new byte[20];
        for (int i = 0; i < digest.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hex character in SHA-1 string");
            }
            digest[i] = (byte) ((high << 4) | low);
        }
        return digest;
    }
}
