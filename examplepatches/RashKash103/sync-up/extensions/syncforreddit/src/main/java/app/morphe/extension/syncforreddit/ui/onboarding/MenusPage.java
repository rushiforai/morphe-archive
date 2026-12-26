package app.morphe.extension.syncforreddit.ui.onboarding;

import android.view.ViewGroup;

/**
 * Whether Sync's menus rise as sheets or drop down from the button pressed.
 *
 * @noinspection unused
 */
public class MenusPage extends ChoicePage {
    static final String KEY = "sync_up_menus_dropdowns";

    public MenusPage(ViewGroup parent) {
        super(parent);
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "sync_up_ic_menu", "outline_menu_24");
    }

    @Override
    public String getTitle() {
        return "Menus";
    }

    @Override
    String key() {
        return KEY;
    }

    @Override
    boolean isSwitch() {
        return true;
    }

    @Override
    String fallback() {
        return "false";
    }

    @Override
    String pictures() {
        return "sync_up_onboarding_menus_";
    }

    @Override
    String[][] choices() {
        return new String[][]{
                {"false", "Sheets", "Menus rise from the bottom of the screen as sheets, as Sync "
                        + "has always drawn them."},
                {"true", "Dropdowns", "Menus drop down from the button pressed: the sorts, "
                        + "Change view, a post's or a comment's menu, and the rest."},
        };
    }
}
