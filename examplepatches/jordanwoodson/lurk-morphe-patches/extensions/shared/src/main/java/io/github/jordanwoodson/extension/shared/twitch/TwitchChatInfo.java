package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.text.style.DynamicDrawableSpan;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.Map;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Emote and badge info: a tap on an emote or badge image in native chat (live, history, VOD chat replay) shows a
 * small sheet with the image larger, its name, where it comes from and a button that copies the name.
 *
 * <p>While the switch is on, the chat line builder's badge and message spans get a tap span over each image span
 * that has no tap action of its own; GIFs and links keep theirs, and so do Twitch emotes while an account is
 * signed in (Twitch opens its emote card for them, and only then). The names and sources come from what the line
 * and Lurk's caches already hold: the code under an emote, Twitch's badge registry (set and version), and the
 * third-party emote and badge lists. For a third-party image, opening the sheet loads one larger copy from the
 * service's CDN (as Lurk, like the lists). Twitch's own emotes and badges are never fetched by Lurk: a request
 * outside Twitch's image loader, under Lurk's name, would tell Twitch the app is patched. The sheet shows them as
 * the chat line drew them, enlarged.
 */
@SuppressWarnings("unused")
public final class TwitchChatInfo {
    static final String KEY = "chat_emote_info";

    static final String TWITCH_EMOTE_URL = "https://static-cdn.jtvnw.net/emoticons/";
    static final String TWITCH_BADGE_URL = "https://static-cdn.jtvnw.net/badges/";
    static final String CDN_7TV = "https://cdn.7tv.app/emote/";
    static final String CDN_BTTV = "https://cdn.betterttv.net/emote/";
    static final String CDN_FFZ = "https://cdn.frankerfacez.com/emote/";
    /** FrankerFaceZ emotes whose list came from BetterTTV's copy (see TwitchEmotes.fetchFfz). */
    static final String CDN_FFZ_MIRROR = "https://cdn.betterttv.net/frankerfacez_emote/";

    private static final int MAX_IMAGE_BYTES = 4 * 1024 * 1024;

    /** Twitch badge image URL -> { set ID, version, "channel" or "global" }, as Twitch's registry answered. */
    private static final Map<String, String[]> TWITCH_BADGES = new LinkedHashMap<String, String[]>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
            return size() > 512;
        }
    };

    private static boolean loggedFailure;

    private TwitchChatInfo() {
    }

    // ---------------------------------------------------------------------------------------------
    // Injection points

    /** Injection point: a chat line's badge span, right before the line's spans are put together. */
    public static CharSequence badges(CharSequence badges) {
        return enabled() ? tappable(badges, true) : badges;
    }

    /** Injection point: a chat line's message span, right before the line's spans are put together. */
    public static CharSequence message(CharSequence message) {
        return enabled() ? tappable(message, false) : message;
    }

    /** Injection point: Twitch's badge registry found {@code url} for a badge key in the channel's badges. */
    public static void twitchChannelBadge(String url, Object key) {
        twitchBadge(url, key, "channel");
    }

    /** Injection point: Twitch's badge registry found {@code url} for a badge key in the global badges. */
    public static void twitchGlobalBadge(String url, Object key) {
        twitchBadge(url, key, "global");
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, replaced at patch time

    /** Replaced at patch time: whether a drawable is Twitch's chat image placeholder (what its image spans hold). */
    private static boolean isPlaceholder(Object drawable) {
        return false;
    }

    /** Replaced at patch time: the image URL of one of Twitch's chat image placeholders. */
    private static String placeholderUrl(Object placeholder) {
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Lines

    static boolean enabled() {
        return Settings.isEnabled(KEY);
    }

    /**
     * {@code text} with an {@link InfoSpan} over every chat image without a tap action of its own: every badge, or
     * every Twitch or third-party emote. Twitch emotes carry Twitch's emote card span, but Twitch opens that card
     * only for a signed-in account; signed out, Lurk's span goes over it with the highest priority, so the tap shows
     * Lurk's sheet instead of nothing. Returns {@code text} itself when nothing changed.
     */
    static CharSequence tappable(CharSequence text, boolean badge) {
        try {
            if (!(text instanceof Spanned) || text.length() == 0) return text;
            Spanned spanned = (Spanned) text;
            DynamicDrawableSpan[] images = spanned.getSpans(0, spanned.length(), DynamicDrawableSpan.class);
            if (images.length == 0) return text;
            Spannable out = null;
            Boolean signedIn = null;
            for (DynamicDrawableSpan image : images) {
                int start = spanned.getSpanStart(image);
                int end = spanned.getSpanEnd(image);
                if (start < 0 || end <= start) continue;
                String url = imageUrl(image.getDrawable());
                if (url == null || url.isEmpty() || !badge && !isEmote(url)) continue;
                int flags = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
                if (spanned.getSpans(start, end, ClickableSpan.class).length > 0) {
                    if (badge || !url.startsWith(TWITCH_EMOTE_URL)) continue;
                    if (signedIn == null) signedIn = !TwitchChatKeywords.signedIn("name").isEmpty();
                    if (signedIn) continue;
                    flags |= Spanned.SPAN_PRIORITY;
                }
                if (out == null) out = new SpannableString(text);
                out.setSpan(new InfoSpan(badge, spanned.subSequence(start, end).toString(), url, image.getDrawable()),
                        start, end, flags);
            }
            return out != null ? out : text;
        } catch (RuntimeException e) {
            fail(e);
            return text;
        }
    }

    private static String imageUrl(Drawable drawable) {
        return drawable != null && isPlaceholder(drawable) ? placeholderUrl(drawable) : null;
    }

    /** Whether a chat image URL is an emote's: Twitch's or a service's. Cheermotes and others aren't. */
    static boolean isEmote(String url) {
        return url.startsWith(TWITCH_EMOTE_URL) || url.startsWith(CDN_7TV) || url.startsWith(CDN_BTTV)
                || url.startsWith(CDN_FFZ) || url.startsWith(CDN_FFZ_MIRROR);
    }

    private static void twitchBadge(String url, Object key, String scope) {
        try {
            if (url == null || key == null || !enabled()) return;
            // Twitch's BadgeKey(setId=<set>, version=<version>).
            String described = key.toString();
            int set = described.indexOf("setId=");
            int version = described.indexOf(", version=", set);
            if (set < 0 || version < 0 || !described.endsWith(")")) return;
            String[] badge = {described.substring(set + 6, version),
                    described.substring(version + 10, described.length() - 1), scope};
            synchronized (TWITCH_BADGES) {
                TWITCH_BADGES.put(url, badge);
            }
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    /** The tap span over a chat image. It keeps the line's look; with the switch off a tap does nothing. */
    static final class InfoSpan extends ClickableSpan {
        final boolean badge;
        final String name;
        final String url;
        /** The image as the line draws it (Twitch's placeholder drawable, which the line holds anyway). */
        final Drawable shown;

        InfoSpan(boolean badge, String name, String url, Drawable shown) {
            this.badge = badge;
            this.name = name;
            this.url = url;
            this.shown = shown;
        }

        @Override
        public void onClick(View widget) {
            try {
                if (widget != null && enabled()) show(widget.getContext(), describe(badge, name, url), shown);
            } catch (RuntimeException e) {
                fail(e);
            }
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            // An image span draws the text's place; nothing to color or underline.
        }
    }

    // ---------------------------------------------------------------------------------------------
    // What an image is

    /** What the sheet shows for one emote or badge. */
    static final class Info {
        final String name;
        /** "7TV channel emote", "Twitch badge", ... */
        final String kind;
        /** "by <owner>", a badge's detail, or null. */
        final String detail;
        final String image;

        Info(String name, String kind, String detail, String image) {
            this.name = name;
            this.kind = kind;
            this.detail = detail;
            this.image = image;
        }
    }

    static Info describe(boolean badge, String name, String url) {
        if (badge) {
            String[] provider = TwitchBadges.describe(url);
            if (provider != null) return new Info(provider[1], provider[0], null, url);
            String[] twitch;
            synchronized (TWITCH_BADGES) {
                twitch = TWITCH_BADGES.get(url);
            }
            if (twitch != null) {
                String kind = "channel".equals(twitch[2]) ? Strings.t("Twitch channel badge")
                        : "global".equals(twitch[2]) ? Strings.t("Twitch global badge") : Strings.t("Twitch badge");
                return new Info(badgeTitle(twitch[0], twitch[1]), kind, badgeDetail(twitch[0], twitch[1]), url);
            }
            return new Info(badgeTitle(name, ""),
                    url.startsWith(TWITCH_BADGE_URL) ? Strings.t("Twitch badge") : Strings.t("Badge"), null, url);
        }
        String[] provider = TwitchEmotes.describe(url);
        if (provider != null) {
            String kind = "channel".equals(provider[1]) ? Strings.format("%s channel emote", provider[0])
                    : "global".equals(provider[1]) ? Strings.format("%s global emote", provider[0])
                    : Strings.format("%s emote", provider[0]);
            return new Info(name, kind, provider[2] != null ? Strings.format("by %s", provider[2]) : null, url);
        }
        return new Info(name, url.startsWith(TWITCH_EMOTE_URL) ? Strings.t("Twitch emote") : Strings.t("Emote"), null, url);
    }

    /** A readable title for Twitch badge set {@code set} at {@code version}, like Twitch's own where it's known. */
    static String badgeTitle(String set, String version) {
        int number = number(version);
        switch (set) {
            case "broadcaster": return Strings.t("Broadcaster");
            case "moderator": return Strings.t("Moderator");
            case "lead_moderator": return Strings.t("Lead Moderator");
            case "vip": return Strings.t("VIP");
            case "staff": return Strings.t("Staff");
            case "admin": return Strings.t("Admin");
            case "global_mod": return Strings.t("Global Moderator");
            case "partner": return Strings.t("Verified");
            case "premium": return Strings.t("Prime Gaming");
            case "turbo": return Strings.t("Turbo");
            case "founder": return Strings.t("Founder");
            case "artist-badge": return Strings.t("Artist");
            case "no_audio": return Strings.t("Watching without audio");
            case "no_video": return Strings.t("Listening only");
            case "subscriber": {
                if (number < 0) return Strings.t("Subscriber");
                int tier = number / 1000;
                int months = number % 1000;
                // Whole sentences per case, so a language can order the tier and the time its own way.
                if (months == 0) {
                    return tier >= 2 ? Strings.format("Tier %d Subscriber", tier) : Strings.t("Subscriber");
                }
                if (months % 12 == 0) {
                    return tier >= 2 ? Strings.format("Tier %1$d %2$d-Year Subscriber", tier, months / 12)
                            : Strings.format("%d-Year Subscriber", months / 12);
                }
                return tier >= 2 ? Strings.format("Tier %1$d %2$d-Month Subscriber", tier, months)
                        : Strings.format("%d-Month Subscriber", months);
            }
            case "bits": return number > 0 ? Strings.format("cheer %d", number) : Strings.t("Bits");
            case "bits-leader": return number > 0 ? Strings.format("Bits Leader %d", number) : Strings.t("Bits Leader");
            case "sub-gifter": return number > 0 ? Strings.format("%d Gift Subs", number) : Strings.t("Sub Gifter");
            case "sub-gift-leader":
                return number > 0 ? Strings.format("Gifter Leader %d", number) : Strings.t("Gifter Leader");
            default: {
                StringBuilder title = new StringBuilder();
                for (String word : set.split("[-_]")) {
                    if (word.isEmpty()) continue;
                    if (title.length() > 0) title.append(' ');
                    title.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
                }
                return title.length() > 0 ? title.toString() : set;
            }
        }
    }

    /** The version of a Twitch badge where the title doesn't say it, or null. */
    static String badgeDetail(String set, String version) {
        switch (set) {
            case "subscriber":
            case "bits":
            case "bits-leader":
            case "sub-gifter":
            case "sub-gift-leader":
                return null;
            default:
                return version.isEmpty() || "0".equals(version) || "1".equals(version) ? null : Strings.format("Version %s", version);
        }
    }

    private static int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** The URL of a larger copy of a chat image from the same host, or the URL itself. */
    static String larger(String url) {
        int slash = url.lastIndexOf('/');
        if (slash < 0) return url;
        String head = url.substring(0, slash + 1);
        String tail = url.substring(slash + 1);
        if (url.startsWith(TWITCH_EMOTE_URL)) return head + "3.0";
        if (url.startsWith(TWITCH_BADGE_URL)) return tail.matches("[123]") ? head + "3" : url;
        if (url.startsWith(CDN_7TV)) return tail.matches("[1234]x(_static)?\\.(png|gif|webp)") ? head + "4x" + tail.substring(2) : url;
        if (url.startsWith(CDN_BTTV)) return tail.matches("[123]x(\\.(png|gif|webp))?") ? head + "3x" + tail.substring(2) : url;
        if (url.startsWith(CDN_FFZ) || url.startsWith(CDN_FFZ_MIRROR)) {
            if (tail.matches("[124]")) return head + "4";
            if (tail.matches("[124]\\.gif") && head.endsWith("/animated/")) return head + "4.gif";
        }
        return url;
    }

    // ---------------------------------------------------------------------------------------------
    // Sheet

    /** The colors of Twitch's own dark and light themes. */
    private static final class Colors {
        final int background;
        final int text;
        final int secondary;
        final int divider;
        final int pressed;

        Colors(int background, int text, int secondary, int divider, int pressed) {
            this.background = background;
            this.text = text;
            this.secondary = secondary;
            this.divider = divider;
            this.pressed = pressed;
        }
    }

    private static final Colors DARK = new Colors(0xFF18181B, 0xFFEFEFF1, 0xFFADADB8, 0xFF35353B, 0x33FFFFFF);
    private static final Colors LIGHT = new Colors(0xFFFFFFFF, 0xFF0E0E10, 0xFF53535F, 0xFFDEDEE3, 0x1A000000);

    static void show(Context context, Info info) {
        show(context, info, null);
    }

    static void show(Context context, Info info, Drawable shown) {
        Activity activity = TwitchContext.activity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        Colors colors = dark ? DARK : LIGHT;

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        float radius = dp(activity, 16);
        GradientDrawable background = new GradientDrawable();
        background.setColor(colors.background);
        background.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        sheet.setBackground(background);
        sheet.setPadding(0, dp(activity, 10), 0, dp(activity, 12));

        View handle = new View(activity);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(colors.divider);
        pill.setCornerRadius(dp(activity, 2));
        handle.setBackground(pill);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(activity, 14);
        sheet.addView(handle, handleParams);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 20), 0, dp(activity, 20), dp(activity, 16));
        ImageView image = new ImageView(activity);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setMaxWidth(dp(activity, 192));
        image.setMinimumWidth(dp(activity, 64));
        image.setContentDescription(info.name);
        header.addView(image, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 64)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(activity, 16), 0, 0, 0);
        TextView name = text(activity, info.name, 20, colors.text);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextIsSelectable(true);
        texts.addView(name);
        texts.addView(text(activity, info.kind, 15, colors.secondary));
        if (info.detail != null) texts.addView(text(activity, info.detail, 15, colors.secondary));
        header.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        sheet.addView(header);

        View divider = new View(activity);
        divider.setBackgroundColor(colors.divider);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(activity, 1) / 2));
        dividerParams.leftMargin = dividerParams.rightMargin = dp(activity, 20);
        sheet.addView(divider, dividerParams);

        Dialog dialog = new Dialog(activity);
        TextView copy = text(activity, Strings.t("Copy name"), 17, colors.text);
        copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setMinHeight(dp(activity, 56));
        copy.setPadding(dp(activity, 20), 0, dp(activity, 20), 0);
        copy.setCompoundDrawablePadding(dp(activity, 20));
        CopyIcon icon = new CopyIcon(colors.text, dp(activity, 2));
        icon.setBounds(0, 0, dp(activity, 22), dp(activity, 22));
        copy.setCompoundDrawablesRelative(icon, null, null, null);
        copy.setBackground(pressable(colors.pressed));
        copy.setClickable(true);
        copy.setOnClickListener(view -> {
            Guarded.run("chat info: copy", () -> copyName(activity, info.name));
            dialog.dismiss();
        });
        sheet.addView(copy, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Favorite emotes (issue 112): the picker's long press, for a third-party emote, from its sheet.
        if (TwitchEmoteFavorites.offered(info.image)) {
            boolean favorite = TwitchEmoteFavorites.isFavorite(info.image);
            TextView toggle = text(activity, favorite ? Strings.t("Remove from favorites") : Strings.t("Add to favorites"),
                    17, colors.text);
            toggle.setGravity(Gravity.CENTER_VERTICAL);
            toggle.setMinHeight(dp(activity, 56));
            toggle.setPadding(dp(activity, 20), 0, dp(activity, 20), 0);
            toggle.setCompoundDrawablePadding(dp(activity, 20));
            StarIcon star = new StarIcon(colors.text, dp(activity, 2), favorite);
            star.setBounds(0, 0, dp(activity, 22), dp(activity, 22));
            toggle.setCompoundDrawablesRelative(star, null, null, null);
            toggle.setBackground(pressable(colors.pressed));
            toggle.setClickable(true);
            toggle.setOnClickListener(view -> {
                Guarded.run("chat info: favorite", () -> TwitchEmoteFavorites.toggleUrl(activity, info.name, info.image));
                dialog.dismiss();
            });
            sheet.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(sheet);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels, dp(activity, 560));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
        }
        dialog.show();
        if (fetchable(info.image)) {
            load(info.image, image, dialog);
        } else {
            // Twitch's own image, or one from a host no list named: no request, the line's own picture.
            Drawable still = snapshot(activity, shown);
            if (still != null) image.setImageDrawable(still);
        }
        Logger.d("chat info: " + info.kind + " " + info.name);
    }

    private static TextView text(Context context, String value, int sp, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setMaxLines(3);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private static Drawable pressable(int pressed) {
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(pressed));
        states.addState(new int[0], new ColorDrawable(Color.TRANSPARENT));
        return states;
    }

    private static void copyName(Context context, String name) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText(name, name));
            // Android 13 and later show their own confirmation.
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, Strings.format("Copied %s", name), Toast.LENGTH_SHORT).show();
        } catch (RuntimeException e) {
            Logger.d("chat info: copy failed: " + e);
        }
    }

    /**
     * Whether Lurk may load {@code url} itself: an image made on the device (a pronoun badge), or one on a
     * third-party emote CDN or at an address a badge list named. Never Twitch's hosts.
     */
    static boolean fetchable(String url) {
        return url != null && (url.startsWith("data:") || TwitchImageCache.wants(url));
    }

    /** A still copy of {@code shown} at the size the chat line draws it; the sheet's image view enlarges it. */
    private static Drawable snapshot(Context context, Drawable shown) {
        try {
            if (shown == null) return null;
            android.graphics.Rect bounds = shown.getBounds();
            int width = bounds.width();
            int height = bounds.height();
            if (width <= 0 || height <= 0 || width > 1024 || height > 1024) return null;
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.translate(-bounds.left, -bounds.top);
            shown.draw(canvas);
            return new BitmapDrawable(context.getResources(), bitmap);
        } catch (RuntimeException | OutOfMemoryError e) {
            Logger.d("chat info: no copy of the line's image: " + e);
            return null;
        }
    }

    /** Loads a larger copy of {@code url} in the background into {@code view}, while the sheet is up. */
    private static void load(String url, ImageView view, Dialog dialog) {
        Handler main = Guarded.handler("chat info");
        Context context = view.getContext();
        TwitchThirdParty.run("chat info image", () -> {
            Drawable drawable = decode(context, bytes(larger(url)));
            if (drawable == null && !larger(url).equals(url)) drawable = decode(context, bytes(url));
            if (drawable == null) return;
            Drawable image = drawable;
            main.post(() -> {
                if (!dialog.isShowing()) return;
                view.setImageDrawable(image);
                if (Build.VERSION.SDK_INT >= 28 && image instanceof android.graphics.drawable.AnimatedImageDrawable) {
                    ((android.graphics.drawable.AnimatedImageDrawable) image).start();
                }
            });
        });
    }

    private static byte[] bytes(String url) {
        try {
            if (url.startsWith("data:")) {
                int comma = url.indexOf(',');
                return comma < 0 || !url.substring(0, comma).endsWith(";base64") ? null
                        : Base64.decode(url.substring(comma + 1), Base64.DEFAULT);
            }
            // Only what the image cache keeps: the third-party CDNs and the addresses the badge lists named.
            if (!TwitchImageCache.wants(url)) return null;
            byte[] cached = TwitchImageCache.get(url);
            if (cached != null) return cached;
            byte[] loaded = TwitchThirdParty.getBytes(url, MAX_IMAGE_BYTES);
            TwitchImageCache.put(url, loaded);
            return loaded;
        } catch (Exception e) {
            Logger.d("chat info: image " + url + " unavailable: " + e);
            return null;
        }
    }

    private static Drawable decode(Context context, byte[] bytes) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                return android.graphics.ImageDecoder.decodeDrawable(
                        android.graphics.ImageDecoder.createSource(ByteBuffer.wrap(bytes)));
            }
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            return bitmap == null ? null : new BitmapDrawable(context.getResources(), bitmap);
        } catch (Exception e) {
            Logger.d("chat info: image undecodable: " + e);
            return null;
        }
    }

    private static int dp(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics()));
    }

    /** Two overlapping rounded squares, the usual copy icon, drawn in code. */
    private static final class CopyIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CopyIcon(int color, float stroke) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
        }

        @Override
        public void draw(Canvas canvas) {
            float size = getBounds().width();
            float stroke = paint.getStrokeWidth();
            float box = size * 0.68f;
            float radius = size * 0.12f;
            float left = getBounds().left + stroke / 2;
            float top = getBounds().top + stroke / 2;
            canvas.drawRoundRect(new RectF(left + size - box - stroke, top + size - box - stroke,
                    left + size - stroke, top + size - stroke), radius, radius, paint);
            canvas.drawRoundRect(new RectF(left, top, left + box, top + box), radius, radius, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A five-pointed star, drawn in code: an outline, or filled for an emote that is a favorite. */
    static final class StarIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();

        StarIcon(int color, float stroke, boolean filled) {
            paint.setColor(color);
            paint.setStyle(filled ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float size = getBounds().width();
            float centerX = getBounds().left + size / 2;
            float centerY = getBounds().top + size / 2 + size * 0.04f;
            float outer = size / 2 - paint.getStrokeWidth() / 2;
            float inner = outer * 0.42f;
            path.rewind();
            for (int i = 0; i < 10; i++) {
                double angle = Math.PI * i / 5 - Math.PI / 2;
                float radius = i % 2 == 0 ? outer : inner;
                float x = centerX + radius * (float) Math.cos(angle);
                float y = centerY + radius * (float) Math.sin(angle);
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void fail(Exception e) {
        if (loggedFailure) return;
        loggedFailure = true;
        Logger.d("chat info: failed: " + e);
    }
}
