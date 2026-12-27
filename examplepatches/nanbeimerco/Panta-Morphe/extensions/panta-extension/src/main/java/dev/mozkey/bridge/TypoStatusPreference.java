package dev.mozkey.bridge;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.AttributeSet;
import androidx.preference.Preference;
import java.lang.reflect.Field;

/**
 * The row under the typo correction's switch on Gboard's auto-correction screen
 * (MozkeySettingsResourcePatch): whether the model it needs is on the phone. Gboard downloads
 * it by itself, when Google offers it. Read each time the screen is opened.
 *
 * Gboard's Preference has its methods renamed: nothing of it is called or overridden here, and
 * the summary is found by what the XML put in it (any new method here could override one).
 */
public final class TypoStatusPreference extends Preference {
    private static final String MISSING =
        "まだダウンロードされていません。オンにしても打ち間違いは直りません。"
            + "ネットにつないで日本語入力をしばらく使うと、Gboardが自動でダウンロードします。"
            + "端末によっては配信されないこともあります。";
    private static final String SIMPLE =
        "「日本語入力」の入力方式が「シンプル」の間は、この機能は使われません。";
    private static final String OFFLINE =
        "ダウンロードされていません。オフラインモードのPantaではダウンロードできないため、"
            + "オンにしても打ち間違いは直りません。";

    public TypoStatusPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            StockEngine.storeDefaults(context);  // before the slider below reads them
            String inXml = attrs.getAttributeValue("http://schemas.android.com/apk/res/android", "summary");
            String text = InputMode.simple() ? SIMPLE : StockEngine.downloaded(context) ? "ダウンロード済み"
                : context.checkSelfPermission(android.Manifest.permission.INTERNET)
                    == PackageManager.PERMISSION_GRANTED ? MISSING : OFFLINE;
            for (Field f : Preference.class.getDeclaredFields()) {
                if (f.getType() != CharSequence.class) continue;
                f.setAccessible(true);
                Object v = f.get(this);
                if (v != null && v.toString().equals(inXml)) f.set(this, text);
            }
        } catch (Throwable t) {
            MozkeyBridge.trace("typo status: " + t);
        }
    }
}
