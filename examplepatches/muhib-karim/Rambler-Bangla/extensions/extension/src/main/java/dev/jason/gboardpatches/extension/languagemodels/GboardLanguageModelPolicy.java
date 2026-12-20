package dev.jason.gboardpatches.extension.languagemodels;

import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelCatalog.Family;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelSettings.Snapshot;

public final class GboardLanguageModelPolicy {
    private GboardLanguageModelPolicy() {}

    public static Object apply(String name, Object original, Object baked, Snapshot settings) {
        Family f = GboardLanguageModelCatalog.forFlag(name);
        if (settings == null || f == null || original == null) return original;
        String ch = settings.effectiveChoice(f);
        Object val = GboardLanguageModelCatalog.APK.equals(ch) ? baked : GboardLanguageModelCatalog.values(f, ch).get(name);
        if (val == null || val.getClass() != original.getClass()) return original;
        return val instanceof byte[] b ? b.clone() : val;
    }
}
