package app.hexain99.extension.newx;

import android.app.Activity;

import app.morphe.extension.crimera.settings.SettingsActionHandler;

/** The "Account order" action in Piko Settings. */
@SuppressWarnings("unused")
public final class AccountOrderSettingsAction implements SettingsActionHandler {
    static final String DESCRIPTOR = "Lapp/hexain99/extension/newx/AccountOrderSettingsAction;";

    @Override
    public void run(Activity activity) {
        AccountOrderPatch.showReorderDialog(activity);
    }
}
