package app.larptok.extension.hub;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.util.List;

import app.larptok.extension.i18n.Tr;
import app.larptok.extension.tools.SharePins;

/** The pins of TikTok's share sheet: how to pin, and every pin with a tap to remove it. */
final class SharePinsPage extends HubPage {
    static final String TITLE = "Teilen-Pins";

    SharePinsPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        final LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(ui.paragraph("Im Teilen-Menü einen Kontakt („Senden an“), eine App oder eine Aktion "
                + "lange drücken, um sie anzupinnen. Gepinnte Einträge stehen immer ganz vorne, getrennt durch "
                + "ein „|“. Nochmal lange drücken löst den Pin."));
        list.addView(ui.sectionHeader("Gepinnt"));
        List<String[]> pins = SharePins.all();
        if (pins.isEmpty()) {
            list.addView(ui.paragraph("Noch nichts gepinnt."));
        }
        for (final String[] pin : pins) {
            String label = pin[2] == null || pin[2].isEmpty() ? pin[1] : pin[2];
            list.addView(ui.row(label, SharePins.rowName(pin[0]) + " · " + Tr.t("Antippen zum Lösen"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            SharePins.toggle(pin[0], pin[1], pin[2]);
                            activity.recreate();
                        }
                    }));
        }
        if (!pins.isEmpty()) {
            list.addView(ui.button("Alle Pins lösen", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SharePins.clear();
                    Toast.makeText(activity, Tr.t("Alle Pins gelöst"), Toast.LENGTH_SHORT).show();
                    activity.recreate();
                }
            }));
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }
}
