package app.larptok.extension.hub;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.Arrays;

import app.larptok.extension.LarptokSettings;
import app.larptok.extension.custom.Effects;

/** Effects in the Hub: which one, how many particles, how fast. Changes show at once, here too. */
final class EffectsPage extends HubPage {
    static final String TITLE = "Effekte";

    EffectsPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(ui.paragraph("Liegt über der ganzen App, Berührungen gehen durch. Du siehst die "
                + "Auswahl schon hier auf dieser Seite."));

        list.addView(ui.sectionHeader("Effekt"));
        int selected = Math.max(0, Arrays.asList(Effects.TYPES).indexOf(Effects.type()));
        list.addView(ui.choices(Effects.LABELS, selected, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                LarptokSettings.setString(Effects.KEY_TYPE, Effects.TYPES[index]);
                Effects.changed();
            }
        }));

        list.addView(ui.sectionHeader("Menge"));
        list.addView(ui.choices(new String[]{"Wenig", "Mittel", "Viel"}, Effects.amount() - 1, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                LarptokSettings.setInt(Effects.KEY_AMOUNT, index + 1);
                Effects.changed();
            }
        }));

        list.addView(ui.sectionHeader("Tempo"));
        list.addView(ui.slider("Geschwindigkeit", 50, 200, Effects.speed(), "%d %%", new Ui.Slide() {
            @Override
            public void moved(int value) {
                LarptokSettings.setInt(Effects.KEY_SPEED, value);
                Effects.changed();
            }
        }));

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }
}
