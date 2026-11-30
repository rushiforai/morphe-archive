package app.bin0culars.extension.reddit;

import android.content.Context;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

public final class FullScreenReplyPatch {

    private static volatile String cachedQuoteDescription;

    private FullScreenReplyPatch() {}

    public static boolean isEnabled() {
        return BinocularsMods.isEnabled("full_screen_reply");
    }

    public static void drawQuoteButton(final String body, Object onQuote, Object composer) {
        try {
            if (!isEnabled() || body == null || composer == null || !(onQuote instanceof Function1)) {
                return;
            }
            final Object icon = quoteIcon();
            Object modifier = buttonModifier();
            if (icon == null || modifier == null) {
                return;
            }
            @SuppressWarnings("unchecked")
            final Function1<Object, Object> quoteCallback = (Function1<Object, Object>) onQuote;
            Function0<Object> onClick = new Function0<Object>() {
                @Override
                public Object invoke() {
                    try {
                        quoteCallback.invoke(body);
                    } catch (Throwable ignored) {
                    }
                    return null;
                }
            };
            Function2<Object, Object, Object> leadingIcon = new Function2<Object, Object, Object>() {
                @Override
                public Object invoke(Object composer2, Object changed) {
                    try {
                        drawIcon(icon, null, emptyModifier(), 0L, composer2);
                    } catch (Throwable ignored) {
                    }
                    return null;
                }
            };
            Function2<Object, Object, Object> content = new Function2<Object, Object, Object>() {
                @Override
                public Object invoke(Object composer2, Object changed) {
                    try {
                        drawText(quoteDescription(), composer2);
                    } catch (Throwable ignored) {
                    }
                    return null;
                }
            };
            drawButton(onClick, modifier, content, leadingIcon, composer);
        } catch (Throwable ignored) {
        }
    }

    private static String quoteDescription() {
        String cached = cachedQuoteDescription;
        if (cached != null) {
            return cached;
        }
        String resolved = "Quote";
        try {
            Context context = GlassNavPatch.getApplicationContext();
            if (context != null) {
                int id = context.getResources().getIdentifier("action_quote", "string", context.getPackageName());
                if (id != 0) {
                    String str = context.getString(id);
                    if (str != null && !str.isEmpty()) {
                        resolved = str;
                    }
                }
                cachedQuoteDescription = resolved;
            }
        } catch (Throwable ignored) {
        }
        return resolved;
    }

    private static Object quoteIcon() {
        return null;
    }

    private static Object emptyModifier() {
        return null;
    }

    private static Object buttonModifier() {
        return null;
    }

    private static void drawIcon(
            Object icon, String description, Object modifier, long color, Object composer) {}

    private static void drawText(String text, Object composer) {}

    private static void drawButton(
            Object onClick, Object modifier, Object content, Object leadingIcon, Object composer) {}
}
