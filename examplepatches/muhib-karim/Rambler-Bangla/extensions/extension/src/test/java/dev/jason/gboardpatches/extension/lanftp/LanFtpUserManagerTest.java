package dev.jason.gboardpatches.extension.lanftp;

import org.junit.Assert;
import org.junit.Test;

import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpUserManager;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpUserManager.AuthenticationFailedException;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpUser;

public final class LanFtpUserManagerTest {
    private static final String PASSWORD = "abcdef";

    @Test
    public void authenticatesOnlyTheConfiguredUserAndPassword() throws Exception {
        LanFtpUserManager manager = new LanFtpUserManager(
                "ftpuser", PASSWORD, false, true, 900, 4);

        FtpUser user = manager.authenticate("ftpuser", PASSWORD);

        Assert.assertEquals("ftpuser", user.getName());
        Assert.assertTrue(user.isEnabled());
        Assert.assertEquals(900, user.getMaxIdleTime());
        assertAuthenticationRejected(() -> manager.authenticate("ftpuser", PASSWORD + "x"));
        assertAuthenticationRejected(() -> manager.authenticate("other", PASSWORD));
        assertAuthenticationRejected(manager::authenticateAnonymous);
    }

    @Test
    public void anonymousLoginIsRejectedWhileDisabled() {
        LanFtpUserManager manager = new LanFtpUserManager(
                "ftpuser", PASSWORD, false, true, 900, 4);

        assertAuthenticationRejected(() -> manager.authenticate("anonymous", ""));
        assertAuthenticationRejected(manager::authenticateAnonymous);
    }

    @Test
    public void anonymousLoginAcceptsEmptyOrPlaceholderPasswordWhileEnabled() throws Exception {
        LanFtpUserManager manager = new LanFtpUserManager(
                "ftpuser", PASSWORD, true, true, 900, 4);

        Assert.assertEquals("anonymous", manager.authenticate("anonymous", "").getName());
        Assert.assertEquals("anonymous",
                manager.authenticate("anonymous", "guest@example.invalid").getName());
        Assert.assertEquals("anonymous", manager.authenticateAnonymous().getName());
        assertAuthenticationRejected(() -> manager.authenticate("ftpuser", "wrong-password"));
    }

    @Test
    public void anonymousProfileUsesConfiguredWriteAuthority() {
        LanFtpUserManager readOnly = new LanFtpUserManager(
                "ftpuser", PASSWORD, true, true, 900, 4);
        LanFtpUserManager writable = new LanFtpUserManager(
                "ftpuser", PASSWORD, true, false, 900, 4);

        FtpUser readOnlyUser = readOnly.getUserByName("anonymous");
        FtpUser writableUser = writable.getUserByName("anonymous");

        Assert.assertFalse(readOnlyUser.canWrite());
        Assert.assertTrue(writableUser.canWrite());
    }

    @Test
    public void readOnlyProfileCannotAuthorizeWrites() {
        LanFtpUserManager readOnly = new LanFtpUserManager("ftpuser", PASSWORD, true, 900, 4);
        LanFtpUserManager writable = new LanFtpUserManager("ftpuser", PASSWORD, false, 900, 4);

        FtpUser readOnlyUser = readOnly.getUserByName("ftpuser");
        FtpUser writableUser = writable.getUserByName("ftpuser");

        Assert.assertFalse(readOnlyUser.canWrite());
        Assert.assertTrue(writableUser.canWrite());
    }

    private static void assertAuthenticationRejected(AuthAction action) {
        try {
            action.run();
            Assert.fail("Expected FTP authentication to fail");
        } catch (AuthenticationFailedException expected) {
            // Expected.
        }
    }

    @FunctionalInterface
    private interface AuthAction {
        void run() throws AuthenticationFailedException;
    }
}
