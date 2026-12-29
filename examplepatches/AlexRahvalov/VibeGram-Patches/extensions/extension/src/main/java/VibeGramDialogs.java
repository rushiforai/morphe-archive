import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import app.vibegram.extension.settings.VibeGramLog;
import java.lang.reflect.Method;
import org.telegram.ui.ActionBar.AlertDialog;

/**
 * Helper for showing native Telegram-themed AlertDialog prompts (confirmations and
 * single-choice item pickers) from VibeGram Settings screens.
 */
public final class VibeGramDialogs {
    private static volatile Method setPositiveMethod;
    private static volatile Method setNegativeMethod;
    private static volatile Method showMethod;

    private VibeGramDialogs() {
    }

    public static void showConfirm(
            Activity activity,
            CharSequence title,
            CharSequence message,
            CharSequence positiveLabel,
            String negativeLabel,
            final Runnable onConfirm
    ) {
        if (activity == null) {
            return;
        }
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder((Context) activity);
            if (title != null) {
                builder.k(title);
            }
            if (message != null) {
                builder.f(message);
            }
            getPositiveMethod().invoke(builder, positiveLabel, new od() {
                @Override
                public void u(rd dialog, int which) {
                    if (onConfirm != null) {
                        onConfirm.run();
                    }
                }
            });
            getNegativeMethod().invoke(builder, negativeLabel, null);
            getShowMethod().invoke(builder);
            return;
        } catch (Throwable t) {
            VibeGramLog.warn("dialogs.tgConfirm", t);
        }

        try {
            new android.app.AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(positiveLabel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (onConfirm != null) {
                                onConfirm.run();
                            }
                        }
                    })
                    .setNegativeButton(negativeLabel, null)
                    .show();
        } catch (Throwable t) {
            VibeGramLog.warn("dialogs.fallbackConfirm", t);
        }
    }

    public static void showChoiceList(
            Activity activity,
            CharSequence title,
            CharSequence[] labels,
            final ChoiceCallback callback
    ) {
        if (activity == null || labels == null || labels.length == 0) {
            return;
        }
        DialogInterface.OnClickListener listener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (callback != null && which >= 0) {
                    callback.onSelected(which);
                }
            }
        };
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder((Context) activity);
            if (title != null) {
                builder.k(title);
            }
            builder.e(labels, listener);
            getShowMethod().invoke(builder);
            return;
        } catch (Throwable t) {
            VibeGramLog.warn("dialogs.tgChoice", t);
        }

        try {
            new android.app.AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setItems(labels, listener)
                    .show();
        } catch (Throwable t) {
            VibeGramLog.warn("dialogs.fallbackChoice", t);
        }
    }

    public interface ChoiceCallback {
        void onSelected(int index);
    }

    private static Method getPositiveMethod() throws NoSuchMethodException {
        Method m = setPositiveMethod;
        if (m == null) {
            m = AlertDialog.Builder.class.getMethod("j", CharSequence.class, od.class);
            setPositiveMethod = m;
        }
        return m;
    }

    private static Method getNegativeMethod() throws NoSuchMethodException {
        Method m = setNegativeMethod;
        if (m == null) {
            m = AlertDialog.Builder.class.getMethod("g", String.class, od.class);
            setNegativeMethod = m;
        }
        return m;
    }

    private static Method getShowMethod() throws NoSuchMethodException {
        Method m = showMethod;
        if (m == null) {
            m = AlertDialog.Builder.class.getMethod("o");
            showMethod = m;
        }
        return m;
    }
}
