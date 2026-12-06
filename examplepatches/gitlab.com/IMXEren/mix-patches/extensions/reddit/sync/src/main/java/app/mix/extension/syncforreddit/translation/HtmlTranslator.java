/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.util.Log;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translates the text of a comment's HTML and keeps its formatting. Each block (paragraph, list item,
 * heading, table cell) is translated on its own and put back in place. Links, code, spoilers and images
 * are swapped for numbered tokens while translating and put back where the tokens end up. Emphasis inside
 * a sentence can't follow the reordered words, so it is dropped, but a block that is all emphasis keeps it.
 */
final class HtmlTranslator {
    private static final String TAG = "MixTranslate";
    private static final long DETECT_MS = 10_000L;
    private static final long DOWNLOAD_MS = 180_000L;
    private static final long TRANSLATE_MS = 20_000L;
    static final String UNDETERMINED = "und";
    private static final Pattern LETTERS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Pattern URL = Pattern.compile("\\b(?:https?://|www\\.)\\S+");
    private static final Set<String> BLOCKS = Set.of("p", "li", "h1", "h2", "h3", "h4", "h5", "h6", "td", "th", "dt", "dd");
    // Elements that hold blocks, or text directly when there are none.
    private static final Set<String> CONTAINERS = Set.of("body", "div", "blockquote");
    private static final Set<String> EMPHASIS = Set.of("em", "strong", "i", "b", "del", "s", "u");
    // Pictographs with their skin tone, joiner, variation and keycap marks, and flags.
    private static final Pattern EMOJI = Pattern.compile(
            "(?:[\\p{So}\\x{1F1E6}-\\x{1F1FF}][\\x{FE0F}\\x{20E3}\\x{1F3FB}-\\x{1F3FF}\\x{E0020}-\\x{E007F}]*\\x{200D}?)+");
    // Tried in turn until the translator leaves every token of a block intact.
    private static final String[] TOKENS = {"[%d]", "{{%d}}", "<%d>"};

    /** The translators by language pair, with their models downloaded. Null for a missing language. */
    private static final Map<String, Object> clients = new HashMap<>();
    /** The language pairs whose models are downloading. Guarded by [clients]. */
    private static final Set<String> downloading = new HashSet<>();
    private static final ExecutorService DOWNLOADS = Executors.newCachedThreadPool();
    private static volatile Runnable modelReady;

    /** The outcome of translating a text, on the phone or online. */
    static final class Result {
        /** The translated text, or null when it is already in the target language. */
        final String html;
        final String source;

        Result(String html, String source) {
            this.html = html;
            this.source = source;
        }
    }

    private HtmlTranslator() {
    }

    /** Translates [html] into [target]. Runs off the main thread. */
    static Result translate(String html, String target) throws Exception {
        Element body = Jsoup.parseBodyFragment(html).body();
        String text = prose(body);
        String source = detect(text, target);
        Object client = source == null ? null : client(source, target);
        if (client == null) return new Result(null, source);
        int kept = 0;
        int lost = 0;
        for (Element block : blocks(body)) {
            if (translateBlock(client, block)) kept++;
            else lost++;
        }
        if (lost > 0) Log.w(TAG, lost + " of " + (kept + lost) + " blocks left untranslated, the translator mangled their tokens");
        if (kept == 0 || same(text, prose(body))) return new Result(null, source);
        return new Result(body.html(), source);
    }

    /**
     * Whether a translation only changed case, spacing or punctuation, as when the detector mistakes a
     * language and the translator hands the text back.
     */
    private static boolean same(String original, String translated) {
        return LETTERS.matcher(original).replaceAll("").equalsIgnoreCase(LETTERS.matcher(translated).replaceAll(""));
    }

    /** Translates the plain [text] into [target], such as a post title. Runs off the main thread. */
    static Result translatePlain(String text, String target) throws Exception {
        String source = detect(text, target);
        Object client = source == null ? null : client(source, target);
        if (client == null) return new Result(null, source);
        // A block of its own, so emoji are kept the same way.
        Element block = new Element("p").appendChild(new TextNode(text, ""));
        boolean translated = translateBlock(client, block) && !same(text, block.text());
        return new Result(translated ? block.text() : null, source);
    }

    /** The text of [body] without code, which would mislead the language detector. */
    private static String prose(Element body) {
        Element copy = body.clone();
        copy.select("code, pre").remove();
        return copy.text();
    }

    /** The language of [text] as the translator names it, or null when it needs no translating. */
    private static String detect(String text, String target) throws Exception {
        // Addresses would mislead the detector too.
        text = URL.matcher(text).replaceAll(" ");
        if (text.trim().isEmpty()) return null;
        String detected = (String) TaskResult.await(TranslatorBridge.identify(text), DETECT_MS, "identify");
        // A script after the language, such as "ja-Latn", marks romanized text the translator can't read.
        if (UNDETERMINED.equals(detected) || detected.indexOf('-') >= 0) return null;
        String source = detected.toLowerCase(Locale.ROOT);
        return source.equals(primary(target)) || Translation.skips(source) ? null : source;
    }

    /** Whether [text], HTML unless [plain], is in a language auto-translate leaves alone. Runs off the main thread. */
    static boolean skipped(String text, boolean plain) throws Exception {
        if (!plain) text = prose(Jsoup.parseBodyFragment(text).body());
        text = URL.matcher(text).replaceAll(" ");
        if (text.trim().isEmpty()) return false;
        return Translation.skips((String) TaskResult.await(TranslatorBridge.identify(text), DETECT_MS, "identify"));
    }

    private static String primary(String code) {
        int dash = code.indexOf('-');
        return (dash < 0 ? code : code.substring(0, dash)).toLowerCase(Locale.ROOT);
    }

    /**
     * A translator for the pair with its models downloaded, or null when the translator lacks a language.
     * A missing model is downloaded in the background, so other texts are translated meanwhile.
     *
     * @throws ModelPending While the pair's models download.
     */
    private static Object client(String source, String target) throws ModelPending {
        String pair = source + ">" + target;
        synchronized (clients) {
            if (clients.containsKey(pair)) return clients.get(pair);
            if (!downloading.add(pair)) throw new ModelPending();
        }
        DOWNLOADS.execute(() -> {
            Object client;
            try {
                client = TranslatorBridge.client(source, target);
                TaskResult.await(TranslatorBridge.download(client), DOWNLOAD_MS, "download");
            } catch (Exception error) {
                if (unsupported(error)) {
                    Log.i(TAG, "No translator for " + pair);
                    client = null;
                } else {
                    // Tried again the next time a text in this language is shown.
                    Log.w(TAG, "Model download failed for " + pair + ": " + AutoTranslation.describe(error));
                    synchronized (clients) {
                        downloading.remove(pair);
                    }
                    return;
                }
            }
            synchronized (clients) {
                downloading.remove(pair);
                clients.put(pair, client);
            }
            Runnable listener = modelReady;
            if (listener != null) listener.run();
        });
        throw new ModelPending();
    }

    /** Drops the translators using the language [code], after its model was removed. */
    static void forget(String code) {
        synchronized (clients) {
            for (Iterator<String> pairs = clients.keySet().iterator(); pairs.hasNext(); ) {
                String pair = pairs.next();
                if (pair.startsWith(code + ">") || pair.endsWith(">" + code)) pairs.remove();
            }
        }
    }

    /** Whether any language pair's models are downloading. */
    static boolean downloading() {
        synchronized (clients) {
            return !downloading.isEmpty();
        }
    }

    /** Thrown while a language pair's models download. */
    static final class ModelPending extends Exception {
    }

    /** Called off the main thread whenever a language pair is ready or known to be missing. */
    static void onModelReady(Runnable listener) {
        modelReady = listener;
    }

    /** Whether the translator refused a language it doesn't have. */
    private static boolean unsupported(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof IllegalArgumentException) return true;
        }
        return false;
    }

    /**
     * The innermost blocks holding text. A list item holding a nested list counts for its own text only.
     * Text sitting directly in a container, such as a comment without paragraphs, is its own block.
     */
    private static List<Element> blocks(Element root) {
        List<Element> blocks = new ArrayList<>();
        for (Element element : root.getAllElements()) {
            boolean holdsText = !element.ownText().trim().isEmpty() || hasInlineChild(element);
            if (!holdsText) continue;
            if (BLOCKS.contains(element.tagName()) || CONTAINERS.contains(element.tagName()) && !hasBlockChild(element)) {
                blocks.add(element);
            }
        }
        return blocks;
    }

    private static boolean hasBlockChild(Element element) {
        for (Element child : element.children()) {
            if (BLOCKS.contains(child.tagName()) || CONTAINERS.contains(child.tagName())) return true;
        }
        return false;
    }

    private static boolean hasInlineChild(Element block) {
        for (Element child : block.children()) {
            if (EMPHASIS.contains(child.tagName()) && child.hasText()) return true;
        }
        return false;
    }

    /** Translates [block] in place. False when no token format survived, leaving it untouched. */
    private static boolean translateBlock(Object client, Element block) throws Exception {
        // A block that is all emphasis keeps it, by translating inside the emphasis.
        Element target = block;
        while (target.childNodeSize() == 1 && target.childNode(0) instanceof Element only
                && EMPHASIS.contains(only.tagName())) {
            target = only;
        }
        for (String token : TOKENS) {
            List<Node> held = new ArrayList<>();
            StringBuilder source = new StringBuilder();
            flatten(target, token, held, source);
            if (source.toString().trim().isEmpty()) return true;
            String translated = (String) TaskResult.await(TranslatorBridge.translate(client, source.toString()), TRANSLATE_MS, "translate");
            List<Node> rebuilt = rebuild(translated, token, held);
            if (rebuilt == null) continue;
            for (Node child : new ArrayList<>(target.childNodes())) child.remove();
            for (Node node : rebuilt) target.appendChild(node);
            return true;
        }
        return false;
    }

    /** The text of [element] to translate, with nested lists left in place. */
    private static void flatten(Element element, String token, List<Node> held, StringBuilder out) {
        for (Node node : element.childNodes()) {
            if (node instanceof TextNode text) {
                emoji(text.text(), token, held, out);
            } else if (node instanceof Element child) {
                String tag = child.tagName();
                if (EMPHASIS.contains(tag) || "span".equals(tag) && !child.hasClass("md-spoiler-text")) {
                    flatten(child, token, held, out);
                } else if ("ul".equals(tag) || "ol".equals(tag)) {
                    // Nested lists are blocks of their own, translated separately.
                    held.add(child);
                    out.append(' ').append(String.format(Locale.ROOT, token, held.size() - 1)).append(' ');
                } else {
                    held.add(child);
                    out.append(String.format(Locale.ROOT, token, held.size() - 1));
                }
            }
        }
    }

    /** Adds [text] to [out], with each run of emoji held as a token, as the translator drops them. */
    private static void emoji(String text, String token, List<Node> held, StringBuilder out) {
        Matcher run = EMOJI.matcher(text);
        int position = 0;
        while (run.find()) {
            out.append(text, position, run.start());
            held.add(new TextNode(run.group(), ""));
            out.append(String.format(Locale.ROOT, token, held.size() - 1));
            position = run.end();
        }
        out.append(text, position, text.length());
    }

    /** The translated text with every held node back at its token, or null if a token went missing. */
    private static List<Node> rebuild(String translated, String token, List<Node> held) {
        List<Node> nodes = new ArrayList<>();
        int position = 0;
        int[] found = new int[held.size()];
        while (true) {
            int next = -1;
            int which = -1;
            for (int i = 0; i < held.size(); i++) {
                int at = translated.indexOf(String.format(Locale.ROOT, token, i), position);
                if (at >= 0 && (next < 0 || at < next)) {
                    next = at;
                    which = i;
                }
            }
            if (which < 0) break;
            if (next > position) nodes.add(new TextNode(translated.substring(position, next), ""));
            if (found[which]++ > 0) return null;
            nodes.add(held.get(which));
            position = next + String.format(Locale.ROOT, token, which).length();
        }
        for (int count : found) {
            if (count != 1) return null;
        }
        if (position < translated.length()) nodes.add(new TextNode(translated.substring(position), ""));
        return nodes;
    }
}
