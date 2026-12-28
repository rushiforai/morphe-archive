// Morphe: the "highlight" command for the Markdown editor. See morpheHighlightColors.ts for
// the stored format.
import { EditorView } from '@codemirror/view';
import { ChangeSpec, EditorSelection, EditorState, SelectionRange } from '@codemirror/state';
import highlightColors, { highlightTextColor, toRgb } from '@joplin/lib/morpheHighlightColors';
import intersectsSyntaxNode from '../utils/isInSyntaxNode';

export const removeHighlight = '';

interface Highlight {
	from: number;
	to: number;
	contentFrom: number;
	contentTo: number;
	// Empty for a plain ==text==
	color: string;
}

interface Segment {
	from: number;
	to: number;
	// Highlights that overlap the segment
	touched: Highlight[];
}

interface Edit {
	from: number;
	to: number;
	insert: string;
}

const colorPattern = highlightColors.map(({ text }) => {
	return `${text}|${toRgb(text).replace(/[()]/g, '\\$&').replace(/ /g, '\\s*')}`;
}).join('|');
const spanPattern = `<span style="color:\\s*(${colorPattern})\\s*;?\\s*">`;
const contentPattern = '(?=[^\\s=])(?:.*?[^\\s=]|[^\\s=])';

const findHighlights = (text: string, offset: number) => {
	const result: Highlight[] = [];
	// 1. As stored, 2. as saved by the rich text editor of an unpatched mobile app, 3. no colour
	const regex = new RegExp([
		`(${spanPattern}==)${contentPattern}(==</span>)`,
		`(==${spanPattern}).+?(</span>==)`,
		`(==)${contentPattern}(==)(?!=)`,
	].join('|'), 'gi');
	for (let match = regex.exec(text); match; match = regex.exec(text)) {
		const open = match[1] ?? match[4] ?? match[7];
		const close = match[3] ?? match[6] ?? match[8];
		const from = offset + match.index;
		const to = from + match[0].length;
		result.push({
			from, to,
			contentFrom: from + open.length,
			contentTo: to - close.length,
			color: highlightTextColor(match[2] ?? match[5]),
		});
	}
	return result;
};

// List markers, checkboxes, quotes and heading marks stay outside of the highlight.
const linePrefix = /^\s*(?:>\s?)*(?:(?:[-*+]|\d+[.)])\s+(?:\[[ xX]\]\s+)?|#{1,6}\s+)?/;

const segmentsOf = (state: EditorState, selection: SelectionRange) => {
	const segments: Segment[] = [];
	const firstLine = state.doc.lineAt(selection.from).number;
	const lastLine = state.doc.lineAt(selection.to).number;

	for (let i = firstLine; i <= lastLine; i++) {
		const line = state.doc.line(i);
		let from = Math.max(selection.from, line.from + linePrefix.exec(line.text)[0].length);
		let to = Math.min(selection.to, line.to);
		if (!selection.empty) {
			const text = state.sliceDoc(from, Math.max(from, to));
			from += text.length - text.trimStart().length;
			to -= text.length - text.trimEnd().length;
			if (from >= to) continue;
		} else {
			from = to = selection.from;
		}
		if (['FencedCode', 'CodeBlock', 'InlineCode'].some(name => intersectsSyntaxNode(state, { from, to }, name))) continue;

		segments.push({
			from, to,
			touched: findHighlights(line.text, line.from).filter(highlight => {
				return selection.empty
					? highlight.from <= from && highlight.to >= to
					: highlight.from < to && highlight.to > from;
			}),
		});
	}
	return segments;
};

const isAlready = (segment: Segment, color: string) => {
	const highlight = segment.touched.length === 1 ? segment.touched[0] : null;
	return !!highlight && highlight.color === color && highlight.from <= segment.from && highlight.to >= segment.to;
};

// Position after the edits. "after" decides about text inserted exactly at the position.
const movePosition = (edits: Edit[], position: number, after: boolean) => {
	let result = position;
	for (const { from, to, insert } of edits) {
		if (to < position || (to === position && (after || from < position))) {
			result += insert.length - (to - from);
		}
	}
	return result;
};

// color: a "text" value of morpheHighlightColors, or removeHighlight
const setHighlight = (view: EditorView, requested: string) => {
	const { state } = view;
	const color = highlightTextColor(requested);
	if (state.readOnly || (!color && requested !== removeHighlight)) return false;

	view.dispatch(state.changeByRange(selection => {
		const segments = segmentsOf(state, selection);
		// The same colour again removes it, as with the other formatting buttons.
		const remove = !color || (segments.length > 0 && segments.every(segment => isAlready(segment, color)));
		const open = remove ? '' : `<span style="color: ${color};">==`;
		const close = remove ? '' : '==</span>';

		const edits: Edit[] = [];
		let contentFrom = -1;
		let contentTo = -1;
		for (const { from, to, touched } of segments) {
			if (remove && !touched.length) continue;
			// The new highlight covers the selection and every highlight it touches.
			const first = touched.length && touched[0].from <= from ? touched[0] : null;
			const last = touched.length && touched[touched.length - 1].to >= to ? touched[touched.length - 1] : null;
			const start = first ? { from: first.from, to: first.contentFrom } : { from, to: from };
			const end = last ? { from: last.contentTo, to: last.to } : { from: to, to };

			edits.push({ ...start, insert: open });
			for (const highlight of touched) {
				if (highlight !== first) edits.push({ from: highlight.from, to: highlight.contentFrom, insert: '' });
				if (highlight !== last) edits.push({ from: highlight.contentTo, to: highlight.to, insert: '' });
			}
			edits.push({ ...end, insert: close });

			if (contentFrom < 0) contentFrom = start.to;
			contentTo = end.from;
		}
		if (contentFrom < 0) return { range: selection };

		if (selection.empty) {
			// Exactly two edits, one on each side of the cursor.
			const cursor = Math.min(Math.max(selection.from, contentFrom), contentTo);
			return { changes: edits as ChangeSpec[], range: EditorSelection.cursor(movePosition([edits[0]], cursor, true)) };
		}
		return {
			changes: edits as ChangeSpec[],
			range: EditorSelection.range(movePosition(edits, contentFrom, true), movePosition(edits, contentTo, false)),
		};
	}));
	return true;
};

export default setHighlight;
