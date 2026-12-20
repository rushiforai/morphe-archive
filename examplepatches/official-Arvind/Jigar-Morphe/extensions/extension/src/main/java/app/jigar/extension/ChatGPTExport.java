/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Saves a ChatGPT chat as a Markdown file in Downloads/ChatGPT. ChatGPT keeps every chat that was opened on this
 * phone in its own database (files/sessions/.../databases/*_conversations.db): one row per chat and the messages as
 * JSON. The export reads that copy, follows the chat's current branch from the last message back to the first, and
 * keeps what the chat screen shows: your messages and ChatGPT's answers, without tool calls, search results,
 * thinking summaries or hidden system text.
 */
public final class ChatGPTExport {
    private ChatGPTExport() {
    }

    /** One chat that can be exported. */
    static final class Chat {
        final String id;
        final String title;
        final String modified;

        Chat(String id, String title, String modified) {
            this.id = id;
            this.title = title;
            this.modified = modified;
        }
    }

    // ---------------------------------------------------------------- The chat's ⋮ menu

    private static final String ICON_FILE =
            "composeResources/com.openai.kmp.platform.design.resources/drawable/ds_arrow_down_line_horizontal_regular_24.xml";
    private static Object menuIcon;

    /**
     * Called by the chat's ⋮ menu builder before its own items, so "Export as Markdown" is the first item.
     * {@code builder} is the menu being filled; {@code source} is the menu's own data (skipped in its one-item
     * confirmation mode).
     */
    public static void menu(Object source, Object builder) {
        try {
            ClassLoader loader = builder.getClass().getClassLoader();
            try {
                java.lang.reflect.Field mode = source.getClass().getDeclaredField("a");
                java.lang.reflect.Field id = source.getClass().getDeclaredField("b");
                mode.setAccessible(true);
                id.setAccessible(true);
                if (mode.getBoolean(source) && id.get(source) != null) return;
            } catch (NoSuchFieldException ignored) {
                // Different build: just add the item.
            }
            Context context = currentActivity();
            if (context == null) return;
            int label = context.getResources().getIdentifier("jigar_export_md", "string", context.getPackageName());
            if (label == 0) return;

            java.lang.reflect.Method add = null;
            for (java.lang.reflect.Method m : ChatGPTNames.cls("menuItem", true, loader).getDeclaredMethods()) {
                if (m.getName().equals(ChatGPTNames.get("menuItemMethod")) && m.getParameterTypes().length == 12
                        && m.getParameterTypes()[0].isInstance(builder) && m.getParameterTypes()[1] == int.class) {
                    add = m;
                }
            }
            if (add == null) throw new IllegalStateException("menu item builder not found");
            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0", true, loader);
            Object click = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[] {function0}, (proxy, method, args) -> {
                if (method.getName().equals("invoke")) {
                    Activity activity = currentActivity();
                    if (activity != null) exportCurrent(activity);
                    return unit(loader);
                }
                return defaultObjectMethod(proxy, method, args);
            });
            add.setAccessible(true);
            add.invoke(null, builder, label, click, false, false, false, false, false, menuIcon(loader), 0, null, 1788);
        } catch (Throwable t) {
            JigarLog.note("ChatGPT export menu: " + t);
        }
    }

    /** The menu item's icon: ChatGPT's own download arrow, drawn the way its other menu icons are. */
    private static Object menuIcon(ClassLoader loader) throws Exception {
        if (menuIcon != null) return menuIcon;
        final Object icon = ChatGPTExtras.icon(loader, "drawable:ds_arrow_down_line_horizontal_regular_24", ICON_FILE);
        java.lang.reflect.Method draw = null;
        Class<?> iconType = ChatGPTNames.cls("icon", true, loader);
        for (java.lang.reflect.Method m : ChatGPTNames.cls("iconDraw", true, loader).getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals(ChatGPTNames.get("iconDrawMethod")) && p.length == 7 && p[1] == iconType && p[3] == long.class) draw = m;
        }
        if (draw == null) throw new IllegalStateException("icon painter not found");
        draw.setAccessible(true);
        final java.lang.reflect.Method paint = draw;
        java.lang.reflect.Field empty = ChatGPTNames.cls("modifier", true, loader).getDeclaredField(ChatGPTNames.get("modifierField"));
        empty.setAccessible(true);
        final Object modifier = empty.get(null);
        Class<?> function3 = Class.forName("kotlin.jvm.functions.Function3", true, loader);
        Object content = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[] {function3}, (proxy, method, args) -> {
            if (method.getName().equals("invoke")) {
                int flags = (Integer) args[2];
                paint.invoke(null, args[0], icon, modifier, 0L, args[1], 56 | (flags & 14), 6);
                return unit(loader);
            }
            return defaultObjectMethod(proxy, method, args);
        });
        Class<?> holder = ChatGPTNames.cls("composable", true, loader);
        java.lang.reflect.Constructor<?> make = null;
        for (java.lang.reflect.Constructor<?> c : holder.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 3 && p[0] == int.class && p[2] == boolean.class) make = c;
        }
        if (make == null) throw new IllegalStateException("composable holder not found");
        make.setAccessible(true);
        menuIcon = make.newInstance(0x10C1E5D, content, false);
        return menuIcon;
    }

    private static Object unit(ClassLoader loader) {
        try {
            java.lang.reflect.Field f = ChatGPTNames.cls("unit", true, loader).getDeclaredField(ChatGPTNames.get("unitField"));
            f.setAccessible(true);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object defaultObjectMethod(Object proxy, java.lang.reflect.Method method, Object[] args) {
        switch (method.getName()) {
            case "hashCode": return System.identityHashCode(proxy);
            case "equals": return proxy == args[0];
            case "toString": return "JigarExport";
            default: return null;
        }
    }

    /** The resumed activity, read from the app's ActivityThread. */
    static Activity currentActivity() {
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Object current = thread.getMethod("currentActivityThread").invoke(null);
            java.lang.reflect.Field activities = thread.getDeclaredField("mActivities");
            activities.setAccessible(true);
            for (Object record : ((Map<?, ?>) activities.get(current)).values()) {
                java.lang.reflect.Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                java.lang.reflect.Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                return (Activity) activity.get(record);
            }
        } catch (Throwable t) {
            JigarLog.note("ChatGPT export activity: " + t);
        }
        return null;
    }

    /** The chat open on screen, as ChatGPT records it when a chat is viewed. */
    static String openChatId(Context context) {
        File[] users = new File(context.getFilesDir(), "sessions").listFiles();
        File best = null;
        if (users != null) {
            for (File user : users) {
                File[] workspaces = user.listFiles();
                if (workspaces == null) continue;
                for (File workspace : workspaces) {
                    File[] prefs = new File(workspace, "preferences").listFiles();
                    if (prefs == null) continue;
                    for (File f : prefs) {
                        if (f.getName().endsWith("_last_viewed_conversation.json")
                                && (best == null || f.lastModified() > best.lastModified())) best = f;
                    }
                }
            }
        }
        if (best == null) return null;
        try {
            String json = new String(java.nio.file.Files.readAllBytes(best.toPath()), StandardCharsets.UTF_8);
            JSONObject ref = new JSONObject(json).getJSONObject("d").getJSONObject("conversation_reference");
            return ref.optString("conversation_id", null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The ⋮ menu's action: save the open chat. */
    static void exportCurrent(Activity activity) {
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Chat chat = null;
            try {
                String id = openChatId(activity);
                if (id != null) {
                    try (SQLiteDatabase db = open(activity);
                         Cursor c = db.rawQuery("SELECT conversation FROM DBConversation WHERE id = ? AND id IN "
                                 + "(SELECT conversationId FROM DBMessage)", new String[] {id})) {
                        if (c.moveToFirst()) {
                            JSONObject conv = new JSONObject(c.getString(0));
                            String title = conv.optString("title", "").trim();
                            if (title.isEmpty() || "null".equals(title)) title = "Untitled chat";
                            chat = new Chat(id, title, day(conv.optString("modification_date", "")));
                        }
                    }
                }
            } catch (Throwable t) {
                JigarLog.note("ChatGPT export current: " + t);
            }
            final Chat found = chat;
            main.post(() -> {
                if (found == null) {
                    new AlertDialog.Builder(activity)
                            .setTitle("Export as Markdown")
                            .setMessage("This chat isn't kept on your phone. Temporary chats never are: tap Save this "
                                    + "chat in this menu first, reopen the chat, then export it.")
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                } else {
                    save(activity, found);
                }
            });
        }, "jigar-chatgpt-export").start();
    }

    // ---------------------------------------------------------------- Saving the chat

    private static void save(Activity activity, Chat chat) {
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            try {
                String markdown = markdown(activity, chat);
                String name = fileName(chat.title);
                Uri uri = write(activity, name, markdown);
                main.post(() -> {
                    toast(activity, "Saved to Downloads/ChatGPT/" + name);
                    if (!JigarSwitches.imo("chatgpt_exportshare", true)) return;
                    Intent send = new Intent(Intent.ACTION_SEND)
                            .setType("text/markdown")
                            .putExtra(Intent.EXTRA_STREAM, uri)
                            .putExtra(Intent.EXTRA_SUBJECT, chat.title)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        activity.startActivity(Intent.createChooser(send, "Share " + name)
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    } catch (Throwable ignored) {
                        // Nothing to share with: the file is saved anyway.
                    }
                });
            } catch (Throwable t) {
                JigarLog.note("ChatGPT export: " + t);
                main.post(() -> toast(activity, "Could not export this chat: " + t.getMessage()));
            }
        }, "jigar-chatgpt-export").start();
    }

    private static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }

    // ---------------------------------------------------------------- Reading ChatGPT's database

    /** The newest conversations database: one per signed-in account, under files/sessions. */
    static File database(Context context) {
        File best = null;
        File[] users = new File(context.getFilesDir(), "sessions").listFiles();
        if (users == null) return null;
        for (File user : users) {
            File[] workspaces = user.listFiles();
            if (workspaces == null) continue;
            for (File workspace : workspaces) {
                File[] dbs = new File(workspace, "databases").listFiles();
                if (dbs == null) continue;
                for (File db : dbs) {
                    if (db.getName().endsWith("_conversations.db")
                            && (best == null || db.lastModified() > best.lastModified())) {
                        best = db;
                    }
                }
            }
        }
        return best;
    }

    private static SQLiteDatabase open(Context context) {
        File file = database(context);
        if (file == null) throw new IllegalStateException("ChatGPT's chat database was not found");
        // Read only; ChatGPT keeps writing to it in the same app, which SQLite handles.
        return SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY);
    }

    /** The chat as Markdown: title, date, then each turn under "You" or "ChatGPT". */
    static String markdown(Context context, Chat chat) throws Exception {
        JSONObject conv;
        Map<String, JSONObject> messages = new HashMap<>();
        try (SQLiteDatabase db = open(context)) {
            try (Cursor c = db.rawQuery("SELECT conversation FROM DBConversation WHERE id = ?", new String[] {chat.id})) {
                if (!c.moveToFirst()) throw new IllegalStateException("chat not found");
                conv = new JSONObject(c.getString(0));
            }
            // A message can be split over several chunks; they join back in chunkIndex order.
            Map<String, ByteArrayOutputStream> parts = new HashMap<>();
            try (Cursor c = db.rawQuery("SELECT messageId, chunk FROM DBMessageChunk WHERE conversationId = ? "
                    + "ORDER BY messageId, chunkIndex", new String[] {chat.id})) {
                while (c.moveToNext()) {
                    ByteArrayOutputStream out = parts.get(c.getString(0));
                    if (out == null) parts.put(c.getString(0), out = new ByteArrayOutputStream());
                    byte[] chunk = c.getBlob(1);
                    out.write(chunk, 0, chunk.length);
                }
            }
            for (Map.Entry<String, ByteArrayOutputStream> e : parts.entrySet()) {
                try {
                    messages.put(e.getKey(), new JSONObject(new String(e.getValue().toByteArray(), StandardCharsets.UTF_8)));
                } catch (Throwable ignored) {
                    // A message ChatGPT is still writing: skipped.
                }
            }
        }
        List<String[]> turns = turns(conv, messages);
        if (turns.isEmpty()) throw new IllegalStateException("this chat has no messages on the phone yet");
        return render(chat.title, day(conv.optString("creation_date", "")), turns);
    }

    /** {role, text} for each message shown in the chat, first to last along the current branch. */
    static List<String[]> turns(JSONObject conv, Map<String, JSONObject> messages) {
        List<JSONObject> branch = new ArrayList<>();
        String node = conv.optString("current_leaf_node_id", null);
        int guard = 0;
        while (node != null && !node.isEmpty() && !"null".equals(node) && guard++ < 100000) {
            JSONObject m = messages.get(node);
            if (m == null) break;
            branch.add(m);
            node = m.isNull("parent_id") ? null : m.optString("parent_id", null);
        }
        Collections.reverse(branch);
        List<String[]> turns = new ArrayList<>();
        for (JSONObject m : branch) {
            String role = m.optString("role");
            if (!"User".equals(role) && !"Assistant".equals(role)) continue;
            if (!"all".equals(m.optString("recipient_name", "all"))) continue; // tool calls
            if (m.optBoolean("is_visually_hidden_in_conversation", false)) continue;
            String text = text(m.optJSONObject("content"));
            if (text == null) continue;
            text = clean(text);
            if (text.isEmpty()) continue;
            String who = "User".equals(role) ? "You" : "ChatGPT";
            // Several answer messages in one turn (text, then more text after a tool) read as one answer.
            String[] last = turns.isEmpty() ? null : turns.get(turns.size() - 1);
            if (last != null && last[0].equals(who) && who.equals("ChatGPT")) last[1] = last[1] + "\n\n" + text;
            else turns.add(new String[] {who, text});
        }
        return turns;
    }

    /** The visible text of a message: markdown as is; for mixed content its text parts and a note per image. */
    private static String text(JSONObject content) {
        if (content == null) return null;
        String type = content.optString("type");
        if ("markdown".equals(type) || "text".equals(type)) return content.optString("content", null);
        if ("multimodal".equals(type)) {
            JSONArray parts = content.optJSONArray("parts");
            if (parts == null) return null;
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                JSONObject p = parts.optJSONObject(i);
                if (p == null) continue;
                String t = p.optString("type");
                if ("markdown".equals(t) || "text".equals(t)) {
                    if (out.length() > 0) out.append("\n\n");
                    out.append(p.optString("content"));
                } else if (t.contains("image")) {
                    if (out.length() > 0) out.append("\n\n");
                    out.append("*(image)*");
                }
            }
            return out.toString();
        }
        return null; // thinking summaries, model context and other non-chat content
    }

    // ---------------------------------------------------------------- ChatGPT markup to plain Markdown

    private static final Pattern CODE_BLOCK =
            Pattern.compile("<CodeBlock\\b([^>]*)>\\n?(.*?)\\n?</CodeBlock>", Pattern.DOTALL);
    private static final Pattern LANGUAGE = Pattern.compile("language=\"([^\"]*)\"");
    private static final Pattern LINK = Pattern.compile("<Link\\b([^>]*?)/>");
    private static final Pattern URL = Pattern.compile("url=\"([^\"]*)\"");
    private static final Pattern TITLE_ATTR = Pattern.compile("title=\"([^\"]*)\"");
    private static final Pattern ENTITY = Pattern.compile("<Entity\\b[^>]*?value=\"([^\"]*)\"[^>]*/>");
    /** Widgets that only make sense on screen (buttons, choices): left out with what they contain. */
    private static final Pattern WIDGET =
            Pattern.compile("<(button|radio-group|select|input|form)\\b[^>]*?(/>|>.*?</\\1>)", Pattern.DOTALL);
    private static final Pattern EMPHASIS = Pattern.compile("<(title|badge)\\b[^>]*>(.*?)</\\1>", Pattern.DOTALL);
    /** Citations, memory marks and images that are looked up live: no text of their own. */
    private static final Pattern DROPPED = Pattern.compile("<(Cite|MemoryCite|AsyncImage|divider)\\b[^>]*/>");
    /** Layout tags around normal text: the tag goes, the text stays. */
    private static final Pattern LAYOUT =
            Pattern.compile("</?(WritingBlock|box|row|col|text|stack|grid|card|span)\\b[^>]*>");
    /** Private-use citation markers (\uE200cite\uE202turn0search0\uE201). */
    private static final Pattern MARKER = Pattern.compile("\uE200[^\uE201]*\uE201");

    /** Turns ChatGPT's own tags into plain Markdown that any Markdown app reads. */
    static String clean(String text) {
        // Code first, so nothing inside code is touched.
        List<String> code = new ArrayList<>();
        Matcher m = CODE_BLOCK.matcher(text);
        StringBuffer b = new StringBuffer();
        while (m.find()) {
            Matcher lang = LANGUAGE.matcher(m.group(1));
            String body = m.group(2);
            code.add("```" + (lang.find() ? lang.group(1) : "") + "\n" + dedent(body) + "\n```");
            m.appendReplacement(b, "\u0000CODE" + (code.size() - 1) + "\u0000");
        }
        m.appendTail(b);
        String s = b.toString();
        boolean layout = s.contains("<box") || s.contains("<row");

        s = WIDGET.matcher(s).replaceAll("");
        m = LINK.matcher(s);
        b = new StringBuffer();
        while (m.find()) {
            Matcher u = URL.matcher(m.group(1));
            Matcher t = TITLE_ATTR.matcher(m.group(1));
            String url = u.find() ? u.group(1) : "";
            String title = t.find() ? t.group(1) : url;
            m.appendReplacement(b, Matcher.quoteReplacement(url.isEmpty() ? title : "[" + title + "](" + url + ")"));
        }
        m.appendTail(b);
        s = b.toString();
        s = ENTITY.matcher(s).replaceAll("$1");
        s = EMPHASIS.matcher(s).replaceAll("**$2**");
        s = DROPPED.matcher(s).replaceAll("");
        s = LAYOUT.matcher(s).replaceAll("");
        s = MARKER.matcher(s).replaceAll("");
        s = s.replace("****", "");

        // Text that sat inside layout boxes is indented for the box, which Markdown would read as code.
        StringBuilder out = new StringBuilder();
        for (String line : s.split("\n", -1)) {
            if (layout) line = line.replaceAll("^\\s+(?![-*+] |\\d+\\. )", "").replaceAll("^\\s{4,}([-*+] |\\d+\\. )", "$1");
            out.append(line.replaceAll("\\s+$", "")).append('\n');
        }
        s = out.toString().replaceAll("\n{3,}", "\n\n").trim();
        for (int i = 0; i < code.size(); i++) s = s.replace("\u0000CODE" + i + "\u0000", code.get(i));
        return s;
    }

    private static String dedent(String body) {
        String[] lines = body.split("\n", -1);
        int min = Integer.MAX_VALUE;
        for (String l : lines) {
            if (l.trim().isEmpty()) continue;
            int n = 0;
            while (n < l.length() && l.charAt(n) == ' ') n++;
            min = Math.min(min, n);
        }
        if (min == Integer.MAX_VALUE || min == 0) return body;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            out.append(lines[i].length() >= min ? lines[i].substring(min) : lines[i].trim());
            if (i < lines.length - 1) out.append('\n');
        }
        return out.toString();
    }

    static String render(String title, String date, List<String[]> turns) {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(title).append("\n\n");
        md.append("*Exported from ChatGPT").append(date.isEmpty() ? "" : " · started " + date).append("*\n");
        for (String[] turn : turns) {
            md.append("\n---\n\n### ").append(turn[0]).append("\n\n").append(turn[1]).append('\n');
        }
        return md.toString();
    }

    // ---------------------------------------------------------------- Saving

    static String fileName(String title) {
        String base = title.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").replaceAll("\\s+", " ").trim();
        if (base.length() > 80) base = base.substring(0, 80).trim();
        if (base.isEmpty()) base = "ChatGPT chat";
        return base + " " + new SimpleDateFormat("yyyy-MM-dd HHmm", Locale.US).format(new Date()) + ".md";
    }

    private static Uri write(Context context, String name, String markdown) throws Exception {
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/markdown");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ChatGPT");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IllegalStateException("Downloads refused the file");
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) throw new IllegalStateException("could not open the file");
            out.write(markdown.getBytes(StandardCharsets.UTF_8));
        }
        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(uri, values, null, null);
        return uri;
    }

    /** "2026-11-28T04:31:36.901Z" as a local "28 Nov 2026"; empty when it can't be read. */
    static String day(String iso) {
        if (iso == null || iso.length() < 19) return "";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            in.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = in.parse(iso.substring(0, 19));
            return new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(d);
        } catch (Throwable t) {
            return "";
        }
    }
}
