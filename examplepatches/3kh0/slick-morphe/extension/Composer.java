package slick.android;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.widget.EditText;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Composer {
  private static final Set<EditText> fields = Collections.newSetFromMap(new WeakHashMap<>());
  private static final Pattern URL = Pattern.compile("(?i)\\bhttps?://[^\\s<>\"`]+");
  private static final Set<String> TRACKERS =
      Set.of(
          "fbclid", "gclid", "dclid", "msclkid", "igshid", "mc_cid", "mc_eid", "gbraid", "wbraid");

  public static void install(EditText input) {
    if (input == null || !fields.add(input) || !Settings.available("counter")) return;
    Counter counter = new Counter(input);
    input.addTextChangedListener(counter);
    counter.afterTextChanged(input.getText());
  }

  // TextView reserves space for an end drawable in both the legacy and Compose layouts.
  private static final class Counter extends Drawable implements TextWatcher {
    private final EditText input;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String label = "";
    private int alpha = 155;

    Counter(EditText input) {
      this.input = input;
      paint.setTextSize(
          TypedValue.applyDimension(
              TypedValue.COMPLEX_UNIT_SP, 11, input.getResources().getDisplayMetrics()));
    }

    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    public void afterTextChanged(Editable text) {
      Drawable[] icons = input.getCompoundDrawablesRelative();
      if (icons[2] != null && icons[2] != this) return;
      if (text.length() == 0 || !Settings.enabled("counter")) {
        if (icons[2] == this)
          input.setCompoundDrawablesRelative(icons[0], icons[1], null, icons[3]);
        return;
      }
      String next = Integer.toString(Character.codePointCount(text, 0, text.length()));
      if (next.equals(label) && icons[2] == this) return;
      label = next;
      int width = (int) Math.ceil(paint.measureText(label) + paint.getTextSize() * 0.65f);
      if (icons[2] != this || width != getBounds().width()) {
        setBounds(0, 0, width, (int) Math.ceil(paint.getFontSpacing()));
        input.setCompoundDrawablesRelative(icons[0], icons[1], this, icons[3]);
      }
      input.invalidate();
    }

    public void draw(Canvas canvas) {
      paint.setColor(input.getCurrentTextColor());
      paint.setAlpha(alpha);
      canvas.drawText(
          label,
          input.getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL
              ? 0
              : getBounds().width() - paint.measureText(label),
          getBounds().centerY() - (paint.ascent() + paint.descent()) / 2,
          paint);
    }

    public void setAlpha(int value) {
      alpha = value;
    }

    public void setColorFilter(ColorFilter filter) {
      paint.setColorFilter(filter);
    }

    public int getOpacity() {
      return PixelFormat.TRANSLUCENT;
    }
  }

  public static boolean paste(Object view, int action) {
    if ((action != android.R.id.paste && action != android.R.id.pasteAsPlainText)
        || !Settings.enabled("clear_urls")
        || !fields.contains(view)) return false;
    EditText input = (EditText) view;
    int a = input.getSelectionStart(), b = input.getSelectionEnd();
    if (a < 0 || b < 0 || !input.isEnabled() || input.getKeyListener() == null) return false;
    ClipData data = input.getContext().getSystemService(ClipboardManager.class).getPrimaryClip();
    if (data == null || data.getItemCount() != 1) return false;
    ClipData.Item item = data.getItemAt(0);
    CharSequence source = item.getText();
    if (source == null
        || (action == android.R.id.paste
            && (source instanceof Spanned || item.getHtmlText() != null))) return false;
    String original = source.toString(), clean = clean(original);
    if (original.equals(clean)) return false;
    input.getText().replace(Math.min(a, b), Math.max(a, b), clean);
    return true;
  }

  static String clean(String text) {
    if (text.contains("`")) return text;
    Matcher matcher = URL.matcher(text);
    StringBuffer out = new StringBuffer();
    while (matcher.find()) {
      String url = matcher.group();
      int end = url.length();
      while (end > 0 && ".,!);]".indexOf(url.charAt(end - 1)) >= 0) end--;
      matcher.appendReplacement(
          out, Matcher.quoteReplacement(strip(url.substring(0, end)) + url.substring(end)));
    }
    return matcher.appendTail(out).toString();
  }

  private static String strip(String link) {
    URI uri;
    try {
      uri = URI.create(link);
    } catch (IllegalArgumentException invalid) {
      return link;
    }
    String query = uri.getRawQuery();
    if (query == null || uri.getHost() == null) return link;
    String host = uri.getHost().toLowerCase(Locale.ROOT);
    boolean youtube =
        host.equals("youtu.be") || host.equals("youtube.com") || host.endsWith(".youtube.com");
    ArrayList<String> keep = new ArrayList<>();
    for (String part : query.split("&", -1)) {
      String key = part.split("=", 2)[0].toLowerCase(Locale.ROOT);
      if (key.equals("sig")
          || key.equals("signature")
          || key.endsWith("-signature")
          || key.equals("token")) return link;
      if (!TRACKERS.contains(key)
          && !key.startsWith("utm_")
          && !(youtube && key.equals("si") && !uri.getPath().equals("/playlist"))) keep.add(part);
    }
    int start = link.indexOf('?');
    return link.substring(0, start)
        + (keep.isEmpty() ? "" : "?" + String.join("&", keep))
        + link.substring(start + 1 + query.length());
  }
}
