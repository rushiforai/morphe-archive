package app.southstar21.extension.instagram.mascot;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.SystemColors;
import java.lang.ref.WeakReference;

import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The mascot's pieces of the settings look: the card at the top of its page (a live mascot
 * that opens the studio), the hello sheet the first time it appears, and the menu its long
 * press opens. Built only from the shared settings components (Fluid, BottomSheet).
 * CONTRACT (owned by the settings work): keep these signatures.
 */
public final class MascotSheets {
    /** The characters the hello sheet offers; the rest wait in the studio. */
    private static final Mascot.Character[] HELLO = {Mascot.Character.MOCHI, Mascot.Character.BOO,
            Mascot.Character.BEAN};

    private MascotSheets() {
    }

    /** Where it lives, as a line says it: "on the bar", "in a bubble", "along the edges". */
    static String where(Mascot.Home home) {
        switch (home) {
            case BUBBLE:
                return "in a bubble";
            case EDGES:
                return "along the edges";
            default:
                return "on the bar";
        }
    }

    /** "It lives on your tab bar", for the hello: where it lives now. */
    private static String lives(Mascot.Home home) {
        switch (home) {
            case BUBBLE:
                return "It lives in a bubble you can park anywhere";
            case EDGES:
                return "It walks along the edges of your screen";
            default:
                return "It lives on your tab bar";
        }
    }

    // region Page card

    /** The stage's height in the card: its bar floats over the first post, which ends just under the bar. */
    private static final int STAGE_DP = 172;
    /** The stage sits this far in from the card's edges, its corners following the card's. */
    private static final int STAGE_INSET_DP = 6;
    private static final int CARD_RADIUS_DP = 24;

    /**
     * The card under the patch's switch, as the redesigned pages have their header cards (the
     * glass garage's): the live mascot in its home on a small stage, inset in the card, and the
     * way into the studio under it, with its name and where it lives. The studio grows out of
     * the card and refreshes the page once it closes. While it's hidden for an hour or tucked
     * away, a row in the card says so, with a way to bring it back.
     */
    public static View pageCard(Activity activity, Runnable refresh) {
        Fluid.Palette p = Fluid.Palette.of(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, p, CARD_RADIUS_DP));
        card.setClipToOutline(true);

        // The mascot as it is now, live: tap it to pet it, and its eyes follow a finger on the stage.
        MascotStage stage = new MascotStage(activity, p);
        stage.setBackdrop(p.dark ? MascotStage.DARK : MascotStage.FEED);
        // The stage's own chip is for the studio's "Preview": this card puts its own at the top right.
        stage.setChip(null);
        stage.showStored();
        // Its corners follow the card's, inside its inset.
        stage.setCorner(CARD_RADIUS_DP - STAGE_INSET_DP);
        FrameLayout stageWrap = new FrameLayout(activity);
        // Touches on the stage are the mascot's (a pet, its eyes following), never the card's tap.
        stageWrap.setClickable(true);
        stageWrap.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        TextView live = Fluid.text(activity, "Live", 12, Color.WHITE, Fluid.BOLD);
        live.setGravity(Gravity.CENTER);
        live.setPadding(dp(activity, 10), 0, dp(activity, 10), 0);
        // A dark pill with white text on either feed: over the photo it stays at least 6.5:1.
        live.setBackground(Fluid.pill(0x8C000000));
        live.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams liveLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(activity, MascotStage.CHIP_DP), Gravity.TOP | Gravity.END);
        // All of it on the photo at the top right, as far in from its end as from the top.
        liveLp.topMargin = dp(activity, MascotStage.CHIP_INSET_DP);
        liveLp.setMarginEnd(dp(activity, MascotStage.PHOTO_SIDE_DP + MascotStage.CHIP_INSET_DP));
        stageWrap.addView(live, liveLp);
        LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, STAGE_DP));
        stageLp.setMargins(dp(activity, STAGE_INSET_DP), dp(activity, STAGE_INSET_DP), dp(activity, STAGE_INSET_DP), 0);
        // The page's header shows the mascot now, large and live: the card keeps the way into the studio.
        if (MascotPatch.SETTINGS.hero == null) card.addView(stageWrap, stageLp);

        // While it's hidden for an hour or tucked away: when it's back, and a way back now.
        LinearLayout away = new LinearLayout(activity);
        away.setGravity(Gravity.CENTER_VERTICAL);
        away.setPaddingRelative(dp(activity, 18), dp(activity, 12), dp(activity, 12), dp(activity, 2));
        TextView awayText = Fluid.text(activity, "", 14, p.text, Typeface.DEFAULT);
        awayText.setLineSpacing(0, 1.15f);
        away.addView(awayText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView back = Fluid.button(activity, p, "Bring it back", true, () -> {
            MascotOverlay overlay = MascotOverlay.current();
            if (overlay != null) {
                overlay.comeBack();
            } else {
                MascotPatch.setHiddenUntil(0);
                MascotPatch.setTucked(0);
            }
        });
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        back.setSingleLine(true);
        back.setPadding(dp(activity, 16), 0, dp(activity, 16), 0);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(activity, 36));
        backLp.setMarginStart(dp(activity, 12));
        away.addView(back, backLp);
        // The pill is 36 dp tall; a touch anywhere in the line's height round it (50 dp or more)
        // is on it.
        away.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int pad = dp(activity, 8);
            away.setTouchDelegate(new TouchDelegate(new Rect(back.getLeft() - pad, 0,
                    Math.min(away.getWidth(), back.getRight() + pad), away.getHeight()), back));
        });
        card.addView(away, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // The way into the studio: its icon, its name with the mascot's name and home under it,
        // and a chevron at the end. The whole card opens it.
        LinearLayout foot = new LinearLayout(activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPaddingRelative(dp(activity, 14), dp(activity, 12), dp(activity, 18), dp(activity, 14));
        FrameLayout tile = new FrameLayout(activity);
        GradientDrawable tileBg = new GradientDrawable();
        tileBg.setColor(p.accent);
        tileBg.setCornerRadius(dp(activity, 14));
        tile.setBackground(tileBg);
        ImageView sparkle = new ImageView(activity);
        sparkle.setImageDrawable(PatchIcons.line("sparkle", Color.WHITE, density, 22, 2f));
        tile.addView(sparkle, new FrameLayout.LayoutParams(dp(activity, 22), dp(activity, 22), Gravity.CENTER));
        foot.addView(tile, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPaddingRelative(dp(activity, 14), 0, 0, 0);
        TextView title = Fluid.text(activity, MascotPatch.SETTINGS.studioTitle, 16, p.text, Fluid.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(title);
        TextView where = Fluid.text(activity, "", 13, p.sub, Typeface.DEFAULT);
        where.setLineSpacing(0, 1.15f);
        where.setPadding(0, dp(activity, 3), 0, 0);
        labels.addView(where);
        foot.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(PatchIcons.line("chev", p.dark ? SystemColors.CHEVRON_ON_DARK : p.off, density, 16, 2.4f));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(dp(activity, 16), dp(activity, 16));
        chevronLp.setMarginStart(dp(activity, 10));
        foot.addView(chevron, chevronLp);
        card.addView(foot);

        Runnable update = () -> {
            String caption = MascotPatch.name() + ", " + Tr.t(where(MascotPatch.home()));
            where.setText(caption);
            card.setContentDescription(Tr.t(MascotPatch.SETTINGS.studioTitle) + ". " + caption + ". "
                    + Tr.t("Character, color, what it wears, how it moves"));
            long until = MascotPatch.hiddenUntil();
            if (until > System.currentTimeMillis()) {
                awayText.setText(Tr.f("Hidden until %s.",
                        android.text.format.DateFormat.getTimeFormat(activity).format(new java.util.Date(until))));
                away.setVisibility(View.VISIBLE);
            } else if (MascotPatch.tucked() != 0 && MascotPatch.home() == Mascot.Home.BAR) {
                awayText.setText(Tr.t("Tucked into the side of the bar."));
                away.setVisibility(View.VISIBLE);
            } else {
                away.setVisibility(View.GONE);
            }
        };
        update.run();

        // Follows the page's own rows (where it lives, what it does) while it's on screen, and
        // whether it's hidden or tucked.
        SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
            if (key == null || !key.startsWith("mascot_")) return;
            if (!key.startsWith("mascot_state_")) stage.showStored();
            update.run();
        };
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                // Its settings, and its state (hidden, tucked) kept in the bookkeeping file.
                Settings.addChangeListener(listener);
                Settings.addStateChangeListener(listener);
                // It may have come back or been hidden while the page was away.
                update.run();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                SharedPreferences prefs = Settings.preferencesOrNull();
                if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(listener);
                SharedPreferences state = Settings.stateOrNull();
                if (state != null) state.unregisterOnSharedPreferenceChangeListener(listener);
            }
        });

        Fluid.press(card, 0.98f, 0.98f);
        card.setOnClickListener(v -> MascotStudio.open(activity, null, () -> {
            if (refresh != null) refresh.run();
            else stage.showStored();
        }, v));
        return card;
    }

    // endregion

    // region Hello

    /** The hello on screen, while its activity lives (a destroyed activity takes its window along). */
    private static WeakReference<Activity> helloOn = new WeakReference<>(null);

    /** Whether the hello is up now. */
    static boolean helloShowing() {
        Activity activity = helloOn.get();
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    /** The look sheets show: a soft fill for tiles, rows and fields on the sheet's card. */
    private static int inset(Fluid.Palette p) {
        return p.dark ? SystemColors.TRACK_DARK : p.bg;
    }

    /**
     * "Meet your mascot": shown once per arming (see {@link MascotPatch}), once Instagram has
     * settled. A pick of three characters as live mascots and a name; Say hi stores both and
     * closes it. Closed any other way, nothing is stored and the mascot stays as it is.
     */
    public static void showHello(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || helloShowing()) return;
        Fluid.Palette p = Fluid.Palette.of(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        int fill = inset(p);
        LinearLayout sheet = BottomSheet.card(activity, p);
        // Hops and hearts may rise past a tile's edge; the card's own outline still cuts them.
        sheet.setClipChildren(false);
        // Takes the first focus itself, so the name field doesn't (and no keyboard comes up) until it's tapped.
        sheet.setFocusableInTouchMode(true);
        sheet.addView(BottomSheet.title(activity, p, "Meet your mascot"));
        sheet.addView(BottomSheet.note(activity, p, Tr.t(lives(MascotPatch.home())) + ". "
                + Tr.t("It keeps you company, never posts, never sends anything and naps when you do.")));

        // The three, with the one it is now among them (it may be one of the studio's others).
        Mascot.Character now = MascotPatch.character();
        Mascot.Character[] offer = HELLO.clone();
        boolean offered = false;
        for (Mascot.Character c : offer) offered |= c == now;
        if (!offered) {
            offer[2] = offer[1];
            offer[1] = offer[0];
            offer[0] = now;
        }
        int hue = MascotPatch.HUE.get();
        Mascot.Wear wear = MascotPatch.wear();
        int[] pick = {0};
        for (int k = 0; k < offer.length; k++) if (offer[k] == now) pick[0] = k;
        String stored = MascotPatch.NAME.get();
        EditText name = nameField(activity, p, fill, stored == null ? "" : stored.trim(), offer[pick[0]].title);

        LinearLayout choices = new LinearLayout(activity);
        choices.setClipChildren(false);
        // The rings stand 5 dp out of the tiles: the tiles' own edges line up with the field's.
        int ringGap = dp(activity, 5);
        choices.setPadding(dp(activity, 16) - ringGap, dp(activity, 18) - ringGap, dp(activity, 16) - ringGap, 0);
        FrameLayout[] rings = new FrameLayout[offer.length];
        TextView[] names = new TextView[offer.length];
        Runnable mark = () -> {
            for (int k = 0; k < offer.length; k++) {
                boolean on = k == pick[0];
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(dp(activity, 24) + ringGap);
                ring.setColor(Color.TRANSPARENT);
                if (on) ring.setStroke(Dims.dp(density, 2.5f), p.accent);
                rings[k].setBackground(ring);
                names[k].setTextColor(on ? p.accentInk : p.text);
                rings[k].setContentDescription(Tr.t(offer[k].title) + (on ? Tr.t(", chosen") : ""));
                rings[k].setSelected(on);
            }
        };
        // The body as the design has it: 62 dp of art per 100 units, so 45 dp wide.
        float bodyPx = 44 * density;
        float tallest = 0;
        for (Mascot.Character c : offer) tallest = Math.max(tallest, MascotArt.bodyHeight(c, bodyPx));
        int feetInset = dp(activity, 4);
        // Room over the tallest for a squash and a hop; a hat may rise into the padding.
        int mascotH = Math.round(tallest * 1.18f) + feetInset;
        for (int k = 0; k < offer.length; k++) {
            int index = k;
            Mascot.Character c = offer[k];
            FrameLayout ring = new FrameLayout(activity);
            ring.setClipChildren(false);
            ring.setPadding(ringGap, ringGap, ringGap, ringGap);
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setClipChildren(false);
            tile.setPadding(dp(activity, 6), dp(activity, 14), dp(activity, 6), dp(activity, 12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(fill);
            bg.setCornerRadius(dp(activity, 24));
            tile.setBackground(bg);
            // The plain characters to choose from: never the secret form, even on a day it's unlocked.
            MascotView mascot = liveMascot(activity, c, hue, wear, false, bodyPx);
            // A tap anywhere on the tile picks it (and pets it), so the mascot doesn't take it.
            mascot.setTapToPet(false);
            mascot.setBaseInset(feetInset);
            mascot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tile.addView(mascot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mascotH));
            TextView label = Fluid.text(activity, c.title, 14, p.text, Fluid.BOLD);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = dp(activity, 6);
            tile.addView(label, labelLp);
            ring.addView(tile, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            ring.setClickable(true);
            ring.setFocusable(true);
            ring.setOnClickListener(v -> {
                Body body = mascot.body();
                if (body != null) body.pet();
                mascot.wakeFrames();
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (pick[0] == index) return;
                // A name still the old character's (or none) follows the new one.
                String typed = name.getText().toString().trim();
                if (typed.isEmpty() || typed.equals(offer[pick[0]].title)) name.setText("");
                pick[0] = index;
                name.setHint(Tr.t(c.title));
                mark.run();
            });
            Fluid.press(ring, 0.95f, 0.93f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            choices.addView(ring, lp);
            rings[k] = ring;
            names[k] = label;
        }
        mark.run();
        sheet.addView(choices);

        TextView nameLabel = Fluid.text(activity, MascotPatch.NAME.title, 13, p.sub, Fluid.BOLD);
        nameLabel.setPadding(dp(activity, 22), dp(activity, 16), dp(activity, 22), dp(activity, 8));
        nameLabel.setLabelFor(View.generateViewId());
        name.setId(nameLabel.getLabelFor());
        sheet.addView(nameLabel);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, 52));
        nameLp.setMargins(dp(activity, 16), 0, dp(activity, 16), 0);
        sheet.addView(name, nameLp);

        Runnable[] close = new Runnable[1];
        boolean[] said = {false};
        TextView hi = Fluid.button(activity, p, "Say hi", true, () -> {
            // Once: a second tap while it slides away stores and pets nothing more.
            if (said[0]) return;
            said[0] = true;
            Mascot.Character c = offer[pick[0]];
            String typed = name.getText().toString().trim();
            MascotPatch.CHARACTER.set(c.ordinal());
            MascotPatch.NAME.set(typed.equals(c.title) ? "" : typed);
            close[0].run();
        });
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, 52));
        hiLp.setMargins(dp(activity, 16), dp(activity, 18), dp(activity, 16), 0);
        sheet.addView(hi, hiLp);
        TextView more = Fluid.text(activity, "More characters, colors and hats in the studio", 13, p.sub,
                Typeface.DEFAULT);
        more.setGravity(Gravity.CENTER);
        more.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), 0);
        sheet.addView(more);

        helloOn = new WeakReference<>(activity);
        try {
            close[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, () -> {
                if (helloOn.get() == activity) helloOn = new WeakReference<>(null);
                if (!said[0]) return;
                // The real one hides while a sheet covers the app and walks back once it's gone:
                // the pet waits for that, so it's seen.
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    MascotOverlay overlay = MascotOverlay.current();
                    if (overlay != null) overlay.pet();
                }, 500);
            });
        } catch (Throwable t) {
            helloOn = new WeakReference<>(null);
            throw t;
        }
        // After the sheet's first layout, when it's visible and can take focus.
        sheet.post(sheet::requestFocus);
    }

    // endregion

    // region Menu

    /**
     * Its long-press menu: the live mascot with its name and mood at the top, then pet, nap,
     * hide for an hour, change mascot (the studio, on the characters) and its settings.
     */
    public static void showMenu(Activity activity, MascotOverlay overlay) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Fluid.Palette p = Fluid.Palette.of(activity);
        LinearLayout sheet = BottomSheet.card(activity, p);

        // A hat may rise past the header's top; the card's outline still cuts it.
        sheet.setClipChildren(false);

        // The live mascot in a 60 dp square (a 43 dp body, its feet 6 dp up, as the design draws it),
        // centered with its name and mood.
        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setClipChildren(false);
        head.setPadding(dp(activity, 22), dp(activity, 12), dp(activity, 22), 0);
        MascotView mascot = liveMascot(activity, MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(),
                MascotPatch.secretToday(), 43 * activity.getResources().getDisplayMetrics().density);
        mascot.setBaseInset(dp(activity, 6));
        mascot.setContentDescription(Tr.f("Pet %s", MascotPatch.name()));
        head.addView(mascot, new LinearLayout.LayoutParams(dp(activity, 60), dp(activity, 60)));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(dp(activity, 14), 0, 0, 0);
        TextView title = Fluid.text(activity, MascotPatch.name(), 20, p.text, Fluid.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(title);
        TextView mood = Fluid.text(activity, mood(), 14, p.sub, Typeface.DEFAULT);
        mood.setLineSpacing(0, 1.15f);
        mood.setPadding(0, dp(activity, 3), 0, 0);
        words.addView(mood);
        head.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(head);

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(inset(p));
        bg.setCornerRadius(dp(activity, 24));
        rows.setBackground(bg);
        // Cuts the rows' pressed wash to the rounded corners.
        rows.setClipToOutline(true);
        Runnable[] close = new Runnable[1];
        // Each row closes the menu, then does its thing once the sheet is gone (see below), so
        // what it opens doesn't fight the sheet's slide.
        Runnable[] chosen = new Runnable[1];
        addRow(activity, p, rows, "hand", SystemColors.ORANGE, "Pet", null, false, close, chosen, () -> {
            MascotOverlay o = overlay(overlay);
            if (o != null) o.pet();
        });
        addRow(activity, p, rows, "moon", SystemColors.INDIGO, "Take a nap", "Until your next touch", false, close, chosen, () -> {
            MascotOverlay o = overlay(overlay);
            if (o != null) o.nap();
        });
        addRow(activity, p, rows, "timer", 0xFF8E8E93, "Hide for an hour", "It comes back on its own", false, close, chosen,
                () -> {
                    MascotOverlay o = overlay(overlay);
                    if (o != null) o.hideForAnHour();
                });
        addRow(activity, p, rows, "rotate", SystemColors.TEAL_LIGHT, "Change mascot", null, true, close, chosen,
                () -> MascotStudio.open(activity, MascotPatch.CHARACTER, null, null));
        addRow(activity, p, rows, "tune", 0xFF636366, "Mascot settings", null, true, close, chosen,
                () -> SettingsMenu.showPatch(activity, MascotPatch.SETTINGS));
        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowsLp.setMargins(dp(activity, 16), dp(activity, 16), dp(activity, 16), 0);
        sheet.addView(rows, rowsLp);
        close[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, () -> {
            MascotOverlay shown = overlay(overlay);
            if (shown != null) shown.menuClosed();
            Runnable action = chosen[0];
            chosen[0] = null;
            if (action == null || activity.isFinishing() || activity.isDestroyed()) return;
            try {
                action.run();
            } catch (Throwable t) {
                android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Mascot menu action failed", t);
            }
        });
    }

    /** The mascot on screen now (it may have been put back since the menu opened), else the one given. */
    private static MascotOverlay overlay(MascotOverlay given) {
        MascotOverlay now = MascotOverlay.current();
        return now != null ? now : given;
    }

    /** "Happy. Caught 6 likes today.", from what it caught today. */
    private static String mood() {
        int likes = MascotPatch.likesToday();
        if (likes == 1) return "Happy. Caught 1 like today.";
        if (likes > 1) return Tr.f("Happy. Caught %s likes today.", likes);
        return MascotPatch.REACTS_TO_LIKES.get() ? "Happy. Waiting for your next like." : "Happy to keep you company.";
    }

    private static void addRow(Activity activity, Fluid.Palette p, LinearLayout rows, String icon, int color,
                               String name, String sub, boolean opens, Runnable[] close, Runnable[] chosen,
                               Runnable action) {
        float density = activity.getResources().getDisplayMetrics().density;
        if (rows.getChildCount() > 0) {
            View div = new View(activity);
            div.setBackgroundColor(p.div);
            rows.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.max(1, dp(activity, 1))));
        }
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(activity, 18), dp(activity, 6), dp(activity, 16), dp(activity, 6));
        row.setMinimumHeight(dp(activity, 56));
        FrameLayout tile = new FrameLayout(activity);
        GradientDrawable tileBg = new GradientDrawable();
        tileBg.setColor(color);
        tileBg.setCornerRadius(dp(activity, 11));
        tile.setBackground(tileBg);
        ImageView glyph = new ImageView(activity);
        glyph.setImageDrawable(PatchIcons.line(icon, Color.WHITE, density, 19, 2f));
        tile.addView(glyph, new FrameLayout.LayoutParams(dp(activity, 19), dp(activity, 19), Gravity.CENTER));
        row.addView(tile, new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 34)));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(dp(activity, 14), 0, 0, 0);
        words.addView(Fluid.text(activity, name, 15, p.text, Fluid.BOLD));
        if (sub != null) {
            TextView s = Fluid.text(activity, sub, 13, p.sub, Typeface.DEFAULT);
            s.setPadding(0, dp(activity, 2), 0, 0);
            words.addView(s);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // A chevron only on the rows that open a page; the others just do their thing.
        if (opens) {
            ImageView chevron = new ImageView(activity);
            chevron.setImageDrawable(PatchIcons.line("chev", p.dark ? SystemColors.CHEVRON_ON_DARK : p.off, density, 14, 2.4f));
            row.addView(chevron, new LinearLayout.LayoutParams(dp(activity, 14), dp(activity, 14)));
        }
        row.setContentDescription(sub == null ? Tr.t(name) : Tr.t(name) + ". " + Tr.t(sub));
        row.setClickable(true);
        row.setFocusable(true);
        // A light wash over the whole row while it's held, as rows in the menu have.
        StateListDrawable wash = new StateListDrawable();
        wash.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(p.idle));
        wash.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        wash.setExitFadeDuration(200);
        row.setBackground(wash);
        row.setOnClickListener(v -> {
            // One row per menu: the first tap wins.
            if (chosen[0] != null) return;
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            chosen[0] = action;
            close[0].run();
        });
        rows.addView(row);
    }

    // endregion

    // region Shared pieces

    /**
     * A live mascot for a sheet: the real view, ticking by itself, a tap pets it.
     *
     * @param secret in its secret form (the one it is now, on a day that's unlocked)
     */
    private static MascotView liveMascot(Context context, Mascot.Character character, int hue, Mascot.Wear wear,
                                         boolean secret, float bodyPx) {
        MascotView view = new MascotView(context);
        view.setBodySize(bodyPx);
        Body body = view.body();
        if (body != null) {
            body.setLook(character, hue, wear, secret);
            body.setBounce(MascotPatch.BOUNCE.get() / 100f);
            body.setChattiness(MascotPatch.CHATTINESS.get() / 100f);
        }
        return view;
    }

    /**
     * The field its name is typed in, as the menu's text rows have it: a soft pill in
     * {@code fill}, bold words, an accent caret, as long as {@link MascotPatch#NAME} allows. The
     * hint is the character's name, which it goes by while the field is empty.
     */
    static EditText nameField(Context context, Fluid.Palette p, int fill, String text, String hint) {
        EditText field = new EditText(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(context, 26));
        field.setBackground(bg);
        field.setPadding(dp(context, 20), 0, dp(context, 20), 0);
        field.setGravity(Gravity.CENTER_VERTICAL);
        field.setSingleLine(true);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTypeface(Fluid.BOLD);
        field.setTextColor(p.text);
        field.setHintTextColor(p.sub);
        field.setHint(Tr.t(hint));
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MascotPatch.NAME.maxLength)});
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        // The input type can reset the face: set again after it.
        field.setTypeface(Fluid.BOLD);
        field.setText(text == null ? "" : text);
        field.setSelection(field.length());
        field.setHighlightColor((p.accent & 0x00FFFFFF) | 0x4D000000);
        field.setContentDescription(Tr.t(MascotPatch.NAME.title));
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable caret = new GradientDrawable();
            caret.setColor(p.accent);
            caret.setSize(Math.max(2, dp(context, 2)), dp(context, 20));
            field.setTextCursorDrawable(caret);
        }
        field.setOnEditorActionListener((v, actionId, event) -> {
            v.clearFocus();
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            return true;
        });
        return field;
    }

    private static int dp(Context context, float value) {
        return Fluid.dp(context, value);
    }

    // endregion
}
