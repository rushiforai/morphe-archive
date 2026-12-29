// The marks around what the plugins re-member and wiki-index add for the story's AI. Both can be in
// one reply, and a chat used on the web can hold those of their userscripts, which are the same. So
// each plugin takes the notes of both for what they are, and never for something said in the chat.

/** The marks around the memories recalled for a message. */
export const MEMORY_NOTE = {
  open: '【장기기억 OOC 참고 시작】',
  close: '【장기기억 OOC 참고 끝】',
};
/** The marks around the parts of the story's wiki. */
export const WIKI_NOTE = { open: '【위키 RP 참고 시작】', close: '【위키 RP 참고 끝】' };

const MARKS = [MEMORY_NOTE, WIKI_NOTE].flatMap(({ open, close }) => [open, close]);

export const hasNote = (text: string): boolean => MARKS.some((mark) => text.includes(mark));

/** The text with the marks alone taken out, for what goes inside a note. */
export const withoutMarks = (text: string): string =>
  MARKS.reduce((rest, mark) => rest.split(mark).join(''), text);

/** The text up to the first note. */
export const beforeNotes = (text: string): string =>
  text.split(MEMORY_NOTE.open, 1)[0].split(WIKI_NOTE.open, 1)[0];
