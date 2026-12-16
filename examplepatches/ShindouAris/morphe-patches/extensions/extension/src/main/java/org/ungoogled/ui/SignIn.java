package org.ungoogled.ui;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import java.lang.reflect.Field;

/** Keep Maps' account actions intact whenever their sign-in provider is available. */
public final class SignIn {
    private SignIn() {}

    public static void click(View pill) {
        if (!blocked(pill.getContext())) pill.performClick();
    }

    /** Both profile handlers expect their captured object back to continue the original action. */
    public static Object profile(Object holder) {
        return blocked(context(holder)) ? null : holder;
    }

    private static boolean blocked(Context c) {
        if (c == null) c = Shapes.appContext();
        if (c == null) return false;
        boolean original = Shapes.originalMicrogPatched();
        String message;
        if (Shapes.microgPatched() || original) {
            MicroG.SignInIssue issue = MicroG.signInIssue(c, original);
            if (issue == null) return false;
            message = issue.message(original);
        } else {
            message = Vi.t("Maps lacks sign-in support. Patch it again with microG or microG-RE.");
        }
        Toast.makeText(c, message, Toast.LENGTH_LONG).show();
        return true;
    }

    private static Context context(Object o) {
        if (o instanceof Context) return (Context) o;
        if (o instanceof View) return ((View) o).getContext();
        if (o == null) return null;
        for (Class<?> k = o.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (f.getType().isPrimitive() || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v instanceof Context) return (Context) v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }
}
