package local.nicoid.audit;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** Runs against installed application classes and Android resources, with synthetic inputs. */
public final class AuditInstrumentation extends Instrumentation {
    interface Test { void run() throws Exception; }
    private final StringBuilder results = new StringBuilder();
    private int failed;
    private String updateStage;

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        updateStage = args == null ? null : args.getString("updateStage");
        start();
    }

    @Override public void onStart() {
        runOnMainSync(() -> {
            if (updateStage != null) collect("same_signature_update_data", this::updateData);
            collect("realtime_jikkyo_freshness", this::jikkyo);
            collect("tag_validation", this::tags);
            collect("temporary_cache_contract", this::cache);
            collect("actual_description_link_per_theme", this::links);
        });
        Bundle summary = new Bundle();
        summary.putString("stream", "API " + Build.VERSION.SDK_INT + "\n" + results);
        summary.putInt("failed", failed);
        finish(failed == 0 ? Activity.RESULT_OK : Activity.RESULT_CANCELED, summary);
    }

    private void collect(String name, Test test) {
        try { test.run(); results.append("PASS ").append(name).append('\n'); }
        catch (Throwable t) {
            failed++;
            if (t instanceof InvocationTargetException && t.getCause() != null) t = t.getCause();
            results.append("FAIL ").append(name).append(": ").append(t).append('\n');
            Log.e("nicoid-audit", name, t);
        }
    }

    private Class<?> appClass(String name) throws Exception {
        return getTargetContext().getClassLoader().loadClass("e.e.a." + name);
    }

    private static Field field(Class<?> owner, String name) throws Exception {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Method method(Class<?> owner, String name, Class<?>... parameters) throws Exception {
        Method method = owner.getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    private static Object create(Class<?> type, Class<?>[] parameterTypes, Object... parameters) throws Exception {
        java.lang.reflect.Constructor<?> constructor = type.getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(parameters);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private void updateData() {
        SharedPreferences prefs = getTargetContext().getSharedPreferences("localOfflineAudit", Context.MODE_PRIVATE);
        if ("mark".equals(updateStage)) {
            check(prefs.edit().putString("sentinel", "upgrade-qa").commit(), "save QA marker");
        } else {
            check("upgrade-qa".equals(prefs.getString("sentinel", null)), "QA marker must survive same-key update");
            prefs.edit().remove("sentinel").commit();
        }
    }

    private void jikkyo() throws Exception {
        Class<?> serviceType = appClass("NicoliveService");
        Class<?> sessionType = appClass("NicoliveSession");
        Class<?> programType = appClass("NicoliveData$Program");
        Class<?> chatType = appClass("NicoliveData$Chat");
        Object service = create(serviceType, new Class<?>[0]);
        Object program = create(programType, new Class<?>[]{String.class}, "lv123");
        Object session = create(sessionType, new Class<?>[]{String.class, String.class, appClass("NicoliveSession$Listener")},
            "lv123", "", null);
        Object chat = create(chatType, new Class<?>[0]);
        field(serviceType, "id").set(service, null);
        field(serviceType, "program").set(service, program);
        field(serviceType, "session").set(service, session);
        field(sessionType, "program").set(session, program);
        field(programType, "title").set(program, "【ニコニコ実況】ローカル検証");
        field(programType, "status").set(program, "ON_AIR");
        field(programType, "provider").set(program, "CHANNEL");
        field(programType, "vposBase").setLong(program, 100L);
        field(chatType, "vpos").setLong(chat, 45L);
        Method realtime = method(serviceType, "realtimeJikkyo");
        Method timestamp;
        boolean takesReferenceTime;
        try { timestamp = method(serviceType, "commentTimestamp", chatType); takesReferenceTime = false; }
        catch (NoSuchMethodException missing) {
            timestamp = method(serviceType, "commentTimestamp", chatType, long.class);
            takesReferenceTime = true;
        }
        check((Boolean) realtime.invoke(service), "on-air channel classification");
        field(programType, "provider").set(program, "OFFICIAL");
        check((Boolean) realtime.invoke(service), "on-air official classification");
        field(chatType, "atMs").setLong(chat, 0L);
        check(readTimestamp(timestamp, service, chat, takesReferenceTime, 300_000L) == 100_450L, "missing event time fallback");
        field(chatType, "atMs").setLong(chat, 280_000L);
        long old = readTimestamp(timestamp, service, chat, takesReferenceTime, 300_000L);
        results.append("JIKKYO event=280000 clock=300000 returned=").append(old).append('\n');
        field(chatType, "atMs").setLong(chat, 299_999L);
        long current = readTimestamp(timestamp, service, chat, takesReferenceTime, 300_000L);
        field(chatType, "atMs").setLong(chat, 300_151L);
        check(readTimestamp(timestamp, service, chat, takesReferenceTime, 300_000L) == 300_000L, "future event clamped to delivery clock");
        field(sessionType, "serverOffset").setLong(session, 9_000L);
        Method epoch = method(serviceType, "commentEpoch");
        long before = System.currentTimeMillis();
        long aligned = (Long) epoch.invoke(service);
        check(aligned >= before + 9_000L && aligned <= System.currentTimeMillis() + 9_000L, "server offset");
        field(sessionType, "serverOffset").setLong(session, 86_400_001L);
        before = System.currentTimeMillis();
        aligned = (Long) epoch.invoke(service);
        check(aligned >= before && aligned <= System.currentTimeMillis(), "outlier offset ignored");
        field(programType, "provider").set(program, "USER");
        check(!(Boolean) realtime.invoke(service), "user stream remains media timed");
        check(readTimestamp(timestamp, service, chat, takesReferenceTime, 300_000L) == 100_450L, "ordinary stream VPOS");
        field(programType, "provider").set(program, "OFFICIAL");
        field(programType, "status").set(program, "ENDED");
        check(!(Boolean) realtime.invoke(service), "completed stream excluded");
        check(old == 280_000L && old < 285_000L && current == 299_999L, "stale chat bypassed freshness filter");
    }

    private static long readTimestamp(Method timestamp, Object service, Object chat, boolean hasClock, long clock) throws Exception {
        return (Long) (hasClock ? timestamp.invoke(service, chat, clock) : timestamp.invoke(service, chat));
    }

    private void tags() throws Exception {
        Class<?> type = appClass("VideoTags224");
        Method validate = method(type, "validateChange", JSONArray.class, String.class, String.class);
        JSONArray tags = new JSONArray().put(new JSONObject().put("name", "read only").put("isLocked", true))
            .put(new JSONObject().put("name", "changeable").put("isLocked", false));
        validate.invoke(null, tags, "POST", "追加 テスト");
        validate.invoke(null, tags, "DELETE", "changeable");
        expectError(validate, tags, "POST", "changeable", "DUPLICATE");
        expectError(validate, tags, "DELETE", "read only", "LOCKED");
        expectError(validate, tags, "DELETE", "absent", "NOT_FOUND");
        expectError(validate, tags, "POST", "  ", "INVALID_TAG");
        expectError(validate, tags, "POST", new String(new char[201]).replace('\0', 'x'), "INVALID_TAG");
        Method matches = method(appClass("DetailData"), "matchesWatch", JSONObject.class, String.class);
        JSONObject watch = new JSONObject().put("video", new JSONObject().put("id", "sm123"));
        check((Boolean) matches.invoke(null, watch, "sm123"), "matching video");
        check(!(Boolean) matches.invoke(null, watch, "sm456"), "different video refused");
        Method loggedIn = method(type, "loggedIn", String.class);
        check(!(Boolean) loggedIn.invoke(null, "") && !(Boolean) loggedIn.invoke(null, "other=test"), "guest refused");
        check((Boolean) loggedIn.invoke(null, "other=test; user_session=test"), "session marker parsed");
    }

    private static void expectError(Method method, JSONArray tags, String op, String input, String expected) throws Exception {
        try { method.invoke(null, tags, op, input); }
        catch (InvocationTargetException error) {
            check(error.getCause() instanceof IOException && expected.equals(error.getCause().getMessage()), expected);
            return;
        }
        throw new AssertionError(expected + " was accepted");
    }

    private void cache() throws Exception {
        String name = Build.VERSION.SDK_INT >= 26 ? "TemporaryCacheApi26_223" : "TemporaryCacheLegacy223";
        File temp = File.createTempFile("offline-audit", null, getTargetContext().getCacheDir());
        check(temp.delete() && temp.mkdir(), "create audit directory");
        File candidate = new File(temp, "image-12.tmp");
        File keep = new File(temp, "saved.mp4");
        try {
            try (FileOutputStream out = new FileOutputStream(candidate)) { out.write(new byte[18]); }
            try (FileOutputStream out = new FileOutputStream(keep)) { out.write(new byte[9]); }
            Method scan = method(appClass(name), "scan", File.class, boolean.class);
            Object preview = scan.invoke(null, temp, false);
            check(field(preview.getClass(), "bytes").getLong(preview) == 18 && candidate.exists(), "preview");
            Object deletion = scan.invoke(null, temp, true);
            check(field(deletion.getClass(), "bytes").getLong(deletion) == 18 && !candidate.exists(), "deletion");
            check(keep.length() == 9, "keep video");
            Object again = scan.invoke(null, temp, true);
            check(field(again.getClass(), "bytes").getLong(again) == 0, "repeat");
            results.append("CACHE implementation=").append(name).append('\n');
        } finally { candidate.delete(); keep.delete(); temp.delete(); }
    }

    private void links() throws Exception {
        Context app = getTargetContext();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(app);
        Map<String, ?> former = prefs.getAll();
        String[] modes = {"light", "dark", "amoled", "material", "light"};
        String[] styles = {"MyThemeLight", "MyThemeDark", "MyThemeAMOLED", "MyThemeMaterialYou", "MyThemeLight"};
        Method adapt = method(appClass("PlayerTheme"), "information", View.class);
        Method contrast = method(appClass("DialogColors"), "contrast20", int.class, int.class);
        int desc = app.getResources().getIdentifier("description", "id", app.getPackageName());
        boolean allEnough = true;
        try {
            for (int i = 0; i < modes.length; i++) {
                if (i == 3 && Build.VERSION.SDK_INT < 31) continue;
                prefs.edit().putString("app_theme", modes[i]).putBoolean("material_you_mode", i == 3)
                    .putBoolean("custom_palette_enabled", i == 4).putInt("custom_background", 0xffe0fcf2).commit();
                int id = app.getResources().getIdentifier(styles[i], "style", app.getPackageName());
                ContextThemeWrapper theme = new ContextThemeWrapper(app, id);
                LayoutInflater inflater = LayoutInflater.from(theme);
                View root = inflater.inflate(app.getResources().getIdentifier("videoinfo_fragment", "layout", app.getPackageName()), null);
                adapt.invoke(null, root);
                TextView text = root.findViewById(desc);
                ColorDrawable background = (ColorDrawable) ((View) text.getParent()).getBackground();
                int foreground = text.getLinkTextColors().getDefaultColor();
                double ratio = (Double) contrast.invoke(null, foreground, background.getColor());
                results.append(String.format(java.util.Locale.ROOT,"LINK %s%s #%08x on #%08x %.3f:1%n",
                    modes[i], i == 4 ? "/custom" : "", foreground, background.getColor(), ratio));
                allEnough &= ratio >= 4.5;
                if (i == 0) {
                    View list = inflater.inflate(app.getResources().getIdentifier("list_layout_header", "layout", app.getPackageName()), null);
                    TextView listed = list.findViewById(desc);
                    double listRatio = (Double) contrast.invoke(null, listed.getLinkTextColors().getDefaultColor(),
                        ((ColorDrawable) listed.getBackground()).getColor());
                    results.append(String.format(java.util.Locale.ROOT, "LINK list header %.3f:1%n", listRatio));
                    allEnough &= listRatio >= 4.5;
                }
            }
        } finally {
            SharedPreferences.Editor editor = prefs.edit();
            for (String key : new String[]{"app_theme", "material_you_mode", "custom_palette_enabled", "custom_background"}) {
                Object value = former.get(key);
                if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                else editor.remove(key);
            }
            editor.commit();
        }
        check(allEnough, "description link contrast below 4.5:1");
    }
}
