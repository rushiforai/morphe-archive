// The pink themes added to Joplin. They are listed only when the theme patch turns the
// feature on (morpheFeatures.ts).

// Baby pink (#F8C8DC family) is the brand color. It is used for surfaces
// (header, primary button, highlights) with deep plum ink on top; text-level
// accents use a deeper rose of the same hue so every pair meets WCAG AA.
// contrast.test.cjs enforces the ratios.
const BABY = '#f8c8dc', INK = '#3e2433';
const themes = [
  { id: 23, constant: 'THEME_BLUSH_PINK', module: 'blushPink', label: 'Blush Pink', base: 'light', colors: {
    backgroundColor: '#fff8fb', backgroundColorTransparent: 'rgba(255,248,251,0.95)', oddBackgroundColor: '#fdeef4',
    color: '#4b3540', colorFaded: '#785866', dividerColor: '#d9aec4', selectedColor: '#f6d9e5',
    colorError: '#c62828', colorErrorSelected: '#b71c1c', colorCorrect: '#2e7d32', colorWarn: '#b45309',
    urlColor: '#a02d5a', colorWarnUrl: '#a02d5a', shadowColor: 'rgba(160,45,90,0.16)',
    backgroundColor2: '#96335a', color2: '#ffffff', colorBright2: '#ffffff', selectedColor2: '#742644',
    colorPublished2: '#ffd6e6', colorWarn2: '#ffe0a8', colorWarn3: '#b45309', colorError2: '#ffd0d0',
    backgroundColorTransparent2: 'rgba(75,53,64,0.14)', highlightedColor: '#ffd6e6',
    backgroundColor3: '#fff0f5', backgroundColorHover3: '#f7d9e5', color3: '#725260',
    backgroundColor4: '#fff8fb', color4: '#a02d5a', backgroundColor4Dimmed: '#f8dce7',
    backgroundColor5: '#96335a', color5: '#ffffff',
    raisedBackgroundColor: '#f7e4ec', raisedColor: '#4b3540',
    searchMarkerBackgroundColor: '#f7b8d0', searchMarkerColor: '#2b1520',
    warningBackgroundColor: '#ffe3c4', destructiveColor: '#c62828',
    tableBackgroundColor: '#fff0f5', codeBackgroundColor: '#f9eaf0', codeBorderColor: '#cfa3b8', codeColor: '#3a1f2c',
    blockQuoteOpacity: 0.85, codeMirrorTheme: 'default', codeThemeCss: 'atom-one-light.css',
    headerBackgroundColor: '#fbeaf1', textSelectionColor: '#c9638a',
  } },
  { id: 26, constant: 'THEME_BABY_PINK_OLED', module: 'babyPinkOled', label: 'Baby Pink OLED', base: 'dark', colors: {
    backgroundColor: '#000000', backgroundColorTransparent: 'rgba(0,0,0,0.92)', oddBackgroundColor: '#0a0709',
    color: '#f4eaef', colorFaded: '#a8919c', dividerColor: '#54394a', selectedColor: '#301c27',
    colorError: '#ff8a80', colorErrorSelected: '#ffd6d6', colorCorrect: '#8fd19e', colorWarn: '#ffb86b',
    urlColor: BABY, colorWarnUrl: '#ffe3ee', shadowColor: 'rgba(0,0,0,0.6)',
    backgroundColor2: '#000000', color2: '#f4eaef', colorBright2: BABY, selectedColor2: '#3a2130',
    colorPublished2: BABY, colorWarn2: '#ffcb8f', colorWarn3: '#ffcb8f', colorError2: '#ff9a9a',
    backgroundColorTransparent2: 'rgba(248,200,220,0.10)', highlightedColor: BABY,
    backgroundColor3: '#0c090b', backgroundColorHover3: '#2a1822', color3: '#e7d4dd',
    backgroundColor4: '#000000', color4: BABY, backgroundColor4Dimmed: '#26141e',
    backgroundColor5: BABY, color5: INK,
    raisedBackgroundColor: '#1c1218', raisedColor: '#fde6f0',
    searchMarkerBackgroundColor: BABY, searchMarkerColor: '#2b1520',
    warningBackgroundColor: '#4a2338', destructiveColor: '#ff8a80',
    tableBackgroundColor: '#1a1015', codeBackgroundColor: '#1a1015', codeBorderColor: '#4a3340', codeColor: '#fbd5e5',
    blockQuoteOpacity: 0.8, codeMirrorTheme: 'material-darker', codeThemeCss: 'atom-one-dark-reasonable.css',
    headerBackgroundColor: '#0c090b', textSelectionColor: BABY,
  } },
];

module.exports = function planPinkThemes(edits) {
  const { read, replace, addImport, write } = edits;
  const features = "import morpheFeatures from '@joplin/lib/morpheFeatures';";
  const setting = 'lib/models/Setting.ts';
  const used = new Set([...read(setting).matchAll(/public static THEME_[A-Z_]+ = (\d+);/g)].map(m => +m[1]));
  for (const t of themes) if (used.has(t.id)) throw Error('Theme id ' + t.id + ' already used upstream');
  const oled = '\tpublic static THEME_OLED_DARK = 22;\n';
  replace(setting, oled, oled + themes.map(t => `\tpublic static ${t.constant} = ${t.id};\n`).join(''));

  const metadata = 'lib/models/settings/builtInMetadata.ts';
  addImport(metadata, features.replace('@joplin/lib/', '../../'));
  const label = "\t\toutput[Setting.THEME_OLED_DARK] = _('OLED Dark');\n";
  replace(metadata, label, label + '\t\tif (morpheFeatures.themes) {\n'
    + themes.map(t => `\t\t\toutput[Setting.${t.constant}] = '${t.label}';\n`).join('') + '\t\t}\n');

  const theme = 'lib/theme.ts';
  addImport(theme, features.replace('@joplin/lib/', './'));
  for (const t of themes) addImport(theme, `import theme_${t.module} from './themes/${t.module}';`);
  const last = '\t[Setting.THEME_OLED_DARK]: theme_oledDark,\n';
  replace(theme, last, last + '\t...(morpheFeatures.themes ? {\n'
    + themes.map(t => `\t\t[Setting.${t.constant}]: theme_${t.module},\n`).join('') + '\t} : {}),\n');
  // A saved id that is not available (themes left out later) would stop the app at startup.
  replace(theme, '\tif (!themes[themeId]) throw new Error(`Invalid theme ID: ${themeId}`);\n',
    '\tif (!themes[themeId]) return { ...themes[Setting.THEME_LIGHT] };\n');
  replace(theme, 'withDerivedColors(themes[themeId])', 'withDerivedColors(themeById(themeId))');

  // Status bar icons were always white; follow the header luminance instead so
  // a baby pink header keeps readable (dark) icons. Other themes are unchanged.
  const root = 'app-mobile/root.tsx';
  replace(root, "const statusBarStyle = 'light-content';",
    "const statusBarStyle = morpheIsLightColor(theme.backgroundColor2) ? 'dark-content' : 'light-content';");
  const logger = /^const logger = .*$/m.exec(read(root));
  if (!logger) throw Error('Unsupported root.tsx layout');
  replace(root, logger[0], 'const morpheIsLightColor = (hex: string) => { const m = /^#([0-9a-f]{6})$/i.exec(hex || \'\'); if (!m) return false;'
    + ' const [r, g, b] = [0, 2, 4].map(i => { const c = parseInt(m[1].slice(i, i + 2), 16) / 255;'
    + ' return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4); });'
    + ` return 0.2126 * r + 0.7152 * g + 0.0722 * b > ${module.exports.statusBarThreshold}; };\n` + logger[0]);

  for (const t of themes) {
    const body = Object.entries(t.colors).map(([k, v]) => `\t${k}: ${typeof v === 'number' ? v : `'${v}'`},`).join('\n');
    write(`lib/themes/${t.module}.ts`,
      `import base from './${t.base}';\nimport { Theme } from './type';\n\n// Morphe: pink theme.\n`
      + `const theme: Theme = {\n\t...base,\n${body}\n};\nexport default theme;\n`);
  }
};
module.exports.themes = themes;
module.exports.statusBarThreshold = 0.4;
