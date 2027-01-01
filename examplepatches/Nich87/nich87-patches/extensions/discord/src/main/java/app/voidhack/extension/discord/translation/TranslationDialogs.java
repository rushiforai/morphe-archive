package app.voidhack.extension.discord.translation;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import static app.voidhack.extension.discord.translation.TranslationClient.AUTO;
import static app.voidhack.extension.discord.translation.TranslationClient.LANGUAGES;

final class TranslationDialogs {
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(2, 2, 30, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(4), runnable -> new Thread(runnable, "Discord message translation"));

    static {
        WORKER.allowCoreThreadTimeOut(true);
    }

    private final Activity activity;
    private final TranslationPreferences preferences;
    private final Locale locale;

    TranslationDialogs(Activity activity) {
        this.activity = activity;
        preferences = new TranslationPreferences(activity);
        locale = preferences.locale();
    }

    void showMessage(String text) {
        showResult(text, preferences.source(), preferences.target(), false);
    }

    private void showSettings() {
        if (!canShow()) return;
        TranslationSheet sheet = sheet(word("Translation settings", "翻訳設定"));
        TranslationClient.Provider provider = preferences.provider();
        LinearLayout languages = group(sheet);
        setting(sheet, languages, word("Provider", "プロバイダ"), provider.name, () -> {
            TranslationClient.Provider[] providers = TranslationClient.Provider.values();
            List<String> labels = new ArrayList<>(providers.length);
            for (TranslationClient.Provider choice : providers) labels.add(choice.name);
            choose(word("Provider", "プロバイダ"), labels, provider.ordinal(),
                    index -> preferences.setProvider(providers[index]), this::showSettings);
        });
        setting(sheet, languages, word("Source language", "翻訳元の言語"), languageName(preferences.source()),
                () -> chooseLanguage(true, preferences.source(), preferences::setSource, this::showSettings));
        setting(sheet, languages, word("Default target language", "既定の翻訳先"), languageName(preferences.target()),
                () -> chooseLanguage(false, preferences.target(), preferences::setTarget, this::showSettings));

        TextView connectionTitle = sheet.label(word("Connection", "接続"), 14, sheet.muted, true);
        connectionTitle.setPadding(0, sheet.dp(16), 0, sheet.dp(8));
        sheet.content.addView(connectionTitle);
        LinearLayout connection = group(sheet);
        if (provider == TranslationClient.Provider.DEEPL) {
            setting(sheet, connection, word("DeepL API plan", "DeepL API プラン"), preferences.deepLPro() ? "Pro" : "Free",
                    () -> choose(word("DeepL API plan", "DeepL API プラン"), Arrays.asList("Free", "Pro"),
                            preferences.deepLPro() ? 1 : 0, index -> preferences.setDeepLPro(index == 1), this::showSettings));
        } else if (provider == TranslationClient.Provider.LIBRE) {
            setting(sheet, connection, word("Server URL", "サーバー URL"), preferences.server().isEmpty()
                    ? word("Not configured", "未設定") : preferences.server(), this::editServer);
        }
        String keyStatus = preferences.hasApiKey(provider) ? word("Saved", "保存済み")
                : provider == TranslationClient.Provider.LIBRE ? word("Optional", "任意") : word("Required", "必須");
        setting(sheet, connection, word("API key", "API キー"), keyStatus, () -> editKey(provider));
        setting(sheet, connection, word("Test connection", "接続をテスト"), null, this::testConnection);
        TextView notice = sheet.label(word("The selected provider receives the message text when you translate it.",
                "翻訳時は、選択したプロバイダにメッセージ本文が送信されます。"), 14, sheet.muted, false);
        notice.setPadding(0, sheet.dp(12), 0, 0);
        sheet.content.addView(notice);
        sheet.show();
    }

    private void testConnection() {
        String target = preferences.target();
        if ("en".equals(target)) {
            showResult("Bonjour ! Ceci est un test de traduction.", "fr", target, true);
        } else {
            showResult("Hello! This is a translation test.", "en", target, true);
        }
    }

    private void showResult(String text, String source, String target, boolean test) {
        if (!canShow()) return;
        TranslationSheet sheet = sheet(test ? word("Connection test", "接続テスト") : word("Translation", "翻訳"));
        TextView status = sheet.label(preferences.provider().name + " · " + languageName(source) + " → " + languageName(target),
                14, sheet.muted, false);
        status.setPadding(0, 0, 0, sheet.dp(12));
        sheet.content.addView(status);

        TextView message = sheet.label(word("Translating…", "翻訳中…"), 17, sheet.text, false);
        message.setTextIsSelectable(true);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        message.setBackground(sheet.rounded(sheet.secondary, 12));
        message.setPadding(sheet.dp(12), sheet.dp(12), sheet.dp(12), sheet.dp(12));
        sheet.content.addView(message);
        if (!test) {
            LinearLayout language = row(sheet, word("Change target language", "翻訳先を変更"), null, chevron());
            language.setOnClickListener(view -> chooseLanguage(false, target, newTarget -> {
                sheet.dismiss();
                showResult(text, source, newTarget, false);
            }, null));
            sheet.content.addView(language);
        }
        sheet.action(word("Settings", "設定"), false, () -> {
            sheet.dismiss();
            showSettings();
        });
        Button copy = sheet.action(word("Copy translation", "翻訳をコピー"), true, null);
        copy.setEnabled(false);
        copy.setAlpha(0.5f);
        sheet.show();
        runTranslation(sheet, message, copy, text, source, target);
    }

    private void runTranslation(TranslationSheet sheet, TextView message, Button copy, String text, String source, String target) {
        TranslationClient.Request request;
        try {
            request = preferences.request(source, target);
            request.checkConfiguration();
        } catch (TranslationClient.Failure failure) {
            message.setText(error(failure.problem));
            return;
        }
        try {
            Future<?> job = WORKER.submit(() -> {
                try {
                    String translation = TranslationClient.translate(request, text);
                    activity.runOnUiThread(() -> {
                        if (!sheet.isShowing() || !canShow()) return;
                        message.setText(translation);
                        copy.setEnabled(true);
                        copy.setAlpha(1f);
                        copy.setOnClickListener(view -> {
                            ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText(word("Translation", "翻訳"), translation));
                                Toast.makeText(activity, word("Translation copied", "翻訳をコピーしました"), Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                } catch (TranslationClient.Failure failure) {
                    activity.runOnUiThread(() -> {
                        if (sheet.isShowing() && canShow()) message.setText(error(failure.problem));
                    });
                }
            });
            sheet.onDismiss(() -> {
                job.cancel(true);
                WORKER.purge();
            });
        } catch (RejectedExecutionException exception) {
            message.setText(word("Translations are busy. Try again shortly.", "翻訳処理が混み合っています。少し待ってから再試行してください。"));
        }
    }

    private void chooseLanguage(boolean source, String selected, Consumer<String> onChoice, Runnable onClose) {
        List<String> choices = new ArrayList<>(LANGUAGES);
        Collator collator = Collator.getInstance(locale);
        choices.sort((left, right) -> collator.compare(languageName(left), languageName(right)));
        if (source) choices.add(0, AUTO);
        List<String> labels = new ArrayList<>(choices.size());
        for (String choice : choices) labels.add(languageName(choice));
        choose(source ? word("Source language", "翻訳元の言語") : word("Target language", "翻訳先"),
                labels, choices.indexOf(selected), index -> onChoice.accept(choices.get(index)), onClose);
    }

    private void choose(String title, List<String> options, int selected, IntConsumer onChoice, Runnable onClose) {
        TranslationSheet sheet = sheet(title);
        for (int index = 0; index < options.size(); index++) {
            int option = index;
            boolean isSelected = index == selected;
            LinearLayout row = row(sheet, options.get(index), null, isSelected ? "checkmarksmallicon" : null);
            row.setSelected(isSelected);
            row.setBackground(sheet.ripple(isSelected ? sheet.secondary : Color.TRANSPARENT, 10));
            row.setOnClickListener(view -> {
                sheet.dismiss();
                onChoice.accept(option);
            });
            sheet.content.addView(row);
        }
        sheet.onDismiss(onClose);
        sheet.show();
    }

    private void editKey(TranslationClient.Provider provider) {
        String title = word("API key", "API キー");
        TranslationSheet sheet = sheet(title);
        EditText input = input(sheet, title, word("Enter a new API key", "新しい API キーを入力"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        if (preferences.hasApiKey(provider)) {
            sheet.action(word("Remove key", "キーを削除"), false, () -> saveKey(sheet, input, provider, ""));
        }
        sheet.action(word("Save", "保存"), true, () -> {
            String key = input.getText().toString().trim();
            if (key.isEmpty()) {
                input.setError(word("Enter an API key", "API キーを入力してください"));
            } else if (!key.matches("[!-~]+")) {
                input.setError(word("Enter the key without spaces or line breaks", "空白や改行を含めずにキーを入力してください"));
            } else {
                saveKey(sheet, input, provider, key);
            }
        });
        sheet.onDismiss(this::showSettings);
        sheet.show();
    }

    private void saveKey(TranslationSheet sheet, EditText input, TranslationClient.Provider provider, String key) {
        try {
            preferences.setApiKey(provider, key);
            sheet.dismiss();
        } catch (TranslationClient.Failure failure) {
            input.setError(error(failure.problem));
        }
    }

    private void editServer() {
        String title = word("LibreTranslate server URL", "LibreTranslate サーバー URL");
        TranslationSheet sheet = sheet(title);
        EditText input = input(sheet, title, "https://translate.example.com", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setText(preferences.server());
        sheet.action(word("Save", "保存"), true, () -> {
            String server = input.getText().toString().trim();
            try {
                if (!server.isEmpty()) server = TranslationClient.libreEndpoint(server).toString();
                preferences.setServer(server);
                sheet.dismiss();
            } catch (TranslationClient.Failure failure) {
                input.setError(error(failure.problem));
            }
        });
        sheet.onDismiss(this::showSettings);
        sheet.show();
    }

    private EditText input(TranslationSheet sheet, String title, String hint, int type) {
        EditText input = new EditText(sheet.context);
        input.setSingleLine(true);
        input.setInputType(type);
        input.setTextSize(16);
        input.setTextColor(sheet.text);
        input.setHintTextColor(sheet.muted);
        input.setContentDescription(title);
        input.setHint(hint);
        input.setPadding(sheet.dp(12), sheet.dp(12), sheet.dp(12), sheet.dp(12));
        input.setBackground(sheet.rounded(sheet.input, 12));
        sheet.content.setFocusableInTouchMode(true);
        sheet.content.addView(input, new LinearLayout.LayoutParams(-1, -2));
        sheet.content.requestFocus();
        return input;
    }

    private LinearLayout group(TranslationSheet sheet) {
        LinearLayout group = sheet.column();
        group.setBackground(sheet.rounded(sheet.secondary, 12));
        sheet.content.addView(group);
        return group;
    }

    private void setting(TranslationSheet sheet, LinearLayout group, String title, String value, Runnable onClick) {
        if (group.getChildCount() != 0) {
            View divider = new View(sheet.context);
            divider.setBackgroundColor(sheet.border);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, 1);
            params.setMarginStart(sheet.dp(12));
            group.addView(divider, params);
        }
        LinearLayout row = row(sheet, title, value, chevron());
        row.setOnClickListener(view -> {
            sheet.dismiss();
            onClick.run();
        });
        group.addView(row);
    }

    private LinearLayout row(TranslationSheet sheet, String title, String value, String icon) {
        LinearLayout row = new LinearLayout(sheet.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(sheet.dp(12), sheet.dp(8), sheet.dp(12), sheet.dp(8));
        row.setMinimumHeight(sheet.dp(48));
        row.setFocusable(true);
        row.setBackground(sheet.ripple(Color.TRANSPARENT, 10));
        LinearLayout labels = sheet.column();
        labels.addView(sheet.label(title, 16, sheet.text, true));
        if (value != null) {
            TextView detail = sheet.label(value, 14, sheet.muted, false);
            detail.setMaxLines(2);
            detail.setEllipsize(TextUtils.TruncateAt.END);
            labels.addView(detail);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        if (icon != null) {
            ImageView marker = new ImageView(sheet.context);
            marker.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            TranslationSheet.setIcon(marker, icon, sheet.muted);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sheet.dp(18), sheet.dp(18));
            params.setMarginStart(sheet.dp(8));
            row.addView(marker, params);
        }
        return row;
    }

    private String chevron() {
        return TextUtils.getLayoutDirectionFromLocale(locale) == View.LAYOUT_DIRECTION_RTL
                ? "chevronsmalllefticon" : "chevronsmallrighticon";
    }

    private TranslationSheet sheet(String title) {
        return new TranslationSheet(activity, title, word("Close", "閉じる"));
    }

    private boolean canShow() {
        return !activity.isFinishing() && !activity.isDestroyed();
    }

    private String languageName(String tag) {
        return AUTO.equals(tag) ? word("Auto-detect", "自動検出") : Locale.forLanguageTag(tag).getDisplayName(locale);
    }

    private String word(String english, String japanese) {
        return "ja".equals(locale.getLanguage()) ? japanese : english;
    }

    private String error(TranslationClient.Problem problem) {
        switch (problem) {
            case KEY_REQUIRED: return word("Add the provider's API key in Settings.", "設定でプロバイダの API キーを登録してください。");
            case SERVER_REQUIRED: return word("Enter your LibreTranslate server URL in Settings.", "設定で LibreTranslate サーバーの URL を入力してください。");
            case BAD_SERVER: return word("Enter a valid HTTPS URL without login details or query parameters.", "ログイン情報やクエリを含まない有効な HTTPS URL を入力してください。");
            case INVALID_CREDENTIALS: return word("The provider denied access. Check the API key and plan.", "接続が拒否されました。API キーとプランを確認してください。");
            case QUOTA: return word("The provider's usage limit was reached.", "プロバイダの利用上限に達しました。");
            case REQUEST_REJECTED: return word("The provider rejected the request. Check the language pair and settings.", "翻訳リクエストが拒否されました。言語の組み合わせと設定を確認してください。");
            case SERVER_ERROR: return word("The provider is unavailable. Try again later.", "プロバイダに接続できません。時間をおいて再試行してください。");
            case NETWORK: return word("Could not reach the provider. Check your connection and try again.", "プロバイダに接続できませんでした。通信状態を確認して再試行してください。");
            case STORAGE: return word("Could not access the saved API key. Re-enter it in Settings.", "保存した API キーを読み込めません。設定でキーを再登録してください。");
            case NO_TEXT: return word("There is no visible message text to translate.", "翻訳できる本文がありません。");
            case INVALID_RESPONSE: return word("The provider returned an invalid translation.", "プロバイダから有効な翻訳が返りませんでした。");
        }
        throw new AssertionError(problem);
    }
}
