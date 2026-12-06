package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

/** Carries an intentional device-registration pause through the original budget loader. */
public final class DeviceRegistrationUi {
    private static final String LOADER = "cb.registration.loader";
    private static final String ATTEMPT = "cb.registration.attempt";
    private static final String RETRIED = "cb.registration.retried";
    private static final String RECOVERED = "cb.registration.recovered";
    private static final String CONFIRMED = "openConfirmed:";
    private static final String PICKER = "com.youneedabudget.ynab.app.cloud.budgetpicker.BudgetPickerActivity";

    private DeviceRegistrationUi() { }

    static final class ChoiceRequired extends IllegalStateException {
        final Intent choice;

        ChoiceRequired(Intent choice) {
            super("DEVICE_REGISTRATION_CHOICE_REQUIRED");
            this.choice = choice;
        }
    }

    public static boolean loadFailed(Activity activity, Exception failure) {
        Throwable cause = failure;
        for (int depth = 0; cause != null && depth < 8; depth++, cause = cause.getCause()) {
            if (cause instanceof ChoiceRequired) {
                Intent choice = ((ChoiceRequired) cause).choice;
                choice.putExtra(LOADER, new Intent(activity.getIntent()).setFlags(0));
                activity.startActivity(choice);
                activity.finish();
                return true;
            }
            if (cause.getCause() == cause) break;
        }
        Intent load = activity.getIntent();
        String attempt = load.getStringExtra(ATTEMPT);
        if (attempt == null) return false;
        String letter = confirmed(activity, attempt);
        if (letter != null && !load.getBooleanExtra(RETRIED, false)) {
            // A confirmed registration does not need to be written again. Retry the load at most once.
            start(activity, new Intent(load).putExtra(RETRIED, true));
            return true;
        }
        String title = letter == null ? PlusLang.tr("Budget could not be opened", "Nie udało się otworzyć budżetu")
            : PlusLang.tr("Letter " + letter + " is registered", "Litera " + letter + " jest zarejestrowana");
        String message = letter == null
            ? PlusLang.tr("Open the budget again to continue with your saved choice.", "Otwórz budżet ponownie, aby kontynuować z zapisanym wyborem.")
            : PlusLang.tr("Your letter was saved. The budget could not finish loading.", "Litera została zapisana. Budżet nie otworzył się do końca.");
        new PlusTheme.Alert(activity).setTitle(title).setMessage(message)
            .setNegativeButton(PlusLang.tr("Budget list", "Lista budżetów"), (dialog, which) -> showList(activity))
            .setOnCancelListener(dialog -> showList(activity))
            .setPositiveButton(PlusLang.tr("Open budget", "Otwórz budżet"), (dialog, which) ->
                start(activity, new Intent(load).putExtra(RETRIED, true)))
            .show();
        return true;
    }

    static boolean resume(Activity activity, String attempt) {
        Intent load = activity.getIntent().getParcelableExtra(LOADER);
        if (load == null) return false;
        start(activity, load.putExtra(ATTEMPT, attempt));
        return true;
    }

    static boolean managed(Activity activity) { return activity.getIntent().hasExtra(LOADER); }

    static void cancel(Activity activity) {
        if (managed(activity)) showList(activity);
        else activity.finish();
    }

    static void showList(Activity activity) {
        String attempt = activity.getIntent().getStringExtra(ATTEMPT);
        if (attempt != null) prefs(activity).edit().remove(confirmationKey(attempt)).apply();
        start(activity, new Intent().setClassName(activity, PICKER));
    }

    private static void start(Activity activity, Intent intent) {
        activity.startActivity(intent.setFlags(0));
        activity.finish();
    }

    static String confirmationKey(String attempt) { return CONFIRMED + attempt; }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(WritePolicy.DEVICE_TAKEOVER_PREFS, Context.MODE_PRIVATE);
    }

    private static String confirmed(Context context, String attempt) {
        return prefs(context).getString(confirmationKey(attempt), null);
    }

    public static void testAfterRegistration(Context context) throws java.io.IOException {
        if (!PlusEdition.TEST_ONLY) return;
        for (String key : prefs(context).getAll().keySet()) {
            if (key.startsWith(CONFIRMED)) {
                WriteFault.hit("takeover_after_registration");
                return;
            }
        }
    }

    public static Bundle loadCompleted(Activity activity) {
        String attempt = activity.getIntent().getStringExtra(ATTEMPT);
        if (attempt == null) return null;
        String letter = confirmed(activity, attempt);
        if (letter == null) return null;
        prefs(activity).edit().remove(confirmationKey(attempt)).apply();
        Bundle extras = new Bundle();
        extras.putString(RECOVERED, letter);
        return extras;
    }

    public static void showRecovered(Activity activity) {
        String letter = activity.getIntent().getStringExtra(RECOVERED);
        if (letter == null) return;
        activity.getIntent().removeExtra(RECOVERED);
        new PlusTheme.Alert(activity)
            .setTitle(PlusLang.tr("Letter " + letter + " recovered", "Odzyskano literę " + letter))
            .setMessage(PlusLang.tr("This phone now syncs this budget using " + letter + ".",
                "Ten telefon synchronizuje teraz ten budżet jako " + letter + "."))
            .setPositiveButton("OK", null).show();
    }
}
