/*
 * 100%-offline on-device Bangla Smart Reply Engine & Safe Context Guards (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Classifies incoming Bangla, Banglish, or English context across 14 intents and produces 3 Bangla replies. */
public final class RamblerBanglaSmartReplyEngine {
    public static final String TONE_SHORT = "short", TONE_POLITE = "polite", TONE_FORMAL = "formal";
    public static final int MAX_CLIPBOARD_CHARS = 320;

    private static final Pattern PASSWORD_KEYWORD_PATTERN = Pattern.compile(
            "(?iu)(?:\\b(?:password|passwd|pwd|passcode|pin\\s*code|mpin|tpin|cvv|cvc|secret)\\b|"
                    + "\\bpin\\b\\s*(?:is|:|=|-)?\\s*[0-9\\u09E6-\\u09EF]{3,}|[0-9\\u09E6-\\u09EF]{3,}\\s*(?:is\\s+)?\\bpin\\b|"
                    + "পাসওয়ার্ড|গোপন\\s*কোড|সিক্রেট|পিন\\s*(?:নম্বর|নাম্বার|কোড|হলো|:|=)?\\s*[0-9\\u09E6-\\u09EF]{3,})");
    private static final Pattern OTP_KEYWORD_PATTERN = Pattern.compile("(?iu)(?:\\b(?:otp|verification|verify|one[-\\s]?time|2fa|mfa|passcode|code)\\b|ওটিপি|ভেরিফিকেশন|যাচাই|কোড)");
    private static final Pattern OTP_DIGIT_RUN = Pattern.compile("(?<![0-9\\u09E6-\\u09EF])[0-9\\u09E6-\\u09EF]{4,8}(?![0-9\\u09E6-\\u09EF])");
    private static final Pattern PURE_SHORT_DIGITS = Pattern.compile("^\\s*[0-9\\u09E6-\\u09EF]{4,8}\\s*$");
    private static final Pattern CARD_LIKE_RUN = Pattern.compile("(?<![0-9\\u09E6-\\u09EF])(?:[0-9\\u09E6-\\u09EF][ -]?){13,19}(?![0-9\\u09E6-\\u09EF])");
    private static final Pattern LLM_REPLY_LINE = Pattern.compile("(?i)^[-*\u2022\\s]*\\*{0,2}(SHORT|POLITE|FORMAL)\\*{0,2}\\s*:\\s*(.+)$");

    private static final class IntentSpec {
        final String id, shortCasual, shortFormal, politeCasual, politeFormal, formal;
        final Pattern pattern;
        IntentSpec(String id, String regex, String sc, String sf, String pc, String pf, String f) {
            this.id = id; this.pattern = regex == null ? null : Pattern.compile("(?iu)(?:" + regex + ")");
            this.shortCasual = sc; this.shortFormal = sf != null ? sf : sc; this.politeCasual = pc; this.politeFormal = pf; this.formal = f;
        }
    }

    private static final IntentSpec[] INTENTS = {
            new IntentSpec("health_wellbeing", "শরীর|অসুস্থ|জ্বর|ঠান্ডা|মাথা\\s*ব্যথা|সুস্থ|ডাক্তার|হাসপাতাল|\\b(?:sick|fever|ill|unwell|doctor|hospital|headache|cold|health|osustho|shorir|jor)\\b",
                    "তাড়াতাড়ি সুস্থ হও।", "তাড়াতাড়ি সুস্থ হন।", "খুব খারাপ লাগলো শুনে, নিজের যত্ন নিও এবং বিশ্রাম নাও।", "শুনে খুব খারাপ লাগলো, নিজের যত্ন নেবেন এবং পর্যাপ্ত বিশ্রাম নেবেন।", "আপনার দ্রুত সুস্থতা কামনা করছি। অনুগ্রহ করে নিজের যত্ন নিন।"),
            new IntentSpec("apology", "দুঃখিত|মাফ\\s*কর|ক্ষমা|সরি|ভুল\\s*হয়|দেরি\\s*হল|দেরি\\s*হয়ে|\\b(?:sorry|apologize|apologies|my bad|forgive|late|maaf|dukkhito)\\b",
                    "কোনো সমস্যা নেই।", null, "একদম চিন্তা করো না, ঠিক আছে।", "কোনো অসুবিধা নেই, একদম চিন্তা করবেন না।", "কোনো অসুবিধা নেই, বিষয়টি নিয়ে দুশ্চিন্তার কিছু নেই।"),
            new IntentSpec("congrats", "অভিনন্দন|শুভকামনা|শুভ\\s*জন্মদিন|ঈদ\\s*মোবারক|মুবারক|মোবারক|সাবাশ|দারুণ\\s*খবর|\\b(?:congrats|congratulations|happy birthday|eid mubarak|well done|proud of you|shuvo|ovhinondon|obhinondon)\\b",
                    "অনেক ধন্যবাদ!", null, "তোমাকে অনেক ধন্যবাদ, শুনে খুব ভালো লাগলো!", "আপনাকে অনেক ধন্যবাদ, শুনে খুব আনন্দিত হলাম!", "আপনার শুভেচ্ছার জন্য আন্তরিক ধন্যবাদ ও কৃতজ্ঞতা।"),
            new IntentSpec("thanks", "ধন্যবাদ|থ্যাংক|কৃতজ্ঞ|শুকরিয়া|\\b(?:thanks|thank you|thx|ty|tysm|appreciate|grateful|shukriya|dhonnobad)\\b",
                    "স্বাগতম।", null, "অনেক ধন্যবাদ, কোনো ব্যাপার না।", "অসংখ্য ধন্যবাদ, কোনো অসুবিধা নেই।", "আপনাকেও অসংখ্য ধন্যবাদ।"),
            new IntentSpec("farewell", "আল্লাহ\\s*হাফেজ|খোদা\\s*হাফেজ|বিদায়|শুভ\\s*রাত্রি|পরে\\s*কথা\\s*হবে|আসি\\s*তাহলে|রাখি|\\b(?:bye|goodbye|good night|goodnight|see you|take care|ttyl|allah hafez|khoda hafez|tata)\\b",
                    "আল্লাহ হাফেজ।", null, "ঠিক আছে, পরে কথা হবে। ভালো থেকো।", "ঠিক আছে, পরে কথা হবে। ভালো থাকবেন।", "ভালো থাকবেন, আল্লাহ হাফেজ। পরে আবার কথা হবে।"),
            new IntentSpec("meeting_call", "মিটিং|কল\\s*কর|কল\\s*দিন|কল\\s*দাও|ফোন\\s*কর|ফোন\\s*দিন|জুম|গুগল\\s*মিট|কথা\\s*বলা\\s*যাবে|কথা\\s*বলব|\\b(?:meeting|call|zoom|google meet|phone|ring|voice call|video call|kotha)\\b",
                    "এখন ফ্রি আছি, কল দাও।", "এখন ফ্রি আছি, কল দিন।", "এখন কথা বলা যাবে, তুমি কল দাও।", "এখন কথা বলা যাবে, আপনি কল দিতে পারেন।", "জি, এখন মিটিং বা কলে কথা বলা যাবে। অনুগ্রহ করে কল দিন।"),
            new IntentSpec("eta_location", "কখন\\s*আস|কখন\\s*পৌঁছ|কোথায়\\s*আছ|কোথায়\\s*গেল|কোথায়\\s*যাচ|কতক্ষণ|কয়টায়|পৌঁছেছ|পৌঁছাল|\\b(?:where are you|eta|when will you|arrive|reaching|on the way|kothay|kokhon|kotokkhon|pouchh)\\b",
                    "আসছি, ১০ মিনিট লাগবে।", null, "আমি পথে আছি, কিছুক্ষণের মধ্যেই পৌঁছাবো।", "আমি পথে আছি, কিছুক্ষণের মধ্যেই পৌঁছে যাব।", "আমি ইতোমধ্যে রওনা দিয়েছি, অল্প সময়ের মধ্যেই পৌঁছে যাব।"),
            new IntentSpec("document_sent", "পাঠিয়েছি|পাঠিয়ে\\s*দি|ফাইল|ডকুমেন্ট|পিডিএফ|ছবি\\s*পাঠ|লিংক|রিপোর্ট|ইমেইল\\s*করে|মেইল\\s*করে|চেক\\s*কর|\\b(?:sent|attached|attachment|file|pdf|document|doc|report|email|check mail|pathaisi|pathiyechi)\\b",
                    "পেয়েছি, ধন্যবাদ।", null, "ফাইলটা পেয়েছি, দেখে তোমাকে জানাচ্ছি।", "নথিটি পেয়েছি, দেখে আপনাকে জানাচ্ছি।", "ধন্যবাদ, আপনার পাঠানো ফাইলটি পেয়েছি। পর্যালোচনা করে শীঘ্রই জানাচ্ছি।"),
            new IntentSpec("help_request", "সাহায্য|হেল্প|করে\\s*দেবেন|করে\\s*দিও|পাঠিয়ে\\s*দাও|পাঠাবেন|একটু\\s*দেখবেন|একটু\\s*দেখো|দরকার\\s*ছিল|\\b(?:help|please send|could you|can you|need help|assist|sahajjo|pathaben|dekhben)\\b",
                    "অবশ্যই, দেখে দিচ্ছি।", null, "ঠিক আছে, আমি এখনই দেখে তোমাকে সাহায্য করছি।", "জি, অবশ্যই, আমি এখনই দেখে আপনাকে সাহায্য করছি।", "জি, অবশ্যই। আমি বিষয়টি দেখে যত দ্রুত সম্ভব আপনাকে জানাচ্ছি।"),
            new IntentSpec("busy_availability", "ব্যস্ত|ফ্রি\\s*আছ|ফ্রি\\s*আচ|সময়\\s*হবে|সময়\\s*আছে|এখন\\s*পারবেন|এখন\\s*পারবে|\\b(?:busy|free now|available|free today|got a minute|somoy|besto)\\b",
                    "এখন একটু ব্যস্ত আছি।", null, "এখন একটু কাজে ব্যস্ত, ফ্রি হয়ে তোমাকে জানাচ্ছি।", "এখন একটু কাজে ব্যস্ত আছি, ফ্রি হয়ে আপনাকে জানাচ্ছি।", "দুঃখিত, এই মুহূর্তে একটু ব্যস্ত আছি। ফ্রি হয়েই আপনার সাথে যোগাযোগ করব।"),
            new IntentSpec("greeting", "আসসালামু|(?<![\\u0980-\\u09FF])সালাম(?![\\u0980-\\u09FF])|\\b(?:salam|assalamu|assalam|as-salamu)\\b",
                    "ওয়ালাইকুম আসসালাম।", null, "ওয়ালাইকুম আসসালাম, ভালো আছি। তুমি কেমন আছো?", "ওয়ালাইকুম আসসালাম, ভালো আছি। আপনি কেমন আছেন?", "ওয়ালাইকুম আসসালাম, আলহামদুলিল্লাহ ভালো আছি। আপনি কেমন আছেন?"),
            new IntentSpec("greeting", "হ্যালো|হাই|কেমন\\s*আছ|কেমন\\s*আছেন|নমস্কার|সুপ্রভাত|শুভ\\s*সকাল|শুভ\\s*সন্ধ্যা|কী\\s*অবস্থা|\\b(?:hello|hi|hey|good morning|good afternoon|good evening|how are you|kemon acho|kemon achen|kemon achis|ki obostha)\\b",
                    "হ্যালো, ভালো আছি।", null, "ভালো আছি, ধন্যবাদ! তুমি কেমন আছো?", "ভালো আছি, ধন্যবাদ! আপনি কেমন আছেন?", "নমস্কার, ভালো আছি। আপনি কেমন আছেন?"),
            new IntentSpec("yes_no_confirm", "ঠিক\\s*আছে\\s*তো|রাজি|হবে\\s*কি|করবেন\\s*কি|পারবেন\\s*কি|যাবেন\\s*কি|নিশ্চিত|কনফার্ম|\\b(?:ok\\?|okay\\?|confirm|confirmed|ready\\?|sure\\?|agree|hobeki|hobe ki|parben|jaben ki)\\b",
                    "জি, ঠিক আছে।", null, "হ্যাঁ, ঠিক আছে, আমি রাজি আছি।", "জি, ঠিক আছে, আমি সম্মত আছি।", "জি, অবশ্যই, বিষয়টি চূড়ান্ত করা হলো।"),
            new IntentSpec("question_general", "\\?|(?<![\\u0980-\\u09FF])(?:কী|কি)(?![\\u0980-\\u09FF])|কেন|কীভাবে|কোথায়|কবে|কোনটা|\\b(?:who|what|why|how|when|where|which|koto|keno|kivabe|kothay|kobe)\\b",
                    "একটু দেখে জানাচ্ছি।", null, "আমি বিষয়টি দেখে একটু পরে তোমাকে জানাচ্ছি।", "আমি বিষয়টি দেখে একটু পরে আপনাকে জানাচ্ছি।", "বিষয়টি যাচাই করে আমি দ্রুত আপনাকে বিস্তারিত জানাচ্ছি।")
    };
    private static final IntentSpec DEFAULT_INTENT = new IntentSpec("default", null, "ঠিক আছে।", null,
            "বুঝেছি, একটু পরে তোমাকে জানাচ্ছি।", "বুঝেছি, একটু পরে আপনাকে জানাচ্ছি।", "জি, বিষয়টি দেখছি এবং অল্প সময়ের মধ্যে আপনাকে জানাচ্ছি।");

    public static final class ReplySuggestion {
        public final String tone, label, replyText, intentId;
        public ReplySuggestion(String tone, String label, String replyText, String intentId) {
            this.tone = tone == null ? TONE_POLITE : tone; this.label = label == null ? "Polite" : label;
            this.replyText = replyText == null ? "" : replyText; this.intentId = intentId == null ? "default" : intentId;
        }
    }

    /** Resolved incoming reply context together with its origin label ({@code quote}, {@code screen}, {@code notification}, {@code clipboard}). */
    public static final class ContextSource {
        public final String text, source;
        public ContextSource(String text, String source) {
            this.text = text == null ? "" : text;
            this.source = source == null ? "" : source;
        }
        public boolean hasContext() { return !text.trim().isEmpty(); }
    }

    private RamblerBanglaSmartReplyEngine() {}

    /**
     * Resolves the highest-priority safe incoming context for smart replies (fail-closed on password/OTP/incognito):
     * explicit quote &rarr; opt-in accessibility screen context &rarr; opt-in notification context &rarr; opt-in safe clipboard.
     */
    public static ContextSource resolveBestIncomingContext(Context ctx, EditorInfo info, String leadingBefore) {
        if (RamblerTextPipeline.isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            return new ContextSource("", "");
        }
        String quoted = extractSafeQuotedContext(leadingBefore);
        if (quoted != null && !quoted.trim().isEmpty()) {
            return new ContextSource(quoted.trim(), "quote");
        }
        String targetPkg = (info != null && info.packageName != null) ? info.packageName.trim() : "";
        if (ctx != null && RamblerBanglaAiSettings.readScreenContextEnabled(ctx)) {
            try {
                String screen = RamblerBanglaContextAccessibilityService.getVisibleAppContext(ctx, targetPkg);
                if (screen != null && isSafeClipboardCandidate(screen)) {
                    return new ContextSource(Normalizer.normalize(screen.trim(), Normalizer.Form.NFC), "screen");
                }
            } catch (Throwable ignored) {}
        }
        if (ctx != null && RamblerBanglaAiSettings.readNotificationContextEnabled(ctx)) {
            try {
                String notif = RamblerBanglaNotificationListenerService.getRecentIncomingMessage(ctx, targetPkg);
                if (notif != null && isSafeClipboardCandidate(notif)) {
                    return new ContextSource(Normalizer.normalize(notif.trim(), Normalizer.Form.NFC), "notification");
                }
            } catch (Throwable ignored) {}
        }
        if (ctx != null) {
            String clip = RamblerBanglaContextSuggester.readSafeClipboardSnippetIfEnabled(ctx);
            if (clip != null && !clip.trim().isEmpty()) {
                return new ContextSource(Normalizer.normalize(clip.trim(), Normalizer.Form.NFC), "clipboard");
            }
        }
        return new ContextSource("", "");
    }

    /** Generates 3 Bangla smart replies off the main thread using opt-in on-device LLM when ready, falling back deterministically. */
    public static void generateRepliesWithOptionalLlm(Context ctx, String incomingContext, Consumer<List<ReplySuggestion>> onResult) {
        if (onResult == null) return;
        List<ReplySuggestion> fallback = generateReplies(ctx, incomingContext);
        String trimmed = RamblerBanglaAiSettings.normalizeNfcTrimmed(incomingContext);
        if (ctx == null || trimmed.isEmpty() || !isSafeClipboardCandidate(trimmed) || RamblerTextPipeline.isManualIncognitoActive()) {
            RamblerBanglaRewriteEngine.postToMain(onResult, fallback);
            return;
        }
        RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(ctx);
        if (!ai.neuralLlmEnabled) {
            RamblerBanglaRewriteEngine.postToMain(onResult, fallback);
            return;
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.resolveInstalledLlmPack(ctx, ai.preferredLlmPackId);
        if (pack == null || !RamblerBanglaRewriteEngine.hasSufficientMemoryForLlm(ctx, pack)) {
            RamblerBanglaRewriteEngine.postToMain(onResult, fallback);
            return;
        }
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        String intentId = !fallback.isEmpty() ? fallback.get(0).intentId : "default";
        RamblerBanglaRewriteEngine.runOnLlmExecutor(() -> {
            List<ReplySuggestion> resolved = fallback;
            try {
                RamblerBanglaRewriteEngine.MaskedText masked = RamblerBanglaRewriteEngine.maskEntitiesForLlm(trimmed);
                String sys = buildLlmSystemPrompt(appCtx);
                String raw = RamblerBanglaRewriteEngine.invokeLlm(appCtx, pack.id, sys, "Incoming message: " + masked.masked, 128, 0.35f);
                List<ReplySuggestion> parsed = parseLlmReplies(raw, masked, intentId);
                if (parsed != null && parsed.size() == 3) resolved = parsed;
            } catch (Throwable ignored) {}
            RamblerBanglaRewriteEngine.postToMain(onResult, resolved);
        });
    }

    static String buildLlmSystemPrompt(Context ctx) {
        RamblerWritingStyleStore.StyleSnapshot st = RamblerWritingStyleStore.snapshot(ctx);
        String styleHint = RamblerBanglaRewriteEngine.describeStyleHint(st);
        String toneHint = (st != null && st.hasData() && st.preferredTone != null && !st.preferredTone.isEmpty())
                ? (" Preferred reply tone: " + st.preferredTone + ".") : "";
        return "You are an offline Bangladeshi Bangla smart-reply assistant. " + styleHint + toneHint
                + " Reply to the incoming message with EXACTLY 3 lines in natural Bangladeshi Bangla:\n"
                + "SHORT: <very short reply>\nPOLITE: <warm polite reply>\nFORMAL: <formal আপনি-register reply>\n"
                + "Example:\nIncoming message: আজকে কখন মিটিং হবে?\n"
                + "SHORT: বিকেলে হবে।\nPOLITE: আজ বিকেলে মিটিং হবে, সময় হলে জানাচ্ছি।\n"
                + "FORMAL: আজ বিকেলে মিটিং অনুষ্ঠিত হবে। সময় নিশ্চিত করে আপনাকে জানাচ্ছি।\n"
                + "Preserve any __ENT_0__ placeholders verbatim. Output ONLY those 3 lines and no extra explanation.";
    }

    static List<ReplySuggestion> parseLlmReplies(String raw, RamblerBanglaRewriteEngine.MaskedText masked, String intentId) {
        if (raw == null || raw.trim().isEmpty()) return null;
        String shortR = null, politeR = null, formalR = null;
        for (String line : raw.split("\\r?\\n")) {
            Matcher m = LLM_REPLY_LINE.matcher(line.trim());
            if (!m.matches()) continue;
            String key = m.group(1).toUpperCase(Locale.US);
            String val = trimMatchingQuotes(m.group(2).trim());
            if (val.isEmpty() || val.length() > 180) continue;
            boolean hasCtl = false;
            for (int i = 0; i < val.length(); i++) {
                char c = val.charAt(i);
                if (c < 0x20 && c != '\t') { hasCtl = true; break; }
            }
            if (hasCtl) continue;
            if (masked != null) {
                val = masked.unmaskStrict(val);
                if (val == null) continue;
            }
            val = Normalizer.normalize(val, Normalizer.Form.NFC).trim();
            if (val.length() < 2 || val.length() > 180 || !GboardRamblerPayloadCodec.containsBengali(val)) continue;
            if ("SHORT".equals(key)) shortR = val;
            else if ("POLITE".equals(key)) politeR = val;
            else if ("FORMAL".equals(key)) formalR = val;
        }
        if (shortR == null || politeR == null || formalR == null) return null;
        String id = intentId == null ? "default" : intentId;
        return Collections.unmodifiableList(Arrays.asList(
                new ReplySuggestion(TONE_SHORT, "Short", shortR, id),
                new ReplySuggestion(TONE_POLITE, "Polite", politeR, id),
                new ReplySuggestion(TONE_FORMAL, "Formal", formalR, id)));
    }

    public static List<ReplySuggestion> generateReplies(Context ctx, String incomingContext) {
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(ctx);
        boolean useCasual = "casual_tumi".equals(style.dominantRegister) || "casual_tui".equals(style.dominantRegister);
        char punct = resolvePunct(style);
        String trimmed = RamblerBanglaAiSettings.normalizeNfcTrimmed(incomingContext);
        IntentSpec spec = DEFAULT_INTENT;
        if (!trimmed.isEmpty()) for (IntentSpec c : INTENTS) if (c.pattern.matcher(trimmed).find()) { spec = c; break; }
        return Collections.unmodifiableList(Arrays.asList(
                new ReplySuggestion(TONE_SHORT, "Short", formatReply(useCasual ? spec.shortCasual : spec.shortFormal, punct, false), spec.id),
                new ReplySuggestion(TONE_POLITE, "Polite", formatReply(useCasual ? spec.politeCasual : spec.politeFormal, punct, false), spec.id),
                new ReplySuggestion(TONE_FORMAL, "Formal", formatReply(spec.formal, punct, true), spec.id)));
    }

    private static char resolvePunct(RamblerWritingStyleStore.StyleSnapshot st) {
        if (st == null || !st.hasData()) return '\u0964';
        if (st.periodCount > st.dariCount && st.periodCount > st.bareCount) return '.';
        return (st.bareCount > st.dariCount && st.bareCount > st.periodCount) ? 0 : '\u0964';
    }

    private static String formatReply(String raw, char punctPref, boolean keepFormal) {
        String nfc = RamblerBanglaAiSettings.normalizeNfcTrimmed(raw);
        if (nfc.isEmpty()) return nfc;
        char last = nfc.charAt(nfc.length() - 1);
        if (last == '\u0964' || last == '.') {
            if (punctPref == 0 && !keepFormal) return nfc.substring(0, nfc.length() - 1).trim();
            if (punctPref != 0) return nfc.substring(0, nfc.length() - 1) + punctPref;
        }
        return nfc;
    }

    /** Extracts the last safe quoted or reply line from multi-line text preceding the cursor. */
    public static String extractSafeQuotedContext(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) return "";
        String[] lines = beforeCursor.toString().split("\\r?\\n", -1);
        String cand = "";
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim(); if (line.isEmpty()) continue;
            String q = stripQuotePrefix(line); if (q != null && !q.isEmpty()) { cand = q; break; }
        }
        if (cand.isEmpty() && lines.length >= 2) {
            for (int i = lines.length - 2; i >= 0; i--) { String l = lines[i].trim(); if (!l.isEmpty()) { cand = l; break; } }
        }
        return (cand.length() >= 2 && isSafeClipboardCandidate(cand)) ? Normalizer.normalize(cand, Normalizer.Form.NFC) : "";
    }

    private static String stripQuotePrefix(String line) {
        if (line.startsWith(">") || line.startsWith("|") || line.startsWith("\u00BB")) {
            int i = 0;
            while (i < line.length() && (">|\u00BB".indexOf(line.charAt(i)) >= 0 || Character.isWhitespace(line.charAt(i)))) i++;
            return trimMatchingQuotes(line.substring(i).trim());
        }
        String lower = line.toLowerCase(Locale.US);
        for (String p : new String[]{"reply:", "re:", "উত্তর:", "প্রশ্ন:"}) {
            if (lower.startsWith(p)) return trimMatchingQuotes(line.substring(p.length()).trim());
        }
        return null;
    }

    private static String trimMatchingQuotes(String s) {
        if (s.length() >= 2) {
            char f = s.charAt(0), l = s.charAt(s.length() - 1);
            if ((f == '"' && l == '"') || (f == '\'' && l == '\'') || (f == '\u201C' && l == '\u201D')) return s.substring(1, s.length() - 1).trim();
        }
        return s;
    }

    /** Fail-closed privacy guard rejecting OTPs, passwords, PINs, card runs, URLs/tokens, control chars & >320 chars. */
    public static boolean isSafeClipboardCandidate(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        String t = text.toString().trim();
        if (t.isEmpty() || t.length() > MAX_CLIPBOARD_CHARS) return false;
        for (int i = 0; i < t.length(); i++) { char c = t.charAt(i); if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') return false; }
        if (RamblerBanglaAiSettings.URL_SCHEME_PATTERN.matcher(t).find() || RamblerBanglaAiSettings.SECRET_TOKEN_PATTERN.matcher(t).find()
                || PASSWORD_KEYWORD_PATTERN.matcher(t).find() || PURE_SHORT_DIGITS.matcher(t).matches() || CARD_LIKE_RUN.matcher(t).find()) return false;
        return !(OTP_KEYWORD_PATTERN.matcher(t).find() && OTP_DIGIT_RUN.matcher(t).find());
    }
}
