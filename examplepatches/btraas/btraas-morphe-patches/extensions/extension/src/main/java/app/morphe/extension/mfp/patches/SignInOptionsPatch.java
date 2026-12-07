package app.morphe.extension.mfp.patches;

import android.content.Context;
import android.content.Intent;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import app.morphe.extension.mfp.signin.SignInNoticeActivity;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Sign-in buttons that cannot work in the patched app are dimmed, and tapping them
 * explains why and what to do instead.
 * <p>
 * Facebook sign-in checks the app's signing key, which a patched app cannot have.
 * Google sign-in works through GmsCore (microG) when the GmsCore support patch is included
 * and GmsCore is installed.
 */
@SuppressWarnings("unused")
public final class SignInOptionsPatch {
    private static final float DIMMED_ALPHA = 0.45f;

    /** Compose's Modifier.alpha as "class,method". Modified during patching. */
    private static String alphaMethod() {
        return "";
    }

    public static boolean isGoogleUsable() {
        return GmsCoreSupportPatch.isPatchIncluded()
                && GmsCoreSupportPatch.isGmsCoreInstalled(Utils.getContext())
                && !GmsCoreSupportPatch.isGmsCoreOutdated(Utils.getContext());
    }

    // region Injection points: the arguments of the Google and Facebook buttons.

    public static Object googleModifier(Object modifier) {
        return isGoogleUsable() ? modifier : dim(modifier);
    }

    public static String googleLabel(String label) {
        if (isGoogleUsable() || !GmsCoreSupportPatch.isPatchIncluded()) return label;
        return GmsCoreSupportPatch.isGmsCoreInstalled(Utils.getContext())
                ? "Update microG to continue with Google"
                : "Install microG to continue with Google";
    }

    public static Object googleClick(Object onClick) {
        if (isGoogleUsable()) return onClick;
        int type = !GmsCoreSupportPatch.isPatchIncluded() ? SignInNoticeActivity.TYPE_GOOGLE_UNSUPPORTED
                : GmsCoreSupportPatch.isGmsCoreInstalled(Utils.getContext())
                ? SignInNoticeActivity.TYPE_GOOGLE_GMS_CORE_OUTDATED
                : SignInNoticeActivity.TYPE_GOOGLE_NEEDS_GMS_CORE;
        return notice(onClick, type);
    }

    public static Object facebookModifier(Object modifier) {
        return dim(modifier);
    }

    public static Object facebookClick(Object onClick) {
        return notice(onClick, SignInNoticeActivity.TYPE_FACEBOOK);
    }

    // endregion

    private static Object dim(Object modifier) {
        try {
            String[] parts = alphaMethod().split(",");
            Class<?> holder = Class.forName(parts[0], true, modifier.getClass().getClassLoader());
            for (Method method : holder.getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (method.getName().equals(parts[1]) && params.length == 2 && params[1] == float.class
                        && params[0].isInstance(modifier)) {
                    method.setAccessible(true);
                    return method.invoke(null, modifier, DIMMED_ALPHA);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "SignInOptionsPatch dim failure", ex);
        }
        return modifier;
    }

    /** A click handler (kotlin Function0) that opens the notice instead of signing in. */
    private static Object notice(Object onClick, int type) {
        try {
            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0", true,
                    onClick.getClass().getClassLoader());
            // kotlin.Unit's single instance; its field name is obfuscated.
            Class<?> unitClass = Class.forName("kotlin.Unit", true, onClick.getClass().getClassLoader());
            Object unit = null;
            for (java.lang.reflect.Field field : unitClass.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == unitClass) {
                    field.setAccessible(true);
                    unit = field.get(null);
                }
            }
            Object result = unit;
            return Proxy.newProxyInstance(function0.getClassLoader(), new Class<?>[]{function0},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "invoke":
                                showNotice(type);
                                return result;
                            case "equals":
                                return proxy == args[0];
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            default:
                                return "SignInNotice";
                        }
                    });
        } catch (Exception ex) {
            Logger.printException(() -> "SignInOptionsPatch notice failure", ex);
            return onClick;
        }
    }

    private static void showNotice(int type) {
        Context context = Utils.getContext();
        Intent intent = new Intent(context, SignInNoticeActivity.class);
        intent.putExtra(SignInNoticeActivity.EXTRA_TYPE, type);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
