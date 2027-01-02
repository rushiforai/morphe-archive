// Match the old and new forms without comparing their instructions or diagnostic logs.
const report = /^ViolaTV report[ \t]*\nApp:[ \t]*\S/im;
const common = new Set(('add allow and app bug can could does error feature for from have help how into ' +
  'like not option please pls request should some stopped that the this twitch use violatv want when with would you your').split(' '));

function normalize(text) {
  // GitHub uploads share the same host, path and image markup.
  const plain = text.replace(/<img\b[^<>]*>|!\[[^\[\]\n]*\]|\[[^\[\]\n]*\](?=\(https?:\/\/github\.com\/user-attachments\/)|https?:\/\/\S+/gi, ' ');
  return (plain.normalize('NFKC').toLowerCase().match(/[\p{L}\p{N}]+/gu) || []).join(' ');
}

function describe(issue, bug) {
  const body = (issue.body || '').replaceAll('\r', '');
  const [intro, ...sections] = body.split(/^### +/m);
  const fields = new Map();
  for (const section of sections) {
    const [name, ...lines] = section.split('\n');
    const answer = lines.join('\n').trim();
    if (answer && answer !== '_No response_') fields.set(name.trim(), answer);
  }
  // A report pasted under What happened may start with a Markdown code fence.
  const problem = (fields.get('What happened') || '').replace(/^\x60{3}(?:text)?\n/i, '');
  const feature = fields.get('Feature') || '';
  const primary = bug ? problem : fields.get('What would you like to add or change?') || fields.get('What gets in your way') || '';
  const description = normalize(primary.split(report)[0]);
  const extra = bug ? ['What you expected', 'How to make it happen', 'Extra details']
    : ["What you'd like", 'Why would this be useful?', 'Screenshots or examples'];
  const answers = [description, ...extra.map(name => normalize((fields.get(name) || '').split(report)[0]))].filter(Boolean);

  const title = normalize(issue.title.replace(/^\[(?:bug|feature)\]/i, ''));
  const content = [title, normalize(intro.split(report)[0]), ...answers];
  const words = new Set(content.join(' ').split(' ')
    .filter(word => word.length >= 3 && !common.has(word))
    .map(word => word.replace(/s$/, '')).filter(word => !common.has(word)));
  return {
    words, title, description,
    feature: bug && !/^not sure$/i.test(feature) ? normalize(feature) : '',
    hasReport: report.test(body),
    reportOnly: report.test(problem) && !description,
    repeated: new Set(answers).size < answers.length,
  };
}

function similarIssues(issue, current, candidates, bug) {
  const matches = [];
  for (const other of candidates) {
    if (other.pull_request || other.number >= issue.number) continue;
    const past = describe(other, bug);
    const sameTitle = current.title && current.title === past.title;
    const sameFeature = current.feature && current.feature === past.feature;
    // An entire Japanese sentence can be a single token.
    const sameDescription = current.description.length >= 6 && current.description === past.description;
    const shared = [...current.words].filter(word => past.words.has(word)).length;
    const shorter = Math.min(current.words.size, past.words.size);
    const overlap = shared >= 3 || (shared === 2 && shorter <= 4);
    if (!sameTitle && !sameFeature && !sameDescription && !overlap) continue;
    matches.push({ other, shared, sameAuthor: other.user.login === issue.user.login });
  }
  return matches.sort((a, b) => b.sameAuthor - a.sameAuthor || b.shared - a.shared).slice(0, 5)
    .map(({ other }) => '- #' + other.number + (other.state === 'closed' ? ' (closed)' : ''));
}

module.exports = async ({ github, context }) => {
  const api = github.rest.issues;
  const ref = { ...context.repo, issue_number: context.payload.issue.number };
  // Queued edits can arrive while an earlier run is changing labels.
  const { data: issue } = await api.get(ref);
  const labels = issue.labels.map(label => label.name);
  const bug = labels.includes('bug');
  const closedForDetails = bug && labels.includes('needs-info') &&
    issue.state === 'closed' && issue.state_reason === 'not_planned';
  if (context.eventName === 'issue_comment') {
    if (closedForDetails && context.payload.comment.user.login === issue.user.login) {
      await api.update({ ...ref, state: 'open' });
    }
    return;
  }
  if (!bug && !labels.includes('enhancement')) return;

  const notes = [];
  const current = describe(issue, bug);
  if (bug) {
    if (!current.hasReport) {
      notes.push("Please open **About this patch → Report a problem → Copy** in ViolaTV settings, then edit this issue and paste the report in the **ViolaTV report** field.");
      if (!labels.includes('needs-info')) await api.addLabels({ ...ref, labels: ['needs-info'] });
    } else if (labels.includes('needs-info')) {
      await api.removeLabel({ ...ref, name: 'needs-info' });
      if (closedForDetails) await api.update({ ...ref, state: 'open' });
    }
  }
  if (current.reportOnly) {
    notes.push("Thanks for the report. Could you add one sentence under **What happened** describing what you saw?");
  } else if (current.repeated) {
    notes.push("A few answers look identical. Please keep the description in one place and leave any optional fields blank if you have nothing to add.");
  }

  const marker = '<!-- violatv-triage -->';
  const comments = await github.paginate(api.listComments, ref);
  const ours = comments.find(c => c.user.login === 'github-actions[bot]' && c.body.startsWith(marker));
  const candidates = await github.paginate(api.listForRepo, {
    ...context.repo, state: 'all', labels: bug ? 'bug' : 'enhancement', per_page: 100
  });
  const similar = similarIssues(issue, current, candidates, bug);
  if (similar.length) {
    notes.push("These look similar. If one matches, please add a 👍 or comment there. Keep unrelated requests in separate issues.\n" + similar.join('\n'));
    if (!labels.includes('possible-duplicate')) await api.addLabels({ ...ref, labels: ['possible-duplicate'] });
  } else if (labels.includes('possible-duplicate') && ours?.body.includes('These look similar')) {
    await api.removeLabel({ ...ref, name: 'possible-duplicate' });
  }

  const body = marker + '\n' + notes.join('\n\n');
  if (!notes.length) {
    if (ours) await api.deleteComment({ ...context.repo, comment_id: ours.id });
  } else if (!ours) {
    await api.createComment({ ...ref, body });
  } else if (ours.body !== body) {
    await api.updateComment({ ...context.repo, comment_id: ours.id, body });
  }
};
