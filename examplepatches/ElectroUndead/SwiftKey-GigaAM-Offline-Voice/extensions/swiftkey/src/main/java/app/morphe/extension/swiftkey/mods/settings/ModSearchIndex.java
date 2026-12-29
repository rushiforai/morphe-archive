package app.morphe.extension.swiftkey.mods.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Bilingual (RU + EN + ES) search index covering all SwiftKey Reborn mod settings and screens.
 */
public final class ModSearchIndex {
    public static final String SECTION_GESTURE_ZONES = "GESTURE_ZONES";
    public static final String SECTION_APPEARANCE = "APPEARANCE";
    public static final String SECTION_TYPING = "TYPING";
    public static final String SECTION_THEME_STUDIO = "THEME_STUDIO";
    public static final String SECTION_THEME_CATALOG = "THEME_CATALOG";
    public static final String SECTION_LAYOUT_STUDIO = "LAYOUT_STUDIO";
    public static final String SECTION_GIGAAM = "GIGAAM";
    public static final String SECTION_TOOLBAR = "TOOLBAR";
    public static final String SECTION_MAC_CLIPBOARD = "MAC_CLIPBOARD";
    public static final String SECTION_BACKUP = "BACKUP";
    public static final String SECTION_ABOUT = "ABOUT";

    public static final class Entry {
        public final String id;
        public final String titleRu;
        public final String titleEn;
        public final String titleEs;
        public final String subtitleRu;
        public final String subtitleEn;
        public final String subtitleEs;
        public final String keywords;
        public final String section;

        public Entry(String id,
                     String titleRu, String titleEn, String titleEs,
                     String subtitleRu, String subtitleEn, String subtitleEs,
                     String keywords, String section) {
            this.id = id;
            this.titleRu = titleRu;
            this.titleEn = titleEn;
            this.titleEs = titleEs;
            this.subtitleRu = subtitleRu;
            this.subtitleEn = subtitleEn;
            this.subtitleEs = subtitleEs;
            this.keywords = keywords;
            this.section = section;
        }
    }

    private static final List<Entry> ENTRIES;

    static {
        List<Entry> list = new ArrayList<>();
        list.add(new Entry(
                "gesture_zones",
                "Зоны жестов", "Gesture zones", "Zonas de gestos",
                "Прямоугольные области на клавиатуре для удержания и свайпов вверх/вниз.",
                "Custom rectangular zones for hold and up/down swipe actions.",
                "Zonas rectangulares para gestos de pulsación y deslizamiento.",
                "зоны жестов жесты свайп вверх вниз удержание выделить копировать вставить вырезать undo redo gesture zones hold swipe up down select all copy paste cut",
                SECTION_GESTURE_ZONES));

        list.add(new Entry(
                "liquid_glass",
                "Жидкое стекло (Liquid Glass)", "Liquid Glass", "Liquid Glass",
                "Полупрозрачные стеклянные клавиши с бликами, линзой и поддержкой светлых тем.",
                "Translucent glass keycaps with rim highlights, lens, and light-theme support.",
                "Teclas de cristal translúcidas con brillos, lente y modo claro.",
                "стекло жидкое стекло liquid glass прозрачный блик линза отскок дисперсия frosted glass rim light jelly lens",
                SECTION_APPEARANCE));

        list.add(new Entry(
                "keys_cafe",
                "Эффекты Keys Cafe", "Keys Cafe effects", "Efectos Keys Cafe",
                "Неоновое свечение, акварельная волна, искра и пузырьки при касаниях.",
                "Neon glow, watercolor wave, color sweep, sparks, and bubbles on tap.",
                "Brillo neón, onda acuarela, chispas y burbujas al tocar.",
                "keys cafe кейс кафе эффекты свечение под клавишами неон волна акварель искры пузырьки комета палитра интенсивность neon glow watercolor wave color sweep sparks bubbles comet palette intensity",
                SECTION_APPEARANCE));

        list.add(new Entry(
                "top_bars",
                "Верхние панели (подсказки и тулбар)", "Top bars (candidates & toolbar)", "Barras superiores",
                "Показ/скрытие панели подсказок, высота, размер шрифта и иконок тулбара.",
                "Show/hide candidate bar, strip height, font size, and toolbar icon size.",
                "Mostrar/ocultar barra de sugerencias, altura, fuente e iconos.",
                "верхние панели полоса подсказок подсказки панель тулбар высота шрифт иконки скрыть candidate strip candidate bar toolbar height icon size show hide",
                SECTION_TOOLBAR));

        list.add(new Entry(
                "spacebar_swipe",
                "Свайп по пробелу", "Spacebar swipe", "Deslizar en el espacio",
                "Порог горизонтального свайпа и ограничение угла до ±45°.",
                "Horizontal swipe threshold (%) and ±45° angle lock.",
                "Umbral de deslizamiento horizontal y bloqueo de ángulo ±45°.",
                "пробел свайп по пробелу порог угол смена языка spacebar swipe threshold angle lock language switch 45",
                SECTION_TYPING));

        list.add(new Entry(
                "theme_studio",
                "Студия тем (Theme Studio)", "Theme Studio", "Estudio de temas",
                "Шрифт, синхронизация размеров, отступы, цвета, акцент, иконки и импорт/экспорт.",
                "Font, size sync, spacing, colors, accent, key icons, and import/export.",
                "Fuente, sincronización, espaciado, colores, acento e importar/exportar.",
                "студия тем theme studio шрифт размер синхронизация букв выровнять отступы цвета акцент синий фиолетовый иконки импорт экспорт font size sync spacing color accent icons import export tufi",
                SECTION_THEME_STUDIO));

        list.add(new Entry(
                "seamless_borders",
                "Бесшовные клавиши и границы", "Seamless keys & borders", "Teclas sin bordes",
                "Сплошная сетка без зазоров, цвет, толщина и прозрачность границ.",
                "Zero-gap grid with customizable border color, thickness, and opacity.",
                "Cuadrícula sin huecos con color, grosor y opacidad de bordes.",
                "бесшовные клавиши бесшовный режим без зазоров зазоры границы цвет границ толщина прозрачность seamless keys gap borders border color width opacity tufi",
                SECTION_THEME_STUDIO));

        list.add(new Entry(
                "secondary_hints",
                "Допсимволы и выравнивание", "Secondary hints & alignment", "Símbolos secundarios",
                "Размер, сдвиг, выравнивание и поклавишная настройка допсимволов.",
                "Size, offset, alignment, and per-key secondary character editing.",
                "Tamaño, desplazamiento, alineación y edición por tecla.",
                "допсимволы дополнительные символы выравнивание микрофон размер подсказки на клавише secondary hints alignment offset per-key mic icon",
                SECTION_THEME_STUDIO));

        list.add(new Entry(
                "theme_catalog",
                "Галерея тем и раскладок", "Theme & layout catalog", "Catálogo de temas y teclados",
                "Поиск, сетка/список, живые превью, «Мои темы» и импорт My Keyboard.",
                "Search, grid/list view, live previews, My themes, and My Keyboard import.",
                "Búsqueda, vista cuadrícula/lista, vistas previas y My Keyboard.",
                "галерея тем каталог мои темы my keyboard skin импорт theme catalog gallery my themes",
                SECTION_THEME_CATALOG));

        list.add(new Entry(
                "layout_studio",
                "Редактор раскладок (Layout Studio)", "Layout Studio", "Layout Studio",
                "Визуальный редактор клавиш, рядов, пресетов и импорт/экспорт раскладок.",
                "Visual key and row editor, presets, and layout import/export.",
                "Editor visual de teclas, filas y distribuciones.",
                "редактор раскладок раскладка layout studio клавиши ряды пресеты kirhe tanh arrows стрелки импорт экспорт действия клавиш копировать вставить вырезать undo смена языка key actions custom action",
                SECTION_LAYOUT_STUDIO));

        list.add(new Entry(
                "gigaam_voice",
                "Голосовой ввод GigaAM", "GigaAM voice input", "Dictado por voz GigaAM",
                "Офлайн-диктовка (ONNX / GGUF), модели и режим работы микрофона.",
                "Offline dictation (ONNX / GGUF), models, and microphone engine mode.",
                "Dictado sin conexión (ONNX / GGUF), modelos y modo.",
                "голос голосовой ввод диктовка микрофон офлайн gigaam onnx gguf voice input dictation microphone offline",
                SECTION_GIGAAM));

        list.add(new Entry(
                "text_edit_panel",
                "Панель редактирования текста", "Text editing panel", "Panel de edición de texto",
                "Свайп вниз по пробелу для курсора, выделения и буфера обмена.",
                "Swipe down on spacebar for cursor, selection, and clipboard panel.",
                "Desliza abajo en espacio para cursor, selección y portapapeles.",
                "панель редактирования курсор выделение буфер обмена свайп вниз text edit panel cursor selection clipboard",
                SECTION_TYPING));

        list.add(new Entry(
                "two_thumb",
                "Ввод двумя пальцами", "Two-thumb typing mode", "Escritura con dos pulgares",
                "Ускоренный набор двумя большими пальцами без случайных свайпов.",
                "Fast two-thumb typing mode preventing accidental Flow swipes.",
                "Escritura rápida con dos pulgares sin deslizamientos accidentales.",
                "два пальца двумя пальцами two thumb typing mode",
                SECTION_TYPING));

        list.add(new Entry(
                "flow_sensitivity",
                "Чувствительность Flow", "Flow sensitivity", "Sensibilidad de Flow",
                "Настройка порога распознавания непрерывного ввода (свайп-ввод).",
                "Threshold tuning for continuous swipe typing (Flow).",
                "Ajuste del umbral para escritura gestual (Flow).",
                "чувствительность flow флов свайп ввод порог sensitivity swipe typing",
                SECTION_TYPING));

        list.add(new Entry(
                "rainbow_trail",
                "Радужный след (Rainbow trail)", "Rainbow swipe trail", "Rastro arcoíris",
                "Цветной след при непрерывном вводе Flow.",
                "Colorful trail drawn while Flow-swiping.",
                "Rastro colorido al deslizar en Flow.",
                "радужный след rainbow swipe trail flow след",
                SECTION_APPEARANCE));

        list.add(new Entry(
                "watermark_hints",
                "Водяные знаки подсказок", "Hint watermarks", "Marcas de agua de símbolos",
                "Подсвеченные фоновые символы на клавишах (нужны «Символы при долгом нажатии»).",
                "Subtle watermark hints on keys (requires native Long-press symbols).",
                "Símbolos tenues en teclas (requiere símbolos de pulsación larga).",
                "водяные знаки подсказки watermark hints long-press symbols символы при долгом нажатии",
                SECTION_APPEARANCE));

        list.add(new Entry(
                "key_press_ripple",
                "Рябь при нажатии", "Key press ripple", "Onda al pulsar",
                "Круговая волна от нажатия клавиши (прозрачность поверх клавиш без Liquid Glass).",
                "Circular ripple on key press (over-keys opacity applies when Liquid Glass is OFF).",
                "Onda circular al pulsar una tecla.",
                "рябь волна нажатие key press ripple opacity",
                SECTION_APPEARANCE));

        list.add(new Entry(
                "capital_i",
                "Автоматическая заглавная I", "Automatic capital I", "I mayúscula automática",
                "Автозамена строчной английской i на I.",
                "Automatically capitalizes standalone English 'i'.",
                "Pone en mayúscula la 'i' inglesa.",
                "заглавная i capital i английская автозамена",
                SECTION_TYPING));

        list.add(new Entry(
                "toolbar_settings",
                "Панель инструментов", "Toolbar settings", "Barra de herramientas",
                "Выбор элементов, их количество и порядок на панели.",
                "Choose items, count, and order on the toolbar.",
                "Elige los elementos, cantidad y orden de la barra.",
                "панель инструментов тулбар порядок кнопки иконки toolbar settings",
                SECTION_TOOLBAR));

        list.add(new Entry(
                "mac_clipboard",
                "Буфер обмена с Mac", "Mac clipboard sync", "Portapapeles con el Mac",
                "Синхронизация буфера обмена между телефоном и Mac.",
                "Sync clipboard text between phone and Mac.",
                "Sincroniza el portapapeles entre el teléfono y el Mac.",
                "буфер обмена mac синхронизация clipboard sync",
                SECTION_MAC_CLIPBOARD));

        list.add(new Entry(
                "backup_reset",
                "Бэкап и сброс", "Backup & reset", "Copia y restablecer",
                "Экспорт/импорт настроек, тем и раскладок в ZIP, полный сброс мода.",
                "Export or restore settings, themes, and layouts as ZIP, or reset all.",
                "Exporta o restaura ajustes, temas y distribuciones en ZIP.",
                "бэкап резервная копия экспорт импорт zip сброс backup reset restore",
                SECTION_BACKUP));

        list.add(new Entry(
                "about",
                "О SwiftKey Reborn", "About SwiftKey Reborn", "Acerca de SwiftKey Reborn",
                "Автор, обновления, GitHub, Telegram и источник Morphe.",
                "Author, updates, GitHub, Telegram, and Morphe patches source.",
                "Autor, actualizaciones, GitHub, Telegram y fuente Morphe.",
                "о моде автор обновления github telegram morphe about support поддержка",
                SECTION_ABOUT));

        ENTRIES = Collections.unmodifiableList(list);
    }

    private ModSearchIndex() {}

    public static List<Entry> all() {
        return ENTRIES;
    }

    public static List<Entry> search(String query) {
        if (query == null) return Collections.emptyList();
        String trimmed = query.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) return Collections.emptyList();
        String[] tokens = trimmed.split("\\s+");
        List<Entry> results = new ArrayList<>();
        for (Entry e : ENTRIES) {
            String haystack = (e.titleRu + " " + e.titleEn + " " + e.titleEs + " "
                    + e.subtitleRu + " " + e.subtitleEn + " " + e.subtitleEs + " "
                    + e.keywords).toLowerCase(Locale.ROOT);
            boolean matchedAll = true;
            for (String tok : tokens) {
                if (!haystack.contains(tok)) {
                    matchedAll = false;
                    break;
                }
            }
            if (matchedAll) {
                results.add(e);
            }
        }
        return results;
    }
}
