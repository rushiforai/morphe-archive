// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketPerformanceBoostTest.java
// Java / JUnit 4 / Unit tests for iOS-smooth History OkHttp & Glide cache resolvers

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LocketPerformanceBoostTest {

    @Test
    public void boostedValuesExpandConcurrencyAndDiskCacheCleanly() {
        assertEquals(128, LocketPerformanceBoost.resolveOkHttpMaxRequests(true));
        assertEquals(24, LocketPerformanceBoost.resolveOkHttpMaxRequestsPerHost(true));
        assertEquals(768L * 1024L * 1024L, LocketPerformanceBoost.resolveGlideDiskCacheBytes(true));
        assertTrue(LocketPerformanceBoost.resolveOkHttpMaxRequestsPerHost(true)
                >= LocketPerformanceBoost.resolveOkHttpMaxRequestsPerHost(false) * 4);
    }

    @Test
    public void disabledOrPausedModeRestoresExactStockDefaults() {
        assertEquals(64, LocketPerformanceBoost.resolveOkHttpMaxRequests(false));
        assertEquals(5, LocketPerformanceBoost.resolveOkHttpMaxRequestsPerHost(false));
        assertEquals(250L * 1024L * 1024L, LocketPerformanceBoost.resolveGlideDiskCacheBytes(false));
    }
}
