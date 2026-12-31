// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.net.ssl.HttpsURLConnection;

/** Opt-in only. Sends generated pixels, with no filesystem or user input. */
public final class LiveYandex {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !args[0].equals("--send-generated-grid")) throw new IllegalArgumentException();
        BufferedImage im = new BufferedImage(384, 384, BufferedImage.TYPE_INT_RGB);
        Graphics g = im.getGraphics();
        for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) {
            g.setColor(new Color(35 * i, 35 * j, 145));
            g.fillRect(i * 48, j * 48, 48, 48);
        }
        g.dispose();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(im, "jpg", bytes);
        String link = new Upload().send(Choice.YANDEX, bytes.toByteArray());
        URL url = new URL(link);
        if (!"https".equals(url.getProtocol()) || !"yandex.com".equals(url.getAuthority()) ||
                !"/images/search".equals(url.getPath())) throw new AssertionError();
        HttpsURLConnection result = (HttpsURLConnection) url.openConnection();
        result.setConnectTimeout(10000);
        result.setReadTimeout(15000);
        result.setInstanceFollowRedirects(false);
        try {
            int status = result.getResponseCode();
            System.out.println("Yandex JPEG accepted and response validated. Search page HTTP " + status);
            if (status != 200) throw new AssertionError("No result page");
        } finally { result.disconnect(); }
    }
}
