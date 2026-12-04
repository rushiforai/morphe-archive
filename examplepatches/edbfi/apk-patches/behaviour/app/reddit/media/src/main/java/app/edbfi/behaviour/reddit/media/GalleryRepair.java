// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.media;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Repairs a gallery post whose {@code media_metadata} has entries the apps can't show. Reddit sends some gallery images
 * as {@code {"status":"failed"}} (or {@code "unprocessed"}), without a source {@code s} and often without previews
 * {@code p}; rif then fails on the entry and Sync rejects the gallery or shows a blank slide. The image is usually
 * still on i.redd.it as {@code <media id>.<ext>}.
 *
 * <p>Each entry is taken in this order:
 * <ol>
 *   <li>Shown: a source with a Reddit media URL in {@code u} or {@code mp4}. A source with only such a {@code gif}
 *       gets it as {@code u}, which Sync reads.</li>
 *   <li>Its largest sized preview with a Reddit media URL, as the source.</li>
 *   <li>An image on i.redd.it, its extension from the entry's type or the post's thumbnail, else from HEAD requests
 *       through the {@link Probe}, at most {@link #MAX_PROBES} per gallery, the last extension that worked first, and
 *       none after the first that fails.</li>
 * </ol>
 * Entries none of these finds are left out, with the items that use them and items whose entry is missing. A post
 * that isn't a gallery, or would have no item left, is left as it is for the app to report.
 */
public final class GalleryRepair {
    /** At most this many HEAD requests per gallery, so a gallery of lost images doesn't keep the viewer waiting. */
    public static final int MAX_PROBES = 40;

    /** Every extension Reddit gives gallery images, most common first. */
    public static final List<String> EXTENSIONS =
            Collections.unmodifiableList(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));

    private static final Pattern MEDIA_ID = Pattern.compile("[a-z0-9]+");

    private static final Set<String> MEDIA_HOSTS = new LinkedHashSet<>(
            Arrays.asList("i.redd.it", "v.redd.it", "preview.redd.it", "external-preview.redd.it"));

    /** Whether an image exists at a URL. The caller reports a failure before throwing it. */
    public interface Probe {
        boolean exists(String url) throws IOException;
    }

    private GalleryRepair() {}

    /**
     * Repairs the post ({@code data} of a {@code t3}) in place. Returns whether it changed anything.
     *
     * @throws JSONException only when the post can't take a value, which a parsed post always can
     */
    public static boolean repair(JSONObject post, Probe probe) throws JSONException {
        JSONObject media = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (media == null || items == null) return false;

        // Work on copies, so nothing changes unless an item is left.
        Map<String, JSONObject> repaired = new HashMap<>();
        Set<String> broken = new LinkedHashSet<>();
        boolean changed = false;
        for (Iterator<String> keys = media.keys(); keys.hasNext(); ) {
            String id = keys.next();
            JSONObject entry = media.optJSONObject(id);
            JSONObject fixed = entry == null ? null : shown(entry);
            if (fixed == null && entry != null) fixed = withPreview(entry);
            if (fixed == null) broken.add(id);
            else if (fixed != entry) repaired.put(id, fixed);
        }
        changed |= !repaired.isEmpty() || !broken.isEmpty();

        String thumbnail = post.optString("thumbnail", null);
        Prober prober = new Prober(probe);
        Set<String> sought = new HashSet<>();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            String id = item == null ? null : item.optString("media_id", null);
            if (id == null || !media.has(id)) {
                changed = true;
                continue;
            }
            if (broken.contains(id) && sought.add(id) && MEDIA_ID.matcher(id).matches()) {
                String extension = extension(media.optJSONObject(id), id, thumbnail);
                if (extension == null) extension = prober.find(id);
                if (extension != null) repaired.put(id, imageEntry(id, extension));
            }
            if (broken.contains(id) && !repaired.containsKey(id)) continue;
            kept.put(item);
        }
        if (!changed || kept.length() == 0) return false;

        for (String id : broken) {
            if (!repaired.containsKey(id)) media.remove(id);
        }
        for (Map.Entry<String, JSONObject> entry : repaired.entrySet()) media.put(entry.getKey(), entry.getValue());
        if (kept.length() != items.length()) gallery.put("items", kept);
        return true;
    }

    /**
     * The entry if the apps show it as it is; a copy with {@code u} set if its source has only a Reddit media
     * {@code gif}; else null.
     */
    static JSONObject shown(JSONObject entry) throws JSONException {
        JSONObject source = entry.optJSONObject("s");
        if (source == null) return null;
        if (isRedditMedia(source.optString("u", null)) || isRedditMedia(source.optString("mp4", null))) return entry;
        String gif = source.optString("gif", null);
        if (!isRedditMedia(gif)) return null;
        JSONObject copy = new JSONObject(entry.toString());
        copy.getJSONObject("s").put("u", gif);
        return copy;
    }

    /** A copy of the entry with its largest sized Reddit media preview as the source, or null for none. */
    static JSONObject withPreview(JSONObject entry) throws JSONException {
        JSONArray previews = entry.optJSONArray("p");
        if (previews == null) return null;
        JSONObject best = null;
        long bestArea = 0;
        for (int i = 0; i < previews.length(); i++) {
            JSONObject preview = previews.optJSONObject(i);
            if (preview == null) continue;
            if (!isRedditMedia(preview.optString("u", null)) && !isRedditMedia(preview.optString("mp4", null))) continue;
            long area = preview.optLong("x") * preview.optLong("y");
            if (preview.optLong("x") > 0 && preview.optLong("y") > 0 && area > bestArea) {
                bestArea = area;
                best = preview;
            }
        }
        if (best == null) return null;
        JSONObject copy = new JSONObject(entry.toString());
        copy.put("s", new JSONObject(best.toString()));
        return copy;
    }

    /** An https URL on one of Reddit's media hosts, with no port or user info. */
    static boolean isRedditMedia(String value) {
        if (value == null) return false;
        try {
            URI url = new URI(value);
            return "https".equals(url.getScheme()) && url.getPort() == -1 && url.getRawUserInfo() == null
                    && MEDIA_HOSTS.contains(url.getHost());
        } catch (URISyntaxException error) {
            return false;
        }
    }

    /**
     * The image's extension from what Reddit sent: the entry's type ({@code "m":"image/png"}, which matches the
     * extension of every image Reddit lists), or the post's thumbnail, a preview named after the first image.
     */
    static String extension(JSONObject entry, String id, String thumbnail) {
        if (entry != null) {
            String type = entry.optString("m", "");
            if (type.startsWith("image/") && EXTENSIONS.contains(type.substring("image/".length()))) {
                return type.substring("image/".length());
            }
        }
        if (thumbnail == null) return null;
        try {
            URI uri = new URI(thumbnail);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || !(host.equals("preview.redd.it") || host.equals("i.redd.it")) || path == null) return null;
            String prefix = "/" + id + ".";
            if (!path.startsWith(prefix)) return null;
            String extension = path.substring(prefix.length());
            return EXTENSIONS.contains(extension) ? extension : null;
        } catch (URISyntaxException error) {
            return null;
        }
    }

    static String imageUrl(String id, String extension) {
        return "https://i.redd.it/" + id + "." + extension;
    }

    /** An entry the apps show: the full image as the source, its size unknown. */
    static JSONObject imageEntry(String id, String extension) throws JSONException {
        String url = imageUrl(id, extension);
        boolean animated = extension.equals("gif");
        JSONObject source = new JSONObject().put("u", url).put("x", 0).put("y", 0);
        if (animated) source.put("gif", url);
        return new JSONObject()
                .put("status", "valid")
                .put("e", animated ? "AnimatedImage" : "Image")
                .put("m", "image/" + extension)
                .put("s", source)
                .put("id", id);
    }

    /** Finds images by trying each extension, the last one that worked first, within {@link #MAX_PROBES}. */
    private static final class Prober {
        private final Probe probe;
        private String last;
        private int probes;
        private boolean offline;

        Prober(Probe probe) {
            this.probe = probe;
        }

        String find(String id) {
            List<String> order = new ArrayList<>();
            if (last != null) order.add(last);
            for (String extension : EXTENSIONS) if (!extension.equals(last)) order.add(extension);
            for (String extension : order) {
                if (offline || probes >= MAX_PROBES) return null;
                probes++;
                try {
                    if (probe.exists(imageUrl(id, extension))) {
                        last = extension;
                        return extension;
                    }
                } catch (IOException error) {
                    // Without a network the other images won't be found either; the probe reported it.
                    offline = true;
                }
            }
            return null;
        }
    }
}
