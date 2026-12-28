// Copied into Joplin's editor package and run with its jest by build-bundle.cjs.
import { EditorView } from 'prosemirror-view';
import { TextSelection } from 'prosemirror-state';
import { EditorCommandType } from '../../types';
import commands from './commands';
import createTestEditorWithSerializer from '../testing/createTestEditorWithSerializer';
const TurndownService = require('../../../turndown/lib/turndown.cjs.js');

const green = '#0f3d14';
const pink = '#5c0f33';
const stored = (color: string, text: string) => `<span style="color: ${color};">==${text}==</span>`;
const rendered = (color: string, text: string) => `<span style="color: ${color};"><mark>${text}</mark></span>`;

const open = (html: string) => {
	const { view, toHtml } = createTestEditorWithSerializer({ html, plugins: [] });
	return {
		view,
		toMarkdown: () => new TurndownService({ preserveColorStyles: true }).turndown(toHtml()),
	};
};
const select = (view: EditorView, from: number, to: number) => {
	view.dispatch(view.state.tr.setSelection(TextSelection.create(view.state.doc, from, to)));
};
const highlight = (view: EditorView, color: string) => {
	return commands[EditorCommandType.ToggleHighlight](view.state, view.dispatch, view, [color]);
};

describe('richTextHighlight', () => {
	test.each([
		['as stored', rendered(green, 'b')],
		['rewritten by a browser', rendered('rgb(15, 61, 20)', 'b')],
		['colour inside', '<mark><span style="color: rgb(15, 61, 20);">b</span></mark>'],
	])('an edited note keeps the format (%s)', (_name, html) => {
		const { view, toMarkdown } = open(`<p>a ${html} c</p>`);
		view.dispatch(view.state.tr.insertText('new ', 1));
		expect(toMarkdown()).toBe(`new a ${stored(green, 'b')} c`);
	});

	test('sets, changes and removes the colour', () => {
		const { view, toMarkdown } = open('<p>one two</p>');
		select(view, 5, 8);
		highlight(view, green);
		expect(toMarkdown()).toBe(`one ${stored(green, 'two')}`);
		highlight(view, pink);
		expect(toMarkdown()).toBe(`one ${stored(pink, 'two')}`);
		highlight(view, pink);
		expect(toMarkdown()).toBe('one two');
		highlight(view, green);
		highlight(view, '');
		expect(toMarkdown()).toBe('one two');
	});

	test('colours a plain highlight and leaves other colours alone', () => {
		const { view, toMarkdown } = open('<p><mark>one</mark> <span style="color: red;">two</span></p>');
		select(view, 1, 4);
		highlight(view, green);
		expect(toMarkdown()).toBe(`${stored(green, 'one')} <span style="color: red;">two</span>`);
		select(view, 1, 8);
		highlight(view, '');
		expect(toMarkdown()).toBe('one <span style="color: red;">two</span>');
	});

	test('typing continues the colour', () => {
		const { view, toMarkdown } = open('<p>one</p>');
		select(view, 4, 4);
		highlight(view, green);
		view.dispatch(view.state.tr.replaceSelectionWith(view.state.schema.text('a'), true));
		view.dispatch(view.state.tr.replaceSelectionWith(view.state.schema.text('b'), true));
		expect(toMarkdown()).toBe(`one${stored(green, 'ab')}`);
	});

	test('unknown colours do nothing', () => {
		const { view } = open('<p>one</p>');
		expect(highlight(view, 'red')).toBe(false);
	});
});
