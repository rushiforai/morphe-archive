package app.template.extension.zalo.modernui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The floating look of the Modern UI chat header: a round back block, a block with the avatar, name and status,
 * and a round "more" block whose menu holds every header button. The messages scroll behind them.
 *
 * <p>Zalo's bar stays in place and keeps working. The blocks are drawn behind it (the "more" block in front), its
 * parts are only shifted into them, and the container of its trailing buttons is INVISIBLE: each button keeps
 * the visibility Zalo gives it, which is what the menu lists, and a tap in the menu clicks the button itself.
 *
 * <p>The list is not moved either. Banners, the sticky date, jump buttons and the saved scroll position all depend
 * on its place, so it only draws past its top edge: it lays out extra rows above it ({@link #extraSpace}), and its
 * clip is extended up to the top of the screen.
 */
final class FloatingHeader {
    private static final String TAG = "FloatingHeader";
    private static final int BLOCK_DP = 44;
    private static final int BLOCK_BOTTOM_DP = 2;
    private static final int EDGE_DP = 10;
    private static final int GAP_DP = 8;
    /** From the middle block's edge to the avatar, and to the text at either side. */
    private static final int AVATAR_INSET_DP = 6;
    private static final int TEXT_INSET_START_DP = 18;
    private static final int TEXT_INSET_END_DP = 14;
    private static final int RED_DOT_DP = 8;
    private static final String HEADER_BUTTON = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";
    private static final String MORE_ICON = "zds_ic_more_vertical_line_24";

    /** Extra rows above the list, in px, by layout manager. Main thread only. */
    private static final Map<Object, Integer> EXTRA_SPACE = new WeakHashMap<>();

    private final ViewGroup bar;
    private final FrameLayout holder;
    private final ViewGroup frame;
    private final View list;
    private final WeakReference<Object> chatView;
    private final int overScrollMode;
    private final int middleId;
    private final int titleId;
    private final int trailingId;
    private final int[] location = new int[2];
    private final Rect clip = new Rect();

    private String madeFor;
    private ModernChat.Look look;
    private View scrim;
    private FrameLayout back;
    private FrameLayout middle;
    private FrameLayout more;
    private ImageView moreIcon;
    private View moreDot;
    private String moreShows;
    private HeaderMenu menu;
    private boolean swallowing;

    private FloatingHeader(ViewGroup bar, FrameLayout holder, ViewGroup frame, View list, Object chatView) {
        this.bar = bar;
        this.holder = holder;
        this.frame = frame;
        this.list = list;
        this.chatView = new WeakReference<>(chatView);
        overScrollMode = list.getOverScrollMode();
        middleId = id("actionbar_middle_container");
        titleId = id("actionbar_txtTitle");
        trailingId = id("actionbar_trailing_container");
    }

    /** Null in the mini chat (its window is not an Activity) and when the chat screen is not laid out as expected. */
    static FloatingHeader of(ViewGroup bar, Object chatView) {
        if (!(bar.getParent() instanceof FrameLayout)) return null;
        FrameLayout holder = (FrameLayout) bar.getParent();
        if (!(holder.getParent() instanceof ViewGroup)) return null;
        ViewGroup frame = (ViewGroup) holder.getParent();
        if (!(frame.getContext() instanceof Activity)) return null;
        int listId = bar.getResources().getIdentifier("chatlinelist", "id", bar.getContext().getPackageName());
        View list = listId == 0 ? null : frame.findViewById(listId);
        if (!(list instanceof ViewGroup) || list.getParent() != frame) {
            NezumiLog.w(Patch.MODERN_UI, TAG, "message list not found, keeping the flat header");
            return null;
        }
        return new FloatingHeader(bar, holder, frame, list, chatView);
    }

    /** {@code calculateExtraLayoutSpace} of the chat list: rows behind the header stay laid out. */
    static void extraSpace(Object layoutManager, int[] extra) {
        if (EXTRA_SPACE.isEmpty()) return;
        Integer space = EXTRA_SPACE.get(layoutManager);
        if (space != null) extra[0] = Math.max(extra[0], space);
    }

    // ==================== on and off ====================

    /** {@code themed}: the chat has a background of its own. The fade over it is dark, for white status bar icons. */
    void show(ModernChat.Look newLook, boolean themed) {
        look = newLook;
        String wanted = themed + "/" + look.dark + "/" + look.headerSurface + "/" + look.headerTitle;
        if (!wanted.equals(madeFor)) {
            removeBlocks();
            addBlocks(themed);
            madeFor = wanted;
        }
        // Above the blocks, which are raised for their shadow; the bar itself casts none.
        bar.setOutlineProvider(null);
        bar.setTranslationZ(back.getElevation());
        more.setTranslationZ(0f);
        bar.setOnTouchListener(this::onBarTouch);
        holder.setClipChildren(false);
        frame.setClipChildren(false);
        // Otherwise a row is not drawn at all while it lies entirely above the list's top edge.
        ((ViewGroup) list).setClipChildren(false);
        // The stretch at the end of a scroll draws the list through a layer of its own size, without those rows.
        list.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sync();
    }

    void hide() {
        if (menu != null) menu.dismiss();
        removeBlocks();
        madeFor = null;
        bar.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        bar.setTranslationZ(0f);
        bar.setOnTouchListener(null);
        holder.setClipChildren(true);
        frame.setClipChildren(true);
        ((ViewGroup) list).setClipChildren(true);
        list.setClipBounds(null);
        list.setOverScrollMode(overScrollMode);
        setExtraSpace(0);
        View trailing = child(trailingId);
        if (trailing != null) {
            if (trailing.getVisibility() == View.INVISIBLE) trailing.setVisibility(View.VISIBLE);
            setWidth(trailing, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        View text = text();
        if (text != null) setMargins(text, 0, 0);
        View leading = bar.getChildAt(0);
        if (leading != null) {
            leading.setTranslationX(0f);
            leading.setOnTouchListener(null);
        }
    }

    void onDetached() {
        if (menu != null) menu.dismiss();
    }

    private void addBlocks(boolean themed) {
        Context context = bar.getContext();
        scrim = new View(context);
        int surface = look.headerSurface & 0x00FFFFFF;
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            themed ? new int[] { 0x99000000, 0x4D000000, 0 }
                : new int[] { 0xFF000000 | surface, 0xBC000000 | surface, surface }));
        // Sized by sync(): a plain View that matches a wrapping parent would stretch it over the whole screen.
        holder.addView(scrim, 0, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bar.getHeight()));
        back = block(1, BLOCK_DP, Gravity.BOTTOM | Gravity.LEFT, EDGE_DP, 0);
        int beside = EDGE_DP + BLOCK_DP + GAP_DP;
        middle = block(2, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM, beside, beside);
        more = block(holder.getChildCount(), BLOCK_DP, Gravity.BOTTOM | Gravity.RIGHT, 0, EDGE_DP);
        moreIcon = new ImageView(context);
        moreIcon.setScaleType(ImageView.ScaleType.CENTER);
        more.addView(moreIcon, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        moreDot = HeaderMenu.redDot(context);
        more.addView(moreDot, redDotParams(context));
        more.setOnClickListener(view -> onMore());
        more.setOnTouchListener((view, event) -> press(event, view, null));
        moreShows = null;
    }

    private FrameLayout block(int index, int widthDp, int gravity, int leftDp, int rightDp) {
        LiquidGlassView block = HeaderSurface.create(bar.getContext(), look, frame, list, false);
        block.setCornerRadius(dp(BLOCK_DP) / 2f);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(widthDp < 0 ? widthDp : dp(widthDp), dp(BLOCK_DP), gravity);
        params.setMargins(dp(leftDp), 0, dp(rightDp), dp(BLOCK_BOTTOM_DP));
        holder.addView(block, index, params);
        return block;
    }

    static FrameLayout.LayoutParams redDotParams(Context context) {
        int size = ZaloUi.px(context, RED_DOT_DP);
        FrameLayout.LayoutParams dot = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.RIGHT);
        dot.topMargin = dot.rightMargin = ZaloUi.px(context, RED_DOT_DP + 1);
        return dot;
    }

    private void removeBlocks() {
        if (menu != null) menu.dismiss();
        for (View view : new View[] { scrim, back, middle, more }) {
            if (view != null) holder.removeView(view);
        }
        scrim = back = middle = more = null;
    }

    // ==================== keeping up with Zalo ====================

    /** Runs on every layout and before every draw; changes a view only when it is not as it should be. */
    void sync() {
        if (more == null) return;
        boolean shown = bar.getVisibility() == View.VISIBLE;
        List<View> buttons = buttons();
        setShown(scrim, shown);
        setHeight(scrim, bar.getHeight());
        setShown(back, shown);
        setShown(middle, shown);
        setShown(more, shown && !buttons.isEmpty() && menu == null);
        if (menu != null && !bar.isShown()) menu.dismiss();

        syncBar(!buttons.isEmpty());
        syncMore(buttons);

        clip.set(0, -list.getTop(), list.getWidth(), list.getHeight());
        if (!clip.equals(list.getClipBounds())) list.setClipBounds(clip);
        setExtraSpace(bar.getHeight());
    }

    /** Shifts the back button, avatar and texts of Zalo's bar into the blocks. */
    private void syncBar(boolean hasMore) {
        View trailing = child(trailingId);
        if (trailing != null) {
            if (trailing.getVisibility() == View.VISIBLE) trailing.setVisibility(View.INVISIBLE);
            setWidth(trailing, hasMore ? dp(EDGE_DP + BLOCK_DP + GAP_DP + TEXT_INSET_END_DP) - bar.getPaddingRight() : 0);
        }
        if (middle.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            int right = hasMore ? dp(EDGE_DP + BLOCK_DP + GAP_DP) : dp(EDGE_DP);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) middle.getLayoutParams();
            if (params.rightMargin != right) {
                params.rightMargin = right;
                middle.setLayoutParams(params);
            }
        }
        View text = text();
        if (text == null) return;
        int index = bar.indexOfChild(text);
        View before = index > 0 ? bar.getChildAt(index - 1) : null;
        View avatar = before instanceof FrameLayout && before.getTag() == ModernChatHeader.AVATAR_TAG
            && before.getVisibility() == View.VISIBLE ? before : null;
        int used = bar.getPaddingLeft();
        for (int child = 0; child < index; child++) {
            View view = bar.getChildAt(child);
            if (view == before && view.getTag() == ModernChatHeader.AVATAR_TAG || view.getVisibility() == View.GONE) continue;
            if (view.getWidth() == 0) return; // Not laid out yet.
            if (child == 0) {
                float centered = dp(EDGE_DP) + dp(BLOCK_DP) / 2f - (view.getLeft() + view.getWidth() / 2f);
                if (view.getTranslationX() != centered) view.setTranslationX(centered);
                view.setOnTouchListener((button, event) -> press(event, back, button));
            }
            used += view.getWidth();
        }
        int block = dp(EDGE_DP + BLOCK_DP + GAP_DP);
        int endMargin = hasMore ? 0 : dp(EDGE_DP + TEXT_INSET_END_DP) - bar.getPaddingRight();
        if (avatar != null) {
            setMargins(avatar, block + dp(AVATAR_INSET_DP) - used, dp(ChatStyle.HEADER_AVATAR_END_DP));
            setMargins(text, 0, endMargin);
        } else {
            setMargins(text, block + dp(TEXT_INSET_START_DP) - used, endMargin);
        }
    }

    /** One button needs no menu: the block then is that button. */
    private void syncMore(List<View> buttons) {
        if (buttons.isEmpty()) return;
        View only = buttons.size() == 1 ? buttons.get(0) : null;
        boolean dot = false;
        for (View button : buttons) dot |= hasRedDot(button);
        setShown(moreDot, dot);
        String wanted = only == null ? "menu" : System.identityHashCode(only) + "/" + System.identityHashCode(iconOf(only));
        if (wanted.equals(moreShows)) return;
        moreShows = wanted;
        moreIcon.setImageDrawable(only == null ? dotsIcon() : iconCopy(only));
        more.setContentDescription(only == null ? ModernChatHeader.moreLabel(bar.getContext()) : label(only));
    }

    private void setExtraSpace(int space) {
        try {
            Object layoutManager = list.getClass().getMethod("getLayoutManager").invoke(list);
            if (layoutManager == null) return;
            Integer old = space == 0 ? EXTRA_SPACE.remove(layoutManager) : EXTRA_SPACE.put(layoutManager, space);
            if ((old == null ? 0 : old) != space) list.requestLayout();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "messages do not scroll behind the header", failure);
        }
    }

    // ==================== touch ====================

    /** The whole bar opens the chat info in Zalo; here only the middle block does. */
    private boolean onBarTouch(View view, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            swallowing = event.getX() < middle.getLeft() || event.getX() > middle.getRight() || event.getY() < middle.getTop();
        }
        if (!swallowing) press(event, middle, null);
        return swallowing;
    }

    /** The touched block gives a little and springs back. */
    private static boolean press(MotionEvent event, View block, View content) {
        int action = event.getActionMasked();
        if (block == null) return false;
        if (action == MotionEvent.ACTION_DOWN) {
            scale(block, block.getWidth() > 2 * block.getHeight() ? 0.98f : 0.88f, 90L, null);
            if (content != null) scale(content, 0.88f, 90L, null);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            scale(block, 1f, 380L, new OvershootInterpolator(3f));
            if (content != null) scale(content, 1f, 380L, new OvershootInterpolator(3f));
        }
        return false;
    }

    private static void scale(View view, float scale, long duration, OvershootInterpolator interpolator) {
        view.animate().scaleX(scale).scaleY(scale).setDuration(duration).setInterpolator(interpolator).start();
    }

    // ==================== menu ====================

    private void onMore() {
        try {
            List<View> buttons = buttons();
            if (buttons.isEmpty() || menu != null) return;
            if (buttons.size() == 1) {
                buttons.get(0).performClick();
                return;
            }
            openMenu(buttons);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.MODERN_UI, TAG, "header menu failed", failure);
            if (menu != null) menu.dismiss();
        }
    }

    private void openMenu(List<View> buttons) {
        View window = bar.getRootView();
        if (!(window instanceof FrameLayout)) return;
        List<HeaderMenu.Item> items = new ArrayList<>();
        for (View button : buttons) items.add(new HeaderMenu.Item(button, iconCopy(button), label(button), hasRedDot(button)));
        more.animate().cancel();
        more.setScaleX(1f);
        more.setScaleY(1f);
        more.getLocationInWindow(location);
        Rect origin = new Rect(location[0], location[1], location[0] + more.getWidth(), location[1] + more.getHeight());
        menu = new HeaderMenu((ViewGroup) window, HeaderSurface.create(bar.getContext(), look, frame, list, false),
            HeaderSurface.create(bar.getContext(), look, frame, list, true),
            look, items, dotsIcon(), origin, () -> {
                menu = null;
                if (more != null) more.setVisibility(View.VISIBLE);
            });
        menu.show((ViewGroup) window);
        // show() may have closed it already (no window).
        if (menu != null) more.setVisibility(View.INVISIBLE);
    }

    /** What Zalo and the other patches show in the header right now, in their order. */
    private List<View> buttons() {
        List<View> buttons = new ArrayList<>();
        View trailing = child(trailingId);
        if (!(trailing instanceof ViewGroup) || trailing.getVisibility() == View.GONE) return buttons;
        ViewGroup group = (ViewGroup) trailing;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child.getVisibility() == View.VISIBLE && HEADER_BUTTON.equals(child.getClass().getName())) buttons.add(child);
        }
        return buttons;
    }

    /** The button's own description, except where Zalo has none or a whole sentence. */
    private CharSequence label(View button) {
        boolean vi = ZaloEnv.isVietnamese(Patch.MODERN_UI, bar.getContext());
        if (button == field("y4")) return vi ? "Tuỳ chọn" : "Options";
        CharSequence own = button.getContentDescription();
        if (own != null && own.length() > 0) return own;
        if (button == field("D4")) return "Mini app";
        if (button == field("G4")) return vi ? "Đổi kiểu xem" : "Change view";
        return vi ? "Thông tin" : "Information";
    }

    /** A {@code ChatViewActionBarButton} field of the ChatView, by its obfuscated name in 26.12.01. */
    private Object field(String name) {
        Object owner = chatView.get();
        try {
            return owner == null ? null : owner.getClass().getField(name).get(owner);
        } catch (ReflectiveOperationException missing) {
            return null;
        }
    }

    private static boolean hasRedDot(View button) {
        try {
            return (Boolean) button.getClass().getMethod("getEnableRedDot").invoke(button);
        } catch (ReflectiveOperationException | RuntimeException missing) {
            return false;
        }
    }

    // ==================== icons ====================

    private static Drawable iconOf(View button) {
        return ((TextView) button).getCompoundDrawables()[0];
    }

    /** A copy: the original keeps its bounds and callback. */
    private Drawable iconCopy(View button) {
        Drawable icon = iconOf(button);
        if (icon == null) return null;
        Resources resources = bar.getResources();
        Drawable copy;
        if (icon.getConstantState() != null) {
            copy = icon.getConstantState().newDrawable(resources).mutate();
        } else {
            int size = dp(24);
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Rect bounds = icon.copyBounds();
            icon.setBounds(0, 0, size, size);
            icon.draw(new Canvas(bitmap));
            icon.setBounds(bounds);
            copy = new BitmapDrawable(resources, bitmap);
        }
        copy.setTint(look.headerTitle);
        return copy;
    }

    private Drawable dotsIcon() {
        Context context = bar.getContext();
        int icon = context.getResources().getIdentifier(MORE_ICON, "drawable", context.getPackageName());
        Drawable dots = icon == 0 ? null : context.getDrawable(icon);
        if (dots == null) return null;
        dots = dots.mutate();
        dots.setTint(look.headerTitle);
        return dots;
    }

    // ==================== views ====================

    private View child(int id) {
        return id == 0 ? null : bar.findViewById(id);
    }

    /** The bar's child with the name: the container of title and subtitle, or the title alone. */
    private View text() {
        View container = child(middleId);
        if (container != null && container.getParent() == bar) return container;
        View title = child(titleId);
        return title != null && title.getParent() == bar ? title : null;
    }

    private static void setShown(View view, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.INVISIBLE;
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    private static void setWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null || params.width == width) return;
        params.width = width;
        view.setLayoutParams(params);
    }

    private static void setHeight(View view, int height) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.height == height) return;
        params.height = height;
        view.setLayoutParams(params);
    }

    private static void setMargins(View view, int left, int right) {
        if (!(view.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        if (params.leftMargin == left && params.rightMargin == right) return;
        params.setMargins(left, params.topMargin, right, params.bottomMargin);
        view.setLayoutParams(params);
    }

    private int id(String name) {
        Context context = bar.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    private int dp(int value) {
        return ZaloUi.px(bar.getContext(), value);
    }
}
