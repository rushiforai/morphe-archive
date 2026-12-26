package app.noam.extension.bump;

import android.animation.LayoutTransition;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stickers friends send land in small lines in the top-left corner instead of Bump's full-screen takeover:
 * "(picture) Name sent (sticker) x12", one line per friend and sticker, counting up as each one comes in. A line
 * leaves after a few quiet seconds. Tapping it leaves too, and tells the friend their stickers were received;
 * nothing else does. A sticker shown once isn't shown again, also after a restart.
 */
public final class FriendStickers {
    static final String KEY = "friend_stickers_on_side";
    private static final String SEEN_KEY = "friend_stickers_seen";
    private static final int SEEN_MAX = 1000;
    private static final int MAX_LINES = 4;
    private static final long HIDE_AFTER_MS = 8000;
    private static final int IMAGE_ATTEMPTS = 3;
    private static final long IMAGE_RETRY_MS = 1500;

    // Bump writes ids as unsigned numbers.
    // UserInfo(userUid=.., .., firstName=.., lastName=.., avatarId=AvatarId(id=..), ..
    private static final Pattern UID = Pattern.compile("userUid=\\D*?(\\d+)");
    private static final Pattern FIRST_NAME = Pattern.compile("firstName=(.*?), lastName=");
    private static final Pattern AVATAR = Pattern.compile("avatarId=AvatarId\\(id=(\\d+)");
    // SuperSendEvent(eventId=SuperSendEventId(id=..), authorUserUid=.., superSendId=StickerSuperSendId(..), sentAt=..
    private static final Pattern EVENT = Pattern.compile("eventId=\\D*?(\\d+)");
    private static final Pattern AUTHOR = Pattern.compile("authorUserUid=\\D*?(\\d+)");
    private static final Pattern SENT = Pattern.compile("superSendId=(.*?), sentAt=");

    private static final Map<Long, Friend> FRIENDS = new ConcurrentHashMap<>();
    /** Friends whose stickers wait for their name. */
    private static final Set<Long> NAMELESS = ConcurrentHashMap.newKeySet();
    private static final Map<Class<?>, Method> EMIT = new ConcurrentHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Events shown before (oldest first), and the ones waiting for their line. */
    private static LinkedHashSet<String> seen;
    private static final Set<String> QUEUED = new HashSet<>();

    // Main thread only from here on.
    private static final Map<String, Line> LINES = new LinkedHashMap<>();
    private static final Map<Long, Bitmap> PICTURES = recent(30);
    private static LinearLayout box;
    private static Activity host;

    private static final class Friend {
        final String name;
        final long avatar;

        Friend(String name, long avatar) {
            this.name = name;
            this.avatar = avatar;
        }
    }

    private static final class Line {
        final String key;
        final long author;
        final String sent;
        final List<Object> events = new ArrayList<>();
        final List<String> ids = new ArrayList<>();
        int count;
        /** Null until the line is on the screen. */
        View view;
        TextView sentence;
        TextView number;
        TextView initial;
        ImageView picture;
        ImageView image;
        final Runnable hide = () -> leave(this);

        Line(String key, long author, String sent) {
            this.key = key;
            this.author = author;
            this.sent = sent;
        }
    }

    private FriendStickers() {
    }

    private static <K, V> Map<K, V> recent(int max) {
        return new LinkedHashMap<K, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > max;
            }
        };
    }

    static boolean enabled() {
        return Utils.getBoolean(KEY, false);
    }

    /** Bump read a friend's info; its toString carries their uid, first name and picture id. */
    public static void user(Object info) {
        try {
            String text = String.valueOf(info);
            Matcher uid = UID.matcher(text);
            Matcher first = FIRST_NAME.matcher(text);
            if (!uid.find() || !first.find()) return;
            String name = first.group(1).trim();
            if (name.isEmpty() || name.equals("null")) return;
            Matcher avatar = AVATAR.matcher(text);
            long author = Long.parseUnsignedLong(uid.group(1));
            FRIENDS.put(author, new Friend(name, avatar.find() ? Long.parseUnsignedLong(avatar.group(1)) : 0));
            if (NAMELESS.remove(author)) MAIN.post(FriendStickers::showWaiting);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Stands in for Bump's emit(Show(event=SuperSendEvent(...))) that opens the takeover. Off: Bump's own emit
     * runs as before. On: the sticker is counted here and the takeover never hears about it, so Bump doesn't mark
     * it as received and hands it over again on every start; those are dropped here.
     */
    public static Object emit(Object collector, Object show, Object continuation) throws Throwable {
        String text = String.valueOf(show);
        Matcher author = AUTHOR.matcher(text);
        if (!enabled() || !author.find()) return forward(collector, show, continuation);
        Matcher event = EVENT.matcher(text);
        String id = event.find() ? event.group(1) : text;
        if (isNew(id)) {
            Matcher sent = SENT.matcher(text);
            String what = sent.find() ? sent.group(1) : "";
            long from = Long.parseUnsignedLong(author.group(1));
            Object received = field(show, "SuperSendEvent(");
            MAIN.post(() -> count(from, what, id, received));
        }
        // Anything but Bump's "suspended" marker means "done"; the caller only checks for that marker.
        return show;
    }

    /** Bump's screen is in front again. */
    static void appShown() {
        MAIN.post(FriendStickers::showWaiting);
    }

    /** Bump went to the background. */
    static void appHidden() {
        MAIN.post(FriendStickers::detach);
    }

    private static Object forward(Object collector, Object value, Object continuation) throws Throwable {
        Method emit = EMIT.computeIfAbsent(collector.getClass(), FriendStickers::emitMethod);
        try {
            return emit.invoke(collector, value, continuation);
        } catch (InvocationTargetException error) {
            throw error.getCause();
        }
    }

    private static Method emitMethod(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals("emit") && method.getParameterTypes().length == 2
                        && !Modifier.isStatic(method.getModifiers())) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new IllegalStateException("No emit on " + type);
    }

    private static LinkedHashSet<String> seen() {
        if (seen == null) {
            seen = new LinkedHashSet<>();
            for (String id : Utils.getString(SEEN_KEY, "").split(",")) if (!id.isEmpty()) seen.add(id);
        }
        return seen;
    }

    private static boolean isNew(String id) {
        synchronized (QUEUED) {
            return !seen().contains(id) && QUEUED.add(id);
        }
    }

    /** A line with these events is on the screen: they don't come back on the next start. */
    private static void remember(List<String> ids) {
        synchronized (QUEUED) {
            seen().addAll(ids);
            QUEUED.removeAll(ids);
            while (seen.size() > SEEN_MAX) seen.remove(seen.iterator().next());
            Utils.setString(SEEN_KEY, String.join(",", seen));
        }
    }

    private static void count(long author, String sent, String id, Object event) {
        String key = author + " " + sent;
        Line line = LINES.get(key);
        if (line == null) {
            line = new Line(key, author, sent);
            LINES.put(key, line);
        }
        line.count++;
        line.ids.add(id);
        if (event != null) line.events.add(event);
        if (line.view == null) {
            showWaiting();
            return;
        }
        remember(Collections.singletonList(id));
        write(line);
        line.number.animate().cancel();
        line.number.setScaleX(1.15f);
        line.number.setScaleY(1.15f);
        line.number.animate().scaleX(1).scaleY(1).setDuration(150);
        stay(line);
    }

    /** Puts waiting lines on the screen, oldest first: each once its friend's name is known and there's room. */
    private static void showWaiting() {
        int shown = 0;
        for (Line line : LINES.values()) if (line.view != null) shown++;
        for (Line line : LINES.values()) {
            if (line.view != null) continue;
            Friend friend = FRIENDS.get(line.author);
            if (friend == null) {
                NAMELESS.add(line.author);
                // The name can have come in between the two.
                friend = FRIENDS.get(line.author);
                if (friend == null) continue;
            }
            if (shown == MAX_LINES) return;
            Activity activity = Utils.resumedActivity();
            if (activity == null) return;
            attach(activity);
            show(activity, line, friend);
            shown++;
        }
    }

    private static void show(Activity activity, Line line, Friend friend) {
        line.view = row(activity, line, friend);
        write(line);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.dp(activity, 8);
        box.addView(line.view, params);
        line.view.setAlpha(0);
        line.view.setTranslationX(-Ui.dp(activity, 24));
        line.view.animate().alpha(1).translationX(0).setDuration(220).setInterpolator(new DecelerateInterpolator());
        remember(line.ids);
        stay(line);
        loadPicture(line, friend.avatar);
        loadImage(line);
    }

    private static void stay(Line line) {
        MAIN.removeCallbacks(line.hide);
        MAIN.postDelayed(line.hide, HIDE_AFTER_MS);
    }

    /** What the friend did, right before the picture of what. */
    private static String verb(Line line) {
        if (line.sent.equals("DrinkResponseSuperSendId(response=Accepted)")) return "accepted";
        if (line.sent.equals("DrinkResponseSuperSendId(response=Declined)")) return "declined";
        return "sent";
    }

    private static void write(Line line) {
        line.sentence.setText(verb(line));
        line.number.setText("x" + line.count);
        Friend friend = FRIENDS.get(line.author);
        String what = line.sent.startsWith("Hearts") ? "hearts" : line.sent.startsWith("Eyes") ? "eyes"
                : line.sent.startsWith("Drink") ? "a drink" : "a sticker";
        line.view.setContentDescription((friend == null ? "" : friend.name + " ") + verb(line) + " " + what + ", x" + line.count);
    }

    /** One line: picture, name, "sent", sticker, count. Dark see-through pill, so it reads on any map. */
    private static View row(Activity activity, Line line, Friend friend) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        // An English sentence, whatever the phone's language; a Hebrew name still reads right to left inside it.
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        int height = Ui.dp(activity, 44);
        row.setMinimumHeight(height);
        row.setPadding(Ui.dp(activity, 5), 0, Ui.dp(activity, 14), 0);
        row.setBackground(Ui.rounded(0xE61A1919, height / 2f));
        row.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
            markReceived(line);
            leave(line);
        });

        int size = Ui.dp(activity, 34);
        FrameLayout circle = new FrameLayout(activity);
        circle.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        circle.setClipToOutline(true);
        circle.setBackgroundColor(0xFF5E5B5A);
        // Until the picture is there, and for a friend without one.
        line.initial = Ui.text(activity, friend.name.substring(0, friend.name.offsetByCodePoints(0, 1)), 15, 0xFFFFFFFF, true);
        line.initial.setGravity(Gravity.CENTER);
        circle.addView(line.initial, new FrameLayout.LayoutParams(size, size));
        line.picture = new ImageView(activity);
        line.picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        circle.addView(line.picture, new FrameLayout.LayoutParams(size, size));
        row.addView(circle, new LinearLayout.LayoutParams(size, size));

        TextView name = Ui.text(activity, friend.name, 16, 0xFFFFFFFF, true);
        name.setTypeface(Ui.bold(activity));
        name.setSingleLine(true);
        name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        name.setPadding(Ui.dp(activity, 8), 0, 0, 0);
        row.addView(name);

        line.sentence = Ui.text(activity, "", 16, 0xFFFFFFFF, false);
        line.sentence.setTypeface(Ui.medium(activity));
        line.sentence.setSingleLine(true);
        line.sentence.setPadding(Ui.dp(activity, 5), 0, 0, 0);
        row.addView(line.sentence);

        line.image = new ImageView(activity);
        int side = Ui.dp(activity, 32);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(side, side);
        params.leftMargin = Ui.dp(activity, 6);
        row.addView(line.image, params);

        line.number = Ui.text(activity, "", 17, 0xFFFFFFFF, true);
        line.number.setTypeface(Ui.boldItalic(activity));
        line.number.setFontFeatureSettings("tnum");
        line.number.setSingleLine(true);
        line.number.setPadding(Ui.dp(activity, 6), 0, Ui.dp(activity, 2), 0);
        row.addView(line.number);

        // The name gives way first: the line ends before Bump's own buttons on the right.
        float rest = Ui.dp(activity, 5 + 34 + 5 + 38 + 8 + 14) + line.sentence.getPaint().measureText(verb(line))
                + line.number.getPaint().measureText("x9999");
        float room = Math.max(Ui.dp(activity, 64),
                activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 12 + 84 + 8) - rest);
        name.setText(TextUtils.ellipsize(friend.name, name.getPaint(), room, TextUtils.TruncateAt.END));
        return row;
    }

    /** The lines live in Bump's own window, above the map; only the lines themselves take touches. */
    private static void attach(Activity activity) {
        if (box != null && host == activity) return;
        detach();
        ViewGroup window = (ViewGroup) activity.getWindow().getDecorView();
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        column.setClipToPadding(false);
        WindowInsets insets = window.getRootWindowInsets();
        int bar = insets == null ? 0
                : insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
        // Level with Bump's profile button across the map.
        column.setPadding(Ui.dp(activity, 12), bar + Ui.dp(activity, 12), 0, 0);
        // The lines under one that left slide up into its place.
        LayoutTransition moves = new LayoutTransition();
        moves.disableTransitionType(LayoutTransition.APPEARING);
        moves.disableTransitionType(LayoutTransition.DISAPPEARING);
        moves.disableTransitionType(LayoutTransition.CHANGE_APPEARING);
        moves.setDuration(LayoutTransition.CHANGE_DISAPPEARING, 180);
        moves.setStartDelay(LayoutTransition.CHANGE_DISAPPEARING, 0);
        column.setLayoutTransition(moves);
        window.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        box = column;
        host = activity;
    }

    private static void loadPicture(Line line, long avatar) {
        if (avatar == 0) return;
        Bitmap known = PICTURES.get(avatar);
        if (known != null) {
            draw(line.picture, known);
            line.initial.setVisibility(View.GONE);
            return;
        }
        inBackground(() -> Bridge.picture(line.author, avatar, result -> {
            Bitmap picture = field(result, Bitmap.class);
            if (picture == null) return;
            MAIN.post(() -> {
                PICTURES.put(avatar, picture);
                draw(line.picture, picture);
                fadeIn(line.picture);
                // Bump's cutouts are see-through around the friend.
                line.initial.animate().alpha(0).setDuration(150);
            });
        }), null);
    }

    private static void draw(ImageView view, Bitmap picture) {
        view.setImageBitmap(picture);
        // Bump's cutouts are taller than wide, down to the chest: closer in, so the face is easy to see this small.
        boolean cutout = picture.getHeight() > picture.getWidth();
        view.setPivotX(view.getLayoutParams().width / 2f);
        view.setPivotY(view.getLayoutParams().height * 0.3f);
        view.setScaleX(cutout ? 1.5f : 1);
        view.setScaleY(cutout ? 1.5f : 1);
    }

    /** What the first field of this type holds, or null. */
    private static <T> T field(Object owner, Class<T> type) {
        if (owner == null) return null;
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (field.getType() != type) continue;
            try {
                field.setAccessible(true);
                return type.cast(field.get(owner));
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Bump's own pictures of what isn't a sticker, or null. */
    private static String artwork(Line line) {
        if (line.sent.startsWith("Hearts")) return "ic_super_send_heart_button";
        if (line.sent.startsWith("Eyes")) return "ic_super_send_eyes";
        if (line.sent.startsWith("Drink")) return "ic_super_send_beer";
        return null;
    }

    /**
     * The picture of what was sent. Bump's own image loader gets it by the sticker's uid, which covers every kind and
     * format it shows itself. Its video stickers can't be drawn here, so those show their still picture.
     */
    private static void loadImage(Line line) {
        String artwork = artwork(line);
        if (artwork != null) {
            Context context = line.image.getContext();
            line.image.setImageResource(context.getResources().getIdentifier(artwork, "drawable", context.getPackageName()));
            return;
        }
        Object uid = stickerUid(line.events.isEmpty() ? null : line.events.get(0));
        loadSticker(line, uid, 1);
    }

    private static void loadSticker(Line line, Object uid, int attempt) {
        Context context = line.image.getContext().getApplicationContext();
        int size = line.image.getLayoutParams().width;
        inBackground(() -> Bridge.image(context, uid, size, result -> {
            if (showImage(line, result)) return;
            Bridge.sticker(uid, found -> {
                Object still = Bridge.still(Bridge.variant(found));
                if (still == null) {
                    missing(line, uid, attempt);
                    return;
                }
                Bridge.image(context, still, size, stillResult -> {
                    if (!showImage(line, stillResult)) missing(line, uid, attempt);
                });
            });
        }), null);
    }

    /** Shows a plain sticker, and tries again: it may have been the network, or too early. */
    private static void missing(Line line, Object uid, int attempt) {
        MAIN.post(() -> {
            if (LINES.get(line.key) != line) return;
            if (line.image.getDrawable() == null) {
                line.image.setImageDrawable(new Ui.StickerIcon());
                fadeIn(line.image);
            }
            if (attempt < IMAGE_ATTEMPTS) MAIN.postDelayed(() -> {
                if (LINES.get(line.key) == line) loadSticker(line, uid, attempt + 1);
            }, IMAGE_RETRY_MS * attempt);
        });
    }

    /** False when Bump's loader failed, or has a video that only its own screens can draw. */
    private static boolean showImage(Line line, Object result) {
        Object image = Bridge.imageOf(result);
        Bitmap still = field(image, Bitmap.class);
        Drawable moving = field(image, Drawable.class);
        if (still == null && moving == null) return false;
        MAIN.post(() -> {
            if (still != null) line.image.setImageBitmap(still);
            else line.image.setImageDrawable(moving);
            fadeIn(line.image);
            if (moving instanceof Animatable) ((Animatable) moving).start();
        });
        return true;
    }

    private static void fadeIn(View view) {
        view.setAlpha(0);
        view.animate().alpha(1).setDuration(150);
    }

    private interface Work {
        void run() throws Throwable;
    }

    private static void inBackground(Work work, Runnable failed) {
        new Thread(() -> {
            try {
                work.run();
            } catch (Throwable error) {
                if (failed != null) failed.run();
            }
        }, "NoamStickerImage").start();
    }

    /** The first field of [owner] whose value Bump writes starting with [prefix]. */
    private static Object field(Object owner, String prefix) {
        if (owner == null) return null;
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(owner);
                if (value != null && String.valueOf(value).startsWith(prefix)) return value;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** The uid inside StickerSuperSendId(stickerUid=...), the only field it has. */
    private static Object stickerUid(Object event) {
        Object sent = field(event, "StickerSuperSendId(");
        if (sent == null) return null;
        for (Field field : sent.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
            try {
                field.setAccessible(true);
                return field.get(sent);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Tells the friend, only ever from a tap on their line. */
    private static void markReceived(Line line) {
        if (line.events.isEmpty() || Bridge.superSends == null) return;
        List<Object> events = new ArrayList<>(line.events);
        line.events.clear();
        Bridge.call(Bridge.superSends, Bridge.markAsRead(), events, result -> {
        });
    }

    private static void leave(Line line) {
        MAIN.removeCallbacks(line.hide);
        if (LINES.get(line.key) != line) return;
        LINES.remove(line.key);
        View view = line.view;
        view.setClickable(false);
        view.animate().alpha(0).translationX(-Ui.dp(view.getContext(), 24)).setDuration(180).withEndAction(() -> {
            if (view.getParent() != null) ((ViewGroup) view.getParent()).removeView(view);
            showWaiting();
        });
    }

    /** Takes the shown lines away; the ones still waiting come up when Bump is back. */
    private static void detach() {
        for (Line line : new ArrayList<>(LINES.values())) {
            if (line.view == null) continue;
            MAIN.removeCallbacks(line.hide);
            LINES.remove(line.key);
        }
        if (box != null && box.getParent() != null) ((ViewGroup) box.getParent()).removeView(box);
        box = null;
        host = null;
    }
}
