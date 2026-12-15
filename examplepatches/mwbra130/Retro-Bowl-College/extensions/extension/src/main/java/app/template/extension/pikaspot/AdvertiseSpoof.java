package app.template.extension.pikaspot;

import android.content.Context;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AdvertiseSpoof {
    private static final String OFFICIAL_CERT_SHA1 =
        "28:4E:FD:AD:F1:11:56:56:81:7A:5B:2C:FD:AD:DF:69:6F:20:30:88";
    private static final byte[] AES_IV =
        "A-16-Byte-String".getBytes(StandardCharsets.UTF_8);

    private AdvertiseSpoof() {
    }

    public static String getSignature(Context context, String androidId) {
        try {
            long ts = System.currentTimeMillis();
            int rand = new Random().nextInt(1001);
            String part1 = androidId + ":" + ts + ":" + rand;
            byte[] keyRaw = (ts + androidId).getBytes(StandardCharsets.UTF_8);
            byte[] key = new byte[16];
            System.arraycopy(keyRaw, 0, key, 0, Math.min(16, keyRaw.length));
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(
                Cipher.ENCRYPT_MODE,
                new SecretKeySpec(key, "AES"),
                new IvParameterSpec(AES_IV)
            );
            String enc = Base64.encodeToString(
                cipher.doFinal(part1.getBytes(StandardCharsets.UTF_8)),
                Base64.NO_WRAP
            );
            return ts + "#" + enc + "#" + OFFICIAL_CERT_SHA1;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
