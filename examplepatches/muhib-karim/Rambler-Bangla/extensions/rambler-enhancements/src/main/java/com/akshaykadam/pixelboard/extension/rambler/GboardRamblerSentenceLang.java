package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengali;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliWordChar;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isHyphen;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Multilingual (k2) AUTO dictation: clause/sentence language classification and mixed-script
 * rendering. Pure String -> String with no mutable static state.
 */
final class GboardRamblerSentenceLang {
  private GboardRamblerSentenceLang() {}

  static final int T_PROT = 0, T_NEUTRAL = 1, T_BN_GRAM = 2, T_EN_GRAM = 3,
      T_BN = 4, T_EN = 5, T_COLL = 6, T_UNK = 7, T_CTX = 8, T_EN_WEAK = 9;
  static final String[] TAG = {"P", "N", "BG", "EG", "B", "E", "C", "U", "X", "e"};

  static final HashSet<String> BN_GRAM = set(
      "te", "ke", "ti", "der", "gulo", "gula", "tai", "tao",
      "ami", "amar", "amake", "amra", "amader", "tumi", "tomar", "tomake", "tomra", "tomader", "apni", "apnar", "apnake",
      "tara", "tader", "oder", "ja", "je", "jara", "jemon", "temon", "nai", "nei", "kintu", "tahole", "keno", "kothay",
      "kemon", "ekta", "ekti", "ei", "oi", "ota", "sheta", "ekhon", "tokhon", "ekhane", "okhane", "jodi", "karon", "jonno",
      "theke", "moddhe", "sathe", "shathe", "hobe", "hoy", "hoyeche", "hocche", "holo", "chilo", "achi", "acho", "achen",
      "koro", "kori", "korbo", "korchi", "korcho", "korche", "korechi", "korecho", "kore", "korte", "dao", "dibo", "dite", "jabo",
      "jai", "jao", "jacchi", "jaccho", "ashbo", "ashchi", "ashche", "asche", "ashbe", "bolo", "bolbo", "boleche", "dekho", "dekhi",
      "lagbe", "thaki", "thake");

  static final HashSet<String> CONTEXT = set(
      "to", "take", "age", "pore", "tar", "o", "se", "re", "ra", "moto", "kobe", "tor", "tate",
      "e", "er", "ta", "jar", "ki", "na", "ar", "ora", "ante", "ache", "eta",
      "rate", "hate", "jane", "bose", "dine", "sore", "bare", "name", "nite", "mane", "bole", "kane",
      "ken", "asi", "ber", "dar", "dei", "doi", "hai", "hay", "kara", "mana", "mere", "pete", "sara", "ses", "soho", "uni", "val", "fire", "sale");

  static final HashSet<String> BN_CONTENT = set(
      "onek", "beshi", "kotha", "shobai", "sobai", "ektu", "gorom", "thanda", "tay", "thak", "tarpor", "bhalo", "valo", "sundor",
      "shundor", "kichu", "kisu", "kichui", "tokhon", "ajke", "kalke", "porshu", "shob", "shudhu", "abar", "khub", "thik",
      "accha", "achha", "hoyto", "mone", "pari", "parbo", "parbe", "pare", "lage", "lagche", "laglo", "jani", "bujhi", "bujhlam",
      "bujhbe", "bujhte", "bujhe", "bujhina", "bolle", "bole", "pura", "purata", "mishano", "mishai", "misai", "mishay", "dorkar",
      "kaj", "bari", "basha", "khabar", "khete", "khabo", "ghum", "pani", "taka", "rasta", "shomoy", "somoy", "bondhu", "bhai",
      "apu", "boro", "choto", "kharap", "mishti", "sokal", "bikel", "raat", "dupur", "shondha", "aste", "ashte", "taratari", "ekhuni",
      "ekdom", "kono", "keu", "amio", "tumio", "sheshe", "prothom", "korsi", "bolsi", "khaisi", "gesi", "hoise", "ashtese", "ashe",
      "jaitesi", "dekhsi", "parsi", "lagse", "kal", "jabe", "jaben", "ashen", "shuno", "shono",
      "bujhtasi", "bujhtesi", "bujhtase", "bujhtese", "bujhtaso", "bujhteso", "bujhtachi", "bujhtechi",
      "kortasi", "kortesi", "kortase", "kortese", "kortaso", "kortachi", "kortechi",
      "jaitasi", "jaitase", "jaitese", "jaitachi", "hoitase", "hoitese", "hoitasi",
      "astase", "astese", "ashtase", "dekhtasi", "dekhtesi", "dekhtase", "dekhtese",
      "boltasi", "boltesi", "boltase", "boltese", "khaitasi", "khaitesi",
      "choltase", "choltesi", "lagtaso", "lagteso", "lagtase", "lagtesi",
      "bujhsi", "bujhse", "korse", "hoilo", "gese", "paise", "dise", "nise", "bolse", "khaise", "dekhse",
      "partasi", "partesi", "thaktasi", "thaktesi", "likhtasi", "likhtesi", "shuntasi", "shuntesi",
      "banan", "paishi", "paisi", "asha", "likhchilam", "lokjon", "lokzon", "sab", "jono", "mishaye", "bujhos", "bolleo", "ramlar", "saler", "shaler",
      "dekha", "jak", "jakh");

  static final HashSet<String> EN_SLANG = set(
      "lol", "omg", "brb", "btw", "idk", "lmao", "thx", "pls", "plz", "np", "ikr", "tbh", "imo", "asap", "wtf", "ttyl", "gtg",
      "hmm", "haha", "hehe");

  static final HashSet<String> EN_GRAM = set(
      "i", "a", "an", "the", "is", "am", "are", "was", "were", "be", "been", "of", "in", "on", "at", "for", "with", "and", "or",
      "but", "you", "your", "he", "she", "it", "its", "we", "they", "my", "me", "him", "her", "our", "their", "this", "that", "these",
      "those", "will", "would", "can", "could", "should", "have", "has", "had", "do", "does", "did", "not", "no", "yes", "what",
      "when", "where", "how", "why", "who", "there", "here", "let", "it's", "don't", "doesn't", "i'm", "i'll", "can't", "won't",
      "isn't", "didn't", "we're", "you're", "that's", "wouldn't", "shouldn't", "couldn't", "haven't", "hasn't", "hadn't",
      "aren't", "weren't", "wasn't", "mustn't", "they're", "they've", "they'll", "they'd", "we've", "we'll", "we'd",
      "you've", "you'll", "you'd", "i've", "i'd", "he's", "she's", "he'll", "she'll", "he'd", "she'd", "let's",
      "there's", "here's", "what's", "who's", "where's", "when's", "how's",
      "from", "by", "about", "some", "any", "all", "very", "so", "if", "then");

  static final HashSet<String> COLLISION = set(
      "din", "por", "mon", "nam", "aj", "ha", "hole", "ma", "mile", "dam", "bon", "mama", "tin", "char", "ek", "dui", "ba",
      "niche", "jay", "hat", "rat", "pa", "kan", "rod", "at", "or", "sob", "mas",
      "dal", "dan", "dom", "gan", "goto", "jan", "jon", "mal", "nie", "ore", "sal", "sar", "tal",
      "kor", "mor", "dor", "jor", "bor", "kom", "jom", "kobe", "tor", "ora", "era", "rag");

  static final HashSet<String> RETRO = set("ta", "ti", "eta", "ota", "sheta", "tai", "tao", "tay", "tate");
  static final HashSet<String> DEMOTION_EXEMPT = set(
      "amake", "tader", "sheta", "raate", "thake", "theke", "notun", "karon", "pashe", "ashle", "chini", "chino", "chinta",
      "chele", "matha", "baire", "chare",
      "poush", "falgun", "falgoon", "choitro", "choitra", "boisakh", "boishakh", "jyoisth", "joistho", "jyoishtho",
      "asar", "ashar", "shrabon", "srabon", "bhadro", "aswin", "ashwin", "kartik", "agrohayan", "ogrohayon", "magh", "mash");

  private static final HashSet<String> EN_ACHE_MODIFIERS = set(
      "back", "head", "stomach", "tooth", "ear", "muscle", "body", "heart", "belly", "tummy", "neck",
      "shoulder", "joint", "bad", "mild", "dull", "sharp", "severe", "constant", "terrible", "horrible");
  private static final HashSet<String> BN_POSSESSIVE_HATE = set(
      "amar", "tomar", "tar", "or", "amader", "tomader", "tader", "apnar", "nijer",
      "আমার", "তোমার", "তার", "আমাদের", "তোমাদের", "তাদের", "আপনার", "ওর", "নিজের", "এক", "দুই", "ডান", "বাম");
  private static final HashSet<String> BN_TEMPORAL_SALE = set(
      "oi", "ei", "sei", "shei", "goto", "agami", "agamee", "kon", "koto",
      "ওই", "এই", "সেই", "গত", "আগামী", "কোন", "কত");
  private static final HashSet<String> NON_EN_SHORT_BN = set("ar", "ki", "na", "ta", "ra", "re", "se");
  private static final HashSet<String> UNAMBIGUOUS_CRF_BN = set(
      "ti", "te", "ke", "gulo", "gula", "der", "theke", "diye", "niye", "korte", "korbo", "hobe",
      "ache", "nai", "nei", "kintu", "tahole", "ekhon", "akhon", "ami", "tumi", "amra", "amar", "tomar",
      "eta", "ota", "sheta", "ei", "oi", "tai", "tao", "tara", "keno", "ja", "je", "oder");
  private static final HashSet<String> OR_POSSESSED_NOUNS = set(
      "nam", "kotha", "bari", "basa", "basha", "kaj", "sathe", "shathe", "kache", "jonno", "theke", "moddhe",
      "baba", "ma", "bhai", "bon", "chele", "meye", "bondhu", "shob", "sob", "mon", "matha", "taka",
      "gari", "phone", "laptop", "office", "room", "number");
  private static final HashSet<String> DEMO_TA_NEXT = set(
      "না", "ঠিক", "কিন্তু", "হলে", "হয়", "হবে", "হলো", "জানি", "জানে", "জানো", "নয়", "ছাড়া");
  private static final HashSet<String> DEMO_TA_PREV = set(
      "আমি", "তুমি", "আপনি", "সে", "তিনি", "আমরা", "তোমরা", "আপনারা", "তারা", "ও", "ওরা", "কেউ",
      "সবাই", "কিন্তু", "তবে", "যদি", "আর", "এবং", "তবু", "তবুও", "যে", "কারণ", "তাই");

  static final Pattern BN_SUFFIX = Pattern.compile(
      "[a-z]{2,}(?:te|ke|er|der|ta|gulo|chi|cho|che|chen|chhi|chho|chhe|bo|ben|lam|len|lo|li|ecchi|ecche|eche|echi|echo|iye|iyeche|ish|tese|tesi|techi|teche|tasi|taso|tasen|tachi|tacho|tachen|tisi|tiso|tisen|chhilo|chhilam|chhilen|chhili)$");
  static final Pattern BN_DIGRAPH = Pattern.compile("(?:bh|dh|kh|jh|chh)(?:[aeiou]|t[aei]|s[aeio]|l[aeio])");
  static final Pattern HASHTAG = Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+");

  static final String[] LETTER = {
      "\u098f", "\u09ac\u09bf", "\u09b8\u09bf", "\u09a1\u09bf", "\u0987", "\u098f\u09ab", "\u099c\u09bf",
      "\u098f\u0987\u099a", "\u0986\u0987", "\u099c\u09c7", "\u0995\u09c7", "\u098f\u09b2", "\u098f\u09ae",
      "\u098f\u09a8", "\u0993", "\u09aa\u09bf", "\u0995\u09bf\u0989", "\u0986\u09b0", "\u098f\u09b8", "\u099f\u09bf",
      "\u0987\u0989", "\u09ad\u09bf", "\u09a1\u09be\u09ac\u09cd\u09b2\u09bf\u0989", "\u098f\u0995\u09cd\u09b8",
      "\u0993\u09af\u09bc\u09be\u0987", "\u099c\u09c7\u09a1"
  };

  static HashSet<String> set(String... a) { return stringSet(a); }

  static String process(String s) {
    try {
      String out = run(s, null);
      GboardRamblerDiag.bump("v30-sent");
      return out;
    } catch (Throwable t) {
      try { GboardRamblerDiag.bump("v30-sent-fallback"); } catch (Throwable ignored) {}
      return null;
    }
  }

  static String trace(String s) { StringBuilder tr = new StringBuilder(); run(s, tr); return tr.toString(); }
  static boolean latin(char c) { return GboardRamblerScriptFix.isLatinLetter(c); }

  static String run(String s, StringBuilder tr) {
    try { return run0(s, tr); }
    catch (RuntimeException e) { throw e; }
    catch (Exception e) { throw new IllegalStateException(e); }
  }

  static String run0(String s, StringBuilder tr) throws Exception {
    if (s == null || s.isEmpty()) return s;
    int n = s.length();
    boolean[] prot = new boolean[n];
    mark(prot, GboardRamblerScriptFix.URL_SPAN.matcher(s), n);
    mark(prot, GboardRamblerScriptFix.EMAIL_SPAN.matcher(s), n);
    mark(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(s), n);
    mark(prot, GboardRamblerSegmentLock.TIME_SUFFIX.matcher(s), n);
    mark(prot, HASHTAG.matcher(s), n);
    mark(prot, GboardRamblerScriptFix.ALPHANUM_CODE_SPAN.matcher(s), n);
    Collection<?> english = GboardRamblerScriptFix.ENGLISH;
    if (english == null) throw new IllegalStateException("dict");

    ArrayList<String> tok = new ArrayList<>();
    ArrayList<Integer> start = new ArrayList<>();
    for (int i = 0; i < n; ) {
      char c = s.charAt(i);
      if (latin(c)) {
        int j = i + 1;
        while (j < n && latin(s.charAt(j))) j++;
        while (j + 1 < n && (s.charAt(j) == '\'' || s.charAt(j) == '\u2019') && latin(s.charAt(j + 1))) {
          j++;
          while (j < n && latin(s.charAt(j))) j++;
        }
        tok.add(s.substring(i, j));
        start.add(i);
        i = j;
      } else {
        tok.add(String.valueOf(c));
        start.add(i);
        i++;
      }
    }
    int N = tok.size();
    StringBuilder out = new StringBuilder(n + 16);
    for (int a = 0; a < N; ) {
      int sentEnd = a, clauseStart = a;
      ArrayList<int[]> clauses = new ArrayList<>();
      while (sentEnd < N) {
        String t = tok.get(sentEnd);
        if (t.equals("\n")) {
          sentEnd++;
          clauses.add(new int[]{clauseStart, sentEnd});
          clauseStart = sentEnd;
          break;
        }
        if ((isEnd(t) || isClauseBreak(t)) && !prot[start.get(sentEnd)]) {
          boolean endSent = isEnd(t);
          int k = sentEnd;
          while (k + 1 < N && (isEnd(tok.get(k + 1)) || isClauseBreak(tok.get(k + 1)))) {
            if (isEnd(tok.get(k + 1))) endSent = true;
            k++;
          }
          sentEnd = k + 1;
          if (k + 1 >= N || Character.isWhitespace(tok.get(k + 1).charAt(0))) {
            clauses.add(new int[]{clauseStart, sentEnd});
            clauseStart = sentEnd;
            if (endSent) break;
          }
          continue;
        }
        sentEnd++;
      }
      if (clauseStart < sentEnd) clauses.add(new int[]{clauseStart, sentEnd});
      boolean sentStrongBn = hasSentenceStrongBangla(tok, start, prot, a, sentEnd, english);
      boolean sentStrongEn = hasSentenceStrongEnglish(tok, start, prot, a, sentEnd, english);
      for (int[] cSpan : clauses) {
        emitSentence(tok, start, prot, cSpan[0], cSpan[1], sentStrongBn, sentStrongEn, cSpan[0] == a, english, out, tr);
      }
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

  static int immediatePrevTok(ArrayList<String> tok, int a, int pos) {
    for (int k = pos - 1; k >= a; k--) {
      String t = tok.get(k);
      if (!t.isEmpty() && !Character.isWhitespace(t.charAt(0))) return k;
    }
    return -1;
  }

  static int immediateNextTok(ArrayList<String> tok, int b, int pos) {
    for (int k = pos + 1; k < b; k++) {
      String t = tok.get(k);
      if (!t.isEmpty() && !Character.isWhitespace(t.charAt(0))) return k;
    }
    return -1;
  }

  static boolean hasBengaliNeighbor(ArrayList<String> tok, int a, int b, int pos) {
    int lp = immediatePrevTok(tok, a, pos);
    if (lp >= a && isBengali(tok.get(lp).charAt(0))) return true;
    int rn = immediateNextTok(tok, b, pos);
    return rn >= a && isBengali(tok.get(rn).charAt(0));
  }

  static void mark(boolean[] p, Matcher m, int n) {
    while (m.find()) for (int x = m.start(); x < m.end() && x < n; x++) p[x] = true;
  }

  static int classify(String t, boolean isProt, Collection<?> english) throws Exception {
    return classify(t, isProt, english, false);
  }

  @SuppressWarnings("unchecked")
  static int classify(String t, boolean isProt, Collection<?> english, boolean clauseAllCaps) throws Exception {
    if (isProt) return T_PROT;
    if (!latin(t.charAt(0))) return T_NEUTRAL;
    String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
    if (!clauseAllCaps && isAllCapsToken(t, lo)) return T_EN;
    if ("bangla".equals(lo) || "bengali".equals(lo) || "allah".equals(lo) || "bangladesh".equals(lo)) return T_CTX;
    if (CONTEXT.contains(lo)) return T_CTX;
    if (BN_GRAM.contains(lo)) return T_BN_GRAM;
    if (EN_GRAM.contains(lo)) return T_EN_GRAM;
    if (BN_CONTENT.contains(lo)) return T_BN;
    if (EN_SLANG.contains(lo)) return T_EN;
    if (t.length() == 1) return T_NEUTRAL;
    if (GboardRamblerScriptFix.hasInternalUpper(t)) return T_EN;
    if (COLLISION.contains(lo)) return T_COLL;
    if (DEMOTION_EXEMPT.contains(lo)) return T_BN;
    if (english.contains(lo)) return T_EN;
    int ap = lo.indexOf('\'');
    if (ap >= 0) {
      if (GboardRamblerLoanSpell.isEnglishContraction(lo, english)
          || (ap > 0 && english.contains(lo.substring(0, ap)))
          || (ap >= 2 && lo.endsWith("'s"))) return T_EN;
    }
    if (GboardRamblerSegmentLock.englishByInflection(lo)
        || GboardRamblerLoanSpell.OVERRIDE.containsKey(lo)
        || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(lo)) return T_EN;
    if (!"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)) return T_BN;
    if (GboardRamblerLoanSpell.banglish(lo) != null) return T_BN;
    if (english instanceof Set && GboardRamblerEnglishG2P.isEnglishCompoundOrDerived(lo, (Set<String>) english)) return T_EN;
    if (GboardRamblerLoanSpell.loanTableDirect(lo) != null) return T_EN;
    if (GboardRamblerTier1.get(lo) != null || GboardRamblerPhoneticDecoder.decode(lo, null, null) != null) return T_BN;
    if (GboardRamblerScriptFix.convertToken(lo, lo) == null) return T_UNK;
    return (BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find()) ? T_BN : T_UNK;
  }

  private static boolean isTitleCaseToken(String t) {
    return t.length() > 1 && Character.isUpperCase(t.charAt(0))
        && t.substring(1).equals(t.substring(1).toLowerCase(Locale.US));
  }

  private static boolean isAllCapsBanglishSpan(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english) {
    int multiLatin = 0;
    boolean hasLongBangla = false;
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (t.length() < 2 || prot[start.get(x)] || !latin(t.charAt(0))) continue;
      multiLatin++;
      String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
      if (!t.equals(t.toUpperCase(Locale.US)) || lo.equals(t)) return false;
      if (EN_GRAM.contains(lo) || EN_SLANG.contains(lo)) return false;
      boolean isBnCore = BN_GRAM.contains(lo) || BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo);
      if (english.contains(lo) && !isBnCore && !COLLISION.contains(lo) && !CONTEXT.contains(lo)) return false;
      if (lo.length() >= 4 && isBnCore) hasLongBangla = true;
    }
    return multiLatin >= 2 && hasLongBangla;
  }

  private static boolean hasSentenceStrongBangla(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english) throws Exception {
    double wb = 0, we = 0;
    int nb = 0;
    boolean first = true, spanAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengali(t.charAt(0))) return true;
      int c = classify(t, prot[start.get(x)], english, spanAllCaps);
      if (c == T_BN && !first && isTitleCaseToken(t)
          && !BN_CONTENT.contains(t.toLowerCase(Locale.US))
          && !DEMOTION_EXEMPT.contains(t.toLowerCase(Locale.US))) c = T_UNK;
      if (c != T_NEUTRAL && c != T_PROT) first = false;
      if (c == T_BN_GRAM) { wb += 2; nb++; }
      else if (c == T_EN_GRAM) we += 2;
      else if (c == T_BN) { wb += 1; nb++; }
      else if (c == T_EN) we += 1;
      else if (c == T_COLL) wb += 0.5;
    }
    return nb >= 2 && wb >= we;
  }

  private static boolean hasSentenceStrongEnglish(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english) throws Exception {
    double wb = 0, we = 0;
    boolean first = true, spanAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengali(t.charAt(0))) return false;
      int c = classify(t, prot[start.get(x)], english, spanAllCaps);
      String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
      if (c == T_BN_GRAM) return false;
      if (c == T_BN) {
        boolean isTitleMid = !first && isTitleCaseToken(t);
        if (BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo)
            || (!isTitleMid && (!"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)
                || GboardRamblerLoanSpell.banglish(lo) != null))) return false;
        if (isTitleMid) c = T_UNK;
      }
      if (c != T_NEUTRAL && c != T_PROT) first = false;
      if (c == T_EN_GRAM) we += 2;
      else if (c == T_EN) we += 1;
      else if (c == T_BN) wb += 1;
      else if (c == T_COLL) wb += 0.5;
    }
    return we >= 3.0 && we > wb * 2.0;
  }

  private static boolean resolveContextWord(
      ArrayList<String> tok, int[] cls, int a, int b, int x, Collection<?> english,
      boolean hasPreliminaryBangla, boolean sentStrongEn, boolean finalPass) {
    int pos = a + x;
    int lp = immediatePrevTok(tok, a, pos), rn = immediateNextTok(tok, b, pos);
    boolean leftBn = lp >= a && (isBengali(tok.get(lp).charAt(0)) || bnEvidence(cls, lp - a));
    boolean rightBn = rn >= a && (isBengali(tok.get(rn).charAt(0)) || bnEvidence(cls, rn - a));
    boolean leftEn = lp >= a && enEvidence(cls, lp - a);
    boolean rightEn = rn >= a && enEvidence(cls, rn - a);
    int p = prev(cls, x), nx = next(cls, x);
    boolean leftHasBn = leftBn || (!leftEn && bnEvidence(cls, p));
    boolean rightHasBn = rightBn || (!rightEn && bnEvidence(cls, nx));
    boolean near = leftHasBn || rightHasBn, bothSideBn = leftHasBn && rightHasBn;
    boolean hasEngNeighbor = leftEn || rightEn || (!leftBn && enEvidence(cls, p)) || (!rightBn && enEvidence(cls, nx));
    String rawTok = tok.get(pos), lo = rawTok.toLowerCase(Locale.US);
    boolean englishLike = !isNonEnglishShortBangla(rawTok, lo)
        && (english.contains(lo) || "ache".equals(lo) || "bangla".equals(lo)
            || "bengali".equals(lo) || "allah".equals(lo) || "bangladesh".equals(lo));

    if (!finalPass) {
      boolean leftCtx = lp >= a && !isBengali(tok.get(lp).charAt(0)) && cls[lp - a] == T_CTX;
      boolean rightCtx = rn >= a && !isBengali(tok.get(rn).charAt(0)) && cls[rn - a] == T_CTX;
      String prevWord = lp >= a ? extractWordAtEnd(tok, a, lp) : "";
      boolean hasNonEnNeighborCtx = (leftCtx && isNonEnglishShortBangla(tok.get(lp), tok.get(lp).toLowerCase(Locale.US)))
          || (rightCtx && isNonEnglishShortBangla(tok.get(rn), tok.get(rn).toLowerCase(Locale.US)));
      if (("ar".equals(lo) && hasPreliminaryBangla && !"AR".equals(rawTok))
          || ("eta".equals(lo) && (hasPreliminaryBangla || hasNonEnNeighborCtx) && !isAllCapsToken(rawTok, lo))
          || ("ache".equals(lo) && (hasPreliminaryBangla || hasNonEnNeighborCtx)
              && !isAllCapsToken(rawTok, lo) && !EN_ACHE_MODIFIERS.contains(prevWord))
          || ("hate".equals(lo) && lp >= a && BN_POSSESSIVE_HATE.contains(prevWord))
          || (isNonEnglishShortBangla(rawTok, lo) && hasPreliminaryBangla && !hasEngNeighbor)
          || (near && ("ante".equals(lo) || !englishLike || (!sentStrongEn && (!hasEngNeighbor || bothSideBn))))) {
        cls[x] = T_BN_GRAM;
        return true;
      }
      if (!leftCtx && !rightCtx && englishLike && lo.length() > 1 && !near) {
        cls[x] = T_EN_WEAK;
        return true;
      }
      return false;
    }

    if ((isNonEnglishShortBangla(rawTok, lo) && hasPreliminaryBangla && !hasEngNeighbor)
        || (near && ("ante".equals(lo) || !englishLike || (!sentStrongEn && (!hasEngNeighbor || bothSideBn))))) {
      cls[x] = T_BN_GRAM;
    } else {
      cls[x] = englishLike && lo.length() > 1 ? T_EN_WEAK : T_NEUTRAL;
    }
    return true;
  }

  static void emitSentence(ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b,
      boolean sentStrongBn, boolean sentStrongEn, boolean clauseIsSentenceStart,
      Collection<?> english, StringBuilder out, StringBuilder tr) throws Exception {
    int[] cls = new int[b - a];
    double wb = 0, we = 0;
    int nb = 0, existingBnWords = 0, firstWordIdx = -1;
    boolean first = true, hasExistingBengali = false, inBnWord = false;
    boolean clauseAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengali(t.charAt(0))) {
        hasExistingBengali = true;
        if (!inBnWord) { existingBnWords++; inBnWord = true; }
      } else {
        inBnWord = false;
      }
      int c = classify(t, prot[start.get(x)], english, clauseAllCaps);
      if (c == T_BN && (!first || (!clauseIsSentenceStart && sentStrongEn)) && isTitleCaseToken(t)
          && !BN_CONTENT.contains(t.toLowerCase(Locale.US))
          && !DEMOTION_EXEMPT.contains(t.toLowerCase(Locale.US))) c = T_UNK;
      if (c != T_NEUTRAL && c != T_PROT) {
        if (first) firstWordIdx = x - a;
        first = false;
      }
      cls[x - a] = c;
    }
    boolean hasPreliminaryBangla = hasExistingBengali;
    int coreBnInClause = existingBnWords;
    for (int x = 0; x < cls.length; x++) {
      int c = cls[x];
      if (c == T_BN_GRAM) {
        hasPreliminaryBangla = true;
        coreBnInClause++;
      } else if (c == T_BN) {
        hasPreliminaryBangla = true;
        String lo = tok.get(a + x).toLowerCase(Locale.US).replace('\u2019', '\'');
        if (BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo)
            || (!"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo))
            || GboardRamblerLoanSpell.banglish(lo) != null) coreBnInClause++;
      }
    }
    if (firstWordIdx >= 0 && cls[firstWordIdx] == T_EN_GRAM) {
      String firstRaw = tok.get(a + firstWordIdx);
      if ("or".equals(firstRaw.toLowerCase(Locale.US)) && !"OR".equals(firstRaw)) {
        boolean afterClauseBreak = a > 0 && isClauseBreak(tok.get(a - 1));
        int nextIdx = immediateNextTok(tok, b, a + firstWordIdx);
        if (nextIdx >= a) {
          boolean bnPossessed = cls[nextIdx - a] == T_BN || OR_POSSESSED_NOUNS.contains(tok.get(nextIdx).toLowerCase(Locale.US));
          int otherEnGram = 0, otherEn = 0;
          boolean hasNonEnShortBn = false;
          for (int k = firstWordIdx + 1; k < cls.length; k++) {
            if (cls[k] == T_EN_GRAM) otherEnGram++;
            else if (cls[k] == T_EN) otherEn++;
            else if (cls[k] == T_CTX) {
              String rt = tok.get(a + k);
              if (isNonEnglishShortBangla(rt, rt.toLowerCase(Locale.US))) hasNonEnShortBn = true;
            }
          }
          if (bnPossessed && otherEnGram == 0
              && (hasPreliminaryBangla || (!afterClauseBreak && hasNonEnShortBn && otherEn == 0))) {
            cls[firstWordIdx] = T_BN_GRAM;
            hasPreliminaryBangla = true;
          }
        }
      }
    }
    boolean[] encliticFlags = new boolean[b - a];
    for (int x = a; x < b; x++) {
      if (!prot[start.get(x)] && isBanglaHyphenEnclitic(tok, a, b, x, hasPreliminaryBangla)) {
        cls[x - a] = T_BN_GRAM;
        encliticFlags[x - a] = true;
        hasPreliminaryBangla = true;
      }
    }
    for (int x = a; x + 2 < b; x++) {
      String t = tok.get(x);
      if (cls[x - a] == T_NEUTRAL && t.length() == 1 && latin(t.charAt(0)) && isHyphenOrDash(tok.get(x + 1))) {
        String right = tok.get(x + 2);
        if (!right.isEmpty() && latin(right.charAt(0))) {
          int rc = cls[x + 2 - a];
          if (enEvidence(cls, x + 2 - a) || english.contains(right.toLowerCase(Locale.US))) cls[x - a] = T_EN;
        }
      }
    }
    for (int x = 0; x < cls.length; x++) {
      if (cls[x] == T_CTX && "Ken".equals(tok.get(a + x)) && immediatePrevTok(tok, a, a + x) >= a) cls[x] = T_EN;
    }
    for (int pass = 0; pass < cls.length; pass++) {
      boolean changed = false;
      for (int x = 0; x < cls.length; x++) {
        if (cls[x] == T_CTX && resolveContextWord(tok, cls, a, b, x, english, hasPreliminaryBangla, sentStrongEn, false)) {
          changed = true;
        }
      }
      if (!changed) break;
    }
    for (int x = 0; x < cls.length; x++) {
      if (cls[x] == T_CTX) resolveContextWord(tok, cls, a, b, x, english, hasPreliminaryBangla, sentStrongEn, true);
    }
    int words = 0, nColl = 0, nu = 0;
    for (int x = a; x < b; x++) {
      int c = cls[x - a];
      if (latin(tok.get(x).charAt(0)) && c != T_PROT) words++;
      if (c == T_BN_GRAM) { wb += 2; nb++; }
      else if (c == T_EN_GRAM) we += 2;
      else if (c == T_BN) { wb += 1; nb++; }
      else if (c == T_EN) we += 1;
      else if (c == T_COLL) { wb += 0.5; nColl++; }
      else if (c == T_EN_WEAK) we += 0.5;
      else if (c == T_UNK) nu++;
    }
    if (existingBnWords > 0) { wb += Math.max(2, existingBnWords); nb += existingBnWords; }
    if (nb >= 1) {
      for (int x = 0; x < cls.length; x++) {
        String rawTok = tok.get(a + x);
        if (rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US))) continue;
        String lo = rawTok.toLowerCase(Locale.US);
        if ((("ta".equals(lo) || "ti".equals(lo)) && !encliticFlags[x] || "er".equals(lo))
            && (cls[x] == T_EN_WEAK || cls[x] == T_NEUTRAL)) {
          int lp = immediatePrevTok(tok, a, a + x);
          boolean ok = "er".equals(lo)
              ? (lp >= a && immediateNextTok(tok, b, a + x) >= a)
              : (lp >= a && (latin(tok.get(lp).charAt(0)) || isBengali(tok.get(lp).charAt(0))));
          if (ok) {
            if (cls[x] == T_EN_WEAK) we = Math.max(0.0, we - 0.5);
            cls[x] = T_BN_GRAM;
            wb += 2;
            nb++;
          }
        }
      }
      for (int x = 0; x < cls.length; x++) {
        String rawTok = tok.get(a + x);
        if (cls[x] == T_EN_WEAK && "pore".equals(rawTok.toLowerCase(Locale.US)) && !"PORE".equals(rawTok)) {
          int lp = immediatePrevTok(tok, a, a + x), rn = immediateNextTok(tok, b, a + x);
          if ((lp >= a && (isBengali(tok.get(lp).charAt(0)) || bnEvidence(cls, lp - a)))
              || (rn >= a && (isBengali(tok.get(rn).charAt(0)) || bnEvidence(cls, rn - a)))) {
            cls[x] = T_BN_GRAM;
            wb += 2;
            we = Math.max(0.0, we - 0.5);
            nb++;
          }
        }
      }
    }

    boolean bangla;
    String rule;
    if (nb == 0 && we == 0 && nColl >= 2) { bangla = true; rule = "multi-coll->bangla"; }
    else if (nb == 0 && we == 0 && sentStrongBn && (nColl > 0 || nu > 0)) { bangla = true; rule = "sent-bn-comma"; }
    else if (nb == 0 && we == 0 && wb == 0 && nu > 0 && words <= 3) { bangla = false; rule = "short-unknown->keep"; }
    else if (nb == 0 && we == 0 && wb == 0 && nu > 0) { bangla = true; rule = "all-unknown->bangla"; }
    else if (nb == 0) { bangla = false; rule = "no-bangla-evidence"; }
    else if (we == 0) { bangla = true; rule = "bangla-only"; }
    else if (wb > we) { bangla = true; rule = "majority"; }
    else if (wb == we) { bangla = true; rule = "tie->bangla"; }
    else { bangla = false; rule = "majority"; }

    if (bangla && firstWordIdx >= 0 && cls[firstWordIdx] == T_EN_WEAK) {
      String firstTok = tok.get(a + firstWordIdx);
      if ("to".equals(firstTok.toLowerCase(Locale.US)) && !"TO".equals(firstTok)) {
        int nextTokIdx = immediateNextTok(tok, b, a + firstWordIdx);
        int afterNextIdx = nextTokIdx >= a ? immediateNextTok(tok, b, nextTokIdx) : -1;
        boolean nextIsEnGram = nextTokIdx >= a && cls[nextTokIdx - a] == T_EN_GRAM;
        boolean followedByEnPair = nextTokIdx >= a && enEvidence(cls, nextTokIdx - a)
            && afterNextIdx >= a && enEvidence(cls, afterNextIdx - a);
        if (!nextIsEnGram && !followedByEnPair) cls[firstWordIdx] = T_BN_GRAM;
      }
    }
    if (words >= 2 && (nb >= 1 || hasPreliminaryBangla || nColl >= 1)) {
      refineAmbiguousTokensWithCodeSwitchCrf(tok, cls, encliticFlags, a, b, bangla, nb, english);
    }
    if (tr != null) {
      tr.append('[').append(bangla ? "BN" : "EN").append(" wB=").append(wb).append(" wE=").append(we).append(' ').append(rule).append("] ");
      for (int x = a; x < b; x++) {
        String t = tok.get(x);
        if (t.trim().isEmpty()) { tr.append(' '); continue; }
        tr.append(t).append('/').append(TAG[cls[x - a]]);
      }
      tr.append(" || ");
    }

    String prevBn = null;
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      int c = cls[x - a];
      if (c == T_PROT || !latin(t.charAt(0))) {
        out.append(t);
        if (!t.isEmpty() && isBengaliWordChar(t.charAt(0))) {
          if (x + 1 >= b || tok.get(x + 1).isEmpty() || !isBengaliWordChar(tok.get(x + 1).charAt(0))) {
            prevBn = extractWordAtEnd(tok, a, x);
          }
        } else if (!isSpaceOnly(t)) {
          prevBn = null;
        }
        continue;
      }
      if (encliticFlags[x - a]) {
        String encl = GboardRamblerScriptFix.HYPHEN_ENCLITICS.get(t.toLowerCase(Locale.US));
        if (encl != null) { out.append(encl); prevBn = null; continue; }
      }
      if (!bangla) {
        if (nb >= 1 && (c == T_BN_GRAM || c == T_BN)) {
          String loTok = t.toLowerCase(Locale.US);
          boolean coreBn = c == T_BN_GRAM || BN_CONTENT.contains(loTok) || DEMOTION_EXEMPT.contains(loTok);
          if (existingBnWords == 0 && (nb == 1 || coreBnInClause == 0)
              && (we >= 4.0 || (sentStrongEn && we >= 2.0)) && !coreBn) {
            out.append(t); prevBn = null; continue;
          }
          String rendered = render(t, english, prevBn, peekNextBn(tok, cls, a, b, x, english), immediatePrevTok(tok, a, x) < a);
          out.append(rendered);
          prevBn = lastBengaliWord(rendered);
        } else {
          out.append(t); prevBn = null;
        }
        continue;
      }
      if (enEvidence(cls, x - a)) { out.append(t); prevBn = null; continue; }
      String rendered = render(t, english, prevBn, peekNextBn(tok, cls, a, b, x, english), immediatePrevTok(tok, a, x) < a);
      out.append(rendered);
      prevBn = lastBengaliWord(rendered);
    }
  }

  private static void refineAmbiguousTokensWithCodeSwitchCrf(
      ArrayList<String> tok, int[] cls, boolean[] encliticFlags, int a, int b,
      boolean bangla, int nb, Collection<?> english) {
    ArrayList<Integer> wordPos = new ArrayList<>();
    ArrayList<String> seqWords = new ArrayList<>();
    for (int x = a; x < b; ) {
      String t = tok.get(x);
      if (cls[x - a] != T_PROT && !t.isEmpty() && latin(t.charAt(0))) {
        wordPos.add(x);
        seqWords.add(t.toLowerCase(Locale.US).replace('\u2019', '\''));
        x++;
      } else if (!t.isEmpty() && isBengaliWordChar(t.charAt(0))) {
        StringBuilder bnRun = new StringBuilder();
        while (x < b && !tok.get(x).isEmpty() && isBengaliWordChar(tok.get(x).charAt(0))) bnRun.append(tok.get(x++));
        wordPos.add(-1);
        seqWords.add(bnRun.toString());
      } else {
        x++;
      }
    }
    int wCount = wordPos.size();
    if (wCount < 2) return;
    String[] lowerWords = new String[wCount];
    boolean[] inEn = new boolean[wCount], inBn = new boolean[wCount], inColl = new boolean[wCount];
    boolean hasAmbiguous = false;
    for (int k = 0; k < wCount; k++) {
      int x = wordPos.get(k);
      String lo = seqWords.get(k);
      lowerWords[k] = lo;
      if (x < 0) { inBn[k] = true; continue; }
      String raw = tok.get(x);
      int c = cls[x - a];
      if ((c == T_BN_GRAM || c == T_BN) && isNonEnglishCrfParticle(raw, lo)) {
        inBn[k] = true;
      } else {
        boolean coll = c == T_COLL || COLLISION.contains(lo) || CONTEXT.contains(lo);
        inColl[k] = coll;
        inEn[k] = enEvidence(cls, x - a) || english.contains(lo);
        boolean ctxPromotedEn = c == T_BN_GRAM && "sale".equals(lo);
        inBn[k] = (!ctxPromotedEn && (c == T_BN_GRAM || c == T_BN))
            || GboardRamblerLoanSpell.banglish(lo) != null || BN_GRAM.contains(lo) || BN_CONTENT.contains(lo);
        if (coll && !encliticFlags[x - a]) hasAmbiguous = true;
      }
    }
    if (!hasAmbiguous) return;
    boolean[] viterbiBn = GboardRamblerCodeSwitchModel.decodeClauseIsBangla(lowerWords, inEn, inBn, inColl);
    if (viterbiBn == null) return;
    for (int k = 0, limit = Math.min(wCount, 128); k < limit; k++) {
      int x = wordPos.get(k);
      if (x < 0 || encliticFlags[x - a]) continue;
      int c = cls[x - a];
      String raw = tok.get(x), lo = lowerWords[k];
      if (isUnambiguousBanglishForCrf(raw, lo)) continue;
      int lp = immediatePrevTok(tok, a, x), rn = immediateNextTok(tok, b, x);
      boolean isCollisionWord = c == T_COLL
          || (c == T_BN_GRAM && CONTEXT.contains(lo) && english.contains(lo) && !("to".equals(lo) && lp < a));
      if (bangla && isCollisionWord && !viterbiBn[k]) {
        if ("hate".equals(lo) && lp >= a && BN_POSSESSIVE_HATE.contains(extractWordAtEnd(tok, a, lp))) continue;
        if ("sale".equals(lo) && lp >= a && BN_TEMPORAL_SALE.contains(extractWordAtEnd(tok, a, lp))) continue;
        boolean leftEn = lp >= a && (cls[lp - a] == T_EN || cls[lp - a] == T_EN_GRAM);
        boolean rightEn = rn >= a && (cls[rn - a] == T_EN || cls[rn - a] == T_EN_GRAM);
        if (leftEn || rightEn || "sale".equals(lo)) cls[x - a] = T_EN;
      } else if (!bangla && nb >= 1 && c == T_COLL && viterbiBn[k]) {
        cls[x - a] = T_BN;
      }
    }
  }

  private static String extractWordAtEnd(ArrayList<String> tok, int a, int endIdx) {
    if (endIdx < a || endIdx >= tok.size()) return "";
    String t = tok.get(endIdx);
    if (t.isEmpty()) return "";
    if (isBengaliWordChar(t.charAt(0))) {
      int startIdx = endIdx;
      while (startIdx > a && !tok.get(startIdx - 1).isEmpty() && isBengaliWordChar(tok.get(startIdx - 1).charAt(0))) startIdx--;
      StringBuilder sb = new StringBuilder(endIdx - startIdx + 1);
      for (int i = startIdx; i <= endIdx; i++) sb.append(tok.get(i));
      return sb.toString();
    }
    return t.toLowerCase(Locale.US);
  }

  private static String extractBnWordAtStart(ArrayList<String> tok, int b, int startIdx) {
    if (startIdx < 0 || startIdx >= b) return null;
    String t = tok.get(startIdx);
    if (t.isEmpty() || !isBengaliWordChar(t.charAt(0))) return null;
    int endIdx = startIdx;
    while (endIdx + 1 < b && !tok.get(endIdx + 1).isEmpty() && isBengaliWordChar(tok.get(endIdx + 1).charAt(0))) endIdx++;
    StringBuilder sb = new StringBuilder(endIdx - startIdx + 1);
    for (int i = startIdx; i <= endIdx; i++) sb.append(tok.get(i));
    return sb.toString();
  }

  private static boolean isAllCapsToken(String rawTok, String lo) {
    return rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok);
  }

  private static boolean isNonEnglishShortBangla(String rawTok, String lo) {
    return !(rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok)) && NON_EN_SHORT_BN.contains(lo);
  }

  private static boolean isNonEnglishCrfParticle(String rawTok, String lo) {
    return !isAllCapsToken(rawTok, lo) && (isNonEnglishShortBangla(rawTok, lo) || "er".equals(lo) || "e".equals(lo) || "o".equals(lo));
  }

  private static boolean isUnambiguousBanglishForCrf(String rawTok, String lo) {
    return !isAllCapsToken(rawTok, lo) && (isNonEnglishCrfParticle(rawTok, lo) || UNAMBIGUOUS_CRF_BN.contains(lo));
  }

  private static String peekNextBn(ArrayList<String> tok, int[] cls, int a, int b, int pos, Collection<?> english) {
    for (int k = pos + 1; k < b; k++) {
      String t = tok.get(k);
      if (t.isEmpty() || isSpaceOnly(t)) continue;
      if (isBengaliWordChar(t.charAt(0))) return extractBnWordAtStart(tok, b, k);
      int c = cls[k - a];
      if (c == T_PROT || !latin(t.charAt(0)) || enEvidence(cls, k - a)) return null;
      String lo = t.toLowerCase(Locale.US);
      String h = GboardRamblerScriptFix.EXCEPTIONS.get(lo);
      if (h != null) return h;
      h = GboardRamblerScriptFix.COLLISION_BANGLA.get(lo);
      if (h != null) return h;
      h = GboardRamblerLoanSpell.banglish(lo);
      if (h != null) return h;
      return !english.contains(lo) ? GboardRamblerScriptFix.convertToken(lo, lo) : null;
    }
    return null;
  }

  private static boolean isSpaceOnly(String s) {
    if (s == null || s.isEmpty()) return false;
    for (int i = 0; i < s.length(); i++) {
      char ch = s.charAt(i);
      if (ch != ' ' && ch != '\t') return false;
    }
    return true;
  }

  private static String lastBengaliWord(String s) {
    if (s == null || s.isEmpty()) return null;
    int end = s.length() - 1;
    while (end >= 0 && !isBengaliWordChar(s.charAt(end))) end--;
    if (end < 0) return null;
    int start = end;
    while (start > 0 && isBengaliWordChar(s.charAt(start - 1))) start--;
    return s.substring(start, end + 1);
  }

  private static boolean isHyphenOrDash(String s) {
    return s != null && s.length() == 1 && isHyphen(s.charAt(0));
  }

  private static boolean isBanglaHyphenEnclitic(
      ArrayList<String> tok, int clauseStart, int clauseEnd, int x, boolean clauseHasBangla) {
    if (x < clauseStart + 2) return false;
    String t = tok.get(x);
    if (t.isEmpty() || !latin(t.charAt(0)) || !isHyphenOrDash(tok.get(x - 1))) return false;
    if (x + 1 < clauseEnd && isHyphenOrDash(tok.get(x + 1))) return false;
    String beforeHyphen = tok.get(x - 2);
    if (beforeHyphen.isEmpty()) return false;
    char prevLast = beforeHyphen.charAt(beforeHyphen.length() - 1);
    String lo = t.toLowerCase(Locale.US);
    boolean validEnclitic = GboardRamblerScriptFix.HYPHEN_ENCLITICS.containsKey(lo)
        && !(("a".equals(lo) || "e".equals(lo)) && !t.equals(lo));
    if (isBengali(prevLast)) return validEnclitic;
    if (!clauseHasBangla || !validEnclitic) return false;
    if (!((prevLast >= '0' && prevLast <= '9') || (latin(prevLast) && beforeHyphen.length() >= 2))) return false;
    if (GboardRamblerScriptFix.isEnglishHyphenCompound(beforeHyphen.toLowerCase(Locale.US), lo)) return false;
    return !(("i".equals(lo) || "o".equals(lo)) && (!t.equals(lo) || beforeHyphen.length() < 3));
  }

  static String render(String t, Collection<?> english) throws Exception { return render(t, english, null, null, false); }
  static String render(String t, Collection<?> english, String prevBn) throws Exception { return render(t, english, prevBn, null, false); }
  static String render(String t, Collection<?> english, String prevBn, String nextBn) throws Exception { return render(t, english, prevBn, nextBn, false); }

  static String render(String t, Collection<?> english, String prevBn, String nextBn, boolean clauseInitial) throws Exception {
    String lo = t.toLowerCase(Locale.US);
    if (t.length() == 1) {
      char c = t.charAt(0);
      if (c >= 'A' && c <= 'Z' && "AEIOU".indexOf(c) < 0) return LETTER[c - 'A'];
      String v = GboardRamblerSegmentLock.singleVowel(t);
      return v != null ? v : t;
    }
    if (isAllCapsToken(t, lo) && t.length() <= 5
        && !bnWord(lo) && !GboardRamblerLoanSpell.isNonAcronymAllCapsShort(lo)) {
      String r0 = GboardRamblerTier1.get(lo);
      if (r0 != null) return r0;
      boolean vowel = false;
      for (int k = 0; k < t.length(); k++) if ("AEIOU".indexOf(t.charAt(k)) >= 0) vowel = true;
      if (!(vowel && t.length() >= 4)) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < t.length(); k++) {
          char c = t.charAt(k);
          if (c < 'A' || c > 'Z') return t;
          sb.append(LETTER[c - 'A']);
        }
        return sb.toString();
      }
      String v = GboardRamblerSegmentLock.convertLoan(lo, lo);
      return v != null && wellFormed(v) ? v : t;
    }
    if ("ta".equals(lo) && isDemonstrativeTa(prevBn, nextBn, clauseInitial)) return "\u09a4\u09be";
    String hit = GboardRamblerScriptFix.EXCEPTIONS.get(lo);
    if (hit != null) return hit;
    hit = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
    if (hit != null) return hit;
    hit = GboardRamblerLoanSpell.OVERRIDE.get(lo);
    if (hit != null) return hit;
    hit = GboardRamblerTier1.get(lo);
    if (hit != null) return hit;
    if (RETRO.contains(lo)) {
      hit = GboardRamblerScriptFix.COLLISION_BANGLA.get(lo);
      if (hit != null) return hit;
      hit = GboardRamblerLoanSpell.banglish(lo);
      if (hit != null) return hit;
    }
    String a, b;
    boolean bn = BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo)
        || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo);
    if (!RETRO.contains(lo) && (bn || !(english.contains(lo) || GboardRamblerScriptFix.hasInternalUpper(t)))) {
      String collBn = GboardRamblerScriptFix.COLLISION_BANGLA.get(lo);
      a = collBn != null ? collBn : GboardRamblerScriptFix.convertToken(lo, lo, prevBn, nextBn);
      b = GboardRamblerSegmentLock.convertLoan(t, lo);
    } else {
      a = GboardRamblerSegmentLock.convertLoan(t, lo);
      b = GboardRamblerScriptFix.convertToken(lo, lo, prevBn, nextBn);
    }
    if (a != null && wellFormed(a)) return a;
    if (b != null && wellFormed(b)) return b;
    return a != null ? repair(a) : (b != null ? repair(b) : t);
  }

  private static boolean isDemonstrativeTa(String prevBn, String nextBn, boolean clauseInitial) {
    if (nextBn == null || !DEMO_TA_NEXT.contains(nextBn)) return false;
    return clauseInitial || (prevBn != null && DEMO_TA_PREV.contains(prevBn));
  }

  static boolean bnWord(String lo) {
    return BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo)
        || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo)
        || BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find();
  }

  static boolean sign(char c) { return (c >= '\u09be' && c <= '\u09cc') || c == '\u09d7'; }
  static boolean base(char c) { return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc'; }

  static boolean wellFormed(String w) {
    for (int k = 0; k < w.length(); k++) if (sign(w.charAt(k)) && (k == 0 || !base(w.charAt(k - 1)))) return false;
    return true;
  }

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
