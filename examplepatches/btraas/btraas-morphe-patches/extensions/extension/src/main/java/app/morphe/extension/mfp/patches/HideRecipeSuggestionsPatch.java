package app.morphe.extension.mfp.patches;

import app.morphe.extension.mfp.settings.Settings;

@SuppressWarnings("unused")
public final class HideRecipeSuggestionsPatch {

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point. Called at the start of recipe suggestion composables.
     *
     * @return If the suggestion should not be shown.
     */
    public static boolean hideRecipeSuggestion() {
        try {
            return Settings.HIDE_RECIPE_SUGGESTIONS.get();
        } catch (Exception ex) {
            return false;
        }
    }
}
