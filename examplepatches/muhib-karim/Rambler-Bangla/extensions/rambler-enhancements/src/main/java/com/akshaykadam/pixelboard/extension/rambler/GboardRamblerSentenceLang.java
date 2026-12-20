package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Multilingual (k2) AUTO dictation: clause/sentence language classification and mixed-script rendering. Pure String -> String with no mutable static state. */
final class GboardRamblerSentenceLang {
    private GboardRamblerSentenceLang() {}

    static final int T_PROT = 0, T_NEUTRAL = 1, T_BN_GRAM = 2, T_EN_GRAM = 3, T_BN = 4, T_EN = 5, T_COLL = 6, T_UNK = 7, T_CTX = 8, T_EN_WEAK = 9;
    static final String[] TAG = {"P", "N", "BG", "EG", "B", "E", "C", "U", "X", "e"};

    static final HashSet<String> BN_GRAM = wordSet("te ke ti der gulo gula tai tao ami amar amake amra amader tumi tomar tomake tomra tomader apni apnar apnake tara tader oder ja je jara jemon temon nai nei kintu tahole keno kothay kemon ekta ekti ei oi ota sheta ekhon tokhon ekhane okhane jodi karon jonno theke moddhe sathe shathe hobe hoy hoyeche hocche holo chilo achi acho achen koro kori korbo korchi korche korechi korecho kore korte dao dibo dite jabo jai jao jacchi jaccho ashbo ashchi ashche asche ashbe bolo bolbo boleche dekho dekhi lagbe thaki thake");
    static final HashSet<String> CONTEXT = wordSet("to take age pore tar o se re ra moto kobe tor tate e er ta jar ki na ar ora ante ache eta rate hate jane bose dine sore bare name nite mane bole kane ken asi ber dar dei doi hai hay kara mana mere pete sara ses soho uni val fire sale");
    static final HashSet<String> BN_CONTENT = wordSet("onek beshi kotha shobai sobai ektu gorom thanda tay thak tarpor bhalo valo sundor shundor kichu kisu kichui tokhon ajke kalke porshu shob shudhu abar khub thik accha achha hoyto mone pari parbo parbe pare lage lagche laglo jani bujhi bujhlam bujhbe bujhte bujhe bujhina bolle bole pura purata mishano mishai misai mishay dorkar kaj bari basha khabar khete khabo ghum pani taka rasta shomoy somoy bondhu bhai apu boro choto kharap mishti sokal bikel raat dupur shondha aste ashte taratari ekhuni ekdom kono keu amio tumio sheshe prothom korsi bolsi khaisi gesi hoise ashtese ashe jaitesi dekhsi parsi lagse kal jabe jaben ashen shuno shono bujhtasi bujhtesi bujhtase bujhtaso bujhteso bujhtachi bujhtechi kortasi kortesi kortase kortaso kortachi kortechi jaitasi jaitase jaitese jaitachi hoitase hoitese hoitasi astase astese ashtase dekhtasi dekhtesi dekhtase dekhtese boltasi boltesi boltase boltese khaitasi khaitesi choltase choltesi lagtaso lagteso lagtase lagtesi bujhsi bujhse korse hoilo gese paise dise nise bolse khaise dekhse partasi partesi thaktasi thaktesi likhtasi likhtesi shuntasi shuntesi banan paishi paisi asha likhchilam lokjon lokzon sab jono mishaye bujhos bolleo ramlar saler shaler dekha jak jakh");
    static final HashSet<String> EN_SLANG = wordSet("lol omg brb btw idk lmao thx pls plz np ikr tbh imo asap wtf ttyl gtg hmm haha hehe");
    static final HashSet<String> EN_GRAM = wordSet("i a an the is am are was were be been of in on at for with and or but you your he she it its we they my me him her our their this that these those will would can could should have has had do does did not no yes what when where how why who there here let it's don't doesn't i'm i'll can't won't isn't didn't we're you're that's wouldn't shouldn't couldn't haven't hasn't hadn't aren't weren't wasn't mustn't they're they've they'll they'd we've we'll we'd you've you'll you'd i've i'd he's she's he'll she'll he'd she'd let's there's here's what's who's where's when's how's from by about some any all very so if then");
    static final HashSet<String> COLLISION = wordSet("din por mon nam aj ha hole ma mile dam bon mama tin char ek dui ba niche jay hat rat pa kan rod at or sob mas dal dan dom gan goto jan jon mal nie ore sal sar tal kor mor dor jor bor kom jom kobe tor ora era rag");
    static final HashSet<String> RETRO = wordSet("ta ti eta ota sheta tai tao tay tate");
    static final HashSet<String> DEMOTION_EXEMPT = wordSet("amake tader sheta raate thake theke notun karon pashe ashle chini chino chinta chele matha baire chare poush falgun falgoon choitro choitra boisakh boishakh jyoisth joistho jyoishtho asar ashar shrabon srabon bhadro aswin ashwin kartik agrohayan ogrohayon magh mash");
    private static final HashSet<String> EN_ACHE_MODIFIERS = wordSet("back head stomach tooth ear muscle body heart belly tummy neck shoulder joint bad mild dull sharp severe constant terrible horrible");
    private static final HashSet<String> BN_POSSESSIVE_HATE = wordSet("amar tomar tar or amader tomader tader apnar nijer আমার তোমার তার আমাদের তোমাদের তাদের আপনার ওর নিজের এক দুই ডান বাম");
    private static final HashSet<String> BN_TEMPORAL_SALE = wordSet("oi ei sei shei goto agami agamee kon koto ওই এই সেই গত আগামী কোন কত");
    private static final HashSet<String> NON_EN_SHORT_BN = wordSet("ar ki na ta ra re se");
    private static final HashSet<String> UNAMBIGUOUS_CRF_BN = wordSet("ti te ke gulo gula der theke diye niye korte korbo hobe ache nai nei kintu tahole ekhon akhon ami tumi amra amar tomar eta ota sheta ei oi tai tao tara keno ja je oder");
    private static final HashSet<String> OR_POSSESSED_NOUNS = wordSet("nam kotha bari basa basha kaj sathe shathe kache jonno theke moddhe baba ma bhai bon chele meye bondhu shob sob mon matha taka gari phone laptop office room number");
    private static final HashSet<String> DEMO_TA_NEXT = wordSet("না ঠিক কিন্তু হলে হয় হবে হলো জানি জানে জানো নয় ছাড়া");
    private static final HashSet<String> DEMO_TA_PREV = wordSet("আমি তুমি আপনি সে তিনি আমরা তোমরা আপনারা তারা ও ওরা কেউ সবাই কিন্তু তবে যদি আর এবং তবু তবুও যে কারণ তাই");

    static final Pattern BN_SUFFIX = Pattern.compile("[a-z]{2,}(?:te|ke|er|der|ta|gulo|chi|cho|che|chen|chhi|chho|chhe|bo|ben|lam|len|lo|li|ecchi|ecche|eche|echi|echo|iye|iyeche|ish|tese|tesi|techi|teche|tasi|taso|tasen|tachi|tacho|tachen|tisi|tiso|tisen|chhilo|chhilam|chhilen|chhili)$");
    static final Pattern BN_DIGRAPH = Pattern.compile("(?:bh|dh|kh|jh|chh)(?:[aeiou]|t[aei]|s[aeio]|l[aeio])");
    static final Pattern HASHTAG = Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+");
    static final String[] LETTER = {"\u098f", "\u09ac\u09bf", "\u09b8\u09bf", "\u09a1\u09bf", "\u0987", "\u098f\u09ab", "\u099c\u09bf", "\u098f\u0987\u099a", "\u0986\u0987", "\u099c\u09c7", "\u0995\u09c7", "\u098f\u09b2", "\u098f\u09ae", "\u098f\u09a8", "\u0993", "\u09aa\u09bf", "\u0995\u09bf\u0989", "\u0986\u09b0", "\u098f\u09b8", "\u099f\u09bf", "\u0987\u0989", "\u09ad\u09bf", "\u09a1\u09be\u09ac\u09cd\u09b2\u09bf\u0989", "\u098f\u0995\u09cd\u09b8", "\u0993\u09af\u09bc\u09be\u0987", "\u099c\u09c7\u09a1"};

    static HashSet<String> set(String... a) { return stringSet(a); }
    static String process(String s) { try { String out = run(s, null); GboardRamblerDiag.bump("v30-sent"); return out; } catch (Throwable t) { try { GboardRamblerDiag.bump("v30-sent-fallback"); } catch (Throwable ignored) {} return null; } }
    static String trace(String s) { StringBuilder tr = new StringBuilder(); run(s, tr); return tr.toString(); }
    static boolean latin(char c) { return isLatinLetter(c); }
    static String run(String s, StringBuilder tr) { try { return run0(s, tr); } catch (RuntimeException e) { throw e; } catch (Exception e) { throw new IllegalStateException(e); } }

    static String run0(String s, StringBuilder tr) throws Exception {
        if (s == null || s.isEmpty()) return s;
        int n = s.length(), N = 0; boolean[] prot = new boolean[n];
        mark(prot, URL_SPAN.matcher(s), n); mark(prot, EMAIL_SPAN.matcher(s), n); mark(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(s), n);
        mark(prot, GboardRamblerSegmentLock.TIME_SUFFIX.matcher(s), n); mark(prot, HASHTAG.matcher(s), n); mark(prot, ALPHANUM_CODE_SPAN.matcher(s), n);
        Collection<?> english = ENGLISH; if (english == null) throw new IllegalStateException("dict");
        String[] tok = new String[n]; int[] start = new int[n], cStarts = new int[16], cEnds = new int[16];
        for (int i = 0; i < n; ) {
            if (latin(s.charAt(i))) {
                int j = i + 1; while (j < n && latin(s.charAt(j))) j++;
                while (j + 1 < n && (s.charAt(j) == '\'' || s.charAt(j) == '\u2019') && latin(s.charAt(j + 1))) { j++; while (j < n && latin(s.charAt(j))) j++; }
                tok[N] = s.substring(i, j); start[N++] = i; i = j;
            } else { tok[N] = String.valueOf(s.charAt(i)); start[N++] = i++; }
        }
        StringBuilder out = new StringBuilder(n + 16);
        for (int a = 0; a < N; ) {
            int sentEnd = a, clauseStart = a, cc = 0;
            while (sentEnd < N) {
                String t = tok[sentEnd];
                if ("\n".equals(t)) {
                    sentEnd++; if (cc == cStarts.length) { cStarts = Arrays.copyOf(cStarts, cc * 2); cEnds = Arrays.copyOf(cEnds, cc * 2); }
                    cStarts[cc] = clauseStart; cEnds[cc++] = sentEnd; clauseStart = sentEnd; break;
                }
                if ((isEnd(t) || isClauseBreak(t)) && !prot[start[sentEnd]]) {
                    boolean endSent = isEnd(t); int k = sentEnd; while (k + 1 < N && (isEnd(tok[k + 1]) || isClauseBreak(tok[k + 1]))) if (isEnd(tok[++k])) endSent = true;
                    sentEnd = k + 1;
                    if (k + 1 >= N || Character.isWhitespace(tok[k + 1].charAt(0))) {
                        if (cc == cStarts.length) { cStarts = Arrays.copyOf(cStarts, cc * 2); cEnds = Arrays.copyOf(cEnds, cc * 2); }
                        cStarts[cc] = clauseStart; cEnds[cc++] = sentEnd; clauseStart = sentEnd; if (endSent) break;
                    }
                    continue;
                }
                sentEnd++;
            }
            if (clauseStart < sentEnd) { if (cc == cStarts.length) { cStarts = Arrays.copyOf(cStarts, cc * 2); cEnds = Arrays.copyOf(cEnds, cc * 2); } cStarts[cc] = clauseStart; cEnds[cc++] = sentEnd; }
            int sFlags = sentenceStrengthFlags(tok, start, prot, a, sentEnd, english);
            for (int ci = 0; ci < cc; ci++) emitSentence(tok, start, prot, cStarts[ci], cEnds[ci], (sFlags & 1) != 0, (sFlags & 2) != 0, cStarts[ci] == a, english, out, tr);
            a = sentEnd;
        }
        return out.toString();
    }

    static boolean bnEvidence(int[] cls, int k) { return k >= 0 && (cls[k] == T_BN_GRAM || cls[k] == T_BN); }
    static boolean enEvidence(int[] cls, int k) { return k >= 0 && (cls[k] == T_EN || cls[k] == T_EN_GRAM || cls[k] == T_EN_WEAK); }
    static int prev(int[] cls, int x) { for (int k = x - 1; k >= 0; k--) if (cls[k] != T_NEUTRAL) return cls[k] == T_CTX ? -1 : k; return -1; }
    static int next(int[] cls, int x) { for (int k = x + 1; k < cls.length; k++) if (cls[k] != T_NEUTRAL) return cls[k] == T_CTX ? -1 : k; return -1; }
    static boolean isEnd(String t) { return t.length() == 1 && ".?!\u0964\u2026".indexOf(t.charAt(0)) >= 0; }
    static boolean isClauseBreak(String t) { return t.length() == 1 && ",;:\u2014".indexOf(t.charAt(0)) >= 0; }
    static boolean isBengaliChar(char c) { return isBengali(c); }
    private static int immediatePrevTok(String[] tok, int a, int pos) { for (int k = pos - 1; k >= a; k--) if (!tok[k].isEmpty() && !Character.isWhitespace(tok[k].charAt(0))) return k; return -1; }
    private static int immediateNextTok(String[] tok, int b, int pos) { for (int k = pos + 1; k < b; k++) if (!tok[k].isEmpty() && !Character.isWhitespace(tok[k].charAt(0))) return k; return -1; }
    static void mark(boolean[] p, Matcher m, int n) { while (m.find()) for (int x = m.start(); x < m.end() && x < n; x++) p[x] = true; }
    private static String loNorm(String s) { String lo = s.toLowerCase(Locale.US); return lo.indexOf('\u2019') >= 0 ? lo.replace('\u2019', '\'') : lo; }
    static int classify(String t, boolean isProt, Collection<?> english) throws Exception { return classify(t, isProt, english, false); }

    @SuppressWarnings("unchecked")
    static int classify(String t, boolean isProt, Collection<?> english, boolean clauseAllCaps) throws Exception {
        if (isProt) return T_PROT; if (!latin(t.charAt(0))) return T_NEUTRAL;
        String lo = loNorm(t); if (!clauseAllCaps && isAllCapsToken(t, lo)) return T_EN;
        if ("bangla".equals(lo) || "bengali".equals(lo) || "allah".equals(lo) || "bangladesh".equals(lo) || CONTEXT.contains(lo)) return T_CTX;
        if (BN_GRAM.contains(lo)) return T_BN_GRAM; if (EN_GRAM.contains(lo)) return T_EN_GRAM; if (BN_CONTENT.contains(lo)) return T_BN; if (EN_SLANG.contains(lo)) return T_EN;
        if (t.length() == 1) return T_NEUTRAL; if (hasInternalUpper(t)) return T_EN;
        if (COLLISION.contains(lo)) return T_COLL; if (DEMOTION_EXEMPT.contains(lo)) return T_BN; if (english.contains(lo)) return T_EN;
        int ap = lo.indexOf('\'');
        if (ap >= 0 && (GboardRamblerLoanSpell.isEnglishContraction(lo, english) || (ap > 0 && english.contains(lo.substring(0, ap))) || (ap >= 2 && lo.endsWith("'s")))) return T_EN;
        if (GboardRamblerSegmentLock.englishByInflection(lo) || GboardRamblerLoanSpell.OVERRIDE.containsKey(lo) || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(lo)) return T_EN;
        if (!"rambler".equals(lo) && EXCEPTIONS.containsKey(lo)) return T_BN; if (GboardRamblerLoanSpell.banglish(lo) != null) return T_BN;
        if (english instanceof Set && GboardRamblerEnglishG2P.isEnglishCompoundOrDerived(lo, (Set<String>) english)) return T_EN;
        if (GboardRamblerLoanSpell.loanTableDirect(lo) != null) return T_EN;
        if (GboardRamblerTier1.get(lo) != null || GboardRamblerPhoneticDecoder.decode(lo, null, null) != null) return T_BN;
        if (convertToken(lo, lo) == null) return T_UNK;
        return (BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find()) ? T_BN : T_UNK;
    }

    private static boolean isTitleCaseToken(String t) { return t.length() > 1 && Character.isUpperCase(t.charAt(0)) && t.substring(1).equals(t.substring(1).toLowerCase(Locale.US)); }

    private static boolean isAllCapsBanglishSpan(String[] tok, int[] start, boolean[] prot, int a, int b, Collection<?> english) {
        int multiLatin = 0; boolean hasLongBn = false;
        for (int x = a; x < b; x++) {
            String t = tok[x]; if (t.length() < 2 || prot[start[x]] || !latin(t.charAt(0))) continue;
            multiLatin++; String lo = loNorm(t);
            if (!t.equals(t.toUpperCase(Locale.US)) || lo.equals(t) || EN_GRAM.contains(lo) || EN_SLANG.contains(lo)) return false;
            boolean isBnCore = BN_GRAM.contains(lo) || BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo);
            if (english.contains(lo) && !isBnCore && !COLLISION.contains(lo) && !CONTEXT.contains(lo)) return false;
            if (lo.length() >= 4 && isBnCore) hasLongBn = true;
        }
        return multiLatin >= 2 && hasLongBn;
    }

    private static int sentenceStrengthFlags(String[] tok, int[] start, boolean[] prot, int a, int b, Collection<?> english) throws Exception {
        double wbBn = 0, weBn = 0, wbEn = 0, weEn = 0; int nb = 0;
        boolean first = true, blockedEn = false, spanAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
        for (int x = a; x < b; x++) {
            String t = tok[x]; if (!t.isEmpty() && isBengali(t.charAt(0))) return 1;
            int c = classify(t, prot[start[x]], english, spanAllCaps), cBn = c, cEn = c; String lo = loNorm(t);
            if (c == T_BN_GRAM) blockedEn = true;
            else if (c == T_BN) {
                boolean isTitleMid = !first && isTitleCaseToken(t);
                if (isTitleMid && !BN_CONTENT.contains(lo) && !DEMOTION_EXEMPT.contains(lo)) cBn = T_UNK;
                if (BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo)
                        || (!isTitleMid && ((!"rambler".equals(lo) && EXCEPTIONS.containsKey(lo)) || GboardRamblerLoanSpell.banglish(lo) != null))) blockedEn = true;
                if (isTitleMid) cEn = T_UNK;
            }
            if (c != T_NEUTRAL && c != T_PROT) first = false;
            if (cBn == T_BN_GRAM) { wbBn += 2; nb++; } else if (cBn == T_EN_GRAM) weBn += 2; else if (cBn == T_BN) { wbBn += 1; nb++; } else if (cBn == T_EN) weBn += 1; else if (cBn == T_COLL) wbBn += 0.5;
            if (cEn == T_EN_GRAM) weEn += 2; else if (cEn == T_EN) weEn += 1; else if (cEn == T_BN) wbEn += 1; else if (cEn == T_COLL) wbEn += 0.5;
        }
        return ((nb >= 2 && wbBn >= weBn) ? 1 : 0) | ((!blockedEn && weEn >= 3.0 && weEn > wbEn * 2.0) ? 2 : 0);
    }

    private static boolean resolveContextWord(String[] tok, int[] cls, int a, int b, int x, Collection<?> english, boolean hasPrelimBn, boolean sentStrongEn, boolean finalPass) {
        int pos = a + x, lp = immediatePrevTok(tok, a, pos), rn = immediateNextTok(tok, b, pos), p = prev(cls, x), nx = next(cls, x);
        boolean leftBn = lp >= a && (isBengali(tok[lp].charAt(0)) || bnEvidence(cls, lp - a)), rightBn = rn >= a && (isBengali(tok[rn].charAt(0)) || bnEvidence(cls, rn - a));
        boolean leftEn = lp >= a && enEvidence(cls, lp - a), rightEn = rn >= a && enEvidence(cls, rn - a);
        boolean leftHasBn = leftBn || (!leftEn && bnEvidence(cls, p)), rightHasBn = rightBn || (!rightEn && bnEvidence(cls, nx));
        boolean near = leftHasBn || rightHasBn, bothSideBn = leftHasBn && rightHasBn;
        boolean hasEngNb = leftEn || rightEn || (!leftBn && enEvidence(cls, p)) || (!rightBn && enEvidence(cls, nx));
        String rawTok = tok[pos], lo = rawTok.toLowerCase(Locale.US);
        boolean enLike = !isNonEnglishShortBangla(rawTok, lo) && (english.contains(lo) || "ache".equals(lo) || "bangla".equals(lo) || "bengali".equals(lo) || "allah".equals(lo) || "bangladesh".equals(lo));
        if (!finalPass) {
            boolean leftCtx = lp >= a && !isBengali(tok[lp].charAt(0)) && cls[lp - a] == T_CTX, rightCtx = rn >= a && !isBengali(tok[rn].charAt(0)) && cls[rn - a] == T_CTX;
            String prevWord = lp >= a ? extractBnRun(tok, a, b, lp, -1) : "";
            boolean nonEnCtx = (leftCtx && isNonEnglishShortBangla(tok[lp], tok[lp].toLowerCase(Locale.US))) || (rightCtx && isNonEnglishShortBangla(tok[rn], tok[rn].toLowerCase(Locale.US)));
            if (("ar".equals(lo) && hasPrelimBn && !"AR".equals(rawTok)) || ("eta".equals(lo) && (hasPrelimBn || nonEnCtx) && !isAllCapsToken(rawTok, lo))
                    || ("ache".equals(lo) && (hasPrelimBn || nonEnCtx) && !isAllCapsToken(rawTok, lo) && !EN_ACHE_MODIFIERS.contains(prevWord))
                    || ("hate".equals(lo) && lp >= a && BN_POSSESSIVE_HATE.contains(prevWord))
                    || (isNonEnglishShortBangla(rawTok, lo) && hasPrelimBn && !hasEngNb)
                    || (near && ("ante".equals(lo) || !enLike || (!sentStrongEn && (!hasEngNb || bothSideBn))))) { cls[x] = T_BN_GRAM; return true; }
            if (!leftCtx && !rightCtx && enLike && lo.length() > 1 && !near) { cls[x] = T_EN_WEAK; return true; }
            return false;
        }
        if ((isNonEnglishShortBangla(rawTok, lo) && hasPrelimBn && !hasEngNb) || (near && ("ante".equals(lo) || !enLike || (!sentStrongEn && (!hasEngNb || bothSideBn))))) cls[x] = T_BN_GRAM;
        else cls[x] = enLike && lo.length() > 1 ? T_EN_WEAK : T_NEUTRAL;
        return true;
    }

    private static void emitSentence(String[] tok, int[] start, boolean[] prot, int a, int b,
            boolean sentStrongBn, boolean sentStrongEn, boolean clauseIsStart, Collection<?> english, StringBuilder out, StringBuilder tr) throws Exception {
        int[] cls = new int[b - a]; double wb = 0, we = 0; int nb = 0, existingBnWords = 0, firstWordIdx = -1;
        boolean first = true, hasPrelimBn = false, inBnWord = false, clauseAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
        for (int x = a; x < b; x++) {
            String t = tok[x]; if (!t.isEmpty() && isBengali(t.charAt(0))) { hasPrelimBn = true; if (!inBnWord) { existingBnWords++; inBnWord = true; } } else inBnWord = false;
            int c = classify(t, prot[start[x]], english, clauseAllCaps);
            if (c == T_BN && (!first || (!clauseIsStart && sentStrongEn)) && isTitleCaseToken(t)
                    && !BN_CONTENT.contains(t.toLowerCase(Locale.US)) && !DEMOTION_EXEMPT.contains(t.toLowerCase(Locale.US))) c = T_UNK;
            if (c != T_NEUTRAL && c != T_PROT) { if (first) firstWordIdx = x - a; first = false; }
            cls[x - a] = c;
        }
        int coreBnInClause = existingBnWords;
        for (int x = 0; x < cls.length; x++) {
            if (cls[x] == T_BN_GRAM) { hasPrelimBn = true; coreBnInClause++; }
            else if (cls[x] == T_BN) {
                hasPrelimBn = true; String lo = loNorm(tok[a + x]);
                if (BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo) || (!"rambler".equals(lo) && EXCEPTIONS.containsKey(lo)) || GboardRamblerLoanSpell.banglish(lo) != null) coreBnInClause++;
            }
        }
        if (firstWordIdx >= 0 && cls[firstWordIdx] == T_EN_GRAM && "or".equals(tok[a + firstWordIdx].toLowerCase(Locale.US)) && !"OR".equals(tok[a + firstWordIdx])) {
            boolean afterBreak = a > 0 && isClauseBreak(tok[a - 1]); int nextIdx = immediateNextTok(tok, b, a + firstWordIdx);
            if (nextIdx >= a) {
                boolean bnPoss = cls[nextIdx - a] == T_BN || OR_POSSESSED_NOUNS.contains(tok[nextIdx].toLowerCase(Locale.US)), hasNonEnShortBn = false; int otherEnGram = 0, otherEn = 0;
                for (int k = firstWordIdx + 1; k < cls.length; k++) {
                    if (cls[k] == T_EN_GRAM) otherEnGram++; else if (cls[k] == T_EN) otherEn++;
                    else if (cls[k] == T_CTX && isNonEnglishShortBangla(tok[a + k], tok[a + k].toLowerCase(Locale.US))) hasNonEnShortBn = true;
                }
                if (bnPoss && otherEnGram == 0 && (hasPrelimBn || (!afterBreak && hasNonEnShortBn && otherEn == 0))) { cls[firstWordIdx] = T_BN_GRAM; hasPrelimBn = true; }
            }
        }
        boolean[] encliticFlags = new boolean[b - a];
        for (int x = a; x < b; x++) if (!prot[start[x]] && isBanglaHyphenEnclitic(tok, a, b, x, hasPrelimBn)) { cls[x - a] = T_BN_GRAM; encliticFlags[x - a] = true; hasPrelimBn = true; }
        for (int x = a; x + 2 < b; x++) {
            String t = tok[x], right = tok[x + 2];
            if (cls[x - a] == T_NEUTRAL && t.length() == 1 && latin(t.charAt(0)) && isHyphenOrDash(tok[x + 1]) && !right.isEmpty() && latin(right.charAt(0))
                    && (enEvidence(cls, x + 2 - a) || english.contains(right.toLowerCase(Locale.US)))) cls[x - a] = T_EN;
        }
        for (int x = 0; x < cls.length; x++) if (cls[x] == T_CTX && "Ken".equals(tok[a + x]) && immediatePrevTok(tok, a, a + x) >= a) cls[x] = T_EN;
        for (int pass = 0; pass < cls.length; pass++) {
            boolean ch = false; for (int x = 0; x < cls.length; x++) if (cls[x] == T_CTX && resolveContextWord(tok, cls, a, b, x, english, hasPrelimBn, sentStrongEn, false)) ch = true;
            if (!ch) break;
        }
        for (int x = 0; x < cls.length; x++) if (cls[x] == T_CTX) resolveContextWord(tok, cls, a, b, x, english, hasPrelimBn, sentStrongEn, true);
        int words = 0, nColl = 0, nu = 0;
        for (int x = a; x < b; x++) {
            int c = cls[x - a]; if (latin(tok[x].charAt(0)) && c != T_PROT) words++;
            if (c == T_BN_GRAM) { wb += 2; nb++; } else if (c == T_EN_GRAM) we += 2; else if (c == T_BN) { wb += 1; nb++; }
            else if (c == T_EN) we += 1; else if (c == T_COLL) { wb += 0.5; nColl++; } else if (c == T_EN_WEAK) we += 0.5; else if (c == T_UNK) nu++;
        }
        if (existingBnWords > 0) { wb += Math.max(2, existingBnWords); nb += existingBnWords; }
        if (nb >= 1) {
            for (int x = 0; x < cls.length; x++) {
                String rawTok = tok[a + x]; if (rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US))) continue; String lo = rawTok.toLowerCase(Locale.US);
                if ((("ta".equals(lo) || "ti".equals(lo)) && !encliticFlags[x] || "er".equals(lo)) && (cls[x] == T_EN_WEAK || cls[x] == T_NEUTRAL)) {
                    int lp = immediatePrevTok(tok, a, a + x);
                    boolean ok = "er".equals(lo) ? (lp >= a && immediateNextTok(tok, b, a + x) >= a) : (lp >= a && (latin(tok[lp].charAt(0)) || isBengali(tok[lp].charAt(0))));
                    if (ok) { if (cls[x] == T_EN_WEAK) we = Math.max(0.0, we - 0.5); cls[x] = T_BN_GRAM; wb += 2; nb++; }
                }
                if (cls[x] == T_EN_WEAK && "pore".equals(lo) && !"PORE".equals(rawTok)) {
                    int lp = immediatePrevTok(tok, a, a + x), rn = immediateNextTok(tok, b, a + x);
                    if ((lp >= a && (isBengali(tok[lp].charAt(0)) || bnEvidence(cls, lp - a))) || (rn >= a && (isBengali(tok[rn].charAt(0)) || bnEvidence(cls, rn - a)))) { cls[x] = T_BN_GRAM; wb += 2; we = Math.max(0.0, we - 0.5); nb++; }
                }
            }
        }
        boolean bangla; String rule;
        if (nb == 0 && we == 0 && nColl >= 2) { bangla = true; rule = "multi-coll->bangla"; }
        else if (nb == 0 && we == 0 && sentStrongBn && (nColl > 0 || nu > 0)) { bangla = true; rule = "sent-bn-comma"; }
        else if (nb == 0 && we == 0 && wb == 0 && nu > 0 && words <= 3) { bangla = false; rule = "short-unknown->keep"; }
        else if (nb == 0 && we == 0 && wb == 0 && nu > 0) { bangla = true; rule = "all-unknown->bangla"; }
        else if (nb == 0) { bangla = false; rule = "no-bangla-evidence"; } else if (we == 0) { bangla = true; rule = "bangla-only"; }
        else if (wb > we) { bangla = true; rule = "majority"; } else if (wb == we) { bangla = true; rule = "tie->bangla"; } else { bangla = false; rule = "majority"; }
        if (bangla && firstWordIdx >= 0 && cls[firstWordIdx] == T_EN_WEAK && "to".equals(tok[a + firstWordIdx].toLowerCase(Locale.US)) && !"TO".equals(tok[a + firstWordIdx])) {
            int nt = immediateNextTok(tok, b, a + firstWordIdx), ant = nt >= a ? immediateNextTok(tok, b, nt) : -1;
            if (!(nt >= a && cls[nt - a] == T_EN_GRAM) && !(nt >= a && enEvidence(cls, nt - a) && ant >= a && enEvidence(cls, ant - a))) cls[firstWordIdx] = T_BN_GRAM;
        }
        if (words >= 2 && (nb >= 1 || hasPrelimBn || nColl >= 1)) refineAmbiguousTokensWithCodeSwitchCrf(tok, cls, encliticFlags, a, b, bangla, nb, english);
        if (tr != null) {
            tr.append('[').append(bangla ? "BN" : "EN").append(" wB=").append(wb).append(" wE=").append(we).append(' ').append(rule).append("] ");
            for (int x = a; x < b; x++) tr.append(tok[x].trim().isEmpty() ? " " : tok[x] + "/" + TAG[cls[x - a]]); tr.append(" || ");
        }
        String prevBn = null;
        for (int x = a; x < b; x++) {
            String t = tok[x]; int c = cls[x - a];
            if (c == T_PROT || !latin(t.charAt(0))) {
                out.append(t);
                if (!t.isEmpty() && isBengaliWordChar(t.charAt(0))) { if (x + 1 >= b || tok[x + 1].isEmpty() || !isBengaliWordChar(tok[x + 1].charAt(0))) prevBn = extractBnRun(tok, a, b, x, -1); }
                else if (!isSpaceOnly(t)) prevBn = null;
                continue;
            }
            if (encliticFlags[x - a]) { String encl = HYPHEN_ENCLITICS.get(t.toLowerCase(Locale.US)); if (encl != null) { out.append(encl); prevBn = null; continue; } }
            if (!bangla) {
                if (nb >= 1 && (c == T_BN_GRAM || c == T_BN)) {
                    String loTok = t.toLowerCase(Locale.US); boolean coreBn = c == T_BN_GRAM || BN_CONTENT.contains(loTok) || DEMOTION_EXEMPT.contains(loTok);
                    if (existingBnWords == 0 && (nb == 1 || coreBnInClause == 0) && (we >= 4.0 || (sentStrongEn && we >= 2.0)) && !coreBn) { out.append(t); prevBn = null; continue; }
                } else { out.append(t); prevBn = null; continue; }
            } else if (enEvidence(cls, x - a)) { out.append(t); prevBn = null; continue; }
            String rendered = render(t, english, prevBn, peekNextBn(tok, cls, a, b, x, english), immediatePrevTok(tok, a, x) < a);
            out.append(rendered); prevBn = lastBengaliWord(rendered);
        }
    }

    private static void refineAmbiguousTokensWithCodeSwitchCrf(String[] tok, int[] cls, boolean[] encliticFlags, int a, int b, boolean bangla, int nb, Collection<?> english) {
        int maxW = b - a, wCount = 0; int[] wordPos = new int[maxW]; String[] seqWords = new String[maxW];
        for (int x = a; x < b; ) {
            String t = tok[x];
            if (cls[x - a] != T_PROT && !t.isEmpty() && latin(t.charAt(0))) { wordPos[wCount] = x; seqWords[wCount++] = loNorm(t); x++; }
            else if (!t.isEmpty() && isBengaliWordChar(t.charAt(0))) {
                StringBuilder bnRun = new StringBuilder(); while (x < b && !tok[x].isEmpty() && isBengaliWordChar(tok[x].charAt(0))) bnRun.append(tok[x++]);
                wordPos[wCount] = -1; seqWords[wCount++] = bnRun.toString();
            } else x++;
        }
        if (wCount < 2) return;
        String[] lowerWords = wCount == seqWords.length ? seqWords : Arrays.copyOf(seqWords, wCount);
        boolean[] inEn = new boolean[wCount], inBn = new boolean[wCount], inColl = new boolean[wCount]; boolean hasAmbig = false;
        for (int k = 0; k < wCount; k++) {
            int x = wordPos[k]; String lo = lowerWords[k]; if (x < 0) { inBn[k] = true; continue; }
            int c = cls[x - a];
            if ((c == T_BN_GRAM || c == T_BN) && isNonEnglishCrfParticle(tok[x], lo)) inBn[k] = true;
            else {
                boolean coll = c == T_COLL || COLLISION.contains(lo) || CONTEXT.contains(lo); inColl[k] = coll; inEn[k] = enEvidence(cls, x - a) || english.contains(lo);
                inBn[k] = (!(c == T_BN_GRAM && "sale".equals(lo)) && (c == T_BN_GRAM || c == T_BN)) || GboardRamblerLoanSpell.banglish(lo) != null || BN_GRAM.contains(lo) || BN_CONTENT.contains(lo);
                if (coll && !encliticFlags[x - a]) hasAmbig = true;
            }
        }
        if (!hasAmbig) return;
        boolean[] viterbiBn = GboardRamblerCodeSwitchModel.decodeClauseIsBangla(lowerWords, inEn, inBn, inColl); if (viterbiBn == null) return;
        for (int k = 0, limit = Math.min(wCount, 128); k < limit; k++) {
            int x = wordPos[k]; if (x < 0 || encliticFlags[x - a]) continue;
            int c = cls[x - a]; String lo = lowerWords[k]; if (isUnambiguousBanglishForCrf(tok[x], lo)) continue;
            int lp = immediatePrevTok(tok, a, x), rn = immediateNextTok(tok, b, x);
            boolean isColl = c == T_COLL || (c == T_BN_GRAM && CONTEXT.contains(lo) && english.contains(lo) && !("to".equals(lo) && lp < a));
            if (bangla && isColl && !viterbiBn[k]) {
                if ("hate".equals(lo) && lp >= a && BN_POSSESSIVE_HATE.contains(extractBnRun(tok, a, b, lp, -1))) continue;
                if ("sale".equals(lo) && lp >= a && BN_TEMPORAL_SALE.contains(extractBnRun(tok, a, b, lp, -1))) continue;
                if ((lp >= a && (cls[lp - a] == T_EN || cls[lp - a] == T_EN_GRAM)) || (rn >= a && (cls[rn - a] == T_EN || cls[rn - a] == T_EN_GRAM)) || "sale".equals(lo)) cls[x - a] = T_EN;
            } else if (!bangla && nb >= 1 && c == T_COLL && viterbiBn[k]) cls[x - a] = T_BN;
        }
    }

    private static String extractBnRun(String[] tok, int a, int b, int pos, int step) {
        if (pos < a || pos >= b || pos >= tok.length) return step < 0 ? "" : null;
        String t = tok[pos]; if (t.isEmpty()) return step < 0 ? "" : null;
        if (!isBengaliWordChar(t.charAt(0))) return step < 0 ? t.toLowerCase(Locale.US) : null;
        int end = pos; while (end + step >= a && end + step < b && !tok[end + step].isEmpty() && isBengaliWordChar(tok[end + step].charAt(0))) end += step;
        int lo = Math.min(pos, end), hi = Math.max(pos, end); StringBuilder sb = new StringBuilder(hi - lo + 1);
        for (int i = lo; i <= hi; i++) sb.append(tok[i]); return sb.toString();
    }

    private static boolean isAllCapsToken(String rawTok, String lo) { return rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok); }
    private static boolean isNonEnglishShortBangla(String rawTok, String lo) { return !(rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok)) && NON_EN_SHORT_BN.contains(lo); }
    private static boolean isNonEnglishCrfParticle(String rawTok, String lo) { return !isAllCapsToken(rawTok, lo) && (isNonEnglishShortBangla(rawTok, lo) || "er".equals(lo) || "e".equals(lo) || "o".equals(lo)); }
    private static boolean isUnambiguousBanglishForCrf(String rawTok, String lo) { return !isAllCapsToken(rawTok, lo) && (isNonEnglishCrfParticle(rawTok, lo) || UNAMBIGUOUS_CRF_BN.contains(lo)); }

    private static String peekNextBn(String[] tok, int[] cls, int a, int b, int pos, Collection<?> english) {
        for (int k = pos + 1; k < b; k++) {
            String t = tok[k]; if (t.isEmpty() || isSpaceOnly(t)) continue;
            if (isBengaliWordChar(t.charAt(0))) return extractBnRun(tok, a, b, k, 1);
            if (cls[k - a] == T_PROT || !latin(t.charAt(0)) || enEvidence(cls, k - a)) return null;
            String lo = t.toLowerCase(Locale.US), h = EXCEPTIONS.get(lo);
            if (h != null || (h = COLLISION_BANGLA.get(lo)) != null || (h = GboardRamblerLoanSpell.banglish(lo)) != null) return h;
            return !english.contains(lo) ? convertToken(lo, lo) : null;
        }
        return null;
    }

    private static boolean isSpaceOnly(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0; i < s.length(); i++) { char ch = s.charAt(i); if (ch != ' ' && ch != '\t') return false; } return true; }

    private static String lastBengaliWord(String s) {
        if (s == null || s.isEmpty()) return null; int end = s.length() - 1;
        while (end >= 0 && !isBengaliWordChar(s.charAt(end))) end--; if (end < 0) return null;
        int st = end; while (st > 0 && isBengaliWordChar(s.charAt(st - 1))) st--; return s.substring(st, end + 1);
    }

    private static boolean isHyphenOrDash(String s) { return s != null && s.length() == 1 && isHyphen(s.charAt(0)); }

    private static boolean isBanglaHyphenEnclitic(String[] tok, int clauseStart, int clauseEnd, int x, boolean clauseHasBangla) {
        if (x < clauseStart + 2) return false;
        String t = tok[x], before = tok[x - 2];
        if (t.isEmpty() || !latin(t.charAt(0)) || !isHyphenOrDash(tok[x - 1]) || (x + 1 < clauseEnd && isHyphenOrDash(tok[x + 1])) || before.isEmpty()) return false;
        char prevLast = before.charAt(before.length() - 1); String lo = t.toLowerCase(Locale.US);
        boolean valid = HYPHEN_ENCLITICS.containsKey(lo) && !(("a".equals(lo) || "e".equals(lo)) && !t.equals(lo));
        if (isBengali(prevLast)) return valid;
        if (!clauseHasBangla || !valid || !((prevLast >= '0' && prevLast <= '9') || (latin(prevLast) && before.length() >= 2))) return false;
        if (isEnglishHyphenCompound(before.toLowerCase(Locale.US), lo)) return false;
        return !(("i".equals(lo) || "o".equals(lo)) && (!t.equals(lo) || before.length() < 3));
    }

    static String render(String t, Collection<?> english) throws Exception { return render(t, english, null, null, false); }
    static String render(String t, Collection<?> english, String prevBn) throws Exception { return render(t, english, prevBn, null, false); }
    static String render(String t, Collection<?> english, String prevBn, String nextBn) throws Exception { return render(t, english, prevBn, nextBn, false); }

    static String render(String t, Collection<?> english, String prevBn, String nextBn, boolean clauseInitial) throws Exception {
        String lo = t.toLowerCase(Locale.US);
        if (t.length() == 1) { char c = t.charAt(0); if (c >= 'A' && c <= 'Z' && "AEIOU".indexOf(c) < 0) return LETTER[c - 'A']; String v = GboardRamblerSegmentLock.singleVowel(t); return v != null ? v : t; }
        if (isAllCapsToken(t, lo) && t.length() <= 5 && !bnWord(lo) && !GboardRamblerLoanSpell.isNonAcronymAllCapsShort(lo)) {
            String r0 = GboardRamblerTier1.get(lo); if (r0 != null) return r0;
            boolean vowel = false; for (int k = 0; k < t.length(); k++) if ("AEIOU".indexOf(t.charAt(k)) >= 0) vowel = true;
            if (!(vowel && t.length() >= 4)) {
                StringBuilder sb = new StringBuilder(); for (int k = 0; k < t.length(); k++) { char c = t.charAt(k); if (c < 'A' || c > 'Z') return t; sb.append(LETTER[c - 'A']); } return sb.toString();
            }
            String v = GboardRamblerSegmentLock.convertLoan(lo, lo); return v != null && wellFormed(v) ? v : t;
        }
        if ("ta".equals(lo) && nextBn != null && DEMO_TA_NEXT.contains(nextBn) && (clauseInitial || (prevBn != null && DEMO_TA_PREV.contains(prevBn)))) return "\u09a4\u09be";
        String hit = EXCEPTIONS.get(lo);
        if (hit != null || (hit = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo)) != null || (hit = GboardRamblerLoanSpell.OVERRIDE.get(lo)) != null || (hit = GboardRamblerTier1.get(lo)) != null) return hit;
        if (RETRO.contains(lo) && ((hit = COLLISION_BANGLA.get(lo)) != null || (hit = GboardRamblerLoanSpell.banglish(lo)) != null)) return hit;
        String a, b; boolean bn = BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo) || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo);
        if (!RETRO.contains(lo) && (bn || !(english.contains(lo) || hasInternalUpper(t)))) {
            String collBn = COLLISION_BANGLA.get(lo); a = collBn != null ? collBn : convertToken(lo, lo, prevBn, nextBn); b = GboardRamblerSegmentLock.convertLoan(t, lo);
        } else { a = GboardRamblerSegmentLock.convertLoan(t, lo); b = convertToken(lo, lo, prevBn, nextBn); }
        if (a != null && wellFormed(a)) return a; if (b != null && wellFormed(b)) return b;
        return a != null ? repair(a) : (b != null ? repair(b) : t);
    }

    static boolean bnWord(String lo) {
        return BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo) || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo)
                || BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find();
    }

    static boolean sign(char c) { return (c >= '\u09be' && c <= '\u09cc') || c == '\u09d7'; }
    static boolean base(char c) { return isBnConsonant(c) || c == '\u09bc'; }
    static boolean wellFormed(String w) { for (int k = 0; k < w.length(); k++) if (sign(w.charAt(k)) && (k == 0 || !base(w.charAt(k - 1)))) return false; return true; }

    static String repair(String w) {
        StringBuilder o = new StringBuilder(w.length());
        for (int k = 0; k < w.length(); k++) {
            char c = w.charAt(k);
            if (sign(c) && (k == 0 || !base(w.charAt(k - 1)))) {
                int x = "\u09be\u09bf\u09c0\u09c1\u09c2\u09c3\u09c7\u09c8\u09cb\u09cc".indexOf(c);
                if (x >= 0) { o.append("\u0986\u0987\u0988\u0989\u098a\u098b\u098f\u0990\u0993\u0994".charAt(x)); continue; }
            }
            o.append(c);
        }
        return o.toString();
    }
}
