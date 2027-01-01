/* @plugin
{
  "id": "builtin.effects",
  "name": "Effects",
  "version": "1.0",
  "author": "Expressive Keyboard",
  "description": "API 4 sample plugin: sparks and liquid bounce off keys and respond to touch, shader wave, and device tilt. Includes tabbed settings and presets.",
  "icon": "@magic",
  "enabledByDefault": false,
  "permissions": ["sensors"],
  "config": [
    { "type": "tab", "title": "Particles" },
    { "id": "sparks", "title": "Touch sparks", "type": "toggle", "default": true },
    { "id": "spark_color", "title": "Spark color", "type": "color", "default": "#FFB74D", "showIf": "sparks" },
    { "id": "liquid", "title": "Liquid", "type": "toggle", "default": false, "description": "Flows with device tilt and around keys" },
    { "type": "section", "title": "Liquid settings", "collapsed": true },
    { "id": "liquid_count", "title": "Count", "type": "slider", "min": 200, "max": 3000, "step": 100, "default": 1000, "showIf": "liquid" },
    { "id": "liquid_color", "title": "Color", "type": "color", "default": "#664FC3F7", "showIf": "liquid" },

    { "type": "tab", "title": "Shader" },
    { "id": "wave", "title": "Keyboard wave", "type": "toggle", "default": false, "description": "Android 13 and newer" },
    { "id": "wave_power", "title": "Wave strength", "type": "slider", "min": 1, "max": 16, "step": 1, "default": 4, "showIf": "wave" },

    { "type": "tab", "title": "Tilt" },
    { "id": "parallax", "title": "Tilt with phone", "type": "toggle", "default": false },
    { "id": "parallax_power", "title": "Tilt strength", "type": "slider", "min": 2, "max": 30, "step": 1, "default": 10, "showIf": "parallax" },

    { "type": "tab", "title": "Presets" },
    { "id": "preset_calm", "type": "preset", "title": "Calm", "values": { "sparks": false, "liquid": false, "wave": false, "parallax": false } },
    { "id": "preset_dev", "type": "preset", "title": "All active", "values": { "sparks": true, "liquid": true, "wave": true, "parallax": true, "wave_power": 6 } },
    { "id": "import", "title": "Custom preset (JSON)", "type": "textarea", "hint": "{ \"sparks\": true, \"liquid\": false }",
      "description": "Paste JSON and tap the checkmark" }
  ]
}
*/

var WAVE = [
  "uniform shader content; uniform float iTime; uniform float power;",
  "half4 main(float2 p) {",
  "  p.x += sin(p.y * 0.035 + iTime * 2.5) * power;",
  "  return content.eval(p);",
  "}"
].join("\n");

function apply() {
  var c = kb.config();
  var size = kb.keyboardSize();

  if (c.sparks) {
    kb.particles.set("sparks", {
      max: 4000, size: 3, colors: [c.spark_color, "#FFFFFF"], gravity: 500, drag: 0.6, life: 0.9,
      bounds: "kill", collideKeys: true, emitOnTouch: 8, speed: 220, layer: "overlay"
    });
  } else kb.particles.remove("sparks");

  var wasLiquid = kb.particles.count("liquid") > 0;
  if (c.liquid) {
    kb.particles.set("liquid", {
      max: c.liquid_count, liquid: true, size: 7, color: c.liquid_color, gravity: 350, tilt: 900,
      bounce: 0.2, drag: 0.4, collideKeys: true, touchForce: 6000, touchRadius: 70
    });
    if (!wasLiquid && size.width > 0) kb.particles.emit("liquid", { count: c.liquid_count, x: 0, y: 0, w: size.width, h: size.height / 3 });
  } else kb.particles.remove("liquid");

  if (c.wave && kb.supports("postEffect")) kb.postEffect({ src: WAVE, uniforms: { power: c.wave_power } });
  else kb.postEffect(null);

  if (!c.parallax) kb.keyboardEffect(null);
}

kb.on("tilt", function (t) {
  if (!kb.config("parallax")) return;
  var k = kb.config("parallax_power");
  kb.keyboardEffect({ rotationY: t.x * k, rotationX: -t.y * k, camera: 20 });
});

kb.on("option", function (e) {
  if (e.id === "import") {
    if (!e.value) return;
    try {
      kb.setConfigs(JSON.parse(e.value));
    } catch (err) {
      kb.toast("Preset: invalid JSON");
    }
    return;
  }
  apply();
});

// Keyboard dimensions may not be initialized on load; liquid fills when shown.
kb.on("show", apply);
apply();
