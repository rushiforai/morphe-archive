package app.fdroidbackends.extension.shizuku;

import android.os.Build;
import android.os.ParcelFileDescriptor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class ShizukuInstallService extends IShizukuInstallService.Stub {

    public ShizukuInstallService() {
    }

    @Override
    public String installFromDescriptor(ParcelFileDescriptor pfd, long size, String installerPackage) {
        List<String> cmd = new ArrayList<>();
        cmd.add("pm");
        cmd.add("install");
        if (Build.VERSION.SDK_INT >= 24) {
            cmd.add("--user");
            cmd.add("current");
        }
        if (installerPackage != null && !installerPackage.isEmpty()) {
            cmd.add("-i");
            cmd.add(installerPackage);
        }
        cmd.add("-r");
        cmd.add("-S");
        cmd.add(String.valueOf(size));

        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (OutputStream stdin = process.getOutputStream();
                 InputStream apkIn = new ParcelFileDescriptor.AutoCloseInputStream(pfd)) {
                byte[] buffer = new byte[1 << 16];
                int read;
                while ((read = apkIn.read(buffer)) != -1) {
                    stdin.write(buffer, 0, read);
                }
            }

            StringBuilder output = new StringBuilder();
            try (InputStream out = process.getInputStream()) {
                byte[] buffer = new byte[1 << 12];
                int read;
                while ((read = out.read(buffer)) != -1) {
                    output.append(new String(buffer, 0, read));
                }
            }

            int exitCode = process.waitFor();
            String result = output.toString().trim();

            if (exitCode == 0 && result.startsWith("Success")) {
                return null;
            }
            return "pm install failed (exit " + exitCode + "): " + result;
        } catch (IOException | InterruptedException e) {
            return "Shizuku install failed: " + e.getMessage();
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
