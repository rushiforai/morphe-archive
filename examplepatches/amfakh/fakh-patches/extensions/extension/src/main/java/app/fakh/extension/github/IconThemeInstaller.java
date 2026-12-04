/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Downloads a VS Code extension from Open VSX, or from the Visual Studio Marketplace when Open VSX lacks it, and keeps
 * what its themes need: the files of its icon theme, and its color themes turned into the app's colors.
 */
public final class IconThemeInstaller {
    private static final String HOST = "open-vsx.org";
    private static final Pattern LINK =
            Pattern.compile("^https://open-vsx\\.org/extension/([^/?#\\s]+)/([^/?#\\s]+)(?:/([^/?#\\s]+))?");
    /** A page of the Visual Studio Marketplace names the same extension as Open VSX under its namespace and name. */
    private static final Pattern MARKETPLACE =
            Pattern.compile("^https://marketplace\\.visualstudio\\.com/items\\?itemName=([^.&#\\s]+)\\.([^&#\\s]+)");
    private static final long MAX_DOWNLOAD = 64L << 20;
    private static final long MAX_ENTRY = 8L << 20;
    private static final long MAX_LOGO = 1L << 20;

    /** Where the extension's logo is kept in the folder of a saved theme. */
    public static final String LOGO_FILE = "logo.png";

    /** The file of an installed theme folder that holds the path of the theme file, as it was in the archive. */
    public static final String THEME_POINTER = "theme.path";

    /** Copies what one kind of theme needs out of an extension archive. */
    interface Extractor {
        /**
         * Copies the theme out of the archive into a new folder.
         *
         * @param vsix The downloaded extension archive.
         * @param dir  The folder to create and fill.
         * @return What the theme's meta file keeps next to the extension's names.
         * @throws IOException When the extension has no usable theme of this kind.
         */
        JSONObject extract(File vsix, File dir) throws IOException;
    }

    private IconThemeInstaller() {
    }

    /**
     * Copies the icon theme of an extension archive into a new folder, the {@link Extractor} of icon themes.
     *
     * @return How many of the theme's icons the names of files and folders can pick, and how many it has.
     * @throws IOException When the extension has no usable icon theme.
     */
    static JSONObject icons(File vsix, File dir) throws IOException {
        IconTheme theme = extract(vsix, dir);
        try {
            return new JSONObject().put("mapped", theme.mapped()).put("total", theme.total());
        } catch (JSONException e) {
            throw new IOException(e);
        }
    }

    /**
     * Installs every kind of theme an extension brings, from one download: each extractor copies its kind into a
     * folder under its own root, and a kind the extension lacks is left out.
     *
     * @param link    The link of the extension's page on open-vsx.org or the Marketplace.
     * @param targets The folder that keeps a folder per saved extension, and what copies one kind of theme into it.
     * @return The id of the extension, which is the name of its folder under each root that got one.
     * @throws IOException When the link or the download is not usable, or no extractor found its kind of theme.
     */
    static String install(String link, java.util.Map<File, Extractor> targets) throws IOException {
        Matcher match = LINK.matcher(link.trim());
        if (!match.find()) {
            match = MARKETPLACE.matcher(link.trim());
            if (!match.find()) throw new IOException("Not an Open VSX extension link");
        }
        String version = match.groupCount() >= 3 ? match.group(3) : null;
        String[] source;
        try {
            source = openVsx(match.group(1), match.group(2), version);
        } catch (IOException e) {
            // The same extension is often on the Marketplace when its publisher left it off Open VSX.
            if (!"HTTP 404".equals(e.getMessage())) throw e;
            source = marketplace(match.group(1), match.group(2));
        }
        String download = source[0];
        String icon = source[1];
        String displayName = source[2];
        if (!trusted(download)) throw new IOException("Unexpected download host");

        String id = (match.group(1) + "." + match.group(2)).replaceAll("[^A-Za-z0-9._-]", "_");
        File first = targets.keySet().iterator().next();
        if (!first.isDirectory() && !first.mkdirs()) throw new IOException("No folder");
        File vsix = File.createTempFile("theme", ".vsix", first);
        try {
            try (OutputStream out = new FileOutputStream(vsix)) {
                out.write(get(download, MAX_DOWNLOAD));
            }
            byte[] logo = null;
            if (icon != null && trusted(icon)) {
                try {
                    logo = get(icon, MAX_LOGO);
                } catch (IOException e) {
                    // A theme without its logo is still a theme.
                }
            }
            IOException missing = null;
            boolean saved = false;
            for (java.util.Map.Entry<File, Extractor> target : targets.entrySet()) {
                try {
                    save(vsix, target.getKey(), id, target.getValue(), logo,
                            match.group(1) + "/" + match.group(2), displayName);
                    saved = true;
                } catch (IOException e) {
                    if (missing == null) missing = e;
                }
            }
            if (!saved) throw targets.size() == 1 ? missing : new IOException("The extension has no theme");
            return id;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            vsix.delete();
        }
    }

    /** Copies one kind of theme out of a downloaded archive into the folder [id] under [root], replacing it. */
    private static void save(File vsix, File root, String id, Extractor extractor, byte[] logo, String name,
            String displayName) throws IOException {
        if (!root.isDirectory() && !root.mkdirs()) throw new IOException("No folder");
        File staging = new File(root, id + ".new");
        try {
            deleteTree(staging);
            JSONObject meta = extractor.extract(vsix, staging);
            if (logo != null) {
                try (OutputStream out = new FileOutputStream(new File(staging, LOGO_FILE))) {
                    out.write(logo);
                }
            }
            try (OutputStream out = new FileOutputStream(new File(staging, SavedTheme.META_FILE))) {
                out.write(meta.put("name", name).put("displayName", displayName)
                        .toString().getBytes(StandardCharsets.UTF_8));
            } catch (JSONException e) {
                throw new IOException(e);
            }
            File dir = new File(root, id);
            deleteTree(dir);
            if (!staging.renameTo(dir)) throw new IOException("Could not move the theme in place");
        } catch (IOException | RuntimeException e) {
            deleteTree(staging);
            throw e;
        }
    }

    /** Whether a download comes from a host the installer reads from: Open VSX or the Marketplace's content network. */
    private static boolean trusted(String address) throws IOException {
        String host = new URL(address).getHost();
        return host.equals(HOST) || host.endsWith(".vsassets.io");
    }

    /**
     * Looks an extension up on Open VSX.
     *
     * @return The download link of the archive, of the icon (or null), and the display name.
     * @throws IOException With the message "HTTP 404" when Open VSX does not have it.
     */
    private static String[] openVsx(String namespace, String name, String version) throws IOException {
        String api = "https://" + HOST + "/api/" + namespace + "/" + name + "/" + (version == null ? "latest" : version);
        try {
            JSONObject info = new JSONObject(new String(get(api, 1 << 20), StandardCharsets.UTF_8));
            JSONObject files = info.getJSONObject("files");
            return new String[]{files.getString("download"), files.optString("icon", null),
                    info.optString("displayName", info.getString("name"))};
        } catch (JSONException e) {
            throw new IOException("Open VSX has no such extension", e);
        }
    }

    /**
     * Looks the latest version of an extension up on the Visual Studio Marketplace.
     *
     * @return The download link of the archive, of the icon (or null), and the display name.
     * @throws IOException When the Marketplace does not have it either.
     */
    private static String[] marketplace(String namespace, String name) throws IOException {
        String query;
        try {
            query = new JSONObject().put("flags", 514).put("filters", new JSONArray().put(new JSONObject()
                    .put("criteria", new JSONArray().put(new JSONObject()
                            .put("filterType", 7).put("value", namespace + "." + name))))).toString();
        } catch (JSONException e) {
            throw new IOException(e);
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(
                "https://marketplace.visualstudio.com/_apis/public/gallery/extensionquery").openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(30_000);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json;api-version=3.0-preview.1");
        connection.setDoOutput(true);
        try (OutputStream out = connection.getOutputStream()) {
            out.write(query.getBytes(StandardCharsets.UTF_8));
        }
        if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
        try (InputStream in = connection.getInputStream()) {
            JSONArray extensions = new JSONObject(new String(read(in, 4L << 20), StandardCharsets.UTF_8))
                    .getJSONArray("results").getJSONObject(0).getJSONArray("extensions");
            if (extensions.length() == 0) throw new IOException("This extension is not on Open VSX or the Marketplace");
            JSONObject extension = extensions.getJSONObject(0);
            JSONArray files = extension.getJSONArray("versions").getJSONObject(0).getJSONArray("files");
            String download = null;
            String icon = null;
            for (int i = 0; i < files.length(); i++) {
                String type = files.getJSONObject(i).getString("assetType");
                if (type.equals("Microsoft.VisualStudio.Services.VSIXPackage")) download = files.getJSONObject(i).getString("source");
                if (type.equals("Microsoft.VisualStudio.Services.Icons.Default")) icon = files.getJSONObject(i).getString("source");
            }
            if (download == null) throw new IOException("The Marketplace has no download for this extension");
            return new String[]{download, icon, extension.optString("displayName", name)};
        } catch (JSONException e) {
            throw new IOException("The Marketplace has no such extension", e);
        }
    }

    /** Copies the theme file and the icon files it names out of the extension archive. */
    private static IconTheme extract(File vsix, File dir) throws IOException {
        try (ZipFile zip = new ZipFile(vsix)) {
            String themePath;
            try {
                JSONArray themes = new JSONObject(text(zip, "extension/package.json"))
                        .getJSONObject("contributes").getJSONArray("iconThemes");
                themePath = normalize("extension/" + themes.getJSONObject(0).getString("path"));
            } catch (JSONException e) {
                throw new IOException("The extension has no icon theme", e);
            }
            IconTheme theme;
            try {
                theme = IconTheme.parse(text(zip, themePath));
            } catch (JSONException e) {
                throw new IOException("The icon theme file is not readable", e);
            }
            String themeDir = themePath.substring(0, themePath.lastIndexOf('/') + 1);
            if (!dir.mkdirs()) throw new IOException("No folder");
            // The files keep their place in the archive, since icons may sit above the theme file ("../icons/a.svg").
            for (String entry : concat(themePath, theme.paths(), themeDir)) {
                if (!entry.startsWith("extension/") || zip.getEntry(entry) == null) continue;
                File target = new File(dir, entry);
                if (!target.getCanonicalPath().startsWith(dir.getCanonicalPath() + File.separator)) continue;
                if (!target.getParentFile().isDirectory() && !target.getParentFile().mkdirs()) {
                    throw new IOException("No folder");
                }
                write(zip, entry, target);
            }
            try (OutputStream out = new FileOutputStream(new File(dir, THEME_POINTER))) {
                out.write(themePath.getBytes(StandardCharsets.UTF_8));
            }
            return theme;
        }
    }

    /** The theme file followed by the archive paths of the icon files. */
    private static java.util.List<String> concat(String themePath, java.util.List<String> icons, String themeDir) {
        java.util.List<String> entries = new java.util.ArrayList<>();
        entries.add(themePath);
        for (String icon : icons) entries.add(normalize(themeDir + icon));
        return entries;
    }

    /** Turns "./a/../b/c.svg" into "b/c.svg". A path that climbs out of its root keeps its "..". */
    static String normalize(String path) {
        java.util.ArrayList<String> parts = new java.util.ArrayList<>();
        for (String part : path.split("/")) {
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..") && !parts.isEmpty() && !parts.get(parts.size() - 1).equals("..")) {
                parts.remove(parts.size() - 1);
            } else {
                parts.add(part);
            }
        }
        return String.join("/", parts);
    }

    static String text(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null) throw new IOException("Missing " + name);
        try (InputStream in = zip.getInputStream(entry)) {
            return new String(read(in, MAX_ENTRY), StandardCharsets.UTF_8);
        }
    }

    private static void write(ZipFile zip, String name, File target) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null) throw new IOException("Missing " + name);
        try (InputStream in = zip.getInputStream(entry); OutputStream out = new FileOutputStream(target)) {
            out.write(read(in, MAX_ENTRY));
        }
    }

    /** Downloads a page, following redirects within https. */
    private static byte[] get(String address, long limit) throws IOException {
        for (int hops = 0; hops < 5; hops++) {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(30_000);
            int code = connection.getResponseCode();
            if (code / 100 == 3) {
                String next = connection.getHeaderField("Location");
                if (next == null) throw new IOException("Redirect without a location");
                address = new URL(new URL(address), next).toString();
                if (!address.startsWith("https://")) throw new IOException("Redirect away from https");
                continue;
            }
            if (code != 200) throw new IOException("HTTP " + code);
            try (InputStream in = connection.getInputStream()) {
                return read(in, limit);
            }
        }
        throw new IOException("Too many redirects");
    }

    private static byte[] read(InputStream in, long limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 << 10];
        for (int n; (n = in.read(buffer)) > 0; ) {
            out.write(buffer, 0, n);
            if (out.size() > limit) throw new IOException("Too large");
        }
        return out.toByteArray();
    }

    /** Deletes a file or folder and everything in it. */
    static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
