package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.larptok.extension.tools.SearchHistoryCleaner;

/** Auto-clear for TikTok's search history: how long a search stays, and "delete now". */
final class SearchHistoryPage extends HubPage {
    static final String TITLE = "Suchverlauf";

    private static final String[] LABELS = {"Aus", "Bei jedem App-Start", "Nach 15 Minuten", "Nach 1 Stunde",
            "Nach 1 Tag", "Nach 7 Tagen"};
    private static final int[] MINUTES = {SearchHistoryCleaner.OFF, SearchHistoryCleaner.APP_START, 15, 60,
            24 * 60, 7 * 24 * 60};

    SearchHistoryPage(LarptokHubActivity activity, Ui ui) {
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
        list.addView(ui.paragraph("Löscht deine Suchen in TikTok automatisch, sobald sie älter sind als hier "
                + "eingestellt. „Bei jedem App-Start“ behält nur die Suchen seit dem letzten Start."));
        list.addView(ui.sectionHeader("Suchen behalten"));
        int current = SearchHistoryCleaner.keepMinutes();
        int selected = 0;
        for (int i = 0; i < MINUTES.length; i++) {
            if (MINUTES[i] == current) selected = i;
        }
        list.addView(ui.choices(LABELS, selected, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                SearchHistoryCleaner.setKeepMinutes(MINUTES[index]);
            }
        }));
        list.addView(ui.sectionHeader("Sofort"));
        list.addView(ui.button("Suchverlauf jetzt löschen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SearchHistoryCleaner.clearNow();
                Toast.makeText(activity, Tr.t("Wird gelöscht, sobald du die Suche öffnest"), Toast.LENGTH_SHORT).show();
            }
        }));
        list.addView(ui.paragraph("Gelöscht wird nur die Kopie auf diesem Handy. Was TikTok auf seinen Servern "
                + "speichert, bleibt; Larptok sendet nichts an TikTok."));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }
}
