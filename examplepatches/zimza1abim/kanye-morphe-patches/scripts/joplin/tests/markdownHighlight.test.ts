// Copied into Joplin's editor package and run with its jest by build-bundle.cjs.
import { EditorSelection } from '@codemirror/state';
import createTestEditor from '../testing/createTestEditor';
import replaceInlineHtml from '../extensions/rendering/replaceInlineHtml';
import waitFor from '@joplin/lib/testing/waitFor';
import setHighlight from './morpheHighlight';

const green = '#0f3d14';
const pink = '#5c0f33';
const open = (color: string) => `<span style="color: ${color};">==`;
const close = '==</span>';

// [[ and ]] mark the selection, | an empty one.
const run = async (text: string, color: string, times = 1) => {
	const empty = text.includes('|');
	const from = empty ? text.indexOf('|') : text.indexOf('[[');
	const to = empty ? from : text.indexOf(']]') - 2;
	const doc = text.replace(/\||\[\[|\]\]/g, '');
	const editor = await createTestEditor(doc, EditorSelection.range(from, to), []);
	for (let i = 0; i < times; i++) setHighlight(editor, color);
	const { main } = editor.state.selection;
	const result = editor.state.doc.toString();
	return empty
		? `${result.slice(0, main.from)}|${result.slice(main.to)}`
		: `${result.slice(0, main.from)}[[${result.slice(main.from, main.to)}]]${result.slice(main.to)}`;
};

describe('markdownHighlight', () => {
	test('uses the exact format of the desktop plugin', async () => {
		expect(await run('이것은 [[단어]]입니다', green)).toBe('이것은 <span style="color: #0f3d14;">==[[단어]]==</span>입니다');
	});

	test.each([
		['spaces stay outside', 'a[[ b ]]c', green, `a ${open(green)}[[b]]${close} c`],
		['same colour removes', `a ${open(green)}[[b]]${close} c`, green, 'a [[b]] c'],
		['changes colour', `a ${open(green)}[[b]]${close} c`, pink, `a ${open(pink)}[[b]]${close} c`],
		['colours a plain highlight', 'a ==[[b]]== c', pink, `a ${open(pink)}[[b]]${close} c`],
		['removes a plain highlight', 'a ==[[b]]== c', '', 'a [[b]] c'],
		['removes any colour', `a ${open(green)}[[b]]${close} c`, '', 'a [[b]] c'],
		['nothing to remove', 'a [[b]] c', '', 'a [[b]] c'],
		['unknown colours do nothing', 'a [[b]] c', 'red', 'a [[b]] c'],
		['joins partly selected highlights', `a ==b [[c== d ${open(green)}e]] f${close} g`, pink, `a ${open(pink)}[[b c d e f]]${close} g`],
		['swallows inner highlights', `[[a ${open(green)}b${close} c]]`, pink, `${open(pink)}[[a b c]]${close}`],
		['selected markers', `a [[${open(green)}b${close}]] c`, green, 'a [[b]] c'],
		['list items keep their marker', '[[- [ ] one\n2. two\n\n> three]]', green, `- [ ] ${open(green)}[[one${close}\n2. ${open(green)}two${close}\n\n> ${open(green)}three]]${close}`],
		['headings', '[[## Title]]', pink, `## ${open(pink)}[[Title]]${close}`],
		['cursor alone', 'a | b', pink, `a ${open(pink)}|${close} b`],
		['cursor in a highlight removes it', `a ${open(pink)}b|c${close} d`, pink, 'a b|c d'],
		['cursor in a highlight recolours it', 'a ==b|c== d', pink, `a ${open(pink)}b|c${close} d`],
		['code is left alone', '`[[a]]`', green, '`[[a]]`'],
		['emoji', '가 [[나다 😀]] 라', pink, `가 ${open(pink)}[[나다 😀]]${close} 라`],
		['colour rewritten by a browser', 'a <span style="color: rgb(15, 61, 20);">==[[b]]==</span> c', green, 'a [[b]] c'],
		['colour inside the markers', 'a ==<span style="color: rgb(15, 61, 20);">[[b]]</span>== c', pink, `a ${open(pink)}[[b]]${close} c`],
		['other coloured text is kept', `<span style="color: red;">a [[b]] c</span>`, green, `<span style="color: red;">a ${open(green)}[[b]]${close} c</span>`],
	])('%s', async (_name, input, color, expected) => {
		expect(await run(input, color)).toBe(expected);
	});

	test('twice is a no-op, also over several lines', async () => {
		expect(await run('a [[b\nc]] d', green, 2)).toBe('a [[b\nc]] d');
	});

	test.each([0, 40])('shows the colour with the cursor at %d', async cursor => {
		const editor = await createTestEditor(`x\n\na ${open(green)}word${close} b`, EditorSelection.cursor(cursor), ['HTMLTag'], [replaceInlineHtml]);
		await waitFor(() => {
			expect(editor.contentDOM.querySelector('.morphe-highlight-0f3d14')?.textContent).toContain('word');
		});
	});
});
