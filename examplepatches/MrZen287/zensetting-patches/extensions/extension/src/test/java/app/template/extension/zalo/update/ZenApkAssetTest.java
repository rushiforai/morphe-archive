package app.template.extension.zalo.update;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class ZenApkAssetTest {
    @Test public void selectsMatchingPackageAndSigner() {
        assertEquals(2, ZenApkAsset.select(List.of("zen:other:abc", "zen:com.zing.zalo:def",
            "zen:com.zing.zalo:abc"), "com.zing.zalo", "abc"));
    }

    @Test public void rejectsAmbiguousOrIncompatibleAssets() {
        assertEquals(-1, ZenApkAsset.select(List.of("", ""), "com.zing.zalo", "abc"));
        assertEquals(-1, ZenApkAsset.select(List.of("zen:com.zing.zalo:def"), "com.zing.zalo", "abc"));
        assertEquals(-1, ZenApkAsset.select(List.of("zen:com.zing.zalo:abc", "zen:com.zing.zalo:abc"),
            "com.zing.zalo", "abc"));
    }

    @Test public void acceptsOneLegacyAsset() {
        assertEquals(0, ZenApkAsset.select(List.of(""), "com.zing.zalo", "abc"));
    }
}
