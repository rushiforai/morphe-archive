/* @plugin
{
  "id": "builtin.smart-quotes",
  "name": "Guillemets «»",
  "version": "1.1",
  "author": "Expressive Keyboard",
  "description": "Plugin: straight quotes \" automatically become opening « or closing » quotes depending on context. Key event example.",
  "icon": "«»",
  "permissions": ["read_text"],
  "enabledByDefault": false
}
*/

kb.on("key", function (e) {
  if (e.text !== "\"") return;
  var before = kb.textBefore(1);
  // Closing quote after a letter, digit, punctuation, or opening quote; otherwise opening.
  var letter = before !== "" && before.toLowerCase() !== before.toUpperCase();
  var closing = letter || /[0-9.,!?;:…)\]]$/.test(before) || before === "«" || before === "„" || before === "“";
  return closing ? "»" : "«";
});
