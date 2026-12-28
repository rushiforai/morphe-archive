// Morphe: one bundle carries every optional feature, and each patch turns its own on by
// changing the digit after its name. Keep this string literal unique and unchanged.
const flags = 'morphe-features:themes=0;highlight=0;';

export default {
	themes: flags.includes('themes=1'),
	highlight: flags.includes('highlight=1'),
};
