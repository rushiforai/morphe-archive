// Morphe: highlight colours, shared by the toolbar and both editors.
//
// A coloured highlight is stored as <span style="color: #0f3d14;">==text==</span>. The text
// colour only tells the colours apart: Joplin keeps it when a note is saved from the rich text
// editor, while it drops background colours. The same values are used by the desktop plugin,
// so notes look alike there. Changing a "text" value orphans highlights in existing notes.
export interface HighlightColor {
	name: string;
	text: string;
	background: string;
}

const highlightColors: HighlightColor[] = [
	{ name: 'Yellow', text: '#4d3b01', background: '#ffe066' },
	{ name: 'Green', text: '#0f3d14', background: '#a7e8a0' },
	{ name: 'Blue', text: '#0b3558', background: '#a5d8ff' },
	{ name: 'Pink', text: '#5c0f33', background: '#ffb3d1' },
	{ name: 'Orange', text: '#5a2a02', background: '#ffc078' },
	{ name: 'Purple', text: '#35175e', background: '#d0bfff' },
];

export default highlightColors;

// Browsers rewrite #0f3d14 to rgb(15, 61, 20) when a style passes through the DOM.
export const toRgb = (hex: string) => {
	const [r, g, b] = [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16));
	return `rgb(${r}, ${g}, ${b})`;
};

// The stored value for one of the colours above in either notation, otherwise an empty string.
export const highlightTextColor = (color: string|null|undefined) => {
	const normalized = (color ?? '').toLowerCase().replace(/\s+/g, '');
	return highlightColors.find(({ text }) => {
		return normalized === text || normalized === toRgb(text).replace(/\s+/g, '');
	})?.text ?? '';
};

// Rules for rendered notes, where a highlight is a <mark> element.
export const highlightNoteCss = () => highlightColors.map(({ text, background }) => {
	const spans = [text, toRgb(text)].map(value => `span[style*="${value}"]`);
	return `${spans.map(span => `${span} mark, mark ${span}`).join(', ')} { background-color: ${background}; }`;
}).join('\n');
