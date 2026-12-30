package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.GlassGarage.TOP_ROW_DP;
import static app.southstar21.extension.instagram.liquidglass.GlassGarage.look;
import static app.southstar21.extension.instagram.liquidglass.GlassGarage.round;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Glyph;

/** The garage's saved builds: the builds page, its sheets (share, name, load, a build's menu) and the draft's name. */
final class GarageBuilds {
    private final GlassGarage garage;

    GarageBuilds(GlassGarage garage) {
        this.garage = garage;
    }

    /** The builds page over the garage, or null. */
    FrameLayout buildsPage;
    /** Closes the sheet open over the page (share, name, load, a build's menu), or null. */
    private Runnable sheetClose;
    /** Whether a sheet's window is up (open or closing), and the sheet waiting for it to go. */
    private boolean sheetUp;
    private Runnable nextSheet;
    /** The page while it slides away, and whether the stage's line waits for it to be gone. */
    private View leavingPage;
    private LinearLayout buildsList;
    /** The builds page's button at its bottom: save the build in the garage, or rename it. */
    private TextView buildsSave;
    /** The saved builds, read once and kept in step with every change. */
    private List<SavedBuilds.Build> savedBuilds;
    /** The last build loaded from a code, so the header can name it while it's unchanged. */
    String loadedCode, loadedName;

    private List<SavedBuilds.Build> savedBuilds() {
        if (savedBuilds == null) savedBuilds = SavedBuilds.all();
        return savedBuilds;
    }

    private void savedBuildsChanged() {
        savedBuilds = null;
        fillBuilds();
        garage.refresh();
    }

    /** The saved build {@code values} are, or null. */
    private SavedBuilds.Build savedBuildOf(Map<String, Integer> values) {
        String code = BuildCode.encode(values);
        for (SavedBuilds.Build b : savedBuilds()) if (b.code.equals(code)) return b;
        return null;
    }

    /** The draft's name for the header: a saved build's, a starter build's, or a loaded one's. */
    String draftName() {
        SavedBuilds.Build build = savedBuildOf(garage.draft);
        if (build != null) return build.name;
        String preset = NavbarStyle.presetMatching(garage.draft);
        if (preset != null) return preset + " build";
        if (loadedCode != null && loadedCode.equals(BuildCode.encode(garage.draft))) return loadedName;
        return garage.changes() == 0 ? "My build" : "My build, edited";
    }

    /** Whether the draft is saved, and how far it is from the bar. */
    private String draftStatus() {
        int n = garage.changes();
        String bar = n == 0 ? "on your bar" : n == 1 ? "1 change from your bar" : n + " changes from your bar";
        return (savedBuildOf(garage.draft) != null ? "Saved, " : "Not saved yet, ") + bar;
    }

    /** The line under the page's title: the draft's name, and what of it isn't on the bar yet. */
    String statusLine() {
        int n = garage.changes();
        String name = draftName();
        if (name.equals("My build, edited")) name = "My build";
        return name + (n == 0 ? ", on your bar now"
                : n == 1 ? ", 1 change not applied yet" : ", " + n + " changes not applied yet");
    }

    void openBuilds() {
        if (buildsPage != null || garage.closing) return;
        garage.releaseFocus();
        garage.playButtons.stopSweep();
        garage.hideChip();
        savedBuilds = null;
        FrameLayout page = new FrameLayout(garage.activity);
        page.setBackgroundColor(garage.pageBg);
        page.setClickable(true);
        LinearLayout col = new LinearLayout(garage.activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(garage.insetLeft, garage.insetTop, garage.insetRight, garage.insetBottom);
        page.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        col.addView(buildsHeader());
        ScrollView scroll = new ScrollView(garage.activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        buildsList = new LinearLayout(garage.activity);
        buildsList.setOrientation(LinearLayout.VERTICAL);
        buildsList.setPadding(0, 0, 0, dp(20));
        scroll.addView(buildsList);
        col.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // At the bottom, on the page's own color: no glass here, the garage's is under the page.
        FrameLayout bottom = new FrameLayout(garage.activity);
        bottom.setPadding(dp(16), dp(8), dp(16), dp(14));
        buildsSave = Fluid.button(garage.activity, garage.pal, "", true, () -> {
        });
        bottom.addView(buildsSave, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        col.addView(bottom);
        buildsPage = page;
        fillBuilds();
        page.setTranslationX(slide() * garage.root.getWidth());
        garage.root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // Slides in once it's laid out, so the first frame isn't spent building it; then the
        // garage under it stops drawing.
        afterLayout(page, () -> page.animate().translationX(0f).setDuration(340).setInterpolator(Motion.EASE).withLayer()
                .withEndAction(() -> {
                    if (buildsPage == page) garage.column.setVisibility(View.INVISIBLE);
                }).start());
    }

    /** The way the builds page comes in from: 1 the right, -1 the left when laid out right to left. */
    private float slide() {
        return Dims.isRtl(garage.activity) ? -1f : 1f;
    }

    void closeBuilds() {
        FrameLayout page = buildsPage;
        if (page == null) return;
        closeSheet();
        buildsPage = null;
        buildsList = null;
        buildsSave = null;
        garage.partsPanel.hideKeyboard(page);
        garage.column.setVisibility(View.VISIBLE);
        leavingPage = page;
        page.animate().translationX(slide() * garage.root.getWidth()).setDuration(280).setInterpolator(Motion.EASE).withLayer()
                .withEndAction(() -> {
                    garage.root.removeView(page);
                    if (leavingPage == page) leavingPage = null;
                }).start();
    }

    /** Runs {@code then} once {@code view} has been laid out, before it draws. */
    private static void afterLayout(View view, Runnable then) {
        view.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                then.run();
                return true;
            }
        });
    }

    /** The builds page's top: back to the garage, and a button to add a build from a code. */
    private View buildsHeader() {
        FrameLayout bar = new FrameLayout(garage.activity);
        bar.setPadding(dp(14), 0, dp(14), 0);
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_ROW_DP)));
        bar.addView(garage.solidRound(Fluid.Icon.BACK, "Back to the garage", this::closeBuilds),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        bar.addView(garage.solidRound(Fluid.Icon.PLUS, "Load a build from a code", this::loadSheet),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        return bar;
    }

    /** (Re)builds the page: your builds two by two, then the build in the garage to share. */
    private void fillBuilds() {
        LinearLayout list = buildsList;
        if (list == null) return;
        list.removeAllViews();
        String barCode = BuildCode.encode(garage.saved);
        String draftCode = BuildCode.encode(garage.draft);
        SavedBuilds.Build current = savedBuildOf(garage.draft);

        // Your builds, two by two.
        List<View> tiles = new ArrayList<>();
        for (SavedBuilds.Build build : savedBuilds()) {
            Map<String, Integer> values;
            try {
                values = loadable(BuildCode.decode(build.code));
            } catch (BuildCode.BadCode e) {
                continue;
            }
            tiles.add(buildTile(build, values, build.code.equals(barCode), build.code.equals(draftCode), tiles.size()));
        }

        LinearLayout head = new LinearLayout(garage.activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(24), dp(2), dp(24), 0);
        head.addView(Fluid.title(garage.activity, "My builds", garage.pal));
        // Counts the builds shown: one this version can't read is left out.
        int n = tiles.size();
        TextView count = Fluid.text(garage.activity, n == 0 ? "Save a build and it shows up here, ready to load again or share."
                : n == 1 ? "1 saved. Tap it to load it into the garage."
                : n + " saved. Tap one to load it into the garage.", 14, garage.subColor, Typeface.DEFAULT);
        count.setLineSpacing(0, 1.15f);
        count.setPadding(0, dp(6), 0, 0);
        head.addView(count);
        list.addView(head);

        for (int i = 0; i < tiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(garage.activity);
            row.setBaselineAligned(false);
            for (int k = 0; k < 2; k++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (k == 1) lp.setMarginStart(dp(12));
                row.addView(i + k < tiles.size() ? tiles.get(i + k) : new View(garage.activity), lp);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.setMargins(dp(16), dp(i == 0 ? 22 : 12), dp(16), 0);
            list.addView(row, rowLp);
        }

        // The build in the garage: big and live, its name to name it, and its code to share.
        list.addView(Fluid.heading(garage.activity, "In the garage", garage.pal));
        LinearLayout card = new LinearLayout(garage.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(garage.activity, garage.pal, 26));
        card.setPadding(dp(6), dp(6), dp(6), dp(16));
        card.addView(realStage(new HashMap<>(garage.draft), Builds.barWidthDp(garage.activity), dp(20), true),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(170)));

        LinearLayout nameRow = new LinearLayout(garage.activity);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.setPadding(dp(12), dp(14), dp(12), 0);
        TextView name = Fluid.text(garage.activity, draftName(), 18, garage.textColor, Fluid.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
        LinearLayout.LayoutParams pencilLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        pencilLp.setMarginStart(dp(8));
        nameRow.addView(garage.new Glyph("pencil", garage.subColor), pencilLp);
        nameRow.setContentDescription(current != null ? "Rename " + current.name : "Name and save this build");
        nameRow.setOnClickListener(v -> {
            if (current != null) renameBuild(current);
            else saveDraft();
        });
        card.addView(nameRow);
        TextView status = Fluid.text(garage.activity, draftStatus(), 13, garage.subColor, Typeface.DEFAULT);
        status.setPadding(dp(12), dp(4), dp(12), 0);
        card.addView(status);

        LinearLayout codeRow = new LinearLayout(garage.activity);
        codeRow.setGravity(Gravity.CENTER_VERTICAL);
        codeRow.setPaddingRelative(dp(12), dp(12), dp(10), 0);
        TextView code = Fluid.text(garage.activity, draftCode, 14, garage.subColor, Typeface.MONOSPACE);
        code.setLetterSpacing(0.03f);
        code.setSingleLine(true);
        code.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        codeRow.addView(code, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView copy = smallPill("Copy", false);
        copy.setOnClickListener(v -> copyCode(draftCode, copy));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        copyLp.setMarginStart(dp(10));
        codeRow.addView(copy, copyLp);
        TextView send = smallPill("Send", true);
        send.setContentDescription("Share this build");
        send.setOnClickListener(v -> openShare(draftName(), draftCode, new HashMap<>(garage.draft)));
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        sendLp.setMarginStart(dp(8));
        codeRow.addView(send, sendLp);
        card.addView(codeRow);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(16), 0, dp(16), 0);
        list.addView(card, cardLp);

        // Save it, or rename it once it's saved.
        TextView save = buildsSave;
        if (save != null) {
            if (current == null) {
                save.setText("Save the build in the garage");
                save.setTextColor(Color.WHITE);
                save.setBackground(Fluid.pill(garage.accent));
                save.setOnClickListener(v -> saveDraft());
            } else {
                save.setText("Rename “" + current.name + "”");
                save.setTextColor(garage.textColor);
                save.setBackground(garage.cardPill());
                save.setOnClickListener(v -> renameBuild(current));
            }
        }
    }

    /** A small pill button: the card's Copy and Send. */
    private TextView smallPill(String label, boolean primary) {
        TextView b = Fluid.text(garage.activity, label, 14, primary ? Color.WHITE : garage.textColor, Fluid.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setBackground(primary ? Fluid.pill(garage.accent) : Fluid.pill(garage.innerBg));
        b.setContentDescription(label);
        garage.pressable(b);
        return b;
    }

    /** A wide rounded button with a glyph and a label: the share sheet's Copy, Send and Community. */
    private LinearLayout actionButton(String label, String glyph, boolean primary) {
        LinearLayout b = new LinearLayout(garage.activity);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(primary ? garage.accent : garage.innerBg));
        int color = primary ? Color.WHITE : garage.textColor;
        b.addView(garage.new Glyph(glyph, color), new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView t = garage.text(label, 15, color, true);
        t.setPaddingRelative(dp(8), 0, 0, 0);
        b.addView(t);
        b.setContentDescription(label);
        garage.pressable(b);
        return b;
    }

    private void copyCode(String code, TextView label) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                garage.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Build code", code));
        // Its own words, kept from the first tap: a second tap within the moment would read "Copied".
        Object[] own = label.getTag() instanceof Object[] ? (Object[]) label.getTag()
                : new Object[]{label.getText(), label.getCurrentTextColor()};
        label.setTag(own);
        CharSequence was = (CharSequence) own[0];
        int color = (Integer) own[1];
        label.setText("Copied");
        label.setTextColor(garage.good);
        label.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        garage.handler.postDelayed(() -> {
            label.setText(was);
            label.setTextColor(color);
        }, 1600);
    }

    /**
     * A saved build: its bar on a small still stage over a poster, its name and when it was saved,
     * and a button for its menu. Tap to load it, hold for the menu.
     */
    private View buildTile(SavedBuilds.Build build, Map<String, Integer> values, boolean onBar, boolean inGarage,
                           int index) {
        LinearLayout tile = new LinearLayout(garage.activity);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setBackground(Fluid.card(garage.activity, garage.pal, 26));
        tile.setPadding(dp(6), dp(6), dp(6), dp(6));
        if (inGarage) {
            GradientDrawable ring = new GradientDrawable();
            ring.setCornerRadius(dp(26));
            ring.setStroke(dp(2), garage.accent);
            tile.setForeground(ring);
        }
        FrameLayout picture = new FrameLayout(garage.activity);
        Builds.Stage still = Builds.stage(garage.activity, build.code, Builds.barWidthDp(garage.activity), dp(20), false);
        if (still != null) {
            still.poster(index);
            picture.addView(still.view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
        if (onBar) {
            LinearLayout chipOn = new LinearLayout(garage.activity);
            chipOn.setGravity(Gravity.CENTER_VERTICAL);
            chipOn.setBackground(Fluid.pill(0xE6FFFFFF));
            chipOn.setPaddingRelative(dp(8), 0, dp(9), 0);
            chipOn.addView(garage.new Glyph("check", garage.pal.accent), new LinearLayout.LayoutParams(dp(12), dp(12)));
            TextView on = Fluid.text(garage.activity, "On your bar", 11, garage.pal.accent, Fluid.BOLD);
            on.setPaddingRelative(dp(4), 0, 0, 0);
            chipOn.addView(on);
            FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(22),
                    Gravity.TOP | Gravity.START);
            chipLp.setMargins(0, dp(10), 0, 0);
            chipLp.setMarginStart(dp(10));
            chipLp.setMarginEnd(0);
            picture.addView(chipOn, chipLp);
        }
        tile.addView(picture, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));

        LinearLayout info = new LinearLayout(garage.activity);
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setPaddingRelative(dp(8), dp(10), dp(2), 0);
        LinearLayout words = new LinearLayout(garage.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(garage.activity, build.name, 15, garage.textColor, Fluid.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        String state = onBar ? "On your bar" : inGarage ? "In the garage" : savedLabel(build.savedAt);
        TextView stateText = Fluid.text(garage.activity, inGarage ? "In the garage" : savedLabel(build.savedAt), 12,
                inGarage ? garage.accentInk : garage.subColor, inGarage ? Fluid.BOLD : Typeface.DEFAULT);
        stateText.setSingleLine(true);
        stateText.setPadding(0, dp(3), 0, 0);
        words.addView(stateText);
        info.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout more = new FrameLayout(garage.activity);
        more.setBackground(Fluid.pill(garage.innerBg));
        more.addView(garage.new Glyph("dots", garage.textColor), new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        more.setContentDescription("More for " + build.name);
        more.setOnClickListener(v -> buildMenu(build));
        Fluid.press(more, 0.9f, 0.84f);
        info.addView(more, new LinearLayout.LayoutParams(dp(30), dp(30)));
        tile.addView(info);

        tile.setContentDescription(build.name + ", " + state + ". Opens it in the garage.");
        tile.setOnClickListener(v -> loadBuild(build.name, build.code, values));
        tile.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            buildMenu(build);
            return true;
        });
        garage.pressable(tile);
        return tile;
    }

    private static String savedLabel(long at) {
        if (at <= 0) return "Saved";
        java.util.Locale locale = java.util.Locale.getDefault();
        // The year too, once it isn't this one.
        java.util.Calendar then = java.util.Calendar.getInstance(), now = java.util.Calendar.getInstance();
        then.setTimeInMillis(at);
        boolean thisYear = then.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR);
        String pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, thisYear ? "dMMM" : "dMMMy");
        return "Saved " + new java.text.SimpleDateFormat(pattern, locale).format(new java.util.Date(at));
    }

    /** {@code values} over the draft: the look settings a code leaves out keep what the draft has. */
    Map<String, Integer> loadable(Map<String, Integer> values) {
        Map<String, Integer> merged = new HashMap<>(garage.draft);
        merged.putAll(knownTint(values));
        return merged;
    }

    /**
     * {@code values} with a tint this version has no swatch for (codes have room for more) as
     * the default, which is what the bar shows once it's applied.
     */
    static Map<String, Integer> knownTint(Map<String, Integer> values) {
        Map<String, Integer> map = new HashMap<>(values);
        Integer tint = map.get(NavbarStyle.TINT.key);
        if (tint != null && (tint < 0 || tint >= NavbarStyle.TINT.labels.length)) {
            map.put(NavbarStyle.TINT.key, NavbarStyle.TINT.getDefault());
        }
        return map;
    }

    /** Opens a build in the garage as the draft, with a few seconds to undo it. Nothing is stored. */
    void loadBuild(String name, String code, Map<String, Integer> values) {
        Map<String, Integer> before = new HashMap<>(garage.draft);
        String wasCode = loadedCode, wasName = loadedName;
        loadedCode = code;
        loadedName = name;
        closeBuilds();
        garage.setAll(values);
        garage.playButtons.showToast("“" + name + "” is in the garage", () -> {
            loadedCode = wasCode;
            loadedName = wasName;
            garage.setAll(before);
        });
    }

    /**
     * The real stage, as in the garage: the bar drawn in {@code values} over the feed, laid out
     * {@code virtualDp} wide and scaled to fit, so a small one shows the same as a big one. A
     * still draws until its glass has settled and stops; a live one keeps the feed moving and
     * takes touches (a tap moves the selection). Rounded by {@code corner}.
     */
    private View realStage(Map<String, Integer> values, float virtualDp, float corner, boolean live) {
        NavbarStyle style = look(values);
        NavbarPreview preview = NavbarPreview.standalone(garage.activity, () -> style);
        preview.garageTheme(garage.pal.dark);
        preview.garageBackdrop(0);
        if (!live) preview.still();
        preview.setPivotX(0);
        preview.setPivotY(0);
        int virtualW = dp(virtualDp);
        FrameLayout box = new FrameLayout(garage.activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                // A still is a picture: touches go to what holds it, e.g. a tile to load.
                return !live;
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                return false;
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                if (w == 0) return;
                float s = w / (float) virtualW;
                preview.setScaleX(s);
                preview.setScaleY(s);
                int virtualH = (int) Math.ceil(h / s);
                ViewGroup.LayoutParams lp = preview.getLayoutParams();
                if (lp.height != virtualH) {
                    lp.height = virtualH;
                    post(() -> preview.setLayoutParams(lp));
                }
            }
        };
        // A picture of the bar, placed by its top left corner: left to right whatever the page is.
        box.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        if (corner > 0) {
            box.setBackground(round(Color.BLACK, corner));
            box.setClipToOutline(true);
        }
        box.setClipChildren(true);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        box.addView(preview, new FrameLayout.LayoutParams(virtualW, Math.round(virtualW * 0.55f)));
        // A still is kept as a picture once settled: scrolling moves it without drawing the glass.
        if (!live) box.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        return box;
    }

    /** A text field in the garage's look: a soft rounded fill, ringed in the accent while typing. */
    private android.widget.EditText field(String hint, float sp) {
        android.widget.EditText field = new android.widget.EditText(garage.activity);
        field.setHint(hint);
        field.setTextColor(garage.textColor);
        field.setHintTextColor(garage.faintColor);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        field.setSingleLine(true);
        GradientDrawable bg = round(garage.innerBg, dp(16));
        bg.setStroke(dp(2), garage.innerBg);
        field.setBackground(bg);
        field.setOnFocusChangeListener((v, has) -> bg.setStroke(dp(2), has ? garage.accent : garage.innerBg));
        field.setPadding(dp(16), dp(14), dp(16), dp(14));
        field.setHighlightColor((garage.accent & 0x00FFFFFF) | 0x66000000);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(garage.accent);
            cursor.setSize(dp(2), dp(20));
            field.setTextCursorDrawable(cursor);
        }
        return field;
    }

    /** The last text pasted in, whole, for the build's name in it. */
    private String pendingPaste;

    /** A loaded build's name: yours or a starter's, the one in the shared message, or "Shared build". */
    private String nameFor(String typed, String code, Map<String, Integer> values) {
        SavedBuilds.Build mine = savedBuildOf(values);
        if (mine != null) return mine.name;
        String preset = NavbarStyle.presetMatching(values);
        if (preset != null) return preset + " build";
        String pastedCode = BuildCode.find(pendingPaste);
        String message = pastedCode != null && pastedCode.equalsIgnoreCase(BuildCode.find(typed)) ? pendingPaste : typed;
        String name = BuildCode.nameIn(message);
        return name != null ? name : "Shared build";
    }

    // Sheets: share, a name, a code to load, a build's menu. One at a time, in the garage's look.

    /**
     * Opens a sheet, the menu's own (it springs up, drags down to close), with its handle and a
     * title unless null, and returns it to fill. {@code typing}: it has a field to type in.
     */
    LinearLayout openSheet(String title, boolean typing) {
        LinearLayout card = new LinearLayout(garage.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        // Its card and corners come from BottomSheet.
        card.setPadding(dp(18), dp(8), dp(18), dp(18));
        View handle = new View(garage.activity);
        handle.setBackground(round(garage.pal.off, dp(3)));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(14);
        card.addView(handle, handleLp);
        if (title != null) {
            TextView head = Fluid.text(garage.activity, title, 20, garage.textColor, Fluid.BOLD);
            head.setGravity(Gravity.CENTER);
            head.setSingleLine(true);
            head.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        Runnable show = () -> {
            Runnable[] mine = new Runnable[1];
            mine[0] = app.southstar21.extension.shared.settings.BottomSheet.present(garage.activity, card,
                    garage.pal.dark ? 0.45f : 0.3f, garage.pal.dark,
                    typing, () -> {
                        if (sheetClose == mine[0]) sheetClose = null;
                        sheetUp = false;
                        // A sheet opened from this one (Rename from a build's menu) comes up now
                        // it's gone, not over it while it slides away.
                        Runnable next = nextSheet;
                        nextSheet = null;
                        if (next != null) next.run();
                    });
            sheetClose = mine[0];
            sheetUp = true;
        };
        if (sheetUp) {
            // Only on the page it was asked for, garage or builds, and not while the garage closes.
            View page = buildsPage;
            nextSheet = () -> {
                if (buildsPage == page && !garage.closing) show.run();
            };
            closeSheet();
        } else {
            show.run();
        }
        return card;
    }

    void closeSheet() {
        Runnable close = sheetClose;
        sheetClose = null;
        if (close != null) close.run();
    }

    TextView sheetText(String s) {
        TextView say = garage.text(s, 14, garage.subColor, false);
        say.setGravity(Gravity.CENTER);
        say.setLineSpacing(0, 1.15f);
        say.setPadding(dp(8), dp(8), dp(8), 0);
        return say;
    }

    /** Two buttons side by side at the bottom of a sheet. */
    LinearLayout sheetButtons(View left, View right) {
        LinearLayout row = new LinearLayout(garage.activity);
        row.addView(left, new LinearLayout.LayoutParams(0, dp(52), 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lp.setMarginStart(dp(10));
        row.addView(right, lp);
        return row;
    }

    LinearLayout.LayoutParams below(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        return lp;
    }

    /** A build's menu: share, rename or delete it. */
    private void buildMenu(SavedBuilds.Build build) {
        LinearLayout card = openSheet(build.name, false);
        LinearLayout group = new LinearLayout(garage.activity);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setBackground(round(garage.innerBg, dp(20)));
        // Share opens the share sheet, which also shares to Community when that's there.
        String[] items = {"Share", "Rename", "Delete"};
        String[] glyphs = {"share", "pencil", "trash"};
        int delete = items.length - 1;
        // One pick: the sheet takes taps while it slides away.
        boolean[] picked = {false};
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                View line = new View(garage.activity);
                line.setBackgroundColor(garage.pal.dark ? 0x14FFFFFF : 0x12000000);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                lp.setMarginStart(dp(53));
                lp.setMarginEnd(dp(16));
                group.addView(line, lp);
            }
            // Like the menu's rows: a line icon first, in the words' color.
            LinearLayout row = new LinearLayout(garage.activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dp(18), 0, dp(16), 0);
            int ink = i == delete ? garage.bad : garage.textColor;
            row.addView(garage.new Glyph(glyphs[i], ink), new LinearLayout.LayoutParams(dp(21), dp(21)));
            TextView word = garage.text(items[i], 16, ink, true);
            word.setPaddingRelative(dp(14), 0, 0, 0);
            row.addView(word, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            garage.pressable(row);
            String item = items[i];
            row.setOnClickListener(v -> {
                if (picked[0]) return;
                picked[0] = true;
                if ("Share".equals(item)) {
                    try {
                        openShare(build.name, build.code, loadable(BuildCode.decode(build.code)));
                    } catch (BuildCode.BadCode ignored) {
                        closeSheet();
                    }
                } else if ("Rename".equals(item)) {
                    renameBuild(build);
                } else {
                    closeSheet();
                    deleteBuild(build);
                }
            });
            group.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        }
        card.addView(group, below(18));
    }

    private void deleteBuild(SavedBuilds.Build build) {
        int index = 0;
        List<SavedBuilds.Build> builds = savedBuilds();
        for (int i = 0; i < builds.size(); i++) if (builds.get(i).code.equals(build.code)) index = i;
        int at = index;
        SavedBuilds.remove(build.code);
        savedBuildsChanged();
        garage.playButtons.showToast("Deleted “" + build.name + "”", () -> {
            SavedBuilds.restore(at, build);
            savedBuildsChanged();
        });
    }

    private void saveDraft() {
        nameSheet("Save build", "Keeps it here to load again or share.", suggestedName(), "Save",
                new HashMap<>(garage.draft), name -> {
                    List<SavedBuilds.Build> added = SavedBuilds.add(name, BuildCode.encode(garage.draft));
                    String wasCode = loadedCode;
                    loadedCode = null;
                    savedBuildsChanged();
                    // At 40 the oldest makes room: say so, with a few seconds to take it back.
                    if (added.size() > 1) {
                        garage.playButtons.showToast("Saved. “" + added.get(added.size() - 1).name + "” made room (40 at most)", () -> {
                            SavedBuilds.undoAdd(added);
                            loadedCode = wasCode;
                            savedBuildsChanged();
                        });
                    }
                });
    }

    private void renameBuild(SavedBuilds.Build build) {
        Map<String, Integer> values;
        try {
            values = loadable(BuildCode.decode(build.code));
        } catch (BuildCode.BadCode e) {
            return;
        }
        nameSheet("Rename build", null, build.name, "Rename", values, name -> {
            // Unique among the others, as Save makes it.
            java.util.Set<String> taken = new java.util.HashSet<>();
            for (SavedBuilds.Build b : savedBuilds()) if (!b.code.equals(build.code)) taken.add(b.name);
            String unique = name;
            for (int n = 2; taken.contains(unique); n++) unique = name + " " + n;
            SavedBuilds.rename(build.code, unique);
            savedBuildsChanged();
        });
    }

    /** The draft's name, made unique among the saved builds. */
    private String suggestedName() {
        String base = draftName();
        if (base.equals("My build, edited")) base = "My build";
        java.util.Set<String> taken = new java.util.HashSet<>();
        for (SavedBuilds.Build b : savedBuilds()) taken.add(b.name);
        String name = base;
        for (int n = 2; taken.contains(name); n++) name = base + " " + n;
        return name;
    }

    private interface NameCallback {
        void named(String name);
    }

    /**
     * Asks for a name in a sheet over the keyboard: the build small, a title and what saving
     * does, the name all selected, with a button to clear it.
     */
    private void nameSheet(String title, String say, String start, String ok, Map<String, Integer> values,
                           NameCallback then) {
        LinearLayout card = openSheet(null, true);
        LinearLayout head = new LinearLayout(garage.activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(realStage(values, Builds.barWidthDp(garage.activity), dp(10), false),
                new LinearLayout.LayoutParams(dp(72), dp(46)));
        LinearLayout words = new LinearLayout(garage.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(dp(12), 0, 0, 0);
        words.addView(Fluid.text(garage.activity, title, 18, garage.textColor, Fluid.BOLD));
        if (say != null) {
            TextView sub = garage.text(say, 13, garage.subColor, false);
            sub.setPadding(0, dp(2), 0, 0);
            words.addView(sub);
        }
        head.addView(words);
        card.addView(head);

        FrameLayout box = new FrameLayout(garage.activity);
        android.widget.EditText field = field("Name", 17);
        field.setPaddingRelative(dp(14), dp(13), dp(44), dp(13));
        field.setText(start);
        field.setSelectAllOnFocus(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
        box.addView(field, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View clear = new View(garage.activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                float c = getWidth() / 2f, r = dp(11);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(garage.pal.dark ? 0xFF55555E : 0xFFB4B4BE);
                canvas.drawCircle(c, c, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1.8f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(garage.innerBg);
                float k = dp(4);
                canvas.drawLine(c - k, c - k, c + k, c + k, paint);
                canvas.drawLine(c + k, c - k, c - k, c + k, paint);
            }
        };
        clear.setContentDescription("Clear the name");
        clear.setOnClickListener(v -> field.setText(""));
        FrameLayout.LayoutParams clearLp = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END | Gravity.CENTER_VERTICAL);
        clearLp.setMarginEnd(dp(4));
        box.addView(clear, clearLp);
        clear.setVisibility(start.isEmpty() ? View.GONE : View.VISIBLE);
        card.addView(box, below(16));

        TextView cancel = sheetButton("Cancel", false);
        cancel.setOnClickListener(v -> closeSheet());
        TextView done = sheetButton(ok, true);
        card.addView(sheetButtons(cancel, done), below(14));

        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        // Once: the sheet takes taps while it slides away, and a keyboard's Enter comes down and up.
        boolean[] finished = {false};
        Runnable finish = () -> {
            if (finished[0]) return;
            finished[0] = true;
            String name = SavedBuilds.clean(field.getText().toString());
            closeSheet();
            then.named(name);
            done.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        };
        done.setOnClickListener(v -> finish.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            finish.run();
            return true;
        });
        // The keyboard comes up with the sheet.
        field.post(() -> {
            field.requestFocus();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    garage.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        });
    }

    /** A full width button for a sheet. */
    TextView sheetButton(String s, boolean primary) {
        TextView b = Fluid.text(garage.activity, s, 16, primary ? Color.WHITE : garage.textColor, Fluid.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(primary ? garage.accent : garage.innerBg));
        b.setClickable(true);
        b.setFocusable(true);
        garage.pressable(b);
        return b;
    }

    /** A button for a sheet with a glyph before its label. */
    private LinearLayout sheetAction(String label, String glyph, boolean primary) {
        return actionButton(label, glyph, primary);
    }

    /** The sheet to paste a code: Paste reads the clipboard and loads it right away. */
    private void loadSheet() {
        LinearLayout card = openSheet("Load a build", true);
        card.addView(sheetText("Paste a code someone shared. It opens in the garage first, "
                + "and nothing changes until you tap Apply."));
        android.widget.EditText field = field("Paste build code\u2026", 16);
        field.setTypeface(Typeface.MONOSPACE);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        field.setContentDescription("Build code");
        card.addView(field, below(16));
        TextView error = garage.text("", 13, garage.bad, false);
        error.setPadding(dp(4), dp(8), dp(4), 0);
        error.setVisibility(View.GONE);
        card.addView(error);
        LinearLayout paste = sheetAction("Paste", "paste", false);
        TextView load = sheetButton("Load", true);
        card.addView(sheetButtons(paste, load), below(14));

        // Loads once: the sheet takes taps while it slides away, and a keyboard's Enter comes down and up.
        boolean[] loaded = {false};
        Runnable tryLoad = () -> {
            if (loaded[0]) return;
            String text = field.getText().toString();
            try {
                Map<String, Integer> values = loadable(BuildCode.decode(text));
                String code = BuildCode.encode(values);
                String name = nameFor(text, code, values);
                loaded[0] = true;
                closeSheet();
                loadBuild(name, code, values);
            } catch (BuildCode.BadCode e) {
                error.setText(e.getMessage());
                error.setVisibility(View.VISIBLE);
                // The field's ring turns red with the message, as the bug form's does.
                ((GradientDrawable) field.getBackground()).setStroke(dp(2), garage.bad);
                field.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
        };
        load.setOnClickListener(v -> tryLoad.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            tryLoad.run();
            return true;
        });
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (error.getVisibility() == View.GONE) return;
                error.setVisibility(View.GONE);
                ((GradientDrawable) field.getBackground()).setStroke(dp(2), field.hasFocus() ? garage.accent : garage.innerBg);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        paste.setOnClickListener(v -> {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                    garage.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            android.content.ClipData clip = clipboard != null ? clipboard.getPrimaryClip() : null;
            CharSequence pasted = clip != null && clip.getItemCount() > 0 ? clip.getItemAt(0).coerceToText(garage.activity) : null;
            if (pasted == null || pasted.length() == 0) {
                error.setText("Nothing to paste: copy a build code first.");
                error.setVisibility(View.VISIBLE);
                return;
            }
            // A whole shared message: keep its name, show only the code.
            String code = BuildCode.find(pasted.toString());
            pendingPaste = pasted.toString();
            field.setText(code != null ? code : pasted.toString());
            field.setSelection(field.getText().length());
            if (code != null) tryLoad.run();
        });
    }

    /** The share sheet: the build, its code to copy, and Send to share it with its name. */
    void openShare(String draftName, String code, Map<String, Integer> values) {
        // The header's "My build, edited" is about the bar; shared, it's just the build.
        String name = draftName.endsWith(", edited")
                ? draftName.substring(0, draftName.length() - ", edited".length()) : draftName;
        LinearLayout card = openSheet("Share “" + name + "”", false);
        View preview = realStage(values, Builds.barWidthDp(garage.activity), dp(18), false);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(140));
        previewLp.topMargin = dp(14);
        card.addView(preview, previewLp);

        LinearLayout box = new LinearLayout(garage.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(round(garage.innerBg, dp(20)));
        box.setPadding(dp(10), dp(16), dp(10), dp(14));
        TextView label = garage.cond("Build code", 11, garage.faintColor);
        box.addView(label);
        TextView codeText = garage.text(code, 18, garage.textColor, true);
        codeText.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        codeText.setGravity(Gravity.CENTER);
        codeText.setPadding(0, dp(8), 0, 0);
        box.addView(codeText);
        TextView say = garage.text("Holds every tuning value. Paste it into any garage.", 12, garage.subColor, false);
        say.setGravity(Gravity.CENTER);
        say.setPadding(0, dp(8), 0, 0);
        box.addView(say);
        card.addView(box, below(14));

        // With Community themes: for everyone, after a look. Not saved first: sending is enough.
        boolean community = app.southstar21.extension.instagram.community.CommunityPatch.isIncluded();
        if (community) {
            LinearLayout everyone = sheetAction("Share to Community", "send", true);
            everyone.setOnClickListener(v -> {
                closeSheet();
                // Once this sheet has gone down.
                garage.handler.postDelayed(() -> app.southstar21.extension.instagram.community.Community
                        .shareBuild(garage.activity, name, code), 280);
            });
            LinearLayout.LayoutParams everyoneLp = below(14);
            everyoneLp.height = dp(52);
            card.addView(everyone, everyoneLp);
        }
        LinearLayout copy = sheetAction("Copy", "copy", false);
        copy.setOnClickListener(v -> copyCode(code, (TextView) copy.getChildAt(1)));
        LinearLayout send = sheetAction("Send", "share", !community);
        send.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, BuildCode.message(name, code));
            try {
                garage.activity.startActivity(android.content.Intent.createChooser(intent, "Share “" + name + "”"));
            } catch (RuntimeException ignored) {
                // Nothing to share with: the code is still there to copy.
            }
        });
        card.addView(sheetButtons(copy, send), below(community ? 10 : 14));
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
