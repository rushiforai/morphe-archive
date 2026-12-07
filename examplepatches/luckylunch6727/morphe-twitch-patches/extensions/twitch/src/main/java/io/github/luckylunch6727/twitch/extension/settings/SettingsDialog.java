package io.github.luckylunch6727.twitch.extension.settings;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import io.github.luckylunch6727.twitch.extension.adblock.AdblockConfig;
import io.github.luckylunch6727.twitch.extension.adblock.AdblockLog;
import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

import static io.github.luckylunch6727.twitch.extension.shared.Utils.str;

/**
 * Settings screen built in code, so the patches do not need to add any app resources.
 */
public final class SettingsDialog {
    private SettingsDialog() {
    }

    public static void show(Context context) {
        try {
            Settings.init(context);
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            int padding = Utils.dp(context, 20);
            content.setPadding(padding, Utils.dp(context, 8), padding, Utils.dp(context, 8));

            boolean any = false;
            // Text fields are saved when the dialog closes.
            List<Runnable> onClose = new ArrayList<>();

            if (Features.hideLandscapeChat()) {
                any = true;
                addHeader(content, str("横画面のチャット", "Landscape chat"));
                addSwitch(content, str("横画面でチャットを隠す", "Hide chat in landscape"),
                        str("横に並ぶチャット、重ねて表示するチャット、入力欄、チャットボタンを出しません。縦画面は変わりません。",
                                "Hides column chat, overlaid chat, chat input and the chat button. Portrait is not changed."),
                        Settings.HIDE_LANDSCAPE_CHAT);
            }

            if (Features.danmaku()) {
                any = true;
                addHeader(content, str("弾幕", "Danmaku chat"));
                addSwitch(content, str("弾幕を表示する", "Show danmaku"),
                        str("チャットに匿名で接続し、メッセージを右から左へ流します。",
                                "Connects to chat anonymously and scrolls messages from right to left."),
                        Settings.DANMAKU_ENABLED);
                addSwitch(content, str("縦画面でも流す", "Also in portrait"), null, Settings.DANMAKU_IN_PORTRAIT);
                addSlider(content, str("文字サイズ", "Text size"), "sp", Settings.DANMAKU_TEXT_SIZE_SP);
                addSlider(content, str("速度", "Speed"), "%", Settings.DANMAKU_SPEED_PERCENT);
                addSlider(content, str("不透明度", "Opacity"), "%", Settings.DANMAKU_OPACITY_PERCENT);
                addChoice(content, str("表示領域", "Area"), Settings.DANMAKU_AREA, new String[]{
                        str("全体", "Whole player"),
                        str("上半分", "Top half"),
                        str("上1/3", "Top third"),
                });
                addSlider(content, str("最大同時表示数", "Max messages on screen"), "", Settings.DANMAKU_MAX_COUNT);
            }

            if (Features.spoilerProtection()) {
                any = true;
                addHeader(content, str("ネタバレ防止", "Spoiler protection"));
                addDescription(content, str("映像が生放送より遅れていると、チャットが先の展開を伝えてしまいます。チャットは遅らせずに、映像の遅れを減らします。",
                        "When the video is behind live, chat tells what is about to happen. Chat is never delayed; the video delay is reduced instead."));
                addSwitch(content, str("遅れたら少し速く再生して追いつく", "Catch up when behind"),
                        str("映像の遅れが目標を超えると少し速く再生し、追いついたら通常の速度に戻します。読み込み済みの映像が少ないときは速くしません。",
                                "Plays a little faster while the video is behind the target, then returns to normal speed. Does not speed up when little video is loaded."),
                        Settings.LATENCY_CATCH_UP);
                addSlider(content, str("目標の遅れ", "Target delay"), str("秒", "s"), Settings.LATENCY_TARGET_SECONDS);
                addSlider(content, str("追いつくときの速度", "Catch-up speed"), "%", Settings.LATENCY_SPEED_PERCENT);
                addSwitch(content, str("遅れをバッジで表示する", "Show delay badge"),
                        str("映像の左上に、生放送からの遅れを秒数で表示します。", "Shows how far behind live the video is, at the top left of the video."),
                        Settings.LATENCY_BADGE);
                if (Features.danmaku()) {
                    addSwitch(content, str("遅れが大きい間は弾幕を止める", "Pause danmaku while far behind"),
                            str("遅れが下の秒数を超えている間は、新しいコメントを流しません。", "Shows no new messages while the delay is above the value below."),
                            Settings.DANMAKU_PAUSE_ON_LATENCY);
                    addSlider(content, str("弾幕を止める遅れ", "Pause danmaku above"), str("秒", "s"), Settings.DANMAKU_PAUSE_LATENCY_SECONDS);
                }
            }

            if (Features.adblock()) {
                any = true;
                addAdblockSection(content, onClose);
            }

            if (!any) {
                addDescription(content, str("このパッチ集の機能が1つも適用されていません。",
                        "No feature of this patch bundle is applied."));
            }

            ScrollView scroll = new ScrollView(context);
            scroll.addView(content);

            new AlertDialog.Builder(context)
                    .setTitle(str("Morphe Twitch パッチ", "Morphe Twitch patches"))
                    .setView(scroll)
                    .setPositiveButton(str("閉じる", "Close"), null)
                    .setOnDismissListener(dialog -> {
                        for (Runnable runnable : onClose) {
                            try {
                                runnable.run();
                            } catch (Throwable t) {
                                Logger.e("Could not save a setting", t);
                            }
                        }
                    })
                    .show();
        } catch (Throwable t) {
            Logger.e("Could not show settings", t);
        }
    }

    private static void addAdblockSection(LinearLayout content, List<Runnable> onClose) {
        addHeader(content, str("広告ブロック", "Ad blocking"));
        addSwitch(content, str("動画広告をブロックする", "Block video ads"),
                str("配信の再生リストから広告を取り除きます。広告が始まると、広告のない再生リストに切り替えます。",
                        "Removes ads from the playlists of streams. When ads start, switches to a playlist without ads."),
                Settings.ADBLOCK_ENABLED);

        addSwitch(content, str("段階1: プロキシ", "Stage 1: proxy"),
                str("最初の再生リストをプロキシ経由で取得します。プロキシが未設定なら何もしません。",
                        "Loads the first playlist through a proxy. Does nothing without a proxy."),
                Settings.ADBLOCK_STAGE_PROXY);
        addChoice(content, str("プロキシの種類", "Proxy type"), Settings.ADBLOCK_PROXY_TYPE, new String[]{
                str("URLテンプレート", "URL template"),
                str("HTTPプロキシ", "HTTP proxy"),
        }, true);
        addTextField(content, str("プロキシ", "Proxy"),
                str("URLテンプレートは $channel をチャンネル名に置き換えます (例: https://example.com/playlist/$channel.m3u8)。"
                                + "HTTPプロキシは host:port の形式です。プロキシの運営者には視聴しているチャンネルが分かります。",
                        "A URL template has $channel replaced by the channel name (e.g. https://example.com/playlist/$channel.m3u8). "
                                + "An HTTP proxy is host:port. The proxy operator can see which channel you watch."),
                Settings.ADBLOCK_PROXY.get(), InputType.TYPE_TEXT_VARIATION_URI,
                value -> Settings.ADBLOCK_PROXY.set(value.trim()), onClose);

        addSwitch(content, str("段階2: 広告のない再生リスト", "Stage 2: playlist without ads"),
                str("広告の間だけ、別のプレイヤー種別で取得した再生リストを使います。",
                        "During ads, uses a playlist loaded as another player type."),
                Settings.ADBLOCK_STAGE_BACKUP);
        addSwitch(content, str("段階3: 広告部分を取り除く", "Stage 3: remove ad segments"),
                str("それでも残った広告部分を取り除きます。広告の間は映像が止まることがあります。",
                        "Removes the ad segments that are still there. The video may pause during ads."),
                Settings.ADBLOCK_STAGE_STRIP);
        addChoice(content, str("広告の間の画質", "Quality during ads"), Settings.ADBLOCK_DURING_ADS, new String[]{
                str("同じ画質", "Same quality"),
                str("低画質 (切り替えが速い)", "Low quality (faster to switch)"),
        }, true);
        addSwitch(content, str("広告の通信をブロックする", "Block ad requests"),
                str("広告サーバー (edge.ads.twitch.tv) への通信を止めます。変更はアプリの再起動後に反映されます。",
                        "Stops requests to the ad server (edge.ads.twitch.tv). Takes effect after restarting the app."),
                Settings.ADBLOCK_BLOCK_AD_REQUESTS);

        String oldConfigUrl = Settings.ADBLOCK_CONFIG_URL.get();
        addTextField(content, str("リモート設定のURL", "Remote config URL"),
                str("広告の検出方法などを、パッチを作り直さずに更新するための設定ファイルです。空にすると既定のURLに戻ります。",
                        "Config file that updates how ads are found without a new patch. Empty restores the default URL."),
                oldConfigUrl, InputType.TYPE_TEXT_VARIATION_URI, value -> {
                    String url = value.trim();
                    if (url.isEmpty()) url = Settings.DEFAULT_ADBLOCK_CONFIG_URL;
                    if (url.equals(oldConfigUrl)) return;
                    Settings.ADBLOCK_CONFIG_URL.set(url);
                    AdblockConfig.reset();
                    refreshConfigInBackground();
                }, onClose);

        LinearLayout buttons = new LinearLayout(content.getContext());
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        addButton(buttons, str("デバッグログ", "Debug log"), view -> showLog(view.getContext()));
        addButton(buttons, str("設定を今すぐ更新", "Update config now"), view -> {
            refreshConfigInBackground();
            Toast.makeText(view.getContext(), str("更新しています。結果はデバッグログで確認できます。",
                    "Updating. See the debug log for the result."), Toast.LENGTH_SHORT).show();
        });
        content.addView(buttons, matchWidth());
        addDescription(content, str("デバッグログには回数とエラーの種類だけを記録します。通信の内容や個人情報は記録しません。",
                "The debug log records only counts and error types, never request contents or personal data."));
    }

    private static void refreshConfigInBackground() {
        Thread thread = new Thread(AdblockConfig::refresh, "MorpheTwitch-Config");
        thread.setDaemon(true);
        thread.start();
    }

    private static void showLog(Context context) {
        try {
            TextView text = new TextView(context);
            text.setText(AdblockLog.dump());
            text.setTextIsSelectable(true);
            text.setTypeface(Typeface.MONOSPACE);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            int padding = Utils.dp(context, 16);
            text.setPadding(padding, padding, padding, padding);
            ScrollView scroll = new ScrollView(context);
            scroll.addView(text);

            new AlertDialog.Builder(context)
                    .setTitle(str("広告ブロックのデバッグログ", "Ad blocking debug log"))
                    .setView(scroll)
                    .setPositiveButton(str("コピー", "Copy"), (dialog, which) -> {
                        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText("Morphe Twitch adblock log", AdblockLog.dump()));
                            Toast.makeText(context, str("コピーしました", "Copied"), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton(str("消去", "Clear"), (dialog, which) -> AdblockLog.clear())
                    .setNegativeButton(str("閉じる", "Close"), null)
                    .show();
        } catch (Throwable t) {
            Logger.e("Could not show the debug log", t);
        }
    }

    private interface TextSaver {
        void save(String value);
    }

    private static void addTextField(LinearLayout parent, String title, String description, String value,
                                     int variation, TextSaver saver, List<Runnable> onClose) {
        Context context = parent.getContext();
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(0, Utils.dp(context, 8), 0, 0);
        parent.addView(label);

        EditText field = new EditText(context);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | variation);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        field.setText(value);
        parent.addView(field, matchWidth());
        onClose.add(() -> saver.save(field.getText().toString()));
        if (description != null) addDescription(parent, description);
    }

    private static void addButton(LinearLayout parent, String text, View.OnClickListener listener) {
        Button button = new Button(parent.getContext());
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        parent.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private static void addHeader(LinearLayout parent, String text) {
        Context context = parent.getContext();
        TextView header = new TextView(context);
        header.setText(text);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.setPadding(0, Utils.dp(context, 16), 0, Utils.dp(context, 4));
        parent.addView(header);
    }

    private static void addDescription(LinearLayout parent, String text) {
        Context context = parent.getContext();
        TextView description = new TextView(context);
        description.setText(text);
        description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        description.setAlpha(0.7f);
        description.setPadding(0, 0, 0, Utils.dp(context, 8));
        parent.addView(description);
    }

    private static void addSwitch(LinearLayout parent, String title, String description,
                                  Settings.BooleanSetting setting) {
        Context context = parent.getContext();
        Switch toggle = new Switch(context);
        toggle.setText(title);
        toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        toggle.setMinHeight(Utils.dp(context, 48));
        toggle.setChecked(setting.get());
        toggle.setOnCheckedChangeListener((button, checked) -> setting.set(checked));
        parent.addView(toggle, matchWidth());
        if (description != null) addDescription(parent, description);
    }

    private static void addSlider(LinearLayout parent, String title, String unit, Settings.IntSetting setting) {
        Context context = parent.getContext();
        TextView label = new TextView(context);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(0, Utils.dp(context, 8), 0, 0);
        label.setText(title + ": " + setting.get() + unit);
        parent.addView(label);

        SeekBar bar = new SeekBar(context);
        bar.setMax(setting.max - setting.min);
        bar.setProgress(setting.get() - setting.min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                label.setText(title + ": " + (progress + setting.min) + unit);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                setting.set(seekBar.getProgress() + setting.min);
            }
        });
        parent.addView(bar, matchWidth());
    }

    private static void addChoice(LinearLayout parent, String title, Settings.IntSetting setting, String[] labels) {
        addChoice(parent, title, setting, labels, false);
    }

    private static void addChoice(LinearLayout parent, String title, Settings.IntSetting setting, String[] labels,
                                  boolean vertical) {
        Context context = parent.getContext();
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(0, Utils.dp(context, 8), 0, 0);
        parent.addView(label);

        RadioGroup group = new RadioGroup(context);
        group.setOrientation(vertical ? RadioGroup.VERTICAL : RadioGroup.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            RadioButton button = new RadioButton(context);
            button.setId(View.generateViewId());
            button.setText(labels[i]);
            button.setTag(i);
            group.addView(button);
            if (setting.get() == i) button.setChecked(true);
        }
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            View checked = radioGroup.findViewById(checkedId);
            if (checked != null && checked.getTag() instanceof Integer) {
                setting.set((Integer) checked.getTag());
            }
        });
        parent.addView(group, matchWidth());
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
