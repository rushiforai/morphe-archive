package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

/** Executes Expressive Keyboard JS mods in QuickJS-NG and translates kb.* commands to Gboard actions. */
public final class ExpressivePluginScriptEngine {
    private static final String TAG = "ExpressiveJS";
    private static final long SCRIPT_TIMEOUT_MS = 350L;

    public static final class ScriptEffects {
        public boolean particlesRequested;
        public int particleCount;
        public int particleColor;
        public String shaderSrc;
        public boolean parallaxEnabled;
        public int parallaxPower;
        public String toastMessage;
        public String commitReplacement;
        public boolean playTone;
        public double toneHz;
        public int toneMs;
        public String toneWave;
        public float toneVolume;
        public String hapticKind;
    }

    private ExpressivePluginScriptEngine() {
    }

    public static ScriptEffects dispatchEvent(
            Context context,
            SharedPreferences prefs,
            String eventName,
            String keyLabel,
            float touchX,
            float touchY) {
        ScriptEffects combined = new ScriptEffects();
        if (context == null || prefs == null) return combined;

        List<ExpressivePluginManager.PluginInfo> plugins = ExpressivePluginManager.listAllPlugins(context);
        for (ExpressivePluginManager.PluginInfo plugin : plugins) {
            if (plugin.scriptBody == null || plugin.scriptBody.isEmpty()) continue;
            if (!ExpressivePluginManager.isPluginEnabled(prefs, plugin)) continue;
            try {
                ScriptEffects single = executeSingleMod(prefs, plugin, eventName, keyLabel, touchX, touchY);
                mergeEffects(context, prefs, combined, single);
            } catch (Throwable t) {
                Log.w(TAG, "Mod " + plugin.id + " failed: " + t.getMessage());
            }
        }
        return combined;
    }

    private static ScriptEffects executeSingleMod(
            SharedPreferences prefs,
            ExpressivePluginManager.PluginInfo plugin,
            String eventName,
            String keyLabel,
            float touchX,
            float touchY) {
        ScriptEffects out = new ScriptEffects();
        Map<String, Object> cfg = ExpressiveSettings.readPluginConfig(prefs, plugin.id);
        JSONObject cfgJson = new JSONObject();
        for (ExpressivePluginManager.ConfigField f : plugin.configFields) {
            try {
                Object v = cfg.containsKey(f.id) ? cfg.get(f.id) : f.defaultValue;
                if (v != null) cfgJson.put(f.id, v);
            } catch (Throwable ignored) {
            }
        }
        String storageJson = ExpressiveSettings.readPluginStorageJson(prefs);

        String wrapper = "(function(){\n"
                + "var __cfg = " + cfgJson.toString() + ";\n"
                + "var __store = " + storageJson + ";\n"
                + "var __cmds = [];\n"
                + "var __handlers = {};\n"
                + "var kb = {\n"
                + "  config: function(k, def){ return (k in __cfg) ? __cfg[k] : def; },\n"
                + "  storage: {\n"
                + "    get: function(k, def){ return (k in __store) ? __store[k] : def; },\n"
                + "    set: function(k, v){ __store[k] = v; __cmds.push({t:'store', k:k, v:v}); }\n"
                + "  },\n"
                + "  on: function(ev, fn){ (__handlers[ev] = __handlers[ev] || []).push(fn); },\n"
                + "  emitParticles: function(n, opts){ __cmds.push({t:'particles', n:n||12, opts:opts||{}}); },\n"
                + "  particles: function(opts){ __cmds.push({t:'particles', n:(opts&&opts.count)||12, opts:opts||{}}); },\n"
                + "  shader: function(src, uniforms){ __cmds.push({t:'shader', src:src||'', uniforms:uniforms||{}}); },\n"
                + "  parallax: function(power){ __cmds.push({t:'parallax', power:power||10}); },\n"
                + "  tone: function(hz, ms, opts){ __cmds.push({t:'tone', hz:hz||440, ms:ms||180, opts:opts||{}}); },\n"
                + "  haptic: function(kind){ __cmds.push({t:'haptic', kind:kind||'tick'}); },\n"
                + "  toast: function(msg){ __cmds.push({t:'toast', msg:String(msg||'')}); },\n"
                + "  commit: function(txt){ __cmds.push({t:'commit', txt:String(txt||'')}); },\n"
                + "  textBefore: function(){ return ''; },\n"
                + "  log: function(){}\n"
                + "};\n"
                + "try {\n"
                + plugin.scriptBody + "\n"
                + "var list = __handlers[" + JSONObject.quote(eventName) + "] || [];\n"
                + "var ev = { text: " + JSONObject.quote(keyLabel == null ? "" : keyLabel)
                + ", x: " + touchX + ", y: " + touchY + " };\n"
                + "for (var i = 0; i < list.length; i++) {\n"
                + "  var res = list[i](ev);\n"
                + "  if (typeof res === 'string') __cmds.push({t:'commit', txt:res});\n"
                + "}\n"
                + "} catch(e) { __cmds.push({t:'err', msg:String(e)}); }\n"
                + "return JSON.stringify(__cmds);\n"
                + "})();";

        QuickJsNgBridge.NativeEvalResult result = QuickJsNgBridge.nativeEvaluate(wrapper, SCRIPT_TIMEOUT_MS);
        if (result == null || !result.success) return out;
        String raw = result.valueString();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray cmds = new JSONArray(raw);
            for (int i = 0; i < cmds.length(); i++) {
                JSONObject c = cmds.optJSONObject(i);
                if (c == null) continue;
                String t = c.optString("t");
                if ("particles".equals(t)) {
                    out.particlesRequested = true;
                    out.particleCount = Math.max(out.particleCount, c.optInt("n", 12));
                    JSONObject opts = c.optJSONObject("opts");
                    if (opts != null && opts.has("color")) {
                        out.particleColor = ExpressiveSettings.parseColorHex(opts.optString("color"), 0xFFFFB74D);
                    }
                } else if ("shader".equals(t)) {
                    out.shaderSrc = c.optString("src", null);
                } else if ("parallax".equals(t)) {
                    out.parallaxEnabled = true;
                    out.parallaxPower = c.optInt("power", 10);
                } else if ("tone".equals(t)) {
                    out.playTone = true;
                    out.toneHz = c.optDouble("hz", 440.0);
                    out.toneMs = c.optInt("ms", 180);
                    JSONObject opts = c.optJSONObject("opts");
                    out.toneWave = opts != null ? opts.optString("wave", "sine") : "sine";
                    out.toneVolume = opts != null ? (float) opts.optDouble("volume", 0.5) : 0.5f;
                } else if ("haptic".equals(t)) {
                    out.hapticKind = c.optString("kind", "tick");
                } else if ("toast".equals(t)) {
                    out.toastMessage = c.optString("msg", null);
                } else if ("commit".equals(t)) {
                    out.commitReplacement = c.optString("txt", null);
                } else if ("store".equals(t)) {
                    try {
                        JSONObject store = new JSONObject(storageJson);
                        store.put(c.optString("k"), c.opt("v"));
                        ExpressiveSettings.writePluginStorageJson(prefs, store.toString());
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void mergeEffects(Context context, SharedPreferences prefs,
            ScriptEffects target, ScriptEffects src) {
        if (src.particlesRequested) {
            target.particlesRequested = true;
            target.particleCount += src.particleCount;
            if (src.particleColor != 0) target.particleColor = src.particleColor;
        }
        if (src.shaderSrc != null) target.shaderSrc = src.shaderSrc;
        if (src.parallaxEnabled) {
            target.parallaxEnabled = true;
            target.parallaxPower = src.parallaxPower;
        }
        if (src.playTone) {
            ExpressiveAudioHapticsEngine.playSynthTone(
                    src.toneHz, src.toneMs, src.toneWave, src.toneVolume);
        }
        if (src.hapticKind != null) {
            ExpressiveAudioHapticsEngine.playHaptic(
                    context, ExpressiveConfig.HapticProfile.CRISP, 65, false);
        }
        if (src.toastMessage != null && !src.toastMessage.isEmpty()) {
            Toast.makeText(context, src.toastMessage, Toast.LENGTH_SHORT).show();
        }
        if (src.commitReplacement != null) {
            target.commitReplacement = src.commitReplacement;
        }
    }
}
