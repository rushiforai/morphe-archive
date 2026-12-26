/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * #21: Tumblr's API takes at most 20 new files in one request, while a post may hold 30 images.
 * Measured on 47.4.1.100 (2026-12-08): a new post with 21 images answered 400 ("Something broke. Try
 * again." in the app), one with 20 answered 201, and an edit adding 10 more to that 20-image draft
 * answered 200. The app sends every image of a save in one multipart request, so a save with more than
 * 20 goes up in turns: a new post's first 20 as a draft, an edit's first 20 in that edit, and each next
 * batch in an edit that hands back the images already uploaded the way Tumblr stored them. The last
 * request is the post as the app wrote it, state and layout included.
 *
 * This class decides what each request carries and reads Tumblr's answers. {@link UploadSplitter} sends
 * them. Nothing here touches OkHttp, so it's tested on its own. Strip photo location
 * ({@link app.hushtumblr.extension.tumblr.privacy.PhotoMetadata}) finds a save and reads its photos
 * with the same public helpers.
 */
public final class UploadSplit {
    /** The most new files Tumblr's API takes in one request. */
    static final int MOST_NEW_FILES = 20;

    private final JSONObject post;
    /** The content blocks that carry new files, by index, in batches of at most 20 files. */
    private final List<List<Integer>> batches;
    /** The files each batch's blocks carry, by part name. */
    private final List<Set<String>> files;
    /** Blocks Tumblr has stored, by content index, as it handed them back. */
    private final Map<Integer, JSONObject> stored = new HashMap<>();

    private UploadSplit(JSONObject post, List<List<Integer>> batches, List<Set<String>> files) {
        this.post = post;
        this.batches = batches;
        this.files = files;
    }

    /**
     * The split for a save whose JSON part is [json] and whose file parts are named [parts], or null
     * when it needs none or can't be split safely: then the app's own request goes as it is. Every file
     * has to be named by exactly one content block, since that block is what carries it.
     */
    static UploadSplit of(String json, Collection<String> parts) throws JSONException {
        if (parts.size() <= MOST_NEW_FILES) return null;
        JSONObject post = new JSONObject(json);
        // A reblog's parent fields belong to its first request only; leave those as the app sends them.
        if (post.has("parent_post_id") || post.has("reblog_key")) return null;
        JSONArray content = post.optJSONArray("content");
        if (content == null) return null;
        Set<String> wanted = new HashSet<>(parts);
        Set<String> named = new HashSet<>();
        List<List<Integer>> batches = new ArrayList<>();
        List<Set<String>> files = new ArrayList<>();
        List<Integer> batch = new ArrayList<>();
        Set<String> carried = new LinkedHashSet<>();
        for (int at = 0; at < content.length(); at++) {
            Set<String> own = new LinkedHashSet<>();
            identifiers(content.opt(at), wanted, own);
            if (own.isEmpty()) continue;
            for (String name : own) if (!named.add(name)) return null;
            if (own.size() > MOST_NEW_FILES) return null;
            if (carried.size() + own.size() > MOST_NEW_FILES) {
                batches.add(batch);
                files.add(carried);
                batch = new ArrayList<>();
                carried = new LinkedHashSet<>();
            }
            batch.add(at);
            carried.addAll(own);
        }
        if (!batch.isEmpty()) {
            batches.add(batch);
            files.add(carried);
        }
        if (!named.equals(wanted) || batches.size() < 2) return null;
        return new UploadSplit(post, batches, files);
    }

    /** Every "identifier" under [node] that names one of [parts], in the order they appear. */
    private static void identifiers(Object node, Set<String> parts, Set<String> into) {
        if (node instanceof JSONObject) {
            JSONObject object = (JSONObject) node;
            Object id = object.opt("identifier");
            if (id instanceof String && parts.contains(id)) into.add((String) id);
            for (Iterator<String> keys = object.keys(); keys.hasNext(); ) identifiers(object.opt(keys.next()), parts, into);
        } else if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int at = 0; at < array.length(); at++) identifiers(array.opt(at), parts, into);
        }
    }

    /** How many requests the save goes up in. */
    int steps() {
        return batches.size();
    }

    /** The file parts request [step] carries. */
    Set<String> files(int step) {
        return files.get(step);
    }

    /** The content indices request [step] sends, in order: everything but the files still to come. */
    private List<Integer> sent(int step) {
        Set<Integer> later = new HashSet<>();
        for (int next = step + 1; next < batches.size(); next++) later.addAll(batches.get(next));
        List<Integer> sent = new ArrayList<>();
        int count = post.optJSONArray("content").length();
        for (int at = 0; at < count; at++) if (!later.contains(at)) sent.add(at);
        return sent;
    }

    /**
     * The JSON part of request [step]. A new post's earlier requests save a draft, so nothing shows
     * before every image is in. The last request is the app's own JSON with the images uploaded so far
     * swapped for what Tumblr stored.
     */
    JSONObject request(int step, boolean newPost) throws JSONException {
        JSONObject out = new JSONObject(post.toString());
        JSONArray content = post.getJSONArray("content");
        List<Integer> sent = sent(step);
        JSONArray blocks = new JSONArray();
        for (int at : sent) blocks.put(stored.containsKey(at) ? stored.get(at) : content.get(at));
        out.put("content", blocks);
        if (step < batches.size() - 1) {
            JSONArray layout = post.optJSONArray("layout");
            if (layout != null) out.put("layout", layout(layout, sent));
            if (newPost) {
                out.put("state", "draft");
                out.remove("publish_on");
            }
        }
        // Only the new files another turn carries leave the media map: an entry for media the post
        // already had names no file part, and goes in every turn.
        JSONObject media = post.optJSONObject("media");
        if (media != null) {
            Set<String> elsewhere = new HashSet<>();
            for (int other = 0; other < files.size(); other++) if (other != step) elsewhere.addAll(files.get(other));
            JSONObject carried = new JSONObject();
            for (Iterator<String> keys = media.keys(); keys.hasNext(); ) {
                String key = keys.next();
                if (!elsewhere.contains(key)) carried.put(key, media.get(key));
            }
            out.put("media", carried);
        }
        return out;
    }

    /**
     * [layout] for a request that sends only the blocks [sent]: each row keeps the blocks sent, by
     * their new place, a row left empty goes, and "Keep reading" moves to the last block sent before
     * it. A kind of layout this doesn't know waits for the last request, which sends the post's own.
     */
    static JSONArray layout(JSONArray layout, List<Integer> sent) throws JSONException {
        Map<Integer, Integer> place = new HashMap<>();
        for (int k = 0; k < sent.size(); k++) place.put(sent.get(k), k);
        JSONArray out = new JSONArray();
        for (int k = 0; k < layout.length(); k++) {
            JSONObject item = layout.optJSONObject(k);
            if (item == null) continue;
            String type = item.optString("type");
            JSONObject copy = new JSONObject(item.toString());
            if ("rows".equals(type)) {
                JSONArray display = item.optJSONArray("display");
                JSONArray rows = new JSONArray();
                if (display != null) for (int r = 0; r < display.length(); r++) {
                    JSONObject row = display.optJSONObject(r);
                    if (row == null) continue;
                    JSONArray kept = placed(row.optJSONArray("blocks"), place);
                    if (kept.length() == 0) continue;
                    JSONObject moved = new JSONObject(row.toString());
                    moved.put("blocks", kept);
                    rows.put(moved);
                }
                if (rows.length() == 0) continue;
                copy.put("display", rows);
                if (item.has("truncate_after")) {
                    int cut = item.optInt("truncate_after", -1);
                    int moved = -1;
                    for (int at : sent) if (at <= cut) moved = place.get(at);
                    if (moved >= 0) copy.put("truncate_after", moved);
                    else copy.remove("truncate_after");
                }
                out.put(copy);
            } else if ("ask".equals(type)) {
                JSONArray kept = placed(item.optJSONArray("blocks"), place);
                if (kept.length() == 0) continue;
                copy.put("blocks", kept);
                out.put(copy);
            }
        }
        return out;
    }

    private static JSONArray placed(JSONArray blocks, Map<Integer, Integer> place) {
        JSONArray out = new JSONArray();
        if (blocks == null) return out;
        for (int k = 0; k < blocks.length(); k++) {
            Integer moved = place.get(blocks.optInt(k, -1));
            if (moved != null) out.put(moved);
        }
        return out;
    }

    /**
     * Takes what Tumblr stored for request [step] from [fetched], the post as Tumblr hands it back:
     * the block in each place of the content sent. False when the content doesn't line up with what
     * was sent, block for block and kind for kind.
     */
    boolean took(int step, String fetched) throws JSONException {
        JSONArray got = storedContent(new JSONObject(fetched));
        List<Integer> sent = sent(step);
        if (got == null || got.length() != sent.size()) return false;
        Set<Integer> uploaded = new HashSet<>();
        for (int done = 0; done <= step; done++) uploaded.addAll(batches.get(done));
        JSONArray content = post.getJSONArray("content");
        Map<Integer, JSONObject> took = new HashMap<>();
        for (int k = 0; k < sent.size(); k++) {
            int at = sent.get(k);
            if (!uploaded.contains(at)) continue;
            JSONObject block = got.optJSONObject(k);
            JSONObject mine = content.optJSONObject(at);
            if (block == null || mine == null || !mine.optString("type").equals(block.optString("type"))) return false;
            took.put(at, block);
        }
        stored.putAll(took);
        return true;
    }

    /** The content of the one post in [answer]: response.content, response.post.content or response.posts[0].content. */
    static JSONArray storedContent(JSONObject answer) {
        JSONObject response = answer.optJSONObject("response");
        if (response == null) return null;
        if (response.optJSONArray("content") != null) return response.optJSONArray("content");
        JSONObject post = response.optJSONObject("post");
        if (post != null && post.optJSONArray("content") != null) return post.optJSONArray("content");
        JSONArray posts = response.optJSONArray("posts");
        if (posts != null && posts.length() == 1 && posts.optJSONObject(0) != null) return posts.optJSONObject(0).optJSONArray("content");
        return null;
    }

    /** The id of the post a create answered with, or null. */
    static String createdId(String answer) throws JSONException {
        JSONObject response = new JSONObject(answer).optJSONObject("response");
        if (response == null) return null;
        String id = response.optString("id_string", "");
        if (id.isEmpty()) id = response.optString("id", "");
        return isId(id) ? id : null;
    }

    /** [answer], the last edit's, as the create the app sent gets it: status 201, "Created". */
    static String asCreated(String answer) throws JSONException {
        JSONObject json = new JSONObject(answer);
        JSONObject meta = json.optJSONObject("meta");
        if (meta != null) {
            meta.put("status", 201);
            meta.put("msg", "Created");
        }
        return json.toString();
    }

    /** What Tumblr's API answers a save that couldn't go through, with [detail] for its reason. */
    static String failure(String detail) {
        try {
            JSONObject meta = new JSONObject().put("status", 400).put("msg", "Bad Request");
            JSONObject error = new JSONObject().put("title", "Bad Request").put("code", 0).put("detail", detail);
            return new JSONObject().put("meta", meta).put("errors", new JSONArray().put(error)).put("response", new JSONArray()).toString();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Whether [method] on [host] at [path] saves a post: a new one (POST .../posts) or an edit (PUT .../posts/{id}). */
    public static boolean savesPost(String method, String host, String path) {
        if (host == null || !(host.equals("tumblr.com") || host.endsWith(".tumblr.com"))) return false;
        String[] at = segments(path);
        if (at == null || at.length < 4 || !at[0].equals("v2") || !at[1].equals("blog") || at[2].isEmpty() || !at[3].equals("posts")) return false;
        if ("POST".equals(method)) return at.length == 4;
        if ("PUT".equals(method)) return at.length == 5 && isId(at[4]);
        return false;
    }

    /** The blog a save's [path] names, as it's written there. */
    static String blog(String path) {
        return segments(path)[2];
    }

    /** The post an edit's [path] names, or null for a new post. */
    static String editedId(String path) {
        String[] at = segments(path);
        return at.length == 5 ? at[4] : null;
    }

    private static String[] segments(String path) {
        if (path == null || !path.startsWith("/")) return null;
        String trimmed = path.endsWith("/") ? path.substring(1, path.length() - 1) : path.substring(1);
        return trimmed.split("/", -1);
    }

    private static boolean isId(String id) {
        if (id == null || id.isEmpty() || id.length() > 20) return false;
        for (int k = 0; k < id.length(); k++) if (id.charAt(k) < '0' || id.charAt(k) > '9') return false;
        return true;
    }

    /** The name="" of a multipart part's Content-Disposition, or null. */
    static String partName(String disposition) {
        return parameter(disposition, "name");
    }

    /** Whether a multipart part's Content-Disposition names a file, as an uploaded image's does. */
    public static boolean isFile(String disposition) {
        return parameter(disposition, "filename") != null;
    }

    private static String parameter(String disposition, String name) {
        if (disposition == null) return null;
        for (String piece : disposition.split(";")) {
            String part = piece.trim();
            int equals = part.indexOf('=');
            if (equals <= 0 || !part.substring(0, equals).trim().equalsIgnoreCase(name)) continue;
            String value = part.substring(equals + 1).trim();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            return value;
        }
        return null;
    }

    /**
     * What a request body writes, read by handing its one writeTo a sink that keeps the bytes. Tumblr
     * renames Okio, so the sink is made for whatever interface writeTo takes, and every write is told
     * apart by its parameters: bytes, a range of bytes, text, text in a charset, or a byte string (taken
     * through its longest byte-array view, since a segmented one keeps an empty array of its own). Any
     * other write throws, and the caller sends the app's request as it is.
     */
    public static byte[] bytesOf(Object body) throws Exception {
        Method writeTo = null;
        for (Method method : body.getClass().getMethods()) {
            if (method.getName().equals("writeTo") && method.getParameterTypes().length == 1 && method.getParameterTypes()[0].isInterface()) {
                if (writeTo != null && !writeTo.getParameterTypes()[0].equals(method.getParameterTypes()[0])) {
                    throw new IllegalStateException("more than one writeTo");
                }
                writeTo = method;
            }
        }
        if (writeTo == null) throw new IllegalStateException("no writeTo");
        // OkHttp's bodies made from bytes or text are anonymous classes, and a public method of a
        // class that isn't public can't be invoked through reflection from another package without this.
        writeTo.setAccessible(true);
        Class<?> sink = writeTo.getParameterTypes()[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Object[] self = new Object[1];
        self[0] = Proxy.newProxyInstance(sink.getClassLoader(), new Class<?>[]{sink}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "body bytes";
                }
            }
            write(out, method, args == null ? new Object[0] : args);
            return answer(method.getReturnType(), proxy);
        });
        try {
            writeTo.invoke(body, self[0]);
        } catch (InvocationTargetException thrown) {
            Throwable cause = thrown.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw thrown;
        }
        return out.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, Method method, Object[] args) throws Exception {
        Class<?>[] types = method.getParameterTypes();
        if (types.length == 0) return; // flush, emit, close
        if (types[0] == byte[].class) {
            byte[] bytes = (byte[]) args[0];
            if (types.length == 1) out.write(bytes, 0, bytes.length);
            else if (types.length == 3 && types[1] == int.class && types[2] == int.class) out.write(bytes, (Integer) args[1], (Integer) args[2]);
            else throw new UnsupportedOperationException(method.getName());
            return;
        }
        if (types[0] == String.class) {
            String text = (String) args[0];
            if (types.length == 1) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
                return;
            }
            if (types.length == 2 && types[1] == Charset.class) {
                out.write(text.getBytes((Charset) args[1]));
                return;
            }
            throw new UnsupportedOperationException(method.getName());
        }
        // Only a byte string's shapes, checked before anything is asked of it: a buffer handed over
        // with a count would be drained by reading it here.
        boolean whole = types.length == 1, range = types.length == 3 && types[1] == int.class && types[2] == int.class;
        if ((whole || range) && !types[0].isPrimitive() && !types[0].isInterface() && args[0] != null) {
            byte[] bytes = byteView(args[0]);
            if (bytes != null && whole) {
                out.write(bytes, 0, bytes.length);
                return;
            }
            if (bytes != null) {
                out.write(bytes, (Integer) args[1], (Integer) args[2]);
                return;
            }
        }
        throw new UnsupportedOperationException(method.getName());
    }

    /**
     * The longest byte array [value] hands out through a public no-argument method, or null. A method
     * that throws isn't a view of it, so the others are still asked.
     */
    private static byte[] byteView(Object value) {
        byte[] longest = null;
        for (Method method : value.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getReturnType() != byte[].class) continue;
            byte[] bytes;
            try {
                method.setAccessible(true);
                bytes = (byte[]) method.invoke(value);
            } catch (ReflectiveOperationException | RuntimeException notAView) {
                continue;
            }
            if (bytes != null && (longest == null || bytes.length > longest.length)) longest = bytes;
        }
        return longest;
    }

    private static Object answer(Class<?> type, Object proxy) {
        if (type == void.class) return null;
        if (type.isInstance(proxy)) return proxy;
        if (type == boolean.class) return false;
        if (type == long.class) return 0L;
        if (type == int.class) return 0;
        if (type.isPrimitive()) throw new UnsupportedOperationException(type.getName());
        return null;
    }
}
