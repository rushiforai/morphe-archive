package slick.android;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Features {
  private static final SecureRandom random = new SecureRandom();
  private static final Map<String, String> names =
      new LinkedHashMap<String, String>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> entry) {
          return size() > 256;
        }
      };

  public static boolean amoled() {
    return Settings.enabled("amoled");
  }

  private static final class HeaderSuffix implements Runnable, View.OnAttachStateChangeListener {
    final TextView view;
    final Runnable refresh;

    HeaderSuffix(TextView view, Runnable refresh) {
      this.view = view;
      this.refresh = refresh;
    }

    void start() {
      view.addOnAttachStateChangeListener(this);
      if (view.isAttachedToWindow()) schedule();
    }

    void stop() {
      view.removeOnAttachStateChangeListener(this);
      view.removeCallbacks(this);
    }

    private void schedule() {
      view.postDelayed(this, 60000 - System.currentTimeMillis() % 60000);
    }

    public void onViewDetachedFromWindow(View v) {
      view.removeCallbacks(this);
    }

    public void onViewAttachedToWindow(View v) {
      view.post(this);
    }

    public void run() {
      stop();
      if (view.getText() instanceof Spanned && ((Spanned) view.getText()).getSpanStart(this) >= 0)
        refresh.run();
    }
  }

  public static void header(Object views, Object metadata, Object bindingMetadata) {
    try {
      TextView time = (TextView) Host.get(views, "messageTime");
      MessageActions.reset(time);
      SpannableStringBuilder text = new SpannableStringBuilder(time.getText());
      for (HeaderSuffix m : text.getSpans(0, text.length(), HeaderSuffix.class)) {
        int start = text.getSpanStart(m), end = text.getSpanEnd(m);
        m.stop();
        text.removeSpan(m);
        text.delete(start, end);
      }
      if (time.getVisibility() == View.VISIBLE
          && text.length() > 0
          && !Boolean.TRUE.equals(Host.get(metadata, "isHidden"))
          && !Boolean.TRUE.equals(Host.get(metadata, "isPendingEdit"))) {
        Object user = Host.get(bindingMetadata, "user");
        HeaderSuffix marker =
            new HeaderSuffix(time, () -> header(views, metadata, bindingMetadata));
        String suffix =
            MessageActions.bind(time, metadata, bindingMetadata, user) + pronouns("", user);
        if (Settings.enabled("local_time")
            && user != null
            && !Boolean.TRUE.equals(Host.get(user, "isBotOrSlackBot"))) {
          String zone = Host.string(user, "tz");
          try {
            java.time.ZonedDateTime now = java.time.ZonedDateTime.now();
            java.time.ZonedDateTime remote = now.withZoneSameInstant(java.time.ZoneId.of(zone));
            if (!now.getOffset().equals(remote.getOffset())) {
              String pattern =
                  android.text.format.DateFormat.is24HourFormat(time.getContext())
                      ? "HH:mm"
                      : "h:mm a";
              marker.start();
              suffix +=
                  " · " + remote.format(java.time.format.DateTimeFormatter.ofPattern(pattern));
            }
          } catch (java.time.DateTimeException ignored) {
          }
        }
        if (!suffix.isEmpty()) {
          int start = text.length();
          text.append(suffix);
          text.setSpan(marker, start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
      }
      // Inherit Slack's timestamp font, size and color; never alter sender text.
      time.setText(text);
    } catch (ReflectiveOperationException | RuntimeException e) {
      Log.e("Slick", "Message header hook failed", e);
    }
  }

  public static String pronouns(String original, Object member) {
    if (!Settings.enabled("pronouns")
        || original == null
        || member == null
        || !member.getClass().getName().equals("slack.model.User")) return original;
    try {
      if (Boolean.TRUE.equals(Host.get(member, "isBotOrSlackBot"))) return original;
      if (!Host.string(member, "id").matches("[UW][A-Z0-9]+")) return original;
      String p = cleanPronouns(Host.string(Host.get(member, "profile"), "pronouns"));
      return p.isEmpty() ? original : original + " · " + p;
    } catch (ReflectiveOperationException e) {
      Log.e("Slick", "Pronoun hook failed", e);
      return original;
    }
  }

  static String cleanPronouns(String text) {
    String v = text.replaceAll("\\s+", " ").trim();
    return v.substring(0, Math.min(40, v.length()));
  }

  public static synchronized String anonymousName(String original) {
    if (!Settings.enabled("anonymous_uploads") || original == null) return original;
    String base =
        original.substring(Math.max(original.lastIndexOf('/'), original.lastIndexOf('\\')) + 1);
    if (base.matches("slick-[a-z0-9]{7}(\\.[^./\\\\]+)?")) return base;
    String existing = names.get(original);
    if (existing != null) return existing;
    StringBuilder name = new StringBuilder("slick-");
    for (int i = 0; i < 7; i++)
      name.append("abcdefghijklmnopqrstuvwxyz0123456789".charAt(random.nextInt(36)));
    int dot = base.lastIndexOf('.');
    if (dot > 0 && dot < base.length() - 1) name.append(base.substring(dot));
    String v = name.toString();
    names.put(original, v);
    return v;
  }
}
