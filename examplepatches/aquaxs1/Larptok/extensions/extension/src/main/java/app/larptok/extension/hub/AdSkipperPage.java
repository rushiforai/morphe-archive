package app.larptok.extension.hub;

import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.larptok.extension.LarptokSettings;
import app.larptok.extension.tools.AdSkipper;

/** The ad skipper: one switch and how many ads it took out. */
final class AdSkipperPage extends HubPage {
    static final String TITLE = "Werbe-Skipper";

    AdSkipperPage(LarptokHubActivity activity, Ui ui) {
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
        list.addView(ui.switchRow("Werbung überspringen", "Werbevideos kommen gar nicht erst in den Feed",
                AdSkipper.enabled(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton button, boolean checked) {
                        LarptokSettings.set(AdSkipper.KEY, checked);
                    }
                }));
        list.addView(ui.fact("Seit dem Start übersprungen", String.valueOf(AdSkipper.skipped())));
        list.addView(ui.paragraph("Werbung im „Für dich“- und „Folge ich“-Feed (auch eingeschobene "
                + "Werbung und als Werbung geschaltete Posts) wird entfernt, bevor TikTok sie zeigt. "
                + "Das nächste Video folgt einfach direkt. Gilt für neu geladene Videos."));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }
}
