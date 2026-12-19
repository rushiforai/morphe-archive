package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.util.List;

import app.larptok.extension.LarptokSettings;
import app.larptok.extension.badge.FakeVerifiedBadge;
import app.larptok.extension.badge.VerifiedAccounts;

/** Larp Verified in the Hub: your own badge, and every account shown as verified on this phone. */
final class VerifiedPage extends HubPage {
    static final String TITLE = "Larp Verified";

    private LinearLayout accounts;

    VerifiedPage(LarptokHubActivity activity, Ui ui) {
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
        list.addView(ui.switchRow("Mein Account", "Haken bei deinem eigenen Namen, überall in TikTok",
                FakeVerifiedBadge.enabled(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton button, boolean on) {
                        LarptokSettings.set(LarptokSettings.FAKE_VERIFIED, on);
                    }
                }));
        list.addView(ui.paragraph("Andere Accounts: auf ihrem Profil oben rechts auf „Teilen“ tippen und "
                + "„Larp Verified“ wählen. Der Haken erscheint dann überall, wo ihr Name steht: Profil, "
                + "Feed, Kommentare, Suche. Änderungen wirken, sobald TikTok den Namen neu zeichnet; "
                + "spätestens nach einem Neustart."));
        list.addView(ui.sectionHeader("Larp-verifizierte Accounts"));
        accounts = new LinearLayout(activity);
        accounts.setOrientation(LinearLayout.VERTICAL);
        list.addView(accounts);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    @Override
    void onResume() {
        fill();
    }

    private void fill() {
        if (accounts == null) return;
        accounts.removeAllViews();
        List<VerifiedAccounts.Account> all = VerifiedAccounts.all();
        if (all.isEmpty()) {
            accounts.addView(ui.paragraph("Noch keine anderen Accounts."));
            return;
        }
        for (final VerifiedAccounts.Account account : all) {
            String title = account.uniqueId != null && !account.uniqueId.isEmpty() ? "@" + account.uniqueId
                    : (account.nickname != null ? account.nickname : account.uid);
            final String shown = title;
            String subtitle = (account.nickname != null && !account.nickname.isEmpty() ? account.nickname + " · " : "")
                    + "Antippen zum Entfernen";
            accounts.addView(ui.row(title, subtitle, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    VerifiedAccounts.remove(account.uid);
                    Toast.makeText(activity, Tr.f("%s ist nicht mehr Larp Verified", shown), Toast.LENGTH_SHORT).show();
                    fill();
                }
            }));
        }
    }
}
