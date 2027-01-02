package org.classicbudget.patch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * "Naucz z powiadomienia": builds one recognition rule from a notification example and the parts the user marked
 * (amount, payee, optionally account). The rule uses only the literal templates of AlertProfile version 1: the
 * constant text around each marked value becomes the template. Where the text before a value changes between
 * notifications (a date, a card number) or another marked value stands next to it, the template skips it with
 * {rest} and keeps only the constant label or separator ("{rest} Kwota:", " w "). The result is checked by reading
 * the example with the new rule, exactly as the listener would.
 */
final class AlertLearn {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private AlertLearn() { }

    /** A marked part of the example body: offsets into the cleaned body text. */
    static final class Pick {
        int start, end;

        Pick(int start, int end) {
            this.start = Math.min(start, end);
            this.end = Math.max(start, end);
        }
    }

    static final class Learned {
        JSONObject rule;
        AlertProfile.Hit hit;
    }

    private static final class Line {
        int index, from;
        String text;
    }

    /**
     * @param title    the notification title (cleaned); used as the payee when {@code payee} is null
     * @param anyTitle the title changes between notifications (e.g. it is the shop name): the rule matches any title
     * @param body     the cleaned example text
     * @param bodyKind which Android field the example came from ("any" for pasted text)
     */
    static Learned learn(String title, boolean anyTitle, String body, String bodyKind, Pick amount, Pick payee, Pick account,
                         boolean income) throws JSONException {
        if (amount == null || amount.end <= amount.start) throw new JSONException(tr("Mark the amount in the notification text.", "Zaznacz kwotę w treści powiadomienia."));
        amount = withUnit(body, withGroups(body, amount));
        String raw = body.substring(amount.start, amount.end).trim();
        String unit = unit(raw);
        if (unit.isEmpty()) throw new JSONException(tr("The amount has no currency next to it (e.g. “$” or “USD”). Mark the amount together with its currency.", "Przy kwocie nie ma waluty (np. „PLN” lub „zł”). Zaznacz kwotę razem z walutą."));
        String code = currency(unit);
        // A long press selects one word: "BIEDRONKA" of "BIEDRONKA 123", "1234" of "00..1234". The value runs to the
        // end of its line unless another marked value follows; an account also takes its mask and leading digits.
        if (account != null) account = withMask(body, toLineEnd(body, account, amount, payee));
        if (payee != null) payee = toLineEnd(body, payee, amount, account);
        List<Pick> all = new ArrayList<>();
        all.add(amount);
        if (payee != null) all.add(payee);
        if (account != null) all.add(account);
        JSONObject rule = new JSONObject();
        rule.put("title", anyTitle ? "*" : title.trim());
        rule.put("body", bodyKind);
        rule.put("direction", income ? "in" : "out");
        rule.put("currency", code);
        if (!code.equals(unit) && !unit.equalsIgnoreCase("zł") && !unit.equals("€") && !unit.equals("$")) rule.put("symbol", unit);
        rule.put("amount", template(body, amount, all, true));
        String sign = raw.replace('−', '-');
        rule.put("sign", sign.startsWith("-") || sign.contains(" -") ? "negative" : sign.startsWith("+") ? "positive" : "unsigned");
        rule.put("payee", payee == null ? "@title" : template(body, payee, all));
        String marked = null;
        if (account != null) {
            marked = body.substring(account.start, account.end).trim();
            if ("?".equals(AlertProfile.maskedAccount(marked))) {
                throw new JSONException(tr("The account must look like the end of a number, e.g. “..1234”. Leave it empty if the notification does not show it.", "Konto musi wyglądać jak końcówka numeru, np. „..1234”. Zostaw je puste, jeśli powiadomienie go nie podaje."));
            }
            rule.put("account", template(body, account, all));
        }
        if (anyTitle && rule.getString("amount").startsWith(AlertProfile.SLOT)) {
            throw new JSONException(tr("With any title, the amount needs fixed text before it on its line. Tick “The title is always the same”.", "Przy dowolnym tytule kwota musi mieć stały opis przed sobą w swoim wierszu. Zaznacz „Tytuł jest zawsze taki sam”."));
        }
        JSONObject profile = new JSONObject().put("version", 1).put("name", "test").put("package", "a.b")
            .put("rules", new JSONArray().put(rule));
        AlertProfile check = new AlertProfile(profile.toString());
        String[] bodies = {"", "", "", ""};
        if ("any".equals(bodyKind)) bodies[0] = body;
        else bodies[java.util.Arrays.asList(AlertProfile.BODIES).indexOf(bodyKind) - 1] = body;
        AlertProfile.Hit hit = check.read(new String[] {title}, bodies);
        if (hit == null) throw new JSONException(tr("A pattern cannot be built from this layout automatically. Open the rule and adjust it by hand.", "Z tego układu nie da się zbudować wzoru automatycznie. Otwórz regułę i popraw ją ręcznie."));
        String expected = AlertMoney.read(raw, rule);
        if (expected == null || !expected.equals(hit.amount)) {
            throw new JSONException(tr("The pattern reads another amount (", "Wzór odczytuje inną kwotę (") + hit.amount + tr("). Mark the amount more precisely.", "). Zaznacz kwotę dokładniej."));
        }
        if (payee != null && !hit.payee.equalsIgnoreCase(body.substring(payee.start, payee.end).trim())) {
            throw new JSONException(tr("The pattern reads another payee (“", "Wzór odczytuje innego płatnika („") + hit.payee + tr("”). Mark the payee more precisely.", "”). Zaznacz płatnika dokładniej."));
        }
        if (marked != null && !hit.account.equals(AlertProfile.maskedAccount(marked))) {
            throw new JSONException(tr("The pattern reads another account (“", "Wzór odczytuje inne konto („") + hit.account + tr("”). Mark the account more precisely.", "”). Zaznacz konto dokładniej."));
        }
        rule.put(AlertProfile.EXAMPLE, mask(body, amount, payee, account, rule));
        Learned out = new Learned();
        out.rule = rule;
        out.hit = hit;
        return out;
    }

    /** What the wizard marks by itself before the user touches the text; an entry is null when nothing certain was found. */
    static final class Guess {
        Pick amount, payee, account;
        boolean income;
    }

    private static final java.util.regex.Pattern NUMBER = java.util.regex.Pattern.compile("[0-9]+(?:[ .,][0-9]{3})*(?:[.,][0-9]{2})?(?![0-9])");
    private static final java.util.regex.Pattern BALANCE = java.util.regex.Pattern.compile(
        "saldo|stan konta|stan rachunku|dostępne|pozostało|limit|balance|available|remaining",
        java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.UNICODE_CASE);
    private static final java.util.regex.Pattern PARTY = java.util.regex.Pattern.compile(
        "(?m)^[ ]*(?:nadawca|odbiorca|lokalizacja|miejsce|sklep|kontrahent|zleceniodawca|merchant|payee|sender|recipient|store|shop|from|to):[ ]*(\\S[^\n]*)$",
        java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.UNICODE_CASE);
    private static final java.util.regex.Pattern ENDING = java.util.regex.Pattern.compile("(?<![0-9])(?:[0-9]{2})?(?:\\.{2,}|…|•+|\\*+) ?[0-9]{4}(?![0-9])");

    /**
     * Proposes the amount (the first number with a currency on a line that is not a balance), the payee (after a label
     * such as "Nadawca:") and the account (a masked number), and the direction from the sign of the amount. A proposal
     * that would not give a working rule is dropped, so whatever is shown as marked can be saved as it is.
     */
    static Guess guess(String title, String body, String bodyKind) {
        Guess g = new Guess();
        java.util.regex.Matcher n = NUMBER.matcher(body);
        while (g.amount == null && n.find()) {
            Line l = line(body, n.start());
            if (BALANCE.matcher(l.text).find()) continue;
            Pick p = withUnit(body, new Pick(n.start(), n.end()));
            String unit = unit(body.substring(p.start, p.end).trim());
            if (!isCurrency(unit)) continue;
            int s = p.start;
            if (s > l.from && "+-−".indexOf(body.charAt(s - 1)) >= 0) s--;
            g.amount = new Pick(s, p.end);
        }
        if (g.amount == null) return g;
        g.income = body.charAt(g.amount.start) == '+';
        java.util.regex.Matcher who = PARTY.matcher(body);
        while (g.payee == null && who.find()) {
            Pick p = new Pick(who.start(1), who.end(1));
            boolean account = ENDING.matcher(who.group(1)).find();
            if (!account && (p.end <= g.amount.start || p.start >= g.amount.end)) g.payee = p;
        }
        java.util.regex.Matcher end = ENDING.matcher(body);
        while (end.find()) {
            Pick p = new Pick(end.start(), end.end());
            if (p.start < g.amount.end && p.end > g.amount.start || g.payee != null && p.start < g.payee.end && p.end > g.payee.start) continue;
            // "Karta *1111 do konta 48..7777": the number called an account wins over the card.
            boolean named = body.substring(line(body, p.start).from, p.start).toLowerCase(Locale.ROOT).matches(".*(?:kont|rachun|account|acct)[^0-9]*");
            if (g.account == null || named) g.account = p;
            if (named) break;
        }
        if (works(title, body, bodyKind, g)) return g;
        Pick account = g.account;
        g.account = null;
        if (works(title, body, bodyKind, g)) return g;
        g.account = account;
        g.payee = null;
        if (works(title, body, bodyKind, g)) return g;
        g.account = null;
        if (!works(title, body, bodyKind, g)) g.amount = null;
        return g;
    }

    private static boolean works(String title, String body, String bodyKind, Guess g) {
        try {
            // Without a payee the title stands in for it here; the wizard still asks the user for one.
            learn(title.isEmpty() ? "-" : title, false, body, bodyKind, g.amount, g.payee, g.account, g.income);
            return true;
        } catch (JSONException | RuntimeException unusable) {
            return false;
        }
    }

    static final String HIDDEN = "▒▒▒";
    private static final java.util.regex.Pattern LINE_LABEL = java.util.regex.Pattern.compile("^[\\p{L}][\\p{L}\\p{M} -]{0,60}[:：]");
    private static final java.util.regex.Pattern WORD_LABEL = java.util.regex.Pattern.compile("[\\p{L}][\\p{L}\\p{M}.]*[:：]");

    /**
     * The example with nothing personal left: the constant text of the rule and the field labels stay; the amount
     * becomes 12,34 in its own format, the payee SKLEP, the account and other numbers zeros, any other text ▒▒▒.
     * The layout (lines, labels, separators) is what a catalog needs, and the rule still reads it.
     */
    static JSONArray mask(String body, Pick amount, Pick payee, Pick account, JSONObject rule) {
        char[] kind = new char[body.length()];
        fill(kind, amount, 'a');
        fill(kind, payee, 'p');
        fill(kind, account, 'c');
        String lower = body.toLowerCase(Locale.ROOT);
        for (String key : new String[] {"amount", "payee", "account"}) {
            String t = rule.optString(key);
            if (t.isEmpty() || t.equals("@title")) continue;
            for (String piece : t.replace(AlertProfile.REST, AlertProfile.SLOT).split(java.util.regex.Pattern.quote(AlertProfile.SLOT))) {
                String c = piece.trim().toLowerCase(Locale.ROOT);
                if (c.isEmpty()) continue;
                for (int at = lower.indexOf(c); at >= 0; at = lower.indexOf(c, at + 1)) {
                    int end = at + c.length();
                    boolean left = at == 0 || !Character.isLetterOrDigit(body.charAt(at - 1)) || !Character.isLetterOrDigit(c.charAt(0));
                    boolean right = end == body.length() || !Character.isLetterOrDigit(body.charAt(end))
                        || !Character.isLetterOrDigit(c.charAt(c.length() - 1));
                    boolean free = left && right;
                    for (int i = at; free && i < end; i++) if (kind[i] != 0 && kind[i] != 'k') free = false;
                    if (free) for (int i = at; i < end; i++) kind[i] = 'k';
                }
            }
        }
        int lineStart = 0;
        while (lineStart <= body.length()) {
            int lineEnd = body.indexOf('\n', lineStart);
            if (lineEnd < 0) lineEnd = body.length();
            java.util.regex.Matcher m = LINE_LABEL.matcher(body.substring(lineStart, lineEnd));
            if (m.find()) {
                boolean free = true;
                for (int i = lineStart; i < lineStart + m.end(); i++) if (kind[i] != 0 && kind[i] != 'k') free = false;
                if (free) for (int i = lineStart; i < lineStart + m.end(); i++) kind[i] = 'k';
            }
            lineStart = lineEnd + 1;
        }
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < body.length()) {
            char k = kind[i];
            if (body.charAt(i) == '\n') { out.append('\n'); i++; continue; }
            int j = i;
            while (j < body.length() && kind[j] == k && body.charAt(j) != '\n') j++;
            String part = body.substring(i, j);
            if (k == 'k') out.append(part);
            else if (k == 'a') out.append(fakeAmount(part));
            else if (k == 'p') out.append("SKLEP");
            else if (k == 'c') out.append(part.replaceAll("[0-9]", "0"));
            else out.append(hide(part));
            i = j;
        }
        JSONArray lines = new JSONArray();
        for (String line : out.toString().split("\n", -1)) {
            if (lines.length() == 20) break;
            lines.put(line.length() > 240 ? line.substring(0, 240) : line);
        }
        return lines;
    }

    private static void fill(char[] kind, Pick p, char k) {
        if (p == null) return;
        for (int i = p.start; i < p.end && i < kind.length; i++) kind[i] = k;
    }

    /** "41,91 PLN" → "12,34 PLN", "1 183.99 EUR" → "1 234.56 EUR": the format stays, the value does not. */
    private static String fakeAmount(String s) {
        StringBuilder b = new StringBuilder();
        int n = 0;
        for (char c : s.toCharArray()) b.append(Character.isDigit(c) ? (char) ('0' + (++n % 10)) : c);
        return b.toString();
    }

    /** Free text: labels such as "Data:" stay, words become ▒▒▒ (one mark for a run of words), digits zeros. */
    private static String hide(String s) {
        StringBuilder b = new StringBuilder();
        boolean hidden = false;
        int i = 0;
        while (i < s.length()) {
            if (s.charAt(i) == ' ') {
                int j = i;
                while (j < s.length() && s.charAt(j) == ' ') j++;
                int k = j;
                while (k < s.length() && s.charAt(k) != ' ') k++;
                // Spaces between two hidden words disappear with them.
                if (!(hidden && k > j && isHiddenWord(s.substring(j, k)))) b.append(s, i, j);
                i = j;
                continue;
            }
            int j = i;
            while (j < s.length() && s.charAt(j) != ' ') j++;
            String word = s.substring(i, j);
            if (WORD_LABEL.matcher(word).matches()) { b.append(word); hidden = false; }
            else if (isHiddenWord(word)) { if (!hidden) b.append(HIDDEN); hidden = true; }
            else { b.append(word.replaceAll("[0-9]", "0")); hidden = false; }
            i = j;
        }
        return b.toString();
    }

    private static boolean isHiddenWord(String word) {
        if (WORD_LABEL.matcher(word).matches()) return false;
        for (int i = 0; i < word.length(); i++) if (Character.isLetter(word.charAt(i))) return true;
        return false;
    }

    /**
     * The marked value extended to the end of its line, unless another marked value comes later on that line. It
     * stops before a comma when what follows holds digits ("carVertical, Vilnius, LT, 31.05.2026": the date is not
     * part of the payee), and a closing full stop is left out.
     */
    static Pick toLineEnd(String body, Pick p, Pick... others) {
        int lineEnd = body.indexOf('\n', p.end);
        if (lineEnd < 0) lineEnd = body.length();
        for (Pick o : others) if (o != null && o.start >= p.end && o.start < lineEnd) return p;
        int end = lineEnd;
        int comma = body.indexOf(", ", p.end);
        while (comma >= 0 && comma < lineEnd) {
            if (hasDigit(body.substring(comma, lineEnd))) { end = comma; break; }
            comma = body.indexOf(", ", comma + 1);
        }
        while (end > p.end && (Character.isWhitespace(body.charAt(end - 1)) || body.charAt(end - 1) == '.')) end--;
        return new Pick(p.start, Math.max(end, p.end));
    }

    /** "1234" of "00..1234" or "**1234": the mask and the digits before it belong to the account. */
    static Pick withMask(String body, Pick p) {
        int lineStart = body.lastIndexOf('\n', p.start - 1) + 1;
        int start = p.start;
        while (start > lineStart && "0123456789.•*… ".indexOf(body.charAt(start - 1)) >= 0) start--;
        while (start < p.start && body.charAt(start) == ' ') start++;
        String part = body.substring(start, p.start);
        return part.matches(".*[.•*…].*") ? new Pick(start, p.end) : p;
    }

    /** "910,00" of "2 910,00": a long press stops at the space that groups thousands. */
    static Pick withGroups(String body, Pick p) {
        int start = p.start, end = p.end;
        while (true) {
            int k = start - 1;
            if (k < 1 || body.charAt(k) != ' ' || !Character.isDigit(body.charAt(k - 1))) break;
            int run = k;
            while (run > 0 && Character.isDigit(body.charAt(run - 1))) run--;
            if (k - run > 3 || run > 0 && !Character.isWhitespace(body.charAt(run - 1)) && "+-−".indexOf(body.charAt(run - 1)) < 0) break;
            start = run;
        }
        // "2" of "2 910,00": the groups after it and the decimals belong to the amount.
        while (end + 1 < body.length() && body.charAt(end) == ' ' && Character.isDigit(body.charAt(end - 1))
               && !body.substring(start, end).matches(".*[.,]\\d+")) {
            int run = end + 1;
            while (run < body.length() && Character.isDigit(body.charAt(run))) run++;
            if (run - end - 1 != 3) break;
            end = run;
            if (end + 1 < body.length() && (body.charAt(end) == ',' || body.charAt(end) == '.') && Character.isDigit(body.charAt(end + 1))) {
                end++;
                while (end < body.length() && Character.isDigit(body.charAt(end))) end++;
            }
        }
        return new Pick(start, end);
    }

    /** A number marked without its currency: take the neighbouring currency ("41,91" → "41,91 PLN", "12.34" → "$12.34"). */
    static Pick withUnit(String body, Pick p) {
        String marked = body.substring(p.start, p.end);
        if (!unit(marked.trim()).isEmpty()) return p;
        int lineStart = body.lastIndexOf('\n', p.start - 1) + 1;
        int lineEnd = body.indexOf('\n', p.end);
        if (lineEnd < 0) lineEnd = body.length();
        // A symbol written right before the number: "$12.34", "-€5".
        int s = p.start;
        while (s > lineStart && "+-−".indexOf(body.charAt(s - 1)) >= 0) s--;
        if (s > lineStart && isSymbol(body.charAt(s - 1))) return new Pick(s - 1, p.end);
        int i = p.end;
        while (i < lineEnd && body.charAt(i) == ' ') i++;
        int j = i;
        while (j < lineEnd && !Character.isWhitespace(body.charAt(j)) && !Character.isDigit(body.charAt(j))) j++;
        String after = body.substring(i, j).replaceAll("[,.;:)]+$", "");
        if (isCurrency(after)) return new Pick(p.start, i + after.length());
        int k = p.start;
        while (k > lineStart && body.charAt(k - 1) == ' ') k--;
        int m = k;
        while (m > lineStart && !Character.isWhitespace(body.charAt(m - 1)) && !Character.isDigit(body.charAt(m - 1))) m--;
        if (m < k && isCurrency(body.substring(m, k).replaceAll("[-+−:]+$", ""))) return new Pick(m, p.end);
        return p;
    }

    private static boolean isSymbol(char c) {
        return "$€£¥₹₽₴₺₩₪₫฿₱".indexOf(c) >= 0;
    }

    private static boolean isCurrency(String word) {
        if (word.isEmpty()) return false;
        if (word.length() == 1) return isSymbol(word.charAt(0));
        String upper = word.toUpperCase(Locale.ROOT);
        return upper.equals("ZŁ") || upper.equals("ZL") || upper.matches("[A-Z]{3}") && AlertMoney.supported(upper);
    }

    /** The currency word of a marked amount ("PLN", "zł", "€"), or "" when there is none. */
    static String unit(String raw) {
        String s = raw.replace('−', '-').trim();
        if (s.startsWith("-") || s.startsWith("+")) s = s.substring(1).trim();
        int first = 0, last = s.length() - 1;
        while (first <= last && !Character.isDigit(s.charAt(first))) first++;
        while (last >= first && !Character.isDigit(s.charAt(last))) last--;
        if (last < first) return "";
        String before = s.substring(0, first).trim(), after = s.substring(last + 1).trim();
        if (before.endsWith("-") || before.endsWith("+")) before = before.substring(0, before.length() - 1).trim();
        if (before.isEmpty() == after.isEmpty()) return "";
        return before.isEmpty() ? after : before;
    }

    static String currency(String unit) {
        String upper = unit.toUpperCase(Locale.ROOT);
        if (upper.matches("[A-Z]{3}") && AlertMoney.supported(upper)) return upper;
        if (upper.equals("€")) return "EUR";
        if (upper.equals("$")) return "USD";
        if (upper.equals("£")) return "GBP";
        return "PLN";
    }

    private static Line line(String body, int offset) {
        Line l = new Line();
        int from = body.lastIndexOf('\n', offset - 1) + 1;
        int to = body.indexOf('\n', offset);
        if (to < 0) to = body.length();
        l.index = 0;
        for (int i = 0; i < from; i++) if (body.charAt(i) == '\n') l.index++;
        l.from = from;
        l.text = body.substring(from, to);
        return l;
    }

    private static boolean hasDigit(String s) {
        for (int i = 0; i < s.length(); i++) if (Character.isDigit(s.charAt(i))) return true;
        return false;
    }

    /** The literal template of one marked value: the constant text around it on its line. */
    static String template(String body, Pick p, List<Pick> all) throws JSONException {
        return template(body, p, all, false);
    }

    /**
     * @param amount the amount may stand at the start of a lower line when fixed text follows it on that line
     *               ("-1000,00 PLN KREDYT - SPŁATA RATY"): AlertProfile reads such a line when the first does not match.
     */
    static String template(String body, Pick p, List<Pick> all, boolean amount) throws JSONException {
        Line l = line(body, p.start);
        if (body.substring(p.start, p.end).contains("\n")) throw new JSONException(tr("A marked value must stay on one line.", "Zaznaczenie musi być w jednym wierszu."));
        int s = p.start - l.from, e = p.end - l.from;
        Pick before = null, after = null;
        for (Pick o : all) {
            if (o == p || line(body, o.start).index != l.index) continue;
            if (o.end - l.from <= s && (before == null || o.end > before.end)) before = o;
            if (o.start - l.from >= e && (after == null || o.start < after.start)) after = o;
        }
        String start, end;
        boolean bareLowerLine = false;
        if (before != null) {
            String sep = l.text.substring(before.end - l.from, s);
            if (sep.trim().isEmpty()) throw new JSONException(tr("There must be fixed text between the marked values.", "Między zaznaczonymi wartościami musi być stały tekst."));
            start = AlertProfile.REST + sep;
        } else {
            String pre = l.text.substring(0, s);
            int cut = variableEnd(pre);
            if (cut >= 0) {
                String label = pre.substring(cut);
                if (label.trim().isEmpty()) {
                    throw new JSONException(tr("Before the value on line ", "Przed wartością w wierszu ") + (l.index + 1) + tr(" there is changing text (e.g. a date or a number) without a fixed label.", " jest zmienny tekst (np. data albo numer) bez stałego opisu."));
                }
                start = AlertProfile.REST + label;
            } else {
                start = pre.trim();
                bareLowerLine = start.isEmpty() && l.index != 0;
            }
        }
        if (after != null) {
            String sep = l.text.substring(e, after.start - l.from);
            if (sep.trim().isEmpty()) throw new JSONException(tr("There must be fixed text between the marked values.", "Między zaznaczonymi wartościami musi być stały tekst."));
            end = sep + AlertProfile.REST;
        } else {
            String post = l.text.substring(e);
            if (hasDigit(post)) {
                // Only the constant text right after the value: a punctuation mark (", ") or the next word ("Karta:").
                int i = 0;
                while (i < post.length() && post.charAt(i) == ' ') i++;
                int j = i;
                while (j < post.length() && !Character.isLetterOrDigit(post.charAt(j)) && post.charAt(j) != ' ') j++;
                if (j == i) while (j < post.length() && post.charAt(j) != ' ') j++;
                if (j < post.length() && post.charAt(j) == ' ') j++;
                String sep = post.substring(0, j);
                if (sep.trim().isEmpty() || hasDigit(sep)) {
                    throw new JSONException(tr("After the value on line ", "Po wartości w wierszu ") + (l.index + 1) + tr(" there is changing text without a fixed label.", " jest zmienny tekst bez stałego opisu."));
                }
                end = sep + AlertProfile.REST;
            } else {
                end = post.trim();
            }
        }
        if (bareLowerLine && !(amount && !end.isEmpty() && !end.contains(AlertProfile.REST))) {
            throw new JSONException(tr("The value on line ", "Wartość w wierszu ") + (l.index + 1) + tr(" needs a fixed label before it (e.g. “Amount:”).", " musi mieć przed sobą stały opis (np. „Kwota:”)."));
        }
        String head = start.startsWith(AlertProfile.REST) || start.isEmpty() ? start : start + " ";
        String tail = end.endsWith(AlertProfile.REST) || end.isEmpty() ? end : " " + end;
        return head + AlertProfile.SLOT + tail;
    }

    /** The end of the last word holding a digit (a date, a card number) before the value, or -1 when there is none. */
    private static int variableEnd(String pre) {
        int last = -1;
        for (int i = 0; i < pre.length(); i++) if (Character.isDigit(pre.charAt(i))) last = i;
        if (last < 0) return -1;
        int end = last;
        while (end < pre.length() && pre.charAt(end) != ' ') {
            char c = pre.charAt(end);
            if (Character.isLetter(c)) break;
            end++;
        }
        return end;
    }
}
