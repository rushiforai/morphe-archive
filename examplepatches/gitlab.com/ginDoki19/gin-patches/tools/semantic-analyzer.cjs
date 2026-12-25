// Follow Conventional Commits, but make every non-empty merge a patch at minimum.
exports.analyzeCommits = async (_config, context) => {
  const commits = context.commits || [];
  if (!commits.length) return null;
  let level = 1;
  for (const commit of commits) {
    const message = commit.message || '';
    const subject = message.split(/\r?\n/, 1)[0];
    if (/^[a-z][a-z0-9-]*(?:\([^\r\n()]+\))?!:/i.test(subject) || /^BREAKING[ -]CHANGE:\s*\S/im.test(message)) return 'major';
    if (/^feat(?:\([^\r\n()]+\))?:/i.test(subject)) level = 2;
  }
  return level === 2 ? 'minor' : 'patch';
};
