package dev.vtsal.blinkitlit.extension;

import java.util.List;

/** Resolve saved icon preferences against aliases actually shipped by this APK. */
final class IconChoicePolicy {
    private IconChoicePolicy() {}
    static int selectedIndex(String saved, List<String> available) {
        int index=available.indexOf(saved);
        if(index>=0)return index;
        // Older synthetic seasonal aliases were replaced by native options.
        if("PATCH_HFS".equals(saved)||"PATCH_CHRISTMAS".equals(saved)||"PATCH_DIWALI".equals(saved)){
            index=available.indexOf(saved.substring("PATCH_".length()));
            if(index>=0)return index;
        }
        // A removed seasonal alias must not preselect the first community icon.
        index=available.indexOf("DEFAULT");
        return index>=0?index:available.isEmpty()?-1:0;
    }
}
