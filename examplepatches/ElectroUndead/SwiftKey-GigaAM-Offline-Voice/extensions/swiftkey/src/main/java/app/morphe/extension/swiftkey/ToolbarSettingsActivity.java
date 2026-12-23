package app.morphe.extension.swiftkey;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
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
    private boolean dark;
    private int textColor;
    private int mutedColor;
    private int cardColor;
    private LinearLayout rows;
    private TextView count;
    private Switch toggle;
    private SharedPreferences preferences;

    static final class Item {
        final int id;
        final String label;
        final int icon;
        Item(int id, String label, int icon) { this.id = id; this.label = label; this.icon = icon; }
    }

    @Override public void onCreate(Bundle state) {
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        preferences = ToolbarHooks.prefs(this);
        selected = ToolbarSelection.parse(state == null ? preferences.getString("order", "2,4,0")
            : state.getString("order", "2,4,0"));
        if (selected.isEmpty()) selected.add(0);
        enabled = state == null ? preferences.getBoolean("enabled", false) : state.getBoolean("enabled");
        loadCatalog();
        textColor = dark ? Color.rgb(237, 242, 245) : Color.rgb(26, 37, 44);
        mutedColor = dark ? Color.rgb(167, 182, 191) : Color.rgb(88, 106, 116);
        cardColor = dark ? Color.rgb(29, 39, 47) : Color.rgb(238, 244, 246);
        buildScreen();
    }

    @Override public void onSaveInstanceState(Bundle state) {
        state.putString("order", ToolbarSelection.encode(selected));
        state.putBoolean("enabled", enabled);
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
        LinearLayout root = column();
        root.setBackgroundColor(dark ? Color.rgb(16, 24, 31) : Color.WHITE);
        root.setPadding(dp(20), 0, dp(20), 0);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(dp(20) + insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                dp(20) + insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL);
        Button back = button("‹", view -> finish()); back.setContentDescription(I18n.tr("Назад", "Back", "Atrás"));
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        header.addView(text(I18n.tr("Элементы панели", "Toolbar items", "Elementos de la barra"), 21, true), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(header);

        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout body = column();
        TextView intro = text(I18n.tr(
            "Выберите только те элементы, которые хотите показывать. Можно оставить меньше шести.",
            "Choose only the items you want to show. You can keep fewer than six.",
            "Elige solo los elementos que quieras mostrar. Puedes dejar menos de seis."), 15, false);
        intro.setTextColor(mutedColor); body.addView(intro);
        toggle = new Switch(this); toggle.setText(I18n.tr("Использовать мою панель", "Use my toolbar", "Usar mi barra")); toggle.setTextSize(17);
        toggle.setTextColor(textColor); toggle.setMinHeight(dp(56)); toggle.setChecked(enabled);
        toggle.setOnCheckedChangeListener((button, checked) -> enabled = checked);
        body.addView(toggle);
        count = text("", 14, true); body.addView(count);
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
        footer.addView(button(I18n.tr("Сохранить изменения", "Save changes", "Guardar cambios"), view -> save()));
        footer.addView(button(I18n.tr("Сбросить панель SwiftKey", "Reset SwiftKey toolbar", "Restablecer la barra de SwiftKey"), view -> new AlertDialog.Builder(this)
            .setTitle(I18n.tr("Сбросить панель?", "Reset the toolbar?", "¿Restablecer la barra?"))
            .setMessage(I18n.tr(
                "SwiftKey снова будет сам управлять элементами и порядком на панели.",
                "SwiftKey will manage the toolbar items and their order again.",
                "SwiftKey volverá a decidir los elementos de la barra y su orden."))
            .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
            .setPositiveButton(I18n.tr("Сбросить", "Reset", "Restablecer"), (dialog, which) -> {
                preferences.edit().remove("order").putBoolean("enabled", false).apply();
                ToolbarHooks.refresh(); finish();
            }).show()));
        root.addView(footer); setContentView(root); root.requestApplyInsets();
        renderRows();
    }

    private void renderRows() {
        rows.removeAllViews();
        count.setText(I18n.tr("Выбрано элементов: ", "Items selected: ", "Elementos elegidos: ") + selected.size());
        rows.addView(text(I18n.tr("На вашей панели", "On your toolbar", "En tu barra"), 16, true));
        for (int i = 0; i < selected.size(); i++) {
            Item item = catalog.get(selected.get(i));
            if (item != null) rows.addView(itemRow(item, i));
        }
        rows.addView(text(I18n.tr("Ещё элементы", "More items", "Más elementos"), 16, true));
        for (Item item : catalog.values()) if (!selected.contains(item.id)) rows.addView(itemRow(item, -1));
    }

    private LinearLayout itemRow(Item item, int position) {
        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(cardColor);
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
            toggle.setChecked(true); renderRows();
        });
        if (position >= 0) {
            Button up = button("↑", view -> move(position, -1));
            up.setContentDescription(I18n.tr("Переместить " + displayLabel + " раньше", "Move " + displayLabel + " up", "Subir " + displayLabel)); up.setEnabled(position > 0);
            Button down = button("↓", view -> move(position, 1));
            down.setContentDescription(I18n.tr("Переместить " + displayLabel + " позже", "Move " + displayLabel + " down", "Bajar " + displayLabel)); down.setEnabled(position < selected.size() - 1);
            row.addView(up, new LinearLayout.LayoutParams(dp(48), dp(48)));
            row.addView(down, new LinearLayout.LayoutParams(dp(48), dp(48)));
        }
        return row;
    }

    private void move(int position, int offset) {
        int target = position + offset;
        if (target < 0 || target >= selected.size()) return;
        Integer id = selected.remove(position); selected.add(target, id);
        toggle.setChecked(true); renderRows();
    }
    private void save() {
        preferences.edit().putString("order", ToolbarSelection.encode(selected)).putBoolean("enabled", enabled).apply();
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
        // Keep an unknown saved entry visible so the user can remove it.
        for (int id : selected) if (!catalog.containsKey(id)) catalog.put(id, new Item(id, I18n.tr("Элемент ", "Item ", "Elemento ") + id, 0));
    }
    private void add(int id, String label, String icon) {
        catalog.put(id, new Item(id, label, getResources().getIdentifier(icon, "drawable", getPackageName())));
    }
}
