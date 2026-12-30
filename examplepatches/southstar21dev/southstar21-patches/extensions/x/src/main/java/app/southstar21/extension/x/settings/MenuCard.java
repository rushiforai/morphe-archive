package app.southstar21.extension.x.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Canvas;
import android.view.View;
import android.widget.FrameLayout;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.shared.settings.PatchesEntry;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.x.Safe;
import app.southstar21.extension.x.XHooks;
import app.southstar21.extension.x.navbar.Bridge;
import app.southstar21.extension.x.navbar.Packed;
import app.southstar21.extension.x.navbar.XApp;
import kotlin.jvm.functions.Function1;

/** The card that leads to our menu, at the top of X's settings, as a part of the page X composes. */
@SuppressLint("ViewConstructor")
final class MenuCard extends FrameLayout {
    private static final CardGuard GUARD = CardGuard.SETTINGS;
    private final PatchesEntry entry;
    private boolean drawn;

    private MenuCard(Context context) {
        super(context);
        entry = new PatchesEntry(context);
        entry.setLine(() -> Tr.f("Navigation bar: %1$s", Tr.t(BarSettings.ON.get() ? BarMenu.STYLES[BarMenu.style()] : "Off")));
        entry.setOnClickListener(view -> open(entry));
        addView(entry);
    }

    /**
     * Puts the card where X is composing.
     *
     * @return false when it can't stand there, and nothing was put there
     */
    static boolean compose(Object composer) {
        int accent, page;
        boolean dark;
        Object place;
        try {
            if (!GUARD.allows()) return false;
            Object palette = Bridge.palette(composer);
            accent = Packed.argb(Bridge.accent(palette));
            page = Packed.argb(Bridge.background(palette));
            dark = !Bridge.isLight(palette);
            // A layer of its own: its moving light leaves the page around it as it is.
            place = Bridge.ownLayer(Bridge.emptyModifier(), NOTHING);
            if (place == null) return false;
            GUARD.watch(false);
        } catch (Throwable t) {
            GUARD.failed(t);
            return false;
        }
        // From here Compose has begun our view. Nothing of ours runs in it but the two functions given,
        // which never throw.
        Bridge.androidView(MAKE, place, view -> color(view, accent, page, dark), composer, 0, 0);
        return true;
    }

    private static final Function1<Object, Object> NOTHING = layer -> Safe.nothing();
    private static final Function1<Object, Object> MAKE = context -> make((Context) context);

    private static View make(Context context) {
        try {
            return new MenuCard(context);
        } catch (Throwable t) {
            GUARD.failed(t);
            return new View(context);
        }
    }

    private static Object color(Object view, int accent, int page, boolean dark) {
        if (view instanceof MenuCard) {
            MenuCard card = (MenuCard) view;
            try {
                card.entry.setColors(accent, page, dark);
            } catch (Throwable t) {
                card.fail(t);
            }
        }
        return Safe.nothing();
    }

    /** As wide as the page: Compose only says how wide it may be. */
    @Override
    protected void onMeasure(int width, int height) {
        if (MeasureSpec.getMode(width) == MeasureSpec.AT_MOST) {
            width = MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width), MeasureSpec.EXACTLY);
        }
        try {
            super.onMeasure(width, height);
        } catch (Throwable t) {
            fail(t);
            setMeasuredDimension(MeasureSpec.getSize(width), 0);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        try {
            if (!drawn) GUARD.watch(true);
            drawn = true;
            super.dispatchDraw(canvas);
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Leaves an empty place until X composes the page again, which then has what it has without the card. */
    private void fail(Throwable t) {
        GUARD.failed(t);
        entry.setVisibility(GONE);
    }

    // region Opening the menu

    /** Opens the menu, out of {@code card} if there is one. */
    static void open(View card) {
        Safe.hook("Opening from X's settings", () -> {
            Activity activity = card == null ? null : activity(card.getContext());
            if (activity == null) activity = XHooks.activity();
            if (activity != null) PatchesMenu.open(activity, XApp.MENU, card);
        });
    }

    static Activity activity(Context context) {
        for (; context instanceof ContextWrapper; context = ((ContextWrapper) context).getBaseContext()) {
            if (context instanceof Activity) return (Activity) context;
        }
        return null;
    }

    // endregion
}
