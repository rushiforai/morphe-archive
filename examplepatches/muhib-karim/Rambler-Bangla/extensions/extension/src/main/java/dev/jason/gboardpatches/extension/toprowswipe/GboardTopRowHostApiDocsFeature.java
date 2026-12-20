package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardTopRowHostApiDocsFeature implements GboardPatchesSettingsContract.Feature {
    static final String CATEGORY_ALL = "all", CATEGORY_IO = "io", CATEGORY_HTTP = "http";
    static final String CATEGORY_CLIPBOARD = "clipboard", CATEGORY_CURSOR = "cursor", CATEGORY_STORAGE = "storage", CATEGORY_UTILS = "utils";

    private final GboardTopRowSwipeStrings entryStrings;

    public GboardTopRowHostApiDocsFeature() { this(null); }
    public GboardTopRowHostApiDocsFeature(Context context) { this.entryStrings = GboardTopRowSwipeStrings.from(context); }

    @Override public String getEntryTitle() { return entryStrings.javaScriptGuideHttpTitle; }
    @Override public String getEntrySummary() { return entryStrings.javaScriptGuideHttpSummary; }
    @Override public boolean isAvailable(Context c) {
        return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context c = host != null ? host.getContext() : null;
        GboardTopRowSwipeStrings st = GboardTopRowSwipeStrings.from(c);
        if (c == null) return GboardTopRowSwipeScreenBuilder.buildErrorScreen(st);
        List<ApiDocEntry> all = buildCatalog(st);
        List<GboardInteractiveCardsUi.FilterTab> cats = Arrays.asList(
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_ALL, st.hostApiCatAll),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_IO, st.hostApiCatIo),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_HTTP, st.hostApiCatHttp),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_CLIPBOARD, st.hostApiCatClipboard),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_CURSOR, st.hostApiCatCursor),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_STORAGE, st.hostApiCatStorage),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_UTILS, st.examplesCatUtils));
        View view = GboardTopRowUi.buildInteractiveFilterView(c, st.hostApiSearchHint, CATEGORY_ALL, cats, (ctx, box, cnt, cat, q) -> {
            List<ApiDocEntry> vis = filterCatalog(all, cat, q);
            cnt.setText(st.hostApiCountLabel(vis.size()));
            renderApiCards(ctx, box, vis, st, GboardInteractiveCardsUi.Palette.from(ctx));
        });
        return GboardTopRowUi.buildFullBleedScreen(st.javaScriptGuideHttpTitle, st.headerBadge, st.hostApiDocsHeaderSummary, view);
    }

    static List<ApiDocEntry> buildCatalog(GboardTopRowSwipeStrings strings) {
        GboardTopRowSwipeStrings s = strings != null ? strings : GboardTopRowSwipeStrings.from(null);
        List<ApiDocEntry> l = new ArrayList<>();
        l.add(e(CATEGORY_IO, "input", "string", s.hostApiDescInput, s.hostApiNoteInput, "const text = input.trim();\nreturn text ? text.toUpperCase() : \"\";"));
        l.add(e(CATEGORY_IO, "commitText(text)", "boolean", s.hostApiDescCommitText, s.hostApiNoteCommitText, "commitText(\"Hello \");\ncommitText(\"World!\");"));
        l.add(e(CATEGORY_IO, "showToast(message)", "boolean", s.hostApiDescShowToast, s.hostApiNoteShowToast, "setClipboard(input.toUpperCase());\nshowToast(\"Copied \" + input.length + \" chars\");\nreturn null;"));
        l.add(e(CATEGORY_IO, "getEditorInfo()", "object", s.hostApiDescGetEditorInfo, s.hostApiNoteGetEditorInfo, "const info = getEditorInfo();\nif (info.isPassword) return null;\nreturn info.packageName;"));
        l.add(e(CATEGORY_IO, "performEditorAction(actionId?)", "boolean", s.hostApiDescPerformEditorAction, s.hostApiNotePerformEditorAction, "commitText(\"On my way!\");\nperformEditorAction();\nreturn null;"));
        l.add(e(CATEGORY_IO, "openUrl(url)", "boolean", s.hostApiDescOpenUrl, s.hostApiNoteOpenUrl, "const q = encodeURIComponent(input.trim());\nif (q) openUrl(\"https://www.google.com/search?q=\" + q);\nreturn null;"));
        l.add(e(CATEGORY_IO, "showSingleChoice(title, options, defaultIndex?)", "string | null",
                "Show a single-choice radio pop-up over the keyboard and return the chosen option (or null if cancelled).",
                "Supports multi-step sequential chaining; optional defaultIndex pre-highlights a choice.",
                "const tone = showSingleChoice(\"Choose tone\", [\"Formal\", \"Friendly\", \"Concise\"], 0);\nif (!tone) return null;\nreturn \"Rewrite in a \" + tone + \" tone: \" + input;"));
        l.add(e(CATEGORY_IO, "showMultiChoice(title, options, defaultSelected?)", "string[] | null",
                "Show a multi-choice checkbox pop-up over the keyboard and return an array of checked options (or null if cancelled).",
                "Optional defaultSelected accepts an array of indices or option labels; returns [] if confirmed with none checked.",
                "const extras = showMultiChoice(\"Include extras\", [\"Key definitions\", \"Examples\", \"5 Q&As\"]);\nif (!extras) return null;\nreturn extras.length ? \"Include: \" + extras.join(\", \") : \"\";"));
        l.add(e(CATEGORY_HTTP, "httpGet(url)", "string", s.hostApiDescHttpGet, s.hostApiNoteHttpCommon, "const data = JSON.parse(httpGet(\"https://api.ipify.org?format=json\"));\nreturn data.ip || \"\";"));
        l.add(e(CATEGORY_HTTP, "httpPost(url, body)", "string", s.hostApiDescHttpPost, s.hostApiNoteHttpCommon, "const res = httpPost(\"https://httpbin.org/post\", JSON.stringify({ q: input }));\nreturn res;"));
        l.add(e(CATEGORY_HTTP, "httpRequest(options)", "string", s.hostApiDescHttpRequest, s.hostApiNoteHttpRequest, "const res = httpRequest({\n  method: \"POST\",\n  url: \"https://api.example.com/v1/run\",\n  headers: { \"Content-Type\": \"application/json\" },\n  body: JSON.stringify({ text: input })\n});\nreturn res;"));
        l.add(e(CATEGORY_HTTP, "httpFetch(options)", "object", s.hostApiDescHttpFetch, s.hostApiNoteHttpFetch, "const res = httpFetch({ method: \"GET\", url: \"https://httpbin.org/status/200\" });\nshowToast(\"HTTP \" + res.status);\nreturn res.ok ? res.body : null;"));
        l.add(e(CATEGORY_CLIPBOARD, "getClipboard()", "string", s.hostApiDescGetClipboard, s.hostApiNoteClipboard, "const clip = getClipboard();\nreturn clip ? clip.trim() : \"\";"));
        l.add(e(CATEGORY_CLIPBOARD, "setClipboard(text)", "boolean", s.hostApiDescSetClipboard, s.hostApiNoteClipboard, "setClipboard(input.toUpperCase());\nreturn null;"));
        l.add(e(CATEGORY_CURSOR, "getTextBeforeCursor(n)", "string", s.hostApiDescTextBefore, s.hostApiNoteCursorRange, "const prev = getTextBeforeCursor(20);\nreturn prev.endsWith(\" \") ? \"—\" : \" —\";"));
        l.add(e(CATEGORY_CURSOR, "getTextAfterCursor(n)", "string", s.hostApiDescTextAfter, s.hostApiNoteCursorRange, "const next = getTextAfterCursor(10);\nreturn next;"));
        l.add(e(CATEGORY_CURSOR, "deleteBeforeCursor(n)", "boolean", s.hostApiDescDeleteBefore, s.hostApiNoteCursorRange, "const prev = getTextBeforeCursor(3);\nif (prev === \"btw\") {\n  deleteBeforeCursor(3);\n  return \"by the way\";\n}"));
        l.add(e(CATEGORY_CURSOR, "deleteAfterCursor(n)", "boolean", s.hostApiDescDeleteAfter, s.hostApiNoteCursorRange, "deleteAfterCursor(1);"));
        l.add(e(CATEGORY_CURSOR, "moveCursor(offset)", "boolean", s.hostApiDescMoveCursor, s.hostApiNoteMoveCursor, "commitText(\"()\");\nmoveCursor(-1);"));
        l.add(e(CATEGORY_CURSOR, "getAllText()", "string", s.hostApiDescGetAllText, s.hostApiNoteAllText, "const all = getAllText();\nshowToast(all.length + \" chars\");\nreturn null;"));
        l.add(e(CATEGORY_CURSOR, "replaceAllText(text)", "boolean", s.hostApiDescReplaceAllText, s.hostApiNoteAllText, "const all = getAllText().trim();\nreplaceAllText(all.toUpperCase());\nreturn null;"));
        l.add(e(CATEGORY_CURSOR, "selectAll()", "boolean", s.hostApiDescSelectAll, "", "selectAll();\nreturn null;"));
        l.add(e(CATEGORY_STORAGE, "storage.get(key)", "string | null", s.hostApiDescStorageGet, s.hostApiNoteStorage, "const count = Number(storage.get(\"count\") || \"0\") + 1;\nstorage.set(\"count\", String(count));\nreturn \"#\" + count;"));
        l.add(e(CATEGORY_STORAGE, "storage.set(key, value)", "void", s.hostApiDescStorageSet, s.hostApiNoteStorage, "storage.set(\"signature\", \"Best regards,\");"));
        l.add(e(CATEGORY_STORAGE, "storage.remove(key)", "boolean", s.hostApiDescStorageRemove, s.hostApiNoteStorage, "storage.remove(\"temp_key\");"));
        l.add(e(CATEGORY_STORAGE, "storage.clear()", "void", s.hostApiDescStorageClear, s.hostApiNoteStorage, "storage.clear();"));
        l.add(e(CATEGORY_STORAGE, "storage.keys()", "string[]", s.hostApiDescStorageKeys, s.hostApiNoteStorage, "return storage.keys().join(\", \");"));
        l.add(e(CATEGORY_STORAGE, "storage.info()", "object", s.hostApiDescStorageInfo, s.hostApiNoteStorage, "const info = storage.info();\nreturn info.count + \" keys (\" + info.usedBytes + \"/\" + info.limitBytes + \" B)\";"));
        l.add(e(CATEGORY_UTILS, "formatDate(ms?, pattern?, tz?)", "string", s.hostApiDescFormatDate, s.hostApiNoteFormatDate, "return formatDate(\"yyyy-MM-dd HH:mm\", \"Europe/London\");"));
        l.add(e(CATEGORY_UTILS, "base64Encode(text)", "string", s.hostApiDescBase64Encode, s.hostApiNoteEncoding, "return base64Encode(input || \"hello\");"));
        l.add(e(CATEGORY_UTILS, "base64Decode(encoded)", "string", s.hostApiDescBase64Decode, s.hostApiNoteEncoding, "return base64Decode(input);"));
        l.add(e(CATEGORY_UTILS, "sha256(text)", "string", s.hostApiDescSha256, s.hostApiNoteHash, "return sha256(input || \"hello\");"));
        l.add(e(CATEGORY_UTILS, "md5(text)", "string", s.hostApiDescMd5, s.hostApiNoteHash, "return md5(input || \"hello\");"));
        l.add(e(CATEGORY_UTILS, "uuid()", "string", s.hostApiDescUuid, "", "return uuid();"));
        return Collections.unmodifiableList(l);
    }

    private static ApiDocEntry e(String cat, String sig, String ret, String desc, String notes, String snip) {
        return new ApiDocEntry(cat, sig, ret, desc, notes, snip);
    }

    static List<ApiDocEntry> filterCatalog(List<ApiDocEntry> entries, String category, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        String cat = category != null ? category : CATEGORY_ALL;
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<ApiDocEntry> out = new ArrayList<>();
        for (ApiDocEntry entry : entries) {
            if ((CATEGORY_ALL.equals(cat) || cat.equals(entry.category)) && (q.isEmpty() || entry.matches(q))) out.add(entry);
        }
        return out;
    }

    private static void renderApiCards(Context c, LinearLayout container, List<ApiDocEntry> entries,
            GboardTopRowSwipeStrings st, GboardInteractiveCardsUi.Palette pal) {
        container.removeAllViews();
        if (entries.isEmpty()) {
            container.addView(GboardInteractiveCardsUi.buildEmptyState(c, st.hostApiNoMatches, pal),
                    GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            container.addView(buildApiCard(c, entries.get(i), st, pal),
                    GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, i > 0 ? GboardTopRowUi.dp(c, 10) : 0));
        }
    }

    private static LinearLayout buildApiCard(Context c, ApiDocEntry entry, GboardTopRowSwipeStrings st, GboardInteractiveCardsUi.Palette pal) {
        LinearLayout card = GboardInteractiveCardsUi.buildCard(c, pal);
        GboardTopRowUi.addCardHeader(c, card, entry.signature, Typeface.create(Typeface.MONOSPACE, Typeface.BOLD),
                13.5f, pal.accent, true, "\u2192 " + entry.returnType, true, pal);
        card.addView(GboardTopRowUi.textView(c, entry.description, 13.5f, pal.primaryText, null, 1.18f),
                GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 8)));
        if (!TextUtils.isEmpty(entry.notes)) {
            card.addView(GboardTopRowUi.textView(c, entry.notes, 12f, pal.secondaryText, null, 1.15f),
                    GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 4)));
        }
        card.addView(GboardInteractiveCardsUi.buildCodeBlock(c, entry.snippet, pal, null),
                GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 10)));

        LinearLayout footer = new LinearLayout(c);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView copyPill = GboardInteractiveCardsUi.buildActionPill(c, st.hostApiCopySnippet, true, pal);
        copyPill.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowHostApiDocsFeature setOnClickListener", view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            GboardInteractiveCardsUi.copyToClipboard(c, entry.signature, entry.snippet,
                    String.format(st.javaScriptGuideExamplesCopiedFormat, entry.signature), st.javaScriptGuideExamplesClipboardUnavailable);
        }));
        footer.addView(copyPill, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(footer, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 10)));
        return card;
    }

    static final class ApiDocEntry {
        final String category, signature, returnType, description, notes, snippet;

        ApiDocEntry(String category, String signature, String returnType, String description, String notes, String snippet) {
            this.category = category; this.signature = signature; this.returnType = returnType;
            this.description = description != null ? description : "";
            this.notes = notes != null ? notes : "";
            this.snippet = snippet != null ? snippet : "";
        }

        boolean matches(String q) {
            return signature.toLowerCase(Locale.ROOT).contains(q) || description.toLowerCase(Locale.ROOT).contains(q)
                    || notes.toLowerCase(Locale.ROOT).contains(q) || category.toLowerCase(Locale.ROOT).contains(q);
        }
    }
}
