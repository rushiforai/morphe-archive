package app.geminipatch.extension;

import java.io.IOException;

public final class VerifyDriveAccess {
    public static void main(String[] args) throws Exception {
        if (!"oauth2:https://www.googleapis.com/auth/drive.readonly".equals(DriveAccess.SCOPE))
            throw new AssertionError("Unexpected Drive permission");
        check(200, 1, 0);
        check(401, 2, 1);
        check(403, 1, 0);
        check(429, 1, 0);
        check(500, 1, 0);
        int[] attempts = {0};
        String result = DriveAccess.read(() -> "grant" + ++attempts[0], token -> {
            if (!"grant1".equals(token)) throw new AssertionError();
        }, token -> {
            if ("grant1".equals(token)) throw new DriveAccess.HttpError(401);
            return token;
        });
        if (!"grant2".equals(result)) throw new AssertionError();
        try {
            DriveAccess.read(() -> { throw new IOException("denied"); },
                    token -> { throw new AssertionError(); }, token -> { throw new AssertionError(); });
            throw new AssertionError();
        } catch (IOException denied) {
            if (!"denied".equals(denied.getMessage())) throw denied;
        }
    }

    private static void check(int status, int expectedGrants, int expectedDiscards) throws Exception {
        int[] calls = {0, 0};
        try {
            DriveAccess.read(() -> "grant" + ++calls[0], token -> calls[1]++, token -> {
                if (status != 200) throw new DriveAccess.HttpError(status);
                return true;
            });
            if (status != 200) throw new AssertionError();
        } catch (DriveAccess.HttpError error) {
            if (error.status != status || status == 200) throw error;
        }
        if (calls[0] != expectedGrants || calls[1] != expectedDiscards) throw new AssertionError(status);
    }
}
