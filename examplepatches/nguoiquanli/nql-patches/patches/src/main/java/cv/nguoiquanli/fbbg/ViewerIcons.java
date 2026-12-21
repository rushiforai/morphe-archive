// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Optional native seek artwork. Other builds use viewer drawable names or Android icons. */
public final class ViewerIcons {
  private ViewerIcons() {}

  public static void apply(String path, Properties plan) throws IOException {
    Properties icons = new Properties();
    try (InputStream in = ViewerIcons.class.getResourceAsStream("/nql-fbbg-icons.properties")) {
      if (in == null) return;
      icons.load(in);
    }
    try (ZipFile zip = new ZipFile(path)) {
      int count = 0;
      for (ZipEntry e : Collections.list(zip.entries())) {
        if (!e.getName().matches("classes[0-9]*\\.dex")) continue;
        if (!Long.toString(e.getCrc()).equals(icons.getProperty("crc." + e.getName()))) return;
        count++;
      }
      if (count == 0 || count != icons.stringPropertyNames().stream()
          .filter(k -> k.startsWith("crc.")).count()) return;
    }
    for (String key : icons.stringPropertyNames())
      if (key.startsWith("icon")) plan.setProperty(key, icons.getProperty(key));
  }
}
