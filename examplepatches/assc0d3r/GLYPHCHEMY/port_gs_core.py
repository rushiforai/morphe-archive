import json, re, shutil, xml.etree.ElementTree as ET
from pathlib import Path

R = Path(r"C:/Users/80U2N3 53N7IN3L/.copilot/copilot-worktrees/118ae4d9276f2b816f097515b940c4ccc55aac9683c9d220/assc0d3r-refactored-journey")
G = Path(r"C:/tmp/gs-repo")
GE = G / "extensions/extension/src/main/java/dev/jason/gboardpatches/extension"
RE = R / "extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension"

files = [
    "toprownumberhints/GboardTopRowNumberHintsRuntime.java",
    "toprownumberhints/GboardTopRowNumberHintsSettings.java",
    "toprownumberhints/GboardTopRowNumberHintsSettingsFeature.java",
    "cursormagnifier/GboardCursorMagnifierPopup.java",
    "cursormagnifier/GboardCursorMagnifierSettings.java",
    "cursormagnifier/GboardCursorMagnifierSettingsFeature.java",
    "shiftcase/GboardShiftCaseRuntime.java",
    "shiftcase/GboardShiftCaseSettings.java",
    "shiftcase/GboardShiftCaseSettingsFeature.java",
    "autofill/GboardAutofillRuntime.java",
    "autofill/GboardAutofillSettings.java",
    "autofill/GboardAutofillSettingsFeature.java",
    "autofill/GboardAutofillAccessPointContribution.java",
    "typingstats/GboardTypingStatsRuntime.java",
    "typingstats/GboardTypingStatsSettings.java",
    "typingstats/GboardTypingStatsSettingsFeature.java",
    "typingstats/GboardTypingStatsAccessPointContribution.java",
    "longpressquickactions/GboardCircleToSearchEnterRuntime.java",
    "longpressquickactions/GboardCircleToSearchEnterSettingsFeature.java",
    "longpressquickactions/GboardWhatsAppEnterRuntime.java",
    "longpressquickactions/GboardWhatsAppEnterSettingsFeature.java",
    "spacebargesture/GboardSpacebarCursorOverlay.java",
    "spacebargesture/GboardSpacebarGestureRuntime.java",
    "liquidglass/GboardLiquidGlassSettings.java",
]
copied = []
for rel in files:
    src = GE / rel
    dst = RE / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(src, dst)
    copied.append(dst)

# remove GboardNewSettingsHighlight usage
for p in copied:
    s = p.read_text(encoding="utf-8")
    lines = []
    for line in s.splitlines(keepends=True):
        if "GboardNewSettingsHighlight" in line and ("import " in line or "markItemViewed" in line):
            continue
        lines.append(line)
    s = "".join(lines)
    if "GboardNewSettingsHighlight" in s:
        print("LEFTOVER highlight in", p.name)
    p.write_text(s, encoding="utf-8")

# adapt cursor popup dependency on GboardTextShortcutsRuntime
p = RE / "cursormagnifier/GboardCursorMagnifierPopup.java"
s = p.read_text(encoding="utf-8")
s = s.replace("import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;\n", "")
s = s.replace("GboardTextShortcutsRuntime.isPasswordEditor(editorInfo)", "isPasswordEditor(editorInfo)")
if "import android.text.InputType;" not in s:
    s = s.replace("import android.content.Context;\n", "import android.content.Context;\nimport android.text.InputType;\n")
method = """
    private static boolean isPasswordEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int inputType = editorInfo.inputType;
        int clazz = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (clazz == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        }
        if (clazz == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }
}
"""
idx = s.rstrip().rfind("}")
s = s[:idx].rstrip() + "\n" + method.lstrip("\n")
p.write_text(s, encoding="utf-8")

# Extend our LongPressQuickActions settings with the missing GS fields and methods
lpqa = RE / "longpressquickactions/GboardLongPressQuickActionsSettings.java"
s = lpqa.read_text(encoding="utf-8")
if "PREF_KEY_WHATSAPP_ENTER_KEY" not in s:
    consts = """    public static final String PREF_KEY_DISABLE_ENTER_ONE_HANDED =
            "pref_long_press_quick_actions_disable_enter_one_handed";
    public static final String PREF_KEY_WHATSAPP_ENTER_KEY =
            "pref_long_press_quick_actions_whatsapp_enter_key";
    public static final String PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY =
            "pref_long_press_quick_actions_circle_to_search_enter_key";
    public static final boolean DEFAULT_WHATSAPP_ENTER_KEY = false;
    public static final String PREF_KEY_STRIP_SPACE_BEFORE_PUNCT =
            "pref_long_press_quick_actions_strip_space_before_punct";
    public static final boolean DEFAULT_STRIP_SPACE_BEFORE_PUNCT = true;
    public static final boolean DEFAULT_DISABLE_ENTER_ONE_HANDED = false;
    public static final String PREF_KEY_ALL_LAYOUTS =
            "pref_long_press_quick_actions_all_layouts";
    public static final boolean DEFAULT_ALL_LAYOUTS = true;

    private GboardLongPressQuickActionsSettings() {
    }
"""
    old = """    public static final boolean DEFAULT_SELECT_ALL_WHEN_UNSELECTED = false;
    public static final String DEFAULT_SHORTCUT_PLACEMENT ="""
    # insert constants before default shortcut placement block; safer: after class declaration line
    s = s.replace("public final class GboardLongPressQuickActionsSettings {\n",
                  "public final class GboardLongPressQuickActionsSettings {\n" + consts.replace("    private GboardLongPressQuickActionsSettings() {\n    }\n", ""), 1)
    methods = """
    public static boolean readDisableEnterOneHanded(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_DISABLE_ENTER_ONE_HANDED,
                DEFAULT_DISABLE_ENTER_ONE_HANDED);
    }

    public static boolean writeDisableEnterOneHanded(Context context, boolean disabled) {
        return writeBoolean(context, PREF_KEY_DISABLE_ENTER_ONE_HANDED, disabled);
    }

    public static boolean writeDisableEnterOneHanded(SharedPreferences preferences,
            boolean disabled) {
        return preferences != null && preferences.edit()
                .putBoolean(PREF_KEY_DISABLE_ENTER_ONE_HANDED, disabled)
                .commit();
    }

    public static boolean readWhatsAppEnterKey(SharedPreferences preferences) {
        return preferences != null
                && preferences.getBoolean(PREF_KEY_WHATSAPP_ENTER_KEY, DEFAULT_WHATSAPP_ENTER_KEY);
    }

    public static boolean isWhatsAppEnterKeyEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardLongPressQuickActionsSettings::readWhatsAppEnterKey,
                DEFAULT_WHATSAPP_ENTER_KEY);
    }

    public static boolean writeWhatsAppEnterKey(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        return writeWhatsAppEnterKey(GboardPatchesSettings.preferences(context), enabled);
    }

    public static boolean writeWhatsAppEnterKey(SharedPreferences preferences, boolean enabled) {
        if (preferences == null) {
            return false;
        }
        return preferences.edit().putBoolean(PREF_KEY_WHATSAPP_ENTER_KEY, enabled).commit();
    }

    public static boolean isStripSpaceBeforePunctuationEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                preferences -> readBoolean(preferences, PREF_KEY_STRIP_SPACE_BEFORE_PUNCT,
                        DEFAULT_STRIP_SPACE_BEFORE_PUNCT),
                DEFAULT_STRIP_SPACE_BEFORE_PUNCT);
    }

    public static boolean writeStripSpaceBeforePunctuation(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_STRIP_SPACE_BEFORE_PUNCT, enabled);
    }

    public static boolean isCircleToSearchEnterKeyEnabled(Context context) {
        if (context == null || !dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability
                .hasFeature(context, dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability.FEATURE_CIRCLE_TO_SEARCH_ENTER_KEY)) {
            return false;
        }
        android.content.SharedPreferences preferences = dev.jason.gboardpatches.extension.settings.GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return true;
        }
        try {
            return preferences.getBoolean(PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY, true);
        } catch (ClassCastException ignored) {
            return true;
        }
    }

    public static boolean writeCircleToSearchEnterKey(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        android.content.SharedPreferences preferences = dev.jason.gboardpatches.extension.settings.GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY, enabled).commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
"""
    idx = s.rstrip().rfind("}")
    s = s[:idx].rstrip() + "\n" + methods.lstrip("\n")
    lpqa.write_text(s, encoding="utf-8")

# availability constants
av = RE / "settings/GboardPatchesFeatureAvailability.java"
s = av.read_text(encoding="utf-8")
add = {
    "FEATURE_TYPING_STATS": "dev.jason.gboardpatches.feature.typing_stats",
    "FEATURE_AUTOFILL_TOOLBAR_BUTTON": "dev.jason.gboardpatches.feature.autofill_toolbar_button",
    "FEATURE_WHATSAPP_ENTER_KEY": "dev.jason.gboardpatches.feature.whatsapp_enter_key",
    "FEATURE_CIRCLE_TO_SEARCH_ENTER_KEY": "dev.jason.gboardpatches.feature.circle_to_search_enter_key",
    "FEATURE_TOP_ROW_NUMBER_HINTS": "dev.jason.gboardpatches.feature.top_row_number_hints",
    "FEATURE_CURSOR_MAGNIFIER": "dev.jason.gboardpatches.feature.cursor_magnifier",
    "FEATURE_SHIFT_CASE_CYCLING": "dev.jason.gboardpatches.feature.shift_case_cycling",
}
insert = ""
for k, v in add.items():
    if "String " + k + " " not in s and k + " =" not in s:
        insert += f'    public static final String {k} =\n            "{v}";\n'
if insert:
    marker = "    public static final String FEATURE_LANGUAGE_MODELS"
    if marker not in s:
        marker = "\n    public static"
    s = s.replace(marker, insert + "\n" + marker, 1)
    av.write_text(s, encoding="utf-8")
    print("added availability constants")

# groups imports and instantiation
def patch_group(path, imports, additions):
    s = path.read_text(encoding="utf-8")
    for imp in imports:
        if imp not in s:
            # insert after package line's first import block near dev.jason imports
            s = s.replace("import dev.jason.gboardpatches.extension.R;\n",
                          "import dev.jason.gboardpatches.extension.R;\n" + imp + "\n", 1)
    last = "                    new GboardSpaceSwipeLanguageSettingsFeature(context)));\n"
    if last in s:
        s = s.replace(last,
                      "                    new GboardSpaceSwipeLanguageSettingsFeature(context),\n" +
                      ",\n".join("                    " + a for a in additions) + "));\n", 1)
    else:
        # layout group ends with GboardCustomSoundsSettingsFeature(context)));
        last2 = "                        new GboardCustomSoundsSettingsFeature(context)));\n"
        if last2 in s:
            s = s.replace(last2,
                          "                        new GboardCustomSoundsSettingsFeature(context),\n" +
                          ",\n".join("                        " + a for a in additions) + "));\n", 1)
        else:
            print("GROUP END NOT FOUND", path.name)
    path.write_text(s, encoding="utf-8")

tools_imports = [
    "import dev.jason.gboardpatches.extension.autofill.GboardAutofillSettingsFeature;",
    "import dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettingsFeature;",
    "import dev.jason.gboardpatches.extension.longpressquickactions.GboardCircleToSearchEnterSettingsFeature;",
    "import dev.jason.gboardpatches.extension.longpressquickactions.GboardWhatsAppEnterSettingsFeature;",
    "import dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseSettingsFeature;",
    "import dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettingsFeature;",
    "import dev.jason.gboardpatches.extension.typingstats.GboardTypingStatsSettingsFeature;",
]
tools_additions = [
    "new GboardShiftCaseSettingsFeature(context)",
    "new GboardTopRowNumberHintsSettingsFeature(context)",
    "new GboardCursorMagnifierSettingsFeature(context)",
    "new GboardWhatsAppEnterSettingsFeature(context)",
    "new GboardCircleToSearchEnterSettingsFeature(context)",
    "new GboardAutofillSettingsFeature(context)",
    "new GboardTypingStatsSettingsFeature(context)",
]
patch_group(RE / "keyboard/GboardKeyboardToolsSettingsGroupFeature.java", tools_imports, tools_additions)

# strings
keys = set()
for p in copied:
    if p.name == "GboardLiquidGlassSettings.java":
        continue
    keys.update(re.findall(r"R\.string\.([A-Za-z0-9_]+)", p.read_text(encoding="utf-8")))
print("NEEDED KEYS", len(keys))

gs_root = ET.parse(G / "extensions/extension/src/main/settings-text/gboard_settings_text.xml").getroot()
gs_strings = {}
for el in gs_root.findall("string"):
    name = el.get("name")
    if not name:
        continue
    trans = {"en": el.text or ""}
    for t in el.findall("translation"):
        if t.get("locale"):
            trans[t.get("locale")] = t.text or ""
    gs_strings[name] = trans

missing_from_gs = sorted(k for k in keys if k not in gs_strings)
if missing_from_gs:
    print("MISSING IN GS XML", missing_from_gs)

locale_map = {
    "values": "en",
    "values-ar": "ar",
    "values-b+zh+Hans": "zh",
    "values-b+zh+Hant": "zh",
    "values-de": "de",
    "values-es": "es",
    "values-fa": "fa",
    "values-fr": "fr",
    "values-hi": "hi",
    "values-in": "id",
    "values-it": "it",
    "values-ja": "ja",
    "values-ko": "ko",
    "values-nl": "nl",
    "values-pl": "pl",
    "values-pt-rBR": "pt",
    "values-ru": "ru",
    "values-sw": "sw",
    "values-tr": "tr",
    "values-uk": "uk",
    "values-vi": "vi",
}
def esc(text):
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', '\\"')

for d, loc in locale_map.items():
    f = R / "extension/extensions/extension/src/main/settings-text" / d / "gboard_settings_strings.xml"
    s = f.read_text(encoding="utf-8")
    existing = set(re.findall(r'<string name="([^"]+)"', s))
    block = []
    for k in sorted(keys):
        if k in existing or k not in gs_strings:
            continue
        text = gs_strings[k].get(loc) or gs_strings[k].get("en") or ""
        block.append(f'    <string name="{k}">{esc(text)}</string>')
    if block:
        currnl = "\r\n" if "\r\n" in s else "\n"
        insert_text = currnl.join(block) + currnl
        if "</resources>" in s:
            s = s.replace("</resources>", insert_text + "</resources>", 1)
        else:
            print("NO RESOURCES END", f)
        f.write_text(s, encoding="utf-8")
        print("strings", d, len(block))
