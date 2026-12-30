package app.morphe.extension.syncforreddit.help;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * A help page, drawn as a window of its own over the screen it was opened from.
 *
 * <p><b>Native views in the app's own colours, not rendered Markdown.</b> Each block of the page
 * becomes what it is for: a choice becomes a grid of cards to pick from, numbered steps become
 * steps with their numbers in a circle, code becomes a box that copies itself when tapped, and
 * GitHub's alerts become coloured callouts. The colours are read off the theme of the screen it
 * is opened over, so it follows Sync's light and dark themes and its accent.
 *
 * <p>Nothing is drawn from a resource, since most of the app's drawables are stubs the shrinker
 * left behind; every shape here is a {@link GradientDrawable} built in code.
 */
final class HelpWindow {
    private static final int TITLE_SP = 26;
    private static final int BODY_SP = 16;

    private final Context context;
    private final String page;
    private final HelpDocument document;
    private final float density;

    private final int background;
    private final int text;
    private final int secondary;
    private final int accent;
    private final int surface;
    private final boolean dark;

    private Dialog dialog;

    HelpWindow(Context context, String page, HelpDocument document) {
        this.context = context;
        this.page = page;
        this.document = document;
        this.density = context.getResources().getDisplayMetrics().density;

        this.background = attribute(android.R.attr.colorBackground, Color.WHITE);
        this.text = attribute(android.R.attr.textColorPrimary, Color.BLACK);
        this.secondary = attribute(android.R.attr.textColorSecondary, Color.GRAY);
        this.accent = accentOf(context);
        this.dark = luminance(background) < 0.5;
        this.surface = blend(background, text, dark ? 0.08f : 0.05f);
    }

    void show() {
        dialog = new Dialog(context, dark
                ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        root.setFitsSystemWindows(true);

        root.addView(topBar());

        ScrollView scrolling = new ScrollView(context);
        LinearLayout content = column();
        content.setPadding(dp(20), dp(4), dp(20), dp(32));
        scrolling.addView(content);
        root.addView(scrolling, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView title = textView(document.title, TITLE_SP, text);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(title, spaced(0, 12));

        addBlocks(content, document.blocks);
        content.addView(footer(), spaced(28, 0));

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(background));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            barsInThePage(window);
        }
        dialog.show();
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.shown(dialog);
    }

    /**
     * The status bar and the navigation bar in the page's own color, with icons that read on it.
     * The window's theme left them gray and black, which read as bands across the top and the
     * foot of a light page.
     */
    @SuppressWarnings("deprecation")
    private void barsInThePage(Window window) {
        try {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(background);
            window.setNavigationBarColor(background);
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | (android.os.Build.VERSION.SDK_INT >= 26
                            ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
            decor.setSystemUiVisibility(dark ? flags & ~light : flags | light);
            if (android.os.Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
                int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                window.getInsetsController().setSystemBarsAppearance(dark ? 0 : mask, mask);
            }
        } catch (Throwable ex) {
            app.morphe.extension.shared.Logger.printInfo(() -> "help: could not color the bars: " + ex);
        }
    }

    // region The frame

    private View topBar() {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(8), dp(20), dp(8));

        TextView close = textView("✕", 20, text);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("Close");
        close.setBackground(rounded(Color.TRANSPARENT, dp(24)));
        close.setOnClickListener(v -> dialog.dismiss());
        bar.addView(close, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView label = textView("Help", 14, secondary);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setLetterSpacing(0.08f);
        label.setText("HELP");
        bar.addView(label, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    private View footer() {
        LinearLayout box = column();
        View rule = new View(context);
        rule.setBackgroundColor(blend(background, text, 0.12f));
        box.addView(rule, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(1) / 2)));

        String version = Help.version();
        TextView about = textView((version.isEmpty() ? "" : "Sync Up " + version + " · ")
                + "Read this page on the documentation site", 13, secondary);
        about.setPadding(0, dp(12), 0, 0);
        SpannableStringBuilder words = new SpannableStringBuilder(about.getText());
        int from = words.length() - "Read this page on the documentation site".length();
        words.setSpan(link(Help.onTheSite(page)), from, words.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        about.setText(words);
        about.setMovementMethod(LinkMovementMethod.getInstance());
        box.addView(about);
        return box;
    }

    // endregion

    // region Blocks

    private void addBlocks(LinearLayout into, List<HelpDocument.Block> blocks) {
        boolean first = true;
        for (HelpDocument.Block block : blocks) {
            View view = viewOf(block);
            if (view == null) {
                continue;
            }
            int above = first ? 0 : 12;
            if (block instanceof HelpDocument.Heading) {
                above = first ? 4 : (((HelpDocument.Heading) block).level <= 2 ? 28 : 18);
            }
            into.addView(view, spaced(above, 0));
            first = false;
        }
    }

    private View viewOf(HelpDocument.Block block) {
        if (block instanceof HelpDocument.Heading) {
            HelpDocument.Heading heading = (HelpDocument.Heading) block;
            TextView view = styled(heading.text, heading.level <= 2 ? 21 : 18, text);
            view.setTypeface(Typeface.DEFAULT_BOLD);
            return view;
        }
        if (block instanceof HelpDocument.Paragraph) {
            return styled(((HelpDocument.Paragraph) block).text, BODY_SP, text);
        }
        if (block instanceof HelpDocument.ListBlock) {
            return list((HelpDocument.ListBlock) block);
        }
        if (block instanceof HelpDocument.Code) {
            return code(((HelpDocument.Code) block).text);
        }
        if (block instanceof HelpDocument.Callout) {
            return callout((HelpDocument.Callout) block);
        }
        if (block instanceof HelpDocument.Choice) {
            return choice((HelpDocument.Choice) block);
        }
        return null;
    }

    private View list(HelpDocument.ListBlock list) {
        LinearLayout column = column();
        for (int at = 0; at < list.items.size(); at++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView marker;
            if (list.numbered) {
                marker = textView(String.valueOf(at + 1), 13, Color.WHITE);
                marker.setTypeface(Typeface.DEFAULT_BOLD);
                marker.setGravity(Gravity.CENTER);
                marker.setBackground(rounded(accent, dp(13)));
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(26), dp(26));
                size.topMargin = dp(1);
                size.rightMargin = dp(14);
                row.addView(marker, size);
            } else {
                marker = textView("•", BODY_SP, accent);
                marker.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(18),
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                size.leftMargin = dp(4);
                row.addView(marker, size);
            }

            LinearLayout body = column();
            addBlocks(body, list.items.get(at));
            row.addView(body, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            column.addView(row, spaced(at == 0 ? 0 : (list.numbered ? 16 : 8), 0));
        }
        return column;
    }

    /** A box of code that copies itself when tapped, and says so where the label was. */
    private View code(String code) {
        FrameLayout box = new FrameLayout(context);
        box.setBackground(rounded(surface, dp(10)));

        HorizontalScrollView sideways = new HorizontalScrollView(context);
        sideways.setHorizontalScrollBarEnabled(false);
        TextView body = textView(code, 13.5f, text);
        body.setTypeface(Typeface.MONOSPACE);
        body.setLineSpacing(0, 1.15f);
        body.setPadding(dp(14), dp(12), dp(64), dp(12));
        sideways.addView(body);
        box.addView(sideways);

        TextView copy = textView("Copy", 12, accent);
        copy.setTypeface(Typeface.DEFAULT_BOLD);
        copy.setPadding(dp(10), dp(8), dp(12), dp(8));
        FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        box.addView(copy, corner);

        View.OnClickListener copying = v -> {
            try {
                ClipboardManager clipboard = (ClipboardManager)
                        context.getSystemService(Context.CLIPBOARD_SERVICE);
                clipboard.setPrimaryClip(ClipData.newPlainText("Sync Up", code));
                copy.setText("Copied");
                copy.postDelayed(() -> copy.setText("Copy"), 1500);
            } catch (Exception ex) {
                Logger.printInfo(() -> "help: could not copy: " + ex);
            }
        };
        box.setOnClickListener(copying);
        body.setOnClickListener(copying);
        copy.setOnClickListener(copying);
        return box;
    }

    private View callout(HelpDocument.Callout callout) {
        int colour = calloutColour(callout.kind);
        LinearLayout box = column();
        box.setBackground(rounded(blend(background, colour, dark ? 0.16f : 0.10f), dp(10)));
        box.setPadding(dp(14), dp(12), dp(14), dp(14));

        String name = callout.kind.charAt(0) + callout.kind.substring(1).toLowerCase(java.util.Locale.ROOT);
        TextView label = textView(name, 13, colour);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(label, spaced(0, 4));
        addBlocks(box, callout.blocks);
        return box;
    }

    private int calloutColour(String kind) {
        switch (kind) {
            case "TIP":
                return dark ? 0xFF3FB950 : 0xFF1A7F37;
            case "IMPORTANT":
                return dark ? 0xFFA371F7 : 0xFF8250DF;
            case "WARNING":
                return dark ? 0xFFD29922 : 0xFF9A6700;
            case "CAUTION":
                return dark ? 0xFFF85149 : 0xFFCF222E;
            default:
                return dark ? 0xFF4493F8 : 0xFF0969DA;
        }
    }

    // endregion

    // region A choice

    /**
     * The options as a grid of cards, and beneath them the steps of the one picked. The last
     * pick is remembered, so a reader coming back for the second half of a set-up is shown the
     * provider they were following rather than the first in the list.
     */
    private View choice(HelpDocument.Choice choice) {
        LinearLayout column = column();
        if (choice.options.isEmpty()) {
            return column;
        }

        TextView question = textView(choice.question, 15, secondary);
        question.setTypeface(Typeface.DEFAULT_BOLD);
        column.addView(question, spaced(8, 10));

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(2);
        column.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout steps = column();
        column.addView(steps, spaced(20, 0));

        String remembered = Help.chosen(context, page, choice.question);
        int picked = 0;
        for (int at = 0; at < choice.options.size(); at++) {
            if (choice.options.get(at).title.equals(remembered)) {
                picked = at;
            }
        }

        View[] cards = new View[choice.options.size()];
        for (int at = 0; at < choice.options.size(); at++) {
            HelpDocument.Option option = choice.options.get(at);
            LinearLayout card = column();
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setMinimumHeight(dp(64));
            card.setGravity(Gravity.CENTER_VERTICAL);

            TextView name = textView(option.title, 15, text);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            card.addView(name);
            if (option.untested) {
                TextView badge = textView("Untested", 12, calloutColour("WARNING"));
                card.addView(badge, spaced(2, 0));
            }

            GridLayout.LayoutParams cell = new GridLayout.LayoutParams(
                    GridLayout.spec(at / 2), GridLayout.spec(at % 2, 1f));
            cell.width = 0;
            cell.setMargins(at % 2 == 0 ? 0 : dp(5), dp(5), at % 2 == 0 ? dp(5) : 0, dp(5));
            cell.setGravity(Gravity.FILL);
            grid.addView(card, cell);
            cards[at] = card;

            final int index = at;
            card.setOnClickListener(v -> {
                Help.choose(context, page, choice.question, option.title);
                pick(choice, cards, steps, index);
            });
        }
        pick(choice, cards, steps, picked);
        return column;
    }

    private void pick(HelpDocument.Choice choice, View[] cards, LinearLayout steps, int index) {
        for (int at = 0; at < cards.length; at++) {
            GradientDrawable shape = rounded(at == index
                    ? blend(background, accent, dark ? 0.22f : 0.12f) : surface, dp(12));
            shape.setStroke(at == index ? dp(2) : Math.max(1, dp(1) / 2),
                    at == index ? accent : blend(background, text, 0.10f));
            cards[at].setBackground(shape);
            cards[at].setSelected(at == index);
        }

        steps.removeAllViews();
        HelpDocument.Option option = choice.options.get(index);
        TextView heading = textView(option.title, 21, text);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        steps.addView(heading, spaced(0, 12));
        if (option.untested) {
            HelpDocument.Callout untested = new HelpDocument.Callout("WARNING",
                    java.util.Collections.singletonList(new HelpDocument.Paragraph(
                            "Nobody has tried this one with Sync Up yet. The steps follow the "
                                    + "provider's own documentation, and Test the connection "
                                    + "says whether they worked.")));
            steps.addView(callout(untested), spaced(0, 16));
        }
        addBlocks(steps, option.blocks);
    }

    // endregion

    // region Words

    /** Words with bold, code, and links set as the page wrote them. */
    private TextView styled(String words, float sp, int colour) {
        SpannableStringBuilder built = new SpannableStringBuilder();
        boolean linked = false;
        for (HelpDocument.Run run : HelpDocument.inline(words)) {
            int from = built.length();
            built.append(run.text);
            int to = built.length();
            if (run.bold) {
                built.setSpan(new StyleSpan(Typeface.BOLD), from, to,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (run.code) {
                built.setSpan(new TypefaceSpan("monospace"), from, to,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                built.setSpan(new BackgroundColorSpan(surface), from, to,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (run.link != null) {
                built.setSpan(link(run.link), from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                linked = true;
            }
        }
        TextView view = textView("", sp, colour);
        view.setText(built);
        if (linked) {
            view.setMovementMethod(LinkMovementMethod.getInstance());
        }
        return view;
    }

    /**
     * A link out of the page. Another help page opens in a window of its own; an address on
     * the web opens in the reader's browser.
     */
    private ClickableSpan link(String target) {
        return new ClickableSpan() {
            @Override
            public void onClick(View view) {
                String other = target.endsWith(".md") && !target.contains("://")
                        ? target.substring(target.lastIndexOf('/') + 1, target.length() - 3)
                        : null;
                if (other != null) {
                    Help.show(context, other);
                } else if (target.startsWith("http")) {
                    openInBrowser(context, target);
                }
            }

            @Override
            public void updateDrawState(TextPaint paint) {
                paint.setColor(accent);
                paint.setUnderlineText(false);
            }
        };
    }

    static void openInBrowser(Context context, String address) {
        try {
            Intent going = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
            going.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(going);
        } catch (Exception ex) {
            Logger.printInfo(() -> "help: could not open " + address + ": " + ex);
        }
    }

    private TextView textView(String words, float sp, int colour) {
        TextView view = new TextView(context);
        view.setText(words);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(colour);
        view.setLineSpacing(0, 1.2f);
        view.setLinkTextColor(accent);
        return view;
    }

    // endregion

    // region Shapes and colours

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private LinearLayout.LayoutParams spaced(int above, int below) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(above);
        params.bottomMargin = dp(below);
        return params;
    }

    private GradientDrawable rounded(int colour, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(colour);
        shape.setCornerRadius(radius);
        return shape;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    /**
     * The app's own accent, which its Material theme keeps in its own `colorPrimary` and not in
     * the framework's `colorAccent` — that one is left unset, and reading it gave grey. Asked by
     * name, since a resource of the app has no id to compile against.
     */
    private int accentOf(Context context) {
        int fallback = 0xFF3F7FBF;
        try {
            // Sync's own accent, the one its settings categories are titled in, which follows
            // its theme and its Monet settings. Its Material `colorPrimary` is grey in the light
            // theme, so the theme alone is not enough.
            int syncs = gb.i.q();
            if (Color.alpha(syncs) != 0) {
                return syncs;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "help: could not ask Sync for its accent: " + ex);
        }
        for (String name : new String[]{"colorPrimary", "colorSecondary", "colorAccent"}) {
            try {
                int id = ResourceUtils.getIdentifier(ResourceType.ATTR, name);
                if (id != 0) {
                    int found = attribute(id, 0);
                    if (found != 0 && Color.alpha(found) != 0) {
                        return found;
                    }
                }
            } catch (Exception ignored) {
                // Not in this copy; try the next.
            }
        }
        return attribute(android.R.attr.colorAccent, fallback);
    }

    private int attribute(int attr, int fallback) {
        TypedArray read = null;
        try {
            read = context.obtainStyledAttributes(new int[]{attr});
            return read.getColor(0, fallback);
        } catch (Exception ex) {
            return fallback;
        } finally {
            if (read != null) {
                read.recycle();
            }
        }
    }

    private static double luminance(int colour) {
        return (0.299 * Color.red(colour) + 0.587 * Color.green(colour)
                + 0.114 * Color.blue(colour)) / 255.0;
    }

    private static int blend(int base, int over, float amount) {
        return Color.rgb(
                Math.round(Color.red(base) + (Color.red(over) - Color.red(base)) * amount),
                Math.round(Color.green(base) + (Color.green(over) - Color.green(base)) * amount),
                Math.round(Color.blue(base) + (Color.blue(over) - Color.blue(base)) * amount));
    }

    // endregion
}
