package com.oplus.content;

public class OplusFeatureConfigManager {
    public static OplusFeatureConfigManager getInstance() {
        return new OplusFeatureConfigManager();
    }

    public boolean hasFeature(String name) {
        if (name != null && (name.contains("ir") || name.contains("IR") || name.contains("consumer"))) {
            return true;
        }
        return false;
    }
}
