/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.QuoteSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.KeyEvent;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.view.WindowInsetsAnimation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.TabSheet;

/**
 * Opens an issue form (a YAML template of {@code .github/ISSUE_TEMPLATE}) as a form in the app. The app only knows the
 * form's address and sends it to the browser; this reads the file through the API with the account's token, draws its
 * fields, and creates the issue through the API when the form is submitted, with a body laid out the way the web form
 * does.
 */
public final class IssueForm {
    private static final String ID = "fakh_issue_forms";
    private static final String TAG = "FakhIssueForm";
    // The subject of the comment sheet that edits a text area: not a real id, so nothing is ever posted.
    private static final String SHEET_SUBJECT = "fakh-issue-form:";
    private static EditText sheetInput;
    private static String sheetSubjectId;
    private static final Map<String, String> REPOSITORY_IDS = new ConcurrentHashMap<>();
    private static Object sheetFragment;
    private static String sheetInitial;
    private static final int TIMEOUT_MS = 15_000;

    private IssueForm() {
    }

    // The next three are filled in when patching, with the app's own classes for the comment sheet.

    /** The app's configuration of its comment sheet. */
    private static Class<?> sheetConfiguration() {
        return Object.class;
    }

    /** The app's comment subject of a new comment on an issue or pull request. */
    private static Class<?> sheetSubject() {
        return Object.class;
    }

    /** The app's comment sheet, made from its configuration. */
    private static Object sheetFor(Object configuration) {
        Object sheet = new Object();
        return sheet;
    }

    /**
     * Opens the app's comment sheet on the text of a field. Its send button hands the text back to the field instead of
     * posting a comment (see {@link #sent}).
     */
    private static void openSheet(Activity activity, Target target, EditText input, String title) {
        String known = REPOSITORY_IDS.get(target.api("x").toString());
        if (known != null) {
            showSheet(activity, target, input, title, known);
            return;
        }
        new Thread(() -> {
            String repository = repositoryId(target);
            new Handler(Looper.getMainLooper()).post(() -> showSheet(activity, target, input, title, repository));
        }).start();
    }

    /** Reads the repository's own id in the background when the form opens, so a tap on a text area does not wait for it. */
    private static void prefetchRepositoryId(Target target) {
        new Thread(() -> repositoryId(target)).start();
    }

    /**
     * The sheet uploads files to its subject, so the subject is the repository's own id when it can be read. Null when it
     * cannot.
     */
    private static String repositoryId(Target target) {
        String key = target.api("x").toString();
        String id = REPOSITORY_IDS.get(key);
        if (id != null) return id;
        try {
            id = new JSONObject(read(Uri.parse(key.replaceAll("/x$", "")))).optString("node_id", null);
            if (id != null) REPOSITORY_IDS.put(key, id);
        } catch (Exception e) {
            Log.w(TAG, "Repository id not read", e);
        }
        return id;
    }

    @SuppressLint("NewApi")
    private static void showSheet(Activity activity, Target target, EditText input, String title, String repositoryId) {
        try {
            sheetSubjectId = repositoryId != null ? repositoryId : SHEET_SUBJECT + System.nanoTime();
            Class<?> subjectType = sheetSubject();
            Object subject = subjectType.getConstructor(String.class).newInstance(sheetSubjectId);
            java.lang.reflect.Constructor<?> make = null;
            for (java.lang.reflect.Constructor<?> candidate : sheetConfiguration().getConstructors()) {
                if (candidate.getParameterCount() == 12 && candidate.getParameterTypes()[7] == boolean.class) make = candidate;
            }
            if (make == null) throw new NoSuchMethodException("sheet configuration");
            Object nodeType = make.getParameterTypes()[8].getEnumConstants()[0];
            Object configuration = make.newInstance(title, "", subject, target.repository, target.owner,
                    input.getText().toString(), repositoryId, false, nodeType, repositoryId == null ? "" : repositoryId, null, null);
            Object sheet = sheetFor(configuration);
            java.lang.reflect.Method show = null;
            for (java.lang.reflect.Method method : sheet.getClass().getMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (types.length == 2 && types[1] == String.class && method.getReturnType() == void.class) show = method;
            }
            Object manager = null;
            for (java.lang.reflect.Method method : activity.getClass().getMethods()) {
                if (show != null && method.getParameterCount() == 0
                        && method.getReturnType() == show.getParameterTypes()[0]) manager = method.invoke(activity);
            }
            if (show == null || manager == null) throw new NoSuchMethodException("sheet show");
            sheetInput = input;
            sheetInitial = input.getText().toString();
            sheetFragment = sheet;
            show.invoke(sheet, manager, "FakhIssueFormSheet");
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Comment sheet not opened", e);
            Toast.makeText(activity, I18n.tr("Could not open the editor"), Toast.LENGTH_SHORT).show();
            // Without the sheet the field is typed in place, as a field of an issue form that is not markdown.
            input.setOnClickListener(null);
            input.setFocusableInTouchMode(true);
            input.setCursorVisible(true);
            input.requestFocus();
            InputMethodManager keyboard = activity.getSystemService(InputMethodManager.class);
            if (keyboard != null) keyboard.showSoftInput(input, 0);
        }
    }

    /**
     * Called by the app's send of a comment, before it posts. A comment of the sheet of a text area is taken here: its
     * text goes to the field and the sheet closes.
     *
     * @param subject The comment subject the sheet was opened with.
     * @param body    The text of the comment.
     * @return Whether this took the comment, so the app must not post it.
     */
    public static boolean sent(Object subject, String body) {
        if (sheetInput == null || sheetFragment == null || subject == null) return false;
        boolean ours = false;
        for (Class<?> type = subject.getClass(); type != null && !ours; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    ours |= field.getType() == String.class && sheetSubjectId != null
                            && sheetSubjectId.equals(field.get(subject));
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Not readable: not the subject's id.
                }
            }
        }
        if (!ours) return false;
        EditText input = sheetInput;
        Object sheet = sheetFragment;
        sheetInput = null;
        sheetFragment = null;
        new Handler(Looper.getMainLooper()).post(() -> {
            input.setText(body);
            input.setSelection(input.length());
            for (Class<?> type = sheet.getClass(); type != null; type = type.getSuperclass()) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(sheet);
                        if (value instanceof android.app.Dialog) {
                            ((android.app.Dialog) value).dismiss();
                            return;
                        }
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        // Not the dialog.
                    }
                }
            }
            Log.w(TAG, "Comment sheet's dialog not found");
        });
        return true;
    }

    /**
     * Called when the app's comment sheet is closed. Closing it with back keeps the typed text as a draft in the app, so
     * it is given to the form's field too, as sending it does. The app compares two strings, the text the sheet was
     * opened with and the text now; the one that is not the text it was opened with is the new text.
     *
     * @param sheet  The sheet being closed.
     * @param first  One of the two strings the app compares.
     * @param second The other one.
     */
    public static void dismissed(Object sheet, String first, String second) {
        if (sheetInput == null || sheet != sheetFragment) return;
        EditText input = sheetInput;
        String initial = sheetInitial;
        sheetInput = null;
        sheetFragment = null;
        String text = second != null && !second.equals(initial) ? second : first;
        if (text == null || text.equals(initial)) return;
        input.setText(text);
        input.setSelection(input.length());
    }

    /** Whether forms open in the app, so the template list drops the icon that says a row opens the browser. */
    public static boolean opensInApp() {
        return Features.on(ID);
    }

    /** The repository a form belongs to and the file the form is read from. */
    private static final class Target {
        final String root;
        final String owner;
        final String repository;
        final String file;

        Target(String root, String owner, String repository, String file) {
            this.root = root;
            this.owner = owner;
            this.repository = repository;
            this.file = file;
        }

        /** The address of the repository's API: {@code root/repos/owner/repo/<path>}. */
        Uri api(String path) {
            return Uri.parse(root + "/repos/" + Uri.encode(owner) + "/" + Uri.encode(repository) + "/" + path);
        }

        /**
         * Reads the address of a form: {@code https://host/owner/repo/issues/new?template=file.yml}.
         *
         * @param page The address the app would open.
         * @return The target, or null for any other address.
         */
        static Target of(Uri page) {
            List<String> segments = page.getPathSegments();
            String file = page.getQueryParameter("template");
            if (page.getHost() == null || segments.size() != 4 || !"issues".equals(segments.get(2))
                    || !"new".equals(segments.get(3)) || file == null || file.contains("/")
                    || !(file.endsWith(".yml") || file.endsWith(".yaml"))) {
                return null;
            }
            String host = page.getHost();
            String root = host.equals("github.com") || host.equals("www.github.com")
                    ? "https://api.github.com" : "https://" + host + "/api/v3";
            return new Target(root, segments.get(0), segments.get(1), file);
        }
    }

    /**
     * Shows the form for {@code uri} over the template list, which stays open under it. Any other address, a form that
     * cannot be read, or the switch being off opens the browser as the app does.
     *
     * @param context The template list screen.
     * @param uri     The address of the form on the web.
     * @param unused  The package of the app to open the address in, which the app leaves empty.
     * @return Always true.
     */
    public static boolean open(Context context, Uri uri, String unused) {
        Target target = Target.of(uri);
        if (!(context instanceof Activity) || target == null || !Features.on(ID)) {
            browser(context, uri);
            return true;
        }
        Activity activity = (Activity) context;
        new Thread(() -> {
            Object form = null;
            try {
                form = MiniYaml.parse(read(target.api("contents/.github/ISSUE_TEMPLATE/" + Uri.encode(target.file))));
            } catch (Exception error) {
                Log.w(TAG, target.file, error);
            }
            Object parsed = form;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (parsed instanceof Map && body((Map<?, ?>) parsed) != null) {
                    show(activity, target, (Map<?, ?>) parsed);
                } else {
                    Toast.makeText(activity, I18n.tr("Could not load the form"), Toast.LENGTH_SHORT).show();
                    browser(activity, uri);
                }
            });
        }).start();
        return true;
    }

    /** Opens the address in the browser and closes the template list, as the app does without this patch. */
    private static void browser(Context context, Uri uri) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException error) {
            Log.w(TAG, "Browser", error);
        }
        if (context instanceof Activity) ((Activity) context).finish();
    }

    /** The fields of the form, or null when the file has none. */
    private static List<?> body(Map<?, ?> form) {
        Object body = form.get("body");
        return body instanceof List && !((List<?>) body).isEmpty() ? (List<?>) body : null;
    }

    private static String text(Object value) {
        return value instanceof String ? (String) value : "";
    }

    private static Map<?, ?> map(Object value) {
        return value instanceof Map ? (Map<?, ?>) value : java.util.Collections.emptyMap();
    }

    private static boolean required(Map<?, ?> field) {
        return "true".equals(map(field.get("validations")).get("required"));
    }

    /** One drawn field and how to read its answer. */
    private interface Answer {
        /** The text the issue's body gets for this field. */
        String value();

        /** Whether the field is filled in, for a required one. */
        boolean filled();

        /** Marks the field as missing. */
        void flag();
    }

    private static void show(Activity activity, Target target, Map<?, ?> form) {
        prefetchRepositoryId(target);
        // The colors of the app's own sheets, and the layer its sheets are drawn in.
        int[] colors = ChoiceSheets.colors(activity);
        int surface = colors[0];
        int text = colors[1];
        int dim = colors[2];
        int accent = colors[3];
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = Math.round(16 * density);
        ViewGroup content = activity.findViewById(android.R.id.content);
        FrameLayout page = new FrameLayout(activity);
        // Leaving the form leaves the template list too, as sending the issue to the browser did.
        // The screen closes with its own transition, which takes the form with it.
        Runnable dismiss = activity::finish;

        TextView close = new TextView(activity);
        close.setText("←");
        close.setTextColor(text);
        close.setTextSize(22);
        close.setPadding(pad, pad * 3 / 4, pad, pad * 3 / 4);
        close.setContentDescription(I18n.tr("Close"));
        close.setOnClickListener(v -> dismiss.run());
        TextView heading = new TextView(activity);
        heading.setText(text(form.get("name")).isEmpty() ? target.file : text(form.get("name")));
        heading.setTextColor(text);
        heading.setTextSize(20);
        heading.setSingleLine(true);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(close);
        bar.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout fields = new LinearLayout(activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(pad, pad / 2, pad, pad);

        List<Answer> answers = new ArrayList<>();
        List<Boolean> needed = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<View> views = new ArrayList<>();
        EditText title = edit(activity, text, dim, accent, text(form.get("title")), "", false, density);
        title.setSelection(title.length());
        fields.addView(caption(activity, I18n.tr("Title"), true, text, density));
        fields.addView(title);

        for (Object item : body(form)) {
            Map<?, ?> field = map(item);
            Map<?, ?> attributes = map(field.get("attributes"));
            String type = text(field.get("type"));
            String label = text(attributes.get("label"));
            if (type.equals("markdown")) {
                fields.addView(note(activity, markdown(text(attributes.get("value")), accent, density), dim, 8 * density, 4 * density));
                continue;
            }
            boolean mandatory = required(field);
            fields.addView(caption(activity, label, mandatory, text, density));
            if (!text(attributes.get("description")).isEmpty()) {
                fields.addView(note(activity, markdown(text(attributes.get("description")), accent, density), dim, 0, 8 * density));
            }
            View view;
            Answer answer;
            switch (type) {
                case "input":
                case "textarea": {
                    boolean area = type.equals("textarea");
                    EditText input = edit(activity, text, dim, accent, text(attributes.get("value")),
                            text(attributes.get("placeholder")), area, density);
                    String render = text(attributes.get("render"));
                    view = input;
                    // A field whose text goes into a code block is not markdown: it is typed in place.
                    if (area && render.isEmpty()) {
                        input.setFocusable(false);
                        input.setCursorVisible(false);
                        input.setOnClickListener(v -> openSheet(activity, target, input, label));
                    }
                    answer = new Answer() {
                        public String value() {
                            String value = input.getText().toString().trim();
                            return value.isEmpty() || render.isEmpty() ? value : "```" + render + "\n" + value + "\n```";
                        }

                        public boolean filled() {
                            return !input.getText().toString().trim().isEmpty();
                        }

                        public void flag() {
                            input.setError(I18n.tr("Required"));
                        }
                    };
                    break;
                }
                case "dropdown": {
                    List<String> options = strings(attributes.get("options"));
                    boolean multiple = "true".equals(text(attributes.get("multiple")));
                    boolean[] chosen = new boolean[options.size()];
                    if (!multiple && !options.isEmpty()) {
                        int preset = 0;
                        try {
                            preset = Integer.parseInt(text(attributes.get("default")));
                        } catch (NumberFormatException ignored) {
                            // The first option is the default.
                        }
                        chosen[preset >= 0 && preset < chosen.length ? preset : 0] = true;
                    }
                    TextView picker = new TextView(activity);
                    picker.setTextColor(text);
                    picker.setTextSize(15);
                    LinearLayout row = new LinearLayout(activity);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setBackground(outline(dim, density));
                    int inner = Math.round(14 * density);
                    row.setPadding(inner, Math.round(14 * density), inner, Math.round(14 * density));
                    TextView chevron = new TextView(activity);
                    chevron.setText("▾");
                    chevron.setTextColor(dim);
                    chevron.setTextSize(16);
                    row.addView(picker, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                    row.addView(chevron);
                    Runnable refresh = () -> picker.setText(join(options, chosen));
                    refresh.run();
                    row.setOnClickListener(v -> {
                        // A field that still has focus keeps the keyboard over the list of choices.
                        View focused = activity.getCurrentFocus();
                        if (focused != null) {
                            focused.clearFocus();
                            activity.getSystemService(InputMethodManager.class)
                                    .hideSoftInputFromWindow(focused.getWindowToken(), 0);
                        }
                        TabSheet[] sheet = new TabSheet[1];
                        View choices;
                        if (multiple) {
                            LinearLayout checks = new LinearLayout(activity);
                            checks.setOrientation(LinearLayout.VERTICAL);
                            for (int i = 0; i < options.size(); i++) {
                                int index = i;
                                checks.addView(TabSheet.checkRow(activity, options.get(i), chosen[i], true, text, accent,
                                        checked -> {
                                            chosen[index] = checked;
                                            refresh.run();
                                        }));
                            }
                            choices = checks;
                        } else {
                            int current = 0;
                            for (int i = 0; i < chosen.length; i++) if (chosen[i]) current = i;
                            choices = TabSheet.radioRows(activity, options.toArray(new String[0]), current, text,
                                    accent, dim, index -> {
                                        java.util.Arrays.fill(chosen, false);
                                        chosen[index] = true;
                                        refresh.run();
                                        if (sheet[0] != null) sheet[0].close();
                                    });
                        }
                        // The list of a long dropdown, such as the apps, scrolls inside the sheet.
                        ScrollView list = new ScrollView(activity);
                        list.addView(choices);
                        sheet[0] = TabSheet.show(activity, content, label, null, surface, text, dim, list, null);
                    });
                    view = row;
                    answer = new Answer() {
                        public String value() {
                            return join(options, chosen);
                        }

                        public boolean filled() {
                            return !join(options, chosen).isEmpty();
                        }

                        public void flag() {
                            picker.setError(I18n.tr("Required"));
                            picker.requestFocus();
                        }
                    };
                    break;
                }
                case "checkboxes": {
                    LinearLayout group = new LinearLayout(activity);
                    group.setOrientation(LinearLayout.VERTICAL);
                    List<CheckBox> boxes = new ArrayList<>();
                    List<String> names = new ArrayList<>();
                    List<Boolean> optionNeeded = new ArrayList<>();
                    Object options = attributes.get("options");
                    for (Object option : options instanceof List ? (List<?>) options : new ArrayList<>()) {
                        CheckBox box = new CheckBox(activity);
                        box.setText(text(map(option).get("label")));
                        box.setTextColor(text);
                        box.setButtonTintList(ColorStateList.valueOf(accent));
                        group.addView(box);
                        boxes.add(box);
                        names.add(text(map(option).get("label")));
                        optionNeeded.add("true".equals(text(map(option).get("required"))));
                    }
                    view = group;
                    answer = new Answer() {
                        public String value() {
                            StringBuilder lines = new StringBuilder();
                            for (int i = 0; i < boxes.size(); i++) {
                                if (i > 0) lines.append('\n');
                                lines.append(boxes.get(i).isChecked() ? "- [x] " : "- [ ] ").append(names.get(i));
                            }
                            return lines.toString();
                        }

                        public boolean filled() {
                            for (int i = 0; i < boxes.size(); i++) {
                                if (optionNeeded.get(i) && !boxes.get(i).isChecked()) return false;
                            }
                            return true;
                        }

                        public void flag() {
                            for (int i = 0; i < boxes.size(); i++) {
                                if (optionNeeded.get(i) && !boxes.get(i).isChecked()) boxes.get(i).setError(I18n.tr("Required"));
                            }
                        }
                    };
                    break;
                }
                default:
                    continue;
            }
            fields.addView(view);
            labels.add(label);
            views.add(view);
            answers.add(answer);
            needed.add(mandatory || type.equals("checkboxes"));
        }

        Button submit = new Button(activity);
        submit.setText(I18n.tr("Submit new issue"));
        submit.setAllCaps(false);
        submit.setTextSize(16);
        submit.setTextColor(0xFFFFFFFF);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(accent);
        pill.setCornerRadius(28 * density);
        submit.setBackground(pill);
        submit.setStateListAnimator(null);
        submit.setOnClickListener(v -> {
            if (title.getText().toString().trim().isEmpty()) {
                title.setError(I18n.tr("Required"));
                title.requestFocus();
                return;
            }
            for (int i = 0; i < answers.size(); i++) {
                if (needed.get(i) && !answers.get(i).filled()) {
                    answers.get(i).flag();
                    views.get(i).requestFocus();
                    return;
                }
            }
            submit.setEnabled(false);
            String issueBody = layout(labels, answers);
            send(activity, dismiss, target, form, title.getText().toString().trim(), issueBody, submit);
        });

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.addView(fields);
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(surface);
        column.addView(bar);
        View divider = new View(activity);
        divider.setBackgroundColor((dim & 0x00FFFFFF) | 0x33000000);
        column.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density))));
        column.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        // The button stays under the fields, so it is in reach however long the form is.
        LinearLayout footer = new LinearLayout(activity);
        footer.setPadding(pad, pad / 2, pad, pad / 2);
        footer.addView(submit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round(56 * density)));
        column.addView(footer);
        page.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        page.setClickable(true);
        // Back closes the form, as it closes a sheet of the app.
        page.setFocusableInTouchMode(true);
        page.setOnKeyListener((view, key, event) -> {
            if (key == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                dismiss.run();
                return true;
            }
            return key == KeyEvent.KEYCODE_BACK;
        });
        // Padding follows the bars and the keyboard, frame by frame while the keyboard slides.
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            inset(view, insets);
            return insets;
        });
        page.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(
                WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
            @Override
            public WindowInsets onProgress(WindowInsets insets, List<WindowInsetsAnimation> running) {
                inset(page, insets);
                return insets;
            }
        });

        content.addView(page, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // The screen draws behind the system bars and may not pass its insets on, so read them from the window.
        WindowInsets window = content.getRootWindowInsets();
        if (window != null) inset(page, window);
        page.requestFocus();
        // The form comes in the way a screen of the app does, such as the one for an issue without a template.
        TypedValue style = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.windowAnimationStyle, style, true)) {
            TypedArray open = activity.obtainStyledAttributes(style.resourceId,
                    new int[] {android.R.attr.activityOpenEnterAnimation});
            int enter = open.getResourceId(0, 0);
            open.recycle();
            if (enter != 0) page.startAnimation(AnimationUtils.loadAnimation(activity, enter));
        }
    }

    /** Pads a view by the system bars, the cutout and the keyboard, whichever is larger on each side. */
    private static void inset(View view, WindowInsets insets) {
        android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
        view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
    }

    /** The body the web form makes: a heading per field and its answer, {@code _No response_} when it is empty. */
    private static String layout(List<String> labels, List<Answer> answers) {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < answers.size(); i++) {
            if (i > 0) body.append("\n\n");
            String value = answers.get(i).value();
            body.append("### ").append(labels.get(i)).append("\n\n").append(value.isEmpty() ? "_No response_" : value);
        }
        return body.toString();
    }

    /** Creates the issue in the background, then opens it in the app. */
    private static void send(Activity activity, Runnable dismiss, Target target, Map<?, ?> form, String title,
            String body, Button submit) {
        new Thread(() -> {
            String address = null;
            try {
                JSONObject json = new JSONObject().put("title", title).put("body", body);
                json.put("labels", new JSONArray(strings(form.get("labels"))));
                json.put("assignees", new JSONArray(strings(form.get("assignees"))));
                address = post(target.api("issues"), json.toString());
            } catch (Exception error) {
                Log.w(TAG, "Create", error);
            }
            String created = address;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (created == null) {
                    Toast.makeText(activity, I18n.tr("Could not create the issue"), Toast.LENGTH_LONG).show();
                    submit.setEnabled(true);
                    return;
                }
                Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(created));
                try {
                    activity.startActivity(new Intent(view).setPackage(activity.getPackageName()));
                } catch (ActivityNotFoundException error) {
                    activity.startActivity(view);
                }
                dismiss.run();
            });
        }).start();
    }

    /** The text of the file at an API address, read as raw bytes with the account's token. */
    private static String read(Uri address) throws Exception {
        HttpURLConnection connection = connect(address, "GET");
        connection.setRequestProperty("Accept", RepoFile.RAW);
        if (connection.getResponseCode() != 200) throw new IllegalStateException("HTTP " + connection.getResponseCode());
        return new String(bytes(connection.getInputStream()), StandardCharsets.UTF_8);
    }

    /** Sends the JSON of a new issue and returns the address of the page it got, or null. */
    private static String post(Uri address, String json) throws Exception {
        HttpURLConnection connection = connect(address, "POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("Content-Type", "application/json");
        try (OutputStream out = connection.getOutputStream()) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
        if (connection.getResponseCode() != 201) return null;
        return new JSONObject(new String(bytes(connection.getInputStream()), StandardCharsets.UTF_8))
                .optString("html_url", null);
    }

    private static HttpURLConnection connect(Uri address, String method) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address.toString()).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        String token = NativeAssetDownload.token(address);
        if (token != null) connection.setRequestProperty("Authorization", "token " + token);
        return connection;
    }

    private static byte[] bytes(InputStream in) throws Exception {
        try (InputStream stream = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int read; (read = stream.read(buffer)) > 0; ) out.write(buffer, 0, read);
            return out.toByteArray();
        }
    }

    /** The strings of a list, or of a single string, in order. */
    private static List<String> strings(Object value) {
        List<String> out = new ArrayList<>();
        if (value instanceof List) {
            for (Object item : (List<?>) value) out.add(text(item));
        } else if (value instanceof String && !((String) value).isEmpty()) {
            out.add((String) value);
        }
        return out;
    }

    private static String join(List<String> options, boolean[] chosen) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < options.size(); i++) {
            if (!chosen[i]) continue;
            if (out.length() > 0) out.append(", ");
            out.append(options.get(i));
        }
        return out.toString();
    }

    private static TextView caption(Context context, String label, boolean required, int color, float density) {
        TextView view = new TextView(context);
        SpannableStringBuilder text = new SpannableStringBuilder(label);
        if (required) {
            int start = text.length();
            text.append(" *");
            text.setSpan(new ForegroundColorSpan(0xFFF85149), start, text.length(), 0);
        }
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(14);
        view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        view.setPadding(0, Math.round(20 * density), 0, Math.round(8 * density));
        return view;
    }

    private static TextView note(Context context, CharSequence text, int color, float top, float bottom) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setMovementMethod(LinkMovementMethod.getInstance());
        view.setTextColor(color);
        view.setTextSize(13);
        view.setPadding(0, Math.round(top), 0, Math.round(bottom));
        return view;
    }

    private static EditText edit(Context context, int text, int dim, int accent, String value, String hint,
            boolean area, float density) {
        EditText input = new EditText(context);
        input.setText(value);
        input.setHint(hint.isEmpty() ? null : hint.trim());
        input.setTextColor(text);
        input.setHintTextColor(dim);
        input.setTextSize(15);
        int side = Math.round(14 * density);
        input.setPadding(side, Math.round(12 * density), side, Math.round(12 * density));
        GradientDrawable resting = outline(dim, density);
        GradientDrawable focused = outline(accent, density);
        focused.setStroke(Math.round(2 * density), accent);
        input.setBackground(resting);
        input.setOnFocusChangeListener((view, has) -> view.setBackground(has ? focused : resting));
        if (area) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setMinLines(5);
            input.setGravity(Gravity.TOP);
        } else {
            input.setSingleLine(true);
        }
        return input;
    }

    /** A link that opens in the app when the app handles it, else wherever the system sends it. */
    private static final class Link extends ClickableSpan {
        private final String address;

        Link(String address) {
            this.address = address;
        }

        @Override
        public void onClick(View view) {
            Context context = view.getContext();
            Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
            try {
                context.startActivity(new Intent(open).setPackage(context.getPackageName()));
            } catch (ActivityNotFoundException error) {
                try {
                    context.startActivity(open);
                } catch (ActivityNotFoundException ignored) {
                    Log.w(TAG, address);
                }
            }
        }
    }

    private static final Pattern INLINE = Pattern.compile(
            "\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^\\]]+)\\]\\(([^)\\s]+)\\)|(https?://[^\\s<>)]+)");

    /**
     * Draws the markdown that issue forms use in their notes and descriptions: quotes and alerts such as
     * {@code > [!IMPORTANT]}, headings, bullets, bold, code and links.
     *
     * @param source  The markdown.
     * @param accent  The color of links and quote bars.
     * @param density The screen's density, which sizes the quote bar and its gap.
     * @return The styled text.
     */
    private static CharSequence markdown(String source, int accent, float density) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        for (String raw : source.trim().split("\n", -1)) {
            String line = raw;
            boolean quote = line.startsWith(">");
            if (quote) line = line.replaceFirst("^>\\s?", "");
            boolean heading = line.startsWith("#");
            if (heading) line = line.replaceFirst("^#+\\s*", "");
            Matcher alert = Pattern.compile("^\\[!(\\w+)]$").matcher(line.trim());
            boolean title = alert.matches();
            if (title) {
                String kind = alert.group(1);
                line = kind.charAt(0) + kind.substring(1).toLowerCase(java.util.Locale.ROOT);
            }
            line = line.replaceFirst("^\\s*[-*]\\s+", "• ");
            int start = out.length();
            inline(out, line, accent);
            if (heading || title) out.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start, out.length(), 0);
            if (quote) out.setSpan(new QuoteSpan(accent, Math.round(3 * density), Math.round(12 * density)), start, out.length(), 0);
            out.append('\n');
        }
        if (out.length() > 0) out.delete(out.length() - 1, out.length());
        return out;
    }

    /** Appends one line with its bold text, code and links styled. */
    private static void inline(SpannableStringBuilder out, String line, int accent) {
        Matcher match = INLINE.matcher(line);
        int from = 0;
        while (match.find()) {
            out.append(line, from, match.start());
            int start = out.length();
            if (match.group(1) != null) {
                out.append(match.group(1));
                out.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start, out.length(), 0);
            } else if (match.group(2) != null) {
                out.append(match.group(2));
                out.setSpan(new TypefaceSpan("monospace"), start, out.length(), 0);
            } else {
                String address = match.group(4) != null ? match.group(4) : match.group(5);
                out.append(match.group(3) != null ? match.group(3) : address);
                out.setSpan(new Link(address), start, out.length(), 0);
                out.setSpan(new ForegroundColorSpan(accent), start, out.length(), 0);
            }
            from = match.end();
        }
        out.append(line, from, line.length());
    }

    private static GradientDrawable outline(int color, float density) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0x00000000);
        shape.setStroke(Math.round(density), color);
        shape.setCornerRadius(8 * density);
        return shape;
    }
}
