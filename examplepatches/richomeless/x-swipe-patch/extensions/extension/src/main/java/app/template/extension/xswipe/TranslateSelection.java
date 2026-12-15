package app.template.extension.xswipe;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Adds a "Translate" button to X's own text-selection menu (X 12.50.0-prod.01).
 *
 * X's menu (com.x.urt.items.post.textselection) copies the selection to the clipboard, reads it back
 * and hands the text to a kotlin Function1. We give it our own Function1 (built with a Proxy, so this
 * class needs no Kotlin dependency) that opens the text in Google Translate.
 */
public final class TranslateSelection {
    private static final String TRANSLATE_PACKAGE = "com.google.android.apps.translate";
    private static final int MAX_WEB_LENGTH = 1800;

    private TranslateSelection() {}

    /** Title of the menu item. */
    public static CharSequence label() {
        return "ar".equals(Locale.getDefault().getLanguage()) ? "ترجمة" : "Translate";
    }

    /** A kotlin.jvm.functions.Function1 that receives the selected text. Returned as Object. */
    public static Object create(final View view) {
        try {
            Class<?> function1 = Class.forName(
                    "kotlin.jvm.functions.Function1", false, TranslateSelection.class.getClassLoader());
            InvocationHandler handler = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    String name = method.getName();
                    if ("invoke".equals(name) && args != null && args.length == 1) {
                        if (args[0] instanceof CharSequence) {
                            open(view.getContext(), args[0].toString());
                        }
                        return null;
                    }
                    if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                    if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                    if ("toString".equals(name)) return "TranslateSelection";
                    return null;
                }
            };
            return Proxy.newProxyInstance(
                    TranslateSelection.class.getClassLoader(), new Class<?>[] {function1}, handler);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void open(Context context, String text) {
        if (context == null || text == null || text.trim().isEmpty()) return;

        // 1) Google Translate's "process text" screen.
        Intent process = new Intent(Intent.ACTION_PROCESS_TEXT);
        process.setType("text/plain");
        process.setPackage(TRANSLATE_PACKAGE);
        process.putExtra(Intent.EXTRA_PROCESS_TEXT, text);
        process.putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true);
        if (start(context, process)) return;

        // 2) Google Translate through "share text".
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.setPackage(TRANSLATE_PACKAGE);
        send.putExtra(Intent.EXTRA_TEXT, text);
        if (start(context, send)) return;

        // 3) Google Translate website, translating into the phone's language.
        try {
            String shortText = text.length() > MAX_WEB_LENGTH ? text.substring(0, MAX_WEB_LENGTH) : text;
            String url = "https://translate.google.com/?sl=auto&tl=" + Locale.getDefault().getLanguage()
                    + "&op=translate&text=" + URLEncoder.encode(shortText, "UTF-8");
            start(context, new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable ignored) {
        }
    }

    private static boolean start(Context context, Intent intent) {
        try {
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
