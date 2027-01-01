package app.voidhack.extension.applemusic.diagnostics;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class BuildInfo {
    private final String patchVersion;
    private final String gitCommit;
    private final List<String> appliedPatches;
    private final String appVersion;
    private final String environment;

    private BuildInfo(String patchVersion, String gitCommit, List<String> appliedPatches,
                      String appVersion, String environment) {
        this.patchVersion = patchVersion;
        this.gitCommit = gitCommit;
        this.appliedPatches = appliedPatches;
        this.appVersion = appVersion;
        this.environment = environment;
    }

    static BuildInfo parse(String json, String appVersion, String environment) throws JSONException {
        JSONObject object = new JSONObject(json);
        JSONArray patches = object.getJSONArray("appliedPatches");
        List<String> names = new ArrayList<>();
        for (int i = 0; i < patches.length(); i++) names.add(patches.getString(i));
        return new BuildInfo(object.getString("patchVersion"), object.getString("gitCommit"),
                names, appVersion, environment);
    }

    // Replaced by the settings patch with the build info JSON.
    static String embedded() { return ""; }

    public static BuildInfo load(Context context) {
        String name = context.getPackageName();
        String version = "unknown";
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(name, 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            version = info.versionName + " (" + code + ")";
        } catch (Exception ignored) {}
        String device = name + "\n" + Build.MANUFACTURER + " " + Build.MODEL
                + "\nAndroid " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "\nSecurity patch: " + Build.VERSION.SECURITY_PATCH
                + "\nABI: " + android.text.TextUtils.join(", ", Build.SUPPORTED_ABIS)
                + "\nLocale: " + Locale.getDefault().toLanguageTag();
        try {
            return parse(embedded(), version, device);
        } catch (JSONException ignored) {}
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open("voidhack/diagnostics/build-info.json"), StandardCharsets.UTF_8))) {
            StringBuilder json = new StringBuilder();
            for (String line; (line = reader.readLine()) != null;) json.append(line);
            return parse(json.toString(), version, device);
        } catch (Exception ignored) {
            return new BuildInfo("unknown", "unknown", Collections.emptyList(), version, device);
        }
    }

    public String summary() {
        return "v" + patchVersion + " (" + gitCommit + ") • Apple Music " + appVersion;
    }

    public String report(String patchesLabel) {
        StringBuilder text = new StringBuilder("AW3090 Patches ").append(summary()).append('\n')
                .append(environment).append("\n\n").append(patchesLabel)
                .append(" (").append(appliedPatches.size()).append(")\n");
        for (String name : appliedPatches) text.append("• ").append(name).append('\n');
        return LogSanitizer.sanitizeText(text.toString());
    }
}
