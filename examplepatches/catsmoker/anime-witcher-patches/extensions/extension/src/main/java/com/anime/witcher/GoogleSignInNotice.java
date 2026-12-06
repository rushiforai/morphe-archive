package com.anime.witcher;

import android.app.Activity;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;

/**
 * Hides the Google sign-in option on builds whose certificate is not registered in the app's
 * Firebase project.
 *
 * Google / Firebase only issue tokens to a registered signing certificate, so on a re-signed
 * APK the Google card always fails (INVALID_CERT_HASH / DEVELOPER_ERROR) without telling the
 * user anything. Instead the card and its "or" divider are hidden and the welcome subtitle
 * points at the working options (email sign-in or guest).
 */
public final class GoogleSignInNotice {
    private static final String TAG = "WitcherGoogleSignIn";
    private static final String CREDIT = "Patched by Catsmoker";
    private static final String HINT =
            "استخدم تسجيل الدخول بالبريد الإلكتروني أو المتابعة كزائر. "
                    + "تسجيل الدخول بجوجل غير متاح في هذا الإصدار.";

    private GoogleSignInNotice() {
    }

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            View card = readView(activity, "googleSignIn");
            if (card != null) {
                card.setVisibility(View.GONE);
            }
            View content = activity.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) {
                walk((ViewGroup) content);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not adjust the sign-in screen", error);
        }
    }

    private static View readView(Activity activity, String fieldName) {
        Class<?> type = activity.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(activity);
                return value instanceof View ? (View) value : null;
            } catch (NoSuchFieldException missing) {
                type = type.getSuperclass();
            } catch (Throwable error) {
                Log.w(TAG, "Could not read " + fieldName, error);
                return null;
            }
        }
        return null;
    }

    private static CharSequence brandedSubtitle() {
        SpannableString text = new SpannableString(CREDIT + String.valueOf((char) 10) + HINT);
        text.setSpan(new RelativeSizeSpan(1.15f), 0, CREDIT.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(Color.WHITE), 0, CREDIT.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int hintStart = CREDIT.length() + 1;
        text.setSpan(new RelativeSizeSpan(0.85f), hintStart, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(0xFFB0B0B0), hintStart, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    private static void walk(ViewGroup group) {
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child instanceof TextView) {
                CharSequence text = ((TextView) child).getText();
                String value = text == null ? "" : text.toString().trim();
                if (value.equals("أو")) {
                    child.setVisibility(View.GONE);
                } else if (value.contains("مرحبًا") || value.contains("مرحبا")) {
                    child.setVisibility(View.GONE);
                } else if (value.contains("سجّل دخولك") || value.contains("سجل دخولك")
                        || value.contains("استخدم تسجيل الدخول")) {
                    ((TextView) child).setText(brandedSubtitle());
                }
            }
            if (child instanceof ViewGroup) {
                walk((ViewGroup) child);
            }
        }
    }
}
