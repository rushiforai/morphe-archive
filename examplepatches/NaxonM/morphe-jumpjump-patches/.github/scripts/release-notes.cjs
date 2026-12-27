// Use the reviewed preview for the matching release. Preserve the existing
// conventional-commit generator for versions without an editorial preview.
const fs = require("node:fs");
const path = require("node:path");

function preview({ cwd, nextRelease }) {
  const file = path.join(cwd, "CHANGELOG.md");
  const text = fs.readFileSync(file, "utf8");
  const start = text.indexOf(`<!-- preview:${nextRelease.version} -->`);
  if (start < 0) return;
  const end = text.indexOf("<!-- /preview -->", start);
  if (end < 0) throw new Error("Missing changelog preview closing marker");
  const body = text.slice(start, end).split(/\r?\n/).slice(2).join("\n").trim();
  if (!body) throw new Error("Empty release preview");
  return { file, body, rest: text.slice(0, start) + text.slice(end + "<!-- /preview -->".length).trimStart() };
}

exports.generateNotes = async (options, context) => {
  const draft = preview(context);
  if (!draft) {
    const generator = await import("@semantic-release/release-notes-generator");
    return generator.generateNotes(options, context);
  }
  const { version } = context.nextRelease;
  const date = new Date().toISOString().slice(0, 10);
  return `## ${version} (${date})\n\n${draft.body}\n`;
};

// The following Morphe changelog plugin inserts the published entry.
exports.prepare = (_, context) => {
  const draft = preview(context);
  if (draft) fs.writeFileSync(draft.file, draft.rest);
};
