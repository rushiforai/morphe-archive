// Locate the settings-section AST, not adjacent lines or bytecode offsets.
const path = require('node:path');
// The screen belongs to the font patch, which can be left out: show its entry only when it opens.
module.exports = function planAppearance(edits, source) {
  const ts = require(path.join(source, 'node_modules/typescript'));
  const file = 'app-mobile/components/screens/ConfigScreen/ConfigScreen.tsx';
  const text = edits.read(file);
  const tree = ts.createSourceFile(file, text, ts.ScriptTarget.Latest, true, ts.ScriptKind.TSX);
  if (tree.parseDiagnostics.length) throw Error('Settings source has syntax errors');
  const matches = [];
  function walk(node) {
    if (ts.isIfStatement(node) && ts.isBinaryExpression(node.expression)) {
      const e = node.expression;
      if (e.operatorToken.kind === ts.SyntaxKind.EqualsEqualsEqualsToken && ts.isPropertyAccessExpression(e.left)
          && e.left.name.text === 'name' && ts.isIdentifier(e.left.expression)
          && ts.isStringLiteral(e.right) && e.right.text === 'sync'
          && ts.isBlock(node.parent) && node.parent.statements.some(s => ts.isVariableStatement(s)
            && s.declarationList.declarations.some(d => ts.isIdentifier(d.name) && d.name.text === 'addSettingButton'))) matches.push(node);
    }
    ts.forEachChild(node, walk);
  }
  walk(tree);
  if (matches.length !== 1) throw Error('Appearance section structure changed; refusing an ambiguous insertion');
  const node = matches[0];
  const start = text.lastIndexOf('\n', node.getStart(tree)) + 1;
  const indent = text.slice(start, node.getStart(tree));
  const section = node.expression.left.expression.text;
  const lines = [
    `if (${section}.name === 'appearance' && morpheFontSettings.available) {`,
    `\taddSettingButton('morphe_custom_font', 'Custom font', () => {`,
    `\t\tvoid Linking.openURL('joplin-font://settings').catch(error => Alert.alert('Font settings unavailable', String(error)));`,
    `\t}, { description: 'Font for all Joplin text. Icons and emoji keep theirs.' });`,
    `}`, '',
  ];
  edits.write(file, text.slice(0, start) + lines.map(x => indent + x + '\n').join('') + text.slice(start));
  edits.addImport(file, "import { morpheFontSettings } from '../../../utils/morpheFontSettings';");
  edits.copy('morpheFontSettings.ts', 'app-mobile/utils/morpheFontSettings.ts');
};
