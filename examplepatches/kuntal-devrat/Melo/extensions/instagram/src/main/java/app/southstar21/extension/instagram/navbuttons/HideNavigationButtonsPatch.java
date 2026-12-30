package app.southstar21.extension.instagram.navbuttons;

import app.morphe.extension.instagram.utils.Pref;

/** Boundary bridge so unmodified southstar21 NavbarPreview reflects Melo's hidden tabs. */
public final class HideNavigationButtonsPatch {
    private HideNavigationButtonsPatch() {
    }

    public static boolean hides(String tab) {
        if (tab == null) return false;
        switch (tab) {
            case "CLIPS":
                return Pref.hideNavigationReels();
            case "DIRECT":
                return Pref.hideNavigationDirect();
            case "SEARCH":
                return Pref.hideNavigationSearch();
            default:
                return false;
        }
    }
}
