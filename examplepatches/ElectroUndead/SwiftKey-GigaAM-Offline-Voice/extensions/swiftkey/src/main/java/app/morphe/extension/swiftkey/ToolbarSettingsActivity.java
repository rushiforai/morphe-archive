package app.morphe.extension.swiftkey;

import app.morphe.extension.swiftkey.mods.editor.TextEditOverlay;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;
import app.morphe.extension.swiftkey.mods.toolbar.ToolbarIcons;
import app.morphe.extension.swiftkey.mods.toolbar.ToolbarItems;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Private activity reached through a native SwiftKey settings preference. */
public final class ToolbarSettingsActivity extends Activity {
    private final LinkedHashMap<Integer, Item> catalog = new LinkedHashMap<>();
    private List<Integer> selected;
    private boolean enabled;
    private int maxIcons;
    private boolean overflowOnlySelected;
    private boolean dark;
    private int textColor;
    private int mutedColor;
    private int cardColor;
    private int accentColor;
    private LinearLayout topBarsSection;
    private LinearLayout rows;
    private TextView count;
    private TextView capacitySummary;
    private TextView maxIconsValue;
    private Button maxIconsMinusBtn;
    private Button maxIconsAutoBtn;
    private Button maxIconsPlusBtn;
    private Switch toggle;
    private SharedPreferences preferences;
    private SharedPreferences modPreferences;
    private boolean committedOrReset = false;

    static final class Item {
        final int id;
        final String label;
        final int icon;
        Item(int id, String label, int icon) { this.id = id; this.label = label; this.icon = icon; }
    }

    @Override public void onCreate(Bundle state) {
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        setTheme(Build.VERSION.SDK_INT >= 29
            ? android.R.style.Theme_DeviceDefault_DayNight
            : android.R.style.Theme_DeviceDefault_Light);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        if (getWindow() != null) {
            getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        preferences = ToolbarHooks.prefs(this);
        modPreferences = ModSettings.preferences(this);
        selected = ToolbarSelection.parse(state == null ? preferences.getString("order", "2,4,0")
            : state.getString("order", "2,4,0"));
        if (selected.isEmpty()) selected.add(0);
        enabled = state == null ? preferences.getBoolean("enabled", false) : state.getBoolean("enabled");
        maxIcons = state == null
            ? preferences.getInt(ToolbarHooks.PREF_MAX_ICONS, 0)
            : state.getInt(ToolbarHooks.PREF_MAX_ICONS, 0);
        overflowOnlySelected = state == null
            ? preferences.getBoolean(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED, false)
            : state.getBoolean(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED, false);
        loadCatalog();
        textColor = ModUiStyle.primaryTextColor(this);
        mutedColor = ModUiStyle.secondaryTextColor(this);
        cardColor = ModUiStyle.cardBgColor(this);
        accentColor = ModUiStyle.accentColor(this);
        buildScreen();
    }

    @Override protected void onDestroy() {
        if (!committedOrReset && isFinishing()) {
            ToolbarHooks.clearLivePreview();
        }
        super.onDestroy();
    }

    private void pushLivePreview() {
        ToolbarHooks.setLivePreview(enabled, selected, maxIcons, overflowOnlySelected);
    }

    @Override public void onSaveInstanceState(Bundle state) {
        state.putString("order", ToolbarSelection.encode(selected));
        state.putBoolean("enabled", enabled);
        state.putInt(ToolbarHooks.PREF_MAX_ICONS, maxIcons);
        state.putBoolean(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED, overflowOnlySelected);
        super.onSaveInstanceState(state);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private LinearLayout column() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }
    private TextView text(String label, int size, boolean strong) {
        TextView view = new TextView(this);
        view.setText(label); view.setTextSize(size); view.setTextColor(textColor);
        if (strong) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(8), 0, dp(8));
        return view;
    }
    private Button button(String label, View.OnClickListener click) {
        Button button = new Button(this); button.setText(label); button.setAllCaps(false);
        button.setMinHeight(dp(48)); button.setOnClickListener(click);
        return button;
    }

    private void buildScreen() {
        String title = I18n.tr("Панель инструментов", "Toolbar settings", "Barra de herramientas");
        LinearLayout root = column();

        Toolbar toolbar = new Toolbar(this);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout body = column();
        body.setPadding(dp(16), dp(4), dp(16), dp(8));

        topBarsSection = column();
        topBarsSection.setBackground(ModUiStyle.roundedRect(cardColor, dp(12), dp(1), ModUiStyle.strokeColor(this)));
        topBarsSection.setPadding(dp(14), dp(10), dp(14), dp(14));
        LinearLayout.LayoutParams topBarsLp = new LinearLayout.LayoutParams(-1, -2);
        topBarsLp.bottomMargin = dp(12);
        body.addView(topBarsSection, topBarsLp);
        renderTopBarsSection();

        TextView intro = text(I18n.tr(
            "Выберите нужные элементы панели — можно оставить меньше или больше шести (обычно помещается до 8–9 + «Ещё»).",
            "Choose the toolbar items you want — fewer or more than six (typically up to 8–9 + “More”).",
            "Elige los elementos de la barra — menos o más de seis (normalmente caben hasta 8–9 + «Más»)."), 15, false);
        intro.setTextColor(mutedColor); body.addView(intro);
        toggle = new Switch(this); toggle.setText(I18n.tr("Использовать мою панель", "Use my toolbar", "Usar mi barra")); toggle.setTextSize(17);
        toggle.setTextColor(textColor); toggle.setMinHeight(dp(56)); toggle.setChecked(enabled);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            enabled = checked;
            pushLivePreview();
        });
        body.addView(toggle);
        count = text("", 14, true); body.addView(count);
        capacitySummary = new TextView(this);
        capacitySummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        capacitySummary.setTextColor(mutedColor);
        capacitySummary.setPadding(0, 0, 0, dp(8));
        body.addView(capacitySummary);

        LinearLayout maxIconsCard = new LinearLayout(this);
        maxIconsCard.setOrientation(LinearLayout.HORIZONTAL);
        maxIconsCard.setGravity(Gravity.CENTER_VERTICAL);
        maxIconsCard.setBackground(ModUiStyle.roundedRect(cardColor, dp(10), dp(1), ModUiStyle.strokeColor(this)));
        maxIconsCard.setPadding(dp(12), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams micLp = new LinearLayout.LayoutParams(-1, -2);
        micLp.bottomMargin = dp(8);

        LinearLayout maxTextCol = column();
        TextView maxTitle = new TextView(this);
        maxTitle.setText(I18n.tr("Максимум иконок на панели", "Max icons on bar", "Máximo de iconos"));
        maxTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        maxTitle.setTextColor(textColor);
        maxTextCol.addView(maxTitle);
        maxIconsValue = new TextView(this);
        maxIconsValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        maxIconsValue.setTextColor(mutedColor);
        maxTextCol.addView(maxIconsValue);
        maxIconsCard.addView(maxTextCol, new LinearLayout.LayoutParams(0, -2, 1f));

        maxIconsMinusBtn = button("−", v -> {
            int base = maxIcons == 0 ? ToolbarHooks.autoVisibleIcons(this) : maxIcons;
            maxIcons = Math.max(ToolbarHooks.MIN_MANUAL_ICONS, base - 1);
            toggle.setChecked(true);
            renderRows();
            pushLivePreview();
        });
        ModUiStyle.styleSecondaryButton(maxIconsMinusBtn, this, 8);
        maxIconsMinusBtn.setMinHeight(0); maxIconsMinusBtn.setMinimumHeight(0);
        maxIconsMinusBtn.setMinWidth(0); maxIconsMinusBtn.setMinimumWidth(0);
        maxIconsMinusBtn.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams minusLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        minusLp.setMarginEnd(dp(4));
        maxIconsCard.addView(maxIconsMinusBtn, minusLp);

        maxIconsAutoBtn = button(I18n.tr("Авто", "Auto", "Auto"), v -> {
            maxIcons = 0;
            toggle.setChecked(true);
            renderRows();
            pushLivePreview();
        });
        ModUiStyle.styleSecondaryButton(maxIconsAutoBtn, this, 8);
        maxIconsAutoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        maxIconsAutoBtn.setMinHeight(0); maxIconsAutoBtn.setMinimumHeight(0);
        maxIconsAutoBtn.setMinWidth(0); maxIconsAutoBtn.setMinimumWidth(0);
        maxIconsAutoBtn.setPadding(dp(8), 0, dp(8), 0);
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(-2, dp(36));
        autoLp.setMarginEnd(dp(4));
        maxIconsCard.addView(maxIconsAutoBtn, autoLp);

        maxIconsPlusBtn = button("+", v -> {
            int base = maxIcons == 0 ? ToolbarHooks.autoVisibleIcons(this) : maxIcons;
            maxIcons = Math.min(ToolbarHooks.MAX_MANUAL_ICONS, base + 1);
            toggle.setChecked(true);
            renderRows();
            pushLivePreview();
        });
        ModUiStyle.styleSecondaryButton(maxIconsPlusBtn, this, 8);
        maxIconsPlusBtn.setMinHeight(0); maxIconsPlusBtn.setMinimumHeight(0);
        maxIconsPlusBtn.setMinWidth(0); maxIconsPlusBtn.setMinimumWidth(0);
        maxIconsPlusBtn.setPadding(0, 0, 0, 0);
        maxIconsCard.addView(maxIconsPlusBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        body.addView(maxIconsCard, micLp);

        LinearLayout overflowOnlyCard = new LinearLayout(this);
        overflowOnlyCard.setOrientation(LinearLayout.HORIZONTAL);
        overflowOnlyCard.setGravity(Gravity.CENTER_VERTICAL);
        overflowOnlyCard.setBackground(ModUiStyle.roundedRect(cardColor, dp(10), dp(1), ModUiStyle.strokeColor(this)));
        overflowOnlyCard.setPadding(dp(12), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams oocLp = new LinearLayout.LayoutParams(-1, -2);
        oocLp.bottomMargin = dp(8);

        LinearLayout overflowOnlyTextCol = column();
        TextView overflowOnlyTitle = new TextView(this);
        overflowOnlyTitle.setText(I18n.tr(
            "В «Ещё» только выбранные",
            "Show only selected in “More”",
            "Solo elegidos en «Más»"));
        overflowOnlyTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        overflowOnlyTitle.setTextColor(textColor);
        overflowOnlyTextCol.addView(overflowOnlyTitle);
        TextView overflowOnlySummary = new TextView(this);
        overflowOnlySummary.setText(I18n.tr(
            "Скрывает неотмеченные элементы (включая «Помогите улучшить SwiftKey») из меню «Ещё». «Настройки» всегда остаются доступны.",
            "Hides unchecked items from the “More” menu. Settings always stays reachable.",
            "Oculta los no marcados del menú «Más». Ajustes siempre queda disponible."));
        overflowOnlySummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        overflowOnlySummary.setTextColor(mutedColor);
        overflowOnlyTextCol.addView(overflowOnlySummary);
        overflowOnlyCard.addView(overflowOnlyTextCol, new LinearLayout.LayoutParams(0, -2, 1f));

        Switch overflowOnlySwitch = new Switch(this);
        overflowOnlySwitch.setChecked(overflowOnlySelected);
        overflowOnlySwitch.setOnCheckedChangeListener((btn, checked) -> {
            overflowOnlySelected = checked;
            if (checked) toggle.setChecked(true);
            pushLivePreview();
        });
        overflowOnlyCard.addView(overflowOnlySwitch, new LinearLayout.LayoutParams(-2, -2));
        View.OnClickListener toggleOverflowOnly = v -> overflowOnlySwitch.performClick();
        overflowOnlyTitle.setOnClickListener(toggleOverflowOnly);
        overflowOnlyTextCol.setOnClickListener(toggleOverflowOnly);
        body.addView(overflowOnlyCard, oocLp);

        TextView help = text(I18n.tr(
            "Порядок меняется стрелками. Скрытые элементы и те, на которые не хватило места, остаются в разделе «Ещё».",
            "Change the order with the arrows. Hidden items, and those that do not fit, stay under “More”.",
            "Cambia el orden con las flechas. Los elementos ocultos y los que no quepan quedan en «Más»."), 14, false);
        help.setTextColor(mutedColor); body.addView(help);
        rows = column(); body.addView(rows);
        TextView fixed = text(I18n.tr(
            "Пункт «Ещё» всегда доступен. Должен остаться выбран хотя бы один элемент.",
            "“More” is always available. At least one item must stay selected.",
            "«Más» siempre está disponible. Tiene que quedar al menos un elemento elegido."), 13, false);
        fixed.setTextColor(mutedColor); body.addView(fixed);
        scroll.addView(body); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout footer = column();
        footer.setPadding(0, dp(6), 0, dp(10));
        Button saveBtn = button(I18n.tr("Сохранить изменения", "Save changes", "Guardar cambios"), view -> save());
        ModUiStyle.stylePrimaryButton(saveBtn, this, 12, ModUiIcons.Icon.SAVE);
        saveBtn.setMinHeight(0); saveBtn.setMinimumHeight(0);
        footer.addView(saveBtn, ModUiStyle.fullWidthButtonParams(this, 4, 4));

        Button resetBtn = button(I18n.tr("Сбросить панель SwiftKey", "Reset SwiftKey toolbar", "Restablecer la barra de SwiftKey"), view -> new AlertDialog.Builder(this)
            .setTitle(I18n.tr("Сбросить панель?", "Reset the toolbar?", "¿Restablecer la barra?"))
            .setMessage(I18n.tr(
                "SwiftKey снова будет сам управлять элементами и порядком на панели.",
                "SwiftKey will manage the toolbar items and their order again.",
                "SwiftKey volverá a decidir los elementos de la barra y su orden."))
            .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
            .setPositiveButton(I18n.tr("Сбросить", "Reset", "Restablecer"), (dialog, which) -> {
                committedOrReset = true;
                preferences.edit()
                    .remove("order")
                    .remove(ToolbarHooks.PREF_MAX_ICONS)
                    .remove(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED)
                    .putBoolean("enabled", false)
                    .apply();
                ToolbarHooks.clearLivePreview();
                ToolbarHooks.refresh(); finish();
            }).show());
        ModUiStyle.styleSecondaryButton(resetBtn, this, 12, ModUiIcons.Icon.RESET);
        resetBtn.setMinHeight(0); resetBtn.setMinimumHeight(0);
        footer.addView(resetBtn, ModUiStyle.fullWidthButtonParams(this, 4, 4));
        root.addView(footer);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                DisplayCutout cutout = insets.getDisplayCutout();
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        setContentView(root);
        setActionBar(toolbar);
        ActionBar bar = getActionBar();
        if (bar != null) {
            bar.setTitle(title);
            bar.setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        root.requestApplyInsets();
        renderRows();
    }

    private void renderTopBarsSection() {
        topBarsSection.removeAllViews();

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(0, dp(2), 0, dp(8));
        ImageView headerIcon = new ImageView(this);
        headerIcon.setImageDrawable(ModUiIcons.drawable(this, ModUiIcons.Icon.SLIDERS, 18, accentColor));
        headerIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams hIconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        hIconLp.setMarginEnd(dp(8));
        headerRow.addView(headerIcon, hIconLp);
        TextView header = new TextView(this);
        header.setText(I18n.tr("Верхние панели (подсказки и тулбар)", "Top bars (candidates & toolbar)", "Barras superiores (sugerencias y barra)"));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.setTextColor(accentColor);
        header.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        headerRow.addView(header, new LinearLayout.LayoutParams(0, -2, 1f));
        topBarsSection.addView(headerRow);

        LinearLayout liveRow = new LinearLayout(this);
        liveRow.setOrientation(LinearLayout.HORIZONTAL);
        liveRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams liveRowLp = new LinearLayout.LayoutParams(-1, -2);
        liveRowLp.bottomMargin = dp(8);

        EditText liveInput = new EditText(this);
        liveInput.setHint(I18n.tr(
            "Нажмите для живого превью клавиатуры…",
            "Tap for live keyboard preview…",
            "Pulsa para vista previa en vivo…"));
        liveInput.setHintTextColor(mutedColor);
        liveInput.setTextColor(textColor);
        liveInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        liveInput.setSingleLine(true);
        liveInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        liveInput.setBackground(ModUiStyle.roundedRect(
            dark ? 0xFF0E131D : 0xFFF1F5F9, dp(10), dp(1), ModUiStyle.strokeColor(this)));
        liveInput.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        inputLp.setMarginEnd(dp(6));
        liveRow.addView(liveInput, inputLp);

        Button liveToggleBtn = button(I18n.tr("Клавиатура", "Keyboard", "Teclado"), v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null) return;
            if (liveInput.hasFocus()) {
                liveInput.clearFocus();
                imm.hideSoftInputFromWindow(liveInput.getWindowToken(), 0);
            } else {
                liveInput.requestFocus();
                imm.showSoftInput(liveInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
        ModUiStyle.styleSecondaryButton(liveToggleBtn, this, 10, ModUiIcons.Icon.KEYBOARD);
        liveToggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        liveToggleBtn.setMinHeight(0);
        liveToggleBtn.setMinimumHeight(0);
        liveToggleBtn.setMinWidth(0);
        liveToggleBtn.setMinimumWidth(0);
        liveToggleBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        liveRow.addView(liveToggleBtn, new LinearLayout.LayoutParams(-2, dp(38)));
        topBarsSection.addView(liveRow, liveRowLp);

        LinearLayout toggleRow = new LinearLayout(this);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setPadding(0, dp(2), 0, dp(6));

        LinearLayout toggleText = column();
        TextView toggleTitle = new TextView(this);
        toggleTitle.setText(I18n.tr("Показывать панель подсказок", "Show candidate bar", "Mostrar barra de sugerencias"));
        toggleTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        toggleTitle.setTextColor(textColor);
        toggleText.addView(toggleTitle);

        TextView toggleSummary = new TextView(this);
        toggleSummary.setText(I18n.tr(
            "Если выключить — скрывает полосу подсказок над клавиатурой и освобождает место на экране.",
            "Turn off to hide the suggestion strip above the keyboard and save screen space.",
            "Desactívalo para ocultar la barra de sugerencias y ahorrar espacio."));
        toggleSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        toggleSummary.setTextColor(mutedColor);
        toggleText.addView(toggleSummary);

        toggleRow.addView(toggleText, new LinearLayout.LayoutParams(0, -2, 1f));
        Switch showCandSwitch = new Switch(this);
        showCandSwitch.setChecked(modPreferences.getBoolean(
            ModSettings.SHOW_CANDIDATE_STRIP, ModSettings.SHOW_CANDIDATE_STRIP_DEFAULT));
        showCandSwitch.setOnCheckedChangeListener((btn, checked) -> {
            modPreferences.edit().putBoolean(ModSettings.SHOW_CANDIDATE_STRIP, checked).apply();
            ToolbarHooks.refreshSizing();
        });
        toggleRow.addView(showCandSwitch, new LinearLayout.LayoutParams(-2, -2));
        toggleText.setOnClickListener(v -> showCandSwitch.performClick());
        topBarsSection.addView(toggleRow);

        topBarsSection.addView(sizingSlider(
            I18n.tr("Высота полосы подсказок", "Candidate strip height", "Altura de sugerencias"),
            ModSettings.CANDIDATE_STRIP_HEIGHT, 60, 160, 5, ModSettings.CANDIDATE_STRIP_HEIGHT_DEFAULT));
        topBarsSection.addView(sizingSlider(
            I18n.tr("Размер шрифта подсказок", "Candidate font size", "Tamaño de fuente de sugerencias"),
            ModSettings.CANDIDATE_FONT_SIZE, 70, 150, 5, ModSettings.CANDIDATE_FONT_SIZE_DEFAULT));
        topBarsSection.addView(sizingSlider(
            I18n.tr("Высота панели инструментов", "Toolbar height", "Altura de barra de herramientas"),
            ModSettings.TOOLBAR_HEIGHT, 60, 160, 5, ModSettings.TOOLBAR_HEIGHT_DEFAULT));
        topBarsSection.addView(sizingSlider(
            I18n.tr("Размер иконок тулбара", "Toolbar icon size", "Tamaño de iconos de la barra"),
            ModSettings.TOOLBAR_ICON_SIZE, 60, 150, 5, ModSettings.TOOLBAR_ICON_SIZE_DEFAULT));

        Button resetTopBars = button(
            I18n.tr("Сбросить размеры верхних панелей", "Reset top bar sizes", "Restablecer tamaños"),
            v -> {
                ModSettings.resetTopBarSizing(modPreferences);
                ToolbarHooks.refreshSizing();
                renderTopBarsSection();
            });
        ModUiStyle.styleSecondaryButton(resetTopBars, this, 12, ModUiIcons.Icon.RESET);
        resetTopBars.setSingleLine(false);
        resetTopBars.setMinHeight(dp(48));
        resetTopBars.setMinimumHeight(dp(48));
        resetTopBars.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetLp.topMargin = dp(8);
        topBarsSection.addView(resetTopBars, resetLp);
    }

    private View sizingSlider(String title, String key, int min, int max, int step, int def) {
        LinearLayout box = column();
        box.setPadding(0, dp(6), 0, dp(4));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleView.setTextColor(textColor);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));

        int current = Math.max(min, Math.min(max, modPreferences.getInt(key, def)));
        TextView valueView = new TextView(this);
        valueView.setText(current + "%");
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        valueView.setTextColor(mutedColor);
        header.addView(valueView, new LinearLayout.LayoutParams(-2, -2));
        box.addView(header);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax((max - min) / step);
        seekBar.setProgress((current - min) / step);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int val = min + progress * step;
                valueView.setText(val + "%");
                if (fromUser) {
                    modPreferences.edit().putInt(key, val).apply();
                    ToolbarHooks.refreshSizing();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
        return box;
    }

    private void renderRows() {
        rows.removeAllViews();
        count.setText(I18n.tr("Выбрано элементов: ", "Items selected: ", "Elementos elegidos: ") + selected.size());
        int autoMax = ToolbarHooks.autoVisibleIcons(this);
        int visibleLimit = ToolbarHooks.maxVisibleIcons(this, maxIcons);
        if (maxIconsValue != null) {
            maxIconsValue.setText(maxIcons == 0
                ? I18n.tr("Авто (до " + autoMax + ")", "Auto (up to " + autoMax + ")", "Auto (hasta " + autoMax + ")")
                : String.valueOf(visibleLimit));
        }
        if (maxIconsMinusBtn != null) {
            boolean canDec = maxIcons == 0 || visibleLimit > ToolbarHooks.MIN_MANUAL_ICONS;
            maxIconsMinusBtn.setEnabled(canDec);
            maxIconsMinusBtn.setAlpha(canDec ? 1f : 0.35f);
        }
        if (maxIconsPlusBtn != null) {
            boolean canInc = maxIcons == 0 || visibleLimit < ToolbarHooks.MAX_MANUAL_ICONS;
            maxIconsPlusBtn.setEnabled(canInc);
            maxIconsPlusBtn.setAlpha(canInc ? 1f : 0.35f);
        }
        if (maxIconsAutoBtn != null) {
            boolean isAuto = maxIcons == 0;
            maxIconsAutoBtn.setEnabled(!isAuto);
            maxIconsAutoBtn.setAlpha(isAuto ? 0.5f : 1f);
        }
        if (capacitySummary != null) {
            if (selected.size() <= visibleLimit) {
                capacitySummary.setText(I18n.tr(
                    "На панели отобразятся все " + selected.size() + " (лимит: " + visibleLimit + " + «Ещё»)",
                    "All " + selected.size() + " shown on bar (limit: " + visibleLimit + " + “More”)",
                    "Se mostrarán los " + selected.size() + " en la barra (límite: " + visibleLimit + " + «Más»)"));
                capacitySummary.setTextColor(mutedColor);
            } else {
                int overflowCount = selected.size() - visibleLimit;
                capacitySummary.setText(I18n.tr(
                    "На панели отобразятся первые " + visibleLimit + ", ещё " + overflowCount + " → в «Ещё»",
                    "First " + visibleLimit + " shown on bar, " + overflowCount + " more → “More”",
                    "Se mostrarán los primeros " + visibleLimit + ", otros " + overflowCount + " → «Más»"));
                capacitySummary.setTextColor(accentColor);
            }
        }
        rows.addView(text(I18n.tr("На вашей панели", "On your toolbar", "En tu barra"), 16, true));
        for (int i = 0; i < selected.size(); i++) {
            if (i == visibleLimit) {
                TextView overflowDivider = new TextView(this);
                overflowDivider.setText(I18n.tr(
                    "↓ Не поместятся на панель — будут первыми в «Ещё» (…)",
                    "↓ Overflow — shown first under “More” (…)",
                    "↓ No caben — saldrán primero en «Más» (…)"));
                overflowDivider.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                overflowDivider.setTextColor(mutedColor);
                overflowDivider.setPadding(dp(4), dp(6), dp(4), dp(6));
                rows.addView(overflowDivider);
            }
            Item item = catalog.get(selected.get(i));
            if (item != null) {
                LinearLayout rowView = itemRow(item, i);
                if (i >= visibleLimit) rowView.setAlpha(0.72f);
                rows.addView(rowView);
            }
        }
        rows.addView(text(I18n.tr("Ещё элементы", "More items", "Más elementos"), 16, true));
        for (Item item : catalog.values()) if (!selected.contains(item.id)) rows.addView(itemRow(item, -1));
    }

    private LinearLayout itemRow(Item item, int position) {
        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(ModUiStyle.roundedRect(cardColor, dp(10), dp(1), ModUiStyle.strokeColor(this)));
        row.setPadding(dp(4), dp(2), dp(6), dp(2));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
        rowParams.bottomMargin = dp(6); row.setLayoutParams(rowParams);
        CheckBox check = new CheckBox(this); check.setChecked(position >= 0);
        String displayLabel = item.id == 90 ? I18n.tr("Заглавная I", "Capital I", "I mayúscula")
                : item.id == 91 ? I18n.tr("Ввод двумя пальцами", "Two-thumb typing", "Escritura con dos pulgares") : item.label;
        check.setContentDescription((position >= 0 ? I18n.tr("Скрыть: ", "Hide: ", "Ocultar: ") : I18n.tr("Показать: ", "Show: ", "Mostrar: ")) + displayLabel);
        row.addView(check, new LinearLayout.LayoutParams(dp(48), dp(56)));
        ImageView icon = new ImageView(this);
        try { if (item.icon != 0) app.morphe.extension.swiftkey.mods.toolbar.ToolbarIcons.setImageResource(icon, item.icon); }
        catch (android.content.res.Resources.NotFoundException ignored) { /* Old descriptor after an app update. */ }
        icon.setColorFilter(textColor); icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView label = text(displayLabel, 15, false); label.setPadding(dp(10), dp(8), dp(4), dp(8));
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        label.setOnClickListener(view -> check.performClick());
        check.setOnCheckedChangeListener((button, checked) -> {
            if (checked) { if (!selected.contains(item.id)) selected.add(item.id); }
            else {
                if (selected.size() == 1) {
                    check.setChecked(true);
                    Toast.makeText(this, I18n.tr("Оставьте хотя бы один элемент.", "Keep at least one item.", "Deja al menos un elemento."), Toast.LENGTH_SHORT).show();
                    return;
                }
                selected.remove(Integer.valueOf(item.id));
            }
            toggle.setChecked(true); renderRows(); pushLivePreview();
        });
        if (position >= 0) {
            Button up = button("↑", view -> move(position, -1));
            ModUiStyle.styleSecondaryButton(up, this, 8);
            up.setMinHeight(0); up.setMinimumHeight(0); up.setPadding(0, 0, 0, 0);
            up.setContentDescription(I18n.tr("Переместить " + displayLabel + " раньше", "Move " + displayLabel + " up", "Subir " + displayLabel)); up.setEnabled(position > 0); up.setAlpha(position > 0 ? 1f : 0.35f);
            Button down = button("↓", view -> move(position, 1));
            ModUiStyle.styleSecondaryButton(down, this, 8);
            down.setMinHeight(0); down.setMinimumHeight(0); down.setPadding(0, 0, 0, 0);
            down.setContentDescription(I18n.tr("Переместить " + displayLabel + " позже", "Move " + displayLabel + " down", "Bajar " + displayLabel)); down.setEnabled(position < selected.size() - 1); down.setAlpha(position < selected.size() - 1 ? 1f : 0.35f);
            LinearLayout.LayoutParams upLp = new LinearLayout.LayoutParams(dp(40), dp(40));
            upLp.setMarginEnd(dp(4));
            row.addView(up, upLp);
            row.addView(down, new LinearLayout.LayoutParams(dp(40), dp(40)));
        }
        return row;
    }

    private void move(int position, int offset) {
        int target = position + offset;
        if (target < 0 || target >= selected.size()) return;
        Integer id = selected.remove(position); selected.add(target, id);
        toggle.setChecked(true); renderRows(); pushLivePreview();
    }
    private void save() {
        committedOrReset = true;
        preferences.edit()
            .putString("order", ToolbarSelection.encode(selected))
            .putInt(ToolbarHooks.PREF_MAX_ICONS, maxIcons)
            .putBoolean(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED, overflowOnlySelected)
            .putBoolean("enabled", enabled)
            .apply();
        ToolbarHooks.clearLivePreview();
        ToolbarHooks.refresh(); Toast.makeText(this, I18n.tr("Панель сохранена", "Toolbar saved", "Barra guardada"), Toast.LENGTH_SHORT).show(); finish();
    }

    private void loadCatalog() {
        // Fallbacks make the editor usable before the keyboard is opened once.
        add(0, I18n.tr("Настройки", "Settings", "Ajustes"), "ic_settings"); add(1, I18n.tr("Темы", "Themes", "Temas"), "ic_themes");
        add(2, I18n.tr("Буфер обмена", "Clipboard", "Portapapeles"), "ic_clipboard"); add(3, I18n.tr("Эмодзи", "Emoji", "Emojis"), "ic_emoji_tab");
        add(4, "GIF", "ic_gif_unselected"); add(5, I18n.tr("Стикеры", "Stickers", "Stickers"), "ic_stickers");
        add(10, I18n.tr("Переводчик", "Translator", "Traductor"), "ic_translator"); add(14, I18n.tr("Языки и раскладки", "Languages & layouts", "Idiomas y distribuciones"), "ic_layouts");
        add(15, I18n.tr("Размер", "Resize", "Tamaño"), "ic_resize"); add(17, I18n.tr("Подсказки", "Tips", "Consejos"), "ic_info_outline");
        add(20, I18n.tr("Режимы", "Modes", "Modos"), "ic_mode_switcher"); add(21, I18n.tr("Инкогнито", "Incognito", "Incógnito"), "ic_incognito_unselected");
        add(22, I18n.tr("Автозамена", "Autocorrect", "Autocorrección"), "ic_autocorrect_unselected"); add(23, I18n.tr("Аккаунт", "Account", "Cuenta"), "ic_account");
        add(25, I18n.tr("Голосовой ввод", "Voice typing", "Dictado por voz"), "ic_voice_typing"); add(29, "Copilot", "ic_copilot_unselected");
        add(36, I18n.tr("Редактор", "Editor", "Editor"), "ic_editor_unselected"); add(37, I18n.tr("Создание изображений", "Image creator", "Crear imágenes"), "ic_bing_image_create");
        add(40, I18n.tr("Поделиться", "Share", "Compartir"), "ic_share"); add(43, I18n.tr("Сменить язык", "Switch language", "Cambiar idioma"), "ic_home_languages");
        add(44, I18n.tr("Медиа", "Media", "Multimedia"), "ic_sticker_sparkle"); add(45, "Rewards", "reward"); add(47, I18n.tr("Поиск", "Search", "Buscar"), "ic_search");
        try {
            JSONArray saved = new JSONArray(preferences.getString("catalog", "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject item = saved.getJSONObject(i);
                int id = item.getInt("id");
                if (id != ToolbarSelection.MORE) catalog.put(id, new Item(id, item.getString("label"), item.optInt("icon")));
            }
        } catch (org.json.JSONException ignored) { /* Use native resource fallbacks. */ }
        // Labels for mod items may be stale in saved prefs from older builds; always use current ones.
        Item capitalI = catalog.get(90);
        if (capitalI != null) catalog.put(90, new Item(90, I18n.tr("Заглавная I", "Capital I", "I mayúscula"), capitalI.icon));
        Item twoThumb = catalog.get(91);
        if (twoThumb != null) catalog.put(91, new Item(91, I18n.tr("Ввод двумя пальцами", "Two-thumb typing", "Escritura con dos pulgares"), twoThumb.icon));
        if (TextEditOverlay.isPatchEnabled()) {
            int editor = ToolbarItems.EDITOR;
            catalog.put(editor, new Item(editor, ToolbarItems.textActionLabel(editor), ToolbarIcons.EDITOR));
            for (int id : new int[]{ToolbarItems.COPY, ToolbarItems.PASTE, ToolbarItems.SELECT_ALL}) {
                catalog.put(id, new Item(id, ToolbarItems.textActionLabel(id), ToolbarIcons.textActionIcon(id)));
            }
        }
        // Keep an unknown saved entry visible so the user can remove it.
        for (int id : selected) if (!catalog.containsKey(id)) catalog.put(id, new Item(id, I18n.tr("Элемент ", "Item ", "Elemento ") + id, 0));
    }
    private void add(int id, String label, String icon) {
        catalog.put(id, new Item(id, label, getResources().getIdentifier(icon, "drawable", getPackageName())));
    }
}
