package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Converts My Keyboard (TouchPal / Smart Keyboard {@code skin.xml}) theme ZIP archives
 * into a SwiftKey Theme Studio overlay {@code style.json} plus compiled {@code .9.png}/{@code .png}
 * asset files.
 *
 * The generated {@code style.json} intentionally omits {@code icons} so
 * {@link ThemeStudioEngine#mergeStyleJson(String, String)} merges it cleanly over the active
 * stock SwiftKey theme, preserving all system icons while replacing backgrounds, keys,
 * popups, and text colors with the imported skin.
 */
public final class MyKeyboardSkinConverter {

    private static final String[] ALL_DPIS = {"ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"};

    public interface ImageProcessor {
        byte[] compileNinePatch(byte[] rawPng);

        byte[] convertImageToPng(byte[] rawBytes);

        ImageProcessor ANDROID = new ImageProcessor() {
            @Override
            public byte[] compileNinePatch(byte[] rawPng) {
                return NinePatchCompiler.compileRawNinePatchAndroid(rawPng);
            }

            @Override
            public byte[] convertImageToPng(byte[] rawBytes) {
                return NinePatchCompiler.convertToPngAndroid(rawBytes);
            }
        };

        ImageProcessor PASSTHROUGH = new ImageProcessor() {
            @Override
            public byte[] compileNinePatch(byte[] rawPng) {
                return rawPng;
            }

            @Override
            public byte[] convertImageToPng(byte[] rawBytes) {
                return rawBytes;
            }
        };
    }

    public static final class ConversionResult {
        public final String styleJson;
        public final Map<String, byte[]> assets;
        public final String themeName;

        ConversionResult(String styleJson, Map<String, byte[]> assets, String themeName) {
            this.styleJson = styleJson;
            this.assets = assets;
            this.themeName = themeName;
        }
    }

    private MyKeyboardSkinConverter() {
    }

    /**
     * Converts a {@code skin.xml} document and its extracted sibling image entries
     * into a SwiftKey overlay {@code style.json} and asset map.
     *
     * @param skinXmlText UTF-8 XML content of {@code skin.xml}
     * @param rawEntries  map of relative entry paths (e.g. {@code drawable/normal.9.png}) to bytes
     * @param processor   image transcoder ({@link ImageProcessor#ANDROID} on device)
     * @return converted result, or {@code null} if {@code skinXmlText} is not a valid skin XML
     */
    public static ConversionResult convert(
            String skinXmlText,
            Map<String, byte[]> rawEntries,
            ImageProcessor processor
    ) {
        if (skinXmlText == null || skinXmlText.trim().isEmpty()) return null;
        ImageProcessor proc = processor != null ? processor : ImageProcessor.PASSTHROUGH;
        Map<String, byte[]> entries = rawEntries != null ? rawEntries : new LinkedHashMap<>();

        Document doc = parseXml(skinXmlText);
        if (doc == null) return null;
        Element root = doc.getDocumentElement();
        if (root == null || !"skin".equalsIgnoreCase(root.getTagName())) return null;

        String rawName = root.getAttribute("name");
        String themeName = (rawName != null && !rawName.trim().isEmpty()) ? rawName.trim() : "My Keyboard Skin";

        // 1. Read backgrounds & key images from XML
        Element bgEl = childElement(root, "background");
        String bgImageRef = childText(bgEl, "image");
        Integer bgColorVal = parseHexColor(childText(bgEl, "color"));

        Element keyBgEl = childElement(root, "key-background");
        String keyNormalRef = childText(keyBgEl, "normal");
        String keyPressedRef = firstNonEmpty(childText(keyBgEl, "pressed"), keyNormalRef);
        String keyPopupRef = childText(keyBgEl, "popup");

        Element numBgEl = childElement(root, "number-key-background");
        String numNormalRef = firstNonEmpty(childText(numBgEl, "normal"), keyNormalRef);
        String numPressedRef = firstNonEmpty(childText(numBgEl, "pressed"), numNormalRef, keyPressedRef);

        Element modBgEl = childElement(root, "mod-key-background");
        String modNormalRef = firstNonEmpty(childText(modBgEl, "normal"), keyNormalRef);
        String modPressedRef = firstNonEmpty(childText(modBgEl, "pressed"), modNormalRef, keyPressedRef);

        Element modOptEl = childElement(root, "mod-key-background-optional");
        Element shiftEl = childElement(modOptEl, "shift");
        String shiftNormalRef = firstNonEmpty(childText(shiftEl, "normal"), modNormalRef);
        String shiftPressedRef = firstNonEmpty(childText(shiftEl, "pressed"), modPressedRef, shiftNormalRef);

        Element spaceEl = childElement(modOptEl, "space");
        String spaceNormalRef = firstNonEmpty(childText(spaceEl, "normal"), keyNormalRef);
        String spacePressedRef = firstNonEmpty(childText(spaceEl, "pressed"), spaceNormalRef, keyPressedRef);

        // 2. Read colors
        Element colorsEl = childElement(root, "colors");
        int labelColor = orDefault(parseHexColor(childText(colorsEl, "label")), 0xFFE0E0E0);
        int labelPressedColor = orDefault(parseHexColor(childText(colorsEl, "label-pressed")), labelColor);
        int modLabelColor = orDefault(parseHexColor(childText(colorsEl, "mod-label")), labelColor);
        int modLabelPressedColor = orDefault(parseHexColor(childText(colorsEl, "mod-label-pressed")), modLabelColor);
        int numLabelColor = orDefault(parseHexColor(childText(colorsEl, "number-label")), labelColor);
        int numLabelPressedColor = orDefault(parseHexColor(childText(colorsEl, "number-label-pressed")), numLabelColor);
        int superiorColor = orDefault(parseHexColor(childText(colorsEl, "superior-label")), withAlpha(labelColor, 0xB3));
        int newsbarColor = orDefault(parseHexColor(childText(colorsEl, "newsbar-label")), labelColor);

        Element popupColorsEl = childElement(colorsEl, "select-popup");
        int popupLabelColor = orDefault(parseHexColor(childText(popupColorsEl, "label")), labelPressedColor);
        int popupLabelPressedColor = orDefault(parseHexColor(childText(popupColorsEl, "label-pressed")), popupLabelColor);

        boolean darkTheme = isLightColor(labelColor);
        int defaultBg = bgColorVal != null ? bgColorVal : (darkTheme ? 0xFF121212 : 0xFFE8E8E8);
        int popupBgColor = orDefault(parseHexColor(childText(popupColorsEl, "bg")), darkTheme ? 0xFF3A3A3A : 0xFFFFFFFF);
        int popupBgPressedColor = orDefault(parseHexColor(childText(popupColorsEl, "bg-pressed")), darkTheme ? 0xFF555555 : 0xFFDADADA);

        // 3. Read config
        Element configEl = childElement(root, "config");
        String spacingRaw = childText(configEl, "key-spacing");
        boolean keySpacing = spacingRaw == null || !"OFF".equalsIgnoreCase(spacingRaw.trim());
        int keyInset = keySpacing ? 2 : 0;

        // 4. Process & register unique image assets
        Map<String, byte[]> outputAssets = new LinkedHashMap<>();
        Map<String, String> refToAssetId = new LinkedHashMap<>();
        JSONObject assetsJson = new JSONObject();

        try {
            String bgAssetId = registerImageAsset(bgImageRef, entries, proc, outputAssets, refToAssetId, assetsJson, defaultBg);
            String keyNormImg = registerImageAsset(keyNormalRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF2A2A2A : 0xFFFFFFFF);
            String keyPressImg = registerImageAsset(keyPressedRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF3E3E3E : 0xFFDCDCDC);
            String numNormImg = registerImageAsset(numNormalRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF2A2A2A : 0xFFFFFFFF);
            String numPressImg = registerImageAsset(numPressedRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF3E3E3E : 0xFFDCDCDC);
            String modNormImg = registerImageAsset(modNormalRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF202020 : 0xFFD8D8D8);
            String modPressImg = registerImageAsset(modPressedRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF383838 : 0xFFC8C8C8);
            String shiftNormImg = registerImageAsset(shiftNormalRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF202020 : 0xFFD8D8D8);
            String shiftPressImg = registerImageAsset(shiftPressedRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF383838 : 0xFFC8C8C8);
            String spaceNormImg = registerImageAsset(spaceNormalRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF2A2A2A : 0xFFFFFFFF);
            String spacePressImg = registerImageAsset(spacePressedRef, entries, proc, outputAssets, refToAssetId, assetsJson, darkTheme ? 0xFF3E3E3E : 0xFFDCDCDC);
            String popupImg = registerImageAsset(keyPopupRef, entries, proc, outputAssets, refToAssetId, assetsJson, popupBgColor);

            // Create layer wrappers for key backgrounds so key-spacing inset applies cleanly.
            String keyNormLayer = registerLayerAsset(assetsJson, "mk_layer_key_n", keyNormImg, keyInset);
            String keyPressLayer = registerLayerAsset(assetsJson, "mk_layer_key_p", keyPressImg, keyInset);
            String numNormLayer = registerLayerAsset(assetsJson, "mk_layer_num_n", numNormImg, keyInset);
            String numPressLayer = registerLayerAsset(assetsJson, "mk_layer_num_p", numPressImg, keyInset);
            String modNormLayer = registerLayerAsset(assetsJson, "mk_layer_mod_n", modNormImg, keyInset);
            String modPressLayer = registerLayerAsset(assetsJson, "mk_layer_mod_p", modPressImg, keyInset);
            String shiftNormLayer = registerLayerAsset(assetsJson, "mk_layer_shift_n", shiftNormImg, keyInset);
            String shiftPressLayer = registerLayerAsset(assetsJson, "mk_layer_shift_p", shiftPressImg, keyInset);
            String spaceNormLayer = registerLayerAsset(assetsJson, "mk_layer_space_n", spaceNormImg, keyInset);
            String spacePressLayer = registerLayerAsset(assetsJson, "mk_layer_space_p", spacePressImg, keyInset);

            // 5. Build palette & text_styles
            JSONObject palette = new JSONObject();
            palette.put("mk_bg_color", defaultBg);
            palette.put("mk_label", labelColor);
            palette.put("mk_label_pressed", labelPressedColor);
            palette.put("mk_mod_label", modLabelColor);
            palette.put("mk_mod_label_pressed", modLabelPressedColor);
            palette.put("mk_num_label", numLabelColor);
            palette.put("mk_num_label_pressed", numLabelPressedColor);
            palette.put("mk_superior", superiorColor);
            palette.put("mk_newsbar", newsbarColor);
            palette.put("mk_popup_label", popupLabelColor);
            palette.put("mk_popup_label_pressed", popupLabelPressedColor);
            palette.put("mk_popup_bg", popupBgColor);
            palette.put("mk_popup_bg_pressed", popupBgPressedColor);
            palette.put("background_color", defaultBg);
            palette.put("main_text", labelColor);
            palette.put("transparent", 0);

            JSONObject textStyles = new JSONObject();
            textStyles.put("mk_label", makeTextStyle("mk_label"));
            textStyles.put("mk_label_pressed", makeTextStyle("mk_label_pressed"));
            textStyles.put("mk_mod_label", makeTextStyle("mk_mod_label"));
            textStyles.put("mk_mod_label_pressed", makeTextStyle("mk_mod_label_pressed"));
            textStyles.put("mk_num_label", makeTextStyle("mk_num_label"));
            textStyles.put("mk_num_label_pressed", makeTextStyle("mk_num_label_pressed"));
            textStyles.put("mk_superior", makeTextStyle("mk_superior"));
            textStyles.put("mk_newsbar", makeTextStyle("mk_newsbar"));
            textStyles.put("mk_popup_label", makeTextStyle("mk_popup_label"));
            textStyles.put("mk_popup_label_pressed", makeTextStyle("mk_popup_label_pressed"));

            // 6. Build primary_layout
            JSONObject primaryLayout = new JSONObject();
            primaryLayout.put("background", bgAssetId != null ? assetRef(bgAssetId) : colorRef("mk_bg_color"));

            // Candidate bar
            JSONObject candidates = new JSONObject();
            candidates.put("background", colorRef("mk_bg_color"));
            candidates.put("expanded_background", colorRef("mk_bg_color"));
            JSONObject candAlt = new JSONObject();
            candAlt.put("text_style", stateString("mk_newsbar", "mk_label_pressed"));
            candidates.put("alternative", candAlt);
            JSONObject candExp = new JSONObject();
            candExp.put("text_style", stateString("mk_newsbar", "mk_label_pressed"));
            candidates.put("expanded", candExp);
            primaryLayout.put("candidates", candidates);

            // Keys
            JSONObject keyboardKeys = new JSONObject();
            keyboardKeys.put("base", buildKeyStyle(keyNormLayer, keyPressLayer, "mk_label", "mk_label_pressed", "mk_superior", null, null));
            keyboardKeys.put("numbers", buildKeyStyle(numNormLayer, numPressLayer, "mk_num_label", "mk_num_label_pressed", null, null, null));
            keyboardKeys.put("function", buildKeyStyle(modNormLayer, modPressLayer, "mk_mod_label", "mk_mod_label_pressed", "mk_superior", "mk_mod_label", "mk_mod_label_pressed"));
            keyboardKeys.put("123", buildKeyStyle(modNormLayer, modPressLayer, "mk_mod_label", "mk_mod_label_pressed", null, null, null));
            keyboardKeys.put("backspace", buildKeyStyle(modNormLayer, modPressLayer, null, null, null, "mk_mod_label", "mk_mod_label_pressed"));
            keyboardKeys.put("arrow", buildKeyStyle(modNormLayer, modPressLayer, null, null, null, "mk_mod_label", "mk_mod_label_pressed"));
            keyboardKeys.put("go", buildKeyStyle(modNormLayer, modPressLayer, null, null, null, "mk_mod_label", "mk_mod_label_pressed"));
            keyboardKeys.put("shift", buildKeyStyle(shiftNormLayer, shiftPressLayer, null, null, null, "mk_mod_label", "mk_mod_label_pressed"));

            JSONObject spacebar = buildKeyStyle(spaceNormLayer, spacePressLayer, "mk_mod_label", "mk_mod_label_pressed", null, null, null);
            spacebar.put("branding", stateColorRef("mk_superior", "mk_label_pressed"));
            keyboardKeys.put("spacebar", spacebar);

            JSONObject lssb = buildKeyStyle(spaceNormLayer, spacePressLayer, "mk_mod_label", "mk_mod_label_pressed", null, null, null);
            lssb.put("arrow_color", stateColorRef("mk_superior", "mk_label_pressed"));
            keyboardKeys.put("lssb", lssb);

            primaryLayout.put("keyboard_keys", keyboardKeys);

            // Popups
            JSONObject popups = new JSONObject();
            JSONObject popupBase = new JSONObject();
            popupBase.put("background", popupImg != null ? assetRef(popupImg) : colorRef("mk_popup_bg"));
            popupBase.put("text_style", "mk_popup_label");
            popups.put("base", popupBase);

            JSONObject popupSlider = new JSONObject();
            popupSlider.put("background", colorRef("mk_popup_bg"));
            JSONObject sliderKeyBg = new JSONObject();
            sliderKeyBg.put("pressed", colorRef("mk_popup_bg_pressed"));
            sliderKeyBg.put("unpressed", colorRef("transparent"));
            popupSlider.put("key_background", sliderKeyBg);
            popupSlider.put("text_style", stateString("mk_popup_label", "mk_popup_label_pressed"));
            popups.put("slider", popupSlider);
            primaryLayout.put("popups", popups);

            // 7. Assemble overlay style.json (no "icons" key -> merges cleanly over active SwiftKey theme)
            JSONObject style = new JSONObject();
            style.put("name", themeName);
            style.put("shade", darkTheme ? "DARK" : "LIGHT");
            style.put("light_dark_theme", false);
            style.put("dynamic_color_theme", false);
            style.put("palette", palette);
            style.put("text_styles", textStyles);
            style.put("assets", assetsJson);
            style.put("primary_layout", primaryLayout);

            return new ConversionResult(style.toString(), outputAssets, themeName);
        } catch (JSONException e) {
            return null;
        }
    }

    private static String registerImageAsset(
            String refName,
            Map<String, byte[]> entries,
            ImageProcessor proc,
            Map<String, byte[]> outputAssets,
            Map<String, String> refToAssetId,
            JSONObject assetsJson,
            int fallbackArgb
    ) throws JSONException {
        if (refName == null || refName.trim().isEmpty()) return null;
        String cleanRef = refName.trim().replace('\\', '/');
        String lookupKey = cleanRef.toLowerCase(Locale.US);
        if (refToAssetId.containsKey(lookupKey)) {
            return refToAssetId.get(lookupKey);
        }

        Map.Entry<String, byte[]> match = findEntry(entries, cleanRef);
        if (match == null || match.getValue() == null || match.getValue().length == 0) {
            return null;
        }

        String origName = baseName(match.getKey());
        String lowerName = origName.toLowerCase(Locale.US);
        byte[] finalBytes;
        String outFileName;
        if (lowerName.endsWith(".9.png")) {
            finalBytes = proc.compileNinePatch(match.getValue());
            outFileName = sanitizeFileName(origName);
        } else if (lowerName.endsWith(".png")) {
            finalBytes = match.getValue();
            outFileName = sanitizeFileName(origName);
        } else {
            finalBytes = proc.convertImageToPng(match.getValue());
            outFileName = sanitizeFileName(stripExtension(origName) + ".png");
        }

        String relPath = "mk/" + outFileName;
        outputAssets.put(relPath, finalBytes);

        String assetId = "mk_img_" + refToAssetId.size();
        String sha1 = sha1Hex(finalBytes);
        JSONObject resolutions = new JSONObject();
        for (String dpi : ALL_DPIS) {
            JSONObject entry = new JSONObject();
            entry.put("path", relPath);
            entry.put("sha1", sha1);
            resolutions.put(dpi, entry);
        }
        JSONObject assetObj = new JSONObject();
        assetObj.put("fallback_color", colorRef(formatArgbHex(fallbackArgb)));
        assetObj.put("resolutions", resolutions);
        assetsJson.put(assetId, assetObj);

        refToAssetId.put(lookupKey, assetId);
        return assetId;
    }

    private static String registerLayerAsset(
            JSONObject assetsJson,
            String layerId,
            String imageAssetId,
            int inset
    ) throws JSONException {
        if (imageAssetId == null) return null;
        JSONObject layer = new JSONObject();
        layer.put("asset", assetRef(imageAssetId));
        layer.put("bottom", inset);
        layer.put("left", inset);
        layer.put("right", inset);
        layer.put("top", inset);
        JSONArray layers = new JSONArray();
        layers.put(layer);
        JSONObject wrapper = new JSONObject();
        wrapper.put("layers", layers);
        assetsJson.put(layerId, wrapper);
        return layerId;
    }

    private static JSONObject buildKeyStyle(
            String unpressedLayerId,
            String pressedLayerId,
            String textUnpressed,
            String textPressed,
            String topTextStyle,
            String iconColorUnpressed,
            String iconColorPressed
    ) throws JSONException {
        JSONObject key = new JSONObject();
        if (unpressedLayerId != null || pressedLayerId != null) {
            JSONObject bg = new JSONObject();
            if (unpressedLayerId != null) bg.put("unpressed", assetRef(unpressedLayerId));
            if (pressedLayerId != null) bg.put("pressed", assetRef(pressedLayerId));
            key.put("background", bg);
        }
        if (textUnpressed != null && textPressed != null) {
            key.put("text_style", stateString(textUnpressed, textPressed));
        }
        if (topTextStyle != null) {
            key.put("top_text_style", stateString(topTextStyle, topTextStyle));
        }
        if (iconColorUnpressed != null && iconColorPressed != null) {
            key.put("icon_color", stateColorRef(iconColorUnpressed, iconColorPressed));
        }
        return key;
    }

    private static Map.Entry<String, byte[]> findEntry(Map<String, byte[]> entries, String refName) {
        String normRef = refName.replace('\\', '/').toLowerCase(Locale.US);
        String targetBase = baseName(normRef);
        // 1. Exact suffix match for drawable/<ref>
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            String k = e.getKey().replace('\\', '/').toLowerCase(Locale.US);
            if (k.equals("drawable/" + normRef) || k.endsWith("/drawable/" + normRef)) {
                return e;
            }
        }
        // 2. Exact path match
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            String k = e.getKey().replace('\\', '/').toLowerCase(Locale.US);
            if (k.equals(normRef) || k.endsWith("/" + normRef)) {
                return e;
            }
        }
        // 3. Basename fallback
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            String k = baseName(e.getKey().replace('\\', '/').toLowerCase(Locale.US));
            if (k.equals(targetBase)) {
                return e;
            }
        }
        return null;
    }

    private static Document parseXml(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setIgnoringComments(true);
            try {
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            } catch (Throwable ignored) {
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            // Strip leading UTF-8 BOM if present
            String clean = xml.startsWith("\uFEFF") ? xml.substring(1) : xml;
            // Some packs concatenate two complete XML documents. The first owns the preview.
            int end = clean.indexOf("</skin>");
            if (end >= 0 && clean.substring(end + 7).trim().startsWith("<?xml")) {
                clean = clean.substring(0, end + 7);
            }
            return builder.parse(new ByteArrayInputStream(clean.getBytes(StandardCharsets.UTF_8)));
        } catch (Throwable t) {
            return null;
        }
    }

    private static Element childElement(Element parent, String tag) {
        if (parent == null) return null;
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            if (n instanceof Element && tag.equalsIgnoreCase(n.getNodeName())) {
                return (Element) n;
            }
        }
        return null;
    }

    private static String childText(Element parent, String tag) {
        Element el = childElement(parent, tag);
        if (el == null) return null;
        String text = el.getTextContent();
        return text != null && !text.trim().isEmpty() ? text.trim() : null;
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return null;
    }

    static Integer parseHexColor(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        else if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        if (s.length() == 6) {
            s = "FF" + s;
        } else if (s.length() == 3) {
            s = "FF" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        }
        if (s.length() != 8) return null;
        try {
            return (int) Long.parseLong(s, 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int orDefault(Integer v, int fallback) {
        return v != null ? v : fallback;
    }

    private static int withAlpha(int argb, int alpha) {
        return ((alpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    private static boolean isLightColor(int argb) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        double luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
        return luma >= 0.5;
    }

    private static String formatArgbHex(int argb) {
        return String.format(Locale.US, "%08X", argb);
    }

    private static JSONObject colorRef(String colorKey) throws JSONException {
        return new JSONObject().put("color", colorKey);
    }

    private static JSONObject assetRef(String assetId) throws JSONException {
        return new JSONObject().put("asset", assetId);
    }

    private static JSONObject makeTextStyle(String colorKey) throws JSONException {
        JSONObject ts = new JSONObject();
        ts.put("bold", false);
        ts.put("italic", false);
        ts.put("light", false);
        ts.put("color", colorRef(colorKey));
        return ts;
    }

    private static JSONObject stateString(String unpressed, String pressed) throws JSONException {
        return new JSONObject().put("unpressed", unpressed).put("pressed", pressed);
    }

    private static JSONObject stateColorRef(String unpressedKey, String pressedKey) throws JSONException {
        return new JSONObject()
                .put("unpressed", colorRef(unpressedKey))
                .put("pressed", colorRef(pressedKey));
    }

    private static String baseName(String path) {
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private static String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private static String sanitizeFileName(String name) {
        StringBuilder sb = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_' || c == '-') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        String res = sb.toString();
        return res.isEmpty() ? "asset.png" : res;
    }

    private static String sha1Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.US, "%02x", b & 0xFF));
            }
            return sb.toString();
        } catch (Throwable t) {
            return "0000000000000000000000000000000000000000";
        }
    }
}
