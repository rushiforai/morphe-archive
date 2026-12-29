import android.app.Dialog;
import android.content.Context;

/**
 * Compile-time-only shape of Telegram's obfuscated AlertDialog (Lrd; -> Dialog)
 * verified in Telegram Android 13.4.6 (build 74211). Never packaged into extension DEX.
 */
public class rd extends Dialog {
    public rd(Context context) {
        super(context);
    }
}
