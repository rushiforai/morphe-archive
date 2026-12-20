package com.akshaykadam.pixelboard.extension.rambler;

import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.CountDownLatch;

/** English loanword spelling for Bangla voice dictation output only (WP-E); async table load with overrides fallback. */
final class GboardRamblerLoanSpell {
  private GboardRamblerLoanSpell() {}
  static volatile boolean ENABLED_VOICE = true;
  static volatile int diagFailures, diagHits, diagColdMiss, diagNorm, diagRepairs;
  static final CountDownLatch READY = new CountDownLatch(1);
  static volatile long loadMs = -1;
  private static volatile int loggedColdMiss;
  private static volatile HashMap<String, String> table;
  private static volatile HashSet<String> bangla;
  private static volatile boolean loading;
  static final ThreadLocal<Boolean> IN_VOICE = new ThreadLocal<>();
  static final HashSet<String> BRAND = new HashSet<>(Arrays.asList("whatsapp", "facebook", "youtube", "instagram", "iphone", "netflix"));
  static final HashMap<String, String> OVERRIDE = map(
      "tomorrow", "\u099f\u09c1\u09ae\u09b0\u09cb", "password", "\u09aa\u09be\u09b8\u0993\u09af\u09bc\u09be\u09b0\u09cd\u09a1", "whatsapp", "\u09b9\u09cb\u09af\u09bc\u09be\u099f\u09b8\u0985\u09cd\u09af\u09be\u09aa", "message", "\u09ae\u09c7\u09b8\u09c7\u099c", "minute", "\u09ae\u09bf\u09a8\u09bf\u099f", "minutes", "\u09ae\u09bf\u09a8\u09bf\u099f", "account", "\u0985\u09cd\u09af\u09be\u0995\u09be\u0989\u09a8\u09cd\u099f", "email", "\u0987\u09ae\u09c7\u0987\u09b2", "schedule", "\u09b6\u09bf\u09a1\u09bf\u0989\u09b2", "doctor", "\u09a1\u0995\u09cd\u099f\u09b0", "airport", "\u098f\u09af\u09bc\u09be\u09b0\u09aa\u09cb\u09b0\u09cd\u099f", "chocolate", "\u099a\u0995\u09b2\u09c7\u099f",
      "interesting", "\u0987\u09a8\u09cd\u099f\u09be\u09b0\u09c7\u09b8\u09cd\u099f\u09bf\u0982", "because", "\u09ac\u09bf\u0995\u099c", "always", "\u0985\u09b2\u0993\u09af\u09bc\u09c7\u099c", "important", "\u0987\u09ae\u09cd\u09aa\u09b0\u09cd\u099f\u09cd\u09af\u09be\u09a8\u09cd\u099f", "question", "\u0995\u09cb\u09af\u09bc\u09c7\u09b6\u09cd\u099a\u09c7\u09a8", "wait", "\u0993\u09af\u09bc\u09c7\u099f", "week", "\u0989\u0987\u0995", "call", "\u0995\u09b2", "letter", "\u09b2\u09c7\u099f\u09be\u09b0", "website", "\u0993\u09af\u09bc\u09c7\u09ac\u09b8\u09be\u0987\u099f", "problem", "\u09aa\u09cd\u09b0\u09ac\u09b2\u09c7\u09ae", "project", "\u09aa\u09cd\u09b0\u099c\u09c7\u0995\u09cd\u099f",
      "office", "\u0985\u09ab\u09bf\u09b8", "meeting", "\u09ae\u09bf\u099f\u09bf\u0982", "okay", "\u0993\u0995\u09c7", "ok", "\u0993\u0995\u09c7", "phone", "\u09ab\u09cb\u09a8", "video", "\u09ad\u09bf\u09a1\u09bf\u0993", "photo", "\u09ab\u099f\u09cb", "bus", "\u09ac\u09be\u09b8", "car", "\u0995\u09be\u09b0", "file", "\u09ab\u09be\u0987\u09b2", "app", "\u0985\u09cd\u09af\u09be\u09aa", "apps", "\u0985\u09cd\u09af\u09be\u09aa\u09b8",
      "online", "\u0985\u09a8\u09b2\u09be\u0987\u09a8", "offline", "\u0985\u09ab\u09b2\u09be\u0987\u09a8", "facebook", "\u09ab\u09c7\u09b8\u09ac\u09c1\u0995", "youtube", "\u0987\u0989\u099f\u09bf\u0989\u09ac", "google", "\u0997\u09c1\u0997\u09b2", "instagram", "\u0987\u09a8\u09b8\u09cd\u099f\u09be\u0997\u09cd\u09b0\u09be\u09ae", "university", "\u0987\u0989\u09a8\u09bf\u09ad\u09be\u09b0\u09cd\u09b8\u09bf\u099f\u09bf", "class", "\u0995\u09cd\u09b2\u09be\u09b8", "exam", "\u098f\u0995\u09cd\u09b8\u09be\u09ae", "sorry", "\u09b8\u09b0\u09bf", "thanks", "\u09a5\u09cd\u09af\u09be\u0982\u0995\u09b8", "thank", "\u09a5\u09cd\u09af\u09be\u0982\u0995",
      "please", "\u09aa\u09cd\u09b2\u09bf\u099c", "really", "\u09b0\u09bf\u09af\u09bc\u09c7\u09b2\u09bf", "actually", "\u0985\u09cd\u09af\u09be\u0995\u099a\u09c1\u09af\u09bc\u09be\u09b2\u09bf", "already", "\u0985\u09b2\u09b0\u09c7\u09a1\u09bf", "anyway", "\u098f\u09a8\u09bf\u0993\u09af\u09bc\u09c7", "weekend", "\u0989\u0987\u0995\u09c7\u09a8\u09cd\u09a1", "water", "\u0993\u09af\u09bc\u09be\u099f\u09be\u09b0", "work", "\u0993\u09af\u09bc\u09be\u09b0\u09cd\u0995", "laptop", "\u09b2\u09cd\u09af\u09be\u09aa\u099f\u09aa", "charge", "\u099a\u09be\u09b0\u09cd\u099c", "battery", "\u09ac\u09cd\u09af\u09be\u099f\u09be\u09b0\u09bf", "internet", "\u0987\u09a8\u09cd\u099f\u09be\u09b0\u09a8\u09c7\u099f",
      "report", "\u09b0\u09bf\u09aa\u09cb\u09b0\u09cd\u099f", "friday", "\u09ab\u09cd\u09b0\u09be\u0987\u09a1\u09c7", "monday", "\u09ae\u09be\u09a8\u09a1\u09c7", "tuesday", "\u099f\u09bf\u0989\u099c\u09a1\u09c7", "wednesday", "\u0993\u09af\u09bc\u09c7\u09a1\u09a8\u09c7\u09b8\u09a1\u09c7", "thursday", "\u09a5\u09be\u09b0\u09cd\u09b8\u09a1\u09c7", "saturday", "\u09b8\u09cd\u09af\u09be\u099f\u09be\u09b0\u09a1\u09c7", "sunday", "\u09b8\u09be\u09a8\u09a1\u09c7", "today", "\u099f\u09c1\u09a1\u09c7", "birthday", "\u09ac\u09be\u09b0\u09cd\u09a5\u09a1\u09c7", "holiday", "\u09b9\u09b2\u09bf\u09a1\u09c7", "delay", "\u09a1\u09bf\u09b2\u09c7",
      "appointment", "\u0985\u09cd\u09af\u09be\u09aa\u09af\u09bc\u09c7\u09a8\u09cd\u099f\u09ae\u09c7\u09a8\u09cd\u099f", "emergency", "\u0987\u09ae\u09be\u09b0\u09cd\u099c\u09c7\u09a8\u09cd\u09b8\u09bf", "join", "\u099c\u09af\u09bc\u09c7\u09a8", "restaurant", "\u09b0\u09c7\u09b8\u09cd\u099f\u09c1\u09b0\u09c7\u09a8\u09cd\u099f", "table", "\u099f\u09c7\u09ac\u09bf\u09b2", "camera", "\u0995\u09cd\u09af\u09be\u09ae\u09c7\u09b0\u09be", "angry", "\u0985\u09cd\u09af\u09be\u0982\u09b0\u09bf", "month", "\u09ae\u09be\u09a8\u09cd\u09a5", "tonight", "\u099f\u09c1\u09a8\u09be\u0987\u099f", "change", "\u099a\u09c7\u099e\u09cd\u099c", "busy", "\u09ac\u09bf\u099c\u09bf", "next", "\u09a8\u09c7\u0995\u09cd\u09b8\u099f",
      "january", "\u099c\u09be\u09a8\u09c1\u09af\u09bc\u09be\u09b0\u09bf", "february", "\u09ab\u09c7\u09ac\u09cd\u09b0\u09c1\u09af\u09bc\u09be\u09b0\u09bf", "march", "\u09ae\u09be\u09b0\u09cd\u099a", "april", "\u098f\u09aa\u09cd\u09b0\u09bf\u09b2", "may", "\u09ae\u09c7", "june", "\u099c\u09c1\u09a8", "july", "\u099c\u09c1\u09b2\u09be\u0987", "august", "\u0986\u0997\u09b8\u09cd\u099f", "september", "\u09b8\u09c7\u09aa\u09cd\u099f\u09c7\u09ae\u09cd\u09ac\u09b0", "october", "\u0985\u0995\u09cd\u099f\u09cb\u09ac\u09b0", "november", "\u09a8\u09ad\u09c7\u09ae\u09cd\u09ac\u09b0", "december", "\u09a1\u09bf\u09b8\u09c7\u09ae\u09cd\u09ac\u09b0",
      "retweet", "\u09b0\u09bf\u099f\u09c1\u0987\u099f", "tweet", "\u099f\u09c1\u0987\u099f", "netflix", "\u09a8\u09c7\u099f\u09ab\u09cd\u09b2\u09bf\u0995\u09cd\u09b8", "iphone", "\u0986\u0987\u09ab\u09cb\u09a8", "the", "\u09a6\u09cd\u09af", "and", "\u0985\u09cd\u09af\u09be\u09a8\u09cd\u09a1", "of", "\u0985\u09ab", "from", "\u09ab\u09cd\u09b0\u09ae", "your", "\u0987\u09af\u09bc\u09cb\u09b0", "about", "\u0985\u09cd\u09af\u09be\u09ac\u09be\u0989\u099f", "with", "\u0989\u0987\u09a5", "what", "\u09b9\u09cb\u09af\u09bc\u09be\u099f",
      "there", "\u09a6\u09c7\u09af\u09bc\u09be\u09b0", "their", "\u09a6\u09c7\u09af\u09bc\u09be\u09b0", "where", "\u09b9\u09cb\u09af\u09bc\u09cd\u09af\u09be\u09b0", "when", "\u09b9\u09cb\u09af\u09bc\u09c7\u09a8", "which", "\u09b9\u09c1\u0987\u099a", "samsung", "\u09b8\u09cd\u09af\u09be\u09ae\u09b8\u09be\u0982", "uber", "\u0989\u09ac\u09be\u09b0", "read", "\u09b0\u09bf\u09a1", "lead", "\u09b2\u09bf\u09a1", "close", "\u0995\u09cd\u09b2\u09cb\u099c", "use", "\u0987\u0989\u099c", "wind", "\u0989\u0987\u09a8\u09cd\u09a1",
      "tear", "\u099f\u09bf\u09af\u09bc\u09be\u09b0", "wound", "\u0989\u09a8\u09cd\u09a1", "live", "\u09b2\u09be\u0987\u09ad", "record", "\u09b0\u09c7\u0995\u09b0\u09cd\u09a1", "present", "\u09aa\u09cd\u09b0\u09c7\u099c\u09c7\u09a8\u09cd\u099f", "object", "\u0985\u09ac\u099c\u09c7\u0995\u09cd\u099f", "released", "\u09b0\u09bf\u09b2\u09bf\u099c\u09a1", "details", "\u09a1\u09bf\u099f\u09c7\u0987\u09b2\u09b8", "tired", "\u099f\u09be\u09af\u09bc\u09be\u09b0\u09cd\u09a1", "going", "\u0997\u09cb\u09af\u09bc\u09bf\u0982", "hmm", "\u09b9\u09c1\u09ae", "here", "\u09b9\u09bf\u09af\u09bc\u09be\u09b0",
      "hear", "\u09b9\u09bf\u09af\u09bc\u09be\u09b0", "mail", "\u09ae\u09c7\u0987\u09b2", "bangladesh", "\u09ac\u09be\u0982\u09b2\u09be\u09a6\u09c7\u09b6", "keyboard", "\u0995\u09c0\u09ac\u09cb\u09b0\u09cd\u09a1", "number", "\u09a8\u09be\u09ae\u09cd\u09ac\u09be\u09b0", "degree", "\u09a1\u09bf\u0997\u09cd\u09b0\u09bf", "corporation", "\u0995\u09b0\u09cd\u09aa\u09cb\u09b0\u09c7\u09b6\u09a8", "prairie", "\u09aa\u09cd\u09b0\u09c7\u0987\u09b0\u09bf", "maryland", "\u09ae\u09c7\u09b0\u09bf\u09b2\u09cd\u09af\u09be\u09a8\u09cd\u09a1", "manila", "\u09ae\u09cd\u09af\u09be\u09a8\u09bf\u09b2\u09be", "tower", "\u099f\u09be\u0993\u09af\u09bc\u09be\u09b0", "caffeine", "\u0995\u09cd\u09af\u09be\u09ab\u09c7\u0987\u09a8",
      "ninja", "\u09a8\u09bf\u09a8\u099c\u09be", "admiral", "\u0985\u09cd\u09af\u09be\u09a1\u09ae\u09bf\u09b0\u09be\u09b2", "television", "\u099f\u09c7\u09b2\u09bf\u09ad\u09bf\u09b6\u09a8", "berlin", "\u09ac\u09be\u09b0\u09cd\u09b2\u09bf\u09a8", "license", "\u09b2\u09be\u0987\u09b8\u09c7\u09a8\u09cd\u09b8", "england", "\u0987\u0982\u09b2\u09cd\u09af\u09be\u09a8\u09cd\u09a1", "rabbi", "\u09b0\u09ac\u09cd\u09ac\u09bf", "delaware", "\u09a1\u09c7\u09b2\u09be\u0993\u09af\u09bc\u09cd\u09af\u09be\u09b0", "hydrogen", "\u09b9\u09be\u0987\u09a1\u09cd\u09b0\u09cb\u099c\u09c7\u09a8", "cairo", "\u0995\u09be\u09af\u09bc\u09b0\u09cb", "database", "\u09a1\u09c7\u099f\u09be\u09ac\u09c7\u099c", "somalia", "\u09b8\u09cb\u09ae\u09be\u09b2\u09bf\u09af\u09bc\u09be",
      "chancellor", "\u099a\u09cd\u09af\u09be\u09a8\u09cd\u09b8\u09c7\u09b2\u09b0", "company", "\u0995\u09cb\u09ae\u09cd\u09aa\u09be\u09a8\u09bf", "carbon", "\u0995\u09be\u09b0\u09cd\u09ac\u09a8", "hardware", "\u09b9\u09be\u09b0\u09cd\u09a1\u0993\u09af\u09bc\u09cd\u09af\u09be\u09b0", "sudan", "\u09b8\u09c1\u09a6\u09be\u09a8", "concrete", "\u0995\u0982\u0995\u09cd\u09b0\u09bf\u099f");

  static HashMap<String, String> map(String... a) {
    HashMap<String, String> m = new HashMap<>(a.length);
    for (int i = 0; i + 1 < a.length; i += 2) m.put(a[i], a[i + 1]);
    return m;
  }

  static void preload() {
    try {
      if (table != null || loading) return;
      synchronized (GboardRamblerLoanSpell.class) { if (table != null || loading) return; loading = true; }
      try { Thread t = new Thread(GboardRamblerLoanSpell::loadNow, "rambler-loan"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start(); }
      catch (Throwable e) { diagFailures++; synchronized (GboardRamblerLoanSpell.class) { loading = false; } READY.countDown(); }
    } catch (Throwable e) { diagFailures++; }
  }

  static void loadNow() {
    long t0 = System.nanoTime();
    try {
      HashMap<String, String> m = new HashMap<>(24000);
      for (String c : GboardRamblerLoanTable.chunks()) {
        for (int p = 0, n = c.length(); p < n; ) {
          int tab = c.indexOf('\t', p), nl = c.indexOf('\n', p);
          if (tab < 0 || nl < 0 || tab > nl) break;
          m.put(c.substring(p, tab), c.substring(tab + 1, nl)); p = nl + 1;
        }
      }
      table = m; loadMs = (System.nanoTime() - t0) / 1000000L;
    } catch (Throwable e) { diagFailures++; table = new HashMap<>(); } finally { READY.countDown(); }
  }

  static HashSet<String> banglaWords() {
    if (bangla != null) return bangla;
    HashSet<String> s = new HashSet<>();
    try {
      for (Collection<?> col : Arrays.asList(GboardRamblerSentenceLang.BN_GRAM, GboardRamblerSentenceLang.CONTEXT,
          GboardRamblerSentenceLang.COLLISION, GboardRamblerSentenceLang.BN_CONTENT, GboardRamblerSentenceLang.DEMOTION_EXEMPT,
          GboardRamblerSentenceLang.RETRO, GboardRamblerSentenceLang.H.BANGLA_FUNC, GboardRamblerSentenceLang.H.PROTECT_BN)) addAll(s, col);
    } catch (Throwable e) { diagFailures++; return null; }
    return bangla = s;
  }

  static void addAll(HashSet<String> s, Collection<?> c) { for (Object o : c) s.add(String.valueOf(o).toLowerCase(Locale.US)); }
  static void enterVoice() { try { IN_VOICE.set(Boolean.TRUE); preload(); } catch (Throwable e) { diagFailures++; } }
  static void exitVoice() {
    try { IN_VOICE.remove(); } catch (Throwable e) { diagFailures++; }
    try { int c = diagColdMiss; if (c != loggedColdMiss) { loggedColdMiss = c; GboardRamblerScriptFix.addDiag("wpe cold-miss total=" + c + " table=" + (table != null) + " loadMs=" + loadMs + " failures=" + diagFailures); } }
    catch (Throwable e) { diagFailures++; }
  }

  static String voice2(String disp, String lo) {
    if (!inVoice()) return null;
    try {
      if (disp != null && disp.length() >= 2 && disp.length() <= 5 && disp.equals(disp.toUpperCase(Locale.US))) {
        String low = disp.toLowerCase(Locale.US);
        if (!low.equals(disp) && !GboardRamblerSentenceLang.bnWord(low)) {
          String t1 = GboardRamblerTier1.get(low);
          if (t1 != null) return t1;
          boolean vowel = false;
          for (int k = 0; k < disp.length(); k++) if ("AEIOU".indexOf(disp.charAt(k)) >= 0) vowel = true;
          if (!(vowel && disp.length() >= 4)) {
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < disp.length(); k++) { char c = disp.charAt(k); if (c < 'A' || c > 'Z') return voice(lo); sb.append(GboardRamblerSentenceLang.LETTER[c - 'A']); }
            diagHits++; return sb.toString();
          }
        }
      }
    } catch (Throwable e) { diagFailures++; }
    return voice(lo);
  }

  static String voice(String lo) { return inVoice() ? spell(lo) : null; }
  static String tier1(String k, String r) { if (r == null || !inVoice()) return r; try { String o = OVERRIDE.get(k); if (o != null) return o; } catch (Throwable e) { diagFailures++; } return r; }
  static String exitText(String in, String out) { return nfc(in, hashtags(in, out)); }

  static String nfc(String in, String out) {
    try {
      if (out == null || !hasBn(out) || Normalizer.isNormalized(out, Normalizer.Form.NFC)) return out;
      HashSet<String> keep = new HashSet<>();
      if (in != null) for (String t : in.split("\\s+")) if (hasBn(t)) keep.add(t);
      StringBuilder sb = new StringBuilder(out.length() + 8);
      for (int i = 0, n = out.length(), j; i < n; i = j) {
        j = i;
        if (Character.isWhitespace(out.charAt(i))) { while (j < n && Character.isWhitespace(out.charAt(j))) j++; sb.append(out, i, j); continue; }
        while (j < n && !Character.isWhitespace(out.charAt(j))) j++;
        String t = out.substring(i, j);
        if (!keep.contains(t) && !Normalizer.isNormalized(t, Normalizer.Form.NFC)) { t = Normalizer.normalize(t, Normalizer.Form.NFC); diagNorm++; }
        sb.append(t);
      }
      return sb.toString();
    } catch (Throwable e) { diagFailures++; return out; }
  }

  static String hashtags(String in, String out) { return tags(in, tags(in, out, '#'), '@'); }

  static String tags(String in, String out, char mark) {
    try {
      if (in == null || out == null || in.indexOf(mark) < 0) return out;
      ArrayList<String> tags = new ArrayList<>();
      for (int i = 0; i < in.length(); i++) {
        if (in.charAt(i) != mark) continue;
        char p = i > 0 ? in.charAt(i - 1) : ' ';
        boolean att = isTagChar(p) || isBn(p), lat = false; int j = i + 1;
        while (j < in.length()) {
          char c = in.charAt(j);
          if (isAsciiAlpha(c)) lat = true;
          else if (!((c >= '0' && c <= '9') || c == '_' || (mark == '@' && c == '.' && j + 1 < in.length() && isTagChar(in.charAt(j + 1))))) break;
          j++;
        }
        tags.add(lat && !att ? in.substring(i + 1, j) : null);
      }
      int n = 0; for (int i = 0; i < out.length(); i++) if (out.charAt(i) == mark) n++;
      if (n != tags.size()) return out;
      StringBuilder sb = new StringBuilder(out.length() + 16);
      for (int k = 0, i = 0; i < out.length(); ) {
        char c = out.charAt(i++); sb.append(c);
        if (c != mark) continue;
        String t = tags.get(k++); if (t == null) continue;
        int j = i;
        while (j < out.length()) { char d = out.charAt(j); if (isBn(d) || isTagChar(d) || d == '\u200c' || d == '\u200d' || (mark == '@' && d == '.' && j + 1 < out.length() && (isTagChar(out.charAt(j + 1)) || isBn(out.charAt(j + 1))))) j++; else break; }
        sb.append(t); i = j;
      }
      return sb.toString();
    } catch (Throwable e) { diagFailures++; return out; }
  }

  private static boolean isBn(char c) { return c >= '\u0980' && c <= '\u09ff'; }
  private static boolean hasBn(String s) { for (int i = 0; i < s.length(); i++) if (isBn(s.charAt(i))) return true; return false; }
  private static boolean isAsciiAlpha(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
  static boolean isTagChar(char d) { return isAsciiAlpha(d) || (d >= '0' && d <= '9') || d == '_'; }
  static boolean inVoice() { try { return ENABLED_VOICE && IN_VOICE.get() == Boolean.TRUE; } catch (Throwable e) { return false; } }

  static String token(String disp, String lo) {
    boolean v = inVoice();
    if (v) { try { String k = lo == null ? null : lo.toLowerCase(Locale.US); if (k != null && BRAND.contains(k)) { String r = OVERRIDE.get(k); if (r != null) { diagHits++; return r; } } } catch (Throwable e) { diagFailures++; } }
    String r = GboardRamblerScriptFix.convertTokenOrig(disp, lo);
    if (!v || r == null) return r;
    try {
      if (!GboardRamblerSentenceLang.wellFormed(r)) {
        String f = glide(r); if (!GboardRamblerSentenceLang.wellFormed(f)) f = GboardRamblerSentenceLang.repair(f);
        if (GboardRamblerSentenceLang.wellFormed(f)) { diagRepairs++; return f; }
      }
    } catch (Throwable e) { diagFailures++; }
    return r;
  }

  static String glide(String w) {
    StringBuilder o = new StringBuilder(w.length() + 4);
    for (int k = 0; k < w.length(); k++) { char c = w.charAt(k); o.append(c); if ((c == '\u0993' || c == '\u0987') && k + 1 < w.length() && GboardRamblerSentenceLang.sign(w.charAt(k + 1))) o.append('\u09df'); }
    return o.toString();
  }

  static String spell(String lo) {
    try {
      if (lo == null || lo.length() < 2 || lo.indexOf('\'') >= 0) return null;
      for (int i = 0; i < lo.length(); i++) if (lo.charAt(i) < 'a' || lo.charAt(i) > 'z') return null;
      HashSet<String> bn = banglaWords();
      if (bn == null || bn.contains(lo)) return null;
      String r = OVERRIDE.get(lo);
      if (r == null) { HashMap<String, String> t = table; if (t == null) { preload(); diagColdMiss++; return null; } r = t.get(lo); }
      if (r == null || !GboardRamblerSentenceLang.wellFormed(r)) return null;
      diagHits++; return r;
    } catch (Throwable e) { diagFailures++; return null; }
  }
}
