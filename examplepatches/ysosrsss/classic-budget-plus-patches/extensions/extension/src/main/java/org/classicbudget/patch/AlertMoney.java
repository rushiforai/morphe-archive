package org.classicbudget.patch;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import org.json.JSONObject;

/** Parse only a currency explicitly selected by the profile. Never convert or round a bank amount. */
final class AlertMoney {
    private static final Map<String, ClassicCurrency> CLASSIC = new HashMap<>();
    private static final Map<String, Currency> ISO = new HashMap<>();
    static {
        for (ClassicCurrency c : ClassicCurrency.values()) CLASSIC.put(c.name(),c);
        for (Currency c : Currency.getAvailableCurrencies()) {
            if (c.getDefaultFractionDigits() >= 0) ISO.put(c.getCurrencyCode(),c);
        }
    }
    static List<String> codes() {
        TreeSet<String> list = new TreeSet<>(CLASSIC.keySet());
        list.addAll(ISO.keySet());
        return new ArrayList<>(list);
    }
    private static int isoScale(String code) {
        Currency c = ISO.get(code);
        return c == null ? -1 : c.getDefaultFractionDigits();
    }
    static boolean supported(String code) { return CLASSIC.containsKey(code) || isoScale(code) >= 0; }

    private static boolean accepts(String code, String token, String alias) {
        if (code.equalsIgnoreCase(token)) return true;
        // An explicit known ISO code cannot be redefined as a display symbol.
        String upper = token.toUpperCase(Locale.ROOT);
        if (upper.matches("[A-Z]{3}") && supported(upper)) return false;
        if (!alias.isEmpty() && alias.equalsIgnoreCase(token)) return true;
        ClassicCurrency c = CLASSIC.get(code);
        if (c != null) for (String symbol : c.symbols) if (symbol.equalsIgnoreCase(token)) return true;
        try { return Currency.getInstance(code).getSymbol().equals(token); }
        catch (IllegalArgumentException legacy) { return false; }
    }

    private static String ascii(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int digit = Character.digit(c,10);
            if (digit >= 0) out.append((char)('0'+digit));
            else if (c == '−') out.append('-');
            else if (c == '’') out.append('\'');
            else if (c == '٫') out.append('.');
            else if (c == '٬') out.append(',');
            else out.append(c);
        }
        return out.toString().trim();
    }

    private static final class Part {
        String unit, number, sign;
        static Part parse(String text) {
            String s = ascii(text);
            String sign = "";
            if (s.startsWith("-") || s.startsWith("+")) { sign = s.substring(0,1); s = s.substring(1).trim(); }
            int first = 0, last = s.length()-1;
            while (first <= last && !Character.isDigit(s.charAt(first))) first++;
            while (last >= first && !Character.isDigit(s.charAt(last))) last--;
            if (last < first) return null;
            String before = s.substring(0,first).trim(), after = s.substring(last + 1).trim();
            if (before.endsWith("+") || before.endsWith("-")) {
                if (!sign.isEmpty()) return null;
                sign = before.substring(before.length()-1);
                before = before.substring(0,before.length()-1).trim();
            }
            if (before.isEmpty() == after.isEmpty()) return null;
            Part part = new Part();
            part.unit = before.isEmpty() ? after : before;
            part.number = s.substring(first,last + 1);
            part.sign = sign;
            if (!part.number.matches("[0-9][0-9., ']*") || part.unit.length() > 16) return null;
            return part;
        }
    }

    static String read(String raw, JSONObject rule) {
        if (raw == null || raw.length() > 100) return null;
        String code = rule.optString("currency"), alias = rule.optString("symbol");
        String[] parts = {raw};
        int bracket = raw.indexOf('(');
        if (bracket > 0 && raw.endsWith(")")) parts = new String[]{raw.substring(0,bracket).trim(),raw.substring(bracket+1,raw.length()-1).trim()};
        String result = null;
        for (String text : parts) {
            Part p = Part.parse(text);
            if (p == null) return null;
            String unit = p.unit;
            if (!accepts(code,unit,alias) && unit.endsWith(".")) unit = unit.substring(0,unit.length()-1);
            if (!accepts(code,unit,alias)) continue;
            if (result != null) return null;
            String sign = rule.optString("sign","unsigned");
            if ("unsigned".equals(sign) && !p.sign.isEmpty() || "positive".equals(sign) && !p.sign.equals("+")
                || "negative".equals(sign) && !p.sign.equals("-")) return null;
            result = number(p.number,code,rule.optString("digits","auto"),rule.optString("decimal","auto"));
            if (result == null) return null;
        }
        return result;
    }

    private static String number(String number, String code, String digits, String decimal) {
        ClassicCurrency classic = CLASSIC.get(code);
        String allowed = classic == null ? "" : classic.scales;
        int iso = isoScale(code);
        if (iso >= 0) allowed += "," + iso;
        if (!digits.equals("auto")) allowed = digits;
        int point = Math.max(number.lastIndexOf('.'),number.lastIndexOf(','));
        int fraction = point < 0 ? 0 : number.length()-point-1;
        String whole = number, suffix = "";
        char separator = 0;
        if (point >= 0 && fraction > 0 && allowed.contains(Integer.toString(fraction))
            && ("auto".equals(decimal) || decimal.charAt(0) == number.charAt(point))) {
            separator = number.charAt(point);
            suffix = number.substring(point+1);
            whole = number.substring(0,point);
            if (!suffix.matches("[0-9]+")) return null;
        }
        if (!whole.matches("[0-9]+")) {
            // Accept consistent Western or Indian groups; the fractional separator cannot also group digits.
            if (!whole.matches("[0-9]{1,3}([., '])[0-9]{3}(?:\\1[0-9]{3})*|[0-9]{1,2}([, ])[0-9]{2}(?:\\2[0-9]{2})*\\2[0-9]{3}")) return null;
            if ((separator != 0 && whole.indexOf(separator) >= 0) || (!"auto".equals(decimal) && whole.contains(decimal))) return null;
            whole = whole.replaceAll("[., ']","");
        }
        BigDecimal value = new BigDecimal(whole + (suffix.isEmpty() ? "" : "." + suffix));
        return value.signum() > 0 && value.precision() <= 18 ? value.toPlainString() : null;
    }
}
