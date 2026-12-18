/*
 * 100%-offline on-device Bangla Smart Reply Engine & Safe Context Guards (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classifies incoming Bangla, Banglish, or English message context across 14 conversational
 * intents and produces 3 concise Bangla replies ({@link #TONE_SHORT}, {@link #TONE_POLITE},
 * {@link #TONE_FORMAL}) adapted to the user's {@link RamblerWritingStyleStore} register and
 * punctuation preferences. Enforces strict fail-closed filtering on clipboard and quoted text.
 */
public final class RamblerBanglaSmartReplyEngine {
    public static final String TONE_SHORT = "short";
    public static final String TONE_POLITE = "polite";
    public static final String TONE_FORMAL = "formal";

    public static final int MAX_CLIPBOARD_CHARS = 320;

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)(?:https?://|ftp://|www\\.|[a-z0-9\\-]+://)");
    private static final Pattern SECRET_TOKEN_PATTERN = Pattern.compile(
            "(?i)(?:bearer\\s+[a-z0-9._\\-]{8,}|ghp_[a-z0-9]{10,}|aiza[0-9a-z_\\-]{10,}|"
                    + "sk-[a-z0-9_\\-]{10,}|xox[baprs]-[a-z0-9\\-]{8,}|eyj[a-z0-9_\\-]{10,}|"
                    + "(?:token|api_?key|secret|auth)\\s*=\\s*[^\\s]{4,}|[a-z0-9+/=_-]{28,})");
    private static final Pattern PASSWORD_KEYWORD_PATTERN = Pattern.compile(
            "(?iu)(?:\\b(?:password|passwd|pwd|passcode|pin\\s*code|mpin|tpin|cvv|cvc|secret)\\b|"
                    + "\\bpin\\b\\s*(?:is|:|=|-)?\\s*[0-9\\u09E6-\\u09EF]{3,}|"
                    + "[0-9\\u09E6-\\u09EF]{3,}\\s*(?:is\\s+)?\\bpin\\b|"
                    + "পাসওয়ার্ড|গোপন\\s*কোড|সিক্রেট|"
                    + "(?:পিন)\\s*(?:নম্বর|নাম্বার|কোড|হলো|:|=)?\\s*[0-9\\u09E6-\\u09EF]{3,})");
    private static final Pattern OTP_KEYWORD_PATTERN = Pattern.compile(
            "(?iu)(?:\\b(?:otp|verification|verify|one[-\\s]?time|2fa|mfa|passcode|code)\\b|"
                    + "ওটিপি|ভেরিফিকেশন|যাচাই|কোড)");
    private static final Pattern OTP_DIGIT_RUN = Pattern.compile(
            "(?<![0-9\\u09E6-\\u09EF])[0-9\\u09E6-\\u09EF]{4,8}(?![0-9\\u09E6-\\u09EF])");
    private static final Pattern PURE_SHORT_DIGITS = Pattern.compile(
            "^\\s*[0-9\\u09E6-\\u09EF]{4,8}\\s*$");
    private static final Pattern CARD_LIKE_RUN = Pattern.compile(
            "(?<![0-9\\u09E6-\\u09EF])(?:[0-9\\u09E6-\\u09EF][ -]?){13,19}(?![0-9\\u09E6-\\u09EF])");

    // Intent matching patterns (ordered carefully for Bangla / Banglish / English)
    private static final Pattern P_HEALTH = Pattern.compile(
            "(?iu)(?:শরীর|অসুস্থ|জ্বর|ঠান্ডা|মাথা\\s*ব্যথা|সুস্থ|ডাক্তার|হাসপাতাল|"
                    + "\\b(?:sick|fever|ill|unwell|doctor|hospital|headache|cold|health|osustho|shorir|jor)\\b)");
    private static final Pattern P_APOLOGY = Pattern.compile(
            "(?iu)(?:দুঃখিত|মাফ\\s*কর|ক্ষমা|সরি|ভুল\\s*হয়|দেরি\\s*হল|দেরি\\s*হয়ে|"
                    + "\\b(?:sorry|apologize|apologies|my bad|forgive|late|maaf|dukkhito)\\b)");
    private static final Pattern P_CONGRATS = Pattern.compile(
            "(?iu)(?:অভিনন্দন|শুভকামনা|শুভ\\s*জন্মদিন|ঈদ\\s*মোবারক|মুবারক|মোবারক|সাবাশ|দারুণ\\s*খবর|"
                    + "\\b(?:congrats|congratulations|happy birthday|eid mubarak|well done|proud of you|shuvo|ovhinondon|obhinondon)\\b)");
    private static final Pattern P_THANKS = Pattern.compile(
            "(?iu)(?:ধন্যবাদ|থ্যাংক|কৃতজ্ঞ|শুকরিয়া|"
                    + "\\b(?:thanks|thank you|thx|ty|tysm|appreciate|grateful|shukriya|dhonnobad)\\b)");
    private static final Pattern P_FAREWELL = Pattern.compile(
            "(?iu)(?:আল্লাহ\\s*হাফেজ|খোদা\\s*হাফেজ|বিদায়|শুভ\\s*রাত্রি|পরে\\s*কথা\\s*হবে|আসি\\s*তাহলে|রাখি|"
                    + "\\b(?:bye|goodbye|good night|goodnight|see you|take care|ttyl|allah hafez|khoda hafez|tata)\\b)");
    private static final Pattern P_MEETING_CALL = Pattern.compile(
            "(?iu)(?:মিটিং|কল\\s*কর|কল\\s*দিন|কল\\s*দাও|ফোন\\s*কর|ফোন\\s*দিন|জুম|গুগল\\s*মিট|কথা\\s*বলা\\s*যাবে|কথা\\s*বলব|"
                    + "\\b(?:meeting|call|zoom|google meet|phone|ring|voice call|video call|kotha)\\b)");
    private static final Pattern P_ETA_LOCATION = Pattern.compile(
            "(?iu)(?:কখন\\s*আস|কখন\\s*পৌঁছ|কোথায়\\s*আছ|কোথায়\\s*গেল|কোথায়\\s*যাচ|কতক্ষণ|কয়টায়|পৌঁছেছ|পৌঁছাল|"
                    + "\\b(?:where are you|eta|when will you|arrive|reaching|on the way|kothay|kokhon|kotokkhon|pouchh)\\b)");
    private static final Pattern P_DOCUMENT_SENT = Pattern.compile(
            "(?iu)(?:পাঠিয়েছি|পাঠিয়ে\\s*দি|ফাইল|ডকুমেন্ট|পিডিএফ|ছবি\\s*পাঠ|লিংক|রিপোর্ট|ইমেইল\\s*করে|মেইল\\s*করে|চেক\\s*কর|"
                    + "\\b(?:sent|attached|attachment|file|pdf|document|doc|report|email|check mail|pathaisi|pathiyechi)\\b)");
    private static final Pattern P_HELP_REQUEST = Pattern.compile(
            "(?iu)(?:সাহায্য|হেল্প|করে\\s*দেবেন|করে\\s*দিও|পাঠিয়ে\\s*দাও|পাঠাবেন|একটু\\s*দেখবেন|একটু\\s*দেখো|দরকার\\s*ছিল|"
                    + "\\b(?:help|please send|could you|can you|need help|assist|sahajjo|pathaben|dekhben)\\b)");
    private static final Pattern P_BUSY_AVAIL = Pattern.compile(
            "(?iu)(?:ব্যস্ত|ফ্রি\\s*আছ|ফ্রি\\s*আচ|সময়\\s*হবে|সময়\\s*আছে|এখন\\s*পারবেন|এখন\\s*পারবে|"
                    + "\\b(?:busy|free now|available|free today|got a minute|somoy|besto)\\b)");
    private static final Pattern P_SALAM = Pattern.compile(
            "(?iu)(?:আসসালামু|(?<![\\u0980-\\u09FF])সালাম(?![\\u0980-\\u09FF])|"
                    + "\\b(?:salam|assalamu|assalam|as-salamu)\\b)");
    private static final Pattern P_GREETING = Pattern.compile(
            "(?iu)(?:হ্যালো|হাই|কেমন\\s*আছ|কেমন\\s*আছেন|নমস্কার|সুপ্রভাত|শুভ\\s*সকাল|শুভ\\s*সন্ধ্যা|কী\\s*অবস্থা|"
                    + "\\b(?:hello|hi|hey|good morning|good afternoon|good evening|how are you|kemon acho|kemon achen|kemon achis|ki obostha)\\b)");
    private static final Pattern P_YES_NO = Pattern.compile(
            "(?iu)(?:ঠিক\\s*আছে\\s*তো|রাজি|হবে\\s*কি|করবেন\\s*কি|পারবেন\\s*কি|যাবেন\\s*কি|নিশ্চিত|কনফার্ম|"
                    + "\\b(?:ok\\?|okay\\?|confirm|confirmed|ready\\?|sure\\?|agree|hobeki|hobe ki|parben|jaben ki)\\b)");
    private static final Pattern P_QUESTION = Pattern.compile(
            "(?iu)(?:\\?|(?<![\\u0980-\\u09FF])(?:কী|কি)(?![\\u0980-\\u09FF])|কেন|কীভাবে|কোথায়|কবে|কোনটা|"
                    + "\\b(?:who|what|why|how|when|where|which|koto|keno|kivabe|kothay|kobe)\\b)");

    /** Single smart-reply chip candidate. */
    public static final class ReplySuggestion {
        public final String tone;
        public final String label;
        public final String replyText;
        public final String intentId;

        public ReplySuggestion(String tone, String label, String replyText, String intentId) {
            this.tone = tone == null ? TONE_POLITE : tone;
            this.label = label == null ? "Polite" : label;
            this.replyText = replyText == null ? "" : replyText;
            this.intentId = intentId == null ? "default" : intentId;
        }
    }

    private RamblerBanglaSmartReplyEngine() {}

    public static List<ReplySuggestion> generateReplies(Context ctx, String incomingContext) {
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(ctx);
        boolean useCasual = "casual_tumi".equals(style.dominantRegister)
                || "casual_tui".equals(style.dominantRegister);
        char punctPref = resolveStatementPunctuation(style);

        String trimmed = incomingContext == null ? "" : Normalizer.normalize(incomingContext, Normalizer.Form.NFC).trim();
        String intent = classifyIntent(trimmed);
        boolean isSalam = "greeting".equals(intent) && P_SALAM.matcher(trimmed).find();

        String shortReply;
        String politeReply;
        String formalReply;

        switch (intent) {
            case "greeting":
                if (isSalam) {
                    shortReply = "ওয়ালাইকুম আসসালাম।";
                    politeReply = useCasual
                            ? "ওয়ালাইকুম আসসালাম, ভালো আছি। তুমি কেমন আছো?"
                            : "ওয়ালাইকুম আসসালাম, ভালো আছি। আপনি কেমন আছেন?";
                    formalReply = "ওয়ালাইকুম আসসালাম, আলহামদুলিল্লাহ ভালো আছি। আপনি কেমন আছেন?";
                } else {
                    shortReply = "হ্যালো, ভালো আছি।";
                    politeReply = useCasual
                            ? "ভালো আছি, ধন্যবাদ! তুমি কেমন আছো?"
                            : "ভালো আছি, ধন্যবাদ! আপনি কেমন আছেন?";
                    formalReply = "নমস্কার, ভালো আছি। আপনি কেমন আছেন?";
                }
                break;

            case "thanks":
                shortReply = "স্বাগতম।";
                politeReply = useCasual
                        ? "অনেক ধন্যবাদ, কোনো ব্যাপার না।"
                        : "অসংখ্য ধন্যবাদ, কোনো অসুবিধা নেই।";
                formalReply = "আপনাকেও অসংখ্য ধন্যবাদ।";
                break;

            case "eta_location":
                shortReply = "আসছি, ১০ মিনিট লাগবে।";
                politeReply = useCasual
                        ? "আমি পথে আছি, কিছুক্ষণের মধ্যেই পৌঁছাবো।"
                        : "আমি পথে আছি, কিছুক্ষণের মধ্যেই পৌঁছে যাব।";
                formalReply = "আমি ইতোমধ্যে রওনা দিয়েছি, অল্প সময়ের মধ্যেই পৌঁছে যাব।";
                break;

            case "meeting_call":
                shortReply = "এখন ফ্রি আছি, কল দাও।";
                if (!useCasual) shortReply = "এখন ফ্রি আছি, কল দিন।";
                politeReply = useCasual
                        ? "এখন কথা বলা যাবে, তুমি কল দাও।"
                        : "এখন কথা বলা যাবে, আপনি কল দিতে পারেন।";
                formalReply = "জি, এখন মিটিং বা কলে কথা বলা যাবে। অনুগ্রহ করে কল দিন।";
                break;

            case "busy_availability":
                shortReply = "এখন একটু ব্যস্ত আছি।";
                politeReply = useCasual
                        ? "এখন একটু কাজে ব্যস্ত, ফ্রি হয়ে তোমাকে জানাচ্ছি।"
                        : "এখন একটু কাজে ব্যস্ত আছি, ফ্রি হয়ে আপনাকে জানাচ্ছি।";
                formalReply = "দুঃখিত, এই মুহূর্তে একটু ব্যস্ত আছি। ফ্রি হয়েই আপনার সাথে যোগাযোগ করব।";
                break;

            case "yes_no_confirm":
                shortReply = "জি, ঠিক আছে।";
                politeReply = useCasual
                        ? "হ্যাঁ, ঠিক আছে, আমি রাজি আছি।"
                        : "জি, ঠিক আছে, আমি সম্মত আছি।";
                formalReply = "জি, অবশ্যই, বিষয়টি চূড়ান্ত করা হলো।";
                break;

            case "apology":
                shortReply = "কোনো সমস্যা নেই।";
                politeReply = useCasual
                        ? "একদম চিন্তা করো না, ঠিক আছে।"
                        : "কোনো অসুবিধা নেই, একদম চিন্তা করবেন না।";
                formalReply = "কোনো অসুবিধা নেই, বিষয়টি নিয়ে দুশ্চিন্তার কিছু নেই।";
                break;

            case "congrats":
                shortReply = "অনেক ধন্যবাদ!";
                politeReply = useCasual
                        ? "তোমাকে অনেক ধন্যবাদ, শুনে খুব ভালো লাগলো!"
                        : "আপনাকে অনেক ধন্যবাদ, শুনে খুব আনন্দিত হলাম!";
                formalReply = "আপনার শুভেচ্ছার জন্য আন্তরিক ধন্যবাদ ও কৃতজ্ঞতা।";
                break;

            case "help_request":
                shortReply = "অবশ্যই, দেখে দিচ্ছি।";
                politeReply = useCasual
                        ? "ঠিক আছে, আমি এখনই দেখে তোমাকে সাহায্য করছি।"
                        : "জি, অবশ্যই, আমি এখনই দেখে আপনাকে সাহায্য করছি।";
                formalReply = "জি, অবশ্যই। আমি বিষয়টি দেখে যত দ্রুত সম্ভব আপনাকে জানাচ্ছি।";
                break;

            case "document_sent":
                shortReply = "পেয়েছি, ধন্যবাদ।";
                politeReply = useCasual
                        ? "ফাইলটা পেয়েছি, দেখে তোমাকে জানাচ্ছি।"
                        : "নথিটি পেয়েছি, দেখে আপনাকে জানাচ্ছি।";
                formalReply = "ধন্যবাদ, আপনার পাঠানো ফাইলটি পেয়েছি। পর্যালোচনা করে শীঘ্রই জানাচ্ছি।";
                break;

            case "health_wellbeing":
                shortReply = "তাড়াতাড়ি সুস্থ হও।";
                if (!useCasual) shortReply = "তাড়াতাড়ি সুস্থ হন।";
                politeReply = useCasual
                        ? "খুব খারাপ লাগলো শুনে, নিজের যত্ন নিও এবং বিশ্রাম নাও।"
                        : "শুনে খুব খারাপ লাগলো, নিজের যত্ন নেবেন এবং পর্যাপ্ত বিশ্রাম নেবেন।";
                formalReply = "আপনার দ্রুত সুস্থতা কামনা করছি। অনুগ্রহ করে নিজের যত্ন নিন।";
                break;

            case "farewell":
                shortReply = "আল্লাহ হাফেজ।";
                politeReply = useCasual
                        ? "ঠিক আছে, পরে কথা হবে। ভালো থেকো।"
                        : "ঠিক আছে, পরে কথা হবে। ভালো থাকবেন।";
                formalReply = "ভালো থাকবেন, আল্লাহ হাফেজ। পরে আবার কথা হবে।";
                break;

            case "question_general":
                shortReply = "একটু দেখে জানাচ্ছি।";
                politeReply = useCasual
                        ? "আমি বিষয়টি দেখে একটু পরে তোমাকে জানাচ্ছি।"
                        : "আমি বিষয়টি দেখে একটু পরে আপনাকে জানাচ্ছি।";
                formalReply = "বিষয়টি যাচাই করে আমি দ্রুত আপনাকে বিস্তারিত জানাচ্ছি।";
                break;

            case "default":
            default:
                shortReply = "ঠিক আছে।";
                politeReply = useCasual
                        ? "বুঝেছি, একটু পরে তোমাকে জানাচ্ছি।"
                        : "বুঝেছি, একটু পরে আপনাকে জানাচ্ছি।";
                formalReply = "জি, বিষয়টি দেখছি এবং অল্প সময়ের মধ্যে আপনাকে জানাচ্ছি।";
                break;
        }

        ArrayList<ReplySuggestion> out = new ArrayList<>(3);
        out.add(new ReplySuggestion(
                TONE_SHORT, "Short",
                formatReply(shortReply, punctPref, false), intent));
        out.add(new ReplySuggestion(
                TONE_POLITE, "Polite",
                formatReply(politeReply, punctPref, false), intent));
        out.add(new ReplySuggestion(
                TONE_FORMAL, "Formal",
                formatReply(formalReply, punctPref, true), intent));
        return Collections.unmodifiableList(out);
    }

    private static String classifyIntent(String text) {
        if (text.isEmpty()) return "default";
        if (P_HEALTH.matcher(text).find()) return "health_wellbeing";
        if (P_APOLOGY.matcher(text).find()) return "apology";
        if (P_CONGRATS.matcher(text).find()) return "congrats";
        if (P_THANKS.matcher(text).find()) return "thanks";
        if (P_FAREWELL.matcher(text).find()) return "farewell";
        if (P_MEETING_CALL.matcher(text).find()) return "meeting_call";
        if (P_ETA_LOCATION.matcher(text).find()) return "eta_location";
        if (P_DOCUMENT_SENT.matcher(text).find()) return "document_sent";
        if (P_HELP_REQUEST.matcher(text).find()) return "help_request";
        if (P_BUSY_AVAIL.matcher(text).find()) return "busy_availability";
        if (P_SALAM.matcher(text).find() || P_GREETING.matcher(text).find()) return "greeting";
        if (P_YES_NO.matcher(text).find()) return "yes_no_confirm";
        if (P_QUESTION.matcher(text).find()) return "question_general";
        return "default";
    }

    private static char resolveStatementPunctuation(RamblerWritingStyleStore.StyleSnapshot style) {
        if (style == null || !style.hasData()) return '\u0964';
        if (style.periodCount > style.dariCount && style.periodCount > style.bareCount) {
            return '.';
        }
        if (style.bareCount > style.dariCount && style.bareCount > style.periodCount) {
            return 0;
        }
        return '\u0964';
    }

    private static String formatReply(String raw, char punctPref, boolean keepTerminalOnFormal) {
        String nfc = Normalizer.normalize(raw, Normalizer.Form.NFC).trim();
        if (nfc.isEmpty()) return nfc;
        char last = nfc.charAt(nfc.length() - 1);
        if (last == '?' || last == '!') return nfc;
        if (last == '\u0964' || last == '.') {
            if (punctPref == 0 && !keepTerminalOnFormal) {
                return nfc.substring(0, nfc.length() - 1).trim();
            }
            if (punctPref != 0) {
                return nfc.substring(0, nfc.length() - 1) + punctPref;
            }
        }
        return nfc;
    }

    /**
     * Extracts the last safe quoted or reply line from multi-line text preceding the cursor,
     * returning {@code ""} if no multi-line/quoted context exists or if sensitive data is detected.
     */
    public static String extractSafeQuotedContext(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) return "";
        String raw = beforeCursor.toString();
        String[] lines = raw.split("\\r?\\n", -1);
        String candidate = "";

        // 1. Prefer explicit quoted / reply-prefixed lines (last match wins)
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            String strippedQuote = stripQuotePrefix(line);
            if (strippedQuote != null && !strippedQuote.isEmpty()) {
                candidate = strippedQuote;
                break;
            }
        }

        // 2. Otherwise, if cursor is after at least one newline, inspect the preceding non-empty line
        if (candidate.isEmpty() && lines.length >= 2) {
            for (int i = lines.length - 2; i >= 0; i--) {
                String line = lines[i].trim();
                if (!line.isEmpty()) {
                    candidate = line;
                    break;
                }
            }
        }

        if (candidate.length() < 2) return "";
        if (!isSafeClipboardCandidate(candidate)) return "";
        return Normalizer.normalize(candidate, Normalizer.Form.NFC);
    }

    private static String stripQuotePrefix(String line) {
        if (line.startsWith(">") || line.startsWith("|") || line.startsWith("\u00BB")) {
            int i = 0;
            while (i < line.length()) {
                char c = line.charAt(i);
                if (c == '>' || c == '|' || c == '\u00BB' || Character.isWhitespace(c)) i++;
                else break;
            }
            return trimMatchingQuotes(line.substring(i).trim());
        }
        String lower = line.toLowerCase(Locale.US);
        String[] prefixes = {"reply:", "re:", "উত্তর:", "প্রশ্ন:"};
        for (String p : prefixes) {
            if (lower.startsWith(p)) {
                return trimMatchingQuotes(line.substring(p.length()).trim());
            }
        }
        return null;
    }

    private static String trimMatchingQuotes(String s) {
        if (s.length() >= 2) {
            char first = s.charAt(0);
            char last = s.charAt(s.length() - 1);
            if ((first == '"' && last == '"')
                    || (first == '\'' && last == '\'')
                    || (first == '\u201C' && last == '\u201D')) {
                return s.substring(1, s.length() - 1).trim();
            }
        }
        return s;
    }

    /**
     * Fail-closed privacy guard for clipboard/quoted reply candidates. Rejects OTPs, passwords,
     * PINs, card-like digit runs, URLs/auth tokens, control chars, and text &gt; 320 chars.
     */
    public static boolean isSafeClipboardCandidate(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        String raw = text.toString();
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_CLIPBOARD_CHARS) return false;

        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') return false;
        }
        if (URL_PATTERN.matcher(trimmed).find()) return false;
        if (SECRET_TOKEN_PATTERN.matcher(trimmed).find()) return false;
        if (PASSWORD_KEYWORD_PATTERN.matcher(trimmed).find()) return false;
        if (PURE_SHORT_DIGITS.matcher(trimmed).matches()) return false;
        if (CARD_LIKE_RUN.matcher(trimmed).find()) return false;
        if (OTP_KEYWORD_PATTERN.matcher(trimmed).find() && OTP_DIGIT_RUN.matcher(trimmed).find()) {
            return false;
        }
        return true;
    }
}
