package app.lowmist.extension.telegramx.suggestions;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;

/**
 * Telegram decides what the app should ask the user, and sends it as a list of suggested actions. The app keeps asking
 * for a birthday until there is one. Everything else in the list is left alone, such as checking the phone number.
 */
public final class HideBirthdaySuggestionPatch implements TdlibInterceptor {

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (update instanceof TdApi.UpdateSuggestedActions actions && Settings.HIDE_BIRTHDAY_SUGGESTION.get()) {
            actions.addedActions = removeBirthday(actions.addedActions);
        }
        return true;
    }

    private static TdApi.SuggestedAction[] removeBirthday(TdApi.SuggestedAction[] actions) {
        List<TdApi.SuggestedAction> remaining = new ArrayList<>(actions.length);
        for (TdApi.SuggestedAction action : actions) {
            if (!(action instanceof TdApi.SuggestedActionSetBirthdate)) remaining.add(action);
        }
        return remaining.toArray(new TdApi.SuggestedAction[0]);
    }
}
