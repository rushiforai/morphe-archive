package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

/** Saves, replaces or deletes the portal login of one account. Nothing is stored unless the owner confirms. */
final class LoginDialog {
    private LoginDialog() { }

    /** @param changed called after the stored login changed */
    static void manage(Activity activity, String account, Runnable changed) {
        if (!CredentialStore.saved(activity, account)) {
            ask(activity, account, changed);
            return;
        }
        boolean usable = CredentialStore.usable(activity, account);
        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
            .setTitle("Wiadomości: zapisane logowanie")
            .setMessage(usable ? "Logowanie do eduvulcan.pl jest zapisane na tym telefonie i służy do odnawiania wygasłej sesji."
                : "Automatyczne logowanie jest wstrzymane. Zaloguj się na eduvulcan.pl w przeglądarce, wykonaj wymagane kroki, a potem " +
                    "zapisz logowanie ponownie.")
            .setNeutralButton("Usuń i wyłącz", (dialog, which) -> {
                try {
                    CredentialStore.clear(activity, account);
                    CredentialStore.decline(activity, account);
                    toast(activity, "Usunięto zapisane logowanie.");
                } catch (Exception ex) {
                    ErrorLog.log("Cannot remove the login", ex);
                    toast(activity, "Nie udało się usunąć logowania.");
                }
                changed.run();
            })
            .setNegativeButton("Zamknij", null)
            .setPositiveButton("Zmień", (dialog, which) -> ask(activity, account, changed))
            .show();
    }

    private static void ask(Activity activity, String account, Runnable changed) {
        int space = (int) (20 * activity.getResources().getDisplayMetrics().density);
        EditText user = field(activity, "Login", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = field(activity, "Hasło", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setSaveEnabled(false);
        LinearLayout fields = new LinearLayout(activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(space, space / 2, space, 0);
        fields.addView(user);
        fields.addView(password);
        AlertDialog dialog = new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
            .setTitle("Wiadomości: zapisz logowanie")
            .setMessage("Wiadomości są pobierane ze strony eduVULCAN. Login i hasło do eduvulcan.pl zostaną zapisane na tym telefonie, " +
                "zaszyfrowane kluczem Android Keystore, i będą wysyłane tylko na https://eduvulcan.pl. Możesz je usunąć, przytrzymując " +
                "ikonę aplikacji i wybierając „Logowanie Wiadomości”.")
            .setView(fields)
            .setNegativeButton("Nie teraz", (shown, which) -> {
                if (!CredentialStore.saved(activity, account)) CredentialStore.decline(activity, account);
            })
            .setPositiveButton("Zapisz", (shown, which) -> {
                String name = user.getText().toString().trim();
                String secret = password.getText().toString();
                password.setText("");
                if (name.isEmpty() || secret.isEmpty()) {
                    toast(activity, "Nie zapisano: podaj login i hasło.");
                    return;
                }
                try {
                    CredentialStore.save(activity, account, name, secret);
                    toast(activity, "Zapisano. Odśwież Wiadomości.");
                } catch (Exception ex) {
                    ErrorLog.log("Cannot save the login", ex);
                    toast(activity, "Nie zapisano: szyfrowanie niedostępne.");
                }
                changed.run();
            })
            .create();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
    }

    private static EditText field(Activity activity, String hint, int variation) {
        EditText field = new EditText(activity);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | variation);
        return field;
    }

    private static void toast(Activity activity, String text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }
}
