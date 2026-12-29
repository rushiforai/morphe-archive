package app.template.extension.shared.updates;

import static org.junit.Assert.assertEquals;

import android.content.pm.PackageInfo;
import org.junit.Test;

public class PlayStoreUpdatesPatchTest {

    @Test
    public void intVersionCodeReturnsOriginalOnlyWhenManifestIsMax() {
        assertEquals(1234, PlayStoreUpdatesPatch.resolveVersionCode(1234, 77));
        assertEquals(77, PlayStoreUpdatesPatch.resolveVersionCode(Integer.MAX_VALUE, 77));
        assertEquals(0, PlayStoreUpdatesPatch.resolveVersionCode(0, 77));
    }

    @Test
    public void longVersionCodeReplacesOnlyLowerMaxAndPreservesMajorBits() {
        long max = Integer.MAX_VALUE;

        assertEquals(77L, PlayStoreUpdatesPatch.resolveVersionCodeLong(max, 77));
        assertEquals((3L << 32) | 77L,
                PlayStoreUpdatesPatch.resolveVersionCodeLong((3L << 32) | max, 77));

        long original = 0x80000002_12345678L;
        assertEquals(original, PlayStoreUpdatesPatch.resolveVersionCodeLong(original, 77));

        long maxWithHighBitMajor = 0x80000002_7FFFFFFFL;
        assertEquals(0x80000002_0000004DL,
                PlayStoreUpdatesPatch.resolveVersionCodeLong(maxWithHighBitMajor, 77));
    }

    @Test
    public void packageInfoEntryPointsReadVersionCode() {
        PackageInfo info = new PackageInfo();
        info.versionCode = 4321;
        assertEquals(4321, PlayStoreUpdatesPatch.getVersionCode(info));
        assertEquals(4321L, PlayStoreUpdatesPatch.getVersionCodeLong(info));

        // In unpatched unit-test bytecode the placeholder returns 0; the bytecode patch
        // replaces it with the original manifest version code at patch time.
        info.versionCode = Integer.MAX_VALUE;
        assertEquals(0, PlayStoreUpdatesPatch.getVersionCode(info));
        assertEquals(0L, PlayStoreUpdatesPatch.getVersionCodeLong(info));
    }
}
