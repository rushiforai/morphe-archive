package app.morphe.extension.swiftkey;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.IOException;
import java.security.GeneralSecurityException;

/** Private activity, reached from SwiftKey settings, that pairs the keyboard with the Mac. */
public final class MacClipboardSettingsActivity extends Activity {
    private boolean dark;
    private int textColor;
    private int mutedColor;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        textColor = dark ? Color.rgb(237, 242, 245) : Color.rgb(26, 37, 44);
        mutedColor = dark ? Color.rgb(167, 182, 191) : Color.rgb(88, 106, 116);
        buildScreen();
        testConnection();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String label, int size, boolean strong) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(textColor);
        if (strong) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(8), 0, dp(8));
        return view;
    }

    private Button button(String label, View.OnClickListener click) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setMinHeight(dp(48));
        button.setOnClickListener(click);
        return button;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(dark ? Color.rgb(16, 24, 31) : Color.WHITE);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(dp(20) + insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                dp(20) + insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = button("‹", view -> finish());
        back.setContentDescription(I18n.tr("Назад", "Back", "Atrás"));
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        header.addView(text(I18n.tr("Буфер обмена с Mac", "Mac clipboard", "Portapapeles con el Mac"), 21, true), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        TextView intro = text(I18n.tr(
            "Текст, скопированный на этом телефоне, появится на вашем Mac. Текст, скопированный на Mac, готов к вставке сюда, когда откроется клавиатура. "
                + "Элементы, помеченные Android как конфиденциальные (например, пароли из менеджера паролей), остаются на телефоне. "
                + "Работает в одной Wi-Fi-сети или через Tailscale.",
            "Text copied on this phone appears on your Mac. Text copied on the Mac is ready to paste here when the keyboard opens. "
                + "Items Android marks as sensitive (such as passwords from a password manager) stay on the phone. "
                + "Works on the same Wi-Fi network or over Tailscale.",
            "Lo que copies en este móvil aparecerá en tu Mac. Lo que copies en el Mac estará listo para pegarlo aquí al abrir el teclado. "
                + "Lo que Android marca como confidencial (por ejemplo, las contraseñas de un gestor de contraseñas) se queda en el móvil. "
                + "Funciona en la misma red wifi o a través de Tailscale."), 15, false);
        intro.setTextColor(mutedColor);
        body.addView(intro);
        status = text("", 16, true);
        body.addView(status);
        body.addView(button(I18n.tr("Вставить код сопряжения", "Paste pairing code", "Pegar código de emparejamiento"), view -> pasteCode()));
        body.addView(button(I18n.tr("Проверить соединение", "Test connection", "Probar conexión"), view -> testConnection()));
        body.addView(button(I18n.tr("Отключить", "Disconnect", "Desconectar"), view -> new AlertDialog.Builder(this)
            .setTitle(I18n.tr("Отключить Mac?", "Disconnect the Mac?", "¿Desconectar el Mac?"))
            .setMessage(I18n.tr("Копирование перестанет синхронизироваться, пока вы снова не вставите код сопряжения.",
                "Copied text stops syncing until you paste a pairing code again.",
                "Lo que copies dejará de sincronizarse hasta que vuelvas a pegar un código de emparejamiento."))
            .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
            .setPositiveButton(I18n.tr("Отключить", "Disconnect", "Desconectar"), (dialog, which) -> unpair())
            .show()));
        TextView help = text(I18n.tr(
            "Чтобы выполнить сопряжение, откройте QR-код сопряжения на Mac, отсканируйте его камерой телефона, "
                + "скопируйте текст и нажмите «Вставить код сопряжения». Телефон удалит код из буфера обмена "
                + "после сопряжения. Удалите его также из истории буфера SwiftKey.",
            "To pair, open the pairing QR code on the Mac, scan it with the phone camera, "
                + "copy the text and tap “Paste pairing code”. The phone removes the code from the clipboard "
                + "after pairing. Remove it from the SwiftKey clipboard history too.",
            "Para emparejar, abre el código QR de emparejamiento en el Mac, escanéalo con la cámara del móvil, "
                + "copia el texto y pulsa «Pegar código de emparejamiento». El móvil borra el código del portapapeles "
                + "después de emparejar. Bórralo también del historial del portapapeles de SwiftKey."), 14, false);
        help.setTextColor(mutedColor);
        body.addView(help);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        root.requestApplyInsets();
    }

    private void pasteCode() {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        ClipData clip = clipboard.getPrimaryClip();
        CharSequence code = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).getText();
        try {
            MacClipboardPairing.parse(code == null ? null : code.toString()).save(this);
        } catch (IllegalArgumentException error) {
            status.setText(error.getMessage());
            return;
        } catch (IOException | GeneralSecurityException error) {
            status.setText(I18n.tr("Не удалось сохранить сопряжение на телефоне.", "Could not save the pairing on the phone.", "No se pudo guardar el emparejamiento en el móvil."));
            return;
        }
        // The code holds the Mac password. Remove it from the clipboard now that it is stored.
        if (Build.VERSION.SDK_INT >= 28) clipboard.clearPrimaryClip();
        MacClipboardSync.reload();
        testConnection();
    }

    private void unpair() {
        MacClipboardPairing.clear(this);
        MacClipboardSync.reload();
        status.setText(I18n.tr("Не сопряжено.", "Not paired.", "Sin emparejar."));
    }

    private void testConnection() {
        status.setText(I18n.tr("Подключение к Mac…", "Connecting to the Mac…", "Conectando con el Mac…"));
        new Thread(() -> {
            String result;
            try {
                MacClipboardPairing pairing = MacClipboardPairing.load(this);
                if (pairing == null) {
                    result = I18n.tr("Не сопряжено.", "Not paired.", "Sin emparejar.");
                } else {
                    MacClipboardClient client = new MacClipboardClient(pairing);
                    client.fetch();
                    result = I18n.tr("Подключено к Mac по адресу ", "Connected to the Mac at ", "Conectado al Mac en ") + client.currentHost() + ".";
                }
            } catch (IOException | GeneralSecurityException error) {
                result = I18n.tr("Не удалось связаться с Mac: ", "Could not reach the Mac: ", "No se pudo conectar con el Mac: ") + error.getMessage()
                    + I18n.tr(". Проверьте, что Mac не в спящем режиме и подключён к той же сети Wi-Fi или что включён Tailscale.",
                    ". Check that the Mac is awake and on the same Wi-Fi, or that Tailscale is on.",
                    ". Comprueba que el Mac no esté en reposo y esté en la misma red wifi, o que Tailscale esté activado.");
            }
            String message = result;
            runOnUiThread(() -> status.setText(message));
        }, "mac-clipboard-test").start();
    }
}
