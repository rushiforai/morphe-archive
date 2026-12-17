package dev.jason.gboardpatches.extension.lanftp.runtime;

import org.junit.Assert;
import org.junit.Test;

public final class LanFtpCommandSurfaceTest {
    @Test
    public void commandDispatcherExposesOnlyTheReviewedPassiveFtpSurface() {
        LanFtpTransferCoordinator transfers =
                new LanFtpTransferCoordinator(LanFtpActivityObserver.NONE, 2);
        try {
            LanFtpCommandDispatcher commands = LanFtpEngine.buildCommandDispatcher(transfers);
            for (String allowed : new String[]{
                    "USER", "PASS", "QUIT", "PWD", "XPWD", "CWD", "XCWD", "CDUP", "XCUP",
                    "PASV", "EPSV", "LIST", "NLST", "MLST", "MLSD",
                    "SIZE", "MDTM", "MFMT", "REST", "STOR", "RETR",
                    "DELE", "MKD", "XMKD", "RMD", "XRMD", "RNFR", "RNTO", "NOOP",
                    "SYST", "TYPE", "MODE", "STRU", "FEAT", "OPTS", "ABOR"}) {
                Assert.assertNotNull(allowed, commands.getCommand(allowed));
            }
            for (String rejected : new String[]{
                    "AUTH", "PBSZ", "PROT", "MD5", "MMD5",
                    "STAT", "HELP", "REIN", "ACCT"}) {
                Assert.assertNull(rejected, commands.getCommand(rejected));
            }
            for (String explicitRejection : new String[]{
                    "APPE", "STOU", "PORT", "EPRT", "SITE"}) {
                LanFtpCommand handler = commands.getCommand(explicitRejection);
                Assert.assertTrue(explicitRejection, handler instanceof LanFtpRejectedCommand);
            }
        } finally {
            transfers.close();
        }
    }
}
