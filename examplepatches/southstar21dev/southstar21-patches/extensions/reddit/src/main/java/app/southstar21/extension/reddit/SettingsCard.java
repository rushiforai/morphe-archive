package app.southstar21.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import app.southstar21.extension.reddit.bar.RedditApp;
import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.shared.settings.PatchesEntry;
import app.southstar21.extension.shared.settings.Tr;
import kotlin.jvm.functions.Function1;

/**
 * The way to our menu: a card on top of Reddit's own settings. They are a list in Compose, and the card a row
 * of it like the others, which scrolls with them. It's there with the bar off too, as is {@link SidebarRow}.
 */
@SuppressWarnings("unused")
public final class SettingsCard {
    private static final String KEY = "southstar21_patches"; // i18n: skip
    private static final Row ROW = new Row();
    private static final Function1<Context, View> CARD = SettingsCard::card;

    private static WeakReference<PatchesEntry> shown = new WeakReference<>(null);

    private SettingsCard() {
    }

    /** Reddit's settings begin to list their rows in {@code list}. */
    public static void add(Object list) {
        try {
            Bridge.addRow(list, KEY, ROW);
        } catch (Throwable t) {
            // Holding Home opens the menu too.
            Log.e(RedditHooks.TAG, "The card can't be put into the settings", t);
        }
    }

    /** What the row composes. The patch makes this one of Compose's functions of three parameters. */
    public static final class Row {
        public Object invoke(Object row, Object composer, Object changed) {
            Bridge.composeView(CARD, Bridge.emptyModifier(), composer);
            // Nobody looks at it, and Reddit has renamed Unit's own field.
            return null;
        }
    }

    private static View card(Context context) {
        View view;
        try {
            PatchesEntry card = entry(context);
            color(card);
            shown = new WeakReference<>(card);
            view = card;
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The card in the settings can't be made", t);
            view = new View(context);
        }
        // As wide as the list lets it be.
        view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }

    /** Told what's set each time it's back in front. A tap opens the menu out of it. */
    private static PatchesEntry entry(Context context) {
        PatchesEntry card = new PatchesEntry(context);
        card.setLine(() -> Tr.f("Navigation bar: %1$s", Tr.t(BarSettings.ON.get() ? BarMenu.STYLES[BarMenu.style()] : "Off")));
        card.setOnClickListener(v -> {
            Activity activity = activity(v.getContext());
            if (activity != null) PatchesMenu.open(activity, RedditApp.MENU, v);
        });
        return card;
    }

    private static void color(PatchesEntry card) {
        boolean dark = RedditApp.INSTANCE.dark(card.getContext());
        int page = RedditApp.INSTANCE.page(dark);
        card.setColors(RedditApp.INSTANCE.badgeColor(dark), page != 0 ? page : dark ? 0xFF0E1113 : 0xFFFFFFFF, dark);
    }

    /** Reddit has other colors now. It says so while it composes, so the card follows after that. */
    public static void recolor() {
        PatchesEntry card = shown.get();
        if (card != null) card.post(() -> color(card));
    }

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
