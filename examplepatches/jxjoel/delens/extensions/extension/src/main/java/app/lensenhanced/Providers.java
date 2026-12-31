/*
 * Adapted from CircleToSearch ImageSearchUploader.kt
 * Copyright (C) 2025 AKS-Labs (original author)
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Modified for Lens Enhanced. Native fixed-origin transport, no site scripting.
 */
package app.lensenhanced;

import android.util.Base64;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import org.json.*;

abstract class Providers {
    final String endpoint;
    private Providers(String endpoint) { this.endpoint = endpoint; }
    String contentType() { return "image/jpeg"; }
    byte[] body(byte[] jpeg) throws IOException { return jpeg; }
    abstract String result(int code, String location, byte[] body) throws Exception;

    static Providers forChoice(Choice choice) {
        if (choice == Choice.YANDEX) return new Yandex();
        if (choice == Choice.BING) return new Bing();
        throw new IllegalArgumentException("No direct upload for this choice");
    }

    static void require(boolean ok) throws IOException {
        if (!ok) throw new IOException("Unexpected provider response");
    }

    private static final class Yandex extends Providers {
        Yandex() {
            super("https://yandex.com/images-apphost/image-download?cbird=111&images_avatars_size=preview&images_avatars_namespace=images-cbir");
        }
        @Override String result(int code, String location, byte[] body) throws Exception {
            require(code == 200);
            JSONObject j = new JSONObject(new String(body, StandardCharsets.UTF_8));
            String id = j.getString("cbir_id");
            String path = j.getJSONObject("sizes").getJSONObject("orig").getString("path");
            require(id.matches("[0-9]+/[A-Za-z0-9_-]{5,128}") &&
                    path.matches("https://avatars[.]mds[.]yandex[.]net/get-images-cbir/[0-9]+/[a-zA-Z0-9_-]{5,128}/orig"));
            return "https://yandex.com/images/search?rpt=imageview&url=" + URLEncoder.encode(path, "UTF-8")
                    + "&cbir_id=" + URLEncoder.encode(id, "UTF-8") + "&cbir_page=search-by-image";
        }
    }

    private static final class Bing extends Providers {
        private final String boundary = "lens-" + UUID.randomUUID();
        Bing() { super("https://www.bing.com/images/search?view=detailv2&iss=sbiupload&FORM=SBIIDP"); }
        @Override String contentType() { return "multipart/form-data; boundary=" + boundary; }
        @Override byte[] body(byte[] jpeg) throws IOException {
            String fields = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"cbir\"\r\n\r\nsbi\r\n"
                    + "--" + boundary + "\r\nContent-Disposition: form-data; name=\"imageBin\"\r\n\r\n";
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            data.write(fields.getBytes(StandardCharsets.US_ASCII));
            byte[] encoded = Base64.encode(jpeg, Base64.NO_WRAP);
            data.write(encoded);
            Arrays.fill(encoded, (byte) 0);
            data.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.US_ASCII));
            return data.toByteArray();
        }
        @Override String result(int code, String location, byte[] body) throws Exception {
            require((code == 302 || code == 303) && location != null && location.length() < 8192);
            URI link = new URI(endpoint).resolve(new URI(location));
            require("https".equals(link.getScheme()) && "www.bing.com".equals(link.getRawAuthority()) &&
                    "/images/search".equals(link.getRawPath()) && link.getRawQuery() != null &&
                    link.getRawQuery().matches("(?:[^#]*&)?insightsToken=[^&#]+(?:&[^#]*)?") &&
                    link.getRawFragment() == null && !link.toString().contains("\\"));
            return link.toASCIIString();
        }
    }
}
