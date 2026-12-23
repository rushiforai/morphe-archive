package org.local.x2;

import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** Host-only policy checks using an in-memory preference file. Run with -ea. */
public final class FeaturePolicyTest {
    public static void main(String[] args) {
        Map<String, Object> data = new HashMap<>();
        SharedPreferences store = (SharedPreferences) Proxy.newProxyInstance(
                FeaturePolicyTest.class.getClassLoader(),
                new Class<?>[] {SharedPreferences.class, SharedPreferences.Editor.class},
                (proxy, method, params) -> {
                    switch (method.getName()) {
                        case "getAll": return new HashMap<>(data);
                        case "getBoolean": return data.getOrDefault(params[0], params[1]);
                        case "edit": return proxy;
                        case "putInt":
                        case "putBoolean":
                            data.put((String) params[0], params[1]);
                            return proxy;
                        case "apply": return null;
                        default: throw new AssertionError(method);
                    }
                });
        ContextWrapper context = new ContextWrapper(null) {
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                assert mode == MODE_PRIVATE;
                return store;
            }
        };

        FeaturePolicy.init(context);
        assert data.size() == 9;
        assert Integer.valueOf(1).equals(data.get("schema_version"));
        for (String key : new String[] {"ir", "bt", "app", "firmware", "backup"}) {
            assert Boolean.TRUE.equals(data.get(key)) && FeaturePolicy.enabled(key) : key;
        }
        for (String key : new String[] {"hue", "govee", "lifx"}) {
            assert Boolean.FALSE.equals(data.get(key)) && !FeaturePolicy.enabled(key) : key;
        }
        Map<String, Object> defaults = new HashMap<>(data);
        for (boolean ir : new boolean[]{false,true}) {
            for (boolean bt : new boolean[]{false,true}) {
                FeaturePolicy.set(FeaturePolicy.Feature.IR,ir);
                FeaturePolicy.set(FeaturePolicy.Feature.BT,bt);
                FeaturePolicy.init(context);
                assert FeaturePolicy.enabled("ir")==ir && FeaturePolicy.enabled("bt")==bt;
                assert !FeaturePolicy.enabled("support") && !FeaturePolicy.enabled("automatic");
            }
        }
        FeaturePolicy.set(FeaturePolicy.Feature.APP, false);
        FeaturePolicy.set(FeaturePolicy.Feature.HUE, true);
        data.put("schema_version", 0);
        data.put("ir", "false");
        data.put("govee", 1);
        data.remove("backup");
        data.put("telemetry", true);
        FeaturePolicy.init(context);
        assert !FeaturePolicy.enabled("app") && FeaturePolicy.enabled("hue");
        assert FeaturePolicy.enabled("ir") && !FeaturePolicy.enabled("govee");
        assert FeaturePolicy.enabled("backup") && !FeaturePolicy.enabled("telemetry");
        assert !FeaturePolicy.enabled(null);
        assert Integer.valueOf(1).equals(data.get("schema_version"));
        FeaturePolicy.reset();
        defaults.put("telemetry", true);
        assert defaults.equals(data);
    }
}
