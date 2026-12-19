package app.tikkamasalla.stremio.subs;

import java.util.Locale;

/**
 * UI strings of the subtitle font folder screen/row and "Load from device" (no Android dependencies, host-testable).
 * Languages: en (fallback), ko, ja, zh-Hans, zh-Hant, es, ru. Strings with placeholders use %s / %d via {@link #f}.
 */
public final class SubI18n {
    private SubI18n() {}

    /** Column order of {@link #S}. */
    public static final String[] LANGS = {"en", "ko", "ja", "zh-Hans", "zh-Hant", "es", "ru"};
    static final int EN = 0, KO = 1, JA = 2, ZH_HANS = 3, ZH_HANT = 4, ES = 5, RU = 6;

    public static final int TITLE = 0;
    public static final int INTRO = 1;
    public static final int PERMISSION = 2;
    public static final int FOLDER = 3;
    public static final int TAP_TO_CHOOSE = 4;
    public static final int PATH_HINT = 5;
    public static final int USE = 6;
    public static final int USE_FOLDER = 7;
    public static final int STATUS = 8;
    public static final int RESET = 9;
    public static final int CHANGES_NOTE = 10;
    public static final int ALREADY_GRANTED = 11;
    public static final int CANNOT_OPEN_PERMISSION = 12;
    public static final int NO_FOLDER_PICKER = 13;
    public static final int NO_FILE_PATH = 14;
    public static final int TYPE_FULL_PATH = 15;
    public static final int ACCESS_GRANTED = 16;
    public static final int ACCESS_NEEDED = 17;
    public static final int NOT_SET = 18;
    public static final int CHOOSE_FOLDER = 19;
    public static final int SCANNING = 20;
    public static final int PATH = 21;
    public static final int FONT_FILES = 22;
    public static final int NO_PERMISSION = 23;
    public static final int FOLDER_UNREADABLE = 24;
    public static final int NO_FONT_FILES = 25;
    public static final int OFF_STOCK = 26;
    public static final int ACTIVE = 27;
    public static final int NOT_ACTIVE = 28;
    public static final int SUMMARY_OFF = 29;
    public static final int LANG_FONT_FOLDER = 30;
    public static final int LANG_LOAD_FROM_DEVICE = 31;
    public static final int LOAD_FAILED = 32;
    public static final int LOADED = 33;
    public static final int LOADED_MORE = 34;
    public static final int APPLY_FAILED = 35;
    public static final int ON = 36;
    public static final int OFF = 37;
    public static final int UNSUPPORTED_FILE = 38;
    public static final int NO_FILE_PICKER = 39;
    public static final int SETTINGS_DESC = 40;

    private static final String[][] S = {
        { // TITLE
            "Subtitle font folder",
            "\uC790\uB9C9 \uD3F0\uD2B8 \uD3F4\uB354",
            "\u5B57\u5E55\u30D5\u30A9\u30F3\u30C8\u30D5\u30A9\u30EB\u30C0",
            "\u5B57\u5E55\u5B57\u4F53\u6587\u4EF6\u5939",
            "\u5B57\u5E55\u5B57\u578B\u8CC7\u6599\u593E",
            "Carpeta de fuentes de subt\u00EDtulos",
            "\u041F\u0430\u043F\u043A\u0430 \u0448\u0440\u0438\u0444\u0442\u043E\u0432 \u0441\u0443\u0431\u0442\u0438\u0442\u0440\u043E\u0432" },
        { // INTRO
            "ASS/SSA subtitles use the fonts (.ttf .otf .ttc) in this folder (mpv, ExoPlayer ASS, VLC). Subfolders are included.",
            "ASS/SSA \uC790\uB9C9\uC774 \uC774 \uD3F4\uB354\uC758 \uAE00\uAF34(.ttf .otf .ttc)\uC744 \uC0AC\uC6A9\uD569\uB2C8\uB2E4 (mpv, ExoPlayer ASS, VLC). \uD558\uC704 \uD3F4\uB354\uB3C4 \uD3EC\uD568\uB429\uB2C8\uB2E4.",
            "ASS/SSA \u5B57\u5E55\u306F\u3053\u306E\u30D5\u30A9\u30EB\u30C0\u5185\u306E\u30D5\u30A9\u30F3\u30C8\uFF08.ttf .otf .ttc\uFF09\u3092\u4F7F\u7528\u3057\u307E\u3059\uFF08mpv\u3001ExoPlayer ASS\u3001VLC\uFF09\u3002\u30B5\u30D6\u30D5\u30A9\u30EB\u30C0\u3082\u542B\u307E\u308C\u307E\u3059\u3002",
            "ASS/SSA \u5B57\u5E55\u5C06\u4F7F\u7528\u6B64\u6587\u4EF6\u5939\u4E2D\u7684\u5B57\u4F53\uFF08.ttf .otf .ttc\uFF09\uFF08mpv\u3001ExoPlayer ASS\u3001VLC\uFF09\u3002\u5305\u62EC\u5B50\u6587\u4EF6\u5939\u3002",
            "ASS/SSA \u5B57\u5E55\u6703\u4F7F\u7528\u6B64\u8CC7\u6599\u593E\u4E2D\u7684\u5B57\u578B\uFF08.ttf .otf .ttc\uFF09\uFF08mpv\u3001ExoPlayer ASS\u3001VLC\uFF09\u3002\u5305\u542B\u5B50\u8CC7\u6599\u593E\u3002",
            "Los subt\u00EDtulos ASS/SSA usan las fuentes (.ttf .otf .ttc) de esta carpeta (mpv, ExoPlayer ASS, VLC). Se incluyen las subcarpetas.",
            "\u0421\u0443\u0431\u0442\u0438\u0442\u0440\u044B ASS/SSA \u0438\u0441\u043F\u043E\u043B\u044C\u0437\u0443\u044E\u0442 \u0448\u0440\u0438\u0444\u0442\u044B (.ttf .otf .ttc) \u0438\u0437 \u044D\u0442\u043E\u0439 \u043F\u0430\u043F\u043A\u0438 (mpv, ExoPlayer ASS, VLC). \u0412\u043B\u043E\u0436\u0435\u043D\u043D\u044B\u0435 \u043F\u0430\u043F\u043A\u0438 \u0442\u043E\u0436\u0435 \u0443\u0447\u0438\u0442\u044B\u0432\u0430\u044E\u0442\u0441\u044F." },
        { // PERMISSION
            "Permission",
            "\uAD8C\uD55C",
            "\u6A29\u9650",
            "\u6743\u9650",
            "\u6B0A\u9650",
            "Permiso",
            "\u0420\u0430\u0437\u0440\u0435\u0448\u0435\u043D\u0438\u0435" },
        { // FOLDER
            "Folder",
            "\uD3F4\uB354",
            "\u30D5\u30A9\u30EB\u30C0",
            "\u6587\u4EF6\u5939",
            "\u8CC7\u6599\u593E",
            "Carpeta",
            "\u041F\u0430\u043F\u043A\u0430" },
        { // TAP_TO_CHOOSE
            "Tap to choose a folder",
            "\uB20C\uB7EC\uC11C \uD3F4\uB354 \uC120\uD0DD",
            "\u30BF\u30C3\u30D7\u3057\u3066\u30D5\u30A9\u30EB\u30C0\u3092\u9078\u629E",
            "\u70B9\u6309\u4EE5\u9009\u62E9\u6587\u4EF6\u5939",
            "\u8F15\u89F8\u4EE5\u9078\u64C7\u8CC7\u6599\u593E",
            "Toca para elegir una carpeta",
            "\u041D\u0430\u0436\u043C\u0438\u0442\u0435, \u0447\u0442\u043E\u0431\u044B \u0432\u044B\u0431\u0440\u0430\u0442\u044C \u043F\u0430\u043F\u043A\u0443" },
        { // PATH_HINT
            "Or type a path: /storage/emulated/0/Fonts",
            "\uC9C1\uC811 \uC785\uB825: /storage/emulated/0/Fonts",
            "\u30D1\u30B9\u3092\u76F4\u63A5\u5165\u529B: /storage/emulated/0/Fonts",
            "\u6216\u8F93\u5165\u8DEF\u5F84\uFF1A/storage/emulated/0/Fonts",
            "\u6216\u8F38\u5165\u8DEF\u5F91\uFF1A/storage/emulated/0/Fonts",
            "O escribe una ruta: /storage/emulated/0/Fonts",
            "\u0418\u043B\u0438 \u0432\u0432\u0435\u0434\u0438\u0442\u0435 \u043F\u0443\u0442\u044C: /storage/emulated/0/Fonts" },
        { // USE
            "Use",
            "\uC801\uC6A9",
            "\u9069\u7528",
            "\u5E94\u7528",
            "\u5957\u7528",
            "Aplicar",
            "\u041F\u0440\u0438\u043C\u0435\u043D\u0438\u0442\u044C" },
        { // USE_FOLDER
            "Use the folder",
            "\uC0AC\uC6A9",
            "\u30D5\u30A9\u30EB\u30C0\u3092\u4F7F\u7528",
            "\u4F7F\u7528\u6B64\u6587\u4EF6\u5939",
            "\u4F7F\u7528\u6B64\u8CC7\u6599\u593E",
            "Usar la carpeta",
            "\u0418\u0441\u043F\u043E\u043B\u044C\u0437\u043E\u0432\u0430\u0442\u044C \u043F\u0430\u043F\u043A\u0443" },
        { // STATUS
            "Status",
            "\uC0C1\uD0DC",
            "\u72B6\u614B",
            "\u72B6\u6001",
            "\u72C0\u614B",
            "Estado",
            "\u0421\u043E\u0441\u0442\u043E\u044F\u043D\u0438\u0435" },
        { // RESET
            "Reset",
            "\uCD08\uAE30\uD654",
            "\u30EA\u30BB\u30C3\u30C8",
            "\u91CD\u7F6E",
            "\u91CD\u8A2D",
            "Restablecer",
            "\u0421\u0431\u0440\u043E\u0441\u0438\u0442\u044C" },
        { // CHANGES_NOTE
            "Changes apply when playback is (re)started. Back to return.",
            "\uBCC0\uACBD \uC0AC\uD56D\uC740 \uC7AC\uC0DD\uC744 \uB2E4\uC2DC \uC2DC\uC791\uD558\uBA74 \uC801\uC6A9\uB429\uB2C8\uB2E4. \uB4A4\uB85C \uAC00\uAE30\uB85C \uB3CC\uC544\uAC11\uB2C8\uB2E4.",
            "\u5909\u66F4\u306F\u518D\u751F\u3092\u958B\u59CB\u3057\u76F4\u3059\u3068\u53CD\u6620\u3055\u308C\u307E\u3059\u3002\u623B\u308B\u3067\u524D\u306E\u753B\u9762\u306B\u623B\u308A\u307E\u3059\u3002",
            "\u66F4\u6539\u5C06\u5728\u91CD\u65B0\u5F00\u59CB\u64AD\u653E\u65F6\u751F\u6548\u3002\u6309\u8FD4\u56DE\u952E\u8FD4\u56DE\u3002",
            "\u8B8A\u66F4\u6703\u5728\u91CD\u65B0\u958B\u59CB\u64AD\u653E\u6642\u751F\u6548\u3002\u6309\u8FD4\u56DE\u9375\u8FD4\u56DE\u3002",
            "Los cambios se aplican al (re)iniciar la reproducci\u00F3n. Pulsa Atr\u00E1s para volver.",
            "\u0418\u0437\u043C\u0435\u043D\u0435\u043D\u0438\u044F \u043F\u0440\u0438\u043C\u0435\u043D\u044F\u0442\u0441\u044F \u043F\u0440\u0438 (\u043F\u0435\u0440\u0435)\u0437\u0430\u043F\u0443\u0441\u043A\u0435 \u0432\u043E\u0441\u043F\u0440\u043E\u0438\u0437\u0432\u0435\u0434\u0435\u043D\u0438\u044F. \u041D\u0430\u0436\u043C\u0438\u0442\u0435 \u00AB\u041D\u0430\u0437\u0430\u0434\u00BB, \u0447\u0442\u043E\u0431\u044B \u0432\u0435\u0440\u043D\u0443\u0442\u044C\u0441\u044F." },
        { // ALREADY_GRANTED
            "Already granted",
            "\uC774\uBBF8 \uD5C8\uC6A9\uB428",
            "\u3059\u3067\u306B\u8A31\u53EF\u3055\u308C\u3066\u3044\u307E\u3059",
            "\u5DF2\u6388\u4E88\u6743\u9650",
            "\u5DF2\u6388\u4E88\u6B0A\u9650",
            "Ya concedido",
            "\u0423\u0436\u0435 \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043D\u043E" },
        { // CANNOT_OPEN_PERMISSION
            "Cannot open the permission screen",
            "\uAD8C\uD55C \uD654\uBA74\uC744 \uC5F4 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4",
            "\u6A29\u9650\u306E\u753B\u9762\u3092\u958B\u3051\u307E\u305B\u3093",
            "\u65E0\u6CD5\u6253\u5F00\u6743\u9650\u8BBE\u7F6E\u9875\u9762",
            "\u7121\u6CD5\u958B\u555F\u6B0A\u9650\u8A2D\u5B9A\u756B\u9762",
            "No se puede abrir la pantalla de permisos",
            "\u041D\u0435 \u0443\u0434\u0430\u043B\u043E\u0441\u044C \u043E\u0442\u043A\u0440\u044B\u0442\u044C \u044D\u043A\u0440\u0430\u043D \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043D\u0438\u0439" },
        { // NO_FOLDER_PICKER
            "No folder picker available. Type the path instead.",
            "\uD3F4\uB354 \uC120\uD0DD\uAE30\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4. \uACBD\uB85C\uB97C \uC9C1\uC811 \uC785\uB825\uD558\uC138\uC694.",
            "\u30D5\u30A9\u30EB\u30C0\u9078\u629E\u753B\u9762\u3092\u958B\u3051\u307E\u305B\u3093\u3002\u30D1\u30B9\u3092\u76F4\u63A5\u5165\u529B\u3057\u3066\u304F\u3060\u3055\u3044\u3002",
            "\u6CA1\u6709\u53EF\u7528\u7684\u6587\u4EF6\u5939\u9009\u62E9\u5668\uFF0C\u8BF7\u76F4\u63A5\u8F93\u5165\u8DEF\u5F84\u3002",
            "\u6C92\u6709\u53EF\u7528\u7684\u8CC7\u6599\u593E\u9078\u64C7\u5668\uFF0C\u8ACB\u76F4\u63A5\u8F38\u5165\u8DEF\u5F91\u3002",
            "No hay ning\u00FAn selector de carpetas disponible. Escribe la ruta.",
            "\u041D\u0435\u0442 \u0441\u0440\u0435\u0434\u0441\u0442\u0432\u0430 \u0432\u044B\u0431\u043E\u0440\u0430 \u043F\u0430\u043F\u043A\u0438. \u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u043F\u0443\u0442\u044C \u0432\u0440\u0443\u0447\u043D\u0443\u044E." },
        { // NO_FILE_PATH
            "This location has no file path. Pick a folder on internal storage or an SD card, or type the path.",
            "\uC774 \uC704\uCE58\uB294 \uC2E4\uC81C \uACBD\uB85C\uB85C \uBC14\uAFC0 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4. \uB0B4\uBD80 \uC800\uC7A5\uC18C/SD\uCE74\uB4DC \uD3F4\uB354\uB97C \uACE0\uB974\uAC70\uB098 \uACBD\uB85C\uB97C \uC785\uB825\uD558\uC138\uC694.",
            "\u3053\u306E\u5834\u6240\u306B\u306F\u30D5\u30A1\u30A4\u30EB\u30D1\u30B9\u304C\u3042\u308A\u307E\u305B\u3093\u3002\u5185\u90E8\u30B9\u30C8\u30EC\u30FC\u30B8\u307E\u305F\u306FSD\u30AB\u30FC\u30C9\u306E\u30D5\u30A9\u30EB\u30C0\u3092\u9078\u3076\u304B\u3001\u30D1\u30B9\u3092\u5165\u529B\u3057\u3066\u304F\u3060\u3055\u3044\u3002",
            "\u6B64\u4F4D\u7F6E\u6CA1\u6709\u6587\u4EF6\u8DEF\u5F84\u3002\u8BF7\u9009\u62E9\u5185\u90E8\u5B58\u50A8\u6216 SD \u5361\u4E0A\u7684\u6587\u4EF6\u5939\uFF0C\u6216\u76F4\u63A5\u8F93\u5165\u8DEF\u5F84\u3002",
            "\u6B64\u4F4D\u7F6E\u6C92\u6709\u6A94\u6848\u8DEF\u5F91\u3002\u8ACB\u9078\u64C7\u5167\u90E8\u5132\u5B58\u7A7A\u9593\u6216 SD \u5361\u4E0A\u7684\u8CC7\u6599\u593E\uFF0C\u6216\u76F4\u63A5\u8F38\u5165\u8DEF\u5F91\u3002",
            "Esta ubicaci\u00F3n no tiene ruta de archivo. Elige una carpeta del almacenamiento interno o de una tarjeta SD, o escribe la ruta.",
            "\u0423 \u044D\u0442\u043E\u0433\u043E \u0440\u0430\u0441\u043F\u043E\u043B\u043E\u0436\u0435\u043D\u0438\u044F \u043D\u0435\u0442 \u043F\u0443\u0442\u0438 \u043A \u0444\u0430\u0439\u043B\u0443. \u0412\u044B\u0431\u0435\u0440\u0438\u0442\u0435 \u043F\u0430\u043F\u043A\u0443 \u0432\u043E \u0432\u043D\u0443\u0442\u0440\u0435\u043D\u043D\u0435\u0439 \u043F\u0430\u043C\u044F\u0442\u0438 \u0438\u043B\u0438 \u043D\u0430 SD-\u043A\u0430\u0440\u0442\u0435 \u043B\u0438\u0431\u043E \u0432\u0432\u0435\u0434\u0438\u0442\u0435 \u043F\u0443\u0442\u044C." },
        { // TYPE_FULL_PATH
            "Type a full path starting with /",
            "/\uB85C \uC2DC\uC791\uD558\uB294 \uC804\uCCB4 \uACBD\uB85C\uB97C \uC785\uB825\uD558\uC138\uC694",
            "/ \u3067\u59CB\u307E\u308B\u30D5\u30EB\u30D1\u30B9\u3092\u5165\u529B\u3057\u3066\u304F\u3060\u3055\u3044",
            "\u8BF7\u8F93\u5165\u4EE5 / \u5F00\u5934\u7684\u5B8C\u6574\u8DEF\u5F84",
            "\u8ACB\u8F38\u5165\u4EE5 / \u958B\u982D\u7684\u5B8C\u6574\u8DEF\u5F91",
            "Escribe una ruta completa que empiece por /",
            "\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u043F\u043E\u043B\u043D\u044B\u0439 \u043F\u0443\u0442\u044C, \u043D\u0430\u0447\u0438\u043D\u0430\u044E\u0449\u0438\u0439\u0441\u044F \u0441 /" },
        { // ACCESS_GRANTED
            "\u2705 All files access granted",
            "\u2705 \uBAA8\uB4E0 \uD30C\uC77C \uC811\uADFC \uD5C8\uC6A9\uB428",
            "\u2705 \u3059\u3079\u3066\u306E\u30D5\u30A1\u30A4\u30EB\u3078\u306E\u30A2\u30AF\u30BB\u30B9\u3092\u8A31\u53EF\u6E08\u307F",
            "\u2705 \u5DF2\u6388\u4E88\u6240\u6709\u6587\u4EF6\u8BBF\u95EE\u6743\u9650",
            "\u2705 \u5DF2\u6388\u4E88\u6240\u6709\u6A94\u6848\u5B58\u53D6\u6B0A",
            "\u2705 Acceso a todos los archivos concedido",
            "\u2705 \u0414\u043E\u0441\u0442\u0443\u043F \u043A\u043E \u0432\u0441\u0435\u043C \u0444\u0430\u0439\u043B\u0430\u043C \u0440\u0430\u0437\u0440\u0435\u0448\u0451\u043D" },
        { // ACCESS_NEEDED
            "\u26A0\uFE0F All files access needed \u2014 tap to grant",
            "\u26A0\uFE0F \uBAA8\uB4E0 \uD30C\uC77C \uC811\uADFC \uAD8C\uD55C \uD544\uC694 \u2014 \uB20C\uB7EC\uC11C \uD5C8\uC6A9",
            "\u26A0\uFE0F \u3059\u3079\u3066\u306E\u30D5\u30A1\u30A4\u30EB\u3078\u306E\u30A2\u30AF\u30BB\u30B9\u304C\u5FC5\u8981 \u2014 \u30BF\u30C3\u30D7\u3057\u3066\u8A31\u53EF",
            "\u26A0\uFE0F \u9700\u8981\u6240\u6709\u6587\u4EF6\u8BBF\u95EE\u6743\u9650 \u2014 \u70B9\u6309\u4EE5\u6388\u4E88",
            "\u26A0\uFE0F \u9700\u8981\u6240\u6709\u6A94\u6848\u5B58\u53D6\u6B0A \u2014 \u8F15\u89F8\u4EE5\u6388\u4E88",
            "\u26A0\uFE0F Se necesita acceso a todos los archivos \u2014 toca para concederlo",
            "\u26A0\uFE0F \u041D\u0443\u0436\u0435\u043D \u0434\u043E\u0441\u0442\u0443\u043F \u043A\u043E \u0432\u0441\u0435\u043C \u0444\u0430\u0439\u043B\u0430\u043C \u2014 \u043D\u0430\u0436\u043C\u0438\u0442\u0435, \u0447\u0442\u043E\u0431\u044B \u0440\u0430\u0437\u0440\u0435\u0448\u0438\u0442\u044C" },
        { // NOT_SET
            "Not set",
            "\uC124\uC815 \uC548 \uB428",
            "\u672A\u8A2D\u5B9A",
            "\u672A\u8BBE\u7F6E",
            "\u672A\u8A2D\u5B9A",
            "Sin configurar",
            "\u041D\u0435 \u0437\u0430\u0434\u0430\u043D\u043E" },
        { // CHOOSE_FOLDER
            "Choose a folder. Only the stock fonts are used now.",
            "\uD3F4\uB354\uB97C \uACE0\uB974\uC138\uC694. \uC9C0\uAE08\uC740 \uAE30\uBCF8 \uAE00\uAF34\uB9CC \uC0AC\uC6A9\uD569\uB2C8\uB2E4.",
            "\u30D5\u30A9\u30EB\u30C0\u3092\u9078\u629E\u3057\u3066\u304F\u3060\u3055\u3044\u3002\u73FE\u5728\u306F\u6A19\u6E96\u30D5\u30A9\u30F3\u30C8\u306E\u307F\u4F7F\u7528\u3057\u3066\u3044\u307E\u3059\u3002",
            "\u8BF7\u9009\u62E9\u6587\u4EF6\u5939\u3002\u5F53\u524D\u4EC5\u4F7F\u7528\u5185\u7F6E\u5B57\u4F53\u3002",
            "\u8ACB\u9078\u64C7\u8CC7\u6599\u593E\u3002\u76EE\u524D\u50C5\u4F7F\u7528\u5167\u5EFA\u5B57\u578B\u3002",
            "Elige una carpeta. Ahora solo se usan las fuentes integradas.",
            "\u0412\u044B\u0431\u0435\u0440\u0438\u0442\u0435 \u043F\u0430\u043F\u043A\u0443. \u0421\u0435\u0439\u0447\u0430\u0441 \u0438\u0441\u043F\u043E\u043B\u044C\u0437\u0443\u044E\u0442\u0441\u044F \u0442\u043E\u043B\u044C\u043A\u043E \u0432\u0441\u0442\u0440\u043E\u0435\u043D\u043D\u044B\u0435 \u0448\u0440\u0438\u0444\u0442\u044B." },
        { // SCANNING
            "Scanning\u2026",
            "\uAC80\uC0AC \uC911\u2026",
            "\u30B9\u30AD\u30E3\u30F3\u4E2D\u2026",
            "\u6B63\u5728\u626B\u63CF\u2026",
            "\u6B63\u5728\u6383\u63CF\u2026",
            "Analizando\u2026",
            "\u0421\u043A\u0430\u043D\u0438\u0440\u043E\u0432\u0430\u043D\u0438\u0435\u2026" },
        { // PATH
            "Path: %s",
            "\uACBD\uB85C: %s",
            "\u30D1\u30B9: %s",
            "\u8DEF\u5F84\uFF1A%s",
            "\u8DEF\u5F91\uFF1A%s",
            "Ruta: %s",
            "\u041F\u0443\u0442\u044C: %s" },
        { // FONT_FILES
            "Font files: %s",
            "\uAE00\uAF34 \uD30C\uC77C: %s",
            "\u30D5\u30A9\u30F3\u30C8\u30D5\u30A1\u30A4\u30EB: %s",
            "\u5B57\u4F53\u6587\u4EF6\uFF1A%s",
            "\u5B57\u578B\u6A94\u6848\uFF1A%s",
            "Archivos de fuentes: %s",
            "\u0424\u0430\u0439\u043B\u044B \u0448\u0440\u0438\u0444\u0442\u043E\u0432: %s" },
        { // NO_PERMISSION
            "\u26A0\uFE0F No permission: players cannot read the folder.",
            "\u26A0\uFE0F \uAD8C\uD55C\uC774 \uC5C6\uC5B4 \uD50C\uB808\uC774\uC5B4\uAC00 \uD3F4\uB354\uB97C \uC77D\uC744 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.",
            "\u26A0\uFE0F \u6A29\u9650\u304C\u306A\u3044\u305F\u3081\u3001\u30D7\u30EC\u30FC\u30E4\u30FC\u304C\u30D5\u30A9\u30EB\u30C0\u3092\u8AAD\u307F\u53D6\u308C\u307E\u305B\u3093\u3002",
            "\u26A0\uFE0F \u6CA1\u6709\u6743\u9650\uFF1A\u64AD\u653E\u5668\u65E0\u6CD5\u8BFB\u53D6\u8BE5\u6587\u4EF6\u5939\u3002",
            "\u26A0\uFE0F \u6C92\u6709\u6B0A\u9650\uFF1A\u64AD\u653E\u5668\u7121\u6CD5\u8B80\u53D6\u8A72\u8CC7\u6599\u593E\u3002",
            "\u26A0\uFE0F Sin permiso: los reproductores no pueden leer la carpeta.",
            "\u26A0\uFE0F \u041D\u0435\u0442 \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043D\u0438\u044F: \u043F\u043B\u0435\u0435\u0440\u044B \u043D\u0435 \u043C\u043E\u0433\u0443\u0442 \u043F\u0440\u043E\u0447\u0438\u0442\u0430\u0442\u044C \u043F\u0430\u043F\u043A\u0443." },
        { // FOLDER_UNREADABLE
            "\u26A0\uFE0F Folder missing or unreadable.",
            "\u26A0\uFE0F \uD3F4\uB354\uAC00 \uC5C6\uAC70\uB098 \uC77D\uC744 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.",
            "\u26A0\uFE0F \u30D5\u30A9\u30EB\u30C0\u304C\u5B58\u5728\u3057\u306A\u3044\u304B\u3001\u8AAD\u307F\u53D6\u308C\u307E\u305B\u3093\u3002",
            "\u26A0\uFE0F \u6587\u4EF6\u5939\u4E0D\u5B58\u5728\u6216\u65E0\u6CD5\u8BFB\u53D6\u3002",
            "\u26A0\uFE0F \u8CC7\u6599\u593E\u4E0D\u5B58\u5728\u6216\u7121\u6CD5\u8B80\u53D6\u3002",
            "\u26A0\uFE0F La carpeta no existe o no se puede leer.",
            "\u26A0\uFE0F \u041F\u0430\u043F\u043A\u0430 \u043D\u0435 \u043D\u0430\u0439\u0434\u0435\u043D\u0430 \u0438\u043B\u0438 \u043D\u0435\u0434\u043E\u0441\u0442\u0443\u043F\u043D\u0430 \u0434\u043B\u044F \u0447\u0442\u0435\u043D\u0438\u044F." },
        { // NO_FONT_FILES
            "\u26A0\uFE0F No font files found.",
            "\u26A0\uFE0F \uAE00\uAF34 \uD30C\uC77C\uC774 \uC5C6\uC2B5\uB2C8\uB2E4.",
            "\u26A0\uFE0F \u30D5\u30A9\u30F3\u30C8\u30D5\u30A1\u30A4\u30EB\u304C\u898B\u3064\u304B\u308A\u307E\u305B\u3093\u3002",
            "\u26A0\uFE0F \u672A\u627E\u5230\u5B57\u4F53\u6587\u4EF6\u3002",
            "\u26A0\uFE0F \u627E\u4E0D\u5230\u5B57\u578B\u6A94\u6848\u3002",
            "\u26A0\uFE0F No se encontraron archivos de fuentes.",
            "\u26A0\uFE0F \u0424\u0430\u0439\u043B\u044B \u0448\u0440\u0438\u0444\u0442\u043E\u0432 \u043D\u0435 \u043D\u0430\u0439\u0434\u0435\u043D\u044B." },
        { // OFF_STOCK
            "Off: only the stock fonts are used",
            "\uAEBC\uC838 \uC788\uC74C: \uAE30\uBCF8 \uAE00\uAF34\uB9CC \uC0AC\uC6A9",
            "\u30AA\u30D5: \u6A19\u6E96\u30D5\u30A9\u30F3\u30C8\u306E\u307F\u4F7F\u7528",
            "\u5DF2\u5173\u95ED\uFF1A\u4EC5\u4F7F\u7528\u5185\u7F6E\u5B57\u4F53",
            "\u5DF2\u95DC\u9589\uFF1A\u50C5\u4F7F\u7528\u5167\u5EFA\u5B57\u578B",
            "Desactivado: solo se usan las fuentes integradas",
            "\u0412\u044B\u043A\u043B.: \u0438\u0441\u043F\u043E\u043B\u044C\u0437\u0443\u044E\u0442\u0441\u044F \u0442\u043E\u043B\u044C\u043A\u043E \u0432\u0441\u0442\u0440\u043E\u0435\u043D\u043D\u044B\u0435 \u0448\u0440\u0438\u0444\u0442\u044B" },
        { // ACTIVE
            "Active (from the next playback)",
            "\uC801\uC6A9\uB428 (\uB2E4\uC74C \uC7AC\uC0DD\uBD80\uD130)",
            "\u6709\u52B9\uFF08\u6B21\u56DE\u306E\u518D\u751F\u304B\u3089\uFF09",
            "\u5DF2\u751F\u6548\uFF08\u4ECE\u4E0B\u6B21\u64AD\u653E\u5F00\u59CB\uFF09",
            "\u5DF2\u751F\u6548\uFF08\u5F9E\u4E0B\u6B21\u64AD\u653E\u958B\u59CB\uFF09",
            "Activo (desde la pr\u00F3xima reproducci\u00F3n)",
            "\u0410\u043A\u0442\u0438\u0432\u043D\u043E (\u0441\u043E \u0441\u043B\u0435\u0434\u0443\u044E\u0449\u0435\u0433\u043E \u0432\u043E\u0441\u043F\u0440\u043E\u0438\u0437\u0432\u0435\u0434\u0435\u043D\u0438\u044F)" },
        { // NOT_ACTIVE
            "Not active",
            "\uC801\uC6A9 \uC548 \uB428",
            "\u7121\u52B9",
            "\u672A\u751F\u6548",
            "\u672A\u751F\u6548",
            "Inactivo",
            "\u041D\u0435\u0430\u043A\u0442\u0438\u0432\u043D\u043E" },
        { // SUMMARY_OFF
            "Off: %s",
            "\uAEBC\uC9D0: %s",
            "\u30AA\u30D5: %s",
            "\u5DF2\u5173\u95ED\uFF1A%s",
            "\u5DF2\u95DC\u9589\uFF1A%s",
            "Desactivado: %s",
            "\u0412\u044B\u043A\u043B.: %s" },
        { // LANG_FONT_FOLDER
            "\uD83D\uDD24 Subtitle font folder",
            "\uD83D\uDD24 \uC790\uB9C9 \uD3F0\uD2B8 \uD3F4\uB354",
            "\uD83D\uDD24 \u5B57\u5E55\u30D5\u30A9\u30F3\u30C8\u30D5\u30A9\u30EB\u30C0",
            "\uD83D\uDD24 \u5B57\u5E55\u5B57\u4F53\u6587\u4EF6\u5939",
            "\uD83D\uDD24 \u5B57\u5E55\u5B57\u578B\u8CC7\u6599\u593E",
            "\uD83D\uDD24 Carpeta de fuentes de subt\u00EDtulos",
            "\uD83D\uDD24 \u041F\u0430\u043F\u043A\u0430 \u0448\u0440\u0438\u0444\u0442\u043E\u0432 \u0441\u0443\u0431\u0442\u0438\u0442\u0440\u043E\u0432" },
        { // LANG_LOAD_FROM_DEVICE
            "\uD83D\uDCC2 Load from device",
            "\uD83D\uDCC2 \uAE30\uAE30\uC5D0\uC11C \uBD88\uB7EC\uC624\uAE30",
            "\uD83D\uDCC2 \u7AEF\u672B\u304B\u3089\u8AAD\u307F\u8FBC\u3080",
            "\uD83D\uDCC2 \u4ECE\u8BBE\u5907\u52A0\u8F7D",
            "\uD83D\uDCC2 \u5F9E\u88DD\u7F6E\u8F09\u5165",
            "\uD83D\uDCC2 Cargar desde el dispositivo",
            "\uD83D\uDCC2 \u0417\u0430\u0433\u0440\u0443\u0437\u0438\u0442\u044C \u0441 \u0443\u0441\u0442\u0440\u043E\u0439\u0441\u0442\u0432\u0430" },
        { // LOAD_FAILED
            "Could not load the subtitle: %s",
            "\uC790\uB9C9\uC744 \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4: %s",
            "\u5B57\u5E55\u3092\u8AAD\u307F\u8FBC\u3081\u307E\u305B\u3093\u3067\u3057\u305F: %s",
            "\u65E0\u6CD5\u52A0\u8F7D\u5B57\u5E55\uFF1A%s",
            "\u7121\u6CD5\u8F09\u5165\u5B57\u5E55\uFF1A%s",
            "No se pudo cargar el subt\u00EDtulo: %s",
            "\u041D\u0435 \u0443\u0434\u0430\u043B\u043E\u0441\u044C \u0437\u0430\u0433\u0440\u0443\u0437\u0438\u0442\u044C \u0441\u0443\u0431\u0442\u0438\u0442\u0440\u044B: %s" },
        { // LOADED
            "Subtitle loaded: %s",
            "\uC790\uB9C9 \uBD88\uB7EC\uC634: %s",
            "\u5B57\u5E55\u3092\u8AAD\u307F\u8FBC\u307F\u307E\u3057\u305F: %s",
            "\u5DF2\u52A0\u8F7D\u5B57\u5E55\uFF1A%s",
            "\u5DF2\u8F09\u5165\u5B57\u5E55\uFF1A%s",
            "Subt\u00EDtulo cargado: %s",
            "\u0421\u0443\u0431\u0442\u0438\u0442\u0440\u044B \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043D\u044B: %s" },
        { // LOADED_MORE
            "Subtitle loaded: %s (+%d more)",
            "\uC790\uB9C9 \uBD88\uB7EC\uC634: %s \uC678 %d\uAC1C",
            "\u5B57\u5E55\u3092\u8AAD\u307F\u8FBC\u307F\u307E\u3057\u305F: %s \u307B\u304B%d\u4EF6",
            "\u5DF2\u52A0\u8F7D\u5B57\u5E55\uFF1A%s\uFF08\u53E6\u6709 %d \u4E2A\uFF09",
            "\u5DF2\u8F09\u5165\u5B57\u5E55\uFF1A%s\uFF08\u53E6\u6709 %d \u500B\uFF09",
            "Subt\u00EDtulo cargado: %s (+%d m\u00E1s)",
            "\u0421\u0443\u0431\u0442\u0438\u0442\u0440\u044B \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043D\u044B: %s (\u0438 \u0435\u0449\u0451 %d)" },
        { // APPLY_FAILED
            "Could not apply the subtitle: %s",
            "\uC790\uB9C9\uC744 \uC801\uC6A9\uD558\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4: %s",
            "\u5B57\u5E55\u3092\u9069\u7528\u3067\u304D\u307E\u305B\u3093\u3067\u3057\u305F: %s",
            "\u65E0\u6CD5\u5E94\u7528\u5B57\u5E55\uFF1A%s",
            "\u7121\u6CD5\u5957\u7528\u5B57\u5E55\uFF1A%s",
            "No se pudo aplicar el subt\u00EDtulo: %s",
            "\u041D\u0435 \u0443\u0434\u0430\u043B\u043E\u0441\u044C \u043F\u0440\u0438\u043C\u0435\u043D\u0438\u0442\u044C \u0441\u0443\u0431\u0442\u0438\u0442\u0440\u044B: %s" },
        { // ON
            "On",
            "\uCF2C",
            "\u30AA\u30F3",
            "\u5F00",
            "\u958B",
            "S\u00ED",
            "\u0412\u043A\u043B" },
        { // OFF
            "Off",
            "\uB054",
            "\u30AA\u30D5",
            "\u5173",
            "\u95DC",
            "No",
            "\u0412\u044B\u043A\u043B" },
        { // UNSUPPORTED_FILE
            "Unsupported or empty subtitle file",
            "\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uAC70\uB098 \uBE44\uC5B4 \uC788\uB294 \uC790\uB9C9 \uD30C\uC77C\uC785\uB2C8\uB2E4",
            "\u5BFE\u5FDC\u3057\u3066\u3044\u306A\u3044\u304B\u7A7A\u306E\u5B57\u5E55\u30D5\u30A1\u30A4\u30EB\u3067\u3059",
            "\u4E0D\u652F\u6301\u6216\u4E3A\u7A7A\u7684\u5B57\u5E55\u6587\u4EF6",
            "\u4E0D\u652F\u63F4\u6216\u7A7A\u767D\u7684\u5B57\u5E55\u6A94\u6848",
            "Archivo de subt\u00EDtulos vac\u00EDo o no compatible",
            "\u041D\u0435\u043F\u043E\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u043C\u044B\u0439 \u0438\u043B\u0438 \u043F\u0443\u0441\u0442\u043E\u0439 \u0444\u0430\u0439\u043B \u0441\u0443\u0431\u0442\u0438\u0442\u0440\u043E\u0432" },
        { // NO_FILE_PICKER
            "No file picker available",
            "\uD30C\uC77C \uC120\uD0DD\uAE30\uB97C \uC0AC\uC6A9\uD560 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4",
            "\u30D5\u30A1\u30A4\u30EB\u9078\u629E\u753B\u9762\u3092\u5229\u7528\u3067\u304D\u307E\u305B\u3093",
            "\u6CA1\u6709\u53EF\u7528\u7684\u6587\u4EF6\u9009\u62E9\u5668",
            "\u6C92\u6709\u53EF\u7528\u7684\u6A94\u6848\u9078\u64C7\u5668",
            "No hay ning\u00FAn selector de archivos disponible",
            "\u041D\u0435\u0442 \u043F\u0440\u0438\u043B\u043E\u0436\u0435\u043D\u0438\u044F \u0434\u043B\u044F \u0432\u044B\u0431\u043E\u0440\u0430 \u0444\u0430\u0439\u043B\u043E\u0432" },
        { // SETTINGS_DESC
            "ASS/SSA subtitles use the fonts (.ttf/.otf/.ttc) in this folder. For .ass files loaded from device, use the mpv player.",
            "ASS/SSA \uC790\uB9C9\uC774 \uC774 \uD3F4\uB354\uC758 \uAE00\uAF34(.ttf/.otf/.ttc)\uC744 \uC0AC\uC6A9\uD569\uB2C8\uB2E4. \uAE30\uAE30\uC5D0\uC11C \uBD88\uB7EC\uC628 .ass \uC790\uB9C9\uC740 mpv \uD50C\uB808\uC774\uC5B4\uB97C \uAD8C\uC7A5\uD569\uB2C8\uB2E4.",
            "ASS/SSA\u5B57\u5E55\u306F\u3053\u306E\u30D5\u30A9\u30EB\u30C0\u306E\u30D5\u30A9\u30F3\u30C8\uFF08.ttf/.otf/.ttc\uFF09\u3092\u4F7F\u3044\u307E\u3059\u3002\u7AEF\u672B\u304B\u3089\u8AAD\u307F\u8FBC\u3093\u3060.ass\u5B57\u5E55\u306B\u306Fmpv\u30D7\u30EC\u30FC\u30E4\u30FC\u3092\u304A\u3059\u3059\u3081\u3057\u307E\u3059\u3002",
            "ASS/SSA \u5B57\u5E55\u5C06\u4F7F\u7528\u6B64\u6587\u4EF6\u5939\u4E2D\u7684\u5B57\u4F53\uFF08.ttf/.otf/.ttc\uFF09\u3002\u4ECE\u8BBE\u5907\u52A0\u8F7D\u7684 .ass \u5B57\u5E55\u5EFA\u8BAE\u4F7F\u7528 mpv \u64AD\u653E\u5668\u3002",
            "ASS/SSA \u5B57\u5E55\u6703\u4F7F\u7528\u6B64\u8CC7\u6599\u593E\u4E2D\u7684\u5B57\u578B\uFF08.ttf/.otf/.ttc\uFF09\u3002\u5F9E\u88DD\u7F6E\u8F09\u5165\u7684 .ass \u5B57\u5E55\u5EFA\u8B70\u4F7F\u7528 mpv \u64AD\u653E\u5668\u3002",
            "Los subt\u00EDtulos ASS/SSA usan las fuentes (.ttf/.otf/.ttc) de esta carpeta. Para archivos .ass cargados desde el dispositivo, usa el reproductor mpv.",
            "\u0421\u0443\u0431\u0442\u0438\u0442\u0440\u044B ASS/SSA \u0438\u0441\u043F\u043E\u043B\u044C\u0437\u0443\u044E\u0442 \u0448\u0440\u0438\u0444\u0442\u044B (.ttf/.otf/.ttc) \u0438\u0437 \u044D\u0442\u043E\u0439 \u043F\u0430\u043F\u043A\u0438. \u0414\u043B\u044F \u0444\u0430\u0439\u043B\u043E\u0432 .ass, \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043D\u043D\u044B\u0445 \u0441 \u0443\u0441\u0442\u0440\u043E\u0439\u0441\u0442\u0432\u0430, \u0438\u0441\u043F\u043E\u043B\u044C\u0437\u0443\u0439\u0442\u0435 \u043F\u043B\u0435\u0435\u0440 mpv." }
    };

    public static int keyCount() {
        return S.length;
    }

    /** Raw string of a key in a language column (tests). */
    public static String get(int key, int lang) {
        return S[key][lang];
    }

    /** Column for a locale; English for anything unsupported. */
    public static int lang(Locale l) {
        if (l == null) return EN;
        String lang = l.getLanguage();
        if ("ko".equals(lang)) return KO;
        if ("ja".equals(lang)) return JA;
        if ("es".equals(lang)) return ES;
        if ("ru".equals(lang)) return RU;
        if ("zh".equals(lang)) {
            String script = "";
            try {
                script = l.getScript();
            } catch (Throwable ignored) {
            }
            if ("Hant".equals(script)) return ZH_HANT;
            if ("Hans".equals(script)) return ZH_HANS;
            String c = l.getCountry();
            return "TW".equals(c) || "HK".equals(c) || "MO".equals(c) ? ZH_HANT : ZH_HANS;
        }
        return EN;
    }

    /** The string for the device language. */
    public static String t(int key) {
        int l = EN;
        try {
            l = lang(Locale.getDefault());
        } catch (Throwable ignored) {
        }
        String s = S[key][l];
        return s == null || s.isEmpty() ? S[key][EN] : s;
    }

    /** {@link #t} with %s / %d placeholders filled in. */
    public static String f(int key, Object... args) {
        return String.format(Locale.ROOT, t(key), args);
    }
}
