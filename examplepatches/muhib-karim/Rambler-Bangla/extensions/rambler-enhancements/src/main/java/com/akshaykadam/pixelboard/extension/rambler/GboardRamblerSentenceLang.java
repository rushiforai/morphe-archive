package com.akshaykadam.pixelboard.extension.rambler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Multilingual (k2) AUTO dictation: one language per sentence (maintainer, 2026-09-24).
 * A Bangla sentence converts every word (English-origin words take the loan path);
 * an English sentence stays byte-identical. Protected spans (URL, email, handle,
 * hashtag, time) never vote and are copied byte-for-byte.
 * Pure String -> String, no mutable static state. Any failure returns null and the
 * caller falls back to the unchanged v29 segment vote.
 */
final class GboardRamblerSentenceLang {
  private GboardRamblerSentenceLang() {}

  static final int T_PROT = 0, T_NEUTRAL = 1, T_BN_GRAM = 2, T_EN_GRAM = 3, T_BN = 4, T_EN = 5, T_COLL = 6, T_UNK = 7, T_CTX = 8;
  static final String[] TAG = {"P", "N", "BG", "EG", "B", "E", "C", "U", "X", "e"};

  // Strong Bangla grammar evidence (weight 2): pronouns, postpositions, particles, copulas, high-frequency verbs.
  static final HashSet<String> BN_GRAM = set(
      "te", "ke", "ti", "der", "gulo", "gula", "tai", "tao",
      "ami", "amar", "amake", "amra", "amader", "tumi", "tomar", "tomake", "tomra", "tomader", "apni", "apnar", "apnake",
      "tara", "tader", "oder", "ja", "je", "jara", "jemon", "temon", "nai", "nei", "kintu", "tahole", "keno", "kothay",
      "kemon", "ekta", "ekti", "ei", "oi", "ota", "sheta", "ekhon", "tokhon", "ekhane", "okhane", "jodi", "karon", "jonno",
      "theke", "moddhe", "sathe", "shathe", "hobe", "hoy", "hoyeche", "hocche", "holo", "chilo", "achi", "acho", "achen",
      "koro", "kori", "korbo", "korchi", "korcho", "korche", "korechi", "korecho", "kore", "korte", "dao", "dibo", "dite", "jabo",
      "jai", "jao", "jacchi", "jaccho", "ashbo", "ashchi", "ashche", "asche", "ashbe", "bolo", "bolbo", "boleche", "dekho", "dekhi",
      "lagbe", "thaki", "thake");
  // Words that are Bangla grammar AND common English/short forms: Bangla evidence only next to other Bangla
  // evidence (tumi to ashbe, age ami jabo); otherwise weak English (dictionary words) or neutral.
  static final HashSet<String> CONTEXT = set(
      "to", "take", "age", "pore", "tar", "o", "se", "re", "ra", "moto", "kobe", "tor", "tate",
      "e", "er", "ta", "jar", "ki", "na", "ar", "ora", "ante", "ache", "eta",
      "rate", "hate", "jane", "bose", "dine", "sore", "bare", "name", "nite", "mane", "bole", "kane",
      "ken", "asi", "ber", "dar", "dei", "doi", "hai", "hay", "kara", "mana", "mere", "pete", "sara", "ses", "soho", "uni", "val", "fire", "sale");
  // High-frequency Bangla content words (weight 1) that the dictionary checks leave unknown.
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
  // Short English chat forms: English evidence even though the dictionary does not carry them.
  static final HashSet<String> EN_SLANG = set(
      "lol", "omg", "brb", "btw", "idk", "lmao", "thx", "pls", "plz", "np", "ikr", "tbh", "imo", "asap", "wtf", "ttyl", "gtg",
      "hmm", "haha", "hehe");
  // Strong English grammar evidence (weight 2).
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
  // Real Banglish words that also sit in the shipped English dictionary: weak Bangla evidence (0.5), never English evidence.
  static final HashSet<String> COLLISION = set(
      "din", "por", "mon", "nam", "aj", "ha", "hole", "ma", "mile", "dam", "bon", "mama", "tin", "char", "ek", "dui", "ba",
      "niche", "jay", "hat", "rat", "pa", "kan", "rod", "at", "or", "sob", "mas",
      "dal", "dan", "dom", "gan", "goto", "jan", "jon", "mal", "nie", "ore", "sal", "sar", "tal",
      "kor", "mor", "dor", "jor", "bor", "kom", "jom", "kobe", "tor", "ora", "era", "rag");
  // Common Bangla words the garble/edit-distance check demotes; they are positive Bangla evidence.
  // Bangla words whose shipped loan spelling carries the retroflex T the letter converter misses (eta -> \u098f\u099f\u09be).
  static final HashSet<String> RETRO = set("ta", "ti", "eta", "ota", "sheta", "tai", "tao", "tay", "tate");
  static final HashSet<String> DEMOTION_EXEMPT = set(
      "amake", "tader", "sheta", "raate", "thake", "theke", "notun", "karon", "pashe", "ashle", "chini", "chino", "chinta",
      "chele", "matha", "baire", "chare",
      "poush", "falgun", "falgoon", "choitro", "choitra", "boisakh", "boishakh", "jyoisth", "joistho", "jyoishtho",
      "asar", "ashar", "shrabon", "srabon", "bhadro", "aswin", "ashwin", "kartik", "agrohayan", "ogrohayon", "magh", "mash");
  static final Pattern BN_SUFFIX = Pattern.compile(
      "[a-z]{2,}(?:te|ke|er|der|ta|gulo|chi|cho|che|chen|chhi|chho|chhe|bo|ben|lam|len|lo|li|ecchi|ecche|eche|echi|echo|iye|iyeche|ish|tese|tesi|techi|teche|tasi|taso|tasen|tachi|tacho|tachen|tisi|tiso|tisen|chhilo|chhilam|chhilen|chhili)$");
  static final Pattern BN_DIGRAPH = Pattern.compile("(?:bh|dh|kh|jh|chh)(?:[aeiou]|t[aei]|s[aeio]|l[aeio])");
  static final Pattern HASHTAG = Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+");

  static HashSet<String> set(String... a) { return new HashSet<>(Arrays.asList(a)); }

  /** Entry from SegmentLock.process (AUTO lane only). Returns null to request the old path. */
  static String process(String s) {
    try {
      String out = run(s, null);
      GboardRamblerDiag.bump("v30-sent");
      return out;
    } catch (Throwable t) {
      try { GboardRamblerDiag.bump("v30-sent-fallback"); } catch (Throwable ignored) { }
      return null;
    }
  }

  /** Test hook: per-sentence decision trace. */
  static String trace(String s) { StringBuilder tr = new StringBuilder(); run(s, tr); return tr.toString(); }

  static boolean latin(char c) { return GboardRamblerScriptFix.isLatinLetter(c); }

  static String run(String s, StringBuilder tr) {
    try { return run0(s, tr); } catch (RuntimeException e) { throw e; } catch (Exception e) { throw new IllegalStateException(e); }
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

    // Tokenize exactly like SegmentLock: Latin words (with inner apostrophes) or single characters.
    ArrayList<String> tok = new ArrayList<>();
    ArrayList<Integer> start = new ArrayList<>();
    int i = 0;
    while (i < n) {
      char c = s.charAt(i);
      if (latin(c)) {
        int j = i + 1;
        while (j < n && latin(s.charAt(j))) j++;
        while (j + 1 < n && (s.charAt(j) == '\'' || s.charAt(j) == '\u2019') && latin(s.charAt(j + 1))) {
          j++;
          while (j < n && latin(s.charAt(j))) j++;
        }
        tok.add(s.substring(i, j)); start.add(i); i = j;
      } else {
        tok.add(String.valueOf(c)); start.add(i); i++;
      }
    }
    int N = tok.size();
    StringBuilder out = new StringBuilder(n + 16);
    int a = 0;
    while (a < N) {
      int sentEnd = a;
      ArrayList<int[]> clauses = new ArrayList<>();
      int clauseStart = a;
      while (sentEnd < N) {
        String t = tok.get(sentEnd);
        int st = start.get(sentEnd);
        if (t.equals("\n")) {
          sentEnd++;
          clauses.add(new int[] {clauseStart, sentEnd});
          clauseStart = sentEnd;
          break;
        }
        if ((isEnd(t) || isClauseBreak(t)) && !prot[st]) {
          boolean endSent = isEnd(t);
          int k = sentEnd;
          while (k + 1 < N && (isEnd(tok.get(k + 1)) || isClauseBreak(tok.get(k + 1)))) {
            if (isEnd(tok.get(k + 1))) {
              endSent = true;
            }
            k++;
          }
          if (k + 1 >= N || Character.isWhitespace(tok.get(k + 1).charAt(0))) {
            sentEnd = k + 1;
            clauses.add(new int[] {clauseStart, sentEnd});
            clauseStart = sentEnd;
            if (endSent) {
              break;
            }
            continue;
          }
          sentEnd = k + 1;
          continue;
        }
        sentEnd++;
      }
      if (clauseStart < sentEnd) {
        clauses.add(new int[] {clauseStart, sentEnd});
      }
      boolean sentStrongBn = hasSentenceStrongBangla(tok, start, prot, a, sentEnd, english);
      boolean sentStrongEn = hasSentenceStrongEnglish(tok, start, prot, a, sentEnd, english);
      for (int[] cSpan : clauses) {
        emitSentence(tok, start, prot, cSpan[0], cSpan[1], sentStrongBn, sentStrongEn, cSpan[0] == a, english, out, tr);
      }
      a = sentEnd;
    }
    return out.toString();
  }

  static final int T_EN_WEAK = 9;

  static boolean bnEvidence(int[] cls, int k) {
    return k >= 0 && (cls[k] == T_BN_GRAM || cls[k] == T_BN);  // collision words (0.5) never promote a context word
  }

  static boolean enEvidence(int[] cls, int k) {
    return k >= 0 && (cls[k] == T_EN || cls[k] == T_EN_GRAM || cls[k] == T_EN_WEAK);
  }

  /** Index of the previous / next word token (skipping spaces and punctuation-free neutrals), or -1. */
  static int prev(int[] cls, int x) { for (int k = x - 1; k >= 0; k--) if (cls[k] != T_NEUTRAL) return cls[k] == T_CTX ? -1 : k; return -1; }
  static int next(int[] cls, int x) { for (int k = x + 1; k < cls.length; k++) if (cls[k] != T_NEUTRAL) return cls[k] == T_CTX ? -1 : k; return -1; }

  static boolean isEnd(String t) {
    return t.length() == 1 && ".?!\u0964\u2026".indexOf(t.charAt(0)) >= 0;
  }

  static boolean isClauseBreak(String t) {
    return t.length() == 1 && ",;:\u2014".indexOf(t.charAt(0)) >= 0;
  }

  static boolean isBengaliChar(char c) {
    return c >= '\u0980' && c <= '\u09FF';
  }

  static int immediatePrevTok(ArrayList<String> tok, int a, int pos) {
    for (int k = pos - 1; k >= a; k--) {
      String t = tok.get(k);
      if (t.isEmpty() || Character.isWhitespace(t.charAt(0))) continue;
      return k;
    }
    return -1;
  }

  static int immediateNextTok(ArrayList<String> tok, int b, int pos) {
    for (int k = pos + 1; k < b; k++) {
      String t = tok.get(k);
      if (t.isEmpty() || Character.isWhitespace(t.charAt(0))) continue;
      return k;
    }
    return -1;
  }

  static boolean hasBengaliNeighbor(ArrayList<String> tok, int a, int b, int pos) {
    int lp = immediatePrevTok(tok, a, pos);
    if (lp >= a && isBengaliChar(tok.get(lp).charAt(0))) return true;
    int rn = immediateNextTok(tok, b, pos);
    return rn >= a && isBengaliChar(tok.get(rn).charAt(0));
  }

  static void mark(boolean[] p, Matcher m, int n) {
    while (m.find()) for (int x = m.start(); x < m.end() && x < n; x++) p[x] = true;
  }

  @SuppressWarnings("unchecked")
  static int classify(String t, boolean isProt, Collection<?> english) throws Exception {
    return classify(t, isProt, english, false);
  }

  @SuppressWarnings("unchecked")
  static int classify(String t, boolean isProt, Collection<?> english, boolean clauseAllCaps) throws Exception {
    if (isProt) return T_PROT;
    if (!latin(t.charAt(0))) return T_NEUTRAL;
    String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
    // Mixed-case clause ALL-CAPS tokens (e.g. OTA, DAO, AMI, JAR, TAR, API, SDK, ETA, ER) stay English acronyms!
    if (!clauseAllCaps && t.length() >= 2 && t.equals(t.toUpperCase(Locale.US)) && !lo.equals(t)) {
      return T_EN;
    }
    if (lo.equals("bangla") || lo.equals("bengali") || lo.equals("allah") || lo.equals("bangladesh")) return T_CTX;
    if (CONTEXT.contains(lo)) return T_CTX;
    if (BN_GRAM.contains(lo)) return T_BN_GRAM;
    if (EN_GRAM.contains(lo)) return T_EN_GRAM;
    if (BN_CONTENT.contains(lo)) return T_BN;
    if (EN_SLANG.contains(lo)) return T_EN;
    if (t.length() == 1) return T_NEUTRAL;
    if (GboardRamblerScriptFix.hasInternalUpper(t)) return T_EN;                              // iPhone, YouTube
    if (COLLISION.contains(lo)) return T_COLL;
    if (DEMOTION_EXEMPT.contains(lo)) return T_BN;
    if (english.contains(lo)) return T_EN;
    if (lo.indexOf('\'') >= 0) {
      if (GboardRamblerLoanSpell.isEnglishContraction(lo, english)) return T_EN;
      int ap = lo.indexOf('\'');
      if (ap > 0 && english.contains(lo.substring(0, ap))) return T_EN;
      // English possessive "'s" (e.g. "Avon's", "Dhaka's") is never Romanized Banglish.
      if (ap >= 2 && lo.endsWith("'s")) return T_EN;
    }
    if (GboardRamblerSegmentLock.englishByInflection(lo)) return T_EN;
    if (GboardRamblerLoanSpell.OVERRIDE.containsKey(lo)
        || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(lo)) {
      return T_EN;
    }
    if (!"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)) return T_BN;
    if (GboardRamblerLoanSpell.banglish(lo) != null) return T_BN;
    if (english instanceof java.util.Set
        && GboardRamblerEnglishG2P.isEnglishCompoundOrDerived(lo, (java.util.Set<String>) english)) {
      return T_EN;
    }
    if (GboardRamblerLoanSpell.loanTableDirect(lo) != null) {
      return T_EN;
    }
    if (GboardRamblerTier1.get(lo) != null) return T_BN;
    if (GboardRamblerPhoneticDecoder.decode(lo, null, null) != null) return T_BN;
    if (GboardRamblerScriptFix.convertToken(lo, lo) == null) return T_UNK;
    if (BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find()) return T_BN;
    return T_UNK;
  }

  /**
   * Returns true only when an ALL-CAPS span is unmistakably shouting Banglish (e.g. "AMI BHALO ACHI"),
   * NEVER when it contains English words or looks like ALL-CAPS English acronyms ("CHECK OTA", "AWS AMI ID", "USE DAO").
   */
  private static boolean isAllCapsBanglishSpan(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english) {
    int multiLatin = 0;
    boolean hasLongBangla = false;
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (t.length() < 2 || prot[start.get(x)] || !latin(t.charAt(0))) continue;
      multiLatin++;
      String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
      if (!t.equals(t.toUpperCase(Locale.US)) || lo.equals(t)) {
        return false;
      }
      if (EN_GRAM.contains(lo) || EN_SLANG.contains(lo)) {
        return false;
      }
      boolean isBnCore = BN_GRAM.contains(lo) || BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo);
      if (english.contains(lo) && !isBnCore && !COLLISION.contains(lo) && !CONTEXT.contains(lo)) {
        return false;
      }
      if (lo.length() >= 4 && isBnCore) {
        hasLongBangla = true;
      }
    }
    return multiLatin >= 2 && hasLongBangla;
  }

  private static boolean hasSentenceStrongBangla(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english)
      throws Exception {
    double wb = 0, we = 0;
    int nb = 0;
    boolean first = true;
    boolean spanAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengaliChar(t.charAt(0))) {
        return true;
      }
      int c = classify(t, prot[start.get(x)], english, spanAllCaps);
      if (c == T_BN && !first && Character.isUpperCase(t.charAt(0)) && t.length() > 1
          && t.substring(1).equals(t.substring(1).toLowerCase(Locale.US))
          && !BN_CONTENT.contains(t.toLowerCase(Locale.US))
          && !DEMOTION_EXEMPT.contains(t.toLowerCase(Locale.US))) {
        c = T_UNK;
      }
      if (c != T_NEUTRAL && c != T_PROT) {
        first = false;
      }
      switch (c) {
        case T_BN_GRAM: wb += 2; nb++; break;
        case T_EN_GRAM: we += 2; break;
        case T_BN: wb += 1; nb++; break;
        case T_EN: we += 1; break;
        case T_COLL: wb += 0.5; break;
        default: break;
      }
    }
    return nb >= 2 && wb >= we;
  }

  /**
   * Returns true when the full sentence (across comma-separated clauses) is unambiguously pure English:
   * zero Bengali script characters, zero core Bangla grammar/content/dictionary words, and strong English weight.
   */
  private static boolean hasSentenceStrongEnglish(
      ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b, Collection<?> english)
      throws Exception {
    double wb = 0, we = 0;
    boolean first = true;
    boolean spanAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengaliChar(t.charAt(0))) {
        return false;
      }
      int c = classify(t, prot[start.get(x)], english, spanAllCaps);
      String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
      if (c == T_BN_GRAM) {
        return false;
      }
      if (c == T_BN) {
        boolean isTitleMid = !first && Character.isUpperCase(t.charAt(0)) && t.length() > 1
            && t.substring(1).equals(t.substring(1).toLowerCase(Locale.US));
        boolean coreBn = BN_CONTENT.contains(lo) || DEMOTION_EXEMPT.contains(lo)
            || (!isTitleMid && !"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo));
        if (coreBn) {
          return false;
        }
        if (!isTitleMid && GboardRamblerLoanSpell.banglish(lo) != null) {
          return false;
        }
        if (isTitleMid) {
          c = T_UNK;
        }
      }
      if (c != T_NEUTRAL && c != T_PROT) {
        first = false;
      }
      switch (c) {
        case T_EN_GRAM: we += 2; break;
        case T_EN: we += 1; break;
        case T_BN: wb += 1; break;
        case T_COLL: wb += 0.5; break;
        default: break;
      }
    }
    return we >= 3.0 && we > wb * 2.0;
  }

  static void emitSentence(ArrayList<String> tok, ArrayList<Integer> start, boolean[] prot, int a, int b,
      boolean sentStrongBn, boolean sentStrongEn, boolean clauseIsSentenceStart,
      Collection<?> english, StringBuilder out, StringBuilder tr) throws Exception {
    int[] cls = new int[b - a];
    double wb = 0, we = 0; int nb = 0;
    boolean first = true;
    boolean hasExistingBengali = false;
    int existingBnWords = 0;
    boolean inBnWord = false;
    int firstWordIdx = -1;
    boolean clauseAllCaps = isAllCapsBanglishSpan(tok, start, prot, a, b, english);
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      if (!t.isEmpty() && isBengaliChar(t.charAt(0))) {
        hasExistingBengali = true;
        if (!inBnWord) {
          existingBnWords++;
          inBnWord = true;
        }
      } else {
        inBnWord = false;
      }
      int c = classify(t, prot[start.get(x)], english, clauseAllCaps);
      // A capitalised word inside the sentence that is Bangla only by spelling shape is a name (Dhaka, Rahim, Desi): no evidence.
      if (c == T_BN && (!first || (!clauseIsSentenceStart && sentStrongEn)) && Character.isUpperCase(t.charAt(0)) && t.length() > 1
          && t.substring(1).equals(t.substring(1).toLowerCase(Locale.US))
          && !BN_CONTENT.contains(t.toLowerCase(Locale.US)) && !DEMOTION_EXEMPT.contains(t.toLowerCase(Locale.US))) c = T_UNK;
      if (c != T_NEUTRAL && c != T_PROT) {
        if (first) {
          firstWordIdx = x - a;
        }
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
            || GboardRamblerLoanSpell.banglish(lo) != null) {
          coreBnInClause++;
        }
      }
    }
    // Clause-initial Bangla possessive "Or" (ওর) before Bangla possessed nouns (e.g. "Or nam ki?", "Or kotha shono").
    // Strictly requires additional Bangla clause evidence (never fires on English ", or name." / ", or hat." / "Or sob quietly.").
    if (firstWordIdx >= 0 && cls[firstWordIdx] == T_EN_GRAM) {
      String firstRaw = tok.get(a + firstWordIdx);
      if ("or".equals(firstRaw.toLowerCase(Locale.US)) && !"OR".equals(firstRaw)) {
        boolean afterClauseBreak = a > 0 && isClauseBreak(tok.get(a - 1));
        int nextIdx = immediateNextTok(tok, b, a + firstWordIdx);
        if (nextIdx >= a) {
          int nextC = cls[nextIdx - a];
          String nextLo = tok.get(nextIdx).toLowerCase(Locale.US);
          boolean bnPossessed = nextC == T_BN || isOrPossessedNoun(nextLo);
          int otherEnGram = 0;
          int otherEn = 0;
          boolean hasNonEnShortBn = false;
          for (int k = firstWordIdx + 1; k < cls.length; k++) {
            if (cls[k] == T_EN_GRAM) {
              otherEnGram++;
            } else if (cls[k] == T_EN) {
              otherEn++;
            } else if (cls[k] == T_CTX) {
              String rt = tok.get(a + k);
              if (isNonEnglishShortBangla(rt, rt.toLowerCase(Locale.US))) {
                hasNonEnShortBn = true;
              }
            }
          }
          boolean hasClauseBnSupport = hasPreliminaryBangla
              || (!afterClauseBreak && hasNonEnShortBn && otherEn == 0);
          if (bnPossessed && otherEnGram == 0 && hasClauseBnSupport) {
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
    // Single-letter English hyphen compounds (e.g. T-shirt, X-ray, U-turn, e-mail, K-pop): keep prefix Latin!
    for (int x = a; x + 2 < b; x++) {
      String t = tok.get(x);
      if (cls[x - a] == T_NEUTRAL && t.length() == 1 && latin(t.charAt(0))
          && isHyphenOrDash(tok.get(x + 1))) {
        String right = tok.get(x + 2);
        if (!right.isEmpty() && latin(right.charAt(0))) {
          int rc = cls[x + 2 - a];
          if (rc == T_EN || rc == T_EN_GRAM || rc == T_EN_WEAK || english.contains(right.toLowerCase(Locale.US))) {
            cls[x - a] = T_EN;
          }
        }
      }
    }
    // Iterative wave propagation for context words so adjacent T_CTX chains (e.g. "to na এসে") never poison each other.
    for (int x = 0; x < cls.length; x++) {
      if (cls[x] == T_CTX && "Ken".equals(tok.get(a + x)) && immediatePrevTok(tok, a, a + x) >= a) {
        cls[x] = T_EN;
      }
    }
    for (int pass = 0; pass < cls.length; pass++) {
      boolean changed = false;
      for (int x = 0; x < cls.length; x++) {
        if (cls[x] != T_CTX) continue;
        int pos = a + x;
        int lp = immediatePrevTok(tok, a, pos);
        int rn = immediateNextTok(tok, b, pos);
        boolean leftBn = lp >= a && (isBengaliChar(tok.get(lp).charAt(0)) || bnEvidence(cls, lp - a));
        boolean rightBn = rn >= a && (isBengaliChar(tok.get(rn).charAt(0)) || bnEvidence(cls, rn - a));
        boolean leftEn = lp >= a && enEvidence(cls, lp - a);
        boolean rightEn = rn >= a && enEvidence(cls, rn - a);
        boolean leftCtx = lp >= a && !isBengaliChar(tok.get(lp).charAt(0)) && cls[lp - a] == T_CTX;
        boolean rightCtx = rn >= a && !isBengaliChar(tok.get(rn).charAt(0)) && cls[rn - a] == T_CTX;
        int p = prev(cls, x);
        int nx = next(cls, x);
        boolean leftHasBn = leftBn || (!leftEn && bnEvidence(cls, p));
        boolean rightHasBn = rightBn || (!rightEn && bnEvidence(cls, nx));
        boolean near = leftHasBn || rightHasBn;
        boolean bothSideBn = leftHasBn && rightHasBn;
        boolean hasEngNeighbor = leftEn || rightEn
            || (!leftBn && enEvidence(cls, p))
            || (!rightBn && enEvidence(cls, nx));
        String rawTok = tok.get(pos);
        String lo = rawTok.toLowerCase(Locale.US);
        boolean englishLike = !isNonEnglishShortBangla(rawTok, lo)
            && (english.contains(lo) || "ache".equals(lo) || "bangla".equals(lo) || "bengali".equals(lo)
                || "allah".equals(lo) || "bangladesh".equals(lo));
        String prevWord = lp >= a ? extractWordAtEnd(tok, a, lp) : "";
        boolean hasNonEnNeighborCtx = (lp >= a && !isBengaliChar(tok.get(lp).charAt(0)) && cls[lp - a] == T_CTX
                && isNonEnglishShortBangla(tok.get(lp), tok.get(lp).toLowerCase(Locale.US)))
            || (rn >= a && !isBengaliChar(tok.get(rn).charAt(0)) && cls[rn - a] == T_CTX
                && isNonEnglishShortBangla(tok.get(rn), tok.get(rn).toLowerCase(Locale.US)));
        if ("ar".equals(lo) && hasPreliminaryBangla && !"AR".equals(rawTok)) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if ("eta".equals(lo) && (hasPreliminaryBangla || hasNonEnNeighborCtx) && !isAllCapsToken(rawTok, lo)) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if ("ache".equals(lo) && (hasPreliminaryBangla || hasNonEnNeighborCtx)
            && !isAllCapsToken(rawTok, lo) && !isEnglishAcheModifier(prevWord)) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if ("hate".equals(lo) && lp >= a && isBengaliPossessiveForHate(prevWord)) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if (isNonEnglishShortBangla(rawTok, lo) && hasPreliminaryBangla && !hasEngNeighbor) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if (near && ("ante".equals(lo) || !englishLike || (!sentStrongEn && (!hasEngNeighbor || bothSideBn)))) {
          cls[x] = T_BN_GRAM;
          changed = true;
        } else if (!leftCtx && !rightCtx && englishLike && lo.length() > 1 && !near) {
          cls[x] = T_EN_WEAK;
          changed = true;
        }
      }
      if (!changed) break;
    }
    for (int x = 0; x < cls.length; x++) {
      if (cls[x] != T_CTX) continue;
      int pos = a + x;
      int lp = immediatePrevTok(tok, a, pos);
      int rn = immediateNextTok(tok, b, pos);
      boolean leftBn = lp >= a && (isBengaliChar(tok.get(lp).charAt(0)) || bnEvidence(cls, lp - a));
      boolean rightBn = rn >= a && (isBengaliChar(tok.get(rn).charAt(0)) || bnEvidence(cls, rn - a));
      boolean leftEn = lp >= a && enEvidence(cls, lp - a);
      boolean rightEn = rn >= a && enEvidence(cls, rn - a);
      int p = prev(cls, x);
      int nx = next(cls, x);
      boolean leftHasBn = leftBn || (!leftEn && bnEvidence(cls, p));
      boolean rightHasBn = rightBn || (!rightEn && bnEvidence(cls, nx));
      boolean near = leftHasBn || rightHasBn;
      boolean bothSideBn = leftHasBn && rightHasBn;
      boolean hasEngNeighbor = leftEn || rightEn
          || (!leftBn && enEvidence(cls, p))
          || (!rightBn && enEvidence(cls, nx));
      String rawTok = tok.get(pos);
      String lo = rawTok.toLowerCase(Locale.US);
      boolean englishLike = !isNonEnglishShortBangla(rawTok, lo)
          && (english.contains(lo) || "ache".equals(lo) || "bangla".equals(lo) || "bengali".equals(lo)
              || "allah".equals(lo) || "bangladesh".equals(lo));
      if (isNonEnglishShortBangla(rawTok, lo) && hasPreliminaryBangla && !hasEngNeighbor) {
        cls[x] = T_BN_GRAM;
      } else if (near && ("ante".equals(lo) || !englishLike || (!sentStrongEn && (!hasEngNeighbor || bothSideBn)))) {
        cls[x] = T_BN_GRAM;
      } else {
        cls[x] = englishLike && lo.length() > 1 ? T_EN_WEAK : T_NEUTRAL;
      }
    }
    int words = 0;
    int nColl = 0;
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      int c = cls[x - a];
      if (latin(t.charAt(0)) && c != T_PROT) words++;
      switch (c) {
        case T_BN_GRAM: wb += 2; nb++; break;
        case T_EN_GRAM: we += 2; break;
        case T_BN: wb += 1; nb++; break;
        case T_EN: we += 1; break;
        case T_COLL: wb += 0.5; nColl++; break;
        case T_EN_WEAK: we += 0.5; break;
        default: break;
      }
    }
    if (existingBnWords > 0) {
      wb += Math.max(2, existingBnWords);
      nb += existingBnWords;
    }
    // Clause-level promotion for standalone Bengali noun determiner "ta"/"ti", genitive "er",
    // and postposition "pore" inside ANY clause that already carries Bangla evidence (even English-heavy mixed clauses).
    if (nb >= 1) {
      for (int x = 0; x < cls.length; x++) {
        String rawTok = tok.get(a + x);
        if (rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US))) {
          continue;
        }
        String lo = rawTok.toLowerCase(Locale.US);
        if (("ta".equals(lo) || "ti".equals(lo))
            && (cls[x] == T_EN_WEAK || cls[x] == T_NEUTRAL)
            && !encliticFlags[x]) {
          int lp = immediatePrevTok(tok, a, a + x);
          if (lp >= a && (latin(tok.get(lp).charAt(0)) || isBengaliChar(tok.get(lp).charAt(0)))) {
            if (cls[x] == T_EN_WEAK) {
              we = Math.max(0.0, we - 0.5);
            }
            cls[x] = T_BN_GRAM;
            wb += 2;
            nb++;
          }
        } else if ("er".equals(lo) && (cls[x] == T_EN_WEAK || cls[x] == T_NEUTRAL)) {
          int lp = immediatePrevTok(tok, a, a + x);
          int rn = immediateNextTok(tok, b, a + x);
          if (lp >= a && rn >= a) {
            if (cls[x] == T_EN_WEAK) {
              we = Math.max(0.0, we - 0.5);
            }
            cls[x] = T_BN_GRAM;
            wb += 2;
            nb++;
          }
        }
      }
      // Second pass: promote "pore" (পরে) when adjacent to newly-promoted "er"/Bangla evidence
      for (int x = 0; x < cls.length; x++) {
        String rawTok = tok.get(a + x);
        if (cls[x] == T_EN_WEAK && "pore".equals(rawTok.toLowerCase(Locale.US)) && !"PORE".equals(rawTok)) {
          int lp = immediatePrevTok(tok, a, a + x);
          int rn = immediateNextTok(tok, b, a + x);
          boolean leftBn = lp >= a && (isBengaliChar(tok.get(lp).charAt(0)) || bnEvidence(cls, lp - a));
          boolean rightBn = rn >= a && (isBengaliChar(tok.get(rn).charAt(0)) || bnEvidence(cls, rn - a));
          if (leftBn || rightBn) {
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
    int nu = 0; for (int c : cls) if (c == T_UNK) nu++;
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
        boolean nextIsEnGram = nextTokIdx >= a && cls[nextTokIdx - a] == T_EN_GRAM;
        int afterNextIdx = nextTokIdx >= a ? immediateNextTok(tok, b, nextTokIdx) : -1;
        boolean followedByEnPair = nextTokIdx >= a && enEvidence(cls, nextTokIdx - a)
            && afterNextIdx >= a && enEvidence(cls, afterNextIdx - a);
        if (!nextIsEnGram && !followedByEnPair) {
          cls[firstWordIdx] = T_BN_GRAM;
        }
      }
    }
    // Colab-trained Linear-Chain Viterbi Code-Switch CRF refinement on ambiguous collision words
    // inside mixed clauses (never runs on pure English clauses where nb==0 && !hasPreliminaryBangla && nColl==0).
    if (words >= 2 && (nb >= 1 || hasPreliminaryBangla || nColl >= 1)) {
      refineAmbiguousTokensWithCodeSwitchCrf(tok, cls, encliticFlags, a, b, bangla, nb, english);
    }
    if (tr != null) {
      tr.append('[').append(bangla ? "BN" : "EN").append(" wB=").append(wb).append(" wE=").append(we).append(' ').append(rule).append("] ");
      for (int x = a; x < b; x++) { String t = tok.get(x); if (t.trim().isEmpty()) { tr.append(' '); continue; } tr.append(t).append('/').append(TAG[cls[x - a]]); }
      tr.append(" || ");
    }
    String prevBn = null;
    for (int x = a; x < b; x++) {
      String t = tok.get(x);
      int c = cls[x - a];
      if (c == T_PROT || !latin(t.charAt(0))) {
        out.append(t);
        if (!t.isEmpty() && isBnChar(t.charAt(0))) {
          if (x + 1 >= b || tok.get(x + 1).isEmpty() || !isBnChar(tok.get(x + 1).charAt(0))) {
            prevBn = extractWordAtEnd(tok, a, x);
          }
        } else if (!isSpaceOnly(t)) {
          prevBn = null;
        }
        continue;
      }
      // Hyphenated Bengali enclitic particles after Bengali words (e.g. "সব-i" -> "সব-ই", "কাল-ke" -> "কাল-কে")
      // MUST run before any English skip because "i" is classified as EN_GRAM in English!
      if (encliticFlags[x - a]) {
        String encl = renderBanglaEnclitic(t.toLowerCase(Locale.US));
        if (encl != null) {
          out.append(encl);
          prevBn = null;
          continue;
        }
      }
      if (!bangla) {
        // English-heavy mixed Bangla + English clause (nb >= 1, e.g. "Ami new dark mode update test korbo"):
        // Still convert definite Bengali tokens (T_BN_GRAM / T_BN) to Bengali Unicode while keeping all English Latin!
        // Never block T_BN_GRAM/T_BN on english.contains() because 15 core BN_GRAM words (ami, eta, tara, ei, etc.)
        // also appear in the broad English web wordlist.
        if (nb >= 1 && (c == T_BN_GRAM || c == T_BN)) {
          // Guard pure-English clauses (0 Bengali chars, strong English weight, weak T_BN
          // from Tier1/PhoneticDecoder fallback like "scorer"/"wane"/"pheromone"): never transliterate
          // OOV English words inside an otherwise 100%-English sentence.
          String loTok = t.toLowerCase(Locale.US);
          boolean coreBn = c == T_BN_GRAM || BN_CONTENT.contains(loTok) || DEMOTION_EXEMPT.contains(loTok);
          if (existingBnWords == 0 && (nb == 1 || coreBnInClause == 0)
              && (we >= 4.0 || (sentStrongEn && we >= 2.0)) && !coreBn) {
            out.append(t);
            prevBn = null;
            continue;
          }
          String nextBn = peekNextBn(tok, cls, a, b, x, english);
          boolean clauseInitial = immediatePrevTok(tok, a, x) < a;
          String rendered = render(t, english, prevBn, nextBn, clauseInitial);
          out.append(rendered);
          prevBn = lastBengaliWord(rendered);
        } else {
          out.append(t);
          prevBn = null;
        }
        continue;
      }
      // True Mixed Bangla + English (abc -> বাংলা): keep clear English words in English Latin
      // inside a Bangla clause while converting Bangla/Romanized words to Bengali Unicode.
      if (c == T_EN || c == T_EN_GRAM || c == T_EN_WEAK) {
        out.append(t);
        prevBn = null;
        continue;
      }
      String nextBn = peekNextBn(tok, cls, a, b, x, english);
      boolean clauseInitial = immediatePrevTok(tok, a, x) < a;
      String rendered = render(t, english, prevBn, nextBn, clauseInitial);
      out.append(rendered);
      prevBn = lastBengaliWord(rendered);
    }
  }

  /**
   * Uses the Colab-trained Pure-Java Linear-Chain Viterbi Code-Switch CRF to disambiguate
   * ambiguous EN/BN collision tokens inside mixed clauses (e.g. "Ami ekta black hat dekhi" -> keep
   * "hat" English; "Ami black hole video dekhchi" -> keep "hole" English; "Ami sale korbo" -> keep
   * "sale" English; "Ami goto week new feature deploy korbo" -> convert "goto" to গত).
   * Preserves Bengali-script words as pure-BN anchors and verifies real token adjacency in {@code tok}
   * so intervening Bengali words never create fake English adjacency.
   */
  private static void refineAmbiguousTokensWithCodeSwitchCrf(
      ArrayList<String> tok,
      int[] cls,
      boolean[] encliticFlags,
      int a,
      int b,
      boolean bangla,
      int nb,
      Collection<?> english) {
    ArrayList<Integer> wordPos = new ArrayList<>();
    ArrayList<String> seqWords = new ArrayList<>();
    for (int x = a; x < b; ) {
      String t = tok.get(x);
      int c = cls[x - a];
      if (c != T_PROT && !t.isEmpty() && latin(t.charAt(0))) {
        wordPos.add(x);
        seqWords.add(t.toLowerCase(Locale.US).replace('\u2019', '\''));
        x++;
      } else if (!t.isEmpty() && isBnChar(t.charAt(0))) {
        StringBuilder bnRun = new StringBuilder();
        while (x < b && !tok.get(x).isEmpty() && isBnChar(tok.get(x).charAt(0))) {
          bnRun.append(tok.get(x));
          x++;
        }
        wordPos.add(-1);
        seqWords.add(bnRun.toString());
      } else {
        x++;
      }
    }
    int wCount = wordPos.size();
    if (wCount < 2) {
      return;
    }
    String[] lowerWords = new String[wCount];
    boolean[] inEn = new boolean[wCount];
    boolean[] inBn = new boolean[wCount];
    boolean[] inColl = new boolean[wCount];
    boolean hasAmbiguous = false;
    for (int k = 0; k < wCount; k++) {
      int x = wordPos.get(k);
      String lo = seqWords.get(k);
      lowerWords[k] = lo;
      if (x < 0) {
        // Bengali-script anchor token: pure BN evidence, never EN or collision.
        inColl[k] = false;
        inEn[k] = false;
        inBn[k] = true;
        continue;
      }
      String raw = tok.get(x);
      int c = cls[x - a];
      boolean pureBnParticle = (c == T_BN_GRAM || c == T_BN) && isNonEnglishCrfParticle(raw, lo);
      if (pureBnParticle) {
        inColl[k] = false;
        inEn[k] = false;
        inBn[k] = true;
      } else {
        boolean coll = c == T_COLL || COLLISION.contains(lo) || CONTEXT.contains(lo);
        inColl[k] = coll;
        inEn[k] = c == T_EN || c == T_EN_GRAM || c == T_EN_WEAK || english.contains(lo);
        boolean ctxPromotedEn = c == T_BN_GRAM && "sale".equals(lo);
        inBn[k] = (!ctxPromotedEn && (c == T_BN_GRAM || c == T_BN))
            || GboardRamblerLoanSpell.banglish(lo) != null
            || BN_GRAM.contains(lo)
            || BN_CONTENT.contains(lo);
        if (coll && !encliticFlags[x - a]) {
          hasAmbiguous = true;
        }
      }
    }
    if (!hasAmbiguous) {
      return;
    }
    boolean[] viterbiBn = GboardRamblerCodeSwitchModel.decodeClauseIsBangla(lowerWords, inEn, inBn, inColl);
    if (viterbiBn == null) {
      return;
    }
    int limit = Math.min(wCount, 128);
    for (int k = 0; k < limit; k++) {
      int x = wordPos.get(k);
      if (x < 0 || encliticFlags[x - a]) {
        continue;
      }
      int c = cls[x - a];
      String raw = tok.get(x);
      String lo = lowerWords[k];
      // Unambiguous pure-Banglish particles/clitics/conjunctions (e.g. ta, ti, ar, er, ki, na, gulo,
      // theke, korte, korbo, hobe, ami) must NEVER be overridden to English even when flanked by English words.
      if (isUnambiguousBanglishForCrf(raw, lo)) {
        continue;
      }
      int lp = immediatePrevTok(tok, a, x);
      int rn = immediateNextTok(tok, b, x);
      boolean isCollisionWord = c == T_COLL
          || (c == T_BN_GRAM && CONTEXT.contains(lo) && english.contains(lo) && !("to".equals(lo) && lp < a));
      if (bangla && isCollisionWord && !viterbiBn[k]) {
        // Guard "amar/tomar/.../আমার/তোমার/.../ডান/বাম hate" (= "in hand" -> হাতে)
        if ("hate".equals(lo) && lp >= a && isBengaliPossessiveForHate(extractWordAtEnd(tok, a, lp))) {
          continue;
        }
        // Guard "oi/ei/sei/goto/agamee/ওই/এই/সেই/গত/আগামী sale" (= "in that/this year" -> সালে)
        if ("sale".equals(lo) && lp >= a && isBengaliTemporalForSale(extractWordAtEnd(tok, a, lp))) {
          continue;
        }
        // Flip collision word to English ONLY when Viterbi CRF + real adjacent English neighbor in tok agree
        // (e.g. "black hat", "black hole", "flash sale", "status bar", "Ami sale korbo")
        boolean leftEn = lp >= a && (cls[lp - a] == T_EN || cls[lp - a] == T_EN_GRAM);
        boolean rightEn = rn >= a && (cls[rn - a] == T_EN || cls[rn - a] == T_EN_GRAM);
        if (leftEn || rightEn || "sale".equals(lo)) {
          cls[x - a] = T_EN;
        }
      } else if (!bangla && nb >= 1 && c == T_COLL && viterbiBn[k]) {
        // Promote collision word in English-heavy mixed clause when Viterbi CRF says BN (e.g. "Ami goto week new feature deploy korbo")
        cls[x - a] = T_BN;
      }
    }
  }

  private static String extractWordAtEnd(ArrayList<String> tok, int a, int endIdx) {
    if (endIdx < a || endIdx >= tok.size()) {
      return "";
    }
    String t = tok.get(endIdx);
    if (t.isEmpty()) {
      return "";
    }
    if (isBnChar(t.charAt(0))) {
      int startIdx = endIdx;
      while (startIdx > a && !tok.get(startIdx - 1).isEmpty() && isBnChar(tok.get(startIdx - 1).charAt(0))) {
        startIdx--;
      }
      StringBuilder sb = new StringBuilder(endIdx - startIdx + 1);
      for (int i = startIdx; i <= endIdx; i++) {
        sb.append(tok.get(i));
      }
      return sb.toString();
    }
    return t.toLowerCase(Locale.US);
  }

  private static String extractBnWordAtStart(ArrayList<String> tok, int b, int startIdx) {
    if (startIdx < 0 || startIdx >= b) {
      return null;
    }
    String t = tok.get(startIdx);
    if (t.isEmpty() || !isBnChar(t.charAt(0))) {
      return null;
    }
    int endIdx = startIdx;
    while (endIdx + 1 < b && !tok.get(endIdx + 1).isEmpty() && isBnChar(tok.get(endIdx + 1).charAt(0))) {
      endIdx++;
    }
    StringBuilder sb = new StringBuilder(endIdx - startIdx + 1);
    for (int i = startIdx; i <= endIdx; i++) {
      sb.append(tok.get(i));
    }
    return sb.toString();
  }

  private static boolean isAllCapsToken(String rawTok, String lo) {
    return rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok);
  }

  private static boolean isEnglishAcheModifier(String prevWord) {
    return "back".equals(prevWord) || "head".equals(prevWord) || "stomach".equals(prevWord)
        || "tooth".equals(prevWord) || "ear".equals(prevWord) || "muscle".equals(prevWord)
        || "body".equals(prevWord) || "heart".equals(prevWord) || "belly".equals(prevWord)
        || "tummy".equals(prevWord) || "neck".equals(prevWord) || "shoulder".equals(prevWord)
        || "joint".equals(prevWord) || "bad".equals(prevWord) || "mild".equals(prevWord)
        || "dull".equals(prevWord) || "sharp".equals(prevWord) || "severe".equals(prevWord)
        || "constant".equals(prevWord) || "terrible".equals(prevWord) || "horrible".equals(prevWord);
  }

  private static boolean isBengaliPossessiveForHate(String prevWord) {
    return "amar".equals(prevWord) || "tomar".equals(prevWord) || "tar".equals(prevWord)
        || "or".equals(prevWord) || "amader".equals(prevWord) || "tomader".equals(prevWord)
        || "tader".equals(prevWord) || "apnar".equals(prevWord) || "nijer".equals(prevWord)
        || "আমার".equals(prevWord) || "তোমার".equals(prevWord) || "তার".equals(prevWord)
        || "আমাদের".equals(prevWord) || "তোমাদের".equals(prevWord) || "তাদের".equals(prevWord)
        || "আপনার".equals(prevWord) || "ওর".equals(prevWord) || "নিজের".equals(prevWord)
        || "এক".equals(prevWord) || "দুই".equals(prevWord)
        || "ডান".equals(prevWord) || "বাম".equals(prevWord);
  }

  private static boolean isBengaliTemporalForSale(String prevWord) {
    return "oi".equals(prevWord) || "ei".equals(prevWord) || "sei".equals(prevWord)
        || "shei".equals(prevWord) || "goto".equals(prevWord) || "agami".equals(prevWord)
        || "agamee".equals(prevWord) || "kon".equals(prevWord) || "koto".equals(prevWord)
        || "ওই".equals(prevWord) || "এই".equals(prevWord) || "সেই".equals(prevWord)
        || "গত".equals(prevWord) || "আগামী".equals(prevWord) || "কোন".equals(prevWord)
        || "কত".equals(prevWord);
  }

  private static boolean isNonEnglishCrfParticle(String rawTok, String lo) {
    if (rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok)) {
      return false;
    }
    return isNonEnglishShortBangla(rawTok, lo) || "er".equals(lo) || "e".equals(lo) || "o".equals(lo);
  }

  private static boolean isUnambiguousBanglishForCrf(String rawTok, String lo) {
    if (rawTok.length() >= 2 && rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok)) {
      return false;
    }
    return isNonEnglishCrfParticle(rawTok, lo)
        || "ti".equals(lo) || "te".equals(lo) || "ke".equals(lo)
        || "gulo".equals(lo) || "gula".equals(lo) || "der".equals(lo)
        || "theke".equals(lo) || "diye".equals(lo) || "niye".equals(lo)
        || "korte".equals(lo) || "korbo".equals(lo) || "hobe".equals(lo)
        || "ache".equals(lo) || "nai".equals(lo) || "nei".equals(lo)
        || "kintu".equals(lo) || "tahole".equals(lo) || "ekhon".equals(lo) || "akhon".equals(lo)
        || "ami".equals(lo) || "tumi".equals(lo) || "amra".equals(lo)
        || "amar".equals(lo) || "tomar".equals(lo)
        || "eta".equals(lo) || "ota".equals(lo) || "sheta".equals(lo)
        || "ei".equals(lo) || "oi".equals(lo) || "tai".equals(lo) || "tao".equals(lo)
        || "tara".equals(lo) || "keno".equals(lo) || "ja".equals(lo) || "je".equals(lo)
        || "oder".equals(lo);
  }

  private static boolean isOrPossessedNoun(String lo) {
    return "nam".equals(lo) || "kotha".equals(lo) || "bari".equals(lo) || "basa".equals(lo)
        || "basha".equals(lo) || "kaj".equals(lo) || "sathe".equals(lo) || "shathe".equals(lo)
        || "kache".equals(lo) || "jonno".equals(lo) || "theke".equals(lo) || "moddhe".equals(lo)
        || "baba".equals(lo) || "ma".equals(lo) || "bhai".equals(lo) || "bon".equals(lo)
        || "chele".equals(lo) || "meye".equals(lo) || "bondhu".equals(lo)
        || "shob".equals(lo) || "sob".equals(lo) || "mon".equals(lo) || "matha".equals(lo)
        || "taka".equals(lo) || "gari".equals(lo) || "phone".equals(lo) || "laptop".equals(lo)
        || "office".equals(lo) || "room".equals(lo) || "number".equals(lo);
  }

  private static boolean isNonEnglishShortBangla(String rawTok, String lo) {
    if (rawTok.equals(rawTok.toUpperCase(Locale.US)) && !lo.equals(rawTok)) {
      return false;
    }
    return "ar".equals(lo) || "ki".equals(lo) || "na".equals(lo)
        || "ta".equals(lo) || "ra".equals(lo) || "re".equals(lo) || "se".equals(lo);
  }

  private static String peekNextBn(
      ArrayList<String> tok, int[] cls, int a, int b, int pos, Collection<?> english) {
    for (int k = pos + 1; k < b; k++) {
      String t = tok.get(k);
      if (t.isEmpty() || isSpaceOnly(t)) continue;
      if (isBnChar(t.charAt(0))) {
        return extractBnWordAtStart(tok, b, k);
      }
      int c = cls[k - a];
      if (c == T_PROT || !latin(t.charAt(0))) return null;
      if (c == T_EN || c == T_EN_GRAM || c == T_EN_WEAK) return null;
      String lo = t.toLowerCase(Locale.US);
      String h = GboardRamblerScriptFix.EXCEPTIONS.get(lo);
      if (h != null) return h;
      h = GboardRamblerScriptFix.COLLISION_BANGLA.get(lo);
      if (h != null) return h;
      h = GboardRamblerLoanSpell.banglish(lo);
      if (h != null) return h;
      if (!english.contains(lo)) {
        return GboardRamblerScriptFix.convertToken(lo, lo);
      }
      return null;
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
    while (end >= 0 && !isBnChar(s.charAt(end))) end--;
    if (end < 0) return null;
    int start = end;
    while (start > 0 && isBnChar(s.charAt(start - 1))) start--;
    return s.substring(start, end + 1);
  }

  private static boolean isBnChar(char c) {
    return (c >= '\u0980' && c <= '\u09ff' && !(c >= '\u09e6' && c <= '\u09ef')
        && c != '\u0964' && c != '\u0965' && c != '\u09f7') || c == '\u200c' || c == '\u200d';
  }

  private static boolean isHyphenOrDash(String s) {
    if (s == null || s.length() != 1) return false;
    char ch = s.charAt(0);
    return ch == '-' || ch == '\u2010' || ch == '\u2011' || ch == '\u2012'
        || ch == '\u2013' || ch == '\u2014' || ch == '\u2212';
  }

  private static boolean isBanglaHyphenEnclitic(
      ArrayList<String> tok, int clauseStart, int clauseEnd, int x, boolean clauseHasBangla) {
    if (x < clauseStart + 2) return false;
    String t = tok.get(x);
    if (t.isEmpty() || !latin(t.charAt(0))) return false;
    if (!isHyphenOrDash(tok.get(x - 1))) return false;
    if (x + 1 < clauseEnd && isHyphenOrDash(tok.get(x + 1))) return false;
    String beforeHyphen = tok.get(x - 2);
    if (beforeHyphen.isEmpty()) return false;
    char prevLast = beforeHyphen.charAt(beforeHyphen.length() - 1);
    String lo = t.toLowerCase(Locale.US);
    if (isBengaliChar(prevLast)) {
      return isEncliticSuffix(lo, t);
    }
    if (!clauseHasBangla) {
      return false;
    }
    boolean isDigitBefore = prevLast >= '0' && prevLast <= '9';
    boolean isLatinBefore = latin(prevLast) && beforeHyphen.length() >= 2;
    if (!isDigitBefore && !isLatinBefore) {
      return false;
    }
    String leftLo = beforeHyphen.toLowerCase(Locale.US);
    if (isEnglishHyphenCompound(leftLo, lo)) {
      return false;
    }
    if (("i".equals(lo) || "o".equals(lo)) && (!t.equals(lo) || beforeHyphen.length() < 3)) {
      return false;
    }
    return isEncliticSuffix(lo, t);
  }

  private static boolean isEncliticSuffix(String lo, String raw) {
    if (("a".equals(lo) || "e".equals(lo)) && !raw.equals(lo)) {
      return false;
    }
    return lo.equals("i") || lo.equals("o") || lo.equals("e") || lo.equals("a")
        || lo.equals("ta") || lo.equals("ti") || lo.equals("te") || lo.equals("ke")
        || lo.equals("er") || lo.equals("ra") || lo.equals("der")
        || lo.equals("tay") || lo.equals("tar") || lo.equals("tuku")
        || lo.equals("take") || lo.equals("tate")
        || lo.equals("gulo") || lo.equals("gula")
        || lo.equals("gulor") || lo.equals("gulote") || lo.equals("guloke")
        || lo.equals("to") || lo.equals("na");
  }

  private static boolean isEnglishHyphenCompound(String left, String right) {
    if (("up".equals(left) || "go".equals(left) || "how".equals(left) || "one".equals(left) || "day".equals(left)
            || "face".equals(left) || "end".equals(left) || "peer".equals(left) || "door".equals(left)
            || "step".equals(left) || "side".equals(left) || "back".equals(left) || "head".equals(left))
        && "to".equals(right)) {
      return true;
    }
    if (("double".equals(left) || "re".equals(left) || "in".equals(left) || "out".equals(left) || "up".equals(left))
        && "take".equals(right)) {
      return true;
    }
    return ("e".equals(left) && "mail".equals(right))
        || ("wi".equals(left) && "fi".equals(right))
        || ("add".equals(left) && "on".equals(right))
        || ("opt".equals(left) && "in".equals(right))
        || ("log".equals(left) && "in".equals(right))
        || ("sign".equals(left) && "in".equals(right))
        || ("built".equals(left) && "in".equals(right))
        || ("check".equals(left) && "in".equals(right))
        || ("co".equals(left) && "op".equals(right));
  }

  private static String renderBanglaEnclitic(String lo) {
    if ("i".equals(lo)) return "\u0987";       // ই (সব-ই, না-ই, update-ই)
    if ("o".equals(lo)) return "\u0993";       // ও (বাংলা-ও, feature-ও)
    if ("e".equals(lo) || "a".equals(lo)) return "\u098f"; // এ (কাজ-এ, keyboard-a)
    if ("ta".equals(lo)) return "\u099f\u09be"; // টা
    if ("ti".equals(lo)) return "\u099f\u09bf"; // টি
    if ("te".equals(lo)) return "\u09a4\u09c7"; // তে
    if ("ke".equals(lo)) return "\u0995\u09c7"; // কে
    if ("er".equals(lo)) return "\u098f\u09b0"; // এর
    if ("ra".equals(lo)) return "\u09b0\u09be"; // রা
    if ("der".equals(lo)) return "\u09a6\u09c7\u09b0"; // দের
    if ("tay".equals(lo)) return "\u099f\u09be\u09af\u09bc"; // টায়
    if ("tar".equals(lo)) return "\u099f\u09be\u09b0"; // টার
    if ("tuku".equals(lo)) return "\u099f\u09c1\u0995\u09c1"; // টুকু
    if ("take".equals(lo)) return "\u099f\u09be\u0995\u09c7"; // টাকে
    if ("tate".equals(lo)) return "\u099f\u09be\u09a4\u09c7"; // টাতে
    if ("gulo".equals(lo)) return "\u0997\u09c1\u09b2\u09cb"; // গুলো
    if ("gula".equals(lo)) return "\u0997\u09c1\u09b2\u09be"; // গুলা
    if ("gulor".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u09b0"; // গুলোর
    if ("gulote".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u09a4\u09c7"; // গুলোতে
    if ("guloke".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u0995\u09c7"; // গুলোকে
    if ("to".equals(lo)) return "\u09a4\u09cb"; // তো
    if ("na".equals(lo)) return "\u09a8\u09be"; // না
    return null;
  }

  static final String[] LETTER = {"\u098f", "\u09ac\u09bf", "\u09b8\u09bf", "\u09a1\u09bf", "\u0987", "\u098f\u09ab", "\u099c\u09bf",
      "\u098f\u0987\u099a", "\u0986\u0987", "\u099c\u09c7", "\u0995\u09c7", "\u098f\u09b2", "\u098f\u09ae", "\u098f\u09a8", "\u0993",
      "\u09aa\u09bf", "\u0995\u09bf\u0989", "\u0986\u09b0", "\u098f\u09b8", "\u099f\u09bf", "\u0987\u0989", "\u09ad\u09bf",
      "\u09a1\u09be\u09ac\u09cd\u09b2\u09bf\u0989", "\u098f\u0995\u09cd\u09b8", "\u0993\u09af\u09bc\u09be\u0987", "\u099c\u09c7\u09a1"};

  /**
   * Same spelling sources as the shipped emitter: Tier-1 first; English-dictionary words via convertLoan,
   * other words via the letter converter (convertLoan as fallback). All-caps acronyms stay Latin (rc2 behaviour).
   */
  static String render(String t, Collection<?> english) throws Exception {
    return render(t, english, null, null);
  }

  static String render(String t, Collection<?> english, String prevBn) throws Exception {
    return render(t, english, prevBn, null);
  }

  static String render(String t, Collection<?> english, String prevBn, String nextBn) throws Exception {
    return render(t, english, prevBn, nextBn, false);
  }

  static String render(String t, Collection<?> english, String prevBn, String nextBn, boolean clauseInitial) throws Exception {
    String lo = t.toLowerCase(Locale.US);
    if (t.length() == 1) {
      char c = t.charAt(0);
      if (c >= 'A' && c <= 'Z' && c != 'A' && c != 'I' && c != 'O' && c != 'E' && c != 'U') return LETTER[c - 'A'];
      String v = GboardRamblerSegmentLock.singleVowel(t);
      return v != null ? v : t;
    }
    if (t.equals(t.toUpperCase(Locale.US)) && !lo.equals(t) && t.length() <= 5
        && !bnWord(lo) && !GboardRamblerLoanSpell.isNonAcronymAllCapsShort(lo)) {
      String r0 = GboardRamblerTier1.get(lo);
      if (r0 != null) return r0;
      boolean vowel = false;
      for (int k = 0; k < t.length(); k++) if ("AEIOU".indexOf(t.charAt(k)) >= 0) vowel = true;
      if (!(vowel && t.length() >= 4)) {           // PDF, USA, ATM: spell the letters
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < t.length(); k++) {
          char c = t.charAt(k);
          if (c < 'A' || c > 'Z') return t;
          sb.append(LETTER[c - 'A']);
        }
        return sb.toString();
      }
      String v = GboardRamblerSegmentLock.convertLoan(lo, lo);  // NASA: read as a word
      return v != null && wellFormed(v) ? v : t;
    }
    if ("ta".equals(lo) && isDemonstrativeTa(prevBn, nextBn, clauseInitial)) {
      return "\u09a4\u09be";
    }
    String exc = GboardRamblerScriptFix.EXCEPTIONS.get(lo);
    if (exc != null) return exc;
    String cur = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
    if (cur != null) return cur;
    String ovr = GboardRamblerLoanSpell.OVERRIDE.get(lo);
    if (ovr != null) return ovr;
    String r = GboardRamblerTier1.get(lo);
    if (r != null) return r;
    if (RETRO.contains(lo)) {
      String collBn = GboardRamblerScriptFix.COLLISION_BANGLA.get(lo);
      if (collBn != null) return collBn;
      String bng = GboardRamblerLoanSpell.banglish(lo);
      if (bng != null) return bng;
    }
    String a, b;
    boolean bn = BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo) || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo);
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
    if (a != null) return repair(a);
    if (b != null) return repair(b);
    return t;
  }

  private static boolean isDemonstrativeTa(String prevBn, String nextBn, boolean clauseInitial) {
    if (nextBn == null || nextBn.isEmpty()) {
      return false;
    }
    boolean demoNext = "না".equals(nextBn) || "ঠিক".equals(nextBn)
        || "কিন্তু".equals(nextBn) || "হলে".equals(nextBn)
        || "হয়".equals(nextBn) || "হবে".equals(nextBn)
        || "হলো".equals(nextBn) || "জানি".equals(nextBn)
        || "জানে".equals(nextBn) || "জানো".equals(nextBn)
        || "নয়".equals(nextBn) || "ছাড়া".equals(nextBn);
    if (!demoNext) {
      return false;
    }
    if (clauseInitial) {
      return true;
    }
    if (prevBn == null || prevBn.isEmpty()) {
      return false;
    }
    return "আমি".equals(prevBn) || "তুমি".equals(prevBn) || "আপনি".equals(prevBn)
        || "সে".equals(prevBn) || "তিনি".equals(prevBn) || "আমরা".equals(prevBn)
        || "তোমরা".equals(prevBn) || "আপনারা".equals(prevBn) || "তারা".equals(prevBn)
        || "ও".equals(prevBn) || "ওরা".equals(prevBn) || "কেউ".equals(prevBn)
        || "সবাই".equals(prevBn) || "কিন্তু".equals(prevBn) || "তবে".equals(prevBn)
        || "যদি".equals(prevBn) || "আর".equals(prevBn) || "এবং".equals(prevBn)
        || "তবু".equals(prevBn) || "তবুও".equals(prevBn) || "যে".equals(prevBn)
        || "কারণ".equals(prevBn) || "তাই".equals(prevBn);
  }

  static boolean bnWord(String lo) {
    return BN_GRAM.contains(lo) || CONTEXT.contains(lo) || BN_CONTENT.contains(lo) || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo)
        || BN_SUFFIX.matcher(lo).matches() || BN_DIGRAPH.matcher(lo).find();
  }

  static boolean sign(char c) { return (c >= '\u09be' && c <= '\u09cc') || c == '\u09d7'; }
  static boolean base(char c) { return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc'; }

  static boolean wellFormed(String w) {
    for (int k = 0; k < w.length(); k++) if (sign(w.charAt(k)) && (k == 0 || !base(w.charAt(k - 1)))) return false;
    return true;
  }

  /** A vowel sign with no consonant before it becomes the independent vowel. */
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
