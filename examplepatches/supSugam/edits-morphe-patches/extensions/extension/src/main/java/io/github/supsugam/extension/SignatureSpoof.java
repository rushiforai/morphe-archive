package io.github.supsugam.extension;

import android.content.pm.Signature;
import android.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Restores Meta's original Edits signing certificate identity for re-signed builds.
 */
@SuppressWarnings("unused")
public final class SignatureSpoof {
    private static final String BASEL_PACKAGE_NAME = "com.instagram.basel";

    private static final String META_BASEL_CERT_BASE64 =
        "MIIFnTCCA4UCFDFg4fUMGFm6i3t6zwZ/B4y/z5WcMA0GCSqGSIb3DQEBCwUAMIGJMRwwGgYDVQQDDBNNZXRhIFBs"
            + "YXRmb3JtcyBJbmMuMRQwEgYDVQQLDAtNZXRhIE1vYmlsZTEcMBoGA1UECgwTTWV0YSBQbGF0Zm9ybXMgSW5j"
            + "LjETMBEGA1UEBwwKTWVubG8gUGFyazETMBEGA1UECAwKQ2FsaWZvcm5pYTELMAkGA1UEBhMCVVMwIBcNMjMw"
            + "MTI2MTA1NzM2WhgPMjA1MzAxMjUxMDU3MzZaMIGJMRwwGgYDVQQDDBNNZXRhIFBsYXRmb3JtcyBJbmMuMRQw"
            + "EgYDVQQLDAtNZXRhIE1vYmlsZTEcMBoGA1UECgwTTWV0YSBQbGF0Zm9ybXMgSW5jLjETMBEGA1UEBwwKTWVu"
            + "bG8gUGFyazETMBEGA1UECAwKQ2FsaWZvcm5pYTELMAkGA1UEBhMCVVMwggIiMA0GCSqGSIb3DQEBAQUAA4IC"
            + "DwAwggIKAoICAQCsoLaDgbhdqVNCjsfpVafcT/rEigcJiNPBcPEqJ+vbPgmSMJCTk2v3GH/fPgmncPmPGEY+"
            + "DVSmv/O/MR0h0Ss1VlugaUnYoLbiAUx+ySPD/SbSyJm6vuynrP1a+2a7PgWHYFEoZFYS7rRYjfGX2Un08wX"
            + "9e4nv3xRu3xsrzmDsBp8To9AcpKMJqzUNeg/PlDEJ3yLb3mCKVbHcu3p8XP0tOI3ean/b46KS2/yt1Fg9jJ"
            + "dO0/KDPjqf6m6sKZ0Tl341tIowZhezd77smiHagpAdX2eKjkvg1WNscc0ndd0jNpAkE3laQe398dC1cdzl"
            + "+EHuKc9WoyWrMzQ+mpIi27GO1MWky042Dkx4GqcssgJ5+vLqXGGnYuy28Sfdf61tM7SfwjhHVtvPVdHAWa"
            + "qu9HzOczepLZ/7AI1zR03HwITfrTN4zwDAn1gf2L/f1l/hKsjiFBK6o+R6Bh421FhkSbThP/DDr8cAYCDGY"
            + "eEKPEuc/Qv+3xHVkPqt2txm/QxNhTNjFID5rIoy48R0foPn/pqztN/vuXSV4Ylofs4m/ehGoUGSrIO0X4Nw"
            + "8/YqDQWiIw33MGYQYoPvgGT9hLApMqbWsDzhXuVtNyl9m+03B/17/t4Fi9W1Nd4aKwL3xiEXU746AOwkF3Z"
            + "GQt61Kq3UwfM8CFBV+0TRA5eozStwYUmeNQIDAQABMA0GCSqGSIb3DQEBCwUAA4ICAQBL8A9YqfUoYASGER"
            + "vK9BSpLpa1/Cu0rwWaxxUUHVZQsuSKcTbpfMcfmebfKi6bz+pNL8L8THMCYocIT6yT2wpcba4LOybGmZ0mt"
            + "4f6reA0paQg/REUy7qR7tNZnHgqAliSRY7CjvVejthrIh98v0maYAY70ypr0nHJdBLb3B1ILGLl9tewQJjU"
            + "o8QGpp9bkWcTTVsEEC93ynk30mC2HX9vno/dRief2JYrVfAnkBexNVgYWr92860HFp5P2mo36S9cGflgfJk"
            + "mDHmKknH3mY/9ppIiIzApCxBHPO5r1R/89y+TxaASSr1/s5RCOBtif0eG6GGRYcSQWPinCMjh8tORlhznda"
            + "uxrI3Dm931rKqSfg8vtgcCH/TpUPYe0oX1p4ZcxIn6EsbjaQNzfpq4/OgOFpZLid6EaUBxd1/NyPnYNWEKg"
            + "k7MpEkBgDRQWCIOKJgoGG2GwlIX8S84uR0gNUILBe/M+bQjtzm6sHREl/X5JIHid6XPVNBi5zvnqa7286Iy"
            + "EoBjGVFFVVC2pGA+4Z8PN+RNBqCM9oJmZIkXCdK4pw7nxxTgx/pty1KPCPVAbNCFMn/NiLOHWdIKBTRX4br"
            + "0nfjsttWWtGxQji7UP0D0TfXqlh48Y3K+Ej28GvV6h5zsMFJMgkCWG/ZuDafwHigzu+1fnQbMCcecA1WEtI"
            + "7eKw==";

    private static volatile List<Signature> cachedSignatures;

    private SignatureSpoof() {
    }

    public static boolean isBaselPackage(String packageName) {
        return BASEL_PACKAGE_NAME.equals(packageName);
    }

    public static List<Signature> getMetaSignatures() {
        List<Signature> existing = cachedSignatures;
        if (existing != null) {
            return existing;
        }
        byte[] decodedCertificate = Base64.decode(META_BASEL_CERT_BASE64, Base64.DEFAULT);
        List<Signature> created = Collections.singletonList(new Signature(decodedCertificate));
        cachedSignatures = created;
        return created;
    }
}
