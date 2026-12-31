package app.template.extension.zalo.backup;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.junit.Test;

public class DriveTokenRecoveryTest {
    @Test
    public void onlyARefusedBindGoesToAccountManager() {
        assertTrue(DriveTokenRecovery.isBindRefused(new IOException("Could not bind to service.")));
        assertFalse(DriveTokenRecovery.isBindRefused(new IOException("NetworkError")));
        assertFalse(DriveTokenRecovery.isBindRefused(new IOException()));
        assertFalse(DriveTokenRecovery.isBindRefused(new SecurityException("Could not bind to service.")));
    }
}
