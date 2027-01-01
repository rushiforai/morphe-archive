/* @plugin
{
  "id": "builtin.studio",
  "name": "Studio",
  "version": "1.0",
  "author": "Expressive Keyboard",
  "description": "API 3 sample plugin: synth piano, finger drawing on keyboard, quick phrases with inline input, text-to-speech, and custom settings. Open the source to build your own plugin.",
  "icon": "@music",
  "enabledByDefault": false,
  "config": [
    { "id": "wave", "title": "Piano tone", "type": "choice", "default": "triangle",
      "choices": [{ "id": "sine", "title": "Soft" }, { "id": "triangle", "title": "Flute" }, { "id": "square", "title": "8-bit" }, { "id": "saw", "title": "Synth" }] },
    { "id": "volume", "title": "Volume", "type": "slider", "min": 0.1, "max": 1, "step": 0.1, "default": 0.5 },
    { "id": "brush", "title": "Brush width", "type": "slider", "min": 2, "max": 16, "step": 1, "default": 6 },
    { "id": "vibrate", "title": "Vibrate on press", "type": "toggle", "default": true }
  ]
}
*/

var tab = "piano";
var phrases = kb.storage.get("phrases", ["Be right there!", "I'll call you back later", "Thanks! 🙏"]);
var strokes = [];
var current = null;
var drawing = false;
var COLORS = ["#FF5F6D", "#FFC371", "#47E891", "#4FACFE", "#B388FF", "#FFFFFF"];
var color = COLORS[0];

// --- piano: two octaves in equal temperament
var NOTES = ["C", "D", "E", "F", "G", "A", "B"];
var STEPS = [0, 2, 4, 5, 7, 9, 11];

function play(i) {
  var octave = Math.floor(i / 7);
  var semis = STEPS[i % 7] + 12 * octave;
  var hz = 261.63 * Math.pow(2, semis / 12);
  kb.tone(hz, 260, { wave: kb.config("wave"), volume: kb.config("volume") });
  if (kb.config("vibrate")) kb.haptic("tick");
}

// --- drawing directly over keys
function redraw() {
  var items = [];
  var all = current ? strokes.concat([current]) : strokes;
  for (var i = 0; i < all.length; i++) {
    items.push({ type: "path", points: all[i].points, color: all[i].color, width: all[i].width });
  }
  if (drawing) items.push({ type: "text", x: 12, y: 8, text: "Draw with finger. Tap X top-right to finish", size: 11, color: "#CCFFFFFF" });
  kb.overlay(items);
}

kb.on("touch", function (e) {
  // X in corner releases touch capture and stops drawing
  if (e.type === "cancel") { drawing = false; current = null; redraw(); return; }
  if (!drawing) return;
  if (e.type === "down") current = { points: [[e.x, e.y]], color: color, width: kb.config("brush") };
  else if (e.type === "move" && current) current.points.push([e.x, e.y]);
  else if (e.type === "up" && current) { strokes.push(current); current = null; }
  redraw();
});

function startDrawing() {
  drawing = true;
  kb.captureTouches(true);
  kb.closePanel();
  redraw();
}

function stopDrawing() {
  drawing = false;
  kb.captureTouches(false);
  redraw();
}

// --- quick phrases: added via plugin input dialog
function addPhrase() {
  kb.input({ title: "New phrase", hint: "e.g. Heading out now" }).then(function (t) {
    if (!t) return;
    phrases.unshift(t);
    kb.storage.set("phrases", phrases);
    kb.refresh();
  });
}

kb.on("option", function () { kb.refresh(); });

kb.addPanel({
  id: "studio",
  title: "Studio",
  icon: "@music",
  render: function () {
    var ui = [{
      type: "tabs", selected: tab,
      items: [{ text: "Piano", icon: "🎹", value: "piano" }, { text: "Draw", icon: "🎨", value: "draw" },
        { text: "Phrases", icon: "💬", value: "phrases" }, { text: "Voice", icon: "🔊", value: "voice" }],
      onClick: function (v) { tab = v; }
    }];
    if (tab === "piano") {
      var keys = [];
      for (var i = 0; i < 14; i++) keys.push({ text: NOTES[i % 7], value: i });
      ui.push({ type: "grid", items: keys, minWidth: 40, height: 64, onClick: play });
      ui.push({ type: "text", text: "Tone and volume are in plugin settings", size: 12, align: "center", color: "#99888888" });
    } else if (tab === "draw") {
      ui.push({
        type: "tabs", selected: color,
        items: COLORS.map(function (c) { return { text: "●", value: c }; }),
        onClick: function (c) { color = c; }
      });
      ui.push({ type: "row", children: [
        drawing
          ? { type: "button", text: "Done", icon: "@check", accent: true, onClick: stopDrawing }
          : { type: "button", text: "Draw on keyboard", icon: "@edit", accent: true, onClick: startDrawing },
        { type: "button", text: "Clear", icon: "@delete", onClick: function () { strokes = []; redraw(); } }
      ] });
      ui.push({ type: "canvas", height: 90, items: strokes.map(function (s) {
        return { type: "path", points: s.points.map(function (p) { return [p[0] / 4, p[1] / 4]; }), color: s.color, width: Math.max(1, s.width / 3) };
      }) });
    } else if (tab === "phrases") {
      ui.push({ type: "button", text: "Add phrase", icon: "@add", wide: true, accent: true, onClick: addPhrase });
      for (var j = 0; j < phrases.length; j++) {
        (function (idx) {
          ui.push({ type: "box", padding: 12, onClick: function () { kb.commit(phrases[idx]); }, children: [
            { type: "text", text: phrases[idx], bold: true, maxLines: 2 }
          ] });
        })(j);
      }
      if (phrases.length) ui.push({ type: "text", text: "Tap to insert. Hold \"Clear\" to delete all", size: 11, color: "#99888888" });
      ui.push({ type: "button", text: "Clear", icon: "@delete", onLongClick: function () {
        phrases = []; kb.storage.set("phrases", phrases);
      } });
    } else {
      ui.push({ type: "input", title: "Text to speak aloud", hint: "Tap and type text", value: kb.storage.get("say", ""),
        onChange: function (t) { kb.storage.set("say", t); },
        onSubmit: function (t) { kb.speak(t); } });
      ui.push({ type: "row", children: [
        { type: "button", text: "Speak", icon: "▶", accent: true, onClick: function () { kb.speak(kb.storage.get("say", "") || "Hello!"); } },
        { type: "button", text: "Stop", icon: "■", onClick: function () { kb.stopSpeaking(); } }
      ] });
    }
    return ui;
  }
});
