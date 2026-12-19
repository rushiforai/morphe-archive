package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.List;

import app.larptok.extension.videolarp.Counts;
import app.larptok.extension.videolarp.Larp;
import app.larptok.extension.videolarp.LarpStore;

/** The Video Larp mod in the Hub: on/off, and every larped video. */
final class VideoLarpPage extends HubPage {
    static final String TITLE = "Video Larp";
    private static final String[] SHORT = {"Likes", "Komm.", "Gesp.", "Shares"};

    private LinearLayout videos;

    VideoLarpPage(LarptokHubActivity activity, Ui ui) {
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
        list.addView(ui.switchRow("Video Larp", "Gelarpte Zahlen und Captions anzeigen",
                LarpStore.enabled(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton button, boolean on) {
                        LarpStore.setEnabled(on);
                    }
                }));
        list.addView(ui.paragraph("Bei einem Video auf „Teilen“ tippen und unten in der Reihe „Larp“ "
                + "wählen. Nach dem Speichern zeigt TikTok die neuen Werte sofort."));
        list.addView(ui.sectionHeader("Gelarpte Videos"));
        videos = new LinearLayout(activity);
        videos.setOrientation(LinearLayout.VERTICAL);
        list.addView(videos);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    @Override
    void onResume() {
        fill();
    }

    private void fill() {
        if (videos == null) return;
        videos.removeAllViews();
        List<Larp> all = LarpStore.all();
        if (all.isEmpty()) {
            videos.addView(ui.paragraph("Noch keine Videos gelarpt."));
            return;
        }
        for (final Larp larp : all) {
            String title = larp.author != null ? larp.author : Tr.t("Video ") + larp.aid;
            videos.addView(ui.row(title, summary(larp), new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Bundle extras = new Bundle();
                    extras.putString(LarptokHub.EXTRA_AID, larp.aid);
                    extras.putString(LarptokHub.EXTRA_CAPTION, larp.title);
                    extras.putString(LarptokHub.EXTRA_AUTHOR, larp.author);
                    extras.putLongArray(LarptokHub.EXTRA_REAL, larp.base.clone());
                    LarptokHub.openPage(activity, LarptokHubActivity.PAGE_VIDEO_LARP_EDIT, extras);
                }
            }));
        }
    }

    private static String summary(Larp larp) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < Larp.KINDS; i++) {
            if (larp.value[i] < 0) continue;
            if (text.length() > 0) text.append(" · ");
            text.append(SHORT[i]).append(' ').append(Counts.format(larp.value[i]));
        }
        if (larp.caption != null) {
            if (text.length() > 0) text.append(" · ");
            String caption = larp.caption.replace('\n', ' ');
            text.append('„').append(caption.length() > 40 ? caption.substring(0, 40) + "…" : caption).append('“');
        }
        return text.toString();
    }

    @Override
    View actions() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(12));
        bar.addView(ui.button("Alle zurücksetzen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LarpStore.clear();
                fill();
            }
        }), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }
}
