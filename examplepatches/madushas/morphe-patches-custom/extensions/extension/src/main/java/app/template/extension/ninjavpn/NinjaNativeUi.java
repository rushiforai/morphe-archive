package app.template.extension.ninjavpn;

import android.content.Context;
import android.graphics.PorterDuff;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Native home-list controls for Ninja VPN.
 *
 * <p>Injected at the end of the country row bind ({@code Ldt0;->b(I)V}) and just before
 * the adapter notify in the home list builder ({@code Lh;->e()V}). All access to the
 * obfuscated app classes is reflective and fails open.
 */
public final class NinjaNativeUi {
    private static final String TAG_FAVOURITE = "morphe_ninja_favourite";
    private static final String TAG_HIDE = "morphe_ninja_hide";
    private static final int FAVOURITE_ON = 0xFFFFB300;
    private static final int OFF_ALPHA = 0x99;
    private static final int CONTROL_DP = 32;

    private NinjaNativeUi() {
    }

    public static void init(Context context) {
        NinjaFavourites.init(context);
        NinjaSettingsStatus.enable(NinjaSettings.NATIVE_CONTROLS);
    }

    /** Startup stamp for the separate Hide Pro servers patch. */
    public static void initPro() {
        NinjaSettingsStatus.enable(NinjaSettings.HIDE_PRO_SERVERS);
    }

    public static boolean enabled() {
        try {
            return NinjaSettingsStatus.installed(NinjaSettings.NATIVE_CONTROLS)
                    && NinjaFavourites.nativeControlsEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** End of {@code dt0.b(I)V}: add/update the star and hide controls. */
    public static void onCountryRowBound(Object holder) {
        try {
            View root = asView(readField(holder, "a"));
            if (root == null) return;

            View existingFavourite = root.findViewWithTag(TAG_FAVOURITE);
            View existingHide = root.findViewWithTag(TAG_HIDE);
            if (!enabled()) {
                if (existingFavourite != null) existingFavourite.setVisibility(View.GONE);
                if (existingHide != null) existingHide.setVisibility(View.GONE);
                return;
            }

            String code = NinjaFavourites.countryCode(readField(holder, "D"));
            if (code == null || code.isEmpty()) {
                if (existingFavourite != null) existingFavourite.setVisibility(View.GONE);
                if (existingHide != null) existingHide.setVisibility(View.GONE);
                return;
            }

            ViewGroup container = rowContainer(root);
            if (container == null) return;

            ImageView favourite = ensureControl(
                    container, TAG_FAVOURITE, android.R.drawable.btn_star_big_off);
            ImageView hide = ensureControl(
                    container, TAG_HIDE, android.R.drawable.ic_menu_close_clear_cancel);

            boolean isFavourite = NinjaFavourites.favouriteCountries().contains(code);
            int base = rowTextColor(holder, 0xFFE6E6E6);
            favourite.setImageResource(isFavourite
                    ? android.R.drawable.btn_star_big_on
                    : android.R.drawable.btn_star_big_off);
            favourite.setColorFilter(
                    isFavourite ? FAVOURITE_ON : withAlpha(base, OFF_ALPHA),
                    PorterDuff.Mode.SRC_IN);
            hide.setColorFilter(withAlpha(base, OFF_ALPHA), PorterDuff.Mode.SRC_IN);
            favourite.setContentDescription((isFavourite ? "Remove favourite " : "Favourite ") + code);
            favourite.setSelected(isFavourite);
            hide.setContentDescription("Hide " + code);
            favourite.setVisibility(View.VISIBLE);
            hide.setVisibility(View.VISIBLE);
            favourite.setOnClickListener(view -> {
                NinjaFavourites.toggleFavourite(code);
                refresh(holder);
            });
            hide.setOnClickListener(view -> {
                NinjaFavourites.toggleHidden(code);
                refresh(holder);
            });
        } catch (Throwable ignored) {
            // Fail open: the row keeps its stock behaviour.
        }
    }

    /** Just before {@code h.u.c()}: hide servers and pin favourites in the rendered list. */
    public static void applyList(Object h) {
        try {
            if (!enabled()) return;
            Object items = readField(h, "c");
            if (items instanceof List) {
                NinjaFavourites.arrangeInPlace(
                        (List) items,
                        NinjaFavourites.favouriteCountries(),
                        NinjaFavourites.hiddenCountries());
            }
        } catch (Throwable ignored) {
        }
    }

    /** Just before {@code h.u.c()}: drop Pro-flagged datacenters when the switch is on. */
    public static void applyProFilter(Object h) {
        try {
            if (!NinjaSettingsStatus.installed(NinjaSettings.HIDE_PRO_SERVERS)) return;
            if (!NinjaFavourites.hideProServersEnabled()) return;
            Object items = readField(h, "c");
            if (items instanceof List) {
                NinjaFavourites.filterProServersInPlace((List) items);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refresh(Object holder) {
        final Object h = readField(holder, "H");
        final View root = asView(readField(holder, "a"));
        Runnable action = () -> {
            try {
                Method rebuild = h.getClass().getMethod("e");
                rebuild.invoke(h);
                return;
            } catch (Throwable ignored) {
            }
            try {
                Object adapter = readField(h, "u");
                if (adapter != null) adapter.getClass().getMethod("c").invoke(adapter);
            } catch (Throwable ignored) {
            }
        };
        if (root != null) root.post(action); else action.run();
    }

    private static ImageView ensureControl(ViewGroup parent, String tag, int icon) {
        View existing = parent.findViewWithTag(tag);
        if (existing instanceof ImageView) return (ImageView) existing;

        Context context = parent.getContext();
        ImageView view = new ImageView(context);
        view.setTag(tag);
        view.setImageResource(icon);
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        view.setPadding(dp(context, 7), dp(context, 7), dp(context, 7), dp(context, 7));
        view.setLayoutParams(new LinearLayout.LayoutParams(
                dp(context, CONTROL_DP), dp(context, CONTROL_DP)));
        view.setClickable(true);
        view.setFocusable(true);
        try {
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(
                    android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
                view.setBackgroundResource(ripple.resourceId);
            }
        } catch (Throwable ignored) {
        }
        parent.addView(view);
        return view;
    }

    /** The first ViewGroup inside the row root is the horizontal content line. */
    private static ViewGroup rowContainer(View root) {
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) root;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child instanceof ViewGroup) return (ViewGroup) child;
        }
        return group;
    }

    private static int rowTextColor(Object holder, int fallback) {
        View name = asView(readField(holder, "w"));
        return name instanceof TextView ? ((TextView) name).getCurrentTextColor() : fallback;
    }

    private static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static View asView(Object value) {
        return value instanceof View ? (View) value : null;
    }

    /** Public field lookup walking the superclass chain (zy0.a is inherited). */
    private static Object readField(Object target, String name) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException missing) {
                type = type.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
