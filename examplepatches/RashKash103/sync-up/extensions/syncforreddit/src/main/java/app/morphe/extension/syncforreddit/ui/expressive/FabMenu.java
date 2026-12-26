package app.morphe.extension.syncforreddit.ui.expressive;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * More actions on the floating button as Material 3 Expressive's floating button menu: each a
 * pill of its own, 56dp tall, holding its icon and its name, stacked 4dp apart above the button
 * and lined up with its end.
 *
 * <p>Where <i>Menu opens on tap</i> is on, the menu is closed until the button is tapped, as
 * Material's is: the button shows a plus, the items rise out of the button one after another,
 * and the plus turns into a close icon. The button's own action is the item nearest it, so
 * nothing it did is lost. An item closes the menu as it is carried out, and so does a tap anywhere else, the close
 * button, or the button going away. Turned off, the items are always shown, as the actions always
 * were.
 */
public final class FabMenu {
    private FabMenu() {}

    /** @return Whether the button's actions are drawn as a menu. */
    public static boolean on() {
        return ExpressiveConfig.styled() && ExpressiveConfig.fabMenu;
    }

    /** @return Whether the menu is closed until the button is tapped. */
    public static boolean opensOnTap() {
        return on() && ExpressiveConfig.fabMenuOnTap;
    }

    /** One menu that opens and closes: its items, the button, and what the button wore. */
    private static final class Menu {
        final java.util.List<View> items = new java.util.ArrayList<>();
        ImageView button;
        android.graphics.drawable.Drawable icon;
        GradientDrawable shape;
        /** The button's corner at rest, and the corner it has now. */
        float corner;
        float now;
        boolean open;
        @androidx.annotation.Nullable View catcher;
        @androidx.annotation.Nullable android.animation.ValueAnimator turn;
    }

    private static final java.util.Map<View, Menu> menus = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Material's emphasized easing, decelerating, for what comes onto the screen. */
    private static final android.view.animation.Interpolator ENTER =
            new android.view.animation.PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    /** And accelerating, for what leaves it. */
    private static final android.view.animation.Interpolator LEAVE =
            new android.view.animation.PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    /**
     * Makes a menu of the column: its items closed, and the button opening and closing them.
     * The items are given nearest the button last, as they are stacked.
     */
    public static void closes(LinearLayout surface, java.util.List<View> items, ImageView button,
            Runnable longPress) {
        Menu menu = new Menu();
        menu.items.addAll(items);
        menu.button = button;
        // A plus while the menu is closed, as Material's is: the button opens the menu now, so
        // its own action's icon (Saved, say) read as that action and then opened something else.
        // The action itself is the item nearest the button.
        android.graphics.drawable.Drawable plus = icon(button, "outline_add_24");
        if (plus != null) button.setImageDrawable(plus);
        button.setContentDescription(menuDescription);
        menu.icon = button.getDrawable();
        for (View item : items) item.setVisibility(View.GONE);
        android.graphics.drawable.Drawable behind = button.getBackground();
        if (behind instanceof RippleDrawable && ((RippleDrawable) behind).getNumberOfLayers() > 0
                && ((RippleDrawable) behind).getDrawable(0) instanceof GradientDrawable) {
            menu.shape = (GradientDrawable) ((RippleDrawable) behind).getDrawable(0);
            // As button() rounds it; the drawing's own corner cannot be read below Android 7.
            int size = button.getLayoutParams() != null ? button.getLayoutParams().width : 0;
            float density = button.getResources().getDisplayMetrics().density;
            menu.corner = (size >= 72 * density ? 20 : 16) * density;
            menu.now = menu.corner;
        }
        button.setOnClickListener(view -> toggle(surface));
        button.setOnLongClickListener(view -> {
            if (menu.open) return false;
            longPress.run();
            return true;
        });
        menus.put(surface, menu);
    }

    /** @return Whether this column is a menu that is open. */
    public static boolean isOpen(View surface) {
        Menu menu = menus.get(surface);
        return menu != null && menu.open;
    }

    private static void toggle(LinearLayout surface) {
        Menu menu = menus.get(surface);
        if (menu == null) return;
        app.morphe.extension.syncforreddit.ui.haptics.Haptics.button(surface);
        if (menu.open) close(surface);
        else open(surface);
    }

    private static void open(LinearLayout surface) {
        Menu menu = menus.get(surface);
        if (menu == null || menu.open) return;
        menu.open = true;
        float density = surface.getResources().getDisplayMetrics().density;
        catchTapsAround(surface, menu);
        // Nearest the button first, each a beat after the one below it.
        int count = menu.items.size();
        for (int at = count - 1; at >= 0; at--) {
            View item = menu.items.get(at);
            item.animate().cancel();
            item.setVisibility(View.VISIBLE);
            item.setAlpha(0f);
            item.setTranslationY(16 * density);
            item.setScaleX(0.85f);
            item.setScaleY(0.85f);
            item.setPivotY(item.getHeight() == 0 ? 28 * density : item.getHeight() / 2f);
            item.post(() -> item.setPivotX(item.getWidth()));
            item.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                    .setStartDelay((long) (count - 1 - at) * 30).setDuration(350)
                    .setInterpolator(ENTER).start();
        }
        morph(menu, true, density);
    }

    /** Closes a menu, animated, where it is open. */
    public static void close(View surface) {
        Menu menu = menus.get(surface);
        if (menu == null || !menu.open) return;
        menu.open = false;
        float density = surface.getResources().getDisplayMetrics().density;
        if (menu.catcher != null && menu.catcher.getParent() instanceof ViewGroup) {
            ((ViewGroup) menu.catcher.getParent()).removeView(menu.catcher);
        }
        menu.catcher = null;
        int count = menu.items.size();
        for (int at = 0; at < count; at++) {
            View item = menu.items.get(at);
            item.animate().cancel();
            item.animate().alpha(0f).translationY(8 * density).scaleX(0.9f).scaleY(0.9f)
                    .setStartDelay((long) at * 15).setDuration(150).setInterpolator(LEAVE)
                    .withEndAction(() -> {
                        if (!menu.open) item.setVisibility(View.GONE);
                    }).start();
        }
        morph(menu, false, density);
    }

    /** Takes a menu away at once, where its column is being taken away. */
    public static void forget(View surface) {
        Menu menu = menus.remove(surface);
        if (menu != null && menu.catcher != null
                && menu.catcher.getParent() instanceof ViewGroup) {
            ((ViewGroup) menu.catcher.getParent()).removeView(menu.catcher);
        }
    }

    /**
     * A clear view across the screen under the menu, which closes it when anything else is
     * touched, and takes that touch, as a menu does: tapping a post beside an open menu closes
     * the menu rather than opening the post.
     */
    private static void catchTapsAround(LinearLayout surface, Menu menu) {
        // Over the window's content rather than among the button's neighbors: Sync's
        // coordinator moves its floating button for a view added beside it, and the menu,
        // which follows the button, then dropped off the screen for a few frames as it closed.
        View content = surface.getRootView().findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) content;
        View catcher = new View(surface.getContext());
        catcher.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int[] at = new int[2];
        catcher.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() != android.view.MotionEvent.ACTION_DOWN) return true;
            // A touch on the menu itself goes through to it.
            surface.getLocationOnScreen(at);
            float x = event.getRawX(), y = event.getRawY();
            if (x >= at[0] && x < at[0] + surface.getWidth() * surface.getScaleX()
                    && y >= at[1] && y < at[1] + surface.getHeight() * surface.getScaleY()) {
                return false;
            }
            close(surface);
            return true;
        });
        parent.addView(catcher, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        menu.catcher = catcher;
    }

    /** The button turning round with a close icon as the menu opens, and back as it closes. */
    private static void morph(Menu menu, boolean open, float density) {
        ImageView button = menu.button;
        // A plus is turned into its own cross and left there, so the two are one drawing; a
        // cross of another drawing's measure took over as the turn ended and snapped larger.
        boolean plus = menu.icon != null && isPlus(menu.icon);
        android.graphics.drawable.Drawable to = open ? (plus ? null : closeIcon(button)) : menu.icon;
        if (to != null || plus) {
            // The icon turns, not the button: turning the view turned its rounded square with it.
            button.animate().cancel();
            button.setRotation(0f);
            // What is showing turns an eighth, which makes a plus of the cross and a cross of
            // the plus, and the other icon takes over as it lands.
            android.graphics.drawable.Drawable from = plus ? menu.icon
                    : open ? menu.icon : closeIcon(button);
            if (from == null) from = to;
            android.graphics.drawable.RotateDrawable turning =
                    new android.graphics.drawable.RotateDrawable();
            turning.setDrawable(from);
            if (plus) {
                turning.setFromDegrees(open ? 0f : 45f);
                turning.setToDegrees(open ? 45f : 0f);
            } else {
                turning.setFromDegrees(0f);
                turning.setToDegrees(open ? 45f : -45f);
            }
            turning.setLevel(0);
            button.setImageDrawable(turning);
            if (menu.turn != null) menu.turn.cancel();
            android.animation.ValueAnimator turn = android.animation.ValueAnimator.ofInt(0, 10000);
            turn.setDuration(open ? 350 : 200);
            turn.setInterpolator(open ? ENTER : LEAVE);
            turn.addUpdateListener(a -> turning.setLevel((int) a.getAnimatedValue()));
            turn.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    // At rest it is the icon itself again, so nothing reads the wrapper; an open
                    // plus stays turned, as its own cross.
                    if (to != null && button.getDrawable() == turning && menu.turn == animation) {
                        button.setImageDrawable(to);
                    }
                }
            });
            menu.turn = turn;
            turn.start();
        }
        button.setContentDescription(open ? "Close" : menuDescription);
        GradientDrawable shape = menu.shape;
        if (shape == null) return;
        float round = button.getHeight() / 2f;
        float from = menu.now;
        float target = open ? round : menu.corner;
        android.animation.ValueAnimator corner = android.animation.ValueAnimator.ofFloat(from, target);
        corner.setDuration(open ? 350 : 200);
        corner.setInterpolator(open ? ENTER : LEAVE);
        corner.addUpdateListener(animation -> {
            float now = (float) animation.getAnimatedValue();
            menu.now = now;
            shape.setCornerRadius(now);
            if (button.getBackground() instanceof RippleDrawable) {
                android.graphics.drawable.Drawable mask =
                        ((RippleDrawable) button.getBackground()).findDrawableByLayerId(android.R.id.mask);
                if (mask instanceof GradientDrawable) ((GradientDrawable) mask).setCornerRadius(now);
            }
        });
        corner.start();
    }

    private static final String menuDescription = "Open the menu";

    /**
     * @return Whether the drawing is a plus: ink through the middle, along its two center lines
     * and nowhere else. Read off the drawing, since every icon set draws its own.
     */
    private static boolean isPlus(android.graphics.drawable.Drawable icon) {
        try {
            int n = 48;
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(n, n,
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.drawable.Drawable copy = icon.getConstantState() != null
                    ? icon.getConstantState().newDrawable().mutate() : icon;
            android.graphics.Rect was = copy.copyBounds();
            copy.setBounds(0, 0, n, n);
            copy.draw(new android.graphics.Canvas(bitmap));
            if (copy == icon) copy.setBounds(was);
            int c = n / 2;
            if (android.graphics.Color.alpha(bitmap.getPixel(c, c)) < 128) return false;
            int band = n / 8, arms = 0;
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    if (android.graphics.Color.alpha(bitmap.getPixel(x, y)) < 128) continue;
                    boolean across = Math.abs(y - c) <= band, down = Math.abs(x - c) <= band;
                    if (!across && !down) return false;
                }
            }
            // And it reaches out along all four arms.
            int reach = n / 4;
            if (android.graphics.Color.alpha(bitmap.getPixel(c - reach, c)) >= 128) arms++;
            if (android.graphics.Color.alpha(bitmap.getPixel(c + reach, c)) >= 128) arms++;
            if (android.graphics.Color.alpha(bitmap.getPixel(c, c - reach)) >= 128) arms++;
            if (android.graphics.Color.alpha(bitmap.getPixel(c, c + reach)) >= 128) arms++;
            bitmap.recycle();
            return arms == 4;
        } catch (Throwable ex) {
            return false;
        }
    }


    @androidx.annotation.Nullable
    private static android.graphics.drawable.Drawable closeIcon(ImageView button) {
        return icon(button, "outline_close_24");
    }

    /** One of Sync's icons, by name, in the menu's color, or nothing where it is not there. */
    @androidx.annotation.Nullable
    private static android.graphics.drawable.Drawable icon(ImageView button, String name) {
        try {
            int id = app.morphe.extension.shared.ResourceUtils.getIdentifier(
                    app.morphe.extension.shared.ResourceType.DRAWABLE, name);
            if (id == 0) return null;
            android.graphics.drawable.Drawable icon =
                    button.getContext().getDrawable(id).mutate();
            icon.setTintList(tint());
            return icon;
        } catch (Throwable ex) {
            return null;
        }
    }

    private static int fill() {
        int fill = Bars.fabFill();
        return fill != 0 ? fill : Colors.primaryContainer(ExpressiveLook.dark());
    }

    private static int ink() {
        int ink = Bars.fabInk();
        return ink != 0 ? ink : Colors.onPrimaryContainer(ExpressiveLook.dark());
    }

    /** @return The icons' color in the menu. */
    public static ColorStateList tint() {
        return ColorStateList.valueOf(ink());
    }

    /**
     * Lays the menu's column out: clear, its items against its end, 4dp apart, with room past
     * the button's end and foot for its shadow. The screen clips the column to its bounds, so a
     * column ending where the button ends cut the button's shadow off square.
     */
    public static void column(LinearLayout surface) {
        surface.setBackground(null);
        surface.setGravity(Gravity.END | Gravity.BOTTOM);
        surface.setElevation(0f);
        surface.setClipChildren(false);
        surface.setClipToPadding(false);
        int room = room(surface.getContext());
        surface.setPadding(0, 0, room, room);
    }

    /** The room left past the button's end and foot for its shadow, in pixels. */
    public static int room(Context context) {
        return Math.round(SHADOW_ROOM_DP * context.getResources().getDisplayMetrics().density);
    }

    private static final float SHADOW_ROOM_DP = 10f;

    /** The button below the menu: Material's rounded square, 16dp at 56dp and 20dp larger. */
    public static android.graphics.drawable.Drawable button(Context context, int size) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill());
        shape.setCornerRadius((size >= 72 * density ? 20 : 16) * density);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius((size >= 72 * density ? 20 : 16) * density);
        return new RippleDrawable(
                ColorStateList.valueOf(Colors.withAlpha(ink(), 0x1F)), shape, mask);
    }

    /** An action as an item of the menu: its icon, already made, and its name beside it. */
    public static View item(Context context, ImageView icon, String name) {
        float density = context.getResources().getDisplayMetrics().density;
        int tall = Math.round(56 * density);
        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int side = Math.round(24 * density);
        pill.setPadding(Math.round(16 * density), 0, side, 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill());
        shape.setCornerRadius(tall / 2f);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(tall / 2f);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Colors.withAlpha(ink(), 0x1F)), shape, mask));
        pill.setElevation(6 * density);
        LinearLayout.LayoutParams around = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, tall);
        around.bottomMargin = Math.round(4 * density);
        pill.setLayoutParams(around);
        int iconSize = Math.round(24 * density);
        icon.setPadding(0, 0, 0, 0);
        icon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
        icon.setImageTintList(tint());
        icon.setClickable(false);
        pill.addView(icon);
        TextView label = new TextView(context);
        label.setText(name == null ? "" : name.replace('\n', ' '));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(ink());
        label.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
        LinearLayout.LayoutParams words = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        words.leftMargin = Math.round(8 * density);
        pill.addView(label, words);
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription(label.getText());
        return pill;
    }
}
