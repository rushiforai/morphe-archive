package hoodles.morphe.extension.shared.ui;

import android.app.Dialog;
import android.content.Context;
import android.util.Pair;
import android.widget.LinearLayout;
import androidx.annotation.Nullable;

/**
 * Stub mínimo da classe CustomDialog para permitir compilação do módulo microg.
 * Implementações reais devem ser providas pelo módulo extensions/openprime/shared.
 */
public final class CustomDialog {
    private CustomDialog() {
    }

    @Nullable
    public static Pair<Dialog, LinearLayout> create(
            Context context,
            String title,
            String message,
            @Nullable Object editText,
            String positiveButtonText,
            java.lang.Runnable onPositiveClick,
            @Nullable Object cancelListener,
            @Nullable Object neutralText,
            @Nullable Object neutralListener,
            boolean cancelable) {
        return null;
    }
}
