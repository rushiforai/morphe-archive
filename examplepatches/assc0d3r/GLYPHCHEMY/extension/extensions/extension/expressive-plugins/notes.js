/* @plugin
{
  "id": "builtin.notes",
  "name": "Notes",
  "version": "1.0",
  "author": "Expressive Keyboard",
  "description": "Plugin: save selected or copied text and insert it with a single tap. Notes are stored locally on your device.",
  "icon": "@note",
  "permissions": ["read_text", "clipboard"]
}
*/

var notes = kb.storage.get("notes", []);

function save() {
  kb.storage.set("notes", notes);
  kb.refresh();
}

function addNote(text) {
  text = (text || "").trim();
  if (!text) {
    kb.status("Nothing to save: select or copy text first");
    return;
  }
  notes = notes.filter(function (n) { return n !== text; });
  notes.unshift(text);
  if (notes.length > 50) notes.length = 50;
  save();
  kb.status("Saved to notes");
}

kb.addPanel({
  id: "notes",
  title: "Notes",
  icon: "@note",
  render: function () {
    var ui = [
      { type: "row", children: [
        { type: "button", text: "From selection", icon: "@select_all", onClick: function () { addNote(kb.selectedText()); } },
        { type: "button", text: "From clipboard", icon: "@clipboard", onClick: function () { addNote(kb.clipboard()[0]); } }
      ] }
    ];
    if (notes.length === 0) {
      ui.push({ type: "text", text: "Empty so far. Select text in a field and tap \"From selection\".", center: true });
    }
    notes.forEach(function (n, i) {
      ui.push({ type: "row", children: [
        { type: "button", text: n.length > 38 ? n.slice(0, 38) + "…" : n, onClick: function () { kb.commit(n); } },
        { type: "button", icon: "@delete", onClick: function () { notes.splice(i, 1); save(); } }
      ] });
    });
    return ui;
  }
});
