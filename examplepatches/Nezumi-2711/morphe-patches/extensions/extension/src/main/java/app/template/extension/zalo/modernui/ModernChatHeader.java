package app.template.extension.zalo.modernui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Modern UI chat header (phase 4): the chat's ZdsActionBar takes the flat theme background of the main
 * header (hairline at the bottom, no shadow), dark title, subtitle and icons in the Light theme, and a round
 * avatar of the contact or group (optional) between the back button and the name.
 *
 * <p>Zalo's own views stay where they are: the title and subtitle (the ones {@code ChatView.yc/zc/Ac/d8},
 * View online status privately and Custom accent color address) are only recoloured, and the avatar is one
 * more child of the bar placed in front of Zalo's middle container. Nothing is detached or replaced.
 *
 * <p>{@link #apply} is called at the end of {@code ChatView.Ub()} on its normal path, after Zalo and Custom accent
 * color have styled the bar, and again whenever Ub runs. A conversation with a Zalo chat theme (its own background,
 * gradient header, white title) gets the same header. Zalo writes the title and subtitle white at moments of its
 * own (the subtitle colour setter, typing chips ending), so while the header is active a pre-draw check puts the
 * colours back; buttons are tinted on each layout pass. The header lets go by itself when something else replaces
 * its background (Ub's post-feed or grey paths).
 *
 * <p>With "Floating chat header" on, the bar has no background of its own and {@link FloatingHeader} puts three
 * blocks behind its parts; colours and avatar work the same.
 */
public final class ModernChatHeader {
    private ModernChatHeader() { }

    /** Elevation of the modern chat header: its shadow over the messages. */
    private static final int HEADER_ELEVATION_DP = 4;
    private static final String TAG = "ModernChatHeader";
    private static final String ZDS_BUTTON = "com.zing.zalo.zdesign.component.Button";
    private static final String CHAT_HEADER_BUTTON = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";
    private static final String AVATAR_VIEW = "com.zing.zalo.ui.chat.rightmenu.v2.view.RightMenuHeaderAvatarView";
    /** The hairline under the header is half a dp, as the main header's. */
    private static final int DIVIDER_DP = 1;
    /** Tag of the avatar this class adds to the bar. */
    static final Object AVATAR_TAG = new Object();

    /** Bars that have been modernised, active or released. Main thread only (and {@link #owns} under the lock). */
    private static final WeakHashMap<View, Header> HEADERS = new WeakHashMap<>();
    private static Method tintMethod;
    private static boolean tintFailed;

    // ==================== hooks ====================

    /**
     * End of {@code ChatView.Ub()} (its normal path). {@code bar} is the ZdsActionBar, {@code themed} is
     * {@code ChatView.z3} and {@code theme} {@code ChatView.A3} (the conversation's Zalo chat theme, or null).
     * {@code chatView} is the screen itself.
     * Returns true when a Light-theme modern header is shown: the patch then asks for dark status bar icons. Over a
     * chat theme's background (floating header) they stay white, as Zalo has them.
     */
    public static boolean apply(View bar, boolean themed, Object theme, String conversationId,
            Object chatView) {
        try {
            if (!(bar instanceof ViewGroup)) return false;
            ModernChat.Look look = ModernChat.look(bar.getContext());
            Header header;
            synchronized (HEADERS) {
                header = HEADERS.get(bar);
            }
            if (!look.enabled) {
                if (header != null) header.release();
                return false;
            }
            if (header == null) {
                header = new Header((ViewGroup) bar);
                synchronized (HEADERS) {
                    HEADERS.put(bar, header);
                }
            }
            boolean ownBackground = themed && theme != null;
            header.activate(look, conversationId, chatView, ownBackground);
            return !look.dark && !(ownBackground && header.floating != null);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chat header failed, keeping Zalo's header", failure);
            return false;
        }
    }

    /**
     * Whether {@code view} is, or sits in, a chat header this class styles at the moment. Custom accent color asks
     * before it gives a header its foreground (it recolours white on any non-accent background).
     */
    public static boolean owns(View view) {
        View current = view;
        for (int depth = 0; current != null && depth < 6; depth++) {
            Header header;
            synchronized (HEADERS) {
                header = HEADERS.get(current);
            }
            if (header != null) return header.active;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    /** Whether {@code bar} is a floating header, whose menu already holds every button. */
    public static boolean floats(View bar) {
        Header header;
        synchronized (HEADERS) {
            header = HEADERS.get(bar);
        }
        return header != null && header.active && header.floating != null;
    }

    /** End of {@code LinearLayoutManagerFixed.R0} (calculateExtraLayoutSpace). */
    public static void extraSpace(Object layoutManager, int[] extra) {
        FloatingHeader.extraSpace(layoutManager, extra);
    }

    static String moreLabel(Context context) {
        return ZaloEnv.isVietnamese(Patch.MODERN_UI, context) ? "Thêm" : "More";
    }

    // ==================== state of one bar ====================

    private static final class Header implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup bar;
        private final WeakHashMap<Object, Integer> tinted = new WeakHashMap<>();
        private boolean active;
        private boolean listening;
        /** The floating look; null while the header is flat. */
        private FloatingHeader floating;
        private float stockElevation;
        /** The bar's holder, raised to cast the header's shadow over the list (null when not raised). */
        private View raisedHolder;
        private float holderElevation;
        private ViewOutlineProvider holderOutline;
        private Drawable background;
        private ModernChat.Look look;
        private ViewTreeObserver observer;
        private String conversation;
        private FrameLayout avatar;
        private String avatarFor;
        private boolean avatarFailed;
        private boolean showAvatar;
        /** Zalo's avatar module of a group still showing the default icon, until the group info is loaded. */
        private Object pendingGroupAvatar;
        private final int titleId;
        private final int subtitleId;
        private final int middleId;
        private final int pickerId;
        private final int pickerFragmentId;
        private final int previewId;
        private WeakReference<View> pickerFragment;
        private boolean pickerCovers;
        private final int[] pickerLoc = new int[2];
        private final int[] barLoc = new int[2];

        Header(ViewGroup bar) {
            this.bar = bar;
            titleId = id("actionbar_txtTitle");
            subtitleId = id("actionbar_txtSubTitle");
            middleId = id("actionbar_middle_container");
            pickerId = id("zalo_action_bar");
            pickerFragmentId = id("quick_picker_fragment");
            previewId = id("landing_page_black_background");
        }

        void activate(ModernChat.Look look, String conversationId, Object chatView, boolean themed) {
            this.look = look;
            this.conversation = conversationId;
            showAvatar = NezumiPrefs.bool(bar.getContext(), NezumiPrefs.SHOW_HEADER_AVATAR, true);
            if (!active) {
                stockElevation = bar.getElevation();
                active = true;
            }
            // A fresh drawable each time: Ub has just replaced the background with Zalo's own.
            showFloating(chatView, themed);
            background = floating != null ? new ColorDrawable(0) : flatBackground(look);
            bar.setBackground(background);
            bar.setElevation(0f);
            if (floating == null) raiseHolder();
            tinted.clear();
            if (!listening) {
                listening = true;
                bar.addOnAttachStateChangeListener(this);
            }
            watch();
            sync();
            tintButtons(bar);
            placeAvatar();
            if (floating != null) floating.sync();
        }

        private void showFloating(Object chatView, boolean themed) {
            FloatingHeader wanted = null;
            if (NezumiPrefs.bool(bar.getContext(), NezumiPrefs.FLOATING_CHAT_HEADER, true)) {
                wanted = floating != null ? floating : FloatingHeader.of(bar, chatView);
            }
            if (wanted == null) {
                hideFloating();
                return;
            }
            lowerHolder();
            floating = wanted;
            try {
                floating.show(look, themed);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.MODERN_UI, TAG, "floating header failed, keeping the flat one", failure);
                hideFloating();
            }
        }

        private void hideFloating() {
            if (floating == null) return;
            FloatingHeader old = floating;
            floating = null;
            old.hide();
            // Back to the flat header's spacing.
            if (avatar != null) bar.removeView(avatar);
        }

        /** Zalo (Modern UI off, or Ub's other paths) owns the header again. */
        void release() {
            if (!active) return;
            active = false;
            hideFloating();
            if (bar.getElevation() == 0f) bar.setElevation(stockElevation);
            lowerHolder();
            if (avatar != null) avatar.setVisibility(View.GONE);
            unwatch();
        }

        /**
         * A soft shadow under the header lifts it off the messages. The bar fills its FrameLayout holder, which
         * clips a shadow of the bar itself, so the holder (a sibling of the message list) casts it, outlined by
         * its bounds.
         */
        private void raiseHolder() {
            ViewParent parent = bar.getParent();
            if (!(parent instanceof FrameLayout)) return;
            View holder = (View) parent;
            if (raisedHolder != holder) {
                lowerHolder();
                raisedHolder = holder;
                holderElevation = holder.getElevation();
                holderOutline = holder.getOutlineProvider();
            }
            holder.setOutlineProvider(ViewOutlineProvider.BOUNDS);
            holder.setElevation(pickerCovers ? holderElevation : dp(HEADER_ELEVATION_DP));
        }

        /**
         * The raised holder draws above every lower-elevation sibling, including the compose panel, so a quick
         * picker dragged to full screen (its own action bar at the top) ended up under the chat header, and so did
         * the photo preview it opens (close and edit buttons at the top). While either reaches into the header's
         * area, the holder drops back to its stock elevation.
         */
        private void syncPickerOverlap() {
            if (raisedHolder == null) return;
            boolean covers = pickerCoversHeader();
            if (covers == pickerCovers) return;
            pickerCovers = covers;
            raisedHolder.setElevation(covers ? holderElevation : dp(HEADER_ELEVATION_DP));
        }

        private boolean pickerCoversHeader() {
            View fragment = pickerFragment != null ? pickerFragment.get() : null;
            if (fragment == null || !fragment.isAttachedToWindow()) {
                if (pickerFragmentId == 0) return false;
                fragment = bar.getRootView().findViewById(pickerFragmentId);
                pickerFragment = fragment == null ? null : new WeakReference<>(fragment);
            }
            if (fragment == null || !fragment.isShown()) return false;
            // zalo_action_bar is shared by many screens: look only inside the quick picker. The preview is found by
            // its backdrop, since its top panel slides away while a photo is being edited.
            return coversHeader(fragment, pickerId) || coversHeader(fragment, previewId);
        }

        private boolean coversHeader(View fragment, int id) {
            View view = id == 0 ? null : fragment.findViewById(id);
            if (view == null || !view.isShown() || view.getHeight() == 0) return false;
            view.getLocationOnScreen(pickerLoc);
            bar.getLocationOnScreen(barLoc);
            return pickerLoc[1] < barLoc[1] + bar.getHeight()
                    && pickerLoc[1] + view.getHeight() > barLoc[1];
        }

        private void lowerHolder() {
            if (raisedHolder == null) return;
            raisedHolder.setElevation(holderElevation);
            raisedHolder.setOutlineProvider(holderOutline);
            raisedHolder = null;
            pickerCovers = false;
        }

        private Drawable flatBackground(ModernChat.Look look) {
            ColorDrawable surface = new ColorDrawable(look.headerSurface);
            ColorDrawable divider = new ColorDrawable(look.headerDivider);
            LayerDrawable layers = new LayerDrawable(new Drawable[] { surface, divider });
            layers.setLayerGravity(1, Gravity.BOTTOM);
            layers.setLayerHeight(1, Math.max(1, dp(DIVIDER_DP) / 2));
            return layers;
        }

        private int dp(int value) {
            return ZaloUi.px(bar.getContext(), value);
        }

        // ---------- observers ----------

        private void watch() {
            if (!bar.isAttachedToWindow()) return;
            ViewTreeObserver current = bar.getViewTreeObserver();
            if (observer == current || !current.isAlive()) return;
            unwatch();
            current.addOnPreDrawListener(this);
            current.addOnGlobalLayoutListener(this);
            observer = current;
        }

        private void unwatch() {
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
                observer.removeOnGlobalLayoutListener(this);
            }
            observer = null;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            if (active) watch();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            unwatch();
            if (floating != null) floating.onDetached();
        }

        /** Something replaced the background: Ub took another path (post feed, grey header) or another look. */
        private boolean stillMine() {
            if (!active) return false;
            if (bar.getBackground() == background) return true;
            release();
            return false;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (stillMine()) {
                    sync();
                    if (floating != null) floating.sync();
                    syncPickerOverlap();
                }
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chat header colours failed", failure);
            }
            return true;
        }

        @Override
        public void onGlobalLayout() {
            try {
                if (!stillMine()) return;
                tintButtons(bar);
                placeAvatar();
                if (floating != null) floating.sync();
                syncPickerOverlap();
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chat header layout sync failed", failure);
            }
        }

        // ---------- colours ----------

        /** Title and subtitle: Zalo sets both white (and the subtitle 70% white) for the blue header. */
        private void sync() {
            TextView title = text(titleId);
            if (title != null && title.getCurrentTextColor() != look.headerTitle) title.setTextColor(look.headerTitle);
            TextView subtitle = text(subtitleId);
            if (subtitle != null) {
                boolean chip = isChip(subtitle);
                if (ChatStyle.subtitleNeedsColor(subtitle.getCurrentTextColor(), look.headerSubtitle, chip)) {
                    subtitle.setTextColor(look.headerSubtitle);
                }
                if (!chip) tintSubtitleIcon(subtitle);
            }
        }

        private void tintSubtitleIcon(TextView subtitle) {
            Drawable icon = subtitle.getCompoundDrawables()[0];
            if (icon == null || !ChatStyle.needsTint(tinted.get(icon), look.headerSubtitle)) return;
            Drawable own = icon.mutate();
            own.setTint(look.headerSubtitle);
            tinted.put(own, look.headerSubtitle);
            if (own != icon) {
                Drawable[] drawables = subtitle.getCompoundDrawables();
                subtitle.setCompoundDrawables(own, drawables[1], drawables[2], drawables[3]);
            }
        }

        /** Back button (ZDS) and trailing chat buttons: Zalo tints their icons white. */
        private void tintButtons(View view) {
            String name = view.getClass().getName();
            if (ZDS_BUTTON.equals(name)) {
                if (!ChatStyle.needsTint(tinted.get(view), look.headerTitle)) return;
                if (tintZdsButton(view, look.headerTitle)) tinted.put(view, look.headerTitle);
            } else if (CHAT_HEADER_BUTTON.equals(name)) {
                // Every pass: setIconResId hands back Zalo's cached drawable and tints it white again, so a
                // "tinted already" record for that same object would leave a white icon on the white header.
                Drawable icon = ((TextView) view).getCompoundDrawables()[0];
                if (icon != null) icon.setTint(look.headerTitle);
            } else if (view instanceof ViewGroup && view != avatar) {
                ViewGroup group = (ViewGroup) view;
                for (int index = 0; index < group.getChildCount(); index++) tintButtons(group.getChildAt(index));
            }
        }

        private TextView text(int id) {
            View view = id == 0 ? null : bar.findViewById(id);
            return view instanceof TextView ? (TextView) view : null;
        }

        private int id(String name) {
            Context context = bar.getContext();
            return context.getResources().getIdentifier(name, "id", context.getPackageName());
        }

        // ---------- avatar ----------

        /**
         * One round avatar in front of Zalo's middle container. Idempotent: moves a view
         * only when it is not where it belongs, so a layout pass does not cause another.
         */
        private void placeAvatar() {
            if (avatarFailed) return;
            if (!ChatStyle.hasHeaderAvatar(conversation, showAvatar)) {
                if (avatar != null) avatar.setVisibility(View.GONE);
                return;
            }
            View middle = middleId == 0 ? null : bar.findViewById(middleId);
            if (middle == null || middle.getParent() != bar) return;
            if (avatar == null || !conversation.equals(avatarFor)) {
                if (avatar != null) bar.removeView(avatar);
                avatar = createAvatar(conversation);
                avatarFor = conversation;
                if (avatar == null) {
                    avatarFailed = true;
                    return;
                }
            }
            if (pendingGroupAvatar != null) retryGroupAvatar();
            int wanted = bar.indexOfChild(middle);
            if (avatar.getParent() == bar && bar.indexOfChild(avatar) == wanted - 1) {
                avatar.setVisibility(View.VISIBLE);
                return;
            }
            if (avatar.getParent() == bar) {
                bar.removeView(avatar);
                wanted = bar.indexOfChild(middle);
            }
            int size = dp(ChatStyle.HEADER_AVATAR_DP);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.gravity = Gravity.CENTER_VERTICAL;
            avatar.setTag(AVATAR_TAG);
            params.setMargins(dp(ChatStyle.HEADER_AVATAR_START_DP), 0, dp(ChatStyle.HEADER_AVATAR_END_DP), 0);
            bar.addView(avatar, wanted, params);
            avatar.setVisibility(View.VISIBLE);
        }

        /**
         * Zalo's own avatar view of the chat info menu (a module view with the standard avatar loader), shrunk
         * from its fixed 90dp to the header's size. Reached by reflection; any failure leaves the header without
         * an avatar.
         */
        private FrameLayout createAvatar(String id) {
            pendingGroupAvatar = null;
            try {
                Context context = bar.getContext();
                Class<?> type = Class.forName(AVATAR_VIEW, false, context.getClassLoader());
                View view = (View) type.getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
                Object module = type.getMethod("getAvatar").invoke(view);
                if (!ChatStyle.isGroup(id)) {
                    module.getClass().getMethod("A0", String.class).invoke(module, id);
                } else if (!bindGroupAvatar(module, id)) {
                    showGroupIcon(module, id);
                    pendingGroupAvatar = module;
                }
                float scale = ChatStyle.avatarScale(dp(ChatStyle.HEADER_AVATAR_DP), dp(ChatStyle.AVATAR_SOURCE_DP));
                FrameLayout host = new FrameLayout(context);
                host.setClipChildren(true);
                host.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                view.setPivotX(0f);
                view.setPivotY(0f);
                view.setScaleX(scale);
                view.setScaleY(scale);
                // Exactly the module's own size: wrap_content inside the 32dp host measured it at the host's
                // size, and the scale then shrank that again (a sliver of the avatar in the corner).
                int source = dp(ChatStyle.AVATAR_SOURCE_DP);
                host.addView(view, new FrameLayout.LayoutParams(source, source));
                return host;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                NezumiLog.w(Patch.MODERN_UI, TAG, "header avatar unavailable, showing the header without it", failure);
                return null;
            }
        }

        private void retryGroupAvatar() {
            try {
                if (bindGroupAvatar(pendingGroupAvatar, conversation)) pendingGroupAvatar = null;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                pendingGroupAvatar = null;
                NezumiLog.w(Patch.MODERN_UI, TAG, "group avatar unavailable, the default icon stays", failure);
            }
        }

        /** {@code E0(int)}: Zalo's default group or community icon. */
        private void showGroupIcon(Object module, String id) throws ReflectiveOperationException {
            Object group = groupInfo(id);
            boolean community = group != null && (Boolean) group.getClass().getMethod("D").invoke(group);
            Context context = bar.getContext();
            int icon = context.getResources().getIdentifier(community ? "ic_ava_community" : "ic_ava_group",
                "drawable", context.getPackageName());
            if (icon != 0) module.getClass().getMethod("E0", int.class).invoke(module, icon);
        }
    }

    // ==================== helpers ====================

    /** {@code j6c.f(id)}: the group info in Zalo's memory cache, or null. Never reads the database. */
    private static Object groupInfo(String id) throws ReflectiveOperationException {
        return Class.forName("j6c").getMethod("f", String.class).invoke(null, id);
    }

    /**
     * {@code vd20.a(hx0, a1c)}, Zalo's own binding: the group photo ({@code a1c.N()}: has one), else the member
     * collage ({@code a1c.I}). False when the group info has neither yet.
     */
    private static boolean bindGroupAvatar(Object module, String id) throws ReflectiveOperationException {
        Object group = groupInfo(id);
        if (group == null) return false;
        Class<?> type = group.getClass();
        if (!(Boolean) type.getMethod("N").invoke(group)) {
            List<?> members = (List<?>) type.getField("I").get(group);
            if (members == null || members.isEmpty()) return false;
        }
        Class.forName("vd20").getMethod("a", Class.forName("hx0"), type).invoke(null, module, group);
        return true;
    }

    /** A subtitle chip (typing, status) draws its own background and keeps its own colours. */
    private static boolean isChip(TextView subtitle) {
        return draws(subtitle.getBackground());
    }

    private static boolean draws(Drawable background) {
        if (background == null) return false;
        if (background instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) background;
            int count = layers.getNumberOfLayers();
            return count > 0 && draws(layers.getDrawable(count - 1));
        }
        if (background instanceof ColorDrawable) return (((ColorDrawable) background).getColor() >>> 24) != 0;
        return true;
    }

    /** {@code ZdsButton.setSupportiveIconTintColor(ColorStateList)}, the icon tint of the back button. */
    private static boolean tintZdsButton(View button, int color) {
        if (tintFailed) return false;
        try {
            if (tintMethod == null) tintMethod = button.getClass().getMethod("setSupportiveIconTintColor", ColorStateList.class);
            tintMethod.invoke(button, ColorStateList.valueOf(color));
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            tintFailed = true;
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "back button tint unavailable", failure);
            return false;
        }
    }
}
