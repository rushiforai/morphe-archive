package org.ungoogled.waze;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Stable prompt identities shared by Waze's file player, navigation chunks and the editor. */
final class WazePromptCatalog {
    private static final String APP_TEXT = "ttsapptext";

    enum Units { ANY, METRIC, IMPERIAL }
    enum Group {
        DIRECTIONS("Directions"), ALERTS("Road alerts"), TRIP("Trip messages"), EFFECTS("Sound effects");
        final String title;
        Group(String title) { this.title = title; }
    }

    static final class Prompt {
        final String id;
        String label;
        final String systemText;
        final Units units;
        String bundledAsset;
        boolean effect;

        Prompt(String id, String label, String systemText, Units units) {
            this.id = id;
            this.label = label;
            this.systemText = systemText;
            this.units = units;
        }

        @Override public String toString() {
            return label;
        }

        String speechText(String customPhrase) {
            return customPhrase.isEmpty() ? systemText : customPhrase;
        }

        Group group() {
            if (effect) return Group.EFFECTS;
            if (id.startsWith("approach") || id.startsWith("police") || id.contains("camera")
                    || id.contains("zone") || id.startsWith("lightsalert") || id.equals("cyclistsahead")) {
                return Group.ALERTS;
            }
            if (id.equals("tickerpoints") || id.startsWith("startdrive") || id.equals("arrive")
                    || bundledAsset == null) return Group.TRIP;
            return Group.DIRECTIONS;
        }

        String nativeKey() {
            if (bundledAsset == null) return null;
            return bundledAsset.substring(bundledAsset.lastIndexOf('/') + 1, bundledAsset.lastIndexOf('.'));
        }
    }

    private final Map<String, Prompt> prompts = new LinkedHashMap<>();
    private final Map<String, Prompt> byKey = new LinkedHashMap<>();
    private final Map<String, Prompt> byText = new LinkedHashMap<>();

    WazePromptCatalog() {
        recorded("turnleft", "Turn left");
        recorded("turnright", "Turn right");
        recorded("straight", "Continue straight");
        recorded("uturn", "Make a U-turn");
        recorded("exit", "Take the exit");
        recorded("exitleft", "Take the left exit");
        recorded("exitright", "Take the right exit");
        recorded("keepleft", "Keep left");
        recorded("keepright", "Keep right");
        recorded("roundabout", "At the roundabout");
        for (String ordinal : new String[]{"first", "second", "third", "fourth", "fifth", "sixth", "seventh", "eighth"}) {
            recorded(ordinal, "Take the " + ordinal + " exit");
        }
        recorded("andthen", "and then");
        recorded("arrive", "You have arrived");
        distance("200meters", "In 200 meters", Units.METRIC);
        distance("400meters", "In 400 meters", Units.METRIC);
        distance("800meters", "In 800 meters", Units.METRIC);
        distance("1000meters", "In 1 kilometer", Units.METRIC);
        distance("1500meters", "In 1.5 kilometers", Units.METRIC);
        distance("200", "In 0.1 miles", Units.IMPERIAL);
        distance("400", "In a quarter mile", Units.IMPERIAL);
        distance("800", "In half a mile", Units.IMPERIAL);
        distance("1000", "In 0.6 miles", Units.IMPERIAL);
        distance("1500", "In one mile", Units.IMPERIAL);
        aliasText("In a quarter of a mile", "400");
        aliasText("In 1 mile", "1500");
        aliasText("In one kilometer", "1000meters");
        recorded("startdrive", "Start driving");
        for (int i = 1; i <= 9; i++) add("startdrive" + i, "Start driving " + i, "Start driving", Units.ANY);
        recorded("approachaccident", "Accident reported ahead");
        aliasText("Accident ahead", "approachaccident");
        recorded("approachhazard", "Hazard ahead");
        recorded("approachredlightcam", "Red light camera ahead");
        recorded("approachspeedcam", "Speed camera ahead");
        recorded("approachtraffic", "Traffic ahead");
        recorded("police", "Police ahead");
        // Waze's custom-voice recorder assigns its Rerouting slot to TickerPoints.
        byText.put("rerouting", add("tickerpoints", "Rerouting", "Rerouting", Units.ANY));
        alias("approachrealtimespeedcamera", "approachspeedcam");
        alias("approachrealtimeredlightcamera", "approachredlightcam");
        alias("rerouting", "tickerpoints");
        aliasText("Police reported ahead", "police");
        aliasText("Hazard reported ahead", "approachhazard");
        aliasText("You have reached your destination", "arrive");
        aliasText("Exit left", "exitleft");
        aliasText("Exit right", "exitright");
    }

    /** Index Waze's static text for playback matching. Text-table membership alone does not make a row visible. */
    void loadAppText(Reader source) throws IOException {
        BufferedReader reader = new BufferedReader(source);
        for (String line; (line = reader.readLine()) != null; ) {
            int split = line.indexOf('=');
            if (split < 0 || !line.startsWith("TTS_APPTEXT_")) continue;
            String text = line.substring(split + 1).trim();
            if (text.isEmpty() || text.contains("%") || text.contains("<") || text.contains("{")) continue;

            String key = key(line.substring("TTS_APPTEXT_".length(), split));
            Prompt prompt = byKey.get(key);
            String normalizedText = textKey(text);
            if (prompt == null) prompt = byText.get(normalizedText);
            if (prompt == null) {
                prompt = add(key, text, text, Units.ANY);
            }
            byKey.putIfAbsent(key, prompt);
            byText.putIfAbsent(normalizedText, prompt);
        }
    }

    Collection<Prompt> prompts(Units units, Predicate<Prompt> showUnbundled) {
        return prompts.values().stream()
                .filter(prompt -> prompt.units == Units.ANY || prompt.units == units)
                .filter(prompt -> prompt.bundledAsset != null || showUnbundled.test(prompt))
                .collect(Collectors.toList());
    }

    /** Include Waze's packaged effects and any other recorded clips missing from the text table. */
    void loadSounds(String folder, String[] names) {
        if (names == null) return;
        for (String name : names) {
            if (!name.toLowerCase(Locale.ROOT).endsWith(".mp3")) continue;
            String stem = name.substring(0, name.length() - 4);
            String id = key(stem);
            Prompt prompt = byKey.get(id);
            if (prompt == null) {
                String label = stem.replace('_', ' ').replace('-', ' ');
                prompt = add(id, "Sound: " + label, label, Units.ANY);
                prompt.effect = true;
            }
            if (prompt.bundledAsset == null) {
                prompt.bundledAsset = folder + "/" + name;
                if (folder.equals("res/sound/eng")) {
                    prompt.label = englishLabel(id, prompt.label);
                    if (!prompt.effect) byText.putIfAbsent(textKey(prompt.label), prompt);
                }
            }
        }
    }

    // Waze 5.27.0.1 English recordings. Keep menu transcriptions separate from
    // the system-voice presets and the keys Waze uses to match navigation text.
    private static String englishLabel(String id, String fallback) {
        switch (id) {
            case "400": return "In a quarter of a mile";
            case "1000meters": return "In one kilometer";
            case "arrive": return "You have reached your destination";
            case "exitleft": return "Exit left";
            case "exitright": return "Exit right";
            case "approachhazard": return "Hazard reported ahead";
            case "approachredlightcam": return "Red light camera reported ahead";
            case "approachspeedcam": return "Speed trap reported ahead";
            case "approachtraffic": return "Heavy traffic reported ahead";
            case "police": return "Police reported ahead";
            case "startdrive": return "Let's get started. Drive safe. (StartDrive)";
            case "startdrive1": return "All set. Let's go.";
            case "startdrive2": return "We're all set. Let's go.";
            case "startdrive3": return "Begin driving.";
            case "startdrive4": return "Let's get started. Drive safe. (StartDrive4)";
            case "startdrive5": return "All set. Let's hit the road.";
            case "startdrive6": return "You ready? I am. Let's go.";
            case "startdrive7": return "We're ready to roll. Drive safe.";
            case "startdrive8": return "Have a pleasant drive.";
            case "startdrive9": return "Okay, here we go.";
            case "exit": case "ft": case "m": case "within": return fallback + " (silent MP3)";
            default: return fallback;
        }
    }

    Prompt forRecording(String path, String promptKey) {
        // A specific app-text ID can identify a subtype even if its fallback file is shared.
        String explicit = promptKey == null ? "" : key(promptKey);
        if (explicit.startsWith(APP_TEXT)) {
            Prompt prompt = byKey.get(explicit.substring(APP_TEXT.length()));
            if (prompt != null) return prompt;
        }
        if (path != null) {
            int query = path.indexOf('?');
            if (query >= 0) path = path.substring(0, query);
            int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            String name = path.substring(slash + 1);
            int dot = name.lastIndexOf('.');
            if (dot > 0) name = name.substring(0, dot);
            Prompt prompt = forKey(name);
            if (prompt != null) return prompt;
        }
        return byKey.get(explicit);
    }

    Prompt forText(String text) {
        return text == null ? null : byText.get(textKey(text));
    }

    private Prompt forKey(String name) {
        String key = key(name);
        if (key.startsWith(APP_TEXT)) key = key.substring(APP_TEXT.length());
        return byKey.get(key);
    }

    private void recorded(String id, String text) {
        byText.put(textKey(text), add(id, text, text, Units.ANY));
    }

    private void distance(String id, String text, Units units) {
        byText.put(textKey(text), add(id, text, text, units));
    }

    private void aliasText(String text, String id) {
        byText.put(textKey(text), prompts.get(id));
    }

    private Prompt add(String id, String label, String systemText, Units units) {
        Prompt prompt = new Prompt(id, label, systemText, units);
        prompts.put(id, prompt);
        byKey.put(id, prompt);
        return prompt;
    }

    private void alias(String alias, String id) {
        byKey.put(alias, prompts.get(id));
    }

    private static String key(String value) {
        return value.trim().replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
    }

    private static String textKey(String value) {
        String text = value.trim().toLowerCase(Locale.ROOT).replace('\u2019', '\'').replaceAll("\\s+", " ");
        int end = text.length();
        while (end > 0 && ".!?…".indexOf(text.charAt(end - 1)) >= 0) end--;
        return text.substring(0, end);
    }
}
