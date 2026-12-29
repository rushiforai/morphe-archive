package app.template.extension.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * "Cart mode" card for Route My List: a large, glanceable card that replaces the native item
 * carousel card while the phone sits on the cart. Walmart's own carousel stays in place (invisible)
 * and keeps doing all the work: our buttons click its checkbox / add-back / flash buttons and our
 * swipes scroll it, so the native view model, focus callbacks, map pin selection and the
 * checklist sync hooks all run exactly as they do for a real tap.
 */
final class RouteCartCard {
    private static final String TAG = "WalmartRouteCartCard";

    private static final int GREEN = 0xFF2A8703;
    private static final int GREEN_SOFT = 0xFFE9F5E3;
    private static final int BLUE = 0xFF0053E2;
    private static final int GREY_TRACK = 0xFFE3E4E6;
    private static final int TAG_RED = 0xFFEC4A26;
    private static final int TAG_YELLOW = 0xFFFFD200;
    private static final int FLASH_BG = 0xFFFFF3DF;
    private static final int FLASH_FG = 0xFFA05A00;
    private static final int TEXT = 0xFF1A1A1A;

    /** Above this many stops the segmented bar turns into one smooth bar. */
    static final int MAX_SEGMENTS = 20;

    /** Android runtime objects, created lazily so the pure helpers stay unit-testable on the JVM. */
    private static final class Rt {
        static final Handler MAIN = new Handler(Looper.getMainLooper());
        static final ExecutorService IMAGE_LOADER = Executors.newSingleThreadExecutor();
        static final LruCache<String, Bitmap> IMAGES = new LruCache<>(24);
    }

    private static Card active;

    private RouteCartCard() {}

    // ---------------------------------------------------------------- lifecycle

    static void attach(Object routeFragment, View root) {
        Rt.MAIN.post(() -> {
            try {
                if (active != null && active.root == root) return;
                detach();
                if (!(root instanceof ViewGroup)) return;
                Card card = new Card(routeFragment, (ViewGroup) root);
                if (card.install()) {
                    active = card;
                    card.tick();
                    Log.i(TAG, "Cart card attached");
                }
            } catch (Throwable t) {
                Log.w(TAG, "Unable to attach cart card", t);
            }
        });
    }

    static void refresh() {
        Rt.MAIN.post(() -> {
            if (active != null) active.render();
        });
    }

    static void detach() {
        Card card = active;
        active = null;
        if (card != null) card.uninstall();
    }

    // ---------------------------------------------------------------- the card

    private static final class Card {
        final Object fragment;
        final ViewGroup root;
        final Context ctx;

        SwipeCard view;
        LinearLayout content;
        /** Index the card shows; can run ahead of the carousel while its smooth scroll settles. */
        int shownIndex = -1;
        int pendingIndex = -1;
        long pendingUntil;
        boolean sliding;
        String shownItemId;
        boolean shownChecked;
        /** itemId -> time its direct flash ends; FLASH is available again as soon as the light stops. */
        final java.util.Map<String, Long> directFlashUntil = WalmartRouteMyList.FLASH_UNTIL;
        long slideStarted;
        ProgressBarView progress;
        ImageView image;
        TextView name;
        TextView aisle;
        TextView section;
        TextView flash;
        TextView check;

        View carouselContainer;
        int carouselOldMinHeight;
        final List<View> hiddenViews = new ArrayList<>();
        final List<Integer> hiddenOldVisibility = new ArrayList<>();
        String imageKey;
        boolean uninstalled;

        Card(Object fragment, ViewGroup root) {
            this.fragment = fragment;
            this.root = root;
            this.ctx = root.getContext();
        }

        boolean install() throws Exception {
            build();
            Object lp = constraintBottomParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (lp == null) {
                Log.w(TAG, "Route root is not a ConstraintLayout: " + root.getClass().getName());
                return false;
            }
            root.addView(view, (ViewGroup.LayoutParams) lp);

            // Reserve the card's height under the map so the map shrinks instead of being covered:
            // the map's bottom barrier references the carousel container.
            carouselContainer = findById(root, "instoremaps_item_carousel_view");
            hide(findById(root, "instoremaps_user_feedback_view"));
            // The bottom tab bar stays: hiding it leaves a blank strip, because the fragment
            // container does not grow into the space it frees.
            if (carouselContainer != null) carouselOldMinHeight = carouselContainer.getMinimumHeight();
            view.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> reserveSpace());
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    if (active == Card.this) detach();
                }
            });
            return true;
        }

        void uninstall() {
            if (uninstalled) return;
            uninstalled = true;
            try {
                if (view != null && view.getParent() == root) root.removeView(view);
                Object carousel = carousel();
                if (carousel instanceof View) ((View) carousel).setAlpha(1f);
                if (carouselContainer != null) carouselContainer.setMinimumHeight(carouselOldMinHeight);
                for (int i = 0; i < hiddenViews.size(); i++) {
                    hiddenViews.get(i).setVisibility(hiddenOldVisibility.get(i));
                }
                Log.i(TAG, "Cart card detached");
            } catch (Throwable t) {
                Log.w(TAG, "Unable to detach cart card", t);
            }
        }

        void hide(View v) {
            if (v == null) return;
            hiddenViews.add(v);
            hiddenOldVisibility.add(v.getVisibility());
            v.setVisibility(View.GONE);
        }

        void reserveSpace() {
            if (uninstalled || carouselContainer == null) return;
            int h = view.getHeight();
            if (h > 0 && carouselContainer.getMinimumHeight() != h) {
                carouselContainer.setMinimumHeight(h);
                carouselContainer.requestLayout();
            }
        }

        /** Re-renders twice a second so the flash cooldown timer and late image binds stay in sync. */
        void tick() {
            if (uninstalled || active != this) return;
            settle();
            render();
            Rt.MAIN.postDelayed(this::tick, 500L);
        }

        // ------------------------------------------------------------ building

        void build() {
            view = new SwipeCard(ctx, this);
            view.setOrientation(LinearLayout.VERTICAL);
            view.setPadding(dp(14), dp(14), dp(14), dp(16));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.WHITE);
            float r = dp(18);
            bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
            view.setBackground(bg);
            view.setElevation(dp(40));
            view.setClickable(true);

            progress = new ProgressBarView(ctx);
            view.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(9)));

            // Everything below the progress bar slides with the finger when changing stops.
            content = new LinearLayout(ctx);
            content.setOrientation(LinearLayout.VERTICAL);
            view.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBaselineAligned(false);
            image = new ImageView(ctx);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setBackground(rounded(0xFFF4F4F5, dp(12)));
            roundClip(image, dp(12));
            row.addView(image, new LinearLayout.LayoutParams(dp(104), dp(104)));
            name = new TextView(ctx);
            name.setTextColor(TEXT);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            name.setMaxLines(3);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nameLp.leftMargin = dp(12);
            row.addView(name, nameLp);
            content.addView(row, topMargin(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 12));

            LinearLayout tag = new LinearLayout(ctx);
            tag.setOrientation(LinearLayout.HORIZONTAL);
            roundClip(tag, dp(6));
            tag.setElevation(dp(1));
            aisle = tagCell(TAG_RED);
            section = tagCell(TAG_YELLOW);
            tag.addView(aisle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            tag.addView(section, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            content.addView(tag, topMargin(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(84)), 12));

            LinearLayout buttons = new LinearLayout(ctx);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            // Without this, LinearLayout aligns the FLASH text baseline with the huge check mark
            // and pushes the flash tile down out of the card.
            buttons.setBaselineAligned(false);
            flash = new TextView(ctx);
            flash.setGravity(Gravity.CENTER);
            flash.setTextColor(FLASH_FG);
            flash.setTypeface(Typeface.DEFAULT_BOLD);
            flash.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            flash.setBackground(rounded(FLASH_BG, dp(16)));
            flash.setOnClickListener(v -> onFlash());
            check = new TextView(ctx);
            check.setGravity(Gravity.CENTER);
            check.setText("\u2713");
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 60);
            check.setIncludeFontPadding(false);
            check.setOnClickListener(v -> onCheck());
            LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(0, dp(96), 1f);
            fl.rightMargin = dp(6);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, dp(96), 1f);
            cl.leftMargin = dp(6);
            buttons.addView(flash, fl);
            buttons.addView(check, cl);
            content.addView(buttons, topMargin(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 12));

        }

        TextView tagCell(int color) {
            TextView t = new TextView(ctx);
            t.setBackgroundColor(color);
            t.setTextColor(0xFF111111);
            t.setGravity(Gravity.CENTER);
            t.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            t.setMaxLines(1);
            t.setIncludeFontPadding(false);
            t.setPadding(dp(6), dp(4), dp(6), dp(4));
            t.setAutoSizeTextTypeUniformWithConfiguration(24, 60, 2, TypedValue.COMPLEX_UNIT_SP);
            return t;
        }

        // ------------------------------------------------------------ rendering

        void render() {
            if (uninstalled) return;
            try {
                Object carousel = carousel();
                if (!(carousel instanceof View)) return;
                View carouselView = (View) carousel;
                if (carouselView.getAlpha() != 0f) carouselView.setAlpha(0f);
                List<?> items = items(carousel);
                if (items == null || items.isEmpty()) return;
                int carouselIndex = focusedIndex(carousel, items);
                int index = carouselIndex;
                if (pendingIndex >= 0) {
                    if (pendingIndex == carouselIndex || System.currentTimeMillis() > pendingUntil
                            || pendingIndex >= items.size()) {
                        pendingIndex = -1;
                    } else {
                        index = pendingIndex;
                    }
                }
                // The carousel moved on its own (auto-advance after a check): slide the new stop in.
                if (shownIndex >= 0 && index != shownIndex && !sliding && !view.dragging) {
                    slideIn(index > shownIndex ? 1 : -1);
                }
                shownIndex = index;
                Object item = items.get(index);
                Object details = get(item, "a");
                String itemId = str(get(details, "b"));
                boolean checked = Boolean.TRUE.equals(get(item, "c"));

                boolean[] done = new boolean[items.size()];
                for (int i = 0; i < items.size(); i++) done[i] = Boolean.TRUE.equals(get(items.get(i), "c"));
                progress.set(done, index);

                String itemName = str(get(details, "c"));
                int qty = quantity(details);
                name.setText(qty > 1 ? qty + " \u00D7 " + itemName : itemName);

                String[] loc = location(itemId, str(get(details, "d")));
                aisle.setText(loc[0]);
                section.setText(loc[1]);

                shownItemId = itemId;
                shownChecked = checked;
                View holder = holderView(carousel, index);
                renderImage(str(get(details, "a")), holder);
                renderFlash(holder);
                float faded = checked ? 0.45f : 1f;
                image.setAlpha(faded);
                name.setAlpha(faded);
                aisle.setAlpha(faded);
                section.setAlpha(faded);
                check.setBackground(rounded(checked ? GREEN : GREEN_SOFT, dp(16)));
                check.setTextColor(checked ? Color.WHITE : GREEN);
                check.setContentDescription(checked ? "Add back to list" : "Got it");
            } catch (Throwable t) {
                Log.w(TAG, "Unable to render cart card", t);
            }
        }

        void renderImage(String url, View holder) {
            if (url != null && !url.isEmpty()) {
                String sized = url.contains("?") ? url : url + "?odnHeight=360&odnWidth=360&odnBg=FFFFFF";
                Bitmap cached = Rt.IMAGES.get(sized);
                if (cached != null) {
                    if (!sized.equals(imageKey)) {
                        image.setImageBitmap(cached);
                        imageKey = sized;
                    }
                    return;
                }
                if (!sized.equals(imageKey)) {
                    imageKey = sized;
                    copyNativeImage(holder);
                    Rt.IMAGE_LOADER.execute(() -> {
                        Bitmap bitmap = download(sized);
                        if (bitmap == null) return;
                        Rt.IMAGES.put(sized, bitmap);
                        Rt.MAIN.post(() -> { if (sized.equals(imageKey)) image.setImageBitmap(bitmap); });
                    });
                }
                return;
            }
            copyNativeImage(holder);
        }

        void copyNativeImage(View holder) {
            ImageView nativeImage = (ImageView) findById(holder, "instoremaps_item_carousel_image");
            Drawable d = nativeImage == null ? null : nativeImage.getDrawable();
            if (d != null && d.getConstantState() != null) image.setImageDrawable(d.getConstantState().newDrawable().mutate());
        }

        /** Walmart shows either the plain flash button or a timed button (cooldown countdown). */
        View nativeFlashTarget(View holder) {
            View button = findById(holder, "instoremaps_item_carousel_flash_button");
            if (button != null && button.getVisibility() == View.VISIBLE) return button;
            View timer = findById(holder, "instoremaps_item_carousel_flashing_timer");
            if (timer != null && timer.getVisibility() == View.VISIBLE) {
                return timer instanceof ViewGroup ? firstClickable((ViewGroup) timer) : timer;
            }
            return null;
        }

        /**
         * Walmart only shows its own flash button in store mode. Elsewhere (and as a fallback) the
         * button flashes the item's shelf tag directly, like the list screen's "Flash tag" pill.
         */
        void renderFlash(View holder) {
            String label = "((\u2022))\nFLASH";
            boolean enabled;
            Long until = shownItemId == null ? null : directFlashUntil.get(shownItemId);
            long left = until == null ? 0 : until - System.currentTimeMillis();
            View target = nativeFlashTarget(holder);
            View timer = findById(holder, "instoremaps_item_carousel_flashing_timer");
            if (left > 0) {
                label = "((\u2022))\n" + formatSeconds(left);
                enabled = false;
            } else if (target != null) {
                enabled = target.isEnabled();
                if (!enabled && timer != null && timer.getVisibility() == View.VISIBLE) {
                    String countdown = countdownText(timer);
                    if (countdown != null) label = "((\u2022))\n" + countdown;
                }
            } else {
                enabled = !shownChecked && WalmartRouteMyList.hasEslTags(shownItemId);
            }
            flash.setText(label);
            flash.setAlpha(enabled ? 1f : 0.4f);
            flash.setEnabled(enabled);
        }

        // ------------------------------------------------------------ actions

        void onCheck() {
            View holder = focusedHolder();
            if (shownChecked) {
                View addBack = findById(holder, "instoremaps_item_carousel_add_back_button");
                if (addBack != null && addBack.getVisibility() == View.VISIBLE) {
                    Log.i(TAG, "Cart card check tapped -> add back button");
                    addBack.performClick();
                } else if (!invokeAddBackListener(holder)) {
                    return;
                }
            } else {
                View box = findById(holder, "instoremaps_item_carousel_checkbox");
                if (box == null) return;
                Log.i(TAG, "Cart card check tapped -> checkbox");
                box.performClick();
            }
            Rt.MAIN.postDelayed(this::render, 250L);
            Rt.MAIN.postDelayed(this::render, 800L);
        }

        /**
         * Walmart hides its "Add back to list" button in some states (e.g. once everything is
         * found), so call the carousel listener's add-back handler (c$a.g, hooked by the patch)
         * directly with the shown item.
         */
        boolean invokeAddBackListener(View holder) {
            try {
                Object carousel = carousel();
                List<?> items = items(carousel);
                if (items == null || shownIndex < 0 || shownIndex >= items.size()) return false;
                Object listener = null;
                for (Method m : carousel.getClass().getMethods()) {
                    if (m.getName().startsWith("getClickListener") && m.getParameterTypes().length == 0) {
                        listener = m.invoke(carousel);
                        break;
                    }
                }
                if (listener == null) return false;
                Object item = items.get(shownIndex);
                Method addBack = listener.getClass().getMethod("g", item.getClass(), View.class);
                Log.i(TAG, "Cart card check tapped -> add back listener");
                addBack.invoke(listener, item, holder != null ? holder : view);
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "Unable to add item back", t);
                return false;
            }
        }

        void onFlash() {
            View target = nativeFlashTarget(focusedHolder());
            if (target != null && target.isEnabled()) {
                Log.i(TAG, "Cart card flash tapped -> native " + resourceName(target));
                target.performClick();
            } else if (shownItemId != null && WalmartRouteMyList.hasEslTags(shownItemId)) {
                Log.i(TAG, "Cart card flash tapped -> direct flash for " + shownItemId);
                directFlashUntil.put(shownItemId, System.currentTimeMillis() + WalmartRouteMyList.DIRECT_FLASH_SECONDS * 1000L);
                WalmartRouteMyList.flashShelfTagDirectly(ctx, shownItemId);
            } else {
                return;
            }
            Rt.MAIN.postDelayed(this::render, 300L);
        }

        int stopCount() {
            List<?> items = items(carousel());
            return items == null ? 0 : items.size();
        }

        boolean hasNeighbour(int direction) {
            int target = shownIndex + direction;
            return shownIndex >= 0 && target >= 0 && target < stopCount();
        }

        /** Finger released past the threshold: finish sliding out, change stop, slide the next one in. */
        void commitSwipe(int direction) {
            int target = shownIndex + direction;
            sliding = true;
            slideStarted = System.currentTimeMillis();
            float width = content.getWidth();
            content.animate().translationX(-direction * width).alpha(0.3f).setDuration(140)
                    .withEndAction(() -> {
                        pendingIndex = target;
                        pendingUntil = System.currentTimeMillis() + 2500L;
                        scrollCarouselTo(target);
                        shownIndex = target;
                        render();
                        content.setTranslationX(direction * width);
                        content.animate().translationX(0).alpha(1f).setDuration(180)
                                .withEndAction(() -> sliding = false).start();
                    }).start();
        }

        /**
         * Safety net: an animation that gets cancelled never runs its end action, which would leave
         * the content off-screen or block further swipes. Snap back to a sane state.
         */
        void settle() {
            if (view.dragging) return;
            long now = System.currentTimeMillis();
            if (sliding && now - slideStarted > 1200L) sliding = false;
            if (!sliding && (content.getTranslationX() != 0f || content.getAlpha() != 1f)) {
                content.animate().cancel();
                content.setTranslationX(0f);
                content.setAlpha(1f);
            }
        }

        void cancelSwipe() {
            content.animate().translationX(0).alpha(1f).setDuration(160).start();
        }

        void slideIn(int direction) {
            sliding = true;
            slideStarted = System.currentTimeMillis();
            content.setTranslationX(direction * content.getWidth());
            content.setAlpha(0.3f);
            content.animate().translationX(0).alpha(1f).setDuration(220)
                    .withEndAction(() -> sliding = false).start();
        }

        void scrollCarouselTo(int index) {
            try {
                Object carousel = carousel();
                carousel.getClass().getMethod("smoothScrollToPosition", int.class).invoke(carousel, index);
            } catch (Throwable t) {
                Log.w(TAG, "Unable to change stop", t);
            }
        }

        // ------------------------------------------------------------ native lookups

        Object carousel() {
            try {
                Object binding = callNoArg(fragment, "Nf");
                Object carouselBinding = get(binding, "h");
                return get(carouselBinding, "b");
            } catch (Throwable t) {
                return findById(root, "instoremaps_item_carousel_recycler");
            }
        }

        List<?> items(Object carousel) {
            try {
                Object adapter = get(carousel, "a");
                return (List<?>) get(adapter, "c");
            } catch (Throwable t) {
                return null;
            }
        }

        int focusedIndex(Object carousel, List<?> items) {
            try {
                String focused = str(get(carousel, "b"));
                for (int i = 0; i < items.size(); i++) {
                    if (focused != null && focused.equals(str(get(get(items.get(i), "a"), "b")))) return i;
                }
            } catch (Throwable ignored) {}
            return 0;
        }

        View focusedHolder() {
            Object carousel = carousel();
            List<?> items = items(carousel);
            if (items == null || items.isEmpty()) return null;
            int index = shownIndex >= 0 && shownIndex < items.size() ? shownIndex : focusedIndex(carousel, items);
            return holderView(carousel, index);
        }

        View holderView(Object carousel, int index) {
            try {
                Object holder = carousel.getClass().getMethod("findViewHolderForAdapterPosition", int.class)
                        .invoke(carousel, index);
                if (holder == null) return null;
                Field itemView = findField(holder.getClass(), "itemView");
                return itemView == null ? null : (View) itemView.get(holder);
            } catch (Throwable t) {
                return null;
            }
        }

        /** Aisle label (zone + aisle, as on the pin and the shelf tag) and section number. */
        String[] location(String itemId, String aisleLocation) {
            try {
                Object pin = WalmartRouteMyList.findPinItem(itemId);
                if (pin != null) {
                    Object options = get(pin, "a");
                    String zone = str(get(options, "a"));
                    String aisleNo = str(get(options, "b"));
                    String sec = str(get(options, "c"));
                    String label = aisleLabel(zone, aisleNo);
                    if (!label.isEmpty()) return new String[]{label, sec == null ? "" : sec.trim()};
                }
            } catch (Throwable ignored) {}
            return parseAisleLocation(aisleLocation);
        }

        int quantity(Object details) {
            try {
                Object q = get(details, "r");
                return q instanceof Integer ? (Integer) q : 1;
            } catch (Throwable t) {
                return 1;
            }
        }

        // ------------------------------------------------------------ helpers

        /**
         * ConstraintLayout params pinned to the bottom of the parent. R8 renames the public
         * constraint fields, so copy the primitive fields of a view Walmart already anchors to the
         * bottom edge at full width (the feedback view) instead of naming them.
         */
        Object constraintBottomParams(int w, int h) {
            try {
                View template = findById(root, "instoremaps_user_feedback_view");
                if (template == null) template = findById(root, "instoremaps_item_carousel_view");
                if (template == null) return null;
                ViewGroup.LayoutParams src = template.getLayoutParams();
                Class<?> lpCls = src.getClass();
                ViewGroup.LayoutParams lp = (ViewGroup.LayoutParams)
                        lpCls.getConstructor(int.class, int.class).newInstance(w, h);
                for (Class<?> c = lpCls; c != null && c != ViewGroup.MarginLayoutParams.class; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                        Class<?> t = f.getType();
                        if (t != int.class && t != float.class && t != boolean.class) continue;
                        f.setAccessible(true);
                        f.set(lp, f.get(src));
                    }
                }
                lp.width = w;
                lp.height = h;
                if (lp instanceof ViewGroup.MarginLayoutParams) ((ViewGroup.MarginLayoutParams) lp).setMargins(0, 0, 0, 0);
                return lp;
            } catch (Throwable t) {
                Log.w(TAG, "No ConstraintLayout params", t);
                return null;
            }
        }

        int dp(int value) {
            return Math.round(value * ctx.getResources().getDisplayMetrics().density);
        }

        LinearLayout.LayoutParams topMargin(LinearLayout.LayoutParams lp, int dpTop) {
            lp.topMargin = dp(dpTop);
            return lp;
        }

        View findById(View scope, String entryName) {
            if (scope == null) return null;
            int id = ctx.getResources().getIdentifier(entryName, "id", ctx.getPackageName());
            return id == 0 ? null : scope.findViewById(id);
        }
    }

    // ---------------------------------------------------------------- swipe container

    /**
     * The card root. A horizontal drag anywhere on it (buttons included) moves the content with
     * the finger; past a third of the width, or on a fling, it commits to the next/previous stop.
     */
    static final class SwipeCard extends LinearLayout {
        private final Card card;
        private final int touchSlop;
        private float downX;
        private float downY;
        private float lastX;
        private long lastT;
        private float velocity;
        boolean dragging;

        SwipeCard(Context context, Card card) {
            super(context);
            this.card = card;
            this.touchSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = lastX = ev.getRawX();
                    downY = ev.getRawY();
                    lastT = ev.getEventTime();
                    velocity = 0;
                    dragging = false;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - downX;
                    float dy = ev.getRawY() - downY;
                    if (!card.sliding && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                        dragging = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                        return true;
                    }
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = lastX = ev.getRawX();
                    downY = ev.getRawY();
                    lastT = ev.getEventTime();
                    velocity = 0;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float x = ev.getRawX();
                    long dt = Math.max(1, ev.getEventTime() - lastT);
                    velocity = 0.6f * velocity + 0.4f * (x - lastX) / dt;
                    lastX = x;
                    lastT = ev.getEventTime();
                    float dx = x - downX;
                    if (!dragging && Math.abs(dx) > touchSlop && !card.sliding) dragging = true;
                    if (dragging) {
                        int direction = dx < 0 ? 1 : -1;
                        // Resist at the first and last stop so it is clear there is nothing further.
                        float offset = card.hasNeighbour(direction) ? dx : dx * 0.25f;
                        card.content.setTranslationX(offset);
                        card.content.setAlpha(1f - Math.min(0.6f, Math.abs(offset) / getWidth()));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    boolean wasDragging = dragging;
                    dragging = false;
                    if (!wasDragging) return true;
                    float dx = ev.getRawX() - downX;
                    int direction = dx < 0 ? 1 : -1;
                    boolean far = Math.abs(dx) > getWidth() / 3f;
                    boolean fling = Math.abs(velocity) > 0.8f && Math.signum(velocity) == Math.signum(dx);
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP && (far || fling) && card.hasNeighbour(direction)) {
                        card.commitSwipe(direction);
                    } else {
                        card.cancelSwipe();
                    }
                    return true;
                }
                default:
                    return true;
            }
        }
    }

    // ---------------------------------------------------------------- progress bar

    /** Segmented progress (one pill per stop); a single smooth bar above {@link #MAX_SEGMENTS}. */
    static final class ProgressBarView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean[] done = new boolean[0];
        private int current;

        ProgressBarView(Context context) {
            super(context);
        }

        void set(boolean[] done, int current) {
            this.done = done;
            this.current = current;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int n = done.length;
            if (n == 0) return;
            float w = getWidth();
            float h = getHeight();
            float radius = h / 2f;
            if (n <= MAX_SEGMENTS) {
                float gap = h * 0.45f;
                float seg = (w - gap * (n - 1)) / n;
                for (int i = 0; i < n; i++) {
                    float left = i * (seg + gap);
                    rect.set(left, 0, left + seg, h);
                    paint.setColor(segmentColor(done[i], i == current));
                    canvas.drawRoundRect(rect, radius, radius, paint);
                }
                return;
            }
            // Smooth fallback: grey track, green fill for the share of stops done, blue marker
            // at the current stop.
            rect.set(0, 0, w, h);
            paint.setColor(GREY_TRACK);
            canvas.drawRoundRect(rect, radius, radius, paint);
            int doneCount = 0;
            for (boolean d : done) if (d) doneCount++;
            if (doneCount > 0) {
                rect.set(0, 0, w * doneCount / n, h);
                paint.setColor(GREEN);
                canvas.drawRoundRect(rect, radius, radius, paint);
            }
            float markerW = Math.max(h * 2.4f, w / n);
            float center = w * (current + 0.5f) / n;
            float left = Math.max(0, Math.min(w - markerW, center - markerW / 2f));
            rect.set(left, 0, left + markerW, h);
            paint.setColor(BLUE);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }

    static int segmentColor(boolean done, boolean current) {
        if (current) return BLUE;
        return done ? GREEN : GREY_TRACK;
    }

    // ---------------------------------------------------------------- pure helpers (unit tested)

    /** 29_400 ms -> "0:30" (rounded up so it never shows 0:00 while still flashing). */
    static String formatSeconds(long millis) {
        long secs = Math.max(0, (millis + 999) / 1000);
        return (secs / 60) + ":" + String.format(Locale.US, "%02d", secs % 60);
    }

    /** "A" + "35" -> "A35"; "" + "A35" -> "A35"; "AP" + "AP11" -> "AP11". */
    static String aisleLabel(String zone, String aisle) {
        String z = zone == null ? "" : zone.trim().toUpperCase(Locale.US);
        String a = aisle == null ? "" : aisle.trim().toUpperCase(Locale.US);
        if (a.isEmpty()) return z;
        if (z.isEmpty() || a.startsWith(z)) return a;
        return z + a;
    }

    /** Parses Walmart's "Aisle 35 · Section 15" / "A35, Sec 15" style text into {aisle, section}. */
    static String[] parseAisleLocation(String text) {
        if (text == null) return new String[]{"", ""};
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?i)aisle\\s*([A-Z]*\\s*\\d+[A-Z]?)\\D*?(?:section|sec)\\.?\\s*(\\d+[A-Z]?)")
                .matcher(text);
        if (m.find()) return new String[]{m.group(1).replace(" ", "").toUpperCase(Locale.US), m.group(2)};
        m = java.util.regex.Pattern.compile("(?i)\\b([A-Z]{1,3}\\d+)\\b\\D+(\\d+)").matcher(text);
        if (m.find()) return new String[]{m.group(1).toUpperCase(Locale.US), m.group(2)};
        return new String[]{text.trim(), ""};
    }

    // ---------------------------------------------------------------- reflection / view utils

    private static Object get(Object target, String name) throws Exception {
        if (target == null) return null;
        Field f = findField(target.getClass(), name);
        if (f == null) throw new NoSuchFieldException(name);
        return f.get(target);
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static Object callNoArg(Object target, String name) throws Exception {
        Method m = target.getClass().getMethod(name);
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static String str(Object o) {
        return o == null ? null : o.toString();
    }

    private static GradientDrawable rounded(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private static void roundClip(View v, int radius) {
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        v.setClipToOutline(true);
    }

    private static Activity activityOf(Context c) {
        while (c instanceof android.content.ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((android.content.ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    private static View findByClassSuffix(View root, String suffix) {
        if (root == null) return null;
        if (root.getClass().getName().endsWith(suffix)) return root;
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = findByClassSuffix(g.getChildAt(i), suffix);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View firstClickable(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.isClickable() && c.getVisibility() == View.VISIBLE) return c;
            if (c instanceof ViewGroup) {
                View found = firstClickable((ViewGroup) c);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The first visible text in a view tree that looks like a timer, e.g. "0:42" or "42s". */
    private static String countdownText(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof TextView) {
            String t = ((TextView) v).getText().toString().trim();
            return t.matches(".*\\d.*") ? t : null;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                String t = countdownText(g.getChildAt(i));
                if (t != null) return t;
            }
        }
        return null;
    }

    private static String firstText(View v) {
        if (v instanceof TextView) return ((TextView) v).getText().toString();
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                String t = firstText(g.getChildAt(i));
                if (t != null && !t.isEmpty()) return t;
            }
        }
        return null;
    }

    private static String resourceName(View v) {
        try {
            return v.getResources().getResourceEntryName(v.getId());
        } catch (Throwable t) {
            return String.valueOf(v.getId());
        }
    }

    private static Bitmap download(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            try (InputStream in = conn.getInputStream()) {
                return BitmapFactory.decodeStream(in);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Image download failed: " + url, t);
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
