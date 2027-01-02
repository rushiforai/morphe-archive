package app.nogoogle.gboard;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.transition.AutoTransition;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import app.nogoogle.gboard.extras.PortedFeatures;
import app.nogoogle.gboard.gif.GifBridge;
import app.nogoogle.gboard.gif.HelperApk;
import app.nogoogle.gboard.gif.MyPictures;
import app.nogoogle.gboard.translate.LocalTranslate;
import app.nogoogle.gboard.voice.Models;
import app.nogoogle.gboard.voice.VoiceController;
import app.nogoogle.gboard.voice.VoiceKeyboards;
import app.nogoogle.gboard.voice.VoiceLanguages;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.xmlpull.v1.XmlPullParserException;

/**
 * The "No-Google" pages in Gboard's settings. The first one lists the others, the keyboard opens the one that is needed,
 * and "Gboard patches" has its own entry in Gboard's settings. They look like Gboard's own pages: its settings' theme
 * (from the patch) and background, its switches, and the sizes measured there.
 */
public class ModMenuActivity extends Activity {
    public static final String EXTRA_REQUEST_MIC = "request_mic";
    /** Start installing the network helper app (the GIF tab's "Install" button). */
    public static final String EXTRA_INSTALL_HELPER = "install_helper";
    /** The page to show; the first one without it. */
    public static final String EXTRA_SECTION = "section";
    public static final String SECTION_DOWNLOADS = "downloads";
    public static final String SECTION_GIF = "gif";
    public static final String SECTION_VOICE = "voice";
    public static final String SECTION_TRANSLATION = "translation";
    private static final String SECTION_PATCHES = "gboard_patches"; // named in the patch too
    private static final String SECTION_SEARCH = "search"; // this one as well
    private static final String SECTION_PRIVACY = "privacy";
    private static final String SECTION_BLOCKED = "blocked";
    private static final String SECTION_KEYBOARD = "keyboard";
    private static final String SECTION_CLIPBOARD = "clipboard";
    private static final String SECTION_VOICE_LANGUAGES = "voice_languages";
    private static final String SECTION_BACKUP = "backup";
    /** The pages with settings, the first one too. */
    private static final String[] SEARCHED = {"", SECTION_PRIVACY, SECTION_DOWNLOADS, SECTION_GIF, SECTION_KEYBOARD,
            SECTION_CLIPBOARD, SECTION_VOICE, SECTION_VOICE_LANGUAGES, SECTION_TRANSLATION, SECTION_BACKUP, SECTION_PATCHES};
    private static final int REQ_MIC = 1;
    private static final int REQ_IMPORT = 2;
    private static final int REQ_PICTURES = 3;
    private static final int REQ_BACKUP = 4;
    private static final int REQ_RESTORE = 5;
    private static final int REQ_FONT = 6;

    private static final String[] PROTECTIONS = {NoGoogleSettings.BLOCK_SERVICES, NoGoogleSettings.BLOCK_BROADCASTS,
            NoGoogleSettings.BLOCK_ACTIVITIES, NoGoogleSettings.BLOCK_PROVIDERS, NoGoogleSettings.BLOCK_SYSTEM_AI,
            NoGoogleSettings.REPORT_GMS_MISSING, NoGoogleSettings.DISABLE_ONLINE_FEATURES};
    private static final String[] TRANSLATE_ENGINES = {"llm", "firefox", "stock"};
    private static final String[] TRANSLATE_NAMES = {"Best: Hy-MT", "Fast: Firefox Translations",
            "Gboard's own (needs Google)"};

    /** Settings that Gboard only reads when it starts and that changed since. */
    private static final Set<String> NEED_RESTART = new HashSet<>();

    private String section;
    private LinearLayout page;
    private LinearLayout list;
    private View restart;
    private boolean micRefused;
    /** On the search page only. */
    private EditText search;
    private List<GboardSettings.Setting> gboardSettings = new ArrayList<>();
    private final List<ViewGroup> searched = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        section = String.valueOf(getIntent().getStringExtra(EXTRA_SECTION));

        // The page goes on behind Android's bars
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int background = gboardBackground();
        page.setBackgroundColor(background);
        Toolbar bar = new Toolbar(this);
        bar.setNavigationIcon(obtainStyledAttributes(new int[]{android.R.attr.homeAsUpIndicator}).getDrawable(0));
        bar.setNavigationContentDescription("Back");
        bar.setTitleTextAppearance(this, android.R.style.TextAppearance_DeviceDefault_Large);
        bar.setNavigationOnClickListener(v -> finish());
        bar.setContentInsetStartWithNavigation(dp(56));
        bar.setMinimumHeight(dp(64)); // the back arrow is centered in it
        page.addView(bar);
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        // The large title scrolls away, a small one in the bar takes its place and the bar gets darker.
        int scrolled = ColorStateList.valueOf(background).withLStar(night() ? 22 : 90).getDefaultColor();
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
            boolean away = list.getChildCount() > 0 && y > (search != null ? 0 : list.getChildAt(0).getHeight());
            if (search != null && y > oldY) getWindow().getInsetsController().hide(WindowInsets.Type.ime());
            if (away == (bar.getTitle() != null)) return;
            TransitionManager.beginDelayedTransition(bar, new Fade());
            bar.setTitle(!away ? null : search != null ? "" : getTitle());
            Fonts.apply(bar);
            ObjectAnimator.ofArgb(bar, "backgroundColor", away ? background : scrolled, away ? scrolled : background).start();
        });
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (section.equals(SECTION_SEARCH)) startSearch(bar);
        if (section.equals("null")) {
            bar.getMenu().add("Search settings").setIcon(getResources().getIdentifier("nogoogle_search", "drawable", getPackageName()))
                    .setIntent(new Intent(this, ModMenuActivity.class).putExtra(EXTRA_SECTION, SECTION_SEARCH))
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
        restart = card("Restart Gboard to use this", "Restart", this::restartGboard);
        page.addView(restart);
        page.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets edges = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                    | WindowInsets.Type.ime());
            bar.setPadding(0, edges.top, 0, 0);
            bar.getLayoutParams().height = edges.top + dp(64);
            list.setPadding(0, 0, 0, dp(32) + edges.bottom);
            ((LinearLayout.LayoutParams) restart.getLayoutParams()).bottomMargin = dp(8) + edges.bottom;
            page.setPadding(edges.left, 0, edges.right, 0);
            return WindowInsets.CONSUMED;
        });
        setContentView(page);
        build();

        if (savedInstanceState != null) return;
        if (getIntent().getBooleanExtra(EXTRA_REQUEST_MIC, false)) requestMic();
        if (getIntent().getBooleanExtra(EXTRA_INSTALL_HELPER, false) && HelperApk.state(this) != HelperApk.READY) {
            HelperApk.install(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        ModelDownloads.setListener(this::build);
        HelperApk.setListener(this::build);
        build();
    }

    @Override
    protected void onPause() {
        ModelDownloads.setListener(null);
        HelperApk.setListener(null);
        super.onPause();
    }

    /** From the keyboard: opens one of the pages, also while another one is still open. */
    public static Intent intent(Context c, String section) {
        return new Intent(c, ModMenuActivity.class).putExtra(EXTRA_SECTION, section)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    public static void open(Context c, String section) {
        c.startActivity(intent(c, section));
    }

    private void build() {
        list.removeAllViews();
        if (search != null) buildSearch();
        else rows(section);
        Fonts.apply(page);
        restart.setVisibility(NEED_RESTART.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void rows(String section) {
        switch (section) {
            case SECTION_PRIVACY: buildPrivacy(); break;
            case SECTION_BLOCKED: buildBlocked(); break;
            case SECTION_DOWNLOADS: buildDownloads(); break;
            case SECTION_GIF: buildGif(); break;
            case SECTION_KEYBOARD: buildKeyboard(); break;
            case SECTION_CLIPBOARD: buildClipboard(); break;
            case SECTION_VOICE: buildVoice(); break;
            case SECTION_VOICE_LANGUAGES: buildVoiceLanguages(); break;
            case SECTION_TRANSLATION: buildTranslation(); break;
            case SECTION_BACKUP: buildBackup(); break;
            case SECTION_PATCHES: buildPatches(); break;
            default: buildFirst();
        }
    }

    private void startSearch(Toolbar bar) {
        setTitle("Search settings");
        search = new EditText(this);
        search.setId(android.R.id.edit); // so that Android keeps the words
        search.setHint("Search settings");
        search.setSingleLine(true);
        search.setBackground(null);
        search.setTextSize(20);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.setOnEditorActionListener((v, action, event) -> {
            getWindow().getInsetsController().hide(WindowInsets.Type.ime());
            return true;
        });
        bar.addView(search, new Toolbar.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        MenuItem clear = bar.getMenu().add("Clear").setIcon(Look.cross(this)).setVisible(false)
                .setIconTintList(ColorStateList.valueOf(color(android.R.attr.textColorSecondary)))
                .setOnMenuItemClickListener(i -> {
                    search.setText(null);
                    return true;
                });
        clear.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clear.setVisible(s.length() > 0);
                TransitionManager.beginDelayedTransition(list, new Fade(Fade.IN).setDuration(150));
                filter();
            }
        });
        search.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        new Thread(() -> {
            try {
                List<GboardSettings.Setting> all = GboardSettings.list(this);
                runOnUiThread(() -> {
                    gboardSettings = all;
                    build();
                });
            } catch (Throwable t) {
                Log.w("NoGoogle", "Gboard's own settings can't be searched", t);
            }
        }, "nogoogle-search").start();
    }

    /** The settings of all our pages, which work right here, and Gboard's own, which open on their page. */
    private void buildSearch() {
        for (String section : SEARCHED) group(() -> rows(section));
        Map<String, List<GboardSettings.Setting>> pages = new LinkedHashMap<>();
        for (GboardSettings.Setting s : gboardSettings) pages.computeIfAbsent(s.page, p -> new ArrayList<>()).add(s);
        pages.forEach((name, settings) -> group(() -> {
            header(name);
            for (GboardSettings.Setting s : settings) {
                action(s.title, s.summary, () -> startActivity(s.intent(this))).setTag(s.keywords);
            }
        }));
        searched.clear();
        for (int i = 0; i < list.getChildCount(); i++) searched.add((ViewGroup) list.getChildAt(i));
        filter();
    }

    /** Shows the settings that have all words of the search in them, each page's under its name, the best page first. */
    private void filter() {
        String looked = plain(search.getText().toString()).trim();
        List<List<View>> found = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        for (ViewGroup page : searched) {
            int best = 3;
            for (int i = 1; i < page.getChildCount(); i++) {
                View v = page.getChildAt(i);
                int rank = rank(v, looked);
                v.setVisibility(rank < 3 ? View.VISIBLE : View.GONE);
                best = Math.min(best, rank);
            }
            if (best < 3) found.get(best).add(page);
        }
        list.removeAllViews();
        for (List<View> pages : found) pages.forEach(list::addView);
        if (list.getChildCount() == 0 && !looked.isEmpty()) note("Nothing found");
        Fonts.apply(list);
    }

    /** 0 when the row's name starts with the words, 1 when they are in it, 2 in the rest of the row, 3 when it doesn't fit. */
    private static int rank(View row, String looked) {
        if (looked.isEmpty() || row instanceof TextView) return 3;
        View name = row;
        while (name instanceof ViewGroup) name = ((ViewGroup) name).getChildAt(0);
        String title = plain(words(name));
        if (title.startsWith(looked)) return 0;
        Predicate<String> fits = text -> Arrays.stream(looked.split("\\s+")).allMatch(text::contains);
        return fits.test(title) ? 1 : fits.test(plain(words(row))) ? 2 : 3;
    }

    /** What is written in a row, with the keywords of Gboard's own. */
    private static String words(View v) {
        if (v instanceof TextView) return ((TextView) v).getText() + " ";
        StringBuilder words = new StringBuilder();
        if (v.getTag() != null) words.append(v.getTag()).append(' ');
        for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) words.append(words(((ViewGroup) v).getChildAt(i)));
        return words.toString();
    }

    /** Without capitals and accents. */
    private static String plain(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private void buildFirst() {
        title("No-Google");
        int on = 0;
        for (String key : PROTECTIONS) if (NoGoogleSettings.bool(key)) on++;
        page(SECTION_PRIVACY, "Privacy", on == PROTECTIONS.length ? "All protections on"
                : on + " of " + PROTECTIONS.length + " protections on");
        page(SECTION_DOWNLOADS, "Downloads", "Dictionaries, handwriting, themes");
        List<String> sources = new ArrayList<>();
        for (GifBridge.Source s : GifBridge.enabledSources()) if (!s.mine()) sources.add(s.label);
        page(SECTION_GIF, "GIFs & stickers", sources.isEmpty() ? "GIF sources, your own stickers" : String.join(", ", sources));
        page(SECTION_KEYBOARD, "Keyboard", "Languages, typing, look");
        if (ClipboardHistory.patched() || PinnedClipboard.patched()) page(SECTION_CLIPBOARD, "Clipboard", "History length, clear button");
        page(SECTION_VOICE, "Voice typing", voiceNeedsModel() ? "Needs a model"
                : label(NoGoogleSettings.VOICE_ENGINE, voiceEngines()));
        page(SECTION_TRANSLATION, "Translation", translationNeedsModel() ? "Needs a model"
                : label(NoGoogleSettings.TRANSLATE_ENGINE, TRANSLATE_ENGINES, TRANSLATE_NAMES));
        page(SECTION_BACKUP, "Backup", "Settings, words and stickers in one file");
    }

    private void buildPrivacy() {
        title("Privacy");
        note("Gboard has no internet access. These also keep it from handing data to Google's apps on this phone.");
        toggle("Block Google services", "Play services, the Google app, AICore, Play Store", NoGoogleSettings.BLOCK_SERVICES);
        toggle("Block broadcasts to Google apps", "Gboard's own stay inside Gboard", NoGoogleSettings.BLOCK_BROADCASTS);
        toggle("Block opening Google apps and links", "Help pages, Google search, Lens, Play Store",
                NoGoogleSettings.BLOCK_ACTIVITIES);
        toggle("Block Google content providers", "Gservices, Phenotype, Google Photos", NoGoogleSettings.BLOCK_PROVIDERS);
        toggle("Block system AI services", "Android System Intelligence", NoGoogleSettings.BLOCK_SYSTEM_AI);
        toggle("Report Play services missing", "Gboard skips logging, flags and learning",
                NoGoogleSettings.REPORT_GMS_MISSING);
        toggle("Turn off online-only features", "GIF suggestions, Assistant voice, proofread",
                NoGoogleSettings.DISABLE_ONLINE_FEATURES);
        page(SECTION_BLOCKED, "Blocked calls", "What Gboard tried since it started");
        header("Incognito");
        toggle("Always use incognito mode", "No new words learned and no history kept, in every app",
                NoGoogleSettings.ALWAYS_INCOGNITO, on -> { }, () -> toggle("Keep the clipboard",
                        "Fields that ask for incognito themselves, as in private browser tabs, still stay out of it",
                        NoGoogleSettings.INCOGNITO_CLIPBOARD));
    }

    private void buildBlocked() {
        title("Blocked calls");
        List<String> log = NoGoogleSettings.blockedLog();
        note(log.isEmpty() ? "Nothing blocked since Gboard started." : "Newest first, since Gboard started.");
        for (String call : log) note(call);
    }

    private void buildDownloads() {
        title("Downloads");
        helperCard();
        note("A small helper app gets these from Google, which sees your IP address and what you turn on here. "
                + "Gboard itself has no internet access.");
        download("Dictionaries", "Word suggestions, autocorrect and emojis beyond basic English. Chinese, Japanese, "
                + "Korean, Smart Compose and Grammar check need them", NoGoogleSettings.DICTIONARY_DOWNLOADS, true);
        download("Handwriting models", "For writing in text fields with a stylus", NoGoogleSettings.HANDWRITING_DOWNLOADS,
                true);
        download("Themes", "Landscapes and gradients in Gboard's theme list", NoGoogleSettings.THEME_DOWNLOADS, false);
    }

    private void buildGif() {
        title("GIFs & stickers");
        helperCard();
        header("GIF sources");
        for (GifBridge.Source source : GifBridge.SOURCES) {
            if (source.mine()) continue;
            String key = NoGoogleSettings.GIF_SOURCE_PREFIX + source.id;
            Consumer<Boolean> changed = on -> GifBridge.sourcesChanged();
            if (source.keySetting == null) toggle(source.label, source.about, key, changed);
            else toggle(source.label, source.about, key, changed, () -> apiKey(source));
        }
        note("A source sees your search words and IP address, nothing else you type.");
        header("Stickers");
        int mine = MyPictures.list().length;
        action("My stickers and GIFs", mine == 0 ? "Add your own pictures to the GIF tab. They stay on this phone"
                : mine + (mine == 1 ? " picture" : " pictures") + ", in the GIF tab under Mine", this::myPictures);
        download("Emoji Kitchen", "Stickers that mix the emojis you pick. The pictures come from Google, which sees your IP "
                + "address and the mixes", NoGoogleSettings.EMOJI_KITCHEN, true);
        header("Tabs");
        toggle("Hide sticker tab", "Sticker search needs internet", NoGoogleSettings.HIDE_STICKER_TAB);
        toggle("Hide emoticon tab", "The one with :-)", NoGoogleSettings.HIDE_EMOTICON_TAB);
    }

    private void buildKeyboard() {
        title("Keyboard");
        header("Languages");
        toggleAtStart("Keep the keyboard left-to-right", "Hebrew, Arabic and others change only the letters",
                NoGoogleSettings.KEEP_LTR);
        if (KeyboardExtras.patched()) {
            toggle("Language key works right after typing", "Gboard ignores it for a moment after every letter",
                    NoGoogleSettings.LANGUAGE_KEY_AT_ONCE);
            toggle("Swipe the space bar to change the language", "Instead of moving the cursor. Needs Glide cursor control "
                    + "on in Gboard's Glide typing settings, and cursor trackpad mode off", NoGoogleSettings.LANGUAGE_SWIPE);
            toggleAtStart("Remember the language in each app", "An app opens with the one you last used in it",
                    NoGoogleSettings.LANGUAGE_PER_APP);
            header("Typing");
            toggle("Space after a suggestion", "When you pick a word above the keyboard",
                    KeyboardExtras.gboardSetting(KeyboardExtras.AUTO_SPACE),
                    on -> KeyboardExtras.gboardSetting(KeyboardExtras.AUTO_SPACE, on));
            toggle("Calculator", "Type = after a sum, like 25*4=, and tap the answer above the keys",
                    NoGoogleSettings.CALCULATOR);
            toggle("Wrap the selected text", "A quote, a bracket or * _ ~ goes around it instead of replacing it",
                    NoGoogleSettings.WRAP_SELECTION);
            toggle("Finish email addresses", "gmail.com and others show above the keys after the @",
                    NoGoogleSettings.EMAIL_ENDINGS);
            toggle("Volume keys move the cursor", "While the keyboard is open. In an empty field they change the volume",
                    NoGoogleSettings.VOLUME_CURSOR);
            if (Currencies.patched()) {
                toggleAtStart("Currencies of your other keyboards", "Touch & hold the currency key, like for ₪ while you type "
                        + "English with Hebrew installed", NoGoogleSettings.OTHER_CURRENCIES);
            }
            toggleAtStart("More toolbar buttons", "Copy, cut, paste, select all, incognito, and autocorrect off for one app, in "
                    + "the toolbar's menu. Its pencil moves them onto the toolbar", NoGoogleSettings.EDIT_BUTTONS);
            toggle("Swipe down to close the keyboard", "From the toolbar", NoGoogleSettings.SWIPE_CLOSES);
        }
        boolean fonts = Fonts.patched(this);
        if (KeyboardExtras.patched() || BottomRow.patched() || EmojiFont.useful() || fonts) header("Look");
        if (fonts) {
            toggle("Your own font", "From a font file, for the keys",
                    NoGoogleSettings.bool(NoGoogleSettings.OWN_FONT), on -> {
                        if (on) pickFont();
                        else useOwnFont(false);
                    });
        }
        if (BottomRow.patched()) {
            choice("Space bar row height", NoGoogleSettings.BOTTOM_ROW_HEIGHT,
                    new String[]{"stock", "90", "80", "70", "60", "50"},
                    new String[]{"Full height (Gboard's default)", "90%", "80%", "70%", "60%", "50%"});
        }
        if (KeyboardExtras.patched()) {
            toggle("Floating keyboard in landscape", "When you turn the phone sideways",
                    KeyboardExtras.gboardSetting(KeyboardExtras.FLOAT_IN_LANDSCAPE),
                    on -> KeyboardExtras.gboardSetting(KeyboardExtras.FLOAT_IN_LANDSCAPE, on));
            toggleAtStart("Black background in dark mode", "With Gboard's default theme", NoGoogleSettings.BLACK_THEME);
            toggleAtStart("Rounded top corners", null, NoGoogleSettings.ROUNDED_TOP);
            toggle("Emoji row in every app", "Your favorite emojis above the toolbar. Gboard has it only in a few apps",
                    NoGoogleSettings.bool(NoGoogleSettings.EMOJI_ROW) && KeyboardExtras.gboardSetting(KeyboardExtras.EMOJI_ROW), on -> {
                        NoGoogleSettings.put(NoGoogleSettings.EMOJI_ROW, on);
                        KeyboardExtras.gboardSetting(KeyboardExtras.EMOJI_ROW, on);
                        needsRestart(NoGoogleSettings.EMOJI_ROW);
                    });
        }
        if (EmojiFont.useful()) {
            toggleAtStart("Newest emojis in every app", "An app that doesn't know them shows a box", NoGoogleSettings.NEW_EMOJIS);
        }
        if (KeyboardExtras.patched()) {
            toggleAtStart("Only letters on the keys", "Touch & hold still types the rest", NoGoogleSettings.HIDE_SYMBOLS);
            if (Build.VERSION.SDK_INT >= 34) { // before Android 14 a keyboard can't hide it
                toggle("Less space under the keyboard", "Hides the arrow and the button there, with gesture navigation",
                        NoGoogleSettings.HIDE_BOTTOM_BAR);
            }
        }
    }

    private void buildClipboard() {
        title("Clipboard");
        if (PinnedClipboard.patched()) {
            toggle("Pinned items first", "At the top of the clipboard, above the recent ones",
                    NoGoogleSettings.CLIPBOARD_PINNED_FIRST);
        }
        if (!ClipboardHistory.patched()) return;
        choice("Keep clipboard history for", NoGoogleSettings.CLIPBOARD_KEEP,
                new String[]{"stock", "24", "168", "720", "forever"},
                new String[]{"1 hour (Gboard's default)", "1 day", "1 week", "30 days", "Forever"});
        choice("Recent items shown", NoGoogleSettings.CLIPBOARD_RECENT,
                new String[]{"stock", "10", "20", "50", "100"},
                new String[]{"5 (Gboard's default)", "10", "20", "50", "100"});
        toggle("Clear button", "Next to Recent. Pinned items stay, and Undo brings the rest back",
                NoGoogleSettings.CLIPBOARD_CLEAR);
    }

    private void buildVoice() {
        title("Voice typing");
        String engine = NoGoogleSettings.str(NoGoogleSettings.VOICE_ENGINE);
        if (!VoiceKeyboards.available(this, engine)
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            list.addView(card("Voice typing needs the microphone", "Allow", this::requestMic));
        }
        if (voiceNeedsModel()) helperCard();
        Map<String, String> engines = voiceEngines();
        choice("Engine", NoGoogleSettings.VOICE_ENGINE, engines);
        if (!engine.equals("whisper") && !engine.equals("stock") && engines.containsKey(engine)) {
            otherApp(engines.get(engine).split(" \\(")[0], engine);
        }
        Map<String, Locale> languages = VoiceLanguages.installed();
        if (languages.size() > 1) {
            List<String> own = new ArrayList<>();
            languages.forEach((code, language) -> {
                if (!NoGoogleSettings.str(VoiceLanguages.setting(code)).isEmpty()) own.add(language.getDisplayLanguage());
            });
            page(SECTION_VOICE_LANGUAGES, "Engine per language", own.isEmpty() ? "The same for all"
                    : "Different for " + String.join(", ", own));
        }
        header("Whisper");
        if (voiceNeedsModel()) note("Voice typing needs this model.");
        for (ModelDownloads.Item item : ModelDownloads.ITEMS) if (!item.id.equals("hymt")) modelRow(item);
        for (File model : Models.importedModels()) importedRow(model);
        toggle("Slim window", "One line in the toolbar's place", NoGoogleSettings.VOICE_SLIM);
        toggle("Stop automatically on silence", "After 4 seconds, instead of waiting for Done",
                NoGoogleSettings.VOICE_AUTO_STOP);
        toggle("Pause music while recording", "It goes on as soon as you're done talking", NoGoogleSettings.VOICE_PAUSE_MUSIC);
        header("Advanced");
        choice("Model", NoGoogleSettings.VOICE_MODEL, whisperModels());
        choice("CPU threads", NoGoogleSettings.VOICE_THREADS,
                new String[]{"2", "4", "6", "8"}, new String[]{"2", "4 (big cores)", "6", "8"});
        modelFiles();
    }

    /** An engine or a Whisper model of its own for each keyboard language. */
    private void buildVoiceLanguages() {
        title("Engine per language");
        Map<String, Locale> languages = VoiceLanguages.installed();
        if (languages.size() < 2) return;
        Map<String, String> options = new LinkedHashMap<>();
        options.put("", "Same as the main setting");
        whisperModels().forEach((file, name) -> options.put(VoiceLanguages.WHISPER + file, "Whisper: " + name));
        voiceEngines().forEach((engine, name) -> {
            if (!engine.equals("whisper") && !engine.equals("stock")) options.put(engine, name);
        });
        languages.forEach((code, language) -> choice(language.getDisplayLanguage(), VoiceLanguages.setting(code), options));
    }

    /** What the mic key can use: names by the values of VOICE_ENGINE. */
    private Map<String, String> voiceEngines() {
        Map<String, String> engines = new LinkedHashMap<>();
        engines.put("whisper", "Offline Whisper");
        engines.put(VoiceKeyboards.GOOGLE, "Google voice typing (its own app, offline)");
        engines.put(VoiceKeyboards.FUTO, "FUTO Voice Input (its own app)");
        VoiceKeyboards.others(this).forEach((engine, name) -> engines.put(engine, name + " (its own app)"));
        engines.put("stock", "Gboard's own (needs Google)");
        return engines;
    }

    private static Map<String, String> whisperModels() {
        Map<String, String> models = new LinkedHashMap<>();
        models.put("auto", "Automatic (most accurate installed)");
        for (File f : Models.whisperModels()) {
            models.put(f.getName(), f.getName() + "  (" + ModelDownloads.mb(f.length())
                    + (Models.isAcft(f) ? ", fast short-audio mode" : "") + ")");
        }
        return models;
    }

    private static boolean voiceNeedsModel() {
        return "whisper".equals(NoGoogleSettings.str(NoGoogleSettings.VOICE_ENGINE)) && Models.mainModel() == null;
    }

    /** An engine that is another app: what it still needs, or what using it means. */
    private void otherApp(String name, String engine) {
        if (VoiceKeyboards.available(this, engine)) {
            if (VoiceKeyboards.online(this, engine)) note(name + " has its own internet access. Gboard itself stays offline.");
        } else if (VoiceKeyboards.installed(this, engine)) {
            list.addView(card(name + " is off in Android's keyboard list, so the mic uses Whisper", "Open",
                    () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        } else {
            note(name + " isn't installed, so the mic uses Whisper.");
        }
    }

    private void buildTranslation() {
        title("Translation");
        if (translationNeedsModel()) helperCard();
        choice("Engine", NoGoogleSettings.TRANSLATE_ENGINE, TRANSLATE_ENGINES, TRANSLATE_NAMES);
        header("Models");
        note(translationNeedsModel() ? "Translation needs one of these."
                : "With both, Firefox answers at once and Hy-MT improves it.");
        for (ModelDownloads.Item item : ModelDownloads.ITEMS) if (item.id.equals("hymt")) modelRow(item);
        languagesRow();
        header("Advanced");
        modelFiles();
    }

    private static boolean translationNeedsModel() {
        return !"stock".equals(NoGoogleSettings.str(NoGoogleSettings.TRANSLATE_ENGINE)) && !LocalTranslate.ready();
    }

    private void modelFiles() {
        action("Import models from a folder", "One with whisper, llm or translate folders in it",
                () -> startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQ_IMPORT));
        action("Unload models", "Frees the memory they use. Happens by itself after 3 idle minutes", () -> {
            VoiceController.releaseModels();
            LocalTranslate.releaseModels();
            Toast.makeText(this, "Unloaded", Toast.LENGTH_SHORT).show();
        });
        File models = NoGoogleSettings.modelsDir();
        if (models != null) note("Models are kept in " + models.getAbsolutePath());
    }

    private void buildBackup() {
        title("Backup");
        action("Back up the keyboard", "Settings, languages, learned words, clipboard and your stickers in one file. The "
                        + "voice and translation models aren't in it",
                () -> startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip")
                        .putExtra(Intent.EXTRA_TITLE, "gboard-backup-"
                                + DateFormat.format("yyyy-MM-dd", System.currentTimeMillis()) + ".zip"), REQ_BACKUP));
        action("Restore a backup", "Replaces all of it with what is in the file",
                () -> startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip"), REQ_RESTORE));
    }

    /** Features ported from jasonwu1994/Gboard-patches that were selected when patching. */
    private void buildPatches() {
        title("Gboard patches");
        note("From jasonwu1994's Gboard-patches (github.com/jasonwu1994/Gboard-patches, GPLv3).");
        if (!PortedFeatures.anyIncluded()) note("None of them were selected when this Gboard was patched.");
        for (PortedFeatures.Feature f : PortedFeatures.ALL) {
            if (!PortedFeatures.included(f)) continue;
            switch (f.kind) {
                case PortedFeatures.SWITCH:
                case PortedFeatures.SMART_COMPOSE:
                    toggleAtStart(f.name, f.description, f.setting());
                    break;
                case PortedFeatures.MENU_STYLE:
                    toggleAtStart(f.name + ": new design", f.description, f.setting());
                    break;
                case PortedFeatures.TOOLBAR_COUNT:
                    toggle(f.name, f.description, f.setting(), on -> needsRestart(f.setting()),
                            () -> number("Items on the toolbar", PortedFeatures.TOOLBAR_MIN + " to " + PortedFeatures.TOOLBAR_MAX,
                                    "gp_toolbar_count_value", PortedFeatures.toolbarCount(),
                                    PortedFeatures.TOOLBAR_MIN, PortedFeatures.TOOLBAR_MAX));
                    break;
                case PortedFeatures.CLIPBOARD_LIMIT:
                    number(f.name, f.description, "gp_clipboard_limit_value", PortedFeatures.clipboardLimit(),
                            1, Integer.MAX_VALUE);
                    break;
            }
        }
    }

    private int dp(float v) {
        return Look.dp(this, v);
    }

    private int color(int attribute) {
        TypedArray theme = obtainStyledAttributes(new int[]{attribute});
        int color = theme.getColor(0, 0);
        theme.recycle();
        return color;
    }

    private boolean night() {
        return Look.night(this);
    }

    /** The background of Gboard's settings: found by its file, as Gboard's resources have no names. */
    private int gboardBackground() {
        try (XmlResourceParser file = getAssets().openXmlResourceParser("res/color/settings_background_color.xml")) {
            return ColorStateList.createFromXml(getResources(), file, getTheme()).getDefaultColor();
        } catch (IOException | XmlPullParserException e) {
            return color(android.R.attr.colorBackground);
        }
    }

    private TextView text(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color(color));
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START); // on the right in Hebrew and Arabic, as in Gboard's settings
        return t;
    }

    private void line(TextView t, int above, int below) {
        t.setPaddingRelative(dp(24), dp(above), dp(24), dp(below));
        list.addView(t);
    }

    private void title(String text) {
        if (search != null) {
            header(text.equals("No-Google") || text.equals("Gboard patches") ? text : "No-Google > " + text);
            return;
        }
        setTitle(text);
        TextView t = text(text, 28, android.R.attr.textColorPrimary);
        t.setAccessibilityHeading(true);
        line(t, 40, 8);
    }

    private void header(String text) {
        TextView t = text(text, 14, android.R.attr.colorAccent);
        t.setAccessibilityHeading(true);
        line(t, 24, 8);
    }

    private void note(String text) {
        line(text(text, 14, android.R.attr.textColorSecondary), 8, 8);
    }

    /** Something that is missing, with the button that fixes it. */
    private View card(String text, String button, Runnable fix) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPaddingRelative(dp(24), dp(12), dp(12), dp(12));
        card.setBackground(Look.rounded(this, getColor(night() ? android.R.color.system_accent1_700
                : android.R.color.system_accent1_100), 28));
        card.addView(text(text, 16, android.R.attr.textColorPrimary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(button);
        b.setAllCaps(false);
        b.setTextColor(color(android.R.attr.colorAccent));
        b.setOnClickListener(v -> fix.run());
        card.addView(b);
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        at.setMargins(dp(16), dp(8), dp(16), dp(8));
        card.setLayoutParams(at);
        return card;
    }

    /** For what needs the network helper app: installs it when it's missing. */
    private boolean helperReady() {
        if (HelperApk.state(this) == HelperApk.READY) return true;
        HelperApk.install(this);
        return false;
    }

    /** What keeps the network helper app from working, if anything. */
    private void helperCard() {
        if (search != null) return;
        int state = HelperApk.state(this);
        if (state == HelperApk.READY && !HelperApk.outdated(this)) return;
        list.addView(card(state == HelperApk.READY ? "The network helper app is too old for some downloads"
                        : state == HelperApk.MISSING ? "GIFs and downloads need the network helper app"
                        : "The network helper app doesn't serve this keyboard",
                state == HelperApk.READY ? "Update" : state == HelperApk.MISSING ? "Install" : "Reinstall",
                () -> HelperApk.install(this)));
    }

    private LinearLayout row(String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(24), dp(16), dp(16), dp(16));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 20, android.R.attr.textColorPrimary));
        if (summary != null) texts.addView(text(summary, 14, android.R.attr.textColorSecondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TypedValue ripple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        row.setBackgroundResource(ripple.resourceId);
        list.addView(row);
        return row;
    }

    private View action(String title, String summary, Runnable click) {
        LinearLayout row = row(title, summary);
        row.setOnClickListener(v -> click.run());
        return row;
    }

    private void page(String section, String title, String summary) {
        action(title, summary, () -> startActivity(
                new Intent(this, ModMenuActivity.class).putExtra(EXTRA_SECTION, section)));
    }

    private View toggle(String title, String summary, String key) {
        return toggle(title, summary, key, on -> { });
    }

    /** One that Gboard only reads when it starts. */
    private void toggleAtStart(String title, String summary, String key) {
        toggle(title, summary, key, on -> needsRestart(key));
    }

    /** What Gboard couldn't download when it started comes with the next start. */
    public static void helperInstalled() {
        for (String key : new String[]{NoGoogleSettings.DICTIONARY_DOWNLOADS, NoGoogleSettings.HANDWRITING_DOWNLOADS,
                NoGoogleSettings.EMOJI_KITCHEN}) {
            if (NoGoogleSettings.bool(key)) NEED_RESTART.add(key);
        }
    }

    /** One that needs the network helper app. @param atStart Gboard only downloads it when it starts */
    private void download(String title, String summary, String key, boolean atStart) {
        toggle(title, summary, key, on -> {
            if (atStart && (on || NEED_RESTART.contains(key))) needsRestart(key);
            if (on && helperReady() && HelperApk.outdated(this)) HelperApk.install(this);
        });
    }

    private View toggle(String title, String summary, String key, Consumer<Boolean> changed) {
        return toggle(title, summary, NoGoogleSettings.bool(key), on -> {
            NoGoogleSettings.put(key, on);
            changed.accept(on);
        });
    }

    /** @param more a row under it that only shows while it is on */
    private void toggle(String title, String summary, String key, Consumer<Boolean> changed, Supplier<View> more) {
        group(() -> {
            View[] under = {null};
            toggle(title, summary, key, on -> {
                changed.accept(on);
                show(under[0], on);
            });
            under[0] = more.get();
            under[0].setPaddingRelative(dp(48), dp(8), dp(16), dp(16));
            under[0].setVisibility(NoGoogleSettings.bool(key) ? View.VISIBLE : View.GONE);
        });
    }

    /** Rows that the search shows and hides together. */
    private void group(Runnable rows) {
        LinearLayout all = list;
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        rows.run();
        all.addView(list);
        list = all;
    }

    private View toggle(String title, String summary, boolean on, Consumer<Boolean> set) {
        LinearLayout row = row(title, summary);
        CompoundButton s = gboardSwitch();
        s.setChecked(on);
        s.setClickable(false); // the whole row is the button, as in Gboard's settings
        s.setFocusable(false);
        s.setOnCheckedChangeListener((b, checked) -> set.accept(checked));
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        at.setMarginStart(dp(16));
        row.addView(s, at);
        row.setOnClickListener(v -> s.toggle());
        return row;
    }

    private CompoundButton gboardSwitch() {
        try {
            return (CompoundButton) Class.forName("com.google.android.material.materialswitch.MaterialSwitch")
                    .getConstructor(Context.class).newInstance(this);
        } catch (ReflectiveOperationException e) {
            return new Switch(this);
        }
    }

    private void show(View v, boolean visible) {
        TransitionManager.beginDelayedTransition(page,
                new AutoTransition().setOrdering(TransitionSet.ORDERING_TOGETHER).setDuration(200));
        v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    /** A setting that Gboard only reads when it starts was changed, or changed back. */
    private void needsRestart(String key) {
        if (!NEED_RESTART.remove(key)) NEED_RESTART.add(key);
        show(restart, !NEED_RESTART.isEmpty());
    }

    private void restartGboard() {
        if (ModelDownloads.anyBusy()) {
            Toast.makeText(this, "A model download is running: restart when it is done", Toast.LENGTH_LONG).show();
            return;
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private static String label(String key, Map<String, String> options) {
        return options.getOrDefault(NoGoogleSettings.str(key), options.values().iterator().next());
    }

    private static String label(String key, String[] values, String[] labels) {
        return labels[Math.max(0, Arrays.asList(values).indexOf(NoGoogleSettings.str(key)))];
    }

    /** A dialog that looks like Gboard's own: its theme has them for AppCompat's dialogs only, not for these. */
    private AlertDialog dialog(String title, int titleSize, Consumer<AlertDialog.Builder> content) {
        TextView t = text(title, titleSize, android.R.attr.textColorPrimary);
        t.setAccessibilityHeading(true);
        t.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        t.setPadding(dp(24), dp(20), dp(24), dp(12));
        AlertDialog.Builder builder = new AlertDialog.Builder(this, night() ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert).setCustomTitle(t);
        content.accept(builder);
        AlertDialog dialog = builder.create();
        dialog.setTitle(title); // not shown: what TalkBack says when it opens
        dialog.getWindow().setBackgroundDrawable(new InsetDrawable(Look.dialog(this), dp(16)));
        dialog.show();
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) message.setGravity(Gravity.CENTER);
        ((View) dialog.getButton(AlertDialog.BUTTON_POSITIVE).getParent()).setPadding(dp(24), dp(4), dp(24), dp(16));
        Look.pill(dialog.getButton(AlertDialog.BUTTON_NEUTRAL), false);
        Look.pill(dialog.getButton(AlertDialog.BUTTON_POSITIVE), true);
        Fonts.apply(dialog.getWindow().getDecorView());
        return dialog;
    }

    private void choice(String title, String key, Map<String, String> options) {
        choice(title, key, options.keySet().toArray(new String[0]), options.values().toArray(new String[0]));
    }

    private void choice(String title, String key, String[] values, String[] labels) {
        action(title, label(key, values, labels), () -> dialog(title, 18, d -> d.setSingleChoiceItems(new Choices(this, labels),
                Arrays.asList(labels).indexOf(label(key, values, labels)), (all, which) -> {
                    NoGoogleSettings.put(key, values[which]);
                    if (key.startsWith("voice_")) VoiceController.releaseModels();
                    all.dismiss();
                    build();
                })));
    }

    /** The rows of a choice, as in Gboard's dialogs: the chosen one is a colored pill with a check mark. */
    private static final class Choices extends ArrayAdapter<String> {
        private final ModMenuActivity page;

        Choices(ModMenuActivity page, String[] labels) {
            super(page, 0, labels);
            this.page = page;
        }

        @Override
        public View getView(int position, View old, ViewGroup parent) {
            int chosen = page.getColor(page.night() ? android.R.color.system_accent1_700 : android.R.color.system_accent1_900);
            int other = page.color(android.R.attr.textColorPrimary);
            CheckedTextView row = new CheckedTextView(page); // the list checks the chosen one
            row.setText(getItem(position));
            row.setTextSize(20);
            row.setTextColor(ifChecked(chosen, other));
            GradientDrawable pill = Look.rounded(page, 0, 28);
            pill.setColor(ifChecked(page.getColor(android.R.color.system_accent1_100), Color.TRANSPARENT));
            row.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(other & 0x1FFFFFFF), pill,
                    Look.rounded(page, Color.WHITE, 28)), page.dp(24), 0, page.dp(24), 0));
            Path mark = new Path();
            mark.moveTo(4, 12);
            mark.lineTo(9.5f, 17.5f);
            mark.lineTo(20, 7);
            Drawable check = Look.lines(page, mark);
            check.setTintList(ifChecked(chosen, Color.TRANSPARENT));
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(check, null, null, null);
            row.setCompoundDrawablePadding(page.dp(20));
            row.setPaddingRelative(page.dp(48), page.dp(8), page.dp(40), page.dp(8));
            row.setMinHeight(page.dp(64));
            row.setGravity(Gravity.CENTER_VERTICAL);
            Fonts.apply(row);
            return row;
        }

        private static ColorStateList ifChecked(int color, int otherwise) {
            return new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}}, new int[]{color, otherwise});
        }
    }

    /** A GIF source's API key: shows whether it is set, edits it in a dialog. */
    private View apiKey(GifBridge.Source source) {
        String title = source.label + " API key";
        String value = NoGoogleSettings.str(source.keySetting);
        return action(title, value.isEmpty() ? "Paste the key here"
                : "Set (" + value.substring(0, Math.min(4, value.length())) + "…)", () -> {
            EditText input = new EditText(this);
            input.setSingleLine(true);
            input.setText(value);
            input.setHint("Paste the key here");
            edit(title, input, () -> NoGoogleSettings.put(source.keySetting, input.getText().toString().trim()));
        });
    }

    /** A whole-number setting that Gboard reads when it starts; values outside [min, max] are refused. */
    private View number(String title, String summary, String key, int current, int min, int max) {
        return action(title, current + "  (" + summary + ")", () -> {
            EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setText(String.valueOf(current));
            edit(title, input, () -> {
                try {
                    int n = Integer.parseInt(input.getText().toString().trim());
                    if (n < min || n > max) throw new NumberFormatException();
                    NoGoogleSettings.put(key, String.valueOf(n));
                    if (n != current) NEED_RESTART.add(key);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Enter a number from " + min + " to " + max, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void edit(String title, EditText input, Runnable save) {
        input.setGravity(Gravity.CENTER);
        FrameLayout field = new FrameLayout(this);
        field.setPadding(dp(24), 0, dp(24), 0);
        field.addView(input);
        dialog(title, 24, d -> d.setView(field)
                .setNeutralButton("Cancel", null)
                .setPositiveButton("Save", (all, which) -> {
                    save.run();
                    build();
                }));
    }

    private void modelRow(ModelDownloads.Item item) {
        String state = ModelDownloads.state(item.id);
        boolean busy = ModelDownloads.busy(item.id);
        String summary = busy ? state + (state.endsWith("…") ? " Tap to stop" : ". Tap to stop")
                : state != null ? state + ". Tap to retry"
                : item.installed() ? "Installed, " + ModelDownloads.mb(item.target().length()) + ". Tap to delete"
                : "Tap to download " + ModelDownloads.mb(item.downloadBytes) + (item.installedBytes == item.downloadBytes
                        ? "" : " (" + ModelDownloads.mb(item.installedBytes) + " after converting)");
        action(item.label, summary, () -> {
            if (ModelDownloads.busy(item.id)) ModelDownloads.stop(item.id);
            else if (item.installed()) delete(item);
            else if (helperReady()) ModelDownloads.download(item);
            build();
        });
    }

    private void delete(ModelDownloads.Item item) {
        dialog("Delete " + item.label + "?", 24, d -> d.setMessage("It can be downloaded again here.")
                .setNeutralButton("Cancel", null)
                .setPositiveButton("Delete", (all, w) -> {
                    VoiceController.releaseModels();
                    LocalTranslate.releaseModels();
                    ModelDownloads.delete(item);
                    build();
                }));
    }

    private void importedRow(File model) {
        View[] row = {null};
        row[0] = action(model.getName(), "Imported, " + ModelDownloads.mb(model.length()) + ". Tap to delete",
                () -> dialog("Delete this model?", 24, d -> d.setMessage(model.getName()
                                + "\n\nTo use it again, you have to import it again.")
                        .setNeutralButton("Cancel", null)
                        .setPositiveButton("Delete", (all, w) -> {
                            VoiceController.releaseModels();
                            if (!model.delete()) {
                                Toast.makeText(this, "Couldn't delete it", Toast.LENGTH_LONG).show();
                                return;
                            }
                            show(row[0], false);
                            list.postDelayed(this::build, 250); // other rows can name it too
                        })));
    }

    /** Firefox Translations languages (to and from English): pick which ones to keep. */
    private void languagesRow() {
        String busy = ModelDownloads.languageState();
        int pairs = LocalTranslate.installedPairs();
        action("Firefox Translations languages", busy != null ? busy
                : pairs == 0 ? "Tap to choose"
                : pairs + (pairs == 1 ? " language pair" : " language pairs") + " installed. Tap to choose", () -> {
            if (!helperReady()) return;
            Toast.makeText(this, "Loading Mozilla's language list…", Toast.LENGTH_SHORT).show();
            Handler main = new Handler(Looper.getMainLooper());
            new Thread(() -> {
                try {
                    List<ModelDownloads.Language> langs = ModelDownloads.languages();
                    main.post(() -> chooseLanguages(langs));
                } catch (Throwable t) {
                    main.post(() -> Toast.makeText(this, "Could not load the list: " + t.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }, "nogoogle-languages").start();
        });
    }

    private void chooseLanguages(List<ModelDownloads.Language> langs) {
        if (isFinishing()) return;
        String[] labels = new String[langs.size()];
        boolean[] checked = new boolean[langs.size()];
        for (int i = 0; i < langs.size(); i++) {
            ModelDownloads.Language l = langs.get(i);
            labels[i] = l.name() + "  (" + ModelDownloads.mb(l.bytes()) + ")";
            checked[i] = l.installed();
        }
        boolean[] before = checked.clone();
        dialog("Firefox Translations languages", 18, d -> d
                .setMultiChoiceItems(labels, checked, (all, which, on) -> checked[which] = on)
                .setNeutralButton("Cancel", null)
                .setPositiveButton("Apply", (all, w) -> {
                    for (int i = 0; i < langs.size(); i++) {
                        if (checked[i] && !before[i]) ModelDownloads.download(langs.get(i));
                        if (!checked[i] && before[i]) {
                            LocalTranslate.releaseModels();
                            ModelDownloads.delete(langs.get(i));
                        }
                    }
                    build();
                }));
    }

    private void myPictures() {
        File[] pictures = MyPictures.list();
        if (pictures.length == 0) {
            pickPictures();
            return;
        }
        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setPadding(dp(16), dp(8), dp(16), 0);
        grid.setAdapter(new Thumbnails(this, pictures));
        AlertDialog all = dialog("My stickers and GIFs", 18, d -> d.setMessage("Tap one to remove it.")
                .setView(grid)
                .setNeutralButton("Close", null)
                .setPositiveButton("Add", (x, which) -> pickPictures()));
        grid.setOnItemClickListener((parent, v, position, id) -> dialog("Remove this picture?", 24, d -> d
                .setNeutralButton("Cancel", null)
                .setPositiveButton("Remove", (x, which) -> {
                    //noinspection ResultOfMethodCallIgnored
                    pictures[position].delete();
                    all.dismiss();
                    GifBridge.sourcesChanged();
                    build();
                    if (pictures.length > 1) myPictures();
                })));
    }

    private static final class Thumbnails extends ArrayAdapter<File> {
        private final ModMenuActivity page;

        Thumbnails(ModMenuActivity page, File[] pictures) {
            super(page, 0, pictures);
            this.page = page;
        }

        @Override
        public View getView(int position, View old, ViewGroup parent) {
            ImageView v = (ImageView) old;
            if (v == null) {
                v = new ImageView(page);
                v.setLayoutParams(new AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, page.dp(80)));
                v.setPadding(page.dp(4), page.dp(4), page.dp(4), page.dp(4));
            }
            v.setImageURI(Uri.fromFile(getItem(position)));
            v.setContentDescription(MyPictures.title(getItem(position)));
            return v;
        }
    }

    private void pickPictures() {
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true), REQ_PICTURES);
    }

    private void pickFont() {
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"font/*", "application/*"}), REQ_FONT);
    }

    private void useOwnFont(boolean on) {
        NoGoogleSettings.put(NoGoogleSettings.OWN_FONT, on);
        if (on) KeyboardExtras.gboardSetting(Fonts.PHONES, false);
        else Backup.delete(Fonts.own(this));
        NEED_RESTART.add(NoGoogleSettings.OWN_FONT);
        show(restart, true);
    }

    private void takeFont(Uri picked) {
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            boolean taken = Fonts.take(this, picked);
            main.post(() -> {
                if (taken) useOwnFont(true);
                else Toast.makeText(this, "Android can't use that file as a font", Toast.LENGTH_LONG).show();
                build();
            });
        }, "nogoogle-font").start();
    }

    private void addPictures(Intent data) {
        List<Uri> picked = new ArrayList<>();
        ClipData several = data.getClipData();
        for (int i = 0; several != null && i < several.getItemCount(); i++) picked.add(several.getItemAt(i).getUri());
        if (several == null) picked.add(data.getData());
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            int added = 0;
            for (Uri picture : picked) {
                try {
                    MyPictures.add(this, picture);
                    added++;
                } catch (Throwable t) {
                    Log.w("NoGoogleGif", "picture not added", t);
                }
            }
            int failed = picked.size() - added;
            main.post(() -> {
                if (failed > 0) Toast.makeText(this, failed + " couldn't be added", Toast.LENGTH_LONG).show();
                GifBridge.sourcesChanged();
                build();
            });
        }, "nogoogle-pictures").start();
    }

    private void requestMic() {
        if (micRefused && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            // Android doesn't ask again: only its page for this app can allow it now.
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", getPackageName(), null)));
        } else {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        micRefused = results.length > 0 && results[0] != PackageManager.PERMISSION_GRANTED;
        build();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQ_PICTURES) addPictures(data);
            if (requestCode == REQ_BACKUP) backUp(data.getData());
            if (requestCode == REQ_RESTORE) restore(data.getData());
            if (requestCode == REQ_FONT) takeFont(data.getData());
        }
        if (requestCode != REQ_IMPORT || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri tree = data.getData();
        Toast.makeText(this, "Importing models…", Toast.LENGTH_SHORT).show();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            int[] count = {0};
            String error = null;
            try {
                String root = DocumentsContract.getTreeDocumentId(tree);
                copyTree(tree, root, NoGoogleSettings.modelsDir(), count, true);
            } catch (Throwable t) {
                error = String.valueOf(t.getMessage());
            }
            LocalTranslate.rescan();
            String msg = error == null ? "Imported " + count[0] + " files" : "Import failed: " + error;
            main.post(() -> {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                build();
            });
        }, "nogoogle-import").start();
    }

    private void backUp(Uri to) {
        new Thread(() -> {
            String result = "Backup saved";
            try {
                Backup.save(this, getContentResolver().openOutputStream(to, "wt"));
            } catch (Throwable t) {
                result = "Backup failed: " + t.getMessage();
            }
            String message = result;
            runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
        }, "nogoogle-backup").start();
    }

    private void restore(Uri from) {
        dialog("Restore this backup?", 24, d -> d
                .setMessage("The keyboard's settings, learned words, clipboard and stickers are replaced, and it restarts.")
                .setNeutralButton("Cancel", null)
                .setPositiveButton("Restore", (all, which) -> new Thread(() -> {
                    try {
                        Backup.restore(this, getContentResolver().openInputStream(from));
                        GifBridge.sourcesChanged();
                        android.os.Process.killProcess(android.os.Process.myPid());
                    } catch (Throwable t) {
                        runOnUiThread(() -> Toast.makeText(this, "Not restored: " + t.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }, "nogoogle-restore").start()));
    }

    /** Copies whisper/, llm/ and translate/ (or loose .bin files) from a SAF tree into the models dir. */
    private void copyTree(Uri tree, String docId, File dest, int[] count, boolean top) throws Exception {
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId);
        try (Cursor c = getContentResolver().query(children, new String[]{
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null)) {
            if (c == null) return;
            while (c.moveToNext()) {
                String id = c.getString(0);
                String name = c.getString(1);
                if (name.contains("/") || name.equals("..")) continue; // from another app, and it must not lead out of the folder
                boolean dir = DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2));
                if (dir) {
                    if (top && !name.equals("whisper") && !name.equals("translate") && !name.equals("llm")) continue;
                    File sub = new File(dest, name);
                    //noinspection ResultOfMethodCallIgnored
                    sub.mkdirs();
                    copyTree(tree, id, sub, count, false);
                } else {
                    File target = top && name.toLowerCase(Locale.ROOT).endsWith(".bin")
                            ? new File(Models.whisperDir(), name) : new File(dest, name);
                    if (top && !name.toLowerCase(Locale.ROOT).endsWith(".bin")) continue;
                    Uri doc = DocumentsContract.buildDocumentUriUsingTree(tree, id);
                    File part = new File(target.getPath() + ".import"); // half a model must not take a whole one's place
                    try {
                        try (InputStream in = getContentResolver().openInputStream(doc);
                             OutputStream out = new FileOutputStream(part)) {
                            byte[] buf = new byte[1 << 16];
                            int n;
                            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                        }
                        ModelDownloads.rename(part, target);
                    } finally {
                        //noinspection ResultOfMethodCallIgnored
                        part.delete(); // still there when it broke off
                    }
                    count[0]++;
                }
            }
        }
    }
}
