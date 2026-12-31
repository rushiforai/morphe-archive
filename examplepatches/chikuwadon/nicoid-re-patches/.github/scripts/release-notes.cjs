const fs = require('node:fs');
const path = require('node:path');
module.exports.generateNotes = async (options, context) => {
  const version = context.nextRelease.version;
  const notePath = path.join(context.cwd, '.github/release-notes', 'v' + version + '.md');
  const notes = fs.existsSync(notePath)
    ? fs.readFileSync(notePath, 'utf8')
    : await import('./release-notes-modern.mjs').then(({generateNotes}) => generateNotes(options, context));
  // Morphe needs a dated version heading and app-scoped * bullets for update detection.
  const body = notes.replace(/^#{1,3}\s+\[?v?\d[^\n]*\n+/, '')
    .replace(/^[-*]\s+(?:(?:\*\*[^*]+:\*\*|nicoid:)[ \t]*)?/gm, '* **nicoid:** ');
  const date = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Tokyo', year: 'numeric', month: '2-digit', day: '2-digit' }).format(new Date());
  return '## ' + version + ' (' + date + ')\n\n' + body.trim() + '\n';
};
