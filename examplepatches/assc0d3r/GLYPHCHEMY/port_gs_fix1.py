import re, shutil, xml.etree.ElementTree as ET
from pathlib import Path

R = Path(r"C:/Users/80U2N3 53N7IN3L/.copilot/copilot-worktrees/118ae4d9276f2b816f097515b940c4ccc55aac9683c9d220/assc0d3r-refactored-journey")
G = Path(r"C:/tmp/gs-repo")
GE = G / "extensions/extension/src/main/java/dev/jason/gboardpatches/extension"
RE = R / "extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension"

# 1. copy missing / updated helpers
for rel in [
    "typingstats/GboardTypingStatsDashboardView.java",
    "spacebargesture/GboardSpacebarLanguageNavigator.java",
    "spacebargesture/GboardSpacebarKeyHitTester.java",
    "spacebargesture/GboardSpacebarCursorSender.java",
]:
    shutil.copyfile(GE / rel, RE / rel)

# 3. shiftcase local isPasswordEditor
p = RE / "shiftcase/GboardShiftCaseRuntime.java"
s = p.read_text(encoding="utf-8")
s = s.replace("import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;\n", "")
s = s.replace("GboardTextShortcutsRuntime.isPasswordEditor(editorInfo)", "isPasswordEditor(editorInfo)")
if "import android.text.InputType;" not in s:
    s = s.replace("import android.content.Context;\n", "import android.content.Context;\nimport android.text.InputType;\n", 1)
    if "import android.text.InputType;" not in s:
        s = s.replace("import android.content.ClipData;\n", "import android.content.ClipData;\nimport android.text.InputType;\n", 1)
helper = """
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
if "private static boolean isPasswordEditor" not in s:
    idx = s.rstrip().rfind("}")
    s = s[:idx].rstrip() + "\n" + helper.lstrip("\n")
p.write_text(s, encoding="utf-8")

# 4. frosted settings missing write methods
p = RE / "frostedglass/GboardFrostedGlassSettings.java"
s = p.read_text(encoding="utf-8")
add = """
    public static boolean writeEnabledInternal(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        return editor(context).putBoolean(PREF_KEY_ENABLED, enabled).commit();
    }

    public static boolean writeAmoledBlackEnabled(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        return editor(context).putBoolean(PREF_KEY_AMOLED_BLACK_ENABLED, enabled).commit();
    }
"""
if "writeAmoledBlackEnabled" not in s:
    idx = s.rstrip().rfind("}")
    s = s[:idx].rstrip() + "\n" + add + "}\n"
    p.write_text(s, encoding="utf-8")

# 5. frosted runtime isAmoledBlackEnabled
p = RE / "frostedglass/GboardFrostedGlassSettingsRuntime.java"
s = p.read_text(encoding="utf-8")
add = """
    public static boolean isAmoledBlackEnabled() {
        try {
            SharedPreferences p = prefs();
            if (p != null && dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings
                    .readEnabled(p)) {
                return false;
            }
            return p != null && GboardFrostedGlassSettings.readAmoledBlackEnabled(p);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
"""
if "isAmoledBlackEnabled" not in s:
    idx = s.rstrip().rfind("}")
    s = s[:idx].rstrip() + "\n" + add
    p.write_text(s, encoding="utf-8")

# 6. access point resolveKeyboardTileLabel
p = RE / "accesspoint/GboardAccessPointContributionsRuntime.java"
s = p.read_text(encoding="utf-8")
add = """
    public static String resolveKeyboardTileLabel(Context context, int resId) {
        try {
            String tag = dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarLanguageNavigator
                    .resolveCurrentLanguageTag(context);
            if (tag != null && !tag.isEmpty()) {
                String localized = dev.jason.gboardpatches.extension.settings.GboardSettingsText
                        .getInLanguage(resId, tag);
                if (localized != null && !localized.isEmpty()) {
                    return localized;
                }
                String english = dev.jason.gboardpatches.extension.settings.GboardSettingsText
                        .getInLanguage(resId, "en");
                if (english != null && !english.isEmpty()) {
                    return english;
                }
            }
        } catch (Throwable ignored) {
        }
        String english = dev.jason.gboardpatches.extension.settings.GboardSettingsText
                .getInLanguage(resId, "en");
        return (english != null && !english.isEmpty())
                ? english
                : dev.jason.gboardpatches.extension.settings.GboardSettingsText.get(context, resId);
    }
"""
if "resolveKeyboardTileLabel" not in s:
    anchor = "    public static void refreshLocalizedLabelsIfNeeded"
    if anchor in s:
        s = s.replace(anchor, add + "\n" + anchor, 1)
    else:
        idx = s.rstrip().rfind("}")
        s = s[:idx].rstrip() + "\n" + add + "\n}\n"
    p.write_text(s, encoding="utf-8")

# 7. LPQA reflection handles wrappers
p = RE / "longpressquickactions/GboardLongPressQuickActionsReflectionHandles.java"
s = p.read_text(encoding="utf-8")
add = """
    public Object extractLongPressAction(Object metadata) throws Throwable {
        return findExactAction(metadata, longPressActionType);
    }

    public Object[] extractLongPressEntries(Object action) throws IllegalAccessException {
        return extractEntries(action);
    }
"""
if "extractLongPressAction" not in s:
    idx = s.rstrip().rfind("}")
    s = s[:idx].rstrip() + "\n" + add + "}\n"
    p.write_text(s, encoding="utf-8")

# 2. add strings for DashboardView
keys = set(re.findall(r"R\.string\.([A-Za-z0-9_]+)", (RE / "typingstats/GboardTypingStatsDashboardView.java").read_text(encoding="utf-8")))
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
locale_map = {
    "values": "en", "values-ar": "ar", "values-b+zh+Hans": "zh", "values-b+zh+Hant": "zh",
    "values-de": "de", "values-es": "es", "values-fa": "fa", "values-fr": "fr", "values-hi": "hi",
    "values-in": "id", "values-it": "it", "values-ja": "ja", "values-ko": "ko", "values-nl": "nl",
    "values-pl": "pl", "values-pt-rBR": "pt", "values-ru": "ru", "values-sw": "sw", "values-tr": "tr",
    "values-uk": "uk", "values-vi": "vi",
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
        s = s.replace("</resources>", currnl.join(block) + currnl + "</resources>", 1)
        f.write_text(s, encoding="utf-8")
        print("strings", d, len(block))
