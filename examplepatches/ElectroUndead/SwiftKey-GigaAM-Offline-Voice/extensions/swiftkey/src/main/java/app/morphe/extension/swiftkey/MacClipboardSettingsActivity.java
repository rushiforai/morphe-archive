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
    private TextView statusBadge;

    @Override public void onCreate(Bundle state) {
        dark = ModUiStyle.isDark(this);
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        textColor = ModUiStyle.primaryTextColor(this);
        mutedColor = ModUiStyle.secondaryTextColor(this);
        buildScreen();
        testConnection();
    }

    private int dp(int value) {
        return ModUiStyle.dp(this, value);
    }

    private TextView text(String label, int size, boolean strong) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(textColor);
        if (strong) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private Button button(String label, View.OnClickListener click) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setMinHeight(dp(46));
        button.setOnClickListener(click);
        return button;
    }

    private void updateStatus(String message, String badgeLabel, int badgeTone) {
        status.setText(message);
        if (statusBadge != null) {
            statusBadge.setText(badgeLabel);
            ModUiStyle.styleBadge(statusBadge, this, badgeTone);
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ModUiStyle.pageBgColor(this));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(dp(16) + insets.getSystemWindowInsetLeft(), dp(8) + insets.getSystemWindowInsetTop(),
                dp(16) + insets.getSystemWindowInsetRight(), dp(12) + insets.getSystemWindowInsetBottom());
            return insets;
        });

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(4), 0, dp(10));
        Button back = button("", view -> finish());
        back.setContentDescription(I18n.tr("Назад", "Back", "Atrás"));
        ModUiStyle.styleSecondaryButton(back, this, 12);
        back.setCompoundDrawablesWithIntrinsicBounds(
            ModUiIcons.drawable(this, ModUiIcons.Icon.ARROW_LEFT, 18, textColor), null, null, null);
        back.setPadding(dp(11), 0, dp(11), 0);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        backLp.setMarginEnd(dp(12));
        header.addView(back, backLp);
        TextView headerTitle = text(I18n.tr("Буфер обмена с Mac", "Mac clipboard", "Portapapeles con el Mac"), 20, true);
        header.addView(headerTitle, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        // Status card
        LinearLayout statusCard = ModUiStyle.card(this);
        LinearLayout statusHeader = new LinearLayout(this);
        statusHeader.setGravity(Gravity.CENTER_VERTICAL);
        View laptopBadge = ModUiIcons.badge(this, ModUiIcons.Icon.LAPTOP, ModUiStyle.accentColor(this));
        LinearLayout.LayoutParams badgeIconLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        badgeIconLp.setMarginEnd(dp(10));
        statusHeader.addView(laptopBadge, badgeIconLp);
        TextView statusTitle = text(I18n.tr("Состояние связи", "Connection status", "Estado de conexión"), 15, true);
        statusHeader.addView(statusTitle, new LinearLayout.LayoutParams(0, -2, 1));
        statusBadge = new TextView(this);
        statusBadge.setTextSize(11);
        statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadge.setPadding(dp(8), dp(4), dp(8), dp(4));
        ModUiStyle.styleBadge(statusBadge, this, ModUiStyle.BADGE_NEUTRAL);
        statusBadge.setText(I18n.tr("Проверка…", "Checking…", "Comprobando…"));
        statusHeader.addView(statusBadge);
        statusCard.addView(statusHeader);

        status = text("", 14, false);
        status.setTextColor(mutedColor);
        status.setPadding(0, dp(8), 0, 0);
        statusCard.addView(status);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.bottomMargin = dp(12);
        body.addView(statusCard, cardLp);

        // Actions card
        LinearLayout actionsCard = ModUiStyle.card(this);
        Button btnPaste = button(I18n.tr("Вставить код сопряжения", "Paste pairing code", "Pegar código de emparejamiento"), view -> pasteCode());
        ModUiStyle.stylePrimaryButton(btnPaste, this, 12, ModUiIcons.Icon.PASTE);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, dp(46));
        btnLp.bottomMargin = dp(8);
        actionsCard.addView(btnPaste, btnLp);

        Button btnTest = button(I18n.tr("Проверить соединение", "Test connection", "Probar conexión"), view -> testConnection());
        ModUiStyle.styleSecondaryButton(btnTest, this, 12, ModUiIcons.Icon.SEARCH);
        LinearLayout.LayoutParams btnLp2 = new LinearLayout.LayoutParams(-1, dp(46));
        btnLp2.bottomMargin = dp(8);
        actionsCard.addView(btnTest, btnLp2);

        Button btnDisconnect = button(I18n.tr("Отключить", "Disconnect", "Desconectar"), view -> new AlertDialog.Builder(this)
            .setTitle(I18n.tr("Отключить Mac?", "Disconnect the Mac?", "¿Desconectar el Mac?"))
            .setMessage(I18n.tr("Копирование перестанет синхронизироваться, пока вы снова не вставите код сопряжения.",
                "Copied text stops syncing until you paste a pairing code again.",
                "Lo que copies dejará de sincronizarse hasta que vuelvas a pegar un código de emparejamiento."))
            .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
            .setPositiveButton(I18n.tr("Отключить", "Disconnect", "Desconectar"), (dialog, which) -> unpair())
            .show());
        ModUiStyle.styleDangerButton(btnDisconnect, this, 12, ModUiIcons.Icon.DELETE);
        actionsCard.addView(btnDisconnect, new LinearLayout.LayoutParams(-1, dp(46)));
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-1, -2);
        actionsLp.bottomMargin = dp(12);
        body.addView(actionsCard, actionsLp);

        // Concise help card
        LinearLayout helpCard = ModUiStyle.card(this);
        TextView helpTitle = text(I18n.tr("Как подключить", "How to pair", "Cómo emparejar"), 14, true);
        helpCard.addView(helpTitle);
        TextView help = text(I18n.tr(
            "• Отсканируйте QR-код на Mac, скопируйте текст и нажмите «Вставить код сопряжения».\n"
                + "• Работает в одной Wi-Fi-сети или через Tailscale. Пароли и конфиденциальные данные остаются на телефоне.\n"
                + "• После сопряжения удалите код из истории буфера SwiftKey.",
            "• Scan the pairing QR code on your Mac, copy the text, and tap “Paste pairing code”.\n"
                + "• Works over the same Wi-Fi or Tailscale. Sensitive items (passwords) stay on the phone.\n"
                + "• Remove the code from SwiftKey clipboard history after pairing.",
            "• Escanea el código QR en tu Mac, copia el texto y pulsa «Pegar código de emparejamiento».\n"
                + "• Funciona en la misma red wifi o por Tailscale. Los datos confidenciales se quedan en el móvil.\n"
                + "• Borra el código del historial del portapapeles de SwiftKey tras emparejar."), 13, false);
        help.setTextColor(mutedColor);
        helpCard.addView(help);
        body.addView(helpCard, new LinearLayout.LayoutParams(-1, -2));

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
            updateStatus(error.getMessage(), I18n.tr("Ошибка", "Error", "Error"), ModUiStyle.BADGE_WARN);
            return;
        } catch (IOException | GeneralSecurityException error) {
            updateStatus(
                I18n.tr("Не удалось сохранить сопряжение на телефоне.", "Could not save the pairing on the phone.", "No se pudo guardar el emparejamiento en el móvil."),
                I18n.tr("Ошибка", "Error", "Error"),
                ModUiStyle.BADGE_WARN);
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
        updateStatus(
            I18n.tr("Не сопряжено.", "Not paired.", "Sin emparejar."),
            I18n.tr("Не подключено", "Not paired", "Sin emparejar"),
            ModUiStyle.BADGE_NEUTRAL);
    }

    private void testConnection() {
        updateStatus(
            I18n.tr("Подключение к Mac…", "Connecting to the Mac…", "Conectando con el Mac…"),
            I18n.tr("Проверка…", "Checking…", "Comprobando…"),
            ModUiStyle.BADGE_NEUTRAL);
        new Thread(() -> {
            String result;
            String badge;
            int tone;
            try {
                MacClipboardPairing pairing = MacClipboardPairing.load(this);
                if (pairing == null) {
                    result = I18n.tr("Не сопряжено.", "Not paired.", "Sin emparejar.");
                    badge = I18n.tr("Не подключено", "Not paired", "Sin emparejar");
                    tone = ModUiStyle.BADGE_NEUTRAL;
                } else {
                    MacClipboardClient client = new MacClipboardClient(pairing);
                    client.fetch();
                    result = I18n.tr("Подключено к Mac по адресу ", "Connected to the Mac at ", "Conectado al Mac en ") + client.currentHost() + ".";
                    badge = I18n.tr("Подключено", "Connected", "Conectado");
                    tone = ModUiStyle.BADGE_OK;
                }
            } catch (IOException | GeneralSecurityException error) {
                result = I18n.tr("Не удалось связаться с Mac: ", "Could not reach the Mac: ", "No se pudo conectar con el Mac: ") + error.getMessage()
                    + I18n.tr(". Проверьте, что Mac не в спящем режиме и подключён к той же сети Wi-Fi или что включён Tailscale.",
                    ". Check that the Mac is awake and on the same Wi-Fi, or that Tailscale is on.",
                    ". Comprueba que el Mac no esté en reposo y esté en la misma red wifi, o que Tailscale esté activado.");
                badge = I18n.tr("Нет связи", "Offline", "Sin conexión");
                tone = ModUiStyle.BADGE_WARN;
            }
            String message = result;
            String finalBadge = badge;
            int finalTone = tone;
            runOnUiThread(() -> updateStatus(message, finalBadge, finalTone));
        }, "mac-clipboard-test").start();
    }
}
