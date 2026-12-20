package dev.jason.gboardpatches.extension.lanftp.android;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpLocalNetworkPermissionTest {
    @Test public void runtimePermissionStartsAtAndroid17ForTarget37() {
        assertFalse(LanFtpLocalNetworkPermission.isRuntimePermissionRequired(36, 37));
        assertFalse(LanFtpLocalNetworkPermission.isRuntimePermissionRequired(37, 36));
        assertTrue(LanFtpLocalNetworkPermission.isRuntimePermissionRequired(37, 37));
        assertTrue(LanFtpLocalNetworkPermission.isRuntimePermissionRequired(38, 37));
    }
}
