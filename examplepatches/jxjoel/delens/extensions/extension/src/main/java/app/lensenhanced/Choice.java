// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import java.util.*;

enum Choice {
    ASK("Ask every time"), YANDEX("Yandex Images"), BING("Bing Visual Search"),
    GOOGLE("Google Lens"), TINEYE("TinEye website · manual only"), SCAN("Offline QR / barcode");
    final String label;
    Choice(String label) { this.label = label; }
    @Override public String toString() { return label; }

    interface Flags { boolean enabled(String name); }
    static List<Choice> available(Flags flags) {
        List<Choice> choices = new ArrayList<>();
        choices.add(ASK);
        if (!flags.enabled("offline")) {
            if (flags.enabled("yandex")) choices.add(YANDEX);
            if (flags.enabled("bing")) choices.add(BING);
            if (flags.enabled("google")) choices.add(GOOGLE);
            if (flags.enabled("tineye")) choices.add(TINEYE);
        }
        if (flags.enabled("scan") && choices.size() == 1) choices.add(SCAN);
        return choices;
    }
    static Choice restore(List<Choice> options, String saved) {
        for (Choice c : options) if (c.name().equals(saved)) return c;
        return ASK;
    }
}
