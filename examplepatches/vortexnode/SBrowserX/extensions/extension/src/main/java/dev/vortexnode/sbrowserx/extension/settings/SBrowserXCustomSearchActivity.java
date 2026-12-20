package dev.vortexnode.sbrowserx.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import dev.vortexnode.sbrowserx.extension.SBrowserXHooks;
import dev.vortexnode.sbrowserx.extension.SBrowserXPrefs;
import dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager;
import dev.vortexnode.sbrowserx.extension.SBrowserXSearchEngineManager;
import dev.vortexnode.sbrowserx.extension.SBrowserXStrings;

/**
 * Native One UI 8 Custom Search Engine screen modeled after the Chinese Samsung Internet layout.
 */
public class SBrowserXCustomSearchActivity extends Activity {

    private boolean mNight;
    private boolean mRu;
    private boolean mUk;
    private OneUiToggle mEnableSwitch;
    private TextView mEnableLabel;
    private LinearLayout mFormCard;
    private EditText mNameInput;
    private EditText mUrlInput;
    private TextView mSaveBtn;
    private TextView mDeleteBtn;
    private String mEditingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mNight = SBrowserXHooks.isBrowserNightMode(this);
        String lang = SBrowserXStrings.getAppLang(this);
        mRu = "ru".equalsIgnoreCase(lang);
        mUk = "uk".equalsIgnoreCase(lang);

        int bg = mNight ? (SBrowserXPrefs.isAmoledBlackEnabled(this) ? 0xFF000000 : 0xFF0E0E10) : 0xFFF2F2F7;
        int cardBg = mNight ? 0xFF1A1A1D : 0xFFFFFFFF;
        int textPrimary = mNight ? 0xFFF5F5F7 : 0xFF111113;
        int textSecondary = mNight ? 0xFF9E9EA7 : 0xFF6B6B73;
        int dividerColor = mNight ? 0x26FFFFFF : 0x1A000000;
        int accent = 0xFF387AFF;

        Window w = getWindow();
        if (w != null) {
            w.setStatusBarColor(bg);
            w.setNavigationBarColor(bg);
            try {
                View decor = w.getDecorView();
                int flags = decor.getSystemUiVisibility();
                if (mNight) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            } catch (Throwable ignored) {}
        }

        float d = getResources().getDisplayMetrics().density;
        int statusH = getDimenPx("status_bar_height", Math.round(28 * d));
        int navH = getDimenPx("navigation_bar_height", Math.round(48 * d));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(0, statusH, 0, 0);

        // Top bar with native One UI back chevron + title
        LinearLayout appBar = new LinearLayout(this);
        appBar.setOrientation(LinearLayout.HORIZONTAL);
        appBar.setGravity(Gravity.CENTER_VERTICAL);
        appBar.setPadding(Math.round(8 * d), Math.round(6 * d), Math.round(16 * d), Math.round(6 * d));

        ImageButton backBtn = new ImageButton(this);
        backBtn.setImageDrawable(SBrowserXSettingsActivity.createOneUiBackChevron(d, textPrimary));
        backBtn.setBackgroundColor(0x00000000);
        backBtn.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        backBtn.setContentDescription(tr("Назад", "Назад", "Back"));
        backBtn.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(Math.round(44 * d), Math.round(44 * d));
        appBar.addView(backBtn, backLp);

        TextView titleView = new TextView(this);
        titleView.setText(tr(
                "Пользовательская поисковая система",
                "Користувацька пошукова система",
                "Custom search engine"));
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setMaxLines(2);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = Math.round(4 * d);
        appBar.addView(titleView, titleLp);

        root.addView(appBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scroll.setPadding(Math.round(14 * d), Math.round(12 * d), Math.round(14 * d), navH + Math.round(28 * d));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        // Card 1: Master switch ("Включено" / "Выключено")
        LinearLayout switchCard = makeCard(cardBg, d);
        switchCard.setOrientation(LinearLayout.HORIZONTAL);
        switchCard.setGravity(Gravity.CENTER_VERTICAL);
        switchCard.setPadding(Math.round(20 * d), Math.round(16 * d), Math.round(16 * d), Math.round(16 * d));

        mEnableLabel = new TextView(this);
        mEnableLabel.setTextColor(textPrimary);
        mEnableLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        mEnableLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        switchCard.addView(mEnableLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        mEnableSwitch = new OneUiToggle(this, mNight, accent, d);
        switchCard.addView(mEnableSwitch);

        switchCard.setOnClickListener(v -> mEnableSwitch.toggle());

        LinearLayout.LayoutParams card1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        card1Lp.bottomMargin = Math.round(14 * d);
        content.addView(switchCard, card1Lp);

        // Card 2: Name + URL form + Chinese-style instructions
        mFormCard = makeCard(cardBg, d);
        mFormCard.setOrientation(LinearLayout.VERTICAL);
        mFormCard.setPadding(Math.round(20 * d), Math.round(18 * d), Math.round(20 * d), Math.round(20 * d));

        TextView nameLabel = makeFieldLabel(tr(
                "Название поисковой системы",
                "Назва пошукової системи",
                "Search engine name"), textSecondary);
        mFormCard.addView(nameLabel);

        mNameInput = makeUnderlineInput(
                tr("Введите имя", "Введіть назву", "Enter name"),
                textPrimary, textSecondary, dividerColor, d, false);
        mFormCard.addView(mNameInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View spacer = new View(this);
        mFormCard.addView(spacer, new LinearLayout.LayoutParams(1, Math.round(18 * d)));

        TextView urlLabel = makeFieldLabel(tr("URL-адрес", "URL-адреса", "URL"), textSecondary);
        mFormCard.addView(urlLabel);

        mUrlInput = makeUnderlineInput(
                tr("Скопируйте URL-адрес и вставьте его сюда.",
                        "Скопіюйте URL-адресу і вставте її сюди.",
                        "Copy and paste the URL here."),
                textPrimary, textSecondary, dividerColor, d, true);
        mFormCard.addView(mUrlInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView helpText = new TextView(this);
        helpText.setText(tr(
                "Выполните действия ниже, чтобы получить URL-адрес:\n"
                        + "В адресной строке браузера введите адрес поисковой системы, например searxng.org.\n"
                        + "На поисковом сайте введите простое слово, например \"test\".\n"
                        + "Скопируйте веб-адрес и вставьте сюда. Поисковый запрос \"test\" автоматически заменится на \"%s\". Если нет, укажите \"%s\" вручную.",
                "Виконайте дії нижче, щоб отримати URL-адресу:\n"
                        + "В адресному рядку браузера введіть адресу пошукової системи, наприклад searxng.org.\n"
                        + "На пошуковому сайті введіть просте слово, наприклад \"test\".\n"
                        + "Скопіюйте веб-адресу та вставте сюди. Запит \"test\" автоматично заміниться на \"%s\". Якщо ні, вкажіть \"%s\" вручну.",
                "Follow these steps to get the search URL:\n"
                        + "Open the search engine site in the address bar (for example, searxng.org).\n"
                        + "Search for a simple word like \"test\".\n"
                        + "Copy the result URL and paste it here. \"test\" will be replaced with \"%s\" automatically (or enter \"%s\" manually)."));
        helpText.setTextColor(textSecondary);
        helpText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        helpText.setLineSpacing(Math.round(3 * d), 1.0f);
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        helpLp.topMargin = Math.round(16 * d);
        mFormCard.addView(helpText, helpLp);

        LinearLayout.LayoutParams card2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        card2Lp.bottomMargin = Math.round(18 * d);
        content.addView(mFormCard, card2Lp);

        // Primary Save button
        mSaveBtn = new TextView(this);
        mSaveBtn.setText(tr("Сохранить и применить", "Зберегти і застосувати", "Save and apply"));
        mSaveBtn.setTextColor(0xFFFFFFFF);
        mSaveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        mSaveBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mSaveBtn.setGravity(Gravity.CENTER);
        mSaveBtn.setPadding(Math.round(16 * d), Math.round(14 * d), Math.round(16 * d), Math.round(14 * d));
        GradientDrawable saveBg = new GradientDrawable();
        saveBg.setColor(accent);
        saveBg.setCornerRadius(24 * d);
        mSaveBtn.setBackground(saveBg);
        mSaveBtn.setOnClickListener(v -> onSaveClicked());
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.leftMargin = Math.round(4 * d);
        saveLp.rightMargin = Math.round(4 * d);
        content.addView(mSaveBtn, saveLp);

        // Optional Delete button
        mDeleteBtn = new TextView(this);
        mDeleteBtn.setText(tr("Удалить пользовательскую систему", "Видалити користувацьку систему", "Remove custom search engine"));
        mDeleteBtn.setTextColor(mNight ? 0xFFFF6B6B : 0xFFD93025);
        mDeleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        mDeleteBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mDeleteBtn.setGravity(Gravity.CENTER);
        mDeleteBtn.setPadding(Math.round(16 * d), Math.round(14 * d), Math.round(16 * d), Math.round(14 * d));
        mDeleteBtn.setOnClickListener(v -> onDeleteClicked());
        LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        delLp.topMargin = Math.round(8 * d);
        content.addView(mDeleteBtn, delLp);

        // Load existing saved custom engine if any
        List<SBrowserXSearchEngineManager.CustomEngine> existing = SBrowserXSearchEngineManager.getCustomEngines(this);
        SBrowserXSearchEngineManager.CustomEngine current = null;
        String activeId = SBrowserXPrefs.getActiveCustomSearchEngineId(this);
        if (!existing.isEmpty()) {
            if (activeId != null && !activeId.isEmpty()) {
                for (SBrowserXSearchEngineManager.CustomEngine ce : existing) {
                    if (activeId.equals(ce.id)) {
                        current = ce;
                        break;
                    }
                }
            }
            if (current == null) current = existing.get(existing.size() - 1);
        }

        if (current != null) {
            mEditingId = current.id;
            mNameInput.setText(current.label);
            mUrlInput.setText(current.searchUrl.replace("{searchTerms}", "%s"));
            mDeleteBtn.setVisibility(View.VISIBLE);
        } else {
            mDeleteBtn.setVisibility(View.GONE);
        }

        boolean initialEnabled = SBrowserXPrefs.isCustomSearchEngineEnabled(this) || current == null;
        mEnableSwitch.setChecked(initialEnabled, false);
        applyEnabledState(initialEnabled);

        mEnableSwitch.setOnCheckedChangeListener(checked -> {
            applyEnabledState(checked);
            if (!checked) {
                SBrowserXPrefs.setCustomSearchEngineEnabled(this, false);
                SBrowserXSearchEngineManager.syncSearchEnginesJson(this);
                SBrowserXRestartManager.markDirtyFromUi();
            } else if (mEditingId != null && !mEditingId.isEmpty()) {
                SBrowserXPrefs.setCustomSearchEngineEnabled(this, true);
                SBrowserXSearchEngineManager.syncSearchEnginesJson(this);
                SBrowserXRestartManager.markDirtyFromUi();
            }
        });

        scroll.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void applyEnabledState(boolean enabled) {
        mEnableLabel.setText(enabled
                ? tr("Включено", "Увімкнено", "On")
                : tr("Выключено", "Вимкнено", "Off"));
        mFormCard.setAlpha(enabled ? 1.0f : 0.45f);
        mNameInput.setEnabled(enabled);
        mUrlInput.setEnabled(enabled);
        mSaveBtn.setEnabled(enabled);
        mSaveBtn.setAlpha(enabled ? 1.0f : 0.45f);
    }

    private void onSaveClicked() {
        String name = mNameInput.getText().toString().trim();
        String url = mUrlInput.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, tr("Введите название", "Введіть назву", "Enter a name"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (url.isEmpty()) {
            Toast.makeText(this, tr("Введите URL-адрес поиска", "Введіть URL-адресу пошуку", "Enter a search URL"), Toast.LENGTH_SHORT).show();
            return;
        }
        // Smart replace: if user pasted a URL containing "test" / "тест" query value, convert it to %s
        if (!url.contains("%s") && !url.contains("%S") && !url.contains("{searchTerms}")) {
            url = url.replaceAll("([?&][^=]+)=(test|TEST|Test|%D1%82%D0%B5%D1%81%D1%82|%d1%82%d0%b5%d1%81%d1%82|тест|Тест)(&|$)", "$1=%s$3");
        }
        String err = SBrowserXSearchEngineManager.addCustomEngine(this, name, url);
        if ("BLOCKED_RU".equals(err)) {
            Toast.makeText(this,
                    tr("Российские поисковые системы заблокированы в SBrowserX",
                            "Російські пошукові системи заблоковані в SBrowserX",
                            "Removed Russian search engines are not allowed"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (err != null) {
            Toast.makeText(this, err, Toast.LENGTH_SHORT).show();
            return;
        }
        List<SBrowserXSearchEngineManager.CustomEngine> list = SBrowserXSearchEngineManager.getCustomEngines(this);
        if (!list.isEmpty()) {
            String savedId = list.get(list.size() - 1).id;
            SBrowserXPrefs.setActiveCustomSearchEngineId(this, savedId);
        }
        SBrowserXPrefs.setCustomSearchEngineEnabled(this, true);
        SBrowserXRestartManager.markDirtyFromUi();
        Toast.makeText(this,
                tr("Сохранено и включено", "Збережено та увімкнено", "Saved and enabled"),
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void onDeleteClicked() {
        if (mEditingId == null || mEditingId.isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle(tr("Удалить поисковую систему?", "Видалити пошукову систему?", "Remove custom search engine?"))
                .setPositiveButton(tr("Удалить", "Видалити", "Remove"), (d, w) -> {
                    SBrowserXSearchEngineManager.removeCustomEngine(this, mEditingId);
                    SBrowserXPrefs.setCustomSearchEngineEnabled(this, false);
                    SBrowserXPrefs.setActiveCustomSearchEngineId(this, "");
                    SBrowserXRestartManager.markDirtyFromUi();
                    Toast.makeText(this, tr("Удалено", "Видалено", "Removed"), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private LinearLayout makeCard(int color, float d) {
        LinearLayout card = new LinearLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(24 * d);
        card.setBackground(bg);
        return card;
    }

    private TextView makeFieldLabel(String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return tv;
    }

    private EditText makeUnderlineInput(String hint, int textColor, int hintColor, int lineColor, float d, boolean isUrl) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(hintColor);
        et.setTextColor(textColor);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        et.setSingleLine(true);
        et.setBackgroundTintList(ColorStateList.valueOf(lineColor));
        et.setPadding(0, Math.round(10 * d), 0, Math.round(10 * d));
        et.setInputType(isUrl
                ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI)
                : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS));
        return et;
    }

    private int getDimenPx(String name, int fallback) {
        try {
            int id = getResources().getIdentifier(name, "dimen", "android");
            if (id > 0) return getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {}
        return fallback;
    }

    private String tr(String ru, String uk, String en) {
        if (mRu) return ru;
        if (mUk) return uk;
        return en;
    }

    private static final class OneUiToggle extends FrameLayout {
        interface Listener { void onChanged(boolean checked); }
        private final boolean night;
        private final int accent;
        private final float d;
        private final GradientDrawable trackBg;
        private final View thumb;
        private final int trackW;
        private final int trackH;
        private final int thumbSize;
        private final int inset;
        private boolean checked;
        private Listener listener;

        OneUiToggle(Context ctx, boolean night, int accent, float d) {
            super(ctx);
            this.night = night;
            this.accent = accent;
            this.d = d;
            this.trackW = Math.round(46 * d);
            this.trackH = Math.round(26 * d);
            this.thumbSize = Math.round(20 * d);
            this.inset = (trackH - thumbSize) / 2;

            setLayoutParams(new LinearLayout.LayoutParams(trackW, trackH));
            trackBg = new GradientDrawable();
            trackBg.setShape(GradientDrawable.RECTANGLE);
            trackBg.setCornerRadius(trackH / 2f);
            setBackground(trackBg);

            thumb = new View(ctx);
            GradientDrawable thumbBg = new GradientDrawable();
            thumbBg.setShape(GradientDrawable.OVAL);
            thumbBg.setColor(0xFFFFFFFF);
            thumb.setBackground(thumbBg);
            FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(thumbSize, thumbSize, Gravity.START | Gravity.CENTER_VERTICAL);
            tLp.leftMargin = inset;
            addView(thumb, tLp);

            setClickable(true);
            setFocusable(true);
            setOnClickListener(v -> toggle());
            applyVisual(false);
        }

        void setOnCheckedChangeListener(Listener l) {
            this.listener = l;
        }

        boolean isChecked() { return checked; }

        void toggle() {
            setChecked(!checked, true);
            if (listener != null) listener.onChanged(checked);
        }

        void setChecked(boolean value, boolean animate) {
            this.checked = value;
            applyVisual(animate);
        }

        private void applyVisual(boolean animate) {
            int offColor = night ? 0xFF5A5A60 : 0xFFC7C7CC;
            trackBg.setColor(checked ? accent : offColor);
            float tx = checked ? (trackW - thumbSize - inset * 2) : 0f;
            if (animate) {
                thumb.animate().translationX(tx).setDuration(160L).start();
            } else {
                thumb.animate().cancel();
                thumb.setTranslationX(tx);
            }
        }
    }
}
