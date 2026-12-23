/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.download;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import app.hushgram.extension.instagram.settings.ScreenColors;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.ui.Dim;

/**
 * Ask before each save: a box that takes the file's name and folder before a save starts.
 *
 * <p>{@link MediaSave} hands every save here on its way to the worker. What the box answers rides on
 * the save's {@link PostDetails}, which {@link MediaStoreWriter} names the file from and {@link
 * SaveFolder} files it by, so it holds for that save alone and no setting moves. With the switch off,
 * or whenever the box can't be shown, the save goes on as it always did.
 *
 * <p>Saves HushGram starts by itself and profile pictures never come here with a question.
 */
public final class AskBeforeSave {

    private AskBeforeSave() {}

    enum Kind { VIDEO, PHOTO, AUDIO }

    /** How many picked folders the box offers again. */
    static final int MAX_FOLDERS = 5;

    /** How long a held Download icon's next save counts as held: its own list of choices may come first. */
    static final long HELD_MS = 60_000;

    private static final String STORE = "hushgram_picked_folders";
    private static final String PICTURES = "pictures";
    private static final String SOUNDS = "sounds";

    /** One save waiting for the box: what it knows of each file, and what runs with the answer. */
    private static final class Request {
        final Kind kind;
        final boolean pages;
        final List<PostDetails> details;
        /** Starts the save; false when it couldn't. */
        final Predicate<List<PostDetails>> go;

        Request(Kind kind, boolean pages, List<PostDetails> details, Predicate<List<PostDetails>> go) {
            this.kind = kind;
            this.pages = pages;
            this.details = details;
            this.go = go;
        }
    }

    /** The box on show, what it's for and who waits for it. Main thread only. */
    private static final class Box {
        final Activity activity;
        final List<Request> requests = new ArrayList<>();
        AlertDialog dialog;

        Box(Activity activity) {
            this.activity = activity;
        }
    }

    private static Box open;

    /** Until when the next save counts as started by holding a Download icon, in uptime, or 0. */
    private static volatile long heldUntil;

    // ---------------------------------------------------------------- what the save asks

    /**
     * Asks about one file of [kind]. Answers whether it did: then [save] runs later with the
     * details to save under, or never when the box is cancelled.
     */
    static boolean one(Context application, Kind kind, PostDetails details, Consumer<PostDetails> save) {
        PostDetails known = details == null ? PostDetails.NONE : details;
        if (known.profile || !wanted(Collections.singleton(kind))) return false;
        return ask(application, new Request(kind, false, Collections.singletonList(known), chosen -> {
            save.accept(chosen.get(0));
            return true;
        }));
    }

    /** As above for a post's [pages], asked about once. Each gets the name with its number on the end. */
    static boolean pages(Context application, List<MediaSave.Item> pages, Predicate<List<MediaSave.Item>> save) {
        List<Kind> kinds = new ArrayList<>();
        List<PostDetails> details = new ArrayList<>();
        for (MediaSave.Item page : pages) {
            if (page != null) kinds.add(page.video ? Kind.VIDEO : Kind.PHOTO);
            details.add(page == null ? null : page.details);
        }
        if (kinds.isEmpty() || !wanted(kinds)) return false;
        return ask(application, new Request(kinds.get(0), true, details, chosen -> {
            List<MediaSave.Item> named = new ArrayList<>();
            for (int i = 0; i < pages.size(); i++) {
                MediaSave.Item page = pages.get(i);
                named.add(page == null ? null : page.with(chosen.get(i)));
            }
            return save.test(named);
        }));
    }

    /** Whether a save of any of [kinds] is asked about now. Never throws. */
    private static boolean wanted(Iterable<Kind> kinds) {
        try {
            if (!Utils.settingsReady() || !Settings.ASK_BEFORE_SAVE.get()) return false;
            if (Settings.ASK_ONLY_WHEN_HELD.get()) {
                boolean held = heldUntil != 0 && SystemClock.uptimeMillis() <= heldUntil;
                // A story reel past one batch comes as several saves of one press: they join the open box.
                heldUntil = 0;
                if (!held && open == null) return false;
            }
            for (Kind kind : kinds) {
                if (kind == Kind.VIDEO ? Settings.ASK_FOR_VIDEOS.get()
                        : kind == Kind.PHOTO ? Settings.ASK_FOR_PHOTOS.get() : Settings.ASK_FOR_AUDIO.get()) return true;
            }
        } catch (Throwable failure) {
            MediaSave.failure(() -> "could not read Ask before each save", failure);
        }
        return false;
    }

    // ---------------------------------------------------------------- the held icon

    /** A plain tap on a Download icon: its save isn't a held one. */
    public static void tapped() {
        heldUntil = 0;
    }

    /** A Download icon was held: the save it leads to is asked about. */
    public static void held() {
        heldUntil = SystemClock.uptimeMillis() + HELD_MS;
    }

    /**
     * A press and hold on an icon with none of its own. With Ask only when you hold Download on, it
     * runs [save] as a held one and answers true; else it answers false and the lift taps as ever.
     */
    static boolean held(Runnable save) {
        try {
            if (!Utils.settingsReady() || !Settings.ASK_BEFORE_SAVE.get() || !Settings.ASK_ONLY_WHEN_HELD.get()) return false;
        } catch (Throwable failure) {
            return false;
        }
        held();
        save.run();
        return true;
    }

    // ---------------------------------------------------------------- the box

    private static boolean ask(Context application, Request request) {
        if (Looper.myLooper() == Looper.getMainLooper()) return show(application, request);
        new Handler(Looper.getMainLooper()).post(() -> {
            if (!show(application, request)) run(application, request, request.details);
        });
        return true;
    }

    /** Shows the box for [request], or adds it to the one on show. False when there's nowhere to show it. */
    private static boolean show(Context application, Request request) {
        try {
            if (open != null && !gone(open.activity) && open.dialog != null && open.dialog.isShowing()) {
                // The rest of the same press joins. A single save here is a second tap that beat the box.
                if (request.pages && open.requests.get(0).pages) open.requests.add(request);
                return true;
            }
            open = null;
            Activity activity = Utils.getActivity();
            if (gone(activity)) return false;
            Box box = new Box(activity);
            box.requests.add(request);
            build(application, box);
            open = box;
            return true;
        } catch (Throwable failure) {
            open = null;
            MediaSave.failure(() -> "the box before a save could not be shown, so the save goes on without it", failure);
            return false;
        }
    }

    private static boolean gone(@Nullable Activity activity) {
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    private static void build(Context application, Box box) {
        Request first = box.requests.get(0);
        PostDetails details = first(first.details);
        Activity activity = box.activity;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(L10n.t(activity, "Save as"))
                .setNegativeButton(L10n.t(activity, "Cancel"), null)
                .setPositiveButton(L10n.t(activity, "Save"), null);
        Context themed = builder.getContext();

        LinearLayout column = new LinearLayout(themed);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(Dim.dp(20), Dim.dp(8), Dim.dp(20), Dim.dp(8));

        EditText name = field(themed, L10n.t(activity, "Leave empty for the usual name"));
        name.setId(android.R.id.edit);
        name.setText(suggested(first.kind, first.pages, details, new Date()));
        name.setSelection(name.getText().length());
        column.addView(name);
        if (first.pages) column.addView(note(themed, L10n.t(activity, "Each page gets its number at the end of the name.")));
        column.addView(note(themed, L10n.t(activity, "Folder")));

        RadioGroup folders = new RadioGroup(themed);
        List<String> offered = new ArrayList<>();
        // The first one is where the save goes anyway, whatever that's made of.
        String usual = usualFolder(application, details);
        offered.add(null);
        folders.addView(choice(themed, usual, offered.size()));
        for (String picked : folders(application, first.kind)) {
            if (picked.equals(usual)) continue;
            offered.add(picked);
            folders.addView(choice(themed, picked, offered.size()));
        }
        // Each choice's id is its place counted from 1, and the last one makes a new folder.
        int made = offered.size() + 1;
        folders.addView(choice(themed, L10n.t(activity, "New folder"), made));
        folders.check(1);
        column.addView(folders);
        EditText folder = field(themed, L10n.t(activity, "Folder name"));
        folder.setVisibility(View.GONE);
        folder.setContentDescription(L10n.t(activity, "Folder name"));
        column.addView(folder);
        folders.setOnCheckedChangeListener((group, picked) -> {
            folder.setVisibility(picked == made ? View.VISIBLE : View.GONE);
            if (picked == made) folder.requestFocus();
        });

        ScrollView scroll = new ScrollView(themed);
        scroll.addView(column);
        AlertDialog dialog = builder.setView(scroll).create();
        box.dialog = dialog;
        dialog.setOnDismissListener(closed -> {
            if (open == box) open = null;
        });
        dialog.show();
        ScreenColors.dialog(dialog);
        ScreenColors.styleField(folder);
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                int picked = folders.getCheckedRadioButtonId();
                String into = picked == made ? SaveFolder.cleanName(folder.getText().toString())
                        : picked > 0 && picked < made ? offered.get(picked - 1) : null;
                if (picked == made && into.isEmpty()) {
                    folder.setError(L10n.t(activity, "Type a folder name"));
                    return;
                }
                if (!dialog.isShowing()) return;
                dialog.dismiss();
                if (into != null) remember(application, first.kind, into);
                answer(application, box.requests, FileNameTemplate.typed(name.getText().toString()), into);
            } catch (Throwable failure) {
                MediaSave.failure(() -> "the box before a save could not answer", failure);
                Feedback.show(application, L10n.t(application, "Download failed"), true);
            }
        });
    }

    private static EditText field(Context themed, String hint) {
        EditText field = new EditText(themed);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setHint(hint);
        field.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private static TextView note(Context themed, String text) {
        TextView note = new TextView(themed);
        // The id a dialog's message has, so it's painted as one.
        note.setId(android.R.id.message);
        note.setText(text);
        note.setPadding(0, Dim.dp(12), 0, 0);
        return note;
    }

    private static RadioButton choice(Context themed, String text, int id) {
        RadioButton choice = new RadioButton(themed);
        choice.setId(id);
        choice.setText(text);
        choice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        choice.setMinimumHeight(Dim.dp(48));
        choice.setLayoutParams(new RadioGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return choice;
    }

    // ---------------------------------------------------------------- the answer

    /** Starts [requests] under [name], empty for the usual one, in [folder], null for the usual one. */
    private static void answer(Context application, List<Request> requests, String name, @Nullable String folder) {
        MediaSave.info(() -> "asked before a save: " + (name.isEmpty() ? "the usual name" : "a typed name") + ", "
                + (folder == null ? "the usual folder" : "a picked folder"));
        int number = 0;
        for (Request request : new ArrayList<>(requests)) {
            List<PostDetails> chosen = new ArrayList<>();
            for (PostDetails details : request.details) {
                number++;
                chosen.add(details == null || name.isEmpty() && folder == null ? details
                        : details.chosen(name.isEmpty() ? null : request.pages ? name + "_" + number : name, folder));
            }
            run(application, request, chosen);
        }
    }

    private static void run(Context application, Request request, List<PostDetails> details) {
        boolean started = false;
        try {
            started = request.go.test(details);
        } catch (Throwable failure) {
            MediaSave.failure(() -> "the save could not start after asking", failure);
        }
        // Whoever asked has moved on, so a save that can't start says so itself.
        if (!started) Feedback.show(application, L10n.t(application, "Download failed"), true);
    }

    /** The first of [details] that's known, for a post with a page that saves nothing. */
    private static PostDetails first(List<PostDetails> details) {
        for (PostDetails known : details) if (known != null) return known;
        return PostDetails.NONE;
    }

    /**
     * The name the box starts with. One photo or video starts with the name it would get anyway. A
     * song is its artist and title, and a post's pages or a reel's sound the account and when it went up.
     */
    static String suggested(Kind kind, boolean pages, PostDetails details, Date now) {
        if (!pages && kind != Kind.AUDIO) return MediaStoreWriter.usualName(kind == Kind.VIDEO, details, now);
        String byPost = FileNameTemplate.postName(now, pages ? details.onPage(0) : details, false);
        if (byPost != null) return byPost;
        if (details.hasOwner()) return details.owner;
        return (pages ? "IG_" : MediaStoreWriter.AUDIO_PREFIX) + FileNameTemplate.stamp(now);
    }

    /** Where a save of [details] goes without the box, as its message would call it. */
    private static String usualFolder(Context application, PostDetails details) {
        Uri tree = SaveTree.usable(application);
        if (tree == null) return SaveFolder.leaf(details);
        String path = SaveFolder.treePath(details);
        return SaveTree.label(application, tree) + (path.isEmpty() ? "" : "/" + path);
    }

    // ---------------------------------------------------------------- the folders picked before

    /** The folders picked before for [kind], the last one first. Sounds go elsewhere, so they have their own. */
    static List<String> folders(Context application, Kind kind) {
        List<String> folders = new ArrayList<>();
        for (String line : store(application).getString(key(kind), "").split("\n")) {
            // Cleaned again where it's read, like the folder setting.
            String folder = SaveFolder.cleanName(line);
            if (!folder.isEmpty() && !folders.contains(folder) && folders.size() < MAX_FOLDERS) folders.add(folder);
        }
        return folders;
    }

    private static void remember(Context application, Kind kind, String folder) {
        List<String> folders = folders(application, kind);
        folders.remove(folder);
        folders.add(0, folder);
        while (folders.size() > MAX_FOLDERS) folders.remove(folders.size() - 1);
        store(application).edit().putString(key(kind), String.join("\n", folders)).apply();
    }

    private static String key(Kind kind) {
        return kind == Kind.AUDIO ? SOUNDS : PICTURES;
    }

    private static SharedPreferences store(Context application) {
        return application.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    /** The box on show, for a test, or null. */
    @Nullable
    static AlertDialog boxForTests() {
        return open == null ? null : open.dialog;
    }

    static void forgetForTests(Context application) {
        if (open != null && open.dialog != null) open.dialog.dismiss();
        open = null;
        heldUntil = 0;
        store(application).edit().clear().commit();
    }
}
