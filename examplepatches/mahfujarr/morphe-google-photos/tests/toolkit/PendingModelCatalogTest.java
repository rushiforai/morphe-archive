package app.morphe.extension.shared.patches;

import android.content.Context;
import android.content.SharedPreferences;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PendingModelCatalogTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Invalid on-demand MDD registration");
    }

    public static void main(String[] args) throws Exception {
        java.io.File root = new java.io.File(args[0], "mdd-test");
        Context ctx = new Context(root, root) {
            @Override public String getPackageName() { return "app.morphe.android.apps.photos.diagnostic"; }
        };
        SharedPreferences groups = ctx.getSharedPreferences("gms_icing_mdd_groups", 0);
        SharedPreferences files = ctx.getSharedPreferences("gms_icing_mdd_shared_files", 0);
        Map<String,String> names = new HashMap<>();
        Matcher matcher = Pattern.compile("name=\"([0-9a-f]{40})\\|0\">([^<]+)").matcher(
                MddManifests.MANIFESTS.get("gms_icing_mdd_shared_files.xml"));
        while (matcher.find()) {
            byte[] raw = Base64.getDecoder().decode(matcher.group(2));
            names.put(matcher.group(1), new String(raw, 2, raw[1], StandardCharsets.UTF_8));
        }
        Set<String> excluded = Set.of("psyduck_gpu");
        int added = PendingModelCatalog.register(ctx, excluded, names);
        check(added > 0 && added == groups.getAll().size());
        boolean eraser = false;
        for (String key : groups.getAll().keySet()) {
            byte[] decoded = Base64.getDecoder().decode(key);
            String text = new String(decoded, StandardCharsets.ISO_8859_1);
            check(text.contains(ctx.getPackageName()) && !text.contains("psyduck_gpu"));
            check(decoded[decoded.length - 2] == 32 && decoded[decoded.length - 1] == 0);
            eraser |= text.contains("buttercup");
        }
        check(eraser && !files.getAll().isEmpty());
        for (Object encoded : files.getAll().values()) {
            byte[] decoded = Base64.getDecoder().decode((String) encoded);
            check(decoded[decoded.length - 2] == 40 && decoded[decoded.length - 1] == 1);
        }
        String key = groups.getAll().keySet().iterator().next();
        byte[] completed = Base64.getDecoder().decode(key);
        completed[completed.length - 1] = 1;
        String done = Base64.getEncoder().withoutPadding().encodeToString(completed);
        groups.edit().remove(key).putString(done, "native").apply();
        check(PendingModelCatalog.register(ctx, excluded, names) == 0);
        check(!groups.contains(key) && "native".equals(groups.getString(done, "")));
        System.out.println("Passed pending model catalog checks");
    }
}
