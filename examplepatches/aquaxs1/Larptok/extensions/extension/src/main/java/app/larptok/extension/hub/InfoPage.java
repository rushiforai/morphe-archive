package app.larptok.extension.hub;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.larptok.extension.LarptokInfo;

/** Versions, copyright and the licence notices Morphe asks to be shown to the user. */
final class InfoPage extends HubPage {
    static final String TITLE = "Info";

    InfoPage(LarptokHubActivity activity, Ui ui) {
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

        list.addView(ui.sectionHeader("Versionen"));
        list.addView(ui.fact("Larptok", LarptokInfo.VERSION));
        list.addView(ui.fact("TikTok", LarptokInfo.tiktokVersion(activity)));
        list.addView(ui.fact("Paket", activity.getPackageName()));
        list.addView(ui.fact("Android", LarptokInfo.androidVersion()));
        list.addView(ui.fact("Gerät", LarptokInfo.device()));

        list.addView(ui.sectionHeader("Credits"));
        list.addView(ui.paragraph(
                "This app uses code from Morphe (github.com/MorpheApp). Larptok ist kein Projekt "
                        + "von Morphe und wird nicht von Morphe herausgegeben."));
        list.addView(ui.paragraph(
                "Hook-Stellen der Tools folgen den TikTok-Patches „Metra“ (icysymmetra/tiktok-patches-for-morphe, "
                        + "mit Teilen aus Hushfeed), Lizenz: GNU GPLv3."));

        list.addView(ui.sectionHeader("Urheberrecht"));
        list.addView(ui.paragraph(
                "Larptok – lokale TikTok-Mods. Lizenz: GNU GPLv3.\n"
                        + "Alle Larptok-Änderungen sind nur auf diesem Gerät sichtbar."));
        list.addView(ui.paragraph(
                "TikTok ist eine Marke von ByteDance. Larptok steht in keiner Verbindung zu "
                        + "TikTok oder ByteDance."));

        list.addView(ui.sectionHeader("Morphe-Lizenzhinweis (GPLv3 §7)"));
        list.addView(ui.paragraph(
                "Portions of this software are provided \"AS IS\" by the Morphe software project. "
                        + "Any express or implied warranties, including the implied warranties of "
                        + "merchantability and fitness for a particular purpose, are disclaimed."));
        list.addView(ui.paragraph(
                "You are prohibited from misrepresenting the origin of the Program, and modified "
                        + "versions of the Program must be identified and marked in reasonable ways as "
                        + "different from the original version so as not to cause confusion regarding "
                        + "their origin."));
        list.addView(ui.paragraph(
                "This License does not grant any rights or permission under trademark law to use "
                        + "the name \"Morphe\" or any of the Program's trade names, trademarks, service "
                        + "marks, or logos."));

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }
}
