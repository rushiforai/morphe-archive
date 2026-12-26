package slick.android;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class InlineEdits {
  private static final Map<Object, Binding> bindings = new WeakHashMap<>();

  private static final class Binding {
    String scope, channel, ts, current;
    int revision;
    final WeakReference<TextView> text;

    Binding(TextView text) {
      this.text = new WeakReference<>(text);
    }
  }

  public static void bind(Object binder, Object holder, Object model) {
    try {
      Object root = Host.get(holder, "itemView");
      String type = root.getClass().getName();
      if (!type.equals("slack.widgets.messages.MessageLayout")
          && !type.equals("slack.features.messagedetails.messages.widgets.MessageDetailsLayout"))
        return;
      LinearLayout content = (LinearLayout) Host.get(root, "content");
      Binding binding = bindings.get(holder);
      TextView text = binding == null ? null : binding.text.get();
      if (text == null) {
        text = new TextView(content.getContext());
        text.setVisibility(View.GONE);
        text.setAlpha(0.62f);
        text.setPadding(
            0, Math.round(4 * content.getResources().getDisplayMetrics().density), 0, 0);
        content.addView(text, 0, new LinearLayout.LayoutParams(-1, -2));
        bindings.put(holder, binding = new Binding(text));
      }
      // A recycled holder must never show a previous message's asynchronous result.
      binding.revision++;
      binding.scope = null;
      text.setVisibility(View.GONE);
      text.setText("");
      TextView body = null;
      try {
        body = (TextView) Host.get(holder, "messageText");
      } catch (NoSuchFieldException e) {
        try {
          body = (TextView) Host.get(holder, "fallbackMessageText");
        } catch (NoSuchFieldException ignored) {
        }
      }
      if (body != null) {
        DeletedText.bind(body, InlineHistory.isDeleted(model));
        text.setTextColor(body.getTextColors());
        text.setTypeface(body.getTypeface());
        text.setTextSize(TypedValue.COMPLEX_UNIT_PX, body.getTextSize());
        text.setLineSpacing(body.getLineSpacingExtra(), body.getLineSpacingMultiplier());
        text.setLetterSpacing(body.getLetterSpacing());
        text.setIncludeFontPadding(body.getIncludeFontPadding());
      }
      if (!Settings.enabled("message_logger")
          || InlineHistory.isDeleted(model)
          || Boolean.TRUE.equals(Host.get(model, "fromHiddenUser"))) return;
      Object message = Host.persisted(Host.get(model, "pmo"));
      boolean edited = Host.get(message, "edited") != null;
      String position = Host.string(model, "splitPosition");
      if (position.equals("LAST") || position.startsWith("MIDDLE")) return;
      Object header = Host.get(binder, "messageHeaderBinder");
      if (type.endsWith("MessageDetailsLayout")) header = Host.get(header, "messageHeaderBinder");
      binding.channel = Host.string(model, "channelId");
      binding.ts = Host.string(message, "ts");
      String raw = Host.string(message, "text");
      binding.current = raw.substring(0, Math.min(4000, raw.length()));
      String scope = Accounts.scope(Host.get(header, "loggedInUser"));
      if (Archive.timestamp(binding.ts) == 0 || binding.channel.isEmpty()) return;
      Archive.displayed(scope, binding.channel, message, edited);
      if (!edited) return;
      binding.scope = scope;
      update(binding);
    } catch (ReflectiveOperationException | RuntimeException e) {
      Archive.failed(e);
    }
  }

  private static final android.os.Handler main =
      new android.os.Handler(android.os.Looper.getMainLooper());

  private static void update(Binding binding) {
    int request = ++binding.revision;
    if (!Settings.enabled("message_logger")) {
      TextView view = binding.text.get();
      if (view != null) {
        view.setText("");
        view.setVisibility(View.GONE);
      }
      return;
    }
    Archive.revisions(
        binding.scope,
        binding.channel,
        binding.ts,
        binding.current,
        versions ->
            main.post(() -> {
              TextView view = binding.text.get();
              if (view == null
                  || request != binding.revision
                  || !Settings.enabled("message_logger")) return;
              view.setText(historyText(versions));
              view.setVisibility(versions.isEmpty() ? View.GONE : View.VISIBLE);
            }));
  }

  static CharSequence historyText(List<String> versions) {
    if (versions.isEmpty()) return "";
    SpannableStringBuilder text = new SpannableStringBuilder();
    for (String v : versions) {
      if (text.length() > 0) text.append('\n');
      span(text, v.isEmpty() ? "(empty message)" : v, new StrikethroughSpan());
      span(text, " (edited)", new RelativeSizeSpan(0.85f));
    }
    return text;
  }

  private static void span(SpannableStringBuilder text, String s, Object what) {
    int start = text.length();
    text.append(s);
    text.setSpan(what, start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }

  static void refresh(String scope, String channel) {
    for (Binding b : new ArrayList<>(bindings.values())) {
      if (b.scope != null
          && (scope == null || scope.equals(b.scope))
          && (channel == null || channel.equals(b.channel))) update(b);
    }
  }
}
