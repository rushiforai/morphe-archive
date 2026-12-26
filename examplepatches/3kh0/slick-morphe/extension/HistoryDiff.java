package slick.android;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.UnderlineSpan;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class HistoryDiff {
  private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{M}\\p{N}_]+|\\s+|.");

  private static List<String> tokens(String text) {
    Matcher matcher = WORD.matcher(text);
    List<String> result = new ArrayList<>();
    while (matcher.find()) result.add(matcher.group());
    return result;
  }

  // Word-level longest common subsequence. Bound memory for punctuation-heavy messages.
  static CharSequence between(String before, String after, boolean dark) {
    List<String> a = tokens(before), b = tokens(after);
    int n = a.size(), m = b.size();
    SpannableStringBuilder out = new SpannableStringBuilder();
    if (n * m > 150000) {
      change(out, before, false, dark);
      out.append('\n');
      change(out, after, true, dark);
      return out;
    }
    int[][] lengths = new int[n + 1][m + 1];
    for (int i = n - 1; i >= 0; i--)
      for (int j = m - 1; j >= 0; j--)
        lengths[i][j] =
            a.get(i).equals(b.get(j))
                ? 1 + lengths[i + 1][j + 1]
                : Math.max(lengths[i + 1][j], lengths[i][j + 1]);
    int i = 0, j = 0;
    boolean removed = false;
    while (i < n || j < m) {
      if (i < n && j < m && a.get(i).equals(b.get(j))) {
        removed = false;
        out.append(a.get(i++));
        j++;
      } else if (j == m || i < n && lengths[i + 1][j] >= lengths[i][j + 1]) {
        removed = true;
        change(out, a.get(i++), false, dark);
      } else {
        if (removed) out.append(" → ");
        removed = false;
        change(out, b.get(j++), true, dark);
      }
    }
    return out;
  }

  private static void change(
      SpannableStringBuilder out, String value, boolean added, boolean dark) {
    if (value.isEmpty()) return;
    int start = out.length();
    out.append(value);
    int color = added ? (dark ? 0xff76dfaa : 0xff00663f) : (dark ? 0xffff9999 : 0xffb12236);
    out.setSpan(
        new ForegroundColorSpan(color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    out.setSpan(
        added ? new UnderlineSpan() : new StrikethroughSpan(),
        start,
        out.length(),
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }
}
