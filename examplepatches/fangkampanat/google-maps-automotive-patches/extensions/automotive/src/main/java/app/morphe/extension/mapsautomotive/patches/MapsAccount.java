package app.morphe.extension.mapsautomotive.patches;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.Utils;

/**
 * Google account switch (patch "Google account switch", switch "maps_account"): which of the Google accounts in
 * MicroG-RE Maps uses, chosen in Maps' Settings or from outside.
 * <p>
 * The car build of Maps signs in with the first Google account it can see ("In eGMM we should always
 * have 0 or 1 accounts" in LoginControllerImpl.chooseAccount) and has no account switcher. Two hooks:
 * <ul>
 *   <li>The login controller registers itself when it is created ({@link #setController}), so a switch
 *   can call its own sign-in-by-name method (in 26.11.300005.E nyl's makes the startup choice again).</li>
 *   <li>The startup choice asks {@link #preferredOf} for the chosen account instead of the first, so the choice
 *   holds at every start.</li>
 * </ul>
 * The "Google account" row in Maps' Settings lists the accounts and switches at once. The broadcast {@link #ACTION}
 * to Maps' package (am broadcast -p, or Intent.setPackage: Android 8 and newer deliver no implicit broadcast to a
 * manifest receiver) with the string extra {@link #EXTRA_ACCOUNT} (an e-mail; empty clears the choice) does the same
 * for another app signed with Maps' key ({@link Receiver}) or the shell ({@link ShellReceiver}). Addresses are shown
 * on the screen only: logs and the report say whether an account is chosen, never which.
 */
public final class MapsAccount {
    static final String TAG = "MorpheMapsAccount";
    public static final String ACTION = "app.morphe.mapsautomotive.SWITCH_ACCOUNT";
    public static final String EXTRA_ACCOUNT = "account";
    /**
     * The same switch under Maps' own package name ([package].SWITCH_ACCOUNT), for senders that only send actions
     * in the target's namespace (e.g. a car app's automation "send command to app"). It takes the account in
     * {@link #EXTRA_ACCOUNT} or, from such senders, in {@link #EXTRA_TEXT}, and shows the result in a toast. An empty
     * account clears the choice, as with {@link #ACTION}; without either extra nothing changes.
     */
    public static final String PACKAGE_ACTION_SUFFIX = ".SWITCH_ACCOUNT";
    public static final String EXTRA_TEXT = "text";
    private static final String PREFS = "morphe_maps_account";
    private static final String KEY_PREFERRED = "preferred";
    // The MicroG patch rewrites this literal to MicroG-RE's account type in every class, this one included, as it
    // does Maps' own: keep it "com.google".
    private static final String GOOGLE = "com.google";
    private static final String SWITCHING = "switching";
    private static final String FIRST_IN_USE = "first account in use";
    private static final String NO_ACCOUNT = "no account given; nothing changed";

    private static volatile Object controller;
    private static volatile Context appContext;
    /** The account Maps signed in with at start or switched to last; null = not known. On the screen only. */
    private static volatile String inUse;
    /** The first account of Maps' startup list (the one Maps takes without a choice); null = not known. */
    private static volatile String naturalFirst;
    /** The account names of Maps' startup list. */
    private static final Set<String> seen = new LinkedHashSet<>();
    // For the report.
    private static volatile int switches, startupChoices, missing;
    private static volatile String lastResult = "";

    private MapsAccount() {
    }

    /** Injection point: the end of the login controller's constructor. */
    public static void setController(Object loginController) {
        controller = loginController;
        ReportLog.i(TAG, "login controller " + (loginController == null ? "null" : loginController.getClass().getName()));
    }

    /** Injection point: the startup choice, the chosen entry of [accounts] instead of its element 0 ([first]). Never throws. */
    public static Object preferredOf(List<?> accounts, Object first) {
        try {
            remember(accounts);
            naturalFirst = accountName(first);
            String preferred = on() ? preferred(null) : null;
            if (preferred == null || preferred.isEmpty() || accounts == null) {
                noteInUse(first);
                return first;
            }
            int index = 0;
            for (Object entry : accounts) {
                index++;
                if (preferred.equalsIgnoreCase(accountName(entry))) {
                    noteInUse(entry);
                    if (entry != first) {
                        startupChoices++;
                        ReportLog.i(TAG, "startup account: the chosen one (" + index + " of " + accounts.size() + ")");
                    }
                    return entry;
                }
            }
            missing++;
            noteInUse(first);
            ReportLog.w(TAG, "the chosen account is not in MicroG-RE; first account kept");
        } catch (Throwable t) {
            ReportLog.w(TAG, "preferredOf failed: " + errorNames(t));
        }
        return first;
    }

    /** The exception's class and its causes' classes, never their messages (they can hold an address). */
    private static String errorNames(Throwable t) {
        StringBuilder out = new StringBuilder();
        for (int depth = 0; t != null && depth < 4; t = t.getCause(), depth++) {
            if (depth > 0) out.append(" <- ");
            out.append(t.getClass().getName());
        }
        return out.toString();
    }

    private static void remember(List<?> accounts) {
        if (accounts == null) return;
        synchronized (seen) {
            for (Object entry : accounts) {
                String name = accountName(entry);
                if (name != null) seen.add(name);
            }
        }
    }

    private static void noteInUse(Object entry) {
        String name = accountName(entry);
        if (name != null) inUse = name;
    }

    /** The safe-mode switch. */
    static boolean on() {
        return SafeMode.on(SafeMode.MAPS_ACCOUNT);
    }

    /**
     * Saves the choice and, when Maps' login controller exists, signs in with that account now (with the first
     * account of Maps' startup list when the choice is cleared). Main thread.
     */
    static String switchTo(Context context, String account) {
        String name = account == null ? "" : account.trim();
        if (!on()) return result("switched off");
        SharedPreferences prefs = prefs(context);
        if (prefs == null) return result("no preferences");
        // Maps matches the name exactly: sign in with MicroG-RE's own spelling, and only with an account still there.
        String target = spelling(context, name.isEmpty() ? naturalFirst : name);
        prefs.edit().putString(KEY_PREFERRED, name.isEmpty() ? "" : target != null ? target : name).apply();
        if (target == null) {
            return result(name.isEmpty() ? "choice cleared; the first account applies at the next start"
                    : "saved; not in MicroG-RE now, applies at a start when it is");
        }
        if (name.isEmpty() && target.equalsIgnoreCase(inUse)) return result(FIRST_IN_USE);
        Object c = controller;
        if (c == null) return result("saved; Maps applies it when it starts");
        try {
            Method signIn = signInMethod(c.getClass());
            if (signIn == null) return result("saved; sign-in method not found, applies at the next start");
            Class<?> callbackType = signIn.getParameterTypes()[1];
            Object callback = Proxy.newProxyInstance(callbackType.getClassLoader(), new Class<?>[]{callbackType},
                    (proxy, method, args) -> {
                        if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
                        ReportLog.i(TAG, "sign-in answer: " + method.getName() + (args == null ? "()" : "(" + args.length + " values)"));
                        return null;
                    });
            signIn.invoke(c, target, callback);
            inUse = target;
            switches++;
            return result(SWITCHING);
        } catch (Throwable t) {
            ReportLog.w(TAG, "switch failed: " + errorNames(t));
            return result("saved; switch failed (" + t.getClass().getSimpleName() + "), applies at the next start");
        }
    }

    /** Whether a {@link #switchTo} result means the choice waits for Maps' next start. */
    private static boolean waits(String result) {
        return result.startsWith("saved") || result.startsWith("choice cleared");
    }

    /** [name] as MicroG-RE spells it, or null when it is null or no account Maps can see has that name. */
    private static String spelling(Context context, String name) {
        if (name == null) return null;
        for (String known : accounts(context)) {
            if (known.equalsIgnoreCase(name)) return known;
        }
        return null;
    }

    private static String result(String text) {
        lastResult = text;
        return text;
    }

    // A proxy's equals, hashCode and toString, which Maps may call on its callback.
    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals": return args != null && args.length == 1 && proxy == args[0];
            case "hashCode": return System.identityHashCode(proxy);
            default: return "MapsAccount callback";
        }
    }

    /**
     * The controller's one public (String, callback)V method, the callback an interface of ()V and (Z)V (G in nyl and
     * nyq in 26.11.300005.E); null when there is none or more than one.
     */
    static Method signInMethod(Class<?> type) {
        Method found = null;
        for (Method m : type.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getReturnType() != void.class || p.length != 2 || p[0] != String.class || !p[1].isInterface()) continue;
            Method[] cb = p[1].getDeclaredMethods();
            if (cb.length != 2) continue;
            boolean hasNone = false, hasBoolean = false;
            for (Method x : cb) {
                if (x.getParameterTypes().length == 0) hasNone = true;
                else if (x.getParameterTypes().length == 1 && x.getParameterTypes()[0] == boolean.class) hasBoolean = true;
            }
            if (!hasNone || !hasBoolean) continue;
            if (found != null) {
                ReportLog.w(TAG, "more than one sign-in method in " + type.getName());
                return null;
            }
            found = m;
        }
        return found;
    }

    /** An entry of Maps' account list: its first android.accounts.Account field, else a String with "@". */
    static String accountName(Object entry) {
        if (entry == null) return null;
        if (entry instanceof Account) return ((Account) entry).name;
        for (Class<?> c = entry.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(entry);
                    if (v instanceof Account) return ((Account) v).name;
                    if (v instanceof String && ((String) v).contains("@")) return (String) v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    static String preferred(Context context) {
        SharedPreferences prefs = prefs(context);
        return prefs == null ? null : prefs.getString(KEY_PREFERRED, null);
    }

    private static SharedPreferences prefs(Context context) {
        Context c = context != null ? context.getApplicationContext() : appContext;
        if (c == null && Utils.isContextSet()) c = Utils.getContext();
        if (c == null) return null;
        appContext = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        return appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** The Google accounts in MicroG-RE that Maps can see, then any other name of Maps' startup list. */
    static List<String> accounts(Context context) {
        Set<String> names = new LinkedHashSet<>();
        try {
            for (Account account : AccountManager.get(context).getAccountsByType(GOOGLE)) names.add(account.name);
        } catch (Throwable t) {
            ReportLog.w(TAG, "accounts unreadable: " + errorNames(t));
        }
        synchronized (seen) {
            names.addAll(seen);
        }
        return new ArrayList<>(names);
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Google account", "บัญชี Google", "Cuenta de Google");
    }

    /** Injection point: the row subtitle, the account Maps uses. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!on()) {
            return language.choose("The first account for now (back on in ", "ใช้บัญชีแรกชั่วคราว (เปิดคืนใน ",
                    "La primera cuenta por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        return summary(language, preferred(context));
    }

    // The row's own text (the row is found by it to change it in place, so never a bare address, which Maps' own
    // views could show): the chosen account, else the one in use.
    private static String summary(AppLanguage.Language language, String preferred) {
        if (preferred != null && !preferred.isEmpty()) return preferred + language.choose(" (chosen)", " (เลือกไว้)", " (elegida)");
        String used = inUse, first = naturalFirst;
        if (used != null && first != null) {
            if (used.equalsIgnoreCase(first)) return used + language.choose(" (the first account)", " (บัญชีแรก)", " (la primera cuenta)");
            // Switched to another account, then back to "the first account" without a live switch.
            return language.choose("The first account from the next start", "บัญชีแรก เมื่อเปิด Maps ครั้งถัดไป",
                    "La primera cuenta desde el próximo inicio");
        }
        return language.choose("The first account in Morphe MicroG", "บัญชีแรกใน Morphe MicroG",
                "La primera cuenta en Morphe MicroG");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    private static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the account chooser: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        if (!on()) {
            new M3.Builder(host)
                    .setTitle(getSettingsTitle(host))
                    .setMessage(language.choose("Switched off in " + ReportPatch.reportPlace(host, language) + ". Maps uses the first account in Morphe MicroG.",
                            "ปิดอยู่ใน " + ReportPatch.reportPlace(host, language) + " Maps ใช้บัญชีแรกใน Morphe MicroG",
                            "Desactivado en " + ReportPatch.reportPlace(host, language) + ". Maps usa la primera cuenta en Morphe MicroG."))
                    .setPositiveButton(language.choose("OK", "ตกลง", "Aceptar"), null)
                    .show();
            return;
        }
        List<String> accounts = accounts(host);
        String preferred = preferred(host);
        String before = summary(language, preferred);
        List<String> labels = new ArrayList<>();
        labels.add(language.choose("The first account (default)", "บัญชีแรก (ค่าเริ่มต้น)", "La primera cuenta (predeterminada)"));
        int checked = 0;
        for (int i = 0; i < accounts.size(); i++) {
            labels.add(accounts.get(i));
            if (preferred != null && preferred.equalsIgnoreCase(accounts.get(i))) checked = i + 1;
        }
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        if (accounts.isEmpty()) {
            builder.setMessage(language.choose("No Google account found in Morphe MicroG.", "ไม่พบบัญชี Google ใน Morphe MicroG",
                    "No se encontró ninguna cuenta de Google en Morphe MicroG."));
        } else if (accounts.size() < 2) {
            builder.setMessage(language.choose("Morphe MicroG has one account. Add another there, then choose it here.",
                    "Morphe MicroG มีบัญชีเดียว เพิ่มบัญชีในนั้นก่อน แล้วเลือกที่นี่",
                    "Morphe MicroG tiene una sola cuenta. Añade otra allí y elígela aquí."));
        }
        int current = checked;
        builder.setSingleChoiceItems(labels.toArray(new String[0]), checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == current) return;
                    String chosen = which == 0 ? "" : accounts.get(which - 1);
                    String result = switchTo(host, chosen);
                    ReportLog.i(TAG, "Settings: " + (chosen.isEmpty() ? "the first account" : "account " + which + " of " + accounts.size())
                            + " -> " + result);
                    ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
                    TextView row = findText(container != null ? container : host.getWindow().getDecorView(), before);
                    if (row != null) row.setText(summary(language, preferred(host)));
                    if (waits(result)) {
                        new M3.Builder(host)
                                .setTitle(getSettingsTitle(host))
                                .setMessage(language.choose("Saved. Maps uses this account the next time it starts.",
                                        "บันทึกแล้ว Maps จะใช้บัญชีนี้เมื่อเปิดครั้งถัดไป",
                                        "Guardado. Maps usará esta cuenta la próxima vez que se inicie."))
                                .setPositiveButton(language.choose("OK", "ตกลง", "Aceptar"), null)
                                .show();
                    }
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    /** The first TextView under [view] showing exactly [text]. */
    private static TextView findText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence shown = ((TextView) view).getText();
            return shown != null && text.contentEquals(shown) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** For the problem report (main process): never an address. */
    static JSONObject report(Context context) throws JSONException {
        String preferred = preferred(context);
        return new JSONObject()
                .put("on", on())
                .put("chosen", preferred != null && !preferred.isEmpty())
                .put("accounts", accounts(context).size())
                .put("controller", controller != null)
                .put("startup_choices", startupChoices)
                .put("missing", missing)
                .put("switches", switches)
                .put("last_result", lastResult.isEmpty() ? JSONObject.NULL : lastResult);
    }

    private static void handle(Context context, Intent intent, BroadcastReceiver receiver) {
        boolean packageAction = (context.getPackageName() + PACKAGE_ACTION_SUFFIX).equals(intent.getAction());
        if (!ACTION.equals(intent.getAction()) && !packageAction) return;
        String given = intent.getStringExtra(EXTRA_ACCOUNT);
        String account = given == null && packageAction ? intent.getStringExtra(EXTRA_TEXT) : given;
        BroadcastReceiver.PendingResult pending = receiver.goAsync();
        new Handler(Looper.getMainLooper()).post(() -> {
            // A command to another app with its account left out must not clear the owner's choice.
            boolean nothing = packageAction && account == null;
            String result = nothing ? result(NO_ACCOUNT) : switchTo(context, account);
            ReportLog.i(TAG, "switch request (" + (nothing ? "none" : account == null || account.trim().isEmpty() ? "clear" : "an account")
                    + (packageAction ? ", package action" : "") + ") -> " + result);
            ReportBuilder.saveSnapshot(context.getApplicationContext(), true);
            if (packageAction) toast(context, toastText(result, UiDensityPatch.language(context)));
            pending.setResultData(result);
            pending.finish();
        });
    }

    /** What the toast after a package-action switch says: the outcome, never the account. */
    static String toastText(String result, AppLanguage.Language language) {
        if (SWITCHING.equals(result)) return language.choose("Maps: switching the Google account", "Maps: กำลังสลับบัญชี Google",
                "Maps: cambiando la cuenta de Google");
        if (FIRST_IN_USE.equals(result)) return language.choose("Maps: the first Google account is in use", "Maps: ใช้บัญชี Google แรกอยู่แล้ว",
                "Maps: ya se usa la primera cuenta de Google");
        if (NO_ACCOUNT.equals(result)) {
            return language.choose("Maps: account not switched, the command names no account",
                    "Maps: ไม่ได้สลับบัญชี คำสั่งไม่ได้ระบุบัญชี",
                    "Maps: no se cambió la cuenta; el comando no indica ninguna cuenta");
        }
        if (result.startsWith("choice cleared")) {
            return language.choose("Maps: the first Google account applies at the next start",
                    "Maps: จะใช้บัญชี Google แรกเมื่อเปิด Maps ครั้งหน้า",
                    "Maps: la primera cuenta de Google se aplicará en el próximo inicio");
        }
        if (result.startsWith("saved; not in MicroG-RE")) {
            return language.choose("Maps: that Google account is not in Morphe MicroG",
                    "Maps: ไม่มีบัญชี Google นี้ใน Morphe MicroG",
                    "Maps: esa cuenta de Google no está en Morphe MicroG");
        }
        if (result.startsWith("saved; switch failed") || result.startsWith("saved; sign-in method not found")) {
            return language.choose("Maps: Google account switch failed, applies at the next start",
                    "Maps: สลับบัญชีไม่สำเร็จ จะใช้เมื่อเปิด Maps ครั้งหน้า",
                    "Maps: no se pudo cambiar la cuenta de Google; se aplicará en el próximo inicio");
        }
        if (result.startsWith("saved")) {
            return language.choose("Maps: Google account saved, applies when Maps starts",
                    "Maps: บันทึกบัญชีแล้ว จะใช้เมื่อเปิด Maps",
                    "Maps: cuenta de Google guardada; se aplicará al iniciar Maps");
        }
        if ("switched off".equals(result)) {
            return language.choose("Maps: the Google account switch is off", "Maps: ฟีเจอร์เลือกบัญชี Google ปิดอยู่",
                    "Maps: la opción de cuenta de Google está desactivada");
        }
        return language.choose("Maps: Google account switch failed", "Maps: สลับบัญชี Google ไม่สำเร็จ",
                "Maps: no se pudo cambiar la cuenta de Google");
    }

    private static void toast(Context context, String text) {
        try {
            Toast.makeText(context, text, Toast.LENGTH_LONG).show();
        } catch (RuntimeException exception) {
            ReportLog.w(TAG, "Could not show a toast", exception);
        }
    }

    /** For apps signed with Maps' key. */
    public static final class Receiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            handle(context, intent, this);
        }
    }

    /** For the shell (adb, or a process running as the shell user), which holds android.permission.DUMP. */
    public static final class ShellReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            handle(context, intent, this);
        }
    }
}
