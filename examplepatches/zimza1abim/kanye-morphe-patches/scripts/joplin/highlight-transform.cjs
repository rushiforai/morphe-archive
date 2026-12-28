// Highlight button with several colours, for the Markdown and the rich text editor.
// The button only shows when the highlight patch turns the feature on (morpheFeatures.ts).
module.exports = function planHighlight(edits) {
  const { replace, addImport, copy } = edits;

  const types = 'editor/types.ts';
  replace(types, "\tToggleMath = 'textMath',\n", "\tToggleMath = 'textMath',\n\tToggleHighlight = 'morpheHighlight',\n");

  copy('morpheHighlightColors.ts', 'lib/morpheHighlightColors.ts');

  // Markdown editor
  copy('morpheHighlight.ts', 'editor/CodeMirror/editorCommands/morpheHighlight.ts');
  const commands = 'editor/CodeMirror/editorCommands/editorCommands.ts';
  addImport(commands, "import setHighlight from './morpheHighlight';");
  replace(commands, '\t[EditorCommandType.ToggleMath]: toggleMath,\n',
    '\t[EditorCommandType.ToggleMath]: toggleMath,\n\t[EditorCommandType.ToggleHighlight]: setHighlight,\n');

  // The tag around a coloured highlight is already hidden away from the cursor. Its colour
  // becomes the background, also while the cursor is inside.
  const html = 'editor/CodeMirror/extensions/rendering/replaceInlineHtml.ts';
  addImport(html, "import { highlightTextColor } from '@joplin/lib/morpheHighlightColors';");
  replace(html, 'const createHtmlReplacementExtension = (tagName: string, onRenderContent: OnRenderTagContent) => {',
    `const textColorOf = (info: HtmlNodeInfo) => {
	const styles = info.getAttr('style') ?? '';
	return styles.match(/color:\\s*(#?[a-z0-9A-Z]+|rgba?\\([0-9, ]+\\))(;|$)/)?.[1] ?? '';
};

const createHtmlReplacementExtension = (tagName: string, onRenderContent: OnRenderTagContent) => {`);
  replace(html, `	const styleContent = makeInlineReplaceExtension({
		getRevealStrategy: (node, state) => {
`, `	const styleContent = makeInlineReplaceExtension({
		getRevealStrategy: (node, state) => {
			const info = htmlNodeInfo(node, state);
			if (info && isMatchingOpeningTag(info) && highlightTextColor(textColorOf(info))) return false;
`);
  replace(html, `		return Decoration.mark({
			attributes: {
				style: colorMatch`, `		const highlight = highlightTextColor(textColorOf(info));
		if (highlight) return Decoration.mark({ class: \`morphe-highlight-\${highlight.slice(1)}\` });

		return Decoration.mark({
			attributes: {
				style: colorMatch`);
  // On a slow start the syntax tree is finished after the first drawing. Without another edit or
  // tap the editor kept showing the raw tags, and a selection made then ended up inside a tag.
  replace('editor/CodeMirror/extensions/rendering/utils/makeInlineReplaceExtension.ts',
    '\t\tif (update.docChanged || update.viewportChanged || update.selectionSet || forceUpdate) {\n',
    `\t\tconst parsed = syntaxTree(update.startState) !== syntaxTree(update.state);
\t\tif (update.docChanged || update.viewportChanged || update.selectionSet || forceUpdate || parsed) {\n`);
  const editorTheme = 'editor/CodeMirror/theme.ts';
  addImport(editorTheme, "import highlightColors from '@joplin/lib/morpheHighlightColors';");
  replace(editorTheme, `			backgroundColor: theme.searchMarkerBackgroundColor,
		},
`, `			backgroundColor: theme.searchMarkerBackgroundColor,
		},
		// Which of the two elements is the outer one depends on the order of the extensions.
		...Object.fromEntries(highlightColors.map(({ text, background }) => {
			const name = \`.morphe-highlight-\${text.slice(1)}\`;
			return [\`& \${name} .cm-highlighted, & .cm-highlighted \${name}\`, { backgroundColor: background }];
		})),
`);

  // Notes: the viewer, and the rich text editor, which uses the viewer's styles.
  const noteStyle = 'renderer/noteStyle.ts';
  const { highlightNoteCss } = require('./highlight-colors.cjs');
  const mark = '\t\t\tcolor: ${theme.searchMarkerColor};\n\t\t}\n';
  replace(noteStyle, mark, mark + '\n' + highlightNoteCss().split('\n').map(line => `\t\t${line}\n`).join(''));

  // Rich text editor. The colour has to be the outer element and keep its notation, otherwise
  // a saved note would no longer match the format above.
  const schema = 'editor/ProseMirror/schema.ts';
  addImport(schema, "import { highlightTextColor } from '@joplin/lib/morpheHighlightColors';");
  const color = `	color: {
		inclusive: false,
		parseDOM: [{
			style: 'color',
			getAttrs: (styleValue: string) => {
				return { color: styleValue };
			},
		}],
		attrs: {
			color: { validate: 'string' },
		},
		toDOM: node => {
			const result = document.createElement('span');
			result.style.color = node.attrs.color;
			return result;
		},
	},
`;
  replace(schema, color, '');
  replace(schema, '\tmark: {\n\t\tparseDOM', color
    // Typing at the end of a highlight continues it, so its colour has to continue too.
    .replace('inclusive: false', 'inclusive: true')
    .replace('return { color: styleValue };', 'return { color: highlightTextColor(styleValue) || styleValue };')
    .replace('\t\t\tresult.style.color = node.attrs.color;\n', `			const highlight = highlightTextColor(node.attrs.color);
			if (highlight) result.setAttribute('style', \`color: \${highlight};\`);
			else result.style.color = node.attrs.color;
`) + '\tmark: {\n\t\tparseDOM');
  const rich = 'editor/ProseMirror/commands/commands.ts';
  addImport(rich, "import { highlightTextColor } from '@joplin/lib/morpheHighlightColors';");
  replace(rich, 'const commands: Record<EditorCommandType, ExtendedCommand|null> = {', `// options[0]: a "text" value of morpheHighlightColors, or empty to remove the highlight
const setHighlight: ExtendedCommand = (state, dispatch, _view, options) => {
	const color = highlightTextColor(options?.[0]);
	if (!color && options?.[0] !== '') return false;

	const { from, to, empty, $from } = state.selection;
	const mark = schema.marks.mark.create();
	const isHighlightColor = (candidate: Mark) => {
		return candidate.type === schema.marks.color && !!highlightTextColor(candidate.attrs.color);
	};
	const hasColor = (marks: readonly Mark[]) => {
		return !!mark.isInSet(marks) && marks.some(other => isHighlightColor(other) && other.attrs.color === color);
	};
	const transaction = state.tr;

	if (empty) {
		const current = state.storedMarks ?? $from.marks();
		const others = current.filter(other => other.type !== mark.type && !isHighlightColor(other));
		const remove = !color || hasColor(current);
		let next: readonly Mark[] = others;
		if (!remove) next = schema.marks.color.create({ color }).addToSet(mark.addToSet(others));
		transaction.setStoredMarks(next);
	} else {
		let everywhere = true;
		const colors = new Set<Mark>();
		state.doc.nodesBetween(from, to, node => {
			if (!node.isText) return;
			if (!hasColor(node.marks)) everywhere = false;
			for (const other of node.marks) if (isHighlightColor(other)) colors.add(other);
		});
		transaction.removeMark(from, to, mark.type);
		for (const other of colors) transaction.removeMark(from, to, other);
		if (color && !everywhere) {
			transaction.addMark(from, to, mark);
			transaction.addMark(from, to, schema.marks.color.create({ color }));
		}
	}
	if (dispatch) dispatch(transaction);
	return true;
};

const commands: Record<EditorCommandType, ExtendedCommand|null> = {`);
  replace(rich, "import { NodeType, Slice } from 'prosemirror-model';", "import { Mark, NodeType, Slice } from 'prosemirror-model';");
  replace(rich, '\t[EditorCommandType.ToggleCode]: toggleCode,\n',
    '\t[EditorCommandType.ToggleCode]: toggleCode,\n\t[EditorCommandType.ToggleHighlight]: setHighlight,\n');

  // The mobile note viewer never got the colour of a plain ==highlight== and fell back to
  // the browser's yellow.
  const mobileTheme = '\t\tcolor5: theme.color5 ?? theme.backgroundColor4,\n';
  replace('app-mobile/components/global-style.ts', mobileTheme,
    mobileTheme + '\t\tmarkHighlightBackgroundColor: theme.searchMarkerBackgroundColor,\n');

  // Toolbar
  copy('MorpheHighlightPalette.tsx', 'app-mobile/components/EditorToolbar/MorpheHighlightPalette.tsx');
  replace('app-mobile/components/NoteEditor/commandDeclarations.ts', '\t...headerDeclarations(),\n', `	{
		name: \`editor.\${EditorCommandType.ToggleHighlight}\`,
		label: () => 'Highlight',
		iconName: 'material marker',
	},
	...headerDeclarations(),
`);
  const names = 'app-mobile/components/EditorToolbar/utils/allToolbarCommandNamesFromState.ts';
  addImport(names, "import morpheFeatures from '@joplin/lib/morpheFeatures';");
  replace(names, '\tEditorCommandType.ToggleItalicized,\n',
    '\tEditorCommandType.ToggleItalicized,\n\t...(morpheFeatures.highlight ? [`editor.${EditorCommandType.ToggleHighlight}`] : []),\n');
  const toolbar = 'app-mobile/components/EditorToolbar/EditorToolbar.tsx';
  addImport(toolbar, "import MorpheHighlightPalette, { highlightCommandName } from './MorpheHighlightPalette';");
  replace(toolbar, '\tconst renderButton = (info: ToolbarButtonInfo) => {\n', `	const [paletteVisible, setPaletteVisible] = useState(false);
	const onPaletteDone = useCallback(() => setPaletteVisible(false), []);

	const renderButton = (info: ToolbarButtonInfo) => {
		const isHighlight = info.name === highlightCommandName;
		if (isHighlight) info = { ...info, onClick: () => setPaletteVisible(visible => !visible) };
`);
  replace(toolbar, '\t\t\tselected={isSelected(info.name, props.editorState)}\n',
    '\t\t\tselected={isHighlight ? paletteVisible : isSelected(info.name, props.editorState)}\n');
  replace(toolbar, '\treturn <>\n\t\t<ScrollView\n',
    '\treturn <>\n\t\t{paletteVisible ? <MorpheHighlightPalette themeId={props.themeId} onDone={onPaletteDone}/> : null}\n\t\t<ScrollView\n');
};
