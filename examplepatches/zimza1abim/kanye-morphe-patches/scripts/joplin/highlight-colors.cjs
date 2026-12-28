// The colours of source/morpheHighlightColors.ts for these build scripts.
const fs = require('node:fs');
const path = require('node:path');
const { stripTypeScriptTypes } = require('node:module');
const source = fs.readFileSync(path.join(__dirname, 'source/morpheHighlightColors.ts'), 'utf8');
const js = stripTypeScriptTypes(source).replace(/export default (\w+);/, 'exports.colors = $1;')
  .replace(/export const (\w+)/g, 'const $1 = exports.$1');
new Function('exports', js)(module.exports);
